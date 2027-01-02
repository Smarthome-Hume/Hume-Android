package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Port tu iOS: CountUpNumber.swift, ChaosCoordinator.swift (OvershootNumber),
 * ChaoticLoading.swift (ChaoticNumber).
 *
 * Cac composable so dong — dung cho con so chinh: kWh, VND, %, W...
 * Dung font trong [style] (font app dang chon), bat tabular digits de so
 * khong nhay ngang ma dau cham/dau phay van giu do rong tu nhien.
 * Khong hardcode mau/size — lay qua [style]/[color].
 */

/**
 * Singleton theo doi card nao da chay hieu ung trong session hien tai.
 * Port 1:1 tu iOS `ChaosCoordinator`.
 *
 * Vi du:
 * ```
 * if (ChaosCoordinator.shouldPlay("energy-card")) {
 *     // chay hieu ung lan dau
 * }
 * // Pull-to-refresh:
 * ChaosCoordinator.reset()
 * ```
 */
object ChaosCoordinator {
    private val playedIds = mutableSetOf<String>()

    /** Tra ve true neu la lan dau (nen chay hieu ung), dong thoi danh dau da chay. */
    @Synchronized
    fun shouldPlay(id: String): Boolean = playedIds.add(id)

    /** Reset khi can (vd: user pull-to-refresh). */
    @Synchronized
    fun reset() {
        playedIds.clear()
    }

    /** Reset 1 card cu the. */
    @Synchronized
    fun reset(id: String) {
        playedIds.remove(id)
    }
}

/**
 * Text so tu dong dem tu 0 len [value] khi xuat hien (hieu ung loading trang),
 * easing numberRoll (cubic-bezier .28,1.22,.32,1 nhu NumberFlow iOS).
 * Reduce Motion: hien ngay gia tri that.
 *
 * - [delayMs]: tre truoc khi bat dau (de stagger nhieu so).
 * - Khi [value] doi (data moi) → dem lai tu so dang hien.
 *
 * Port tu iOS `CountUpNumber` (30 steps, mac dinh 0.8s).
 *
 * Vi du:
 * ```
 * CountUpText(
 *     value = solarKwh,
 *     format = { "%.1f".format(it) },
 *     delayMs = 120, // stagger
 * )
 * ```
 */
@Composable
fun CountUpText(
    value: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    format: (Double) -> String = { "%.0f".format(it) },
    durationMs: Long = 800,
    delayMs: Long = 0,
) {
    val reduceMotion = rememberReduceMotion()
    val anim = remember { Animatable(if (reduceMotion) value.toFloat() else 0f) }
    var started by remember { mutableStateOf(false) }

    // LaunchedEffect tu cancel khi [value] doi → tuong duong iOS task?.cancel();
    // Animatable giu gia tri dang hien nen dem lai tu do, khong nhay ve 0.
    // Tab an: dung dem tai cho (stagger chua chay thi chua tieu);
    // hien lai dem tiep tu gia tri dang dung toi [value] moi nhat.
    val tabActive = LocalTabActive.current
    LaunchedEffect(value, reduceMotion, tabActive) {
        if (!tabActive) return@LaunchedEffect
        if (reduceMotion) {
            anim.snapTo(value.toFloat())
            return@LaunchedEffect
        }
        if (!started) {
            // onAppear: tre de stagger roi dem 0 → value (gia tri moi
            // nhat neu data ve trong luc tre — khong capture cu).
            started = true
            if (delayMs > 0) delay(delayMs)
        }
        anim.animateTo(
            value.toFloat(),
            tween(durationMs.toInt(), easing = M3EMotion.numberRoll),
        )
    }

    // derivedStateOf chuoi + remember tnum: ban cu recompose moi
    // frame va copy TextStyle (tnum) moi lan recompose.
    val latestValue by rememberUpdatedState(value)
    val latestFormat by rememberUpdatedState(format)
    val displayText by remember(reduceMotion) {
        derivedStateOf {
            latestFormat(
                if (reduceMotion) latestValue else anim.value.toDouble(),
            )
        }
    }
    val tnumStyle = remember(style) { style.tnum() }
    Text(
        text = displayText,
        modifier = modifier,
        style = tnumStyle,
        color = color,
    )
}

/**
 * So chay tu 0 → vot peak → lui ve dung gia tri.
 *
 * Trigger khi DATA ve lan dau ([value] 0 → >0), khong phai khi view tao —
 * dam bao user thay hieu ung du data load cham.
 * Cac lan update sau → animate muot thuong (khong overshoot).
 * Neu co [chaosId], moi card chi chay hieu ung 1 lan/session
 * (qua [ChaosCoordinator]); nil/tu chon → luon chay khi data ve.
 *
 * Port tu iOS `OvershootNumber` (duration mac dinh 1.0s,
 * peak = max(100, target * 1.25), phase 1: 45% / phase 2: 55%).
 *
 * Vi du:
 * ```
 * OvershootNumber(
 *     value = batterySoc,
 *     chaosId = "battery-card",
 *     format = { "${it.toInt()}%" },
 * )
 * ```
 */
@Composable
fun OvershootNumber(
    value: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    format: (Double) -> String = { "%.0f".format(it) },
    durationMs: Long = 1000,
    chaosId: String? = null,
    fontFamily: FontFamily? = null,
    throttleMs: Long = 1000,
) {
    // (A3, iOS v105-v110) Overshoot/Chaos da bi iOS xoa, thay bang
    // NumberFlow cuon digit. Giu API cu de moi call site thanh NumberFlow;
    // huong throttle trung binh + Reduce Motion cua NumberFlowText.
    // [durationMs]/[chaosId] giu cho tuong thich call site, khong con tac dung.
    NumberFlowText(
        value = value,
        format = format,
        style = if (fontFamily != null) style.copy(fontFamily = fontFamily) else style,
        modifier = modifier,
        color = if (color == Color.Unspecified) LocalContentColor.current else color,
        throttleMs = throttleMs,
    )
}

/**
 * Text so "nhay loan" truoc khi on dinh — hieu ung "dang tai".
 * Phase 1 (40%): nhay qua cac gia tri ngau nhien quanh gia tri that (±30%).
 * Phase 2 (60%): dem ve dung so voi easing emphasized decelerate.
 *
 * Port tu iOS `ChaoticNumber` (duration mac dinh 1.0s).
 *
 * Vi du:
 * ```
 * if (isLoading) ChaoticNumber(value = powerW) else Text("${powerW.toInt()} W")
 * ```
 */
@Composable
fun ChaoticNumber(
    value: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    format: (Double) -> String = { "%.0f".format(it) },
    durationMs: Long = 1000,
) {
    // (2026-10-14, Bug 5: phase 2 dung Animatable de muot 120Hz)
    var chaosDisplayed by remember { mutableDoubleStateOf(0.0) }
    val settleAnim = remember { Animatable(0f) }
    var settleFrom by remember { mutableDoubleStateOf(0.0) }
    var inSettle by remember { mutableStateOf(false) }
    // Tien do giu qua luc an tab: dang nhay loan thi tiep step con
    // lai, dang settle thi animate tiep tu pha dang dung — so hien
    // thi khong nhay khi quay lai tab. [value] doi that thi lam lai
    // tu dau nhu cu (ke ca doi luc an, xu ly khi hien lai).
    var chaosStep by remember { mutableStateOf(0) }
    var chaosValue by remember { mutableStateOf<Double?>(null) }
    val tabActive = LocalTabActive.current

    LaunchedEffect(value, tabActive) {
        if (!tabActive) return@LaunchedEffect
        if (chaosValue != value) {
            chaosValue = value
            chaosStep = 0
            inSettle = false
        }
        if (!inSettle) {
            // Phase 1: nhay loan (40% thoi gian) — giu step vi la hieu ung chu y
            val chaosSteps = 6
            while (chaosStep < chaosSteps) {
                val randomOffset = Random.nextDouble(-0.3, 0.3) * value
                chaosDisplayed = maxOf(0.0, value + randomOffset)
                chaosStep++
                delay((durationMs * 0.4 / chaosSteps).toLong())
            }
            // Phase 2: dem ve dung so (60% thoi gian) — Animatable vsync
            settleFrom = chaosDisplayed
            inSettle = true
            settleAnim.snapTo(0f)
        }
        // Thoi gian con lai theo pha: resume giua settle khong keo
        // dai gap doi, vi tri lien tuc.
        settleAnim.animateTo(
            1f,
            tween(
                (durationMs * 0.6 * (1f - settleAnim.value)).toInt()
                    .coerceAtLeast(1),
                easing = M3EMotion.emphasized,
            ),
        )
    }
    val latestValue by rememberUpdatedState(value)
    val latestFormat by rememberUpdatedState(format)
    val displayText by remember {
        derivedStateOf {
            val displayed = if (inSettle) {
                settleFrom + (latestValue - settleFrom) *
                    settleAnim.value.toDouble()
            } else {
                chaosDisplayed
            }
            latestFormat(displayed)
        }
    }
    val tnumStyle = remember(style) { style.tnum() }
    Text(
        text = displayText,
        modifier = modifier,
        style = tnumStyle,
        color = color,
    )
}
