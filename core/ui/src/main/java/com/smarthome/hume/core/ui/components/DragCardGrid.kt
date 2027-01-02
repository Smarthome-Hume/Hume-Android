package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import kotlinx.coroutines.launch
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
 * [onCardEditMenu]: cu chi v121 iOS — long-press ngan + di chuyen
 * >10dp = drag-drop ngay (detectDragGesturesAfterLongPress: giu
 * ~0,4-0,5s he thong roi keo la di ngay, di truoc nguong = cuon
 * trang); giu YEN tong 2s (lech <=10dp) thi huy drag (the ve cho
 * cu, khong persist doi vi tri) va goi callback mo menu chinh sua.
 * Keo qua 10dp thi huy hen menu. Null = khong co menu.
 * Drag vao khe giua hai hang (vung +-22dp quanh ranh gioi, v120
 * muc 5) = tao hang moi o giua; tha sau trong than hang moi nhap
 * hang/tang mat do.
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
    /**
     * The dang mo rong tai cho (vd may rua bat trong sheet phong):
     * hang chua the tach thanh [truoc] + [the tron dong] + [sau]
     * ngay tai vi tri hang cu, KHONG rut the ra khoi luoi ve tren
     * dau (user 03:33: mo rong la the nhay len dau + khung). Cau
     * truc hang persist khong doi; dong lai tra nguyen hang cu.
     * Chieu cao o the nay bam noi dung tung frame (khong spring
     * retarget) de animation mo/dong trong the chay muot.
     */
    expandedKey: String? = null,
    /**
     * Chung loai mau theo key the (v121): "section" = luoi tu boc vo
     * SectionTemplateShell ca the da ap lan preview + tu mo menu/
     * thu vien mau khi giu yen 2s (the muc Energy/Brief truoc day
     * khong co menu/mau nao). Null theo key = be mat tu xu menu
     * (vd the bieu do tuan chart.* qua onCardEditMenuAnchored).
     */
    templateKindOf: ((String) -> String?)? = null,
    /**
     * Thong tin sua tung the (iOS customizeInfo): cap thi luoi tu gan
     * menu an giu yen 2s DU 5 muc nhu iOS DragReorderGrid (Sua the/
     * Doi mau/Them the moi/Sua trang/Xoa the), form sua ten/icon/
     * entity, thu vien mau theo kind cua the, the them render duoi
     * luoi kem menu rieng, xoa = hidden (luoi tu loc, khoi phuc o
     * che do sua trang/form sua). Null = be mat tu xu menu qua
     * [onCardEditMenuAnchored]/[templateKindOf] nhu cu.
     */
    customizeInfo: ((T) -> CardCustomizeInfo)? = null,
    /** Chung loai the them khi "Them the moi" (iOS cardKind). */
    cardKind: String = "section",
    /** Preview thu vien mau: ve the that theo templateId dang xem. */
    customizePreview: (@Composable (T, String) -> Unit)? = null,
    /** Khoa the khong cho xoa tu menu/badge (vd cum Phong o Home:
     * xoa la mat ca luoi phong + duong khoi phuc). */
    canDeleteCard: ((String) -> Boolean)? = null,
    /** Khoa the khong phu lop cham-mo-menu o che do sua trang (vd
     * cum Phong long luoi con ben trong). */
    pageEditOverlay: ((String) -> Boolean)? = null,
    /** Dong trang thai the them duoi luoi (entity/gia tri that). */
    addedCardStateText: ((AddedCard) -> String)? = null,
    cellContent: @Composable (T) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val viewConfiguration = androidx.compose.ui.platform
        .LocalViewConfiguration.current
    val prefs = remember(surfaceKey) {
        context.getSharedPreferences("hume_drag_$surfaceKey", 0)
    }
    // Menu/form/thu vien/the them noi bo luoi (customizeInfo).
    var customVersion by remember { mutableIntStateOf(0) }
    var editKey by remember { mutableStateOf<String?>(null) }
    var deleteKey by remember { mutableStateOf<String?>(null) }
    var showAddLibrary by remember { mutableStateOf(false) }
    var menuAddedId by remember { mutableStateOf<String?>(null) }
    var menuAddedAnchor by remember { mutableStateOf(Rect.Zero) }
    var editAddedId by remember { mutableStateOf<String?>(null) }
    var deleteAddedId by remember { mutableStateOf<String?>(null) }
    val addedVersion = PageEditState.addedVersion
    val addedCards = remember(customVersion, addedVersion, surfaceKey) {
        if (customizeInfo == null) {
            emptyList()
        } else {
            addedCardsOf(context, surfaceKey)
        }
    }
    // Xoa the = hidden: luoi tu loc nhu iOS visibleItems (be mat
    // khong phai tu loc khi da cap customizeInfo).
    val visibleItems = remember(
        items, customVersion, addedVersion, surfaceKey,
    ) {
        if (customizeInfo == null) {
            items
        } else {
            items.filter {
                cardOverrideOf(context, surfaceKey, keyOf(it))?.hidden != true
            }
        }
    }
    val byKey = remember(visibleItems) { visibleItems.associateBy(keyOf) }
    // map(keyOf) trong khoa remember = cap phat list + so sanh tung
    // phan tu moi recompose (tick entity); nho theo visibleItems.
    val visibleKeys = remember(visibleItems) { visibleItems.map(keyOf) }
    var rows by remember(surfaceKey, visibleKeys) {
        val saved = prefs.getString("rows", null)
            ?.split(";")?.map { row -> row.split(",").filter { it.isNotEmpty() } }
            ?.filter { it.isNotEmpty() }
        val valid = saved?.map { row -> row.filter { it in byKey } }
            ?.filter { it.isNotEmpty() }
        val placed = valid?.flatten()?.toSet() ?: emptySet()
        val missing = visibleKeys.filter { it !in placed }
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
    // frames chi doc trong cu chi/menu/click: ref thuong, ghi state o day
    // lam ca luoi recompose them 1 lan moi lan o dich doi (keo/sap xep).
    val framesRef = remember { object { var v: Map<String, Rect> = emptyMap() } }
    // Chieu cao tu nhien tung the theo key (do that, khong dung
    // IntrinsicSize - crash voi BoxWithConstraints/marquee). Cao hang
    // = the cao nhat hang suy ra tu map nay. Truoc day rowHeights theo
    // chi so hang va CHI TANG: hang mat the cao / mat do tang thi hang
    // giu chieu cao cu. Nay rows doi (sap xep lai/mat do) thi xoa map
    // do lai tu dau -> hang co lai duoc; chi ghi o frame hang chua bi
    // ep cao, tranh the da gian theo hang ghi de chieu cao gian thanh
    // "tu nhien".
    var naturalHeights by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    // Gop ghi chieu cao tu nhien theo frame: moi the do xong trong
    // layout ma ghi thang state thi N the = N lan recompose + relayout
    // ca luoi ngay giua animation mo sheet (khung user 03:11 02/01).
    // Gom vao pending, flush MOT lan o frame sau -> 1 recompose.
    val gridScope = rememberCoroutineScope()
    val pendingNatural = remember { mutableMapOf<String, Int>() }
    val naturalFlush = remember { object { var scheduled = false } }
    fun recordNaturalHeight(key: String, h: Int) {
        if (naturalHeights[key] == h && pendingNatural[key] == null) return
        pendingNatural[key] = h
        if (naturalFlush.scheduled) return
        naturalFlush.scheduled = true
        gridScope.launch {
            withFrameNanos { }
            naturalFlush.scheduled = false
            if (pendingNatural.isNotEmpty()) {
                val merged = naturalHeights + pendingNatural
                pendingNatural.clear()
                if (merged != naturalHeights) naturalHeights = merged
            }
        }
    }
    // Lan do that dau tien (chi khi co estimatedCardHeight, tuc luoi
    // trong sheet moi mo): snap thang ve kich thuoc that thay vi
    // spring tu uoc luong — uoc luong lech vai dp/hang thi ca luoi +
    // chieu cao sheet spring co/no giua animation mo, cam giac khung.
    // Tat co sau frame dau tien co so do that; keo-tha/sap xep lai
    // sau do spring nhu cu. Be mat khong uoc luong giu hanh vi cu.
    var initialSnap by remember { mutableStateOf(estimatedCardHeight > 0.dp) }
    LaunchedEffect(naturalHeights) {
        if (initialSnap && naturalHeights.isNotEmpty()) {
            withFrameNanos { }
            initialSnap = false
        }
    }
    // The mo rong tai cho: chieu cao that tung frame KHONG ghi vao
    // naturalHeights (state composition) — ghi o do thi moi frame
    // noi dung no/thu (450/700ms) recompose ca luoi, targetRects doi
    // va MOI the retarget spring theo dich dang chay (khung mo/dong
    // the, the duoi lag sau day the mo rong). Thay bang delta = cao
    // that - cao o dich, chi doc trong layout/layer phase: the duoi
    // dich translationY theo delta, cao luoi cong delta; o dich va
    // spring cua cac the giu nguyen suot qua trinh mo/dong.
    val expandedDeltaPx = remember { mutableFloatStateOf(0f) }
    val belowExpandedKeysRef = remember {
        object { var v: List<String> = emptyList() }
    }
    val prevExpandedKeyRef = remember {
        object { var v: String? = null }
    }
    // Cache dai hang cho onDrag: rows/frames chi doi khi sap xep lai,
    // con su kien keo den 60-120Hz — tinh lai bands (map/filter/
    // min/max tung hang) moi su kien la cap phat thua tren duong keo.
    val rowBandsCache = remember {
        object {
            var rows: List<List<String>>? = null
            var frames: Map<String, Rect>? = null
            var dragKey: String? = null
            var bands: List<Pair<Float, Float>?> = emptyList()
        }
    }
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
    // Menu/thu vien mau section noi bo luoi (templateKindOf).
    var templateMenuKey by remember { mutableStateOf<String?>(null) }
    var templateMenuAnchor by remember { mutableStateOf<Rect?>(null) }
    var templateLibraryKey by remember { mutableStateOf<String?>(null) }
    var templateVersion by remember { mutableIntStateOf(0) }
    val currentTemplateKindOf by rememberUpdatedState(templateKindOf)
    val currentCustomizeInfo by rememberUpdatedState(customizeInfo)
    var menuHoldKey by remember { mutableStateOf<String?>(null) }
    val longPressHaptic = rememberLongPressHaptic()
    // Hen toi tong 2s giu yen (v121: long-press ~0,35-0,5s da lift,
    // hen phan con lai; truoc day 0,7s sau lift = tong ~1,2s, menu
    // mo som hon iOS). Drag ket thuc truoc thi dragKey doi ->
    // effect huy delay; keo qua 10dp thi dragMovedFar=true (khong
    // bao gio tat lai trong luot keo, ke ca keo ve cho cu) -> het
    // hen khong mo menu. Lech <=10dp thi chua qua nguong sap xep
    // lai 14dp nen rows chua doi; van khoi phuc snapshot cho chac
    // va khong persist.
    // Goc luoi: ref thuong cap nhat moi layout (cuon trang doi positionInWindow
    // tung frame — ghi state o day recompose ca luoi tung frame cuon, goc khựng
    // cuon qua vung the). State mirror chi ghi khi dang keo (fingerCenter/
    // autoscroll can invalidate layer theo do troi goc); neo menu/click doc ref.
    val gridOriginRef = remember { object { var v: Offset = Offset.Zero } }
    var gridOrigin by remember { mutableStateOf(Offset.Zero) }
    val currentOnCardEditMenu by rememberUpdatedState(onCardEditMenu)
    val currentOnCardEditMenuAnchored by
        rememberUpdatedState(onCardEditMenuAnchored)
    LaunchedEffect(dragKey) {
        val key = dragKey ?: return@LaunchedEffect
        if (currentOnCardEditMenu == null &&
            currentOnCardEditMenuAnchored == null &&
            currentTemplateKindOf == null &&
            currentCustomizeInfo == null
        ) {
            return@LaunchedEffect
        }
        delay((2000L - viewConfiguration.longPressTimeoutMillis)
            .coerceAtLeast(0L))
        if (dragKey == key && !dragMovedFar) {
            longPressHaptic()
            rows = rowsSnapshot
            menuHoldKey = key
            dragKey = null
            dragOffset = Offset.Zero
            if (DragGridCoordinator.activeSurface == surfaceKey) {
                DragGridCoordinator.activeSurface = null
            }
            val anchored = currentOnCardEditMenuAnchored
            if (currentCustomizeInfo != null ||
                currentTemplateKindOf?.invoke(key) != null
            ) {
                // The muc: luoi tu mo menu doi mau neo dung the.
                val frame = framesRef.v[key]
                templateMenuAnchor = if (frame != null) {
                    Rect(
                        frame.left + gridOriginRef.v.x,
                        frame.top + gridOriginRef.v.y,
                        frame.right + gridOriginRef.v.x,
                        frame.bottom + gridOriginRef.v.y,
                    )
                } else {
                    Rect(gridOriginRef.v.x, gridOriginRef.v.y, gridOriginRef.v.x, gridOriginRef.v.y)
                }
                templateMenuKey = key
            } else if (anchored != null) {
                val frame = framesRef.v[key]
                val rect = if (frame != null) {
                    Rect(
                        frame.left + gridOriginRef.v.x,
                        frame.top + gridOriginRef.v.y,
                        frame.right + gridOriginRef.v.x,
                        frame.bottom + gridOriginRef.v.y,
                    )
                } else {
                    Rect(gridOriginRef.v.x, gridOriginRef.v.y, gridOriginRef.v.x, gridOriginRef.v.y)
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
    // Nguong keo tinh san px: onDrag den 60-120Hz, khong doi dp->px
    // lai moi su kien.
    val dragFarPx = with(density) { 10.dp.toPx() }
    val dragStartPx = with(density) { 14.dp.toPx() }
    val reorderGatePx = with(density) { 28.dp.toPx() }
    val newRowBoundaryPx = with(density) { 22.dp.toPx() }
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
        val edgePx = with(density) { 80.dp.toPx() }
        val maxSpeedPx = with(density) { 640.dp.toPx() }
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last) / 1_000_000_000f
            last = now
            if (!dragMovedFar) continue
            val centerRootY = gridOrigin.y + dragStartCenter.y +
                dragOffset.y + (dragGridOriginStart.y - gridOrigin.y)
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
    val displayRows = remember(rows, expandedKey) {
        if (expandedKey == null || rows.none { expandedKey in it }) {
            rows
        } else {
            rows.flatMap { row ->
                if (expandedKey !in row) {
                    listOf(row)
                } else {
                    val i = row.indexOf(expandedKey)
                    listOf(
                        row.subList(0, i),
                        listOf(expandedKey),
                        row.subList(i + 1, row.size),
                    ).filter { it.isNotEmpty() }
                }
            }
        }
    }
    val targetRects = remember(displayRows, naturalHeights, gridWidthPx, spacingPx, estimatedPx) {
        if (gridWidthPx <= 0f) {
            emptyMap()
        } else {
            val out = mutableMapOf<String, Rect>()
            var y = 0f
            displayRows.forEach { row ->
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
    framesRef.v = targetRects
    // The nam duoi hang mo rong: dich theo expandedDeltaPx o layer
    // phase (xem expandedDeltaPx). Danh sach nho lai de gap delta
    // vao rect khi dong xong (effect chieu cao ben duoi).
    val expandedTargetTop = expandedKey?.let { targetRects[it]?.top }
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
    LaunchedEffect(targetHeightPx, expandedKey) {
        // Dong xong (expandedKey ve null, the mo rong bi xoa, hoac
        // chuyen thang sang the khac): gap delta vao rect the duoi +
        // chieu cao luoi TRUOC khi spring ve hang gop, khong thi the
        // duoi nhay len dung delta mot frame roi moi spring. Effect
        // nay compose truoc cac slot nen snap xong slot moi animateTo
        // tu vi tri nhin thay that.
        val prevExpanded = prevExpandedKeyRef.v
        val expansionEnded = expandedKey == null ||
            expandedKey !in framesRef.v ||
            (prevExpanded != null && prevExpanded != expandedKey)
        if (expansionEnded && expandedDeltaPx.floatValue != 0f) {
            val delta = expandedDeltaPx.floatValue
            belowExpandedKeysRef.v.forEach { k ->
                rectAnims[k]?.let { anim ->
                    anim.snapTo(anim.value.translate(0f, delta))
                }
            }
            heightAnim.snapTo(heightAnim.value + delta)
            expandedDeltaPx.floatValue = 0f
        }
        prevExpandedKeyRef.v = expandedKey
        // initialSnap: lan do that dau snap thang (xem initialSnap o
        // tren), khong spring chieu cao luoi giua animation mo sheet.
        // expandedKey: phan chieu cao tang them theo noi dung nam o
        // expandedDeltaPx (layout phase), heightAnim chi snap ve
        // chieu cao o dich mot lan luc tach hang.
        if (!heightSnapped || initialSnap || expandedKey != null) {
            if (targetHeightPx > 0f) {
                heightAnim.snapTo(targetHeightPx)
                heightSnapped = true
            }
        } else {
            heightAnim.animateTo(targetHeightPx, M3EMotion.smooth())
        }
    }
    // Cap nhat danh sach the duoi SAU effect gap delta o tren (thu
    // tu compose = thu tu chay effect): chuyen thang A->B thi delta
    // cua A gap vao danh sach cua A truoc, roi danh sach moi sang B.
    LaunchedEffect(expandedKey, targetRects) {
        if (expandedKey != null && expandedTargetTop != null) {
            belowExpandedKeysRef.v = targetRects.entries
                .filter {
                    it.key != expandedKey &&
                        it.value.top > expandedTargetTop + 0.5f
                }
                .map { it.key }
        }
    }

    fun persist() {
        prefs.edit().putString(
            "rows", rows.joinToString(";") { it.joinToString(",") },
        ).apply()
    }

    Column(modifier) {
    Box(
        Modifier
            .fillMaxWidth()
            .nestedScroll(nestedConnection, nestedDispatcher)
            .onGloballyPositioned {
                gridOriginRef.v = it.positionInWindow()
                if (dragKey != null) gridOrigin = gridOriginRef.v
                val w = it.size.width.toFloat()
                if (w != gridWidthPx) gridWidthPx = w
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
            .pointerInput(surfaceKey, handlePx, dragFarPx) {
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
                        val key = framesRef.v.entries
                            .firstOrNull {
                                it.key in placed && it.value.contains(offset)
                            }?.key
                        val frame = key?.let { framesRef.v[it] }
                        val locked = DragGridCoordinator.activeSurface
                        if (key == null || frame == null || key == expandedKey ||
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
                            dragGridOriginStart = gridOriginRef.v
                            gridOrigin = gridOriginRef.v
                            longPressHaptic()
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
                                    ?: framesRef.v[key]?.center ?: Offset.Zero)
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
                            // Hang co the da doi giua keo: persist
                            // mot lan o day (khong persist tung lan
                            // sap xep lai giua keo — apply() xep hang
                            // ghi dia tren duong keo 60-120Hz).
                            persist()
                            if (dragMovedFar) tapLockKey = key
                            // Animate ve o dich tu do lech hien tai.
                            settleFrom = dragStartCenter + dragOffset +
                                (dragGridOriginStart - gridOrigin) -
                                (rectAnims[key]?.value?.center
                                    ?: framesRef.v[key]?.center ?: Offset.Zero)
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
                        val dragDistance = dragOffset.getDistance()
                        if (dragDistance > dragFarPx) {
                            dragMovedFar = true
                        }
                        // Chua keo du xa thi khong doi vi tri
                        // (an giu da nhay lung tung - 16:39).
                        if (dragDistance < dragStartPx) {
                            return@detectDragGesturesAfterLongPress
                        }
                        val center = dragStartCenter + dragOffset +
                            (dragGridOriginStart - gridOrigin)
                        val last = lastReorderCenter
                        if (last != null &&
                            (center - last).getDistance() < reorderGatePx
                        ) {
                            return@detectDragGesturesAfterLongPress
                        }
                        // Hang dich theo dai doc chua tam the keo.
                        // Loai the dang keo khoi dai hang:
                        // frame cua no mang translation
                        // bam ngon tay, keo dai hang chua
                        // no truot theo ngon -> dich sai.
                        // Cache theo rows/frames/key: chi tinh lai
                        // khi sap xep lai that, khong moi su kien keo.
                        val rowBands = if (
                            rowBandsCache.rows === rows &&
                            rowBandsCache.frames === framesRef.v &&
                            rowBandsCache.dragKey == key
                        ) {
                            rowBandsCache.bands
                        } else {
                            rows.map { r ->
                                val rects = r.filter { it != key }
                                    .mapNotNull { framesRef.v[it] }
                                if (rects.isEmpty()) null
                                else rects.minOf { it.top } to
                                    rects.maxOf { it.bottom }
                            }.also {
                                rowBandsCache.rows = rows
                                rowBandsCache.frames = framesRef.v
                                rowBandsCache.dragKey = key
                                rowBandsCache.bands = it
                            }
                        }
                        val fromRow = rows.indexOfFirst { key in it }
                        if (fromRow < 0) return@detectDragGesturesAfterLongPress
                        // Hysteresis (iOS v120): the dang la hang
                        // rieng va tam van trong khung hang do (mo
                        // rong nua khe) thi giu nguyen, tranh nhay
                        // qua lai khi layout dich sau khi hang moi
                        // vua hinh thanh.
                        val ownBand = framesRef.v[key]
                        if (rows[fromRow].size == 1 && ownBand != null &&
                            center.y >= ownBand.top - spacingPx / 2f &&
                            center.y <= ownBand.bottom + spacingPx / 2f &&
                            center.x >= ownBand.left - spacingPx &&
                            center.x <= ownBand.right + spacingPx
                        ) {
                            return@detectDragGesturesAfterLongPress
                        }
                        // v120 muc 5: vung +-22dp quanh ranh gioi hai
                        // hang la vung TAO HANG MOI o giua; tren hang
                        // dau/duoi hang cuoi (qua nua khe) cung hang
                        // moi. Truoc day khe giua bi roi vao nhanh
                        // else -> ep vao hang 0/hang cuoi, khong bao
                        // gio tao duoc hang moi o giua.
                        val boundaryPx = newRowBoundaryPx
                        var newRowIndex: Int? = null
                        val firstBand = rowBands.firstOrNull { it != null }
                        val lastBand = rowBands.lastOrNull { it != null }
                        var targetRow = rowBands.indexOfFirst { band ->
                            band != null && center.y in band.first..band.second
                        }
                        when {
                            firstBand != null &&
                                center.y < firstBand.first - spacingPx / 2f ->
                                newRowIndex = 0
                            lastBand != null &&
                                center.y > lastBand.second + spacingPx / 2f ->
                                newRowIndex = rows.size
                            else -> {
                                val boundary = (0 until rows.size - 1)
                                    .firstOrNull { r ->
                                        val a = rowBands[r]
                                        val b = rowBands[r + 1]
                                        a != null && b != null &&
                                            kotlin.math.abs(
                                                center.y -
                                                    (a.second + b.first) / 2f,
                                            ) <= boundaryPx
                                    }
                                if (boundary != null) {
                                    newRowIndex = boundary + 1
                                } else if (targetRow < 0) {
                                    // Khe con lai ngoai vung bien:
                                    // hang gan nhat theo tam hang.
                                    targetRow = rowBands.indices
                                        .filter { rowBands[it] != null }
                                        .minByOrNull { r ->
                                            val band = rowBands[r]!!
                                            kotlin.math.abs(
                                                (band.first + band.second) / 2f -
                                                    center.y,
                                            )
                                        } ?: 0
                                }
                            }
                        }
                        if (newRowIndex == null &&
                            targetRow == fromRow && rows[fromRow].size == 1
                        ) {
                            return@detectDragGesturesAfterLongPress
                        }
                        val rowFull = newRowIndex == null &&
                            targetRow != fromRow &&
                            rows[targetRow].size >= maxDensity
                        val newRows = rows.map { it.toMutableList() }
                            .toMutableList()
                        newRows[fromRow].remove(key)
                        var removedRow = false
                        if (newRows[fromRow].isEmpty()) {
                            newRows.removeAt(fromRow)
                            removedRow = true
                            if (targetRow > fromRow) targetRow -= 1
                            val idx = newRowIndex
                            if (idx != null && idx > fromRow) {
                                newRowIndex = idx - 1
                            }
                        }
                        val insertNewRow = newRowIndex
                        if (insertNewRow != null) {
                            val insertAt = insertNewRow
                                .coerceIn(0, newRows.size)
                            // Chen lai dung cho cu = khong doi.
                            if (removedRow && insertAt == fromRow) {
                                return@detectDragGesturesAfterLongPress
                            }
                            newRows.add(insertAt, mutableListOf(key))
                        } else if (rowFull) {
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
                                val r = framesRef.v[k]
                                r != null && center.x > r.center.x
                            }.coerceIn(0, targetKeys.size)
                            targetKeys.add(insertAt, key)
                        }
                        // So sanh khong cap phat ban sao list.
                        val rowsChanged = newRows.size != rows.size ||
                            newRows.indices.any { newRows[it] != rows[it] }
                        if (rowsChanged) {
                            rows = newRows.map { it.toList() }
                            // naturalHeights giu lam dich uoc
                            // luong; the do lai o be rong moi
                            // (naturalWidths lech) roi spring
                            // retarget, hang co/gian muot.
                            lastReorderCenter = center
                            // Persist mot lan khi nha/huy keo
                            // (onDragEnd/onDragCancel), khong ghi
                            // SharedPreferences tung lan sap xep.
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
                    // + delta the mo rong: doc trong layout phase
                    // nen noi dung no/thu chi relayout, khong recompose.
                    (heightAnim.value + expandedDeltaPx.floatValue)
                        .roundToInt().coerceAtLeast(0),
                ) { placeable.place(0, 0) }
            }
    ) {
        // ForEach phang, key on dinh theo the: doi hang/mat do
        // khong huy/tao lai the (identity + state noi bo giu nguyen),
        // tung the spring frame ve o dich nhu iOS.
        displayRows.flatten().forEach { cardKey ->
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
                    snapToTarget = initialSnap,
                    followHeight = cardKey == expandedKey,
                    belowExpanded = expandedTargetTop != null &&
                        cardKey != expandedKey &&
                        target.top > expandedTargetTop + 0.5f,
                    expandedDeltaPx = expandedDeltaPx,
                    onNaturalHeight = { h ->
                        if (cardKey == expandedKey) {
                            // Cao that the mo rong -> delta layout
                            // phase, khong vao naturalHeights
                            // (xem expandedDeltaPx o tren).
                            expandedDeltaPx.floatValue =
                                h - (targetRects[cardKey]?.height
                                    ?: h.toFloat())
                        } else {
                            recordNaturalHeight(cardKey, h)
                        }
                    },
                ) {
                    if (templateKindOf?.invoke(cardKey) == "section") {
                        SectionTemplateCard(
                            surface = surfaceKey,
                            cardKey = cardKey,
                            version = templateVersion,
                        ) { cellContent(item) }
                    } else {
                        cellContent(item)
                    }
                    // Che do sua trang (iOS pageEditOverlay): cham the
                    // mo menu, badge tru xoa goc tren phai. Chi be mat
                    // cap customizeInfo; be mat tu xu menu tu ve badge.
                    if (customizeInfo != null &&
                        PageEditState.isEditing(surfaceKey) &&
                        (pageEditOverlay?.invoke(cardKey) ?: true)
                    ) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .clickable {
                                    val frame = framesRef.v[cardKey]
                                    templateMenuAnchor = if (frame != null) {
                                        Rect(
                                            frame.left + gridOriginRef.v.x,
                                            frame.top + gridOriginRef.v.y,
                                            frame.right + gridOriginRef.v.x,
                                            frame.bottom + gridOriginRef.v.y,
                                        )
                                    } else {
                                        Rect.Zero
                                    }
                                    templateMenuKey = cardKey
                                },
                        )
                        if (canDeleteCard?.invoke(cardKey) ?: true) {
                            CardDeleteBadge(
                                onClick = { deleteKey = cardKey },
                                modifier = Modifier.align(
                                    Alignment.TopEnd,
                                ),
                            )
                        }
                    }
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
    // The nguoi dung them (iOS addedCardsSection trong luoi): duoi
    // luoi chinh, an giu yen 2s mo menu Sua/Them/Xoa, che do sua
    // trang co badge tru.
    if (addedCards.isNotEmpty()) {
        Column(Modifier.fillMaxWidth()) {
            addedCards.forEach { card ->
                Spacer(
                    Modifier.height(
                        if (spacing > 10.dp) spacing else 10.dp,
                    ),
                )
                Box {
                    AddedCardTile(
                        card = card,
                        stateText = addedCardStateText?.invoke(card)
                            ?: card.entityIdOrEmpty
                                .ifBlank { "Chưa gắn entity" },
                        isOn = false,
                        onToggle = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .cardLongPressMenu { rect ->
                                menuAddedId = card.id
                                menuAddedAnchor = rect
                            },
                    )
                    if (PageEditState.isEditing(surfaceKey)) {
                        CardDeleteBadge(
                            onClick = { deleteAddedId = card.id },
                            modifier = Modifier.align(Alignment.TopEnd),
                        )
                    }
                }
            }
        }
    }
    // Khoi phuc the da xoa (hidden) ngay trong che do sua trang:
    // khong co duong nay thi xoa the muc la mat vinh vien (be mat
    // section khong co nut Khoi phuc rieng nhu luoi phong/cam bien).
    if (customizeInfo != null && PageEditState.isEditing(surfaceKey)) {
        val hiddenKeys = remember(items, customVersion, surfaceKey) {
            items.map(keyOf).filter {
                cardOverrideOf(context, surfaceKey, it)?.hidden == true
            }
        }
        if (hiddenKeys.isNotEmpty()) {
            Spacer(
                Modifier.height(
                    if (spacing > 10.dp) spacing else 10.dp,
                ),
            )
            AddCardTile(
                label = "Khôi phục thẻ đã xóa",
                onClick = {
                    unhideAllCards(context, surfaceKey, hiddenKeys)
                    customVersion++
                },
            )
        }
    }
    }
    // Menu + thu vien mau section (preview = chinh the that boc vo
    // mau dang xem, khong chi tieu de).
    val menuKey = templateMenuKey
    val libraryKey = templateLibraryKey
    if (customizeInfo == null && (menuKey != null || libraryKey != null)) {
        val targetKey = libraryKey ?: menuKey!!
        val targetItem = byKey[targetKey]
        SectionTemplateMenuLibrary(
            surface = surfaceKey,
            cardKey = targetKey,
            anchor = if (libraryKey == null) templateMenuAnchor else null,
            libraryOpen = libraryKey != null,
            onDismissMenu = {
                templateMenuKey = null
                templateMenuAnchor = null
            },
            onOpenLibrary = {
                templateLibraryKey = targetKey
                templateMenuKey = null
                templateMenuAnchor = null
            },
            onDismissLibrary = { templateLibraryKey = null },
            onChanged = { templateVersion++ },
            onPageEdit = { PageEditState.enterSurface(surfaceKey) },
            preview = { templateId ->
                if (targetItem != null) {
                    SectionTemplateShell(templateId = templateId) {
                        cellContent(targetItem)
                    }
                }
            },
        )
    }
    // Menu du 5 muc + form/thu vien/them/xoa noi bo luoi khi be mat
    // cap customizeInfo (iOS CardCustomizeDialogs trong DragReorderGrid).
    if (customizeInfo != null) {
        menuKey?.let { key ->
            CardEditMenu(
                anchor = templateMenuAnchor ?: Rect.Zero,
                onDismiss = {
                    templateMenuKey = null
                    templateMenuAnchor = null
                },
                onEdit = { editKey = key },
                onChangeTemplate = { templateLibraryKey = key },
                onAdd = { showAddLibrary = true },
                onPageEdit = { PageEditState.enterSurface(surfaceKey) },
                onDelete = if (canDeleteCard?.invoke(key) ?: true) {
                    { deleteKey = key }
                } else {
                    null
                },
            )
        }
        editKey?.let { key ->
            val item = byKey[key]
            if (item != null) {
                val info = customizeInfo(item)
                val override = cardOverrideOf(context, surfaceKey, key)
                CardEditSheetHost(
                    title = "Sửa thẻ",
                    initialName = override?.name ?: info.name,
                    initialIconKey = override?.iconKey ?: info.iconKey,
                    fields = info.fields.map { field ->
                        field.copy(
                            entityId = override?.entityBindings
                                ?.get(field.key) ?: field.entityId,
                        )
                    },
                    iconKeys = cardIconKeysForKind(info.kind),
                    onDismiss = { editKey = null },
                    onSave = { name, iconKey, bindings ->
                        saveCardEdit(
                            context, surfaceKey, key,
                            name, iconKey, bindings,
                        )
                        customVersion++
                        templateVersion++
                        editKey = null
                    },
                    onRestore = {
                        clearCardOverride(context, surfaceKey, key)
                        customVersion++
                        templateVersion++
                        editKey = null
                    },
                    onChangeTemplate = {
                        editKey = null
                        templateLibraryKey = key
                    },
                )
            }
        }
        libraryKey?.let { key ->
            val item = byKey[key]
            if (item != null) {
                val info = customizeInfo(item)
                TemplateLibraryHost(
                    kind = info.kind,
                    onDismiss = { templateLibraryKey = null },
                    currentTemplateId = cardOverrideOf(
                        context, surfaceKey, key,
                    )?.templateId ?: defaultTemplateId(info.kind),
                    onPick = { templateId ->
                        saveCardTemplate(
                            context, surfaceKey, key, templateId,
                        )
                        customVersion++
                        templateVersion++
                        templateLibraryKey = null
                    },
                    preview = { templateId ->
                        val preview = customizePreview
                        if (preview != null) {
                            preview(item, templateId)
                        } else if (info.kind == "section") {
                            SectionTemplateShell(templateId = templateId) {
                                cellContent(item)
                            }
                        } else {
                            cellContent(item)
                        }
                    },
                )
            }
        }
        if (showAddLibrary) {
            TemplateLibraryHost(
                kind = cardKind,
                onDismiss = { showAddLibrary = false },
                onPick = { templateId ->
                    val card = AddedCard(
                        id = java.util.UUID.randomUUID().toString(),
                        templateId = templateId,
                        name = "Thẻ mới",
                        iconKey = cardIconKeysForKind(cardKind)
                            .firstOrNull(),
                        entityId = "",
                    )
                    addAddedCard(context, surfaceKey, card)
                    customVersion++
                    PageEditState.bumpAdded()
                    showAddLibrary = false
                    editAddedId = card.id
                },
                preview = { templateId ->
                    AddedCardTile(
                        card = AddedCard(
                            id = "sample",
                            templateId = templateId,
                            name = "Thẻ mẫu",
                            iconKey = cardIconKeysForKind(cardKind)
                                .firstOrNull(),
                            entityId = "",
                        ),
                        stateText = "Chưa gắn entity",
                        isOn = false,
                        onToggle = null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )
        }
        deleteKey?.let { key ->
            CardDeleteConfirm(
                onDismiss = { deleteKey = null },
                onConfirm = {
                    hideCard(context, surfaceKey, key)
                    customVersion++
                },
            )
        }
        menuAddedId?.let { addedId ->
            CardEditMenu(
                anchor = menuAddedAnchor,
                onDismiss = { menuAddedId = null },
                onEdit = { editAddedId = addedId },
                onAdd = { showAddLibrary = true },
                onPageEdit = { PageEditState.enterSurface(surfaceKey) },
                onDelete = { deleteAddedId = addedId },
            )
        }
        editAddedId?.let { addedId ->
            val card = addedCards.firstOrNull { it.id == addedId }
            if (card != null) {
                CardEditSheetHost(
                    title = "Sửa thẻ đã thêm",
                    initialName = card.name,
                    initialIconKey = card.iconKeyOrEmpty,
                    fields = listOf(
                        CardEditField(
                            key = "main",
                            label = "Entity ID",
                            entityId = card.entityIdOrEmpty,
                            valueText = addedCardStateText?.invoke(card)
                                ?: card.entityIdOrEmpty
                                    .ifBlank { "Chưa gắn" },
                        ),
                    ),
                    iconKeys = cardIconKeysForKind(cardKind),
                    onDismiss = { editAddedId = null },
                    onSave = { name, iconKey, bindings ->
                        updateAddedCard(
                            context, surfaceKey,
                            card.copy(
                                name = name.trim().ifEmpty { card.name },
                                iconKey = iconKey.trim()
                                    .ifEmpty { card.iconKeyOrEmpty },
                                entityId = bindings["main"]?.trim() ?: "",
                            ),
                        )
                        customVersion++
                        PageEditState.bumpAdded()
                        editAddedId = null
                    },
                    onDelete = {
                        removeAddedCard(context, surfaceKey, card.id)
                        customVersion++
                        PageEditState.bumpAdded()
                        editAddedId = null
                    },
                )
            }
        }
        deleteAddedId?.let { addedId ->
            CardDeleteConfirm(
                onDismiss = { deleteAddedId = null },
                onConfirm = {
                    removeAddedCard(context, surfaceKey, addedId)
                    customVersion++
                    PageEditState.bumpAdded()
                },
            )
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
    // Lan do that dau tien cua luoi co uoc luong: snap ve dich that
    // thay vi spring tu uoc luong (xem initialSnap o DragCardGrid).
    snapToTarget: Boolean = false,
    // The mo rong tai cho: cao o = cao noi dung that tung frame,
    // khong qua spring rect (spring retarget moi frame theo noi
    // dung dang no la nguon khung khi mo/dong).
    followHeight: Boolean = false,
    // The duoi hang mo rong: dich xuong theo delta chieu cao the
    // mo rong, doc trong graphicsLayer (layer phase) nen noi dung
    // no/thu khong recompose/retarget the nay.
    belowExpanded: Boolean = false,
    expandedDeltaPx: MutableFloatState? = null,
    onNaturalHeight: (Int) -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    var snapped by remember { mutableStateOf(false) }
    LaunchedEffect(target) {
        if (!snapped || snapToTarget) {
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
    val scale = animateFloatAsState(
        targetValue = if (isDrag) 1.03f else 1f,
        animationSpec = M3EMotion.smooth(),
        label = "dragScale",
    )
    val shadow = animateFloatAsState(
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
                val measureNatural = isRowTallest &&
                    (settled || followHeight)
                val placeable = measurable.measure(
                    Constraints(
                        minWidth = animW,
                        maxWidth = animW,
                        minHeight = if (measureNatural) 0 else animH,
                        maxHeight = Constraints.Infinity,
                    ),
                )
                // Chi ghi khi da on dinh (hoac the mo rong bam noi dung):
                // ghi giua spring -> naturalHeights doi -> targetRects doi ->
                // moi the retarget spring -> vong phan hoi gay khựng keo/mo rong.
                if (placeable.height > 0 && (settled || followHeight) &&
                    (measureNatural || placeable.height > animH)
                ) {
                    onNaturalHeight(placeable.height)
                }
                layout(
                    animW,
                    if (followHeight) placeable.height else animH,
                ) { placeable.place(0, 0) }
            }
            .graphicsLayer {
                val translation = if (isDrag) {
                    fingerCenter() - rectAnim.value.center
                } else {
                    settleAnim.value
                }
                translationX = translation.x
                translationY = translation.y +
                    if (belowExpanded) {
                        expandedDeltaPx?.floatValue ?: 0f
                    } else {
                        0f
                    }
                scaleX = scale.value
                scaleY = scale.value
                shadowElevation = shadow.value
            },
    ) {
        content()
    }
}
