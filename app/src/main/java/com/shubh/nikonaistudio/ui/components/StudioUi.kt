package com.shubh.nikonaistudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shubh.nikonaistudio.ui.theme.Charcoal700
import com.shubh.nikonaistudio.ui.theme.Charcoal800
import com.shubh.nikonaistudio.ui.theme.Charcoal850
import com.shubh.nikonaistudio.ui.theme.Charcoal950
import com.shubh.nikonaistudio.ui.theme.Gold300
import com.shubh.nikonaistudio.ui.theme.Gold500
import com.shubh.nikonaistudio.ui.theme.MutedSand
import com.shubh.nikonaistudio.ui.theme.WarmWhite

@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold500,
            contentColor = Charcoal950,
            disabledContainerColor = Charcoal700,
            disabledContentColor = MutedSand.copy(alpha = 0.55f),
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun QuietButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (active) Gold500.copy(alpha = 0.18f) else Charcoal800,
            contentColor = when {
                !enabled -> MutedSand.copy(alpha = 0.35f)
                active -> Gold300
                else -> WarmWhite
            },
            disabledContainerColor = Charcoal850,
            disabledContentColor = MutedSand.copy(alpha = 0.35f),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun InfoChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MutedSand,
        modifier = modifier
            .clip(CircleShape)
            .background(Charcoal800)
            .border(1.dp, WarmWhite.copy(alpha = 0.08f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

@Composable
fun StudioChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Charcoal950 else MutedSand,
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) Gold500 else Charcoal800)
            .border(
                width = 1.dp,
                color = if (selected) Gold500 else WarmWhite.copy(alpha = 0.10f),
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Charcoal850)
            .border(width = 1.dp, color = WarmWhite.copy(alpha = 0.08f), shape = shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun Dot(color: Color = Gold500) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color)
            .padding(3.dp),
    )
}
