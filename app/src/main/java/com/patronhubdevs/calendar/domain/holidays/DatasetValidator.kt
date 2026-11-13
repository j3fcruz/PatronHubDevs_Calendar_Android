package com.patronhubdevs.calendar.domain.holidays

/** Semantic rules mirroring the Python validator. An empty result means the dataset is consistent. */
object DatasetValidator {
    private val VERSION = Regex("^\\d{4}\\.\\d{1,4}$")
    private val HOLIDAY_ID = Regex("^ph-[a-z0-9-]{3,100}$")
    private val SOURCE_ID = Regex("^[a-z0-9][a-z0-9-]{0,80}$")
    private val AREA_ID = Regex("^[A-Z0-9][A-Z0-9-]{0,40}$")
    private val SHA256 = Regex("^[0-9a-f]{64}$")
    private val NUMBER = Regex("^\\d{1,5}$")
    private val TIMESTAMP = Regex("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z$")
    private val KEY_ID = Regex("^[0-9a-f]{16}$")
    private val HTTPS_URL = Regex("^https://[A-Za-z0-9.-]+/\\S*$")

    fun validate(ds: HolidayDataset): List<String> {
        val errors = mutableListOf<String>()
        if (!VERSION.matches(ds.meta.version)) errors += "dataset.version must look like YYYY.N"
        if (!TIMESTAMP.matches(ds.meta.publishedAt)) errors += "dataset.publishedAt must be a UTC timestamp"
        if (ds.meta.coverageTo.isBefore(ds.meta.coverageFrom)) errors += "coverage: inverted range"
        if (!KEY_ID.matches(ds.release.keyId)) errors += "release.keyId malformed"
        if (ds.release.channel == Channel.PRODUCTION &&
            (ds.release.reviewedBy.isNullOrBlank() || ds.release.reviewedAt == null || ds.release.approvalsSha256 == null)
        ) errors += "release: production channel requires reviewedBy, reviewedAt and approvalsSha256"
        if (ds.release.approvalsSha256 != null && !SHA256.matches(ds.release.approvalsSha256)) errors += "release.approvalsSha256 malformed"

        val areas = HashMap<String, AreaRecord>()
        for (a in ds.areas) {
            if (!AREA_ID.matches(a.id)) errors += "area ${a.id}: malformed id"
            if (areas.put(a.id, a) != null) errors += "duplicate area id ${a.id}"
        }
        for (a in ds.areas) if (a.parentId != null && a.parentId !in areas) errors += "area ${a.id}: unknown parent ${a.parentId}"

        val sources = HashMap<String, SourceRecord>()
        for (s in ds.sources) {
            if (!SOURCE_ID.matches(s.id)) errors += "source ${s.id}: malformed id"
            if (sources.put(s.id, s) != null) errors += "duplicate source id ${s.id}"
            if (!NUMBER.matches(s.number)) errors += "source ${s.id}: malformed number"
            if (!HTTPS_URL.matches(s.url)) errors += "source ${s.id}: url must be https"
            if (!SHA256.matches(s.sha256)) errors += "source ${s.id}: sha256 malformed"
            if (!TIMESTAMP.matches(s.retrievedAt)) errors += "source ${s.id}: retrievedAt malformed"
            if (s.series != s.signedDate.year) errors += "source ${s.id}: series does not match signedDate"
        }

        val ids = HashSet<String>()
        val live = HashMap<Triple<String, String, List<String>>, HolidayRecord>()
        for (h in ds.holidays) {
            if (!HOLIDAY_ID.matches(h.id)) errors += "${h.id}: malformed id"
            if (!ids.add(h.id)) errors += "${h.id}: duplicate holiday id"
            if (h.date.isBefore(ds.meta.coverageFrom) || h.date.isAfter(ds.meta.coverageTo)) errors += "${h.id}: date outside dataset coverage"
            if (h.name.isBlank()) errors += "${h.id}: empty name"
            if (!NUMBER.matches(h.proclamationNumber)) errors += "${h.id}: malformed proclamationNumber"
            val src = sources[h.sourceId]
            if (src == null) errors += "${h.id}: unknown source ${h.sourceId}"
            else if (src.number != h.proclamationNumber && h.changes.lastOrNull()?.sourceId == h.sourceId) {
                errors += "${h.id}: proclamationNumber ${h.proclamationNumber} does not match source ${src.number}"
            }
            if (h.changes.isEmpty()) errors += "${h.id}: needs at least one change entry"
            else {
                if (h.changes.first().type != ChangeType.ADDED) errors += "${h.id}: first change must be ADDED"
                if ((h.status == VerificationStatus.CANCELLED) != (h.changes.last().type == ChangeType.CANCELLED)) errors += "${h.id}: CANCELLED status and last change type disagree"
                if (h.status == VerificationStatus.OFFICIAL && h.changes.any { it.type != ChangeType.ADDED }) errors += "${h.id}: amended record cannot be OFFICIAL"
            }
            for (c in h.changes) if (c.sourceId !in sources) errors += "${h.id}: change references unknown source ${c.sourceId}"
            if (h.status == VerificationStatus.OFFICIAL && h.lastVerifiedAt == null) errors += "${h.id}: OFFICIAL record needs lastVerifiedAt"
            if (h.lastVerifiedAt != null && !TIMESTAMP.matches(h.lastVerifiedAt)) errors += "${h.id}: lastVerifiedAt malformed"

            if (h.areaIds.isEmpty() || h.areaIds.toSet().size != h.areaIds.size) errors += "${h.id}: areaIds must be non-empty and unique"
            for (aid in h.areaIds) {
                val a = areas[aid]
                if (a == null) errors += "${h.id}: unknown area $aid"
                else if (a.scope != h.scope) errors += "${h.id}: scope ${h.scope} does not match area $aid (${a.scope})"
            }
            if (h.scope == GeographicScope.NATIONAL && h.areaIds != listOf("PH")) errors += "${h.id}: national holiday must apply to area PH only"
            if (h.scope != GeographicScope.NATIONAL && "PH" in h.areaIds) errors += "${h.id}: non-national holiday must not apply to PH"

            if (h.status != VerificationStatus.CANCELLED) {
                val key = Triple(h.date.toString(), h.name.trim().lowercase(), h.areaIds.sorted())
                val other = live[key]
                if (other != null) {
                    val kind = if (other.category != h.category) "conflicting classification" else "duplicate record"
                    errors += "${h.id}: $kind with ${other.id} (same date, name and area)"
                } else live[key] = h
            }
        }
        return errors
    }
}
