package com.smarthome.hume.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Icon registry dung chung — toan bo Lucide stroke 1.75 (02/01/2027,
 * thay Material Symbols font + Font Awesome + material-icons-extended).
 * Entry String = ten icon Lucide qua [Ms]; entry ImageVector lay truc
 * tiep tu [LucideIcons]. Ten entry giu nguyen de khong vo call site.
 */
object M3EIcons {
    val Light get() = Ms.lightbulb
    val Solar = Ms.wb_sunny
    val Battery = Ms.battery_charging_full
    val Power: ImageVector get() = LucideIcons.get("zap")
    val Plug: ImageVector get() = LucideIcons.get("plug")
    val Home = Ms.home
    val Climate = Ms.ac_unit
    val Check = Ms.check
    val ChevronDown = Ms.expand_more
    val ChevronRight = Ms.chevron_right
    val Fab = Ms.power_settings_new
    val BatteryFull: ImageVector get() = LucideIcons.get("battery-full")

    /** Icon pin theo muc % — dung thay cho Battery/BatteryFull tinh. */
    fun batteryLevel(soc: Int): String = when {
        soc <= 10 -> Ms.battery_alert
        soc <= 20 -> Ms.battery_1_bar
        soc <= 35 -> Ms.battery_2_bar
        soc <= 50 -> Ms.battery_3_bar
        soc <= 65 -> Ms.battery_4_bar
        soc <= 80 -> Ms.battery_5_bar
        soc <= 95 -> Ms.battery_6_bar
        else -> Ms.battery_full
    }
    val SolarPower = Ms.solar_power
    val ElectricMeter = Ms.electric_meter
    val Door = Ms.door_front
    val Motion = Ms.sensors
    val Presence = Ms.person_search
    val Smoke = Ms.smoke_free
    val Leak = Ms.water_drop
    val Videocam = Ms.videocam
    val Rec = Ms.fiber_manual_record
    val Mic = Ms.mic
    val PhotoCamera = Ms.photo_camera
    val Fullscreen = Ms.fullscreen
    val PlayCircle = Ms.play_circle
    val Download: ImageVector get() = LucideIcons.get("download")
    val Share: ImageVector get() = LucideIcons.get("share-2")
    val Lock = Ms.lock
    val Shield = Ms.shield
    val Close = Ms.close
    val FlightTakeoff = Ms.flight_takeoff
    val Bedtime = Ms.bedtime
    val PowerSettingsNew = Ms.power_settings_new
    val AutoAwesome = Ms.auto_awesome
    val Add = Ms.add
    val Search = Ms.search
    val Person = Ms.person

    fun room(key: String): String = when (key) {
        "bed" -> Ms.bed
        "child" -> Ms.child_care
        "sparkles" -> Ms.auto_awesome
        "sofa" -> Ms.weekend
        "bath" -> Ms.bathtub
        "kitchen" -> Ms.soup_kitchen
        "washer" -> Ms.local_laundry_service
        "hallway" -> Ms.stairs
        "archive" -> Ms.archive
        else -> Ms.home
    }

    // ---- Vector Lucide (truoc la Font Awesome fill / ve tay) ----
    val ShieldSlash: ImageVector get() = LucideIcons.get("shield-off")
    val ShieldCheck: ImageVector get() = LucideIcons.get("shield-check")
    val FanFa: ImageVector get() = LucideIcons.get("fan")
    val TvRetro: ImageVector get() = LucideIcons.get("tv")
    val PlugFa: ImageVector get() = LucideIcons.get("plug")
    val BoltFa: ImageVector get() = LucideIcons.get("zap")
    val BatteryFullFa: ImageVector get() = LucideIcons.get("battery-full")
    val DoorOpen: ImageVector get() = LucideIcons.get("door-open")
    val DoorClosed: ImageVector get() = LucideIcons.get("door-closed")
    val MoonStars: ImageVector get() = LucideIcons.get("moon-star")
    val SensorFa: ImageVector get() = LucideIcons.get("radar")
    val Thermometer: ImageVector get() = LucideIcons.get("thermometer")
    val Humidity: ImageVector get() = LucideIcons.get("droplets")
    val Lamp: ImageVector get() = LucideIcons.get("lamp")
    val Computer: ImageVector get() = LucideIcons.get("monitor")
    val Couch: ImageVector get() = LucideIcons.get("sofa")
    val Flame: ImageVector get() = LucideIcons.get("flame")
    val PlayFa: ImageVector get() = LucideIcons.get("play")
    val PauseFa: ImageVector get() = LucideIcons.get("pause")
    val AirConditioner: ImageVector get() = LucideIcons.get("air-vent")
    val AirFryer: ImageVector get() = LucideIcons.get("custom-oven")
    val Fridge: ImageVector get() = LucideIcons.get("refrigerator")
    val Fan: ImageVector get() = FanFa
    val Tv: ImageVector get() = TvRetro
    val HouseFa: ImageVector get() = LucideIcons.get("house")
    val ShieldFa: ImageVector get() = LucideIcons.get("shield")
    val FamilyFa: ImageVector get() = LucideIcons.get("users")

    fun device(key: String): Any = when (key) {
        "sun" -> Solar
        "plug" -> Plug
        "house" -> Home
        "desk" -> Ms.desk
        "door" -> Ms.meeting_room
        "snowflake" -> Ms.snowflake
        "fire" -> Ms.whatshot
        "bulb", "lightbulb", "light" -> Light
        "switch" -> Power
        "washer", "dryer" -> Ms.local_laundry_service
        "cooking" -> Ms.cooking
        "dishwasher" -> Ms.dishwasher
        "stairs" -> Ms.stairs
        else -> Power
    }

    /** Icon vector rieng cho thiet bi dac thu; null neu [device] da xu ly. */
    fun deviceVector(key: String): ImageVector? = when (key) {
        "fridge" -> Fridge
        "fan" -> Fan
        "tv" -> Tv
        "airfryer" -> AirFryer
        "snowflake" -> AirConditioner
        else -> null
    }
}

/**
 * Icon thiet bi theo [iconKey]: uu tien ten icon user chon tu picker
 * (field [Ms] cung ten — key da luu tu thoi Material Symbols van dung),
 * fallback map cung [M3EIcons.device]/[M3EIcons.deviceVector].
 */
@Composable
fun DeviceIcon(
    iconKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = androidx.compose.material3.LocalContentColor.current,
) {
    val directGlyph = try {
        Ms::class.java.getField(iconKey).get(null) as? String
    } catch (_: Exception) { null }
    if (directGlyph != null) {
        MsIcon(directGlyph, contentDescription, tint = tint, modifier = modifier)
    } else {
        val vector = M3EIcons.deviceVector(iconKey)
        if (vector != null) {
            androidx.compose.material3.Icon(
                imageVector = vector,
                contentDescription = contentDescription,
                modifier = modifier,
                tint = tint,
            )
        } else {
            MsIcon(M3EIcons.device(iconKey), contentDescription, tint = tint, modifier = modifier)
        }
    }
}
