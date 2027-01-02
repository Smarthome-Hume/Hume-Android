package com.smarthome.hume.feature.energy

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.model.BatteryFlowState
import com.smarthome.hume.core.model.EnergyFlowState
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.theme.M3ETokens
import com.smarthome.hume.core.ui.components.HorizontalBatteryIcon
import com.smarthome.hume.core.ui.components.LocalTabActive
import com.smarthome.hume.core.ui.components.RippleDot
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.components.OvershootNumber
import com.smarthome.hume.core.ui.components.blink
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.toSmartPowerParts
import java.util.Locale
import kotlin.math.roundToInt

private const val VB_W = 380f
private const val VB_H = 430f
// Node 150 rong + 6 don vi viewBox moi ben ra NGOAI (156): mep NGOAI
// thang hang voi title/cac thanh phan khac trong the (cung padding the
// 16dp), mep TRONG giu nguyen o 156/224 nen kenh line 68px giua 2 node,
// track + hub khong doi (2026-11-18, user: 4 node bi thut so voi title).
// iOS FlowNodeView van 150 + offset 6 — day la sua rieng Android theo
// lenh user, khong copy iOS.
// Giam chieu cao node 190->175 (2026-10-01, user: the can doi hon).
// 2026-11-18 (user 09:49): giam MANH chieu cao node — san NODE_H
// 175->150 + thu icon/box/padding/chu trong node (xem FlowNode):
// node cao nhat (Pin) 172,5 -> 146,1dp (-26,4dp, -15,3%), tinh theo
// tong chieu cao cac thanh phan (padding doc 20->16, icon box 44->36,
// khe icon->label 8->6, gia tri 16->14sp, kWh 14->12sp, badge/SOC gon
// lai). San 150 van tren san noi dung moi o be rong dien thoai
// thuong (150*maxW/380 ~ 130dp < 146,1dp) nen noi dung quyet dinh.
private const val NODE_W = 150f
private const val NODE_OUT = 6f // do rong them moi ben ra ngoai (don vi viewBox)
private const val NODE_H = 150f

// d = delta chieu cao moi hang node so voi thiet ke goc (NODE_H 150),
// do FlowArea do duoc. Hang tren dich hub +d; hang duoi dich +2d vi ca hang
// tren da cao them. d = 0 -> dung toa do goc.
private fun prodPath(d: Float) = Path().apply {
    moveTo(146f, 62f); lineTo(166f, 62f); quadraticTo(176f, 62f, 176f, 78f); lineTo(176f, 198f + d)
}
private fun gridPath(d: Float) = Path().apply {
    moveTo(204f, 198f + d); lineTo(204f, 78f); quadraticTo(204f, 62f, 214f, 62f); lineTo(234f, 62f)
}
private fun consPath(d: Float) = Path().apply {
    moveTo(176f, 262f + d); lineTo(176f, 374f + 2f * d); quadraticTo(176f, 390f + 2f * d, 166f, 390f + 2f * d); lineTo(146f, 390f + 2f * d)
}
private fun battPath(d: Float) = Path().apply {
    moveTo(204f, 262f + d); lineTo(204f, 374f + 2f * d); quadraticTo(204f, 390f + 2f * d, 214f, 390f + 2f * d); lineTo(234f, 390f + 2f * d)
}

/** Toc do sweep: 18/v giay, clamp 4-14s — v la kW (dung abs de gia tri am van co toc do). */
private fun sweepMs(powerKw: Double): Int =
    (minOf(14.0, maxOf(4.0, 18.0 / maxOf(0.15, kotlin.math.abs(powerKw)))) * 1000).roundToInt()

/**
 * Don vi linh hoat (2026-09-30, user): |W| < 1000 -> hien W (0 so le),
 * >= 1000W -> hien kW (1 so le). Tra ve (so, don vi) de style rieng.
 */
private fun powerNumUnit(watts: Double): Pair<String, String> {
    return watts.toSmartPowerParts()
}

/**
 * Co dong chay = gia tri HIEN THI khac 0.
 * Fix bug (2026-09-30): truoc day nguong animation la 5W trong khi hien thi
 * lam tron den 0.1kW -> gia tri 5-50W hien "0.0 kW" nhung duong van chay.
 * Gio: hien "0 W" <=> khong chay, khong con lech.
 */
private fun hasPowerFlow(watts: Double): Boolean = watts.roundToInt() != 0

/**
 * Flow card M3E: 4 node + hub bolt o giua, sweep tren elbow track.
 * Port tu demo v4 rev12 (.flx).
 */

/** Dich trang thai inverter Solis sang tieng Viet (port iOS solisStatusVN). */
private fun solisStatusVn(raw: String, cs: androidx.compose.material3.ColorScheme): Pair<String, Color> {
    // (A-12) Nhan tieng Viet giu nguyen tai day; mau lay tu ham chung
    // [inverterStatusColor] (standby / khong ro -> xanh la nhu cu).
    val label = when (raw.lowercase().trim()) {
        "generating" -> "Đang phát điện"
        "no grid" -> "Mất điện lưới"
        "waiting" -> "Đang chờ"
        "normal operation" -> "Hoạt động bình thường"
        "bypass / inverting / running" -> "Đang chạy bypass"
        "bypass / inverting / synchronize" -> "Đang đồng bộ"
        "fault" -> "Lỗi"
        "standby" -> "Chờ sẵn"
        // Trang thai la (ke ca "null" tu may) -> "Không rõ", khong hien gia
        // tri tho tieng Anh (port iOS M3EEnergyView.swift:31; rong -> "—").
        else -> if (raw.isEmpty()) "—" else "Không rõ"
    }
    return label to inverterStatusColor(raw, cs)
}

// LineHeight chuan iOS (SwiftUI mac dinh = line height tu nhien cua
// Montserrat: hhea (968+251)/1000 = 1.219 x co chu; M3ETheme.swift
// khong set lineHeight). Android theme M3 dat lineHeight lon hon
// (vd titleMedium 24 thay vi 19.5) nen the cao hon iOS — set rieng
// tung Text trong file nay ve 1.219 x size: 22->26.8, 16->19.5,
// 14->17.1, 12->14.6, 11->13.4 (sp). Rieng 2 dong kWh: Android
// dang ep 15/16sp, iOS mac dinh 13.4/17.1 — sua ve dung so iOS.

@Composable
fun EnergyFlowCard(
    flow: EnergyFlowState,
    risePlayed: MutableSet<String>,
    modifier: Modifier = Modifier,
    /** Bam node pin -> mo popup pin tai cho (muc 14). */
    onBatteryClick: () -> Unit = {},
) {
    // v122: trang thai pin ESP (nhan giu 3s tu BatteryStateStore).
    val battState = flow.battState
    val soc = flow.soc
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = 0.dp,
        modifier = modifier
            .riseOnce("sol-flow", 410, risePlayed),
    ) {
        Column(Modifier.padding(
            start = M3ETokens.Spacing.Lg, end = M3ETokens.Spacing.Lg,
            top = M3ETokens.Spacing.Xl, bottom = M3ETokens.Spacing.Lg,
        )) {
            // header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Text(
                        "Năng lượng",
                        // Title 17pt theo lenh user 18/11 (token CardTitle;
                        // iOS Flow dung titleLarge 22pt).
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = M3ETokens.Text.CardTitle.fontSize,
                            lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                        ),
                    )
                    // Bo chu thich "Dong chay thoi gian thuc" (2026-09-30, user yeu cau).
                    // Dong trang thai inverter (port iOS 007d8ce): doc tu sensor moi.
                    val invStatus = flow.inverterStatus
                    val (statusText, statusColor) = solisStatusVn(invStatus, MaterialTheme.colorScheme)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = M3ETokens.Spacing.Xs),
                    ) {
                        // A17+v111: ripple 3 vong, toc do theo cong suat.
                        RippleDot(
                            color = statusColor,
                            throughputW = kotlin.math.abs(flow.consKw) * 1000.0,
                            dotSize = M3ETokens.Spacing.Sm,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            statusText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                // Nguyen tac baseline: don vi "kWh" thang chan voi gia tri
                // (alignByBaseline, khong CenterVertically — don vi nho hon
                // se lech chan). Cham xanh giu can giua doc rieng.
                Row {
                    Box(
                        Modifier
                            .align(Alignment.CenterVertically)
                            .size(M3ETokens.Spacing.Sm)
                            .clip(CircleShape)
                            .background(M3ETokens.StatusColors.Connection.Connected)
                            .blink(1600),
                    )
                    Spacer(Modifier.width(7.dp))
                    // kWh hom nay: overshoot khi data ve (port iOS 84dfe2c, flow-today)
                    OvershootNumber(
                        value = flow.todayKwh,
                        format = { String.format(Locale.US, "%.1f", it) },
                        durationMs = 1000,
                        chaosId = "flow-today",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                            lineHeight = M3ETokens.naturalLineHeight(22.sp),
                        ),
                        modifier = Modifier.alignByBaseline(),
                    )
                    Text(
                        " kWh",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            FlowArea(
                flow = flow,
                battState = battState,
                soc = soc,
                onBatteryClick = onBatteryClick,
            )
        }
    }
}

@Composable
private fun FlowArea(
    flow: EnergyFlowState,
    battState: BatteryFlowState,
    soc: Double,
    onBatteryClick: () -> Unit,
) {
    // (2026-10-22, user) Kich thuoc node TU DONG theo node can nhieu chieu
    // cao nhat: node Pin co 2 dong kWh sac/xa nen cao nhat — ca 4 node lay
    // theo chieu cao do duoc lon nhat, the cao theo. Truoc day NODE_H co
    // dinh 175, noi dung phinh ra bi ep vao khung chet. Cach lam:
    // SubcomposeLayout lay chieu cao noi dung tung node o width chuan bang
    // maxIntrinsicHeight (Spacer weight cua FlowNode co thanh 0 khi do
    // intrinsic, nhu khi do khong gioi han) -> nodeH = max; moi node chi
    // measure 1 lan voi Constraints.fixed(nodeW, nodeH) (do 2 lan = crash,
    // xem FIX crash 1 o duoi).
    SubcomposeLayout(Modifier.fillMaxWidth()) { constraints ->
        val maxW = constraints.maxWidth
        val scale = maxW / VB_W // px cho 1 don vi viewBox
        // Node rong ra ngoai NODE_OUT moi ben: mep ngoai = 0 / maxW (thang
        // hang title), mep trong giu o 156/224 nen kenh giua 2 node van 68
        // don vi viewBox, track + hub khong doi. Chi do 1 lan (xem FIX
        // crash 1 o duoi): intrinsic height lay theo nodeW moi nay.
        val nodeW = ((NODE_W + NODE_OUT) * scale).roundToInt()
        val margin = (6f * scale).roundToInt() // chi con dung cho khe DOC (tren/duoi)
        val gap = (68f * scale).roundToInt() // kenh giua 2 hang (hub + track)
        val hubPx = (64f * scale).roundToInt()

        val pvM = subcompose("pv") {
        FlowNode(
            icon = { MsIcon(M3EIcons.SolarPower, null, tint = M3ETokens.StatusColors.Battery, modifier = Modifier.size(18.dp)) },
            tintBg = Color(0xFFF59E0B).copy(alpha = M3ETokens.Alpha.TintBg),
            tintFg = M3ETokens.StatusColors.Battery,
            label = "Sản xuất", valueKw = flow.prodKw,
            // Nang luong (kWh) tung node — port iOS commit 46c365f (muc 25)
            energyKwh = flow.pvKwh,
            modifier = Modifier,
        ) {
            val prodTot = flow.prodKw.coerceAtLeast(0.01)
            SegBar(
                items = listOf(
                    "PV1" to flow.pv1Kw,
                    "PV2" to flow.pv2Kw,
                ),
                total = prodTot,
            )
        }
        }
        val gridM = subcompose("grid") {
        val gridBadgeFg = if (flow.gridOn) LocalHumeExtraColors.current.success else Color(0xFFBA1A1A)
        FlowNode(
            icon = { MsIcon(M3EIcons.ElectricMeter, null, tint = Color(0xFF2F6EA3), modifier = Modifier.size(18.dp)) },
            tintBg = Color(0xFF2F6EA3).copy(alpha = M3ETokens.Alpha.TintBg),
            tintFg = Color(0xFF2F6EA3),
            label = "Lưới điện", valueKw = flow.gridKw,
            energyKwh = flow.gridKwh,
            modifier = Modifier,
        ) {
            // Pill trang thai luoi: can giua ngang trong node (2026-09-30, user).
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (flow.gridOn) "Cấp điện" else "Mất điện",
                    style = MaterialTheme.typography.labelSmall.copy(
                        lineHeight = M3ETokens.Text.Caption.lineHeight,
                    ),
                    color = gridBadgeFg,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(gridBadgeFg.copy(alpha = M3ETokens.Alpha.TintBg))
                        .padding(horizontal = 9.dp, vertical = M3ETokens.Spacing.Xs),
                )
            }
        }
        }
        val homeM = subcompose("home") {
        FlowNode(
            icon = {
                MsIcon(
                    if (flow.gridOn) M3EIcons.Home else M3EIcons.Plug,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            },
            tintBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            tintFg = MaterialTheme.colorScheme.primary,
            // Mat dien: tai chay qua cong backup -> doi ten node (2026-09-30, user).
            label = if (flow.gridOn) "Tiêu thụ" else "Cổng phụ",
            valueKw = flow.consKw,
            energyKwh = flow.homeKwh,
            modifier = Modifier,
        ) {
            val tot = (flow.cb1Kw + flow.cb2Kw + flow.cb3Kw).coerceAtLeast(0.01)
            SegBar(
                items = listOf(
                    "CB1" to flow.cb1Kw,
                    "CB2" to flow.cb2Kw,
                    "CB3" to flow.cb3Kw,
                ),
                total = tot,
            )
        }
        }
        val battM = subcompose("batt") {
        // v122: trang thai tu BatteryStateStore (ESP, nhan giu 3s):
        // duong Sac / am Xa / dung 0 Nghi, 1W cung tinh sac/xa — bo
        // nguong lam tron 0W cu. Nghi khong to mau (trung tinh).
        val battResting = battState == BatteryFlowState.RESTING
        val battFg = when (battState) {
            BatteryFlowState.RESTING ->
                MaterialTheme.colorScheme.onSurfaceVariant
            BatteryFlowState.CHARGING -> LocalHumeExtraColors.current.success
            BatteryFlowState.DISCHARGING -> Color(0xFFF97316)
        }
        FlowNode(
            icon = {
                HorizontalBatteryIcon(
                    soc = soc.roundToInt(),
                    color = battFg,
                    // Glyph pin ngang: rong 24 (hinh ngang, ngoai le ti le
                    // 0,5 cua disc 36), cao 14.
                    modifier = Modifier.size(
                        width = 24.dp,
                        height = 14.dp,
                    ),
                )
            },
            // Nghi khong to mau (v122 iOS tintBg trong suot).
            tintBg = if (battResting) Color.Transparent
                else battFg.copy(alpha = M3ETokens.Alpha.TintBg),
            tintFg = battFg,
            label = "Pin", valueKw = flow.battKw,
            // Pin: 2 dong kWh rieng sac/xa (port iOS commit 46c365f, muc 25)
            energyKwh = flow.battChgKwh, energyLabel = "Sạc",
            energyKwh2 = flow.battDisKwh, energyLabel2 = "Xả",
            badge = when (battState) {
                BatteryFlowState.RESTING -> "Nghỉ"
                BatteryFlowState.CHARGING -> "Đang sạc"
                BatteryFlowState.DISCHARGING -> "Đang xả"
            },
            badgeBg = if (battResting) Color.Transparent
                else battFg.copy(alpha = M3ETokens.Alpha.TintBg),
            badgeFg = battFg,
            // Bam node pin -> mo trang Powerwall 3D (N-05, port iOS v69 4d6aa26).
            onClick = onBatteryClick,
            modifier = Modifier,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "SOC",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = M3ETokens.Text.Caption.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // SOC %: overshoot khi data ve (port iOS 84dfe2c, flow-soc)
                OvershootNumber(
                    value = soc,
                    format = { "${it.roundToInt()}%" },
                    durationMs = 800,
                    chaosId = "flow-soc",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = M3ETokens.Text.Caption.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // 2026-11-18: khe SOC -> thanh 6 -> 4dp, thanh SOC 6 -> 5dp
            // (ha chieu cao node Pin, node cao nhat).
            Spacer(Modifier.height(4.dp))
            // demo .flsocbar i{transition:width .6s ease}
            // State (khong delegate): doc trong drawBehind cua thanh SOC.
            // Mau capture o composition (CompositionLocal khong doc trong draw).
            val socBarColor = LocalHumeExtraColors.current.success
            val socFrac = animateFloatAsState(
                targetValue = (soc / 100).toFloat().coerceIn(0f, 1f),
                animationSpec = tween(600),
                label = "flSoc",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val f = socFrac.value.coerceIn(0f, 1f)
                            drawRoundRect(
                                color = socBarColor,
                                topLeft = Offset.Zero,
                                size = Size(size.width * f, size.height),
                                cornerRadius = CornerRadius(size.height / 2f),
                            )
                        },
                )
            }
        }
        }

        // FIX crash 1 (16:04:45 PID 28437 + 16:05:03 PID 30841, x2 giong het):
        // moi Measurable chi duoc measure 1 LAN trong 1 luot measure cua
        // SubcomposeLayout. Truoc day do chieu cao node bang measure() voi
        // Constraints.fixedWidth(nodeW) roi measure LAI cung Measurable voi
        // Constraints.fixed(nodeW, nodeH) o :409-412 -> Compose nem
        // IllegalStateException "measure() may not be called multiple times
        // on the same Measurable" ngay khi vao tab Nang luong.
        // Lay chieu cao bang maxIntrinsicHeight(nodeW) — intrinsic query
        // KHONG tinh la measure — roi chi measure 1 lan duy nhat voi fixed().
        // FlowNode la Column chuan (Spacer weight = 0 ca khi do intrinsic lan
        // khi do khong gioi han chieu cao) nen intrinsic height == chieu cao
        // do duoc truoc day; nodeH va layout nhin thay khong doi.
        val nodeH = maxOf(
            pvM.maxOf { it.maxIntrinsicHeight(nodeW) },
            gridM.maxOf { it.maxIntrinsicHeight(nodeW) },
            homeM.maxOf { it.maxIntrinsicHeight(nodeW) },
            battM.maxOf { it.maxIntrinsicHeight(nodeW) },
            (NODE_H * scale).roundToInt(), // san = thiet ke goc 175
        )
        val totalH = margin * 2 + gap + nodeH * 2
        // ViewBox dong: moi hang node cao them delta -> VB_H tang 2*delta;
        // track + hub dich theo delta (xem prodPath/gridPath/consPath/battPath).
        val delta = nodeH / scale - NODE_H
        val dynVbH = VB_H + 2f * delta

        val fixed = Constraints.fixed(nodeW, nodeH)
        val pvP = pvM.map { it.measure(fixed) }
        val gridP = gridM.map { it.measure(fixed) }
        val homeP = homeM.map { it.measure(fixed) }
        val battP = battM.map { it.measure(fixed) }
        val tracksP = subcompose("tracks") {
            FlowTracks(flow = flow, battState = battState, vbH = dynVbH, delta = delta)
        }.map { it.measure(Constraints.fixed(maxW, totalH)) }
        val hubDp = hubPx.toDp()
        val hubP = subcompose("hub") {
        val hub = hubDp
        val primary = MaterialTheme.colorScheme.primary
        // v122: nhanh pin tinh theo trang thai ESP (1W van sac/xa
        // that), khong theo nguong W nhu 3 nhanh con lai.
        val hasFlow = listOf(flow.prodKw, flow.gridKw, flow.consKw)
            .any { (it * 1000).roundToInt() != 0 } ||
            battState != BatteryFlowState.RESTING
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            if (hasFlow) {
                // Dot 2C: hub nhan throughput (iOS HubView powerKw =
                // nhanh lon nhat trong 4 nhanh, chu ky 3,2s -> 0,9s
                // smoothstep/6kW). Pha tich luy nhu RippleDot core de
                // doi toc do khong nhay pha; scale/alpha giu nguyen
                // (1 -> 1,9 trong 80% chu ky, alpha 0,7 -> 0).
                val throughputKw = maxOf(
                    kotlin.math.abs(flow.prodKw), kotlin.math.abs(flow.gridKw),
                    kotlin.math.abs(flow.consKw), kotlin.math.abs(flow.battKw),
                )
                val pingPhase = remember { Animatable(0f) }
                // Vong frame duy nhat + rememberUpdatedState: ban cu
                // LaunchedEffect(throughputKw) huy/tao lai coroutine
                // moi tick cong suat realtime (nhu RippleDot da sua).
                val pingX = (throughputKw / 6.0).coerceIn(0.0, 1.0)
                val pingSmooth = pingX * pingX * (3 - 2 * pingX)
                val currentPeriod by rememberUpdatedState(
                    (3.2 - 2.3 * pingSmooth).toFloat(),
                )
                // Tab an: dung ping hub, pha giu nguyen; hien lai
                // lan tiep tu dung pha.
                val tabActive = LocalTabActive.current
                LaunchedEffect(tabActive) {
                    if (!tabActive) return@LaunchedEffect
                    var last = withFrameNanos { it }
                    while (true) {
                        val now = withFrameNanos { it }
                        val dt = (now - last) / 1_000_000_000f
                        last = now
                        pingPhase.snapTo(
                            (pingPhase.value + dt / currentPeriod) % 1f,
                        )
                    }
                }
                // pingPhase doc TRONG graphicsLayer: doc o composition cu
                // lam hub recompose moi frame (vong snapTo vo han).
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val pingT = (pingPhase.value / 0.8f).coerceIn(0f, 1f)
                            val pScale = 1f + 0.9f * pingT
                            scaleX = pScale
                            scaleY = pScale
                            alpha = 0.7f * (1f - pingT)
                        }
                        .border(M3ETokens.Border.Medium, primary, CircleShape),
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(M3ETokens.Spacing.Sm, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                // Inverter: hop bien tan + song sine AC (thay cho bolt)
                InverterGlyph(
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(hub * 0.52f),
                )
            }
        }
        }.map { it.measure(Constraints.fixed(hubPx, hubPx)) }

        layout(maxW, totalH) {
            tracksP.forEach { it.placeRelative(0, 0) }
            pvP.forEach { it.placeRelative(0, margin) }
            gridP.forEach { it.placeRelative(maxW - nodeW, margin) }
            homeP.forEach { it.placeRelative(0, totalH - margin - nodeH) }
            battP.forEach { it.placeRelative(maxW - nodeW, totalH - margin - nodeH) }
            hubP.forEach { it.placeRelative(maxW / 2 - hubPx / 2, totalH / 2 - hubPx / 2) }
        }
    }
}

@Composable
private fun FlowTracks(flow: EnergyFlowState, battState: BatteryFlowState, vbH: Float, delta: Float) {
    val primary = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    data class Track(val path: Path, val powerW: Double, val reverse: Boolean)
    // Path goc chi phu thuoc delta: remember thay vi cap phat 4 Path
    // moi lan flow tick recompose.
    val basePaths = remember(delta) {
        listOf(prodPath(delta), gridPath(delta), consPath(delta), battPath(delta))
    }
    val tracks = listOf(
        Track(basePaths[0], flow.prodKw * 1000, false),
        // gridPath huong hub->node; khi grid > 0 (mua dien) dong chay nguoc lai node->hub
        Track(basePaths[1], flow.gridKw * 1000, (flow.gridKw * 1000).roundToInt() > 0),
        Track(basePaths[2], flow.consKw * 1000, false),
        // Chieu dong pin theo trang thai ESP: xa = node->hub (nguoc),
        // sac/nghi = hub->node (nghi thi battKw = 0, track tinh).
        Track(
            basePaths[3],
            // Sac/xa duoi 0,5W van phai chay track (bo deadband v122):
            // san 1W cho cong hasPowerFlow, toc do sweep khong doi dang ke.
            if (battState == BatteryFlowState.RESTING) 0.0
            else maxOf(flow.battKw * 1000, 1.0),
            battState == BatteryFlowState.DISCHARGING,
        ),
    )
    // Pha dash tich luy tung track thay infinite transition: tab an
    // dung vong frame, hien lai dash chay tiep tu dung vi tri (tao
    // lai transition thi pha ve 0, net sang nhay cho). Toc do =
    // 1270 don vi viewBox moi sweepMs (chu ky dash 70+1200=1270 nen
    // wrap modulo 1270 lien mach); cong suat doi thi toc do doi
    // theo ngay, pha lien tuc — khong can nguong 12% chong restart
    // cua ban transition cu. Khong co dong (hien "0 W") -> rate 0,
    // track tinh nhu cu; ca 4 track tinh thi khong chay vong frame.
    val phases = remember { List(4) { Animatable(0f) } }
    val rates = tracks.map { t ->
        if (!hasPowerFlow(t.powerW)) {
            0f
        } else {
            val perSec = 1270f * 1000f / sweepMs(t.powerW / 1000.0)
            if (t.reverse) perSec else -perSec
        }
    }
    val currentRates by rememberUpdatedState(rates)
    val anyFlow = rates.any { it != 0f }
    val tabActive = LocalTabActive.current
    LaunchedEffect(tabActive, anyFlow) {
        if (!tabActive || !anyFlow) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            currentRates.forEachIndexed { i, rate ->
                if (rate != 0f) {
                    var v = (phases[i].value + rate * dt) % 1270f
                    if (v < 0f) v += 1270f
                    phases[i].snapTo(v)
                }
            }
        }
    }
    // Cache path da scale theo (size, vbH, delta): hinh hoc
    // track tinh, chi pha dash chay. Ban cu moi frame sweep cap phat
    // 4 Path + 4 Matrix + copy/transform path native. (Stroke
    // sweep/glow van tao moi frame vi chua dash phase thay doi.)
    val trackCache = remember {
        object {
            var w = -1f; var h = -1f; var vbH = -1f; var delta = Float.NaN
            val paths = List(4) { Path() }
            val matrix = Matrix()
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        val sx = size.width / VB_W
        val sy = size.height / vbH
        if (trackCache.w != size.width || trackCache.h != size.height ||
            trackCache.vbH != vbH || trackCache.delta != delta
        ) {
            trackCache.w = size.width; trackCache.h = size.height
            trackCache.vbH = vbH; trackCache.delta = delta
            trackCache.matrix.reset()
            trackCache.matrix.scale(sx, sy)
            tracks.forEachIndexed { i, t ->
                trackCache.paths[i].reset()
                trackCache.paths[i].addPath(t.path)
                trackCache.paths[i].transform(trackCache.matrix)
            }
        }
        val trackStroke = Stroke(
            width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round,
        )
        val trackDrawColor = trackColor.copy(alpha = M3ETokens.Alpha.Track)
        val glowColor = primary.copy(alpha = 0.5f)
        // Do day net chay theo gia tri: lon nhat 4.5.dp (= 5.dp hien tai - 10%), nho nhat 1.5.dp
        val maxP = tracks.maxOf { kotlin.math.abs(it.powerW) }.coerceAtLeast(0.01)
        tracks.forEachIndexed { i, t ->
            val frac = (kotlin.math.abs(t.powerW) / maxP).toFloat().coerceIn(0.08f, 1f)
            val sweepW = 1.5.dp + 3.dp * frac
            val glowW = sweepW * 2.2f
            val path = trackCache.paths[i]
            drawPath(
                path = path,
                color = trackDrawColor,
                style = trackStroke,
            )
            // Khong co dong (hien "0 W") -> chi ve track mo, khong ve net sweep
            // (ca doan dash tinh cung khong hien).
            if (!hasPowerFlow(t.powerW)) return@forEachIndexed
            val dash = PathEffect.dashPathEffect(floatArrayOf(70f * sx, 1200f * sx), phases[i].value * sx)
            // glow underlay (demo: drop-shadow(0 0 7px primary 70%) tren net sweep 5px)
            drawPath(
                path = path, color = glowColor,
                style = Stroke(width = glowW.toPx(), cap = StrokeCap.Round, pathEffect = dash),
            )
            drawPath(
                path = path, color = primary,
                style = Stroke(width = sweepW.toPx(), cap = StrokeCap.Round, pathEffect = dash),
            )
        }
    }
}

@Composable
private fun FlowNode(
    icon: @Composable () -> Unit,
    tintBg: Color,
    tintFg: Color,
    label: String,
    valueKw: Double,
    modifier: Modifier = Modifier,
    badge: String? = null,
    badgeBg: Color = Color.Transparent,
    badgeFg: Color = Color.Transparent,
    // Badge trang thai nam CUNG HANG voi icon (2026-09-30, user; vd trang thai
    // luoi dien) — pill tonal M3E.
    iconBadge: String? = null,
    iconBadgeBg: Color = Color.Transparent,
    iconBadgeFg: Color = Color.Transparent,
    // Nang luong (kWh) hien duoi cong suat — port iOS commit 46c365f (muc 25).
    // Pin co 2 gia tri rieng: sac (energyKwh) / xa (energyKwh2).
    energyKwh: Double? = null,
    energyLabel: String? = null,
    energyKwh2: Double? = null,
    energyLabel2: String? = null,
    onClick: (() -> Unit)? = null,
    bottom: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(M3ETokens.Corner.SmallBox))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .pressMorph(pressedScale = 0.93f, onClick = onClick)
            // iOS: .padding(.vertical, 10) — gon hon de chua them dong kWh.
            // 2026-11-18: padding doc 10 -> 8dp (Spacing.Sm) de ha chieu
            // cao node theo lenh user (node Pin 172,5 -> 146,1dp).
            .padding(horizontal = M3ETokens.Spacing.Lg, vertical = M3ETokens.Spacing.Sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    // Disc node 36dp, glyph 18dp (ti le 0,5); box trong
                    // 24dp chua glyph pin ngang 24x14.
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tintBg),
            ) {
                Box(
                    modifier = Modifier.size(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            if (iconBadge != null) {
                Spacer(Modifier.width(M3ETokens.Spacing.Sm))
                Text(
                    iconBadge,
                    // .copy() trong de LH M3 mac dinh 16 -> token 13,4
                    // (audit muc 3, nhom c; iconBadge hien chua dung o dau).
                    style = MaterialTheme.typography.labelSmall.copy(
                        lineHeight = M3ETokens.Text.Caption.lineHeight,
                    ),
                    color = iconBadgeFg,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(iconBadgeBg)
                        .padding(horizontal = 9.dp, vertical = M3ETokens.Spacing.Xs),
                )
            }
        }
        // 2026-11-18: khe icon -> nhan 8 -> 6dp (ha chieu cao node).
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                // iOS EnergySolarTab+Flow.swift FlowNodeView: M3EType.labelSmall
                // 11pt semibold — Android dang 10.5sp Normal.
                style = MaterialTheme.typography.labelSmall.copy(
                    lineHeight = M3ETokens.Text.Caption.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            if (badge != null) {
                Spacer(Modifier.width(5.dp))
                Text(
                    badge,
                    // iOS: labelSmall 11pt — Android dang 9sp.
                    style = MaterialTheme.typography.labelSmall.copy(
                        lineHeight = M3ETokens.Text.Caption.lineHeight,
                    ),
                    color = badgeFg,
                    // demo .flbdir{white-space:nowrap}: badge khong duoc xuong dong
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 7.dp, vertical = 1.dp),
                )
            }
        }
        Row(
            modifier = Modifier.padding(top = 1.dp),
        ) {
            // Don vi linh hoat (2026-09-30, user): < 1000W hien W, >= 1000W hien kW.
            val unit = powerNumUnit(valueKw * 1000).second
            // Dot 2C: cong suat node cuon so (iOS NumberFlow throttle 1s),
            // don vi theo gia tri hien tai nhu iOS.
            NumberFlowText(
                value = valueKw * 1000,
                format = { powerNumUnit(it).first },
                style = MaterialTheme.typography.titleMedium.copy(
                    // 2026-11-18: gia tri 16 -> 14sp (token Text.Body)
                    // de ha chieu cao node; van Semibold + tnum.
                    fontSize = M3ETokens.Text.Body.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                " $unit",
                style = MaterialTheme.typography.bodySmall.copy(
                    lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.alignByBaseline(),
            )
        }
        // Nang luong (kWh) — pin co 2 dong sac/xa rieng (port iOS 46c365f).
        // Nguyen tac baseline: don vi "kWh" can baseline voi gia tri (alignByBaseline).
        // (Lich su: user xoa 2026-10-05 vi tran thong tin; 2026-10-22 user
        // chot KHOI PHUC theo iOS moi nhat — FlowNodeView van hien kWh.)
        if (energyKwh != null) {
            FlowNodeKwhRow(kwh = energyKwh, label = energyLabel, topPadding = 2.dp)
        }
        if (energyKwh2 != null && energyLabel2 != null) {
            FlowNodeKwhRow(kwh = energyKwh2, label = energyLabel2, topPadding = 1.dp)
        }
        Spacer(Modifier.weight(1f))
        bottom()
    }
}

/**
 * Mot dong kWh trong node flow (port iOS FlowNodeView energyKwh):
 * [nhan] gia-tri kWh — nhan co dinh 24dp de 2 dong sac/xa thang hang.
 */
@Composable
private fun FlowNodeKwhRow(
    kwh: Double,
    label: String?,
    topPadding: Dp,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.padding(top = topPadding),
    ) {
        if (label != null) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(
                    // iOS mac dinh 11pt x 1.219 = 13.4 (khong ep lineHeight).
                    lineHeight = M3ETokens.Text.Caption.lineHeight,
                ),
                color = cs.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .width(24.dp)
                    .alignByBaseline(),
            )
            Spacer(Modifier.width(M3ETokens.Spacing.Xs))
        }
        // Dot 2C: kWh node cuon so (iOS NumberFlow, ke ca 2 dong sac/xa pin).
        NumberFlowText(
            value = kwh,
            format = { String.format(Locale.US, "%.1f", it) },
            // 2026-11-18: gia tri kWh 14 -> 12sp (token Text.BodySmall)
            // de ha chieu cao node; moi dong kWh tiet kiem 2,5dp
            // (node Pin co 2 dong -> 5dp).
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = M3ETokens.Text.BodySmall.fontSize,
                fontWeight = FontWeight.Medium,
                lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                fontFeatureSettings = "tnum",
            ),
            color = cs.onSurfaceVariant,
            modifier = Modifier.alignByBaseline(),
        )
        Text(
            "kWh",
            style = MaterialTheme.typography.labelSmall.copy(
                lineHeight = M3ETokens.Text.Caption.lineHeight,
            ),
            color = cs.onSurfaceVariant.copy(alpha = 0.7f),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .padding(start = M3ETokens.Spacing.Xs)
                .alignByBaseline(),
        )
    }
}

/**
 * Segment bar giong HTML .segbar/.segleg: thanh ngang 4dp chia doan theo ty le,
 * ben duoi la legend cham mau + label (PV1/PV2, CB1/CB2/CB3).
 */
@Composable
private fun SegBar(
    items: List<Pair<String, Double>>,
    total: Double,
) {
    val cs = MaterialTheme.colorScheme
    val safeTotal = total.coerceAtLeast(0.01)
    // Mau segment theo ty le gia tri: cao = dam (primary), thap = nhat (primaryContainer)
    val maxKw = items.maxOfOrNull { it.second }?.coerceAtLeast(0.01) ?: 0.01
    fun segColor(kw: Double): Color {
        val t = (kw / maxKw).toFloat().coerceIn(0f, 1f)
        return androidx.compose.ui.graphics.lerp(cs.primaryContainer, cs.primary, 0.25f + 0.75f * t)
    }
    Column {
        // Thanh segment: cac doan mau dam/nhat theo gia tri, gap 2dp, min-width tuong duong 8px
        // State tung doan, ve ca thanh trong drawBehind: weight(frac) cu
        // recompose+relayout ca Row moi frame. Hinh hoc giu nguyen cong
        // thuc Row weight: khe 2dp tru truoc, phan con lai chia theo
        // max(frac, 0.001)/tong, bo tron nua chieu cao tung doan.
        val fracStates = mutableListOf<State<Float>>()
        for ((_, kw) in items) {
            fracStates.add(
                animateFloatAsState(
                    targetValue = (kw / safeTotal).toFloat().coerceIn(0f, 1f),
                    animationSpec = tween(800, easing = M3EMotion.emphasized),
                    label = "segFrac",
                ),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(M3ETokens.Spacing.Xs)
                .clip(CircleShape)
                .background(cs.surfaceContainerHigh)
                .drawBehind {
                    if (items.isEmpty()) return@drawBehind
                    val gap = 2.dp.toPx()
                    val avail = (size.width - gap * (items.size - 1))
                        .coerceAtLeast(0f)
                    // 2 vong tinh truc tiep, khong cap phat list
                    // weights moi frame animate 800ms.
                    var sumW = 0f
                    for (s in fracStates) sumW += s.value.coerceAtLeast(0.001f)
                    sumW = sumW.coerceAtLeast(0.001f)
                    var x = 0f
                    items.forEachIndexed { i, (_, kw) ->
                        val w = avail *
                            fracStates[i].value.coerceAtLeast(0.001f) / sumW
                        drawRoundRect(
                            color = segColor(kw),
                            topLeft = Offset(x, 0f),
                            size = Size(w, size.height),
                            cornerRadius = CornerRadius(size.height / 2f),
                        )
                        x += w + gap
                    }
                },
        )
        // Legend: chi ten, khong cham mau.
        // (A15, iOS v104) Moi nhan 1 o rong bang nhau + khe 8dp de khong
        // nhan nao bi nen duoi chieu rong noi tai (CB2 tung bi cat "C...").
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 2026-11-18: khe thanh -> legend 5 -> 4dp (ha chieu cao node).
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { (name, _) ->
                Text(
                    name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = M3ETokens.Text.Caption.lineHeight,
                    ),
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Glyph inverter ve tay: hop bien tan (rounded rect) + song sine AC ben trong.
 * Dung o hub giua thay cho bolt — dong nang luong chay tu cac node ve inverter.
 */
@Composable
private fun InverterGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    // Cache song sine theo size: ban cu dung lai Path 48 doan moi
    // lan Canvas ve lai (moi tick flow recompose hub).
    val waveCache = remember {
        object { var w = -1f; var h = -1f; val path = Path() }
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = (w * 0.09f).coerceAtLeast(2.dp.toPx())
        // Hop bien tan
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.08f, h * 0.12f),
            size = androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.76f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f),
            style = Stroke(width = strokeW),
        )
        // Song sine AC ben trong hop
        if (waveCache.w != w || waveCache.h != h) {
            waveCache.w = w; waveCache.h = h
            val x0 = w * 0.20f
            val x1 = w * 0.80f
            val cy = h * 0.50f
            val amp = h * 0.16f
            waveCache.path.reset()
            waveCache.path.moveTo(x0, cy)
            // 1.5 chu ky sine
            val steps = 48
            for (i in 1..steps) {
                val t = i.toFloat() / steps
                val x = x0 + (x1 - x0) * t
                val y = cy - amp * kotlin.math.sin(t * 3f * kotlin.math.PI.toFloat()).toFloat()
                waveCache.path.lineTo(x, y)
            }
        }
        drawPath(
            waveCache.path,
            color = tint,
            style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round),
        )
    }
}
