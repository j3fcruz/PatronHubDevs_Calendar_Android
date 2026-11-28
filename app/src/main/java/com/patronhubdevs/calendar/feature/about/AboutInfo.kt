package com.patronhubdevs.calendar.feature.about

import java.net.URI
import java.net.URISyntaxException

/**
 * Official PatronHubDevs publisher identity (PatronHubDevs Android About standard v1.1).
 * Pure Kotlin so it can be unit tested without Android.
 */
object PatronHubIdentity {
    const val PUBLISHER_NAME = "PatronHubDevs IT Services"
    const val PUBLISHER_WEBSITE_URL = "https://patronhubdevs.com"

    /**
     * This app's own product website. Deliberately null: no product website has been assigned/verified
     * for Calendar yet, and the standard forbids guessing one. While null, the
     * "Official Product Website" entry is not shown. Set an https URL here once one is assigned.
     */
    val PRODUCT_WEBSITE_URL: String? = null
}

/** True only for absolute https URLs with a host and no embedded credentials. */
fun isSafeHttpsUrl(url: String): Boolean {
    val uri = try {
        URI(url)
    } catch (e: URISyntaxException) {
        return false
    }
    return uri.scheme.equals("https", ignoreCase = true) &&
        !uri.host.isNullOrBlank() &&
        uri.userInfo == null
}

/** "https://patronhubdevs.com/path" -> "patronhubdevs.com/path" (display only; never used for navigation). */
fun displayUrl(url: String): String =
    url.removePrefix("https://").removePrefix("HTTPS://").trimEnd('/')

fun copyrightNotice(year: Int): String = "© $year ${PatronHubIdentity.PUBLISHER_NAME}. All rights reserved."

fun androidVersionLabel(release: String?, sdkInt: Int): String =
    if (release.isNullOrBlank()) "API $sdkInt" else "Android $release (API $sdkInt)"

/** Gradle build type name ("debug"/"release") -> "Debug"/"Release". */
fun buildTypeLabel(buildType: String): String = buildType.replaceFirstChar { it.uppercase() }
