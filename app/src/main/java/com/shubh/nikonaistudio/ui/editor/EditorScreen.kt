package com.shubh.nikonaistudio.ui.editor

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.shubh.nikonaistudio.AppContainer
import com.shubh.nikonaistudio.R
import com.shubh.nikonaistudio.domain.EditGroup
import com.shubh.nikonaistudio.domain.EditParameter
import com.shubh.nikonaistudio.domain.EditSettings
import com.shubh.nikonaistudio.domain.ExportQuality
import com.shubh.nikonaistudio.ui.components.GoldButton
import com.shubh.nikonaistudio.ui.components.QuietButton
import com.shubh.nikonaistudio.ui.components.StudioChip
import com.shubh.nikonaistudio.ui.components.formatDuration
import com.shubh.nikonaistudio.ui.components.formatFileSize
import com.shubh.nikonaistudio.ui.theme.Charcoal700
import com.shubh.nikonaistudio.ui.theme.Charcoal800
import com.shubh.nikonaistudio.ui.theme.Charcoal850
import com.shubh.nikonaistudio.ui.theme.Charcoal900
import com.shubh.nikonaistudio.ui.theme.Charcoal950
import com.shubh.nikonaistudio.ui.theme.Gold300
import com.shubh.nikonaistudio.ui.theme.Gold500
import com.shubh.nikonaistudio.ui.theme.MutedSand
import com.shubh.nikonaistudio.ui.theme.SuccessGreen
import com.shubh.nikonaistudio.ui.theme.WarmWhite
import kotlinx.coroutines.delay

@Composable
fun EditorRoute(
    container: AppContainer,
    sessionId: String,
    onBack: () -> Unit,
) {
    val viewModel: EditorViewModel = viewModel(
        key = "editor-$sessionId",
        factory = viewModelFactory {
            initializer {
                EditorViewModel(
                    sessionId = sessionId,
                    repository = container.sessionRepository,
                    decoder = container.photoDecoder,
                    exporter = container.jpegExporter,
                    logger = container.logger,
                )
            }
        },
    )
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    EditorScreen(
        state = state,
        viewModel = viewModel,
        onBack = onBack,
        onOpenExported = { uri -> openImage(context, uri) },
        onShaderError = { error ->
            container.logger.log("SHADER", "preview compile failed: ${error.message}")
        },
    )
}

@Composable
private fun EditorScreen(
    state: EditorUiState,
    viewModel: EditorViewModel,
    onBack: () -> Unit,
    onOpenExported: (Uri) -> Unit,
    onShaderError: (Throwable) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Charcoal950),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            EditorTopBar(state = state, viewModel = viewModel, onBack = onBack)
            PreviewArea(
                state = state,
                viewModel = viewModel,
                onShaderError = onShaderError,
                modifier = Modifier.weight(1f),
            )
            ControlPanel(state = state, viewModel = viewModel)
        }

        if (state.isLoading) {
            LoadingOverlay()
        }
        state.loadError?.let { error ->
            LoadErrorOverlay(
                message = error,
                onBack = onBack,
                onRetry = viewModel::load,
            )
        }

        when (val export = state.exportState) {
            is ExportUiState.Running -> ExportProgressOverlay(
                progress = export.progress,
                onCancel = viewModel::cancelExport,
            )
            is ExportUiState.Success -> ExportSuccessDialog(
                state = export.result,
                onOpen = {
                    onOpenExported(export.result.uri)
                    viewModel.dismissExportResult()
                },
                onDismiss = viewModel::dismissExportResult,
            )
            is ExportUiState.Failure -> ExportFailureDialog(
                message = export.message,
                onDismiss = viewModel::dismissExportResult,
            )
            ExportUiState.Idle -> Unit
        }

        if (state.exportSheetOpen) {
            ExportSheet(state = state, viewModel = viewModel)
        }

        state.message?.let { message ->
            MessageBanner(
                message = message,
                onConsume = viewModel::consumeMessage,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun EditorTopBar(
    state: EditorUiState,
    viewModel: EditorViewModel,
    onBack: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuietButton(text = stringResource(R.string.back), onClick = onBack)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.session?.displayName ?: stringResource(R.string.editor_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val info = state.info
                if (info != null) {
                    Text(
                        text = stringResource(
                            R.string.editor_meta,
                            info.width,
                            info.height,
                            info.cameraLabel.ifBlank { "JPEG" },
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSand,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            GoldButton(
                text = stringResource(R.string.export),
                onClick = viewModel::openExportSheet,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuietButton(
                text = stringResource(R.string.undo),
                onClick = viewModel::undo,
                enabled = state.canUndo,
            )
            QuietButton(
                text = stringResource(R.string.redo),
                onClick = viewModel::redo,
                enabled = state.canRedo,
            )
            QuietButton(
                text = if (state.compareMode) {
                    stringResource(R.string.before)
                } else {
                    stringResource(R.string.compare)
                },
                onClick = viewModel::toggleCompare,
                active = state.compareMode,
            )
            Spacer(modifier = Modifier.weight(1f))
            QuietButton(
                text = stringResource(R.string.reset),
                onClick = viewModel::resetAll,
                enabled = !state.settings.isDefault,
            )
        }
    }
}

@Composable
private fun PreviewArea(
    state: EditorUiState,
    viewModel: EditorViewModel,
    onShaderError: (Throwable) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        val preview = state.preview
        if (preview == null) {
            CircularProgressIndicator(color = Gold500)
            return@Box
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val imageRatio = preview.width.toFloat() / preview.height.toFloat()
            val availableRatio = maxWidth.value / maxHeight.value
            val imageModifier = if (imageRatio >= availableRatio) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageRatio)
            } else {
                Modifier
                    .fillMaxHeight()
                    .aspectRatio(imageRatio)
            }
            Box(
                modifier = imageModifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black),
            ) {
                EditorPreview(
                    bitmap = preview,
                    settings = state.settings,
                    showOriginal = state.showingOriginal,
                    fullWidth = state.info?.width ?: preview.width,
                    fullHeight = state.info?.height ?: preview.height,
                    onPressChange = viewModel::setPressingCompare,
                    onShaderError = onShaderError,
                    modifier = Modifier.fillMaxSize(),
                )

                PreviewBadge(
                    text = if (state.showingOriginal) {
                        stringResource(R.string.before)
                    } else {
                        stringResource(R.string.after)
                    },
                    active = state.showingOriginal,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                )

                Text(
                    text = stringResource(
                        R.string.preview_proxy_size,
                        preview.width,
                        preview.height,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmWhite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(Charcoal950.copy(alpha = 0.55f))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                )

                if (!state.showingOriginal) {
                    Text(
                        text = stringResource(R.string.hold_to_compare),
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmWhite,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Charcoal950.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewBadge(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = if (active) Charcoal950 else Gold300,
        letterSpacing = 1.2.sp,
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (active) Gold300.copy(alpha = 0.92f) else Charcoal950.copy(alpha = 0.58f),
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

@Composable
private fun ControlPanel(
    state: EditorUiState,
    viewModel: EditorViewModel,
) {
    var selectedGroup by rememberSaveable { mutableStateOf(EditGroup.LIGHT) }
    val shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Charcoal900)
            .border(
                width = 1.dp,
                color = WarmWhite.copy(alpha = 0.06f),
                shape = shape,
            )
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            EditGroup.entries.forEach { group ->
                GroupTab(
                    group = group,
                    selected = selectedGroup == group,
                    onClick = { selectedGroup = group },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        EditParameter.entries
            .filter { it.group == selectedGroup }
            .forEach { parameter ->
                ParameterSlider(
                    parameter = parameter,
                    settings = state.settings,
                    viewModel = viewModel,
                )
            }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.undo_step_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MutedSand.copy(alpha = 0.65f),
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { viewModel.resetGroup(selectedGroup) }) {
                Text(
                    text = stringResource(R.string.reset_group, selectedGroup.label),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold300,
                )
            }
        }
    }
}

@Composable
private fun GroupTab(
    group: EditGroup,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = group.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Gold300 else MutedSand,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(2.dp)
                .clip(CircleShape)
                .background(if (selected) Gold500 else Color.Transparent),
        )
    }
}

// The value-based Slider overload keeps undo/reset/reset-group changes in sync
// automatically. The newer SliderState overload would need manual two-way sync.
@Suppress("DEPRECATION")
@Composable
private fun ParameterSlider(
    parameter: EditParameter,
    settings: EditSettings,
    viewModel: EditorViewModel,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = parameter.label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedSand,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = parameter.format(parameter.valueOf(settings)),
                style = MaterialTheme.typography.labelMedium,
                color = Gold300,
            )
        }
        Slider(
            value = parameter.valueOf(settings),
            onValueChange = { value -> viewModel.setParameter(parameter, value) },
            onValueChangeFinished = viewModel::commit,
            valueRange = parameter.min..parameter.max,
            colors = SliderDefaults.colors(
                thumbColor = Gold300,
                activeTrackColor = Gold500,
                inactiveTrackColor = Charcoal700,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportSheet(
    state: EditorUiState,
    viewModel: EditorViewModel,
) {
    ModalBottomSheet(
        onDismissRequest = viewModel::closeExportSheet,
        containerColor = Charcoal900,
        contentColor = WarmWhite,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = MutedSand.copy(alpha = 0.5f))
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.export_title),
                style = MaterialTheme.typography.headlineSmall,
                color = WarmWhite,
            )
            Text(
                text = stringResource(R.string.export_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
            )
            Text(
                text = stringResource(R.string.export_quality_label),
                style = MaterialTheme.typography.labelMedium,
                color = Gold300,
                letterSpacing = 1.4.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExportQuality.entries.forEach { quality ->
                    StudioChip(
                        text = quality.label,
                        selected = state.quality == quality,
                        onClick = { viewModel.setQuality(quality) },
                    )
                }
            }
            Text(
                text = stringResource(R.string.export_quality_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSand,
            )
            Text(
                text = stringResource(R.string.export_destination),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSand.copy(alpha = 0.78f),
            )
            GoldButton(
                text = stringResource(R.string.export_start),
                onClick = viewModel::export,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ExportProgressOverlay(
    progress: Float,
    onCancel: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Charcoal950.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            CircularProgressIndicator(color = Gold500)
            Text(
                text = stringResource(
                    R.string.export_running,
                    (progress.coerceIn(0f, 1f) * 100f).toInt(),
                ),
                style = MaterialTheme.typography.titleLarge,
                color = WarmWhite,
            )
            Text(
                text = stringResource(R.string.export_running_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
            )
            TextButton(onClick = onCancel) {
                Text(
                    text = stringResource(R.string.export_cancel),
                    color = Gold300,
                )
            }
        }
    }
}

@Composable
private fun ExportSuccessDialog(
    state: com.shubh.nikonaistudio.imaging.ExportResult,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.export_complete)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = state.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmWhite,
                )
                Text(
                    text = stringResource(
                        R.string.export_result_meta,
                        state.width,
                        state.height,
                        state.quality,
                        formatFileSize(state.byteCount),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSand,
                )
                Text(
                    text = stringResource(
                        R.string.export_result_time,
                        formatDuration(state.elapsedMs),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSand,
                )
                if (state.scaledDown) {
                    Text(
                        text = stringResource(R.string.export_scaled),
                        style = MaterialTheme.typography.bodySmall,
                        color = Gold300,
                    )
                }
                Text(
                    text = stringResource(R.string.export_original_verified),
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreen,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onOpen) {
                Text(stringResource(R.string.export_open), color = Gold300)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.export_done))
            }
        },
        containerColor = Charcoal850,
        titleContentColor = WarmWhite,
        textContentColor = MutedSand,
    )
}

@Composable
private fun ExportFailureDialog(
    message: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.export_failed)) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close), color = Gold300)
            }
        },
        containerColor = Charcoal850,
        titleContentColor = WarmWhite,
        textContentColor = MutedSand,
    )
}

@Composable
private fun LoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Charcoal950.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CircularProgressIndicator(color = Gold500)
            Text(
                text = stringResource(R.string.editor_loading),
                style = MaterialTheme.typography.titleMedium,
                color = WarmWhite,
            )
        }
    }
}

@Composable
private fun LoadErrorOverlay(
    message: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Charcoal950.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.editor_error_title),
                style = MaterialTheme.typography.headlineSmall,
                color = WarmWhite,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuietButton(text = stringResource(R.string.back), onClick = onBack)
                GoldButton(text = stringResource(R.string.retry), onClick = onRetry)
            }
        }
    }
}

@Composable
private fun MessageBanner(
    message: String,
    onConsume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(message) {
        delay(3500)
        onConsume()
    }
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = WarmWhite,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Charcoal800)
            .border(1.dp, Gold500.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    )
}

private fun openImage(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "image/jpeg")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val launched = runCatching { context.startActivity(intent) }.isSuccess
    if (!launched) {
        Toast.makeText(
            context,
            context.getString(R.string.export_no_viewer),
            Toast.LENGTH_SHORT,
        ).show()
    }
}
