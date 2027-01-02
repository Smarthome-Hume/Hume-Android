package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * (A5, port iOS v107 + BorderBeam.swift e90c38c) Border beam bao trang
 * thai: vet sang chay quanh vien the. Pin sac primary 85 do/s; SOC duoi
 * du tru / bao dong khoi-ro tertiary 170 do/s. Tat han khi binh thuong
 * (khong ton frame sau khi fade xong).
 * Thong so iOS: net 1,5pt, conic trong suot 0-262 do, dinh mau 332 do,
 * trong suot lai 360 do, fade opacity 0,35s khi bat/tat; [showDot] =
 * cham canh bao 8pt goc tren-phai (padding 10) pulse chu ky 1,1s
 * (opacity 0,35 + 0,65 x sin). Ve bang drawWithContent + sweep
 * gradient xoay, chi invalidate lop ve.
 * Reduce Motion (ANIMATOR_DURATION_SCALE = 0): beam tinh o goc 0,
 * cham khong pulse (opacity 1) — trang thai van doc duoc, khong
 * chay vong frame.
 */
@Composable
fun Modifier.borderBeam(
    active: Boolean,
    color: Color,
    cornerRadius: Dp,
    degreesPerSecond: Float = 85f,
    strokeWidth: Dp = 1.5.dp,
    showDot: Boolean = false,
): Modifier {
    val reduceMotion = rememberReduceMotion()
    val angle = remember { Animatable(0f) }
    // Thoi gian tich luy (giay) cho pulse cua cham — cung vong frame
    // voi goc quay de khong them animation rieng.
    val elapsed = remember { Animatable(0f) }
    // Fade bat/tat 0,35s nhu iOS (.transition(.opacity) + easeOut 0.35).
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(active) {
        alpha.animateTo(
            if (active) 1f else 0f,
            tween(durationMillis = 350, easing = LinearEasing),
        )
    }
    // Tab an: dung vong frame, goc/pulse giu nguyen pha tich luy;
    // hien lai chay tiep tu dung goc (last khoi tao lai nen dt
    // khong nhay theo thoi gian an).
    val tabActive = LocalTabActive.current
    LaunchedEffect(active, degreesPerSecond, reduceMotion, showDot, tabActive) {
        if (!tabActive || reduceMotion) return@LaunchedEffect
        // Chi chay vong frame khi dang bat hoac dang fade ra.
        if (!active && alpha.value <= 0.01f) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            angle.snapTo((angle.value + degreesPerSecond * dt) % 360f)
            // elapsed chi phuc vu pulse cham: khong showDot thi bo
            // snapshot write thu 2 moi frame (invalidate draw thua).
            if (showDot) elapsed.snapTo(elapsed.value + dt)
            if (!active && alpha.value <= 0.01f) break
        }
    }
    // Cache Path/PathMeasure/segment: ban cu cap phat 26 Path + 1 measure
    // MOI FRAME beam chay (120Hz) + getSegment tung doan — GC/alloc la goc
    // khựng khi pin sac/bao dong. Chi dung lai path khi kich thuoc doi.
    val beamCache = remember {
        object {
            var w = -1f; var h = -1f
            val path = Path(); val measure = PathMeasure(); val seg = Path()
        }
    }
    return this.drawWithContent {
        drawContent()
        val a = alpha.value
        if (a <= 0.01f) return@drawWithContent
        val beamColor = color.copy(alpha = color.alpha * a)
        // Vet sang chay DOC VIEN the: doan cung tren chu vi bo goc,
        // khong xoay ca hinh chu nhat (ban cu xoay rect quanh tam
        // nen vet cat cheo qua the, khong bam vien).
        val inset = strokeWidth.toPx() / 2f
        if (beamCache.w != size.width || beamCache.h != size.height) {
            beamCache.w = size.width; beamCache.h = size.height
            beamCache.path.reset()
            beamCache.path.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = inset, top = inset,
                    right = size.width - inset,
                    bottom = size.height - inset,
                    cornerRadius = CornerRadius(cornerRadius.toPx()),
                ),
            )
            beamCache.measure.setPath(beamCache.path, true)
        }
        val measure = beamCache.measure
        val perimeter = measure.length
        val beamLen = perimeter * 98f / 360f
        val head = (if (reduceMotion) 0f else angle.value) / 360f * perimeter
        val segments = 24
        // Stroke dung chung 24 doan: ban cu cap phat 24 Stroke/frame.
        val beamStroke = Stroke(width = strokeWidth.toPx())
        for (i in 0 until segments) {
            val f0 = i.toFloat() / segments
            val f1 = (i + 1).toFloat() / segments
            // Dinh sang o 70/98 cua vet, mo dan 2 dau nhu conic iOS.
            val peak = 70f / 98f
            val alphaF = if (f0 < peak) f0 / peak else (1f - f0) / (1f - peak)
            val seg = beamCache.seg
            val start = head - beamLen + beamLen * f0
            val end = head - beamLen + beamLen * f1
            // PathMeasure khong wrap: ve 2 doan khi vat qua diem 0.
            fun drawSeg(s: Float, e: Float) {
                if (e <= s) return
                seg.reset()
                if (measure.getSegment(s, e, seg, true)) {
                    drawPath(
                        path = seg,
                        color = beamColor.copy(
                            alpha = beamColor.alpha * alphaF.coerceIn(0f, 1f),
                        ),
                        style = beamStroke,
                    )
                }
            }
            if (start < 0f) {
                drawSeg(start + perimeter, perimeter)
                drawSeg(0f, end)
            } else {
                drawSeg(start, end)
            }
        }
        if (showDot) {
            // Cham pulse 1,1s ease-in-out (sin) nhu iOS BorderBeam.swift:56.
            val pulse = if (reduceMotion) {
                1f
            } else {
                0.35f + 0.65f *
                    (0.5f + 0.5f * sin(2f * PI.toFloat() * elapsed.value / 1.1f))
            }
            val dotR = 4.dp.toPx() // cham 8dp
            val pad = 10.dp.toPx()
            drawCircle(
                color = color.copy(alpha = color.alpha * a * pulse),
                radius = dotR,
                center = Offset(size.width - pad - dotR, pad + dotR),
            )
        }
    }
}

/** Cham nhap nhay canh bao (A5: SOC duoi du tru / bao dong). */
@Composable
fun BlinkDot(color: Color, size: Dp = 8.dp, modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    if (reduceMotion) {
        // Reduce Motion: cham tinh, KHONG khoi tao infinite transition
        // (ban cu van chay vong frame vo han du alpha bi ep = 1).
        Box(modifier.size(size).clip(CircleShape).background(color))
        return
    }
    // Pha tich luy thay infinite transition (chu ky 1,2s: 1 -> 0,25
    // trong 600ms roi nguoc lai): tab an dung vong, hien lai tiep
    // pha cu, alpha khong nhay ve 1.
    val tabActive = LocalTabActive.current
    val phase = remember { Animatable(0f) }
    LaunchedEffect(tabActive) {
        if (!tabActive) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            phase.snapTo((phase.value + dt / 1.2f) % 1f)
        }
    }
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                val p = phase.value
                val triangle = if (p < 0.5f) p * 2f else (1f - p) * 2f
                alpha = 1f - 0.75f * triangle
            }
            .clip(CircleShape)
            .background(color),
    )
}

/**
 * (A17 + v111) Cham trang thai inverter: 3 vong ping lech pha 1/3 chu
 * ky, net 1.5dp. Toc do + opacity theo cong suat qua inverter
 * (smoothstep s theo throughput): period 3,2s (nghi) -> 0,9s (tai
 * cao), opacity dinh 0,45 + 0,35*s (0,45 -> 0,80, sang hon khi manh,
 * iOS PingRing), mo dan (1-phase) va fade-in ngan dau vong
 * min(1, phase*8) de khong pop. Pha tich luy lien tuc, doi toc do
 * khong nhay pha.
 * Reduce Motion: 1 vong tinh opacity 0,35 quanh cham, khong lan,
 * khong chay vong frame (iOS PingRing reduceMotion).
 */
@Composable
fun RippleDot(
    color: Color,
    throughputW: Double,
    dotSize: Dp = 8.dp,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val t = (throughputW / 5000.0).coerceIn(0.0, 1.0)
    val smooth = (t * t * (3 - 2 * t)).toFloat()
    val periodSec = 3.2 - (3.2 - 0.9) * smooth
    val peakOpacity = 0.45f + 0.35f * smooth
    val phase = remember { Animatable(0f) }
    // Vong frame duy nhat: throughput doi (realtime) khong restart effect
    // (restart lam dt nhay + huy/tao coroutine lien tuc khi cong suat tick).
    val currentPeriod by rememberUpdatedState(periodSec)
    // Tab an: dung vong frame, pha vong ping giu nguyen; hien lai
    // lan tiep tu dung pha.
    val tabActive = LocalTabActive.current
    LaunchedEffect(reduceMotion, tabActive) {
        if (!tabActive || reduceMotion) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            phase.snapTo((phase.value + dt / currentPeriod.toFloat()) % 1f)
        }
    }
    Box(modifier.size(dotSize * 3), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Canvas(Modifier.size(dotSize * 3)) {
            val maxR = size.minDimension / 2f
            val dotR = dotSize.toPx() / 2f
            // Stroke dung chung 3 vong (ban cu 3 Stroke/frame).
            val ringStroke = Stroke(width = 1.5.dp.toPx())
            if (reduceMotion) {
                drawCircle(
                    color = color.copy(alpha = color.alpha * 0.35f),
                    radius = dotR * 1.15f,
                    style = ringStroke,
                )
            } else {
                for (i in 0..2) {
                    val p = (phase.value + i / 3f) % 1f
                    val r = dotR + (maxR - dotR) * p
                    drawCircle(
                        color = color.copy(
                            alpha = color.alpha * peakOpacity * (1f - p) *
                                min(1f, p * 8f),
                        ),
                        radius = r,
                        style = ringStroke,
                    )
                }
            }
            drawCircle(color = color, radius = dotR)
        }
    }
}
