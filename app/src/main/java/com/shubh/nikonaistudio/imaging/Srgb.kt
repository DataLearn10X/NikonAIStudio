package com.shubh.nikonaistudio.imaging

import kotlin.math.pow

/**
 * sRGB transfer functions plus lookup tables used by the full-resolution CPU
 * pipeline. All tone and colour maths happens in linear light; values are
 * encoded back to sRGB only for the final 8-bit output.
 */
object Srgb {
    private const val ENCODE_TABLE_SIZE = 8192

    private val decodeTable = FloatArray(256) { index ->
        decodeExact(index / 255f)
    }

    private val encodeTable = FloatArray(ENCODE_TABLE_SIZE + 1) { index ->
        encodeExact(index / ENCODE_TABLE_SIZE.toFloat())
    }

    /** Converts one 8-bit sRGB channel value to linear light (0..1). */
    fun decodeByte(value: Int): Float = decodeTable[value and 0xFF]

    /** Converts a linear value (0..1) to the nearest 8-bit sRGB channel value. */
    fun encodeToByte(linear: Float): Int {
        val clamped = linear.coerceIn(0f, 1f)
        val position = clamped * ENCODE_TABLE_SIZE
        val index = position.toInt().coerceAtMost(ENCODE_TABLE_SIZE - 1)
        val fraction = position - index
        val encoded = encodeTable[index] +
            (encodeTable[index + 1] - encodeTable[index]) * fraction
        return (encoded * 255f + 0.5f).toInt().coerceIn(0, 255)
    }

    fun decodeExact(encoded: Float): Float {
        val value = encoded.coerceIn(0f, 1f)
        return if (value <= 0.04045f) {
            value / 12.92f
        } else {
            ((value + 0.055f) / 1.055f).pow(2.4f)
        }
    }

    fun encodeExact(linear: Float): Float {
        val value = linear.coerceIn(0f, 1f)
        return if (value <= 0.0031308f) {
            value * 12.92f
        } else {
            1.055f * value.pow(1f / 2.4f) - 0.055f
        }
    }
}
