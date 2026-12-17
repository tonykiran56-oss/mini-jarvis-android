package com.jarvis.sovereign.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jarvis.sovereign.model.OrbState
import com.jarvis.sovereign.ui.theme.SovereignColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SovereignOrb(
    state: OrbState,
    size: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "orb")
    val speedMs = when (state) {
        OrbState.IDLE -> 9000
        OrbState.LISTENING -> 4000
        OrbState.THINKING -> 2200
        OrbState.SPEAKING -> 3000
    }
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(speedMs, easing = LinearEasing)
        ),
        label = "rotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = if (state == OrbState.IDLE) 1.0f else 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val coreColor = when (state) {
        OrbState.IDLE -> SovereignColors.Cyan
        OrbState.LISTENING -> SovereignColors.Green
        OrbState.THINKING -> SovereignColors.Gold
        OrbState.SPEAKING -> SovereignColors.Cyan
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.45f
        val coreR = outerR * 0.60f * pulse

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    coreColor.copy(alpha = 0.45f),
                    SovereignColors.CyanDim.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = outerR
            ),
            radius = outerR,
            center = Offset(cx, cy)
        )

        rotate(rotation, pivot = Offset(cx, cy)) {
            drawArc(
                color = SovereignColors.Cyan.copy(alpha = 0.85f),
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(cx - outerR, cy - outerR),
                size = Size(outerR * 2, outerR * 2),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
            drawArc(
                color = SovereignColors.Cyan.copy(alpha = 0.6f),
                startAngle = 180f,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(cx - outerR, cy - outerR),
                size = Size(outerR * 2, outerR * 2),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }

        rotate(-rotation * 0.6f - 18f, pivot = Offset(cx, cy)) {
            drawOval(
                color = SovereignColors.Gold.copy(alpha = 0.85f),
                topLeft = Offset(cx - outerR * 0.96f, cy - outerR * 0.34f),
                size = Size(outerR * 1.92f, outerR * 0.68f),
                style = Stroke(width = 2.5f)
            )
        }

        val nodes = 10
        for (i in 0 until nodes) {
            val angle1 = Math.toRadians((i * (360.0 / nodes)) + rotation * 0.5)
            val angle2 = Math.toRadians(((i + 3) * (360.0 / nodes)) + rotation * 0.5)
            val p1 = Offset(cx + (coreR * 0.78f * cos(angle1)).toFloat(), cy + (coreR * 0.78f * sin(angle1)).toFloat())
            val p2 = Offset(cx + (coreR * 0.78f * cos(angle2)).toFloat(), cy + (coreR * 0.78f * sin(angle2)).toFloat())
            drawLine(
                color = coreColor.copy(alpha = 0.45f),
                start = p1,
                end = p2,
                strokeWidth = 1.5f
            )
            drawCircle(
                color = if (i % 3 == 0) SovereignColors.Gold else SovereignColors.TextPrimary,
                radius = 3.2f,
                center = p1
            )
        }

        drawCircle(
            color = coreColor.copy(alpha = 0.7f),
            radius = coreR,
            center = Offset(cx, cy),
            style = Stroke(width = 2f)
        )
    }
}