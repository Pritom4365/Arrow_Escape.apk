package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ConfettiParticle(
    val xStart: Float, // 0..1 fraction of width
    val yStart: Float, // -0.2..0.1 fraction of height
    val speedY: Float,
    val speedX: Float,
    val rotationSpeed: Float,
    val color: Color,
    val width: Float,
    val height: Float
)

@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }

    val particles = remember {
        val colors = listOf(
            Color(0xFF38BDF8),
            Color(0xFFF472B6),
            Color(0xFFFBBF24),
            Color(0xFF34D399),
            Color(0xFF818CF8),
            Color(0xFFFB7185),
            Color(0xFF60A5FA)
        )
        val rnd = Random(42)
        List(50) {
            ConfettiParticle(
                xStart = rnd.nextFloat(),
                yStart = -0.25f + rnd.nextFloat() * 0.35f,
                speedY = 0.6f + rnd.nextFloat() * 0.8f,
                speedX = -0.15f + rnd.nextFloat() * 0.3f,
                rotationSpeed = (rnd.nextFloat() - 0.5f) * 720f,
                color = colors[rnd.nextInt(colors.size)],
                width = 8f + rnd.nextFloat() * 12f,
                height = 14f + rnd.nextFloat() * 16f
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3200, easing = LinearEasing)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val w = size.width
        val h = size.height

        for (p in particles) {
            val currY = (p.yStart + p.speedY * t) * h
            val currX = (p.xStart + p.speedX * t + sin(t * 10f + p.xStart * 10f) * 0.05f) * w
            val rot = p.rotationSpeed * t
            val alpha = (1f - (t * 0.85f)).coerceIn(0f, 1f)

            if (currY in -20f..(h + 50f)) {
                rotate(degrees = rot, pivot = Offset(currX, currY)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(currX - p.width / 2f, currY - p.height / 2f),
                        size = Size(p.width, p.height)
                    )
                }
            }
        }
    }
}
