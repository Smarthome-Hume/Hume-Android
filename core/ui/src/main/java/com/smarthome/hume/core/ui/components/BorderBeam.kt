package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * (A5, port iOS v107) Border beam bao trang thai: vet sang chay quanh
 * vien the. Pin sac primary 85 do/s; SOC duoi du tru / bao dong khoi-ro
 * tertiary 170 do/s. Tat han khi binh thuong (khong ton frame).
 * Ve bang drawWithContent + sweep gradient xoay, chi invalidate lop ve.
 */
@Composable
fun Modifier.borderBeam(
    active: Boolean,
    color: Color,
    cornerRadius: Dp,
    degreesPerSecond: Float = 85f,
    strokeWidth: Dp = 2.dp,
): Modifier {
    if (!active) return this
    val angle = remember { Animatable(0f) }
    LaunchedEffect(degreesPerSecond) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            angle.snapTo((angle.value + degreesPerSecond * dt) % 360f)
        }
    }
    return this.drawWithContent {
        drawContent()
        val sweep = Brush.sweepGradient(
            0f to Color.Transparent,
            0.08f to color,
            0.16f to Color.Transparent,
            1f to Color.Transparent,
        )
        val inset = strokeWidth.toPx() / 2f
        with(drawContext.canvas) {
            save()
            translate(size.width / 2f, size.height / 2f)
            rotate(angle.value)
            translate(-size.width / 2f, -size.height / 2f)
            drawRoundRect(
                brush = sweep,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(
                    size.width - strokeWidth.toPx(),
                    size.height - strokeWidth.toPx(),
                ),
                cornerRadius = CornerRadius(cornerRadius.toPx()),
                style = Stroke(width = strokeWidth.toPx()),
            )
            restore()
        }
    }
}

/** Cham nhap nhay canh bao (A5: SOC duoi du tru / bao dong). */
@Composable
fun BlinkDot(color: Color, size: Dp = 8.dp, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "blinkDot")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            tween(600, easing = LinearEasing),
            RepeatMode.Reverse,
        ),
        label = "blinkAlpha",
    )
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}

/**
 * (A17 + v111) Cham trang thai inverter: 3 vong ping lech pha, net 1.5dp.
 * Toc do theo cong suat qua inverter: period 3.2s (nghi) -> 0.9s (tai
 * cao) smoothstep, pha tich luy lien tuc khong nhay pha khi doi toc do.
 */
@Composable
fun RippleDot(
    color: Color,
    throughputW: Double,
    dotSize: Dp = 8.dp,
    modifier: Modifier = Modifier,
) {
    val phase = remember { Animatable(0f) }
    LaunchedEffect(throughputW) {
        val t = (throughputW / 5000.0).coerceIn(0.0, 1.0)
        val smooth = t * t * (3 - 2 * t)
        val periodSec = 3.2 - (3.2 - 0.9) * smooth
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            phase.snapTo((phase.value + dt / periodSec.toFloat()) % 1f)
        }
    }
    Box(modifier.size(dotSize * 3), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Canvas(Modifier.size(dotSize * 3)) {
            val maxR = size.minDimension / 2f
            val dotR = dotSize.toPx() / 2f
            for (i in 0..2) {
                val p = (phase.value + i / 3f) % 1f
                val r = dotR + (maxR - dotR) * p
                drawCircle(
                    color = color.copy(alpha = (1f - p) * 0.55f),
                    radius = r,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
            drawCircle(color = color, radius = dotR)
        }
    }
}
