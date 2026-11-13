package com.patronhubdevs.calendar.domain.holidays

import java.time.LocalDate

data class ExistingHoliday(
    val id: String,
    val date: LocalDate,
    val name: String,
    val category: HolidayCategory,
    val status: VerificationStatus,
)

data class HistoryEntry(
    val holidayId: String,
    val changeType: ChangeType,
    val key: String,
    val previousJson: String?,
    val newJson: String,
    val datasetVersion: String,
)

data class ImportPlan(
    val addedHolidayIds: List<String>,
    val changedHolidayIds: List<String>,
    val unchangedCount: Int,
    val history: List<HistoryEntry>,
)

/**
 * Pure planning step: what an import will add, change and record in the audit trail.
 * Holidays missing from the new dataset are never deleted; history is only ever appended.
 */
object HolidayImportPlanner {

    fun historyKey(holidayId: String, type: ChangeType, sourceId: String, effectiveDate: LocalDate?): String =
        "$holidayId|$type|$sourceId|${effectiveDate ?: ""}"

    fun snapshot(h: HolidayRecord): Map<String, Any?> = mapOf(
        "id" to h.id, "date" to h.date.toString(), "name" to h.name, "category" to h.category.name,
        "scope" to h.scope.name, "areaIds" to h.areaIds, "proclamationNumber" to h.proclamationNumber,
        "sourceId" to h.sourceId, "status" to h.status.name,
    )

    fun plan(dataset: HolidayDataset, existing: Map<String, ExistingHoliday>, existingHistoryKeys: Set<String>): ImportPlan {
        val added = mutableListOf<String>()
        val changed = mutableListOf<String>()
        var unchanged = 0
        val history = mutableListOf<HistoryEntry>()
        val version = dataset.meta.version

        for (h in dataset.holidays) {
            val before = existing[h.id]
            val current = snapshot(h)
            var recorded = false
            for (c in h.changes) {
                val key = historyKey(h.id, c.type, c.sourceId, c.effectiveDate)
                if (key in existingHistoryKeys) continue
                val previous = c.previous?.let { mapOf("date" to it.date.toString(), "name" to it.name, "category" to it.category.name) }
                history += HistoryEntry(
                    holidayId = h.id, changeType = c.type, key = key,
                    previousJson = previous?.let(MiniJson::stringify),
                    newJson = MiniJson.stringify(mapOf(
                        "holiday" to current,
                        "change" to mapOf("type" to c.type.name, "sourceId" to c.sourceId,
                            "effectiveDate" to c.effectiveDate?.toString(), "note" to c.note),
                    )),
                    datasetVersion = version,
                )
                recorded = true
            }
            when {
                before == null -> added += h.id
                before.date != h.date || before.name != h.name || before.category != h.category || before.status != h.status -> {
                    changed += h.id
                    if (!recorded) { // changed without a declared change entry: still leave an audit trail
                        history += HistoryEntry(
                            holidayId = h.id, changeType = ChangeType.CORRECTED,
                            key = "${h.id}|DIFF|$version",
                            previousJson = MiniJson.stringify(mapOf(
                                "date" to before.date.toString(), "name" to before.name, "category" to before.category.name)),
                            newJson = MiniJson.stringify(mapOf("holiday" to current, "change" to mapOf("type" to "CORRECTED", "sourceId" to h.sourceId))),
                            datasetVersion = version,
                        )
                    }
                }
                else -> unchanged++
            }
        }
        return ImportPlan(added, changed, unchanged, history)
    }

    /** Rebuilds history keys from stored rows so cumulative datasets do not re-record old changes. */
    fun keyFromStoredRow(holidayId: String, changeType: String, newJson: String): String? = try {
        val change = ((MiniJson.parse(newJson.toByteArray(Charsets.UTF_8)) as? Map<*, *>)?.get("change") as? Map<*, *>)
        val source = change?.get("sourceId") as? String
        if (source == null) null
        else "$holidayId|$changeType|$source|${(change["effectiveDate"] as? String) ?: ""}"
    } catch (e: MiniJson.JsonException) {
        null
    }
}
