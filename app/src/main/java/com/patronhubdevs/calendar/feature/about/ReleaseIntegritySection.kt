package com.patronhubdevs.calendar.feature.about

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.patronhubdevs.calendar.BuildConfig
import com.patronhubdevs.calendar.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface IntegrityState {
    data object Loading : IntegrityState
    data class Ready(val value: ReleaseIntegrity) : IntegrityState
}

/**
 * "PatronHubDevs Release Integrity" card. Everything shown is read from this device at runtime. The app never
 * claims the APK is genuine: an app can only report its own hash, so verification is done outside the app
 * against the official release manifest (see the "How to verify" text).
 */
@Composable
internal fun ReleaseIntegritySection(appName: String) {
    val context = LocalContext.current
    var showInfo by rememberSaveable { mutableStateOf(false) }
    var showHow by rememberSaveable { mutableStateOf(false) }
    val state by produceState<IntegrityState>(IntegrityState.Loading) {
        value = IntegrityState.Ready(withContext(Dispatchers.IO) { readReleaseIntegrity(context) })
    }
    val ready = (state as? IntegrityState.Ready)?.value
    val scope = rememberCoroutineScope()
    var manifestResult by remember { mutableStateOf<ManifestCheckResult?>(null) }
    val manifestPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null && ready != null) {
            scope.launch {
                manifestResult = withContext(Dispatchers.IO) { checkManifestFile(context, uri, ready) }
            }
        }
    }
    val isOfficialBuild = BuildConfig.BUILD_TIMESTAMP_UTC.isNotBlank()
    val releaseDate = ReleaseIntegrityFormat.releaseDate(BuildConfig.BUILD_TIMESTAMP_UTC)
    val notAvailable = stringResource(R.string.integrity_unavailable)
    val copiedText = stringResource(R.string.integrity_copied)

    Section(stringResource(R.string.integrity_title)) {
        InfoRow(stringResource(R.string.about_label_publisher), PatronHubIdentity.PUBLISHER_NAME)
        InfoRow(stringResource(R.string.about_label_name), appName)
        InfoRow(stringResource(R.string.about_label_version), BuildConfig.VERSION_NAME)
        InfoRow(stringResource(R.string.about_label_build), BuildConfig.VERSION_CODE.toString())
        InfoRow(
            stringResource(R.string.integrity_release_date),
            releaseDate ?: stringResource(R.string.integrity_not_release_build),
        )

        HashBlock(
            label = stringResource(R.string.integrity_apk_sha256),
            hashes = when {
                ready == null -> null
                ready.apkSha256 == null -> emptyList()
                else -> listOf(ready.apkSha256)
            },
            loadingText = stringResource(R.string.integrity_calculating),
            unavailableText = notAvailable,
        )
        HashBlock(
            label = stringResource(R.string.integrity_cert_sha256),
            hashes = ready?.signingCertSha256,
            loadingText = stringResource(R.string.integrity_calculating),
            unavailableText = notAvailable,
        )

        Text(
            stringResource(R.string.integrity_status_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(if (isOfficialBuild) R.string.integrity_status_unverified else R.string.integrity_status_debug),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (ready?.hasSplitApks == true) {
            Text(stringResource(R.string.integrity_split_note), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { ready?.apkSha256?.let { copy(context, "APK SHA-256", it, copiedText) } },
                enabled = ready?.apkSha256 != null,
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.integrity_copy_sha256)) }
            OutlinedButton(
                onClick = { ready?.signingCertSha256?.firstOrNull()?.let { copy(context, "Signing certificate SHA-256", it, copiedText) } },
                enabled = ready?.signingCertSha256?.isNotEmpty() == true,
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.integrity_copy_fingerprint)) }
        }
        OutlinedButton(
            onClick = { manifestPicker.launch(arrayOf("*/*")) },
            enabled = ready != null,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.integrity_select_manifest)) }
        manifestResult?.let { ManifestResultText(it) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { showInfo = true }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.integrity_view_info))
            }
            TextButton(onClick = { showHow = true }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.integrity_how_to_verify))
            }
        }
    }

    if (showInfo) {
        val info = remember(appName) {
            ReleaseIntegrityFormat.releaseInfoText(
                publisher = PatronHubIdentity.PUBLISHER_NAME, appName = appName, packageId = context.packageName,
                versionName = BuildConfig.VERSION_NAME, versionCode = BuildConfig.VERSION_CODE,
                channel = if (isOfficialBuild) "release" else "debug", timestampUtc = BuildConfig.BUILD_TIMESTAMP_UTC,
            )
        }
        InfoDialog(stringResource(R.string.integrity_view_info), info) { showInfo = false }
    }
    if (showHow) {
        InfoDialog(stringResource(R.string.integrity_how_to_verify), stringResource(R.string.integrity_how_body)) { showHow = false }
    }
}

/** null = still calculating, empty = unavailable. The shown text is grouped for reading; copy uses the plain value. */
@Composable
private fun HashBlock(label: String, hashes: List<String>?, loadingText: String, unavailableText: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        when {
            hashes == null -> Text(loadingText, style = MaterialTheme.typography.bodyMedium)
            hashes.isEmpty() -> Text(unavailableText, style = MaterialTheme.typography.bodyMedium)
            else -> hashes.forEach {
                Text(
                    ReleaseIntegrityFormat.groupHex(it),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}

@Composable
private fun InfoDialog(title: String, body: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

private fun copy(context: Context, label: String, hex: String, confirmation: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, ReleaseIntegrityFormat.copyValue(hex)))
    // Android 13+ shows its own "copied" confirmation.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(context, confirmation, Toast.LENGTH_SHORT).show()
}

/** Reads the picked file (size-limited) and compares it with this device's values. Does I/O: call off the main thread. */
private fun checkManifestFile(context: Context, uri: Uri, integrity: ReleaseIntegrity): ManifestCheckResult {
    val bytes = try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            while (out.size() <= ReleaseManifestChecker.MAX_BYTES) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
            }
            out.toByteArray()
        }
    } catch (e: java.io.IOException) {
        null
    } catch (e: SecurityException) {
        null
    } ?: return ManifestCheckResult.Invalid(ManifestInvalid.UNREADABLE)
    return ReleaseManifestChecker.check(
        bytes, context.packageName, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE,
        integrity.apkSha256, integrity.signingCertSha256,
    )
}

@Composable
private fun ManifestResultText(result: ManifestCheckResult) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        when (result) {
            is ManifestCheckResult.Matches -> {
                Text(stringResource(R.string.integrity_manifest_matches), style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.integrity_manifest_matches_note), style = MaterialTheme.typography.bodySmall)
            }
            is ManifestCheckResult.Mismatch -> {
                Text(stringResource(R.string.integrity_manifest_mismatch), style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.error)
                result.problems.forEach {
                    Text("•  " + stringResource(it.labelRes()), style = MaterialTheme.typography.bodyMedium)
                }
            }
            is ManifestCheckResult.Invalid -> {
                Text(stringResource(R.string.integrity_manifest_invalid), style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.error)
                Text(stringResource(result.reason.labelRes()), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun ManifestProblem.labelRes(): Int = when (this) {
    ManifestProblem.PUBLISHER -> R.string.integrity_problem_publisher
    ManifestProblem.PACKAGE_ID -> R.string.integrity_problem_package
    ManifestProblem.VERSION -> R.string.integrity_problem_version
    ManifestProblem.APK_HASH -> R.string.integrity_problem_apk_hash
    ManifestProblem.CERTIFICATE -> R.string.integrity_problem_certificate
    ManifestProblem.APK_UNREADABLE -> R.string.integrity_problem_apk_unreadable
    ManifestProblem.CERTIFICATE_UNREADABLE -> R.string.integrity_problem_cert_unreadable
}

private fun ManifestInvalid.labelRes(): Int = when (this) {
    ManifestInvalid.TOO_LARGE -> R.string.integrity_invalid_too_large
    ManifestInvalid.NOT_JSON -> R.string.integrity_invalid_not_json
    ManifestInvalid.MISSING_FIELDS -> R.string.integrity_invalid_missing
    ManifestInvalid.BAD_HASH -> R.string.integrity_invalid_hash
    ManifestInvalid.UNREADABLE -> R.string.integrity_invalid_unreadable
}
