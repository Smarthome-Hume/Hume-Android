package com.smarthome.hume.feature.energy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.smarthome.hume.core.data.EnergyRepository
import com.smarthome.hume.core.data.HumeGraph
import com.smarthome.hume.core.model.BatteryControl
import com.smarthome.hume.core.model.BatteryInfo
import com.smarthome.hume.core.model.EnergyCost
import com.smarthome.hume.core.model.EnergyDevice
import com.smarthome.hume.core.model.EnergyDonutSlice
import com.smarthome.hume.core.model.EnergyFlowState
import com.smarthome.hume.core.model.EnergyPowerRow
import com.smarthome.hume.core.model.EnergyTier
import com.smarthome.hume.core.model.EnergyUiState
import com.smarthome.hume.core.model.EnergyWeekPoint
import com.smarthome.hume.core.model.EntityToggleState
import com.smarthome.hume.core.model.LowBatteryDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Thu tu theo iOS (M3EEnergyView allCases: solar -> electric -> water).
// Batch C them Water (GAP-01); mac dinh van la Dien luoi nhu iOS
// (.electric), khong phai tab dau tien.
enum class EnergySubTab { Solar, Electric, Water }
enum class DeviceMode { Power, Energy }

data class EnergyScreenUi(
    val tab: EnergySubTab = EnergySubTab.Electric,
    val deviceMode: DeviceMode = DeviceMode.Power,
    val chargeOpen: Boolean = false,
    val dischargeOpen: Boolean = false,
    val snackbar: String? = null,
)

/** Slice cho banner mat/co dien: chi 2 boolean EnergyScreen can. */
data class GridAlertInput(
    val gridOn: Boolean = true,
    val valid: Boolean = false,
)

/** Slice the Thiet bi: che do + dung danh sach cua che do do. */
data class DeviceListSlice(
    val mode: DeviceMode = DeviceMode.Power,
    val devices: List<EnergyDevice> = emptyList(),
)

/** Slice headline the tuan nuoc: lit hom nay + nhiet do. */
data class WaterHeadline(
    val todayLiters: Double = 0.0,
    val tempC: Double = 0.0,
)

/** Slice luoi sensor nuoc (khong gom TDS/lit/nhiet do cua the khac). */
data class WaterSensors(
    val filterPct: Double = 0.0,
    val filterLiters: Double = 0.0,
    val filterMinutesAgo: Int? = null,
    val pumpOn: Boolean = false,
    val pumpMinutesAgo: Int? = null,
    val waterInOn: Boolean = false,
    val waterInMinutesAgo: Int? = null,
    val waterUseOn: Boolean = false,
    val waterUseMinutesAgo: Int? = null,
)

class EnergyViewModel(
    private val repo: EnergyRepository,
) : ViewModel() {

    val state: StateFlow<EnergyUiState> = repo.energyState

    private val _ui = MutableStateFlow(EnergyScreenUi())
    val ui: StateFlow<EnergyScreenUi> = _ui.asStateFlow()

    // ---- Slice theo the/muc (map + distinctUntilChanged + stateIn) ----
    // Truoc day EnergyScreen collect ca [state]/[ui] o dinh roi truyen
    // xuong tung tab/the: entity tick realtime (cong suat pin/luoi...)
    // lam ca subtree recompose, va param List/Map/data class chua List
    // la unstable nen the con khong skip duoc. Gio moi the collect
    // dung slice cua minh o la: tick chi cham the nao co du lieu doi
    // that (distinct so bang equals — repository dung list/map moi
    // moi emission, noi dung bang nhau thi khong emit).
    // WhileSubscribed(5_000): slice chi chay khi co the dang hien;
    // gia tri khoi tao lay tu state hien tai nen khong nhap nhay 0.
    private fun <T> energySlice(
        transform: (EnergyUiState) -> T,
    ): StateFlow<T> = state
        .map(transform)
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            transform(state.value),
        )

    private fun <T> uiSlice(
        transform: (EnergyScreenUi) -> T,
    ): StateFlow<T> = _ui
        .map(transform)
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            transform(_ui.value),
        )

    /** Tab dang chon — EnergyScreen chi can cai nay tu [ui]. */
    val tab: StateFlow<EnergySubTab> = uiSlice { it.tab }
    val chargeOpen: StateFlow<Boolean> = uiSlice { it.chargeOpen }
    val dischargeOpen: StateFlow<Boolean> = uiSlice { it.dischargeOpen }

    /** Banner dien luoi + may bom o EnergyScreen. */
    val gridAlertInput: StateFlow<GridAlertInput> = energySlice { s ->
        val raw = s.flow.inverterStatus.trim().lowercase()
        GridAlertInput(
            gridOn = s.flow.gridOn,
            valid = raw.isNotEmpty() && raw != "unavailable" &&
                raw != "unknown" && raw != "none",
        )
    }
    val pumpOn: StateFlow<Boolean> = energySlice { it.water.pumpOn }

    // Tab Dien luoi (EnergyConsTab), moi the mot slice.
    val week: StateFlow<List<EnergyWeekPoint>> = energySlice { it.week }
    val homeDailyLiveKwh: StateFlow<Double> =
        energySlice { it.homeDailyLiveKwh }
    val cost: StateFlow<EnergyCost> = energySlice { it.cost }
    val powerRows: StateFlow<List<EnergyPowerRow>> =
        energySlice { it.powerRows }
    val donut: StateFlow<List<EnergyDonutSlice>> = energySlice { it.donut }
    val donutTotalKwh: StateFlow<Double> = energySlice { it.donutTotalKwh }
    val lowBatteries: StateFlow<List<LowBatteryDevice>> =
        energySlice { it.lowBatteries }
    val devices: StateFlow<DeviceListSlice> = combine(state, _ui) { s, ui ->
        DeviceListSlice(
            mode = ui.deviceMode,
            devices = if (ui.deviceMode == DeviceMode.Power) {
                s.powerDevices
            } else {
                s.energyDevices
            },
        )
    }.distinctUntilChanged().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        DeviceListSlice(
            mode = _ui.value.deviceMode,
            devices = if (_ui.value.deviceMode == DeviceMode.Power) {
                state.value.powerDevices
            } else {
                state.value.energyDevices
            },
        ),
    )

    // Tab Dien mat troi (EnergySolarTab).
    /** SOC nguyen cho icon pin cua expander Sac/Xa (khong tick theo phan le). */
    val batterySocInt: StateFlow<Int> =
        energySlice { it.battery.soc.roundToInt() }
    val battery: StateFlow<BatteryInfo> = energySlice { it.battery }
    val chargeControls: StateFlow<List<BatteryControl>> =
        energySlice { it.chargeControls }
    val dischargeControls: StateFlow<List<BatteryControl>> =
        energySlice { it.dischargeControls }
    val flow: StateFlow<EnergyFlowState> = energySlice { it.flow }
    val tiers: StateFlow<List<EnergyTier>> = energySlice { it.tiers }
    val loadTotalKw: StateFlow<Double> = energySlice { it.loadTotalKw }

    // Tab Nuoc RO (EnergyWaterTab): tach theo the de bom bat/tat
    // khong recompose the tuan/TDS va nguoc lai.
    val waterHeadline: StateFlow<WaterHeadline> = energySlice {
        WaterHeadline(it.water.todayLiters, it.water.tempC)
    }
    val waterTds: StateFlow<Double> = energySlice { it.water.tds }
    val waterSensors: StateFlow<WaterSensors> = energySlice {
        WaterSensors(
            filterPct = it.water.filterPct,
            filterLiters = it.water.filterLiters,
            filterMinutesAgo = it.water.filterMinutesAgo,
            pumpOn = it.water.pumpOn,
            pumpMinutesAgo = it.water.pumpMinutesAgo,
            waterInOn = it.water.waterInOn,
            waterInMinutesAgo = it.water.waterInMinutesAgo,
            waterUseOn = it.water.waterUseOn,
            waterUseMinutesAgo = it.water.waterUseMinutesAgo,
        )
    }
    val waterWeek: StateFlow<List<EnergyWeekPoint>> =
        energySlice { it.waterWeek }

    /** Chi subscribe khi InsightPopup dang mo (host o EnergyScreen). */
    val toggleStates: StateFlow<Map<String, EntityToggleState>> =
        energySlice { it.toggleStates }

    init {
        viewModelScope.launch { repo.refreshHistory() }
    }

    fun setTab(tab: EnergySubTab) = _ui.update { it.copy(tab = tab) }
    fun setDeviceMode(mode: DeviceMode) = _ui.update { it.copy(deviceMode = mode) }
    fun toggleCharge() = _ui.update { it.copy(chargeOpen = !it.chargeOpen) }
    fun toggleDischarge() = _ui.update { it.copy(dischargeOpen = !it.dischargeOpen) }

    fun toggle(entityId: String) = repo.toggle(entityId)
    /** Quet lai thiet bi moi 15s (port iOS DevicesCard.task). */
    fun refreshDevices() = repo.refreshDevices()
    fun setNumber(entityId: String, value: Double) = repo.setNumber(entityId, value)
    fun setTime(entityId: String, time: String) = repo.setTime(entityId, time)

    fun showSnack(msg: String) = _ui.update { it.copy(snackbar = msg) }
    fun clearSnack() = _ui.update { it.copy(snackbar = null) }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer { EnergyViewModel(HumeGraph.get().energyRepository) }
        }
    }
}
