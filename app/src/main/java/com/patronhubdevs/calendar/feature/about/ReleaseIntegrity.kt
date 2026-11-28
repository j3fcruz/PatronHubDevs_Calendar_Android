package com.patronhubdevs.calendar.feature.about

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.security.MessageDigest

/** Values read from THIS device about the installed app. They are reported, not verified. */
data class ReleaseIntegrity(
    /** SHA-256 of the installed base APK file, or null when it could not be read. */
    val apkSha256: String?,
    /** SHA-256 of each signing certificate, or empty when unavailable. */
    val signingCertSha256: List<String>,
    /** True when the app is installed as split APKs: the hash then covers the base APK only. */
    val hasSplitApks: Boolean,
)

/** Reads the installed APK hash and signing certificates. Does file I/O: call off the main thread. */
fun readReleaseIntegrity(context: Context): ReleaseIntegrity {
    val info = context.applicationInfo
    val apkHash = runCatching { sha256Of(File(info.sourceDir)) }.getOrNull()
    val certs = runCatching { signingCertificateHashes(context) }.getOrDefault(emptyList())
    return ReleaseIntegrity(apkHash, certs, hasSplitApks = !info.splitSourceDirs.isNullOrEmpty())
}

private fun sha256Of(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            digest.update(buffer, 0, n)
        }
    }
    return ReleaseIntegrityFormat.toHex(digest.digest())
}

@Suppress("DEPRECATION")
private fun signingCertificateHashes(context: Context): List<String> {
    val pm = context.packageManager
    val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo?.apkContentsSigners
    } else {
        pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
    }
    return signatures.orEmpty().map { sig ->
        ReleaseIntegrityFormat.toHex(MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()))
    }.distinct()
}
