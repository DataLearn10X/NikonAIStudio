package com.shubh.nikonaistudio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditParameterTest {
    @Test
    fun thereAreElevenSlidersInFixedOrder() {
        assertEquals(11, EditParameter.entries.size)
        assertEquals(
            listOf(
                "Exposure",
                "Contrast",
                "Highlights",
                "Shadows",
                "Temperature",
                "Tint",
                "Saturation",
                "Vibrance",
                "Texture",
                "Clarity",
                "Sharpening",
            ),
            EditParameter.ordered.map { it.label },
        )
    }

    @Test
    fun groupsPartitionTheSliders() {
        val byGroup = EditParameter.entries.groupBy { it.group }
        assertEquals(
            listOf(
                EditParameter.EXPOSURE,
                EditParameter.CONTRAST,
                EditParameter.HIGHLIGHTS,
                EditParameter.SHADOWS,
            ),
            byGroup[EditGroup.LIGHT],
        )
        assertEquals(
            listOf(
                EditParameter.TEMPERATURE,
                EditParameter.TINT,
                EditParameter.SATURATION,
                EditParameter.VIBRANCE,
            ),
            byGroup[EditGroup.COLOUR],
        )
        assertEquals(
            listOf(
                EditParameter.TEXTURE,
                EditParameter.CLARITY,
                EditParameter.SHARPENING,
            ),
            byGroup[EditGroup.DETAIL],
        )
    }

    @Test
    fun exposureQuantizesToTenthsOfAStop() {
        assertEquals(0.1f, EditParameter.EXPOSURE.quantize(0.14f))
        assertEquals(-0.3f, EditParameter.EXPOSURE.quantize(-0.26f))
        assertEquals(2.0f, EditParameter.EXPOSURE.quantize(2.5f))
        assertEquals(-2.0f, EditParameter.EXPOSURE.quantize(-2.5f))
    }

    @Test
    fun integerSlidersClampAndQuantize() {
        assertEquals(100f, EditParameter.CONTRAST.quantize(250f))
        assertEquals(-100f, EditParameter.CONTRAST.quantize(-250f))
        assertEquals(42f, EditParameter.CONTRAST.quantize(42.4f))
        assertEquals(0f, EditParameter.SHARPENING.quantize(-30f))
        assertEquals(100f, EditParameter.SHARPENING.quantize(100f))
    }

    @Test
    fun withValueOnlyChangesOneParameter() {
        val settings = EditSettings.DEFAULT
        val updated = EditParameter.VIBRANCE.withValue(settings, 35f)
        assertEquals(35f, updated.vibrance)
        assertEquals(settings.copy(vibrance = 35f), updated)
    }

    @Test
    fun resetReturnsParameterToZero() {
        val edited = EditSettings(exposure = 1.2f, clarity = 40f, sharpening = 25f)
        assertEquals(0f, EditParameter.EXPOSURE.valueOf(EditParameter.EXPOSURE.reset(edited)))
        assertEquals(0f, EditParameter.CLARITY.valueOf(EditParameter.CLARITY.reset(edited)))
        assertEquals(0f, EditParameter.SHARPENING.valueOf(EditParameter.SHARPENING.reset(edited)))
        assertEquals(40f, EditParameter.CLARITY.valueOf(edited))
    }

    @Test
    fun formattingIsSignedAndReadable() {
        assertEquals("+0.5 EV", EditParameter.EXPOSURE.format(0.5f))
        assertEquals("-1.2 EV", EditParameter.EXPOSURE.format(-1.2f))
        assertEquals("+15", EditParameter.CONTRAST.format(15f))
        assertEquals("-20", EditParameter.CONTRAST.format(-20f))
        assertEquals("42", EditParameter.SHARPENING.format(42f))
    }

    @Test
    fun neutralDetectionMatchesZero() {
        val settings = EditSettings.DEFAULT
        EditParameter.entries.forEach { parameter ->
            assertTrue("${parameter.label} should be neutral", parameter.isNeutral(settings))
        }
        assertFalse(EditParameter.TINT.isNeutral(EditSettings(tint = 1f)))
    }
}
