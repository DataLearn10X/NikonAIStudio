package com.shubh.nikonaistudio.domain

/**
 * One imported photo. [originalPath] points at the untouched byte-for-byte
 * copy in app-private storage; [history] holds the non-destructive operation
 * stack for it.
 */
data class PhotoSession(
    val id: String,
    val originalPath: String,
    val displayName: String,
    val importedAt: Long,
    val updatedAt: Long,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val history: EditHistory,
) {
    val currentSettings: EditSettings get() = history.current

    /** True once the user has committed at least one edit state. */
    val isEdited: Boolean get() = history.states.size > 1
}
