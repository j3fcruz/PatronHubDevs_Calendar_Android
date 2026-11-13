package com.patronhubdevs.calendar.domain.holidays

/** Dataset versions look like "2026.1"; ordering is numeric on (year, serial). */
data class DatasetVersion(val year: Int, val serial: Int) : Comparable<DatasetVersion> {
    override fun compareTo(other: DatasetVersion): Int =
        compareValuesBy(this, other, { it.year }, { it.serial })

    override fun toString() = "$year.$serial"

    companion object {
        private val FORMAT = Regex("^(\\d{4})\\.(\\d{1,4})$")
        fun parseOrNull(s: String): DatasetVersion? =
            FORMAT.matchEntire(s)?.let { DatasetVersion(it.groupValues[1].toInt(), it.groupValues[2].toInt()) }
    }
}

sealed interface VersionDecision {
    data object Install : VersionDecision
    data object AlreadyCurrent : VersionDecision
    data class Downgrade(val installed: String) : VersionDecision
}

object DatasetVersioning {
    /** A development dataset may never replace an installed production dataset. */
    fun channelMayReplace(installedChannel: String?, candidate: Channel): Boolean =
        !(installedChannel == Channel.PRODUCTION.wire && candidate == Channel.DEV)

    /** Replay and downgrade protection: only a strictly newer dataset may replace the installed one. */
    fun decide(installed: String?, candidate: String): VersionDecision {
        val cand = DatasetVersion.parseOrNull(candidate) ?: return VersionDecision.Downgrade(installed ?: "none")
        val inst = installed?.let { DatasetVersion.parseOrNull(it) } ?: return VersionDecision.Install
        return when {
            cand > inst -> VersionDecision.Install
            cand == inst -> VersionDecision.AlreadyCurrent
            else -> VersionDecision.Downgrade(installed)
        }
    }
}
