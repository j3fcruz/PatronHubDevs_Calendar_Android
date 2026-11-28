package com.patronhubdevs.calendar.feature.about

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class ReleaseIntegrityFormatTest {
    private val sample = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"

    @Test fun `toHex matches the JDK digest of known bytes`() {
        val digest = MessageDigest.getInstance("SHA-256").digest(ByteArray(0))
        assertEquals(sample, ReleaseIntegrityFormat.toHex(digest))
        assertEquals("00ff7f80", ReleaseIntegrityFormat.toHex(byteArrayOf(0x00, 0xFF.toByte(), 0x7F, 0x80.toByte())))
    }

    @Test fun `copy value is the full lowercase hash without separators`() {
        assertEquals(sample, ReleaseIntegrityFormat.copyValue(sample))
        assertEquals(sample, ReleaseIntegrityFormat.copyValue(ReleaseIntegrityFormat.groupHex(sample)))
        assertEquals(sample, ReleaseIntegrityFormat.copyValue(sample.uppercase()))
    }

    @Test fun `grouped display keeps every digit and only adds spaces`() {
        val grouped = ReleaseIntegrityFormat.groupHex(sample)
        assertEquals(8, grouped.split(" ").size)
        assertTrue(grouped.split(" ").all { it.length == 8 })
        assertEquals(sample, grouped.replace(" ", ""))
    }

    @Test fun `sha256 validation needs exactly 64 hex digits`() {
        assertTrue(ReleaseIntegrityFormat.isSha256(sample))
        assertFalse(ReleaseIntegrityFormat.isSha256(sample.drop(1)))
        assertFalse(ReleaseIntegrityFormat.isSha256(sample.replace('e', 'g')))
        assertFalse(ReleaseIntegrityFormat.isSha256(""))
    }

    @Test fun `release date comes only from a well-formed UTC timestamp`() {
        assertEquals("2026-11-26", ReleaseIntegrityFormat.releaseDate("2026-11-26T08:00:00Z"))
        assertNull(ReleaseIntegrityFormat.releaseDate(""))
        assertNull(ReleaseIntegrityFormat.releaseDate("2026-11-26"))
        assertNull(ReleaseIntegrityFormat.releaseDate("yesterday"))
    }

    @Test fun `release information lists identity and says when it is not a release build`() {
        val official = ReleaseIntegrityFormat.releaseInfoText(
            "PatronHubDevs IT Services", "Calendar", "com.patronhubdevs.calendar", "0.5.3", 7, "release", "2026-11-26T08:00:00Z",
        )
        assertTrue(official.contains("Publisher: PatronHubDevs IT Services"))
        assertTrue(official.contains("Package ID: com.patronhubdevs.calendar"))
        assertTrue(official.contains("Version code: 7"))
        assertTrue(official.contains("Build timestamp (UTC): 2026-11-26T08:00:00Z"))
        val debug = ReleaseIntegrityFormat.releaseInfoText("p", "a", "id", "1", 1, "debug", "")
        assertTrue(debug.contains("not an official release build"))
    }
}
