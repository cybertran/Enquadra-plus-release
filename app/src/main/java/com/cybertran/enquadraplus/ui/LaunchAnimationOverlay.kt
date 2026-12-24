package com.cybertran.enquadraplus.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * First-launch "Lâminas + Enquadramento" intro animation:
 * 4 precision brackets frame the center while the 3 Swiss-grid E bars glide in
 * from the left in staggered sequence, the champagne-gold "+" locks into place,
 * the brackets dissolve cleanly, and the wordmark appears before fading into Home.
 * Shown once on first launch; skippable on tap.
 */
@Composable
fun LaunchFramingOverlay(
    onFinished: () -> Unit,
) {
    val frameProgress = remember { Animatable(0f) }
    val frameAlpha = remember { Animatable(1f) }
    val barTop = remember { Animatable(0f) }
    val barMid = remember { Animatable(0f) }
    val barBot = remember { Animatable(0f) }
    val plusScale = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val overlayScale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val dismiss: () -> Unit = {
        scope.launch {
            overlayAlpha.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            frameProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(110)
            barTop.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(175)
            barMid.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(240)
            barBot.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(390)
            plusScale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        delay(560)
        launch {
            frameAlpha.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            textAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        delay(620)
        launch {
            overlayScale.animateTo(1.03f, tween(280, easing = FastOutSlowInEasing))
        }
        overlayAlpha.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
        onFinished()
    }

    val barWhite = Color(0xFFF8FAFC)
    val goldAccent = Color(0xFFD4AF37)
    val bgBrush = remember {
        Brush.radialGradient(
            colors = listOf(Color(0xFF1D3759), Color(0xFF13263E), Color(0xFF0C1A2C)),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = overlayAlpha.value
                scaleX = overlayScale.value
                scaleY = overlayScale.value
            }
            .background(bgBrush)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = dismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 1. Subtle framing brackets converging, then dissolving once mark locks
                    val p = frameProgress.value
                    val fAlpha = frameAlpha.value * (0.25f + 0.75f * p)
                    if (fAlpha > 0.01f) {
                        val startInset = 4.dp.toPx()
                        val endInset = 20.dp.toPx()
                        val inset = startInset + (endInset - startInset) * p
                        val arm = 22.dp.toPx()
                        val stroke = 2.4.dp.toPx()
                        val cornerColor = if (plusScale.value > 0.2f) {
                            goldAccent.copy(alpha = fAlpha * 0.85f)
                        } else {
                            barWhite.copy(alpha = fAlpha * 0.55f)
                        }
                        val left = inset
                        val top = inset
                        val right = size.width - inset
                        val bottom = size.height - inset

                        drawLine(cornerColor, Offset(left, top), Offset(left + arm, top), stroke, StrokeCap.Round)
                        drawLine(cornerColor, Offset(left, top), Offset(left, top + arm), stroke, StrokeCap.Round)
                        drawLine(cornerColor, Offset(right, top), Offset(right - arm, top), stroke, StrokeCap.Round)
                        drawLine(cornerColor, Offset(right, top), Offset(right, top + arm), stroke, StrokeCap.Round)
                        drawLine(cornerColor, Offset(left, bottom), Offset(left + arm, bottom), stroke, StrokeCap.Round)
                        drawLine(cornerColor, Offset(left, bottom), Offset(left, bottom - arm), stroke, StrokeCap.Round)
                        drawLine(cornerColor, Offset(right, bottom), Offset(right - arm, bottom), stroke, StrokeCap.Round)
                        drawLine(cornerColor, Offset(right, bottom), Offset(right, bottom - arm), stroke, StrokeCap.Round)
                    }

                    // 2. Lâminas E+ mark mapped to exact 108x108 coordinates centered inside 164dp box
                    val markSize = 104.dp.toPx()
                    val ox = (size.width - markSize) / 2f
                    val oy = (size.height - markSize) / 2f
                    val u = markSize / 108f
                    val r = CornerRadius(2.5f * u, 2.5f * u)
                    val slideDist = 18f * u

                    fun drawLamina(progress: Float, x: Float, y: Float, w: Float, h: Float) {
                        if (progress <= 0.01f) return
                        val dx = (1f - progress) * -slideDist
                        drawRoundRect(
                            color = barWhite.copy(alpha = progress.coerceIn(0f, 1f)),
                            topLeft = Offset(ox + x * u + dx, oy + y * u),
                            size = Size(w * u, h * u),
                            cornerRadius = r,
                        )
                    }

                    drawLamina(barTop.value, 14f, 23f, 43f, 12.5f)
                    drawLamina(barMid.value, 14f, 47.75f, 33f, 12.5f)
                    drawLamina(barBot.value, 14f, 72.5f, 43f, 12.5f)

                    // 3. Gold "+" expanding cleanly from its center (77, 54)
                    val ps = plusScale.value.coerceAtLeast(0f)
                    if (ps > 0.01f) {
                        val cx = ox + 77f * u
                        val cy = oy + 54f * u
                        val span = 34f * u * ps
                        val thick = 12.5f * u * ps.coerceAtMost(1f)
                        val pr = CornerRadius(2.5f * u * ps.coerceAtMost(1f), 2.5f * u * ps.coerceAtMost(1f))
                        val pAlpha = ps.coerceIn(0f, 1f)
                        drawRoundRect(
                            color = goldAccent.copy(alpha = pAlpha),
                            topLeft = Offset(cx - span / 2f, cy - thick / 2f),
                            size = Size(span, thick),
                            cornerRadius = pr,
                        )
                        drawRoundRect(
                            color = goldAccent.copy(alpha = pAlpha),
                            topLeft = Offset(cx - thick / 2f, cy - span / 2f),
                            size = Size(thick, span),
                            cornerRadius = pr,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = (1f - textAlpha.value) * 14f
                },
            ) {
                Text(
                    text = "Enquadra+",
                    color = barWhite,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Consulta prática de trânsito",
                    color = barWhite.copy(alpha = 0.74f),
                    fontSize = 13.sp,
                    letterSpacing = 0.2.sp,
                )
            }
        }
    }
}
