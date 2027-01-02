package com.smarthome.hume.feature.energy

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.composed
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.ui.components.M3EMotion

/**
 * Rise entrance giong demo (.rise): opacity 0->1, translateY 22px->0,
 * .7s emphasized decelerate, chay 1 lan duy nhat cho moi key.
 * [played] duoc nho o EnergyScreen de doi subtab khong replay.
 */
fun Modifier.riseOnce(
    key: String,
    delayMs: Int,
    played: MutableSet<String>,
): Modifier = composed {
    var shown by remember(key) { mutableStateOf(played.contains(key)) }
    LaunchedEffect(key) {
        if (!played.contains(key)) {
            shown = true
            played.add(key)
        }
    }
    // State (khong delegate): doc trong graphicsLayer -> chi cap nhat layer
    // moi frame, khong recompose/relayout the dang rise.
    val alpha = animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(700, delayMillis = delayMs, easing = M3EMotion.emphasized),
        label = "riseAlpha",
    )
    val dy = animateFloatAsState(
        targetValue = if (shown) 0f else 22f,
        animationSpec = tween(700, delayMillis = delayMs, easing = M3EMotion.emphasized),
        label = "riseDy",
    )
    this.graphicsLayer {
        this.alpha = alpha.value
        translationY = dy.value.dp.toPx()
    }
}

/**
 * Fade/slide ngan khi doi subtab — demo: .etab{transition:opacity .18s,transform .18s},
 * .pre{opacity:0;translateY(10px)}.
 */
fun Modifier.paneFade(visible: Boolean): Modifier = composed {
    // Snappy vat ly thay tween 180: bam segment lien tuc dao chieu
    // giua fade thi giu van toc; tween restart du 180ms lam alpha
    // khong ve 0 dung luc EnergyScreen doi pane sau delay 180ms
    // (pane moi hien nua mo roi sang dan = nhay hinh).
    val alpha = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = M3EMotion.snappy(),
        label = "paneAlpha",
    )
    val dy = animateFloatAsState(
        targetValue = if (visible) 0f else 10f,
        animationSpec = M3EMotion.snappy(),
        label = "paneDy",
    )
    this.graphicsLayer {
        this.alpha = alpha.value
        translationY = dy.value.dp.toPx()
    }
}

/**
 * Entrance stagger cho hang (doi che do Cong suat/Nang luong: fade/slide + stagger 45ms;
 * legend donut: tu phai sang, delay 250/400ms) — demo .dvrow.pre / .dli.
 */
fun Modifier.staggerEnter(
    index: Int,
    visible: Boolean,
    baseDelayMs: Int = 0,
    staggerMs: Int = 45,
    fromX: Float = 0f,
    fromY: Float = 10f,
): Modifier = composed {
    val d = if (visible) baseDelayMs + index * staggerMs else 0
    // Ra (visible=false) phai xong trong 180ms staging cua caller
    // (DevicesCard doi du lieu sau delay 180): ban cu ra cung 400/450ms
    // nen luc doi du lieu hang con alpha ~0,4 -> du lieu moi lo ra giua
    // fade. Vao giu nguyen 400/450 + stagger.
    val alpha = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) {
            tween(400, delayMillis = d, easing = M3EMotion.emphasized)
        } else {
            tween(180, easing = M3EMotion.emphasizedAcc)
        },
        label = "stagAlpha",
    )
    val ox = animateFloatAsState(
        targetValue = if (visible) 0f else fromX,
        animationSpec = if (visible) {
            tween(450, delayMillis = d, easing = M3EMotion.emphasized)
        } else {
            tween(180, easing = M3EMotion.emphasizedAcc)
        },
        label = "stagX",
    )
    val oy = animateFloatAsState(
        targetValue = if (visible) 0f else fromY,
        animationSpec = if (visible) {
            tween(450, delayMillis = d, easing = M3EMotion.emphasized)
        } else {
            tween(180, easing = M3EMotion.emphasizedAcc)
        },
        label = "stagY",
    )
    this.graphicsLayer {
        this.alpha = alpha.value
        translationX = ox.value.dp.toPx()
        translationY = oy.value.dp.toPx()
    }
}
