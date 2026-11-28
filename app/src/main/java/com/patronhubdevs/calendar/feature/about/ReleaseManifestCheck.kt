package com.patronhubdevs.calendar.feature.about

import com.patronhubdevs.calendar.domain.holidays.MiniJson

enum class ManifestInvalid { TOO_LARGE, NOT_JSON, MISSING_FIELDS, BAD_HASH, UNREADABLE }

enum class ManifestProblem { PUBLISHER, PACKAGE_ID, VERSION, APK_HASH, CERTIFICATE, APK_UNREADABLE, CERTIFICATE_UNREADABLE }

sealed interface ManifestCheckResult {
    /** The file is not a usable PatronHubDevs release manifest. */
    data class Invalid(val reason: ManifestInvalid) : ManifestCheckResult

    /** Every compared value agrees with this installed app. */
    data class Matches(val versionName: String, val versionCode: Int, val channel: String?) : ManifestCheckResult

    /** The manifest is well formed but describes something else. */
    data class Mismatch(val problems: List<ManifestProblem>) : ManifestCheckResult
}

/**
 * Compares a user-selected release manifest (see tools/release_integrity) with the values read from this device.
 * A match only means "this installed app agrees with that manifest". It is NOT proof that the app is genuine:
 * it relies on the manifest being obtained from an official channel and on this app and device not being tampered with.
 */
object ReleaseManifestChecker {
    const val MAX_BYTES = 64 * 1024
    private val REQUIRED = listOf("publisher", "packageId", "versionName", "versionCode", "apkSha256", "signingCertificateSha256")

    fun check(
        bytes: ByteArray,
        packageId: String,
        versionName: String,
        versionCode: Int,
        apkSha256: String?,
        certSha256: List<String>,
    ): ManifestCheckResult {
        if (bytes.size > MAX_BYTES) return ManifestCheckResult.Invalid(ManifestInvalid.TOO_LARGE)
        val root = try {
            MiniJson.parse(bytes) as? Map<*, *>
        } catch (e: MiniJson.JsonException) {
            null
        } ?: return ManifestCheckResult.Invalid(ManifestInvalid.NOT_JSON)
        if (REQUIRED.any { root[it] == null }) return ManifestCheckResult.Invalid(ManifestInvalid.MISSING_FIELDS)

        val manifestApk = root["apkSha256"] as? String
        val manifestCert = root["signingCertificateSha256"] as? String
        if (manifestApk == null || manifestCert == null ||
            !LOWER_SHA256.matches(manifestApk) || !LOWER_SHA256.matches(manifestCert)
        ) return ManifestCheckResult.Invalid(ManifestInvalid.BAD_HASH)

        val problems = buildList {
            if (root["publisher"] != PatronHubIdentity.PUBLISHER_NAME) add(ManifestProblem.PUBLISHER)
            if (root["packageId"] != packageId) add(ManifestProblem.PACKAGE_ID)
            if (root["versionName"] != versionName || (root["versionCode"] as? Long) != versionCode.toLong()) add(ManifestProblem.VERSION)
            when {
                apkSha256 == null -> add(ManifestProblem.APK_UNREADABLE)
                ReleaseIntegrityFormat.copyValue(apkSha256) != manifestApk -> add(ManifestProblem.APK_HASH)
            }
            when {
                certSha256.isEmpty() -> add(ManifestProblem.CERTIFICATE_UNREADABLE)
                certSha256.map(ReleaseIntegrityFormat::copyValue).toSet() != setOf(manifestCert) -> add(ManifestProblem.CERTIFICATE)
            }
        }
        return if (problems.isEmpty()) {
            ManifestCheckResult.Matches(versionName, versionCode, root["releaseChannel"] as? String)
        } else {
            ManifestCheckResult.Mismatch(problems)
        }
    }

    private val LOWER_SHA256 = Regex("[0-9a-f]{64}")
}
