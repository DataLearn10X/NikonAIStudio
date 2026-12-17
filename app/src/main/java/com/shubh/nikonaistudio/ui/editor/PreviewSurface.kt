package com.shubh.nikonaistudio.ui.editor

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.shubh.nikonaistudio.R
import com.shubh.nikonaistudio.domain.EditSettings
import com.shubh.nikonaistudio.imaging.PreviewShader
import com.shubh.nikonaistudio.ui.theme.Charcoal950
import com.shubh.nikonaistudio.ui.theme.MutedSand
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Draws the preview proxy through the AGSL shader, or the untouched bitmap
 * while the user holds to compare. If the shader cannot compile on a device,
 * the bitmap fallback keeps the editor usable and the export still applies all
 * edits on the CPU.
 */
@Composable
fun EditorPreview(
    bitmap: Bitmap,
    settings: EditSettings,
    showOriginal: Boolean,
    fullWidth: Int,
    fullHeight: Int,
    onPressChange: (Boolean) -> Unit,
    onShaderError: (Throwable) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shaderResult = remember(bitmap) { runCatching { PreviewShader(bitmap) } }
    val shader = shaderResult.getOrNull()
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    val previewLongEdge = max(bitmap.width, bitmap.height)
    val fullLongEdge = max(fullWidth, fullHeight)

    LaunchedEffect(shaderResult) {
        shaderResult.exceptionOrNull()?.let(onShaderError)
    }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            onPressChange(true)
                            try {
                                tryAwaitRelease()
                            } finally {
                                onPressChange(false)
                            }
                        },
                    )
                },
        ) {
            if (showOriginal || shader == null) {
                drawImage(
                    image = imageBitmap,
                    dstSize = IntSize(
                        size.width.roundToInt().coerceAtLeast(1),
                        size.height.roundToInt().coerceAtLeast(1),
                    ),
                )
            } else {
                shader.prepare(
                    settings = settings,
                    canvasWidth = size.width,
                    canvasHeight = size.height,
                    previewLongEdge = previewLongEdge,
                    fullLongEdge = fullLongEdge,
                )
                drawRect(
                    brush = ShaderBrush(shader.shader),
                    size = size,
                )
            }
        }

        if (shader == null) {
            Text(
                text = stringResource(R.string.shader_fallback),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSand,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Charcoal950.copy(alpha = 0.78f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}
