package com.jarvis.sovereign.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object SovereignColors {
    val BgTop = Color(0xFF101B26)
    val BgBottom = Color(0xFF0A1118)
    val GridLine = Color(0xFF1B2B3A)
    val CardBg = Color(0xCC13202C)
    val CardBorder = Color(0xFF284157)
    val Cyan = Color(0xFF33E1FF)
    val CyanDim = Color(0xFF166F85)
    val Gold = Color(0xFFF2B94B)
    val Green = Color(0xFF2BD98A)
    val Red = Color(0xFFFF5A5F)
    val TextPrimary = Color(0xFFEAF6FF)
    val TextSecondary = Color(0xFF8CA6BC)
}

private val SovereignColorScheme = darkColorScheme(
    primary = SovereignColors.Cyan,
    secondary = SovereignColors.Gold,
    background = SovereignColors.BgBottom,
    surface = SovereignColors.CardBg,
    onPrimary = Color.Black,
    onBackground = SovereignColors.TextPrimary,
    onSurface = SovereignColors.TextPrimary
)

@Composable
fun SovereignTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SovereignColorScheme,
        content = content
    )
}

@Composable
fun SovereignGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SovereignColors.BgTop, SovereignColors.BgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = SovereignColors.GridLine.copy(alpha = 0.35f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = SovereignColors.GridLine.copy(alpha = 0.35f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
        content()
    }
}

fun Modifier.hudCard(): Modifier = this
    .clip(RoundedCornerShape(14.dp))
    .background(SovereignColors.CardBg)
    .border(1.dp, SovereignColors.CardBorder, RoundedCornerShape(14.dp))