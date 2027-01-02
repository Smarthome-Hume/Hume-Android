package com.smarthome.hume.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.pow
import kotlinx.coroutines.delay

/**
 * Port tu iOS: InsightPopup.swift (chi phan animation).
 *
 * Primitives tai dung cho popup overlay:
 * - Enter (iOS 58a3542): popup PHONG RA TU VI TRI NUT BAM (frame animation),
 *   khong dung scaleEffect. Neu khong co sourceRect, phong tu diem giua.
 * - Exit: fade + thu nho ve (giu don gian).
 * - Nen: scrim dim (tuong duong iOS ultraThinMaterial + dim 0.45),
 *   tap de dong, khong ripple.
 *
 * Luu y: Android khong co backdrop-blur re nhu iOS (can API 31+ RenderEffect
 * va snapshot nen), nen chi dung scrim dim — muon blur that thi caller tu
 * blur content ben duoi (vd: Haze hoac graphicsLayer tren content).
 *
 * Khong lam noi dung popup — nhom khac lam.
 *
 * Vi du:
 * ```
 * M3EPopupOverlay(
 *     visible = showPopup,
 *     onDismissRequest = { showPopup = false },
 *     sourceRectDp = buttonBoundsInRoot, // Rect (dp) cua nut bam, null = giua
 * ) {
 *     InsightCard(...)
 * }
 * ```
 */

/** Converter Rect <-> AnimationVector4D cho Animatable. */
private val RectConverter = TwoWayConverter<Rect, AnimationVector4D>(
    convertToVector = { AnimationVector4D(it.left, it.top, it.right, it.bottom) },
    convertFromVector = { Rect(it.v1, it.v2, it.v3, it.v4) },
)

/**
 * Specs animation popup — tai dung neu muon tu ghep AnimatedVisibility.
 * SwiftUI `spring(response:)` → Compose `spring(stiffness = (2π/response)²)`.
 */
object M3EPopupAnimation {
    /** Enter cu: scale spring 0.9 → 1 + fade (giu de tuong thich). */
    fun popupEnter(initialScale: Float = 0.9f): EnterTransition =
        fadeIn(tween(300)) + scaleIn(
            initialScale = initialScale,
            animationSpec = springFromResponse(responseSec = 0.35),
        )

    /** Exit: fade + scale nho (giu don gian nhu cu). */
    fun popupExit(targetScale: Float = 0.95f): ExitTransition =
        fadeOut(tween(300)) + scaleOut(
            targetScale = targetScale,
            animationSpec = springFromResponse(responseSec = 0.3),
        )

    /** Scrim chi fade (khong scale). */
    val scrimEnter: EnterTransition = fadeIn(tween(300))

    /** Scrim chi fade (khong scale). */
    val scrimExit: ExitTransition = fadeOut(tween(300))

    /**
     * Chuyen SwiftUI `spring(response:, dampingFraction:)` sang Compose spring.
     * stiffness = (2π / response)², dampingRatio = dampingFraction.
     */
    fun springFromResponse(
        responseSec: Double,
        dampingRatio: Float = 0.8f,
    ): FiniteAnimationSpec<Float> = spring(
        dampingRatio = dampingRatio,
        stiffness = (2 * PI / responseSec).pow(2).toFloat(),
    )
}

/**
 * Overlay popup fullscreen tai dung.
 *
 * - Scrim: [MaterialTheme.colorScheme.scrim] voi [scrimAlpha] (mac dinh 0.45
 *   nhu iOS), fade rieng 300ms, tap de dong (khong ripple) khi co
 *   [onDismissRequest].
 * - Content: phong ra tu [sourceRectDp] (vi tri nut bam) — port iOS 58a3542.
 *   Null → phong tu diem giua man hinh.
 *
 * Ban cu co 3 goc khung chong nhau:
 * 1. animRect.value doc trong COMPOSITION -> recompose ca popup (ke ca
 *    content bieu do) moi frame spring.
 * 2. Box bi ep size theo rect dang animate + onGloballyPositioned ghi
 *    kich thuoc do lam contentSize -> targetRect = chinh kich thuoc dang
 *    animate -> LaunchedEffect(targetRect) retarget spring MOI FRAME
 *    (vong phan hoi: dich chay theo hien tai, spring khong bao gio toi
 *    kho dich that) + content relayout/reflow chu moi frame.
 * 3. AnimatedVisibility boc ca scrim LAN content -> fade 300ms ap len ca
 *    the popup, khong phai "scrim fade rieng" nhu doc ghi.
 *
 * Ban nay: content do MOT lan o kho dich tu nhien, morph bang
 * graphicsLayer scale/translation doc animRect trong layer phase —
 * moi frame chi invalidate layer, khong recompose, khong relayout,
 * khong retarget. Scrim fade rieng; content giu trong composition
 * suot exit (300ms nhu scrim) de thu ve source.
 *
 * @param visible hien/an popup.
 * @param onDismissRequest null → scrim khong bat tap.
 * @param scrimAlpha do mo cua scrim (0..1), mac dinh 0.45 nhu iOS.
 * @param sourceRectDp Rect (px, toa do root — geometry Rect, vd boundsInRoot) cua nut bam de popup phong ra tu do. (Ten cu ghi "dp" la sai: geometry Rect luon la px.)
 * @param contentAlignment can chinh content, mac dinh giua.
 */
@Composable
fun M3EPopupOverlay(
    visible: Boolean,
    onDismissRequest: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.45f,
    sourceRectDp: Rect? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    // Content song suot exit de thu ve source; go sau 300ms = dung luc
    // scrim fade xong (AnimatedVisibility cu cung go o moc nay).
    // visible=true thi hien NGAY trong cung frame (khong doi effect),
    // exitAlive chi giu content o lai trong luc dong.
    var exitAlive by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) {
            exitAlive = true
        } else if (exitAlive) {
            delay(300)
            exitAlive = false
        }
    }
    val contentAlive = visible || exitAlive
    val scrimInteraction = remember { MutableInteractionSource() }
    var containerSizePx by remember { mutableStateOf<IntSize?>(null) }
    Box(
        modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                if (containerSizePx != size) containerSizePx = size
            },
    ) {
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.fillMaxSize(),
            enter = M3EPopupAnimation.scrimEnter,
            exit = M3EPopupAnimation.scrimExit,
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.scrim.copy(alpha = scrimAlpha),
                    )
                    .then(
                        if (onDismissRequest != null) {
                            Modifier.clickable(
                                interactionSource = scrimInteraction,
                                indication = null,
                                onClick = onDismissRequest,
                            )
                        } else {
                            Modifier
                        },
                    ),
            )
        }
        if (contentAlive) {
            PopupRectContent(
                visible = visible,
                sourceRectDp = sourceRectDp,
                contentAlignment = contentAlignment,
                containerSizePx = containerSizePx,
                content = content,
            )
        }
    }
}

/**
 * Content popup morph tu sourceRect → targetRect (port iOS 58a3542).
 * Content nam o kho dich tu nhien (can theo [contentAlignment] trong
 * Box cha); layer scale/translation dua no ve dung rect dang animate:
 * scale = rectAnimate / rectDich, dich tam = tamAnimate - tamDich.
 * Kho dich do bang onSizeChanged (chi ghi state khi kho that doi —
 * content doi chieu cao giua luc mo thi retarget mot lan, khong phai
 * moi frame nhu vong phan hoi cu).
 */
@Composable
private fun BoxScope.PopupRectContent(
    visible: Boolean,
    sourceRectDp: Rect?,
    contentAlignment: Alignment,
    containerSizePx: IntSize?,
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    var contentSizePx by remember { mutableStateOf<IntSize?>(null) }

    val targetRect = remember(contentSizePx, containerSizePx, contentAlignment) {
        val c = contentSizePx ?: return@remember null
        val box = containerSizePx ?: return@remember null
        val left = when (contentAlignment) {
            Alignment.CenterStart, Alignment.TopStart, Alignment.BottomStart -> 0f
            Alignment.CenterEnd, Alignment.TopEnd, Alignment.BottomEnd ->
                (box.width - c.width).toFloat()
            else -> (box.width - c.width) / 2f
        }
        val top = when (contentAlignment) {
            Alignment.TopStart, Alignment.TopCenter, Alignment.TopEnd -> 0f
            Alignment.BottomStart, Alignment.BottomCenter, Alignment.BottomEnd ->
                (box.height - c.height).toFloat()
            else -> (box.height - c.height) / 2f
        }
        Rect(left, top, left + c.width, top + c.height)
    }

    // Source: rect nut bam (px, toa do root — overlay fullscreen nen
    // trung toa do vung chua), hoac 40dp tai giua (fallback nhu iOS).
    val startRect = remember(sourceRectDp, containerSizePx, density) {
        sourceRectDp ?: containerSizePx?.let { box ->
            val half = with(density) { 20.dp.toPx() }
            val cx = box.width / 2f
            val cy = box.height / 2f
            Rect(cx - half, cy - half, cx + half, cy + half)
        }
    }

    val animRect = remember { Animatable(Rect(0f, 0f, 1f, 1f), RectConverter) }
    var placed by remember { mutableStateOf(false) }
    // MOT effect duy nhat: mo -> dich, dong -> nguon. Ban cu 3 effect
    // (Unit + targetRect + visible) cung animateTo chen nhau, effect sau
    // huy effect truoc giua chung. Retarget giua chung (dong khi dang
    // mo, mo lai khi dang dong) giu van toc spring, khong snap.
    LaunchedEffect(visible, targetRect, startRect) {
        val start = startRect ?: return@LaunchedEffect
        if (!placed) {
            animRect.snapTo(start)
            placed = true
        }
        val goal = if (visible) targetRect else start
        if (goal != null && animRect.value != goal) {
            // iOS v105: InsightPopup mo/dong -> smooth (k180/c26).
            animRect.animateTo(goal, animationSpec = M3EMotion.smooth())
        }
    }

    Box(
        modifier = Modifier
            .align(contentAlignment)
            .onSizeChanged { size ->
                // Chi ghi khi kho that doi: ghi state trong layout moi
                // lan do (ke ca bang nhau) van kich recompose.
                if (contentSizePx != size) contentSizePx = size
            }
            .graphicsLayer {
                val target = targetRect
                if (target == null || !placed) {
                    // Chua do duoc kho dich: an 1 frame thay vi nhay
                    // hien full-size roi moi thu ve source.
                    alpha = 0f
                } else {
                    val r = animRect.value
                    alpha = 1f
                    scaleX = if (target.width > 0f) r.width / target.width else 1f
                    scaleY = if (target.height > 0f) r.height / target.height else 1f
                    translationX = r.center.x - target.center.x
                    translationY = r.center.y - target.center.y
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
