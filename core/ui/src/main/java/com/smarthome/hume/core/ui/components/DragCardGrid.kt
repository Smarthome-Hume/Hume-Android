package com.smarthome.hume.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.round

/**
 * (v111 port) DragCardGrid dung chung: giu-lau nhac the (scale 1.03,
 * bam ngon 1:1, the khac ne theo thu tu moi), tha luu thu tu; mat do
 * 2/3/4 the/dong chon bang cum nut 2|3|4 (pinch bi bo vi nuot cuon).
 * Thu tu + mat do luu SharedPreferences theo [surfaceKey].
 * The tu resize theo be rong cot (content trong cell dung weight 1f).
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
    val prefs = remember(surfaceKey) {
        context.getSharedPreferences("hume_drag_$surfaceKey", 0)
    }
    var columns by remember(surfaceKey) {
        mutableIntStateOf(prefs.getInt("columns", defaultColumns).coerceIn(2, 4))
    }
    var order by remember(surfaceKey, items.map(keyOf)) {
        val saved = prefs.getString("order", "")?.split(",")?.filter { it.isNotEmpty() }
            ?: emptyList()
        mutableStateOf(
            items.sortedBy { item ->
                saved.indexOf(keyOf(item)).let { if (it < 0) Int.MAX_VALUE else it }
            }
        )
    }
    var dragKey by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var cellSize by remember { mutableStateOf(Size.Zero) }
    val haptic = rememberHaptic()
    val cs = MaterialTheme.colorScheme

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        order.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item ->
                    val key = keyOf(item)
                    val isDrag = dragKey == key
                    Box(
                        Modifier
                            .weight(1f)
                            .onGloballyPositioned {
                                cellSize = Size(
                                    it.size.width.toFloat(), it.size.height.toFloat(),
                                )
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
                                        prefs.edit().putString(
                                            "order",
                                            order.joinToString(",") { keyOf(it) },
                                        ).apply()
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
                                        if (cellSize.width > 0f && cellSize.height > 0f) {
                                            val from = order.indexOfFirst { keyOf(it) == key }
                                            val colShift = round(
                                                dragOffset.x / cellSize.width,
                                            ).toInt()
                                            val rowShift = round(
                                                dragOffset.y / cellSize.height,
                                            ).toInt()
                                            val to = (from + rowShift * columns + colShift)
                                                .coerceIn(0, order.lastIndex)
                                            if (to != from && from >= 0) {
                                                val list = order.toMutableList()
                                                val moved = list.removeAt(from)
                                                list.add(to, moved)
                                                order = list
                                                dragOffset -= Offset(
                                                    colShift * cellSize.width,
                                                    rowShift * cellSize.height,
                                                )
                                                haptic()
                                            }
                                        }
                                    },
                                )
                            },
                    ) {
                        cellContent(item)
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        if (showDensityControl) {
            // Mat do bang KEO resize nhu iOS v111 (khong nut toggle):
            // keo tay nam sang trai = them cot (the nho lai), sang
            // phai = bot cot. Moi 56dp keo doi 1 cot, luu prefs.
            var resizeAcc by remember { mutableStateOf(0f) }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(cs.surfaceContainer)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = { resizeAcc = 0f },
                                onDragCancel = { resizeAcc = 0f },
                            ) { change, amount ->
                                change.consume()
                                resizeAcc += amount.x
                                val step = 56.dp.toPx()
                                when {
                                    resizeAcc < -step && columns < 4 -> {
                                        columns += 1
                                        prefs.edit().putInt("columns", columns).apply()
                                        resizeAcc = 0f
                                        haptic()
                                    }
                                    resizeAcc > step && columns > 2 -> {
                                        columns -= 1
                                        prefs.edit().putInt("columns", columns).apply()
                                        resizeAcc = 0f
                                        haptic()
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Text(
                        "⇔ $columns",
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
