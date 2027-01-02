package com.smarthome.hume.data

import android.content.Context
import com.smarthome.hume.core.data.SecurityRepository
import com.smarthome.hume.core.frigate.FrigateStore
import com.smarthome.hume.core.ha.HaEndpointMode
import com.smarthome.hume.core.ha.HomeAssistantRepository
import com.smarthome.hume.core.model.HomeEntity as LegacyEntity
import com.smarthome.hume.core.model.RecordingUi
import com.smarthome.hume.core.model.SecurityCamera
import com.smarthome.hume.core.model.SecurityUiState
import com.smarthome.hume.core.model.SensorKind
import com.smarthome.hume.core.model.SensorUi
import com.smarthome.hume.core.storage.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adapter: map HomeAssistantRepository + FrigateStore sang SecurityUiState (demo v4, tab An ninh).
 * Port dinh nghia camera/sensor tu SecurityView.swift (ui/security cu).
 */
class AppSecurityRepository(
    private val context: Context,
    private val ha: HomeAssistantRepository,
    private val settingsStore: SettingsStore,
    private val scope: CoroutineScope,
) : SecurityRepository {

    private val _state = MutableStateFlow(SecurityUiState(cameras = CAMERAS))
    override val securityState: StateFlow<SecurityUiState> = _state.asStateFlow()

    /** Tat ca sensor an ninh de dashboard dang ky realtime (2026-09-30). */
    override val sensorEntityIds: Set<String> =
        (DOOR_SENSORS + MOTION_SENSORS + ENV_SENSORS).map { it.id }.toSet()

    private val frigate = FrigateStore.get(context)
    private val refreshed = mutableSetOf<String>()

    /** true khi dang di duong remote va da cau hinh Frigate qua Cloudflare. */
    private fun useRemoteFrigate(): Boolean =
        ha.endpoint.currentMode == HaEndpointMode.REMOTE &&
            frigate.remoteConfig.remoteUrl.isNotBlank()

    // Dung state ngoai UI thread, tuan tu 1 luong cho moi ghi _state
    // (rebuild cam bien + copy recordings/downloading) — xem
    // AppHomeRepository.buildDispatcher.
    private val buildDispatcher =
        kotlinx.coroutines.Dispatchers.Default.limitedParallelism(1)

    init {
        scope.launch(buildDispatcher) {
            ha.entities.collect { entities -> rebuild(entities) }
        }
        scope.launch(buildDispatcher) {
            frigate.downloading.collect { downloading ->
                _state.value = _state.value.copy(downloadingCams = downloading)
            }
        }
        scope.launch(buildDispatcher) {
            frigate.downloadingClips.collect { downloadingClips ->
                _state.value = _state.value.copy(downloadingClips = downloadingClips)
            }
        }
        scope.launch(buildDispatcher) {
            frigate.lastError.collect { lastError ->
                _state.value = _state.value.copy(recordingErrors = lastError)
            }
        }
        scope.launch(buildDispatcher) {
            frigate.byCamera.collect { byCamera ->
                val recs = byCamera.mapValues { (_, list) ->
                    list.take(10).map { r ->
                        val d = Date((r.startTime * 1000).toLong())
                        RecordingUi(
                            id = r.id,
                            timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(d),
                            dateLabel = SimpleDateFormat("dd/MM", Locale.getDefault()).format(d),
                            // Giai quyet duong dan file that tu FrigateStore ngay khi build UI:
                            // feature module khong thay duoc FrigateStore (nam o :app).
                            clipPath = frigate.clipFile(r).absolutePath,
                            // Thumbnail that (port iOS M3ERecCard thumb) — null neu chua tai.
                            thumbPath = frigate.thumbFile(r).takeIf { it.exists() }?.absolutePath,
                        )
                    }
                }
                _state.value = _state.value.copy(recordings = recs)
            }
        }
    }

    override fun refreshRecordings(cameraKey: String) {
        scope.launch {
            val settings = settingsStore.settings.first()
            runCatching { frigate.refresh(cameraKey, ha.getBaseUrl(), settings.haToken, useRemoteFrigate()) }
            refreshed += cameraKey
        }
    }

    override val downloadingClips: StateFlow<Set<String>> = frigate.downloadingClips

    override fun downloadClip(cameraKey: String, recId: String) {
        scope.launch {
            val rec = frigate.recordings(cameraKey).find { it.id == recId } ?: return@launch
            val settings = settingsStore.settings.first()
            runCatching { frigate.downloadClip(rec, ha.getBaseUrl(), settings.haToken, useRemoteFrigate()) }
        }
    }

    override fun snapshotUrl(cameraKey: String): String =
        frigate.baseUrl(useRemoteFrigate()) + "/api/$cameraKey/latest.jpg"

    override fun rtspUrl(cameraKey: String): String? {
        // Remote qua Cloudflare Tunnel: chi cho HTTP, khong stream RTSP duoc.
        if (useRemoteFrigate()) return null
        // Local: go2rtc tren Frigate mo RTSP o port 8554 cung host.
        val host = frigate.baseUrl(false)
            .removePrefix("http://").removePrefix("https://")
            .substringBefore(":").substringBefore("/")
            .ifBlank { return null }
        return "rtsp://$host:8554/$cameraKey"
    }

    override fun mjpegUrl(cameraKey: String): String =
        frigate.baseUrl(useRemoteFrigate()) + "/api/$cameraKey"

    override fun hlsUrl(cameraKey: String): String? {
        // Port iOS FrigateStore.hlsStreamURL: chi local (WiFi nha),
        // go2rtc mo HLS o port 1984 cung host Frigate.
        if (useRemoteFrigate()) return null
        val host = frigate.baseUrl(false)
            .removePrefix("http://").removePrefix("https://")
            .substringBefore(":").substringBefore("/")
            .ifBlank { return null }
        return "http://$host:1984/api/stream.m3u8?src=$cameraKey"
    }

    private fun rebuild(entities: Map<String, LegacyEntity>) {
        _state.value = _state.value.copy(
            doorSensors = DOOR_SENSORS.map { it.toUi(entities) },
            motionSensors = MOTION_SENSORS.map { it.toUi(entities) },
            envSensors = ENV_SENSORS.map { it.toUi(entities) },
        )
        // Tu dong tai clip cho camera dau tien khi co ket noi.
        if (refreshed.isEmpty() && ha.connected.value) {
            refreshRecordings(CAMERAS.first().key)
        }
    }

    // ---------- dinh nghia (port tu SecurityView.swift) ----------

    private data class SensorDef(
        val id: String,
        val name: String,
        val iconKey: String,
        val kind: SensorKind,
        val warn: Boolean = false,
    ) {
        fun toUi(entities: Map<String, LegacyEntity>): SensorUi {
            val e = entities[id]
            val isOn = e?.isOn == true
            val ago = e?.let { agoText(it) } ?: ""
            return SensorUi(
                entityId = id,
                name = name,
                iconKey = iconKey,
                kind = kind,
                isOn = isOn,
                lastChange = ago,
                warn = warn,
            )
        }

        private fun agoText(e: LegacyEntity): String {
            val m = e.minutesAgo() ?: return "Giám sát"
            return when {
                m < 1 -> "Vừa xong"
                m < 60 -> "$m phút trước"
                m < 60 * 24 -> "${m / 60} giờ trước"
                else -> "${m / (60 * 24)} ngày trước"
            }
        }
    }

    companion object {
        val CAMERAS = listOf(
            SecurityCamera("living", "Phòng khách"),
            SecurityCamera("kitchen", "Phòng ăn"),
            SecurityCamera("outdoor", "Ngoài trời"),
            SecurityCamera("server", "Phòng thờ"),
            SecurityCamera("bedroom", "Phòng ngủ"),
            // A10 (iOS v107): spareroom cuoi danh sach, giu thu tu 5 cam cu.
            SecurityCamera("spareroom", "Phòng trống"),
        )

        private val DOOR_SENSORS = listOf(
            SensorDef("binary_sensor.cam_bien_cua_kinh_contact", "Cửa kính", "door", SensorKind.Door),
            SensorDef("binary_sensor.cam_bien_cua_phong_ngu_chinh_contact", "Phòng ngủ chính", "door", SensorKind.Door),
            SensorDef("binary_sensor.cam_bien_cua_phong_ngu_be_contact", "Phòng ngủ bé", "door", SensorKind.Door),
            SensorDef("binary_sensor.cam_bien_cua_phong_tam_contact", "Phòng tắm", "door", SensorKind.Door),
            SensorDef("binary_sensor.cam_bien_cua_ban_cong_tt2_contact", "Ban công T2", "door", SensorKind.Door),
            SensorDef("binary_sensor.cam_bien_ban_cong_t3_contact", "Ban công T3", "door", SensorKind.Door),
        )
        private val MOTION_SENSORS = listOf(
            SensorDef("binary_sensor.cam_bien_pir_t1_occupancy", "Tầng 1", "motion", SensorKind.Motion),
            SensorDef("binary_sensor.cam_bien_pir_t2_occupancy", "Tầng 2", "motion", SensorKind.Motion),
            SensorDef("binary_sensor.cam_bien_pir_t3_occupancy", "Tầng 3", "motion", SensorKind.Motion),
            SensorDef("binary_sensor.cam_bien_hien_dien_presence", "Hiện diện", "presence", SensorKind.Motion),
            SensorDef("binary_sensor.cam_bien_pir_phong_tho_occupancy", "Phòng thờ", "motion", SensorKind.Motion),
            SensorDef("binary_sensor.cam_bien_tuong_t2_occupancy", "Tường T2", "motion", SensorKind.Motion),
        )
        private val ENV_SENSORS = listOf(
            SensorDef("binary_sensor.cam_bien_khoi_smoke", "Khói", "smoke", SensorKind.Smoke, warn = true),
            SensorDef("binary_sensor.cam_bien_nuoc_water_leak", "Rò rỉ nước", "leak", SensorKind.Leak, warn = true),
        )
    }
}
