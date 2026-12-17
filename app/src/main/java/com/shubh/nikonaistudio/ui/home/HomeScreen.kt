package com.shubh.nikonaistudio.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.shubh.nikonaistudio.AppContainer
import com.shubh.nikonaistudio.BuildConfig
import com.shubh.nikonaistudio.R
import com.shubh.nikonaistudio.domain.PhotoSession
import com.shubh.nikonaistudio.ui.components.GoldButton
import com.shubh.nikonaistudio.ui.components.InfoChip
import com.shubh.nikonaistudio.ui.components.StudioCard
import com.shubh.nikonaistudio.ui.components.formatFileSize
import com.shubh.nikonaistudio.ui.components.formatTimestamp
import com.shubh.nikonaistudio.ui.theme.Charcoal800
import com.shubh.nikonaistudio.ui.theme.Charcoal850
import com.shubh.nikonaistudio.ui.theme.Charcoal900
import com.shubh.nikonaistudio.ui.theme.Charcoal950
import com.shubh.nikonaistudio.ui.theme.Gold300
import com.shubh.nikonaistudio.ui.theme.Gold500
import com.shubh.nikonaistudio.ui.theme.MutedSand
import com.shubh.nikonaistudio.ui.theme.SuccessGreen
import com.shubh.nikonaistudio.ui.theme.WarmWhite


@Composable
fun HomeRoute(
    container: AppContainer,
    onOpenSession: (String) -> Unit,
    onOpenDiagnostics: () -> Unit,
) {
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    repository = container.sessionRepository,
                    photoStorage = container.photoStorage,
                    logger = container.logger,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) viewModel.import(uri)
    }

    LaunchedEffect(state.message) {
        state.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }
    LaunchedEffect(state.openSessionId) {
        state.openSessionId?.let { sessionId ->
            viewModel.consumeOpenSession()
            onOpenSession(sessionId)
        }
    }

    HomeScreen(
        state = state,
        versionName = BuildConfig.VERSION_NAME,
        onImportClick = {
            launcher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        onOpenSession = onOpenSession,
        onDeleteSession = viewModel::delete,
        onOpenDiagnostics = onOpenDiagnostics,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    versionName: String,
    onImportClick: () -> Unit,
    onOpenSession: (String) -> Unit,
    onDeleteSession: (PhotoSession) -> Unit,
    onOpenDiagnostics: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    var deleteTarget by remember { mutableStateOf<PhotoSession?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Charcoal950,
                        0.45f to Charcoal900,
                        1.0f to Charcoal950,
                    ),
                ),
            ),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { StudioHeader() }
            item { HeroCopy() }
            item { ImportCard(onImportClick = onImportClick, enabled = !state.importing) }
            item { RecentHeader(count = state.sessions.size) }

            if (state.sessions.isEmpty()) {
                item { EmptyLibrary() }
            } else {
                items(state.sessions, key = { it.id }) { session ->
                    SessionCard(
                        session = session,
                        onClick = { onOpenSession(session.id) },
                        onDelete = { deleteTarget = session },
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                StudioFooter(
                    versionName = versionName,
                    onOpenDiagnostics = onOpenDiagnostics,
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

        if (state.importing) {
            ImportOverlay()
        }
    }

    deleteTarget?.let { session ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteTarget = null
                        onDeleteSession(session)
                    },
                ) {
                    Text(stringResource(R.string.delete_confirm), color = Gold300)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            containerColor = Charcoal850,
            titleContentColor = WarmWhite,
            textContentColor = MutedSand,
        )
    }
}

@Composable
private fun StudioHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(Gold500),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.brand_overline),
            style = MaterialTheme.typography.labelMedium,
            color = Gold300,
            letterSpacing = 1.8.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.badge_offline),
            style = MaterialTheme.typography.labelSmall,
            color = SuccessGreen,
            letterSpacing = 1.4.sp,
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = SuccessGreen.copy(alpha = 0.38f),
                    shape = CircleShape,
                )
                .padding(horizontal = 11.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun HeroCopy() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.home_headline),
            style = MaterialTheme.typography.displayMedium,
            color = WarmWhite,
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MutedSand,
        )
    }
}

@Composable
private fun ImportCard(
    onImportClick: () -> Unit,
    enabled: Boolean,
) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Charcoal800, Charcoal850, Charcoal900),
                ),
            )
            .border(width = 1.dp, color = Gold500.copy(alpha = 0.28f), shape = shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Gold500.copy(alpha = 0.14f))
                    .border(1.dp, Gold500.copy(alpha = 0.40f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Gold300,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(R.string.import_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite,
                )
                Text(
                    text = stringResource(R.string.import_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand,
                )
            }
        }

        GoldButton(
            text = stringResource(R.string.import_button),
            onClick = onImportClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.import_limit),
            style = MaterialTheme.typography.bodySmall,
            color = MutedSand.copy(alpha = 0.72f),
        )
    }
}

@Composable
private fun RecentHeader(count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.recent_title),
            style = MaterialTheme.typography.titleMedium,
            color = WarmWhite,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (count > 0) {
            Text(
                text = pluralStringResource(R.plurals.recent_count, count, count),
                style = MaterialTheme.typography.labelMedium,
                color = Gold300,
            )
        }
    }
}

@Composable
private fun EmptyLibrary() {
    StudioCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.recent_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = WarmWhite,
        )
        Text(
            text = stringResource(R.string.recent_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSand,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoChip(text = stringResource(R.string.empty_chip_jpeg))
            InfoChip(text = stringResource(R.string.empty_chip_exif))
            InfoChip(text = stringResource(R.string.empty_chip_offline))
        }
    }
}

@Composable
private fun SessionCard(
    session: PhotoSession,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Charcoal850)
            .border(width = 1.dp, color = WarmWhite.copy(alpha = 0.08f), shape = shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Charcoal900)
                .border(1.dp, Gold500.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "JPEG",
                style = MaterialTheme.typography.labelSmall,
                color = Gold300,
                letterSpacing = 0.8.sp,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = session.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = WarmWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.session_meta,
                    session.width,
                    session.height,
                    formatFileSize(session.fileSizeBytes),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSand,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatTimestamp(session.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSand.copy(alpha = 0.72f),
                )
                if (session.isEdited) {
                    Text(
                        text = stringResource(R.string.session_edited),
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold300,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .border(1.dp, Gold500.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
        }
        TextButton(onClick = onDelete) {
            Text(
                text = stringResource(R.string.delete),
                style = MaterialTheme.typography.labelMedium,
                color = MutedSand,
            )
        }
    }
}

@Composable
private fun StudioFooter(
    versionName: String,
    onOpenDiagnostics: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color = WarmWhite.copy(alpha = 0.08f))
        TextButton(
            onClick = onOpenDiagnostics,
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.diagnostics),
                style = MaterialTheme.typography.labelLarge,
                color = Gold300,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(
            text = stringResource(R.string.footer_version, versionName),
            style = MaterialTheme.typography.labelMedium,
            color = MutedSand,
        )
        Text(
            text = stringResource(R.string.footer_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MutedSand.copy(alpha = 0.72f),
        )
    }
}

@Composable
private fun ImportOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Charcoal950.copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CircularProgressIndicator(color = Gold500)
            Text(
                text = stringResource(R.string.importing_title),
                style = MaterialTheme.typography.titleLarge,
                color = WarmWhite,
            )
            Text(
                text = stringResource(R.string.importing_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
            )
        }
    }
}


