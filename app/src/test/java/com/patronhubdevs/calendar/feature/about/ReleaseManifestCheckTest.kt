package com.patronhubdevs.calendar.feature.about

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseManifestCheckTest {
    private val apk = "a".repeat(64)
    private val cert = "b".repeat(64)
    private val pkg = "com.patronhubdevs.calendar"

    private fun manifest(
        publisher: String = "PatronHubDevs IT Services", packageId: String = pkg, versionName: String = "0.5.3",
        versionCode: Int = 7, apkSha: String = apk, certSha: String = cert,
    ) = """{"publisher":"$publisher","applicationName":"Calendar","packageId":"$packageId","versionName":"$versionName",
        "versionCode":$versionCode,"apkFilename":"x.apk","apkSha256":"$apkSha","signingCertificateSha256":"$certSha",
        "buildTimestampUtc":"2026-11-26T08:00:00Z","releaseChannel":"release"}""".toByteArray()

    private fun check(bytes: ByteArray, apkHash: String? = apk, certs: List<String> = listOf(cert)) =
        ReleaseManifestChecker.check(bytes, pkg, "0.5.3", 7, apkHash, certs)

    @Test fun `matching manifest is reported as a match`() {
        val r = check(manifest())
        assertTrue(r is ManifestCheckResult.Matches)
        assertEquals("release", (r as ManifestCheckResult.Matches).channel)
    }

    @Test fun `grouped or uppercase device values still compare equal`() {
        assertTrue(check(manifest(), apkHash = apk.uppercase(), certs = listOf(cert.uppercase())) is ManifestCheckResult.Matches)
    }

    @Test fun `modified apk hash is a mismatch`() {
        val r = check(manifest(apkSha = "c".repeat(64))) as ManifestCheckResult.Mismatch
        assertEquals(listOf(ManifestProblem.APK_HASH), r.problems)
    }

    @Test fun `other certificate is a mismatch`() {
        val r = check(manifest(certSha = "d".repeat(64))) as ManifestCheckResult.Mismatch
        assertEquals(listOf(ManifestProblem.CERTIFICATE), r.problems)
    }

    @Test fun `manifest of another app or version is a mismatch`() {
        assertEquals(listOf(ManifestProblem.PACKAGE_ID), (check(manifest(packageId = "com.other.app")) as ManifestCheckResult.Mismatch).problems)
        assertEquals(listOf(ManifestProblem.VERSION), (check(manifest(versionCode = 6)) as ManifestCheckResult.Mismatch).problems)
        assertEquals(listOf(ManifestProblem.VERSION), (check(manifest(versionName = "0.5.2")) as ManifestCheckResult.Mismatch).problems)
        assertEquals(listOf(ManifestProblem.PUBLISHER), (check(manifest(publisher = "Someone Else")) as ManifestCheckResult.Mismatch).problems)
    }

    @Test fun `unreadable device values are reported not matched`() {
        val r = check(manifest(), apkHash = null, certs = emptyList()) as ManifestCheckResult.Mismatch
        assertEquals(listOf(ManifestProblem.APK_UNREADABLE, ManifestProblem.CERTIFICATE_UNREADABLE), r.problems)
    }

    @Test fun `malformed input is invalid`() {
        assertEquals(ManifestCheckResult.Invalid(ManifestInvalid.NOT_JSON), check("not json".toByteArray()))
        assertEquals(ManifestCheckResult.Invalid(ManifestInvalid.NOT_JSON), check("[1,2]".toByteArray()))
        assertEquals(ManifestCheckResult.Invalid(ManifestInvalid.MISSING_FIELDS), check("""{"publisher":"x"}""".toByteArray()))
        assertEquals(ManifestCheckResult.Invalid(ManifestInvalid.BAD_HASH), check(manifest(apkSha = "xyz")))
        assertEquals(ManifestCheckResult.Invalid(ManifestInvalid.BAD_HASH), check(manifest(apkSha = "A".repeat(64))))
        assertEquals(ManifestCheckResult.Invalid(ManifestInvalid.TOO_LARGE), check(ByteArray(ReleaseManifestChecker.MAX_BYTES + 1)))
    }
}
