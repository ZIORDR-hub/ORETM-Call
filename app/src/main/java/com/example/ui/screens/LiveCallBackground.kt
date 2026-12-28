package com.example.ui.screens

import android.net.Uri
import android.os.Build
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CallBackgroundConfig
import com.example.data.CallBackgroundMode
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.SkyBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class NeonParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

@Composable
fun LiveCallBackground(
    config: CallBackgroundConfig,
    modifier: Modifier = Modifier
) {
    LiveCallBackground(
        mode = config.mode,
        customPhotoUri = config.customPhotoUri,
        solidColorHex = config.solidColorHex,
        gradientStartHex = config.gradientStartHex,
        gradientEndHex = config.gradientEndHex,
        blurAmount = config.blurAmount,
        modifier = modifier
    )
}

@Composable
fun LiveCallBackground(
    mode: CallBackgroundMode,
    customPhotoUri: String,
    solidColorHex: Long = 0xFF1E2942,
    gradientStartHex: Long = 0xFF5B8DEF,
    gradientEndHex: Long = 0xFF141B2D,
    blurAmount: Float = 0f,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "live_call_bg")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_t"
    )
    val rev by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_rev"
    )

    val particles = remember {
        val rng = Random(42)
        List(28) {
            NeonParticle(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 4f + rng.nextFloat() * 14f,
                speed = 0.25f + rng.nextFloat() * 0.65f,
                phase = rng.nextFloat() * 2f * PI.toFloat()
            )
        }
    }

    val blurModifier = if (blurAmount > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(blurAmount.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize().background(GraphiteBg)) {
        Box(modifier = Modifier.fillMaxSize().then(blurModifier)) {
            when (mode) {
                CallBackgroundMode.SOLID_COLOR -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(solidColorHex))
                    )
                    // Subtle sheen for legibility and depth
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.08f),
                                        Color.Transparent,
                                        Color(0xFF1E222B).copy(alpha = 0.30f)
                                    )
                                )
                            )
                    )
                }

                CallBackgroundMode.CUSTOM_GRADIENT -> {
                    val startColor = Color(gradientStartHex)
                    val endColor = Color(gradientEndHex)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(startColor, endColor, endColor.copy(alpha = 0.92f)),
                                    start = Offset(0f, 0f),
                                    end = Offset(0f, 1800f)
                                )
                            )
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width * (0.3f + 0.4f * rev), size.height * 0.24f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                                c,
                                size.width * 0.72f
                            ),
                            radius = size.width * 0.72f,
                            center = c
                        )
                    }
                }

                CallBackgroundMode.CUSTOM_PHOTO -> {
                    if (customPhotoUri.isNotBlank()) {
                        AsyncImage(
                            model = Uri.parse(customPhotoUri),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Gradient3dCanvas(accent = accent, rev = rev)
                    }
                }

                CallBackgroundMode.AURORA -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF1E2638), Color(0xFF21344D), Color(0xFF1E222B))
                                )
                            )
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val p1 = Offset(size.width * (0.18f + 0.5f * rev), size.height * 0.2f)
                        val p2 = Offset(size.width * (0.85f - 0.5f * rev), size.height * 0.48f)
                        val p3 = Offset(size.width * (0.35f + 0.3f * sin(t * 2f * PI.toFloat())), size.height * 0.8f)
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFF00D2B8).copy(alpha = 0.42f), Color.Transparent), p1, size.width * 0.85f),
                            radius = size.width * 0.85f,
                            center = p1
                        )
                        drawCircle(
                            brush = Brush.radialGradient(listOf(CornflowerBlue.copy(alpha = 0.45f), Color.Transparent), p2, size.width * 0.9f),
                            radius = size.width * 0.9f,
                            center = p2
                        )
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFF7C3AED).copy(alpha = 0.34f), Color.Transparent), p3, size.width * 0.8f),
                            radius = size.width * 0.8f,
                            center = p3
                        )
                    }
                }

                CallBackgroundMode.PULSE_WAVES -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF1E222B), Color(0xFF253046), Color(0xFF1B1F29))
                                )
                            )
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height * 0.34f)
                        val maxR = size.height * 0.72f
                        repeat(5) { idx ->
                            val p = ((t + idx * 0.2f) % 1f)
                            val r = maxR * p
                            val alpha = (1f - p) * 0.38f
                            drawCircle(
                                color = if (idx % 2 == 0) accent.copy(alpha = alpha) else SkyBlue.copy(alpha = alpha * 0.9f),
                                radius = r,
                                center = center,
                                style = Stroke(width = 4f)
                            )
                        }
                    }
                }

                CallBackgroundMode.NEON_PARTICLES -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF1C2230), Color(0xFF232F4A), Color(0xFF1E222B))
                                )
                            )
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        particles.forEachIndexed { idx, p ->
                            val px = size.width * ((p.x + sin(t * 2f * PI.toFloat() + p.phase) * 0.04f).coerceIn(0f, 1f))
                            val py = size.height * (((p.y - t * p.speed) % 1f + 1f) % 1f)
                            val color = when (idx % 3) {
                                0 -> accent
                                1 -> SkyBlue
                                else -> ElectricBlue
                            }
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(color.copy(alpha = 0.48f), Color.Transparent),
                                    center = Offset(px, py),
                                    radius = p.radius * 3f
                                ),
                                radius = p.radius * 3f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }

                CallBackgroundMode.GRADIENT_3D -> {
                    Gradient3dCanvas(accent = accent, rev = rev)
                }
            }
        }

        // Frosted scrim overlay so text & buttons always stay legible when Blur or Photo is used
        val extraBlurScrim = (blurAmount / 24f).coerceIn(0f, 1f) * 0.34f
        val baseScrim = when (mode) {
            CallBackgroundMode.CUSTOM_PHOTO -> 0.44f
            else -> 0.14f
        }
        if (baseScrim + extraBlurScrim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1E222B).copy(alpha = (baseScrim + extraBlurScrim).coerceIn(0f, 0.68f)))
            )
        }
    }
}

@Composable
private fun Gradient3dCanvas(accent: Color, rev: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1E222B), Color(0xFF252D40), Color(0xFF1C2029))
                )
            )
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val c1 = Offset(size.width * (0.25f + 0.5f * rev), size.height * (0.18f + 0.1f * cos(rev * PI.toFloat())))
        val c2 = Offset(size.width * (0.75f - 0.45f * rev), size.height * 0.78f)
        drawCircle(
            brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.38f), Color.Transparent), c1, size.width * 0.85f),
            radius = size.width * 0.85f,
            center = c1
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(SkyBlue.copy(alpha = 0.28f), Color.Transparent), c2, size.width * 0.75f),
            radius = size.width * 0.75f,
            center = c2
        )
    }
}
