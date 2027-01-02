package com.smarthome.hume.data

import com.smarthome.hume.core.data.HomeRepository
import com.smarthome.hume.core.ha.HaEndpointMode
import com.smarthome.hume.core.ha.HistoryFetcher
import com.smarthome.hume.core.ha.HomeAssistantRepository
import com.smarthome.hume.core.ha.TempAlertConfig
import com.smarthome.hume.core.model.HumeTab
import com.smarthome.hume.core.model.AlarmUi
import com.smarthome.hume.core.model.BatteryUi
import com.smarthome.hume.core.model.ClimateUi
import com.smarthome.hume.core.model.ConnectionState
import com.smarthome.hume.core.model.DeviceKind
import com.smarthome.hume.core.model.DeviceUi
import com.smarthome.hume.core.model.HomeEntity as LegacyEntity
import com.smarthome.hume.core.model.HomeNotification
import com.smarthome.hume.core.model.HomeUiState
import com.smarthome.hume.core.model.HumeConfig
import com.smarthome.hume.core.model.RoomBubbleConfig
import com.smarthome.hume.core.model.RoomUi
import com.smarthome.hume.core.model.SolarDay
import com.smarthome.hume.core.model.cameraKeyForSensor
import com.smarthome.hume.core.model.FRIGATE_CAMERA_KEYS
import com.smarthome.hume.core.model.cameraNameVi
import com.smarthome.hume.core.model.frigateLabelVi
import com.smarthome.hume.feature.energy.EnergyWatchedIds
import com.smarthome.hume.feature.energy.HomeBatteryWatchedIds
import com.smarthome.hume.feature.energy.powerwall.PowerwallLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.roundToInt
import java.time.LocalDate
import java.time.ZoneId

/**
 * Adapter: map HomeAssistantRepository cu (app module) sang HomeUiState moi.
 * Giu nguyen toan bo logic HA/WiFi hien tai; UI moi chi doc HomeRepository.
 */
class AppHomeRepository(
    private val ha: HomeAssistantRepository,
    private val scope: CoroutineScope,
    appContext: android.content.Context,
) : HomeRepository {

    private val _homeState = MutableStateFlow(HomeUiState())
    override val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    /** (Batch D, GAP-07) Trang thai tho HA cho the mo rong trong phong. */
    override val entityStates: StateFlow<Map<String, LegacyEntity>> = ha.entities

    /**
     * Room configs dong (port iOS RoomStore).
     * Cho RoomStore seed/load persisted data; Home does not invent fallback rooms.
     * goi setRoomConfigs() de cap nhat.
     */
    private val _roomConfigs = MutableStateFlow<List<com.smarthome.hume.core.model.RoomBubbleConfig>>(
        emptyList()
    )
    val roomConfigs: StateFlow<List<com.smarthome.hume.core.model.RoomBubbleConfig>> = _roomConfigs.asStateFlow()

    /** Cap nhat room configs tu RoomStore (goi khi roomsFlow thay doi). */
    fun setRoomConfigs(configs: List<com.smarthome.hume.core.model.RoomBubbleConfig>) {
        _roomConfigs.value = configs
    }

    private val weekCache = mutableMapOf<Long, Double>()
    private val snapshots = com.smarthome.hume.core.storage.DailySnapshotStore.get(appContext)

    companion object {
        /** Event Frigate trong N phut moi duoc tong hop thanh goi y (khong co PIR). */
        private const val FRIGATE_SUGGEST_MIN = 5
    }
    private val settingsStore = com.smarthome.hume.core.storage.SettingsStore(appContext)
    private val frigateStore = com.smarthome.hume.core.frigate.FrigateStore.get(appContext)
    /** Lan cuoi goi Frigate lay nhan doi tuong (tranh spam moi lan entity doi). */
    private var motionFetchAt = 0L
    private var motionFetchIds: Set<String> = emptySet()
    /** Goi y tong hop tu trigger Frigate truc tiep (khong qua PIR). */
    private var frigateMotions: List<HomeNotification> = emptyList()

    // (Fix crash khoi dong 18/11) CAC FIELD DUOI DAY BAT BUOC KHAI BAO
    // TRUOC init: scope la Dispatchers.Main.immediate nen scope.launch
    // trong init chay DONG BO ngay trong constructor, combine(ha.entities,
    // ...) emit ngay vi StateFlow da co gia tri -> updateWatched /
    // buildWatchedSet / buildState chay truoc khi trinh khoi tao cua field
    // khai bao sau init kip chay. Field non-null (Set/Boolean) khi do con
    // null -> NPE o Set.contains / unboxing (crash 09:24-09:27 18/11).
    /** Dang ky realtime cho cac entity dashboard dang hien (2026-09-30). */
    private var lastWatched: Set<String> = emptySet()

    /**
     * (v81 muc 2) Trang thai scope cua watched set — M3ERootScreen ghi
     * tab/Powerwall vao HomeAssistantRepository, MainActivity ghi
     * background; combine o init collect ve day roi goi rebuildWatched().
     */
    private var activeTab: HumeTab = HumeTab.Home
    private var powerwallOpen: Boolean = false
    private var backgrounded: Boolean = false

    /**
     * (v81 muc 4) 5 sensor thua — CHI bo khoi watched set app, KHONG xoa
     * entity tren HA. battery_time_to_full_2 bao ao (iOS bo fallback o
     * v70), thoi_gian_pin_con_lai khong phai duration, 3
     * may_giat_washer_* chet (tren Android khong co cho nao watch chung
     * — chi chan de phong duong dong keo vao lai). Loc o cho duy nhat
     * nay (updateWatched) nen ca duong dong (room config / discovery)
     * cung khong dua chung vao watched duoc. Duong watchEntity cua
     * TempAlertWatcher chi watch cam bien nhiet/do am nen khong vuong.
     * GIU 2 flag BMS py_protection_flags / py_alarm_flags (tin hieu an
     * toan Pylontech frame 0x359, live = 0) — chung nam trong
     * PowerwallLiveData.entityIds, khong co trong danh sach nay.
     */
    private val excessSensorIds: Set<String> = setOf(
        "sensor.battery_time_to_full_2",
        "sensor.thoi_gian_pin_con_lai",
        "sensor.may_giat_washer_completion_time",
        "sensor.may_giat_washer_job_state",
        "sensor.may_giat_washer_machine_state",
    )

    /** (N-03, v70) Dong BMS lam muot (EMA, alpha 0.2) + mau dong cuoi cho
     * cong thuc thoi gian pin — port iOS CurrentEMA (HomeBatteryCard giu
     * @State battEMA, cap nhat qua onChange(of: bmsCurr)). buildState
     * (goi dong bo tu combine trong init) doc/ghi 2 bien nay nen cung
     * phai khoi tao truoc init (du nullable nen doc null van an toan,
     * chuyen len day de khoi phu thuoc thu tu khoi tao). */
    private var battCurrentEma: Double? = null
    private var lastBmsCurr: Double? = null

    // Huong sac/xa/nghi: v122 bo debounce 30s cua nguon Solis cu —
    // BatteryStateStore (ESP) giu nhan toi thieu 3s, buildState chi
    // doc snapshot.state. Khong con field debounce o day.

    // Dung state ngoai UI thread (2027-01-02, dao lop state): appScope
    // la Main.immediate nen truoc day moi tick entity buildState +
    // enrich + updateWatched chay tren UI thread, tranh frame voi
    // animation. limitedParallelism(1) giu thu tu tuan tu cho cac
    // field dung chung (EMA pin, lastWatched, activeTab...)
    // nhu khi chay Main, chi doi thread.
    private val buildDispatcher = Dispatchers.Default.limitedParallelism(1)

    init {
        scope.launch(buildDispatcher) {
            // v122: them nhan pin ESP (da giu nhip 3s) lam nguon kich
            // rebuild — timer giu nhan het nhip thi state lat ma
            // khong co event entity nao ve, the pin van phai doi
            // pill dung luc. distinctUntilChanged: so lieu ESP tick
            // da rebuild qua ha.entities (REALTIME T0), khong build
            // trung.
            combine(
                ha.entities,
                ha.connected,
                _roomConfigs,
                BatteryStateStore.snapshot.map { it.state }.distinctUntilChanged(),
            ) { e, c, _, _ -> e to c }
                .collect { (entities, connected) ->
                    val connState = when {
                        connected -> ConnectionState.Connected
                        ha.isConnecting() -> ConnectionState.Connecting
                        else -> ConnectionState.Disconnected
                    }
                    val newState = buildState(entities, connected, connState)
                    _homeState.value = enrichMotionObjects(newState, connected)
                    // Realtime (2026-09-30): dang ky watched entities cho dashboard M3E
                    // (truoc day chi ViewModel cu goi setWatchedEntities, dashboard moi
                    // khong goi -> sensor roi vao bucket ONE_DAY, khong realtime).
                    updateWatched(newState)
                }
        }
        // (v81 muc 2) Doi tab / mo Powerwall / xuong background -> rebuild
        // watched set tu state hien tai (khong doi entities). Combine nay
        // chay doc lap voi combine entities o tren: tab doi khi khong co
        // event HA nao ve van phai cat watched ngay.
        scope.launch(buildDispatcher) {
            combine(ha.activeTab, ha.powerwallOpen, ha.backgrounded) { tab, pw, bg ->
                Triple(tab, pw, bg)
            }.collect { (tab, pw, bg) ->
                activeTab = tab
                powerwallOpen = pw
                backgrounded = bg
                rebuildWatched()
            }
        }
        scope.launch {
            ha.connected.collectLatest { connected ->
                if (!connected) return@collectLatest
                refreshSolarWeek()
                while (isActive) {
                    delay(300_000L)
                    if (ha.connected.value) refreshSolarWeek()
                }
            }
        }
    }

    // ---------- actions ----------

    /**
     * Den trong config phong dong — dem bong den CHI dung danh sach
     * nay, khong dung light.* (2026-09-30, user yeu cau). Loai group entity
     * (vd: light.all_light, group phong ngu) de khong dem trung.
     */
    private val configuredLightIds: Set<String> get() =
        _roomConfigs.value
            .flatMap { it.devices }
            .map { it.entity }
            .filter { it.startsWith("light.") }
            .toSet()

    /** True neu entity la group (co attribute entity_id chua list member). */
    private fun isGroup(e: LegacyEntity): Boolean {
        val ids = e.attributes["entity_id"] as? kotlinx.serialization.json.JsonArray
        return ids != null && ids.isNotEmpty()
    }

    /** Rebuild watched set tu state hien tai (goi khi tab/Powerwall/background doi). */
    private fun rebuildWatched() = updateWatched(_homeState.value)

    /**
     * (v81 muc 2) Watched set theo tab — port iOS rebuildWatchedSet §7:
     * watched = alwaysOn ∪ tab dang mo (+ Powerwall khi mo); background
     * thu ve critical-only. Chi goi ha.setWatchedEntities khi set doi
     * (guard lastWatched, nhu cu). Entity moi them seed ngay tu cache,
     * entity bi bo roi khoi entities — co che do nam trong
     * HomeAssistantRepository.setWatchedEntities.
     */
    private fun updateWatched(s: HomeUiState) {
        // (v81 muc 4) Chan 5 sensor thua o cho duy nhat nay (xem
        // excessSensorIds) — ke ca khi room config / discovery keo chung vao.
        val ids = buildWatchedSet(s).filterNot { it in excessSensorIds }.toSet()
        if (ids != lastWatched) {
            lastWatched = ids
            ha.setWatchedEntities(ids)
        }
        // (2026-09-30) Khong pin bucket tay o day nua: luat telemetry thong nhat
        // nam trong HomeAssistantRepository.bucketFor (sensor.* -> TEN_SECONDS,
        // discrete -> REALTIME), ap dung cho moi man hinh.
    }

    /** Ghep watched set tu cac scope (xem buildAlwaysOnIds/buildEnergyIds). */
    private fun buildWatchedSet(s: HomeUiState): Set<String> {
        val alwaysOn = buildAlwaysOnIds(s)
        // v122: entity ESP pin LUON watched realtime T0, ke ca
        // background critical-only — BatteryStateStore la nguon
        // trang thai pin chung toan app, cat watched la nhan
        // sac/xa/nghi dong bang. (Bucket REALTIME + tier T0 da co
        // san qua UpdatePolicy.isBatteryRealtime: prefix
        // sensor.powerwall_bms_.)
        if (backgrounded) {
            return buildCriticalOnlyIds(alwaysOn) + BatteryStateStore.WATCHED_IDS
        }
        val ids = HashSet(alwaysOn)
        if (activeTab == HumeTab.Energy) ids.addAll(buildEnergyIds())
        if (powerwallOpen) ids.addAll(PowerwallLiveData.entityIds)
        return ids
    }

    /**
     * Always-on (iOS §7.1): phong (dong) + the pin Home + rua bat + bom
     * + TempAlert + an ninh (binary_sensor = critical) + "mo coi" tu
     * cache. Tab nao cung can, ke ca khi background (truoc khi loc
     * critical-only).
     */
    private fun buildAlwaysOnIds(s: HomeUiState): Set<String> {
        val ids = HashSet<String>()
        // Tat ca thiet bi tren UI (config phong + climate) — bao gom sensor dien.
        s.searchDevices.forEach { ids.add(it.entityId) }
        s.lightsOn.forEach { ids.add(it.entityId) }
        _roomConfigs.value.forEach { room ->
            room.tempEntity?.takeIf { it.isNotBlank() }?.let(ids::add)
            room.humidityEntity?.takeIf { it.isNotBlank() }?.let(ids::add)
            room.devices.forEach { ids.add(it.entity) }
        }
        // Sensor cong suat cua o cam/cong tac co do cong suat: UI hien "· X W"
        // khi bat. Khong watch -> roi bucket ONE_DAY, WS giam toi 24h -> powerW
        // null/stale mai (bug 2026-09-30: cong tac nong lanh khong hien cong suat).
        _roomConfigs.value
            .flatMap { it.devices }
            .mapNotNull { it.powerEntity }
            .forEach { ids.add(it) }
        s.alarm?.let { ids.add(it.entityId) }
        // The pin Home (39 id, chu so huu: HomeBatteryWatchedIds — 31
        // time-calc + 8 Solis: PV + pin + limit hieu dung + 2 id doc
        // chung voi tab Energy (chieu sac/xa + trang thai inverter).
        // Cong thuc thoi gian sac/xa doc BMS truc tiep (31 time-calc),
        // khong dung sensor thoi gian Solis (da bo fallback o v70).
        // (2026-10-22) Bo sensor.grid_status cu khoi watched: gridOn doc
        // truc tiep status_string_3 (port iOS d8df5d3), khong con noi nao
        // dung grid_status nua. Trang thai inverter Solis — bao mat dien
        // phai realtime (port iOS 65fe551).
        ids.addAll(HomeBatteryWatchedIds.all)
        // v122: toan bo entity ESP cua BatteryStateStore (he + 4
        // pack soc/dong/ap/gioi han) luon watched realtime T0 o moi
        // tab — nguon SOC/cong suat/trang thai pin chung toan app.
        ids.addAll(BatteryStateStore.WATCHED_IDS)
        // Nguong ep xa khi mat dien, BAN SENSOR (port iOS f251d8e):
        // buildState doc sensor.solis_s6_eh1p_overdischarge_soc_2 lam
        // limit hieu dung khi mat dien. KHAC voi ban NUMBER cung ten
        // (HomeBatteryWatchedIds.OVERDISCHARGE_SOC, dieu khien xa) —
        // ban sensor KHONG co trong HomeBatteryWatchedIds.all (worker
        // grab-bag chi giu ban number) nen them tay o day, keo khong
        // roi bucket ONE_DAY dung luc mat dien.
        ids.add("sensor.solis_s6_eh1p_overdischarge_soc_2")
        // (Batch D, GAP-08 — port iOS RoomExpandedCards/DishwasherLiveManager)
        // Nhom may rua bat Texgio: khong watch -> roi bucket ONE_DAY, the
        // mo rong stale (trang thai/giai doan/con lai/nhiet do/chuong trinh
        // + switch/tang cuong/number nuoc mem/hen gio).
        ids.add("sensor.texgio_tgfpcm795b_g_trang_thai") // DP 7
        ids.add("sensor.texgio_tgfpcm795b_g_giai_doan_rua") // DP 10
        ids.add("sensor.texgio_tgfpcm795b_g_thoi_gian_con_lai") // DP 9
        ids.add("sensor.texgio_tgfpcm795b_g_nhiet_do") // DP 11
        ids.add("sensor.texgio_tgfpcm795b_g_chuong_trinh") // DP 6
        ids.add("switch.texgio_tgfpcm795b_g_may_rua_bat") // DP 1
        ids.add("switch.texgio_tgfpcm795b_g_bat_dau") // DP 2
        ids.add("switch.texgio_tgfpcm795b_g_hoi_nuoc") // DP 108
        ids.add("switch.texgio_tgfpcm795b_g_chong_dia") // DP 102
        ids.add("switch.texgio_tgfpcm795b_g_khoa_tre_em") // DP 101
        ids.add("number.texgio_tgfpcm795b_g_hen_gio") // DP 8
        ids.add("number.texgio_tgfpcm795b_g_nuoc_mem") // DP 106
        // Bom may loc Rice Home: binary_sensor da watch se vao REALTIME
        // theo bucketFor (khong phai sensor.* nen khong roi nhom 10s);
        // khong watch -> roi bucket ONE_DAY, tab Nuoc khong thay doi kip thoi.
        ids.add("binary_sensor.r_ro_m_01")
        // TempAlert (port iOS rebuildWatchedSet §1e): cam bien nhiet do dang
        // theo doi + do am tuong ung. TempAlertWatcher.watchEntity cung
        // them, nhung watched set rebuild theo tab nen phai co san o day
        // keo khong bi cat khi doi tab.
        ha.tempAlertSensorId.takeIf { it.isNotBlank() }?.let { ids.add(it) }
        TempAlertConfig.humiditySensorFor(ha.tempAlertSensorId)
            .takeIf { it.isNotBlank() }?.let { ids.add(it) }
        // An ninh: sensor cua/chuyen dong/khoi/nuoc.
        // LECH VOI BRIEF (ghi ro de khoi sua nham): brief noi "entity An
        // ninh chi watch khi tab An ninh mo" — nhung ca 14 id nay deu la
        // binary_sensor.* = critical (WS handler bypass guard), thong bao
        // cua/chuyen dong/khoi/ro o the Nha (buildNotifications) + set
        // critical-only khi background deu can chung song o moi tab; iOS
        // v81 cung giu binary_sensor.* trong alwaysOn qua
        // criticalDiscoveredIds(). Tren Android khong co entity an ninh
        // nao khong phai binary_sensor nen khong co scope Security rieng.
        runCatching {
            ids.addAll(com.smarthome.hume.core.data.HumeGraph.get().securityRepository.sensorEntityIds)
        }
        // Entity "mo coi" phat hien tu cache (port iOS
        // criticalDiscoveredIds): alarm/binary/frigate/person — de
        // subscribe_entities khong lam mat bypass critical cu (vd cam
        // bien moi chua co trong list nao, person.* cho header/avatar).
        ids.addAll(ha.criticalDiscoveredIds())
        return ids
    }

    /**
     * Scope tab Nang luong (iOS §7.2): entity donut/cost/nuoc + flow +
     * dieu khien sac/xa — CHI watch khi tab Nang luong mo. Chu so huu:
     * EnergyWatchedIds (50 id, gom ca WaterWatchedIds.all); lich su
     * tung nhom (Flow E1, Batch A cost, Batch C nuoc RO, B1 sac/xa)
     * xem KDoc o file do. Donut dong (sensor _power/_power_2 +
     * device_class=energy) quet tu cache qua
     * [HomeAssistantRepository.energyDiscoveredIds].
     */
    private fun buildEnergyIds(): Set<String> {
        val ids = HashSet(EnergyWatchedIds.all)
        ids.addAll(ha.energyDiscoveredIds())
        return ids
    }

    /**
     * Background critical-only (iOS §7.4): alarm, khoi/ro/cua (moi
     * binary_sensor.*), Frigate + trang thai luoi Solis. Moi thu khac
     * cat het; len foreground rebuild full set + REST refresh.
     */
    private fun buildCriticalOnlyIds(alwaysOn: Set<String>): Set<String> =
        alwaysOn.filter { id ->
            id.startsWith("alarm_control_panel.") || id.startsWith("binary_sensor.") ||
                id.startsWith("sensor.frigate_") ||
                id == "sensor.solis_s6_eh1p_status_string_3"
        }.toSet()

    override fun toggle(entityId: String) = ha.toggle(entityId)
    override fun setSwitch(entityId: String, on: Boolean) {
        val service = if (on) "turn_on" else "turn_off"
        ha.callService("switch", service, "{\"entity_id\":\"$entityId\"}", entityId)
    }
    override fun setNumber(entityId: String, value: Double) {
        ha.callService(
            "number", "set_value",
            "{\"entity_id\":\"$entityId\",\"value\":$value}", entityId,
        )
    }
    override fun setLightBrightness(entityId: String, percent: Int) =
        ha.setLightBrightness(entityId, percent)
    override fun setLightRgb(entityId: String, r: Int, g: Int, b: Int) =
        ha.setLightRgb(entityId, r, g, b)
    override fun setLightEffect(entityId: String, effect: String) =
        ha.setLightEffect(entityId, effect)
    override fun setLocalTuyaDp(deviceId: String, dp: Int, value: String) =
        ha.setLocalTuyaDp(deviceId, dp, value)
    override fun refreshDishwasherAfterCommand() = ha.refreshDishwasherAfterCommand()
    override fun setClimateTemp(entityId: String, tempC: Double) =
        ha.setClimateTemperature(entityId, tempC)
    override fun setHvacMode(entityId: String, mode: String) = ha.setHvacMode(entityId, mode)
    override fun toggleClimate(entityId: String) = ha.toggleClimate(entityId)
    override fun toggleRoomLights(entityIds: List<String>) = ha.toggleRoomLights(entityIds)
    override fun alarmArm(mode: String) {
        val entity = alarmEntityId() ?: return
        ha.alarmArm(entity, mode.trim().removePrefix("arm_"), HumeConfig.ALARM_CODE)
    }
    override fun alarmDisarm() {
        val entity = alarmEntityId() ?: return
        ha.alarmDisarm(entity, HumeConfig.ALARM_CODE)
    }
    override fun refreshSolarWeek() {
        scope.launch(Dispatchers.IO) { loadSolarWeek() }
    }

    // ---------- mapping ----------

    private fun alarmEntityId(): String? {
        val ids = ha.entities.value.keys
        return when {
            ids.contains(HumeConfig.ALARM_PRIMARY) -> HumeConfig.ALARM_PRIMARY
            ids.contains(HumeConfig.ALARM_FALLBACK) -> HumeConfig.ALARM_FALLBACK
            else -> ids.firstOrNull { it.startsWith("alarm_control_panel.") }
        }
    }

    private fun buildState(
        entities: Map<String, LegacyEntity>,
        connected: Boolean,
        connectionState: ConnectionState,
    ): HomeUiState {
        val cur = _homeState.value
        // Ten + avatar nguoi dung: lay person dau tien (khong hardcode id).
        val person = entities.values.firstOrNull { it.id.startsWith("person.") }
        val personName = person
            ?.attributes?.get("friendly_name")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() && !it.startsWith("person.") }
            ?: ""
        // Avatar: entity_picture cua person (HA tra ve duong dan tuong doi hoac URL day du).
        val rawPicture = person?.attributes?.get("entity_picture")?.jsonPrimitive?.contentOrNull
        val avatarUrl = rawPicture?.takeIf { it.isNotBlank() }?.let { pic ->
            if (pic.startsWith("http")) pic else ha.getBaseUrl().trimEnd('/') + pic
        }
        if (avatarUrl == null) {
            android.util.Log.d("AppHomeRepository", "Khong co avatar user (person entity_picture trong)")
        }
        // Key luu avatar theo user: giong logic ProfileScreen (user_id, fallback ten).
        val userKey = person?.attributes?.get("user_id")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() }
            ?: personName
        // Publish cho tab Toi (MeScreen) dung chung key avatar voi header trang Nha.
        runCatching { com.smarthome.hume.core.data.HumeGraph.get().userKey.value = userKey }

        val pvToday = entities[HumeConfig.PV_TODAY]?.numericState
        val solarNowKw = (entities[HumeConfig.PV_POWER]?.numericState ?: 0.0) / 1000.0

        // v122: SOC/cong suat/trang thai pin tu BatteryStateStore
        // (ESP Powerwall realtime T0) — khong con Solis
        // battery_soc/battery_power_flow. Solis chi con backupSoc/
        // overdischarge (limit hieu dung) + trang thai luoi duoi day.
        val battSnap = BatteryStateStore.snapshot.value
        val soc = (battSnap.soc ?: 0.0).roundToInt()
        val battPowerW = battSnap.powerW ?: 0.0
        val battPowerKw = battPowerW / 1000.0
        // Cong thuc Hume goc: backupSoc tu number.solis_s6_eh1p_backup_soc_2, mac dinh 20
        val backupSoc = (entities[HumeConfig.BACKUP_SOC]?.numericState ?: 20.0).toInt()
        // Nguong ep xa khi mat dien (port iOS f251d8e, user 2026-10-09)
        val overdischargeSoc =
            (entities["sensor.solis_s6_eh1p_overdischarge_soc_2"]?.numericState ?: 5.0).toInt()
        // Trang thai luoi tu sensor inverter (port iOS d8df5d3)
        val gridStatusRaw = entities["sensor.solis_s6_eh1p_status_string_3"]?.state
            ?.lowercase()?.replace('-', ' ')?.replace('_', ' ') ?: ""
        // (2026-10-22, B3) Bo sung 4 case exact (off/0/false/no) cho khop
        // isGridOn cua iOS va AppEnergyRepository — thieu thi the pin giu
        // limit backupSoc trong khi FlowCard da coi la mat dien.
        val gridOn = !(gridStatusRaw == "off" || gridStatusRaw == "0" ||
            gridStatusRaw == "false" || gridStatusRaw == "no" ||
            "off grid" in gridStatusRaw || "no grid" in gridStatusRaw ||
            "outage" in gridStatusRaw || "mất" in gridStatusRaw || "mat dien" in gridStatusRaw)
        // Limit hieu dung: co dien -> backupSoc; mat dien -> overdischarge_soc
        val effectiveLimit = if (gridOn) backupSoc else overdischargeSoc
        // v122 nguyen tac chung: duong Sac / am Xa / dung 0 Nghi,
        // nhan da giu toi thieu 3s trong BatteryStateStore. Bo
        // debounce 30s + vung chet 0-5W cua nguon Solis cu.
        val flowState = battSnap.state
        val resting = flowState.isResting
        val discharging = flowState.isDischarging
        val charging = flowState.isCharging
        // (N-03, v70 — port iOS Hume/M3E/Tabs/BatteryTimeCalc.swift +
        // HomeBatteryCard.swift:55-63,88-101) Thoi gian sac/xa tinh local tu
        // BMS (Ah/A), KHONG dung sensor Solis nua: sensor.battery_time_to_full_2
        // da ghi nhan bao ao (iOS bo fallback o v70), sensor.thoi_gian_pin_con_lai
        // khong phai duration. Cong thuc cu (kWh Solis / W tuc thoi, sac toi
        // 100%, xa phase 2 toi 0%) cung bo theo.
        //   1. Dong BMS lam muot bang EMA (alpha 0.2 moi lan HA day state moi).
        //   2. Cua so SOC thuc: sac toi setting_cutoff_soc live (97%),
        //      xa toi setting_discharge_cutoff_soc live (5%) — khong toi 100%/0%.
        //   3. Sac 2 pha CC/CV: CC toi goi CV roi CV dong giam tuyen tinh xuong
        //      nguong ngat setting_cutoff_c_rate (0.05 C, live).
        //      GOI CV (GIA DINH — ghi ro trong code iOS, copy nguyen, khong phai
        //      so do): SOC 90%. Ngoai ra neu cell cao nhat da cham nguong CV
        //      (cellMax >= min(cell-max live, CV pack / 16)) thi coi nhu dang
        //      trong pha CV roi.
        //   4. Xa giu cau truc 2 phase theo limit hieu dung (user 2026-10-09),
        //      nhung phase 2 dung o 5% (BMS ngat) thay vi 0% nhu cu.
        //   5. Mien tinh bang Ah/A nen thoi gian KHONG phu thuoc dien ap.
        //   6. Bien: dong ≈ 0 / thieu du lieu -> "—"; sac >= 97% -> "Đã đầy";
        //      xa <= 5% -> "Đã cạn".
        fun bms(id: String): Double? = entities[id]?.numericState
        // SOC/dong he tu store ESP (cung nguon voi trang thai);
        // entity truc tiep chi la du phong khi store chua co mau.
        val bmsSoc = battSnap.soc
            ?: bms("sensor.powerwall_bms_master_py_system_soc")
            ?: soc.toDouble()
        val bmsCurr = battSnap.currentA
            ?: bms("sensor.powerwall_bms_master_py_system_current")
        val bmsCellMax = bms("sensor.powerwall_bms_master_cell_max")
        // Tong dung luong Ah + gioi han dong he thong = tong 4 pack (iOS
        // PowerwallLiveData.payload: master chi bao gioi han cua rieng no,
        // 31.2 A — khong phai tong he thong). Pack 2 khong co trong danh sach
        // iOS (chi master, pack_1, pack_3, pack_4) — copy nguyen.
        val bmsPacks = listOf("master", "pack_1", "pack_3", "pack_4")
        // v124: fccAh thieu thi suy tu dung luong con lai
        // (rmAh / SOC) — cung so do BMS, khong bia dung luong;
        // ca hai thieu moi chiu Unknown.
        val fccValues = bmsPacks.mapNotNull { bms("sensor.powerwall_bms_${it}_full_charge_cap") }
        val rmValues = bmsPacks.mapNotNull { bms("sensor.powerwall_bms_${it}_remaining_cap") }
        val fccAh = if (fccValues.isNotEmpty()) fccValues.sum()
            else if (rmValues.isNotEmpty() && bmsSoc > 0) rmValues.sum() / (bmsSoc / 100)
            else 0.0
        // v111/v124: lim he thong co the = 0 (thieu) — lay gioi
        // han DUONG dau tien; ca hai thieu -> 0, BatteryTimeCalc
        // tu fallback tran C-rate setting.
        val limChgA = listOf(
            bms("sensor.powerwall_bms_master_py_chg_current_limit"),
            bmsPacks.sumOf { bms("sensor.powerwall_bms_${it}_charge_current_limit") ?: 0.0 },
        ).firstOrNull { it != null && it > 0 } ?: 0.0
        val limDisA =
            bmsPacks.sumOf { bms("sensor.powerwall_bms_${it}_discharge_current_limit") ?: 0.0 }
        val settings = batterySettingsFrom(entities)
        // EMA: cap nhat khi dong BMS DOI (giong iOS onChange(of: bmsCurr));
        // chua co mau dau thi dung dong live hien tai (1 mau dau). Dong mat
        // (entity thieu) thi giu EMA cu — fccAh = 0 da tra unknown nen khong
        // hien so cu.
        if (bmsCurr != null && bmsCurr != lastBmsCurr) {
            battCurrentEma = battCurrentEma?.let { 0.2 * bmsCurr + 0.8 * it } ?: bmsCurr
            lastBmsCurr = bmsCurr
        }
        val emaCurr = battCurrentEma ?: (bmsCurr ?: 0.0)
        // Chieu sac/xa theo enum ESP da giu nhan 3s (v122); dong +
        // SOC + Ah + setting cung tu BMS/ESP.
        val battTime = batteryTimeCalc(
            soc = bmsSoc,
            currentEma = emaCurr,
            cellMax = bmsCellMax,
            fccAh = fccAh,
            limChgA = limChgA,
            limDisA = limDisA,
            settings = settings,
            dischargeLimitSoc = effectiveLimit.toDouble(),
            charging = charging,
            discharging = discharging,
            // v122/v124: cong suat ESP + ap pack de suy dong khi
            // EMA thieu/nho/sai dau luc chuyen chieu.
            flowW = battPowerW,
            packVolt = battSnap.voltageV
                ?: bms("sensor.powerwall_bms_master_py_system_voltage"),
        )
        // v124: dang sac/xa so lon LUON la thoi gian con lai ke
        // ca sac nho 1-20W va hang tram/nghin gio — bo nhanh
        // thay SOC% khi >48h/khong uoc luong duoc. Nghi so lon
        // SOC%. Unknown khi sac/xa chi con khi thieu han du
        // lieu dung luong/dong ESP -> "—", khong bia so.
        val runtimeText: String = if (resting) "$soc%" else when (battTime) {
            is BatteryTime.Minutes ->
                "${battTime.minutes / 60}:${(battTime.minutes % 60).toString().padStart(2, '0')}"
            BatteryTime.Unknown -> "—"
            BatteryTime.Full -> "Đã đầy"
            BatteryTime.Empty -> "Đã cạn"
        }
        // "Ket thuc luc": trong 48h hien gio, xa hon hien
        // ngay/gio (v124).
        val endTime: String? =
            if (!resting && battTime is BatteryTime.Minutes && battTime.minutes > 0) {
                val end = java.time.LocalDateTime.now().plusMinutes(battTime.minutes.toLong())
                if (battTime.minutes <= 48 * 60) {
                    String.format(java.util.Locale.US, "%02d:%02d", end.hour, end.minute)
                } else {
                    String.format(
                        java.util.Locale.US, "%02d/%02d %02d:%02d",
                        end.dayOfMonth, end.monthValue, end.hour, end.minute,
                    )
                }
            } else null

        val alarmId = alarmEntityId()
        val alarmEntity = alarmId?.let { entities[it] }
        val alarm = alarmEntity?.let {
            AlarmUi(
                entityId = alarmId,
                state = it.state,
                label = HumeConfig.alarmLabel(it.state),
                isArmed = it.state != "disarmed",
            )
        }

        val lightsOn = entities.values
            .filter { it.id in configuredLightIds && it.isOn && !isGroup(it) }
            .map { e ->
                DeviceUi(
                    entityId = e.id,
                    label = friendlyName(e),
                    sub = "",
                    iconKey = "bulb",
                    isOn = true,
                )
            }

        return HomeUiState(
            userName = personName,
            avatarUrl = avatarUrl,
            userKey = userKey,
            connected = connected,
            connectionState = connectionState,
            solarWeek = cur.solarWeek,
            solarTodayKwh = pvToday,
            solarNowKw = solarNowKw,
            battery = BatteryUi(
                soc = soc,
                powerKw = battPowerKw,
                powerW = battPowerW,
                backupSoc = backupSoc,
                timeText = runtimeText,
                endTime = endTime,
                effectiveLimit = effectiveLimit,
                overdischargeSoc = overdischargeSoc,
                flowState = flowState,
            ),
            alarm = alarm,
            lightsOn = lightsOn,
            rooms = _roomConfigs.value.map { buildRoom(it, entities) },
            notifications = buildNotifications(entities),
        ).let { st ->
            st.copy(searchDevices = buildSearchDevices(entities, st.rooms))
        }
    }

    /**
     * Gan nhan doi tuong Frigate (person/car/dog...) cho sensor chuyen dong
     * dang active, de the goi y mo ta "Có người hoạt động lúc 06:25".
     * Chi goi Frigate khi tap sensor thay doi hoac qua 60s (moi camera 1
     * request /api/events nhe, khong tai clip); event qua 15 phut thi bo qua.
     *
     * Them (2026-09-30, user: dung trigger event cua Frigate): camera co event
     * Frigate moi (<= FRIGATE_SUGGEST_MIN phut) nhung khong co sensor PIR nao
     * active -> tu tao thong bao "frigate:<cam>" de goi y dung camera do.
     */
    private suspend fun enrichMotionObjects(
        state: HomeUiState, connected: Boolean,
    ): HomeUiState {
        val motions = state.notifications.filter { it.title == "Phát hiện chuyển động" }
        val ids = motions.map { it.id }.toSet()
        if (ids.isEmpty() || !connected) {
            motionFetchIds = emptySet()
            frigateMotions = emptyList()
            return if (state.motionObjects.isEmpty()) state
            else state.copy(motionObjects = emptyMap())
        }
        val now = System.currentTimeMillis()
        // Goi y Frigate tong hop het han -> bat buoc fetch lai de loai bo.
        val syntheticsStale = frigateMotions.isNotEmpty() &&
            frigateMotions.all { (it.minutesAgo ?: 999) > FRIGATE_SUGGEST_MIN }
        if (ids == motionFetchIds && now - motionFetchAt < 60_000 && !syntheticsStale) {
            // Giu nhan cu, loc theo sensor dang active + goi y Frigate con han.
            val fresh = frigateMotions.filter { (it.minutesAgo ?: 999) <= FRIGATE_SUGGEST_MIN }
            val allIds = ids + fresh.map { it.id }
            val kept = _homeState.value.motionObjects.filterKeys { it in allIds }
            return state.copy(
                notifications = (state.notifications + fresh).take(12),
                motionObjects = kept,
            )
        }
        motionFetchIds = ids
        motionFetchAt = now
        val settings = runCatching { settingsStore.settings.first() }.getOrNull()
            ?: return state
        if (!settings.hasToken) return state
        val objects = mutableMapOf<String, String>()
        // Moi camera chi fetch 1 lan cho tat ca sensor map ve no.
        val byCam = motions.mapNotNull { n ->
            cameraKeyForSensor(n.id)?.let { cam -> cam to n.id }
        }.groupBy({ it.first }, { it.second })
        val freshSynthetics = mutableListOf<HomeNotification>()
        for (cam in FRIGATE_CAMERA_KEYS) {
            val (label, start) = runCatching {
                frigateStore.latestEvent(
                    cam, ha.getBaseUrl(), settings.haToken,
                    ha.endpoint.currentMode == HaEndpointMode.REMOTE &&
                        frigateStore.remoteConfig.remoteUrl.isNotBlank(),
                )
            }.getOrNull() ?: continue
            if (label.isBlank()) continue
            val ageSec = now / 1000 - start
            if (ageSec < 0) continue
            val vi = frigateLabelVi(label)
            val sensorIds = byCam[cam]
            if (sensorIds != null) {
                // Nhan doi tuong cho sensor dang active (event <= 15 phut).
                if (ageSec <= 900) sensorIds.forEach { objects[it] = vi }
            } else if (ageSec <= FRIGATE_SUGGEST_MIN * 60) {
                // Trigger truc tiep tu Frigate, khong co PIR nao: goi y tong hop.
                val mins = (ageSec / 60).toInt()
                val nid = "frigate:$cam"
                freshSynthetics += HomeNotification(
                    id = nid,
                    title = "Phát hiện chuyển động",
                    body = cameraNameVi(cam),
                    timeText = if (mins < 1) "vừa xong" else "$mins phút trước",
                    minutesAgo = mins,
                )
                objects[nid] = vi
            }
        }
        frigateMotions = freshSynthetics
        return state.copy(
            notifications = (state.notifications + freshSynthetics).take(12),
            motionObjects = objects,
        )
    }

    /**
     * Danh sach thiet bi day du (tung phuc vu tim kiem thiet bi, da xoa
     * theo GAP-12 — port iOS 487946e).
     * 1. Thiet bi tu config tinh (label dep) + climate moi phong.
     * 2. Tat ca entity light/switch/fan/cover/lock/climate con lai -> tu dong
     *    phan loai dung (dieu hoa / den / o cam / cong tac / quat / rem / khoa).
     * sub mang tu khoa loai de chip "Dieu hoa"/"O cam" luon match.
     */
    /**
     * Danh sach tim kiem (2026-09-30): CHI gom thiet bi co tren giao dien
     * (thiet bi + dieu hoa cua cac phong). Entity le khong thuoc phong nao
     * (khong hien tren UI) khong dua vao search theo yeu cau user.
     */
    private fun buildSearchDevices(
        entities: Map<String, LegacyEntity>,
        rooms: List<RoomUi>,
    ): List<DeviceUi> {
        val out = mutableListOf<DeviceUi>()
        rooms.forEach { r ->
            r.devices.forEach { d ->
                out.add(d.copy(sub = r.name))
            }
            r.climate?.let { c ->
                out.add(
                    DeviceUi(
                        entityId = c.entityId,
                        label = climateSearchLabel(entities[c.entityId]),
                        sub = r.name,
                        iconKey = "snowflake",
                        kind = DeviceKind.Climate,
                        isOn = c.isOn,
                    )
                )
            }
        }
        return out.distinctBy { it.entityId }
    }

    /** Label dieu hoa: dam bao luon chua "dieu hoa" de chip tim kiem match. */
    private fun climateSearchLabel(e: LegacyEntity?): String {
        if (e == null) return "Điều hoà"
        val n = friendlyName(e)
        return if (n.contains("điều hoà", ignoreCase = true) ||
            n.contains("điều hòa", ignoreCase = true)
        ) n else "Điều hoà"
    }

    /**
     * (2026-10-14, audit #9): Map trang thai dung cho tung loai thiet bi.
     * Cover: isOpen -> on; Lock: isLocked -> on; con lai: isOn.
     * (2026-11-17): LegacyEntity la data class HomeEntity nen khong co
     * subtype de `when (this) is ...` nhu sealed interface domain — phan
     * biet theo prefix entityId + state tho (cover chi "open" la mo,
     * lock chi "locked" la khoa; cac state chuyen tiep opening/closing/
     * locking/unlocking khong tinh la active).
     */
    private fun LegacyEntity.isActive(): Boolean = when {
        id.startsWith("cover.") -> state == "open"
        id.startsWith("lock.") -> state == "locked"
        else -> isOn
    }

    private fun buildRoom(room: RoomBubbleConfig, entities: Map<String, LegacyEntity>): RoomUi {
        val lights = room.devices.filter { it.entity.startsWith("light.") }
        val lightOn = lights.any { entities[it.entity]?.isOn == true }
        // (2026-10-14, audit #3): bo filter type=="toggle" — hien tat ca loai
        // thiet bi nhu iOS (toggle/fan/cover/lock/media_player/vacuum/humidifier)
        // (2026-10-22): loai "climate" khoi danh sach thiet bi — dieu hoa chi
        // hien bang ClimateCard rieng nhu iOS (HomeRooms.swift toggles khong
        // chua "climate"). Khong loc thi sheet render dieu hoa 2 lan + dem
        // thiet bi lech + cong suat phong bi cong trung climate 2 lan.
        val devices = room.devices
            .filter { it.type != "climate" }
            .map { d ->
                val e = entities[d.entity]
                DeviceUi(
                    entityId = d.entity,
                    label = d.label,
                    sub = d.sub,
                    iconKey = d.icon,
                    isOn = e?.isActive() == true,
                    powerW = d.powerEntity?.let { entities[it]?.numericState },
                    powerEntityId = d.powerEntity,
                )
            }
        val climateDevice = room.devices.firstOrNull { it.type == "climate" }
        val climateEntity = climateDevice?.let { entities[it.entity] }
        val climate = climateEntity?.let { e ->
            val modes = e.attributes["hvac_modes"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                ?.filter { it != "off" }
                .orEmpty()
            // Dieu hoa active khi state khac "off"/"unavailable" (cool/heat/auto/...)
            // — port tu iOS 7289baa (fix cong suat dieu hoa).
            val climateActive = e.state != "off" && e.state != "unavailable" &&
                e.state != "unknown" && e.state.isNotEmpty()
            val climatePowerEntity = climateDevice?.powerEntity
            ClimateUi(
                entityId = e.id,
                currentTemp = e.attributes["current_temperature"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull(),
                targetTemp = e.attributes["temperature"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull(),
                hvacMode = e.state,
                isOn = e.state != "off",
                modes = modes,
                powerW = if (climateActive)
                    climatePowerEntity?.let { entities[it]?.numericState }
                else null,
            )
        }
        // Tong cong suat phong = thiet bi dang bat + dieu hoa dang chay (iOS roomPowerW).
        val roomPowerW = devices
            .filter { it.isOn }
            .mapNotNull { it.powerW }
            .sum() + (climate?.powerW ?: 0.0)
        return RoomUi(
            key = room.key,
            name = room.label,
            iconKey = room.icon,
            tempC = entities[room.tempEntity]?.numericState,
            humidityPct = entities[room.humidityEntity]?.numericState,
            tempEntityId = room.tempEntity,
            humidityEntityId = room.humidityEntity,
            lightEntityId = lights.firstOrNull()?.entity,
            lightOn = lightOn,
            devicesOn = devices.count { it.isOn },
            deviceCount = devices.size,
            climate = climate,
            devices = devices,
            roomPowerW = roomPowerW,
        )
    }

    private fun friendlyName(e: LegacyEntity): String {
        val raw = e.attributes["friendly_name"]?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() } ?: e.id.substringAfter('.').replace('_', ' ')
        // Viet hoa ngan gon nhung ten con tieng Anh (friendly_name mac dinh
        // cua integration / fallback tu entity_id).
        return vietnameseShort(raw)
    }

    /**
     * Viet hoa ngan gon, ro nghia ten thiet bi con tieng Anh.
     * Ten da co dau tieng Viet duoc giu nguyen. Dich theo cum (dai truoc)
     * voi word-boundary; cum khong co trong tu dien giu nguyen.
     */
    private fun vietnameseShort(raw: String): String {
        val s = raw.trim()
        if (s.isEmpty()) return s
        // Da la tieng Viet (co ky tu co dau) -> giu nguyen
        if (s.any { it in '\u00c0'..'\u1ef9' }) return s
        var out = " ${s.lowercase()} "
        for ((en, vi) in VI_NAME_DICT) {
            out = out.replace(Regex("\\b${Regex.escape(en)}\\b"), vi)
        }
        // "l1".."l9" (kenh/line) -> chi giu so
        out = out.replace(Regex("\\bl([1-9])\\b"), "$1")
        out = out.replace(Regex("\\s+"), " ").trim()
        return out.replaceFirstChar { it.uppercase() }
    }

    /**
     * Tat ca sensor co mat tren giao dien (an ninh + the phong).
     * Thong bao CHI dung sensor trong danh sach nay (2026-09-30, user yeu cau).
     */
    private val uiSensorIds: Set<String> get() = buildSet {
        runCatching {
            addAll(com.smarthome.hume.core.data.HumeGraph.get().securityRepository.sensorEntityIds)
        }
        _roomConfigs.value.forEach { room ->
            room.tempEntity?.let { add(it) }
            room.humidityEntity?.let { add(it) }
            room.devices.filter { it.entity.startsWith("binary_sensor.") }
                .forEach { add(it.entity) }
        }
    }

    private fun buildNotifications(entities: Map<String, LegacyEntity>): List<HomeNotification> {
        val out = mutableListOf<HomeNotification>()
        entities.values
            .filter { it.id in uiSensorIds && it.id.startsWith("binary_sensor.") && it.state == "on" }
            .forEach { e ->
                val dc = e.attributes["device_class"]?.jsonPrimitive?.contentOrNull
                val name = friendlyName(e)
                val mins = e.minutesAgo()
                val time = when {
                    mins == null -> ""
                    mins < 1 -> "vừa xong"
                    mins < 60 -> "$mins phút trước"
                    else -> "${mins / 60} giờ trước"
                }
                when (dc) {
                    "door", "window", "garage_door", "opening" ->
                        out += HomeNotification(e.id, "Cửa đang mở", name, time, e.minutesAgo())
                    "motion", "occupancy", "presence" ->
                        out += HomeNotification(e.id, "Phát hiện chuyển động", name, time, e.minutesAgo())
                    "smoke" -> out += HomeNotification(e.id, "Cảnh báo khói!", name, time, e.minutesAgo())
                    "moisture" -> out += HomeNotification(e.id, "Phát hiện rò nước!", name, time, e.minutesAgo())
                }
            }
        return out.take(12)
    }

    /**
     * Pattern 3 buoc cua Hume goc (HomeViewModel.weekly):
     * 1. Ngay nao thieu -> fetch history tung ngay (song song), lay max.
     * 2. Ngay nao van thieu -> fetch 1 lan 7 ngay, trich max theo ngay,
     *    fallback = diem moi nhat truoc cuoi ngay.
     * 3. Luu DailySnapshotStore (persistent) + weekCache (memory).
     */
    private suspend fun loadSolarWeek() {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val dayMs = 86_400_000L
        val labels = arrayOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        val dayStarts = (6 downTo 1).map { ago ->
            today.minusDays(ago.toLong()).atStartOfDay(zone).toInstant().toEpochMilli()
        }

        // Buoc 1: doc cache truoc
        val resolved = HashMap<Long, Double>()
        val missing = dayStarts.filter { start ->
            val cached = snapshots.get(HumeConfig.PV_TODAY, start) ?: weekCache[start]
            if (cached != null && cached > 0) {
                resolved[start] = cached; false
            } else true
        }

        if (missing.isNotEmpty()) {
            // Buoc 1: moi ngay thieu = 1 query nho, chay song song
            val perDay: Map<Long, Double> = kotlinx.coroutines.coroutineScope {
                val deferreds = missing.map { start ->
                    async(Dispatchers.IO) {
                        val pts = runCatching {
                            HistoryFetcher.fetchRange(HumeConfig.PV_TODAY, start, start + dayMs)
                        }.getOrDefault(emptyList())
                        // sensor "today energy" reset moi ngay -> max trong ngay = san luong ngay do
                        start to (pts.maxOfOrNull { it.value } ?: 0.0)
                    }
                }
                deferreds.awaitAll().toMap()
            }
            perDay.forEach { (start, v) ->
                if (v > 0) {
                    snapshots.set(HumeConfig.PV_TODAY, start, v)
                    weekCache[start] = v
                    resolved[start] = v
                }
            }

            // Buoc 2: ngay nao van thieu -> keo 1 lan ca tuan
            val stillMissing = missing.filter { resolved[it] == null }
            if (stillMissing.isNotEmpty()) {
                val weekPts = runCatching {
                    HistoryFetcher.fetchRange(
                        HumeConfig.PV_TODAY,
                        dayStarts.first(),
                        dayStarts.last() + dayMs,
                    )
                }.getOrDefault(emptyList())
                if (weekPts.isNotEmpty()) {
                    stillMissing.forEach { start ->
                        val dayEnd = start + dayMs
                        val inDay = weekPts.filter { it.timeMs in start until dayEnd }
                        val v = inDay.maxOfOrNull { it.value }
                            ?: weekPts.filter { it.timeMs < dayEnd }
                                .maxByOrNull { it.timeMs }?.value
                            ?: 0.0
                        if (v > 0) {
                            snapshots.set(HumeConfig.PV_TODAY, start, v)
                            weekCache[start] = v
                            resolved[start] = v
                        }
                    }
                }
            }
            snapshots.prune()
        }

        val days = dayStarts.map { start ->
            val date = java.time.Instant.ofEpochMilli(start).atZone(zone).toLocalDate()
            SolarDay(labels[date.dayOfWeek.value - 1], (resolved[start] ?: 0.0).toFloat())
        } + SolarDay(
            labels[today.dayOfWeek.value - 1],
            (ha.entities.value[HumeConfig.PV_TODAY]?.numericState ?: 0.0).toFloat(),
        )
        _homeState.value = _homeState.value.copy(solarWeek = days)
    }
}

/**
 * Tu dien Anh -> Viet ngan gon cho ten thiet bi (muc 5, 29/09).
 * Thu tu: cum dai truoc, tu don sau. Chi dung cho ten chua co dau
 * tieng Viet (ten thuong hieu nhu Solis/Aqara khong co trong nay
 * nen duoc giu nguyen).
 */
private val VI_NAME_DICT = listOf(
    // Cum chuyen biet
    "total pv power" to "tổng công suất điện mặt trời",
    "pv power" to "công suất điện mặt trời",
    "solar power" to "công suất điện mặt trời",
    "battery power" to "công suất pin",
    "battery soc" to "mức pin",
    "backup soc" to "pin dự phòng",
    "grid power" to "công suất lưới điện",
    "smart light" to "đèn thông minh",
    "smartlight" to "đèn thông minh",
    "ceiling light" to "đèn trần",
    "table lamp" to "đèn bàn",
    "desk lamp" to "đèn bàn học",
    "led strip" to "dải đèn led",
    "light strip" to "dải đèn",
    "night light" to "đèn ngủ",
    "motion sensor" to "cảm biến chuyển động",
    "door sensor" to "cảm biến cửa",
    "window sensor" to "cảm biến cửa sổ",
    "temperature sensor" to "cảm biến nhiệt độ",
    "humidity sensor" to "cảm biến độ ẩm",
    "smoke detector" to "báo khói",
    "smoke sensor" to "cảm biến khói",
    "water leak sensor" to "cảm biến rò rỉ nước",
    "leak sensor" to "cảm biến rò rỉ",
    "presence sensor" to "cảm biến hiện diện",
    "air conditioner" to "điều hòa",
    "air conditioning" to "điều hòa",
    "living room" to "phòng khách",
    "master bedroom" to "phòng ngủ chính",
    "kid bedroom" to "phòng trẻ em",
    "kids bedroom" to "phòng trẻ em",
    "bedroom" to "phòng ngủ",
    "dining room" to "phòng ăn",
    "prayer room" to "phòng thờ",
    "worship room" to "phòng thờ",
    "study room" to "phòng học",
    "kitchen" to "phòng bếp",
    "bathroom" to "phòng tắm",
    "office" to "phòng làm việc",
    "garage" to "nhà xe",
    "balcony" to "ban công",
    "terrace" to "sân thượng",
    "garden" to "sân vườn",
    "hallway" to "hành lang",
    "corridor" to "hành lang",
    "staircase" to "cầu thang",
    "stairs" to "cầu thang",
    "front door" to "cửa chính",
    "back door" to "cửa sau",
    "main door" to "cửa chính",
    "entrance" to "cửa chính",
    // Tu don
    "sensor" to "cảm biến",
    "detector" to "cảm biến",
    "lights" to "đèn",
    "light" to "đèn",
    "lamp" to "đèn",
    "bulb" to "bóng đèn",
    "switch" to "công tắc",
    "button" to "nút bấm",
    "remote" to "điều khiển",
    "dimmer" to "chiết áp",
    "plug" to "ổ cắm",
    "outlet" to "ổ cắm",
    "socket" to "ổ cắm",
    "fan" to "quạt",
    "heater" to "máy sưởi",
    "thermostat" to "điều nhiệt",
    "curtain" to "rèm",
    "blinds" to "rèm",
    "blind" to "rèm",
    "speaker" to "loa",
    "television" to "tivi",
    "tv" to "tivi",
    "camera" to "camera",
    "lock" to "khóa",
    "alarm" to "báo động",
    "siren" to "còi báo động",
    "smoke" to "khói",
    "leak" to "rò rỉ",
    "water" to "nước",
    "gas" to "gas",
    "motion" to "chuyển động",
    "presence" to "hiện diện",
    "door" to "cửa",
    "window" to "cửa sổ",
    "gate" to "cổng",
    "temperature" to "nhiệt độ",
    "humidity" to "độ ẩm",
    "temp" to "nhiệt độ",
    "power" to "công suất",
    "energy" to "điện năng",
    "voltage" to "điện áp",
    "current" to "dòng điện",
    "battery" to "pin",
    "solar" to "mặt trời",
    "pv" to "điện mặt trời",
    "grid" to "lưới điện",
    "backup" to "dự phòng",
    "total" to "tổng",
    "today" to "hôm nay",
    "daily" to "hằng ngày",
    "yesterday" to "hôm qua",
    "smart" to "thông minh",
    "ceiling" to "trần",
    "table" to "bàn",
    "desk" to "bàn",
    "wall" to "tường",
    "floor" to "sàn",
    "outdoor" to "ngoài trời",
    "indoor" to "trong nhà",
    "outside" to "ngoài trời",
    "inside" to "trong nhà",
    "front" to "trước",
    "back" to "sau",
    "left" to "trái",
    "right" to "phải",
    "main" to "chính",
    "room" to "phòng",
)

// ---------- BatteryTimeCalc v70 (N-03) ----------
// Port 1:1 tu iOS Hume/M3E/Tabs/BatteryTimeCalc.swift (v70) — cong thuc thoi
// gian sac/xa cho the "Hieu nang pin". Xem ghi chu dau file iOS ve 6 diem
// moi (EMA, cua so SOC live, 2 pha CC/CV, 2 phase xa, mien Ah/A, bien).
// parseDurationToEndTime/durationToMinutes cu (chi phuc vu fallback sensor
// Solis) da xoa theo — khong con noi nao dung.

/** (v81 muc 7) Cac list BMS 205 / time-calc 31 / setting 11 truoc day
 * nam o day da doi ve chu so huu: PowerwallLiveData.entityIds
 * (205, feature/energy) + HomeBatteryWatchedIds.timeCalcIds (31).
 * Store chi union, khong lap literal. */

/** Setting BMS — so CHINH luon la live tu sensor setting_* (master).
 * Fallback duoi day = gia tri hardcode cu trong iOS, chi dung khi entity live
 * thieu hoac unknown; da kiem chung 19:44 16/11: live khop 100% cac so nay. */
private data class BatterySettings(
    val chargeCV: Double = 54.4, // setting_charge_cv (V)
    val cutoffSoc: Double = 97.0, // setting_cutoff_soc (%)
    val cutoffCRate: Double = 0.05, // setting_cutoff_c_rate (C)
    val chargeLimitCRate: Double = 0.30, // setting_charge_limit_c_rate (C)
    val dischargeCutoffSoc: Double = 5.0, // setting_discharge_cutoff_soc (%)
    val dischargeLimitCRate: Double = 0.30, // setting_discharge_limit_c_rate (C)
    val cellMaxVolt: Double = 3.400, // setting_cell_max_volt (V)
    val cellMinVolt: Double = 3.000, // setting_cell_min_volt (V)
    val cutoffVolt: Double = 48.0, // setting_cutoff_volt (V)
    val undervoltage: Double = 40.0, // setting_undervoltage (V)
)

/** Doc setting live tu entity setting_* tren master; field nao thieu thi giu
 * fallback (port iOS BatterySettings.from(sys:) — key sys setCV/setCutSOC/
 * setCutC/setLimC_C/setDisCutSOC/setDisLimC_C/setCellMax/setCellMin/setCutV/
 * setUVP map 1:1 sang entity setting_* tuong ung). */
private fun batterySettingsFrom(entities: Map<String, LegacyEntity>): BatterySettings {
    val mp = "sensor.powerwall_bms_master_"
    fun num(key: String): Double? = entities[mp + key]?.numericState
    return BatterySettings(
        chargeCV = num("setting_charge_cv") ?: 54.4,
        cutoffSoc = num("setting_cutoff_soc") ?: 97.0,
        cutoffCRate = num("setting_cutoff_c_rate") ?: 0.05,
        chargeLimitCRate = num("setting_charge_limit_c_rate") ?: 0.30,
        dischargeCutoffSoc = num("setting_discharge_cutoff_soc") ?: 5.0,
        dischargeLimitCRate = num("setting_discharge_limit_c_rate") ?: 0.30,
        cellMaxVolt = num("setting_cell_max_volt") ?: 3.400,
        cellMinVolt = num("setting_cell_min_volt") ?: 3.000,
        cutoffVolt = num("setting_cutoff_volt") ?: 48.0,
        undervoltage = num("setting_undervoltage") ?: 40.0,
    )
}

/** Ket qua uoc luong thoi gian (hien thi o the pin) — port iOS BatteryTime. */
private sealed interface BatteryTime {
    data class Minutes(val minutes: Int) : BatteryTime
    data object Unknown : BatteryTime // "—": khong uoc luong duoc (dong ≈ 0 / thieu du lieu)
    data object Full : BatteryTime // "Đã đầy": SOC da o nguong ngat sac
    data object Empty : BatteryTime // "Đã cạn": SOC da o nguong ngat xa
}

// v124: KHONG deadband uoc luong nua (2,0 A -> 0,4 A o v111 ->
// bo han). Chieu sac/xa da duoc enum ESP xac nhan truoc khi cong
// thuc chay; dong duong bat ky theo dung chieu deu cho thoi gian
// that, ke ca sac 1 W (hang nghin gio van hien so that).
private const val BATTERY_NOMINAL_PACK_VOLT = 51.2

/** Dong hieu dung cho chieu dang xet (A, do lon > 0), v111/v124:
 * uu tien dong BMS da EMA khi dung chieu (duong bat ky); BMS
 * thieu/nho/sai dau luc chuyen chieu ma cong suat ESP xac nhan
 * -> suy dong |flowW| / ap pack (live 40-60V, else danh dinh).
 * Hai nguon lech >2x = EMA lag -> tin dong suy tu flowW. */
private fun batteryEffectiveCurrent(
    currentEma: Double,
    flowW: Double,
    packVolt: Double?,
    charging: Boolean,
): Double? {
    val bms = if (charging) currentEma else -currentEma
    val flow = if (charging) flowW else -flowW
    val volt = packVolt?.takeIf { it in 40.0..60.0 } ?: BATTERY_NOMINAL_PACK_VOLT
    val derived = if (flow > 0) flow / volt else 0.0
    if (bms > 0) {
        if (derived > 0 && (bms < derived / 2 || bms > derived * 2)) return derived
        return bms
    }
    return if (derived > 0) derived else null
}

/** Tran dong (A) tu cac gioi han duong: limit he thong <= 0 =
 * THIEU du lieu, bo qua thay vi min() keo tran ve 0 (v111). */
private fun batteryCurrentCap(systemLimitA: Double, cRate: Double, fccAh: Double): Double {
    var cap = Double.POSITIVE_INFINITY
    if (systemLimitA > 0) cap = minOf(cap, systemLimitA)
    if (cRate > 0 && fccAh > 0) cap = minOf(cap, cRate * fccAh)
    return cap
}

/** Goi CV (GIA DINH — xem ghi chu dau file iOS): pha CV bat dau o SOC nay.
 * Port iOS BatteryTimeCalc.socCVKnee = 90.0. */
private const val BATTERY_TIME_SOC_CV_KNEE = 90.0

private fun batteryTimeCalc(
    soc: Double,
    currentEma: Double, // A, da EMA; sac +, xa − (lay theo chieu dang xet)
    cellMax: Double?, // dien ap cell cao nhat (V), de phat hien pha CV
    fccAh: Double, // Σ full_charge_cap (Ah)
    limChgA: Double, // gioi han dong sac he thong (A)
    limDisA: Double, // gioi han dong xa he thong (A)
    settings: BatterySettings,
    dischargeLimitSoc: Double, // limit hieu dung luc xa: backupSoc (co luoi) hoac overdischargeSoc (mat dien), %
    charging: Boolean,
    discharging: Boolean,
    flowW: Double = 0.0,
    packVolt: Double? = null,
): BatteryTime {
    if (charging) {
        return batteryChargeTime(soc, currentEma, cellMax, fccAh, limChgA, settings, flowW, packVolt)
    }
    if (discharging) {
        return batteryDischargeTime(
            soc, currentEma, fccAh, limDisA, settings, dischargeLimitSoc, flowW, packVolt,
        )
    }
    return BatteryTime.Unknown
}

/** Thoi gian sac day toi nguong ngat (phut): pha CC + pha CV (taper).
 * Port iOS BatteryTimeCalc.chargeTime. */
private fun batteryChargeTime(
    soc: Double,
    currentEma: Double,
    cellMax: Double?,
    fccAh: Double,
    limChgA: Double,
    settings: BatterySettings,
    flowW: Double,
    packVolt: Double?,
): BatteryTime {
    if (fccAh <= 0) return BatteryTime.Unknown
    val iEff = batteryEffectiveCurrent(currentEma, flowW, packVolt, charging = true)
        ?: return BatteryTime.Unknown
    if (soc >= settings.cutoffSoc) return BatteryTime.Full
    val qTgt = settings.cutoffSoc / 100 * fccAh
    val qNow = soc / 100 * fccAh
    val dQ = qTgt - qNow
    if (dQ <= 0) return BatteryTime.Full
    val iCut = settings.cutoffCRate * fccAh
    val iCap = batteryCurrentCap(limChgA, settings.chargeLimitCRate, fccAh)
    val iCC = minOf(iEff, iCap)
    if (iCC <= 0) return BatteryTime.Unknown
    // Vao pha CV khi cell cao nhat cham nguong HOAC SOC da qua goi.
    val cvCell = minOf(settings.cellMaxVolt, settings.chargeCV / 16)
    val qKnee = BATTERY_TIME_SOC_CV_KNEE / 100 * fccAh
    val inCV = (cellMax != null && cellMax >= cvCell) || qNow >= qKnee
    val dQcc = if (inCV) 0.0 else maxOf(0.0, qKnee - qNow)
    val dQcv = dQ - dQcc
    val tCC = dQcc / iCC // gio
    // Pha CV: dong giam tuyen tinh tu dong vao pha xuong nguong ngat
    // (neu dong vao da duoi nguong ngat thi khong con gi de giam).
    val iCVEnd = minOf(iCC, iCut)
    val iCVAvg = (iCC + iCVEnd) / 2
    val tCV = dQcv / iCVAvg // gio (iCVAvg > 0 vi iCC > 0)
    return BatteryTime.Minutes(((tCC + tCV) * 60).roundToInt())
}

/** Thoi gian xa toi limit hieu dung / toi nguong ngat 5% (phut).
 * Port iOS BatteryTimeCalc.dischargeTime. */
private fun batteryDischargeTime(
    soc: Double,
    currentEma: Double,
    fccAh: Double,
    limDisA: Double,
    settings: BatterySettings,
    dischargeLimitSoc: Double,
    flowW: Double,
    packVolt: Double?,
): BatteryTime {
    if (fccAh <= 0) return BatteryTime.Unknown
    val iEff = batteryEffectiveCurrent(currentEma, flowW, packVolt, charging = false)
        ?: return BatteryTime.Unknown
    if (soc <= settings.dischargeCutoffSoc) return BatteryTime.Empty
    val iDis = minOf(
        iEff,
        batteryCurrentCap(limDisA, settings.dischargeLimitCRate, fccAh),
    )
    if (iDis <= 0) return BatteryTime.Unknown
    val qNow = soc / 100 * fccAh
    val dQ: Double
    if (soc > dischargeLimitSoc) {
        // Phase 1: phan su dung, toi limit hieu dung.
        dQ = qNow - dischargeLimitSoc / 100 * fccAh
    } else {
        // Phase 2: phan du tru, toi nguong ngat xa cua BMS (5%, live)
        // — cu di toi 0% la sai (BMS ngat truoc).
        dQ = qNow - settings.dischargeCutoffSoc / 100 * fccAh
    }
    if (dQ <= 0) return BatteryTime.Empty
    return BatteryTime.Minutes(((dQ / iDis) * 60).roundToInt())
}
