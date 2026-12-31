package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.BackgroundStyle
import com.example.data.BackgroundTheme
import kotlin.math.PI
import kotlin.math.sin

private data class AmbientParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

@Composable
fun BiomeBackground(
    theme: BackgroundTheme,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val particles = remember(theme.style) {
        List(18) { i ->
            val seed = (i * 7919 + 13) % 997
            AmbientParticle(
                x = ((i * 53 + 17) % 100) / 100f,
                y = ((i * 37 + 11) % 100) / 100f,
                radius = 2f + (seed % 5),
                speed = 0.25f + ((seed % 7) / 12f),
                phase = (seed % 360) * (PI / 180.0).toFloat()
            )
        }
    }

    val phase = if (animationsEnabled) {
        val infinite = rememberInfiniteTransition(label = "biome_bg")
        val anim by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "biome_phase"
        )
        anim
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(theme.topColor, theme.midColor, theme.bottomColor)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft top horizon glow matching selected biome
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.accentColor.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.16f),
                    radius = size.minDimension * 0.85f
                ),
                radius = size.minDimension * 0.85f,
                center = Offset(w * 0.5f, h * 0.16f)
            )

            // Lightweight ambient biome particles
            particles.forEach { p ->
                val t = (phase * p.speed + p.phase)
                when (theme.style) {
                    BackgroundStyle.NEON -> {
                        val pulse = 0.25f + 0.35f * (0.5f + 0.5f * sin(t * 2f * PI).toFloat())
                        drawCircle(
                            color = theme.accentColor.copy(alpha = pulse * 0.35f),
                            radius = p.radius.dp.toPx() * 0.7f,
                            center = Offset(p.x * w, p.y * h)
                        )
                    }
                    BackgroundStyle.FOREST -> {
                        val driftY = ((p.y - phase * 0.25f * p.speed) % 1f + 1f) % 1f
                        val driftX = p.x + sin(t * 2f * PI).toFloat() * 0.03f
                        val alpha = 0.25f + 0.5f * (0.5f + 0.5f * sin(t * 4f * PI).toFloat())
                        drawCircle(
                            color = Color(0xFF69F0AE).copy(alpha = alpha * 0.45f),
                            radius = p.radius.dp.toPx() * 0.9f,
                            center = Offset(driftX * w, driftY * h)
                        )
                    }
                    BackgroundStyle.SAVANNA -> {
                        val driftX = ((p.x + phase * 0.18f * p.speed) % 1f)
                        val driftY = p.y + sin(t * 2f * PI).toFloat() * 0.02f
                        drawCircle(
                            color = Color(0xFFFFB74D).copy(alpha = 0.22f),
                            radius = p.radius.dp.toPx() * 1.1f,
                            center = Offset(driftX * w, driftY * h)
                        )
                    }
                    BackgroundStyle.OCEAN -> {
                        val bubbleY = ((p.y - phase * 0.45f * p.speed) % 1f + 1f) % 1f
                        val wobbleX = p.x + sin(t * 3f * PI).toFloat() * 0.02f
                        drawCircle(
                            color = Color(0xFF7DD3FC).copy(alpha = 0.20f),
                            radius = p.radius.dp.toPx() * 1.25f,
                            center = Offset(wobbleX * w, bubbleY * h)
                        )
                    }
                    BackgroundStyle.COSMOS -> {
                        val twinkle = 0.2f + 0.8f * (0.5f + 0.5f * sin(t * 6f * PI).toFloat())
                        drawCircle(
                            color = if (p.radius > 4f) Color(0xFFE879F9).copy(alpha = twinkle * 0.5f)
                            else Color.White.copy(alpha = twinkle * 0.55f),
                            radius = p.radius.dp.toPx() * 0.55f,
                            center = Offset(p.x * w, p.y * h)
                        )
                    }
                }
            }
        }
        content()
    }
}
