package com.shubh.nikonaistudio.domain

/**
 * Non-destructive operation history: a stack of JSON-serialisable settings
 * snapshots plus a cursor. Undo/redo only moves the cursor; it never touches
 * the original photo file.
 */
data class EditHistory(
    val states: List<EditSettings> = listOf(EditSettings.DEFAULT),
    val cursor: Int = 0,
) {
    val current: EditSettings
        get() = states[cursor.coerceIn(0, states.lastIndex)]

    val canUndo: Boolean get() = cursor > 0
    val canRedo: Boolean get() = cursor < states.lastIndex

    /**
     * Records a new committed state. A new edit after Undo drops the redo tail.
     * The oldest snapshots are dropped after [MAX_STATES] to bound storage.
     */
    fun commit(settings: EditSettings): EditHistory {
        val next = settings.clamped()
        if (next == current) return this
        val prefix = states.subList(0, cursor + 1)
        val merged = (prefix + next).takeLast(MAX_STATES)
        return EditHistory(states = merged, cursor = merged.lastIndex)
    }

    fun undo(): EditHistory =
        if (canUndo) copy(cursor = cursor - 1) else this

    fun redo(): EditHistory =
        if (canRedo) copy(cursor = cursor + 1) else this

    companion object {
        const val MAX_STATES = 100
        const val FORMAT_VERSION = 1

        fun default(): EditHistory = EditHistory()

        /** Rebuilds a validated history from decoded parts; never throws. */
        fun fromParts(states: List<EditSettings>, cursor: Int): EditHistory {
            if (states.isEmpty()) return default()
            val safeStates = states.takeLast(MAX_STATES).map { it.clamped() }
            val safeCursor = cursor.coerceIn(0, safeStates.lastIndex)
            return EditHistory(states = safeStates, cursor = safeCursor)
        }
    }
}
