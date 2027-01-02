package com.smarthome.hume.core.ui.components

import android.os.SystemClock
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay

/**
 * Reduce Motion cua he thong: user tat animation (Animator duration
 * scale = 0 trong Developer options / tro nang). Doc 1 lan moi
 * composition dau (remember theo context) — doi setting giua chung
 * thi vao lai man hinh moi cap nhat, du cho hanh vi tinh.
 */
@Composable
internal fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}

/**
 * (A3, port iOS v105-v110) NumberFlow: entrance cuon 0 -> gia tri, so
 * live doi thi chay muot toi gia tri moi nhat (bai hoc v110: khong
 * capture value luc appear -> het ket 0).
 * Ban cot-digit (offset tung chu so) bi clip tren may that qua 3 vong
 * (16:07/16:17/16:21) nen thay bang tween gia tri + format moi frame,
 * easing numberRoll nhu iOS, chu tabular khong nhay ngang.
 *
 * Throttle trung binh (iOS NumberFlowText.swift): gom cac mau trong
 * cua so [throttleMs], het cua so cuon MOT lan toi trung binh cac mau
 * — so live khong chuyen dong lien tuc. Entrance bo qua throttle va
 * dap xuong gia tri MOI NHAT: trong cua so dau tien (toi da 1s) data
 * ve thi retarget ngay; neu gia tri dau la 0 (data chua ve) thi lan
 * doi dau tien sang khac 0 van bypass du ve muon hon 1s — khong ket
 * 0, khong doi them cua so throttle. [throttleMs] = 0: cuon ngay moi
 * lan doi (stepper nhiet do — phan hoi tay tuc thi).
 * Reduce Motion: hien ngay gia tri that, khong entrance/cuon/throttle.
 */
@Composable
fun NumberFlowText(
    value: Double,
    format: (Double) -> String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight? = null,
    throttleMs: Long = 1000,
) {
    val reduceMotion = rememberReduceMotion()
    val anim = remember { Animatable(if (reduceMotion) value.toFloat() else 0f) }
    val startedAt = remember { SystemClock.elapsedRealtime() }
    // Mau gom trong cua so throttle dang mo + co cua so.
    val samples = remember { mutableListOf<Double>() }
    val windowOpen = remember { mutableStateOf(false) }
    // Dich cuon tach rieng khoi effect gom mau: mo cua so moi khong
    // cancel cuon dang chay, va nguoc lai.
    var rollTarget by remember { mutableStateOf<Double?>(null) }
    var rollGen by remember { mutableIntStateOf(0) }
    var flushGen by remember { mutableIntStateOf(0) }
    val latestThrottleMs by rememberUpdatedState(throttleMs)
    // Tab an: cuon dung tai gia tri dang hien (Animatable giu nguyen),
    // mau throttle khong gom them; hien lai cuon tiep toi gia tri moi
    // nhat tu dung cho dung, khong nhay so.
    val tabActive = LocalTabActive.current
    var wasHidden by remember { mutableStateOf(false) }

    fun requestRoll(target: Double) {
        rollTarget = target
        rollGen++
    }

    LaunchedEffect(rollGen, reduceMotion, tabActive) {
        if (!tabActive) return@LaunchedEffect
        val target = rollTarget ?: return@LaunchedEffect
        if (reduceMotion) {
            anim.snapTo(target.toFloat())
        } else {
            anim.animateTo(
                target.toFloat(),
                tween(M3EMotion.NumberRollMs, easing = M3EMotion.numberRoll),
            )
        }
    }

    // Het cua so throttle: cuon 1 lan toi trung binh cac mau da gom.
    // Tab an thi khong dem cua so; hien lai effect duoi da bo mau cu
    // va cuon thang toi gia tri hien tai nen flush nay thay rong.
    LaunchedEffect(flushGen, tabActive) {
        if (!tabActive || flushGen == 0) return@LaunchedEffect
        delay(latestThrottleMs)
        if (samples.isEmpty()) {
            windowOpen.value = false
            return@LaunchedEffect
        }
        val avg = samples.sum() / samples.size
        samples.clear()
        windowOpen.value = false
        requestRoll(avg)
    }

    LaunchedEffect(value, reduceMotion, tabActive) {
        if (!tabActive) {
            // Khong gom mau khi an: gom ca thoi gian an thi trung
            // binh lech han gia tri hien tai luc quay lai.
            wasHidden = true
            return@LaunchedEffect
        }
        if (wasHidden) {
            // Vua hien lai: cua so throttle coi nhu da troi qua luc
            // an, cuon mot lan tu so dang dung toi gia tri moi nhat.
            wasHidden = false
            samples.clear()
            windowOpen.value = false
            requestRoll(value)
            return@LaunchedEffect
        }
        val entranceWindowMs = throttleMs.coerceIn(
            M3EMotion.NumberRollMs.toLong(),
            1000L,
        )
        // Entrance: trong cua so dau, hoac chua tung hien gia tri khac
        // 0 (data ve muon) — bypass throttle, dap xuong gia tri moi nhat.
        val inEntrance = SystemClock.elapsedRealtime() - startedAt <= entranceWindowMs ||
            (rollTarget ?: 0.0) == 0.0
        when {
            reduceMotion -> {
                samples.clear()
                windowOpen.value = false
                requestRoll(value)
            }
            throttleMs <= 0L || inEntrance -> requestRoll(value)
            else -> {
                samples.add(value)
                if (!windowOpen.value) {
                    windowOpen.value = true
                    flushGen++
                }
            }
        }
    }

    val tnumStyle = remember(style) {
        style.copy(fontFeatureSettings = "tnum")
    }
    // Chuoi da format qua derivedStateOf: frame nao chuoi khong doi
    // (vd "%.1f" khi gia tri cuon cham) thi Text khong recompose/
    // relayout — ban cu doc anim.value o composition, recompose
    // moi frame cuon so ke ca khi chu hien thi y het.
    val latestValue by rememberUpdatedState(value)
    val latestFormat by rememberUpdatedState(format)
    val displayText by remember(reduceMotion) {
        derivedStateOf {
            latestFormat(
                if (reduceMotion) latestValue else anim.value.toDouble(),
            )
        }
    }
    Text(
        text = displayText,
        style = tnumStyle,
        color = color,
        fontWeight = fontWeight,
        maxLines = 1,
        softWrap = false,
        modifier = modifier,
    )
}
