package com.patronhubdevs.calendar.domain.holidays

import com.patronhubdevs.calendar.testutil.Fixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DatasetVerifierTest {
    private fun rejection(name: String, vararg channels: Channel = arrayOf(Channel.PRODUCTION)): DatasetRejection? = try {
        Fixtures.verified(name, *channels); null
    } catch (e: DatasetRejection) { e }

    @Test fun `valid python-signed production dataset is accepted`() {
        val t = Fixtures.verified("valid_production")
        assertEquals("2026.1", t.dataset.meta.version)
        assertEquals(36, t.dataset.holidays.size)
        assertEquals(Channel.PRODUCTION, t.dataset.release.channel)
        assertEquals("Fixture Reviewer", t.dataset.release.reviewedBy)
        assertEquals(64, t.sha256.length)
        assertEquals(t.dataset.release.keyId, t.signingKeyId)
    }

    @Test fun `every record traces to a source with an https url and a hash`() {
        val ds = Fixtures.verified("valid_production").dataset
        val sources = ds.sources.associateBy { it.id }
        for (h in ds.holidays) {
            val s = sources.getValue(h.sourceId)
            assertTrue(s.url.startsWith("https://")); assertEquals(64, s.sha256.length)
            assertEquals(s.number, h.proclamationNumber)
        }
    }

    @Test fun `known holidays carry the right classification`() {
        val byDate = Fixtures.verified("valid_production").dataset.holidays.associateBy { it.date.toString() + it.name }
        assertEquals(HolidayCategory.REGULAR, byDate.getValue("2026-03-20Eid'l Fitr").category)
        assertEquals(HolidayCategory.SPECIAL_WORKING, byDate.getValue("2027-02-25EDSA People Power Revolution Anniversary").category)
        assertEquals(HolidayCategory.ADDITIONAL_SPECIAL_NON_WORKING, byDate.getValue("2026-02-17Chinese New Year").category)
    }

    @Test fun `conflicted 2027 records and guessed 2027 islamic holidays are absent`() {
        val dates = Fixtures.verified("valid_production").dataset.holidays.map { it.date.toString() }.toSet()
        assertTrue(dates.intersect(setOf("2027-02-06", "2027-03-27", "2027-11-02", "2027-12-24")).isEmpty())
        assertFalse(Fixtures.verified("valid_production").dataset.holidays.any { it.date.year == 2027 && it.name.startsWith("Eid") })
    }

    @Test fun `dev channel is refused by a production-only build and accepted when allowed`() {
        assertTrue(rejection("valid_dev") is DatasetRejection.ChannelNotAllowed)
        assertEquals(null, rejection("valid_dev", Channel.PRODUCTION, Channel.DEV))
    }

    @Test fun `signature from a different key is rejected`() {
        assertTrue(rejection("wrong_key") is DatasetRejection.InvalidSignature)
    }

    @Test fun `tampered dataset is rejected before it is interpreted`() {
        assertTrue(rejection("tampered") is DatasetRejection.InvalidSignature)
        val flipped = Fixtures.bytes("valid_production.json").also { it[it.size / 2] = (it[it.size / 2].toInt() xor 1).toByte() }
        assertTrue(try { Fixtures.verifier().verify(flipped, Fixtures.signature("valid_production")); false } catch (e: DatasetRejection.InvalidSignature) { true })
    }

    @Test fun `malformed or truncated signature text is rejected`() {
        for (bad in listOf("", "not base64!!", "AAAA", Fixtures.signature("valid_production").dropLast(8))) {
            val r = try { Fixtures.verifier().verify(Fixtures.bytes("valid_production.json"), bad); null } catch (e: DatasetRejection) { e }
            assertNotNull("signature '$bad'", r)
            assertTrue(r is DatasetRejection.MalformedSignature || r is DatasetRejection.InvalidSignature)
        }
    }

    @Test fun `no trusted keys means nothing is accepted`() {
        val v = DatasetVerifier(emptyMap(), setOf(Channel.PRODUCTION))
        assertTrue(try { v.verify(Fixtures.bytes("valid_production.json"), Fixtures.signature("valid_production")); false } catch (e: DatasetRejection.InvalidSignature) { true })
    }

    @Test fun `unsupported schema version is rejected even when correctly signed`() {
        val r = rejection("unsupported_schema")
        assertTrue(r is DatasetRejection.UnsupportedSchema && r.found == 2L)
    }

    @Test fun `calendar invalid date is rejected`() {
        val r = rejection("invalid_date")
        assertTrue(r is DatasetRejection.Malformed && r.message!!.contains("invalid date"))
    }

    @Test fun `duplicate holiday id is rejected`() {
        val r = rejection("duplicate_id") as DatasetRejection.Invalid
        assertTrue(r.errors.any { it.contains("duplicate holiday id") })
    }

    @Test fun `unknown source reference is rejected`() {
        val r = rejection("unknown_source") as DatasetRejection.Invalid
        assertTrue(r.errors.any { it.contains("unknown source") })
    }

    @Test fun `national holiday that lists a regional area is rejected`() {
        assertTrue(rejection("non_national_in_national") is DatasetRejection.Invalid)
    }

    @Test fun `regional scope is accepted only with a matching regional area`() {
        val ds = Fixtures.verified("valid_regional").dataset
        val regional = ds.holidays.single { it.scope == GeographicScope.REGIONAL }
        assertEquals(listOf("PH-FIXTURE"), regional.areaIds)
        assertTrue(ds.holidays.filter { it.scope == GeographicScope.NATIONAL }.all { it.areaIds == listOf("PH") })
    }

    @Test fun `oversized dataset is refused`() {
        val big = ByteArray(DatasetVerifier.MAX_BYTES + 1)
        assertTrue(try { Fixtures.verifier().verify(big, Fixtures.signature("valid_production")); false } catch (e: DatasetRejection.TooLarge) { true })
    }

    @Test fun `trusted key parsing rejects an id that does not match its key`() {
        val line = String(Fixtures.bytes("public_key.txt")).trim().split(" ")
        val tampered = "0000000000000000 ${line[1]}"
        assertTrue(try { TrustedKeys.parse(tampered); false } catch (e: IllegalArgumentException) { true })
    }
}
