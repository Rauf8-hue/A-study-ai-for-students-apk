package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.models.VoiceState
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenError
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple
import com.example.ui.theme.LumenSuccess

@Composable
fun LumenOrb(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    state: VoiceState = VoiceState.IDLE,
    isThinking: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lumen_orb_anim")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking || state == VoiceState.PROCESSING) 700 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val rotateAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotate_angle"
    )

    val colors = when {
        state == VoiceState.LISTENING -> listOf(LumenCyan, LumenGold, LumenIndigo)
        state == VoiceState.PROCESSING || isThinking -> listOf(LumenGold, LumenPurple, LumenCyan)
        state == VoiceState.SPEAKING -> listOf(LumenSuccess, LumenCyan, LumenGold)
        state == VoiceState.ERROR -> listOf(LumenError, LumenGold, LumenError)
        else -> listOf(LumenGold, LumenCyan, LumenIndigo)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
            val baseRadius = (size.toPx() / 2f) * 0.7f

            // Outer Aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors[0].copy(alpha = 0.45f),
                        colors[1].copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * pulseScale * 1.35f
                ),
                radius = baseRadius * pulseScale * 1.35f,
                center = center
            )

            // Dynamic Rotating Ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = colors + colors.first(),
                    center = center
                ),
                radius = baseRadius * pulseScale,
                center = center,
                style = Stroke(width = 4.dp.toPx())
            )

            // Inner Glowing Core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        colors[0],
                        colors[2]
                    ),
                    center = center,
                    radius = baseRadius * 0.65f * pulseScale
                ),
                radius = baseRadius * 0.65f * pulseScale,
                center = center
            )
        }
    }
}
