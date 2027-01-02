package com.smarthome.hume.feature.energy

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.hume.core.ui.components.EsubGroup
import com.smarthome.hume.core.ui.components.PageEditTarget
import com.smarthome.hume.core.ui.components.PageTitleOptions
import com.smarthome.hume.core.ui.components.M3EHeaderFade
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Map trang thai inverter Solis sang tieng Viet co dau (port iOS f44001d).
 */
fun solisStatusVN(raw: String): String {
    return when (raw.lowercase().trim()) {
        "generating" -> "Đang phát điện"
        "no grid" -> "Mất điện lưới"
        "waiting" -> "Đang chờ"
        "normal operation" -> "Hoạt động bình thường"
        "bypass / inverting / running" -> "Đang chạy bypass"
        "bypass / inverting / synchronize" -> "Đang đồng bộ"
        "fault" -> "Lỗi"
        "standby" -> "Chờ sẵn"
        else -> if (raw.isBlank()) "—" else "Không rõ" // iOS: trang thai la -> "Khong ro", khong lo raw tieng Anh
    }
}

/**
 * Mau dot theo trang thai inverter (giong HA, port iOS f4a786b).
 * (A-12) Uy thac ve ham chung [inverterStatusColor] — map hardcode cu
 * (trung lap voi EnergyFlowCard) da xoa. Ham nay hien khong co caller
 * trong repo (chi giu de tuong thich); mau that dung o EnergyFlowCard.
 */
fun solisStatusColor(
    raw: String,
    cs: androidx.compose.material3.ColorScheme,
): androidx.compose.ui.graphics.Color = inverterStatusColor(raw, cs)

/**
 * Tab Dien: header + esub (Tieu thu / Dien mat troi) + noi dung theo demo v4 rev12.
 * (Khong boc HumeM3ETheme o day — root M3ERootScreen da boc.)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EnergyScreen(
    vm: EnergyViewModel = viewModel(factory = EnergyViewModel.factory()),
    /** Deep-link tu the goi y ("battery"): mo sub-tab Dien mat troi + cuon toi the nang luong. */
    deepLink: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    /** (N-05) An node Pin tren flow card -> mo trang Powerwall (port iOS M3EEnergyView.swift:172,227). */
    onOpenPowerwall: () -> Unit = {},
) {
    // Chi collect slice o dinh: tab + 2 tin hieu banner. Du lieu tung
    // the do chinh the collect slice cua minh (EnergyViewModel), nen
    // entity tick realtime khong recompose ca man hinh nua.
    val tab by vm.tab.collectAsState()
    val gridAlertInput by vm.gridAlertInput.collectAsState()
    val pumpOn by vm.pumpOn.collectAsState()
    val haptic = rememberHaptic()
    val scope = rememberCoroutineScope()
    var paneVisible by remember { mutableStateOf(true) }
    val risePlayed = remember { mutableSetOf<String>() }
    // Dinh vi the nang luong de deep-link "Xem pin" cuon toi
    // (BringIntoViewRequester tu dong cuon LazyColumn ke ca khi the nam long trong item).
    val energyBivr = remember { BringIntoViewRequester() }

    // (A6, port iOS v93/v106) Pill truot NGAY khi bam (state optimistic
    // rieng), pane nang doi sau 180ms — truoc day pill cho theo delay
    // 180ms + rebuild pane cung luc nen tre va giat.
    var pillTab by remember { mutableStateOf(tab) }
    var selectJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    LaunchedEffect(tab) { pillTab = tab }

    // Doi subtab: fade/slide 180ms + vibrate 6ms (demo .etab/.pre)
    fun selectTab(i: Int) {
        val t = EnergySubTab.entries[i]
        if (t == pillTab) return
        haptic()
        pillTab = t
        selectJob?.cancel()
        selectJob = scope.launch {
            paneVisible = false
            delay(180)
            vm.setTab(t)
            paneVisible = true
        }
    }

    // Popup tai cho tu goi y nang luong (muc 14) — GIU cho
    // InsightActionTarget.BatteryPopup; node pin flow card KHONG dung
    // popup nay nua, mo trang Powerwall (N-05, port iOS v69).
    var insightPopup by remember { mutableStateOf<InsightPopup?>(null) }

    // Banner canh bao (port iOS M3EEnergyView.swift:72-176 +
    // GridAlertMonitor/PumpAlertMonitor): chi bao khi CHUYEN trang thai
    // trong luc man hinh dang mo, mau dau tien chi dong bo im lang.
    // Du lieu Android da co san: flow.gridOn tu
    // sensor.solis_s6_eh1p_status_string_3 (AppEnergyRepository,
    // watched o EnergyWatchedIds/HomeBatteryWatchedIds) va
    // water.pumpOn tu binary_sensor.r_ro_m_01 (watched o
    // WaterWatchedIds) — khong entity nao chua watch. O day chi
    // collect 2 slice vm.gridAlertInput / vm.pumpOn.
    // Luu y: iOS monitor chay cap app (HumeApp) + gui notification he
    // thong; ban port nay chi banner + rung trong man hinh Nang luong
    // (ngoai pham vi file duoc sua de lam monitor cap app/notification).
    var gridAlert by remember { mutableStateOf<Boolean?>(null) }
    var lastGridOn by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(gridAlertInput) {
        // State khong hop le bo qua, khong tinh chuyen doi (iOS
        // GridAlertMonitor.isValidState) — tranh bao gia luc khoi tao.
        // (valid tinh trong slice vm.gridAlertInput.)
        if (!gridAlertInput.valid) return@LaunchedEffect
        val on = gridAlertInput.gridOn
        val last = lastGridOn
        lastGridOn = on
        if (last == null || last == on) return@LaunchedEffect
        // Debounce 3s chong sensor chap chon: doi lai trong 3s thi
        // LaunchedEffect huy task cu, chi bao khi state giu on dinh.
        delay(3_000)
        if (lastGridOn == on) {
            gridAlert = on
            // Mat dien: rung 1 lan nhu iOS startAlarm (warning).
            if (!on) haptic()
        }
    }
    var pumpAlert by remember { mutableStateOf(false) }
    var pumpAlertedRun by remember { mutableStateOf(false) }
    LaunchedEffect(pumpOn) {
        if (pumpOn) {
            // Bom chay lien tuc 7 phut -> bao 1 lan cho lan chay nay
            // (iOS PumpAlertMonitor.alertAfterSeconds = 7*60); bam
            // "Da biet" chi an banner, khong bao lai toi khi bom tat.
            if (!pumpAlertedRun) {
                delay(7 * 60_000L)
                pumpAlert = true
                pumpAlertedRun = true
                haptic()
            }
        } else {
            // Bom tat: huy dem (effect bi huy khi key doi), reset co
            // + an banner (iOS pumpAlertCleared).
            pumpAlert = false
            pumpAlertedRun = false
        }
    }

    // Deep-link "Xem pin": chuyen sang sub-tab Dien mat troi roi cuon toi the nang luong.
    LaunchedEffect(deepLink) {
        if (deepLink != "battery") return@LaunchedEffect
        if (tab != EnergySubTab.Solar) {
            paneVisible = false
            delay(180)
            vm.setTab(EnergySubTab.Solar)
            paneVisible = true
            delay(150)
        }
        runCatching { energyBivr.bringIntoView() }
        onDeepLinkConsumed()
    }

    // Full-bleed viewport: status-bar spacing and trailing navbar clearance
    // are scrollable content padding; the list still extends behind the overlay.
    val statusBarTop =
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    // Action tu the goi y nang luong: popup tai cho hoac chuyen sub-tab
    // (khong dieu huong ra ngoai trang Nang luong).
    fun handleInsightAction(act: InsightAction) {
        when (val t = act.target) {
            is InsightActionTarget.DevicePopup ->
                insightPopup = InsightPopup.Device(t.entityId, t.label)
            InsightActionTarget.BatteryPopup ->
                insightPopup = InsightPopup.Battery
            InsightActionTarget.CostDetailPopup ->
                insightPopup = InsightPopup.CostDetail
            is InsightActionTarget.GoTab ->
                selectTab(t.tab.ordinal)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalHumeExtraColors.current.pageBackground),
        contentPadding = PaddingValues(
            // (N-06) Chua dung chieu cao pill title co dinh 76dp nhu iOS
            // (M3EEnergyView.swift: padding top 76 = top 12 + pill ~50
            // + bottom 6 + gap 8); pill that nam o lop co dinh ben duoi.
            top = statusBarTop + 76.dp, start = M3ETokens.Spacing.PageMargin, end = M3ETokens.Spacing.PageMargin,
            bottom = M3ETokens.Spacing.PageBottom,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp), // cắt dưới iOS theo lệnh user 22:03 (14→10dp)
    ) {
        item {
            EsubGroup(
                // Thu tu + ten theo iOS (solar -> electric -> water, batch C them "Nước RO").
                // remember: listOf moi lan recompose la List unstable,
                // EsubGroup khong skip duoc du noi dung khong doi.
                items = remember { listOf("Điện mặt trời", "Điện lưới", "Nước RO") },
                selectedIndex = pillTab.ordinal,
                // A6: chu segment 15sp nhu iOS v106/v108.
                // User 15:21: chu segment be lai (iOS 15pt -> 14sp tren Android).
                fontSize = 14.sp,
                // selectTab tu rung + staging fade pane: tat rung noi bo
                // cua EsubGroup de khong rung kep (nhu onSelect iOS).
                hapticOnSelect = false,
                onSelect = ::selectTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .riseOnce("esub", 400, risePlayed),
            )
        }
        // Banner mat/co dien luoi (iOS M3EEnergyView.swift:101-142):
        // mat dien nen error + nut "Tat bao dong", co lai nen success
        // + nut "Da biet". Bo glassEffect (khong Liquid Glass).
        gridAlert?.let { alertOn ->
            item(key = "grid-alert") {
                EnergyAlertBanner(
                    icon = if (alertOn) Ms.bolt else Ms.error,
                    title = if (alertOn) "Đã có điện lưới trở lại" else "MẤT ĐIỆN LƯỚI!",
                    subtitle = if (alertOn) null
                        else "Đang chạy bằng pin • Chạm để tắt báo động",
                    background = if (alertOn) LocalHumeExtraColors.current.success
                        else MaterialTheme.colorScheme.error,
                    buttonText = if (alertOn) "Đã biết" else "Tắt báo động",
                    buttonColor = if (alertOn) LocalHumeExtraColors.current.success
                        else MaterialTheme.colorScheme.error,
                    onDismiss = { gridAlert = null },
                )
            }
        }
        // Banner may bom chay lien tuc 7 phut (iOS :144-176).
        if (pumpAlert) {
            item(key = "pump-alert") {
                EnergyAlertBanner(
                    icon = Ms.error,
                    title = "MÁY BƠM CHẠY LIÊN TỤC!",
                    subtitle = "Máy bơm máy lọc đã chạy liên tục 7 phút • Chạm để tắt báo động",
                    background = MaterialTheme.colorScheme.error,
                    buttonText = "Đã biết",
                    buttonColor = MaterialTheme.colorScheme.error,
                    onDismiss = { pumpAlert = false },
                )
            }
        }
        item {
            Box(Modifier.paneFade(paneVisible)) {
                when (tab) {
                    EnergySubTab.Electric -> EnergyConsTab(
                        vm = vm, risePlayed = risePlayed,
                    )
                    EnergySubTab.Solar -> EnergySolarTab(
                        vm = vm, risePlayed = risePlayed,
                        energyBivr = energyBivr,
                        onBatteryClick = onOpenPowerwall,
                    )
                    EnergySubTab.Water -> EnergyWaterTab(
                        vm = vm, risePlayed = risePlayed,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
        // (N-06) Fade gradient + pill title co dinh (port iOS
        // M3EEnergyView.swift:203 + header co dinh): chi pill title co
        // dinh, noi dung cuon ben duoi tan dan qua lop fade.
        M3EHeaderFade(
            color = LocalHumeExtraColors.current.pageBackground,
            height = statusBarTop + 76.dp,
            modifier = Modifier.align(Alignment.TopStart),
        )
        // Header: chi title duoc boc nen (subtitle de ngoai, khong nen)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = M3ETokens.Spacing.PageMargin)
                .padding(top = statusBarTop + 12.dp, bottom = 6.dp),
        ) {
            PageTitleOptions(target = PageEditTarget.energy) { pageTitle ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = M3ETokens.Spacing.Xl, vertical = M3ETokens.Spacing.Md)
                    .riseOnce("hdr", 0, risePlayed),
            ) {
                Text(
                    pageTitle,
                    // Chuan hoa 18/11: title trang -> PageTitle 20/24,4
                    // (giu 20sp, chi LH 28 -> 24,4).
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = M3ETokens.Text.PageTitle.fontSize,
                        lineHeight = M3ETokens.Text.PageTitle.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            }
        }
        // Popup tai cho (muc 14): phu len noi dung tab, khong dieu huong.
        // Host la: chi khi popup mo moi collect battery/toggleStates/
        // cost — dong thi khong subscribe, tick khong cham toi day.
        // (Exit animation chay xong trong overlay roi moi goi
        // onDismiss -> insightPopup = null, nen gate nay khong cat
        // animation dong.)
        insightPopup?.let { popup ->
            InsightPopupHost(
                vm = vm,
                popup = popup,
                onDismiss = { insightPopup = null },
            )
        }
    }
}

/**
 * Banner canh bao tab Nang luong (port iOS M3EEnergyView.swift:101-176):
 * icon 20 trang + title bodyMedium bold trang + sub labelSmall trang
 * 0,85 + nut trang chu mau nen, padding ngang 16/doc 14, bo 16
 * (M3EShape.small), nut bo 12 (extraSmall) padding 12x8, thut them
 * 16dp hai ben trong le trang. Icon tam giac canh bao iOS
 * (exclamationmark.triangle.fill) khong co glyph tuong duong trong
 * font Ms -> dung Ms.error (tron cham than) filled.
 */
@Composable
private fun EnergyAlertBanner(
    icon: String,
    title: String,
    subtitle: String?,
    background: Color,
    buttonText: String,
    buttonColor: Color,
    onDismiss: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .clickable { onDismiss() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        MsIcon(
            icon, null,
            tint = Color.White,
            filled = true,
            modifier = Modifier.size(20.dp),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    // iOS M3EType.labelSmall = 12 semibold.
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .clickable { onDismiss() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                buttonText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = buttonColor,
                maxLines = 1,
            )
        }
    }
}

/** Host popup goi y: collect slice o la, chi khi popup dang mo. */
@Composable
private fun InsightPopupHost(
    vm: EnergyViewModel,
    popup: InsightPopup,
    onDismiss: () -> Unit,
) {
    val battery by vm.battery.collectAsState()
    val toggleStates by vm.toggleStates.collectAsState()
    val cost by vm.cost.collectAsState()
    InsightPopupOverlay(
        popup = popup,
        battery = battery,
        toggleStates = toggleStates,
        onToggle = vm::toggle,
        onDismiss = onDismiss,
        cost = cost,
    )
}
