package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.screens.JarvisStatus
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisBlue
import com.example.ui.theme.JarvisPurple

@Composable
fun JarvisOrb(status: JarvisStatus, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition()

    // Determine colors based on status
    val baseColor = when (status) {
        JarvisStatus.IDLE, JarvisStatus.WAITING_FOR_WAKE_WORD -> JarvisBlue
        JarvisStatus.LISTENING, JarvisStatus.WAKE_WORD_DETECTED -> JarvisCyan
        JarvisStatus.THINKING -> JarvisPurple
        JarvisStatus.SPEAKING -> JarvisCyan
    }

    // Animation values
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = if (status == JarvisStatus.IDLE || status == JarvisStatus.WAITING_FOR_WAKE_WORD) 0.95f else 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (status == JarvisStatus.SPEAKING) 500 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (status == JarvisStatus.THINKING) 2000 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = if (status == JarvisStatus.IDLE || status == JarvisStatus.WAITING_FOR_WAKE_WORD) 0.7f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(modifier = modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = (size.width / 2) * scale

            // Inner solid glowing core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(baseColor.copy(alpha = alpha), Color.Transparent),
                    center = center,
                    radius = radius * 0.8f
                ),
                radius = radius * 0.8f,
                center = center
            )

            // Outer rings
            if (status != JarvisStatus.IDLE && status != JarvisStatus.WAITING_FOR_WAKE_WORD) {
                drawCircle(
                    color = baseColor.copy(alpha = alpha * 0.5f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )
                
                // Secondary offset ring
                drawCircle(
                    color = JarvisPurple.copy(alpha = alpha * 0.3f),
                    radius = radius * 1.05f,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}
