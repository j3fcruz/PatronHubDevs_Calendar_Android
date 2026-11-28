package com.patronhubdevs.calendar.feature.about

/** Release notes for exactly one app version. Empty categories are not displayed. */
data class ReleaseNotes(
    val versionName: String,
    val newFeatures: List<String> = emptyList(),
    val improvements: List<String> = emptyList(),
    val bugFixes: List<String> = emptyList(),
    val performance: List<String> = emptyList(),
    val security: List<String> = emptyList(),
)

/**
 * Version-specific changelog, bundled with the app (works offline).
 * Add one entry per released versionName. The About screen shows only the entry whose versionName
 * equals the installed BuildConfig.VERSION_NAME, never a newer or unrelated release.
 * A unit test fails if the current versionName has no entry here.
 */
object Changelog {
    val releases: List<ReleaseNotes> = listOf(
        ReleaseNotes(
            versionName = "0.5.4",
            newFeatures = listOf(
                "In About, select a release manifest (.json) to compare it with this app's APK hash, signing certificate, package and version.",
            ),
        ),
        ReleaseNotes(
            versionName = "0.5.3",
            newFeatures = listOf(
                "About now shows the APK SHA-256 and signing certificate SHA-256 with copy buttons and verification instructions.",
            ),
            security = listOf(
                "The Gradle wrapper download is now pinned to its official SHA-256 checksum.",
                "Release builds can be signed from environment variables, and each signed release gets an independent integrity manifest.",
            ),
        ),
        ReleaseNotes(
            versionName = "0.5.2",
            newFeatures = listOf(
                "Philippine holidays fixed by law now appear automatically for every year, with Holy Week and National Heroes Day moving to the right dates each year.",
            ),
            improvements = listOf(
                "Generated holidays are marked Provisional until the signed yearly holiday data covers them, and then the signed data replaces them.",
            ),
        ),
        ReleaseNotes(
            versionName = "0.5.1",
            improvements = listOf(
                "New professional app icon, used on the home screen and in About.",
                "The app is now simply named Calendar.",
                "Filipino translation is still a partial draft; untranslated text shows in English.",
            ),
        ),
        ReleaseNotes(
            versionName = "0.5.0",
            improvements = listOf(
                "Redesigned About screen showing app, device and technology details.",
                "About is now reached from Settings.",
                "Publisher website now opens the official PatronHubDevs address, https://patronhubdevs.com.",
                "Copyright year is now generated automatically.",
            ),
        ),
    )

    fun forVersion(versionName: String): ReleaseNotes? = releases.firstOrNull { it.versionName == versionName }
}
