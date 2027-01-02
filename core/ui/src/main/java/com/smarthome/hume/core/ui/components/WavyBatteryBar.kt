package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.ui.theme.M3ETokens

/**
 * Thanh pin M3E — port 1:1 tu iOS WavyBatteryBar.swift (ban chot, KHONG gap/marker):
 * - Limit la RANH GIOI: segment 0→limit (nen xam secondaryContainer) vs
 *   segment limit→100% (track xam nhat, alpha 0.45).
 * - Flat dac (primary): 0 → min(soc, limit).
 * - Xam "du tru chua sac": soc → limit (khi soc < limit), cung mau nen segment.
 * - Wavy (primary): limit → soc, chi khi soc > limit; song truot lien tuc
 *   -15dp (= dung 1 buoc song) moi 1s, linear, vo han.
 * - Overshoot mo dau: flat 0→1 (khong vuot), wavy 0→full→ve dung.
 * - KHONG gap 6dp tai vi tri limit, KHONG vach marker dung (iOS dynamic moi da bo).
 * - Vi tri soc/limit animate mem bang animateFloatAsState khi doi (port iOS
 *   .animation(emphasized, value: animKey "soc-limit")) nen sau lan dau
 *   thanh van truot mem thay vi set tuc thi nhu co che barPlayed cu.
 *
 * Component DUNG CHUNG: the pin Home (BatteryCard) + popup pin tab Dien
 * (InsightPopup). Truoc day popup dung ban cu (pr = min(soc,limit), khe 4px,
 * song tinh); gio cung 1 model segment + song truot voi the pin.
 * (B5 KHONG dong vao: popup van doc battery_power_flow nhu cu, chua kiem
 * chung lai doi voi battery_power_2 cua iOS.)
 */
@Composable
fun WavyBatteryBar(
    soc: Int,
    modifier: Modifier = Modifier,
    reserveLimit: Int = 20,
) {
    val socC = soc.coerceIn(0, 100)
    val limitC = reserveLimit.coerceIn(0, 100)
    val socPos = socC / 100f
    val limitPos = limitC / 100f

    // Vi tri animate mem khi soc/limit doi (thay cho set tuc thi sau lan dau).
    val animSocPos = animateFloatAsState(
        targetValue = socPos,
        animationSpec = tween(700, easing = M3EMotion.emphasized),
        label = "socPos",
    )
    val animLimitPos = animateFloatAsState(
        targetValue = limitPos,
        animationSpec = tween(700, easing = M3EMotion.emphasized),
        label = "limitPos",
    )
    // flatEnd/wavyLen tinh trong draw tu State (khong doc composition).
    val wavyLenStatic = maxOf(0f, socPos - limitPos)

    // Animation scale mo dau: flat 0→1 (ease-out bac 2, 630ms), wavy 0→full→ve
    // dung (ease-out bac 2 len full 630ms roi ease-out bac 3 ve 1, tong 1400ms)
    // — dung iOS WavyBatteryBar.startBarAnimation (18+22 buoc x 35ms).
    // He so de wavy dat full 100%: 1/wavyLen — nhu iOS fullScale.
    val full = if (wavyLenStatic > 0f) 1f / wavyLenStatic else 1f
    val flatScale = animateFloatAsState(
        targetValue = if (socC > 0) 1f else 0f,
        animationSpec = tween(durationMillis = 630, easing = EaseOutQuad),
        label = "flatScale",
    )
    val barScale = animateFloatAsState(
        targetValue = if (socC > 0) 1f else 0f,
        animationSpec = keyframes {
            durationMillis = 1400
            0f at 0 using EaseOutQuad
            full at 630 using EaseOutCubic
            1f at 1400
        },
        label = "barScale",
    )
    // Song truot: 0 -> 1 (1 buoc song 15dp) moi 1s, linear, vo han —
    // CHI chay khi vung wavy dang hien (soc > limit ke ca luc dang
    // animate co lai). Ban cu infinite transition tick moi frame ca
    // khi soc <= limit (khong co song nao de ve, pha khong ai doc).
    val phase = remember { Animatable(0f) }
    val wavyVisible by remember {
        derivedStateOf { animSocPos.value > animLimitPos.value }
    }
    // Tab an: dung truot song, pha giu nguyen; hien lai truot tiep
    // tu dung pha (last khoi tao lai, dt khong nhay).
    val tabActive = LocalTabActive.current
    LaunchedEffect(wavyVisible, tabActive) {
        if (!tabActive || !wavyVisible) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            phase.snapTo((phase.value + dt) % 1f)
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val segmentBg = MaterialTheme.colorScheme.secondaryContainer // nen segment 0→limit
    val trackColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = M3ETokens.Alpha.Track) // track nhat

    // Mot Canvas duy nhat doc State trong draw phase. Ban cu: 4 Box
    // width/offset tu gia tri animate doc trong composition -> recompose +
    // relayout ca thanh moi frame 700ms, wavePath remember(wavyW) dung lai
    // Path moi frame vi wavyW doi lien tuc. Hinh hoc/mau giu nguyen 1:1.
    // Cache hinh hoc song: wavePath chi dung lai khi be rong wavy /
    // buoc song doi (pha chi translate), clipPath dung lai thay vi
    // cap phat Path moi frame nhu ban cu.
    val waveCache = remember {
        object {
            var wavyW = -1f; var wl = -1f; var cy = -1f
            val wavePath = Path(); val clipPath = Path()
        }
    }
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(socC.toFloat(), 0f..100f)
            },
    ) {
        val w = size.width
        val barW = w - 8.dp.toPx()
        val limitX = barW * animLimitPos.value
        val flatEnd = minOf(animSocPos.value, animLimitPos.value)
        val wavyLen = maxOf(0f, animSocPos.value - animLimitPos.value)
        val segH = 10.dp.toPx()
        val segY = (size.height - segH) / 2f
        val corner = androidx.compose.ui.geometry.CornerRadius(segH / 2f)
        fun seg(x: Float, segW: Float, color: androidx.compose.ui.graphics.Color) {
            if (segW <= 0f) return
            drawRoundRect(
                color = color,
                topLeft = Offset(x, segY),
                size = androidx.compose.ui.geometry.Size(segW, segH),
                cornerRadius = corner,
            )
        }
        // Track limit->100%, nen segment 0->limit, flat dac.
        seg(limitX + 8.dp.toPx(), (w - 4.dp.toPx() - (limitX + 8.dp.toPx())).coerceAtLeast(0f), trackColor)
        seg(0f, limitX.coerceAtLeast(0f), segmentBg)
        seg(0f, (barW * flatEnd * flatScale.value).coerceAtLeast(0f), primary)
        // Wavy limit->soc: clip pill vung wavy, path dung lai vao Path cache.
        val wavyL = limitX + 4.dp.toPx()
        val wavyW = (barW * wavyLen * barScale.value).coerceAtLeast(0f)
        if (wavyW > 0f) {
            val wl = 15.dp.toPx()
            val amp = 4.dp.toPx()
            val cy = size.height / 2f
            if (waveCache.wavyW != wavyW || waveCache.wl != wl ||
                waveCache.cy != cy
            ) {
                waveCache.wavyW = wavyW; waveCache.wl = wl; waveCache.cy = cy
                val wavePath = waveCache.wavePath
                wavePath.reset()
                var x = -wl
                var up = true
                wavePath.moveTo(x, cy)
                while (x < wavyW + 2 * wl) {
                    val cx = x + wl / 4f
                    val ex = x + wl / 2f
                    wavePath.quadraticBezierTo(
                        cx,
                        if (up) cy - 2f * amp else cy + 2f * amp,
                        ex,
                        cy,
                    )
                    x = ex
                    up = !up
                }
            }
            val clip = waveCache.clipPath
            clip.reset()
            clip.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = wavyL, top = 0f,
                    right = wavyL + wavyW, bottom = size.height,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        size.height / 2f,
                    ),
                ),
            )
            withTransform({
                clipPath(clip)
                translate(left = wavyL - phase.value * wl)
            }) {
                drawPath(
                    path = waveCache.wavePath,
                    color = primary,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
        // Stop dot cuoi thanh.
        drawCircle(
            color = primary,
            radius = 2.dp.toPx(),
            center = Offset(w - 2.dp.toPx(), size.height / 2f),
        )
    }
}

/** Legend cham tron dac / icon song mini cho the pin. */
@Composable
fun BatteryLegend(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).background(primaryColor, CircleShape))
            Text(
                text = "Dự trữ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val legendCache = remember {
                object { var w = -1f; var h = -1f; val path = Path() }
            }
            Canvas(Modifier.size(22.dp, 10.dp)) {
                if (legendCache.w != size.width || legendCache.h != size.height) {
                    legendCache.w = size.width; legendCache.h = size.height
                    val cy = size.height / 2f
                    legendCache.path.reset()
                    legendCache.path.moveTo(0f, cy)
                    legendCache.path.quadraticBezierTo(
                        size.width * 0.25f, 0f, size.width * 0.5f, cy,
                    )
                    legendCache.path.quadraticBezierTo(
                        size.width * 0.75f, size.height, size.width, cy,
                    )
                }
                drawPath(
                    legendCache.path, primaryColor,
                    style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Text(
                text = "Sử dụng",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}
