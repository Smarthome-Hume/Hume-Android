package com.smarthome.hume.core.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Icon Lucide (https://lucide.dev) — ISC License, Copyright (c) 2026
 * Lucide Icons and Contributors. Ban day du license o cuoi file.
 * Net manh mem: stroke 1.75, dau/noi tron; trang thai chon (filled)
 * dung stroke 2.25 de phan biet ma khong doi bo icon.
 * Icon "custom-*" ve bo sung cung phong cach cho thiet bi Lucide thieu
 * (may rua bat, rem, lo nuong, cau thang, pin theo muc, remote, nhac,
 * phun nuoc, may bom).
 */
object LucideIcons {
    private val cache = HashMap<String, ImageVector>()

    fun get(name: String, filled: Boolean = false): ImageVector {
        val key = if (filled) "$name#filled" else name
        return cache.getOrPut(key) { build(name, if (filled) 2.25f else 1.75f) }
    }

    private fun build(name: String, sw: Float): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            when (name) {
                "air-vent" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 17.5f)
                        arcTo(2.5f, 2.5f, 0f, true, true, 14f, 19.53f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 12f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 10f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 3f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 5f)
                        verticalLineTo(10f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 12f)
                        horizontalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 8f)
                        horizontalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6.6f, 15.572f)
                        arcTo(2f, 2f, 0f, true, false, 10f, 17f)
                        verticalLineTo(12f)
                    }
                }
                "alarm-smoke" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 21f)
                        curveTo(11f, 18.5f, 13f, 18.5f, 13f, 16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 21f)
                        curveTo(16f, 18.5f, 18f, 18.5f, 18f, 16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 8f)
                        lineTo(18.2f, 11f)
                        arcTo(1.25f, 1.25f, 0f, false, true, 17f, 12f)
                        horizontalLineTo(7f)
                        arcTo(1.25f, 1.25f, 0f, false, true, 5.8f, 11f)
                        lineTo(5f, 8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 3f)
                        arcTo(1f, 1f, 0f, false, true, 22f, 4f)
                        verticalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 8f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 6f)
                        verticalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 21f)
                        curveTo(6f, 18.5f, 8f, 18.5f, 8f, 16f)
                    }
                }
                "app-window" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 4f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 6f)
                        verticalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 20f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 18f)
                        verticalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 4f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 4f)
                        verticalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 4f)
                        verticalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 8f)
                        horizontalLineTo(22f)
                    }
                }
                "archive" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 3f)
                        horizontalLineTo(21f)
                        arcTo(1f, 1f, 0f, false, true, 22f, 4f)
                        verticalLineTo(7f)
                        arcTo(1f, 1f, 0f, false, true, 21f, 8f)
                        horizontalLineTo(3f)
                        arcTo(1f, 1f, 0f, false, true, 2f, 7f)
                        verticalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 8f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, false, 6f, 21f)
                        horizontalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, false, 20f, 19f)
                        verticalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 12f)
                        horizontalLineTo(14f)
                    }
                }
                "armchair" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 9f)
                        verticalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, false, 17f, 4f)
                        horizontalLineTo(7f)
                        arcTo(2f, 2f, 0f, false, false, 5f, 6f)
                        verticalLineTo(9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 16f)
                        arcTo(2f, 2f, 0f, false, false, 5f, 18f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, false, 21f, 16f)
                        verticalLineTo(11f)
                        arcTo(2f, 2f, 0f, false, false, 17f, 11f)
                        verticalLineTo(12.5f)
                        arcTo(0.5f, 0.5f, 0f, false, true, 16.5f, 13f)
                        horizontalLineTo(7.5f)
                        arcTo(0.5f, 0.5f, 0f, false, true, 7f, 12.5f)
                        verticalLineTo(11f)
                        arcTo(2f, 2f, 0f, false, false, 3f, 11f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 18f)
                        verticalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 18f)
                        verticalLineTo(20f)
                    }
                }
                "arrow-left" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 19f)
                        lineTo(5f, 12f)
                        lineTo(12f, 5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 12f)
                        horizontalLineTo(5f)
                    }
                }
                "audio-lines" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 10f)
                        verticalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 6f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 3f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 8f)
                        verticalLineTo(15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 5f)
                        verticalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 10f)
                        verticalLineTo(13f)
                    }
                }
                "audio-waveform" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 13f)
                        arcTo(2f, 2f, 0f, false, false, 4f, 11f)
                        verticalLineTo(7f)
                        arcTo(2f, 2f, 0f, false, true, 8f, 7f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, false, 12f, 20f)
                        verticalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 4f)
                        verticalLineTo(17f)
                        arcTo(2f, 2f, 0f, false, false, 20f, 17f)
                        verticalLineTo(13f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 11f)
                    }
                }
                "baby" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 16f)
                        curveTo(10.5f, 16.3f, 11.2f, 16.5f, 12f, 16.5f)
                        reflectiveCurveTo(13.5f, 16.3f, 14f, 16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 12f)
                        horizontalLineTo(15.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.38f, 6.813f)
                        arcTo(9f, 9f, 0f, false, true, 20.8f, 10.2f)
                        arcTo(2f, 2f, 0f, false, true, 20.8f, 13.8f)
                        arcTo(9f, 9f, 0f, false, true, 3.2f, 13.8f)
                        arcTo(2f, 2f, 0f, false, true, 3.2f, 10.2f)
                        arcTo(9f, 9f, 0f, false, true, 12f, 3f)
                        curveTo(14f, 3f, 15.5f, 4.1f, 15.5f, 5.5f)
                        reflectiveCurveTo(14.6f, 8f, 13.5f, 8f)
                        curveTo(12.7f, 8f, 12f, 7.6f, 12f, 7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 12f)
                        horizontalLineTo(9.01f)
                    }
                }
                "bath" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 4f)
                        lineTo(8f, 6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 19f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 19f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 5f)
                        lineTo(7.621f, 3.621f)
                        arcTo(2.121f, 2.121f, 0f, false, false, 4f, 5f)
                        verticalLineTo(17f)
                        arcTo(2f, 2f, 0f, false, false, 6f, 19f)
                        horizontalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, false, 20f, 17f)
                        verticalLineTo(12f)
                    }
                }
                "battery-charging" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 7f)
                        lineTo(8f, 12f)
                        horizontalLineTo(12f)
                        lineTo(9f, 17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14.856f, 6f)
                        horizontalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 8f)
                        verticalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 18f)
                        horizontalLineTo(13.065f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 14f)
                        verticalLineTo(10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.14f, 18f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 16f)
                        verticalLineTo(8f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                        horizontalLineTo(6.936f)
                    }
                }
                "battery-exclamation-point" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 16f)
                        horizontalLineTo(10.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 8f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 6f)
                        horizontalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 8f)
                        verticalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 18f)
                        horizontalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 14f)
                        verticalLineTo(10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 18f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 16f)
                        verticalLineTo(8f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                        horizontalLineTo(6f)
                    }
                }
                "battery-full" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 14f)
                        verticalLineTo(10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 6f)
                        horizontalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 8f)
                        verticalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 18f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 16f)
                        verticalLineTo(8f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                        close()
                    }
                }
                "bed-double" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 20f)
                        verticalLineTo(12f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 10f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 12f)
                        verticalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 10f)
                        verticalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, true, 6f, 4f)
                        horizontalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 6f)
                        verticalLineTo(10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 4f)
                        verticalLineTo(10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 18f)
                        horizontalLineTo(22f)
                    }
                }
                "bell" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.268f, 21f)
                        arcTo(2f, 2f, 0f, false, false, 13.732f, 21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3.262f, 15.326f)
                        arcTo(1f, 1f, 0f, false, false, 4f, 17f)
                        horizontalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, false, 20.74f, 15.327f)
                        curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
                        arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                        curveTo(6f, 12.499f, 4.589f, 13.956f, 3.262f, 15.326f)
                    }
                }
                "bell-off" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.268f, 21f)
                        arcTo(2f, 2f, 0f, false, false, 13.732f, 21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 17f)
                        horizontalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3.26f, 15.327f)
                        curveTo(4.59f, 13.956f, 6f, 12.499f, 6f, 8f)
                        arcTo(6f, 6f, 0f, false, true, 6.258f, 6.258f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 2f)
                        lineTo(22f, 22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.668f, 3.01f)
                        arcTo(6f, 6f, 0f, false, true, 18f, 8f)
                        curveTo(18f, 10.687f, 18.77f, 12.653f, 19.707f, 14.05f)
                    }
                }
                "blinds" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 3f)
                        horizontalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 7f)
                        horizontalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 11f)
                        horizontalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 19f)
                        horizontalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 15f)
                        horizontalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 3f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 19f)
                        arcTo(2f, 2f, 0f, true, false, 6f, 19f)
                        arcTo(2f, 2f, 0f, true, false, 2f, 19f)
                    }
                }
                "camera" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13.997f, 4f)
                        arcTo(2f, 2f, 0f, false, true, 15.757f, 5.05f)
                        lineTo(16.243f, 5.95f)
                        arcTo(2f, 2f, 0f, false, false, 18.003f, 7f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 9f)
                        verticalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 20f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 18f)
                        verticalLineTo(9f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 7f)
                        horizontalLineTo(5.997f)
                        arcTo(2f, 2f, 0f, false, false, 7.756f, 5.952f)
                        lineTo(8.245f, 5.048f)
                        arcTo(2f, 2f, 0f, false, true, 10.004f, 4f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 13f)
                        arcTo(3f, 3f, 0f, true, false, 15f, 13f)
                        arcTo(3f, 3f, 0f, true, false, 9f, 13f)
                    }
                }
                "cctv" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16.75f, 12f)
                        horizontalLineTo(20.382f)
                        arcTo(1f, 1f, 0f, false, true, 21.276f, 13.447f)
                        lineTo(19.242f, 17.516f)
                        arcTo(1f, 1f, 0f, false, true, 17.534f, 17.65f)
                        lineTo(15.41f, 14.68f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.106f, 9.053f)
                        arcTo(1f, 1f, 0f, false, true, 17.553f, 10.394f)
                        lineTo(14.447f, 16.605f)
                        arcTo(1f, 1f, 0f, false, true, 13.105f, 17.052f)
                        lineTo(3.61f, 12.3f)
                        arcTo(2.92f, 2.92f, 0f, false, true, 2.31f, 8.39f)
                        lineTo(3.69f, 5.6f)
                        arcTo(2.92f, 2.92f, 0f, false, true, 7.61f, 4.3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 19f)
                        horizontalLineTo(5.76f)
                        arcTo(2f, 2f, 0f, false, false, 7.56f, 17.9f)
                        lineTo(9f, 15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 21f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 9f)
                        horizontalLineTo(7.01f)
                    }
                }
                "check" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 6f)
                        lineTo(9f, 17f)
                        lineTo(4f, 12f)
                    }
                }
                "chef-hat" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 11f)
                        verticalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 11f)
                        verticalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 12.65f)
                        curveTo(6f, 12.193f, 5.684f, 11.806f, 5.273f, 11.609f)
                        arcTo(4f, 4f, 0f, false, true, 7.52f, 4.034f)
                        arcTo(1.53f, 1.53f, 0f, false, false, 8.887f, 3.487f)
                        arcTo(4f, 4f, 0f, false, true, 15.112f, 3.487f)
                        arcTo(1.53f, 1.53f, 0f, false, false, 16.479f, 4.034f)
                        arcTo(4f, 4f, 0f, false, true, 18.727f, 11.609f)
                        curveTo(18.316f, 11.806f, 18f, 12.193f, 18f, 12.649f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 21f)
                        horizontalLineTo(8f)
                        arcTo(2f, 2f, 0f, false, true, 6f, 19f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 16f)
                        horizontalLineTo(18f)
                    }
                }
                "chevron-down" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 9f)
                        lineTo(12f, 15f)
                        lineTo(18f, 9f)
                    }
                }
                "chevron-right" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 18f)
                        lineTo(15f, 12f)
                        lineTo(9f, 6f)
                    }
                }
                "chevron-up" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 15f)
                        lineTo(12f, 9f)
                        lineTo(6f, 15f)
                    }
                }
                "circle-dot" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 12f)
                        arcTo(1f, 1f, 0f, true, false, 13f, 12f)
                        arcTo(1f, 1f, 0f, true, false, 11f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 2f, 12f)
                    }
                }
                "circle-exclamation-point" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 2f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 8f)
                        lineTo(12f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 16f)
                        lineTo(12.01f, 16f)
                    }
                }
                "circle-play" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 9.003f)
                        arcTo(1f, 1f, 0f, false, true, 10.517f, 8.144f)
                        lineTo(15.514f, 11.141f)
                        arcTo(1f, 1f, 0f, false, true, 15.514f, 12.859f)
                        lineTo(10.517f, 15.856f)
                        arcTo(1f, 1f, 0f, false, true, 9f, 14.996f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 2f, 12f)
                    }
                }
                "circle-power" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 2f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 7f)
                        verticalLineTo(11f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.998f, 9.003f)
                        arcTo(5f, 5f, 0f, true, false, 15.998f, 8.998f)
                    }
                }
                "clock" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 2f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 6f)
                        verticalLineTo(12f)
                        lineTo(16f, 14f)
                    }
                }
                "cloud" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.5f, 19f)
                        horizontalLineTo(9f)
                        arcTo(7f, 7f, 0f, true, true, 15.71f, 10f)
                        horizontalLineTo(17.5f)
                        arcTo(4.5f, 4.5f, 0f, true, true, 17.5f, 19f)
                    }
                }
                "coffee" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 2f)
                        verticalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 2f)
                        verticalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 8f)
                        arcTo(1f, 1f, 0f, false, true, 17f, 9f)
                        verticalLineTo(17f)
                        arcTo(4f, 4f, 0f, false, true, 13f, 21f)
                        horizontalLineTo(7f)
                        arcTo(4f, 4f, 0f, false, true, 3f, 17f)
                        verticalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 4f, 8f)
                        horizontalLineTo(18f)
                        arcTo(4f, 4f, 0f, true, true, 18f, 16f)
                        horizontalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 2f)
                        verticalLineTo(4f)
                    }
                }
                "cooking-pot" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 12f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 22f)
                        horizontalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 20f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 8f)
                        lineTo(20f, 4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.86f, 6.78f)
                        lineTo(8.41f, 4.97f)
                        arcTo(2f, 2f, 0f, false, true, 9.86f, 2.54f)
                        lineTo(11.8f, 2.06f)
                        arcTo(2f, 2f, 0f, false, true, 14.23f, 3.52f)
                        lineTo(14.68f, 5.32f)
                    }
                }
                "custom-battery-0" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.5f, 7f)
                        horizontalLineTo(16.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 19f, 9.5f)
                        verticalLineTo(14.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 17f)
                        horizontalLineTo(4.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 2f, 14.5f)
                        verticalLineTo(9.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(13f)
                    }
                }
                "custom-battery-1" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.5f, 7f)
                        horizontalLineTo(16.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 19f, 9.5f)
                        verticalLineTo(14.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 17f)
                        horizontalLineTo(4.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 2f, 14.5f)
                        verticalLineTo(9.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.5f, 10f)
                        verticalLineTo(14f)
                    }
                }
                "custom-battery-2" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.5f, 7f)
                        horizontalLineTo(16.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 19f, 9.5f)
                        verticalLineTo(14.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 17f)
                        horizontalLineTo(4.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 2f, 14.5f)
                        verticalLineTo(9.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.5f, 10f)
                        verticalLineTo(14f)
                    }
                }
                "custom-battery-3" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.5f, 7f)
                        horizontalLineTo(16.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 19f, 9.5f)
                        verticalLineTo(14.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 17f)
                        horizontalLineTo(4.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 2f, 14.5f)
                        verticalLineTo(9.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.5f, 10f)
                        verticalLineTo(14f)
                    }
                }
                "custom-battery-4" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.5f, 7f)
                        horizontalLineTo(16.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 19f, 9.5f)
                        verticalLineTo(14.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 17f)
                        horizontalLineTo(4.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 2f, 14.5f)
                        verticalLineTo(9.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11.5f, 10f)
                        verticalLineTo(14f)
                    }
                }
                "custom-battery-5" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.5f, 7f)
                        horizontalLineTo(16.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 19f, 9.5f)
                        verticalLineTo(14.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 17f)
                        horizontalLineTo(4.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 2f, 14.5f)
                        verticalLineTo(9.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13.5f, 10f)
                        verticalLineTo(14f)
                    }
                }
                "custom-battery-6" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.5f, 7f)
                        horizontalLineTo(16.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 19f, 9.5f)
                        verticalLineTo(14.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 17f)
                        horizontalLineTo(4.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 2f, 14.5f)
                        verticalLineTo(9.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 4.5f, 7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13.5f, 10f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15.5f, 10f)
                        verticalLineTo(14f)
                    }
                }
                "custom-curtains" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 3.5f)
                        horizontalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 3.5f)
                        curveTo(5f, 9.5f, 6.5f, 11.5f, 6.5f, 16f)
                        curveTo(6.5f, 17.7f, 6f, 19f, 5f, 20.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 3.5f)
                        curveTo(19f, 9.5f, 17.5f, 11.5f, 17.5f, 16f)
                        curveTo(17.5f, 17.7f, 18f, 19f, 19f, 20.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 3.5f)
                        verticalLineTo(20.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 3.5f)
                        verticalLineTo(20.5f)
                    }
                }
                "custom-curtains-closed" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 3.5f)
                        horizontalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 3.5f)
                        verticalLineTo(20.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 3.5f)
                        verticalLineTo(20.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 3.5f)
                        verticalLineTo(20.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 3.5f)
                        verticalLineTo(20.5f)
                    }
                }
                "custom-dishwasher" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 2.5f)
                        horizontalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 4.5f)
                        verticalLineTo(19.5f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 21.5f)
                        horizontalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 19.5f)
                        verticalLineTo(4.5f)
                        arcTo(2f, 2f, 0f, false, true, 6f, 2.5f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 7.5f)
                        horizontalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 5f)
                        horizontalLineTo(7.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.5f, 5f)
                        horizontalLineTo(10.51f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 11f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 11f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 11f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 20f)
                        horizontalLineTo(17f)
                    }
                }
                "custom-music" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 18f)
                        verticalLineTo(5f)
                        lineTo(19f, 3f)
                        verticalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 18f)
                        arcTo(2.5f, 2.5f, 0f, true, false, 9f, 18f)
                        arcTo(2.5f, 2.5f, 0f, true, false, 4f, 18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 16f)
                        arcTo(2.5f, 2.5f, 0f, true, false, 19f, 16f)
                        arcTo(2.5f, 2.5f, 0f, true, false, 14f, 16f)
                    }
                }
                "custom-oven" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5.5f, 3f)
                        horizontalLineTo(18.5f)
                        arcTo(2f, 2f, 0f, false, true, 20.5f, 5f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 18.5f, 21f)
                        horizontalLineTo(5.5f)
                        arcTo(2f, 2f, 0f, false, true, 3.5f, 19f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 5.5f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3.5f, 8f)
                        horizontalLineTo(20.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 5.5f)
                        horizontalLineTo(7.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 5.5f)
                        horizontalLineTo(11.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 5.5f)
                        horizontalLineTo(15.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 11.5f)
                        horizontalLineTo(16f)
                        arcTo(1f, 1f, 0f, false, true, 17f, 12.5f)
                        verticalLineTo(16.5f)
                        arcTo(1f, 1f, 0f, false, true, 16f, 17.5f)
                        horizontalLineTo(8f)
                        arcTo(1f, 1f, 0f, false, true, 7f, 16.5f)
                        verticalLineTo(12.5f)
                        arcTo(1f, 1f, 0f, false, true, 8f, 11.5f)
                        close()
                    }
                }
                "custom-pump" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 14f)
                        arcTo(6f, 6f, 0f, true, false, 16f, 14f)
                        arcTo(6f, 6f, 0f, true, false, 4f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.4f, 14f)
                        arcTo(1.6f, 1.6f, 0f, true, false, 11.6f, 14f)
                        arcTo(1.6f, 1.6f, 0f, true, false, 8.4f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 8f)
                        verticalLineTo(4.5f)
                        horizontalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 20.5f)
                        horizontalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14.5f, 10.5f)
                        lineTo(16f, 8f)
                    }
                }
                "custom-remote" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.5f, 2.5f)
                        horizontalLineTo(13.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 16f, 5f)
                        verticalLineTo(19f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 13.5f, 21.5f)
                        horizontalLineTo(10.5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 8f, 19f)
                        verticalLineTo(5f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 10.5f, 2.5f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 6f)
                        horizontalLineTo(12.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.5f, 10f)
                        horizontalLineTo(13.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.5f, 14f)
                        horizontalLineTo(13.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 17.5f)
                        horizontalLineTo(12.01f)
                    }
                }
                "custom-sprinkler" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 21f)
                        verticalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.5f, 21f)
                        horizontalLineTo(15.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 16f)
                        arcTo(3f, 3f, 0f, false, true, 15f, 13f)
                        horizontalLineTo(15.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 13f)
                        arcTo(3f, 3f, 0f, false, false, 9f, 10f)
                        horizontalLineTo(8.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 6.5f)
                        horizontalLineTo(5.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.5f, 4f)
                        horizontalLineTo(8.51f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 3f)
                        horizontalLineTo(12.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15.5f, 4f)
                        horizontalLineTo(15.51f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 6.5f)
                        horizontalLineTo(19.01f)
                    }
                }
                "custom-stairs" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 20f)
                        horizontalLineTo(8.5f)
                        verticalLineTo(15.5f)
                        horizontalLineTo(13f)
                        verticalLineTo(11f)
                        horizontalLineTo(17.5f)
                        verticalLineTo(6.5f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 20f)
                        verticalLineTo(17f)
                    }
                }
                "donut" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20.5f, 10f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 18.1f, 7f)
                        horizontalLineTo(18f)
                        arcTo(2.95f, 2.95f, 0f, false, true, 15.4f, 2.6f)
                        arcTo(10f, 10f, 0f, true, false, 21.7f, 9.7f)
                        curveTo(21.4f, 9.9f, 20.9f, 10f, 20.5f, 10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 15f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 9f, 12f)
                    }
                }
                "door-closed" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 21f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 17f, 3f)
                        horizontalLineTo(7f)
                        arcTo(2f, 2f, 0f, false, false, 5f, 5f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 21f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 12f)
                        horizontalLineTo(9.01f)
                    }
                }
                "door-open" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 21f)
                        horizontalLineTo(2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 3f)
                        horizontalLineTo(7f)
                        arcTo(2f, 2f, 0f, false, false, 5f, 5f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 12f)
                        horizontalLineTo(14.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 21f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 17.325f, 3.026f)
                        lineTo(11.162f, 2.013f)
                        arcTo(1f, 1f, 0f, false, false, 10f, 3f)
                        verticalLineTo(21f)
                        arcTo(1f, 1f, 0f, false, false, 11.124f, 21.992f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 21f)
                        horizontalLineTo(19f)
                    }
                }
                "download" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 15f)
                        verticalLineTo(3f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 15f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        verticalLineTo(15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 10f)
                        lineTo(12f, 15f)
                        lineTo(17f, 10f)
                    }
                }
                "droplet" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 22f)
                        arcTo(7f, 7f, 0f, false, false, 19f, 15f)
                        curveTo(19f, 13f, 18f, 11.1f, 16f, 9.5f)
                        reflectiveCurveTo(12.5f, 5.5f, 12f, 3f)
                        curveTo(11.5f, 5.5f, 10f, 7.9f, 8f, 9.5f)
                        reflectiveCurveTo(5f, 13f, 5f, 15f)
                        arcTo(7f, 7f, 0f, false, false, 12f, 22f)
                    }
                }
                "droplets" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 16.3f)
                        curveTo(9.2f, 16.3f, 11f, 14.47f, 11f, 12.25f)
                        curveTo(11f, 11.09f, 10.43f, 9.99f, 9.29f, 9.06f)
                        reflectiveCurveTo(7.29f, 6.75f, 7f, 5.3f)
                        curveTo(6.71f, 6.75f, 5.86f, 8.14f, 4.71f, 9.06f)
                        reflectiveCurveTo(3f, 11.1f, 3f, 12.25f)
                        curveTo(3f, 14.47f, 4.8f, 16.3f, 7f, 16.3f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12.56f, 6.6f)
                        arcTo(11f, 11f, 0f, false, false, 14f, 3.02f)
                        curveTo(14.5f, 5.52f, 16f, 7.92f, 18f, 9.52f)
                        reflectiveCurveTo(21f, 13.02f, 21f, 15.02f)
                        arcTo(6.98f, 6.98f, 0f, false, true, 9.09f, 19.99f)
                    }
                }
                "ev-charger" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 13f)
                        horizontalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 15f)
                        verticalLineTo(17f)
                        arcTo(2f, 2f, 0f, false, false, 22f, 17f)
                        verticalLineTo(10.002f)
                        arcTo(2f, 2f, 0f, false, false, 21.41f, 8.582f)
                        lineTo(18f, 5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 21f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 12f, 3f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 3f, 5f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 21f)
                        horizontalLineTo(15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 7f)
                        horizontalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 11f)
                        lineTo(7f, 14f)
                        horizontalLineTo(10f)
                        lineTo(8f, 17f)
                    }
                }
                "eye" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2.062f, 12.348f)
                        arcTo(1f, 1f, 0f, false, true, 2.062f, 11.652f)
                        arcTo(10.75f, 10.75f, 0f, false, true, 21.938f, 11.652f)
                        arcTo(1f, 1f, 0f, false, true, 21.938f, 12.348f)
                        arcTo(10.75f, 10.75f, 0f, false, true, 2.062f, 12.348f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 15f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 9f, 12f)
                    }
                }
                "eye-off" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.733f, 5.076f)
                        arcTo(10.744f, 10.744f, 0f, false, true, 21.938f, 11.651f)
                        arcTo(1f, 1f, 0f, false, true, 21.938f, 12.347f)
                        arcTo(10.8f, 10.8f, 0f, false, true, 20.494f, 14.837f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14.084f, 14.158f)
                        arcTo(3f, 3f, 0f, false, true, 9.842f, 9.916f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.479f, 17.499f)
                        arcTo(10.75f, 10.75f, 0f, false, true, 2.062f, 12.348f)
                        arcTo(1f, 1f, 0f, false, true, 2.062f, 11.652f)
                        arcTo(10.75f, 10.75f, 0f, false, true, 6.508f, 6.509f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 2f)
                        lineTo(22f, 22f)
                    }
                }
                "fan" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.827f, 16.379f)
                        arcTo(6.082f, 6.082f, 0f, false, true, 2.209f, 9.377f)
                        lineTo(7.621f, 10.827f)
                        arcTo(6.082f, 6.082f, 0f, false, true, 14.623f, 2.209f)
                        lineTo(13.173f, 7.621f)
                        arcTo(6.082f, 6.082f, 0f, false, true, 21.791f, 14.623f)
                        lineTo(16.379f, 13.173f)
                        arcTo(6.082f, 6.082f, 0f, false, true, 9.377f, 21.791f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 12f)
                        verticalLineTo(12.01f)
                    }
                }
                "faucet" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.083f, 5.428f)
                        lineTo(5.57f, 4.083f)
                        arcTo(2f, 2f, 0f, true, false, 5.571f, 7.917f)
                        lineTo(10.083f, 6.572f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 8f)
                        verticalLineTo(11f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13.917f, 5.428f)
                        lineTo(18.428f, 4.083f)
                        arcTo(2f, 2f, 0f, true, true, 18.428f, 7.917f)
                        lineTo(13.918f, 6.572f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 17f)
                        verticalLineTo(12.994f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 11f)
                        verticalLineTo(19f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 12f)
                        horizontalLineTo(19f)
                        arcTo(1f, 1f, 0f, false, false, 18f, 12.994f)
                        horizontalLineTo(15.461f)
                        arcTo(4f, 4f, 0f, false, false, 8.546f, 12.982f)
                        lineTo(7f, 13f)
                        arcTo(5f, 5f, 0f, false, false, 2f, 18f)
                        verticalLineTo(19f)
                        arcTo(1f, 1f, 0f, false, false, 3f, 20f)
                        horizontalLineTo(5f)
                        arcTo(1f, 1f, 0f, false, false, 6f, 19f)
                        verticalLineTo(18f)
                        arcTo(1f, 1f, 0f, false, true, 6.995f, 17f)
                        lineTo(8.547f, 17.018f)
                        arcTo(4f, 4f, 0f, false, false, 15.454f, 17.018f)
                        lineTo(18f, 17f)
                        arcTo(1f, 1f, 0f, false, false, 19f, 18f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 6f)
                        arcTo(2f, 2f, 0f, true, false, 14f, 6f)
                        arcTo(2f, 2f, 0f, true, false, 10f, 6f)
                    }
                }
                "flame" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 3f)
                        quadTo(13f, 7f, 16f, 9.5f)
                        reflectiveQuadTo(19f, 15f)
                        arcTo(1f, 1f, 0f, false, true, 5f, 15f)
                        arcTo(5f, 5f, 0f, false, true, 6f, 12f)
                        arcTo(1f, 1f, 0f, false, false, 11f, 12f)
                        curveTo(11f, 10f, 9.5f, 9f, 9.5f, 7f)
                        quadTo(9.5f, 5f, 12f, 3f)
                    }
                }
                "flashlight" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 13f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 2f)
                        arcTo(1f, 1f, 0f, false, true, 18f, 3f)
                        verticalLineTo(7f)
                        arcTo(3f, 3f, 0f, false, true, 17.4f, 8.8f)
                        lineTo(16.8f, 9.6f)
                        arcTo(4f, 4f, 0f, false, false, 16f, 12f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 14f, 22f)
                        horizontalLineTo(10f)
                        arcTo(2f, 2f, 0f, false, true, 8f, 20f)
                        verticalLineTo(12f)
                        arcTo(4f, 4f, 0f, false, false, 7.2f, 9.6f)
                        lineTo(6.6f, 8.8f)
                        arcTo(3f, 3f, 0f, false, true, 6f, 7f)
                        verticalLineTo(3f)
                        arcTo(1f, 1f, 0f, false, true, 7f, 2f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 6f)
                        horizontalLineTo(18f)
                    }
                }
                "flashlight-off" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11.652f, 6f)
                        horizontalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 13f)
                        verticalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 16f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 14f, 22f)
                        horizontalLineTo(10f)
                        arcTo(2f, 2f, 0f, false, true, 8f, 20f)
                        verticalLineTo(12f)
                        arcTo(4f, 4f, 0f, false, false, 7.2f, 9.6f)
                        lineTo(6.6f, 8.8f)
                        arcTo(3f, 3f, 0f, false, true, 6f, 7f)
                        verticalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 2f)
                        lineTo(22f, 22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.649f, 2f)
                        horizontalLineTo(17f)
                        arcTo(1f, 1f, 0f, false, true, 18f, 3f)
                        verticalLineTo(7f)
                        arcTo(3f, 3f, 0f, false, true, 17.4f, 8.8f)
                        lineTo(16.8f, 9.6f)
                        arcTo(4f, 4f, 0f, false, false, 16.25f, 10.607f)
                    }
                }
                "footprints" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 16f)
                        verticalLineTo(13.62f)
                        curveTo(4f, 11.5f, 2.97f, 10.5f, 3f, 8f)
                        curveTo(3.03f, 5.28f, 4.49f, 2f, 7.5f, 2f)
                        curveTo(9.37f, 2f, 10f, 3.8f, 10f, 5.5f)
                        curveTo(10f, 8.61f, 8f, 11.16f, 8f, 14.18f)
                        verticalLineTo(16f)
                        arcTo(2f, 2f, 0f, true, true, 4f, 16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 20f)
                        verticalLineTo(17.62f)
                        curveTo(20f, 15.5f, 21.03f, 14.5f, 21f, 12f)
                        curveTo(20.97f, 9.28f, 19.51f, 6f, 16.5f, 6f)
                        curveTo(14.63f, 6f, 14f, 7.8f, 14f, 9.5f)
                        curveTo(14f, 12.61f, 16f, 15.16f, 16f, 18.18f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, true, false, 20f, 20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 17f)
                        horizontalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 13f)
                        horizontalLineTo(8f)
                    }
                }
                "fuel" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 13f)
                        horizontalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 15f)
                        verticalLineTo(17f)
                        arcTo(2f, 2f, 0f, false, false, 22f, 17f)
                        verticalLineTo(10.002f)
                        arcTo(2f, 2f, 0f, false, false, 21.41f, 8.582f)
                        lineTo(18f, 5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 21f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 12f, 3f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 3f, 5f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 21f)
                        horizontalLineTo(15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 9f)
                        horizontalLineTo(14f)
                    }
                }
                "funnel" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 20f)
                        arcTo(1f, 1f, 0f, false, false, 10.553f, 20.895f)
                        lineTo(12.553f, 21.895f)
                        arcTo(1f, 1f, 0f, false, false, 14f, 21f)
                        verticalLineTo(14f)
                        arcTo(2f, 2f, 0f, false, true, 14.517f, 12.659f)
                        lineTo(21.74f, 4.67f)
                        arcTo(1f, 1f, 0f, false, false, 21f, 3f)
                        horizontalLineTo(3f)
                        arcTo(1f, 1f, 0f, false, false, 2.258f, 4.67f)
                        lineTo(9.483f, 12.659f)
                        arcTo(2f, 2f, 0f, false, true, 10f, 14f)
                        close()
                    }
                }
                "gamepad-2" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 11f)
                        lineTo(10f, 11f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 9f)
                        lineTo(8f, 13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 12f)
                        lineTo(15.01f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 10f)
                        lineTo(18.01f, 10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.32f, 5f)
                        horizontalLineTo(6.68f)
                        arcTo(4f, 4f, 0f, false, false, 2.702f, 8.59f)
                        lineTo(2.685f, 8.742f)
                        curveTo(2.604f, 9.416f, 2f, 14.456f, 2f, 16f)
                        arcTo(3f, 3f, 0f, false, false, 5f, 19f)
                        curveTo(6f, 19f, 6.5f, 18.5f, 7f, 18f)
                        lineTo(8.414f, 16.586f)
                        arcTo(2f, 2f, 0f, false, true, 9.828f, 16f)
                        horizontalLineTo(14.172f)
                        arcTo(2f, 2f, 0f, false, true, 15.586f, 16.586f)
                        lineTo(17f, 18f)
                        curveTo(17.5f, 18.5f, 18f, 19f, 19f, 19f)
                        arcTo(3f, 3f, 0f, false, false, 22f, 16f)
                        curveTo(22f, 14.455f, 21.396f, 9.416f, 21.315f, 8.742f)
                        quadTo(21.305f, 8.667f, 21.298f, 8.591f)
                        arcTo(4f, 4f, 0f, false, false, 17.32f, 5f)
                    }
                }
                "gauge" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 14f)
                        lineTo(16f, 10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3.34f, 19f)
                        arcTo(10f, 10f, 0f, true, true, 20.66f, 19f)
                    }
                }
                "heater" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 8f)
                        curveTo(13f, 5f, 9f, 5f, 11f, 2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15.5f, 8f)
                        curveTo(17.5f, 5f, 13.5f, 5f, 15.5f, 2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 10f)
                        horizontalLineTo(6.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 14f)
                        horizontalLineTo(6.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 16f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 16f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 16f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 6f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 8f)
                        verticalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 20f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 18f)
                        verticalLineTo(8f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                        horizontalLineTo(7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 20f)
                        verticalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 20f)
                        verticalLineTo(22f)
                    }
                }
                "house" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 21f)
                        verticalLineTo(13f)
                        arcTo(1f, 1f, 0f, false, false, 14f, 12f)
                        horizontalLineTo(10f)
                        arcTo(1f, 1f, 0f, false, false, 9f, 13f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 10f)
                        arcTo(2f, 2f, 0f, false, true, 3.709f, 8.472f)
                        lineTo(10.709f, 2.472f)
                        arcTo(2f, 2f, 0f, false, true, 13.291f, 2.472f)
                        lineTo(20.291f, 8.472f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 10f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        close()
                    }
                }
                "image" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 3f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 9f)
                        arcTo(2f, 2f, 0f, true, false, 11f, 9f)
                        arcTo(2f, 2f, 0f, true, false, 7f, 9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 15f)
                        lineTo(17.914f, 11.914f)
                        arcTo(2f, 2f, 0f, false, false, 15.086f, 11.914f)
                        lineTo(6f, 21f)
                    }
                }
                "info" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 2f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 16f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 8f)
                        horizontalLineTo(12.01f)
                    }
                }
                "key-round" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2.586f, 17.414f)
                        arcTo(2f, 2f, 0f, false, false, 2f, 18.828f)
                        verticalLineTo(21f)
                        arcTo(1f, 1f, 0f, false, false, 3f, 22f)
                        horizontalLineTo(6f)
                        arcTo(1f, 1f, 0f, false, false, 7f, 21f)
                        verticalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 8f, 19f)
                        horizontalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, false, 10f, 18f)
                        verticalLineTo(17f)
                        arcTo(1f, 1f, 0f, false, true, 11f, 16f)
                        horizontalLineTo(11.172f)
                        arcTo(2f, 2f, 0f, false, false, 12.586f, 15.414f)
                        lineTo(13.4f, 14.6f)
                        arcTo(6.5f, 6.5f, 0f, true, false, 9.4f, 10.6f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 7.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 17f, 7.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 16f, 7.5f)
                    }
                }
                "lamp-ceiling" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 2f)
                        verticalLineTo(7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14.829f, 15.998f)
                        arcTo(3f, 3f, 0f, true, true, 9.171f, 15.998f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20.92f, 14.606f)
                        arcTo(1f, 1f, 0f, false, true, 20f, 16f)
                        horizontalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3.08f, 14.606f)
                        lineTo(6.08f, 7.606f)
                        arcTo(1f, 1f, 0f, false, true, 7f, 7f)
                        horizontalLineTo(17f)
                        arcTo(1f, 1f, 0f, false, true, 17.92f, 7.606f)
                        close()
                    }
                }
                "lamp-desk" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.293f, 2.293f)
                        arcTo(1f, 1f, 0f, false, true, 11.707f, 2.293f)
                        lineTo(14.207f, 4.793f)
                        lineTo(20.201f, 6.02f)
                        arcTo(1f, 1f, 0f, false, true, 20.707f, 7.707f)
                        lineTo(13.707f, 14.707f)
                        arcTo(1f, 1f, 0f, false, true, 12.02f, 14.201f)
                        lineTo(10.793f, 8.207f)
                        lineTo(8.293f, 5.707f)
                        arcTo(1f, 1f, 0f, false, true, 8.293f, 4.293f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14.207f, 4.793f)
                        lineTo(10.793f, 8.207f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 20f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 18f)
                        horizontalLineTo(9f)
                        arcTo(2f, 2f, 0f, false, true, 11f, 20f)
                        verticalLineTo(21f)
                        arcTo(1f, 1f, 0f, false, true, 10f, 22f)
                        horizontalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3f, 21f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.086f, 6.5f)
                        lineTo(4.293f, 11.293f)
                        arcTo(1f, 1f, 0f, false, false, 4.113f, 12.463f)
                        lineTo(7f, 18f)
                    }
                }
                "lamp-floor" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 10f)
                        verticalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.929f, 7.629f)
                        arcTo(1f, 1f, 0f, false, true, 17f, 9f)
                        horizontalLineTo(7f)
                        arcTo(1f, 1f, 0f, false, true, 6.072f, 7.629f)
                        lineTo(8.072f, 2.629f)
                        arcTo(1f, 1f, 0f, false, true, 9f, 2f)
                        horizontalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, true, 15.928f, 2.629f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 22f)
                        horizontalLineTo(15f)
                    }
                }
                "languages" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 8f)
                        lineTo(11f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 14f)
                        lineTo(10f, 8f)
                        lineTo(12f, 5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 5f)
                        horizontalLineTo(14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 2f)
                        horizontalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 22f)
                        lineTo(17f, 12f)
                        lineTo(12f, 22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 18f)
                        horizontalLineTo(20f)
                    }
                }
                "layers" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12.83f, 2.18f)
                        arcTo(2f, 2f, 0f, false, false, 11.17f, 2.18f)
                        lineTo(2.6f, 6.08f)
                        arcTo(1f, 1f, 0f, false, false, 2.6f, 7.91f)
                        lineTo(11.18f, 11.82f)
                        arcTo(2f, 2f, 0f, false, false, 12.84f, 11.82f)
                        lineTo(21.42f, 7.92f)
                        arcTo(1f, 1f, 0f, false, false, 21.42f, 6.09f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(1f, 1f, 0f, false, false, 2.58f, 12.91f)
                        lineTo(11.18f, 16.82f)
                        arcTo(2f, 2f, 0f, false, false, 12.83f, 16.82f)
                        lineTo(21.41f, 12.92f)
                        arcTo(1f, 1f, 0f, false, false, 22f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 17f)
                        arcTo(1f, 1f, 0f, false, false, 2.58f, 17.91f)
                        lineTo(11.18f, 21.82f)
                        arcTo(2f, 2f, 0f, false, false, 12.83f, 21.82f)
                        lineTo(21.41f, 17.92f)
                        arcTo(1f, 1f, 0f, false, false, 22f, 17f)
                    }
                }
                "layout-grid" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 3f)
                        horizontalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 10f, 4f)
                        verticalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 9f, 10f)
                        horizontalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3f, 9f)
                        verticalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 4f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 3f)
                        horizontalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 21f, 4f)
                        verticalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 20f, 10f)
                        horizontalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, true, 14f, 9f)
                        verticalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 15f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 14f)
                        horizontalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 21f, 15f)
                        verticalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 20f, 21f)
                        horizontalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, true, 14f, 20f)
                        verticalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, true, 15f, 14f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 14f)
                        horizontalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 10f, 15f)
                        verticalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 9f, 21f)
                        horizontalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3f, 20f)
                        verticalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, true, 4f, 14f)
                        close()
                    }
                }
                "leaf" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 20f)
                        arcTo(10f, 10f, 0f, false, false, 21f, 10f)
                        arcTo(25.9f, 25.9f, 0f, false, false, 19.96f, 2.719f)
                        arcTo(1f, 1f, 0f, false, false, 18.205f, 2.394f)
                        curveTo(15.833f, 5.5f, 13f, 5.5f, 9.8f, 6.1f)
                        arcTo(7f, 7f, 0f, false, false, 11f, 20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 21f)
                        arcTo(5f, 5f, 0f, false, true, 4.911f, 16.456f)
                        curveTo(7.613f, 15.212f, 8.351f, 15.24f, 11f, 13f)
                    }
                }
                "lightbulb" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 14f)
                        curveTo(15.2f, 13f, 15.7f, 12.3f, 16.5f, 11.5f)
                        curveTo(17.5f, 10.6f, 18f, 9.3f, 18f, 8f)
                        arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                        curveTo(6f, 9f, 6.2f, 10.2f, 7.5f, 11.5f)
                        curveTo(8.2f, 12.2f, 8.8f, 13f, 9f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 18f)
                        horizontalLineTo(15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 22f)
                        horizontalLineTo(14f)
                    }
                }
                "link" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 6f)
                        lineTo(12.5f, 4.5f)
                        arcTo(5f, 5f, 0f, false, true, 20.915f, 8.01f)
                        arcTo(5f, 5f, 0f, false, true, 19.5f, 11.5f)
                        lineTo(18f, 13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13f, 18f)
                        lineTo(11.5f, 19.5f)
                        arcTo(5f, 5f, 0f, false, true, 3.085f, 15.99f)
                        arcTo(5f, 5f, 0f, false, true, 4.5f, 12.5f)
                        lineTo(6f, 11f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 15f)
                        lineTo(15f, 9f)
                    }
                }
                "lock" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 11f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 13f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 22f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 20f)
                        verticalLineTo(13f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 11f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 11f)
                        verticalLineTo(7f)
                        arcTo(5f, 5f, 0f, false, true, 17f, 7f)
                        verticalLineTo(11f)
                    }
                }
                "lock-open" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 11f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 13f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 22f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 20f)
                        verticalLineTo(13f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 11f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 11f)
                        verticalLineTo(7f)
                        arcTo(5f, 5f, 0f, false, true, 16.9f, 6f)
                    }
                }
                "log-out" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 17f)
                        lineTo(21f, 12f)
                        lineTo(16f, 7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 12f)
                        horizontalLineTo(9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                        horizontalLineTo(9f)
                    }
                }
                "maximize" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 3f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 3f, 5f)
                        verticalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 8f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, false, 19f, 3f)
                        horizontalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 16f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, false, 5f, 21f)
                        horizontalLineTo(8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 21f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, false, 21f, 19f)
                        verticalLineTo(16f)
                    }
                }
                "mic" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 19f)
                        verticalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 10f)
                        verticalLineTo(12f)
                        arcTo(7f, 7f, 0f, false, true, 5f, 12f)
                        verticalLineTo(10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 2f)
                        horizontalLineTo(12f)
                        arcTo(3f, 3f, 0f, false, true, 15f, 5f)
                        verticalLineTo(12f)
                        arcTo(3f, 3f, 0f, false, true, 12f, 15f)
                        horizontalLineTo(12f)
                        arcTo(3f, 3f, 0f, false, true, 9f, 12f)
                        verticalLineTo(5f)
                        arcTo(3f, 3f, 0f, false, true, 12f, 2f)
                        close()
                    }
                }
                "microwave" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 4f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 6f)
                        verticalLineTo(17f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 19f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 17f)
                        verticalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 4f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 8f)
                        horizontalLineTo(13f)
                        arcTo(1f, 1f, 0f, false, true, 14f, 9f)
                        verticalLineTo(14f)
                        arcTo(1f, 1f, 0f, false, true, 13f, 15f)
                        horizontalLineTo(7f)
                        arcTo(1f, 1f, 0f, false, true, 6f, 14f)
                        verticalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 7f, 8f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 8f)
                        verticalLineTo(15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 19f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 19f)
                        verticalLineTo(21f)
                    }
                }
                "minus" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 12f)
                        horizontalLineTo(19f)
                    }
                }
                "monitor" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 3f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 5f)
                        verticalLineTo(15f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 17f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 15f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 21f)
                        lineTo(16f, 21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 17f)
                        lineTo(12f, 21f)
                    }
                }
                "moon" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20.985f, 12.486f)
                        arcTo(9f, 9f, 0f, true, true, 11.512f, 3.014f)
                        curveTo(11.917f, 2.992f, 12.129f, 3.474f, 11.914f, 3.817f)
                        arcTo(6f, 6f, 0f, false, false, 20.182f, 12.085f)
                        curveTo(20.526f, 11.87f, 21.007f, 12.081f, 20.985f, 12.486f)
                    }
                }
                "moon-star" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 5f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 3f)
                        verticalLineTo(7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20.985f, 12.486f)
                        arcTo(9f, 9f, 0f, true, true, 11.512f, 3.014f)
                        curveTo(11.917f, 2.992f, 12.129f, 3.474f, 11.914f, 3.817f)
                        arcTo(6f, 6f, 0f, false, false, 20.182f, 12.085f)
                        curveTo(20.526f, 11.87f, 21.007f, 12.081f, 20.985f, 12.486f)
                    }
                }
                "notebook-pen" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13.4f, 2f)
                        horizontalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, false, 4f, 4f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, false, 6f, 22f)
                        horizontalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, false, 20f, 20f)
                        verticalLineTo(12.6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 6f)
                        horizontalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 10f)
                        horizontalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 14f)
                        horizontalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 18f)
                        horizontalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21.378f, 5.626f)
                        arcTo(1f, 1f, 0f, true, false, 18.374f, 2.622f)
                        lineTo(13.364f, 7.634f)
                        arcTo(2f, 2f, 0f, false, false, 12.858f, 8.488f)
                        lineTo(12.021f, 11.358f)
                        arcTo(0.5f, 0.5f, 0f, false, false, 12.641f, 11.978f)
                        lineTo(15.511f, 11.141f)
                        arcTo(2f, 2f, 0f, false, false, 16.365f, 10.635f)
                        close()
                    }
                }
                "palette" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 22f)
                        arcTo(1f, 1f, 0f, false, true, 12f, 2f)
                        arcTo(10f, 9f, 0f, false, true, 22f, 11f)
                        arcTo(5f, 5f, 0f, false, true, 17f, 16f)
                        horizontalLineTo(14.75f)
                        arcTo(1.75f, 1.75f, 0f, false, false, 13.35f, 18.8f)
                        lineTo(13.65f, 19.2f)
                        arcTo(1.75f, 1.75f, 0f, false, true, 12.25f, 22f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13f, 6.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 14f, 6.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 13f, 6.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 10.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 18f, 10.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 17f, 10.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 12.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 7f, 12.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 6f, 12.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 7.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 9f, 7.5f)
                        arcTo(0.5f, 0.5f, 0f, true, false, 8f, 7.5f)
                    }
                }
                "pause" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 3f)
                        horizontalLineTo(18f)
                        arcTo(1f, 1f, 0f, false, true, 19f, 4f)
                        verticalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 18f, 21f)
                        horizontalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, true, 14f, 20f)
                        verticalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 15f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 3f)
                        horizontalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 10f, 4f)
                        verticalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 9f, 21f)
                        horizontalLineTo(6f)
                        arcTo(1f, 1f, 0f, false, true, 5f, 20f)
                        verticalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 6f, 3f)
                        close()
                    }
                }
                "pencil" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21.174f, 6.812f)
                        arcTo(1f, 1f, 0f, false, false, 17.188f, 2.825f)
                        lineTo(3.842f, 16.174f)
                        arcTo(2f, 2f, 0f, false, false, 3.342f, 17.004f)
                        lineTo(2.021f, 21.356f)
                        arcTo(0.5f, 0.5f, 0f, false, false, 2.644f, 21.978f)
                        lineTo(6.997f, 20.658f)
                        arcTo(2f, 2f, 0f, false, false, 7.827f, 20.161f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 5f)
                        lineTo(19f, 9f)
                    }
                }
                "plane-takeoff" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 22f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6.36f, 17.4f)
                        lineTo(4f, 17f)
                        lineTo(2f, 13f)
                        lineTo(3.1f, 12.45f)
                        arcTo(2f, 2f, 0f, false, true, 4.9f, 12.45f)
                        lineTo(5.07f, 12.55f)
                        arcTo(2f, 2f, 0f, false, false, 6.87f, 12.55f)
                        lineTo(8f, 12f)
                        lineTo(5f, 6f)
                        lineTo(5.9f, 5.55f)
                        arcTo(2f, 2f, 0f, false, true, 7.99f, 5.75f)
                        lineTo(12.01f, 8.75f)
                        arcTo(2f, 2f, 0f, false, false, 14.11f, 8.95f)
                        lineTo(18.3f, 6.89f)
                        arcTo(2.4f, 2.4f, 0f, false, true, 20.03f, 6.72f)
                        lineTo(21f, 7f)
                        arcTo(1.4f, 1.4f, 0f, false, true, 21.87f, 8.99f)
                        lineTo(21.49f, 9.75f)
                        curveTo(21.26f, 10.21f, 20.89f, 10.59f, 20.42f, 10.83f)
                        lineTo(7.58f, 17.2f)
                        arcTo(2f, 2f, 0f, false, true, 6.36f, 17.38f)
                        close()
                    }
                }
                "play" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 5f)
                        arcTo(2f, 2f, 0f, false, true, 8.008f, 3.272f)
                        lineTo(20.005f, 10.27f)
                        arcTo(2f, 2f, 0f, false, true, 20.008f, 13.728f)
                        lineTo(8.008f, 20.728f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 19f)
                        close()
                    }
                }
                "plug" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 22f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 8f)
                        verticalLineTo(2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 8f)
                        arcTo(1f, 1f, 0f, false, true, 18f, 9f)
                        verticalLineTo(13f)
                        arcTo(4f, 4f, 0f, false, true, 14f, 17f)
                        horizontalLineTo(10f)
                        arcTo(4f, 4f, 0f, false, true, 6f, 13f)
                        verticalLineTo(9f)
                        arcTo(1f, 1f, 0f, false, true, 7f, 8f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 8f)
                        verticalLineTo(2f)
                    }
                }
                "plug-zap" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6.3f, 20.3f)
                        arcTo(2.4f, 2.4f, 0f, false, false, 9.7f, 20.3f)
                        lineTo(12f, 18f)
                        lineTo(6f, 12f)
                        lineTo(3.7f, 14.3f)
                        arcTo(2.4f, 2.4f, 0f, false, false, 3.7f, 17.7f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 22f)
                        lineTo(5f, 19f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.5f, 13.5f)
                        lineTo(10f, 11f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.5f, 16.5f)
                        lineTo(13f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 3f)
                        lineTo(14f, 7f)
                        horizontalLineTo(20f)
                        lineTo(16f, 11f)
                    }
                }
                "plus" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 12f)
                        horizontalLineTo(19f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 5f)
                        verticalLineTo(19f)
                    }
                }
                "power" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 2f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18.4f, 6.6f)
                        arcTo(9f, 9f, 0f, true, true, 5.63f, 6.64f)
                    }
                }
                "printer" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 18f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 16f)
                        verticalLineTo(11f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 9f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 11f)
                        verticalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 18f)
                        horizontalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 9f)
                        verticalLineTo(3f)
                        arcTo(1f, 1f, 0f, false, true, 7f, 2f)
                        horizontalLineTo(17f)
                        arcTo(1f, 1f, 0f, false, true, 18f, 3f)
                        verticalLineTo(9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 14f)
                        horizontalLineTo(17f)
                        arcTo(1f, 1f, 0f, false, true, 18f, 15f)
                        verticalLineTo(21f)
                        arcTo(1f, 1f, 0f, false, true, 17f, 22f)
                        horizontalLineTo(7f)
                        arcTo(1f, 1f, 0f, false, true, 6f, 21f)
                        verticalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, true, 7f, 14f)
                        close()
                    }
                }
                "radar" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.07f, 4.93f)
                        arcTo(10f, 10f, 0f, false, false, 6.99f, 3.34f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 6f)
                        horizontalLineTo(4.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2.29f, 9.62f)
                        arcTo(10f, 10f, 0f, true, false, 21.31f, 8.35f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16.24f, 7.76f)
                        arcTo(6f, 6f, 0f, true, false, 8.23f, 16.67f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 18f)
                        horizontalLineTo(12.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.99f, 11.66f)
                        arcTo(6f, 6f, 0f, false, true, 15.77f, 16.67f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 12f)
                        arcTo(2f, 2f, 0f, true, false, 14f, 12f)
                        arcTo(2f, 2f, 0f, true, false, 10f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13.41f, 10.59f)
                        lineTo(19.07f, 4.93f)
                    }
                }
                "radio-tower" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.9f, 16.1f)
                        curveTo(1f, 12.2f, 1f, 5.8f, 4.9f, 1.9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7.8f, 4.7f)
                        arcTo(6.14f, 6.14f, 0f, false, false, 7f, 12.2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 9f)
                        arcTo(2f, 2f, 0f, true, false, 14f, 9f)
                        arcTo(2f, 2f, 0f, true, false, 10f, 9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16.2f, 4.8f)
                        curveTo(18.2f, 6.8f, 18.46f, 9.91f, 17f, 12.27f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.1f, 1.9f)
                        arcTo(9.96f, 9.96f, 0f, false, true, 19.1f, 16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.5f, 18f)
                        horizontalLineTo(14.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 22f)
                        lineTo(12f, 11f)
                        lineTo(16f, 22f)
                    }
                }
                "refresh-cw" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 12f)
                        arcTo(9f, 9f, 0f, false, true, 12f, 3f)
                        arcTo(9.75f, 9.75f, 0f, false, true, 18.74f, 5.74f)
                        lineTo(21f, 8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 3f)
                        verticalLineTo(8f)
                        horizontalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 12f)
                        arcTo(9f, 9f, 0f, false, true, 12f, 21f)
                        arcTo(9.75f, 9.75f, 0f, false, true, 5.26f, 18.26f)
                        lineTo(3f, 16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 16f)
                        horizontalLineTo(3f)
                        verticalLineTo(21f)
                    }
                }
                "refrigerator" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 6f)
                        arcTo(4f, 4f, 0f, false, true, 9f, 2f)
                        horizontalLineTo(15f)
                        arcTo(4f, 4f, 0f, false, true, 19f, 6f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 17f, 22f)
                        horizontalLineTo(7f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 20f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 10f)
                        horizontalLineTo(19f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 7f)
                        verticalLineTo(13f)
                    }
                }
                "robot-vacuum" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 17f)
                        horizontalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 12f)
                        horizontalLineTo(12.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 12f)
                        arcTo(5f, 5f, 0f, false, false, 7f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 2f)
                        verticalLineTo(4.8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 5f)
                        horizontalLineTo(4.8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 5f)
                        horizontalLineTo(19.2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 2f)
                        verticalLineTo(4.8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 22f, 12f)
                        arcTo(10f, 10f, 0f, true, false, 2f, 12f)
                    }
                }
                "scan-line" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 7f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                        horizontalLineTo(7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 3f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                        verticalLineTo(7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 17f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                        horizontalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 12f)
                        horizontalLineTo(17f)
                    }
                }
                "search" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 21f)
                        lineTo(16.66f, 16.66f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 11f)
                        arcTo(8f, 8f, 0f, true, false, 19f, 11f)
                        arcTo(8f, 8f, 0f, true, false, 3f, 11f)
                    }
                }
                "share-2" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 5f)
                        arcTo(3f, 3f, 0f, true, false, 21f, 5f)
                        arcTo(3f, 3f, 0f, true, false, 15f, 5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 9f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 3f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 19f)
                        arcTo(3f, 3f, 0f, true, false, 21f, 19f)
                        arcTo(3f, 3f, 0f, true, false, 15f, 19f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.59f, 13.51f)
                        lineTo(15.42f, 17.49f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15.41f, 6.51f)
                        lineTo(8.59f, 10.49f)
                    }
                }
                "shield" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 13f)
                        curveTo(20f, 18f, 16.5f, 20.5f, 12.34f, 21.95f)
                        arcTo(1f, 1f, 0f, false, true, 11.67f, 21.94f)
                        curveTo(7.5f, 20.5f, 4f, 18f, 4f, 13f)
                        verticalLineTo(6f)
                        arcTo(1f, 1f, 0f, false, true, 5f, 5f)
                        curveTo(7f, 5f, 9.5f, 3.8f, 11.24f, 2.28f)
                        arcTo(1.17f, 1.17f, 0f, false, true, 12.76f, 2.28f)
                        curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f)
                        arcTo(1f, 1f, 0f, false, true, 20f, 6f)
                        close()
                    }
                }
                "shield-check" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 13f)
                        curveTo(20f, 18f, 16.5f, 20.5f, 12.34f, 21.95f)
                        arcTo(1f, 1f, 0f, false, true, 11.67f, 21.94f)
                        curveTo(7.5f, 20.5f, 4f, 18f, 4f, 13f)
                        verticalLineTo(6f)
                        arcTo(1f, 1f, 0f, false, true, 5f, 5f)
                        curveTo(7f, 5f, 9.5f, 3.8f, 11.24f, 2.28f)
                        arcTo(1.17f, 1.17f, 0f, false, true, 12.76f, 2.28f)
                        curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f)
                        arcTo(1f, 1f, 0f, false, true, 20f, 6f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 12f)
                        lineTo(11f, 14f)
                        lineTo(15f, 10f)
                    }
                }
                "shield-off" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 2f)
                        lineTo(22f, 22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 5f)
                        arcTo(1f, 1f, 0f, false, false, 4f, 6f)
                        verticalLineTo(13f)
                        curveTo(4f, 18f, 7.5f, 20.5f, 11.67f, 21.94f)
                        arcTo(1f, 1f, 0f, false, false, 12.34f, 21.95f)
                        curveTo(14.69f, 21.13f, 16.82f, 19.98f, 18.24f, 18.24f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.309f, 3.652f)
                        arcTo(12.3f, 12.3f, 0f, false, false, 11.24f, 2.28f)
                        arcTo(1.17f, 1.17f, 0f, false, true, 12.76f, 2.28f)
                        curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f)
                        arcTo(1f, 1f, 0f, false, true, 20f, 6f)
                        verticalLineTo(13f)
                        arcTo(10f, 10f, 0f, false, true, 19.92f, 14.264f)
                    }
                }
                "shower-head" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 4f)
                        lineTo(6.5f, 6.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13.5f, 6.5f)
                        arcTo(4.95f, 4.95f, 0f, false, false, 6.5f, 13.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 5f)
                        lineTo(5f, 15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 17f)
                        verticalLineTo(17.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 16f)
                        verticalLineTo(16.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13f, 13f)
                        verticalLineTo(13.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 10f)
                        verticalLineTo(10.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 20f)
                        verticalLineTo(20.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 14f)
                        verticalLineTo(14.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 11f)
                        verticalLineTo(11.01f)
                    }
                }
                "signal-high" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 20f)
                        horizontalLineTo(2.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 20f)
                        verticalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 20f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 20f)
                        verticalLineTo(8f)
                    }
                }
                "snowflake" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 20f)
                        lineTo(8.75f, 17.5f)
                        lineTo(6f, 18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 4f)
                        lineTo(8.75f, 6.5f)
                        lineTo(6f, 6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 20f)
                        lineTo(15.25f, 17.5f)
                        lineTo(18f, 18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 4f)
                        lineTo(15.25f, 6.5f)
                        lineTo(18f, 6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 21f)
                        lineTo(14f, 15f)
                        horizontalLineTo(10f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 3f)
                        lineTo(14f, 9f)
                        lineTo(15.5f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        horizontalLineTo(8.5f)
                        lineTo(10f, 9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 10f)
                        lineTo(18.5f, 12f)
                        lineTo(20f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 12f)
                        horizontalLineTo(15.5f)
                        lineTo(14f, 15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 10f)
                        lineTo(5.5f, 12f)
                        lineTo(4f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 21f)
                        lineTo(10f, 15f)
                        lineTo(8.5f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 3f)
                        lineTo(10f, 9f)
                        horizontalLineTo(14f)
                    }
                }
                "sofa" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 9f)
                        verticalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, false, 18f, 4f)
                        horizontalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, false, 4f, 6f)
                        verticalLineTo(9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 16f)
                        arcTo(2f, 2f, 0f, false, false, 4f, 18f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, false, 22f, 16f)
                        verticalLineTo(11f)
                        arcTo(2f, 2f, 0f, false, false, 18f, 11f)
                        verticalLineTo(12.5f)
                        arcTo(0.5f, 0.5f, 0f, false, true, 17.5f, 13f)
                        horizontalLineTo(6.5f)
                        arcTo(0.5f, 0.5f, 0f, false, true, 6f, 12.5f)
                        verticalLineTo(11f)
                        arcTo(2f, 2f, 0f, false, false, 2f, 11f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 18f)
                        verticalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 18f)
                        verticalLineTo(20f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 4f)
                        verticalLineTo(13f)
                    }
                }
                "solar-panel" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 2f)
                        horizontalLineTo(13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14.28f, 14f)
                        lineTo(9.72f, 22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 22f)
                        lineTo(19.442f, 18f)
                        horizontalLineTo(4.558f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 10f)
                        verticalLineTo(12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6.245f, 15.04f)
                        arcTo(2f, 2f, 0f, false, true, 8f, 14f)
                        horizontalLineTo(20f)
                        arcTo(1f, 1f, 0f, false, true, 20.864f, 15.505f)
                        lineTo(17.754f, 20.962f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 22f)
                        horizontalLineTo(4f)
                        arcTo(1f, 1f, 0f, false, true, 3.137f, 20.494f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 2f)
                        arcTo(4f, 4f, 0f, false, true, 3f, 6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.66f, 7.66f)
                        lineTo(10.07f, 9.07f)
                    }
                }
                "soup" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11.248f, 3f)
                        curveTo(11.521f, 3.1f, 12.056f, 3.53f, 11.995f, 4.36f)
                        curveTo(11.945f, 5.19f, 11.057f, 5.56f, 11.006f, 6.38f)
                        curveTo(10.946f, 7.16f, 11.339f, 7.62f, 11.733f, 8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16.252f, 3f)
                        curveTo(16.52f, 3.1f, 17.046f, 3.53f, 16.997f, 4.36f)
                        curveTo(16.937f, 5.19f, 16.074f, 5.56f, 16.004f, 6.38f)
                        curveTo(15.954f, 7.16f, 16.342f, 7.62f, 16.729f, 8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.5f, 12f)
                        lineTo(22f, 6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 12f)
                        arcTo(1f, 1f, 0f, false, false, 3.01f, 13.133f)
                        arcTo(9f, 9f, 0f, false, false, 12f, 21f)
                        arcTo(9f, 9f, 0f, false, false, 20.99f, 13.133f)
                        arcTo(1f, 1f, 0f, false, false, 20f, 12f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6.252f, 3f)
                        curveTo(6.52f, 3.1f, 7.046f, 3.53f, 6.997f, 4.36f)
                        curveTo(6.937f, 5.19f, 6.074f, 5.56f, 6.004f, 6.38f)
                        curveTo(5.954f, 7.16f, 6.342f, 7.62f, 6.739f, 8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 21f)
                        horizontalLineTo(17f)
                    }
                }
                "sparkles" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11.017f, 2.814f)
                        arcTo(1f, 1f, 0f, false, true, 12.983f, 2.814f)
                        lineTo(14.034f, 8.372f)
                        arcTo(2f, 2f, 0f, false, false, 15.628f, 9.966f)
                        lineTo(21.186f, 11.017f)
                        arcTo(1f, 1f, 0f, false, true, 21.186f, 12.983f)
                        lineTo(15.628f, 14.034f)
                        arcTo(2f, 2f, 0f, false, false, 14.034f, 15.628f)
                        lineTo(12.983f, 21.186f)
                        arcTo(1f, 1f, 0f, false, true, 11.017f, 21.186f)
                        lineTo(9.966f, 15.628f)
                        arcTo(2f, 2f, 0f, false, false, 8.372f, 14.034f)
                        lineTo(2.814f, 12.983f)
                        arcTo(1f, 1f, 0f, false, true, 2.814f, 11.017f)
                        lineTo(8.372f, 9.966f)
                        arcTo(2f, 2f, 0f, false, false, 9.966f, 8.372f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 2f)
                        verticalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 4f)
                        horizontalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 20f)
                        arcTo(2f, 2f, 0f, true, false, 6f, 20f)
                        arcTo(2f, 2f, 0f, true, false, 2f, 20f)
                    }
                }
                "speaker" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 2f)
                        horizontalLineTo(18f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 4f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 18f, 22f)
                        horizontalLineTo(6f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 20f)
                        verticalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 6f, 2f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 6f)
                        horizontalLineTo(12.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 14f)
                        arcTo(4f, 4f, 0f, true, false, 16f, 14f)
                        arcTo(4f, 4f, 0f, true, false, 8f, 14f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 14f)
                        horizontalLineTo(12.01f)
                    }
                }
                "square" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 3f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                        close()
                    }
                }
                "square-plus" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 3f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 12f)
                        horizontalLineTo(16f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 8f)
                        verticalLineTo(16f)
                    }
                }
                "sun" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 12f)
                        arcTo(4f, 4f, 0f, true, false, 16f, 12f)
                        arcTo(4f, 4f, 0f, true, false, 8f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 2f)
                        verticalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 20f)
                        verticalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.93f, 4.93f)
                        lineTo(6.34f, 6.34f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.66f, 17.66f)
                        lineTo(19.07f, 19.07f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        horizontalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 12f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6.34f, 17.66f)
                        lineTo(4.93f, 19.07f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.07f, 4.93f)
                        lineTo(17.66f, 6.34f)
                    }
                }
                "sunrise" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 3f)
                        verticalLineTo(9f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 17f)
                        arcTo(4f, 4f, 0f, false, false, 8f, 17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.07f, 9.93f)
                        lineTo(17.66f, 11.34f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 17f)
                        horizontalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 17f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 21f)
                        horizontalLineTo(2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.93f, 9.93f)
                        lineTo(6.34f, 11.34f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 6f)
                        lineTo(12f, 3f)
                        lineTo(15f, 6f)
                    }
                }
                "sunset" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 9f)
                        verticalLineTo(3f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15f, 6f)
                        lineTo(12f, 9f)
                        lineTo(9f, 6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 17f)
                        arcTo(4f, 4f, 0f, false, false, 8f, 17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.07f, 9.93f)
                        lineTo(17.66f, 11.34f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 17f)
                        horizontalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 17f)
                        horizontalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 21f)
                        horizontalLineTo(2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.93f, 9.93f)
                        lineTo(6.34f, 11.34f)
                    }
                }
                "table-2" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 9f)
                        horizontalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 3f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 3f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                        verticalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                        verticalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                        close()
                    }
                }
                "thermometer" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 4f)
                        verticalLineTo(14.54f)
                        arcTo(4f, 4f, 0f, true, true, 10f, 14.54f)
                        verticalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 14f, 4f)
                    }
                }
                "thermometer-sun" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 2f)
                        verticalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 8f)
                        arcTo(4f, 4f, 0f, false, false, 10.355f, 15.647f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        horizontalLineTo(4f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 14.54f)
                        arcTo(4f, 4f, 0f, true, true, 16f, 14.54f)
                        verticalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 4f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4.93f, 4.93f)
                        lineTo(6.34f, 6.34f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6.34f, 17.66f)
                        lineTo(4.93f, 19.07f)
                    }
                }
                "timer" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 2f)
                        lineTo(14f, 2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 14f)
                        lineTo(15f, 11f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 14f)
                        arcTo(8f, 8f, 0f, true, false, 20f, 14f)
                        arcTo(8f, 8f, 0f, true, false, 4f, 14f)
                    }
                }
                "toggle-left" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 12f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 6f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 5f)
                        horizontalLineTo(15f)
                        arcTo(7f, 7f, 0f, false, true, 22f, 12f)
                        verticalLineTo(12f)
                        arcTo(7f, 7f, 0f, false, true, 15f, 19f)
                        horizontalLineTo(9f)
                        arcTo(7f, 7f, 0f, false, true, 2f, 12f)
                        verticalLineTo(12f)
                        arcTo(7f, 7f, 0f, false, true, 9f, 5f)
                        close()
                    }
                }
                "toggle-right" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 18f, 12f)
                        arcTo(3f, 3f, 0f, true, false, 12f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 5f)
                        horizontalLineTo(15f)
                        arcTo(7f, 7f, 0f, false, true, 22f, 12f)
                        verticalLineTo(12f)
                        arcTo(7f, 7f, 0f, false, true, 15f, 19f)
                        horizontalLineTo(9f)
                        arcTo(7f, 7f, 0f, false, true, 2f, 12f)
                        verticalLineTo(12f)
                        arcTo(7f, 7f, 0f, false, true, 9f, 5f)
                        close()
                    }
                }
                "trash" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10f, 11f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 11f)
                        verticalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 6f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 17f, 22f)
                        horizontalLineTo(7f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 20f)
                        verticalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 6f)
                        horizontalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8f, 6f)
                        verticalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 10f, 2f)
                        horizontalLineTo(14f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 4f)
                        verticalLineTo(6f)
                    }
                }
                "tv" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 2f)
                        lineTo(12f, 7f)
                        lineTo(7f, 2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 7f)
                        horizontalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 9f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 22f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 20f)
                        verticalLineTo(9f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 7f)
                        close()
                    }
                }
                "user-round" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 8f)
                        arcTo(5f, 5f, 0f, true, false, 17f, 8f)
                        arcTo(5f, 5f, 0f, true, false, 7f, 8f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(20f, 21f)
                        arcTo(8f, 8f, 0f, false, false, 4f, 21f)
                    }
                }
                "user-search" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 7f)
                        arcTo(4f, 4f, 0f, true, false, 14f, 7f)
                        arcTo(4f, 4f, 0f, true, false, 6f, 7f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(10.3f, 15f)
                        horizontalLineTo(7f)
                        arcTo(4f, 4f, 0f, false, false, 3f, 19f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 17f)
                        arcTo(3f, 3f, 0f, true, false, 20f, 17f)
                        arcTo(3f, 3f, 0f, true, false, 14f, 17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 21f)
                        lineTo(19.1f, 19.1f)
                    }
                }
                "users" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(14f, 22f)
                        verticalLineTo(21f)
                        arcTo(3f, 3f, 0f, false, false, 11f, 18f)
                        horizontalLineTo(5f)
                        arcTo(3f, 3f, 0f, false, false, 2f, 21f)
                        verticalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 16f)
                        verticalLineTo(15f)
                        arcTo(3f, 3f, 0f, false, false, 19f, 12f)
                        horizontalLineTo(15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(13f, 5f)
                        arcTo(3f, 3f, 0f, true, false, 19f, 5f)
                        arcTo(3f, 3f, 0f, true, false, 13f, 5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 11f)
                        arcTo(3f, 3f, 0f, true, false, 11f, 11f)
                        arcTo(3f, 3f, 0f, true, false, 5f, 11f)
                    }
                }
                "utensils" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 2f)
                        verticalLineTo(9f)
                        curveTo(3f, 10.1f, 3.9f, 11f, 5f, 11f)
                        horizontalLineTo(9f)
                        arcTo(2f, 2f, 0f, false, false, 11f, 9f)
                        verticalLineTo(2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 2f)
                        verticalLineTo(22f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(21f, 15f)
                        verticalLineTo(2f)
                        arcTo(5f, 5f, 0f, false, false, 16f, 7f)
                        verticalLineTo(13f)
                        curveTo(16f, 14.1f, 16.9f, 15f, 18f, 15f)
                        close()
                        moveTo(21f, 15f)
                        verticalLineTo(22f)
                    }
                }
                "video" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 13f)
                        lineTo(21.223f, 16.482f)
                        arcTo(0.5f, 0.5f, 0f, false, false, 22f, 16.066f)
                        verticalLineTo(7.87f)
                        arcTo(0.5f, 0.5f, 0f, false, false, 21.248f, 7.438f)
                        lineTo(16f, 10.5f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(4f, 6f)
                        horizontalLineTo(14f)
                        arcTo(2f, 2f, 0f, false, true, 16f, 8f)
                        verticalLineTo(16f)
                        arcTo(2f, 2f, 0f, false, true, 14f, 18f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 16f)
                        verticalLineTo(8f)
                        arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                        close()
                    }
                }
                "volume-2" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(11f, 4.702f)
                        arcTo(0.705f, 0.705f, 0f, false, false, 9.797f, 4.204f)
                        lineTo(6.413f, 7.587f)
                        arcTo(1.4f, 1.4f, 0f, false, true, 5.416f, 8f)
                        horizontalLineTo(3f)
                        arcTo(1f, 1f, 0f, false, false, 2f, 9f)
                        verticalLineTo(15f)
                        arcTo(1f, 1f, 0f, false, false, 3f, 16f)
                        horizontalLineTo(5.416f)
                        arcTo(1.4f, 1.4f, 0f, false, true, 6.413f, 16.413f)
                        lineTo(9.796f, 19.797f)
                        arcTo(0.705f, 0.705f, 0f, false, false, 11f, 19.298f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(16f, 9f)
                        arcTo(5f, 5f, 0f, false, true, 16f, 15f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19.364f, 18.364f)
                        arcTo(9f, 9f, 0f, false, false, 19.364f, 5.636f)
                    }
                }
                "warehouse" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 21f)
                        verticalLineTo(10f)
                        arcTo(1f, 1f, 0f, false, false, 17f, 9f)
                        horizontalLineTo(7f)
                        arcTo(1f, 1f, 0f, false, false, 6f, 10f)
                        verticalLineTo(21f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(22f, 19f)
                        arcTo(2f, 2f, 0f, false, true, 20f, 21f)
                        horizontalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 2f, 19f)
                        verticalLineTo(8f)
                        arcTo(2f, 2f, 0f, false, true, 3.132f, 6.197f)
                        lineTo(11.082f, 2.223f)
                        arcTo(2f, 2f, 0f, false, true, 12.919f, 2.223f)
                        lineTo(20.867f, 6.197f)
                        arcTo(2f, 2f, 0f, false, true, 22f, 8f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 13f)
                        horizontalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 17f)
                        horizontalLineTo(18f)
                    }
                }
                "washing-machine" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(3f, 6f)
                        horizontalLineTo(6f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17f, 6f)
                        horizontalLineTo(17.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 2f)
                        horizontalLineTo(19f)
                        arcTo(2f, 2f, 0f, false, true, 21f, 4f)
                        verticalLineTo(20f)
                        arcTo(2f, 2f, 0f, false, true, 19f, 22f)
                        horizontalLineTo(5f)
                        arcTo(2f, 2f, 0f, false, true, 3f, 20f)
                        verticalLineTo(4f)
                        arcTo(2f, 2f, 0f, false, true, 5f, 2f)
                        close()
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 13f)
                        arcTo(5f, 5f, 0f, true, false, 17f, 13f)
                        arcTo(5f, 5f, 0f, true, false, 7f, 13f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 18f)
                        arcTo(2.5f, 2.5f, 0f, false, false, 12f, 13f)
                        arcTo(2.5f, 2.5f, 0f, false, true, 12f, 8f)
                    }
                }
                "waves-horizontal" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 12f)
                        quadTo(4.5f, 14f, 7f, 12f)
                        reflectiveQuadTo(12f, 12f)
                        reflectiveQuadTo(17f, 12f)
                        reflectiveQuadTo(22f, 12f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 19f)
                        quadTo(4.5f, 21f, 7f, 19f)
                        reflectiveQuadTo(12f, 19f)
                        reflectiveQuadTo(17f, 19f)
                        reflectiveQuadTo(22f, 19f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 5f)
                        quadTo(4.5f, 7f, 7f, 5f)
                        reflectiveQuadTo(12f, 5f)
                        reflectiveQuadTo(17f, 5f)
                        reflectiveQuadTo(22f, 5f)
                    }
                }
                "waves-ladder" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(19f, 5f)
                        arcTo(2f, 2f, 0f, false, false, 17f, 7f)
                        verticalLineTo(18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 18f)
                        curveTo(2.6f, 18.5f, 3.2f, 19f, 4.5f, 19f)
                        curveTo(7f, 19f, 7f, 17f, 9.5f, 17f)
                        curveTo(12.1f, 17f, 11.9f, 19f, 14.5f, 19f)
                        curveTo(17f, 19f, 17f, 17f, 19.5f, 17f)
                        curveTo(20.8f, 17f, 21.4f, 17.5f, 22f, 18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 13f)
                        horizontalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(7f, 9f)
                        horizontalLineTo(17f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9f, 5f)
                        arcTo(2f, 2f, 0f, false, false, 7f, 7f)
                        verticalLineTo(18f)
                    }
                }
                "wifi" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 20f)
                        horizontalLineTo(12.01f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(2f, 8.82f)
                        arcTo(15f, 15f, 0f, false, true, 22f, 8.82f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(5f, 12.859f)
                        arcTo(10f, 10f, 0f, false, true, 19f, 12.859f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(8.5f, 16.429f)
                        arcTo(5f, 5f, 0f, false, true, 15.5f, 16.429f)
                    }
                }
                "wind" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12.8f, 19.6f)
                        arcTo(2f, 2f, 0f, true, false, 14f, 16f)
                        horizontalLineTo(2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(17.5f, 8f)
                        arcTo(2.5f, 2.5f, 0f, true, true, 19.5f, 12f)
                        horizontalLineTo(2f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(9.8f, 4.4f)
                        arcTo(2f, 2f, 0f, true, true, 11f, 8f)
                        horizontalLineTo(2f)
                    }
                }
                "x" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(18f, 6f)
                        lineTo(6f, 18f)
                    }
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(6f, 6f)
                        lineTo(18f, 18f)
                    }
                }
                "zap" -> {
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(15.914f, 4f)
                        arcTo(1.5f, 1.5f, 0f, false, false, 13.44f, 2.439f)
                        lineTo(4.44f, 11.439f)
                        arcTo(1.5f, 1.5f, 0f, false, false, 5.5f, 14f)
                        horizontalLineTo(9.502f)
                        arcTo(0.5f, 0.5f, 0f, false, true, 9.973f, 14.666f)
                        lineTo(8.086f, 20f)
                        arcTo(1.5f, 1.5f, 0f, false, false, 10.561f, 21.56f)
                        lineTo(19.561f, 12.56f)
                        arcTo(1.5f, 1.5f, 0f, false, false, 18.5f, 10f)
                        horizontalLineTo(14.503f)
                        arcTo(0.5f, 0.5f, 0f, false, true, 14.031f, 9.333f)
                        close()
                    }
                }
                else -> {
                    // Ten la: cham tron trung tinh, khong crash
                    path(stroke = SolidColor(Color.Black), strokeLineWidth = sw,
                        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                        moveTo(12f, 12f); horizontalLineTo(12.01f)
                    }
                }
            }
        }.build()
}

/*
ISC License

Copyright (c) 2026 Lucide Icons and Contributors

Permission to use, copy, modify, and/or distribute this software for any
purpose with or without fee is hereby granted, provided that the above
copyright notice and this permission notice appear in all copies.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR
ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.
*/
