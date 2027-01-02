package com.smarthome.hume.feature.energy

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.MarqueeText
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.TemplateChartView
import com.smarthome.hume.core.ui.components.cardOverrideOf
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.theme.M3ETokens
import java.util.Locale

/**
 * Sub-tab Nuoc RO (Batch C, GAP-01 — port iOS EnergyWaterTab.swift).
 * Ba nhom the, dung thu tu iOS: Su dung -> Do sach -> luoi sensor cards.
 * Du lieu lay tu slice vm.waterHeadline/waterTds/waterSensors/waterWeek (AppEnergyRepository build
 * tu entity HA .22, xem comment o WaterUiState) — tab nay khong tu goi HA.
 * Khong copy uiThrottle 2s cua iOS; khong hien loi 4-5.
 *
 * ICON (Batch E GAP-11, font regen 150 glyph tu Material Symbols Rounded
 * goc v2.978): iOS dung SF Symbol `filter` va `pump`; nay font da co
 * glyph that nen khong dung icon tam nua:
 *   Tuoi tho loi -> Ms.filter     (U+E3D3, glyph loc)
 *   May bom     -> Ms.water_pump (U+F5D8, glyph bom nuoc)
 * Nuoc cap -> Ms.water_drop va Dang su dung -> Ms.person la parity dung
 * iOS (ca 2 deu co trong font).
 */

/** "29,9" voi dau cham (khop Locale.US ben iOS, temp1). */
private fun temp1(v: Double): String = String.format(Locale.US, "%.1f", v)

/** Dong thoi gian duoi ten sensor (port iOS waterAgoString). */
private fun waterAgo(minutes: Int?): String {
    if (minutes == null) return "Giám sát"
    if (minutes < 1) return "Vừa xong"
    if (minutes < 60) return "$minutes phút trước"
    val h = minutes / 60
    if (h < 24) return "$h giờ trước"
    return "${h / 24} ngày trước"
}

@Composable
fun EnergyWaterTab(
    vm: EnergyViewModel,
    risePlayed: MutableSet<String>,
    modifier: Modifier = Modifier,
) {
    // Khong collect state o tab: moi the tu collect slice nuoc
    // cua minh o la, tick dien/pin khong recompose tab nuoc.
    val context = LocalContext.current
    // v111 iOS energy.water: the keo sap xep doc, khoa 1/dong.
    // Menu an giu yen 2s DU 5 muc cho MOI the qua customizeInfo
    // (truoc day chi bieu do tuan co menu, TDS/cam bien khong).
    com.smarthome.hume.core.ui.components.DragCardGrid(
        items = remember { listOf("week", "tds", "sensors") },
        surfaceKey = "energy_water",
        keyOf = { it },
        modifier = modifier.fillMaxWidth(),
        defaultColumns = 1,
        maxDensityCap = 1,
        spacing = M3ETokens.Spacing.CardGap,
        // TDS/Cam bien nuoc: mau vo section (iOS v121).
        templateKindOf = { key -> if (key == "week") null else "section" },
        customizeInfo = { card -> waterCustomizeInfo(card) },
        customizePreview = { card, templateId ->
            when (card) {
                "week" -> WaterWeekCard(vm, risePlayed, templateId)
                else -> com.smarthome.hume.core.ui.components
                    .SectionTemplateShell(templateId = templateId) {
                        if (card == "tds") {
                            WaterTdsCard(vm, risePlayed)
                        } else {
                            WaterSensorsGrid(vm, risePlayed)
                        }
                    }
            }
        },
    ) { card ->
        when (card) {
            "week" -> WaterWeekCard(
                vm, risePlayed,
                cardOverrideOf(context, "energy_water", "week")
                    ?.templateId,
            )
            "tds" -> WaterTdsCard(vm, risePlayed)
            else -> WaterSensorsGrid(vm, risePlayed)
        }
    }
}

/** Thong tin sua tung the nuoc (iOS EnergyWaterTab customizeInfo). */
private fun waterCustomizeInfo(
    card: String,
): com.smarthome.hume.core.ui.components.CardCustomizeInfo {
    fun field(
        key: String, label: String, entityId: String,
    ) = com.smarthome.hume.core.ui.components.CardEditField(
        key = key, label = label, entityId = entityId, valueText = "",
    )
    return when (card) {
        "week" -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Sử dụng", iconKey = "house", kind = "chart",
            fields = listOf(
                field("main", "Entity nước hôm nay", "sensor.r_ro_m_01_4"),
                field("temp", "Entity nhiệt độ nước", "sensor.r_ro_m_01_2"),
            ),
        )
        "tds" -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Độ sạch nước", iconKey = "house", kind = "section",
            fields = listOf(
                field("main", "Entity TDS", "sensor.r_ro_m_01"),
            ),
        )
        else -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Cảm biến nước", iconKey = "house", kind = "section",
            fields = listOf(
                field("main", "Entity tuổi thọ lõi", "sensor.r_ro_m_01_7"),
                field("liters", "Entity lít lõi còn lại", "sensor.r_ro_m_01_8"),
                field("pump", "Entity máy bơm", "binary_sensor.r_ro_m_01"),
                field("waterIn", "Entity nước cấp", "binary_sensor.r_ro_m_01_2"),
                field(
                    "waterUse", "Entity đang sử dụng",
                    "binary_sensor.r_ro_m_01_3",
                ),
            ),
        )
    }
}

// ---------- 1. Su dung (so lit lon + nhiet do mo + bieu do tuan) ----------

@Composable
private fun WaterWeekCard(
    vm: EnergyViewModel,
    risePlayed: MutableSet<String>,
    templateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val w by vm.waterHeadline.collectAsState()
    val waterWeek by vm.waterWeek.collectAsState()
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = M3ETokens.Spacing.Xl,
        modifier = Modifier.riseOnce("water-week", 420, risePlayed),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
            // Cum gia tri (port iOS 26/10: lit headlineLarge 32 semibold;
            // nhiet do chi tham khao nen xuong bodyMedium mo, cung " • " va
            // "°C"). Moi Text maxLines=1 + softWrap=false de khong vo dong
            // kieu bug iOS 22:14 25/10 ("10." / "6"); don vi can baseline
            // voi gia tri (alignByBaseline, khong dung Alignment.Bottom).
            Row {
                // Dot 2C: lit cuon so (iOS NumberFlow throttle 0).
                NumberFlowText(
                    value = w.todayLiters,
                    format = { temp1(it) },
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = M3ETokens.Text.HeroNumber.fontSize,
                        // LH M3 mac dinh 40 -> token 39 (audit muc 3, nhom c).
                        lineHeight = M3ETokens.Text.HeroNumber.lineHeight,
                        letterSpacing = (-0.3).sp,
                    ),
                    color = cs.onSurface,
                    modifier = Modifier.alignByBaseline(),
                    throttleMs = 0L,
                )
                Text(
                    "L",
                    style = MaterialTheme.typography.labelLarge.copy(
                        lineHeight = M3ETokens.Text.ButtonText.lineHeight,
                    ),
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .padding(start = M3ETokens.Spacing.Xs)
                        .alignByBaseline(),
                )
                Text(
                    " • ",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ),
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.alignByBaseline(),
                )
                // Dot 2C: nhiet do cuon so (iOS NumberFlow throttle 0).
                NumberFlowText(
                    value = w.tempC,
                    format = { temp1(it) },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ),
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                    throttleMs = 0L,
                )
                Text(
                    "°C",
                    style = MaterialTheme.typography.bodySmall.copy(
                        lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                    ),
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .alignByBaseline(),
                )
            }
        }
        // Khe title->chart 14->10dp = 0,60 x title 17 (Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        val vals = remember(waterWeek) { waterWeek.map { it.kwh.toFloat() } }
        val labels = remember(waterWeek) { waterWeek.map { it.label } }
        if (vals.isNotEmpty()) {
            TemplateChartView(
                templateId = templateId, values = vals,
                labels = labels, unit = "L",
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

// ---------- 2. Do sach nuoc (TDS + badge + thang 5 muc) ----------

@Composable
private fun WaterTdsCard(vm: EnergyViewModel, risePlayed: MutableSet<String>) {
    val tdsValue by vm.waterTds.collectAsState()
    val cs = MaterialTheme.colorScheme
    val extra = LocalHumeExtraColors.current
    val tds = tdsValue
    // Badge theo thang ngu nghia iOS: <50 rat sach (success), <100 sach
    // (primary), <200 trung binh (tertiary), con lai kem (error).
    val (badge, badgeBg, badgeFg) = when {
        tds < 50 -> Triple("Rất sạch", extra.successContainer, extra.onSuccessContainer)
        tds < 100 -> Triple("Sạch", cs.primaryContainer, cs.onPrimaryContainer)
        tds < 200 -> Triple("Trung bình", cs.tertiaryContainer, cs.onTertiaryContainer)
        else -> Triple("Kém", cs.errorContainer, cs.onErrorContainer)
    }
    // Thang 5 muc iOS: 0-50-100-200-300+.
    val segOn = when {
        tds < 50 -> 1
        tds < 100 -> 2
        tds < 200 -> 3
        tds < 300 -> 4
        else -> 5
    }
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = M3ETokens.Spacing.Xl,
        modifier = Modifier.riseOnce("water-tds", 440, risePlayed),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Độ sạch nước",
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
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeBg)
                    .padding(
                        horizontal = M3ETokens.Spacing.Md,
                        vertical = M3ETokens.Spacing.Xs,
                    ),
            ) {
                Text(
                    badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = M3ETokens.Text.StatLabel.fontSize,
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = badgeFg,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        // Khe title->TDS 14->10dp = 0,60 x title 17 (Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        Row {
            // Dot 2C: TDS cuon so (iOS NumberFlow throttle 0).
            NumberFlowText(
                value = tds,
                format = { "${it.toInt()}" },
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = M3ETokens.Text.HeroNumber.fontSize,
                    // LH M3 mac dinh 40 -> token 39 (audit muc 3, nhom c).
                    lineHeight = M3ETokens.Text.HeroNumber.lineHeight,
                    letterSpacing = (-0.3).sp,
                ),
                color = cs.onSurface,
                modifier = Modifier.alignByBaseline(),
                throttleMs = 0L,
            )
            Text(
                "ppm TDS",
                style = MaterialTheme.typography.labelLarge.copy(
                    lineHeight = M3ETokens.Text.ButtonText.lineHeight,
                ),
                color = cs.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = M3ETokens.Spacing.Xs)
                    .alignByBaseline(),
            )
        }
        // Khe TDS->thang 14->10dp = 0,60 x title 17 (Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Xs)) {
            repeat(5) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(M3ETokens.Spacing.Sm)
                        .clip(RoundedCornerShape(M3ETokens.Corner.XxSmall))
                        .background(
                            if (i < segOn) extra.success else cs.surfaceContainer,
                        ),
                )
            }
        }
        Row(modifier = Modifier.padding(top = 6.dp)) {
            Text("0", style = MaterialTheme.typography.labelSmall.copy(
                fontSize = M3ETokens.Text.StatLabel.fontSize,
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
                color = cs.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text("50", style = MaterialTheme.typography.labelSmall.copy(
                fontSize = M3ETokens.Text.StatLabel.fontSize,
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
                color = cs.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text("100", style = MaterialTheme.typography.labelSmall.copy(
                fontSize = M3ETokens.Text.StatLabel.fontSize,
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
                color = cs.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text("200", style = MaterialTheme.typography.labelSmall.copy(
                fontSize = M3ETokens.Text.StatLabel.fontSize,
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
                color = cs.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text("300+", style = MaterialTheme.typography.labelSmall.copy(
                fontSize = M3ETokens.Text.StatLabel.fontSize,
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
                color = cs.onSurfaceVariant)
        }
    }
}

// ---------- 3. Luoi sensor cards (mau M3ESensorCard cua iOS) ----------

@Composable
private fun WaterSensorsGrid(vm: EnergyViewModel, risePlayed: MutableSet<String>) {
    val w by vm.waterSensors.collectAsState()
    val filterActive = w.filterPct > 0
    Column(
        verticalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.CardGap), // cắt dưới iOS theo lệnh user 22:03 (14→10dp)
        modifier = Modifier.riseOnce("water-sensors", 460, risePlayed),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Md),
            modifier = Modifier.fillMaxWidth(),
        ) {
            WaterSensorCard(
                glyph = Ms.filter,
                name = "Tuổi thọ lõi",
                ago = waterAgo(w.filterMinutesAgo),
                active = filterActive,
                pill = if (filterActive) {
                    "${w.filterPct.toInt()}% · ${w.filterLiters.toInt()} L"
                } else "—",
                modifier = Modifier.weight(1f),
            )
            WaterSensorCard(
                glyph = Ms.water_pump,
                name = "Máy bơm",
                ago = waterAgo(w.pumpMinutesAgo),
                active = w.pumpOn,
                pill = if (w.pumpOn) "ĐANG CHẠY" else "TẮT",
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Md),
            modifier = Modifier.fillMaxWidth(),
        ) {
            WaterSensorCard(
                glyph = Ms.water_drop,
                name = "Nước cấp",
                ago = waterAgo(w.waterInMinutesAgo),
                active = w.waterInOn,
                pill = if (w.waterInOn) "ĐANG CẤP" else "NGẮT",
                modifier = Modifier.weight(1f),
            )
            WaterSensorCard(
                glyph = Ms.person,
                name = "Đang sử dụng",
                ago = waterAgo(w.waterUseMinutesAgo),
                active = w.waterUseOn,
                pill = if (w.waterUseOn) "ĐANG DÙNG" else "KHÔNG",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * The sensor so/binary theo dung mau M3ESensorCard iOS: icon tron 44 +
 * ten + dong thoi gian, pill 120 o giua. Nen active = primaryContainer,
 * khong active = surfaceContainerHighest; pill active = primary.
 */
@Composable
private fun WaterSensorCard(
    glyph: String,
    name: String,
    ago: String,
    active: Boolean,
    pill: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    // iOS sensor card: animation spring 0,4 khi active doi (nen the/
    // disc/pill chuyen mau dan); ban cu nhay thang.
    val spec = spring<Color>(dampingRatio = 0.86f, stiffness = 247f)
    // State (khong delegate): mau doc trong drawBehind ben duoi ->
    // spring chuyen mau chi invalidate draw, delegate cu recompose ca
    // the (ke marquee) moi frame.
    val cardBg = animateColorAsState(
        if (active) cs.primaryContainer else cs.surfaceContainerHighest,
        spec, label = "waterCardBg",
    )
    val containerOn = cs.onPrimaryContainer
    val pillBg = animateColorAsState(
        if (active) cs.primary else cs.secondaryContainer,
        spec, label = "waterPillBg",
    )
    val discBg = animateColorAsState(
        if (active) cs.primary else cs.secondaryContainer, // disc bat/tat tonal tuong phan ro, khong trung nen the
        spec, label = "waterDiscBg",
    )
    Column(
        modifier = modifier
            // iOS bo 18 (M3EShape.innerLarge = Corner.InnerCard);
            // ban cu Corner.Sensor 26.
            .clip(RoundedCornerShape(M3ETokens.Corner.InnerCard))
            .drawBehind { drawRect(cardBg.value) }
            // iOS padding 14 (comment cu ghi 14 nhung code Spacing.Md=12).
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(M3ETokens.Icon.IconBox)
                    .clip(CircleShape)
                    .drawBehind { drawRect(discBg.value) },
            ) {
                MsIcon(
                    glyph,
                    contentDescription = null,
                    tint = if (active) cs.onPrimary else cs.onSecondaryContainer,
                    modifier = Modifier.size(22.dp), // disc 44 -> glyph 22
                )
            }
            Column(
                // iOS cot ten/ago spacing 2.
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                // Marquee viewport mo sat mep disc, startPadding =
                // khe 12 disc->chu luc nghi; fade mask o mep disc
                // (khong cat truoc khi cham icon).
                MarqueeText(
                    text = name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        lineHeight = M3ETokens.Text.ButtonText.lineHeight,
                    ),
                    color = if (active) containerOn else cs.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    startPadding = M3ETokens.Spacing.Md,
                )
                Text(
                    ago,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = M3ETokens.Text.StatLabel.fontSize,
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                    ),
                    color = (if (active) containerOn else cs.onSurfaceVariant)
                        .copy(alpha = if (active) 0.75f else 1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = M3ETokens.Spacing.Md),
                )
            }
        }
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(120.dp)
                    .clip(CircleShape)
                    .drawBehind { drawRect(pillBg.value) }
                    .padding(vertical = 6.dp),
            ) {
                Text(
                    pill,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = M3ETokens.Text.StatLabel.fontSize,
                        lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                        letterSpacing = 0.8.sp,
                    ),
                    color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Spacer(Modifier.weight(1f))
        }
    }
}
