package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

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
 * [onCardEditMenu] (v115): sau khi nhac the, giu yen lech <=10dp
 * them 0,7s thi huy drag (the ve cho cu, khong persist doi vi tri)
 * va goi callback voi key the de mo menu chinh sua. Keo qua 10dp
 * thi huy hen, drag binh thuong. Null = khong co menu, giu yen chi
 * nhac the nhu cu. Dat truoc [cellContent] de call site giu trailing
 * lambda.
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
    onCardEditMenu: ((String) -> Unit)? = null,
    /** Ban neo the: key + khung the toa do cua so (px) cho menu v119. */
    onCardEditMenuAnchored: ((String, Rect) -> Unit)? = null,
    /**
     * Chieu cao the uoc luong cho frame dau (0 = khong uoc luong,
     * hanh vi cu). Luoi trong sheet moi mo: frame dau chua do duoc
     * be rong/chieu cao tu nhien nen luoi cao 0, sheet do thieu
     * chieu cao roi no ra giua animation mo -> khut/delay cam nhan
     * (user 23:00 + 23:27). Uoc luong dung de giu cho chieu cao
     * luoi + o dich ngay frame dau; do that xong tu sua lai.
     */
    estimatedCardHeight: Dp = 0.dp,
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
    // Nha tay: the dang keo animate spring ve o dich tu do lech hien
    // tai (iOS settleDrag withAnimation smooth), khong dap ngay.
    var settleKey by remember { mutableStateOf<String?>(null) }
    var settleFrom by remember { mutableStateOf(Offset.Zero) }
    var settleSeq by remember { mutableStateOf(0) }
    // Animatable frame tung the theo key (identity on dinh qua doi
    // hang/mat do): moi the tu spring vi tri + kich thuoc ve o dich
    // nhu SwiftUI Layout + withAnimation cua iOS, thay vi Column/Row
    // weight nhay ngay vao hang (user 22:21: the chui vao hang ngay,
    // khong co chuyen dong bien doi tung the).
    val rectAnims = remember {
        mutableMapOf<String, Animatable<Rect, AnimationVector4D>>()
    }
    LaunchedEffect(tapLockKey) {
        if (tapLockKey != null) {
            delay(400)
            tapLockKey = null
        }
    }
    // v115 menu chinh sua: snapshot rows luc nhac the de huy drag
    // tra the ve cho cu; menuHoldKey = menu da mo, ngon tay van dang
    // giu (Initial consume o Column chan click luc nha tay, nha xong
    // chuyen tap-lock 400ms).
    var rowsSnapshot by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var menuHoldKey by remember { mutableStateOf<String?>(null) }
    // Hen 0,7s sau lift: drag ket thuc truoc thi dragKey doi ->
    // effect huy delay; keo qua 10dp thi dragMovedFar=true (khong
    // bao gio tat lai trong luot keo, ke ca keo ve cho cu) -> het
    // hen khong mo menu. Lech <=10dp thi chua qua nguong sap xep
    // lai 14dp nen rows chua doi; van khoi phuc snapshot cho chac
    // va khong persist.
    var gridOrigin by remember { mutableStateOf(Offset.Zero) }
    val currentOnCardEditMenu by rememberUpdatedState(onCardEditMenu)
    val currentOnCardEditMenuAnchored by
        rememberUpdatedState(onCardEditMenuAnchored)
    LaunchedEffect(dragKey) {
        val key = dragKey ?: return@LaunchedEffect
        if (currentOnCardEditMenu == null &&
            currentOnCardEditMenuAnchored == null
        ) {
            return@LaunchedEffect
        }
        delay(700)
        if (dragKey == key && !dragMovedFar) {
            rows = rowsSnapshot
            menuHoldKey = key
            dragKey = null
            dragOffset = Offset.Zero
            if (DragGridCoordinator.activeSurface == surfaceKey) {
                DragGridCoordinator.activeSurface = null
            }
            val anchored = currentOnCardEditMenuAnchored
            if (anchored != null) {
                val frame = frames[key]
                val rect = if (frame != null) {
                    Rect(
                        frame.left + gridOrigin.x,
                        frame.top + gridOrigin.y,
                        frame.right + gridOrigin.x,
                        frame.bottom + gridOrigin.y,
                    )
                } else {
                    Rect(gridOrigin.x, gridOrigin.y, gridOrigin.x, gridOrigin.y)
                }
                anchored(key, rect)
            } else {
                currentOnCardEditMenu?.invoke(key)
            }
        }
    }
    // Phong khi su kien nha tay khong ve luoi (menu mo dialog/sheet
    // cua so khac giua cu chi): menuHoldKey ket se nuot moi cham
    // sau do. Qua 2s tu mo, chuyen tap-lock 400ms nhu nha tay that.
    LaunchedEffect(menuHoldKey) {
        val hold = menuHoldKey ?: return@LaunchedEffect
        delay(2000)
        if (menuHoldKey == hold) {
            menuHoldKey = null
            tapLockKey = hold
        }
    }
    var gridWidthPx by remember { mutableStateOf(0f) }
    val haptic = rememberHaptic()
    val spacingPx = with(density) { spacing.toPx() }
    val estimatedPx = with(density) { estimatedCardHeight.toPx() }
    val minCardPx = with(density) { 76.dp.toPx() }
    val handlePx = handleHeight?.let { with(density) { it.toPx() } }
    val maxDensity = (if (gridWidthPx > 0f) {
        ((gridWidthPx + spacingPx) / (minCardPx + spacingPx)).toInt().coerceAtLeast(1)
    } else 4).coerceAtMost(maxDensityCap)

    // Tu cuon trang khi keo cham mep tren/duoi man hinh: dispatch
    // nested scroll len scrollable cha (LazyColumn/verticalScroll).
    // Tam dich bu troi goc luoi san co nen the dap dung hang sau cuon.
    val nestedDispatcher = remember { NestedScrollDispatcher() }
    val nestedConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset = Offset.Zero
        }
    }
    val screenHeightPx = with(density) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }
    LaunchedEffect(dragKey) {
        if (dragKey == null) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            if (!dragMovedFar) continue
            val centerRootY = gridOrigin.y + dragStartCenter.y +
                dragOffset.y + (dragGridOriginStart.y - gridOrigin.y)
            val edgePx = with(density) { 80.dp.toPx() }
            val maxSpeedPx = with(density) { 640.dp.toPx() }
            val speed = when {
                centerRootY > screenHeightPx - edgePx ->
                    maxSpeedPx * ((centerRootY - (screenHeightPx - edgePx)) / edgePx)
                        .coerceIn(0f, 1f)
                centerRootY < edgePx ->
                    -maxSpeedPx * ((edgePx - centerRootY) / edgePx)
                        .coerceIn(0f, 1f)
                else -> 0f
            }
            if (speed != 0f) {
                // Duong = cuon xuong lo noi dung duoi (delta am).
                nestedDispatcher.dispatchPreScroll(
                    Offset(0f, -speed * dt),
                    NestedScrollSource.UserInput,
                )
            }
        }
    }

    // O dich tung the tu cau truc hang + chieu cao tu nhien da do:
    // rong chia deu theo mat do hang, cao = the cao nhat hang.
    // frames cho cu chi = o dich (iOS slotFrames dung lai sau moi
    // lan sap xep), khong lay frame dang animate de tranh phan hoi.
    val targetRects = remember(rows, naturalHeights, gridWidthPx, spacingPx, estimatedPx) {
        if (gridWidthPx <= 0f) {
            emptyMap()
        } else {
            val out = mutableMapOf<String, Rect>()
            var y = 0f
            rows.forEach { row ->
                val cardW = (gridWidthPx - spacingPx * (row.size - 1)) /
                    row.size.coerceAtLeast(1)
                val rowH = row.maxOfOrNull {
                    (naturalHeights[it]?.toFloat() ?: estimatedPx)
                } ?: 0f
                row.forEachIndexed { i, k ->
                    val x = i * (cardW + spacingPx)
                    out[k] = Rect(x, y, x + cardW, y + rowH)
                }
                y += rowH + spacingPx
            }
            out
        }
    }
    val targetHeightPx = targetRects.values.maxOfOrNull { it.bottom } ?: 0f
    LaunchedEffect(targetRects) { frames = targetRects }
    // Chieu cao luoi spring theo dich (hang them/bot, co/gian).
    // Khoi tao theo uoc luong (neu co) de sheet do dung chieu cao
    // ngay frame dau, khong do thieu roi no giua animation mo.
    val heightAnim = remember {
        Animatable(
            if (estimatedPx > 0f && rows.isNotEmpty()) {
                rows.size * estimatedPx +
                    (rows.size - 1).coerceAtLeast(0) * spacingPx
            } else {
                0f
            },
        )
    }
    var heightSnapped by remember { mutableStateOf(false) }
    LaunchedEffect(targetHeightPx) {
        if (!heightSnapped) {
            if (targetHeightPx > 0f) {
                heightAnim.snapTo(targetHeightPx)
                heightSnapped = true
            }
        } else {
            heightAnim.animateTo(targetHeightPx, M3EMotion.smooth())
        }
    }

    fun persist() {
        prefs.edit().putString(
            "rows", rows.joinToString(";") { it.joinToString(",") },
        ).apply()
    }

    Box(
        modifier
            .nestedScroll(nestedConnection, nestedDispatcher)
            .onGloballyPositioned {
                gridOrigin = it.positionInWindow()
                gridWidthPx = it.size.width.toFloat()
            }
            // Menu v115 dang mo, ngon tay van dang giu: tieu thu o
            // Initial de nha tay khong ban click trong the de len
            // menu (iOS tapLocked toi khi nha han). Chi trong trang
            // thai menuHoldKey (drag da huy), khong bao gio khi dang
            // keo. Nha tay xong chuyen sang tap-lock 400ms nhu sau
            // keo that.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val hold = menuHoldKey
                        if (hold != null) {
                            event.changes.forEach { it.consume() }
                            if (event.changes.any { !it.pressed }) {
                                menuHoldKey = null
                                tapLockKey = hold
                            }
                        }
                    }
                }
            }
            // Scroll-lock chi khi keo that (lech >10dp): tieu thu o
            // Final pass, SAU Main pass cua detector keo. Ban dot 1
            // tieu thu o Initial ngay tu luc nhac the: change toi
            // detector (Main) da consumed -> awaitDragOrCancellation
            // thay positionChangeConsumed va huy drag o su kien di
            // chuyen dau tien (onDragCancel, the khong di duoc).
            // Gate >10dp o Initial cung chet y het o su kien ke tiep.
            // Khoa cuon that su do chinh detector lam: no consume
            // position change o Main (con truoc to tien) nen
            // scrollable cha huy awaitTouchSlop; Final consume o day
            // chi chan them cac detector con lai sau khi keo that.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        if (dragKey != null && dragMovedFar) {
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
            }
            .pointerInput(surfaceKey, handlePx) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        // Hit-test the theo frame luoi (offset + frames
                        // cung goc Column): detector o cap luoi nen sap
                        // xep lai doi hang/identity o khong huy detector
                        // giua chung (detector gan tung o bi cancel khi
                        // the doi hang -> drag chet sau lan doi cho dau).
                        // Chi the con trong rows: frames khong don the
                        // da xoa, frame cu de len the moi se thang
                        // hit-test va nhac key khong ton tai.
                        val placed = rows.flatten().toSet()
                        val key = frames.entries
                            .firstOrNull {
                                it.key in placed && it.value.contains(offset)
                            }?.key
                        val frame = key?.let { frames[it] }
                        val locked = DragGridCoordinator.activeSurface
                        if (key == null || frame == null ||
                            (locked != null && locked != surfaceKey) ||
                            (handlePx != null && offset.y - frame.top > handlePx)
                        ) {
                            // Khong nhac: ngoai the, be mat khac dang keo,
                            // hoac ngoai dai handle.
                        } else {
                            DragGridCoordinator.activeSurface = surfaceKey
                            rowsSnapshot = rows
                            dragKey = key
                            dragMovedFar = false
                            tapLockKey = null
                            dragOffset = Offset.Zero
                            dragStartCenter = frame.center
                            lastReorderCenter = null
                            dragGridOriginStart = gridOrigin
                            haptic()
                        }
                    },
                    onDragEnd = {
                        val key = dragKey
                        if (key != null) {
                            persist()
                            // Animate ve o dich tu do lech hien tai.
                            settleFrom = dragStartCenter + dragOffset +
                                (dragGridOriginStart - gridOrigin) -
                                (rectAnims[key]?.value?.center
                                    ?: frames[key]?.center ?: Offset.Zero)
                            settleKey = key
                            settleSeq += 1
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
                        val key = dragKey
                        if (key != null) {
                            if (dragMovedFar) tapLockKey = key
                            // Animate ve o dich tu do lech hien tai.
                            settleFrom = dragStartCenter + dragOffset +
                                (dragGridOriginStart - gridOrigin) -
                                (rectAnims[key]?.value?.center
                                    ?: frames[key]?.center ?: Offset.Zero)
                            settleKey = key
                            settleSeq += 1
                            dragKey = null
                            dragOffset = Offset.Zero
                            if (DragGridCoordinator.activeSurface == surfaceKey) {
                                DragGridCoordinator.activeSurface = null
                            }
                        }
                    },
                    onDrag = { change, amount ->
                        val key = dragKey
                            ?: return@detectDragGesturesAfterLongPress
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
                        // Keo qua day/dau luoi: tao hang moi thay vi
                        // ep the vao hang cuoi/dau (user: keo xuong
                        // duoi cung ket, khong them hang duoc).
                        var newRowAtEnd = false
                        var newRowAtStart = false
                        if (targetRow < 0) {
                            val lastBand = rowBands.lastOrNull { it != null }
                            val firstBand = rowBands.firstOrNull { it != null }
                            when {
                                lastBand != null &&
                                    center.y > lastBand.second + spacingPx / 2f -> {
                                    targetRow = rows.lastIndex
                                    newRowAtEnd = true
                                }
                                firstBand != null &&
                                    center.y < firstBand.first - spacingPx / 2f -> {
                                    targetRow = 0
                                    newRowAtStart = true
                                }
                                else -> targetRow = if (lastBand != null &&
                                    center.y > lastBand.second
                                ) rows.lastIndex else 0
                            }
                        }
                        val fromRow = rows.indexOfFirst { key in it }
                        if (fromRow < 0) return@detectDragGesturesAfterLongPress
                        if (targetRow == fromRow && rows[fromRow].size == 1) {
                            return@detectDragGesturesAfterLongPress
                        }
                        val rowFull = newRowAtEnd || newRowAtStart ||
                            (targetRow != fromRow &&
                                rows[targetRow].size >= maxDensity)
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
                            val below = newRowAtEnd || (!newRowAtStart &&
                                band != null &&
                                center.y > (band.first + band.second) / 2f)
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
                            // naturalHeights giu lam dich uoc
                            // luong; the do lai o be rong moi
                            // (naturalWidths lech) roi spring
                            // retarget, hang co/gian muot.
                            lastReorderCenter = center
                            persist()
                            haptic()
                        }
                    },
                )
            }
            // Cao luoi = gia tri dang spring; doc trong layout phase
            // nen khong recompose moi frame. Con do khong gioi han
            // cao de the dat dung o dich cua no.
            .layout { measurable, constraints ->
                val placeable = measurable.measure(
                    constraints.copy(
                        minHeight = 0,
                        maxHeight = Constraints.Infinity,
                    ),
                )
                layout(
                    if (constraints.hasBoundedWidth) {
                        constraints.maxWidth
                    } else {
                        placeable.width
                    },
                    heightAnim.value.roundToInt().coerceAtLeast(0),
                ) { placeable.place(0, 0) }
            }
    ) {
        // ForEach phang, key on dinh theo the: doi hang/mat do
        // khong huy/tao lai the (identity + state noi bo giu nguyen),
        // tung the spring frame ve o dich nhu iOS.
        rows.flatten().forEach { cardKey ->
            val item = byKey[cardKey] ?: return@forEach
            val target = targetRects[cardKey] ?: return@forEach
            key(cardKey) {
                DragCardSlot(
                    target = target,
                    rectAnim = rectAnims.getOrPut(cardKey) {
                        Animatable(target, RectVectorConverter)
                    },
                    isDrag = dragKey == cardKey,
                    fingerCenter = {
                        dragStartCenter + dragOffset +
                            (dragGridOriginStart - gridOrigin)
                    },
                    settleFrom = if (settleKey == cardKey) settleFrom else null,
                    settleSeq = settleSeq,
                    onSettleDone = { if (settleKey == cardKey) settleKey = null },
                    isRowTallest = target.height.roundToInt() ==
                        (naturalHeights[cardKey]
                            ?: estimatedPx.roundToInt()),
                    onNaturalHeight = { h ->
                        if (naturalHeights[cardKey] != h) {
                            naturalHeights = naturalHeights + (cardKey to h)
                        }
                    },
                ) {
                    cellContent(item)
                    // Tap-lock 400ms sau keo that: lop chan tren the
                    // vua tha, nuot moi pointer change (click/toggle
                    // trong the khong kich).
                    if (tapLockKey == cardKey && dragKey == null) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .pointerInput(cardKey) {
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

private val RectVectorConverter = TwoWayConverter<Rect, AnimationVector4D>(
    convertToVector = {
        AnimationVector4D(it.left, it.top, it.right, it.bottom)
    },
    convertFromVector = { Rect(it.v1, it.v2, it.v3, it.v4) },
)

/**
 * Mot o the: frame (vi tri + kich thuoc) spring smooth k180/zeta
 * 0,97 ve o dich moi khi cau truc hang doi — the con lai truot/co/
 * gian lien tuc nhu iOS withAnimation(M3EMotion.smooth) tren
 * VariableDensityLayout. Gia tri animate doc trong layout/draw
 * phase (offset/layout/graphicsLayer lambda) nen frame animation
 * khong recompose ca luoi; chi the dang bien doi remeasure theo
 * be rong dang chay (noi dung tu scale theo be rong nhu iOS).
 * The dang keo: o dich van spring (kich thuoc bien doi) nhung
 * translation bu de tam the bam ngon tay; nha tay thi translation
 * spring ve 0 (settle) thay vi dap ngay vao o.
 */
@Composable
private fun DragCardSlot(
    target: Rect,
    rectAnim: Animatable<Rect, AnimationVector4D>,
    isDrag: Boolean,
    fingerCenter: () -> Offset,
    settleFrom: Offset?,
    settleSeq: Int,
    onSettleDone: () -> Unit,
    isRowTallest: Boolean,
    onNaturalHeight: (Int) -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    var snapped by remember { mutableStateOf(false) }
    LaunchedEffect(target) {
        if (!snapped) {
            // Frame dau chua do xong (rong/cao 0): cho dich that
            // roi snap, khong animate tu 0 luc mo trang.
            if (target.width > 0f && target.height > 0f) {
                rectAnim.snapTo(target)
                snapped = true
            }
        } else {
            rectAnim.animateTo(target, M3EMotion.smooth())
        }
    }
    val settleAnim = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    LaunchedEffect(settleSeq, settleFrom) {
        val from = settleFrom ?: return@LaunchedEffect
        settleAnim.snapTo(from)
        settleAnim.animateTo(Offset.Zero, M3EMotion.smooth())
        onSettleDone()
    }
    val scale by animateFloatAsState(
        targetValue = if (isDrag) 1.03f else 1f,
        animationSpec = M3EMotion.smooth(),
        label = "dragScale",
    )
    val shadow by animateFloatAsState(
        targetValue = if (isDrag) 24f else 0f,
        animationSpec = M3EMotion.smooth(),
        label = "dragShadow",
    )
    Box(
        Modifier
            .zIndex(if (isDrag || settleFrom != null) 1f else 0f)
            .offset {
                val r = rectAnim.value
                IntOffset(r.left.roundToInt(), r.top.roundToInt())
            }
            .layout { measurable, _ ->
                val r = rectAnim.value
                val animW = r.width.roundToInt().coerceAtLeast(0)
                val animH = r.height.roundToInt().coerceAtLeast(0)
                val settled = !rectAnim.isRunning &&
                    kotlin.math.abs(r.height - target.height) < 1f &&
                    kotlin.math.abs(r.width - target.width) < 1f
                val measureNatural = settled && isRowTallest
                val placeable = measurable.measure(
                    Constraints(
                        minWidth = animW,
                        maxWidth = animW,
                        minHeight = if (measureNatural) 0 else animH,
                        maxHeight = Constraints.Infinity,
                    ),
                )
                if (placeable.height > 0 &&
                    (measureNatural || placeable.height > animH)
                ) {
                    onNaturalHeight(placeable.height)
                }
                layout(animW, animH) { placeable.place(0, 0) }
            }
            .graphicsLayer {
                val translation = if (isDrag) {
                    fingerCenter() - rectAnim.value.center
                } else {
                    settleAnim.value
                }
                translationX = translation.x
                translationY = translation.y
                scaleX = scale
                scaleY = scale
                shadowElevation = shadow
            },
    ) {
        content()
    }
}
