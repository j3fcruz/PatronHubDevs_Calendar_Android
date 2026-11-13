package com.patronhubdevs.calendar.domain.holidays

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MiniJsonTest {
    private fun parse(s: String) = MiniJson.parse(s.toByteArray(Charsets.UTF_8))
    private fun rejects(s: String): Boolean = try { parse(s); false } catch (e: MiniJson.JsonException) { true }

    @Test fun `parses objects arrays strings numbers and literals`() {
        val v = parse("""{"a":[1,-2,true,false,null],"b":"x\n\u00e9\"","c":{}}""") as Map<*, *>
        assertEquals(listOf(1L, -2L, true, false, null), v["a"])
        assertEquals("x\n\u00e9\"", v["b"])
        assertEquals(emptyMap<String, Any?>(), v["c"])
    }

    @Test fun `rejects duplicate keys trailing commas comments and trailing data`() {
        assertTrue(rejects("""{"a":1,"a":2}"""))
        assertTrue(rejects("""{"a":1,}"""))
        assertTrue(rejects("[1,2,]"))
        assertTrue(rejects("""{"a":1} // c"""))
        assertTrue(rejects("""{"a":1} x"""))
        assertTrue(rejects(""))
    }

    @Test fun `rejects fractions exponents leading zeros and unterminated input`() {
        assertTrue(rejects("1.5")); assertTrue(rejects("1e3")); assertTrue(rejects("01"))
        assertTrue(rejects("\"abc")); assertTrue(rejects("{\"a\""))
        assertTrue(rejects("\"\\q\"")); assertTrue(rejects("\"tab\there\""))
    }

    @Test fun `rejects excessive nesting`() {
        assertTrue(rejects("[".repeat(100) + "]".repeat(100)))
    }

    @Test fun `rejects invalid utf8`() {
        val bad = byteArrayOf('"'.code.toByte(), 0xC3.toByte(), '"'.code.toByte())
        assertTrue(try { MiniJson.parse(bad); false } catch (e: MiniJson.JsonException) { true })
    }

    @Test fun `stringify sorts keys and round trips`() {
        val s = MiniJson.stringify(mapOf("b" to 1L, "a" to listOf("x", null, true)))
        assertEquals("""{"a":["x",null,true],"b":1}""", s)
        assertEquals(parse(s), parse(MiniJson.stringify(parse(s))))
    }
}
