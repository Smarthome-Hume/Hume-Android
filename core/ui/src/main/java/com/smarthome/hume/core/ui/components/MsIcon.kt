package com.smarthome.hume.core.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Icon Lucide stroke 1.75 dong nhat (net manh mem, dau tron) — thay
 * toan bo Material Symbols font + Font Awesome + material-icons-
 * extended (user chot 02/01/2027). [filled] khong con doi stroke:
 * chon phan biet bang mau/pill (user phan dam/nhat 02/01/2027).
 * CHUAN CO (audit 02/01/2027): glyph/disc = 0.5 (disc48->24, 44->22,
 * 40->20, 36->18, 32->16); icon tran tier 16/20/24dp; disc tron nen
 * tonal lech bac ro voi nen the sang/toi, bat/tat. Kich thuoc theo
 * modifier (thuong Modifier.size), mac dinh 24dp.
 */
@Composable
fun MsIcon(
    glyph: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    filled: Boolean = false,
) {
    Icon(
        imageVector = LucideIcons.get(glyph, filled),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

@Composable
fun MsIcon(
    glyph: Any,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    filled: Boolean = false,
) {
    when (glyph) {
        is String -> MsIcon(glyph, contentDescription, modifier, tint, filled)
        is ImageVector -> Icon(
            imageVector = glyph,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint,
        )
        else -> error("Unsupported icon type: ${glyph::class.qualifiedName}")
    }
}

/**
 * Bang icon: ten field giu nguyen nhu thoi Material Symbols de key da
 * luu trong override/picker/config khong vo; gia tri la ten icon Lucide
 * (xem LucideIcons). Them icon moi: them field o day + ten Lucide
 * tuong ung vao bang sinh LucideIcons.
 */
object Ms {
    val ac_unit = "air-vent"
    val add = "plus"
    val arrow_back = "arrow-left"
    val auto_awesome = "sparkles"
    val bathtub = "bath"
    val battery_0_bar = "custom-battery-0"
    val battery_1_bar = "custom-battery-1"
    val battery_2_bar = "custom-battery-2"
    val battery_3_bar = "custom-battery-3"
    val battery_4_bar = "custom-battery-4"
    val battery_5_bar = "custom-battery-5"
    val battery_6_bar = "custom-battery-6"
    val battery_alert = "battery-exclamation-point"
    val battery_charging_full = "battery-charging"
    val battery_full = "battery-full"
    val archive = "archive"
    val bed = "bed-double"
    val bedtime = "moon-star"
    val bolt = "zap"
    val check = "check"
    val chevron_right = "chevron-right"
    val child_care = "baby"
    val close = "x"
    val cooking = "cooking-pot"
    val dark_mode = "moon"
    val desk = "lamp-desk"
    val device_thermostat = "thermometer"
    val dishwasher = "custom-dishwasher"
    val donut_large = "donut"
    val door_front = "door-closed"
    val electric_meter = "gauge"
    val error = "circle-exclamation-point"
    val expand_more = "chevron-down"
    val edit = "pencil"
    val delete = "trash"
    val grid_view = "layout-grid"
    val add_box = "square-plus"
    val edit_note = "notebook-pen"
    val keyboard_arrow_up = "chevron-up"
    val keyboard_arrow_down = "chevron-down"
    val fiber_manual_record = "circle-dot"
    val flight_takeoff = "plane-takeoff"
    val fullscreen = "maximize"
    val home = "house"
    val info = "info"
    val key = "key-round"
    val language = "languages"
    val light_mode = "sunrise"
    val lightbulb = "lightbulb"
    val link = "link"
    val local_laundry_service = "washing-machine"
    val lock = "lock"
    val logout = "log-out"
    val meeting_room = "door-closed"
    val mic = "mic"
    val notifications = "bell"
    val notifications_off = "bell-off"
    val palette = "palette"
    val person = "user-round"
    val person_search = "user-search"
    val photo_camera = "camera"
    val photo_library = "image"
    val play_circle = "circle-play"
    val power = "power"
    val power_settings_new = "circle-power"
    val remove = "minus"
    val search = "search"
    val sensors = "radar"
    val settings_remote = "custom-remote"
    val shield = "shield"
    val signal_cellular_alt = "signal-high"
    val smoke_free = "alarm-smoke"
    val solar_power = "solar-panel"
    val soup_kitchen = "soup"
    val stairs = "custom-stairs"
    val thermostat = "thermometer"
    val videocam = "video"
    val visibility = "eye"
    val visibility_off = "eye-off"
    val water_drop = "droplet"
    val wb_sunny = "sun"
    val weekend = "sofa"
    val whatshot = "flame"
    val wifi = "wifi"
    val remote_gen = "custom-remote"
    val snowflake = "snowflake"
    val lock_open = "lock-open"
    val door_open = "door-open"
    val air_purifier_gen = "wind"
    val airwave = "audio-waveform"
    val blinds = "blinds"
    val blinds_closed = "blinds"
    val cell_tower = "radio-tower"
    val chair = "armchair"
    val coffee = "coffee"
    val curtains = "custom-curtains"
    val curtains_closed = "custom-curtains-closed"
    val desktop_windows = "app-window"
    val directions_walk = "footprints"
    val door_back = "door-closed"
    val door_sliding = "door-open"
    val eco = "leaf"
    val electrical_services = "plug-zap"
    val energy = "zap"
    val ev_station = "ev-charger"
    val faucet = "faucet"
    val filter = "funnel"
    val flashlight_off = "flashlight-off"
    val flashlight_on = "flashlight"
    val flatware = "utensils"
    val floor_lamp = "lamp-floor"
    val garage = "warehouse"
    val graphic_eq = "audio-lines"
    val heat_pump = "thermometer-sun"
    val humidity_high = "droplets"
    val humidity_low = "droplet"
    val humidity_mid = "droplets"
    val humidity_percentage = "droplets"
    val light_group = "lamp-ceiling"
    val lightbulb_2 = "lightbulb"
    val lightbulb_circle = "lightbulb"
    val local_cafe = "coffee"
    val local_gas_station = "fuel"
    val microwave_gen = "microwave"
    val mode_heat = "heater"
    val monitor = "monitor"
    val music_note = "custom-music"
    val outlet = "plug"
    val oven_gen = "custom-oven"
    val pool = "waves-ladder"
    val print = "printer"
    val restaurant = "chef-hat"
    val scanner = "scan-line"
    val shower = "shower-head"
    val speaker = "speaker"
    val speaker_group = "volume-2"
    val speed = "gauge"
    val sports_esports = "gamepad-2"
    val sprinkler = "custom-sprinkler"
    val stockpot = "cooking-pot"
    val switch_left = "toggle-left"
    val switch_right = "toggle-right"
    val table_lamp = "lamp-desk"
    val table_restaurant = "table-2"
    val thermometer = "thermometer"
    val toggle_off = "toggle-left"
    val toggle_on = "toggle-right"
    val tv = "tv"
    val vacuum = "robot-vacuum"
    val water_heater = "heater"
    val water_pump = "custom-pump"
    val waves = "waves-horizontal"
    val wb_twilight = "sunset"
    val window = "app-window"
}
