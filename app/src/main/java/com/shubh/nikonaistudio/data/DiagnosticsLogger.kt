package com.shubh.nikonaistudio.data

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * App-private, shareable diagnostics log. There is no adb in the phone-only
 * workflow, so the log can be shared from the Diagnostics screen.
 *
 * The log is deliberately capped and rotated. Passwords, keystore material and
 * image bytes must never be written here.
 */
class DiagnosticsLogger(context: Context) {
    private val logDir = File(context.filesDir, "diagnostics").apply { mkdirs() }
    private val logFile = File(logDir, "studio.log")
    private val oldLogFile = File(logDir, "studio.log.1")
    private val lock = Any()
    private val timestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun log(tag: String, message: String) {
        val line = "${timestampFormat.format(Date())} [$tag] $message\n"
        synchronized(lock) {
            try {
                rotateIfNeeded()
                logFile.appendText(line)
            } catch (ignored: Exception) {
                // Logging must never crash the app.
            }
        }
    }

    fun read(): String = synchronized(lock) {
        try {
            if (logFile.exists()) logFile.readText() else ""
        } catch (error: Exception) {
            "Could not read the log: ${error.message}"
        }
    }

    fun clear() {
        synchronized(lock) {
            try {
                logFile.delete()
                oldLogFile.delete()
            } catch (ignored: Exception) {
                // Clearing the log is best-effort.
            }
        }
    }

    fun file(): File = logFile

    private fun rotateIfNeeded() {
        if (logFile.exists() && logFile.length() > MAX_BYTES) {
            oldLogFile.delete()
            logFile.renameTo(oldLogFile)
        }
    }

    companion object {
        private const val MAX_BYTES = 512L * 1024L
    }
}
