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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
    val radiusDp: Float,
    val speed: Float,
    val phase: Float,
    val isAccent: Boolean
)

private const val TWO_PI = (2.0 * PI).toFloat()
private const val FOUR_PI = (4.0 * PI).toFloat()
private const val SIX_PI = (6.0 * PI).toFloat()

@Composable
fun BiomeBackground(
    theme: BackgroundTheme,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgBrush = remember(theme.topColor, theme.midColor, theme.bottomColor) {
        Brush.verticalGradient(
            colors = listOf(theme.topColor, theme.midColor, theme.bottomColor)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        BiomeParticlesLayer(
            theme = theme,
            animationsEnabled = animationsEnabled
        )
        content()
    }
}

@Composable
private fun BiomeParticlesLayer(
    theme: BackgroundTheme,
    animationsEnabled: Boolean
) {
    val particles = remember(theme.style) {
        List(16) { i ->
            val seed = (i * 7919 + 13) % 997
            val radiusDp = 2f + (seed % 5)
            AmbientParticle(
                x = ((i * 53 + 17) % 100) / 100f,
                y = ((i * 37 + 11) % 100) / 100f,
                radiusDp = radiusDp,
                speed = 0.25f + ((seed % 7) / 12f),
                phase = (seed % 360) * (PI / 180.0).toFloat(),
                isAccent = radiusDp > 4f
            )
        }
    }

    // Only run the infinite clock when animations are enabled, and read State<Float>
    // strictly inside the Canvas draw lambda so zero recompositions happen per frame.
    val phaseState: State<Float> = if (animationsEnabled) {
        val infinite = rememberInfiniteTransition(label = "biome_bg")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "biome_phase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val glowCenter = Offset(size.width * 0.5f, size.height * 0.16f)
                val glowRadius = size.minDimension * 0.85f
                val glowBrush = Brush.radialGradient(
                    colors = listOf(theme.accentColor.copy(alpha = 0.14f), Color.Transparent),
                    center = glowCenter,
                    radius = glowRadius
                )
                onDrawBehind {
                    drawCircle(
                        brush = glowBrush,
                        radius = glowRadius,
                        center = glowCenter
                    )
                }
            }
    )

    val neonColor = theme.accentColor
    val forestColor = remember { Color(0xFF69F0AE) }
    val savannaColor = remember { Color(0xFFFFB74D).copy(alpha = 0.22f) }
    val oceanColor = remember { Color(0xFF7DD3FC).copy(alpha = 0.20f) }
    val cosmosAccent = remember { Color(0xFFE879F9) }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val phase = phaseState.value

        for (i in particles.indices) {
            val p = particles[i]
            val t = phase * p.speed + p.phase
            val rPx = p.radiusDp.dp.toPx()
            when (theme.style) {
                BackgroundStyle.NEON -> {
                    val pulse = 0.25f + 0.35f * (0.5f + 0.5f * sin(t * TWO_PI))
                    drawCircle(
                        color = neonColor.copy(alpha = pulse * 0.35f),
                        radius = rPx * 0.7f,
                        center = Offset(p.x * w, p.y * h)
                    )
                }
                BackgroundStyle.FOREST -> {
                    val driftY = ((p.y - phase * 0.25f * p.speed) % 1f + 1f) % 1f
                    val driftX = p.x + sin(t * TWO_PI) * 0.03f
                    val alpha = 0.25f + 0.5f * (0.5f + 0.5f * sin(t * FOUR_PI))
                    drawCircle(
                        color = forestColor.copy(alpha = alpha * 0.45f),
                        radius = rPx * 0.9f,
                        center = Offset(driftX * w, driftY * h)
                    )
                }
                BackgroundStyle.SAVANNA -> {
                    val driftX = (p.x + phase * 0.18f * p.speed) % 1f
                    val driftY = p.y + sin(t * TWO_PI) * 0.02f
                    drawCircle(
                        color = savannaColor,
                        radius = rPx * 1.1f,
                        center = Offset(driftX * w, driftY * h)
                    )
                }
                BackgroundStyle.OCEAN -> {
                    val bubbleY = ((p.y - phase * 0.45f * p.speed) % 1f + 1f) % 1f
                    val wobbleX = p.x + sin(t * (3f * PI.toFloat())) * 0.02f
                    drawCircle(
                        color = oceanColor,
                        radius = rPx * 1.25f,
                        center = Offset(wobbleX * w, bubbleY * h)
                    )
                }
                BackgroundStyle.COSMOS -> {
                    val twinkle = 0.2f + 0.8f * (0.5f + 0.5f * sin(t * SIX_PI))
                    val color = if (p.isAccent) {
                        cosmosAccent.copy(alpha = twinkle * 0.5f)
                    } else {
                        Color.White.copy(alpha = twinkle * 0.55f)
                    }
                    drawCircle(
                        color = color,
                        radius = rPx * 0.55f,
                        center = Offset(p.x * w, p.y * h)
                    )
                }
            }
        }
    }
}
