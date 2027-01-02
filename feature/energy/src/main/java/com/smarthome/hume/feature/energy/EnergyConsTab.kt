package com.smarthome.hume.feature.energy

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.model.EnergyDevice
import com.smarthome.hume.core.model.EnergyPowerKind
import com.smarthome.hume.core.model.EnergyWeekPoint
import com.smarthome.hume.core.ui.components.EsubGroup
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.MarqueeText
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.components.OvershootNumber
import com.smarthome.hume.core.ui.components.toSmartVndParts
import com.smarthome.hume.core.ui.components.HorizontalBatteryIcon
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.LocalTabActive
import com.smarthome.hume.core.ui.components.tnum
import com.smarthome.hume.core.ui.components.toSmartPowerParts
import com.smarthome.hume.core.ui.components.toVnd
import com.smarthome.hume.core.ui.components.TemplateChartView
import com.smarthome.hume.core.ui.components.cardOverrideOf
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.theme.M3ETokens
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlinx.coroutines.delay

/** Chu so nghin nho, giu so nguyen giong demo (18.450 VND). */
private fun kwh1(v: Double): String = String.format(Locale.US, "%.1f", v)

/**
 * LineHeight khop iOS (2026-11-17): iOS KHONG set lineHeight/lineSpacing
 * trong cac tab Energy (M3ETheme.swift chi dinh co chu) nen SwiftUI dung
 * line height tu nhien cua Montserrat: hhea ascent 968 / descent -251 /
 * lineGap 0, UPM 1000 -> 1.219 x co chu (do tu Hume/Fonts/Montserrat-*.ttf).
 * Android Typography mac dinh cao hon (vd bodyMedium 14/20, titleMedium
 * 16/24) nen cac the cao hon iOS. Moi Text trong file nay set lineHeight
 * = co chu x 1.219: 32->39, 20->24.4, 16->19.5, 14->17.1, 12->14.6, 11->13.4.
 */

@Composable
fun EnergyConsTab(
    vm: EnergyViewModel,
    risePlayed: MutableSet<String>,
    modifier: Modifier = Modifier,
) {
    // Khong collect state o tab: moi the tu collect slice cua minh
    // (vm.week/cost/powerRows/...) nen tick chi recompose the bi anh
    // huong, khong keo ca luoi the.
    val context = LocalContext.current
    // v111 iOS energy.electric: the keo sap xep doc, khoa 1/dong.
    // Menu an giu yen 2s DU 5 muc cho MOI the qua customizeInfo
    // (truoc day chi the bieu do tuan co menu Doi mau/Sua trang,
    // 5 the con lai khong ra menu).
    com.smarthome.hume.core.ui.components.DragCardGrid(
        items = remember { listOf("week", "cost", "power", "donut", "devices", "lowBattery") },
        surfaceKey = "energy_electric",
        keyOf = { it },
        modifier = modifier.fillMaxWidth(),
        defaultColumns = 1,
        maxDensityCap = 1,
        spacing = M3ETokens.Spacing.CardGap,
        templateKindOf = { key -> if (key == "week") null else "section" },
        customizeInfo = { card -> consCustomizeInfo(card) },
        customizePreview = { card, templateId ->
            when (card) {
                "week" -> WeekCard(vm, risePlayed, templateId)
                else -> com.smarthome.hume.core.ui.components
                    .SectionTemplateShell(templateId = templateId) {
                        when (card) {
                            "cost" -> CostCard(vm, risePlayed)
                            "power" -> PowerCard(vm, risePlayed)
                            "donut" -> DonutCard(vm, risePlayed)
                            "devices" -> DevicesCard(
                                vm = vm,
                                risePlayed = risePlayed,
                            )
                            else -> LowBatteryCard(vm, risePlayed)
                        }
                    }
            }
        },
    ) { card ->
        when (card) {
            "week" -> WeekCard(
                vm, risePlayed,
                cardOverrideOf(context, "energy_electric", "week")
                    ?.templateId,
            )
            "cost" -> CostCard(vm, risePlayed)
            "power" -> PowerCard(vm, risePlayed)
            "donut" -> DonutCard(vm, risePlayed)
            "devices" -> DevicesCard(vm = vm, risePlayed = risePlayed)
            else -> LowBatteryCard(vm, risePlayed)
        }
    }
}

/** Thong tin sua tung the dien (iOS EnergyConsumeTab customizeInfo). */
private fun consCustomizeInfo(
    card: String,
): com.smarthome.hume.core.ui.components.CardCustomizeInfo {
    fun field(
        key: String, label: String, entityId: String,
    ) = com.smarthome.hume.core.ui.components.CardEditField(
        key = key, label = label, entityId = entityId, valueText = "",
    )
    return when (card) {
        "week" -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Sử dụng", iconKey = "plug", kind = "chart",
            fields = listOf(
                field("main", "Entity điện tiêu thụ ngày", "sensor.energy_home_daily"),
            ),
        )
        "cost" -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Chi phí điện", iconKey = "plug", kind = "section",
            fields = listOf(
                field("main", "Entity chi phí điện lưới", "sensor.grid_cost"),
                field("gridImport", "Entity điện lưới đã nhập", "sensor.grid_import_billing"),
                field("homeCost", "Entity chi phí tiêu thụ", "sensor.home_cost"),
                field("evnPrice", "Entity giá EVN", "sensor.evn_current_unit_price"),
                field(
                    "pvToday", "Entity điện mặt trời hôm nay",
                    "sensor.solis_s6_eh1p_pv_today_energy_generation_2",
                ),
            ),
        )
        "power" -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Công suất hoạt động", iconKey = "plug", kind = "section",
            fields = listOf(
                // v122: hang Pin lay cong suat ESP qua BatteryStateStore
                // — khong con entity pin de rebind.
                field(
                    "pvNow", "Entity công suất mặt trời",
                    "sensor.solis_s6_eh1p_total_pv_power_2",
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
                field(
                    "gridStatus", "Entity trạng thái lưới",
                    "sensor.solis_s6_eh1p_status_string_3",
                ),
            ),
        )
        "donut", "devices" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = if (card == "donut") "Cơ cấu tiêu thụ" else "Thiết bị",
                iconKey = "plug", kind = "section",
                fields = listOf(
                    field(
                        "main", "Entity chi phí điện lưới (tính giá)",
                        "sensor.grid_cost",
                    ),
                    field(
                        "gridImport",
                        "Entity điện lưới đã nhập (tính giá)",
                        "sensor.grid_import_billing",
                    ),
                ),
            )
        else -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Pin thiết bị yếu", iconKey = "plug", kind = "section",
        )
    }
}

// ---------- 1. Nang luong su dung (layout giong SolarWeekCard) ----------

@Composable
private fun WeekCard(
    vm: EnergyViewModel,
    risePlayed: MutableSet<String>,
    templateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val week by vm.week.collectAsState()
    // Headline + cot cuoi lay LIVE tu sensor.energy_home_daily (port iOS
    // EnergyConsumeTab.swift:84-86), khong lay tu week (fetch 5 phut)
    // hay todayKwh (da switch theo trang thai luoi).
    val todayVal by vm.homeDailyLiveKwh.collectAsState()

    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = M3ETokens.Spacing.Xl,
        modifier = Modifier.riseOnce("cons-week", 420, risePlayed),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Sử dụng",
                // Title 17pt theo lenh user 18/11 (token CardTitle).
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = M3ETokens.Text.CardTitle.fontSize,
                    lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                ),
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            // Tong kWh hom nay: overshoot khi data ve (port iOS 84dfe2c, usage-total)
            OvershootNumber(
                value = todayVal,
                format = { kwh1(it) },
                durationMs = 1000,
                chaosId = "usage-total",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = M3ETokens.Text.HeroNumber.fontSize,
                    lineHeight = M3ETokens.Text.HeroNumber.lineHeight,
                ),
                color = cs.onSurface,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                "kWh",
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = M3ETokens.Spacing.Xs)
                    .alignByBaseline(),
            )
        }
        // Khe title->chart 14->10dp = 0,60 x title 17 (Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        // remember theo slice: map moi lan recompose tao List moi
        // (unstable) lam TemplateChartView khong skip duoc.
        val vals = remember(week, todayVal) {
            week.map { if (it.isToday) todayVal.toFloat() else it.kwh.toFloat() }
        }
        val labels = remember(week) { week.map { it.label } }
        if (vals.isNotEmpty()) {
            TemplateChartView(
                templateId = templateId, values = vals, labels = labels,
            )
        } else {
            Text(
                "Đang tải dữ liệu…",
                style = MaterialTheme.typography.bodySmall.copy(
                    lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                ),
                color = cs.onSurfaceVariant,
            )
        }
    }
}


// ---------- 2. Chi phi dien ----------

@Composable
private fun CostCard(vm: EnergyViewModel, risePlayed: MutableSet<String>) {
    val cost by vm.cost.collectAsState()
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.CostCard.CardCorner),
        // (2026-11-18) Token hoa phan B: contentPadding 10->17dp
        // = 1,00 x title 17 (M3ETokens.Ratio.CardPadding). Padding 10dp cu
        // cho ti le 0,59 so voi title — mot trong cac khe bi bop dan toi
        // the "day sat" o vong cat 31d213e.
        contentPadding = M3ETokens.CostCard.ContentPadding,
        modifier = Modifier.riseOnce("cons-cost", 440, risePlayed),
    ) {
        Text(
            "Chi phí điện",
            // Title 17pt theo lenh user 18/11.
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = M3ETokens.Text.CardTitle.fontSize,
                lineHeight = M3ETokens.Text.CardTitle.lineHeight,
            ),
        )
        // Khe title->Stat2 6->10dp = 0,60 x title 17 (Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.CostCard.TitleGap))
        Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.CostCard.RowGap)) {
            Stat2(
                label = "Điện lưới",
                vnd = cost.gridVnd,
                modifier = Modifier.weight(1f),
            )
            Stat2(
                label = "Điện tiêu thụ",
                vnd = cost.homeVnd,
                modifier = Modifier.weight(1f),
            )
        }
        // Khe Stat2->PBox 6->8dp = 0,70 x PBox value 12 (Ratio.SectionGap).
        Spacer(Modifier.height(M3ETokens.CostCard.SectionGap))
        Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.CostCard.RowGap)) {
            PBox("Giá mua", (cost.buyPrice).toVnd(), Modifier.weight(1f))
            PBox("Giá EVN", (cost.evnPrice).toVnd(), Modifier.weight(1f))
            PBox("Tiết kiệm", cost.savedVnd.toVnd(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat2(label: String, vnd: Long, modifier: Modifier = Modifier) {
    val unit = vnd.toSmartVndParts().second
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(M3ETokens.CostCard.StatCorner))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Padding Stat2 8->11dp = 0,70 x value 16 (Ratio.StatPadding).
            // Gia tri thu 20->16sp de khe bop truoc do ve dung ti le.
            .padding(M3ETokens.CostCard.StatPadding),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Gia tri marquee khi tran khung, don vi giu co dinh (khong bi ep vo layout).
        // Nguyen tac: baseline don vi = baseline gia tri (alignByBaseline, khong dung Alignment.Bottom).
        // Overshoot khi data ve (port iOS 84dfe2c, cost-<label>); smartVnd giu ngan
        // nen hiem khi tran — giong iOS dung lineLimit(1).
        Row(
            // Khe label->gia tri 2->3dp = 0,20 x value 16 (Ratio.LabelToValue).
            modifier = Modifier.padding(top = M3ETokens.CostCard.StatLabelGap),
        ) {
            OvershootNumber(
                value = vnd.toDouble(),
                format = { it.toSmartVndParts().first },
                durationMs = 1000,
                chaosId = "cost-$label",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    // Gia tri thu 20->16sp, lineHeight ve tu nhien 19,5
                    // (LH cu 20sp = 1,0x tu dat, bo theo token).
                    fontSize = M3ETokens.CostCard.StatValueSize,
                    lineHeight = M3ETokens.CostCard.StatValueLineHeight,
                ).tnum(),
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = MaterialTheme.typography.headlineSmall.fontFamily,
                modifier = Modifier
                    .weight(1f)
                    .alignByBaseline(),
            )
            Spacer(Modifier.width(M3ETokens.CostCard.UnitGap))
            Text(
                unit,
                style = MaterialTheme.typography.labelMedium.copy(
                    lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alignByBaseline(),
            )
        }
    }
}

@Composable
private fun PBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(M3ETokens.CostCard.PBoxCorner))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Padding PBox 8->10dp = 0,85 x value 12 (Ratio.PBoxPadding).
            .padding(M3ETokens.CostCard.PBoxPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = M3ETokens.Text.PBoxLabel.lineHeight,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                // Gia tri thu 14->12sp, lineHeight ve tu nhien 14,6
                // (LH cu 15,5sp = 1,107x tu dat, bo theo token).
                fontSize = M3ETokens.CostCard.PBoxValueSize,
                lineHeight = M3ETokens.CostCard.PBoxValueLineHeight,
            ).tnum(),
            // Khe label->gia tri 2->4dp = 0,30 x value 12 (Ratio.PBoxLabelToValue).
            modifier = Modifier.padding(top = M3ETokens.CostCard.PBoxLabelGap),
        )
    }
}

// ---------- 3. Cong suat hoat dong ----------

@Composable
private fun PowerCard(vm: EnergyViewModel, risePlayed: MutableSet<String>) {
    val powerRows by vm.powerRows.collectAsState()
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = M3ETokens.Spacing.Xl,
        modifier = Modifier.riseOnce("cons-power", 460, risePlayed),
    ) {
        Text(
            "Công suất hoạt động",
            // Title 17pt theo lenh user 18/11 (token CardTitle).
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = M3ETokens.Text.CardTitle.fontSize,
                lineHeight = M3ETokens.Text.CardTitle.lineHeight,
            ),
        )
        // Khe title->noi dung 12->10dp = 0,60 x title 17 (Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        Column(verticalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Md)) {
            powerRows.forEachIndexed { i, row ->
                PowerRow(row = row, index = i)
            }
        }
    }
}

@Composable
private fun PowerRow(
    row: com.smarthome.hume.core.model.EnergyPowerRow,
    index: Int,
) {
    val label = when (row.kind) {
        EnergyPowerKind.Battery -> "Pin"
        EnergyPowerKind.Solar -> "Điện mặt trời"
        EnergyPowerKind.Grid -> "Lưới"
        EnergyPowerKind.Home -> "Tiêu thụ"
    }
    // Scale co dinh theo tung hang (user yeu cau)
    val maxScale = when (row.kind) {
        EnergyPowerKind.Battery -> 4000.0
        EnergyPowerKind.Solar -> 5500.0
        EnergyPowerKind.Grid -> 9000.0
        EnergyPowerKind.Home -> 9000.0
    }
    val color = when (row.kind) {
        EnergyPowerKind.Battery -> M3ETokens.StatusColors.Battery // cam
        EnergyPowerKind.Solar -> MaterialTheme.colorScheme.primary // xanh duong
        EnergyPowerKind.Grid -> M3ETokens.StatusColors.Grid // xam
        EnergyPowerKind.Home -> MaterialTheme.colorScheme.primary
    }
    // Gia tri that tu HA (khong jitter demo)
    val watts = row.watts
    // State (khong delegate): FlatPowerBar doc trong drawBehind.
    val frac = animateFloatAsState(
        targetValue = (abs(watts) / maxScale).coerceIn(0.0, 1.0).toFloat(),
        animationSpec = tween(800, easing = M3EMotion.emphasized),
        label = "pwFill",
    )
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(
                    lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                ),
            )
            // iOS PowerRowView: so labelLarge + "W" labelSmall, spacing 2, can baseline.
            Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Xxs)) {
                // Dot 2C: cong suat 4 hang cuon so (iOS .numberFlow),
                // throttle mac dinh 1s cho so live.
                NumberFlowText(
                    value = watts,
                    format = { "${if (it < 0) "−" else ""}${abs(it).roundToInt()}" },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = M3ETokens.Text.ButtonText.lineHeight,
                    ).tnum(),
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    "W",
                    // iOS labelSmall = 12pt (StatLabel 12/14,6), khong phai Caption 11.
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = M3ETokens.Text.StatLabel.fontSize,
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        // Flat bar co animation chay theo cong suat
        FlatPowerBar(frac = frac, color = color)
    }
}

/**
 * Thanh cong suat dang flat (phang), fill co animation theo gia tri.
 */
@Composable
private fun FlatPowerBar(
    frac: State<Float>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(M3ETokens.Spacing.Sm)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        // Ve fill trong draw (bo tron = nua chieu cao, nhu clip CircleShape
        // cu) thay vi fillMaxWidth(frac) recompose+relayout moi frame.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val f = frac.value.coerceIn(0f, 1f)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset.Zero,
                        size = Size(size.width * f, size.height),
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                },
        )
    }
}

// ---------- 4. Co cau tieu thu (donut) ----------

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DonutCard(vm: EnergyViewModel, risePlayed: MutableSet<String>) {
    val donut by vm.donut.collectAsState()
    val donutTotalKwh by vm.donutTotalKwh.collectAsState()
    // 4 mau slice RIENG BIET: primary (theme) + 3 mau co dinh (xanh duong, ho phach, tim)
    // de tranh trung nhau nhu vu primary==tertiary o theme xanh la
    val sliceColors = M3ETokens.ChartColors.Palette
    // Legend entrance: tu phai sang, stagger (demo .dli)
    var legendShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { legendShown = true }
    // Lat dang chon qua legend (null = xem tong) — port iOS
    // EnergyConsumeTab+Cards.swift:188,313-348: bam dong legend chon/
    // bo chon, bam hang title/tong reset. LUU Y: EnergyDonut.kt giu
    // `selected` noi bo, khong co param hoist nen cung donut chua
    // dong bo theo legend/title (va nguoc lai bam cung chua sang
    // legend) — can them selected/onSelectedChange o EnergyDonut.
    var selectedSlice by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(donut.size) {
        if ((selectedSlice ?: -1) >= donut.size) selectedSlice = null
    }
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.Donut),
        contentPadding = M3ETokens.Spacing.Xl,
        modifier = Modifier.riseOnce("cons-donut", 480, risePlayed),
    ) {
        if (donut.isEmpty()) {
            // Chua co du lieu: hien placeholder thay vi an han the
            // (port iOS EnergyConsumeTab+Cards.swift:190-196).
            Text(
                "Cơ cấu tiêu thụ",
                // Title 17pt theo lenh user 18/11 (luc rong, token CardTitle).
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = M3ETokens.Text.CardTitle.fontSize,
                    lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                ),
            )
            Text(
                "Chưa có dữ liệu tiêu thụ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
            )
            return@M3ECard
        }
        // iOS DonutCard: hang title rieng (padding duoi 12), roi hang
        // tong: so 32 + "kWh" 14 xep doc ben trai, icon disc 52 ben
        // phai, khe 14 toi donut. Ban Android cu gop title+tong cung
        // 1 cot doi dien icon nen the thap hon iOS ~29dp; khoi phuc
        // cau truc iOS, giu title 17 (lenh 18/11) + donut 120 (lenh cat).
        // Bam hang title hoac hang tong -> bo chon (iOS :266-273,303-307).
        val resetSel = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) { if (selectedSlice != null) selectedSlice = null }
        Row(
            modifier = Modifier.fillMaxWidth().then(resetSel)
                .padding(bottom = M3ETokens.Spacing.Md),
        ) {
            Text(
                "Cơ cấu tiêu thụ",
                // Title 17pt theo lenh user 18/11 (token CardTitle).
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = M3ETokens.Text.CardTitle.fontSize,
                    lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().then(resetSel),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                // Tong donut: NumberFlow cuon digit throttle 0 (iOS v106,
                // thay Overshoot dem luc mo trang).
                NumberFlowText(
                    value = donutTotalKwh,
                    format = { kwh1(it) },
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = M3ETokens.Text.HeroNumber.fontSize,
                        lineHeight = M3ETokens.Text.HeroNumber.lineHeight,
                    ).tnum(),
                    throttleMs = 0L,
                )
                Text(
                    "kWh",
                    // iOS titleSmall 14 semibold, mau onSurfaceVariant.
                    style = MaterialTheme.typography.titleSmall.copy(
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp) // disc chuan 48 (token IconBoxDonut 52 le ti le)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
            ) {
                MsIcon(
                    Ms.donut_large, null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            EnergyDonut(
                total = donutTotalKwh,
                slices = donut,
                sliceColors = sliceColors,
                selectedSlice = selectedSlice,
                onSelectedChange = { selectedSlice = it },
                // Cat duoi iOS theo lenh user 22:03: 140 -> 120dp (token Height.Donut).
                modifier = Modifier.size(M3ETokens.Height.Donut),
            )
            Spacer(Modifier.width(18.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.CardGap),
            ) {
                donut.forEachIndexed { i, s ->
                    // Dong duoc chon dam + cham to 14, dong con lai mo
                    // 0,45 (iOS :316-339); bam dong chon, bam lai bo
                    // chon (iOS :342-347).
                    val isSel = selectedSlice == i
                    val dimmed = selectedSlice != null && !isSel
                    // State: rowAlpha doc trong graphicsLayer, dotSize doc
                    // trong layout lambda (footprint dot van doi 12<->14dp
                    // nhu cu, nhung khong recompose hang legend/marquee).
                    val rowAlpha = animateFloatAsState(
                        targetValue = if (dimmed) 0.45f else 1f,
                        animationSpec = tween(300),
                        label = "donutLegendAlpha$i",
                    )
                    val dotSize = animateDpAsState(
                        targetValue = if (isSel) 14.dp else M3ETokens.Spacing.Md,
                        animationSpec = tween(300),
                        label = "donutLegendDot$i",
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .staggerEnter(
                                index = i,
                                visible = legendShown,
                                baseDelayMs = 0,
                                staggerMs = 200,
                                fromX = 12f,
                                fromY = 0f,
                            )
                            .graphicsLayer { alpha = rowAlpha.value }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { selectedSlice = if (selectedSlice == i) null else i },
                    ) {
                        Box(
                            Modifier
                                .layout { measurable, _ ->
                                    val s = dotSize.value.roundToPx()
                                    val placeable = measurable.measure(
                                        Constraints.fixed(s, s),
                                    )
                                    layout(s, s) { placeable.placeRelative(0, 0) }
                                }
                                .clip(CircleShape)
                                .background(sliceColors[i % sliceColors.size]),
                        )
                        // Ten dai ("A/C phòng ngủ chính", ~139dp o 12sp)
                        // tran cot label nen chay marquee kieu iOS
                        // (MarqueeText: nghi 1.5s o dau -> cuon het ->
                        // nghi 1.2s -> cuon ve) thay vi basicMarquee()
                        // cuon vong lien tuc khong nghi — anh that bat
                        // dung moi noi vong lap nen thay manh "nh" (duoi
                        // "chinh") + "A/C pho" (dau vong lap moi) chen
                        // nhau, trong nhu bi cat / cham mau chen len chu.
                        // iOS dung MarqueeText y het (DonutCard legend).
                        MarqueeText(
                            text = s.name,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSel) FontWeight.SemiBold
                                    else FontWeight.Normal,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            startPadding = M3ETokens.Spacing.CardGap,
                            // Dot 2C: fade 2 mep theo mau nen the
                            // (M3ECard mac dinh surfaceContainerHighest).
                            fadeColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                        // cot % rong co dinh, can phai -> cac hang dóng thẳng
                        // Dot 2C: % cuon so (iOS .numberFlow, throttle 0);
                        // Box giu can phai trong cot 44dp nhu Text cu.
                        Box(
                            modifier = Modifier.width(44.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            NumberFlowText(
                                value = s.fraction * 100,
                                format = { "${it.roundToInt()}%" },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSel) FontWeight.SemiBold
                                        else FontWeight.Normal,
                                    lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                                ).tnum(),
                                color = MaterialTheme.colorScheme.onSurface,
                                throttleMs = 0L,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- 5. Thiet bi tieu thu ----------

@Composable
private fun DevicesCard(
    vm: EnergyViewModel,
    risePlayed: MutableSet<String>,
    modifier: Modifier = Modifier,
) {
    // Slice gom che do + dung danh sach cua che do do: doi che do
    // hoac danh sach doi moi recompose the nay.
    val deviceSlice by vm.devices.collectAsState()
    val deviceMode = deviceSlice.mode
    // Tu quet lai thiet bi moi 15s khi card active (port iOS
    // DevicesCard.task). Gate theo tab: ban cu LaunchedEffect(Unit)
    // chay ca khi tab Nang luong an (keep-alive) — quet thiet bi 15s/lan
    // vinh vien du khong ai xem. Quay lai tab thi dem lai 15s.
    val tabActive = LocalTabActive.current
    LaunchedEffect(tabActive) {
        if (!tabActive) return@LaunchedEffect
        while (true) {
            delay(15_000)
            vm.refreshDevices()
        }
    }
    // Doi che do: rows fade/slide ra (180ms) roi vao lai voi stagger 45ms.
    // Du lieu hien thi STAGE rieng (shownSlice): ban cu devs lay thang
    // slice moi ngay khi bam segment nen hang fade-out da la du lieu
    // che do moi, doi xong moi stagger vao lai cung du lieu do.
    // shownSlice chi doi o diem mo (sau 180ms), cung luc rowsVisible
    // bat lai; cap nhat cung che do (refresh 15s/realtime) thi dong bo
    // ngay, khong staging.
    var rowsVisible by remember { mutableStateOf(true) }
    var firstMode by remember { mutableStateOf(true) }
    var shownSlice by remember { mutableStateOf(deviceSlice) }
    val latestSlice by rememberUpdatedState(deviceSlice)
    LaunchedEffect(deviceSlice) {
        if (deviceSlice.mode == shownSlice.mode) shownSlice = deviceSlice
    }
    LaunchedEffect(deviceMode) {
        if (firstMode) {
            firstMode = false
            shownSlice = latestSlice
            return@LaunchedEffect
        }
        rowsVisible = false
        delay(180)
        shownSlice = latestSlice
        rowsVisible = true
    }
    // Top 5 theo che do dang hien: gia tri that tu HA (bo jitter demo).
    val devs = remember(shownSlice) {
        shownSlice.devices.sortedByDescending { it.value }.take(5)
    }
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = 0.dp,
        modifier = modifier
            .riseOnce("cons-dev", 440, risePlayed),
    ) {
        Column(
            // iOS DevicesCard: M3ECard padding 20 deu 4 canh (truoc day
            // Android 16 ngang / 12 duoi, khong co lenh cat ghi lai).
            modifier = Modifier.padding(M3ETokens.Spacing.Xl),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Thiết bị",
                    // Title 17pt theo lenh user 18/11 (token CardTitle).
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = M3ETokens.Text.CardTitle.fontSize,
                        lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                    ),
                )
                // Segment duy nhat EsubGroup rong 224dp (iOS DevicesCard:
                // Picker segmented native controlSize .large, frame 224)
                // — bo Row pill tu dung rieng, cao ve chuan 48dp.
                EsubGroup(
                    items = remember { listOf("Công suất", "Năng lượng") },
                    selectedIndex = deviceMode.ordinal,
                    onSelect = { vm.setDeviceMode(DeviceMode.entries[it]) },
                    fontSize = M3ETokens.Text.StatLabel.fontSize,
                    modifier = Modifier.width(224.dp),
                )
            }
            // Khe title->hang 4dp + khe tren hang 6dp = 10dp tong
            // (= 0,60 x title 17, Ratio.TitleToContent).
            Spacer(Modifier.height(M3ETokens.Spacing.Xs))
            if (devs.isEmpty()) {
                Text(
                    "Chưa có dữ liệu thiết bị",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = M3ETokens.Spacing.Sm),
                )
            }
            devs.forEachIndexed { i, d ->
                DeviceRow(d = d, mode = shownSlice.mode,
                    visible = rowsVisible, index = i)
            }
        }
    }
}

@Composable
private fun DeviceRow(
    d: EnergyDevice,
    mode: DeviceMode,
    visible: Boolean,
    index: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Cat duoi iOS theo lenh user 22:03: khe tren moi hang 8 -> 6dp
            // (khong co token 6dp; giu so cu).
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(M3ETokens.Corner.SmallBox))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Cat duoi iOS theo lenh user 22:03: padding doc moi hang 12 -> 10dp.
            .padding(horizontal = 14.dp, vertical = M3ETokens.Spacing.CardGap)
            .staggerEnter(index = index, visible = visible, staggerMs = 45),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                d.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (mode == DeviceMode.Power) "Vừa xong" else "Hôm nay",
                style = MaterialTheme.typography.labelMedium.copy(
                    // iOS labelSmall 12pt (StatLabel), khong phai Caption 11.
                    fontSize = M3ETokens.Text.StatLabel.fontSize,
                    lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        val v = d.value
        Column(horizontalAlignment = Alignment.End) {
            val unit = if (mode == DeviceMode.Power) {
                v.toSmartPowerParts().second
            } else {
                "kWh"
            }
            // Dot 2C: gia tri thiet bi cuon so (iOS .numberFlow);
            // cong suat live throttle 1s, nang luong throttle 0.
            NumberFlowText(
                value = v,
                format = {
                    if (mode == DeviceMode.Power) it.toSmartPowerParts().first
                    else kwh1(it)
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                ).tnum(),
                color = MaterialTheme.colorScheme.primary,
                throttleMs = if (mode == DeviceMode.Power) 1000L else 0L,
            )
            Text(
                unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    // iOS labelSmall 12pt (StatLabel), khong phai Caption 11.
                    fontSize = M3ETokens.Text.StatLabel.fontSize,
                    lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        val cost = d.costVnd
        if (mode == DeviceMode.Energy && cost != null) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .padding(start = M3ETokens.Spacing.Md)
                    .widthIn(min = 64.dp),
            ) {
                // Dot 2C: chi phi cuon so (iOS NumberFlow throttle 0).
                NumberFlowText(
                    value = cost.toDouble(),
                    format = { it.roundToLong().toVnd() },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ).tnum(),
                    color = LocalHumeExtraColors.current.success,
                    throttleMs = 0L,
                )
                Text(
                    "VND",
                    style = MaterialTheme.typography.labelSmall.copy(
                        // iOS labelSmall 12pt (StatLabel), khong phai Caption 11.
                        fontSize = M3ETokens.Text.StatLabel.fontSize,
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

// ---------- 6. Pin thiet bi yeu ----------

@Composable
private fun LowBatteryCard(vm: EnergyViewModel, risePlayed: MutableSet<String>) {
    val lowBatteries by vm.lowBatteries.collectAsState()
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = 0.dp,
        modifier = Modifier.riseOnce("cons-blw", 500, risePlayed),
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = M3ETokens.Spacing.Xl,
                vertical = M3ETokens.Spacing.Sm,
            ),
        ) {
            Text(
                "Pin thiết bị yếu",
                // Title 17pt theo lenh user 18/11 (token CardTitle).
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = M3ETokens.Text.CardTitle.fontSize,
                    lineHeight = M3ETokens.Text.CardTitle.lineHeight,
                ),
                modifier = Modifier.padding(
                    top = M3ETokens.Spacing.Md,
                    bottom = M3ETokens.Spacing.Xs,
                ),
            )
            if (lowBatteries.isEmpty()) {
                Text(
                    "Tất cả thiết bị đều đủ pin",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            lowBatteries.forEachIndexed { i, b ->
                if (i > 0) {
                    HorizontalDivider(
                        thickness = M3ETokens.Divider.Thickness,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                }
                Row(
                    modifier = Modifier.padding(vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Icon pin nam ngang ve tay (dong nhat cac vi tri khac, 2026-09-30).
                    HorizontalBatteryIcon(
                        soc = b.pct.roundToInt(),
                        color = if (b.pct <= 20) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(width = 24.dp, height = 14.dp) // glyph pin ngang chuan 24x14,
                    )
                    Spacer(Modifier.width(M3ETokens.Spacing.Md))
                    Text(
                        b.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            lineHeight = M3ETokens.Text.ButtonText.lineHeight,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((b.pct / 100).toFloat().coerceIn(0f, 1f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (b.pct <= 20) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.primary,
                                ),
                        )
                    }
                    Spacer(Modifier.width(M3ETokens.Spacing.Md))
                    // Dot 2C: % pin yeu cuon so (iOS .numberFlow).
                    NumberFlowText(
                        value = b.pct,
                        format = { "${it.roundToInt()}%" },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ).tnum(),
                        color = if (b.pct <= 20) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface,
                        throttleMs = 0L,
                    )
                }
            }
        }
    }
}
