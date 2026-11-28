package com.patronhubdevs.calendar.feature.about

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.patronhubdevs.calendar.BuildConfig
import com.patronhubdevs.calendar.R
import java.time.Year

/**
 * Official PatronHubDevs About screen (Settings → About), per the PatronHubDevs Android About standard v1.1.
 * Everything shown comes from BuildConfig, Android runtime APIs, the bundled changelog or the
 * PatronHubIdentity constants. Nothing here needs a network connection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var showLicense by rememberSaveable { mutableStateOf(false) }
    val noBrowser = stringResource(R.string.about_no_browser)
    val appName = stringResource(R.string.app_name)
    val currentYear = remember { Year.now().value }
    val sqliteVersion = remember { readSqliteVersion() }
    val releaseNotes = remember { Changelog.forVersion(BuildConfig.VERSION_NAME) }
    val productUrl = remember { PatronHubIdentity.PRODUCT_WEBSITE_URL?.takeIf { isSafeHttpsUrl(it) } }

    fun openLink(url: String) {
        if (!openHttpsUrl(context, url)) {
            Toast.makeText(context, noBrowser, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Identity header (the icon is decorative: the app name is announced right below it).
            Column(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.about_app_icon),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(22.dp)),
                )
                Text(
                    appName,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // 1. Application information
            Section(stringResource(R.string.about_section_app)) {
                InfoRow(stringResource(R.string.about_label_name), appName)
                InfoRow(stringResource(R.string.about_label_version), BuildConfig.VERSION_NAME)
                InfoRow(stringResource(R.string.about_label_build), BuildConfig.VERSION_CODE.toString())
                InfoRow(stringResource(R.string.about_label_publisher), PatronHubIdentity.PUBLISHER_NAME)
                InfoRow(stringResource(R.string.about_label_package), context.packageName)
                InfoRow(stringResource(R.string.about_label_build_type), buildTypeLabel(BuildConfig.BUILD_TYPE))
            }

            // 2. Device information
            Section(stringResource(R.string.about_section_device)) {
                InfoRow(
                    stringResource(R.string.about_label_android),
                    androidVersionLabel(Build.VERSION.RELEASE, Build.VERSION.SDK_INT),
                )
            }

            // 3. Technology information. No LibVLC or other engines: this app does not use them.
            Section(stringResource(R.string.about_section_technology)) {
                InfoRow(stringResource(R.string.about_label_room), BuildConfig.ROOM_VERSION)
                if (sqliteVersion != null) {
                    InfoRow(stringResource(R.string.about_label_sqlite), sqliteVersion)
                }
            }

            // 4. What's New: only the notes for the installed version.
            Section(stringResource(R.string.about_whats_new_title, BuildConfig.VERSION_NAME)) {
                if (releaseNotes == null) {
                    Text(
                        stringResource(R.string.about_whats_new_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    ChangeGroup(stringResource(R.string.about_changes_new), releaseNotes.newFeatures)
                    ChangeGroup(stringResource(R.string.about_changes_improvements), releaseNotes.improvements)
                    ChangeGroup(stringResource(R.string.about_changes_fixes), releaseNotes.bugFixes)
                    ChangeGroup(stringResource(R.string.about_changes_performance), releaseNotes.performance)
                    ChangeGroup(stringResource(R.string.about_changes_security), releaseNotes.security)
                }
            }

            // 5. Official product website (only when assigned and https).
            if (productUrl != null) {
                Section(
                    title = stringResource(R.string.about_product_website_label),
                    onClick = { openLink(productUrl) },
                ) {
                    Text(appName, style = MaterialTheme.typography.bodyMedium)
                    LinkText(displayUrl(productUrl))
                }
            }

            // 6. Official publisher website (visually separate from the product website).
            Section(
                title = stringResource(R.string.about_publisher_website_label),
                onClick = { openLink(PatronHubIdentity.PUBLISHER_WEBSITE_URL) },
            ) {
                Text(PatronHubIdentity.PUBLISHER_NAME, style = MaterialTheme.typography.bodyMedium)
                LinkText(displayUrl(PatronHubIdentity.PUBLISHER_WEBSITE_URL))
            }

            // Release integrity: values read from this device; verification happens outside the app.
            ReleaseIntegritySection(appName)

            // Existing legal information, kept as it was.
            Section(stringResource(R.string.about_privacy_title)) {
                Text(stringResource(R.string.about_privacy_body), style = MaterialTheme.typography.bodyMedium)
            }
            Section(stringResource(R.string.about_license_title), onClick = { showLicense = true }) {
                Text(
                    stringResource(R.string.about_license_summary),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Section(stringResource(R.string.about_oss_title)) {
                Text(stringResource(R.string.about_oss_body), style = MaterialTheme.typography.bodyMedium)
            }

            // 7. Copyright, always last. The year is read at runtime.
            Text(
                text = copyrightNotice(currentYear),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
        }
    }

    if (showLicense) {
        val licenseText = remember {
            context.resources.openRawResource(R.raw.license).bufferedReader().use { it.readText() }
        }
        AlertDialog(
            onDismissRequest = { showLicense = false },
            title = { Text(stringResource(R.string.about_license_title)) },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    Text(licenseText, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showLicense = false }) { Text(stringResource(R.string.close)) } },
        )
    }
}

@Composable
internal fun Section(
    title: String,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val body: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
            content = body,
        )
    } else {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
            content = body,
        )
    }
}

/** One "label … value" line, announced as a single unit by screen readers. */
@Composable
internal fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ChangeGroup(title: String, items: List<String>) {
    if (items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        items.forEach { item ->
            Text("•  $item", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LinkText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
}

/** Opens [url] in the device's default browser. Refuses anything that is not a plain https URL. */
internal fun openHttpsUrl(context: Context, url: String): Boolean {
    if (!isSafeHttpsUrl(url)) return false
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
    if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

/** The SQLite version actually running on this device (Room uses the platform SQLite). Null if unavailable. */
private fun readSqliteVersion(): String? = try {
    SQLiteDatabase.create(null).use { db ->
        DatabaseUtils.stringForQuery(db, "select sqlite_version()", null)
    }
} catch (e: Exception) {
    null
}
