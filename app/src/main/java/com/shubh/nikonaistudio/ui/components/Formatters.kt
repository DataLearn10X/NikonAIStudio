package com.shubh.nikonaistudio.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatFileSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    else -> "$bytes B"
}

fun formatTimestamp(timestamp: Long): String =
    SimpleDateFormat("d MMM yyyy · HH:mm", Locale.getDefault()).format(Date(timestamp))

fun formatDuration(milliseconds: Long): String = when {
    milliseconds >= 1000L -> String.format(Locale.US, "%.1f s", milliseconds / 1000.0)
    else -> "$milliseconds ms"
}
