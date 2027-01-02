package com.smarthome.hume.core.model

import androidx.compose.runtime.Immutable

/** Camera Frigate co dinh (port tu SecurityView.swift). */
@Immutable
data class SecurityCamera(
    val key: String,
    val name: String,
)

enum class SensorKind { Door, Motion, Smoke, Leak }

/** Mot cam bien trong grid An ninh (demo v4: .scard). */
@Immutable
data class SensorUi(
    val entityId: String,
    val name: String,
    val iconKey: String,
    val kind: SensorKind,
    /** true = trang thai bao dong (cua mo / phat hien chuyen dong). */
    val isOn: Boolean = false,
    val lastChange: String = "",
    /** true = cam bien canh bao (khoi/nuoc) — dung tertiaryContainer khi on. */
    val warn: Boolean = false,
)

/** Mot clip ghi hinh Frigate (demo v4: .rec). */
@Immutable
data class RecordingUi(
    val id: String,
    val timeLabel: String,
    val dateLabel: String,
    /** Duong dan file mp4 da tai ve local (FrigateStore) — null neu chua tai xong. */
    val clipPath: String? = null,
    /** Duong dan thumbnail jpg local — null neu chua co (port iOS M3ERecCard thumb). */
    val thumbPath: String? = null,
)

@Immutable
data class SecurityUiState(
    val cameras: List<SecurityCamera> = emptyList(),
    val doorSensors: List<SensorUi> = emptyList(),
    val motionSensors: List<SensorUi> = emptyList(),
    val envSensors: List<SensorUi> = emptyList(),
    /** key = camera.key */
    val recordings: Map<String, List<RecordingUi>> = emptyMap(),
    /** Camera dang tai clip (key = camera.key) — hien spinner o nut 'Tai 10 clip'. */
    val downloadingCams: Set<String> = emptySet(),
    /** ID cac clip dang tai don le — hien spinner tren thumbnail (port iOS downloadingClips). */
    val downloadingClips: Set<String> = emptySet(),
    /** Loi tai recordings theo camera (key = camera.key) — port iOS lastError. */
    val recordingErrors: Map<String, String> = emptyMap(),
)
