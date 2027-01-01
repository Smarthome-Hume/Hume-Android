package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

/**
 * (A3, port iOS v105/v106/v108/v110) NumberFlow: so live cuon tung digit
 * theo chieu doc, entrance cuon 0 -> gia tri khi mo trang.
 * Bai hoc v110: entrance dap xuong GIA TRI MOI NHAT (target cap nhat lien
 * tuc, khong capture value luc appear -> het ket 0).
 * Fix 16:07: digit style lineHeight = fontSize + tat font padding, do
 * truc tiep 1 digit; KHONG ep height len Text (ep height lam lech offset
 * cot, digit bi clip mat nhu anh may that).
 */
@Composable
fun NumberFlowText(
    value: Double,
    format: (Double) -> String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight? = null,
) {
    // Buoc cot = chieu cao Text tu nhien do truc tiep (font metrics
    // 1.219em Montserrat); ep lineHeight=fontSize lam buoc nho hon
    // chieu cao that -> digit lech dan va bi clip (anh 16:17).
    val digitStyle = remember(style) {
        style.copy(fontFeatureSettings = "tnum")
    }
    val text = format(value)
    val measurer = rememberTextMeasurer()
    val metrics = remember(digitStyle) {
        val zero = measurer.measure("0", digitStyle)
        zero.size.width to zero.size.height
    }
    val (digitWidthPx, lineHeightPx) = metrics
    Row(modifier = modifier.clipToBounds()) {
        val chars = text.toList()
        chars.forEachIndexed { index, ch ->
            val posFromRight = chars.size - 1 - index
            if (ch.isDigit()) {
                DigitColumn(
                    digit = ch.digitToInt(),
                    digitWidthPx = digitWidthPx,
                    lineHeightPx = lineHeightPx,
                    style = digitStyle,
                    color = color,
                    fontWeight = fontWeight,
                    key = posFromRight,
                )
            } else {
                Text(
                    ch.toString(),
                    style = digitStyle,
                    color = color,
                    fontWeight = fontWeight,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun DigitColumn(
    digit: Int,
    digitWidthPx: Int,
    lineHeightPx: Int,
    style: TextStyle,
    color: Color,
    fontWeight: FontWeight?,
    key: Int,
) {
    val density = LocalDensity.current
    val anim = remember(key) { Animatable(0f) }
    LaunchedEffect(digit) {
        anim.animateTo(
            digit.toFloat(),
            tween(M3EMotion.NumberRollMs, easing = M3EMotion.numberRoll),
        )
    }
    val offsetPx = -(anim.value * lineHeightPx)
    Box(
        modifier = Modifier
            .width(with(density) { digitWidthPx.toDp() })
            .height(with(density) { lineHeightPx.toDp() })
            .clipToBounds(),
    ) {
        Column(modifier = Modifier.offset { IntOffset(0, offsetPx.roundToInt()) }) {
            for (d in 0..9) {
                Text(
                    d.toString(),
                    style = style,
                    color = color,
                    fontWeight = fontWeight,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
