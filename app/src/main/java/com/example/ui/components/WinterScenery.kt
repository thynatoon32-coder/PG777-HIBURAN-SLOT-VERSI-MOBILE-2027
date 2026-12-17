package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.ArcadeRepository
import com.example.ui.theme.WinterSkyBright
import com.example.ui.theme.WinterSkyDeep
import com.example.ui.theme.WinterSkyMid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SnowParticle(
    val isCrystal: Boolean,
    val isBokeh: Boolean,
    val depth: Float,
    val startXFraction: Float,
    val startYFraction: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val driftAmplitudeDp: Float,
    val phaseOffset: Float,
    val rotationOffset: Float,
    val spinSpeed: Float,
    val alpha: Float
)

@Composable
fun WinterBackgroundLayer(
    backgroundUrl: String = ArcadeRepository.LOBBY_BACKGROUND_URL,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Fallback winter sky & pine silhouettes rendered underneath
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(WinterSkyDeep, WinterSkyMid, WinterSkyBright)
                    )
                )
        ) {
            val w = size.width
            val h = size.height

            // Soft snowy ground glow at bottom
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0x66BCE3FA)),
                    startY = h * 0.68f,
                    endY = h
                )
            )

            // Subtle distant pine tree silhouettes
            val treeCenters = listOf(0.06f, 0.25f, 0.72f, 0.93f)
            treeCenters.forEach { cxFrac ->
                val cx = w * cxFrac
                val treeTop = h * 0.25f
                val treeBase = h * 0.85f
                val path = Path().apply {
                    moveTo(cx, treeTop)
                    lineTo(cx - w * 0.055f, treeBase)
                    lineTo(cx + w * 0.055f, treeBase)
                    close()
                }
                drawPath(path, color = Color(0x44061B47))
            }
        }

        // Exact reference winter backdrop loaded via Coil
        AsyncImage(
            model = backgroundUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle contrast vignette so top bar and cards remain razor-sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x38051329),
                            Color(0x18051329),
                            Color(0x4D051329)
                        )
                    )
                )
        )

        // Live atmospheric snow particles falling directly in the lobby background
        SnowfallOverlay(
            particleCount = 85,
            includeBokeh = true
        )
    }
}

@Composable
fun SantaMascotPanel(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        AsyncImage(
            model = ArcadeRepository.SANTA_GIRL_MASCOT_URL,
            contentDescription = "Karakter Musim Dingin Pembawa Hadiah",
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun SnowfallOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 72,
    includeBokeh: Boolean = false
) {
    val particles = remember(particleCount, includeBokeh) {
        List(particleCount) {
            val roll = Random.nextFloat()
            val crystal = roll < 0.26f
            val bokeh = includeBokeh && !crystal && roll < 0.42f
            val depth = 0.45f + Random.nextFloat() * 0.55f
            SnowParticle(
                isCrystal = crystal,
                isBokeh = bokeh,
                depth = depth,
                startXFraction = Random.nextFloat(),
                startYFraction = Random.nextFloat(),
                radiusDp = when {
                    crystal -> 4.2f + Random.nextFloat() * 4.2f
                    bokeh -> 3.5f + Random.nextFloat() * 3.8f
                    else -> 1.2f + Random.nextFloat() * 2.1f
                },
                speedFactor = (0.032f + Random.nextFloat() * 0.055f) * depth,
                driftAmplitudeDp = (5f + Random.nextFloat() * 10f) * depth,
                phaseOffset = Random.nextFloat() * (2f * PI.toFloat()),
                rotationOffset = Random.nextFloat() * 360f,
                spinSpeed = (Random.nextFloat() - 0.5f) * 38f,
                alpha = when {
                    crystal -> 0.52f + Random.nextFloat() * 0.36f
                    bokeh -> 0.18f + Random.nextFloat() * 0.22f
                    else -> 0.42f + Random.nextFloat() * 0.46f
                }
            )
        }
    }

    var elapsedSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameNanos ->
                elapsedSeconds = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val densityPx = density

        particles.forEach { p ->
            val radiusPx = p.radiusDp * densityPx
            val driftPx = p.driftAmplitudeDp * densityPx
            val yProgress = (p.startYFraction + elapsedSeconds * p.speedFactor) % 1.08f
            val y = yProgress * h - radiusPx * 2f
            val x = (p.startXFraction * w + sin(elapsedSeconds * 1.05f + p.phaseOffset) * driftPx)
                .let { raw -> ((raw % w) + w) % w }

            when {
                p.isCrystal -> {
                    val deg = p.rotationOffset + elapsedSeconds * p.spinSpeed
                    rotate(degrees = deg, pivot = Offset(x, y)) {
                        val branchLen = radiusPx * 0.35f
                        val branchPos = radiusPx * 0.56f
                        val color = Color(0xFFE0F2FE).copy(alpha = p.alpha)
                        val strokeW = (radiusPx * 0.15f).coerceAtLeast(1.1f * densityPx)

                        for (i in 0 until 6) {
                            rotate(degrees = i * 60f, pivot = Offset(x, y)) {
                                drawLine(
                                    color = color,
                                    start = Offset(x, y),
                                    end = Offset(x, y - radiusPx),
                                    strokeWidth = strokeW,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = color,
                                    start = Offset(x, y - branchPos),
                                    end = Offset(x - branchLen, y - (branchPos + branchLen * 0.72f)),
                                    strokeWidth = strokeW,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = color,
                                    start = Offset(x, y - branchPos),
                                    end = Offset(x + branchLen, y - (branchPos + branchLen * 0.72f)),
                                    strokeWidth = strokeW,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        drawCircle(
                            color = Color.White.copy(alpha = (p.alpha + 0.15f).coerceAtMost(1f)),
                            radius = (radiusPx * 0.18f).coerceAtLeast(1.2f),
                            center = Offset(x, y)
                        )
                    }
                }
                p.isBokeh -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = p.alpha),
                                Color(0xFFBAE6FD).copy(alpha = p.alpha * 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(x, y),
                            radius = radiusPx * 1.6f
                        ),
                        radius = radiusPx * 1.6f,
                        center = Offset(x, y)
                    )
                }
                else -> {
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha),
                        radius = radiusPx,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
