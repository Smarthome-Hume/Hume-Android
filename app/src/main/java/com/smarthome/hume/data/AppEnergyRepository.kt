package com.smarthome.hume.data

import com.smarthome.hume.core.data.EnergyRepository
import com.smarthome.hume.core.ha.HistoryFetcher
import com.smarthome.hume.core.ha.HomeAssistantRepository
import com.smarthome.hume.core.ha.UpdatePolicy
import com.smarthome.hume.core.model.BatteryControl
import com.smarthome.hume.core.model.BatteryControlKind
import com.smarthome.hume.core.model.BatteryInfo
import com.smarthome.hume.core.model.BatterySnapshot
import com.smarthome.hume.core.model.EnergyCost
import com.smarthome.hume.core.model.EnergyDevice
import com.smarthome.hume.core.model.EnergyDonutSlice
import com.smarthome.hume.core.model.EnergyFlowState
import com.smarthome.hume.core.model.EnergyPowerKind
import com.smarthome.hume.core.model.EnergyPowerRow
import com.smarthome.hume.core.model.EnergyTier
import com.smarthome.hume.core.model.EnergyUiState
import com.smarthome.hume.core.model.EnergyWeekPoint
import com.smarthome.hume.core.model.EntityToggleState
import com.smarthome.hume.core.model.HumeConfig
import com.smarthome.hume.core.model.WaterUiState
import com.smarthome.hume.core.model.HomeEntity as LegacyEntity
import com.smarthome.hume.core.model.LowBatteryDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToLong

/**
 * Adapter: map HomeAssistantRepository cu sang EnergyUiState moi (demo v4, tab Dien).
 * Port logic tu ui/energy cu (EnergyScreen, EnergyExtraCards, SunsynkFlowCard).
 */
class AppEnergyRepository(
    private val ha: HomeAssistantRepository,
    private val scope: CoroutineScope,
) : EnergyRepository {

    private val _state = MutableStateFlow(EnergyUiState())
    override val energyState: StateFlow<EnergyUiState> = _state.asStateFlow()

    // v122: pin hien thi (node Pin, hang Pin, BatteryInfo, Powerwall)
    // lay tu BatteryStateStore (ESP BMS) — cung nguon the pin Nha.
    // Solis chi con kWh ngay/hieu suat/dieu khien inverter/backup.
    override val batterySnapshot: StateFlow<BatterySnapshot> =
        BatteryStateStore.snapshot

    private val weekCache = mutableMapOf<Long, Double>()

    /**
     * (v81) Trang thai gate cua donut — xem donutFor(). Donut truoc day
     * rebuild tren MOI emission cua ha.entities (combine -> buildState ->
     * buildDonut, khong throttle/distinct) du kWh ngay chi doi theo
     * phut/gio. Gio chi rebuild khi input doi that + het nhip tang cua
     * input cham nhat (thuong la T3 60s vi input la sensor kWh ngay).
     */
    private var lastDonutSignature: List<Pair<String, Double>> = emptyList()
    private var lastDonutSlices: List<EnergyDonutSlice> = emptyList()
    private var lastDonutTotalKwh: Double = 0.0
    private var lastDonutRebuildMs: Long = 0L

    // Dung state ngoai UI thread, tuan tu 1 luong (cache donut dung
    // chung field) — xem AppHomeRepository.buildDispatcher.
    private val buildDispatcher =
        kotlinx.coroutines.Dispatchers.Default.limitedParallelism(1)

    init {
        scope.launch(buildDispatcher) {
            combine(
                ha.entities, ha.registry, ha.labels, ha.deviceLabels,
                BatteryStateStore.snapshot,
            ) { e, r, l, dl, batt ->
                buildState(e, r, l, dl, batt)
            }.collect { _state.value = it }
        }
        scope.launch {
            ha.connected.collectLatest { connected ->
                if (!connected) return@collectLatest
                refreshHistory()
                while (isActive) {
                    delay(300_000L)
                    if (ha.connected.value) refreshHistory()
                }
            }
        }
    }

    // ---------- actions ----------

    override fun toggle(entityId: String) = ha.toggle(entityId)

    override fun setNumber(entityId: String, value: Double) {
        ha.callService(
            "number", "set_value",
            "{\"entity_id\":\"$entityId\",\"value\":$value}", entityId,
        )
    }

    override fun setTime(entityId: String, time: String) {
        ha.callService(
            "time", "set_value",
            "{\"entity_id\":\"$entityId\",\"time\":\"${time.trim()}\"}", entityId,
        )
    }

    /** Rebuild state tu entities hien tai de bat thiet bi moi (port iOS 15s rediscovery). */
    override fun refreshDevices() {
        // Cung luong dung state voi collect o init, tranh dua field cache.
        scope.launch(buildDispatcher) {
            _state.value = buildState(
                ha.entities.value, ha.registry.value,
                ha.labels.value, ha.deviceLabels.value,
                BatteryStateStore.snapshot.value,
            )
        }
    }

    override fun refreshHistory() {
        scope.launch { loadWeek() }
        scope.launch { loadWaterWeek() }
    }

    // ---------- build ----------

    private fun buildState(
        entities: Map<String, LegacyEntity>,
        registry: Map<String, com.smarthome.hume.core.ha.RegistryEntry>,
        labelNames: Map<String, String>,
        deviceLabels: Map<String, Set<String>>,
        batt: BatterySnapshot,
    ): EnergyUiState {
        fun v(id: String): Double = entities[id]?.numericState ?: 0.0

        val pvToday = v(HumeConfig.PV_TODAY)
        val gridCost = v("sensor.grid_cost")
        val gridImport = v("sensor.grid_import_billing")
        val homeCost = v("sensor.home_cost")
        val evn = v("sensor.evn_current_unit_price").let { if (it > 0) it else 2167.0 }
        // (N-01 — port iOS evnBuyRate, EnergyConsumeTab.swift:23-26 +
        // EnergyConsumeTab+Cards.swift:56-58) Gia mua dien = grid_cost /
        // grid_import_billing; fallback 2167 khi dau ky reset (import = 0).
        // Bo hang so cu. Dung chung cho the Chi phi (buyPrice) + costVnd
        // tung thiet bi trong buildDevices.
        val rate = if (gridImport > 0) gridCost / gridImport else 2167.0

        val cost = EnergyCost(
            gridVnd = gridCost.roundToLong(),
            homeVnd = homeCost.roundToLong(),
            buyPrice = rate.roundToLong(),
            evnPrice = evn.roundToLong(),
            savedVnd = (evn * pvToday).roundToLong(),
            savedKwh = pvToday,
        )

        // v122: cong suat/SOC/trang thai pin tu ESP qua BatteryStateStore
        // (duong Sac / am Xa / dung 0 Nghi, bo deadband, nhan giu 3s).
        // Truoc day: sensor.battery_power_flow + SOC Solis +
        // sensor.battery_current_flow > 0 suy chieu (0W ra "Dang xa").
        val battW = batt.powerW ?: 0.0
        val soc = batt.soc ?: 0.0
        // Trang thai luoi dien — port iOS d8df5d3: doc TRUC TIEP tu
        // sensor.solis_s6_eh1p_status_string_3 (bo sensor.grid_status cu).
        // "No Grid" -> mat dien; con lai -> co dien.
        val gridStatusRaw = entities["sensor.solis_s6_eh1p_status_string_3"]?.state?.lowercase()
            ?.replace('-', ' ')?.replace('_', ' ') ?: ""
        val gridOn = !(gridStatusRaw == "off" || gridStatusRaw == "0" ||
            gridStatusRaw == "false" || gridStatusRaw == "no" ||
            "off grid" in gridStatusRaw || "no grid" in gridStatusRaw ||
            "outage" in gridStatusRaw ||
            "mất" in gridStatusRaw || "mat dien" in gridStatusRaw)
        // Nang luong tieu thu theo trang thai luoi — port iOS 6f32222:
        // co dien: household_load_today_energy_2; mat dien: backup_load_today_energy_2.
        // (sensor.energy_home_daily cu dong bang khi CB mat dien)
        val homeDaily = if (gridOn) v("sensor.solis_s6_eh1p_household_load_today_energy_2")
            else v("sensor.solis_s6_eh1p_backup_load_today_energy_2")
        val cb1 = v("sensor.aptomat_t1_power") / 1000.0
        val cb2 = v("sensor.aptomat_t2_power") / 1000.0
        val cb3 = v("sensor.aptomat_t3_power") / 1000.0
        // Cong suat nha theo trang thai luoi — port iOS 6f32222:
        // co dien: household_load_power_2; mat dien: backup_load_power_2.
        // (sensor.cong_suat_nha cu dong bang khi CB mat dien)
        val consKw = (if (gridOn) v("sensor.solis_s6_eh1p_household_load_power_2")
            else v("sensor.solis_s6_eh1p_backup_load_power_2")) / 1000.0
        // PowerRow "Tieu thu" dung consKw da switch theo gridOn (port iOS 6f32222).
        // (2026-10-22, E2) Khoi nay truoc day nam TRUOC dong khai bao consKw
        // (loi compile) va hang Grid dung sensor.aptomat_tong_power cu — iOS
        // da bo vi CB tong chet khi mat dien, thay bang meter dao dau nhu Flow.
        val powerRows = listOf(
            EnergyPowerRow(EnergyPowerKind.Battery, battW),
            EnergyPowerRow(EnergyPowerKind.Solar, v(HumeConfig.PV_POWER)),
            EnergyPowerRow(EnergyPowerKind.Grid, -v("sensor.solis_s6_eh1p_meter_active_power")),
            EnergyPowerRow(EnergyPowerKind.Home, consKw * 1000.0),
        )
        val battChargeKwh = v("sensor.solis_s6_eh1p_today_battery_charge_energy_2")
        val selfUse = if (pvToday > 0.01) {
            ((homeDaily + battChargeKwh) / pvToday).coerceIn(0.0, 1.0) * 100.0
        } else 0.0
        val flow = EnergyFlowState(
            prodKw = v(HumeConfig.PV_POWER) / 1000.0,
            pv1Kw = v("sensor.solis_s6_eh1p_pv_power_1_3") / 1000.0,
            pv2Kw = v("sensor.solis_s6_eh1p_pv_power_2_3") / 1000.0,
            // Cong suat luoi tu sensor Solis meter, dao dau: am = dang mua dien
            // (port iOS 04825b2; sensor.aptomat_tong_power cu khong chinh xac).
            gridKw = -v("sensor.solis_s6_eh1p_meter_active_power") / 1000.0,
            consKw = consKw,
            cb1Kw = cb1, cb2Kw = cb2, cb3Kw = cb3,
            battKw = kotlin.math.abs(battW) / 1000.0,
            battState = batt.state,
            soc = soc,
            todayKwh = pvToday,
            selfUsePct = selfUse,
            gridOn = gridOn,
            // Trang thai inverter tu sensor moi (port iOS 007d8ce)
            inverterStatus = entities["sensor.solis_s6_eh1p_status_string_3"]?.state ?: "",
            // Nang luong (kWh) tung node — port iOS commit 46c365f.
            pvKwh = pvToday,
            gridKwh = v("sensor.aptomat_tong_daily"),
            homeKwh = homeDaily,
            battChgKwh = battChargeKwh,
            battDisKwh = v("sensor.solis_s6_eh1p_today_battery_discharge_energy_2"),
        )

        val tiers = listOf(
            EnergyTier("Tầng 1", cb1), EnergyTier("Tầng 2", cb2), EnergyTier("Tầng 3", cb3),
        )
        // v122: dong/ap/gioi han cung tu ESP (tong 4 pack) thay sensor
        // Solis battery_voltage/limitation_bms.
        val battery = BatteryInfo(
            soc = soc,
            powerW = battW,
            currentA = batt.currentA ?: 0.0,
            voltageV = batt.voltageV ?: 0.0,
            chargeLimitA = batt.chargeLimitA ?: 0.0,
            dischargeLimitA = batt.dischargeLimitA ?: 0.0,
            state = batt.state,
        )

        val (powerDevices, energyDevices) = buildDevices(entities, registry, rate)
        val donut = donutFor(energyDevices)
        val lowBatteries = entities.values
            .filter { e ->
                e.id.endsWith("_battery") &&
                    !e.id.contains("solis") && !e.id.contains("xiaomi") && !e.id.contains("daisy") &&
                    (e.numericState ?: 100.0) < 70.0
            }
            .map { e ->
                LowBatteryDevice(
                    e.friendly().replace("Battery", "").trim(),
                    e.numericState ?: 0.0,
                )
            }
            .sortedBy { it.pct }

        // Trang thai cac entity dieu khien (cho Energy Insights + Insight popup).
        // Chi lay domain dieu khien duoc de map nhe (khong map ~1600 entity).
        val toggleStates = entities.values
            .filter { e ->
                val d = e.id.substringBefore('.')
                d == "light" || d == "switch" || d == "fan" ||
                    d == "climate" || d == "cover" || d == "lock"
            }
            .associate { e ->
                val on = if (e.id.startsWith("climate.")) {
                    // Climate: active khi khac off/unavailable/unknown (cool/heat/auto...)
                    e.state !in setOf("off", "unavailable", "unknown", "")
                } else e.state == "on"
                e.id to EntityToggleState(
                    entityId = e.id,
                    label = e.friendly(),
                    isOn = on,
                    onMinutes = if (on) e.minutesAgo() else null,
                )
            }

        // (Batch C, GAP-01 — port iOS EnergyWaterTab) Nhom nuoc RO, ID that
        // tren HA .22 (xem comment o WaterUiState). Loi 4-5 khong co du lieu
        // nen khong dua vao state, giong iOS.
        val water = WaterUiState(
            tempC = v("sensor.r_ro_m_01_2"),
            todayLiters = v("sensor.r_ro_m_01_4"),
            tds = v("sensor.r_ro_m_01"),
            filterPct = v("sensor.r_ro_m_01_7"),
            filterLiters = v("sensor.r_ro_m_01_8"),
            pumpOn = entities["binary_sensor.r_ro_m_01"]?.state == "on",
            waterInOn = entities["binary_sensor.r_ro_m_01_2"]?.state == "on",
            waterUseOn = entities["binary_sensor.r_ro_m_01_3"]?.state == "on",
            filterMinutesAgo = entities["sensor.r_ro_m_01_7"]?.minutesAgo(),
            pumpMinutesAgo = entities["binary_sensor.r_ro_m_01"]?.minutesAgo(),
            waterInMinutesAgo = entities["binary_sensor.r_ro_m_01_2"]?.minutesAgo(),
            waterUseMinutesAgo = entities["binary_sensor.r_ro_m_01_3"]?.minutesAgo(),
        )

        return _state.value.copy(
            water = water,
            todayKwh = homeDaily,
            // kWh hom nay LIVE tu sensor.energy_home_daily cho the "Su dung"
            // (port iOS EnergyConsumeTab.swift:84; sensor da watched — xem
            // AppHomeRepository, khong can them). Khac todayKwh (da switch
            // theo luoi o tren): gia tri nay dung nguyen sensor goc nhu iOS.
            homeDailyLiveKwh = v("sensor.energy_home_daily"),
            cost = cost,
            powerRows = powerRows,
            flow = flow,
            tiers = tiers,
            loadTotalKw = consKw,
            battery = battery,
            chargeControls = buildControls(entities, chargeControlSpecs),
            dischargeControls = buildControls(entities, dischargeControlSpecs),
            energyDevices = energyDevices,
            powerDevices = powerDevices,
            donut = donut.first,
            donutTotalKwh = donut.second,
            lowBatteries = lowBatteries,
            toggleStates = toggleStates,
        )
    }

    private suspend fun loadWeek() {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val dayMs = 86_400_000L
        val labels = arrayOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        val days = (6 downTo 1).map { ago ->
            val date = today.minusDays(ago.toLong())
            val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
            // Khong cache gia tri 0 (co the do fetch loi) — port iOS 77475ea:
            // neu toan 0 thi lan sau fetch lai thay vi dung cache cu.
            val v = weekCache[start] ?: run {
                val fetched = runCatching {
                    HistoryFetcher.fetchRange("sensor.energy_home_daily", start, start + dayMs)
                        .maxOfOrNull { it.value } ?: 0.0
                }.getOrDefault(0.0)
                if (fetched > 0) weekCache[start] = fetched
                fetched
            }
            EnergyWeekPoint(labels[date.dayOfWeek.value - 1], v)
        } + EnergyWeekPoint(
            // Cot hom nay cung dung nhan thu (T2..CN) nhu cac ngay khac (2026-09-30).
            labels[today.dayOfWeek.value - 1],
            withContext(Dispatchers.Main) {
                ha.entities.value["sensor.energy_home_daily"]?.numericState ?: 0.0
            },
            isToday = true,
        )
        _state.value = _state.value.copy(week = days)
    }

    /**
     * Bieu do tuan nuoc (Batch C, GAP-01 — port iOS loadWaterWeekMax):
     * sensor.r_ro_m_01_4 reset hang ngay nen gia tri cot = MAX trong ngay.
     * iOS goi 1 batch fetchHistoryBatch 7 ngay roi chia theo ngay; Android
     * hoi TUNG NGAY MOT qua fetchRange (cung cach loadWeek, theo bai hoc
     * trong HistoryFetcher: 1 query 168h de timeout tren HA yeu) — ngu
     * nghia ket qua giong het: max cua moi ngay lich, nhan T2..T7/CN giong
     * loadWeek (Mon=1 -> T2 ... Sun=7 -> CN, khop cach iOS danh nhan
     * weekday 1=CN, con lai T<weekday>). Cot hom nay cung lay max lich su
     * nhu iOS (khong lay live state nhu loadWeek cua tab Dien) — bo dem
     * don dieu trong ngay nen max lich su ~ gia tri live; so lit live van
     * hien o headline cua the Su dung.
     * Khong cache (khac loadWeek): cot nuoc doi lien tuc trong ngay, cache
     * theo ngay se giu gia tri cu toi het ngay.
     */
    private suspend fun loadWaterWeek() {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val dayMs = 86_400_000L
        val labels = arrayOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        val days = (6 downTo 0).map { ago ->
            val date = today.minusDays(ago.toLong())
            val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val maxV = runCatching {
                HistoryFetcher.fetchRange("sensor.r_ro_m_01_4", start, start + dayMs)
                    .maxOfOrNull { it.value } ?: 0.0
            }.getOrDefault(0.0)
            EnergyWeekPoint(labels[date.dayOfWeek.value - 1], maxV, isToday = ago == 0)
        }
        _state.value = _state.value.copy(waterWeek = days)
    }

    // ---------- device list (port DeviceFilterList) ----------

    private fun buildDevices(
        entities: Map<String, LegacyEntity>,
        registry: Map<String, com.smarthome.hume.core.ha.RegistryEntry>,
        rate: Double,
    ): Pair<List<EnergyDevice>, List<EnergyDevice>> {
        // (GAP-25 — port iOS discoverDevices, EnergyConsumeTab+Cards.swift:54-124)
        // Duyet toan bo entityCache, khong label/registry: moi sensor.*_power
        // tru powerNoise. Bo cong label "New" + filter
        // hiddenBy/disabledBy/entityCategory + distinctBy deviceId.
        val candidates: List<LegacyEntity> = entities.values
            .filter { e ->
                e.id.startsWith("sensor.") && e.id.endsWith("_power") &&
                    powerNoise.none { e.id.contains(it) } &&
                    // (Viec 4 — xoa Powerwall khoi list cong suat/nang luong/donut)
                    // powerNoise cu chi chan "solis"/"battery" nen sensor he pin/
                    // bien tan co id chua "powerwall"/"bms"/... van lot vao day
                    // (vd sensor.powerwall_bms_*_power hoac sensor dan xuat
                    // *_power cua he pin). Chan o nguon candidates thi ca
                    // powerDevices, energyDevices va donut (lay tu energyDevices)
                    // deu sach Powerwall.
                    !e.isBatterySystemSensor()
            }

        val prefixLookup = entities.keys.mapNotNull { id ->
            val i = id.indexOf("_daily_energy_")
            if (i > 0) id.substring(0, i) to id else null
        }.toMap()

        // (2026-10-22, E5 — port iOS 87ceb3d/45a6205) Map friendly_name ->
        // energy sensor (device_class=energy), khong phan biet hoa/thuong.
        // Match theo ten ben hon theo prefix id vi naming khong nhat quan
        // (vd power "o_cam_may_giat" vs energy "o_cam_phong_giat" cung ten
        // "May giat") — thieu map nay thi thiet bi lech prefix mat kWh.
        val energyByName = HashMap<String, String>()
        entities.values.forEach { e ->
            if (e.id.startsWith("sensor.") && e.isEnergySensor()) {
                val name = e.friendly().trim().lowercase()
                if (name.isNotEmpty() && !energyByName.containsKey(name)) {
                    energyByName[name] = e.id
                }
            }
        }

        fun agoText(e: LegacyEntity): String {
            val m = e.minutesAgo()
            return when {
                m == null -> "Giám sát"
                m < 1 -> "Vừa xong"
                m < 60 -> "$m phút trước"
                else -> "${m / 60} giờ trước"
            }
        }

        // (Batch A, GAP-06 — port iOS EnergyConsumeTab+Cards discoverDevices)
        // Khu trung CA 2 list theo friendly_name (khong phan biet hoa/thuong),
        // giu cai co WATTS cao nhat — ap dung truoc khi take() de 2 thiet bi
        // cung ten khong chiem 2 slot top 5 o che do Cong suat. Che do Nang
        // luong truoc day giu max kWh, nay doi sang max watts cho nhat quan
        // voi iOS (gia tri hien thi van la kWh, chi tieu chi chon thay doi);
        // watts lay tu sensor goc cua candidate (0 neu khong do duoc;
        // candidate von la sensor nang luong thi lay so raw lam tieu chi phu).
        val powerDevices = candidates
            .filter { it.isPowerSensor() }
            .mapNotNull { e ->
                val w = e.watts() ?: return@mapNotNull null
                if (w <= 0) return@mapNotNull null
                EnergyDevice(e.id, e.friendly(), w, "W", agoText(e))
            }
            .distinctBy { it.id }
            .groupBy { it.name.trim().lowercase() }
            .values.mapNotNull { group -> group.maxByOrNull { it.value } }
            .sortedByDescending { it.value }
            .take(POWER_TOP_COUNT)

        val energyDevices = candidates.mapNotNull { e ->
            val target = if (e.isEnergySensor()) {
                e
            } else {
                // Uu tien: explicit -> friendly_name (E5) -> prefix id (cu).
                val energyId = explicitEnergyMap[e.id]
                    ?: energyByName[e.friendly().trim().lowercase()]
                    ?: prefixLookup[e.id.removeSuffix("_power")]
                    ?: return@mapNotNull null
                entities[energyId] ?: return@mapNotNull null
            }
            // (Viec 4) Chong lot qua sensor nang luong dich: candidate trung
            // tinh co the map (qua energyByName/prefixLookup) sang sensor nang
            // luong cua he pin/bien tan (vd sensor nang luong Powerwall) thi
            // kWh pin van lot vao energyDevices -> donut. Bo khi dich thuoc
            // he pin/bien tan (powerNoise cu "solis"/"battery"/... hoac
            // isBatterySystemSensor "powerwall"/"bms"/...).
            if (powerNoise.any { target.id.contains(it) } || target.isBatterySystemSensor()) {
                return@mapNotNull null
            }
            val kwh = target.kwh() ?: return@mapNotNull null
            if (kwh <= 0) return@mapNotNull null
            EnergyDevice(
                target.id, e.friendly(), kwh, "kWh", "Hôm nay",
                (kwh * rate).roundToLong(),
            ) to (e.watts() ?: 0.0)
        }
            .distinctBy { it.first.id }
            .groupBy { it.first.name.trim().lowercase() }
            .values.mapNotNull { group -> group.maxByOrNull { it.second }?.first }
            .sortedByDescending { it.value }

        return powerDevices to energyDevices
    }

    private fun buildDonut(energyDevices: List<EnergyDevice>): Pair<List<EnergyDonutSlice>, Double> {
        if (energyDevices.isEmpty()) return emptyList<EnergyDonutSlice>() to 0.0
        val total = energyDevices.sumOf { it.value }.coerceAtLeast(0.01)
        val top = energyDevices.take(3).map {
            EnergyDonutSlice(it.name, it.value, it.value / total)
        }
        val rest = energyDevices.drop(3).sumOf { it.value }
        val slices = if (rest > 0.005) {
            top + EnergyDonutSlice("Khác", rest, rest / total)
        } else top
        return slices to total
    }

    /**
     * (v81) Donut doc qua duong co policy — port iOS v81 "Donut sang
     * GroupEntityReader" (bo doc thang cache khong throttle). Android
     * khong doc thang map tho nhu iOS cu (donut da di qua combine cua
     * repo), nhung combine chay tren MOI emission nen buildDonut van
     * chay lai vo toi — gate o day:
     *   1. distinct: signature (id + kWh) khong doi -> tra slice cu,
     *      khong build lai (tuong duong entityEquals state+attributes
     *      tren input donut).
     *   2. throttle: input doi nhung chua het nhip tang cua input cham
     *      nhat (max throttleMsFor tren cac id — input donut la sensor
     *      kWh ngay nen thuong la T3 60s) -> tra slice cu; gia tri moi
     *      khong mat (signature chua cap nhat) nen emission ke tiep sau
     *      khi het nhip se rebuild.
     * buildState van chay tren moi emission (cac truong khac chua tach
     * selector — ENTITY-STORE §2.8 buoc 3); chi phan donut la duoc gate.
     */
    private fun donutFor(energyDevices: List<EnergyDevice>): Pair<List<EnergyDonutSlice>, Double> {
        val signature = energyDevices.map { it.id to it.value }
        if (signature == lastDonutSignature) {
            return lastDonutSlices to lastDonutTotalKwh
        }
        val nowMs = System.currentTimeMillis()
        val throttleMs = energyDevices.maxOfOrNull { UpdatePolicy.throttleMsFor(it.id) } ?: 0L
        if (lastDonutRebuildMs != 0L && nowMs - lastDonutRebuildMs < throttleMs) {
            return lastDonutSlices to lastDonutTotalKwh
        }
        val (slices, total) = buildDonut(energyDevices)
        lastDonutSignature = signature
        lastDonutSlices = slices
        lastDonutTotalKwh = total
        lastDonutRebuildMs = nowMs
        return slices to total
    }

    // ---------- battery controls ----------

    private fun buildControls(
        entities: Map<String, LegacyEntity>,
        specs: List<Triple<String, String, BatteryControlKind>>,
    ): List<BatteryControl> = specs.mapNotNull { (id, name, kind) ->
        val e = entities[id] ?: return@mapNotNull null
        val state = e.state
        if (state == "unavailable" || state == "unknown") return@mapNotNull null
        BatteryControl(
            entityId = id,
            name = name,
            kind = kind,
            state = state,
            unit = e.unitOfMeasurement().orEmpty(),
            isOn = e.isOn,
        )
    }

    companion object {
        private const val POWER_TOP_COUNT = 5

        private val chargeControlSpecs = listOf(
            Triple("switch.allow_grid_to_charge_the_battery_2", "Bật/Tắt sạc AC", BatteryControlKind.Switch),
            Triple("number.solis_s6_eh1p_battery_max_charge_current_2", "Sạc DC", BatteryControlKind.Number),
            Triple("number.solis_s6_eh1p_grid_time_of_use_charge_battery_current_slot_1_2", "Sạc AC", BatteryControlKind.Number),
            Triple("number.solis_s6_eh1p_grid_time_of_use_charge_cut_off_soc_slot_1_2", "SOC kết thúc", BatteryControlKind.Number),
            Triple("switch.grid_time_of_use_charging_period_1_2", "Theo thời gian", BatteryControlKind.Switch),
            Triple("time.solis_s6_eh1p_grid_time_of_use_charge_start_slot_1_2", "Giờ bắt đầu", BatteryControlKind.Time),
            Triple("time.solis_s6_eh1p_grid_time_of_use_charge_end_slot_1_2", "Giờ kết thúc", BatteryControlKind.Time),
            Triple("number.solis_s6_eh1p_force_charge_soc_2", "Sạc bắt buộc", BatteryControlKind.Number),
            Triple(HumeConfig.BACKUP_SOC, "Pin dự trữ", BatteryControlKind.Number),
        )
        private val dischargeControlSpecs = listOf(
            Triple("number.solis_s6_eh1p_battery_max_discharge_current_2", "Xả DC", BatteryControlKind.Number),
            Triple("number.solis_s6_eh1p_off_grid_overdischarge_soc_2", "Xả mất lưới", BatteryControlKind.Number),
            Triple("number.solis_s6_eh1p_overdischarge_soc_2", "Xả quá ngưỡng", BatteryControlKind.Number),
        )

        private val powerNoise = listOf(
            "solis", "battery", "soc", "soh", "dod", "alarm", "zigbee", "hourly", "monthly",
            "daily_cooling_energy", "daily_heating_energy", "aptomat", "cooling", "heating",
            "home_power", "grid_power", "cong_suat",
        )
        private val explicitEnergyMap = mapOf(
            "sensor.air_condition_current_extrapolated_power" to "sensor.air_condition_daily_energy_ac",
            "sensor.dieu_hoa_power" to "sensor.dieu_hoa_power_energy",
        )
    }
}

// ---------- legacy entity helpers (port tu EnergyExtraCards) ----------

private fun LegacyEntity.attr(key: String): String? =
    (attributes[key] as? kotlinx.serialization.json.JsonPrimitive)?.content

private fun LegacyEntity.friendly(): String =
    attr("friendly_name") ?: id.substringAfter('.').replace('_', ' ')

private fun LegacyEntity.deviceClass(): String? = attr("device_class")

private fun LegacyEntity.unitOfMeasurement(): String? = attr("unit_of_measurement")

private fun LegacyEntity.unitRaw(): String? = unitOfMeasurement()?.trim()

// (Viec 4 — xoa Powerwall khoi list cong suat/nang luong/donut) Nhan dien
// sensor thuoc he pin/bien tan Powerwall/Solis:
// - id: sensor.powerwall_bms_{master,pack_1,pack_3,pack_4}_* (ESP32 BMS, 4
//   pack — port PowerwallLiveData.entityIds / AppHomeRepository
//   POWERWALL_ENTITY_IDS, 205 entity; pack 2 la slot trong, khong co) va
//   sensor dan xuat *_power cua he pin/bien tan co id chua "powerwall",
//   "bms", "pylontech" (giao tiep Pylontech cua master) hoac "inverter".
//   Sensor Solis sensor.solis_s6_eh1p_battery_power_2 va
//   sensor.battery_power_flow (HumeConfig.BATTERY_POWER) da bi powerNoise
//   chan boi "solis"/"battery" nen khong can lap lai o day.
// - friendly_name: bat truong hop id trung tinh nhung ten hien thi la
//   "Powerwall..." (ten nay la cai user thay trong list).
// Chi khop cac tu khoa he pin/bien tan nen khong cham thiet bi thuong
// (dieu_hoa/air_condition, o_cam_may_giat, o_cam_tu_lanh, den...).
private fun LegacyEntity.isBatterySystemSensor(): Boolean {
    val lowerId = id.lowercase()
    if (lowerId.contains("powerwall") || lowerId.contains("bms") ||
        lowerId.contains("pylontech") || lowerId.contains("inverter")
    ) return true
    return friendly().contains("powerwall", ignoreCase = true)
}

// (GAP-25 — port iOS discoverDevices) iOS khong match theo unit/device_class
// cho power: moi sensor.*_power deu la candidate, doi don vi bang toWatts
// (watts()). Chi giu check id de ham van dung duoc doc lap.
private fun LegacyEntity.isPowerSensor(): Boolean =
    id.startsWith("sensor.") && id.endsWith("_power")

// (GAP-25) iOS energyByName chi map device_class == "energy" (khong match
// theo unit Wh/kWh/MWh).
private fun LegacyEntity.isEnergySensor(): Boolean =
    deviceClass() == "energy"

private fun LegacyEntity.watts(): Double? {
    val raw = numericState ?: return null
    return when (unitRaw()) {
        "kW" -> raw * 1000.0
        "MW" -> raw * 1_000_000.0
        "mW" -> raw / 1000.0
        else -> raw
    }
}

private fun LegacyEntity.kwh(): Double? {
    val raw = numericState ?: return null
    return when (unitRaw()) {
        "Wh" -> raw / 1000.0
        "MWh" -> raw * 1000.0
        else -> raw
    }
}
