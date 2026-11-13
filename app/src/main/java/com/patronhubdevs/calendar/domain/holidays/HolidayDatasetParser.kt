package com.patronhubdevs.calendar.domain.holidays

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Maps parsed JSON to typed records. Rejects unknown fields, wrong types and calendar-invalid dates. */
internal object HolidayDatasetParser {
    private val DATE = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    private fun bad(msg: String): Nothing = throw DatasetRejection.Malformed(msg)

    private class Obj(val map: Map<String, Any?>, val path: String) {
        fun only(vararg keys: String): Obj {
            val extra = map.keys - keys.toSet()
            if (extra.isNotEmpty()) bad("unexpected field(s) ${extra.sorted()} at $path")
            return this
        }
        private fun raw(key: String): Any? {
            if (!map.containsKey(key)) bad("missing field '$key' at $path")
            return map[key]
        }
        fun str(key: String): String = raw(key) as? String ?: bad("'$key' at $path must be a string")
        fun strOrNull(key: String): String? = when (val v = raw(key)) {
            null -> null; is String -> v; else -> bad("'$key' at $path must be a string or null")
        }
        fun int(key: String): Int {
            val v = raw(key) as? Long ?: bad("'$key' at $path must be an integer")
            return if (v in Int.MIN_VALUE..Int.MAX_VALUE) v.toInt() else bad("'$key' at $path out of range")
        }
        fun obj(key: String): Obj = obj(raw(key), "$path/$key")
        fun objOrNull(key: String): Obj? = raw(key)?.let { obj(it, "$path/$key") }
        fun objs(key: String): List<Obj> =
            (raw(key) as? List<*> ?: bad("'$key' at $path must be an array")).mapIndexed { n, e -> obj(e, "$path/$key[$n]") }
        fun strs(key: String): List<String> =
            (raw(key) as? List<*> ?: bad("'$key' at $path must be an array")).map { it as? String ?: bad("'$key' at $path must hold strings") }
        fun date(key: String): LocalDate = parseDate(str(key), "$path/$key")
        fun dateOrNull(key: String): LocalDate? = strOrNull(key)?.let { parseDate(it, "$path/$key") }
        inline fun <reified E : Enum<E>> enum(key: String): E {
            val s = str(key)
            return enumValues<E>().firstOrNull { it.name == s } ?: bad("'$key' at $path has unknown value")
        }
        private companion object {
            fun obj(v: Any?, path: String): Obj {
                @Suppress("UNCHECKED_CAST")
                return Obj(v as? Map<String, Any?> ?: bad("$path must be an object"), path)
            }
        }
    }

    private fun parseDate(s: String, path: String): LocalDate {
        if (!DATE.matches(s)) bad("invalid date '$s' at $path")
        return try { LocalDate.parse(s) } catch (e: DateTimeParseException) { bad("invalid date '$s' at $path") }
    }

    fun parse(root: Any?): HolidayDataset {
        @Suppress("UNCHECKED_CAST")
        val top = Obj(root as? Map<String, Any?> ?: bad("document root must be an object"), "$")
        top.only("schemaVersion", "dataset", "release", "areas", "sources", "holidays")
        val ds = top.obj("dataset").only("id", "version", "publishedAt", "country", "timezone", "coverage")
        if (ds.str("id") != "ph-holidays" || ds.str("country") != "PH" || ds.str("timezone") != "Asia/Manila") bad("dataset identity mismatch")
        val cov = ds.obj("coverage").only("from", "to")
        val rel = top.obj("release").only("channel", "reviewedBy", "reviewedAt", "approvalsSha256", "keyId")
        val channel = Channel.values().firstOrNull { it.wire == rel.str("channel") } ?: bad("unknown release channel")

        return HolidayDataset(
            schemaVersion = top.int("schemaVersion"),
            meta = DatasetMeta(ds.str("version"), ds.str("publishedAt"), cov.date("from"), cov.date("to")),
            release = ReleaseInfo(channel, rel.strOrNull("reviewedBy"), rel.strOrNull("reviewedAt"), rel.strOrNull("approvalsSha256"), rel.str("keyId")),
            areas = top.objs("areas").map {
                it.only("id", "scope", "name", "filipinoName", "parentId")
                AreaRecord(it.str("id"), it.enum("scope"), it.str("name"), it.strOrNull("filipinoName"), it.strOrNull("parentId"))
            },
            sources = top.objs("sources").map {
                it.only("id", "type", "number", "series", "title", "issuingAuthority", "signedDate", "url", "retrievedAt", "sha256", "retrievalMethod")
                if (it.str("type") != "PROCLAMATION") bad("unsupported source type")
                SourceRecord(it.str("id"), it.str("number"), it.int("series"), it.str("title"), it.str("issuingAuthority"),
                    it.date("signedDate"), it.str("url"), it.str("retrievedAt"), it.str("sha256"), it.str("retrievalMethod"))
            },
            holidays = top.objs("holidays").map { h ->
                h.only("id", "date", "name", "filipinoName", "category", "scope", "areaIds", "proclamationNumber",
                    "sourceId", "verificationStatus", "lastVerifiedAt", "changes")
                HolidayRecord(
                    id = h.str("id"), date = h.date("date"), name = h.str("name"), filipinoName = h.strOrNull("filipinoName"),
                    category = h.enum("category"), scope = h.enum("scope"), areaIds = h.strs("areaIds"),
                    proclamationNumber = h.str("proclamationNumber"), sourceId = h.str("sourceId"),
                    status = h.enum("verificationStatus"), lastVerifiedAt = h.strOrNull("lastVerifiedAt"),
                    changes = h.objs("changes").map { c ->
                        c.only("type", "sourceId", "effectiveDate", "previous", "note")
                        ChangeRecord(c.enum("type"), c.str("sourceId"), c.dateOrNull("effectiveDate"),
                            c.objOrNull("previous")?.let { p ->
                                p.only("date", "name", "category")
                                PreviousValues(p.date("date"), p.str("name"), p.enum("category"))
                            }, c.strOrNull("note"))
                    },
                )
            },
        )
    }
}
