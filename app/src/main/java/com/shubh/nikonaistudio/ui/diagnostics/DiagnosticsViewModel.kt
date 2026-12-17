package com.shubh.nikonaistudio.ui.diagnostics

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shubh.nikonaistudio.data.DeviceDiagnostics
import com.shubh.nikonaistudio.data.DiagnosticsLogger
import com.shubh.nikonaistudio.data.JpegEncoderCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DiagnosticsUiState(
    val deviceText: String = "",
    val logText: String = "",
    val encoderResults: List<JpegEncoderCheck.Result> = emptyList(),
    val checking: Boolean = false,
    val message: String? = null,
)

class DiagnosticsViewModel(
    context: Context,
    private val logger: DiagnosticsLogger,
    private val encoderCheck: JpegEncoderCheck,
) : ViewModel() {
    private val appContext = context.applicationContext
    private val _uiState = MutableStateFlow(DiagnosticsUiState())
    val uiState: StateFlow<DiagnosticsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val deviceText = withContext(Dispatchers.IO) {
                DeviceDiagnostics.format(DeviceDiagnostics.collect(appContext))
            }
            val logText = withContext(Dispatchers.IO) {
                logger.read().takeLast(MAX_LOG_CHARS)
            }
            _uiState.update { it.copy(deviceText = deviceText, logText = logText) }
        }
    }

    fun runEncoderCheck() {
        if (_uiState.value.checking) return
        _uiState.update { it.copy(checking = true, message = null) }
        viewModelScope.launch {
            try {
                val results = withContext(Dispatchers.IO) {
                    encoderCheck.run().also { list ->
                        logger.log(
                            "JPEG",
                            list.joinToString(" | ") {
                                "q${it.quality}: ${it.sampling}, ${it.bytes}B"
                            },
                        )
                    }
                }
                _uiState.update { it.copy(checking = false, encoderResults = results) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                logger.log("JPEG", "encoder check failed: ${error.message}")
                _uiState.update {
                    it.copy(
                        checking = false,
                        message = error.message ?: "The encoder check failed.",
                    )
                }
            }
        }
    }

    fun clearLog() {
        logger.clear()
        _uiState.update { it.copy(logText = "", message = "Log cleared.") }
    }

    fun shareLog(): Intent? {
        return runCatching {
            if (!logger.file().exists()) {
                logger.log("DIAG", "log file created for sharing")
            }
            val uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                logger.file(),
            )
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Nikon AI Studio diagnostics")
                val text = _uiState.value.logText
                if (text.isNotBlank()) {
                    putExtra(Intent.EXTRA_TEXT, text.take(MAX_SHARE_TEXT_CHARS))
                }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(send, "Share diagnostics log")
        }.getOrElse { error ->
            logger.log("DIAG", "share failed: ${error.message}")
            _uiState.update {
                it.copy(message = "Could not share the log: ${error.message}")
            }
            null
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    companion object {
        private const val MAX_LOG_CHARS = 30_000
        private const val MAX_SHARE_TEXT_CHARS = 20_000
    }
}
