package com.shubh.nikonaistudio.data

import com.shubh.nikonaistudio.domain.EditHistory
import com.shubh.nikonaistudio.domain.EditSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryCodecTest {
    @Test
    fun roundTripsHistoryWithCursor() {
        val history = EditHistory.default()
            .commit(
                EditSettings(
                    exposure = 0.6f,
                    contrast = 12f,
                    temperature = -8f,
                    sharpening = 20f,
                ),
            )
            .commit(
                EditSettings(
                    exposure = -0.4f,
                    highlights = -35f,
                    shadows = 40f,
                    clarity = 15f,
                    vibrance = 22f,
                ),
            )
            .undo()

        val encoded = HistoryCodec.encode(history)

        assertTrue(encoded.contains("\"op\":\"edit\""))
        assertTrue(encoded.contains("\"version\":1"))
        assertEquals(history, HistoryCodec.decode(encoded))
    }

    @Test
    fun decodeOfBlankOrGarbageFallsBackToDefault() {
        assertEquals(EditHistory.default(), HistoryCodec.decode(null))
        assertEquals(EditHistory.default(), HistoryCodec.decode(""))
        assertEquals(EditHistory.default(), HistoryCodec.decode("   "))
        assertEquals(EditHistory.default(), HistoryCodec.decode("not json"))
        assertEquals(EditHistory.default(), HistoryCodec.decode("{}"))
        assertEquals(
            EditHistory.default(),
            HistoryCodec.decode("""{"version":1,"cursor":0,"operations":[]}"""),
        )
    }

    @Test
    fun decodeClampsValuesAndCursor() {
        val raw = """
            {"version":1,"cursor":99,"operations":[
              {"op":"edit","settings":{"exposure":9,"contrast":-900,"sharpening":-5,"texture":500}},
              {"op":"edit","settings":{"exposure":0.5}}
            ]}
        """.trimIndent()

        val decoded = HistoryCodec.decode(raw)

        assertEquals(2, decoded.states.size)
        assertEquals(1, decoded.cursor)
        assertEquals(2f, decoded.states[0].exposure)
        assertEquals(-100f, decoded.states[0].contrast)
        assertEquals(0f, decoded.states[0].sharpening)
        assertEquals(100f, decoded.states[0].texture)
        assertEquals(0.5f, decoded.current.exposure)
    }

    @Test
    fun decodeSkipsUnknownOperationsAndWrongTypes() {
        val raw = """
            {"version":1,"cursor":1,"operations":[
              {"op":"crop"},
              {"op":"edit","settings":{"exposure":0.5,"tint":"bad"}}
            ]}
        """.trimIndent()

        val decoded = HistoryCodec.decode(raw)

        assertEquals(1, decoded.states.size)
        assertEquals(0.5f, decoded.current.exposure)
        assertEquals(0f, decoded.current.tint)
    }

    @Test
    fun defaultHistoryRoundTrips() {
        val encoded = HistoryCodec.encode(EditHistory.default())
        assertEquals(EditHistory.default(), HistoryCodec.decode(encoded))
    }
}
