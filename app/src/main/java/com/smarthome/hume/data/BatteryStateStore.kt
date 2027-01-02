package com.smarthome.hume.data

import com.smarthome.hume.core.model.BatteryEspIds
import com.smarthome.hume.core.model.BatteryFlowState
import com.smarthome.hume.core.model.BatteryPackReading
import com.smarthome.hume.core.model.BatterySnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * BatteryStateStore — nguon su that duy nhat cho moi hien thi
 * pin/Powerwall (port iOS v122 `BatteryStateStore` trong
 * Hume/Core/BatteryFlowState.swift @6296142; nguyen tac chung xem
 * KDoc [BatteryFlowState] o core:model).
 *
 * Nuoi boi HomeAssistantRepository tu MOI duong entity HA ve:
 * WS realtime T0 (onIncomingState, truoc bucket render), diem
 * chung applyUpdates (REST don, seed watched tu cache, flush
 * bucket), seed snapshot dia + REST /api/states. View/Repository
 * chi doc [snapshot]; khong noi nao tu suy sac/xa/nghi tu sensor
 * rieng (Solis chi con kWh ngay + dieu khien inverter + luoi).
 *
 * So W/A/SOC realtime khong giu nhip; nhan [BatterySnapshot.state]
 * (va state tung pack) giu toi thieu 3 s qua [LabelStabilizer]
 * (timer tu ap khi du nhip ke ca ESP khong gui mau moi).
 * Duong = Sac, am = Xa, dung 0 = Nghi, khong vung chet; ap danh
 * dinh 51,2 V khi sensor ap chua ve.
 *
 * Thread-safe: ingest goi tu thread WS/REST/build; moi thay doi
 * snapshot duoi [lock], timer nhan cung vao [lock] khi ap.
 */
object BatteryStateStore {

    /** Nhip giu nhan toi thieu (ms) — re-export tu core:model. */
    const val LABEL_HOLD_MS: Long = BatteryEspIds.LABEL_HOLD_MS

    /** Ap danh dinh 51,2 V khi thieu ap ESP. */
    const val NOMINAL_VOLTAGE_V: Double = BatteryEspIds.NOMINAL_VOLTAGE_V

    // Entity nguon ESP (he + pack) — re-export tu core:model de
    // noi goi trong app khong phai biet BatteryEspIds.
    const val SYSTEM_SOC_ID: String = BatteryEspIds.SYSTEM_SOC_ID
    const val SYSTEM_CURRENT_ID: String = BatteryEspIds.SYSTEM_CURRENT_ID
    const val SYSTEM_VOLTAGE_ID: String = BatteryEspIds.SYSTEM_VOLTAGE_ID

    /** (key pack master/s1/s3/s4, prefix entity ESP). */
    val PACK_PREFIXES: List<Pair<String, String>> = BatteryEspIds.PACK_PREFIXES

    /** Moi entity store can watch LUON (realtime T0). */
    val WATCHED_IDS: Set<String> = BatteryEspIds.WATCHED_IDS

    private val lock = Any()
    private val _snapshot = MutableStateFlow(BatterySnapshot())

    /** Anh chup pin he + tung pack, cap nhat realtime T0. */
    val snapshot: StateFlow<BatterySnapshot> = _snapshot.asStateFlow()

    /** Scope rieng cho timer giu nhan (song suot doi app). */
    private val timerScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val systemStabilizer = LabelStabilizer()
    private val packStabilizers = HashMap<String, LabelStabilizer>()
    private val packChargeLimits = HashMap<String, Double>()
    private val packDischargeLimits = HashMap<String, Double>()

    /**
     * Nuoi store tu mot entity HA doi trang thai (WS/REST/seed).
     * Entity ngoai danh sach ESP bi bo qua ngay; state khong phai
     * so (unavailable/unknown) cung bo qua, giu mau cu.
     */
    fun ingest(entityId: String, raw: String) {
        val value = raw.toDoubleOrNull() ?: return
        synchronized(lock) {
            when (entityId) {
                SYSTEM_SOC_ID -> update { it.copy(soc = value) }
                SYSTEM_CURRENT_ID -> {
                    val rawState = BatteryFlowState.fromCurrentA(value)
                    update {
                        it.copy(
                            currentA = value,
                            powerW = powerW(voltageV = it.voltageV, currentA = value),
                            rawState = rawState,
                        )
                    }
                    systemStabilizer.offer(rawState) { next ->
                        update { it.copy(state = next) }
                    }
                }
                SYSTEM_VOLTAGE_ID -> update {
                    it.copy(
                        voltageV = value,
                        powerW = powerW(voltageV = value, currentA = it.currentA),
                    )
                }
                else -> ingestPack(entityId, value)
            }
        }
    }

    /** Seed tu cache snapshot/REST luc khoi dong (truoc WS). */
    fun seed(states: Map<String, String>) {
        for (id in WATCHED_IDS) {
            states[id]?.let { ingest(id, it) }
        }
    }

    /** Cong suat co dau (W): ap (thieu thi danh dinh) x dong. */
    private fun powerW(voltageV: Double?, currentA: Double?): Double? =
        currentA?.let { (voltageV ?: NOMINAL_VOLTAGE_V) * it }

    /** Cap nhat snapshot duoi [lock] (noi goi da giu lock). */
    private inline fun update(transform: (BatterySnapshot) -> BatterySnapshot) {
        _snapshot.value = transform(_snapshot.value)
    }

    /** Entity pack: soc/current/voltage + gioi han dong tung pack. */
    private fun ingestPack(entityId: String, value: Double) {
        val (packKey, prefix) = PACK_PREFIXES.firstOrNull {
            entityId.startsWith(it.second)
        } ?: return
        when (entityId.removePrefix(prefix)) {
            "soc" -> updatePack(packKey) { it.copy(soc = value) }
            "voltage" -> updatePack(packKey) {
                it.copy(
                    voltageV = value,
                    powerW = powerW(voltageV = value, currentA = it.currentA),
                )
            }
            "current" -> {
                val rawPackState = BatteryFlowState.fromCurrentA(value)
                updatePack(packKey) {
                    it.copy(
                        currentA = value,
                        powerW = powerW(voltageV = it.voltageV, currentA = value),
                    )
                }
                val stabilizer = packStabilizers.getOrPut(packKey) { LabelStabilizer() }
                stabilizer.offer(rawPackState) { next ->
                    updatePack(packKey) { it.copy(state = next) }
                }
            }
            // Gioi han he = tong cac pack da bao (nhu payload sys iOS).
            "charge_current_limit" -> {
                packChargeLimits[packKey] = value
                val total = packChargeLimits.values.sum()
                update { it.copy(chargeLimitA = total) }
            }
            "discharge_current_limit" -> {
                packDischargeLimits[packKey] = value
                val total = packDischargeLimits.values.sum()
                update { it.copy(dischargeLimitA = total) }
            }
            // Key khac cua pack (cell_max, full_charge_cap, py_*...)
            // khong thuoc contract store — bo qua.
            else -> Unit
        }
    }

    /** Sua mot pack trong snapshot (noi goi da giu [lock]). */
    private fun updatePack(
        packKey: String,
        transform: (BatteryPackReading) -> BatteryPackReading,
    ) {
        update { snap ->
            val current = snap.packs[packKey] ?: BatteryPackReading()
            snap.copy(packs = snap.packs + (packKey to transform(current)))
        }
    }

    /**
     * Giu nhan toi thieu [LABEL_HOLD_MS]: nhan dau tien ap ngay;
     * doi nhan chi khi nhan hien tai da dung du nhip VA trang thai
     * tho van la ung vien luc het nhip (timer tu ap ke ca khi ESP
     * khong gui mau moi). So lieu khong qua day.
     *
     * Moi ham phai goi duoi [lock]; timer cung vao [lock] khi ap
     * nen [apply] luon chay duoi lock.
     */
    private class LabelStabilizer {
        private var displayed: BatteryFlowState? = null
        private var sinceMs: Long = 0L
        private var pending: BatteryFlowState? = null
        private var job: Job? = null

        fun offer(raw: BatteryFlowState, apply: (BatteryFlowState) -> Unit) {
            val current = displayed
            if (current == null) {
                displayed = raw
                sinceMs = System.currentTimeMillis()
                apply(raw)
                return
            }
            if (raw == current) {
                pending = null
                job?.cancel()
                job = null
                return
            }
            pending = raw
            val elapsedMs = System.currentTimeMillis() - sinceMs
            if (elapsedMs >= LABEL_HOLD_MS) {
                commit(raw, apply)
                return
            }
            // Hen ap khi du nhip neu ung vien con nguyen luc do.
            job?.cancel()
            val waitMs = LABEL_HOLD_MS - elapsedMs
            job = timerScope.launch {
                delay(waitMs)
                synchronized(lock) {
                    if (pending == raw) commit(raw, apply)
                }
            }
        }

        private fun commit(next: BatteryFlowState, apply: (BatteryFlowState) -> Unit) {
            displayed = next
            sinceMs = System.currentTimeMillis()
            pending = null
            job?.cancel()
            job = null
            apply(next)
        }
    }
}
