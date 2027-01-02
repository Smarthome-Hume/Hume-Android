package com.smarthome.hume.feature.home

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.hume.core.data.HumeGraph
import com.smarthome.hume.core.ui.components.m3ePageBottomPadding
import com.smarthome.hume.core.ui.components.M3EHeaderFade
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.LocalTabActive
import com.smarthome.hume.core.ui.components.pressMorph
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.drawBehind
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.avatar.AvatarStore
import com.smarthome.hume.core.ui.avatar.AvatarViewerRequest
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.cardOverrideOf
import com.smarthome.hume.core.ui.components.unhideAllCards
import com.smarthome.hume.core.ui.components.saveSectionTitle
import com.smarthome.hume.core.ui.components.sectionTitleOf
import com.smarthome.hume.core.ui.components.longPress2s
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Trang Nha M3E theo demo hume-m3e-v4-dashboard.html rev12 (#page-home):
 * header → pills (an ninh + den) → "Goi y cho ban" → solcard →
 * solar → batcard → "Phong" → rooms grid + FAB speed-dial.
 *
 * .page{padding:4px 18px 170px}; FAB tuyet doi right 20px bottom 108px;
 * snackbar tonal bottom 104px; pull-to-refresh morphloader (#ptr).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory()),
    onOpenSecurity: () -> Unit = {},
    onOpenEnergy: () -> Unit = {},
    /** Bam "Xem pin" o the goi y -> sang tab Nang luong, cuon toi the pin. */
    onOpenEnergyBattery: () -> Unit = {},
    /** (N-05) An the pin -> mo trang Powerwall (port iOS M3EHomeView.swift:62,147). */
    onOpenPowerwall: () -> Unit = {},
    loadChartHistory: ChartHistoryLoader = { _, _, _ -> emptyList() },
    /**
     * Mo viewer avatar / popup camera o tang root (M3ERootScreen) de lop mo +
     * blur phu TOAN man hinh ke ca navbar. HomeScreen chi gui request.
     */
    onOpenAvatarViewer: (AvatarViewerRequest) -> Unit = {},
    onOpenCameraPopup: (CameraPopupRequest) -> Unit = {},
    /**
     * Header avatar duoc dinh vi (boundsInWindow): root dung de xoa "bong ma"
     * avatar khoi anh nen khi mo popup camera (giong avatar viewer).
     */
    onAvatarPositioned: (Rect) -> Unit = {},
) {
    // (2027-01-02, dao lop state) Dinh trang chi collect ui (tuong tac):
    // du lieu HA collect theo lat cat trong tung muc host ben duoi
    // (HomeSuggestSection/HomeHeaderHost/HomePillsHost/the mat troi/
    // pin/luoi phong/sheet). Truoc day collect toan bo state +
    // entityStates + aiState + avatarMap + secState o day nen moi tick
    // entity recompose ca trang ke ca luc dang keo/animation.
    val ui by viewModel.ui.collectAsState()
    val snack = remember { SnackbarHostState() }
    var chartDetail by remember { mutableStateOf<ChartDetailType?>(null) }
    // Dot 3 che do sua trang (iOS v117, don gian hoa M3E): an giu
    // title muc "Phong" -> badge tru tren the + nut them/khoi phuc/
    // Xong + doi ten title muc persist.
    var roomsEditLocal by remember { mutableStateOf(false) }
    // v118: vao sua tu title trang Nha thi luoi phong cung sua.
    val roomsEditMode = roomsEditLocal ||
        com.smarthome.hume.core.ui.components.PageEditState
            .isEditing(HOME_ROOMS_SURFACE)
    var addRoomRequest by remember { mutableIntStateOf(0) }
    var restoreRoomsRequest by remember { mutableIntStateOf(0) }
    var renameRoomsOpen by remember { mutableStateOf(false) }
    var roomsTitleVersion by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    // (2026-09-30) Ref thuong thay vi state: onGloballyPositioned chay moi
    // frame khi scroll; set state o day recompose ca HomeScreen moi frame.
    // Rect chi can luc tap avatar de mo viewer.
    val avatarRectRef = remember { object { var rect: Rect? = null } }

    ui.snackbar?.let { s ->
        LaunchedEffect(s) {
            val res = snack.showSnackbar(s.msg, actionLabel = s.actionLabel)
            if (res == SnackbarResult.ActionPerformed) s.onAction?.invoke()
            viewModel.clearSnack()
        }
    }

    Scaffold(
        // Full-bleed: content cuon len dang sau navbar trong suot (0.82).
        // Khong giu inset day lam chan viewport.
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        snackbarHost = {
            // .snack{left:16;right:16;bottom:104} theo demo: snackbar nam TREN
            // navbar (~100dp). Navbar la overlay noi o M3ERootScreen (khong
            // phai Scaffold bottomBar) nen slot snackbar mac dinh nam o day
            // man hinh, bi navbar de len — phai nang bottom = 104.dp.
            // Vao: fade .25s + translateY(16->0) .35s; ra: nguoc lai.
            var lastData by remember { mutableStateOf<SnackbarData?>(null) }
            val current = snack.currentSnackbarData
            if (current != null) lastData = current
            val density = LocalDensity.current
            AnimatedVisibility(
                visible = current != null,
                enter = fadeIn(tween(250)) + slideInVertically(
                    tween(350, easing = M3EMotion.emphasized),
                ) { with(density) { 16.dp.roundToPx() } },
                exit = fadeOut(tween(250)) + slideOutVertically(
                    tween(350, easing = M3EMotion.emphasizedAcc),
                ) { with(density) { 16.dp.roundToPx() } },
                modifier = Modifier.padding(horizontal = M3ETokens.Spacing.Lg).m3ePageBottomPadding(),
            ) {
                lastData?.let { M3ESnackbar(it) }
            }
        },
        containerColor = LocalHumeExtraColors.current.pageBackground,
        modifier = modifier.fillMaxSize(),
    ) { padding ->
        val pullState = rememberPullToRefreshState()
        // Scroll state: tu dong thu cum an ninh SAU KHI scroll dung han
        // (2026-09-30, fix khung): khong thu ngay khi scroll bat dau nua —
        // exit animation 300ms de len scroll gay rot frame. Scroll stop ->
        // debounce 350ms (user cham lai thi huy) -> thu.
        val listState = rememberLazyListState()
        // (N-06) Chieu cao cum header co dinh (HomeHeader + PillsRow), do
        // that bang onGloballyPositioned nhu iOS onGeometryChange
        // (M3EHomeView.swift:16,117-118) — PillsRow cao them khi mo cum an
        // ninh nen khong dung so cung; LazyColumn chua dung bang chieu cao nay.
        var headerHeight by remember { mutableStateOf(180.dp) }
        val density = LocalDensity.current
        var collapseArmed by remember { mutableStateOf(false) }
        LaunchedEffect(listState.isScrollInProgress) {
            if (listState.isScrollInProgress) {
                collapseArmed = true
            } else if (collapseArmed && ui.securityExpanded) {
                delay(350)
                collapseArmed = false
                viewModel.collapseSecurity()
            }
        }
        PullToRefreshBox(
            isRefreshing = ui.isRefreshing,
            onRefresh = { viewModel.refresh() },
            state = pullState,
            // Full-bleed tran duoi status bar (trong suot): noi dung scroll
            // chui xuong duoi status bar roi bien mat lien mach, khong con
            // duong cat cung tai mep padding (2026-09-30, user yeu cau).
            // Inset status bar chuyen vao contentPadding cua LazyColumn.
            modifier = Modifier.padding(padding),
            indicator = {
                MorphLoaderIndicator(
                    isRefreshing = ui.isRefreshing,
                    state = pullState,
                    modifier = Modifier.align(Alignment.TopCenter)
                        .statusBarsPadding(),
                )
            },
        ) {
            // Chieu cao status bar de cong vao top contentPadding.
            val statusBarTop =
                WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    // Fling dam (0.6x van toc) -> cuon cham, do hon
                    flingBehavior = rememberDampedFlingBehavior(),
                    contentPadding = PaddingValues(
                        start = M3ETokens.Spacing.PageMargin, end = M3ETokens.Spacing.PageMargin,
                        // (N-06) Chua dung chieu cao header co dinh (do
                        // that, gom status bar) nhu iOS padding top =
                        // headerHeight (M3EHomeView.swift:72).
                        top = headerHeight,
                        bottom = M3ETokens.Spacing.PageBottom,
                    ),
                    // Nhịp margin-collapse theo CSS (khong spacedBy):
                    // card->card 10 (cat duoi iOS theo lenh user 22:03); pills->sec 20; sec->card 12
                    // (Khong blur live o day: M3ERootScreen chup anh tinh 1 lan
                    //  roi blur san khi mo overlay -> het khựng.)
                    // Keep the 120dp clearance in contentPadding so it scrolls
                    // with the final cards; navbar/system insets stay independent.
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    item {
                        HomeSuggestSection(
                            viewModel = viewModel,
                            onOpenEnergyBattery = onOpenEnergyBattery,
                            onOpenSecurity = onOpenSecurity,
                            onOpenEnergy = onOpenEnergy,
                            onOpenCameraPopup = onOpenCameraPopup,
                        )
                    }
                    // v111 iOS home.sections: section mat troi/pin/phong
                    // keo sap xep doc, khoa 1/dong; the goi y nam NGOAI
                    // luoi (long-press xoa noi tai xung dot lift).
                    // Luoi phong long trong: DragGridCoordinator chan
                    // cum ngoai khi phong da nhac.
                    item {
                        // Menu an giu yen 2s DU 5 muc cho mat troi/pin/
                        // cum Phong qua customizeInfo (truoc day chi
                        // mat troi/pin co menu Doi mau/Sua trang/Xoa,
                        // cum Phong khong co menu).
                        com.smarthome.hume.core.ui.components.DragCardGrid(
                            items = listOf("solar", "battery", "rooms"),
                            surfaceKey = "home_sections",
                            keyOf = { it },
                            defaultColumns = 1,
                            maxDensityCap = 1,
                            spacing = 14.dp,
                            customizeInfo = { section ->
                                homeSectionCustomizeInfo(section)
                            },
                            customizePreview = { section, templateId ->
                                when (section) {
                                    "solar" -> HomeSolarCardHost(
                                        viewModel, templateId,
                                    )
                                    "battery" -> HomeBatteryCardHost(
                                        viewModel, templateId = templateId,
                                    )
                                    else -> com.smarthome.hume.core.ui
                                        .components.SectionTemplateShell(
                                            templateId = templateId,
                                        ) {
                                            com.smarthome.hume.core.ui
                                                .components.AddedCardTile(
                                                    card = com.smarthome
                                                        .hume.core.ui
                                                        .components.AddedCard(
                                                            id = "sample",
                                                            templateId =
                                                                templateId,
                                                            name = "Phòng",
                                                            iconKey = "home",
                                                            entityId = "",
                                                        ),
                                                    stateText =
                                                        "Thẻ phòng sửa riêng",
                                                    isOn = false,
                                                    onToggle = null,
                                                    modifier = Modifier
                                                        .fillMaxWidth(),
                                                )
                                        }
                                }
                            },
                            // Cum Phong: khong xoa (mat ca luoi phong
                            // + duong khoi phuc), khong phu lop cham
                            // che do sua (luoi phong con ben trong).
                            canDeleteCard = { it != "rooms" },
                            pageEditOverlay = { it != "rooms" },
                        ) { section ->
                            val sectionTemplate = cardOverrideOf(
                                context, "home_sections", section,
                            )?.templateId
                            when (section) {
                                "solar", "battery" -> Box {
                                    if (section == "solar") {
                                        HomeSolarCardHost(
                                            viewModel, sectionTemplate,
                                        )
                                    } else {
                                        HomeBatteryCardHost(
                                            viewModel,
                                            templateId = sectionTemplate,
                                            onClick = onOpenPowerwall,
                                        )
                                    }
                                }
                                else -> Column {
                                    // Dot 3: an giu title muc vao che do
                                    // sua trang; trong che do sua, cham
                                    // title de doi ten (persist), nut +
                                    // mo thu vien mau, Khoi phuc hien lai
                                    // the da xoa, Xong thoat.
                                    val roomsTitle = remember(roomsTitleVersion) {
                                        sectionTitleOf(
                                            context, HOME_ROOMS_SURFACE, "Phòng",
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                top = 6.dp,
                                                bottom = M3ETokens.Spacing.Md,
                                            ),
                                        verticalAlignment =
                                            Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            // Title muc: giu yen 2s vao
                                            // che do sua (iOS v121).
                                            Modifier.longPress2s(
                                                onLongPress = {
                                                    roomsEditLocal = true
                                                },
                                                onTap = {
                                                    if (roomsEditMode) {
                                                        renameRoomsOpen = true
                                                    }
                                                },
                                            ),
                                        ) {
                                            HomeSectionTitle(roomsTitle)
                                        }
                                        if (roomsEditLocal) {
                                            Spacer(Modifier.weight(1f))
                                            com.smarthome.hume.core.ui.components
                                                .PageEditControls(
                                                    onAdd = { addRoomRequest++ },
                                                    onDone = {
                                                        roomsEditLocal = false
                                                        com.smarthome.hume.core
                                                            .ui.components
                                                            .PageEditState
                                                            .exit(
                                                                HOME_ROOMS_SURFACE,
                                                            )
                                                    },
                                                    onRestore = {
                                                        unhideAllCards(
                                                            context,
                                                            HOME_ROOMS_SURFACE,
                                                            viewModel.state
                                                                .value.rooms
                                                                .map { it.key },
                                                        )
                                                        unhideAllCards(
                                                            context,
                                                            "home_sections",
                                                            listOf(
                                                                "solar",
                                                                "battery",
                                                            ),
                                                        )
                                                        com.smarthome.hume.core
                                                            .ui.components
                                                            .PageEditState
                                                            .bumpAdded()
                                                        restoreRoomsRequest++
                                                    },
                                                )
                                        }
                                    }
                                    HomeRoomGridHost(
                                        viewModel = viewModel,
                                        editMode = roomsEditMode,
                                        addRequest = addRoomRequest,
                                        restoreRequest = restoreRoomsRequest,
                                    )
                                }
                            }
                        }
                    }
                }

                // (N-06) Fade gradient + cum header co dinh phu tren noi
                // dung cuon (port iOS M3EHomeView.swift:102-118): chi
                // HomeHeader + PillsRow co dinh, Suggest cuon cung noi
                // dung; header KHONG nen dac, chi cac phan tu header che
                // noi dung ben duoi qua lop fade.
                M3EHeaderFade(
                    color = LocalHumeExtraColors.current.pageBackground,
                    height = headerHeight,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
                Column(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        // (2026-11-17, the goi y bi the an ninh de) onGloballyPositioned
                        // PHAI dat TRUOC padding: dat sau .padding(top) thi chi do
                        // phan noi dung ben trong Column, thieu statusBarTop + 8dp
                        // -> headerHeight thieu ~32-38dp -> LazyColumn top padding
                        // thieu bay nhieu -> item dau ("Goi y cho ban" 24dp + 12dp)
                        // truot len duoi hang pill an ninh co dinh, chi con khe
                        // ~4dp giua pill va the goi y thay vi 20+24+12=56dp.
                        // iOS do ca VStack gom padding (.padding(.top, 8)
                        // .onGeometryChange, M3EHomeView.swift:117-120); Android
                        // phai do ca khoi da padding moi 1:1 — cung la chieu cao
                        // M3EHeaderFade yeu cau ("da gom status bar").
                        .onGloballyPositioned {
                            headerHeight = with(density) { it.size.height.toDp() }
                        }
                        .padding(horizontal = M3ETokens.Spacing.PageMargin)
                        .padding(top = statusBarTop + M3ETokens.Spacing.Sm),
                ) {
                    Column(Modifier.padding(bottom = 14.dp)) { // iOS HomeHeader padding bottom 14
                        HomeHeaderHost(
                            viewModel = viewModel,
                            onOpenAvatarViewer = { name, avatar, haUrl ->
                                // Mo viewer o tang root: mo + blur phu ca navbar
                                onOpenAvatarViewer(
                                    AvatarViewerRequest(
                                        name = name,
                                        avatar = avatar,
                                        haAvatarUrl = haUrl,
                                        targetRect = avatarRectRef.rect,
                                    ),
                                )
                            },
                            onAvatarPositioned = {
                                avatarRectRef.rect = it
                                onAvatarPositioned(it)
                            },
                        )
                    }
                    Column(Modifier.padding(bottom = M3ETokens.Spacing.Xl)) {
                        HomePillsHost(
                            viewModel = viewModel,
                            securityExpanded = ui.securityExpanded,
                        )
                    }
                }

                // (FAB speed-dial tam xoa theo yeu cau 29/09)

                // Sheet phong (ModalBottomSheet cua M3: giu day du chuc nang
                // keo dong, scrim, predictive back...)
                ui.selectedRoom?.let { room ->
                    HomeRoomSheetHost(viewModel = viewModel, room = room)
                }
                // Sheet bieu do chi tiet (cham the Pin / Dien mat troi)
                chartDetail?.let { type ->
                    ChartDetailSheet(
                        type = type,
                        onDismiss = { chartDetail = null },
                        loadHistory = loadChartHistory,
                    )
                }
                if (ui.lightsOpen) {
                    HomeLightsSheetHost(viewModel = viewModel)
                }
                // Dot 3: doi ten title muc "Phong" (persist).
                if (renameRoomsOpen) {
                    var draft by remember {
                        mutableStateOf(
                            sectionTitleOf(context, HOME_ROOMS_SURFACE, "Phòng"),
                        )
                    }
                    AlertDialog(
                        onDismissRequest = { renameRoomsOpen = false },
                        title = { Text("Đổi tên mục") },
                        text = {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { draft = it },
                                singleLine = true,
                                label = { Text("Tên mục") },
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    saveSectionTitle(
                                        context, HOME_ROOMS_SURFACE,
                                        "Phòng", draft,
                                    )
                                    roomsTitleVersion++
                                    renameRoomsOpen = false
                                },
                            ) { Text("Lưu") }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { renameRoomsOpen = false },
                            ) { Text("Hủy") }
                        },
                    )
                }
                // (Dialog tiet kiem dien di kem FAB — tam xoa theo)
                // (Viewer avatar + popup camera duoc ve o tang M3ERootScreen,
                //  tren ca navbar — khong ve o day nua.)
            }
        }
    }
}

/**
 * Pull-to-refresh indicator mo phong #ptr .morphloader cua demo:
 * blob 34px morph lien tuc, hien theo luc keo / khi dang refresh.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BoxScope.MorphLoaderIndicator(
    isRefreshing: Boolean,
    state: PullToRefreshState,
    modifier: Modifier = Modifier,
) {
    // Tinh alpha/scale TRUOC khi tao infinite transition: khi an (alpha=0) thi
    // return som, khong chay animation vo han nen -> do recompose moi frame.
    val pull = state.distanceFraction
    val alpha = if (isRefreshing) 1f else (pull * 3f).coerceIn(0f, 1f)
    if (alpha <= 0f && !isRefreshing) return
    // Tab an (refresh dang chay thi chuyen tab): khong chay infinite
    // morph duoi tab khac; quay lai thi morph tiep tu dau.
    if (!LocalTabActive.current) return
    val t = rememberInfiniteTransition(label = "morph")
    val f = t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "morphF",
    )
    val scale = if (isRefreshing) 1f else pull.coerceIn(0.2f, 1f)
    Box(
        modifier = modifier
            .padding(top = M3ETokens.Spacing.Lg)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
                // Ban kinh dp float thay percent Int: percent lam tron
                // tung 1% -> morph nhay bac ~43ms/bac thay vi muot.
                shape = RoundedCornerShape((10.88f + 9.52f * f.value).dp)
                clip = true
            }
            .size(34.dp)
            .background(MaterialTheme.colorScheme.primary),
    )
}

/**
 * Snackbar tonal theo demo (.snack): surfaceContainerHigh + chu onSurface 14/500 +
 * action primary 14/700, bo 20dp, min-height 48, padding 6/6/6/18.
 */
@Composable
private fun M3ESnackbar(data: SnackbarData) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(M3ETokens.Snackbar.Corner),
        color = cs.surfaceContainerHigh,
        shadowElevation = M3ETokens.Shadow.Snackbar,
        modifier = Modifier.heightIn(min = M3ETokens.MinHeight.Snackbar),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(M3ETokens.Snackbar.Padding),
        ) {
            Text(
                data.visuals.message,
                // Token hoa 18/11: LH M3 20 -> Body 17,1 (14 x 1,219).
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                fontWeight = FontWeight.Medium,
                color = cs.onSurface,
                modifier = Modifier.weight(1f),
            )
            data.visuals.actionLabel?.let { label ->
                Text(
                    label,
                    // Token hoa 18/11: LH M3 20 -> Body 17,1 (14 x 1,219).
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.primary,
                    modifier = Modifier
                        .pressMorph(pressedScale = 0.92f) { data.performAction() }
                        .padding(
                            horizontal = M3ETokens.Spacing.Md,
                            vertical = M3ETokens.Spacing.CardGap,
                        ),
                )
            }
        }
    }
}

/**
 * Dialog "Bat tiet kiem dien?" theo demo v4 (.dialog/.dscrim):
 * surfaceContainerHigh, bo 28px, padding 24px, icon bolt 24px secondary;
 * vao: fade + scale(.92) spring; dscrim dong khi bam ngoai.
 */
@Composable
private fun EcoDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var vis by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { vis = true }
    fun close(action: () -> Unit) {
        vis = false
        scope.launch {
            delay(280)
            action()
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = vis,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(280)),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { close(onDismiss) },
            )
        }
        AnimatedVisibility(
            visible = vis,
            enter = fadeIn(tween(250)) +
                scaleIn(
                    animationSpec = tween(400, easing = M3EMotion.spring),
                    initialScale = 0.92f,
                ),
            exit = fadeOut(tween(250)) +
                scaleOut(
                    animationSpec = tween(400, easing = M3EMotion.spring),
                    targetScale = 0.92f,
                ),
        ) {
            Surface(
                shape = RoundedCornerShape(M3ETokens.Corner.Card),
                color = cs.surfaceContainerHigh,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .offset(y = (-60).dp),
            ) {
                Column(Modifier.padding(M3ETokens.Dialog.Padding)) {
                    // Chuan icon 02/01: disc 44 primaryContainer,
                    // glyph 22 onPrimaryContainer.
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(cs.primaryContainer),
                    ) {
                        MsIcon(
                            Ms.bolt, null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.height(M3ETokens.Spacing.Lg))
                    Text(
                        "Bật tiết kiệm điện?",
                        // Token hoa 18/11: title sheet 24/29,3 (LH M3 32 -> 29,3).
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = M3ETokens.Text.SheetTitle.fontSize,
                            lineHeight = M3ETokens.Text.SheetTitle.lineHeight,
                        ),
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface,
                    )
                    Spacer(Modifier.height(M3ETokens.Spacing.Md))
                    Text(
                        "Sẽ tắt các thiết bị không cần thiết và giảm độ sáng đèn còn 50%.",
                        // Token hoa 18/11: LH tu dat 20 -> Body 17,1 (14 x 1,219).
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ),
                        color = cs.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(M3ETokens.Spacing.Xl))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Xs),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Spacer(Modifier.weight(1f))
                        DialogButton("Hủy") { close(onDismiss) }
                        DialogButton("Bật") { close(onConfirm) }
                    }
                }
            }
        }
    }
}

/** .dbtn: text button primary 14px/700, padding 10px 14px, bo 99px. */
@Composable
private fun DialogButton(label: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Nen/scale doc trong draw/layer: ban cu nen nhay thang + khong scale.
    val bg = animateColorAsState(
        targetValue = if (pressed) cs.primaryContainer
        else androidx.compose.ui.graphics.Color.Transparent,
        animationSpec = M3EMotion.snappy(),
        label = "dialogBtnBg",
    )
    val scale = animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = M3EMotion.snappy(),
        label = "dialogBtnScale",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .clip(CircleShape)
            .drawBehind { drawRect(bg.value) }
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) {
                haptic()
                onClick()
            }
            .padding(
                horizontal = 14.dp,
                vertical = M3ETokens.Spacing.CardGap,
            ),
    ) {
        Text(
            label,
            // Token hoa 18/11: LH M3 20 -> Body 17,1 (14 x 1,219).
            style = MaterialTheme.typography.bodyMedium.copy(
                lineHeight = M3ETokens.Text.Body.lineHeight,
            ),
            fontWeight = FontWeight.SemiBold,
            color = cs.primary,
        )
    }
}

/** Thong tin sua the muc Nha (iOS M3EHomeView customizeInfo). */
private fun homeSectionCustomizeInfo(
    section: String,
): com.smarthome.hume.core.ui.components.CardCustomizeInfo {
    fun field(
        key: String, label: String, entityId: String,
    ) = com.smarthome.hume.core.ui.components.CardEditField(
        key = key, label = label, entityId = entityId, valueText = "",
    )
    return when (section) {
        "solar" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Điện mặt trời", iconKey = "sun", kind = "chart",
                fields = listOf(
                    field(
                        "main", "Entity điện mặt trời hôm nay",
                        "sensor.solis_s6_eh1p_pv_today_energy_generation_2",
                    ),
                    field(
                        "pvPower", "Entity công suất mặt trời",
                        "sensor.solis_s6_eh1p_total_pv_power_2",
                    ),
                ),
            )
        "battery" -> com.smarthome.hume.core.ui.components
            .CardCustomizeInfo(
                name = "Hiệu năng pin", iconKey = "plug", kind = "section",
                fields = listOf(
                    // v122: SOC/dong pin nguon ESP Powerwall
                    // (BatteryStateStore), khong con Solis.
                    field(
                        "main", "Entity SOC pin",
                        "sensor.powerwall_bms_master_py_system_soc",
                    ),
                    field(
                        "battFlow", "Entity dòng pin ESP",
                        "sensor.powerwall_bms_master_py_system_current",
                    ),
                    field(
                        "backup", "Entity pin dự trữ",
                        "number.solis_s6_eh1p_backup_soc_2",
                    ),
                    field(
                        "overdischarge", "Entity ngưỡng ép xả",
                        "number.solis_s6_eh1p_overdischarge_soc_2",
                    ),
                    field(
                        "gridStatus", "Entity trạng thái lưới",
                        "sensor.solis_s6_eh1p_status_string_3",
                    ),
                ),
            )
        else -> com.smarthome.hume.core.ui.components.CardCustomizeInfo(
            name = "Phòng", iconKey = "home", kind = "section",
        )
    }
}

/**
 * Tieu de muc trang Nha theo iOS M3ESectionTitle: cardTitle 20 semibold,
 * tracking -0,1, khong padding ngang (core M3ESectionTitle 16 bold + pad 4
 * dung chung cac trang khac — khong sua core trong pham vi Nha).
 */
@Composable
private fun HomeSectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 20.sp,
            lineHeight = 24.4.sp,
        ),
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

// =====================================================================
// Host tung muc trang Nha (2027-01-02, dao lop state): moi host
// collect lat cat rieng cua muc do, tick entity chi recompose muc
// nao gia tri doi. HomeScreen khong collect du lieu HA o dinh nua.
// =====================================================================

@Composable
private fun HomeSuggestSection(
    viewModel: HomeViewModel,
    onOpenEnergyBattery: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenEnergy: () -> Unit,
    onOpenCameraPopup: (CameraPopupRequest) -> Unit,
) {
    val tips by viewModel.suggestTips.collectAsState()
    val batterySoc by viewModel.batterySoc.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    val aiTips = (aiState as? AiUiState.Loaded)?.tips.orEmpty()
    if (tips.isEmpty() && aiTips.isEmpty()) return
    // Chi lat cameras cua An ninh, khong collect toan bo securityState.
    val cameras by remember {
        HumeGraph.get().securityRepository.securityState
            .map { it.cameras }
            .distinctUntilChanged()
    }.collectAsState(initial = emptyList())
    Column {
        Column(Modifier.padding(bottom = M3ETokens.Spacing.Md)) {
            HomeSectionTitle("Gợi ý cho bạn")
        }
        Column(Modifier.padding(bottom = 14.dp)) { // iOS HomeSuggest padding bottom 14
            SuggestCard(
                ruleTips = tips,
                batterySoc = batterySoc,
                aiTips = aiTips,
                onTipAction = { key ->
                    when {
                        key == "ac" -> viewModel.ac26()
                        key.startsWith("toggle_ac:") ->
                            viewModel.toggleClimate(key.removePrefix("toggle_ac:"))
                        key == "lights_day" -> viewModel.turnOffAllLights()
                    }
                },
                onBatteryDetail = onOpenEnergyBattery,
                onOpenSecurity = onOpenSecurity,
                onOpenEnergy = onOpenEnergy,
                cameras = cameras,
                onOpenCamera = { key, name, rect ->
                    onOpenCameraPopup(CameraPopupRequest(key, name, rect))
                },
            )
        }
    }
}

@Composable
private fun HomeSolarCardHost(
    viewModel: HomeViewModel,
    templateId: String?,
) {
    val solar by viewModel.solar.collectAsState()
    SolarWeekCard(
        week = solar.week,
        todayKwh = solar.todayKwh,
        templateId = templateId,
    )
}

@Composable
private fun HomeBatteryCardHost(
    viewModel: HomeViewModel,
    templateId: String?,
    onClick: () -> Unit = {},
) {
    val battery by viewModel.battery.collectAsState()
    BatteryCard(
        battery,
        onClick = onClick,
        templateId = templateId,
    )
}

@Composable
private fun HomeRoomGridHost(
    viewModel: HomeViewModel,
    editMode: Boolean,
    addRequest: Int,
    restoreRequest: Int,
) {
    val rooms by viewModel.rooms.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    // entityStates collect o day (khong o dinh trang): tick chi
    // recompose than luoi, tung RoomCard skip khi phong bang nhau
    // (@Immutable + equals), the them skip khi entity bang nhau.
    val entityStates by viewModel.entityStates.collectAsState()
    RoomGrid(
        rooms = rooms,
        notifications = notifications,
        onRoom = { viewModel.selectRoom(it) },
        onToggleLight = { viewModel.toggle(it) },
        onToggleLights = { viewModel.toggleRoomLights(it) },
        entityStates = entityStates,
        editMode = editMode,
        addRequest = addRequest,
        restoreRequest = restoreRequest,
    )
}

@Composable
private fun HomeHeaderHost(
    viewModel: HomeViewModel,
    onOpenAvatarViewer: (
        name: String,
        avatar: com.smarthome.hume.core.ui.avatar.UserAvatar?,
        haAvatarUrl: String?,
    ) -> Unit,
    onAvatarPositioned: (Rect) -> Unit,
) {
    val header by viewModel.header.collectAsState()
    val context = LocalContext.current
    val avatarStore = remember { AvatarStore(context) }
    // Chi avatar cua user hien tai, khong collect ca map avatar.
    val userAvatar by remember(header.userKey) {
        avatarStore.avatars
            .map { it[header.userKey] }
            .distinctUntilChanged()
    }.collectAsState(initial = null)
    LaunchedEffect(header.userKey) {
        if (header.userKey.isNotBlank()) avatarStore.load(header.userKey)
    }
    HomeHeader(
        userName = header.userName,
        connectionState = header.connectionState,
        avatarUrl = header.avatarUrl,
        userAvatar = userAvatar,
        onAvatarTap = {
            onOpenAvatarViewer(
                header.userName.ifBlank { "Gia đình" },
                userAvatar,
                header.avatarUrl,
            )
        },
        onAvatarPositioned = onAvatarPositioned,
    )
}

@Composable
private fun HomePillsHost(
    viewModel: HomeViewModel,
    securityExpanded: Boolean,
) {
    val alarm by viewModel.alarm.collectAsState()
    val lightsOnCount by viewModel.lightsOnCount.collectAsState()
    PillsRow(
        alarm = alarm,
        lightsOnCount = lightsOnCount,
        securityExpanded = securityExpanded,
        onToggleSecurity = { viewModel.toggleSecurity() },
        onAutoCollapse = { viewModel.collapseSecurity() },
        onArm = { mode, label -> viewModel.armAlarm(mode, label) },
        onDisarm = { viewModel.disarmAlarm() },
        onLights = { viewModel.openLights(true) },
    )
}

@Composable
private fun HomeRoomSheetHost(
    viewModel: HomeViewModel,
    room: com.smarthome.hume.core.model.RoomUi,
) {
    // Phong live theo key + thong bao + entity tho collect trong sheet
    // host: tick khong recompose trang Nha phia sau sheet.
    val rooms by viewModel.rooms.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val entityStates by viewModel.entityStates.collectAsState()
    val live = rooms.firstOrNull { it.key == room.key } ?: room
    RoomSheet(
        room = live,
        notifications = notifications,
        onDismiss = { viewModel.selectRoom(null) },
        onToggle = { viewModel.toggle(it) },
        onClimateTemp = { id, t -> viewModel.setClimateTemp(id, t) },
        onHvacMode = { id, m -> viewModel.setHvacMode(id, m) },
        onToggleClimate = { viewModel.toggleClimate(it) },
        entityStates = entityStates,
        expandedActions = ExpandedActions(
            onToggle = { viewModel.toggle(it) },
            onSetNumber = { id, v -> viewModel.setNumber(id, v) },
            onSetLocalTuyaDp = { id, dp, v ->
                viewModel.setLocalTuyaDp(id, dp, v)
            },
            onSetBrightness = { id, pct ->
                viewModel.setBrightness(id, pct)
            },
            onSetLightRgb = { id, r, g, b ->
                viewModel.setLightRgb(id, r, g, b)
            },
            onSetLightEffect = { id, eff ->
                viewModel.setLightEffect(id, eff)
            },
        ),
    )
}

@Composable
private fun HomeLightsSheetHost(viewModel: HomeViewModel) {
    val lights by viewModel.lightsOn.collectAsState()
    val rooms by viewModel.rooms.collectAsState()
    val entityStates by viewModel.entityStates.collectAsState()
    LightsSheet(
        lights = lights,
        rooms = rooms,
        onDismiss = { viewModel.openLights(false) },
        onToggle = { viewModel.toggle(it) },
        entityStates = entityStates,
    )
}
