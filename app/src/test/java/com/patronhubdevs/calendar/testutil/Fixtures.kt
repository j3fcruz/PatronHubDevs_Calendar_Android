package com.patronhubdevs.calendar.testutil

import com.patronhubdevs.calendar.domain.holidays.Channel
import com.patronhubdevs.calendar.domain.holidays.DatasetVerifier
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.TrustedDataset
import com.patronhubdevs.calendar.domain.holidays.TrustedKeys

/** Datasets and signatures produced by holiday-tools/scripts/make_test_fixtures.py (a different language and crypto library). */
object Fixtures {
    fun bytes(name: String): ByteArray =
        (Fixtures::class.java.getResourceAsStream("/holiday/$name") ?: error("missing fixture $name")).use { it.readBytes() }

    fun signature(name: String): String = String(bytes("$name.sig"), Charsets.US_ASCII)

    val trustedKeys: Map<String, ByteArray> by lazy { TrustedKeys.parse(String(bytes("public_key.txt"), Charsets.UTF_8)) }

    fun verifier(vararg channels: Channel = arrayOf(Channel.PRODUCTION)) = DatasetVerifier(trustedKeys, channels.toSet())

    fun verified(name: String, vararg channels: Channel = arrayOf(Channel.PRODUCTION)): TrustedDataset =
        verifier(*channels).verify(bytes("$name.json"), signature(name))

    /** The fixture dataset as UI-level [Holiday] objects (no source join needed for these tests). */
    fun holidays(name: String, vararg channels: Channel = arrayOf(Channel.PRODUCTION)): List<Holiday> {
        val ds = verified(name, *channels).dataset
        val areaNames = ds.areas.associate { it.id to it.name }
        return ds.holidays.map {
            Holiday(it.id, it.date, it.name, it.filipinoName, it.category, it.scope, it.areaIds,
                it.areaIds.mapNotNull(areaNames::get), it.proclamationNumber, it.status, null)
        }
    }
}
