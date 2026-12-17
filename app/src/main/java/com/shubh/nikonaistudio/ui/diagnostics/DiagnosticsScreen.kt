package com.shubh.nikonaistudio.ui.diagnostics

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.shubh.nikonaistudio.AppContainer
import com.shubh.nikonaistudio.R
import com.shubh.nikonaistudio.ui.components.GoldButton
import com.shubh.nikonaistudio.ui.components.QuietButton
import com.shubh.nikonaistudio.ui.components.StudioCard
import com.shubh.nikonaistudio.ui.components.formatFileSize
import com.shubh.nikonaistudio.ui.theme.Charcoal900
import com.shubh.nikonaistudio.ui.theme.Charcoal950
import com.shubh.nikonaistudio.ui.theme.Gold300
import com.shubh.nikonaistudio.ui.theme.Gold500
import com.shubh.nikonaistudio.ui.theme.MutedSand
import com.shubh.nikonaistudio.ui.theme.WarmWhite

@Composable
fun DiagnosticsRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: DiagnosticsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                DiagnosticsViewModel(
                    context = context.applicationContext,
                    logger = container.logger,
                    encoderCheck = container.jpegEncoderCheck,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }

    DiagnosticsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        onRunEncoderCheck = viewModel::runEncoderCheck,
        onShareLog = {
            val intent = viewModel.shareLog()
            if (intent != null) {
                try {
                    context.startActivity(intent)
                } catch (error: Exception) {
                    Toast.makeText(
                        context,
                        "Could not open the share sheet: ${error.message}",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        },
        onClearLog = viewModel::clearLog,
    )
}

@Composable
private fun DiagnosticsScreen(
    state: DiagnosticsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRunEncoderCheck: () -> Unit,
    onShareLog: () -> Unit,
    onClearLog: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Charcoal950,
                        0.5f to Charcoal900,
                        1.0f to Charcoal950,
                    ),
                ),
            ),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QuietButton(text = stringResource(R.string.back), onClick = onBack)
                    Spacer(modifier = Modifier.weight(1f))
                    QuietButton(
                        text = stringResource(R.string.diagnostics_refresh),
                        onClick = onRefresh,
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.diagnostics_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = WarmWhite,
                    )
                    Text(
                        text = stringResource(R.string.diagnostics_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSand,
                    )
                }
            }
            item { DeviceCard(state.deviceText) }
            item {
                EncoderCard(
                    state = state,
                    onRunEncoderCheck = onRunEncoderCheck,
                )
            }
            item {
                LogCard(
                    state = state,
                    onShareLog = onShareLog,
                    onClearLog = onClearLog,
                )
            }
            item {
                Text(
                    text = stringResource(R.string.diagnostics_privacy),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSand.copy(alpha = 0.72f),
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
        )
    }
}

@Composable
private fun DeviceCard(deviceText: String) {
    StudioCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.diagnostics_device_title),
            style = MaterialTheme.typography.titleMedium,
            color = WarmWhite,
        )
        SelectionContainer {
            Text(
                text = deviceText.ifBlank { "…" },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 18.sp,
                ),
                color = MutedSand,
            )
        }
    }
}

@Composable
private fun EncoderCard(
    state: DiagnosticsUiState,
    onRunEncoderCheck: () -> Unit,
) {
    StudioCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.diagnostics_encoder_title),
            style = MaterialTheme.typography.titleMedium,
            color = WarmWhite,
        )
        Text(
            text = stringResource(R.string.diagnostics_encoder_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSand,
        )
        GoldButton(
            text = stringResource(R.string.diagnostics_run_check),
            onClick = onRunEncoderCheck,
            enabled = !state.checking,
        )
        if (state.checking) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    color = Gold500,
                    strokeWidth = 2.dp,
                    modifier = Modifier.height(20.dp),
                )
                Text(
                    text = stringResource(R.string.diagnostics_checking),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand,
                )
            }
        } else if (state.encoderResults.isEmpty()) {
            Text(
                text = stringResource(R.string.diagnostics_not_run),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSand.copy(alpha = 0.72f),
            )
        } else {
            HorizontalDivider(color = WarmWhite.copy(alpha = 0.08f))
            state.encoderResults.forEach { result ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Q${result.quality}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Gold300,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${result.width} × ${result.height}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = result.sampling,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmWhite,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = formatFileSize(result.bytes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand,
                    )
                }
            }
        }
    }
}

@Composable
private fun LogCard(
    state: DiagnosticsUiState,
    onShareLog: () -> Unit,
    onClearLog: () -> Unit,
) {
    StudioCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.diagnostics_log_title),
            style = MaterialTheme.typography.titleMedium,
            color = WarmWhite,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuietButton(
                text = stringResource(R.string.diagnostics_share_log),
                onClick = onShareLog,
            )
            QuietButton(
                text = stringResource(R.string.diagnostics_clear_log),
                onClick = onClearLog,
            )
        }
        SelectionContainer {
            Text(
                text = state.logText.ifBlank { stringResource(R.string.diagnostics_log_empty) },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 17.sp,
                ),
                color = MutedSand,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
            )
        }
    }
}
