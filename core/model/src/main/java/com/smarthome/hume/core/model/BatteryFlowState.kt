package com.smarthome.hume.core.model

import androidx.compose.runtime.Immutable

/**
 * BatteryFlowState — NGUYEN TAC CHUNG trang thai pin (port iOS v122
 * `Hume/Core/BatteryFlowState.swift` @6296142, user 02/01/2027:
 * dong bo nghi/sac/xa toan app, nguon sensor Powerwall qua ESP vi
 * realtime).
 *
 * 1. MOT enum trang thai dung chung: CHARGING / DISCHARGING /
 *    RESTING. The hieu nang pin, node nang luong, Powerwall (he +
 *    tung pack), beam vien, nhan/mau/icon, thoi gian sac/xa, Brief,
 *    popup/goi y — tat ca doc tu BatteryStateStore (app/data),
 *    khong noi nao tu suy tu sensor rieng.
 * 2. MOT nguon so lieu pin hien thi: ESP/BMS Powerwall.
 *    He: sensor.powerwall_bms_master_py_system_soc /
 *        py_system_current / py_system_voltage
 *        (cong suat he = ap x dong).
 *    Pack: sensor.powerwall_bms_<pack>_soc/current/voltage.
 *    Solis chi con: nang luong sac/xa HOM NAY (kWh ngay, ESP khong
 *    co), cai dat/dieu khien inverter (backup SOC, nguong ep xa,
 *    expander Sac/Xa pin), trang thai luoi, lich su 24h.
 * 3. Nguong: duong = Sac, am = Xa, dung 0 = Nghi. Sac 1 W la Sac,
 *    xa 1 W la Xa. Bo vung chet 0-5 W (the pin cu) va +-0,05 A
 *    (Powerwall cu). Dau dong BMS theo firmware ESP (sac +, xa -)
 *    — KHONG dao dau o app.
 * 4. Chong nhay nhan quanh 0: nhan trang thai HIEN THI giu toi
 *    thieu [BatteryEspIds.LABEL_HOLD_MS] (3 s) truoc khi doi
 *    (BatteryStateStore lo); so W/A/SOC van realtime T0 khong giu.
 * 5. Nghi khong to mau moi noi; Sac/Xa mau phan biet nhat quan
 *    (mau cu the theo be mat).
 */
enum class BatteryFlowState {
    CHARGING,
    DISCHARGING,
    RESTING,
    ;

    val isCharging: Boolean get() = this == CHARGING
    val isDischarging: Boolean get() = this == DISCHARGING
    val isResting: Boolean get() = this == RESTING

    /** Nhan thuong (node, Powerwall, Brief). */
    val label: String
        get() = when (this) {
            CHARGING -> "Đang sạc"
            DISCHARGING -> "Đang xả"
            RESTING -> "Nghỉ"
        }

    /** Nhan pill the hieu nang pin (chu hoa, tracking). */
    val pillLabel: String
        get() = when (this) {
            CHARGING -> "ĐANG SẠC"
            DISCHARGING -> "ĐANG XẢ"
            RESTING -> "NGHỈ"
        }

    companion object {
        /** Suy tu dau cong suat (W), khong vung chet. */
        fun fromPowerW(powerW: Double): BatteryFlowState = when {
            powerW > 0 -> CHARGING
            powerW < 0 -> DISCHARGING
            else -> RESTING
        }

        /** Suy tu dau dong (A), khong vung chet. */
        fun fromCurrentA(currentA: Double): BatteryFlowState = when {
            currentA > 0 -> CHARGING
            currentA < 0 -> DISCHARGING
            else -> RESTING
        }
    }
}

/**
 * Entity nguon ESP + hang so chung cua nguyen tac pin v122.
 * Nam o core:model de moi module (feature modules khong import duoc app)
 * doc cung mot danh sach; BatteryStateStore (app/data) re-export
 * qua companion cua no.
 */
object BatteryEspIds {
    /** Nhip giu nhan toi thieu (ms) — nguyen tac 4 o dau file. */
    const val LABEL_HOLD_MS: Long = 3_000L

    /**
     * Ap danh dinh 51,2 V (16 cell LFP x 3,2 V) — chi dung suy
     * cong suat khi sensor ap ESP chua ve.
     */
    const val NOMINAL_VOLTAGE_V: Double = 51.2

    // Entity nguon ESP (he).
    const val SYSTEM_SOC_ID = "sensor.powerwall_bms_master_py_system_soc"
    const val SYSTEM_CURRENT_ID = "sensor.powerwall_bms_master_py_system_current"
    const val SYSTEM_VOLTAGE_ID = "sensor.powerwall_bms_master_py_system_voltage"

    /**
     * (key pack, prefix entity) — key khop trang Powerwall iOS
     * (`master`/`s1`/`s3`/`s4`), prefix khop entity ESP
     * (master/pack_1/pack_3/pack_4; khong co pack_2).
     */
    val PACK_PREFIXES: List<Pair<String, String>> = listOf(
        "master" to "sensor.powerwall_bms_master_",
        "s1" to "sensor.powerwall_bms_pack_1_",
        "s3" to "sensor.powerwall_bms_pack_3_",
        "s4" to "sensor.powerwall_bms_pack_4_",
    )

    /**
     * Moi entity BatteryStateStore can watch LUON (realtime T0):
     * he + soc/dong/ap/gioi han tung pack. AppHomeRepository union
     * vao watched set o moi tab + ca khi background.
     */
    val WATCHED_IDS: Set<String> = buildSet {
        add(SYSTEM_SOC_ID)
        add(SYSTEM_CURRENT_ID)
        add(SYSTEM_VOLTAGE_ID)
        for ((_, prefix) in PACK_PREFIXES) {
            for (key in listOf(
                "soc", "current", "voltage",
                "charge_current_limit", "discharge_current_limit",
            )) {
                add(prefix + key)
            }
        }
    }
}

/**
 * So lieu mot pack Powerwall tu ESP (realtime, khong giu nhip —
 * chi [state] la nhan da qua nhip giu 3 s). [powerW] do store duy
 * tri = (voltageV ?: ap danh dinh) x currentA, null khi chua co dong.
 */
@Immutable
data class BatteryPackReading(
    val soc: Double? = null,
    val currentA: Double? = null,
    val voltageV: Double? = null,
    val state: BatteryFlowState = BatteryFlowState.RESTING,
    val powerW: Double? = null,
)

/**
 * Anh chup trang thai pin he tu ESP — nguon su that duy nhat cho
 * moi hien thi pin/Powerwall (BatteryStateStore.snapshot).
 * So lieu realtime T0; chi [state] (va state tung pack) qua nhip
 * giu nhan 3 s. [rawState] la trang thai tho theo mau ESP moi
 * nhat (chua giu nhip) — chi de chan doan/test, view khong doc.
 * [powerW] = (voltageV ?: 51,2) x currentA, null khi chua co dong.
 * [chargeLimitA]/[dischargeLimitA] = tong gioi han 4 pack, null
 * khi chua pack nao bao.
 */
@Immutable
data class BatterySnapshot(
    val soc: Double? = null,
    val currentA: Double? = null,
    val voltageV: Double? = null,
    val powerW: Double? = null,
    val state: BatteryFlowState = BatteryFlowState.RESTING,
    val rawState: BatteryFlowState = BatteryFlowState.RESTING,
    val chargeLimitA: Double? = null,
    val dischargeLimitA: Double? = null,
    val packs: Map<String, BatteryPackReading> = emptyMap(),
)
