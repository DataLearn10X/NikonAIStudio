package com.shubh.nikonaistudio.imaging

import androidx.exifinterface.media.ExifInterface
import java.io.File

/**
 * Copies capture metadata from the imported original to the exported JPEG.
 * The output is normalised to orientation 1, tagged as sRGB and marked with
 * Software = "Nikon AI Studio". The original file is only ever read.
 */
object ExifMetadataWriter {
    private val captureTags = listOf(
        ExifInterface.TAG_IMAGE_DESCRIPTION,
        ExifInterface.TAG_MAKE,
        ExifInterface.TAG_MODEL,
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.TAG_X_RESOLUTION,
        ExifInterface.TAG_Y_RESOLUTION,
        ExifInterface.TAG_RESOLUTION_UNIT,
        ExifInterface.TAG_SOFTWARE,
        ExifInterface.TAG_DATETIME,
        ExifInterface.TAG_ARTIST,
        ExifInterface.TAG_COPYRIGHT,
        ExifInterface.TAG_EXIF_VERSION,
        ExifInterface.TAG_FLASHPIX_VERSION,
        ExifInterface.TAG_DATETIME_ORIGINAL,
        ExifInterface.TAG_DATETIME_DIGITIZED,
        ExifInterface.TAG_EXPOSURE_TIME,
        ExifInterface.TAG_F_NUMBER,
        ExifInterface.TAG_EXPOSURE_PROGRAM,
        ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
        ExifInterface.TAG_EXPOSURE_BIAS_VALUE,
        ExifInterface.TAG_METERING_MODE,
        ExifInterface.TAG_FLASH,
        ExifInterface.TAG_FOCAL_LENGTH,
        ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM,
        ExifInterface.TAG_COLOR_SPACE,
        ExifInterface.TAG_WHITE_BALANCE,
        ExifInterface.TAG_SCENE_CAPTURE_TYPE,
        ExifInterface.TAG_LENS_MAKE,
        ExifInterface.TAG_LENS_MODEL,
        ExifInterface.TAG_LENS_SPECIFICATION,
        ExifInterface.TAG_GPS_VERSION_ID,
        ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_GPS_TIMESTAMP,
    )

    fun copyCaptureMetadata(original: File, output: File) {
        val source = ExifInterface(original)
        val target = ExifInterface(output)
        for (tag in captureTags) {
            val value = try {
                source.getAttribute(tag)
            } catch (error: Exception) {
                null
            } ?: continue
            try {
                target.setAttribute(tag, value)
            } catch (ignored: Exception) {
                // Skip tags the writer cannot represent.
            }
        }
        try {
            source.latLong?.let { latLong ->
                if (latLong.size >= 2) {
                    target.setLatLong(latLong[0], latLong[1])
                }
            }
        } catch (ignored: Exception) {
            // Location is optional.
        }

        // The exported pixels are already upright and converted to sRGB.
        target.setAttribute(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL.toString(),
        )
        target.setAttribute(ExifInterface.TAG_SOFTWARE, "Nikon AI Studio")
        target.setAttribute(ExifInterface.TAG_COLOR_SPACE, "1")
        target.saveAttributes()

        val writtenOrientation = ExifInterface(output).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_UNDEFINED,
        )
        if (writtenOrientation != ExifInterface.ORIENTATION_NORMAL) {
            // Retry once; some unusual maker notes can survive a normal save
            // and confuse the writer.
            val retry = ExifInterface(output)
            retry.setAttribute(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL.toString(),
            )
            retry.saveAttributes()
        }
    }
}
