package com.shubh.nikonaistudio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class JpegSamplingTest {
    @Test
    fun reads4420SamplingAndDimensions() {
        val info = JpegSampling.read(jpegWithSof(y = 0x22, cb = 0x11, cr = 0x11))
        assertEquals(1600, info.width)
        assertEquals(1000, info.height)
        assertEquals("4:2:0 (2x2 chroma)", info.description)
    }

    @Test
    fun reads4444Sampling() {
        val info = JpegSampling.read(jpegWithSof(y = 0x11, cb = 0x11, cr = 0x11))
        assertEquals("4:4:4 (no subsampling)", info.description)
    }

    @Test
    fun reads4422Sampling() {
        val info = JpegSampling.read(jpegWithSof(y = 0x21, cb = 0x11, cr = 0x11))
        assertEquals("4:2:2 (2x1 chroma)", info.description)
    }

    @Test
    fun reportsRawFactorsForUnusualSampling() {
        val info = JpegSampling.read(jpegWithSof(y = 0x31, cb = 0x11, cr = 0x11))
        assertTrue(info.description.contains("C1 3x1"))
        assertTrue(info.description.contains("C2 1x1"))
    }

    @Test
    fun rejectsNonJpegAndTruncatedData() {
        assertThrows(IllegalArgumentException::class.java) {
            JpegSampling.read(byteArrayOf(0, 1, 2, 3, 4))
        }
        assertThrows(IllegalArgumentException::class.java) {
            JpegSampling.read(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0, 0x10.toByte()))
        }
    }

    private fun jpegWithSof(y: Int, cb: Int, cr: Int): ByteArray {
        val out = ByteArrayOutputStream()
        // SOI
        out.write(byteArrayOf(0xFF.toByte(), 0xD8.toByte()))
        // APP0 with 14 bytes of filler
        out.write(byteArrayOf(0xFF.toByte(), 0xE0.toByte(), 0x00, 0x10))
        out.write(ByteArray(14) { 0x41 })

        // SOF0 payload: precision, height, width, components + 3 bytes each.
        val payload = ByteArrayOutputStream()
        payload.write(8)
        payload.write((1000 shr 8) and 0xFF)
        payload.write(1000 and 0xFF)
        payload.write((1600 shr 8) and 0xFF)
        payload.write(1600 and 0xFF)
        payload.write(3)
        payload.write(byteArrayOf(1, y.toByte(), 0))
        payload.write(byteArrayOf(2, cb.toByte(), 1))
        payload.write(byteArrayOf(3, cr.toByte(), 1))
        val sof = payload.toByteArray()
        val length = sof.size + 2
        out.write(0xFF)
        out.write(0xC0)
        out.write((length shr 8) and 0xFF)
        out.write(length and 0xFF)
        out.write(sof)
        // SOS marker ends the header scan.
        out.write(byteArrayOf(0xFF.toByte(), 0xDA.toByte(), 0x00, 0x0C))
        out.write(ByteArray(10))
        return out.toByteArray()
    }
}
