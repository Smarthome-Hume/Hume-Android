package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

/**
 * (A3, port iOS v105/v106/v108/v110) NumberFlow: so live cuon tung digit
 * theo chieu doc, entrance cuon 0 -> gia tri khi mo trang.
 * Bai hoc v110 bat buoc: entrance dap xuong GIA TRI MOI NHAT (target cap
 * nhat lien tuc, khong capture value luc appear -> het ket 0).
 * Be rong tabular (tnum) de cot digit khong nhay ngang.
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
    val tabularStyle = remember(style) {
        style.copy(fontFeatureSettings = "tnum")
    }
    val text = format(value)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // Chieu cao 1 dong + be rong 1 digit tabular, do 1 lan theo style.
    val metrics = remember(tabularStyle) {
        val zero = measurer.measure("0", tabularStyle)
        val full = measurer.measure("0123456789", tabularStyle)
        zero.size.width to full.size.height
    }
    val (digitWidthPx, lineHeightPx) = metrics
    Row(modifier = modifier.clipToBounds()) {
        // Khoa cot theo vi tri tu PHAI (thap phan thang hang khi doi do dai).
        val chars = text.toList()
        chars.forEachIndexed { index, ch ->
            val posFromRight = chars.size - 1 - index
            if (ch.isDigit()) {
                DigitColumn(
                    digit = ch.digitToInt(),
                    digitWidthPx = digitWidthPx,
                    lineHeightPx = lineHeightPx,
                    style = tabularStyle,
                    color = color,
                    fontWeight = fontWeight,
                    key = posFromRight,
                )
            } else {
                Text(
                    ch.toString(),
                    style = tabularStyle,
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
    // Entrance: bat dau o 0, cuon toi digit dich; dich doi giua chung thi
    // Animatable retarget ngay (gia tri moi nhat thang).
    val anim = remember(key) { Animatable(0f) }
    var started by remember(key) { mutableStateOf(false) }
    LaunchedEffect(digit) {
        if (!started) {
            started = true
            anim.animateTo(
                digit.toFloat(),
                tween(M3EMotion.NumberRollMs, easing = M3EMotion.numberRoll),
            )
        } else {
            anim.animateTo(
                digit.toFloat(),
                tween(M3EMotion.NumberRollMs, easing = M3EMotion.numberRoll),
            )
        }
    }
    val offsetPx = -(anim.value * lineHeightPx)
    Box(
        modifier = Modifier
            .width(with(density) { digitWidthPx.toDp() })
            .height(with(density) { lineHeightPx.toDp() })
            .clipToBounds(),
    ) {
        // Cot 0..9 xep doc, dich len theo digit hien tai.
        Box(modifier = Modifier.offset { IntOffset(0, offsetPx.roundToInt()) }) {
            androidx.compose.foundation.layout.Column {
                for (d in 0..9) {
                    Text(
                        d.toString(),
                        style = style,
                        color = color,
                        fontWeight = fontWeight,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.height(with(density) { lineHeightPx.toDp() }),
                    )
                }
            }
        }
    }
}
