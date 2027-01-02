package com.smarthome.hume.core.data

import com.smarthome.hume.core.model.BatterySnapshot
import com.smarthome.hume.core.model.EnergyUiState
import kotlinx.coroutines.flow.StateFlow

/** Nguon du lieu cho tab Dien (demo v4) — UI chi doc state nay. */
interface EnergyRepository {
    val energyState: StateFlow<EnergyUiState>

    /**
     * Snapshot pin ESP dung chung (v122, BatteryStateStore o :app) —
     * Powerwall doc truc tiep tu day de payload he/pack cung nguon voi
     * the pin/node Pin (feature khong import duoc :app).
     */
    val batterySnapshot: StateFlow<BatterySnapshot>

    fun toggle(entityId: String)
    fun setNumber(entityId: String, value: Double)
    fun setTime(entityId: String, time: String)
    fun refreshHistory()
    /** Buoc lai danh sach thiet bi tu entities hien tai (port iOS DevicesCard 15s task). */
    fun refreshDevices()
}
