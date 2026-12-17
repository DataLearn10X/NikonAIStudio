package com.shubh.nikonaistudio.data

import android.content.Context
import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

/**
 * On-device JPEG encoder check required by the master prompt (§10.9).
 *
 * Android's Bitmap.compress() implementation can change chroma subsampling
 * between qualities. This check writes a fine-detail test image at 90/95/100,
 * parses the JPEG SOF marker and reports the actual sampling factors and file
 * sizes. Results are shown in Diagnostics and written to the log.
 */
class JpegEncoderCheck(private val context: Context) {
    data class Result(
        val quality: Int,
        val bytes: Long,
        val width: Int,
        val height: Int,
        val sampling: String,
    )

    fun run(): List<Result> {
        val results = ArrayList<Result>(3)
        val bitmap = createTestBitmap(512, 512)
        try {
            for (quality in intArrayOf(90, 95, 100)) {
                val file = File(context.cacheDir, "jpeg-encoder-check-$quality.jpg")
                try {
                    FileOutputStream(file).use { output ->
                        check(bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) {
                            "Android JPEG encoder rejected quality $quality."
                        }
                    }
                    val sampling = JpegSampling.read(file)
                    results += Result(
                        quality = quality,
                        bytes = file.length(),
                        width = sampling.width,
                        height = sampling.height,
                        sampling = sampling.description,
                    )
                } finally {
                    file.delete()
                }
            }
        } finally {
            bitmap.recycle()
        }
        return results
    }

    private fun createTestBitmap(width: Int, height: Int): Bitmap {
        val pixels = IntArray(width * height)
        var index = 0
        for (y in 0 until height) {
            for (x in 0 until width) {
                // 1 px black/white checker plus a colour ramp: this makes
                // chroma subsampling and high-frequency detail easy to see.
                val checker = ((x + y) and 1) == 0
                val r = if (checker) 255 else x * 255 / (width - 1)
                val g = if (checker) 255 else y * 255 / (height - 1)
                val b = if (checker) 255 else (255 - x * 255 / (width - 1))
                pixels[index++] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }
}

/** Reads the SOF marker of a JPEG and describes its component sampling. */
object JpegSampling {
    data class Info(
        val width: Int,
        val height: Int,
        val description: String,
    )

    fun read(file: File): Info = read(file.readBytes())

    fun read(bytes: ByteArray): Info {
        require(bytes.size > 4 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()) {
            "Not a JPEG file."
        }
        var offset = 2
        while (offset + 4 <= bytes.size) {
            if (bytes[offset] != 0xFF.toByte()) {
                offset++
                continue
            }
            var markerOffset = offset
            while (markerOffset < bytes.size && bytes[markerOffset] == 0xFF.toByte()) markerOffset++
            if (markerOffset >= bytes.size) break
            val marker = bytes[markerOffset].toInt() and 0xFF
            offset = markerOffset + 1
            if (marker == 0xD8 || marker == 0x01 || marker in 0xD0..0xD7) continue
            if (marker == 0xD9 || marker == 0xDA) break
            if (offset + 2 > bytes.size) break
            val length = ((bytes[offset].toInt() and 0xFF) shl 8) or
                (bytes[offset + 1].toInt() and 0xFF)
            if (length < 2 || offset + length > bytes.size) break
            if (marker in 0xC0..0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC) {
                return parseSof(bytes, offset + 2, offset + length)
            }
            offset += length
        }
        throw IllegalArgumentException("JPEG SOF marker not found.")
    }

    private fun parseSof(bytes: ByteArray, start: Int, end: Int): Info {
        if (start + 6 > end) throw IllegalArgumentException("Truncated JPEG SOF marker.")
        val height = ((bytes[start + 1].toInt() and 0xFF) shl 8) or
            (bytes[start + 2].toInt() and 0xFF)
        val width = ((bytes[start + 3].toInt() and 0xFF) shl 8) or
            (bytes[start + 4].toInt() and 0xFF)
        val components = bytes[start + 5].toInt() and 0xFF
        if (components !in 1..4 || start + 6 + components * 3 > end) {
            throw IllegalArgumentException("Invalid JPEG SOF component table.")
        }
        val sampling = ArrayList<String>(components)
        for (index in 0 until components) {
            val base = start + 6 + index * 3
            val id = bytes[base].toInt() and 0xFF
            val hv = bytes[base + 1].toInt() and 0xFF
            val h = (hv shr 4) and 0x0F
            val v = hv and 0x0F
            sampling += "C$id ${h}x$v"
        }
        val y = bytes[start + 6 + 1].toInt() and 0xFF
        val cb = if (components >= 2) bytes[start + 6 + 4].toInt() and 0xFF else y
        val cr = if (components >= 3) bytes[start + 6 + 7].toInt() and 0xFF else y
        val yh = (y shr 4) and 0x0F
        val yv = y and 0x0F
        val ch = (cb shr 4) and 0x0F
        val cv = cb and 0x0F
        val description = when {
            yh == 1 && yv == 1 && ch == 1 && cv == 1 -> "4:4:4 (no subsampling)"
            yh == 2 && yv == 2 && ch == 1 && cv == 1 -> "4:2:0 (2x2 chroma)"
            yh == 2 && yv == 1 && ch == 1 && cv == 1 -> "4:2:2 (2x1 chroma)"
            yh == 1 && yv == 2 && ch == 1 && cv == 1 -> "4:4:0 (1x2 chroma)"
            else -> sampling.joinToString(", ")
        }
        return Info(width = width, height = height, description = description)
    }
}
