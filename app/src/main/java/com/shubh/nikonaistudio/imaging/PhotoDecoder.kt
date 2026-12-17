package com.shubh.nikonaistudio.imaging

import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Metadata needed for import, orientation handling and diagnostics. */
data class JpegInfo(
    val width: Int,
    val height: Int,
    val rawWidth: Int,
    val rawHeight: Int,
    val orientation: Int,
    val make: String?,
    val model: String?,
    val lens: String?,
    val iso: Int,
    val aperture: Double,
    val shutter: String?,
    val focalLength: Double,
    val capturedAt: String?,
) {
    val cameraLabel: String
        get() {
            val maker = make?.trim().orEmpty()
            val body = model?.trim().orEmpty()
            return when {
                body.isBlank() -> maker
                maker.isBlank() -> body
                body.startsWith(maker, ignoreCase = true) -> body
                else -> "$maker $body"
            }
        }
}

/**
 * Reads the oriented display size and a few capture fields without decoding
 * pixels. [android.graphics.ImageDecoder] applies EXIF orientation itself, so
 * the width/height here are the dimensions of the bitmap it will return.
 */
object JpegMetadataReader {
    fun read(file: File): JpegInfo {
        if (!file.exists() || file.length() == 0L) {
            throw IOException("The imported photo is missing or empty.")
        }
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)
        val rawWidth = options.outWidth
        val rawHeight = options.outHeight
        if (rawWidth <= 0 || rawHeight <= 0) {
            throw IOException("This file could not be read as a JPEG image.")
        }

        val exif = runCatching { ExifInterface(file) }.getOrNull()
        val orientation = exif
            ?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            ?.takeIf { it in 1..8 }
            ?: ExifInterface.ORIENTATION_NORMAL
        val swapsDimensions = orientation in 5..8

        val iso = exif?.getAttributeInt(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY, 0)
            ?.takeIf { it > 0 }
            ?: 0
        val aperture = exif?.getAttributeDouble(ExifInterface.TAG_F_NUMBER, 0.0) ?: 0.0
        val focalLength = exif?.getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH, 0.0) ?: 0.0

        return JpegInfo(
            width = if (swapsDimensions) rawHeight else rawWidth,
            height = if (swapsDimensions) rawWidth else rawHeight,
            rawWidth = rawWidth,
            rawHeight = rawHeight,
            orientation = orientation,
            make = exif?.getAttribute(ExifInterface.TAG_MAKE),
            model = exif?.getAttribute(ExifInterface.TAG_MODEL),
            lens = exif?.getAttribute(ExifInterface.TAG_LENS_MODEL),
            iso = iso,
            aperture = aperture,
            shutter = exif?.getAttribute(ExifInterface.TAG_EXPOSURE_TIME),
            focalLength = focalLength,
            capturedAt = exif?.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ?: exif?.getAttribute(ExifInterface.TAG_DATETIME),
        )
    }
}

class PhotoDecodeException(message: String, cause: Throwable? = null) : IOException(message, cause)

data class DecodedExportImage(
    val bitmap: android.graphics.Bitmap,
    val fullWidth: Int,
    val fullHeight: Int,
    val outputWidth: Int,
    val outputHeight: Int,
    val wasScaledDown: Boolean,
)

/**
 * Decodes JPEGs with ImageDecoder: ICC-aware, EXIF-orientation-correct and
 * software-allocated so the pixels can be read for the CPU export pipeline.
 */
class PhotoDecoder {
    fun decodePreview(file: File, maxLongEdge: Int = PREVIEW_MAX_LONG_EDGE): android.graphics.Bitmap {
        val info = JpegMetadataReader.read(file)
        val target = fitWithin(info.width, info.height, maxLongEdge)
        return decode(file, target.first, target.second)
    }

    fun decodeForExport(
        file: File,
        maxPixels: Int = ColorPipeline.EXPORT_MAX_PIXELS,
    ): DecodedExportImage {
        val info = JpegMetadataReader.read(file)
        val fullPixels = info.width.toLong() * info.height.toLong()
        val scale = if (fullPixels > maxPixels) {
            kotlin.math.sqrt(maxPixels.toDouble() / fullPixels.toDouble()).toFloat()
        } else {
            1f
        }
        val outputWidth = max(1, (info.width * scale).roundToInt())
        val outputHeight = max(1, (info.height * scale).roundToInt())
        val bitmap = decode(file, outputWidth, outputHeight)
        return DecodedExportImage(
            bitmap = bitmap,
            fullWidth = info.width,
            fullHeight = info.height,
            outputWidth = bitmap.width,
            outputHeight = bitmap.height,
            wasScaledDown = bitmap.width < info.width || bitmap.height < info.height,
        )
    }

    private fun decode(file: File, targetWidth: Int, targetHeight: Int): android.graphics.Bitmap {
        try {
            val source = android.graphics.ImageDecoder.createSource(file)
            val bitmap = android.graphics.ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE)
                decoder.setTargetColorSpace(
                    android.graphics.ColorSpace.get(android.graphics.ColorSpace.Named.SRGB),
                )
                decoder.setTargetSize(targetWidth, targetHeight)
                decoder.setMutableRequired(false)
            }
            if (bitmap.width <= 0 || bitmap.height <= 0) {
                bitmap.recycle()
                throw PhotoDecodeException("The selected photo has invalid dimensions.")
            }
            return bitmap
        } catch (error: PhotoDecodeException) {
            throw error
        } catch (error: OutOfMemoryError) {
            throw PhotoDecodeException(
                "There is not enough free memory to decode this photo safely. Close other apps and try again.",
                error,
            )
        } catch (error: Exception) {
            throw PhotoDecodeException(
                "This JPEG could not be decoded. It may be damaged or use an unsupported colour profile.",
                error,
            )
        }
    }

    companion object {
        const val PREVIEW_MAX_LONG_EDGE = 2048

        private fun fitWithin(width: Int, height: Int, maxLongEdge: Int): Pair<Int, Int> {
            val longest = max(width, height)
            if (longest <= maxLongEdge) return width to height
            val scale = maxLongEdge.toFloat() / longest.toFloat()
            return max(1, (width * scale).roundToInt()) to
                max(1, (height * scale).roundToInt())
        }

        fun previewScale(previewLongEdge: Int, fullLongEdge: Int): Float {
            if (fullLongEdge <= 0) return 1f
            return min(1f, previewLongEdge.toFloat() / fullLongEdge.toFloat())
        }
    }
}
