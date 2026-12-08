package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.AdminEventEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class MeteorSeed(
    val startX: Float,
    val startY: Float,
    val speed: Float,
    val length: Float,
    val radius: Float,
    val phase: Float
)

private data class SnowSeed(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speedY: Float,
    val drift: Float,
    val phase: Float
)

private data class GoldDropSeed(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val phase: Float,
    val isGem: Boolean
)

@Composable
fun AdminEffectsOverlay(
    activeEffects: Set<AdminEventEffect>,
    intensity: Float,
    modifier: Modifier = Modifier
) {
    if (activeEffects.isEmpty()) return

    var frameTimeNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(activeEffects) {
        val start = System.nanoTime()
        while (true) {
            withFrameNanos { nanos ->
                frameTimeNanos = nanos - start
            }
        }
    }

    val meteorSeeds = remember {
        val rng = Random(101)
        List(18) {
            MeteorSeed(
                startX = rng.nextFloat() * 1.4f,
                startY = rng.nextFloat() * 0.6f - 0.3f,
                speed = 0.32f + rng.nextFloat() * 0.45f,
                length = 90f + rng.nextFloat() * 130f,
                radius = 5f + rng.nextFloat() * 7f,
                phase = rng.nextFloat()
            )
        }
    }

    val snowSeeds = remember {
        val rng = Random(202)
        List(75) {
            SnowSeed(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 2.5f + rng.nextFloat() * 5.5f,
                speedY = 0.14f + rng.nextFloat() * 0.25f,
                drift = 0.05f + rng.nextFloat() * 0.12f,
                phase = rng.nextFloat() * 6.28f
            )
        }
    }

    val goldSeeds = remember {
        val rng = Random(303)
        List(36) {
            GoldDropSeed(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                size = 8f + rng.nextFloat() * 9f,
                speed = 0.16f + rng.nextFloat() * 0.22f,
                phase = rng.nextFloat() * 6.28f,
                isGem = it % 3 == 0
            )
        }
    }

    val t = frameTimeNanos / 1_000_000_000f

    Canvas(modifier = modifier.fillMaxSize()) {
        if (AdminEventEffect.BLOOD_MOON in activeEffects) {
            drawBloodMoonEffect(t, intensity, snowSeeds)
        }
        if (AdminEventEffect.THUNDERSTORM in activeEffects) {
            drawThunderstormEffect(t, intensity, snowSeeds)
        }
        if (AdminEventEffect.BLIZZARD in activeEffects) {
            drawBlizzardEffect(t, intensity, snowSeeds)
        }
        if (AdminEventEffect.METEOR in activeEffects) {
            drawMeteorEffect(t, intensity, meteorSeeds)
        }
        if (AdminEventEffect.CROWN_SHOWER in activeEffects) {
            drawCrownShowerEffect(t, intensity, goldSeeds)
        }
    }
}

private fun DrawScope.drawMeteorEffect(
    t: Float,
    intensity: Float,
    seeds: List<MeteorSeed>
) {
    val count = (seeds.size * intensity.coerceIn(0.4f, 1.5f)).toInt().coerceIn(4, seeds.size)
    // Subtle warm sky glow
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0x28FF5722), Color.Transparent, Color.Transparent)
        )
    )
    for (i in 0 until count) {
        val s = seeds[i]
        val progress = (s.phase + t * s.speed) % 1.35f
        val headX = (s.startX - progress * 0.95f) * size.width
        val headY = (s.startY + progress * 1.15f) * size.height
        val tailX = headX + s.length * 0.78f
        val tailY = headY - s.length * 0.92f

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF3E0), Color(0xFFFF6D00), Color(0x00FF3D00)),
                start = Offset(headX, headY),
                end = Offset(tailX, tailY)
            ),
            start = Offset(headX, headY),
            end = Offset(tailX, tailY),
            strokeWidth = s.radius * 1.3f,
            cap = StrokeCap.Round
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFAB00), Color(0x00FF3D00)),
                center = Offset(headX, headY),
                radius = s.radius * 2.8f
            ),
            radius = s.radius * 2.8f,
            center = Offset(headX, headY)
        )
    }
}

private fun DrawScope.drawBlizzardEffect(
    t: Float,
    intensity: Float,
    seeds: List<SnowSeed>
) {
    // Cool frost mist overlay
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0x33BAE6FD), Color(0x14E0F2FE), Color(0x2293C5FD))
        )
    )
    val count = (seeds.size * intensity.coerceIn(0.5f, 1.5f)).toInt().coerceIn(18, seeds.size)
    for (i in 0 until count) {
        val s = seeds[i]
        val y = ((s.y + t * s.speedY) % 1.05f) * size.height
        val xRaw = (s.x + t * s.drift * 1.6f + sin((t * 2.2f + s.phase).toDouble()).toFloat() * 0.03f) % 1.08f
        val x = if (xRaw < 0f) (xRaw + 1f) * size.width else xRaw * size.width

        drawCircle(
            color = Color.White.copy(alpha = 0.78f),
            radius = s.radius,
            center = Offset(x, y)
        )
        if (i % 3 == 0) {
            drawLine(
                color = Color(0x55E0F2FE),
                start = Offset(x, y),
                end = Offset(x - 16f, y - 9f),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawThunderstormEffect(
    t: Float,
    intensity: Float,
    seeds: List<SnowSeed>
) {
    val flashCycle = (t * 0.85f) % 3.2f
    val isFlash = flashCycle < 0.14f || (flashCycle > 0.22f && flashCycle < 0.30f)
    val stormAlpha = if (isFlash) 0.24f else 0.18f
    drawRect(color = if (isFlash) Color(0x66E0E7FF) else Color(0x380F172A).copy(alpha = stormAlpha))

    val rainCount = (seeds.size * intensity.coerceIn(0.5f, 1.4f)).toInt().coerceIn(20, seeds.size)
    for (i in 0 until rainCount) {
        val s = seeds[i]
        val y = ((s.y + t * s.speedY * 3.1f) % 1.05f) * size.height
        val x = ((s.x - t * 0.22f + 10f) % 1f) * size.width
        drawLine(
            color = Color(0x6693C5FD),
            start = Offset(x, y),
            end = Offset(x + 8f, y - 22f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }

    if (isFlash) {
        val boltX = size.width * (0.25f + ((t.toInt() * 37) % 50) / 100f)
        val path = Path().apply {
            moveTo(boltX, 0f)
            lineTo(boltX - 24f, size.height * 0.16f)
            lineTo(boltX + 14f, size.height * 0.26f)
            lineTo(boltX - 18f, size.height * 0.44f)
        }
        drawPath(
            path = path,
            color = Color(0xFFE0F2FE),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawCrownShowerEffect(
    t: Float,
    intensity: Float,
    seeds: List<GoldDropSeed>
) {
    val count = (seeds.size * intensity.coerceIn(0.4f, 1.4f)).toInt().coerceIn(10, seeds.size)
    for (i in 0 until count) {
        val s = seeds[i]
        val y = ((s.y + t * s.speed) % 1.08f) * size.height
        val x = (s.x + sin((t * 1.8f + s.phase).toDouble()).toFloat() * 0.025f) * size.width
        if (s.isGem) {
            val diamond = Path().apply {
                moveTo(x, y - s.size)
                lineTo(x + s.size * 0.8f, y)
                lineTo(x, y + s.size)
                lineTo(x - s.size * 0.8f, y)
                close()
            }
            drawPath(diamond, color = Color(0xFFEC4899).copy(alpha = 0.85f))
            drawPath(
                diamond,
                color = Color(0xFFFDF2F8),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
            )
        } else {
            val wobble = cos((t * 3f + s.phase).toDouble()).toFloat().coerceAtLeast(0.35f)
            drawOval(
                color = Color(0xFFFFC107).copy(alpha = 0.9f),
                topLeft = Offset(x - s.size * wobble, y - s.size),
                size = androidx.compose.ui.geometry.Size(s.size * 2f * wobble, s.size * 2f)
            )
            drawCircle(
                color = Color(0xFFFFF8E1).copy(alpha = 0.7f),
                radius = s.size * 0.45f * wobble,
                center = Offset(x, y)
            )
        }
    }
}

private fun DrawScope.drawBloodMoonEffect(
    t: Float,
    intensity: Float,
    seeds: List<SnowSeed>
) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0x3C7F1D1D), Color(0x18DC2626), Color.Transparent)
        )
    )
    val moonCenter = Offset(size.width * 0.8f, size.height * 0.16f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xAAEF4444), Color(0x44DC2626), Color.Transparent),
            center = moonCenter,
            radius = 120f
        ),
        radius = 120f,
        center = moonCenter
    )
    drawCircle(
        color = Color(0xCC991B1B),
        radius = 38f,
        center = moonCenter
    )
    val count = (seeds.size * 0.6f * intensity).toInt().coerceIn(12, seeds.size)
    for (i in 0 until count) {
        val s = seeds[i]
        val y = ((1f - ((s.y + t * s.speedY * 0.8f) % 1f))) * size.height
        val x = (s.x + sin((t * 2.5f + s.phase * PI.toFloat()).toDouble()).toFloat() * 0.02f) * size.width
        drawCircle(
            color = Color(0xFFFF6D00).copy(alpha = 0.7f),
            radius = s.radius * 0.65f,
            center = Offset(x, y)
        )
    }
}
