package com.dayora.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.ui.theme.LocalAnimationsEnabled
import com.dayora.app.ui.theme.LocalDayoraCorner
import com.dayora.app.ui.theme.LocalDayoraPalette

@Composable
fun DayoraGradientBackground(content: @Composable () -> Unit) {
    val palette = LocalDayoraPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.background, palette.backgroundGradientEnd)
                )
            )
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalDayoraPalette.current
    val corner = LocalDayoraCorner.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner),
        color = palette.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (accentBorder) palette.primary.copy(alpha = 0.55f) else palette.border
        ),
        shadowElevation = if (palette.isDark) 6.dp else 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun AnimatedProgressRing(
    progress: Float,
    size: Dp = 84.dp,
    strokeWidth: Dp = 9.dp,
    label: String? = null
) {
    val palette = LocalDayoraPalette.current
    val animEnabled = LocalAnimationsEnabled.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = if (animEnabled) 750 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "ring_progress"
    )

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = palette.surfaceVariant,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(palette.primary, palette.secondary, palette.primary)),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = label ?: "${(animatedProgress * 100).toInt()}%",
            color = palette.textPrimary,
            fontSize = if (size >= 76.dp) 18.sp else 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SectionHeader(title: String, actionText: String? = null, onAction: (() -> Unit)? = null) {
    val palette = LocalDayoraPalette.current
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = palette.textPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        if (actionText != null && onAction != null) {
            androidx.compose.material3.TextButton(onClick = onAction) {
                Text(actionText, color = palette.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
