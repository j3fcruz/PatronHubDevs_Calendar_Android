package com.patronhubdevs.calendar.domain.holidays

import java.security.MessageDigest
import java.util.Base64

/** A dataset that passed signature, schema-version, channel, parsing and validation. The only type the importer accepts. */
class TrustedDataset internal constructor(
    val dataset: HolidayDataset,
    val sha256: String,
    val signingKeyId: String,
)

object TrustedKeys {
    fun keyId(raw: ByteArray): String = hex(MessageDigest.getInstance("SHA-256").digest(raw)).take(16)

    /** Parses lines of '<keyId> <64 hex chars>'. A line whose id does not match its key is rejected. */
    fun parse(text: String): Map<String, ByteArray> {
        val out = LinkedHashMap<String, ByteArray>()
        for (line in text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }) {
            val parts = line.split(Regex("\\s+"))
            require(parts.size == 2 && parts[1].length == 64) { "malformed trusted key line" }
            val raw = unhex(parts[1])
            require(keyId(raw) == parts[0]) { "trusted key id does not match its key" }
            out[parts[0]] = raw
        }
        return out
    }

    fun hex(b: ByteArray): String = b.joinToString("") { "%02x".format(it) }

    fun unhex(s: String): ByteArray {
        require(s.length % 2 == 0 && s.all { it in '0'..'9' || it in 'a'..'f' }) { "bad hex" }
        return ByteArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }
}

/**
 * The trust gate. Order matters: the signature is checked over the exact received bytes before any
 * of the content is interpreted, so unauthenticated data never reaches the dataset parser.
 */
class DatasetVerifier(
    private val trustedKeys: Map<String, ByteArray>,
    private val allowedChannels: Set<Channel>,
) {
    fun verify(datasetBytes: ByteArray, signatureBase64: String): TrustedDataset {
        if (datasetBytes.size > MAX_BYTES) throw DatasetRejection.TooLarge()
        val signature = try {
            Base64.getDecoder().decode(signatureBase64.trim())
        } catch (e: IllegalArgumentException) {
            throw DatasetRejection.MalformedSignature("not valid base64")
        }
        if (signature.size != 64) throw DatasetRejection.MalformedSignature("expected 64 bytes")

        val signingKeyId = trustedKeys.entries.firstOrNull { Ed25519.verify(it.value, datasetBytes, signature) }?.key
            ?: throw DatasetRejection.InvalidSignature()

        val root = try {
            MiniJson.parse(datasetBytes)
        } catch (e: MiniJson.JsonException) {
            throw DatasetRejection.Malformed(e.message ?: "invalid JSON")
        }
        val schema = (root as? Map<*, *>)?.get("schemaVersion")
        if (schema != SUPPORTED_SCHEMA) throw DatasetRejection.UnsupportedSchema(schema as? Long)

        val dataset = HolidayDatasetParser.parse(root)
        if (dataset.release.keyId != signingKeyId) throw DatasetRejection.KeyMismatch()
        if (dataset.release.channel !in allowedChannels) throw DatasetRejection.ChannelNotAllowed(dataset.release.channel)
        val errors = DatasetValidator.validate(dataset)
        if (errors.isNotEmpty()) throw DatasetRejection.Invalid(errors)

        val digest = TrustedKeys.hex(MessageDigest.getInstance("SHA-256").digest(datasetBytes))
        return TrustedDataset(dataset, digest, signingKeyId)
    }

    companion object {
        const val SUPPORTED_SCHEMA = 1L
        const val MAX_BYTES = 5_000_000
    }
}
