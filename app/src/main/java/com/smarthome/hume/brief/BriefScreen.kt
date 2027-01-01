package com.smarthome.hume.brief

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.m3eScreenBottomPadding
import com.smarthome.hume.core.ui.components.M3ESectionLabel
import com.smarthome.hume.core.ui.components.EsubGroup
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.toSmartVndParts
import com.smarthome.hume.core.ui.components.toVnd
import com.smarthome.hume.core.ui.theme.M3ETokens

/** Format so Brief kieu vi (dau phay thap phan) — giu nguyen format countUp cu. */
private fun briefNum(v: Double, decimals: Int): String =
    String.format(Locale("vi"), "%.${decimals}f", v)

/** Trang Brief sang: mo bang vuot phai tren navbar, dong bang vuot phai->trai / nut back he thong. */
@Composable
fun BriefScreen(
    cache: BriefCache?,
    refreshing: Boolean,
    onRequestLocation: () -> Unit,
    onRefresh: (forceMonthly: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val daily = cache?.daily
    val monthly = cache?.monthly
    val monthlyLive = cache?.monthlyLive
    var tab by remember { mutableStateOf(0) }
    // Snackbar loi refresh (iOS M3EBriefView doRefresh/showSnack:
    // "Khong lay duoc du lieu..." hien 2s). Android refresh() khong
    // tra ket qua; suy tu cache: refresh thanh cong luon luu cache
    // moi voi generatedAtMs = now (BriefRepository.refreshAll),
    // that bai (daily null / exception) thi generatedAtMs giu nguyen.
    var snack by remember { mutableStateOf<String?>(null) }
    var refreshStartGen by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            refreshStartGen = cache?.generatedAtMs ?: 0L
        } else if (refreshStartGen != null) {
            val failed = (cache?.generatedAtMs ?: 0L) == refreshStartGen
            refreshStartGen = null
            if (failed) {
                snack = "Không lấy được dữ liệu. Kiểm tra kết nối Home Assistant."
            }
        }
    }
    LaunchedEffect(snack) {
        if (snack != null) {
            delay(2000)
            snack = null
        }
    }

    Box(modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .background(LocalHumeExtraColors.current.pageBackground),
    ) {
        // ---- header ----
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                    start = 16.dp, end = 16.dp, bottom = 4.dp,
                ),
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    com.smarthome.hume.core.ui.components.PageTitleOptions(
                        target = com.smarthome.hume.core.ui.components
                            .PageEditTarget.brief,
                    ) { pageTitle ->
                    Text(
                        pageTitle,
                        // Chuan hoa 18/11: title trang -> PageTitle 20/24,4
                        // (24 -> 20sp).
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = M3ETokens.Text.PageTitle.fontSize,
                            lineHeight = M3ETokens.Text.PageTitle.lineHeight,
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                    )
                    }
                    Spacer(Modifier.width(8.dp))
                    AiPill()
                    // Spinner khi dang refresh (iOS header ProgressView small).
                    if (refreshing) {
                        Spacer(Modifier.weight(1f))
                        CircularProgressIndicator(
                            color = cs.primary,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                }
                Text(
                    when (tab) {
                        0 -> daily?.let { "${it.weekdayVi} · ${it.dateLabel}" } ?: "Chưa có dữ liệu"
                        else -> monthly?.let { "Tháng ${it.monthLabel}" }
                            ?: monthlyLive?.let { "Tháng ${it.monthLabel}" }
                            ?: "Chưa có dữ liệu"
                    },
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                )
            }
        }
        // ---- tabs + content ----
        // Box chung: tab co dinh ve SAU (tren) lop fade — fade chui xuong
        // duoi tab, khong che tab; noi dung scroll mo dan khi chui xuong
        // duoi. Giong scrim vung header trang Nha.
        val density = LocalDensity.current
        // Uoc luong chieu cao tab (64dp = segment 48 + padding doc 8x2) de frame dau khong nhay hinh;
        // onSizeChanged se hieu chinh ve gia tri thuc.
        var tabBarH by remember { mutableStateOf(64.dp) }
        // Fade cao hon tab 14dp = dung khoang cach chuan giua cac the:
        // the dau cach tab 14dp, nam ngay mep trong suot cua fade.
        // Gradient 1 lop DUY NHAT theo duong cong cosine muot.
        val fadeH = tabBarH + 14.dp
        val pageBg = LocalHumeExtraColors.current.pageBackground
        val fadeStops = remember(pageBg) {
            List(10) { i ->
                val t = i / 9f
                t to pageBg.copy(alpha = cos(t * PI / 2).toFloat())
            }
        }
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (refreshing && daily == null) {
                Box(Modifier.fillMaxSize().padding(top = tabBarH), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = cs.primary)
                }
            } else {
                // Chuyen tab: fade + truot ngang nhe theo chieu tab (M3E emphasized).
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(300, easing = M3EMotion.emphasized)) +
                            slideInHorizontally(tween(300, easing = M3EMotion.emphasized)) { dir * it / 6 }) togetherWith
                            (fadeOut(tween(220, easing = M3EMotion.emphasizedAcc)) +
                                slideOutHorizontally(tween(220, easing = M3EMotion.emphasizedAcc)) { -dir * it / 6 })
                    },
                    label = "briefTabContent",
                ) { t ->
                    // topPad = chieu cao tab + 14dp = khoang cach chuan giua
                    // cac the: tab -> the dau bang the -> the.
                    val topPad = tabBarH + 14.dp
                    if (t == 0) {
                        if (daily == null) BriefEmpty({ onRefresh(false) }, refreshing, Modifier.padding(top = tabBarH))
                        else DailyContent(daily, onRequestLocation, refreshing, tabKey = "day", topPad = topPad)
                    } else {
                        if (monthly == null && monthlyLive == null) BriefEmpty({ onRefresh(true) }, refreshing, Modifier.padding(top = tabBarH))
                        else MonthlyTab(monthly, monthlyLive, tabKey = "month", onCreateLive = { onRefresh(true) }, refreshing = refreshing, topPad = topPad)
                    }
                }
            }
            // Lop fade: 1 lop gradient duy nhat theo duong cong cosine —
            // dinh dac nam SAU tab (bi tab che), mo dan xuong duoi.
            // Tu trong suot -> mo o top lien mach nhu 1 lop.
            // Khong chan touch (khong clickable).
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(fadeH)
                    .background(Brush.verticalGradient(*fadeStops.toTypedArray())),
            )
            // Tab segment ve SAU lop fade: fade nam duoi tab, khong che
            // tab. Segment duy nhat EsubGroup (iOS M3EBriefView dung
            // EsubGroup native 48pt, padding ngang 16 / doc 8) — bo
            // BriefTab tu dung rieng.
            EsubGroup(
                items = listOf(
                    "Hôm qua",
                    "Tháng ${monthly?.monthLabel?.substringBefore('/') ?: ""}".trim(),
                ),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onSizeChanged { tabBarH = with(density) { it.height.toDp() } }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
    // Snackbar loi: noi o day, cach day 28 + ngang 24 (iOS
    // HomeSnackbar padding), tu an sau 2s o LaunchedEffect tren.
    AnimatedVisibility(
        visible = snack != null,
        enter = fadeIn(tween(300, easing = M3EMotion.emphasized)) +
            slideInVertically(tween(300, easing = M3EMotion.emphasized)) { it / 2 },
        exit = fadeOut(tween(250, easing = M3EMotion.emphasizedAcc)),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(M3ETokens.Snackbar.Corner))
                .background(cs.surfaceContainerHigh)
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Text(
                snack ?: "",
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                fontWeight = FontWeight.Medium,
                color = cs.onSurface,
            )
        }
    }
    }
}

@Composable
private fun AiPill() {
    val cs = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(M3ETokens.Corner.Pill))
            .background(cs.primaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        MsIcon(Ms.auto_awesome, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text("AI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = cs.onPrimaryContainer)
    }
}

@Composable
private fun BriefEmpty(onRefresh: () -> Unit, refreshing: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MsIcon(Ms.wb_sunny, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(
            "Chưa có bản brief",
            // Chuan hoa 18/11: title empty-state -> SectionTitle 16/19,5
            // (giu 16sp, chi LH 24 -> 19,5).
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = M3ETokens.Text.SectionTitle.fontSize,
                lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
            ),
            color = cs.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Brief được tạo tự động lúc 6:00 sáng. Bạn cũng có thể tạo ngay bây giờ.",
            style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(M3ETokens.Corner.Pill))
                .background(cs.primaryContainer)
                .clickable(onClick = onRefresh)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            if (refreshing) CircularProgressIndicator(color = cs.onPrimaryContainer, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text("Tạo ngay", style = MaterialTheme.typography.titleSmall, color = cs.onPrimaryContainer)
        }
    }
}

// ---------------- daily ----------------

@Composable
private fun DailyContent(d: BriefDaily, onRequestLocation: () -> Unit, refreshing: Boolean, tabKey: Any, topPad: Dp) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            // Top = chieu cao tab (tab de len tren noi dung) + 14dp chuan;
            // day: Brief la overlay khong co navbar -> cach day man hinh 14dp.
            .padding(horizontal = 16.dp).padding(top = topPad).m3eScreenBottomPadding(),
    ) {
        // v111 iOS brief.yesterday: the keo sap xep doc, khoa 1/dong.
        com.smarthome.hume.core.ui.components.DragCardGrid(
            items = listOf("insight", "weather", "energy", "topDevices"),
            surfaceKey = "brief_yesterday",
            keyOf = { it },
            defaultColumns = 1,
            maxDensityCap = 1,
            spacing = 0.dp,
            // The Brief mau vo section (iOS v121) + menu an giu yen
            // 2s DU 5 muc qua customizeInfo (truoc day khong menu).
            templateKindOf = { "section" },
            customizeInfo = { card -> briefDailyCustomizeInfo(card) },
        ) { card ->
            when (card) {
                "insight" -> {
            // AI nhan dinh (iOS v104: ca trang Brief chi glass, khong
            // mau — Android M3E dung surface trung tinh nhu the khac,
            // khong nen primaryContainer).
            StaggerCard(0, tabKey) {
                BriefCard {
                    M3ESectionLabel("NHẬN ĐỊNH")
                    Spacer(Modifier.height(8.dp))
                    Text(d.aiInsight, style = MaterialTheme.typography.bodyMedium, lineHeight = M3ETokens.Text.Body.lineHeight, color = cs.onSurface)
                }
            }
                }
                "weather" -> {
            // Thoi tiet
            StaggerCard(1, tabKey) {
                BriefCard {
                    M3ESectionLabel("THỜI TIẾT HÔM NAY")
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val (icon, tint) = when (d.weather.kind) {
                            "sunny" -> Ms.wb_sunny to M3ETokens.StatusColors.Weather.Sunny
                            "rain" -> Ms.water_drop to M3ETokens.StatusColors.Weather.Rain
                            else -> Ms.wb_sunny to cs.onSurfaceVariant
                        }
                        MsIcon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                d.weather.conditionVi,
                                // Chuan hoa 18/11: ten hang -> SectionTitle
                                // 16/19,5 (giu 16sp, chi LH 24 -> 19,5).
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = M3ETokens.Text.SectionTitle.fontSize,
                                    lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                                ),
                                color = cs.onSurface,
                            )
                            // Dot 2C: do am cuon so (iOS .numberFlow),
                            // phan con lai tinh, can baseline.
                            Row {
                                Text(
                                    "${d.weather.tempMin}° – ${d.weather.tempMax}°C · Độ ẩm ",
                                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                                    modifier = Modifier.alignByBaseline(),
                                )
                                NumberFlowText(
                                    value = d.weather.humidity.toDouble(),
                                    format = { "${it.roundToInt()}%" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.alignByBaseline(),
                                    throttleMs = 0L,
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("PV dự kiến", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            // Dot 2C: PV du kien NumberFlow (iOS BriefCountUp
                            // prefix/suffix trong format, throttle 0).
                            NumberFlowText(
                                value = d.weather.pvEstimateKwh,
                                format = { "≈ ${briefNum(it, 1)} kWh" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold, color = cs.primary,
                                throttleMs = 0L,
                            )
                        }
                    }
                    if (d.weather.hasLocation) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MsIcon(Ms.wb_sunny, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Theo vị trí của bạn · Met.no", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                        }
                    } else {
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(M3ETokens.Corner.Pill))
                                .background(cs.surfaceContainer)
                                .clickable(enabled = !refreshing, onClick = onRequestLocation)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                if (refreshing) "Đang lấy thời tiết…" else "Cho phép vị trí để lấy thời tiết chính xác",
                                style = MaterialTheme.typography.labelSmall, color = cs.primary,
                            )
                        }
                    }
                }
            }
                }
                "energy" -> {
            // Nang luong
            StaggerCard(2, tabKey) {
                BriefCard {
                    M3ESectionLabel("NĂNG LƯỢNG HÔM QUA")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBox(
                            icon = Ms.bolt, label = "MUA EVN",
                            bigValue = d.gridImportKwh,
                            bigFormat = { briefNum(it, 1) },
                            unit = "kWh",
                            sub = "≈ ${(d.gridCostVnd).toVnd()} gồm VAT",
                            modifier = Modifier.weight(1f),
                        )
                        StatBox(
                            icon = Ms.solar_power, label = "PV SẢN XUẤT",
                            bigValue = d.pvKwh,
                            bigFormat = { briefNum(it, 1) },
                            unit = "kWh",
                            sub = "Tự chủ ${d.selfSufficiencyPct}%",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                            .background(cs.surfaceContainer)
                            .padding(12.dp),
                    ) {
                        MsIcon(Ms.electric_meter, contentDescription = null, tint = cs.onSurface, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        // Dot 2C: kWh luy ke NumberFlow, prefix/suffix
                        // trong format nhu iOS BriefCountUp.
                        NumberFlowText(
                            value = d.billingKwh,
                            format = { "Lũy kế kỳ này: ${(d.billingCostVnd).toVnd()} · ${briefNum(it, 1)} kWh" },
                            style = MaterialTheme.typography.labelMedium.copy(
                                lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                            ),
                            color = cs.onSurface,
                            throttleMs = 0L,
                        )
                    }
                }
            }
                }
                "topDevices" -> {
            // Top thiet bi
            StaggerCard(3, tabKey) {
                BriefCard {
                    M3ESectionLabel("TOP TIÊU THỤ HÔM QUA")
                    Spacer(Modifier.height(10.dp))
                    val max = d.topDevices.maxOfOrNull { it.kwh } ?: 1.0
                    d.topDevices.forEachIndexed { i, dev ->
                        DeviceRow(dev, max, i, tabKey)
                        if (i < d.topDevices.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                    // Phan tieu thu chua co sensor do: hien ro thay vi gia vo top 3 la day du.
                    if (d.unmeasuredKwh > 0.5) {
                        Spacer(Modifier.height(10.dp))
                        UnmeasuredRow(d.unmeasuredKwh, max, tabKey)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                            .background(cs.surfaceContainer)
                            .padding(12.dp),
                    ) {
                        MsIcon(Ms.lightbulb, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            d.aiTip, style = MaterialTheme.typography.bodySmall, lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                            color = cs.onSurface,
                        )
                    }
                }
            }
                }
            }
        }
    }
}

// ---------------- monthly ----------------

@Composable
private fun MonthlyTab(
    monthly: BriefMonthly?,
    monthlyLive: BriefMonthly?,
    tabKey: Any,
    onCreateLive: () -> Unit,
    refreshing: Boolean,
    topPad: Dp,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            // Top = chieu cao tab (tab de len tren noi dung) + 36dp: the dau
            // tien khong bi tab che; 28dp trong do la vung fade.
            .padding(top = topPad).m3eScreenBottomPadding(),
    ) {
        monthly?.let { m ->
            MonthlySectionHeader("Tháng ${m.monthLabel}", "Đã chốt")
            MonthlyContent(m, tabKey = "${tabKey}_closed", surfaceKey = "brief_month_closed")
        }
        monthlyLive?.let { m ->
            MonthlySectionHeader("Tháng ${m.monthLabel}", "Đang chạy")
            MonthlyContent(m, tabKey = "${tabKey}_live", surfaceKey = "brief_month_live")
        }
        // Nut tao/cap nhat: cach khoi the 14dp chuan.
        Spacer(Modifier.height(14.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(M3ETokens.Corner.Pill))
                .background(cs.primaryContainer)
                .clickable(onClick = onCreateLive)
                .padding(vertical = 12.dp),
        ) {
            if (refreshing) CircularProgressIndicator(color = cs.onPrimaryContainer, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text(
                if (monthlyLive == null) "Tạo tổng hợp kỳ đang chạy" else "Cập nhật kỳ đang chạy",
                style = MaterialTheme.typography.titleSmall, color = cs.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun MonthlySectionHeader(month: String, status: String) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // iOS MonthlySectionHeader: "THANG m" (month da gom "Thang ...").
        Text(month.uppercase(), style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
        Box(
            Modifier
                .clip(RoundedCornerShape(M3ETokens.Corner.Pill))
                .background(cs.secondaryContainer)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(status, style = MaterialTheme.typography.labelMedium, color = cs.onSecondaryContainer)
        }
    }
}

@Composable
private fun MonthlyContent(m: BriefMonthly, tabKey: Any, surfaceKey: String) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        // v111 iOS brief.month.*: the keo sap xep doc, khoa 1/dong.
        com.smarthome.hume.core.ui.components.DragCardGrid(
            items = listOf("summary", "overview", "floors", "topDevices"),
            surfaceKey = surfaceKey,
            keyOf = { it },
            defaultColumns = 1,
            maxDensityCap = 1,
            spacing = 0.dp,
            templateKindOf = { "section" },
            customizeInfo = { card -> briefMonthlyCustomizeInfo(card) },
        ) { card ->
            when (card) {
                "summary" -> {
            // iOS v104 glass-only: surface trung tinh, khong nen mau.
            StaggerCard(0, tabKey) {
                BriefCard {
                    Text(m.aiSummary, style = MaterialTheme.typography.bodyMedium, lineHeight = M3ETokens.Text.Body.lineHeight, color = cs.onSurface)
                }
            }
                }
                "overview" -> {
            StaggerCard(1, tabKey) {
                BriefCard {
                    M3ESectionLabel("TỔNG QUAN THÁNG ${m.monthLabel}")
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(IntrinsicSize.Min),
                    ) {
                        StatBox(
                            icon = Ms.electric_meter, label = "TIỀN ĐIỆN DỰ KIẾN",
                            bigValue = m.costVnd.toDouble(),
                            bigFormat = { it.toSmartVndParts().first },
                            unit = m.costVnd.toDouble().toSmartVndParts().second,
                            sub = "${briefNum(m.gridKwh, 1)} kWh",
                            modifier = Modifier.weight(1f),
                        )
                        StatBox(
                            icon = Ms.solar_power, label = "PV CẢ THÁNG",
                            bigValue = m.pvKwh,
                            bigFormat = { briefNum(it, 0) },
                            unit = "kWh",
                            sub = "≈ ${(m.savedVnd).toVnd()} tiết kiệm",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // Tien thuc te ca nha tieu thu trong ky (sensor.home_cost).
                    if (m.homeCostVnd > 0) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                                .background(cs.surfaceContainer)
                                .padding(12.dp),
                        ) {
                            MsIcon(Ms.home, contentDescription = null, tint = cs.onSurface, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Thực tế cả nhà tiêu thụ: ≈ ${(m.homeCostVnd).toVnd()} · Tiết kiệm ${m.savingsPct}% nhờ PV",
                                style = MaterialTheme.typography.labelMedium, color = cs.onSurface,
                                lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                            )
                        }
                    }
                }
            }
                }
                "floors" -> {
            StaggerCard(2, tabKey) {
                BriefCard {
                    M3ESectionLabel("TẦNG TIÊU THỤ NHIỀU NHẤT")
                    Spacer(Modifier.height(10.dp))
                    val max = m.floors.maxOfOrNull { it.kwh } ?: 1.0
                    m.floors.forEachIndexed { i, f ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(f.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(64.dp))
                            AnimBar(
                                fraction = (f.kwh / max).toFloat(), tabKey = tabKey, height = 10.dp,
                                color = if (i == 0) M3ETokens.StatusColors.Weather.Rank0 else cs.primary,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(10.dp))
                            // Dot 2C: kWh tang NumberFlow, Box giu cot
                            // 76dp can phai nhu iOS frame trailing.
                            Box(modifier = Modifier.width(76.dp), contentAlignment = Alignment.CenterEnd) {
                                NumberFlowText(
                                    value = f.kwh,
                                    format = { "${briefNum(it, 1)} kWh" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold, color = cs.onSurfaceVariant,
                                    throttleMs = 0L,
                                )
                            }
                        }
                        if (i < m.floors.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                }
            }
                }
                "topDevices" -> {
            StaggerCard(3, tabKey) {
                BriefCard {
                    M3ESectionLabel("TOP THIẾT BỊ THÁNG")
                    Spacer(Modifier.height(10.dp))
                    val max = m.topDevices.maxOfOrNull { it.kwh } ?: 1.0
                    m.topDevices.forEachIndexed { i, dev ->
                        DeviceRow(dev, max, i, tabKey)
                        if (i < m.topDevices.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                    if (m.unmeasuredKwh > 1.0) {
                        Spacer(Modifier.height(10.dp))
                        UnmeasuredRow(m.unmeasuredKwh, max, tabKey)
                    }
                }
            }
                }
            }
        }
    }
}

// ---------------- pieces ----------------

@Composable
private fun BriefCard(content: @Composable ColumnScope.() -> Unit) {
    M3ECard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentPadding = M3ETokens.Spacing.PageMargin,
        content = content,
    )
}

@Composable
private fun StatBox(icon: String, label: String, bigValue: Double, bigFormat: (Double) -> String, unit: String, sub: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
            .background(cs.surfaceContainer)
            .padding(14.dp),
    ) {
        // Vung label co dinh 2 dong: the nao nhan cung cao bang nhau.
        Box(Modifier.height(30.dp), contentAlignment = Alignment.TopStart) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MsIcon(icon, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    label, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp,
                    color = cs.onSurfaceVariant, maxLines = 2, lineHeight = M3ETokens.Text.ChipText.lineHeight,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        // Dot 2C: gia tri cuon so NumberFlow (iOS BriefStatBox, throttle 0),
        // don vi giu co dinh. Nguyen tac: baseline don vi = baseline gia tri.
        Row {
            NumberFlowText(
                value = bigValue,
                format = bigFormat,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .alignByBaseline(),
                throttleMs = 0L,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                unit, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant,
                modifier = Modifier.alignByBaseline(),
            )
        }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(4.dp))
        // Vung phu co dinh 2 dong de day 2 the can nhau.
        Box(Modifier.height(32.dp), contentAlignment = Alignment.TopStart) {
            Text(sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 2, lineHeight = M3ETokens.Text.BodySmall.lineHeight)
        }
    }
}

@Composable
private fun DeviceRow(dev: BriefDeviceStat, max: Double, index: Int, tabKey: Any) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(M3ETokens.Corner.XSmall))
                .background(cs.surfaceContainerHigh),
        ) {
            Text("${index + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.width(10.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(M3ETokens.Corner.Small))
                .background(cs.surfaceContainer),
        ) {
            MsIcon(briefIcon(dev.iconKey), contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                // iOS BriefDeviceRow: ten 1 dong cat duoi (truncation
                // tail), khong marquee.
                Text(dev.name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                // Dot 2C: top tieu thu NumberFlow (iOS BriefCountUp).
                NumberFlowText(
                    value = dev.kwh,
                    format = { "${briefNum(it, 1)} kWh" },
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant,
                    throttleMs = 0L,
                )
            }
            Spacer(Modifier.height(6.dp))
            AnimBar(fraction = (dev.kwh / max).toFloat(), tabKey = tabKey, color = cs.primary)
        }
    }
}

/**
 * Dong "thiet bi khac (chua do)": hien phan tieu thu khong co sensor do duoc,
 * de user biet danh sach top chua day du (vd dieu hoa mat du lieu se roi vao day).
 */
@Composable
private fun UnmeasuredRow(kwh: Double, max: Double, tabKey: Any) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(M3ETokens.Corner.XSmall))
                .background(cs.surfaceContainerHigh),
        ) {
            MsIcon(Ms.info, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(10.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(M3ETokens.Corner.Small))
                .background(cs.surfaceContainer),
        ) {
            MsIcon(Ms.power, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Thiết bị khác", style = MaterialTheme.typography.titleSmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                NumberFlowText(
                    value = kwh,
                    format = { "${briefNum(it, 1)} kWh" },
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant,
                    throttleMs = 0L,
                )
            }
            Spacer(Modifier.height(6.dp))
            AnimBar(fraction = (kwh / max).toFloat(), tabKey = tabKey, color = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun AnimBar(fraction: Float, tabKey: Any, color: Color, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val cs = MaterialTheme.colorScheme
    var started by remember(tabKey) { mutableStateOf(false) }
    val w by animateFloatAsState(
        targetValue = if (started) fraction.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(1000, easing = M3EMotion.emphasized), label = "animBar",
    )
    LaunchedEffect(tabKey) { started = true }
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(M3ETokens.Corner.Pill))
            .background(cs.surfaceContainer),
    ) {
        Box(
            Modifier
                .fillMaxWidth(w)
                .fillMaxHeight()
                .clip(RoundedCornerShape(M3ETokens.Corner.Pill))
                .background(color),
        )
    }
}

@Composable
private fun StaggerCard(index: Int, tabKey: Any, content: @Composable () -> Unit) {
    var visible by remember(tabKey) { mutableStateOf(false) }
    LaunchedEffect(tabKey) { visible = true }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            tween(380, delayMillis = index * 70, easing = M3EMotion.emphasized),
        ) +
            slideInVertically(
                tween(480, delayMillis = index * 70, easing = M3EMotion.emphasized),
            ) { it / 3 },
    ) {
        Column {
            content()
            Spacer(Modifier.height(14.dp))
        }
    }
}

private fun briefIcon(key: String): String = when (key) {
    "ac_unit" -> Ms.ac_unit
    "cooking" -> Ms.cooking
    "whatshot" -> Ms.whatshot
    "soup_kitchen" -> Ms.soup_kitchen
    "dishwasher" -> Ms.dishwasher
    "local_laundry_service" -> Ms.local_laundry_service
    "desk" -> Ms.desk
    "power" -> Ms.power
    else -> Ms.power
}

/** Thong tin sua the Brief hom qua (iOS M3EBriefView customizeInfo). */
private fun briefDailyCustomizeInfo(
    card: String,
): com.smarthome.hume.core.ui.components.CardCustomizeInfo {
    fun field(
        key: String, label: String, entityId: String,
    ) = com.smarthome.hume.core.ui.components.CardEditField(
        key = key, label = label, entityId = entityId, valueText = "",
    )
    return when (card) {
        "insight" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Nhận định", iconKey = "sparkles", kind = "section",
                note = "Nhận định do AI viết từ số liệu bản tin — không gắn entity đơn. Cấu hình AI ở tab Hồ sơ.",
            )
        "weather" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Thời tiết hôm nay", iconKey = "sun",
                kind = "section",
                note = "Thời tiết lấy từ Met.no theo vị trí — không gắn entity Home Assistant.",
            )
        "energy" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Năng lượng hôm qua", iconKey = "plug",
                kind = "section",
                fields = listOf(
                    field(
                        "main", "Entity điện lưới hôm qua",
                        "sensor.solis_s6_eh1p_yesterday_energy_imported_from_grid_2",
                    ),
                    field(
                        "yesterdayPv", "Entity mặt trời hôm qua",
                        "sensor.solis_s6_eh1p_pv_yesterday_energy_generation_2",
                    ),
                    field("gridCost", "Entity chi phí điện lưới", "sensor.grid_cost"),
                    field("homeCost", "Entity chi phí tiêu thụ", "sensor.home_cost"),
                    field(
                        "gridImport", "Entity điện lưới đã nhập",
                        "sensor.grid_import_billing",
                    ),
                    field(
                        "unitPrice", "Entity giá EVN",
                        "sensor.evn_current_unit_price",
                    ),
                ),
                note = "Số trong thẻ là tổng hợp bản tin; đổi entity áp khi bản tin tạo lại.",
            )
        else -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Thiết bị tiêu thụ nhiều", iconKey = "plug",
            kind = "section",
            note = "Thẻ xếp hạng từ các sensor điện năng ngày của từng thiết bị — sửa từng thiết bị ở thẻ Thiết bị trang Năng lượng.",
        )
    }
}

/** Thong tin sua the Brief thang (iOS BriefMonthTab customizeInfo). */
private fun briefMonthlyCustomizeInfo(
    card: String,
): com.smarthome.hume.core.ui.components.CardCustomizeInfo {
    fun field(
        key: String, label: String, entityId: String,
    ) = com.smarthome.hume.core.ui.components.CardEditField(
        key = key, label = label, entityId = entityId, valueText = "",
    )
    return when (card) {
        "summary" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Tóm tắt tháng", iconKey = "sparkles",
                kind = "section",
                note = "Tóm tắt do AI viết từ số liệu tháng — không gắn entity đơn.",
            )
        "overview" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Tổng quan tháng", iconKey = "house",
                kind = "section",
                fields = listOf(
                    field("main", "Entity chi phí điện lưới", "sensor.grid_cost"),
                    field("homeCost", "Entity chi phí tiêu thụ", "sensor.home_cost"),
                    field(
                        "gridImport", "Entity điện lưới đã nhập",
                        "sensor.grid_import_billing",
                    ),
                    field(
                        "evnMonthly", "Entity điện lưới tháng",
                        "sensor.aptomat_evn_monthly",
                    ),
                    field(
                        "pvTotal", "Entity mặt trời lũy kế",
                        "sensor.solis_s6_eh1p_pv_total_energy_generation_2",
                    ),
                    field(
                        "unitPrice", "Entity giá EVN",
                        "sensor.evn_current_unit_price",
                    ),
                ),
                note = "Số trong thẻ là tổng hợp bản tin tháng; đổi entity áp khi bản tin tạo lại.",
            )
        "floors" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Tầng tiêu thụ nhiều nhất", iconKey = "house",
                kind = "section",
                fields = listOf(
                    field(
                        "main", "Entity điện tầng 1 tháng",
                        "sensor.aptomat_t1_energy_monthly",
                    ),
                    field(
                        "t2Monthly", "Entity điện tầng 2 tháng",
                        "sensor.aptomat_t2_energy_monthly",
                    ),
                    field(
                        "t3Monthly", "Entity điện tầng 3 tháng",
                        "sensor.aptomat_t3_energy_monthly",
                    ),
                ),
                note = "Số trong thẻ là tổng hợp bản tin tháng; đổi entity áp khi bản tin tạo lại.",
            )
        else -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Thiết bị tiêu thụ nhiều", iconKey = "plug",
            kind = "section",
            note = "Thẻ xếp hạng từ các sensor điện năng ngày của từng thiết bị — sửa từng thiết bị ở thẻ Thiết bị trang Năng lượng.",
        )
    }
}
