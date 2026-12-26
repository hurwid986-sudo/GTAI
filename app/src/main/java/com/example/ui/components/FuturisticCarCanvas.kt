package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonRed

@Composable
fun FuturisticCarCanvas(
    modifier: Modifier = Modifier,
    speedKmh: Int = 0,
    isEmergencyMode: Boolean = false,
    isCharging: Boolean = false
) {
    // Holographic radar animation
    val infiniteTransition = rememberInfiniteTransition(label = "RadarPulse")
    
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 280f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Pulse"
    )

    val scanLineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Scanline"
    )

    val chargePulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Charge"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2
        val cy = h / 2

        val accentColor = if (isEmergencyMode) NeonRed else CyberCyan

        // 1. Draw Holographic Target Radar Rings
        drawCircle(
            color = accentColor.copy(alpha = 0.08f),
            radius = 120f,
            center = Offset(cx, cy),
            style = Stroke(width = 2f)
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.15f * (1f - pulseRadius / 280f)),
            radius = pulseRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 3f)
        )

        // Radar line grids
        drawLine(
            color = accentColor.copy(alpha = 0.1f),
            start = Offset(cx - 300f, cy),
            end = Offset(cx + 300f, cy),
            strokeWidth = 1f
        )
        drawLine(
            color = accentColor.copy(alpha = 0.1f),
            start = Offset(cx, cy - 100f),
            end = Offset(cx, cy + 100f),
            strokeWidth = 1f
        )

        // 2. Draw Futuristic Sports Car Body Outline (Top-Down Perspective)
        // Length 220, Width 90
        val vehicleWidth = 80f
        val vehicleHeight = 190f
        val left = cx - vehicleWidth / 2
        val top = cy - vehicleHeight / 2

        val carPath = Path().apply {
            // Start nose center top
            moveTo(cx, top + 15f)
            // Left front aerodynamic curve
            quadraticTo(left + 5f, top + 20f, left + 4f, top + 40f)
            // Left front wheel well
            lineTo(left, top + 55f)
            lineTo(left + 8f, top + 75f)
            // Left side streamlined waist
            cubicTo(left + 6f, top + 95f, left + 4f, top + 115f, left + 5f, top + 140f)
            // Left rear tail wheel arch
            lineTo(left - 2f, top + 155f)
            lineTo(left + 8f, top + 170f)
            // Rear left exhaust aerodynamic wing
            lineTo(left + 10f, top + 185f)
            // Rear tail light wing center
            lineTo(cx, top + 190f)
            // Mirror right side
            lineTo(cx + vehicleWidth / 2 - 10f, top + 185f)
            lineTo(cx + vehicleWidth / 2 - 8f, top + 170f)
            lineTo(cx + vehicleWidth / 2 + 2f, top + 155f)
            cubicTo(cx + vehicleWidth / 2 - 5f, top + 140f, cx + vehicleWidth / 2 - 4f, top + 115f, cx + vehicleWidth / 2 - 6f, top + 95f)
            lineTo(cx + vehicleWidth / 2 - 8f, top + 75f)
            lineTo(cx + vehicleWidth / 2, top + 55f)
            lineTo(cx + vehicleWidth / 2 - 4f, top + 40f)
            quadraticTo(cx + vehicleWidth / 2 - 5f, top + 20f, cx, top + 15f)
            close()
        }

        // Draw glowing neon car body
        drawPath(
            path = carPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.15f),
                    accentColor.copy(alpha = 0.35f),
                    accentColor.copy(alpha = 0.10f)
                ),
                start = Offset(left, top),
                end = Offset(left + vehicleWidth, top + vehicleHeight)
            )
        )
        drawPath(
            path = carPath,
            color = accentColor.copy(alpha = 0.85f),
            style = Stroke(width = 3.5f)
        )

        // Draw Windshield glass panel (Glassmorphism look inside the car body)
        val cabinPath = Path().apply {
            moveTo(cx - 20f, top + 60f)
            quadraticTo(cx, top + 55f, cx + 20f, top + 60f)
            lineTo(cx + 25f, top + 80f)
            quadraticTo(cx, top + 95f, cx - 25f, top + 80f)
            close()
        }
        drawPath(
            path = cabinPath,
            color = accentColor.copy(alpha = 0.3f)
        )
        drawPath(
            path = cabinPath,
            color = accentColor.copy(alpha = 0.7f),
            style = Stroke(width = 1.5f)
        )

        // Draw Rear glass windshield
        val rearCabinPath = Path().apply {
            moveTo(cx - 22f, top + 115f)
            quadraticTo(cx, top + 110f, cx + 22f, top + 115f)
            lineTo(cx + 24f, top + 140f)
            quadraticTo(cx, top + 145f, cx - 24f, top + 140f)
            close()
        }
        drawPath(
            path = rearCabinPath,
            color = accentColor.copy(alpha = 0.2f)
        )
        drawPath(
            path = rearCabinPath,
            color = accentColor.copy(alpha = 0.5f),
            style = Stroke(width = 1f)
        )

        // 3. Draw Cyberpunk accent headlight beams
        // Left headlight
        drawRect(
            color = accentColor,
            topLeft = Offset(left + 8f, top + 18f),
            size = Size(10f, 6f)
        )
        // Right headlight
        drawRect(
            color = accentColor,
            topLeft = Offset(cx + vehicleWidth / 2 - 18f, top + 18f),
            size = Size(10f, 6f)
        )

        // Holographic Headlight Beams (Glow effect)
        val beamBrush = Brush.verticalGradient(
            colors = listOf(accentColor.copy(alpha = 0.45f), Color.Transparent),
            startY = top + 15f,
            endY = top - 110f
        )
        val leftBeamPath = Path().apply {
            moveTo(left + 8f, top + 15f)
            lineTo(left - 25f, top - 110f)
            lineTo(left + 45f, top - 110f)
            close()
        }
        val rightBeamPath = Path().apply {
            moveTo(cx + vehicleWidth / 2 - 18f, top + 15f)
            lineTo(cx + vehicleWidth / 2 - 45f, top - 110f)
            lineTo(cx + vehicleWidth / 2 + 25f, top - 110f)
            close()
        }
        
        drawPath(path = leftBeamPath, brush = beamBrush)
        drawPath(path = rightBeamPath, brush = beamBrush)

        // Red Neo Tail Strip (Tesla-style single bar tail light)
        drawLine(
            color = if (isEmergencyMode) NeonRed else Color(0xFFFF2233),
            start = Offset(left + 15f, top + 183f),
            end = Offset(cx + vehicleWidth / 2 - 15f, top + 183f),
            strokeWidth = 4f
        )

        // 4. Charging power indicators if charging
        if (isCharging) {
            // Draw an electric plasma pulse surrounding the battery zone
            drawRoundRect(
                color = CyberCyan.copy(alpha = chargePulseAlpha),
                topLeft = Offset(cx - 15f, top + 85f),
                size = Size(30f, 40f),
                cornerRadius = CornerRadius(5f, 5f),
                style = Stroke(width = 2f)
            )
            // Plus glowing energy core
            drawCircle(
                color = CyberCyan.copy(alpha = chargePulseAlpha * 0.8f),
                radius = 12f,
                center = Offset(cx, top + 105f)
            )
        }

        // 5. Drawing an animated scanning line that travels up & down the vehicle
        val scanY = top + (vehicleHeight * scanLineOffset)
        drawLine(
            color = accentColor.copy(alpha = 0.9f),
            start = Offset(left - 20f, scanY),
            end = Offset(cx + vehicleWidth / 2 + 20f, scanY),
            strokeWidth = 2.5f,
            blendMode = BlendMode.Screen
        )
        // Scan glow overlay
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.25f), Color.Transparent),
                startY = scanY - 20f,
                endY = scanY + 20f
            ),
            topLeft = Offset(left - 20f, scanY - 20f),
            size = Size(vehicleWidth + 40f, 40f),
            blendMode = BlendMode.Screen
        )
    }
}
