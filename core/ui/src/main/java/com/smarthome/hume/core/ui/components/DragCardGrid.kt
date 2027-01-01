package com.smarthome.hume.core.ui.components

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Khoa drag toan cuc cho be mat long nhau (iOS DragGridCoordinator
 * v111): luoi phong nam trong cum section Nha — be mat trong nhac
 * truoc thi be mat ngoai bo qua luot giu do.
 */
object DragGridCoordinator {
    var activeSurface: String? = null
}

/**
 * Port DragCardGrid.swift v111: mat do TUNG HANG tu do — keo the thu
 * 3/4 vao hang thi hang thanh 3/4 the/dong, the tu resize; hang mat
 * the thi the con lai tu gian. Khong nut toggle, khong tay nam.
 * Tran mat do theo be rong the toi thieu 76dp + khe (kho 366dp -> 4),
 * [maxDensityCap] khoa tran them (1 = chi sap xep doc tron dong).
 * Thu tu + mat do tung hang persist theo [surfaceKey], luu ngay khi doi.
 * [handleHeight]: chi nhan giu-keo trong dai tren cua the (Ho so).
 */
@Composable
fun <T> DragCardGrid(
    items: List<T>,
    surfaceKey: String,
    keyOf: (T) -> String,
    modifier: Modifier = Modifier,
    defaultColumns: Int = 2,
    maxDensityCap: Int = Int.MAX_VALUE,
    spacing: Dp = 12.dp,
    handleHeight: Dp? = null,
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
    // Tam the luc bat dau keo: tam dich = startCenter + dragOffset,
    // KHONG lay frame slot hien tai (slot doi sau moi lan sap xep lai
    // lam tam nhay theo -> dich den nhay lung tung, user 17:14).
    var dragStartCenter by remember { mutableStateOf(Offset.Zero) }
    // Tam luc sap xep lai gan nhat: sau khi doi slot, layout dich
    // (hang co/gian) lam dai hang truot duoi ngon tay dung yen ->
    // the tu nhay tiep hang tren (emulator 17:49: tha hang 2 dap
    // hang 1). Chi sap xep tiep khi ngon tay di them >28dp.
    var lastReorderCenter by remember { mutableStateOf<Offset?>(null) }
    // Goc luoi luc nhac the: trang cuon theo khi keo (chua khoa cuon)
    // lam goc luoi troi tren man hinh; tam dich phai bu do troi do,
    // khong thi the dap vuot 1 hang (emulator 18:01).
    var dragGridOriginStart by remember { mutableStateOf(Offset.Zero) }
    var frames by remember { mutableStateOf<Map<String, Rect>>(emptyMap()) }
    // Chieu cao tu nhien tung the theo key (do that, khong dung
    // IntrinsicSize - crash voi BoxWithConstraints/marquee). Cao hang
    // = the cao nhat hang suy ra tu map nay. Truoc day rowHeights theo
    // chi so hang va CHI TANG: hang mat the cao / mat do tang thi hang
    // giu chieu cao cu. Nay rows doi (sap xep lai/mat do) thi xoa map
    // do lai tu dau -> hang co lai duoc; chi ghi o frame hang chua bi
    // ep cao, tranh the da gian theo hang ghi de chieu cao gian thanh
    // "tu nhien".
    var naturalHeights by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    // Keo that (lech >10dp, iOS DragCardGrid maxDistance > 10) thi
    // khoa tap the vua tha 400ms (iOS tapLocked/settleDrag): nha tay
    // khong kich click/toggle trong the.
    var dragMovedFar by remember { mutableStateOf(false) }
    var tapLockKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(tapLockKey) {
        if (tapLockKey != null) {
            delay(400)
            tapLockKey = null
        }
    }
    // Tap the item doi (them/bot the) thi do lai chieu cao tu nhien.
    LaunchedEffect(items.map(keyOf)) { naturalHeights = emptyMap() }
    var gridOrigin by remember { mutableStateOf(Offset.Zero) }
    var gridWidthPx by remember { mutableStateOf(0f) }
    val haptic = rememberHaptic()
    val spacingPx = with(density) { spacing.toPx() }
    val minCardPx = with(density) { 76.dp.toPx() }
    val handlePx = handleHeight?.let { with(density) { it.toPx() } }
    val maxDensity = (if (gridWidthPx > 0f) {
        ((gridWidthPx + spacingPx) / (minCardPx + spacingPx)).toInt().coerceAtLeast(1)
    } else 4).coerceAtMost(maxDensityCap)

    fun persist() {
        prefs.edit().putString(
            "rows", rows.joinToString(";") { it.joinToString(",") },
        ).apply()
    }

    Column(
        modifier
            .onGloballyPositioned {
                gridOrigin = it.positionInRoot()
                gridWidthPx = it.size.width.toFloat()
            }
            // Scroll-lock khi keo (iOS scrollLock/scrollDisabled):
            // nestedScroll connection gan tren luoi KHONG nhan delta
            // cua scrollable to tien (connection chi nhan dispatch tu
            // scrollable con chau), nen khoa bang cach tieu thu moi
            // pointer change o Initial pass trong luc dang keo: Initial
            // chay truoc Main pass cua scrollable cha -> awaitTouchSlop
            // cua cha thay change da consumed va huy cuon; detector
            // keo cua o con (Main, khong kiem consumed trong vong keo)
            // van nhan duoc. Khong keo thi khong tieu thu gi: cuon/tap
            // thuong nhu cu.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (dragKey != null) {
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
            },
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                // Cao hang = the cao nhat hang; chi ep khi da do du
                // moi the trong hang (thieu mot the chua do ma ep theo
                // the thap hon se cat the cao).
                val rowHeightPx = row.mapNotNull { naturalHeights[it] }
                    .takeIf { it.size == row.size }?.maxOrNull()
                row.forEach { key ->
                    val item = byKey[key] ?: return@forEach
                    val isDrag = dragKey == key
                    Box(
                        Modifier
                            .weight(1f)
                            .then(
                                rowHeightPx?.let { h ->
                                    Modifier.height(with(density) { h.toDp() })
                                } ?: Modifier,
                            )
                            .onGloballyPositioned { coords ->
                                val pos = coords.positionInRoot() - gridOrigin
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
                                    val slot = frames[key]
                                    val anchor = if (slot != null) {
                                        dragStartCenter - slot.center
                                    } else Offset.Zero
                                    translationX = dragOffset.x + anchor.x
                                    translationY = dragOffset.y + anchor.y
                                    scaleX = 1.03f
                                    scaleY = 1.03f
                                    shadowElevation = 24f
                                }
                            }
                            .pointerInput(key) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { offset ->
                                        val locked = DragGridCoordinator.activeSurface
                                        if ((locked != null && locked != surfaceKey) ||
                                            (handlePx != null && offset.y > handlePx)
                                        ) {
                                            dragKey = null
                                        } else {
                                            DragGridCoordinator.activeSurface = surfaceKey
                                            dragKey = key
                                            dragMovedFar = false
                                            tapLockKey = null
                                            dragOffset = Offset.Zero
                                            dragStartCenter = frames[key]?.center
                                                ?: Offset.Zero
                                            lastReorderCenter = null
                                            dragGridOriginStart = gridOrigin
                                            haptic()
                                        }
                                    },
                                    onDragEnd = {
                                        if (dragKey == key) {
                                            persist()
                                            // Keo that thi khoa tap 400ms
                                            // (LaunchedEffect tu mo).
                                            if (dragMovedFar) tapLockKey = key
                                            dragKey = null
                                            dragOffset = Offset.Zero
                                            if (DragGridCoordinator.activeSurface == surfaceKey) {
                                                DragGridCoordinator.activeSurface = null
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        if (dragKey == key) {
                                            if (dragMovedFar) tapLockKey = key
                                            dragKey = null
                                            dragOffset = Offset.Zero
                                            if (DragGridCoordinator.activeSurface == surfaceKey) {
                                                DragGridCoordinator.activeSurface = null
                                            }
                                        }
                                    },
                                    onDrag = { change, amount ->
                                        if (dragKey != key) return@detectDragGesturesAfterLongPress
                                        change.consume()
                                        dragOffset += amount
                                        if (dragOffset.getDistance() > 10.dp.toPx()) {
                                            dragMovedFar = true
                                        }
                                        // Chua keo du xa thi khong doi vi tri
                                        // (an giu da nhay lung tung - 16:39).
                                        if (dragOffset.getDistance() < 14.dp.toPx()) {
                                            return@detectDragGesturesAfterLongPress
                                        }
                                        val center = dragStartCenter + dragOffset +
                                            (dragGridOriginStart - gridOrigin)
                                        val last = lastReorderCenter
                                        if (last != null &&
                                            (center - last).getDistance() < 28.dp.toPx()
                                        ) {
                                            return@detectDragGesturesAfterLongPress
                                        }
                                        // Hang dich theo dai doc chua tam the keo.
                                        // Loai the dang keo khoi dai hang:
                                        // frame cua no mang translation
                                        // bam ngon tay, keo dai hang chua
                                        // no truot theo ngon -> dich sai.
                                        val rowBands = rows.map { r ->
                                            val rects = r.filter { it != key }
                                                .mapNotNull { frames[it] }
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
                                        if (targetRow == fromRow && rows[fromRow].size == 1) {
                                            return@detectDragGesturesAfterLongPress
                                        }
                                        val rowFull = targetRow != fromRow &&
                                            rows[targetRow].size >= maxDensity
                                        val newRows = rows.map { it.toMutableList() }
                                            .toMutableList()
                                        newRows[fromRow].remove(key)
                                        var removedRow = false
                                        if (newRows[fromRow].isEmpty()) {
                                            newRows.removeAt(fromRow)
                                            removedRow = true
                                            if (targetRow > fromRow) targetRow -= 1
                                        }
                                        if (rowFull) {
                                            // Hang dich day (vd khoa 1/dong):
                                            // chen thanh hang moi tren/duoi
                                            // theo tam keo so voi tam hang.
                                            val band = rowBands[
                                                if (removedRow && targetRow < rows.lastIndex) {
                                                    targetRow + 1
                                                } else targetRow
                                            ]
                                            val below = band != null &&
                                                center.y > (band.first + band.second) / 2f
                                            val insertRow = (targetRow + if (below) 1 else 0)
                                                .coerceIn(0, newRows.size)
                                            // Chen lai dung cho cu = khong doi.
                                            if (removedRow && insertRow == fromRow) {
                                                return@detectDragGesturesAfterLongPress
                                            }
                                            newRows.add(insertRow, mutableListOf(key))
                                        } else {
                                            val targetKeys = newRows[targetRow]
                                            val insertAt = targetKeys.count { k ->
                                                val r = frames[k]
                                                r != null && center.x > r.center.x
                                            }.coerceIn(0, targetKeys.size)
                                            targetKeys.add(insertAt, key)
                                        }
                                        if (newRows.map { it.toList() } != rows) {
                                            rows = newRows.map { it.toList() }
                                            // Cau truc hang doi: do lai cao
                                            // tu nhien de hang co/gian theo
                                            // the moi (khong giu cao cu).
                                            naturalHeights = emptyMap()
                                            lastReorderCenter = center
                                            persist()
                                            haptic()
                                        }
                                    },
                                )
                            },
                    ) {
                        // Do chieu cao tu nhien cua NOI DUNG (khong do o
                        // ngoai da ep cao hang). Chi ghi o frame hang
                        // CHUA ep cao (do lai sau khi rows doi/xoa map):
                        // khi da ep, the thap gian theo hang se do ra
                        // dung cao hang, ghi vao la hong ban ghi tu
                        // nhien va hang khong bao gio co lai. Noi dung
                        // gian trong cung cau truc hang (expand tron
                        // dong) di qua doi rows nen duoc do lai o frame
                        // chua ep.
                        Box(
                            Modifier.onGloballyPositioned { coords ->
                                val h = coords.size.height
                                if (h > 0 && rowHeightPx == null &&
                                    naturalHeights[key] != h
                                ) {
                                    naturalHeights =
                                        naturalHeights + (key to h)
                                }
                            },
                        ) {
                            cellContent(item)
                        }
                        // Tap-lock 400ms sau keo that: lop chan tren the
                        // vua tha, nuot moi pointer change (click/toggle
                        // trong the khong kich). Chi the vua tha, cac the
                        // khac bam thuong.
                        if (tapLockKey == key && dragKey == null) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .pointerInput(key) {
                                        awaitPointerEventScope {
                                            while (true) {
                                                awaitPointerEvent()
                                                    .changes.forEach {
                                                        it.consume()
                                                    }
                                            }
                                        }
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}
