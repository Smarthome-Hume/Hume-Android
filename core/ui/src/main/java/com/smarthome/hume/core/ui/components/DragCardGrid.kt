package com.smarthome.hume.core.ui.components

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * Port DragCardGrid.swift v111: mat do TUNG HANG tu do — keo the thu
 * 3/4 vao hang thi hang thanh 3/4 the/dong, the tu resize; hang mat
 * the thi the con lai tu gian. Khong nut toggle, khong tay nam.
 * Tran mat do theo be rong the toi thieu 76dp + khe (kho 366dp -> 4).
 * Thu tu + mat do tung hang persist theo [surfaceKey], luu ngay khi doi.
 */
@Composable
fun <T> DragCardGrid(
    items: List<T>,
    surfaceKey: String,
    keyOf: (T) -> String,
    modifier: Modifier = Modifier,
    defaultColumns: Int = 2,
    showDensityControl: Boolean = true,
    cellContent: @Composable (T) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val prefs = remember(surfaceKey) {
        context.getSharedPreferences("hume_drag_$surfaceKey", 0)
    }
    val byKey = remember(items) { items.associateBy(keyOf) }
    var rows by remember(surfaceKey, items.map(keyOf)) {
        val saved = prefs.getString("rows", null)
            ?.split(";")?.map { row -> row.split(",").filter { it.isNotEmpty() } }
            ?.filter { it.isNotEmpty() }
        val valid = saved?.map { row -> row.filter { it in byKey } }
            ?.filter { it.isNotEmpty() }
        val placed = valid?.flatten()?.toSet() ?: emptySet()
        val missing = items.map(keyOf).filter { it !in placed }
        val base = (valid ?: emptyList()).toMutableList()
        if (base.isEmpty()) {
            base.addAll(missing.chunked(defaultColumns))
        } else if (missing.isNotEmpty()) {
            base.addAll(missing.chunked(defaultColumns))
        }
        mutableStateOf(base.map { it.toList() })
    }
    var dragKey by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var frames by remember { mutableStateOf<Map<String, Rect>>(emptyMap()) }
    var gridWidthPx by remember { mutableStateOf(0f) }
    val haptic = rememberHaptic()
    val spacingPx = with(density) { 12.dp.toPx() }
    val minCardPx = with(density) { 76.dp.toPx() }
    val maxDensity = if (gridWidthPx > 0f) {
        ((gridWidthPx + spacingPx) / (minCardPx + spacingPx)).toInt().coerceAtLeast(1)
    } else 4

    fun persist() {
        prefs.edit().putString(
            "rows", rows.joinToString(";") { it.joinToString(",") },
        ).apply()
    }

    Column(
        modifier.onGloballyPositioned { gridWidthPx = it.size.width.toFloat() },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { key ->
                    val item = byKey[key] ?: return@forEach
                    val isDrag = dragKey == key
                    Box(
                        Modifier
                            .weight(1f)
                            .onGloballyPositioned { coords ->
                                val pos = coords.positionInParent()
                                val rect = Rect(
                                    pos.x, pos.y,
                                    pos.x + coords.size.width,
                                    pos.y + coords.size.height,
                                )
                                if (frames[key] != rect) {
                                    frames = frames + (key to rect)
                                }
                            }
                            .graphicsLayer {
                                if (isDrag) {
                                    translationX = dragOffset.x
                                    translationY = dragOffset.y
                                    scaleX = 1.03f
                                    scaleY = 1.03f
                                    shadowElevation = 24f
                                }
                            }
                            .pointerInput(key) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        dragKey = key
                                        dragOffset = Offset.Zero
                                        haptic()
                                    },
                                    onDragEnd = {
                                        persist()
                                        dragKey = null
                                        dragOffset = Offset.Zero
                                    },
                                    onDragCancel = {
                                        dragKey = null
                                        dragOffset = Offset.Zero
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount
                                        // Chua keo du xa thi khong doi vi tri
                                        // (an giu da nhay lung tung - 16:39).
                                        if (dragOffset.getDistance() < 14.dp.toPx()) {
                                            return@detectDragGesturesAfterLongPress
                                        }
                                        val frame = frames[key] ?: return@detectDragGesturesAfterLongPress
                                        val center = Offset(
                                            frame.center.x + dragOffset.x,
                                            frame.center.y + dragOffset.y,
                                        )
                                        // Hang dich theo dai doc chua tam the keo.
                                        val rowBands = rows.map { r ->
                                            val rects = r.mapNotNull { frames[it] }
                                            if (rects.isEmpty()) null
                                            else rects.minOf { it.top } to rects.maxOf { it.bottom }
                                        }
                                        var targetRow = rowBands.indexOfFirst { band ->
                                            band != null && center.y in band.first..band.second
                                        }
                                        if (targetRow < 0) {
                                            targetRow = if (rowBands.isNotEmpty() &&
                                                center.y > (rowBands.last()?.second ?: 0f)
                                            ) rows.lastIndex else 0
                                        }
                                        val fromRow = rows.indexOfFirst { key in it }
                                        if (fromRow < 0) return@detectDragGesturesAfterLongPress
                                        // Vi tri chen trong hang dich theo x tam.
                                        val targetKeys = rows[targetRow].filter { it != key }
                                        var insertAt = targetKeys.count { k ->
                                            val r = frames[k]
                                            r != null && center.x > r.center.x
                                        }
                                        val currentRow = rows[fromRow]
                                        val currentIdx = currentRow.indexOf(key)
                                        val sameSpot = targetRow == fromRow &&
                                            insertAt == currentIdx
                                        val rowFull = targetRow != fromRow &&
                                            rows[targetRow].size >= maxDensity
                                        if (!sameSpot && !rowFull) {
                                            val newRows = rows.map { it.toMutableList() }
                                                .toMutableList()
                                            newRows[fromRow].remove(key)
                                            if (newRows[fromRow].isEmpty() &&
                                                fromRow != targetRow
                                            ) {
                                                newRows.removeAt(fromRow)
                                                if (targetRow > fromRow) targetRow -= 1
                                            }
                                            insertAt = insertAt.coerceIn(
                                                0, newRows[targetRow].size,
                                            )
                                            newRows[targetRow].add(insertAt, key)
                                            rows = newRows.map { it.toList() }
                                            persist()
                                            haptic()
                                        }
                                    },
                                )
                            },
                    ) {
                        cellContent(item)
                    }
                }
            }
        }
    }
}
