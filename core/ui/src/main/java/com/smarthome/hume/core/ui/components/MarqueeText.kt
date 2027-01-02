package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import kotlinx.coroutines.delay

/**
 * Forward baseline tu Text con ra ngoai de Row co the dung alignByBaseline().
 * (Box mac dinh khong forward baseline cua con.)
 */
private fun Modifier.forwardBaseline() = this.then(
    Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val first = placeable[FirstBaseline]
        val last = placeable[LastBaseline]
        val lines = mutableMapOf<AlignmentLine, Int>()
        if (first != AlignmentLine.Unspecified) lines[FirstBaseline] = first
        if (last != AlignmentLine.Unspecified) lines[LastBaseline] = last
        layout(placeable.width, placeable.height, alignmentLines = lines) {
            placeable.placeRelative(0, 0)
        }
    }
)

/**
 * Chu chay marquee khi tran khung (tran > 4dp moi cuon, nhu iOS).
 *
 * Fade mo mep 16dp hai ben, CHI khi chu tran va mep do con chu khu
 * phia sau (iOS MarqueeText.swift v111): nghi o dau fade phai, dang
 * cuon fade ca hai, nghi o cuoi tat fade phai, cuon ve bat lai fade
 * phai, ve toi dau tat fade trai. Fade vao/ra 250ms.
 *
 * Fade bang mask alpha DstIn trong offscreen layer (nhu mask iOS):
 * chi chu trong layer bi tan, nen the/wallpaper sau khong bi xoa —
 * khong phu thuoc mau nen nen moi call site deu fade, ke ca the
 * tonal animate/glass. (Ban overlay mau nen cu: call site khong
 * truyen fadeColor thi cat thang o bien — chu bien mat truoc khi
 * cham disc, anh may that 02/01.) [fadeColor] giu lai cho tuong
 * thich call site cu, khong con dung.
 *
 * Nhip nhu iOS: nghi o dau tong 1.5s (vong sau cuon ve 800ms thi
 * nghi con 700ms) -> cuon het 15ms/dp (toi thieu 900ms) -> nghi
 * 1.2s -> cuon ve 800ms -> lap lai.
 */
@Composable
fun MarqueeText(
    text: String,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    color: Color,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily? = null,
    /**
     * Khoang cach tu mep trai khung cuon den vi tri text luc nghi.
     * Dung de mo rong viewport den sat vien icon tron.
     */
    startPadding: Dp = 0.dp,
    fadeColor: Color? = null,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val overflowThresholdPx = with(density) { 4.dp.toPx() }
    val fadeWidthPx = with(density) { 16.dp.toPx() }

    // Trang thai fade theo vi tri cuon (snapshotFlow: chi recompose
    // khi trang thai bat/tat doi, khong theo tung frame cuon).
    var leftFadeOn by remember { mutableStateOf(false) }
    var rightFadeOn by remember { mutableStateOf(false) }
    var overflowing by remember { mutableStateOf(false) }
    LaunchedEffect(scrollState, overflowThresholdPx) {
        snapshotFlow { scrollState.value to scrollState.maxValue }
            .collect { (value, max) ->
                // maxValue = Int.MAX_VALUE truoc khi layout xong.
                val overflow = max != Int.MAX_VALUE && max > overflowThresholdPx
                overflowing = overflow
                leftFadeOn = overflow && value > 0
                rightFadeOn = overflow && value < max
            }
    }
    val leftFade = animateFloatAsState(
        targetValue = if (leftFadeOn) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "marqueeLeftFade",
    )
    val rightFade = animateFloatAsState(
        targetValue = if (rightFadeOn) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "marqueeRightFade",
    )

    LaunchedEffect(text, overflowThresholdPx) {
        scrollState.scrollTo(0)
        // Nghi o dau tong 1.5s nhu iOS: vong vua cuon ve (800ms)
        // thi nghi con lai 700ms.
        var restMs = 1500L
        while (true) {
            delay(restMs)
            restMs = 1500L
            val max = scrollState.maxValue
            if (max != Int.MAX_VALUE && max > overflowThresholdPx) {
                scrollState.animateScrollTo(
                    max,
                    animationSpec = tween(
                        // 15ms/dp nhu iOS 15ms/pt — ban cu 15ms/px
                        // cham gap ~density lan (3,75x tren S26U).
                        durationMillis = (max / density.density * 15f)
                            .toInt().coerceAtLeast(900),
                        easing = LinearEasing,
                    ),
                )
                delay(1200)
                scrollState.animateScrollTo(
                    0,
                    animationSpec = tween(durationMillis = 800, easing = LinearEasing),
                )
                restMs = 700L
            } else {
                if (scrollState.value != 0) scrollState.scrollTo(0)
                delay(2000)
            }
        }
    }
    Box(
        // drawWithContent fade phai dung NGOAI (truoc) horizontalScroll:
        // de sau thi no nam trong noi dung cuon (be rong chu day du) va
        // troi theo chu; de truoc thi size = viewport, overlay co dinh
        // o 2 mep khung trong khi chu cuon ben duoi.
        modifier = modifier
            .then(
                if (!overflowing) {
                    Modifier
                } else {
                    Modifier
                        // Offscreen: mask DstIn chi tan chu trong
                        // layer nay, khong xoa nen the phia sau.
                        .graphicsLayer {
                            compositingStrategy =
                                CompositingStrategy.Offscreen
                        }
                        .drawWithContent {
                            drawContent()
                            val fadeW = minOf(fadeWidthPx, size.width / 2f)
                            if (fadeW <= 0f || size.width <= 0f) {
                                return@drawWithContent
                            }
                            // Vung tan rong dan theo fade 0..1 nhu
                            // mask width animate cua iOS.
                            val leftW = fadeW * leftFade.value
                            val rightW = fadeW * rightFade.value
                            if (leftW <= 0f && rightW <= 0f) {
                                return@drawWithContent
                            }
                            val stops = mutableListOf<Pair<Float, Color>>()
                            if (leftW > 0f) {
                                stops += 0f to Color.Transparent
                                stops += (leftW / size.width)
                                    .coerceIn(0f, 0.5f) to Color.Black
                            } else {
                                stops += 0f to Color.Black
                            }
                            if (rightW > 0f) {
                                stops += (1f - rightW / size.width)
                                    .coerceIn(0.5f, 1f) to Color.Black
                                stops += 1f to Color.Transparent
                            } else {
                                stops += 1f to Color.Black
                            }
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colorStops = stops.toTypedArray(),
                                    startX = 0f,
                                    endX = size.width,
                                ),
                                size = size,
                                blendMode = BlendMode.DstIn,
                            )
                        }
                },
            )
            .horizontalScroll(scrollState, enabled = false)
            .forwardBaseline(),
    ) {
        Text(
            text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            color = color,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(start = startPadding),
        )
    }
}

/**
 * Overload nhan TextStyle (cho code da migrate sang MaterialTheme.typography).
 * fontWeight neu truyen se ghi de len style.fontWeight.
 */
@Composable
fun MarqueeText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    startPadding: Dp = 0.dp,
    fadeColor: Color? = null,
) {
    MarqueeText(
        text = text,
        fontSize = style.fontSize,
        fontWeight = fontWeight ?: style.fontWeight ?: FontWeight.Normal,
        color = color,
        modifier = modifier,
        fontFamily = style.fontFamily,
        startPadding = startPadding,
        fadeColor = fadeColor,
    )
}
