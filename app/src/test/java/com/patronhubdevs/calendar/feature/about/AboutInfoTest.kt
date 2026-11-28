package com.patronhubdevs.calendar.feature.about

import com.patronhubdevs.calendar.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutInfoTest {

    @Test
    fun publisherIdentityIsTheOfficialOne() {
        assertEquals("PatronHubDevs IT Services", PatronHubIdentity.PUBLISHER_NAME)
        assertEquals("https://patronhubdevs.com", PatronHubIdentity.PUBLISHER_WEBSITE_URL)
        assertTrue(isSafeHttpsUrl(PatronHubIdentity.PUBLISHER_WEBSITE_URL))
    }

    @Test
    fun productWebsiteIsEmptyOrHttpsAndNeverAnotherProduct() {
        val url = PatronHubIdentity.PRODUCT_WEBSITE_URL
        if (url != null) {
            assertTrue(isSafeHttpsUrl(url))
            assertFalse(url.contains("videosphere"))
            assertFalse(url.contains("secure-contact"))
            assertFalse(url.contains("my-weather"))
        }
    }

    @Test
    fun onlyPlainHttpsUrlsAreAccepted() {
        assertTrue(isSafeHttpsUrl("https://patronhubdevs.com"))
        assertTrue(isSafeHttpsUrl("HTTPS://calendar.patronhubdevs.com/about"))
        assertFalse(isSafeHttpsUrl("http://patronhubdevs.com"))
        assertFalse(isSafeHttpsUrl("javascript:alert(1)"))
        assertFalse(isSafeHttpsUrl("intent://patronhubdevs.com#Intent;end"))
        assertFalse(isSafeHttpsUrl("https://user:pw@patronhubdevs.com"))
        assertFalse(isSafeHttpsUrl("https://"))
        assertFalse(isSafeHttpsUrl("not a url"))
        assertFalse(isSafeHttpsUrl(""))
    }

    @Test
    fun displayUrlDropsSchemeAndTrailingSlash() {
        assertEquals("patronhubdevs.com", displayUrl("https://patronhubdevs.com"))
        assertEquals("patronhubdevs.com/a", displayUrl("https://patronhubdevs.com/a/"))
    }

    @Test
    fun copyrightUsesPublisherAndGivenYear() {
        assertEquals("© 2031 PatronHubDevs IT Services. All rights reserved.", copyrightNotice(2031))
    }

    @Test
    fun androidVersionLabelHandlesMissingRelease() {
        assertEquals("Android 14 (API 34)", androidVersionLabel("14", 34))
        assertEquals("API 34", androidVersionLabel(null, 34))
        assertEquals("API 34", androidVersionLabel(" ", 34))
    }

    @Test
    fun buildTypeLabelCapitalises() {
        assertEquals("Debug", buildTypeLabel("debug"))
        assertEquals("Release", buildTypeLabel("release"))
    }

    @Test
    fun changelogHasAnEntryForTheInstalledVersion() {
        // Fails when versionName is bumped in build.gradle.kts without adding release notes.
        assertNotNull(Changelog.forVersion(BuildConfig.VERSION_NAME))
    }

    @Test
    fun changelogReturnsOnlyTheExactVersion() {
        val notes = Changelog.forVersion(BuildConfig.VERSION_NAME)!!
        assertEquals(BuildConfig.VERSION_NAME, notes.versionName)
        assertNull(Changelog.forVersion("999.0.0"))
        assertNull(Changelog.forVersion(""))
    }

    @Test
    fun changelogVersionsAreUniqueAndNotEmpty() {
        val versions = Changelog.releases.map { it.versionName }
        assertEquals(versions.size, versions.toSet().size)
        Changelog.releases.forEach { r ->
            val total = r.newFeatures.size + r.improvements.size + r.bugFixes.size + r.performance.size + r.security.size
            assertTrue("${r.versionName} has no notes", total > 0)
        }
    }

    @Test
    fun roomVersionIsGeneratedByTheBuild() {
        assertTrue(BuildConfig.ROOM_VERSION.matches(Regex("""\d+\.\d+\.\d+.*""")))
    }
}
