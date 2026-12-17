package com.shubh.nikonaistudio.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

/**
 * Imports a picked photo immediately into app-private storage because Android
 * Photo Picker URI permissions are temporary. The copied file is byte-for-byte
 * identical to the original and is never modified afterwards.
 */
class PhotoStorage(private val context: Context) {
    private val resolver = context.contentResolver

    private val originalsDir: File
        get() = File(context.filesDir, "originals").apply { mkdirs() }

    data class ImportedFile(
        val id: String,
        val file: File,
        val displayName: String,
        val sizeBytes: Long,
    )

    /**
     * Copies [uri] to `files/originals/<uuid>.jpg` and validates that it is a
     * JPEG. Throws [IOException] with a user-readable message on failure.
     */
    fun importFromUri(uri: Uri): ImportedFile {
        val id = UUID.randomUUID().toString()
        val displayName = sanitizeDisplayName(queryDisplayName(uri))
        val temp = File(originalsDir, "$id.part")
        val dest = File(originalsDir, "$id.jpg")

        try {
            val input = resolver.openInputStream(uri)
                ?: throw IOException("Could not open the selected photo.")
            input.use { source ->
                FileOutputStream(temp).use { sink ->
                    val buffer = ByteArray(256 * 1024)
                    var total = 0L
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_IMPORT_BYTES) {
                            throw IOException("This photo is larger than 150 MB and cannot be imported safely.")
                        }
                        sink.write(buffer, 0, read)
                    }
                    sink.flush()
                }
            }
            if (temp.length() == 0L) throw IOException("The selected file is empty.")
            if (!hasJpegSignature(temp)) {
                throw IOException("Please choose a JPEG photo. Other formats are not supported yet.")
            }
            if (!temp.renameTo(dest)) {
                temp.copyTo(dest, overwrite = true)
                temp.delete()
            }
            return ImportedFile(
                id = id,
                file = dest,
                displayName = displayName,
                sizeBytes = dest.length(),
            )
        } catch (t: Throwable) {
            temp.delete()
            dest.delete()
            throw t
        }
    }

    fun deleteOriginal(path: String) {
        val file = File(path)
        val dir = originalsDir.canonicalFile
        val target = runCatching { file.canonicalFile }.getOrNull() ?: return
        if (target.parentFile == dir) target.delete()
    }

    fun fileFor(id: String): File = File(originalsDir, "$id.jpg")

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun sanitizeDisplayName(raw: String?): String {
        val base = (raw ?: "Imported photo.jpg")
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[\\u0000-\\u001F\\u007F]"), "")
            .trim()
        val cleaned = if (base.isBlank()) "Imported photo.jpg" else base
        return cleaned.take(120)
    }

    private fun hasJpegSignature(file: File): Boolean {
        return runCatching {
            file.inputStream().use { input ->
                val header = ByteArray(3)
                if (input.read(header) < 3) return false
                header[0] == 0xFF.toByte() &&
                    header[1] == 0xD8.toByte() &&
                    header[2] == 0xFF.toByte()
            }
        }.getOrDefault(false)
    }

    companion object {
        const val MAX_IMPORT_BYTES = 150L * 1024L * 1024L
    }
}
