package com.shubh.nikonaistudio.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shubh.nikonaistudio.R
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
fun HomeScreen(
    versionName: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            StudioHeader()
            HeroCopy()
            PreviewCard()
            FoundationCard()
            NextMilestoneCard()
            StudioFooter(versionName = versionName)
        }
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
private fun PreviewCard() {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.16f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Charcoal800, Charcoal900, Charcoal950),
                ),
            )
            .border(width = 1.dp, color = Gold500.copy(alpha = 0.24f), shape = shape),
    ) {
        // Thin gold shimmer line along the top edge of the preview frame.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Gold500.copy(alpha = 0.65f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.preview_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSand,
                    letterSpacing = 1.5.sp,
                )
                Text(
                    text = stringResource(R.string.preview_phase),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold300,
                    letterSpacing = 1.5.sp,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LensMark(modifier = Modifier.size(128.dp))
                Text(
                    text = stringResource(R.string.preview_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.preview_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.preview_camera),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSand.copy(alpha = 0.8f),
                    letterSpacing = 1.3.sp,
                )
                Text(
                    text = stringResource(R.string.preview_resolution),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold300,
                    letterSpacing = 1.3.sp,
                )
            }
        }
    }
}

@Composable
private fun LensMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val thinStroke = 1.5.dp.toPx()
        val frameColor = WarmWhite.copy(alpha = 0.22f)

        // Minimal camera outline.
        drawRoundRect(
            color = frameColor,
            topLeft = Offset(0f, height * 0.16f),
            size = Size(width, height * 0.68f),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = Stroke(width = thinStroke),
        )
        drawLine(
            color = frameColor,
            start = Offset(width * 0.34f, height * 0.16f),
            end = Offset(width * 0.40f, height * 0.06f),
            strokeWidth = thinStroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = frameColor,
            start = Offset(width * 0.40f, height * 0.06f),
            end = Offset(width * 0.60f, height * 0.06f),
            strokeWidth = thinStroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = frameColor,
            start = Offset(width * 0.60f, height * 0.06f),
            end = Offset(width * 0.66f, height * 0.16f),
            strokeWidth = thinStroke,
            cap = StrokeCap.Round,
        )

        // Lens rings.
        drawCircle(
            color = Gold500.copy(alpha = 0.88f),
            radius = width * 0.225f,
            center = Offset(width * 0.5f, height * 0.5f),
            style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(
            color = Gold500.copy(alpha = 0.38f),
            radius = width * 0.14f,
            center = Offset(width * 0.5f, height * 0.5f),
            style = Stroke(width = thinStroke),
        )
        drawCircle(
            color = Gold300.copy(alpha = 0.92f),
            radius = width * 0.032f,
            center = Offset(width * 0.5f, height * 0.5f),
        )

        // Small recording indicator dot.
        drawCircle(
            color = Gold300.copy(alpha = 0.85f),
            radius = width * 0.018f,
            center = Offset(width * 0.83f, height * 0.29f),
        )
    }
}

@Composable
private fun FoundationCard() {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Charcoal850.copy(alpha = 0.88f))
            .border(width = 1.dp, color = WarmWhite.copy(alpha = 0.08f), shape = shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.foundation_label),
                style = MaterialTheme.typography.labelMedium,
                color = Gold500,
                letterSpacing = 1.5.sp,
            )
            Text(
                text = stringResource(R.string.foundation_title),
                style = MaterialTheme.typography.headlineSmall,
                color = WarmWhite,
            )
            Text(
                text = stringResource(R.string.foundation_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
            )
        }

        HorizontalDivider(color = WarmWhite.copy(alpha = 0.08f))

        FoundationItem(
            title = stringResource(R.string.foundation_item_device_title),
            body = stringResource(R.string.foundation_item_device_body),
        )
        FoundationItem(
            title = stringResource(R.string.foundation_item_offline_title),
            body = stringResource(R.string.foundation_item_offline_body),
        )
        FoundationItem(
            title = stringResource(R.string.foundation_item_originals_title),
            body = stringResource(R.string.foundation_item_originals_body),
        )
    }
}

@Composable
private fun FoundationItem(
    title: String,
    body: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(Gold500),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = WarmWhite,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
            )
        }
    }
}

@Composable
private fun NextMilestoneCard() {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Gold500.copy(alpha = 0.08f))
            .border(width = 1.dp, color = Gold500.copy(alpha = 0.30f), shape = shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.next_label),
            style = MaterialTheme.typography.labelMedium,
            color = Gold300,
            letterSpacing = 1.5.sp,
        )
        Text(
            text = stringResource(R.string.next_title),
            style = MaterialTheme.typography.titleLarge,
            color = WarmWhite,
        )
        Text(
            text = stringResource(R.string.next_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSand,
        )
    }
}

@Composable
private fun StudioFooter(versionName: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider(color = WarmWhite.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(2.dp))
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
