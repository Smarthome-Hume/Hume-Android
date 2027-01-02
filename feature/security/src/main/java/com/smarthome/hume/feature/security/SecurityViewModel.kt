package com.smarthome.hume.feature.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarthome.hume.core.data.HumeGraph
import com.smarthome.hume.core.data.SecurityRepository
import com.smarthome.hume.core.model.HomeEntity
import com.smarthome.hume.core.model.RecordingUi
import com.smarthome.hume.core.model.SecurityCamera
import com.smarthome.hume.core.model.SecurityUiState
import com.smarthome.hume.core.model.SensorUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

/** Trang An ninh (demo v4 rev12: camera Frigate + sensor grid + clip viewer). */
class SecurityViewModel : ViewModel() {
    private val repo: SecurityRepository = HumeGraph.get().securityRepository

    val state = repo.securityState

    /**
     * Trang thai tho HA toan nha. KHONG collect nguyen map nay o UI:
     * SensorGrid tu cat slice (chi entity bi rebind / the them) bang
     * map + distinctUntilChanged trong remember, va danh sach entityId
     * cho form sua chi collect khi form dang mo.
     */
    val rawEntityStates: StateFlow<Map<String, HomeEntity>> =
        HumeGraph.get().homeRepository.entityStates

    private val _selectedCam = MutableStateFlow(0)
    val selectedCam: StateFlow<Int> = _selectedCam.asStateFlow()

    private val _unlocked = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = _unlocked.asStateFlow()

    private val _clip = MutableStateFlow<RecordingUi?>(null)
    val clip: StateFlow<RecordingUi?> = _clip.asStateFlow()

    /** Fullscreen HLS live player: Pair(camKey, camName) — port iOS LiveNativePlayer (#13). */
    private val _livePlayer = MutableStateFlow<Pair<String, String>?>(null)
    val livePlayer: StateFlow<Pair<String, String>?> = _livePlayer.asStateFlow()

    // ---- Slice theo muc (map + distinctUntilChanged + stateIn) ----
    // Truoc day SecurityScreen collect ca [state] + ca map entityStates
    // toan nha o dinh: bat ky entity nao trong nha tick cung recompose
    // ca man hinh (picker, camera, clip, 3 luoi cam bien), param
    // List/Map unstable nen the con khong skip duoc. Gio moi muc
    // collect dung slice cua minh o la.
    private fun <T> securitySlice(
        transform: (SecurityUiState) -> T,
    ): StateFlow<T> = state
        .map(transform)
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            transform(state.value),
        )

    /** Slice phu thuoc camera dang chon (combine state + selectedCam). */
    private fun <T> selectedCamSlice(
        transform: (SecurityUiState, Int) -> T,
    ): StateFlow<T> = combine(state, _selectedCam) { s, index ->
        transform(s, index)
    }.distinctUntilChanged().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        transform(state.value, _selectedCam.value),
    )

    val cameras: StateFlow<List<SecurityCamera>> =
        securitySlice { it.cameras }
    val doorSensors: StateFlow<List<SensorUi>> =
        securitySlice { it.doorSensors }
    val motionSensors: StateFlow<List<SensorUi>> =
        securitySlice { it.motionSensors }
    val envSensors: StateFlow<List<SensorUi>> =
        securitySlice { it.envSensors }
    val downloadingClips: StateFlow<Set<String>> =
        securitySlice { it.downloadingClips }

    /** Clip cua camera dang chon. */
    val selectedRecordings: StateFlow<List<RecordingUi>> =
        selectedCamSlice { s, index ->
            s.cameras.getOrNull(index)?.let { s.recordings[it.key] }
                .orEmpty()
        }
    /** Dang tai clip cho camera dang chon (spinner nut 'Tai video'). */
    val selectedCamDownloading: StateFlow<Boolean> =
        selectedCamSlice { s, index ->
            s.cameras.getOrNull(index)?.key
                ?.let { it in s.downloadingCams } ?: false
        }
    /** Loi tai recordings cua camera dang chon. */
    val selectedRecordingError: StateFlow<String?> =
        selectedCamSlice { s, index ->
            s.cameras.getOrNull(index)?.let { s.recordingErrors[it.key] }
        }

    /**
     * ID clip cho tu phat khi tai xong (port iOS onChange isDownloading → onPlay, #15).
     * Bam the clip chua co file → tai roi tu mo player.
     */
    private val _pendingAutoplay = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            state.collect { s ->
                val pending = _pendingAutoplay.value ?: return@collect
                val rec = s.recordings.values.flatten().find { it.id == pending }
                val ready = rec?.clipPath?.let(::File)?.takeIf { it.exists() } != null
                if (ready && rec != null) {
                    _pendingAutoplay.value = null
                    _clip.value = rec
                }
            }
        }
    }

    fun selectCamera(index: Int) {
        _selectedCam.value = index
        _unlocked.value = false
        refreshRecordings()
    }

    /** Tai lai 10 clip moi nhat cua camera dang chon tu Frigate. */
    fun refreshRecordings() {
        state.value.cameras.getOrNull(_selectedCam.value)?.let { repo.refreshRecordings(it.key) }
    }

    fun unlock() {
        _unlocked.value = true
    }

    fun snapshotUrl(cameraKey: String): String = repo.snapshotUrl(cameraKey)

    /** null khi remote — UI fallback ve snapshot polling. */
    fun rtspUrl(cameraKey: String): String? = repo.rtspUrl(cameraKey)

    /** MJPEG live stream (port iOS liveStreamURL) — chay ca local lan remote. */
    fun mjpegUrl(cameraKey: String): String = repo.mjpegUrl(cameraKey)

    /** HLS live stream qua go2rtc (port 1984) — chi local, null khi remote (#13). */
    fun hlsUrl(cameraKey: String): String? = repo.hlsUrl(cameraKey)

    fun openLivePlayer(camKey: String, camName: String) {
        _livePlayer.value = camKey to camName
    }

    fun closeLivePlayer() {
        _livePlayer.value = null
    }

    /**
     * Bam the clip: co file → phat ngay; chua co → tai roi tu phat (#15,
     * port iOS M3ERecCard tap-to-download-then-autoplay).
     */
    fun onRecCardClick(rec: RecordingUi) {
        val ready = rec.clipPath?.let(::File)?.takeIf { it.exists() } != null
        if (ready) {
            openClip(rec)
            return
        }
        if (_pendingAutoplay.value == rec.id) return // dang tai, cho xong
        _pendingAutoplay.value = rec.id
        val camKey = state.value.cameras.getOrNull(_selectedCam.value)?.key ?: return
        repo.downloadClip(camKey, rec.id)
    }

    fun openClip(clip: RecordingUi) {
        _clip.value = clip
    }

    fun closeClip() {
        _clip.value = null
    }
}
