package com.smarthome.hume.feature.energy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.model.BatteryControl
import com.smarthome.hume.core.model.BatteryControlKind
import com.smarthome.hume.core.ui.components.HorizontalBatteryIcon
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.M3ESwitch
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.components.toSmartPowerParts
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EnergySolarTab(
    vm: EnergyViewModel,
    risePlayed: MutableSet<String>,
    modifier: Modifier = Modifier,
    /** Deep-link "Xem pin": dinh vi the nang luong de cuon toi. */
    energyBivr: BringIntoViewRequester? = null,
    /** Bam node pin tren flow card -> mo popup pin tai cho (muc 14). */
    onBatteryClick: () -> Unit = {},
) {
    // v111 iOS energy.solar: the keo sap xep doc, khoa 1/dong.
    // Menu an giu yen 2s DU 5 muc cho MOI the qua customizeInfo
    // (truoc day ca 4 the khong co menu).
    // Khong collect state o tab: moi the tu collect slice cua minh
    // o la (BatteryControlsCard/FlowCardLeaf/SunsynkCard).
    @Composable
    fun solarCard(card: String) {
        when (card) {
            "charge" -> BatteryControlsCard(
                vm = vm, isCharge = true, risePlayed = risePlayed,
            )
            "discharge" -> BatteryControlsCard(
                vm = vm, isCharge = false, risePlayed = risePlayed,
            )
            "flow" -> FlowCardLeaf(
                vm = vm, risePlayed = risePlayed,
                energyBivr = energyBivr,
                onBatteryClick = onBatteryClick,
            )
            else -> {
            // Tai tieu thu xuong cuoi cung
            SunsynkCard(vm, risePlayed)
            }
        }
    }
    com.smarthome.hume.core.ui.components.DragCardGrid(
        items = remember { listOf("charge", "discharge", "flow", "sunsynk") },
        surfaceKey = "energy_solar",
        keyOf = { it },
        modifier = modifier.fillMaxWidth(),
        defaultColumns = 1,
        maxDensityCap = 1,
        spacing = M3ETokens.Spacing.CardGap,
        // Sac/Xa/Dong dien/Tai tieu thu: mau vo section (iOS v121).
        templateKindOf = { "section" },
        // customizeInfo chi doc khi mo menu/form: lay gia tri hien tai
        // tu slice (.value), khong collect o tab.
        customizeInfo = { card -> solarCustomizeInfo(card, vm) },
        customizePreview = { card, templateId ->
            com.smarthome.hume.core.ui.components
                .SectionTemplateShell(templateId = templateId) {
                    solarCard(card)
                }
        },
    ) { card -> solarCard(card) }
}

/**
 * Expander Sac/Xa pin: collect dung slice cua minh o la — SOC nguyen
 * (icon), danh sach dieu khien, trang thai mo/dong. Tick cong suat
 * pin/luoi khong cham toi the nay.
 */
@Composable
private fun BatteryControlsCard(
    vm: EnergyViewModel,
    isCharge: Boolean,
    risePlayed: MutableSet<String>,
) {
    val soc by vm.batterySocInt.collectAsState()
    val controls by (if (isCharge) vm.chargeControls else vm.dischargeControls)
        .collectAsState()
    val open by (if (isCharge) vm.chargeOpen else vm.dischargeOpen)
        .collectAsState()
    Expander(
        icon = {
            HorizontalBatteryIcon(
                soc = soc,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                // Glyph pin ngang trong disc 40: 24x14 (hinh ngang).
                modifier = Modifier.size(width = 24.dp, height = 14.dp),
            )
        },
        title = if (isCharge) "Sạc pin" else "Xả pin",
        controlCount = controls.size,
        open = open,
        onToggle = if (isCharge) vm::toggleCharge else vm::toggleDischarge,
        riseKey = if (isCharge) "sol-chg" else "sol-dis",
        riseDelay = if (isCharge) 460 else 480,
        risePlayed = risePlayed,
    ) {
        controls.forEach { c ->
            HorizontalDivider(
                thickness = M3ETokens.Divider.Thickness,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
            ControlRow(c, vm)
        }
    }
}

/** The nang luong (so do dong dien): collect slice flow o la. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FlowCardLeaf(
    vm: EnergyViewModel,
    risePlayed: MutableSet<String>,
    energyBivr: BringIntoViewRequester?,
    onBatteryClick: () -> Unit,
) {
    val flow by vm.flow.collectAsState()
    // The nang luong (so do dong dien toan he thong): dich deep-link "Xem pin".
    EnergyFlowCard(
        flow = flow, risePlayed = risePlayed,
        onBatteryClick = onBatteryClick,
        modifier = Modifier.then(
            if (energyBivr != null) Modifier.bringIntoViewRequester(energyBivr) else Modifier,
        ),
    )
}

/** Thong tin sua tung the mat troi (iOS EnergySolarTab customizeInfo). */
private fun solarCustomizeInfo(
    card: String,
    vm: EnergyViewModel,
): com.smarthome.hume.core.ui.components.CardCustomizeInfo {
    fun field(
        key: String, label: String, entityId: String,
    ) = com.smarthome.hume.core.ui.components.CardEditField(
        key = key, label = label, entityId = entityId, valueText = "",
    )
    return when (card) {
        "charge", "discharge" -> {
            // Gia tri hien tai cua slice (ham nay chi chay khi mo
            // menu/form sua, khong phai duong tick realtime).
            val controls = if (card == "charge") {
                vm.chargeControls.value
            } else {
                vm.dischargeControls.value
            }
            com.smarthome.hume.core.ui.components.CardCustomizeInfo(
                name = if (card == "charge") "Sạc pin" else "Xả pin",
                iconKey = "plug", kind = "section",
                fields = controls.mapIndexed { index, control ->
                    field(
                        if (index == 0) "main" else control.entityId,
                        "Entity ${control.name}",
                        control.entityId,
                    )
                },
            )
        }
        "flow" -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Năng lượng", iconKey = "sun", kind = "section",
            fields = listOf(
                field(
                    "main", "Entity công suất mặt trời",
                    "sensor.solis_s6_eh1p_total_pv_power_2",
                ),
                field("pv1", "Entity PV1", "sensor.solis_s6_eh1p_pv_power_1_3"),
                field("pv2", "Entity PV2", "sensor.solis_s6_eh1p_pv_power_2_3"),
                field(
                    "pvToday", "Entity mặt trời hôm nay",
                    "sensor.solis_s6_eh1p_pv_today_energy_generation_2",
                ),
                field(
                    "meter", "Entity công suất lưới",
                    "sensor.solis_s6_eh1p_meter_active_power",
                ),
                field(
                    "household", "Entity công suất tiêu thụ",
                    "sensor.solis_s6_eh1p_household_load_power_2",
                ),
                field(
                    "backup", "Entity công suất dự phòng",
                    "sensor.solis_s6_eh1p_backup_load_power_2",
                ),
                field("t1", "Entity tầng 1", "sensor.aptomat_t1_power"),
                field("t2", "Entity tầng 2", "sensor.aptomat_t2_power"),
                field("t3", "Entity tầng 3", "sensor.aptomat_t3_power"),
                // v122: node Pin (SOC/cong suat/trang thai) lay tu ESP
                // qua BatteryStateStore — khong con entity pin de rebind.
                field(
                    "gridStatus", "Entity trạng thái lưới",
                    "sensor.solis_s6_eh1p_status_string_3",
                ),
            ),
        )
        else -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Tải tiêu thụ", iconKey = "plug", kind = "section",
            fields = listOf(
                field("main", "Entity công suất nhà", "sensor.cong_suat_nha"),
                field("t1", "Entity tầng 1", "sensor.aptomat_t1_power"),
                field("t2", "Entity tầng 2", "sensor.aptomat_t2_power"),
                field("t3", "Entity tầng 3", "sensor.aptomat_t3_power"),
                // v122: muc Pin (SOC/cong suat/dong/ap/gioi han) tu ESP
                // qua BatteryStateStore — khong con entity pin de rebind.
            ),
        )
    }
}

// ---------- sunsynk summary ----------

// LineHeight chuan iOS (SwiftUI mac dinh = line height tu nhien cua
// Montserrat: hhea (968+251)/1000 = 1.219 x co chu; M3ETheme.swift
// khong set lineHeight). Android theme M3 dat lineHeight lon hon
// (vd titleMedium 24 thay vi 19.5) nen the cao hon iOS — set rieng
// tung Text trong file nay ve 1.219 x size: 22->26.8, 20->24.4,
// 16->19.5, 14->17.1, 12->14.6, 11->13.4 (sp).

@Composable
private fun SunsynkCard(vm: EnergyViewModel, risePlayed: MutableSet<String>) {
    val battery by vm.battery.collectAsState()
    val tiers by vm.tiers.collectAsState()
    val loadTotalKw by vm.loadTotalKw.collectAsState()
    val extra = LocalHumeExtraColors.current
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = M3ETokens.Spacing.Xl,
        modifier = Modifier.riseOnce("sol-syn", 420, risePlayed),
    ) {
        // demo .yt{align-items:baseline}
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                "Tải tiêu thụ",
                // Title 17pt theo lenh user 18/11 (token CardTitle).
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = M3ETokens.Text.CardTitle.fontSize,
                    lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                ),
                modifier = Modifier.alignByBaseline(),
            )
            Row(
                modifier = Modifier.alignByBaseline(),
            ) {
                // Dot 2C: tong tai cuon so (iOS NumberFlow).
                NumberFlowText(
                    value = loadTotalKw,
                    format = { String.format("%.1f", it) },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        lineHeight = M3ETokens.naturalLineHeight(22.sp),
                    ),
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    " kW",
                    style = MaterialTheme.typography.labelMedium.copy(
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
        // Khe title->tiers 12->10dp = 0,60 x title 17 (Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        tiers.forEach { t ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    t.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = M3ETokens.Spacing.Sm),
                )
                // Dot 2C: so tang cuon so (iOS NumberFlow + " kW" baseline).
                Row {
                    NumberFlowText(
                        value = t.kw,
                        format = { String.format("%.1f", it) },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                            lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Text(
                        " kW",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                            lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            // demo: width = v/tong (khong phai v/max)
            val sumTier = tiers.sumOf { it.kw }.coerceAtLeast(0.01)
            // iOS tier bar animate emphasized 0,8s; ban cu nhay thang
            // theo gia tri. State doc trong drawBehind (khong recompose
            // ca the moi frame), nhu thanh SOC ben duoi.
            val tierFrac = animateFloatAsState(
                targetValue = (t.kw / sumTier).toFloat().coerceIn(0f, 1f),
                animationSpec = tween(800, easing = M3EMotion.emphasized),
                label = "tierBar",
            )
            val tierColor = MaterialTheme.colorScheme.tertiary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(M3ETokens.Spacing.Sm)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val f = tierFrac.value.coerceIn(0f, 1f)
                            drawRoundRect(
                                color = tierColor,
                                topLeft = Offset.Zero,
                                size = Size(size.width * f, size.height),
                                cornerRadius = CornerRadius(size.height / 2f),
                            )
                        },
                )
            }
            Spacer(Modifier.height(6.dp)) // cắt dưới iOS theo lệnh user 22:03 (10→6dp)
        }
        // Khe cum 14->12dp = 0,70 x title 17 (Ratio.SectionGap, 11,9 -> 12).
        Spacer(Modifier.height(M3ETokens.Spacing.Md))
        HorizontalDivider(
            thickness = M3ETokens.Divider.Thickness,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
        Spacer(Modifier.height(M3ETokens.Spacing.Md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Pin S6",
                // Title 17pt theo lenh user 18/11 (token CardTitle).
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = M3ETokens.Text.CardTitle.fontSize,
                    lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                ),
            )
            // Dot 2C: SOC cuon so (iOS NumberFlow throttle 0).
            NumberFlowText(
                value = battery.soc,
                format = { "SOC ${it.roundToInt()}%" },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                ),
                color = extra.success,
                throttleMs = 0L,
            )
        }
        Spacer(Modifier.height(M3ETokens.Spacing.Sm))
        // demo .socbar2 i{transition:width .8s}
        // State (khong delegate): doc trong drawBehind cua thanh SOC.
        val socFrac = animateFloatAsState(
            targetValue = (battery.soc / 100).toFloat().coerceIn(0f, 1f),
            animationSpec = tween(800),
            label = "socBar",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(M3ETokens.Spacing.Sm)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val f = socFrac.value.coerceIn(0f, 1f)
                        drawRoundRect(
                            color = extra.success,
                            topLeft = Offset.Zero,
                            size = Size(size.width * f, size.height),
                            cornerRadius = CornerRadius(size.height / 2f),
                        )
                    },
            )
        }
        // Khe SOC bar->MiniBox 14->12dp = 0,70 x title 17 (Ratio.SectionGap).
        Spacer(Modifier.height(M3ETokens.Spacing.Md))
        Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.RowGap)) {
            MiniBox(
                "Công suất",
                listOf(
                    Triple(
                        kotlin.math.abs(battery.powerW),
                        { v: Double -> v.toSmartPowerParts().first },
                        kotlin.math.abs(battery.powerW).toSmartPowerParts().second,
                    ),
                ),
                Modifier.weight(1f),
            )
            MiniBox(
                "Dòng · Áp",
                listOf(
                    Triple(battery.currentA, { v: Double -> "${v.roundToInt()}" }, "A"),
                    Triple(battery.voltageV, { v: Double -> "${v.roundToInt()}" }, "V"),
                ),
                Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(6.dp)) // cắt dưới iOS theo lệnh user 22:03 (10→6dp)
        Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.RowGap)) {
            MiniBox(
                "Sạc giới hạn",
                listOf(Triple(battery.chargeLimitA, { v: Double -> "${v.roundToInt()}" }, "A")),
                Modifier.weight(1f),
            )
            MiniBox(
                "Xả giới hạn",
                listOf(Triple(battery.dischargeLimitA, { v: Double -> "${v.roundToInt()}" }, "A")),
                Modifier.weight(1f),
            )
        }
    }
}

/**
 * MiniBox: gia tri + don vi kieu demo .mini .v small (11sp/600
 * onSurfaceVariant). Dot 2C: moi gia tri cuon so NumberFlow
 * (iOS MiniBox parts), don vi can baseline, dau " · " giua cac cap.
 */
@Composable
private fun MiniBox(
    label: String,
    parts: List<Triple<Double, (Double) -> String, String>>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(M3ETokens.Corner.SmallBox))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Padding doc 10dp (cat duoi iOS theo lenh user 22:03, 12->10dp);
            // ngang 14dp = 0,85 x value 16 (Ratio.PBoxPadding, 13,6 -> 14).
            .padding(horizontal = 14.dp, vertical = M3ETokens.Spacing.CardGap),
    ) {
        Text(
            label,
            // iOS MiniBox label 12pt (StatLabel), khong phai Caption 11.
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = M3ETokens.Text.StatLabel.fontSize,
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(modifier = Modifier.padding(top = 3.dp)) {
            parts.forEachIndexed { i, (value, format, unit) ->
                if (i > 0) {
                    Text(
                        " · ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                            lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                        ),
                        modifier = Modifier.alignByBaseline(),
                    )
                }
                // v118 muc 8: MiniBox chi hien so pin — throttle 0.
                NumberFlowText(
                    value = value,
                    format = format,
                    throttleMs = 0L,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                    ),
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    " $unit",
                    // iOS MiniBox unit 12pt (StatLabel 12/14,6); ban cu
                    // Caption 11 + lineHeight SectionTitle 19,5 (copy nham).
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = M3ETokens.Text.StatLabel.fontSize,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
    }
}

// ---------- expander ----------

@Composable
private fun Expander(
    icon: @Composable () -> Unit,
    title: String,
    controlCount: Int,
    open: Boolean,
    onToggle: () -> Unit,
    riseKey: String,
    riseDelay: Int,
    risePlayed: MutableSet<String>,
    content: @Composable () -> Unit,
) {
    // Chevron: transition transform .4s spring (demo .exph .chev)
    // State (khong delegate): doc trong graphicsLayer — delegate cu lam
    // ca Expander (ke ca content mo) recompose moi frame xoay chevron.
    val chev = animateFloatAsState(
        targetValue = if (open) 180f else 0f,
        // Smooth vat ly: mo/thu dao chieu giua chung giu van toc xoay,
        // tween 400 restart du thoi gian lam chevron tre pha voi
        // expandVertically (spring smooth) ben duoi.
        animationSpec = M3EMotion.smooth(),
        label = "expChev",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .riseOnce(riseKey, riseDelay, risePlayed)
            .clip(RoundedCornerShape(M3ETokens.Corner.CardLarge))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        // (2026-11-18) Giam 6dp Expander (user 18/11): header 80->74dp,
        // thu deu theo ti le ~7,5%: box icon 44->40dp, icon pin 28x16->
        // 26x15dp, title 17->16sp, subtitle 12->11sp, padding doc 18->
        // 17dp. Cot chu moi 19,5+2+13,4=34,9dp < box 40dp nen header =
        // 40+17x2=74dp; vung mo rong giu nguyen nen mo cung -6dp.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                // Press scale nhe nhu moi the cham duoc (ban cu ripple
                // mac dinh, khong scale); 0,98 vi header rong full the.
                .pressMorph(pressedScale = 0.98f, onClick = onToggle)
                .padding(horizontal = M3ETokens.Spacing.Xl, vertical = 17.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Box(
                    modifier = Modifier.size(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Spacer(Modifier.width(M3ETokens.Spacing.Md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    // Title 16sp (SectionTitle) thay vi CardTitle 17sp —
                    // thu theo ti le vong giam 6dp 18/11; subtitle 11sp.
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = M3ETokens.Text.SectionTitle.fontSize,
                        lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                // Dot 2C: "N dieu khien" cuon so (iOS .numberFlow).
                NumberFlowText(
                    value = controlCount.toDouble(),
                    format = { "${it.roundToInt()} điều khiển" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = M3ETokens.Text.Caption.fontSize,
                        lineHeight = M3ETokens.Text.Caption.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                    throttleMs = 0L,
                )
            }
            // 2026-11-18 (user 11:22): boc mui ten VUONG BO TRON GOC
            // 8dp (RoundedCornerShape Corner.Tiny) — bo 16dp (Corner.Cell)
            // truoc do tren box 36dp gan nhu tron (tron han la 18dp)
            // nen user nhin anh khong phan biet duoc voi tron; ha xuong
            // 8dp de nhin ro la vuong bo tron goc. Box 36dp,
            // secondaryContainer, glyph 18dp, animation xoay 180 do giu
            // nguyen; ca 2 Expander Sac/Xa dung chung cho nay.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(M3ETokens.Corner.Tiny))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            ) {
                MsIcon(
                    M3EIcons.ChevronDown, null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .size(18.dp) // box 36 -> glyph 18
                        .graphicsLayer { rotationZ = chev.value },
                )
            }
        }
        AnimatedVisibility(
            visible = open,
            // iOS v105: no the Solis -> smooth.
            enter = expandVertically(animationSpec = M3EMotion.smooth()),
            exit = shrinkVertically(animationSpec = M3EMotion.smooth()),
        ) {
            Column(
                // (Nhom 6, 17/11) Khop iOS SolisExpander
                // (EnergySolarTab.swift): vung mo rong chi padding
                // ngang 20, KHONG top 2 / bottom 16 — Android thua
                // iOS 18dp moi expander khi mo.
                modifier = Modifier.padding(horizontal = M3ETokens.Spacing.Xl),
            ) {
                content()
            }
        }
    }
}

// ---------- control rows ----------

@Composable
private fun ControlRow(c: BatteryControl, vm: EnergyViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Md),
    ) {
        Text(
            c.name,
            style = MaterialTheme.typography.labelLarge.copy(
                lineHeight = M3ETokens.Text.ButtonText.lineHeight,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        when (c.kind) {
            BatteryControlKind.Switch -> M3ESwitch(
                checked = c.isOn,
                onCheckedChange = { vm.toggle(c.entityId) },
            )
            BatteryControlKind.Number -> Stepper(
                value = c.state.toDoubleOrNull() ?: 0.0,
                unit = c.unit.ifEmpty { "%" },
                onChange = { vm.setNumber(c.entityId, it) },
            )
            BatteryControlKind.Time -> {
                Text(
                    c.state.take(5),
                    style = MaterialTheme.typography.bodySmall.copy(
                        lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Stepper(value: Double, unit: String, onChange: (Double) -> Unit) {
    // (2026-10-22, B2 — port iOS StepperView) Optimistic local + debounce
    // 400ms: bam la hien so moi ngay, gom nhieu lan bam thanh 1 service call;
    // chi nha local khi HA sync ve lech < 0.5. Truoc day moi tap = 1 call
    // ngay va hien thang state HA -> so nhay nguoc vi inverter tra cham.
    var local by remember { mutableStateOf<Double?>(null) }
    val shown = local ?: value
    LaunchedEffect(value) {
        val l = local
        if (l != null && kotlin.math.abs(value - l) < 0.5) local = null
    }
    LaunchedEffect(local) {
        val l = local ?: return@LaunchedEffect
        delay(400)
        onChange(l)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.RowGap),
    ) {
        StepperBtn("−") { local = (shown - 1).coerceAtLeast(0.0) }
        // Dot 2C: stepper cuon so throttle 0 (iOS StepperView) de bam
        // la so chay ngay; Box giu can giua + min 56dp nhu Text cu.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.widthIn(min = 56.dp),
        ) {
            NumberFlowText(
                value = shown,
                format = { "${it.roundToInt()}$unit" },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                throttleMs = 0L,
            )
        }
        StepperBtn("+") { local = shown + 1 }
    }
}

@Composable
private fun StepperBtn(text: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(M3ETokens.Icon.StepperButton)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .pressMorph(pressedScale = 0.85f, onClick = onClick),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium.copy(
                lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
