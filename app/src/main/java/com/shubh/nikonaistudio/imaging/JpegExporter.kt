package com.shubh.nikonaistudio.imaging

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.os.SystemClock
import android.provider.MediaStore
import com.shubh.nikonaistudio.data.DiagnosticsLogger
import com.shubh.nikonaistudio.domain.EditSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.min

class ExportException(message: String, cause: Throwable? = null) : IOException(message, cause)

data class ExportResult(
    val uri: Uri,
    val displayName: String,
    val byteCount: Long,
    val elapsedMs: Long,
    val width: Int,
    val height: Int,
    val sourceWidth: Int,
    val sourceHeight: Int,
    val quality: Int,
    val scaledDown: Boolean,
    val originalSha256: String,
)

/**
 * Full-resolution, non-destructive JPEG export.
 *
 * Flow: decode the untouched original at up to 24 MP -> CPU linear-light
 * pipeline -> JPEG at the requested quality -> copy capture metadata and
 * normalise orientation -> write to Pictures/NikonAIStudio with IS_PENDING ->
 * verify the original hash is unchanged. The output is deleted if anything
 * fails or the job is cancelled.
 */
class JpegExporter(
    private val context: Context,
    private val logger: DiagnosticsLogger,
    private val decoder: PhotoDecoder = PhotoDecoder(),
) {
    private val resolver = context.contentResolver
    private val timestampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

    suspend fun export(
        originalPath: String,
        settings: EditSettings,
        quality: Int,
        displayName: String? = null,
        onProgress: (Float) -> Unit = {},
    ): ExportResult = withContext(Dispatchers.Default) {
        require(quality in intArrayOf(90, 95, 100)) { "Unsupported JPEG quality." }
        val startedAt = SystemClock.elapsedRealtime()
        val original = File(originalPath)
        if (!original.isFile) {
            throw ExportException("The imported original is missing. Re-import the photo.")
        }

        logger.log("EXPORT", "start quality=$quality")
        val originalHash = sha256(original)
        onProgress(0.02f)

        val decoded = decoder.decodeForExport(original)
        var outputBitmap: Bitmap? = null
        var tempFile: File? = null
        var insertedUri: Uri? = null
        try {
            currentCoroutineContext().ensureActive()
            val width = decoded.outputWidth
            val height = decoded.outputHeight
            logger.log(
                "EXPORT",
                "decoded ${decoded.fullWidth}x${decoded.fullHeight} -> ${width}x$height" +
                    if (decoded.wasScaledDown) " (24 MP safety limit)" else "",
            )
            onProgress(0.12f)

            var sourcePixels: IntArray? = IntArray(width * height)
            val outputPixels = IntArray(width * height)
            decoded.bitmap.getPixels(sourcePixels!!, 0, width, 0, 0, width, height)
            decoded.bitmap.recycle()

            processPixels(
                src = sourcePixels,
                dst = outputPixels,
                width = width,
                height = height,
                settings = settings,
                onProgress = { fraction -> onProgress(0.15f + fraction * 0.60f) },
            )
            sourcePixels = null
            currentCoroutineContext().ensureActive()
            onProgress(0.76f)

            outputBitmap = Bitmap.createBitmap(outputPixels, width, height, Bitmap.Config.ARGB_8888)
            onProgress(0.80f)

            val temp = File(context.cacheDir, "nikon-export-${UUID.randomUUID()}.jpg")
            tempFile = temp
            FileOutputStream(temp).use { stream ->
                if (!outputBitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)) {
                    throw ExportException("The JPEG encoder failed. No file was saved.")
                }
                stream.flush()
            }
            outputBitmap.recycle()
            outputBitmap = null
            currentCoroutineContext().ensureActive()
            onProgress(0.88f)

            runCatching { ExifMetadataWriter.copyCaptureMetadata(original, temp) }
                .onFailure { logger.log("EXIF", "metadata copy failed: ${it.message}") }
            if (temp.length() <= 0L) {
                throw ExportException("The exported JPEG is empty. No file was saved.")
            }

            val exportedName = buildDisplayName(
                sourceName = displayName?.takeIf { it.isNotBlank() } ?: original.name,
                quality = quality,
            )
            val savedUri = saveToMediaStore(temp, exportedName)
            insertedUri = savedUri
            currentCoroutineContext().ensureActive()
            onProgress(0.98f)

            val hashAfter = sha256(original)
            if (hashAfter != originalHash) {
                insertedUri = null
                deleteQuietly(savedUri)
                throw ExportException(
                    "The original photo changed unexpectedly. The export was discarded.",
                )
            }

            val elapsed = SystemClock.elapsedRealtime() - startedAt
            val result = ExportResult(
                uri = savedUri,
                displayName = exportedName,
                byteCount = temp.length(),
                elapsedMs = elapsed,
                width = width,
                height = height,
                sourceWidth = decoded.fullWidth,
                sourceHeight = decoded.fullHeight,
                quality = quality,
                scaledDown = decoded.wasScaledDown,
                originalSha256 = originalHash,
            )
            logger.log(
                "EXPORT",
                "ok ${exportedName} ${width}x${height} ${result.byteCount}B " +
                    "${elapsed}ms hash=${originalHash.take(12)}…",
            )
            onProgress(1f)
            result
        } catch (cancelled: CancellationException) {
            val pending = insertedUri
            insertedUri = null
            deleteQuietly(pending)
            logger.log("EXPORT", "cancelled")
            throw cancelled
        } catch (error: OutOfMemoryError) {
            val pending = insertedUri
            insertedUri = null
            deleteQuietly(pending)
            logger.log("EXPORT", "out of memory: ${error.message}")
            throw ExportException(
                "There is not enough memory to export this photo. Close other apps and try again.",
                error,
            )
        } catch (error: Exception) {
            val pending = insertedUri
            insertedUri = null
            deleteQuietly(pending)
            logger.log("EXPORT", "failed: ${error.message}")
            if (error is ExportException) throw error
            throw ExportException("Export failed: ${error.message ?: "unknown error"}", error)
        } finally {
            outputBitmap?.takeIf { !it.isRecycled }?.recycle()
            decoded.bitmap.takeIf { !it.isRecycled }?.recycle()
            tempFile?.delete()
        }
    }

    private suspend fun processPixels(
        src: IntArray,
        dst: IntArray,
        width: Int,
        height: Int,
        settings: EditSettings,
        onProgress: (Float) -> Unit,
    ) = coroutineScope {
        val pipeline = ColorPipeline(width, height, settings)
        val threads = Runtime.getRuntime().availableProcessors().coerceIn(1, 8)
        val rowsPerChunk = (height + threads - 1) / threads
        val completedRows = AtomicInteger(0)
        val lastReported = AtomicInteger(-1)
        val jobs = (0 until threads).map { index ->
            launch(Dispatchers.Default) {
                val start = index * rowsPerChunk
                val end = min(height, start + rowsPerChunk)
                if (start >= end) return@launch
                pipeline.process(
                    src = src,
                    dst = dst,
                    startRow = start,
                    endRow = end,
                    onRow = {
                        val done = completedRows.incrementAndGet()
                        if (done % 32 == 0 || done == height) {
                            val percent = (done * 100) / height
                            if (lastReported.getAndSet(percent) != percent) {
                                onProgress(done.toFloat() / height.toFloat())
                            }
                        }
                    },
                    shouldCancel = { !isActive },
                )
                currentCoroutineContext().ensureActive()
            }
        }
        jobs.joinAll()
    }

    private fun saveToMediaStore(temp: File, displayName: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/NikonAIStudio",
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw ExportException("Could not create the export in Pictures/NikonAIStudio.")
        try {
            resolver.openOutputStream(uri, "w")?.use { output ->
                temp.inputStream().use { input -> input.copyTo(output, 256 * 1024) }
                output.flush()
            } ?: throw ExportException("Could not open the export destination.")
            val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
            if (resolver.update(uri, done, null, null) <= 0) {
                throw ExportException("The exported file could not be finalised.")
            }
            return uri
        } catch (error: Exception) {
            deleteQuietly(uri)
            throw error
        }
    }

    private fun deleteQuietly(uri: Uri?) {
        if (uri == null) return
        try {
            resolver.delete(uri, null, null)
        } catch (ignored: Exception) {
            // Best-effort cleanup of a partial export.
        }
    }

    private fun buildDisplayName(sourceName: String, quality: Int): String {
        val withoutExtension = sourceName.substringBeforeLast('.', sourceName)
        val rawBase = withoutExtension
            .take(48)
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('_', '.')
            .ifBlank { "NikonExport" }
        val timestamp = timestampFormat.format(Date())
        return "${rawBase}_NikonAIStudio_q${quality}_$timestamp.jpg"
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { String.format(Locale.US, "%02x", it) }
    }
}
