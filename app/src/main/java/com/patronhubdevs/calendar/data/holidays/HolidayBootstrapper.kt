package com.patronhubdevs.calendar.data.holidays

import android.content.Context
import android.util.Log
import com.patronhubdevs.calendar.domain.holidays.DatasetRejection
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton

sealed interface BootstrapResult {
    data object NoBundledDataset : BootstrapResult
    data class Completed(val result: ImportResult) : BootstrapResult
    data class Refused(val reason: String) : BootstrapResult
}

/**
 * Installs the dataset bundled in the APK assets (holidays/dataset.json, dataset.sig, public_key.txt)
 * through the full trust gate. Release builds accept only the production channel; debug builds also
 * accept the development channel so the UI can be exercised before a reviewed release exists.
 */
@Singleton
class HolidayBootstrapper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val importer: HolidayImporter,
    private val verifierFactory: HolidayVerifierFactory,
) {
    suspend fun installBundledDataset(): BootstrapResult {
        return try {
            val dataset = read("$DIR/dataset.json") ?: return BootstrapResult.NoBundledDataset
            val signature = read("$DIR/dataset.sig") ?: return BootstrapResult.Refused("signature file missing")
            val verifier = verifierFactory.create() ?: return BootstrapResult.Refused("trusted key file missing")
            val trusted = verifier.verify(dataset, String(signature, Charsets.US_ASCII))
            BootstrapResult.Completed(importer.import(trusted)).also { Log.i(TAG, "bundled dataset: ${it.result}") }
        } catch (e: CancellationException) {
            throw e
        } catch (e: DatasetRejection) {
            Log.w(TAG, "bundled dataset refused: ${e.message}")
            BootstrapResult.Refused(e.message ?: "refused")
        } catch (e: Exception) {
            Log.w(TAG, "bundled dataset could not be installed (${e::class.simpleName})")
            BootstrapResult.Refused(e::class.simpleName ?: "error")
        }
    }

    private fun read(path: String): ByteArray? = try {
        context.assets.open(path).use { it.readBytes() }
    } catch (e: FileNotFoundException) {
        null
    }

    private companion object {
        const val DIR = "holidays"
        const val TAG = "HolidayBootstrap"
    }
}
