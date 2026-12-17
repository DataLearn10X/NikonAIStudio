package com.shubh.nikonaistudio.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubh.nikonaistudio.data.DiagnosticsLogger
import com.shubh.nikonaistudio.data.PhotoStorage
import com.shubh.nikonaistudio.data.SessionRepository
import com.shubh.nikonaistudio.domain.PhotoSession
import com.shubh.nikonaistudio.imaging.JpegMetadataReader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HomeUiState(
    val sessions: List<PhotoSession> = emptyList(),
    val importing: Boolean = false,
    val message: String? = null,
    val openSessionId: String? = null,
)

class HomeViewModel(
    private val repository: SessionRepository,
    private val photoStorage: PhotoStorage,
    private val logger: DiagnosticsLogger,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeSessions()
                .catch { error ->
                    logger.log("LIBRARY", "observe failed: ${error.message}")
                    _uiState.update { it.copy(message = "Could not read the photo library.") }
                }
                .collect { sessions ->
                    _uiState.update { it.copy(sessions = sessions) }
                }
        }
    }

    fun import(uri: Uri) {
        if (_uiState.value.importing) return
        _uiState.update { it.copy(importing = true, message = null) }
        viewModelScope.launch {
            try {
                val session = withContext(Dispatchers.IO) {
                    val imported = photoStorage.importFromUri(uri)
                    try {
                        val info = JpegMetadataReader.read(imported.file)
                        repository.createSession(
                            imported = imported,
                            width = info.width,
                            height = info.height,
                        ).also {
                            logger.log(
                                "IMPORT",
                                "ok ${it.displayName} ${info.width}x${info.height} " +
                                    "${imported.sizeBytes}B orientation=${info.orientation}",
                            )
                        }
                    } catch (error: Throwable) {
                        photoStorage.deleteOriginal(imported.file.absolutePath)
                        throw error
                    }
                }
                _uiState.update {
                    it.copy(importing = false, openSessionId = session.id)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                logger.log("IMPORT", "failed: ${error.message}")
                _uiState.update {
                    it.copy(
                        importing = false,
                        message = error.message ?: "The photo could not be imported.",
                    )
                }
            }
        }
    }

    fun delete(session: PhotoSession) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { repository.deleteSession(session) }
                logger.log("LIBRARY", "deleted ${session.displayName}")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                logger.log("LIBRARY", "delete failed: ${error.message}")
                _uiState.update {
                    it.copy(message = "Could not delete this photo: ${error.message}")
                }
            }
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun consumeOpenSession() {
        _uiState.update { it.copy(openSessionId = null) }
    }
}
