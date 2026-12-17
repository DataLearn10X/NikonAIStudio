package com.shubh.nikonaistudio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MiniJsonTest {
    @Test
    fun roundTripsNestedValues() {
        val value = linkedMapOf<String, Any?>(
            "name" to "Nikon \"Z50 II\"\nLine",
            "count" to 3,
            "big" to 1234567890123L,
            "ratio" to 0.5,
            "flag" to true,
            "none" to null,
            "list" to listOf(1, "two", false, null, linkedMapOf("k" to "v")),
        )

        val parsed = MiniJson.parse(MiniJson.write(value)) as Map<*, *>

        assertEquals("Nikon \"Z50 II\"\nLine", parsed["name"])
        assertEquals(3.0, parsed["count"])
        assertEquals(1234567890123.0, parsed["big"])
        assertEquals(0.5, parsed["ratio"])
        assertEquals(true, parsed["flag"])
        assertNull(parsed["none"])
        val list = parsed["list"] as List<*>
        assertEquals(1.0, list[0])
        assertEquals("two", list[1])
        assertEquals(false, list[2])
        assertNull(list[3])
        assertEquals("v", (list[4] as Map<*, *>)["k"])
    }

    @Test
    fun writesEscapedStrings() {
        assertEquals(
            "\"a\\\"b\\\\c\\n\\t\\u0001\"",
            MiniJson.write("a\"b\\c\n\t\u0001"),
        )
    }

    @Test
    fun parsesUnicodeEscapesAndNumbers() {
        val parsed = MiniJson.parse(
            """{"s":"\u00e9","n":-2.5e2,"z":0,"empty":[],"obj":{}}""",
        ) as Map<*, *>

        assertEquals("é", parsed["s"])
        assertEquals(-250.0, parsed["n"])
        assertEquals(0.0, parsed["z"])
        assertEquals(emptyList<Any>(), parsed["empty"])
        assertEquals(emptyMap<String, Any>(), parsed["obj"])
    }

    @Test
    fun rejectsMalformedJson() {
        assertThrows(IllegalArgumentException::class.java) { MiniJson.parse("") }
        assertThrows(IllegalArgumentException::class.java) { MiniJson.parse("not json") }
        assertThrows(IllegalArgumentException::class.java) { MiniJson.parse("{}x") }
        assertThrows(IllegalArgumentException::class.java) { MiniJson.parse("{\"a\":}") }
        assertThrows(IllegalArgumentException::class.java) { MiniJson.parse("[1,]") }
        assertThrows(IllegalArgumentException::class.java) { MiniJson.parse("\"unterminated") }
    }

    @Test
    fun rejectsUnsupportedValuesOnWrite() {
        assertThrows(IllegalArgumentException::class.java) {
            MiniJson.write(mapOf("a" to Any()))
        }
        assertThrows(IllegalArgumentException::class.java) {
            MiniJson.write(Double.NaN)
        }
    }
}
