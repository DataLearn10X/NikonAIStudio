package com.shubh.nikonaistudio.data

/**
 * Small, dependency-free JSON reader/writer for the fixed edit-history schema.
 *
 * The app already has `org.json` on Android, but a pure-Kotlin codec keeps the
 * operation stack testable on the JVM and avoids adding another dependency.
 * Supported values: Map<String, Any?>, List<Any?>, String, Double, Boolean and
 * null. Malformed input throws IllegalArgumentException.
 */
internal object MiniJson {
    fun write(value: Any?): String = StringBuilder().also { append(it, value) }.toString()

    fun parse(text: String): Any? {
        val parser = Parser(text)
        val value = parser.readValue()
        parser.skipWhitespace()
        require(parser.atEnd()) { "Unexpected trailing JSON content." }
        return value
    }

    private fun append(out: StringBuilder, value: Any?) {
        when (value) {
            null -> out.append("null")
            is String -> appendString(out, value)
            is Boolean -> out.append(if (value) "true" else "false")
            is Int -> out.append(value)
            is Long -> out.append(value)
            is Float -> out.append(value.toDouble())
            is Double -> {
                require(value.isFinite()) { "Non-finite JSON number." }
                out.append(value)
            }
            is Map<*, *> -> {
                out.append('{')
                var first = true
                for ((key, child) in value) {
                    require(key is String) { "JSON object keys must be strings." }
                    if (!first) out.append(',')
                    first = false
                    appendString(out, key)
                    out.append(':')
                    append(out, child)
                }
                out.append('}')
            }
            is Iterable<*> -> {
                out.append('[')
                var first = true
                for (child in value) {
                    if (!first) out.append(',')
                    first = false
                    append(out, child)
                }
                out.append(']')
            }
            else -> throw IllegalArgumentException("Unsupported JSON value: ${value::class.java.name}")
        }
    }

    private fun appendString(out: StringBuilder, value: String) {
        out.append('"')
        for (char in value) {
            when (char) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> {
                    if (char < ' ') {
                        out.append("\\u")
                        out.append(char.code.toString(16).padStart(4, '0'))
                    } else {
                        out.append(char)
                    }
                }
            }
        }
        out.append('"')
    }

    private class Parser(private val text: String) {
        private var index = 0

        fun atEnd(): Boolean = index >= text.length

        fun skipWhitespace() {
            while (index < text.length && text[index].isJsonWhitespace()) index++
        }

        fun readValue(): Any? {
            skipWhitespace()
            require(!atEnd()) { "Unexpected end of JSON." }
            return when (val char = text[index]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> readString()
                't' -> readLiteral("true", true)
                'f' -> readLiteral("false", false)
                'n' -> readLiteral("null", null)
                else -> {
                    if (char == '-' || char.isDigit()) readNumber() else {
                        throw IllegalArgumentException("Unexpected JSON character '$char' at $index.")
                    }
                }
            }
        }

        private fun readObject(): Map<String, Any?> {
            expect('{')
            val result = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (peek() == '}') {
                index++
                return result
            }
            while (true) {
                skipWhitespace()
                val key = readString()
                skipWhitespace()
                expect(':')
                result[key] = readValue()
                skipWhitespace()
                when (peek()) {
                    ',' -> index++
                    '}' -> {
                        index++
                        return result
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}' at $index.")
                }
            }
        }

        private fun readArray(): List<Any?> {
            expect('[')
            val result = ArrayList<Any?>()
            skipWhitespace()
            if (peek() == ']') {
                index++
                return result
            }
            while (true) {
                result += readValue()
                skipWhitespace()
                when (peek()) {
                    ',' -> index++
                    ']' -> {
                        index++
                        return result
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']' at $index.")
                }
            }
        }

        private fun readString(): String {
            expect('"')
            val out = StringBuilder()
            while (true) {
                require(!atEnd()) { "Unterminated JSON string." }
                val char = text[index++]
                when (char) {
                    '"' -> return out.toString()
                    '\\' -> {
                        require(!atEnd()) { "Unterminated JSON escape." }
                        when (val escaped = text[index++]) {
                            '"' -> out.append('"')
                            '\\' -> out.append('\\')
                            '/' -> out.append('/')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'n' -> out.append('\n')
                            'r' -> out.append('\r')
                            't' -> out.append('\t')
                            'u' -> {
                                require(index + 4 <= text.length) { "Short JSON unicode escape." }
                                val hex = text.substring(index, index + 4)
                                out.append(hex.toInt(16).toChar())
                                index += 4
                            }
                            else -> throw IllegalArgumentException("Invalid JSON escape '\\$escaped'.")
                        }
                    }
                    else -> out.append(char)
                }
            }
        }

        private fun readNumber(): Double {
            val start = index
            if (peek() == '-') index++
            while (index < text.length && text[index].isDigit()) index++
            if (index < text.length && text[index] == '.') {
                index++
                while (index < text.length && text[index].isDigit()) index++
            }
            if (index < text.length && (text[index] == 'e' || text[index] == 'E')) {
                index++
                if (index < text.length && (text[index] == '+' || text[index] == '-')) index++
                while (index < text.length && text[index].isDigit()) index++
            }
            val raw = text.substring(start, index)
            return raw.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid JSON number '$raw'.")
        }

        private fun <T> readLiteral(literal: String, value: T): T {
            require(text.startsWith(literal, index)) { "Expected '$literal' at $index." }
            index += literal.length
            return value
        }

        private fun expect(char: Char) {
            require(!atEnd() && text[index] == char) { "Expected '$char' at $index." }
            index++
        }

        private fun peek(): Char {
            require(!atEnd()) { "Unexpected end of JSON." }
            return text[index]
        }

        private fun Char.isJsonWhitespace(): Boolean =
            this == ' ' || this == '\n' || this == '\r' || this == '\t'
    }
}
