package com.smarthome.hume.core.model

import androidx.compose.runtime.Immutable

/** San luong dien mat troi 1 ngay (cho bieu do pill 7 ngay). */
@Immutable
data class SolarDay(
    val label: String, // "T2".."CN"
    val kwh: Float,
)

/** Trang thai pin (Solis) — cong thuc giong Hume goc (EnergyDetect): */
@Immutable
data class BatteryUi(
    val soc: Int = 0,
    val powerKw: Double = 0.0,
    val powerW: Double = 0.0, // cong suat W de xac dinh 3 trang thai
    val backupSoc: Int = 20, // number.solis_s6_eh1p_backup_soc_2, mac dinh 20
    val timeText: String? = null, // thoi gian sac/xa con lai theo BatteryTimeCalc v70 (N-03), vd "3h12m" / "—" / "Đã đầy"
    val endTime: String? = null, // "14:30" - gio ket thuc sac/xa
    /**
     * Limit hieu dung cho thanh pin (port iOS f251d8e):
     * - Co dien: backupSoc
     * - Mat dien: overdischarge_soc (nguong ep xa, thuong 5%)
     */
    val effectiveLimit: Int = 20,
    /** Nguong ep xa khi mat dien (sensor.solis_s6_eh1p_overdischarge_soc_2). */
    val overdischargeSoc: Int = 5,
    /**
     * Huong sac/xa da debounce: 1 = sac, -1 = xa, 0 = nghi; null = chua
     * debounce, dung powerW nhu cu. Sensor sensor.battery_power_flow doi
     * dau moi 10-30s (history HA 18/11: -599..+193W) nen pill chay theo dau
     * tuc thoi lat SAC/XA lien tuc — AppHomeRepository chi truyen huong moi
     * vao day sau khi no duy tri lien tuc 30s (user 10:54 18/11).
     * powerW/powerKw giu nguyen raw, chi pill + huong tinh gio doi theo nay.
     */
    val debouncedDir: Int? = null,
) {
    // Hume goc: resting = power 0..5W, discharging = power < 0, charging = power > 5W
    // Khi co debouncedDir thi dung no (da on dinh 30s); khi null giu nguyen logic cu.
    val isResting: Boolean get() = debouncedDir?.let { it == 0 } ?: (powerW in 0.0..5.0)
    val isDischarging: Boolean get() = debouncedDir?.let { it < 0 } ?: (powerW < 0.0)
    val isCharging: Boolean get() = debouncedDir?.let { it > 0 } ?: (!isResting && !isDischarging)
    val statusText: String
        get() = when {
            isResting -> "NGHỈ"
            isDischarging -> "ĐANG XẢ"
            else -> "ĐANG SẠC"
        }
    val reservePct: Int get() = minOf(soc, effectiveLimit)
    val usagePct: Int get() = maxOf(0, soc - effectiveLimit)
    /**
     * SOC thap that: soc duoi limit hieu dung (backupSoc khi co dien,
     * overdischargeSoc khi mat dien) va khong dang sac — port iOS
     * HomeBatteryCard.swift:137 (beamWarning). KHONG so voi reservePct:
     * reservePct = min(soc, limit) nen soc < reservePct khong bao gio
     * dung, beam canh bao SOC thap chet (audit 01/01/2027 dot 1 muc 1).
     */
    val isLowSoc: Boolean get() = !isCharging && soc < effectiveLimit
}

/** Trang thai bao dong. */
@Immutable
data class AlarmUi(
    val entityId: String,
    val state: String, // disarmed / armed_home / armed_away / armed_night / armed_custom_bypass / triggered...
    val label: String, // "Tắt" / "Ở nhà" / ...
    val isArmed: Boolean,
)

/** Thong bao dieu kien (cua moi mo, cam bien moi kich hoat...). */
@Immutable
data class HomeNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeText: String,
    /** So phut tu luc sensor trigger (de gom goi y trung: giu cai gan nhat). */
    val minutesAgo: Int? = null,
)

enum class DeviceKind { Toggle, Climate }

@Immutable
data class DeviceUi(
    val entityId: String,
    val label: String,
    val sub: String,
    val iconKey: String,
    val kind: DeviceKind = DeviceKind.Toggle,
    val isOn: Boolean = false,
    val powerW: Double? = null,
    /** Power sensor cua thiet bi (neu co) — dispatcher the mo rong dung de
     * gate dung nhu iOS (entity hoac powerEntity), khong doan tu ten. */
    val powerEntityId: String? = null,
)

@Immutable
data class ClimateUi(
    val entityId: String,
    val currentTemp: Double? = null,
    val targetTemp: Double? = null,
    val hvacMode: String = "off", // off/cool/heat/auto/fan_only/dry
    val isOn: Boolean = false,
    val modes: List<String> = emptyList(), // hvac_modes HA ho tro
    /** Cong suat W hien tai cua dieu hoa (tu powerEntity, chi khi dang chay). */
    val powerW: Double? = null,
)

@Immutable
data class RoomUi(
    val key: String,
    val name: String,
    val iconKey: String,
    val tempC: Double? = null,
    val humidityPct: Double? = null,
    /** Entity nhiet do/do am cua phong (Dot 3: form sua the phong
     * hien entity that + rebind ap qua entityStates). */
    val tempEntityId: String? = null,
    val humidityEntityId: String? = null,
    val lightEntityId: String? = null,
    val lightOn: Boolean = false,
    val devicesOn: Int = 0,
    val deviceCount: Int = 0,
    val climate: ClimateUi? = null,
    val devices: List<DeviceUi> = emptyList(),
    /** Tong cong suat W cac thiet bi dang chay trong phong (gom dieu hoa). */
    val roomPowerW: Double = 0.0,
)

/** Trang thai ket noi HA cho den neon avatar. */
enum class ConnectionState { Connected, Connecting, Disconnected }

/** Toan bo state trang Nha. */
@Immutable
data class HomeUiState(
    val userName: String = "",
    val avatarUrl: String? = null,
    /** Key luu avatar theo user (user_id HA, fallback ten). */
    val userKey: String = "",
    val connected: Boolean = false,
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val solarWeek: List<SolarDay> = emptyList(),
    val solarTodayKwh: Double? = null,
    val solarNowKw: Double = 0.0,
    val battery: BatteryUi = BatteryUi(),
    val alarm: AlarmUi? = null,
    val lightsOn: List<DeviceUi> = emptyList(),
    val rooms: List<RoomUi> = emptyList(),
    /** Danh sach tim kiem day du: gom ca climate + entity ngoai config tinh,
     * da phan loai dung (dieu hoa / den / o cam / ...). */
    val searchDevices: List<DeviceUi> = emptyList(),
    val notifications: List<HomeNotification> = emptyList(),
    /**
     * Doi tuong Frigate phan loai gan nhat theo sensor chuyen dong:
     * sensor entity_id -> nhan tieng Viet ("người", "ô tô"...).
     * Dung de mo ta chi tiet trong the goi y ("Có người hoạt động lúc 06:25").
     * Rong khi Frigate chua co event gan day -> fallback mo ta chung.
     */
    val motionObjects: Map<String, String> = emptyMap(),
)
