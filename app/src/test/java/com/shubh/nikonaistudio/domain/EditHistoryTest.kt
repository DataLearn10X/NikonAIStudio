package com.shubh.nikonaistudio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditHistoryTest {
    private fun exposure(value: Float) = EditSettings(exposure = value)

    @Test
    fun defaultHistoryHasSingleStateAndNoUndoRedo() {
        val history = EditHistory.default()
        assertEquals(1, history.states.size)
        assertEquals(0, history.cursor)
        assertEquals(EditSettings.DEFAULT, history.current)
        assertFalse(history.canUndo)
        assertFalse(history.canRedo)
    }

    @Test
    fun commitAddsStateAndEnablesUndo() {
        val history = EditHistory.default().commit(exposure(0.5f))
        assertEquals(2, history.states.size)
        assertEquals(1, history.cursor)
        assertEquals(0.5f, history.current.exposure)
        assertTrue(history.canUndo)
        assertFalse(history.canRedo)
    }

    @Test
    fun commitWithSameSettingsIsNoOp() {
        val history = EditHistory.default().commit(exposure(0.5f))
        val again = history.commit(exposure(0.5f))
        assertEquals(2, again.states.size)
        assertEquals(1, again.cursor)
    }

    @Test
    fun undoAndRedoMoveCursor() {
        val history = EditHistory.default()
            .commit(exposure(0.5f))
            .commit(exposure(1.0f))
        val undone = history.undo()
        assertEquals(0.5f, undone.current.exposure)
        assertTrue(undone.canUndo)
        assertTrue(undone.canRedo)

        val redone = undone.redo()
        assertEquals(1.0f, redone.current.exposure)
        assertFalse(redone.canRedo)
    }

    @Test
    fun undoAtStartAndRedoAtEndAreNoOps() {
        val history = EditHistory.default()
        assertEquals(history, history.undo())
        assertEquals(history, history.redo())
    }

    @Test
    fun newEditAfterUndoDropsRedoTail() {
        val history = EditHistory.default()
            .commit(exposure(0.5f))
            .commit(exposure(1.0f))
            .undo()
            .commit(exposure(-0.5f))
        assertEquals(3, history.states.size)
        assertEquals(-0.5f, history.current.exposure)
        assertEquals(2, history.cursor)
        assertFalse(history.canRedo)
    }

    @Test
    fun historyIsBoundedToMaxStates() {
        var history = EditHistory.default()
        for (i in 1..150) {
            history = history.commit(EditSettings(contrast = (i % 100).toFloat()))
        }
        assertEquals(EditHistory.MAX_STATES, history.states.size)
        assertEquals(EditHistory.MAX_STATES - 1, history.cursor)
        // The newest state is the most recent commit (150 % 100 = 50).
        assertEquals(50f, history.current.contrast)
    }

    @Test
    fun commitClampsOutOfRangeValues() {
        val history = EditHistory.default().commit(
            EditSettings(
                exposure = 9f,
                contrast = -500f,
                sharpening = -20f,
                texture = 300f,
            ),
        )
        assertEquals(EditSettings.EXPOSURE_MAX, history.current.exposure)
        assertEquals(-100f, history.current.contrast)
        assertEquals(0f, history.current.sharpening)
        assertEquals(100f, history.current.texture)
    }

    @Test
    fun fromPartsValidatesInput() {
        assertEquals(EditHistory.default(), EditHistory.fromParts(emptyList(), 5))

        val history = EditHistory.fromParts(
            states = listOf(EditSettings(exposure = -1f), EditSettings(exposure = 1f)),
            cursor = 99,
        )
        assertEquals(1, history.cursor)
        assertEquals(1f, history.current.exposure)
    }
}
