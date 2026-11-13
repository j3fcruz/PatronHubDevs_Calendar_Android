package com.patronhubdevs.calendar.domain.holidays

import com.patronhubdevs.calendar.testutil.Fixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ImportPlanningTest {
    private fun existingFrom(ds: HolidayDataset) =
        ds.holidays.associate { it.id to ExistingHoliday(it.id, it.date, it.name, it.category, it.status) }

    @Test fun `version rules block replay and downgrade`() {
        assertEquals(VersionDecision.Install, DatasetVersioning.decide(null, "2026.1"))
        assertEquals(VersionDecision.Install, DatasetVersioning.decide("2026.1", "2026.2"))
        assertEquals(VersionDecision.Install, DatasetVersioning.decide("2026.9", "2026.10"))
        assertEquals(VersionDecision.AlreadyCurrent, DatasetVersioning.decide("2026.1", "2026.1"))
        assertEquals(VersionDecision.Downgrade("2026.3"), DatasetVersioning.decide("2026.3", "2026.2"))
        assertEquals(VersionDecision.Downgrade("2027.1"), DatasetVersioning.decide("2027.1", "2026.99"))
        assertTrue(DatasetVersioning.decide("2026.1", "garbage") is VersionDecision.Downgrade)
    }

    @Test fun `a development dataset may never replace an installed production dataset`() {
        assertFalse(DatasetVersioning.channelMayReplace("production", Channel.DEV))
        assertTrue(DatasetVersioning.channelMayReplace("production", Channel.PRODUCTION))
        assertTrue(DatasetVersioning.channelMayReplace("dev", Channel.PRODUCTION))
        assertTrue(DatasetVersioning.channelMayReplace(null, Channel.DEV))
    }

    @Test fun `first import adds everything and records an ADDED history entry per holiday`() {
        val ds = Fixtures.verified("valid_production").dataset
        val plan = HolidayImportPlanner.plan(ds, emptyMap(), emptySet())
        assertEquals(36, plan.addedHolidayIds.size)
        assertEquals(36, plan.history.size)
        assertTrue(plan.history.all { it.changeType == ChangeType.ADDED && it.datasetVersion == "2026.1" })
    }

    @Test fun `re-planning the same dataset records nothing new`() {
        val ds = Fixtures.verified("valid_production").dataset
        val first = HolidayImportPlanner.plan(ds, emptyMap(), emptySet())
        val again = HolidayImportPlanner.plan(ds, existingFrom(ds), first.history.map { it.key }.toSet())
        assertTrue(again.addedHolidayIds.isEmpty() && again.changedHolidayIds.isEmpty() && again.history.isEmpty())
        assertEquals(36, again.unchangedCount)
    }

    @Test fun `amendment and cancellation are recorded with the previous values and history is preserved`() {
        val v1 = Fixtures.verified("valid_production").dataset
        val v2 = Fixtures.verified("valid_amended_2026_2").dataset
        val keys = HolidayImportPlanner.plan(v1, emptyMap(), emptySet()).history.map { it.key }.toSet()
        val plan = HolidayImportPlanner.plan(v2, existingFrom(v1), keys)

        assertEquals(setOf("ph-2026-03-20-eidl-fitr", "ph-2026-05-27-eidl-adha"), plan.changedHolidayIds.toSet())
        assertTrue(plan.addedHolidayIds.isEmpty())
        val corrected = plan.history.single { it.changeType == ChangeType.CORRECTED }
        val cancelled = plan.history.single { it.changeType == ChangeType.CANCELLED }
        assertTrue(corrected.previousJson!!.contains("2026-03-20"))
        assertTrue(corrected.newJson.contains("2026-03-21"))
        assertTrue(cancelled.previousJson!!.contains("2026-05-27") && cancelled.newJson.contains("CANCELLED"))
        assertEquals("2026.2", corrected.datasetVersion)
        assertEquals(2, plan.history.size) // the 36 original ADDED rows are not duplicated
    }

    @Test fun `a changed record without a declared change still leaves an audit entry`() {
        val ds = Fixtures.verified("valid_production").dataset
        val victim = ds.holidays.first()
        val stale = existingFrom(ds) + (victim.id to ExistingHoliday(victim.id, victim.date.plusDays(1), victim.name, victim.category, victim.status))
        val keys = HolidayImportPlanner.plan(ds, emptyMap(), emptySet()).history.map { it.key }.toSet()
        val plan = HolidayImportPlanner.plan(ds, stale, keys)
        assertEquals(listOf(victim.id), plan.changedHolidayIds)
        assertEquals(ChangeType.CORRECTED, plan.history.single().changeType)
        assertTrue(plan.history.single().previousJson!!.contains(victim.date.plusDays(1).toString()))
    }

    @Test fun `history keys can be rebuilt from stored rows`() {
        val ds = Fixtures.verified("valid_production").dataset
        val entry = HolidayImportPlanner.plan(ds, emptyMap(), emptySet()).history.first()
        assertEquals(entry.key, HolidayImportPlanner.keyFromStoredRow(entry.holidayId, entry.changeType.name, entry.newJson))
        assertEquals(null, HolidayImportPlanner.keyFromStoredRow("x", "ADDED", "not json"))
    }

    @Test fun `filters by year category and regional scope`() {
        val ds = Fixtures.verified("valid_regional").dataset
        val areaNames = ds.areas.associate { it.id to it.name }
        val all = ds.holidays.map {
            Holiday(it.id, it.date, it.name, it.filipinoName, it.category, it.scope, it.areaIds,
                it.areaIds.mapNotNull(areaNames::get), it.proclamationNumber, it.status, null)
        }
        assertEquals(listOf(2026, 2027), HolidayFilters.years(all))
        assertTrue(HolidayFilters.hasRegional(all))
        assertTrue(HolidayFilters.apply(all, HolidayFilter(year = 2027)).all { it.date.year == 2027 })
        val reg = HolidayFilters.apply(all, HolidayFilter(areaId = "PH-FIXTURE"))
        assertEquals(1, reg.size)
        assertFalse(HolidayFilters.apply(all, HolidayFilter(nationalOnly = true)).any { it.scope != GeographicScope.NATIONAL })
        val reg2026 = HolidayFilters.apply(all, HolidayFilter(year = 2026, categories = setOf(HolidayCategory.REGULAR)))
        assertEquals(setOf(HolidayCategory.REGULAR), reg2026.map { it.category }.toSet())
        assertEquals(reg2026.map { it.date }, reg2026.map { it.date }.sorted())
        assertEquals(LocalDate.of(2026, 1, 1), reg2026.first().date)
    }
}
