package com.patronhubdevs.calendar.data.holidays

import com.patronhubdevs.calendar.BuildConfig
import com.patronhubdevs.calendar.domain.holidays.FailureKind
import com.patronhubdevs.calendar.domain.holidays.FetchResult
import com.patronhubdevs.calendar.domain.holidays.HolidayDatasetFetcher
import com.patronhubdevs.calendar.domain.holidays.DatasetVerifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Downloads `<base>/dataset.json` (conditional GET with ETag / Last-Modified) and `<base>/dataset.sig`.
 * HTTPS only. Nothing personal is sent: no identifiers, no API keys; the content is NOT interpreted here
 * (the signature check happens afterwards in the verifier).
 */
@Singleton
class HttpsHolidayFetcher @Inject constructor() : HolidayDatasetFetcher {
    private val base = BuildConfig.HOLIDAY_DATASET_BASE_URL.trim().trimEnd('/')

    val isConfigured: Boolean get() = base.isNotEmpty()

    override suspend fun fetch(ifNoneMatch: String?, ifModifiedSince: String?): FetchResult = withContext(Dispatchers.IO) {
        if (base.isEmpty()) return@withContext FetchResult.Failed(FailureKind.NOT_CONFIGURED)
        if (!base.startsWith("https://")) return@withContext FetchResult.Failed(FailureKind.INSECURE_URL)
        try {
            val conn = open("$base/dataset.json")
            ifNoneMatch?.let { conn.setRequestProperty("If-None-Match", it) }
            ifModifiedSince?.let { conn.setRequestProperty("If-Modified-Since", it) }
            try {
                when (conn.responseCode) {
                    HttpURLConnection.HTTP_NOT_MODIFIED -> FetchResult.NotModified
                    HttpURLConnection.HTTP_OK -> {
                        if (conn.url.protocol != "https") return@withContext FetchResult.Failed(FailureKind.INSECURE_URL)
                        val body = readLimited(conn.inputStream, DatasetVerifier.MAX_BYTES)
                            ?: return@withContext FetchResult.Failed(FailureKind.TOO_LARGE)
                        val sig = fetchSignature("$base/dataset.sig")
                            ?: return@withContext FetchResult.Failed(FailureKind.HTTP_ERROR)
                        FetchResult.Fetched(body, sig, conn.getHeaderField("ETag"), conn.getHeaderField("Last-Modified"))
                    }
                    else -> FetchResult.Failed(FailureKind.HTTP_ERROR)
                }
            } finally {
                conn.disconnect()
            }
        } catch (e: IOException) {
            FetchResult.Failed(FailureKind.NETWORK)
        }
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json, text/plain")
            setRequestProperty("User-Agent", "PatronHubDevsCalendar/${BuildConfig.VERSION_NAME}")
        }

    private fun fetchSignature(url: String): String? {
        val conn = open(url)
        return try {
            if (conn.responseCode != HttpURLConnection.HTTP_OK || conn.url.protocol != "https") null
            else readLimited(conn.inputStream, 1_024)?.toString(Charsets.US_ASCII)
        } finally {
            conn.disconnect()
        }
    }

    /** Reads at most [limit] bytes; returns null if the stream is larger. */
    private fun readLimited(stream: InputStream, limit: Int): ByteArray? = stream.use { input ->
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            if (out.size() + n > limit) return null
            out.write(buffer, 0, n)
        }
        out.toByteArray()
    }
}
