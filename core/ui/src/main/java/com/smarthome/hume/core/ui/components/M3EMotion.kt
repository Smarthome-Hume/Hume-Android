package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Tab dang hien thi hay khong (keep-alive: tab an chi skip draw o
 * M3ERootScreen, composition/coroutine/animation ben trong VAN song).
 * Root cap `LocalTabActive provides isActiveTab` cho tung tab; mac dinh
 * true de man hinh ngoai he tab (sheet/popup/overlay) khong bi gate.
 *
 * DIEM NOI cho component co tick lien tuc (doc local nay, tat khi false):
 * - Da gate: [blink] tai day; MarqueeText (cuon chu),
 *   NumberFlowText/M3EAnimatedNumbers (cuon so), BorderBeam/
 *   WavyBatteryBar/BlinkDot/RippleDot (infinite), CameraFeedCard
 *   (snapshot polling + LIVE blink qua [blink]), EnergyFlowCard
 *   ping/sweep loop. Tat ca giu pha/vi tri tich luy: tab an dung
 *   vong lap, hien lai chay tiep tu dung cho dung, khong nhay hinh.
 * - Chua gate: MJPEG stream cua CameraFeedCard (chi snapshot),
 *   chart entrance, collectAsState slice trong cac man hinh tab an.
 * Animation mot lan (animateFloatAsState/spring) tu settle roi dung nen
 * khong can gate; chi infinite/polling/loop moi tick vinh vien.
 */
val LocalTabActive = compositionLocalOf { true }

/**
 * Motion tokens port tu demo HTML rev12.
 *
 * - emphasized:      cubic-bezier(.05,.7,.1,1)  — entrance (rise, sheet, dialog)
 * - emphasizedAcc:   cubic-bezier(.3,0,.8,.15)  — exit
 * - spring:          cubic-bezier(.34,1.45,.5,1) — press/morph tuong tac
 */
object M3EMotion {
    val emphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val emphasizedAcc: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val spring: Easing = CubicBezierEasing(0.34f, 1.45f, 0.5f, 1f)

    // ---- Token spring vat ly (iOS v105 M3EMotion.swift, nguyen van
    // Hume Motion Lab; mass = 1, zeta = damping / (2*sqrt(stiffness))) ----

    /** Cham, toggle, stepper — gon, dut khoat. k420/c34, zeta 0,83. */
    fun <T> snappy(): SpringSpec<T> = spring(dampingRatio = 0.83f, stiffness = 420f)

    /** Pill morph, no the, sheet — em, gan nhu khong nay. k180/c26, zeta 0,97. */
    fun <T> smooth(): SpringSpec<T> = spring(dampingRatio = 0.97f, stiffness = 180f)

    /** Chi cho nghich co chu dich — nay ro. k260/c15, zeta 0,47. */
    fun <T> bouncy(): SpringSpec<T> = spring(dampingRatio = 0.47f, stiffness = 260f)

    /** ease.out cubic-bezier(.22,1,.36,1) — chuyen dong khong co tay nguoi dung. */
    val easeOut: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    /** Cuon so NumberFlow: 650ms cubic-bezier(.28,1.22,.32,1). */
    val numberRoll: Easing = CubicBezierEasing(0.28f, 1.22f, 0.32f, 1f)
    const val NumberRollMs = 650
}

/**
 * Press morph theo demo: khi nhan, scale xuong [pressedScale] voi spring.
 * Dung thay cho clickable mac dinh o moi the co press effect.
 *
 * Doc gia tri animation trong graphicsLayer lambda -> chi invalidate draw,
 * khong recompose moi frame (fix 2026-09-30).
 */
fun Modifier.pressMorph(
    pressedScale: Float = 0.93f,
    onClick: (() -> Unit)? = null,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // onClick == null (node khong co hanh dong / nut disabled): chi QUAN
    // SAT cham de scale, KHONG clickable — ban cu clickable rong nuot
    // tap/long-press cua the cha (menu an giu, cardTapObserve) du khong
    // lam gi. Observe khong consume nen cu chi cha van nhan du su kien.
    var observedPressed by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(
        targetValue = if (pressed || observedPressed) pressedScale else 1f,
        // iOS v105: press -> snappy.
        animationSpec = M3EMotion.snappy(),
        label = "pressMorph",
    )
    val base = this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
    if (onClick != null) {
        base.clickable(
            interactionSource = interaction,
            indication = null,
            onClick = onClick,
        )
    } else {
        base.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                observedPressed = true
                try {
                    waitForUpOrCancellation()
                } finally {
                    observedPressed = false
                }
            }
        }
    }
}

/**
 * Blink vo han cho LIVE dot / neon — demo: blink 1.2–1.6s infinite.
 *
 * Doc alpha trong graphicsLayer lambda -> infinite transition chi
 * invalidate draw, khong recompose 60fps vinh vien (fix 2026-09-30).
 */
fun Modifier.blink(periodMs: Int = 1400): Modifier = composed {
    // Pha tich luy bang Animatable thay infinite transition: tab an
    // dung vong frame, alpha dung yen o pha dang do; hien lai chay
    // tiep tu dung pha (infinite transition tao lai thi alpha nhay
    // ve 1). Chu ky day du [periodMs]: 1 -> 0,25 nua dau, nguoc lai
    // nua sau (tween(periodMs/2) + Reverse nhu ban cu).
    val tabActive = LocalTabActive.current
    val phase = remember { Animatable(0f) }
    LaunchedEffect(tabActive, periodMs) {
        if (!tabActive) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            phase.snapTo((phase.value + dt * 1000f / periodMs) % 1f)
        }
    }
    this.graphicsLayer {
        val p = phase.value
        val triangle = if (p < 0.5f) p * 2f else (1f - p) * 2f
        alpha = 1f - 0.75f * triangle
    }
}

/**
 * State dieu khien neighbor-press cho mot nhom nut (demo: .press-main/.press-nei).
 *
 * Cach dung:
 * ```
 * val np = rememberNeighborPress(count = 4)
 * Row {
 *     items.forEachIndexed { i, _ ->
 *         Box(Modifier.weight(np.weightFor(i)).neighborPressable(np, i) { ... })
 *     }
 * }
 * ```
 * Nhan giu item i: item i weight 1.45, 2 item ke weight 0.82 (giong demo .rmm).
 */
@Composable
fun rememberNeighborPress(
    count: Int,
    pressedWeight: Float = 1.45f,
    neighborWeight: Float = 0.82f,
): NeighborPressState {
    return remember(count, pressedWeight, neighborWeight) {
        NeighborPressState(count, pressedWeight, neighborWeight)
    }
}

class NeighborPressState(
    val count: Int,
    val pressedWeight: Float = 1.45f,
    val neighborWeight: Float = 0.82f,
) {
    var pressedIndex: Int by mutableStateOf(-1)
        private set

    fun press(i: Int) { pressedIndex = i }
    fun release() { pressedIndex = -1 }

    /** Weight cho item i: pressedWeight neu dang nhan, neighborWeight neu ke ben, 1.0 con lai. */
    fun weightFor(i: Int): Float = when {
        pressedIndex < 0 -> 1f
        i == pressedIndex -> pressedWeight
        kotlin.math.abs(i - pressedIndex) == 1 -> neighborWeight
        else -> 1f
    }

    /** True neu item i la nut ke ben nut dang nhan (de scaleX nhu .nbtn.press-nei). */
    fun isNeighbor(i: Int): Boolean =
        pressedIndex >= 0 && kotlin.math.abs(i - pressedIndex) == 1
}

/**
 * Rung nhe khi tuong tac — demo: navigator.vibrate(6..10).
 * Dung: val haptic = rememberHaptic(); haptic()
 */
@Composable
fun rememberHaptic(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    return { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
}

/**
 * Rung mot nhip ro khi an giu kich hoat (nhac the keo / mo menu /
 * vao che do sua) — user 02/01/2027. LongPress manh hon
 * TextHandleMove cua cham thuong de phan biet duoc luc the nhac len.
 */
@Composable
fun rememberLongPressHaptic(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    return { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
}

/**
 * Quan sat trang thai pressed tu mot MutableInteractionSource dung chung.
 */
@Composable
fun MutableInteractionSource.collectPressedAsState(): State<Boolean> =
    collectIsPressedAsState()
