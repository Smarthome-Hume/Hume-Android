package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * (A3, port iOS v105-v110) NumberFlow: entrance cuon 0 -> gia tri, so
 * live doi thi chay muot toi gia tri moi nhat (bai hoc v110: khong
 * capture value luc appear -> het ket 0).
 * Ban cot-digit (offset tung chu so) bi clip tren may that qua 3 vong
 * (16:07/16:17/16:21) nen thay bang tween gia tri + format moi frame,
 * easing numberRoll nhu iOS, chu tabular khong nhay ngang.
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
    val anim = remember { Animatable(0f) }
    LaunchedEffect(value) {
        anim.animateTo(
            value.toFloat(),
            tween(M3EMotion.NumberRollMs, easing = M3EMotion.numberRoll),
        )
    }
    Text(
        text = format(anim.value.toDouble()),
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color,
        fontWeight = fontWeight,
        maxLines = 1,
        softWrap = false,
        modifier = modifier,
    )
}
