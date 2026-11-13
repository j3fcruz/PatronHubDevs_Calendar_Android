package com.patronhubdevs.calendar.domain.holidays

import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

/**
 * Small strict JSON reader/writer (RFC 8259) with no dependencies. Strict on purpose: no comments,
 * no trailing commas, no duplicate keys, bounded depth, integers only. Unknown content is rejected
 * rather than guessed at.
 */
object MiniJson {
    class JsonException(message: String) : Exception(message)

    private const val MAX_DEPTH = 24

    fun parse(bytes: ByteArray): Any? {
        val text = try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes)).toString()
        } catch (e: java.nio.charset.CharacterCodingException) {
            throw JsonException("invalid UTF-8")
        }
        return Reader(text).parseDocument()
    }

    private class Reader(private val s: String) {
        private var i = 0

        fun parseDocument(): Any? {
            skipWs()
            val v = value(0)
            skipWs()
            if (i != s.length) fail("trailing characters")
            return v
        }

        private fun fail(msg: String): Nothing = throw JsonException("$msg at offset $i")

        private fun skipWs() {
            while (i < s.length && (s[i] == ' ' || s[i] == '\t' || s[i] == '\n' || s[i] == '\r')) i++
        }

        private fun value(depth: Int): Any? {
            if (depth > MAX_DEPTH) fail("nesting too deep")
            if (i >= s.length) fail("unexpected end")
            return when (s[i]) {
                '{' -> obj(depth)
                '[' -> arr(depth)
                '"' -> str()
                't' -> literal("true", true)
                'f' -> literal("false", false)
                'n' -> literal("null", null)
                else -> num()
            }
        }

        private fun literal(word: String, v: Any?): Any? {
            if (!s.startsWith(word, i)) fail("invalid literal")
            i += word.length
            return v
        }

        private fun obj(depth: Int): Map<String, Any?> {
            i++ // {
            val map = LinkedHashMap<String, Any?>()
            skipWs()
            if (peek() == '}') { i++; return map }
            while (true) {
                skipWs()
                if (peek() != '"') fail("object key must be a string")
                val key = str()
                if (map.containsKey(key)) fail("duplicate key '$key'")
                skipWs()
                if (peek() != ':') fail("expected ':'")
                i++
                skipWs()
                map[key] = value(depth + 1)
                skipWs()
                when (peek()) {
                    ',' -> i++
                    '}' -> { i++; return map }
                    else -> fail("expected ',' or '}'")
                }
            }
        }

        private fun arr(depth: Int): List<Any?> {
            i++ // [
            val list = ArrayList<Any?>()
            skipWs()
            if (peek() == ']') { i++; return list }
            while (true) {
                skipWs()
                list.add(value(depth + 1))
                skipWs()
                when (peek()) {
                    ',' -> i++
                    ']' -> { i++; return list }
                    else -> fail("expected ',' or ']'")
                }
            }
        }

        private fun peek(): Char = if (i < s.length) s[i] else fail("unexpected end")

        private fun str(): String {
            i++ // opening quote
            val sb = StringBuilder()
            while (true) {
                if (i >= s.length) fail("unterminated string")
                val c = s[i++]
                when {
                    c == '"' -> return sb.toString()
                    c < ' ' -> fail("control character in string")
                    c == '\\' -> {
                        if (i >= s.length) fail("bad escape")
                        when (val e = s[i++]) {
                            '"' -> sb.append('"'); '\\' -> sb.append('\\'); '/' -> sb.append('/')
                            'b' -> sb.append('\b'); 'f' -> sb.append('\u000C'); 'n' -> sb.append('\n')
                            'r' -> sb.append('\r'); 't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 > s.length) fail("bad \\u escape")
                                val hex = s.substring(i, i + 4)
                                if (!hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) fail("bad \\u escape")
                                sb.append(hex.toInt(16).toChar()); i += 4
                            }
                            else -> fail("bad escape '\\$e'")
                        }
                    }
                    else -> sb.append(c)
                }
            }
        }

        private fun num(): Long {
            val start = i
            if (peek() == '-') i++
            if (i >= s.length || s[i] !in '0'..'9') fail("invalid value")
            if (s[i] == '0') i++ else while (i < s.length && s[i] in '0'..'9') i++
            if (i < s.length && (s[i] == '.' || s[i] == 'e' || s[i] == 'E')) fail("only integers are supported")
            return s.substring(start, i).toLongOrNull() ?: fail("integer out of range")
        }
    }

    /** Deterministic writer (sorted keys, no whitespace) used for history snapshots. */
    fun stringify(v: Any?): String = StringBuilder().also { write(it, v) }.toString()

    private fun write(sb: StringBuilder, v: Any?) {
        when (v) {
            null -> sb.append("null")
            is Boolean, is Int, is Long -> sb.append(v.toString())
            is String -> {
                sb.append('"')
                for (c in v) when {
                    c == '"' -> sb.append("\\\""); c == '\\' -> sb.append("\\\\")
                    c == '\n' -> sb.append("\\n"); c == '\r' -> sb.append("\\r"); c == '\t' -> sb.append("\\t")
                    c < ' ' -> sb.append(String.format("\\u%04x", c.code))
                    else -> sb.append(c)
                }
                sb.append('"')
            }
            is Map<*, *> -> {
                sb.append('{')
                v.entries.sortedBy { it.key as String }.forEachIndexed { n, e ->
                    if (n > 0) sb.append(',')
                    write(sb, e.key); sb.append(':'); write(sb, e.value)
                }
                sb.append('}')
            }
            is List<*> -> {
                sb.append('[')
                v.forEachIndexed { n, e -> if (n > 0) sb.append(','); write(sb, e) }
                sb.append(']')
            }
            else -> throw IllegalArgumentException("unsupported JSON value ${v::class}")
        }
    }
}
