package com.shubh.nikonaistudio.imaging

import com.shubh.nikonaistudio.domain.EditSettings
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure-Kotlin full-resolution renderer.
 *
 * The fixed operation order matches the master prompt and the AGSL preview:
 * white balance -> exposure -> highlights/shadows -> contrast ->
 * colour (saturation/vibrance) -> detail (texture/clarity/sharpening).
 *
 * All tone and colour maths happens in linear light. Detail is luminance-only
 * so colour fringes are not introduced, and clarity is masked to the midtones
 * to keep halos under control.
 *
 * The class is deliberately free of Android APIs so the maths can be unit
 * tested on the JVM and parallelised by the exporter.
 */
class ColorPipeline(
    private val width: Int,
    private val height: Int,
    private val settings: EditSettings,
) {
    private val exposureMultiplier = 2f.pow(settings.exposure)
    private val contrastFactor = 1f + (settings.contrast / 100f) * 0.6f
    private val temperature = settings.temperature / 100f
    private val tint = settings.tint / 100f
    private val highlights = settings.highlights / 100f
    private val shadows = settings.shadows / 100f
    private val saturation = settings.saturation / 100f
    private val vibrance = settings.vibrance / 100f
    private val textureAmount = settings.texture / 100f
    private val clarityAmount = settings.clarity / 100f
    private val sharpeningAmount = settings.sharpening / 100f

    private val detailActive = textureAmount != 0f || clarityAmount != 0f || sharpeningAmount != 0f
    private val longEdge = max(width, height)
    private val clarityRadius = clarityRadiusFor(longEdge)
    private val textureRadius = textureRadiusFor(longEdge)
    private val sharpRadius = sharpRadiusFor(longEdge)
    private val maxRadius = max(clarityRadius, max(textureRadius, sharpRadius))
    private val clarityOffsets = ringOffsets(clarityRadius)
    private val textureOffsets = ringOffsets(textureRadius)
    private val sharpOffsets = crossOffsets(sharpRadius)

    /**
     * Processes rows [startRow, endRow) from [src] into [dst]. Both arrays are
     * ARGB_8888 pixels. [onRow] is called after every completed row.
     */
    fun process(
        src: IntArray,
        dst: IntArray,
        startRow: Int = 0,
        endRow: Int = height,
        onRow: ((Int) -> Unit)? = null,
        shouldCancel: (() -> Boolean)? = null,
    ) {
        require(src.size >= width * height) { "Source pixel buffer is too small." }
        require(dst.size >= width * height) { "Destination pixel buffer is too small." }
        val safeStart = startRow.coerceIn(0, height)
        val safeEnd = endRow.coerceIn(safeStart, height)
        for (y in safeStart until safeEnd) {
            if (shouldCancel?.invoke() == true) {
                throw kotlin.coroutines.cancellation.CancellationException("Processing cancelled.")
            }
            val rowOffset = y * width
            val interiorY = y >= maxRadius && y < height - maxRadius
            for (x in 0 until width) {
                val index = rowOffset + x
                val source = src[index]
                val sr = Srgb.decodeByte((source shr 16) and 0xFF)
                val sg = Srgb.decodeByte((source shr 8) and 0xFF)
                val sb = Srgb.decodeByte(source and 0xFF)
                val originalLuma = luminance(sr, sg, sb)

                var r = sr
                var g = sg
                var b = sb

                // 1. White balance. Positive temperature is warmer; positive
                //    tint moves toward magenta.
                r *= 1f + 0.18f * temperature + 0.05f * tint
                g *= 1f - 0.06f * tint
                b *= 1f - 0.18f * temperature + 0.03f * tint

                // 2. Exposure in EV.
                r *= exposureMultiplier
                g *= exposureMultiplier
                b *= exposureMultiplier

                // 3. Highlight recovery / shadow lift.
                val toneLuma = luminance(r, g, b)
                val highlightMask = smoothstep(0.40f, 1.0f, toneLuma)
                val shadowMask = 1f - smoothstep(0.0f, 0.60f, toneLuma)
                val toneGain = (1f + highlights * 0.35f * highlightMask) *
                    (1f + shadows * 0.50f * shadowMask)
                r *= toneGain
                g *= toneGain
                b *= toneGain

                // 4. Contrast around linear mid-grey.
                r = (r - 0.18f) * contrastFactor + 0.18f
                g = (g - 0.18f) * contrastFactor + 0.18f
                b = (b - 0.18f) * contrastFactor + 0.18f

                // 5. Saturation + vibrance. Vibrance protects already-saturated
                //    colours and therefore skin tones.
                val colourLuma = luminance(r, g, b)
                val maxChannel = max(r, max(g, b))
                val minChannel = minOf(r, minOf(g, b))
                val currentSaturation = if (maxChannel > 0.0001f) {
                    ((maxChannel - minChannel) / maxChannel).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val saturationFactor = if (saturation >= 0f) {
                    1f + saturation * 0.5f
                } else {
                    1f + saturation
                }
                val colourFactor = saturationFactor *
                    (1f + vibrance * 0.6f * (1f - currentSaturation))
                r = colourLuma + (r - colourLuma) * colourFactor
                g = colourLuma + (g - colourLuma) * colourFactor
                b = colourLuma + (b - colourLuma) * colourFactor

                // 6. Detail. Local luminance contrast is measured on the
                //    original linear image, then added equally to R/G/B.
                if (detailActive) {
                    val midtoneMask = smoothstep(0.01f, 0.22f, originalLuma) *
                        (1f - smoothstep(0.65f, 0.98f, originalLuma))
                    var detail = 0f
                    if (textureAmount != 0f && textureOffsets.isNotEmpty()) {
                        val average = averageRingLuma(
                            src = src,
                            x = x,
                            y = y,
                            interiorY = interiorY,
                            offsets = textureOffsets,
                        )
                        detail += textureAmount * 0.80f * (originalLuma - average)
                    }
                    if (clarityAmount != 0f && clarityOffsets.isNotEmpty()) {
                        val average = averageRingLuma(
                            src = src,
                            x = x,
                            y = y,
                            interiorY = interiorY,
                            offsets = clarityOffsets,
                        )
                        detail += clarityAmount * 1.10f * (originalLuma - average) * midtoneMask
                    }
                    if (sharpeningAmount != 0f && sharpOffsets.isNotEmpty()) {
                        val average = averageRingLuma(
                            src = src,
                            x = x,
                            y = y,
                            interiorY = interiorY,
                            offsets = sharpOffsets,
                        )
                        detail += sharpeningAmount * 0.90f * (originalLuma - average)
                    }
                    r += detail
                    g += detail
                    b += detail
                }

                val alpha = (source ushr 24) and 0xFF
                dst[index] = (alpha shl 24) or
                    (Srgb.encodeToByte(r) shl 16) or
                    (Srgb.encodeToByte(g) shl 8) or
                    Srgb.encodeToByte(b)
            }
            onRow?.invoke(y)
        }
    }

    private fun averageRingLuma(
        src: IntArray,
        x: Int,
        y: Int,
        interiorY: Boolean,
        offsets: IntArray,
    ): Float {
        var sum = 0f
        var index = 0
        while (index < offsets.size) {
            val dx = offsets[index]
            val dy = offsets[index + 1]
            val sampleX = if (interiorY && x + dx in 0 until width) x + dx else (x + dx).coerceIn(0, width - 1)
            val sampleY = if (interiorY) y + dy else (y + dy).coerceIn(0, height - 1)
            val pixel = src[sampleY * width + sampleX]
            sum += luminance(
                Srgb.decodeByte((pixel shr 16) and 0xFF),
                Srgb.decodeByte((pixel shr 8) and 0xFF),
                Srgb.decodeByte(pixel and 0xFF),
            )
            index += 2
        }
        return sum / (offsets.size / 2)
    }

    private fun luminance(r: Float, g: Float, b: Float): Float =
        0.2126f * r + 0.7152f * g + 0.0722f * b

    private fun smoothstep(edge0: Float, edge1: Float, value: Float): Float {
        if (edge0 == edge1) return if (value < edge0) 0f else 1f
        val t = ((value - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    companion object {
        /** Phase 1 safe export target. The hard cap is 50 MP; 24 MP is the default. */
        const val EXPORT_MAX_PIXELS = 24_000_000

        fun clarityRadiusFor(longEdge: Int): Int = max(6, longEdge / 180)

        fun textureRadiusFor(longEdge: Int): Int = max(2, longEdge / 1800)

        fun sharpRadiusFor(longEdge: Int): Int = max(1, (longEdge / 4600f).roundToInt())

        /** Radius used by the preview shader, scaled from the full-resolution radius. */
        fun previewRadius(fullRadius: Int, previewLongEdge: Int, fullLongEdge: Int): Float {
            if (fullLongEdge <= 0) return fullRadius.toFloat()
            return (fullRadius.toFloat() * previewLongEdge / fullLongEdge).coerceAtLeast(0.6f)
        }

        private fun ringOffsets(radius: Int): IntArray {
            if (radius <= 0) return IntArray(0)
            val directions = arrayOf(
                1.0 to 0.0,
                0.70710678 to 0.70710678,
                0.0 to 1.0,
                -0.70710678 to 0.70710678,
                -1.0 to 0.0,
                -0.70710678 to -0.70710678,
                0.0 to -1.0,
                0.70710678 to -0.70710678,
            )
            val seen = HashSet<Long>()
            val offsets = ArrayList<Int>(16)
            for ((dx, dy) in directions) {
                val ox = (dx * radius).roundToInt()
                val oy = (dy * radius).roundToInt()
                if (ox == 0 && oy == 0) continue
                val key = (ox.toLong() shl 32) xor (oy.toLong() and 0xFFFFFFFFL)
                if (seen.add(key)) {
                    offsets += ox
                    offsets += oy
                }
            }
            return offsets.toIntArray()
        }

        private fun crossOffsets(radius: Int): IntArray {
            val r = max(1, radius)
            return intArrayOf(r, 0, -r, 0, 0, r, 0, -r)
        }
    }
}
