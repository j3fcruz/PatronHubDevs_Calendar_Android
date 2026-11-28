package com.patronhubdevs.calendar.feature.about

/** Pure formatting helpers (unit tested without Android). */
object ReleaseIntegrityFormat {
    private val HEX = Regex("[0-9a-fA-F]+")

    fun toHex(bytes: ByteArray): String = buildString(bytes.size * 2) {
        for (b in bytes) {
            append("0123456789abcdef"[(b.toInt() shr 4) and 0xF])
            append("0123456789abcdef"[b.toInt() and 0xF])
        }
    }

    /** What the copy buttons put on the clipboard: the full value, lowercase hex, no separators. */
    fun copyValue(hex: String): String = hex.filter { it.isLetterOrDigit() }.lowercase()

    /** Readable form for the screen: groups of 8 hex digits separated by spaces (display only, never copied). */
    fun groupHex(hex: String, groupSize: Int = 8): String =
        copyValue(hex).chunked(groupSize).joinToString(" ")

    fun isSha256(hex: String): Boolean = hex.length == 64 && HEX.matches(hex)

    /** "2026-11-26T08:00:00Z" -> "2026-11-26"; null for blank or malformed input (debug builds have none). */
    fun releaseDate(timestampUtc: String): String? =
        Regex("""^(\d{4}-\d{2}-\d{2})T\d{2}:\d{2}:\d{2}Z$""").find(timestampUtc)?.groupValues?.get(1)

    fun releaseInfoText(
        publisher: String, appName: String, packageId: String, versionName: String, versionCode: Int,
        channel: String, timestampUtc: String,
    ): String = listOf(
        "Publisher: $publisher",
        "Application: $appName",
        "Package ID: $packageId",
        "Version name: $versionName",
        "Version code: $versionCode",
        "Release channel: $channel",
        "Build timestamp (UTC): ${timestampUtc.ifBlank { "not an official release build" }}",
    ).joinToString("\n")
}
