package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberGlassBorder
import com.example.ui.theme.CyberGray
import com.example.ui.theme.NeonRed
import kotlin.math.sin

@Composable
fun VoiceWaveAnimation(
    modifier: Modifier = Modifier,
    isListening: Boolean = false,
    isThinking: Boolean = false,
    isTalking: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "VoicePulse")

    // General pulse animation for orb size
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "OrbScale"
    )

    // Animated phase offset for waves
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WavePhase"
    )

    val waveAmplifier = when {
        isListening -> 35f
        isThinking -> 8f
        isTalking -> 55f
        else -> 12f
    }

    val waveColor = when {
        isListening -> CyberCyan
        isThinking -> Color(0xFFFFB300) // Golden amber while thinking
        isTalking -> CyberCyan.copy(alpha = 0.9f)
        else -> CyberCyan.copy(alpha = 0.4f)
    }

    Box(
        modifier = modifier
            .size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1. Drawing Glowing Background Rings (AI Orb Ambient Pulse)
        Box(
            modifier = Modifier
                .size(110.dp * pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            waveColor.copy(alpha = 0.22f),
                            waveColor.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
                .border(2.dp, waveColor.copy(alpha = 0.35f), CircleShape)
        )

        // 2. Animated Core AI Orb
        Box(
            modifier = Modifier
                .size(75.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            CyberGray,
                            Color(0xFF0C101B)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            waveColor.copy(alpha = 0.2f),
                            waveColor,
                            waveColor.copy(alpha = 0.2f)
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 3. Central glowing neural node
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            waveColor,
                            Color.Transparent
                        )
                    )
                )
        )

        // 4. Oscilloscope Sinewaves Canvas overlaid on bottom
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .align(Alignment.BottomCenter)
        ) {
            val w = size.width
            val h = size.height
            val cy = h / 2

            // Draw three layered sinewaves with phase shifts
            for (waveIdx in 0..2) {
                val phaseShift = waveIdx * 1.5f
                val freq = 0.045f - (waveIdx * 0.008f)
                val alpha = 0.85f - (waveIdx * 0.25f)
                val strokeWidth = 3f - (waveIdx * 0.8f)

                val points = mutableListOf<Offset>()
                for (x in 0..w.toInt() step 4) {
                    val angle = (x * freq) + wavePhase + phaseShift
                    val y = cy + sin(angle) * waveAmplifier
                    points.add(Offset(x.toFloat(), y))
                }

                // Draw connecting path
                for (p in 0 until points.size - 1) {
                    drawLine(
                        color = waveColor.copy(alpha = alpha),
                        start = points[p],
                        end = points[p + 1],
                        strokeWidth = strokeWidth
                    )
                }
            }
        }
    }
}
