package com.smarthome.hume.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.smarthome.hume.core.data.AiRepository
import com.smarthome.hume.core.data.AiTip
import com.smarthome.hume.core.data.HomeRepository
import com.smarthome.hume.core.data.HumeGraph
import androidx.compose.runtime.Immutable
import com.smarthome.hume.core.model.AlarmUi
import com.smarthome.hume.core.model.BatteryUi
import com.smarthome.hume.core.model.ConnectionState
import com.smarthome.hume.core.model.DeviceUi
import com.smarthome.hume.core.model.HomeNotification
import com.smarthome.hume.core.model.HomeUiState
import com.smarthome.hume.core.model.RoomUi
import com.smarthome.hume.core.model.SolarDay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Trang thai goi y AI cho SuggestCard. */
sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Loaded(val tips: List<AiTip>) : AiUiState
    /** Chua cau hinh / loi mang / parse that bai -> dung rule-based. */
    data object Unavailable : AiUiState
}

/** UI-only state (chon phong, sheet, tim kiem) — du lieu that o HomeRepository. */
data class Snack(
    val msg: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
)

data class HomeScreenUi(
    val selectedRoom: RoomUi? = null,
    val lightsOpen: Boolean = false,
    val securityExpanded: Boolean = false,
    val snackbar: Snack? = null,
    val isRefreshing: Boolean = false,
)

/** Lat cat header trang Nha: chi doi khi ten/avatar/ket noi doi. */
@Immutable
data class HomeHeaderUi(
    val userName: String = "",
    val avatarUrl: String? = null,
    val userKey: String = "",
    val connectionState: ConnectionState = ConnectionState.Disconnected,
)

/** Lat cat the dien mat troi tuan. */
@Immutable
data class HomeSolarUi(
    val week: List<SolarDay> = emptyList(),
    val todayKwh: Double? = null,
)

class HomeViewModel(
    private val repo: HomeRepository,
) : ViewModel() {

    val state: StateFlow<HomeUiState> = repo.homeState

    // ---- Lat cat state theo muc/the (2027-01-02, dao lop state) ----
    // Truoc day HomeScreen collect toan bo HomeUiState + entityStates o
    // dinh: moi tick entity (pin realtime 0,5s, cam bien...) recompose
    // ca trang, the con nhan List/Map unstable nen khong skip duoc.
    // Nay moi muc collect lat cat rieng qua map + distinctUntilChanged:
    // tick chi cham muc nao gia tri that su doi (equals), cac muc con
    // lai khong recompose ke ca khi dang animation.
    private fun <T> slice(transform: (HomeUiState) -> T): StateFlow<T> =
        state.map(transform).distinctUntilChanged().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            transform(state.value),
        )

    val header: StateFlow<HomeHeaderUi> = slice {
        HomeHeaderUi(it.userName, it.avatarUrl, it.userKey, it.connectionState)
    }
    val alarm: StateFlow<AlarmUi?> = slice { it.alarm }
    val lightsOnCount: StateFlow<Int> = slice { it.lightsOn.size }
    val lightsOn: StateFlow<List<DeviceUi>> = slice { it.lightsOn }
    val solar: StateFlow<HomeSolarUi> = slice {
        HomeSolarUi(it.solarWeek, it.solarTodayKwh)
    }
    val battery: StateFlow<BatteryUi> = slice { it.battery }
    val rooms: StateFlow<List<RoomUi>> = slice { it.rooms }
    val notifications: StateFlow<List<HomeNotification>> =
        slice { it.notifications }

    /** Goi y rule-based tinh san ngoai composition, chi phat khi doi. */
    val suggestTips: StateFlow<List<SuggestTip>> = slice { buildSuggestTips(it) }
    val batterySoc: StateFlow<Int> = slice { it.battery.soc }

    /** (Batch D, GAP-07) Trang thai tho HA cho the mo rong trong phong. */
    val entityStates: StateFlow<Map<String, com.smarthome.hume.core.model.HomeEntity>> =
        repo.entityStates

    private val _ui = MutableStateFlow(HomeScreenUi())
    val ui: StateFlow<HomeScreenUi> = _ui.asStateFlow()

    private val aiRepository: AiRepository = HumeGraph.get().aiRepository

    /** Goi y AI: Idle -> Loading -> Loaded | Unavailable (fallback rule-based). */
    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    init {
        viewModelScope.launch { repo.refreshSolarWeek() }
        // Doi state co data that (da ket noi HA) roi moi goi AI 1 lan
        viewModelScope.launch {
            val ready = try {
                state.first { it.connected && it.rooms.isNotEmpty() }
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            if (ready) {
                refreshAiTips()
            }
        }
    }

    /** Goi AI phan tich nha; that bai -> Unavailable, SuggestCard dung luat co san. */
    fun refreshAiTips() {
        if (_aiState.value == AiUiState.Loading) return
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            val tips = try {
                aiRepository.analyzeHome(state.value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
            _aiState.value =
                if (tips.isNotEmpty()) AiUiState.Loaded(tips) else AiUiState.Unavailable
        }
    }

    // ----- actions (uy thac xuong repo) -----
    fun toggle(entityId: String) {
        repo.toggle(entityId)
        // (N-09) Len rua bat (nguon/bat dau/3 tang cuong): refetch 12 entity
        // o 1s + 4s sau lenh, nhu iOS refreshAfterCommand(). Len khac khong refetch.
        if (entityId in DishwasherPrograms.cardEntityIds) repo.refreshDishwasherAfterCommand()
    }
    /** (Batch D, GAP-08) Ghi number + datapoint LocalTuya cho the rua bat. */
    fun setNumber(entityId: String, value: Double) {
        repo.setNumber(entityId, value)
        // (N-09) Len rua bat (nuoc mem DP 106 / hen gio DP 8): refetch nhu tren.
        if (entityId in DishwasherPrograms.cardEntityIds) repo.refreshDishwasherAfterCommand()
    }
    fun setLocalTuyaDp(deviceId: String, dp: Int, value: String) {
        repo.setLocalTuyaDp(deviceId, dp, value)
        // (N-09) Chon chuong trinh rua bat (DP 6): refetch nhu tren.
        if (deviceId == DishwasherPrograms.deviceId) repo.refreshDishwasherAfterCommand()
    }
    fun setBrightness(entityId: String, percent: Int) = repo.setLightBrightness(entityId, percent)
    /** (Batch D, GAP-09) Mau RGB + hieu ung cho the den mo rong. */
    fun setLightRgb(entityId: String, r: Int, g: Int, b: Int) = repo.setLightRgb(entityId, r, g, b)
    fun setLightEffect(entityId: String, effect: String) = repo.setLightEffect(entityId, effect)
    fun setClimateTemp(entityId: String, temp: Double) = repo.setClimateTemp(entityId, temp)
    fun setHvacMode(entityId: String, mode: String) = repo.setHvacMode(entityId, mode)
    fun toggleClimate(entityId: String) = repo.toggleClimate(entityId)
    /** (GAP-30) Bat/tat toan bo den 1 phong bang 1 lenh; wiring o
     * HomeScreen.kt:302 (onToggleLights) do worker khac noi sau. */
    fun toggleRoomLights(entityIds: List<String>) = repo.toggleRoomLights(entityIds)

    fun armAlarm(mode: String, label: String) {
        repo.alarmArm(mode)
        showSnack("Đã kích hoạt: $label")
    }
    fun disarmAlarm() {
        repo.alarmDisarm()
        showSnack("Đã tắt báo động")
    }

    fun turnOffAllLights() {
        val n = turnOffAllLightsSilent()
        showSnack("Đã tắt $n đèn")
    }

    private fun turnOffAllLightsSilent(): Int {
        val ids = state.value.lightsOn.map { it.entityId }
        ids.forEach { repo.toggle(it) }
        return ids.size
    }

    /** FAB "Bat den": bat den cac phong dang tat + snackbar demo "Da bat den". */
    fun turnOnAllLights() {
        val ids = state.value.rooms.flatMap { it.devices }
            .filter { it.entityId.startsWith("light.") && !it.isOn }
            .map { it.entityId }.distinct()
        ids.forEach { repo.toggle(it) }
        showSnack("Đã bật đèn", "Hoàn tác") {
            ids.forEach { repo.toggle(it) }
            showSnack("Đã hoàn tác")
        }
    }

    /** FAB "Dieu hoa 26°": dat 26° cho moi dieu hoa + snackbar demo. */
    fun ac26() {
        val climates = state.value.rooms.mapNotNull { it.climate?.entityId }
        climates.forEach { repo.setClimateTemp(it, 26.0) }
        showSnack("Đã bật điều hoà 26°", "Hoàn tác") {
            showSnack("Đã hoàn tác")
        }
    }

    /** FAB "Bat an ninh": arm away + snackbar demo "Da bat an ninh". */
    fun armAwayQuick() {
        repo.alarmArm("away")
        showSnack("Đã bật an ninh", "Hoàn tác") {
            repo.alarmDisarm()
            showSnack("Đã hoàn tác")
        }
    }

    /** FAB: tiet kiem dien — goi SAU dialog xac nhan "Bat tiet kiem dien?". */
    fun ecoMode() {
        turnOffAllLightsSilent()
        showSnack("Đã bật tiết kiệm điện", "Hoàn tác") {
            showSnack("Đã tắt tiết kiệm điện")
        }
    }

    /** Pull-to-refresh: tai lai du lieu (demo #ptr morphloader). */
    fun refresh() {
        _ui.update { it.copy(isRefreshing = true) }
        repo.refreshSolarWeek()
        viewModelScope.launch {
            kotlinx.coroutines.delay(1200)
            _ui.update { it.copy(isRefreshing = false) }
        }
    }

    // ----- ui state -----
    fun selectRoom(room: RoomUi?) = _ui.update { it.copy(selectedRoom = room) }
    fun openLights(v: Boolean) = _ui.update { it.copy(lightsOpen = v) }
    fun toggleSecurity() = _ui.update { it.copy(securityExpanded = !it.securityExpanded) }
    fun collapseSecurity() = _ui.update { it.copy(securityExpanded = false) }
    fun showSnack(msg: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) =
        _ui.update { it.copy(snackbar = Snack(msg, actionLabel, onAction)) }
    fun clearSnack() = _ui.update { it.copy(snackbar = null) }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer { HomeViewModel(HumeGraph.get().homeRepository) }
        }
    }
}
