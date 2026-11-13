package com.patronhubdevs.calendar.domain.holidays

import com.patronhubdevs.calendar.testutil.Fixtures
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class HolidaySyncTest {
    private val t0 = Instant.parse("2026-11-01T00:00:00Z")
    private val t1 = Instant.parse("2026-11-11T00:00:00Z")

    private class Fetcher(var result: FetchResult) : HolidayDatasetFetcher {
        val seenEtags = mutableListOf<String?>()
        override suspend fun fetch(ifNoneMatch: String?, ifModifiedSince: String?): FetchResult { seenEtags += ifNoneMatch; return result }
    }

    private class Store(var state: SyncState) : SyncStateStore {
        override suspend fun load() = state
        override suspend fun recordAttempt(at: Instant, error: String?) { state = state.copy(lastAttemptAt = at, lastError = error) }
        override suspend fun recordSuccess(at: Instant, etag: String?, lastModified: String?) {
            state = state.copy(etag = etag, lastModified = lastModified, lastAttemptAt = at, lastSuccessAt = at, lastError = null)
        }
    }

    private class Installer(var answer: (TrustedDataset) -> InstallResult = { InstallResult.Installed(it.dataset.meta.version) }) : DatasetInstaller {
        val installed = mutableListOf<String>()
        override suspend fun install(trusted: TrustedDataset): InstallResult {
            installed += trusted.dataset.meta.version
            return answer(trusted)
        }
    }

    private val initial = SyncState("\"old-etag\"", "Mon, 01 Jan 2026", "2026.1", t0, t0, null)

    private fun fetched(name: String, etag: String? = "\"new-etag\"") =
        FetchResult.Fetched(Fixtures.bytes("$name.json"), Fixtures.signature(name), etag, null)

    private fun syncer(f: Fetcher, i: Installer, s: Store, channels: Set<Channel> = setOf(Channel.PRODUCTION)) =
        HolidaySyncer(f, DatasetVerifier(Fixtures.trustedKeys, channels), i, s) { t1 }

    @Test fun `a verified newer dataset is installed and the etag is remembered afterwards`() = runBlocking {
        val f = Fetcher(fetched("valid_amended_2026_2")); val i = Installer(); val s = Store(initial)
        assertEquals(SyncOutcome.Updated("2026.2"), syncer(f, i, s).sync())
        assertEquals(listOf("2026.2"), i.installed)
        assertEquals("\"new-etag\"", s.state.etag)
        assertEquals(t1, s.state.lastSuccessAt)
        assertNull(s.state.lastError)
        assertEquals(listOf<String?>("\"old-etag\""), f.seenEtags)         // the stored ETag was sent as If-None-Match
    }

    @Test fun `not modified means no install and a fresh last-checked time`() = runBlocking {
        val f = Fetcher(FetchResult.NotModified); val i = Installer(); val s = Store(initial)
        assertEquals(SyncOutcome.UpToDate, syncer(f, i, s).sync())
        assertTrue(i.installed.isEmpty())
        assertEquals("\"old-etag\"", s.state.etag)
        assertEquals(t1, s.state.lastSuccessAt)
    }

    @Test fun `network failure keeps the cache and the previous success time`() = runBlocking {
        for (kind in listOf(FailureKind.NETWORK, FailureKind.HTTP_ERROR, FailureKind.TOO_LARGE, FailureKind.INSECURE_URL)) {
            val i = Installer(); val s = Store(initial)
            assertEquals(SyncOutcome.Unavailable(kind), syncer(Fetcher(FetchResult.Failed(kind)), i, s).sync())
            assertTrue(i.installed.isEmpty())
            assertEquals(t0, s.state.lastSuccessAt)                           // offline: last good state is still the last success
            assertEquals("\"old-etag\"", s.state.etag)
            assertEquals(kind.name, s.state.lastError)
            assertEquals(t1, s.state.lastAttemptAt)
        }
    }

    @Test fun `an unconfigured endpoint is a quiet no-op`() = runBlocking {
        val i = Installer(); val s = Store(initial)
        assertEquals(SyncOutcome.NotConfigured, syncer(Fetcher(FetchResult.Failed(FailureKind.NOT_CONFIGURED)), i, s).sync())
        assertEquals(initial, s.state)
        assertTrue(i.installed.isEmpty())
    }

    @Test fun `invalid json tampering wrong key bad schema and bad dates never reach the installer`() = runBlocking {
        val bad = listOf(
            FetchResult.Fetched("not json at all".toByteArray(), Fixtures.signature("valid_production"), "\"x\"", null),
            FetchResult.Fetched(ByteArray(0), Fixtures.signature("valid_production"), "\"x\"", null),
            fetched("tampered"), fetched("wrong_key"), fetched("unsupported_schema"), fetched("invalid_date"),
            fetched("duplicate_id"), fetched("unknown_source"),
        )
        for (r in bad) {
            val i = Installer(); val s = Store(initial)
            val outcome = syncer(Fetcher(r), i, s).sync()
            assertTrue("$outcome", outcome is SyncOutcome.Rejected)
            assertTrue(i.installed.isEmpty())
            assertEquals("\"old-etag\"", s.state.etag)                         // a refused download is retried, not remembered
            assertEquals(t0, s.state.lastSuccessAt)
            assertNotNull(s.state.lastError)
        }
    }

    @Test fun `a development dataset is refused by a production build`() = runBlocking {
        val i = Installer(); val s = Store(initial)
        assertTrue(syncer(Fetcher(fetched("valid_dev")), i, s).sync() is SyncOutcome.Rejected)
        assertTrue(i.installed.isEmpty())
        assertTrue(syncer(Fetcher(fetched("valid_dev")), Installer(), Store(initial), setOf(Channel.PRODUCTION, Channel.DEV)).sync() is SyncOutcome.Updated)
    }

    @Test fun `installer rejection such as a downgrade does not store the etag`() = runBlocking {
        val i = Installer { InstallResult.Rejected("downgrade") }; val s = Store(initial)
        assertEquals(SyncOutcome.Rejected("downgrade"), syncer(Fetcher(fetched("valid_production")), i, s).sync())
        assertEquals("\"old-etag\"", s.state.etag)
        assertEquals("INSTALL_REJECTED", s.state.lastError)
    }

    @Test fun `already current is treated as up to date`() = runBlocking {
        val i = Installer { InstallResult.AlreadyCurrent("2026.1") }; val s = Store(initial)
        assertEquals(SyncOutcome.UpToDate, syncer(Fetcher(fetched("valid_production")), i, s).sync())
        assertEquals("\"new-etag\"", s.state.etag)
    }

    // ---- scheduling policy ----
    private val holidays2026 = Fixtures.holidays("valid_production")

    @Test fun `staleness is seven days`() {
        assertTrue(SyncPolicy.isStale(null, t1))
        assertFalse(SyncPolicy.isStale(t1.minusSeconds(6 * 86_400L), t1))
        assertTrue(SyncPolicy.isStale(t1.minusSeconds(7 * 86_400L), t1))
    }

    @Test fun `plan is weekly when the data is complete and fast when something official is due`() {
        val coverageTo = LocalDate.of(2027, 12, 31)
        // Nov 2026: both 2026 Eids present and 2027 proclaimed -> weekly.
        assertEquals(SyncPolicy.NORMAL_HOURS, SyncPolicy.plan(true, t1, t1, holidays2026, coverageTo, LocalDate.of(2026, 11, 11)).intervalHours)
        // Jan 2027: no 2027 Eid yet in the data -> daily until each is proclaimed.
        assertEquals(SyncPolicy.FAST_HOURS, SyncPolicy.plan(true, t1, t1, holidays2026, coverageTo, LocalDate.of(2027, 1, 15)).intervalHours)
        // Sept 2027 with data only to 2027: next year's proclamation is due -> daily.
        val d2027 = holidays2026.filter { it.date.year == 2027 } + holidays2026.filter { it.date == LocalDate.of(2026, 3, 20) }.map { it.copy(date = LocalDate.of(2027, 3, 10)) } +
            holidays2026.filter { it.date == LocalDate.of(2026, 5, 27) }.map { it.copy(date = LocalDate.of(2027, 5, 17)) }
        assertTrue(SyncPolicy.needsFastChecks(d2027, coverageTo, LocalDate.of(2027, 9, 1)))
        assertFalse(SyncPolicy.needsFastChecks(d2027, LocalDate.of(2028, 12, 31), LocalDate.of(2027, 9, 1)))
        // Early in the year, before August, a missing next-year proclamation alone is not urgent.
        assertFalse(SyncPolicy.needsFastChecks(holidays2026, LocalDate.of(2026, 12, 31), LocalDate.of(2026, 3, 1)))
    }

    @Test fun `plan runs now only when configured and stale and is disabled when unconfigured`() {
        val cov = LocalDate.of(2027, 12, 31); val today = LocalDate.of(2026, 11, 11)
        assertTrue(SyncPolicy.plan(true, null, t1, holidays2026, cov, today).runNow)
        assertTrue(SyncPolicy.plan(true, t1.minusSeconds(8 * 86_400L), t1, holidays2026, cov, today).runNow)
        assertFalse(SyncPolicy.plan(true, t1, t1, holidays2026, cov, today).runNow)
        val off = SyncPolicy.plan(false, null, t1, holidays2026, cov, today)
        assertFalse(off.enabled); assertFalse(off.runNow)
    }
}
