package com.shubh.nikonaistudio.ui.editor

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubh.nikonaistudio.data.DiagnosticsLogger
import com.shubh.nikonaistudio.data.SessionRepository
import com.shubh.nikonaistudio.domain.EditGroup
import com.shubh.nikonaistudio.domain.EditHistory
import com.shubh.nikonaistudio.domain.EditParameter
import com.shubh.nikonaistudio.domain.EditSettings
import com.shubh.nikonaistudio.domain.ExportQuality
import com.shubh.nikonaistudio.domain.PhotoSession
import com.shubh.nikonaistudio.imaging.ExportResult
import com.shubh.nikonaistudio.imaging.JpegExporter
import com.shubh.nikonaistudio.imaging.JpegInfo
import com.shubh.nikonaistudio.imaging.JpegMetadataReader
import com.shubh.nikonaistudio.imaging.PhotoDecoder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data class Running(val progress: Float) : ExportUiState
    data class Success(val result: ExportResult) : ExportUiState
    data class Failure(val message: String) : ExportUiState
}

data class EditorUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val session: PhotoSession? = null,
    val info: JpegInfo? = null,
    val preview: Bitmap? = null,
    val settings: EditSettings = EditSettings.DEFAULT,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val compareMode: Boolean = false,
    val pressingCompare: Boolean = false,
    val exportSheetOpen: Boolean = false,
    val quality: ExportQuality = ExportQuality.DEFAULT,
    val exportState: ExportUiState = ExportUiState.Idle,
    val message: String? = null,
) {
    val showingOriginal: Boolean get() = compareMode || pressingCompare
}

class EditorViewModel(
    private val sessionId: String,
    private val repository: SessionRepository,
    private val decoder: PhotoDecoder,
    private val exporter: JpegExporter,
    private val logger: DiagnosticsLogger,
) : ViewModel() {
    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    private val saveQueue = Channel<PhotoSession>(Channel.CONFLATED)

    // Not tied to viewModelScope: closing the editor must not cancel the last
    // history write. The consumer finishes the queued state and then ends.
    private val saveScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var exportJob: Job? = null

    init {
        saveScope.launch {
            try {
                for (session in saveQueue) {
                    try {
                        repository.saveHistory(session, session.history)
                    } catch (error: Throwable) {
                        logger.log("HISTORY", "save failed: ${error.message}")
                    }
                }
            } finally {
                saveScope.cancel()
            }
        }
        load()
    }

    fun load() {
        _state.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            try {
                val session = withContext(Dispatchers.IO) {
                    repository.getSession(sessionId)
                } ?: throw IOException("This photo is no longer in the library. Import it again.")

                val info = withContext(Dispatchers.IO) {
                    JpegMetadataReader.read(File(session.originalPath))
                }
                val preview = withContext(Dispatchers.IO) {
                    decoder.decodePreview(File(session.originalPath))
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        loadError = null,
                        session = session,
                        info = info,
                        preview = preview,
                        settings = session.history.current,
                        canUndo = session.history.canUndo,
                        canRedo = session.history.canRedo,
                    )
                }
                logger.log(
                    "EDITOR",
                    "opened ${session.displayName} ${info.width}x${info.height} " +
                        "preview=${preview.width}x${preview.height}",
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                logger.log("EDITOR", "load failed: ${error.message}")
                _state.update {
                    it.copy(
                        isLoading = false,
                        loadError = error.message ?: "This photo could not be opened.",
                    )
                }
            }
        }
    }

    fun setParameter(parameter: EditParameter, value: Float) {
        _state.update { current ->
            current.copy(settings = parameter.withValue(current.settings, value))
        }
    }

    /** Called when a slider gesture ends. One gesture = one undo step. */
    fun commit() {
        val session = _state.value.session ?: return
        applyHistory(session.history.commit(_state.value.settings))
    }

    fun undo() {
        val session = _state.value.session ?: return
        applyHistory(session.history.undo())
    }

    fun redo() {
        val session = _state.value.session ?: return
        applyHistory(session.history.redo())
    }

    fun resetAll() {
        val session = _state.value.session ?: return
        applyHistory(session.history.commit(EditSettings.DEFAULT))
    }

    fun resetGroup(group: EditGroup) {
        val session = _state.value.session ?: return
        var settings = _state.value.settings
        EditParameter.entries.filter { it.group == group }.forEach { parameter ->
            settings = parameter.reset(settings)
        }
        applyHistory(session.history.commit(settings))
    }

    fun toggleCompare() {
        _state.update { it.copy(compareMode = !it.compareMode) }
    }

    fun setPressingCompare(pressing: Boolean) {
        if (_state.value.pressingCompare == pressing) return
        _state.update { it.copy(pressingCompare = pressing) }
    }

    fun openExportSheet() {
        if (_state.value.session == null) return
        _state.update { it.copy(exportSheetOpen = true, exportState = ExportUiState.Idle) }
    }

    fun closeExportSheet() {
        _state.update { it.copy(exportSheetOpen = false) }
    }

    fun setQuality(quality: ExportQuality) {
        _state.update { it.copy(quality = quality) }
    }

    fun export() {
        val current = _state.value
        val session = current.session ?: return
        if (current.exportState is ExportUiState.Running) return
        _state.update {
            it.copy(exportSheetOpen = false, exportState = ExportUiState.Running(0f))
        }
        exportJob = viewModelScope.launch {
            try {
                val result = exporter.export(
                    originalPath = session.originalPath,
                    settings = current.settings,
                    quality = current.quality.value,
                    displayName = session.displayName,
                    onProgress = { progress ->
                        _state.update { it.copy(exportState = ExportUiState.Running(progress)) }
                    },
                )
                _state.update { it.copy(exportState = ExportUiState.Success(result)) }
            } catch (cancelled: CancellationException) {
                _state.update {
                    it.copy(exportState = ExportUiState.Idle, message = "Export cancelled.")
                }
                throw cancelled
            } catch (error: Throwable) {
                logger.log("EXPORT", "ui failure: ${error.message}")
                _state.update {
                    it.copy(
                        exportState = ExportUiState.Failure(
                            error.message ?: "The export failed.",
                        ),
                    )
                }
            } finally {
                exportJob = null
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
    }

    fun dismissExportResult() {
        _state.update { it.copy(exportState = ExportUiState.Idle) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun applyHistory(history: EditHistory) {
        val session = _state.value.session ?: return
        if (history == session.history) return
        val updated = session.copy(
            history = history,
            updatedAt = System.currentTimeMillis(),
        )
        _state.update {
            it.copy(
                session = updated,
                settings = history.current,
                canUndo = history.canUndo,
                canRedo = history.canRedo,
            )
        }
        saveQueue.trySend(updated)
    }

    override fun onCleared() {
        saveQueue.close()
        exportJob?.cancel()
    }
}
