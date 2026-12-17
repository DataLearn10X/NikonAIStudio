package com.shubh.nikonaistudio.imaging

import com.shubh.nikonaistudio.domain.EditSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CancellationException
import kotlin.math.abs

class ColorPipelineTest {
    @Test
    fun neutralSettingsPreservePixelsWithinOneLevel() {
        val pixels = intArrayOf(
            argb(0, 0, 0),
            argb(255, 255, 255),
            argb(128, 128, 128),
            argb(200, 100, 50),
            argb(12, 200, 240, alpha = 0x80),
            argb(1, 2, 3),
        )

        val output = runPipeline(3, 2, pixels, EditSettings.DEFAULT)

        for (index in pixels.indices) {
            assertEquals(alpha(pixels[index]), alpha(output[index]))
            assertTrue(abs(red(output[index]) - red(pixels[index])) <= 1)
            assertTrue(abs(green(output[index]) - green(pixels[index])) <= 1)
            assertTrue(abs(blue(output[index]) - blue(pixels[index])) <= 1)
        }
    }

    @Test
    fun exposurePlusOneEvBrightensMidGrey() {
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(argb(120, 120, 120)),
            settings = EditSettings(exposure = 1f),
        )
        assertTrue(red(output[0]) in 163..167)
    }

    @Test
    fun exposureMinusOneEvDarkensMidGrey() {
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(argb(120, 120, 120)),
            settings = EditSettings(exposure = -1f),
        )
        assertTrue(red(output[0]) in 84..89)
    }

    @Test
    fun saturationMinus100ProducesNeutralGrey() {
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(argb(200, 100, 50)),
            settings = EditSettings(saturation = -100f),
        )[0]
        assertTrue(abs(red(output) - green(output)) <= 1)
        assertTrue(abs(green(output) - blue(output)) <= 1)
        assertTrue(red(output) in 126..130)
    }

    @Test
    fun saturationPlus100IncreasesColourSpread() {
        val source = argb(130, 110, 100)
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(source),
            settings = EditSettings(saturation = 100f),
        )[0]
        val before = maxOf(red(source), green(source), blue(source)) -
            minOf(red(source), green(source), blue(source))
        val after = maxOf(red(output), green(output), blue(output)) -
            minOf(red(output), green(output), blue(output))
        assertTrue("spread before=$before after=$after", after > before + 10)
    }

    @Test
    fun vibranceBoostsMutedColours() {
        val source = argb(140, 120, 110)
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(source),
            settings = EditSettings(vibrance = 100f),
        )[0]
        val before = red(source) - blue(source)
        val after = red(output) - blue(output)
        assertTrue("before=$before after=$after", after > before + 8)
    }

    @Test
    fun contrastPlusIncreasesTonalSeparation() {
        val output = runPipeline(
            width = 2,
            height = 1,
            pixels = intArrayOf(argb(100, 100, 100), argb(150, 150, 150)),
            settings = EditSettings(contrast = 100f),
        )
        assertTrue(red(output[1]) - red(output[0]) > 60)
    }

    @Test
    fun highlightsMinusRecoversBrightAreas() {
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(argb(220, 220, 220)),
            settings = EditSettings(highlights = -100f),
        )[0]
        assertTrue(red(output) < 210)
    }

    @Test
    fun shadowsPlusLiftsDarkAreas() {
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(argb(30, 30, 30)),
            settings = EditSettings(shadows = 100f),
        )[0]
        assertTrue(red(output) > 34)
    }

    @Test
    fun temperaturePlusWarmsTheImage() {
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = intArrayOf(argb(128, 128, 128)),
            settings = EditSettings(temperature = 100f),
        )[0]
        assertTrue(red(output) > blue(output) + 10)
    }

    @Test
    fun sharpeningRaisesEdgeContrastOnBothSides() {
        val width = 12
        val height = 12
        val source = IntArray(width * height) { index ->
            val x = index % width
            if (x < 6) argb(80, 80, 80) else argb(160, 160, 160)
        }
        val neutral = runPipeline(width, height, source, EditSettings.DEFAULT)
        val sharpened = runPipeline(width, height, source, EditSettings(sharpening = 50f))

        val darkIndex = 6 * width + 5
        val brightIndex = 6 * width + 6
        assertTrue(red(sharpened[darkIndex]) < red(neutral[darkIndex]))
        assertTrue(red(sharpened[brightIndex]) > red(neutral[brightIndex]))
    }

    @Test
    fun clarityAndTextureChangeEdgePixels() {
        val width = 32
        val height = 32
        val source = IntArray(width * height) { index ->
            val x = index % width
            if (x < 16) argb(80, 80, 80) else argb(160, 160, 160)
        }
        val neutral = runPipeline(width, height, source, EditSettings.DEFAULT)
        val edited = runPipeline(
            width,
            height,
            source,
            EditSettings(texture = 60f, clarity = 60f),
        )

        var changed = 0
        for (index in source.indices) {
            if (edited[index] != neutral[index]) changed++
        }
        assertTrue("expected detail changes, got $changed", changed > 20)
    }

    @Test
    fun alphaChannelIsPreserved() {
        val source = intArrayOf(argb(120, 100, 80, alpha = 0x7F))
        val output = runPipeline(
            width = 1,
            height = 1,
            pixels = source,
            settings = EditSettings(
                exposure = 1f,
                saturation = 30f,
                sharpening = 40f,
                clarity = 40f,
            ),
        )
        assertEquals(0x7F, alpha(output[0]))
    }

    @Test
    fun partialRowRangeOnlyWritesRequestedRows() {
        val width = 4
        val height = 4
        val source = IntArray(width * height) { argb(120, 120, 120) }
        val destination = IntArray(width * height)
        val pipeline = ColorPipeline(width, height, EditSettings(exposure = 1f))

        pipeline.process(source, destination, startRow = 1, endRow = 3)

        assertEquals(0, destination[0])
        assertEquals(0, destination[15])
        assertTrue(red(destination[5]) > 120)
        assertTrue(red(destination[10]) > 120)
    }

    @Test
    fun processingIsCancellable() {
        val source = IntArray(16) { argb(120, 120, 120) }
        val destination = IntArray(16)
        val pipeline = ColorPipeline(4, 4, EditSettings.DEFAULT)

        assertThrows(CancellationException::class.java) {
            pipeline.process(source, destination, shouldCancel = { true })
        }
    }

    @Test
    fun srgbLookupRoundTripsEveryByteValue() {
        for (value in 0..255) {
            val encoded = Srgb.encodeToByte(Srgb.decodeByte(value))
            assertTrue("value=$value encoded=$encoded", abs(encoded - value) <= 1)
        }
    }

    @Test
    fun edgeRadiiScaleSensibly() {
        assertEquals(30, ColorPipeline.clarityRadiusFor(5568))
        assertEquals(3, ColorPipeline.textureRadiusFor(5568))
        assertEquals(1, ColorPipeline.sharpRadiusFor(5568))
        assertTrue(
            ColorPipeline.previewRadius(
                fullRadius = ColorPipeline.clarityRadiusFor(5568),
                previewLongEdge = 2048,
                fullLongEdge = 5568,
            ) >= 0.6f,
        )
    }

    private fun runPipeline(
        width: Int,
        height: Int,
        pixels: IntArray,
        settings: EditSettings,
    ): IntArray {
        val output = IntArray(pixels.size)
        ColorPipeline(width, height, settings).process(pixels, output)
        return output
    }

    private fun argb(r: Int, g: Int, b: Int, alpha: Int = 255): Int =
        (alpha shl 24) or (r shl 16) or (g shl 8) or b

    private fun alpha(pixel: Int): Int = (pixel ushr 24) and 0xFF
    private fun red(pixel: Int): Int = (pixel shr 16) and 0xFF
    private fun green(pixel: Int): Int = (pixel shr 8) and 0xFF
    private fun blue(pixel: Int): Int = pixel and 0xFF
}
