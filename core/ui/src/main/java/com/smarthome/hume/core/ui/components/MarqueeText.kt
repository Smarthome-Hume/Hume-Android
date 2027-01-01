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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * KHONG dung mask DstIn (ban cu bi go 59cef1e vi halo trang quanh ten
 * phong tren the mau): ve gradient overlay mau [fadeColor] (mau nen
 * the) de len chu, tan dan ve trong suot CUNG mau (alpha 0, giu RGB
 * nen khong fringe den/trang). Vi overlay dung mau nen the, mep tan
 * hoa vao nen — khong halo. Dieu kien: nen sau chu phai la mau dac
 * dong nhat dung bang [fadeColor]; the glass/gradient thi de null.
 * [fadeColor] = null (mac dinh): khong fade, chu cat thang o bien
 * nhu hanh vi cu — call site cu khong doi.
 *
 * Nhip: nghi 1.5s o dau (hien tron tu ky tu dau) -> cuon het
 * 15ms/px (toi thieu 900ms) -> nghi 1.2s -> cuon ve 800ms -> lap lai.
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
    LaunchedEffect(scrollState, fadeColor != null, overflowThresholdPx) {
        if (fadeColor == null) {
            leftFadeOn = false
            rightFadeOn = false
            return@LaunchedEffect
        }
        snapshotFlow { scrollState.value to scrollState.maxValue }
            .collect { (value, max) ->
                // maxValue = Int.MAX_VALUE truoc khi layout xong.
                val overflow = max != Int.MAX_VALUE && max > overflowThresholdPx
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
        delay(1500)
        while (true) {
            val max = scrollState.maxValue
            if (max != Int.MAX_VALUE && max > overflowThresholdPx) {
                scrollState.animateScrollTo(
                    max,
                    animationSpec = tween(
                        // Hoan tac: giu 15ms/px nhu cu (muc 3 cua user la toc do
                        // cuon trang + mo the phong, khong phai marquee).
                        durationMillis = (max * 15).coerceAtLeast(900),
                        easing = LinearEasing,
                    ),
                )
                delay(1200)
                scrollState.animateScrollTo(
                    0,
                    animationSpec = tween(durationMillis = 800, easing = LinearEasing),
                )
                delay(1500)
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
                if (fadeColor == null) {
                    Modifier
                } else {
                    Modifier.drawWithContent {
                        val fc = fadeColor ?: return@drawWithContent
                        drawContent()
                        // Clamp nua viewport de 2 vung tan khong chong
                        // nhau o khung rat hep (nhu iOS fadeTarget).
                        val fadeW = minOf(fadeWidthPx, size.width / 2f)
                        if (fadeW <= 0f) return@drawWithContent
                        val clear = fc.copy(alpha = 0f)
                        if (leftFade.value > 0.01f) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        fc.copy(
                                            alpha = fc.alpha * leftFade.value,
                                        ),
                                        clear,
                                    ),
                                    startX = 0f,
                                    endX = fadeW,
                                ),
                                topLeft = Offset.Zero,
                                size = Size(fadeW, size.height),
                            )
                        }
                        if (rightFade.value > 0.01f) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        clear,
                                        fc.copy(
                                            alpha = fc.alpha * rightFade.value,
                                        ),
                                    ),
                                    startX = size.width - fadeW,
                                    endX = size.width,
                                ),
                                topLeft = Offset(size.width - fadeW, 0f),
                                size = Size(fadeW, size.height),
                            )
                        }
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
