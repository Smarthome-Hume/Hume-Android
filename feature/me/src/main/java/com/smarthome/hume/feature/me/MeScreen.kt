package com.smarthome.hume.feature.me

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.hume.core.ui.R as UiR
import com.smarthome.hume.core.ui.avatar.AvatarStore
import com.smarthome.hume.core.ui.avatar.ProfileAvatar
import com.smarthome.hume.core.ui.avatar.UserAvatar
import com.smarthome.hume.core.ui.components.EsubGroup
import com.smarthome.hume.core.ui.components.M3EHeaderFade
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.M3ESectionTitle
import com.smarthome.hume.core.ui.components.M3ETextField
import com.smarthome.hume.core.ui.components.m3ePageBottomPadding
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.theme.M3ESeed
import com.smarthome.hume.core.ui.theme.M3ETokens
import com.smarthome.hume.core.ui.theme.colorSchemeFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

// List/lambda co dinh cho DragCardGrid + segment: tao moi moi recompose
// lam tham so khong bao gio bang nhau -> luoi/segment khong skip duoc.
private val meKeyOf: (String) -> String = { it }
private val meSectionKind: (String) -> String? = { "section" }
private val meThemeModeLabels = listOf("Hệ thống", "Sáng", "Tối")
private val meThemeModeOptions = listOf(null, false, true)
private val meWallpaperModeLabels = listOf("Sáng", "Tối", "Chung")
private val meWallpaperModes = listOf(
    com.smarthome.hume.core.ui.wallpaper.WallpaperMode.LIGHT,
    com.smarthome.hume.core.ui.wallpaper.WallpaperMode.DARK,
    com.smarthome.hume.core.ui.wallpaper.WallpaperMode.COMMON,
)

/**
 * Tab Toi — port truc tiep demo v4 rev12 (#page-me):
 * the Dong bo (wavy loading), Giao dien (dark mode + 10 seeds).
 */

/** Rise entrance theo demo: opacity 0->1 + translateY 22px, .7s emphasized, stagger theo delay. */
@Composable
private fun Modifier.riseEntrance(delayMs: Int): Modifier = composed {
    val density = LocalDensity.current
    val alphaAnim = remember { Animatable(0f) }
    val offsetYAnim = remember { Animatable(with(density) { 22.dp.toPx() }) }
    LaunchedEffect(Unit) {
        delay(delayMs.toLong())
        launch { alphaAnim.animateTo(1f, tween(700, easing = M3EMotion.emphasized)) }
        offsetYAnim.animateTo(0f, tween(700, easing = M3EMotion.emphasized))
    }
    // Doc Animatable trong graphicsLayer: .alpha(alpha.value) cu recompose
    // moi the dang rise tung frame.
    this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = offsetYAnim.value
    }
}

@Composable
fun MeScreen(
    vm: MeViewModel = viewModel(),
    roomStore: com.smarthome.hume.feature.home.RoomStore? = null,
    pickerEntities: kotlinx.coroutines.flow.StateFlow<Map<String, com.smarthome.hume.feature.home.PickerEntity>>? = null,
) {
    // KHONG collect seed/darkMode/userKey/avatarMap o dinh man hinh: truoc
    // day moi lan doi theme/avatar/user la ca MeScreen (ke ca DragCardGrid
    // + 9 section) recompose. Tung section tu collect slice cua minh o la
    // (MeAvatarSection/ThemeModeSection/SeedSection/FontCard/WallpaperCard);
    // callback o day doc vm.userKey.value (StateFlow) thay vi collect.
    val haptic = rememberHaptic()

    // Avatar: dung chung key voi header trang Nha (AppHomeRepository publish vao HumeGraph).
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val avatarStore = remember { AvatarStore(context) }
    // (GAP-31) Ver build — port iOS M3EMeView.swift:239, BuildInfo.displayString
    // "v<version> (<build>)". Lay tu PackageManager: BuildConfig cua module
    // library khong mang versionName/versionCode cua app (chi app module co,
    // app/build.gradle.kts:15-16: versionName "0.1.0", versionCode 1), va
    // feature khong import duoc BuildConfig cua app (app phu thuoc feature).
    val appVersionString = remember(context) {
        runCatching {
            val pi = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            "v${pi.versionName} (${pi.longVersionCode})"
        }.getOrElse { "v0.1.0 (1)" }
    }
    // Nap avatar khi userKey doi: collect trong effect (khong phai
    // composition) nen doi user khong recompose ca man hinh, chi section
    // avatar (collect slice cua minh) ve lai.
    LaunchedEffect(vm, avatarStore) {
        vm.userKey.collect { key ->
            if (key.isNotBlank()) avatarStore.load(key)
        }
    }
    var showChooser by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }
    var showRoomManagement by remember { mutableStateOf(false) }
    // Callback mo dialog/sheet: remember de section la skip duoc khi
    // MeScreen recompose vi dialog doi (lambda chi ghi MutableState).
    val onChangeAvatar = remember { { showChooser = true } }
    val onLogout = remember { { showLogoutConfirm = true } }
    val onOpenFontSheet = remember { { showFontSheet = true } }
    val onOpenRoomManagement = remember { { showRoomManagement = true } }

    fun onPicked(uri: Uri, isVideo: Boolean) {
        val key = vm.userKey.value
        if (key.isBlank()) return
        scope.launch {
            val res = avatarStore.saveAvatar(key, uri, isVideo)
            res.onFailure { e ->
                Toast.makeText(context, e.message ?: "Không lưu được avatar", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { onPicked(it, false) }
    }
    val pickVideo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { onPicked(it, true) }
    }
    val getImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { onPicked(it, false) }
    }
    val getVideo = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { onPicked(it, true) }
    }
    val pickerAvailable = remember { PickVisualMedia.isPhotoPickerAvailable(context) }
    fun launchImagePicker() {
        if (pickerAvailable) pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        else getImage.launch("image/*")
    }
    fun launchVideoPicker() {
        if (pickerAvailable) pickVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
        else getVideo.launch("video/*")
    }
    // Hinh nen: chon 1 anh tu thu vien, dat theo che do dang chon
    // trong the (Chung = ca sang/toi, Sang/Toi = rieng tung che do).
    val pickWallpaper = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            scope.launch {
                val store = com.smarthome.hume.core.ui.wallpaper.WallpaperStore
                val res = store.setImage(context, it, store.state.value.mode)
                res.onFailure { e ->
                    Toast.makeText(context, e.message ?: "Không lưu được hình nền", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val getWallpaper = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            scope.launch {
                val store = com.smarthome.hume.core.ui.wallpaper.WallpaperStore
                val res = store.setImage(context, it, store.state.value.mode)
                res.onFailure { e ->
                    Toast.makeText(context, e.message ?: "Không lưu được hình nền", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    fun launchWallpaperPicker() {
        if (pickerAvailable) pickWallpaper.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        else getWallpaper.launch("image/*")
    }

    // Full-bleed tran duoi status bar trong suot (2026-09-30): khong
    // statusBarsPadding o modifier; inset status bar la Spacer dau tien
    // de scroll lien mach (nhu tab Nha).
    val statusBarTop =
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val hasRooms = roomStore != null
    val meSections = remember(hasRooms) {
        listOfNotNull(
            "avatar", "ai", "camera",
            if (hasRooms) "rooms" else null,
            "theme", "seed", "custom", "wallpaper", "font",
        )
    }
    // (N-06) Box chua noi dung cuon + fade + pill title co dinh (port
    // iOS M3EMeView.swift:252 + header co dinh).
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = M3ETokens.Spacing.PageMargin)
            .m3ePageBottomPadding(),
    ) {
        // (N-06) Chua dung chieu cao pill title co dinh 66dp nhu iOS
        // (M3EMeView.swift: padding top 66 = top 8 + pill ~50 + gap 8);
        // pill that nam o lop co dinh ben duoi.
        Spacer(Modifier.height(statusBarTop + 66.dp))

        // v111 iOS me.sections: section keo sap xep doc, khoa 1/dong,
        // chi nhan giu-keo o dai tieu de tren cung (handleHeight) de
        // khong xung dot o nhap API key/token trong the AI/Camera.
        // Thu tu 9 section nhu iOS (wallpaper giua custom va font);
        // may da luu thu tu cu chua co wallpaper thi DragCardGrid tu
        // xep section moi xuong cuoi, user keo lai duoc.
        com.smarthome.hume.core.ui.components.DragCardGrid(
            items = meSections,
            surfaceKey = "me_sections",
            keyOf = meKeyOf,
            // iOS: noi dung top 66, luoi spacing 10 (khong cong them 8).
            defaultColumns = 1,
            maxDensityCap = 1,
            // Nhip chuan M3E: khe section->section 16dp (Spacing.Lg)
            // deu nhau, tieu de muc->the 12dp (Spacing.Md). Truoc day
            // spacing luoi 0 + top padding lech tung the (12/16/18/20)
            // lam cac the day khit khong deu.
            spacing = 10.dp, // iOS me.sections spacing 10
            handleHeight = 64.dp, // iOS handleHeight 64
            // Menu an giu yen 2s DU 5 muc o dai tieu de tren cung
            // (handleHeight) cho MOI the muc + mau vo section
            // (truoc day Ho so khong co menu nao).
            templateKindOf = meSectionKind,
            customizeInfo = ::meCustomizeInfo,
        ) { section ->
            when (section) {
                "avatar" -> {
            MeAvatarSection(
                vm = vm,
                avatarStore = avatarStore,
                onChange = onChangeAvatar,
                onLogout = onLogout,
            )
                }
                "ai" -> {
            Box(Modifier.riseEntrance(620)) { M3ESectionTitle("Trí tuệ nhân tạo", modifier = Modifier.padding(bottom = 10.dp, top = 2.dp)) }
            Box(Modifier.riseEntrance(640)) { AiSettingsCard(vm = vm) }
                }
                "camera" -> {
            Box(Modifier.riseEntrance(660)) { M3ESectionTitle("Camera", modifier = Modifier.padding(bottom = 10.dp, top = 2.dp)) }
            Box(Modifier.riseEntrance(680)) { FrigateRemoteCard(vm = vm) }
                }
                "rooms" -> {
            // (GAP-35) Quan ly phong & thiet bi — thu tu theo iOS
            // M3EMeView.swift:194 (block 4b, sau Camera, truoc Che do hien thi).
            // Delay 700/710 de stagger entrance don dieu theo thu tu moi
            // (iOS block 4b khong co riseIn; Android giu riseEntrance).
            if (roomStore != null) {
                Box(Modifier.riseEntrance(700)) { M3ESectionTitle("Phòng & thiết bị", modifier = Modifier.padding(bottom = 10.dp, top = 2.dp)) }
                Box(Modifier.riseEntrance(710)) {
                    RoomManagementCard(onOpen = onOpenRoomManagement)
                }
            }

            // (Muc "FAB menu" tam xoa theo yeu cau 29/09)

            // (Title "Giao dien" da xoa theo yeu cau 2026-09-30)
                }
                "theme" -> {
            ThemeModeSection(vm = vm)
                }
                "seed" -> {
            SeedSection(vm = vm, haptic = haptic)
                }
                "custom" -> {
            val cs = MaterialTheme.colorScheme
            // Card 2: mau tuy chinh co background rieng (muc cuoi trang)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(cs.surfaceContainerHighest)
                    .padding(horizontal = M3ETokens.Spacing.Lg, vertical = M3ETokens.Spacing.Md),
            ) {
                // iOS MeCustomColorCard: header nhan + preview 24 + HEX
                // + chevron xoay, mac dinh gap; header nam trong
                // CustomSeedRow vi mau hien tai o do.
                CustomSeedRow(onApplyCustom = { haptic(); vm.setCustomColor(it) })
            }
            }
                "wallpaper" -> {
            // Card 8 iOS: hinh nen (thu vien anh), sau mau tuy chinh,
            // truoc font chu.
            WallpaperCard(onPick = { launchWallpaperPicker() })
                }
                "font" -> {
            // Card 3: font chu (Google Fonts) — chon de tai ve va ap dung (2026-09-30)
            Box(Modifier.riseEntrance(0)) {
                FontCard(
                    vm = vm,
                    onOpen = onOpenFontSheet,
                )
            }
                }
            }
        }
        // (GAP-31) Footer phien ban — port iOS M3EMeView.swift:239
        // "Hume v<version> (<build>)", labelSmall, can giua, padding top 8
        // (iOS block 10, cuoi trang sau Font chu).
        Text(
            text = "Hume $appVersionString",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp), // iOS: khe luoi 10 + padding top 2
        )
    }

        // (N-06) Fade gradient + pill title co dinh (port iOS
        // M3EMeView.swift:252 + header co dinh): chi pill title co dinh,
        // noi dung cuon ben duoi tan dan qua lop fade.
        M3EHeaderFade(
            color = LocalHumeExtraColors.current.pageBackground,
            height = statusBarTop + 66.dp,
            modifier = Modifier.align(Alignment.TopStart),
        )
        // Title: chi title duoc boc nen
        Box(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = M3ETokens.Spacing.PageMargin)
                .padding(top = statusBarTop + 8.dp),
        ) {
            com.smarthome.hume.core.ui.components.PageTitleOptions(
                target = com.smarthome.hume.core.ui.components
                    .PageEditTarget.profile,
            ) { pageTitle ->
            Box(
                Modifier
                    .riseEntrance(0)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
            ) {
                // demo .phdr h2: 26px/700 ls -.3px
                Text(
                    pageTitle,
                    // Chuan hoa 18/11: title trang -> PageTitle 20/24,4
                    // (giu 20sp, chi LH 28 -> 24,4).
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = M3ETokens.Text.PageTitle.fontSize,
                        lineHeight = M3ETokens.Text.PageTitle.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            }
        }
    }

    // Chon anh / video lam avatar
    // Full-screen dialog cho Quan ly phong
    if (showRoomManagement && roomStore != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showRoomManagement = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                com.smarthome.hume.feature.home.RoomManagementScreen(
                    store = roomStore,
                    onBack = { showRoomManagement = false },
                    pickerEntities = pickerEntities,
                )
            }
        }
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            // (C-13) Bo dialog tuong minh 28dp = Corner.Dialog (giu gia tri
            // mac dinh M3).
            shape = RoundedCornerShape(M3ETokens.Corner.Dialog),
            title = { Text("Đổi avatar") },
            text = {
                Column {
                    @Composable
                    fun Opt(label: String, onPick: () -> Unit) {
                        TextButton(
                            onClick = { showChooser = false; onPick() },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                label,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                    fun useJolly(@androidx.annotation.RawRes resId: Int) {
                        val key = vm.userKey.value
                        if (key.isBlank()) return
                        scope.launch {
                            val res = avatarStore.saveRawVideo(key, resId)
                            res.onFailure { e ->
                                Toast.makeText(
                                    context,
                                    e.message ?: "Không lưu được avatar",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    }
                    Opt("Ảnh từ thư viện") { launchImagePicker() }
                    Opt("Video từ thư viện") { launchVideoPicker() }
                    Opt("Video Jolly có sẵn") { useJolly(UiR.raw.jolly_avatar) }
                    Opt("Video Jolly làm việc") { useJolly(UiR.raw.jolly_working) }
                }
            },
            confirmButton = {},
        )
    }

    // Xac nhan dang xuat
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            // (C-13) Bo dialog tuong minh 28dp = Corner.Dialog (giu gia tri
            // mac dinh M3).
            shape = RoundedCornerShape(M3ETokens.Corner.Dialog),
            title = { Text("Đăng xuất?") },
            text = { Text("App sẽ ngắt kết nối Home Assistant và quay về màn hình đăng nhập.") },
            confirmButton = {
                TextButton(
                    onClick = { showLogoutConfirm = false; vm.logout() },
                ) {
                    Text(
                        "Đăng xuất",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Hủy")
                }
            },
        )
    }

    // Sheet chon font chu
    if (showFontSheet) {
        FontPickerSheet(vm = vm, onDismiss = { showFontSheet = false })
    }
}

// ---------- section la (collect slice tai cho) ----------

/**
 * Section avatar: collect userKey + CHI avatar cua user hien tai
 * (map + distinctUntilChanged tren avatarStore.avatars) tai la nay.
 * Truoc day MeScreen collect ca avatarMap o dinh: avatar cua bat ky user
 * nao doi (load/save/clear) cung recompose ca trang Ho so.
 */
@Composable
private fun MeAvatarSection(
    vm: MeViewModel,
    avatarStore: AvatarStore,
    onChange: () -> Unit,
    onLogout: () -> Unit,
) {
    val userKey by vm.userKey.collectAsStateWithLifecycle()
    val userAvatar by remember(avatarStore, userKey) {
        avatarStore.avatars.map { it[userKey] }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = avatarStore.avatarFor(userKey))
    val scope = rememberCoroutineScope()
    Box(Modifier.riseEntrance(400)) { M3ESectionTitle("Ảnh đại diện", modifier = Modifier.padding(bottom = 10.dp, top = 2.dp)) }
    Box(Modifier.riseEntrance(420)) {
        MeAvatarCard(
            userKey = userKey,
            avatar = userAvatar,
            onChange = onChange,
            onRemove = if (userAvatar != null && userKey.isNotBlank()) {
                { scope.launch { avatarStore.clearAvatar(userKey) } }
            } else null,
            onLogout = onLogout,
        )
    }
}

/** Section che do hien thi: chi collect darkMode tai la. */
@Composable
private fun ThemeModeSection(vm: MeViewModel) {
    val darkMode by vm.darkMode.collectAsStateWithLifecycle()
    ThemeModeCard(
        mode = darkMode,
        onSelect = { vm.setDarkMode(it) },
    )
}

/**
 * Section mau chu dao: collect seed/hasCustomColor/darkMode tai la.
 * Mau custom dang kich hoat -> khong tick seed nao (xem
 * MeViewModel.hasCustomColor). Ba flow deu la StateFlow da slice san o
 * ViewModel (stateIn) nen gia tri bang nhau khong phat lai.
 */
@Composable
private fun SeedSection(vm: MeViewModel, haptic: () -> Unit) {
    val seed by vm.seed.collectAsStateWithLifecycle()
    val hasCustomColor by vm.hasCustomColor.collectAsStateWithLifecycle()
    val darkMode by vm.darkMode.collectAsStateWithLifecycle()
    // Card 1: mau chu dao (10 seed) co background rieng
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(cs.surfaceContainerHighest)
            .padding(horizontal = M3ETokens.Spacing.Lg, vertical = M3ETokens.Spacing.Md),
    ) {
        Text(
            "MÀU CHỦ ĐẠO",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = cs.onSurfaceVariant,
            letterSpacing = 0.4.sp,
        )
        SeedRow(selected = if (hasCustomColor) null else seed, dark = darkMode ?: isSystemInDarkTheme(), onSelect = { haptic(); vm.setSeed(it) })
    }
}

// ---------- hinh nen ----------

/**
 * The hinh nen (iOS v120 MeWallpaperCard): icon + tieu de, Go (chi
 * khi che do dang chon da co anh, go dung che do do) + pill Chon
 * anh cao toi thieu 44, segment Sang/Toi/Chung, dong trang thai
 * da/chua dat. Chung = mot anh dung ca sang va toi; Sang/Toi = anh
 * rieng tung che do (user chot 01/01/2027, khong hinh nen tung
 * trang). Che do + anh + palette hai hoa persist trong
 * WallpaperStore, root/theme ap ngay.
 */
@Composable
private fun WallpaperCard(onPick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = rememberHaptic()
    LaunchedEffect(Unit) {
        com.smarthome.hume.core.ui.wallpaper.WallpaperStore.reload(context)
    }
    // Chi can mode + da co anh cho mode do chua: slice (mode, hasForMode)
    // de doi anh/palette/version cua mode khac khong recompose the nay.
    val wallpaperSlice by remember {
        com.smarthome.hume.core.ui.wallpaper.WallpaperStore.state
            .map { it.mode to it.hasForMode(it.mode) }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(
        initialValue = com.smarthome.hume.core.ui.wallpaper.WallpaperStore.state.value
            .let { it.mode to it.hasForMode(it.mode) },
    )
    val (wallpaperMode, hasWallpaperForMode) = wallpaperSlice
    val modeTitle = when (wallpaperMode) {
        com.smarthome.hume.core.ui.wallpaper.WallpaperMode.LIGHT -> "sáng"
        com.smarthome.hume.core.ui.wallpaper.WallpaperMode.DARK -> "tối"
        com.smarthome.hume.core.ui.wallpaper.WallpaperMode.COMMON ->
            "chung sáng và tối"
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(cs.surfaceContainerHighest)
            .padding(
                horizontal = M3ETokens.Spacing.Lg,
                vertical = M3ETokens.Spacing.Md,
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp), // iOS MeWallpaperCard spacing 10
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MsIcon(
                Ms.photo_library,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(M3ETokens.Spacing.Md))
            Text(
                "Hình nền",
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (hasWallpaperForMode) {
                Box(
                    Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
                        .pressMorph(pressedScale = 0.88f) {
                            haptic()
                            scope.launch {
                                com.smarthome.hume.core.ui.wallpaper
                                    .WallpaperStore
                                    .reset(context, wallpaperMode)
                            }
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Gỡ",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.error,
                    )
                }
                Spacer(Modifier.width(12.dp)) // iOS HStack spacing 12
            }
            Box(
                Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(18.dp)) // iOS innerLarge 18
                    .background(cs.primaryContainer)
                    .pressMorph(pressedScale = 0.94f) { haptic(); onPick() }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Chọn ảnh",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onPrimaryContainer,
                )
            }
        }
        EsubGroup(
            items = meWallpaperModeLabels,
            selectedIndex = meWallpaperModes.indexOf(wallpaperMode),
            onSelect = { index ->
                com.smarthome.hume.core.ui.wallpaper.WallpaperStore
                    .setMode(context, meWallpaperModes[index])
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            if (hasWallpaperForMode) {
                "Đã đặt cho $modeTitle"
            } else {
                "Chưa đặt cho $modeTitle"
            },
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
        )
    }
}

// ---------- font chu (Google Fonts) ----------

/** The font chu: hien font hien tai, bam mo sheet chon font de tai ve.
 * Collect fontFamily tai la (truoc day collect inline trong lambda cua
 * DragCardGrid o MeScreen). */
@Composable
private fun FontCard(vm: MeViewModel, onOpen: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val current by vm.fontFamily.collectAsStateWithLifecycle()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(cs.surfaceContainerHighest)
            .pressMorph(pressedScale = 0.97f, onClick = onOpen)
            .padding(horizontal = M3ETokens.Spacing.Lg, vertical = 10.dp), // iOS MeFontCard v10
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp) // disc 40 / glyph 20 = 0.5 (iOS 36/20 lech ti le)
                .clip(RoundedCornerShape(14.dp)) // iOS inner 14
                .background(cs.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            // text_fields khong co trong font subset -> dung language (2026-09-30).
            MsIcon(Ms.language, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "FONT CHỮ",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurfaceVariant,
                letterSpacing = 0.4.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                current,
                // Chuan hoa 18/11: ten hang -> SectionTitle 16/19,5
                // (giu 16sp, chi LH 24 -> 19,5).
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = M3ETokens.Text.SectionTitle.fontSize,
                    lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                ),
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
        }
        MsIcon(
            Ms.chevron_right,
            contentDescription = null,
            tint = cs.onSurfaceVariant,
            // Size explicit: tranh MsIcon do size tu constraints (2026-09-30).
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Sheet chon font: danh sach Google Fonts, uu tien ho tro tieng Viet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FontPickerSheet(
    vm: MeViewModel,
    onDismiss: () -> Unit,
) {
    val fonts by vm.fonts.collectAsStateWithLifecycle()
    val loading by vm.fontsLoading.collectAsStateWithLifecycle()
    val current by vm.fontFamily.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadFonts() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        // (Q3 chot 18/11) Bo tren tuong minh 44dp = Corner.SheetTop
        // (truoc day dung shape mac dinh M3, cung 44dp qua theme).
        shape = RoundedCornerShape(topStart = M3ETokens.Corner.SheetTop, topEnd = M3ETokens.Corner.SheetTop),
        containerColor = LocalHumeExtraColors.current.pageBackground,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = M3ETokens.Spacing.Xl)
                .padding(top = 20.dp, bottom = 32.dp), // iOS sheet top 20
        ) {
            Text(
                "Chọn font chữ",
                // iOS MeFontSheet: headlineSmall 20pt.
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Font từ Google Fonts — chọn để tải về và áp dụng. Font có dấu ✓ hỗ trợ tiếng Việt.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            M3ETextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Tìm font…",
            )
            Spacer(Modifier.height(12.dp)) // iOS VStack spacing 12
            when {
                loading -> {
                    Box(
                        Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator() }
                }
                fonts.isEmpty() -> {
                    Box(
                        Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Không tải được danh sách font.\nKiểm tra mạng rồi thử lại.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                else -> {
                    val shown = remember(query, fonts) {
                        if (query.isBlank()) fonts
                        else fonts.filter { it.family.contains(query, ignoreCase = true) }
                    }
                    LazyColumn(
                        Modifier.fillMaxWidth().heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(shown, key = { it.id }) { font ->
                            FontRow(
                                font = font,
                                selected = font.family == current,
                                onSelect = {
                                    vm.setFontFamily(font.family)
                                    onDismiss()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FontRow(font: GoogleFontInfo, selected: Boolean, onSelect: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
            .background(if (selected) cs.primaryContainer else cs.secondaryContainer)
            .pressMorph(pressedScale = 0.97f, onClick = onSelect)
            .padding(horizontal = M3ETokens.Spacing.Lg, vertical = M3ETokens.Spacing.Md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    font.family,
                    // Chuan hoa 18/11: ten hang -> SectionTitle 16/19,5
                    // (giu 16sp, chi LH 24 -> 19,5).
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = M3ETokens.Text.SectionTitle.fontSize,
                        lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                )
                if (font.supportsVietnamese) {
                    Spacer(Modifier.width(6.dp))
                    MsIcon(
                        Ms.check,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                "AaBbCcDd 0123456789",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
            )
        }
        if (selected) {
            MsIcon(
                Ms.check,
                contentDescription = null,
                tint = cs.primary, // iOS check primary
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// ---------- avatar ----------

/**
 * The doi avatar o tab Toi: preview tron + nut Doi / Go
 * (Go chi hien khi da co avatar upload). Khong co chu mo ta (2026-09-30).
 */
@Composable
private fun MeAvatarCard(
    userKey: String,
    avatar: UserAvatar?,
    onChange: () -> Unit,
    onRemove: (() -> Unit)?,
    onLogout: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp)) // iOS MeAvatarCard largeInner 26
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(horizontal = 14.dp, vertical = M3ETokens.Spacing.Md), // iOS MeAvatarCard padding 14/12
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatar(
            name = userKey,
            avatar = avatar,
            haAvatarUrl = null,
            onTap = {},
            size = 44.dp, // iOS MeAvatarCard: avatar 44pt
        )
        Spacer(Modifier.width(14.dp))
        // (2026-09-30, user: bo chu "Anh dai dien" — chi giu avatar + nut Doi/Go)
        Spacer(Modifier.weight(1f))
        // Nut Doi/Go: nen pill + pressMorph giong cum dieu hoa (2026-09-30).
        Box(
            Modifier
                .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .pressMorph(pressedScale = 0.88f, onClick = onChange)
                .padding(horizontal = 14.dp, vertical = 8.dp), // iOS pill 14/8
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Đổi",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        if (onRemove != null) {
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .pressMorph(pressedScale = 0.88f, onClick = onRemove)
                    .padding(horizontal = 14.dp, vertical = 8.dp), // iOS pill 14/8
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Gỡ",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
        // Nut Dang xuat: canh cum Doi/Go (2026-09-30).
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .pressMorph(pressedScale = 0.88f, onClick = onLogout)
                .padding(horizontal = 14.dp, vertical = 8.dp), // iOS pill 14/8
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Đăng xuất",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

// ---------- giao dien ----------

/**
 * Card chon che do hien thi: He thong / Sang / Toi.
 * Luu vao ThemeStore.darkMode (null = theo he thong).
 * Segment duy nhat EsubGroup nam truc tiep trong the — v117 iOS bo lop
 * nen boc quanh segmented (user 18:54), Android bo ca cum nut
 * neighbor-press flex-grow rieng.
 */
@Composable
private fun ThemeModeCard(mode: Boolean?, onSelect: (Boolean?) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(cs.surfaceContainerHighest)
            .padding(horizontal = M3ETokens.Spacing.Lg, vertical = M3ETokens.Spacing.Md),
    ) {
        Text("Chế độ hiển thị", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = cs.onSurface) // iOS titleMedium 16
        EsubGroup(
            items = meThemeModeLabels,
            selectedIndex = meThemeModeOptions.indexOf(mode),
            onSelect = { onSelect(meThemeModeOptions[it]) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )
    }
}

/**
 * Nhap ma hex + nut Ap dung: chon seed GAN NHAT trong 10 seed co san
 * (theme engine chi co 8 scheme hand-built, khong sinh scheme tu mau tuy y).
 * Dai mau chon nhanh = SeedRow 8 circle ben tren.
 */
@Composable
private fun CustomSeedRow(onApplyCustom: (Long) -> Unit) {
    val cs = MaterialTheme.colorScheme
    var hue by remember { androidx.compose.runtime.mutableFloatStateOf(20f) } // 0..360, iOS init 20
    var sat by remember { androidx.compose.runtime.mutableFloatStateOf(1f) } // 0..1
    var value by remember { androidx.compose.runtime.mutableFloatStateOf(1f) } // 0..1
    var feedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    // Mau hien tai tu HSV
    val currentColor = remember(hue, sat, value) {
        androidx.compose.ui.graphics.Color.hsv(hue, sat, value)
    }
    val hexString = remember(currentColor) {
        val c = currentColor
        "#%02X%02X%02X".format(
            (c.red * 255).toInt(),
            (c.green * 255).toInt(),
            (c.blue * 255).toInt(),
        )
    }
    val rgbString = remember(currentColor) {
        "${(currentColor.red * 255).toInt()}, " +
            "${(currentColor.green * 255).toInt()}, " +
            "${(currentColor.blue * 255).toInt()}"
    }
    val hsvString = remember(hue, sat, value) {
        "${hue.toInt()}°, ${(sat * 100).toInt()}%, ${(value * 100).toInt()}%"
    }

    var customOpen by remember { mutableStateOf(false) }
    // Chevron xoay smooth trong layer (ban cu nhay thang 0<->180).
    val customChev = animateFloatAsState(
        targetValue = if (customOpen) 180f else 0f,
        animationSpec = M3EMotion.smooth(),
        label = "customChev",
    )
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp), // iOS VStack spacing 8
    ) {
        // Header gap/mo iOS: nhan + preview 24 bo10 + HEX + chevron 20 xoay 180.
        Row(
            Modifier.fillMaxWidth()
                .pressMorph(pressedScale = 0.98f) { customOpen = !customOpen },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "MÀU TÙY CHỈNH",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurfaceVariant,
                letterSpacing = 0.4.sp,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(currentColor)
                    .border(1.dp, cs.outlineVariant, RoundedCornerShape(10.dp)),
            )
            Text(
                hexString,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
            MsIcon(
                Ms.expand_more, null,
                tint = cs.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = customChev.value },
            )
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = customOpen,
            enter = fadeIn(M3EMotion.smooth()) +
                expandVertically(animationSpec = M3EMotion.smooth()),
            exit = fadeOut(M3EMotion.smooth()) +
                shrinkVertically(animationSpec = M3EMotion.smooth()),
        ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Dai mau spectrum: hue slider cao 24 bo14 (iOS MeHueSlider).
        Box(Modifier.fillMaxWidth().height(24.dp)) {
            // Nen gradient cau vong
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = List(7) { i ->
                                androidx.compose.ui.graphics.Color.hsv(i * 60f, 1f, 1f)
                            } + listOf(androidx.compose.ui.graphics.Color.hsv(0f, 1f, 1f)),
                        ),
                    ),
            )
            // (2026-11-19, BOM 2026.11.01 / M3 1.5.0): Slider value-based
            // deprecated — chuyen sang SliderState (hue van la nguon that).
            val hueSliderState = androidx.compose.material3.rememberSliderState(
                value = hue,
                trackRange = 0f..360f,
            )
            hueSliderState.value = hue
            // Slider trong suot de keo
            androidx.compose.material3.Slider(
                state = hueSliderState,
                onValueChange = { hue = it },
                modifier = Modifier.matchParentSize(),
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = androidx.compose.ui.graphics.Color.White,
                    activeTrackColor = androidx.compose.ui.graphics.Color.Transparent,
                    inactiveTrackColor = androidx.compose.ui.graphics.Color.Transparent,
                ),
            )
        }
        // O mau 2D cao 84 bo14 (iOS MeSatValBox v109).
        androidx.compose.foundation.layout.BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.Transparent,
                            androidx.compose.ui.graphics.Color.Black,
                        ),
                    ),
                )
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        sat = (offset.x / size.width).coerceIn(0f, 1f)
                        value = (1f - offset.y / size.height).coerceIn(0f, 1f)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        sat = (change.position.x / size.width).coerceIn(0f, 1f)
                        value = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                        change.consume()
                    }
                },
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color.White,
                                androidx.compose.ui.graphics.Color.hsv(hue, 1f, 1f),
                            ),
                        ),
                    ),
            )
            // Thumb tron hien thi vi tri sat/value hien tai
            Box(
                Modifier
                    .offset(
                        x = maxWidth * sat - 9.dp,
                        y = maxHeight * (1f - value) - 9.dp,
                    )
                    .size(18.dp)
                    .border(
                        2.dp,
                        androidx.compose.ui.graphics.Color.White,
                        androidx.compose.foundation.shape.CircleShape,
                    ),
            )
        }
        // Slider cho saturation va brightness
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("S", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, modifier = Modifier.width(16.dp))
            // (2026-11-19, BOM 2026.11.01 / M3 1.5.0): Slider value-based
            // deprecated — chuyen sang SliderState. sat van la nguon that
            // (o mau 2D keo/thả cung doi sat, dong bo qua dong gan duoi).
            val satSliderState = androidx.compose.material3.rememberSliderState(
                value = sat,
                trackRange = 0f..1f,
            )
            satSliderState.value = sat
            androidx.compose.material3.Slider(
                state = satSliderState,
                onValueChange = { sat = it },
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = cs.primary,
                    activeTrackColor = cs.primary,
                    inactiveTrackColor = cs.surfaceContainerHigh,
                ),
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("V", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, modifier = Modifier.width(16.dp))
            // (2026-11-19, BOM 2026.11.01 / M3 1.5.0): Slider value-based
            // deprecated — chuyen sang SliderState. value van la nguon that
            // (o mau 2D keo/thả cung doi value, dong bo qua dong gan duoi).
            val valueSliderState = androidx.compose.material3.rememberSliderState(
                value = value,
                trackRange = 0f..1f,
            )
            valueSliderState.value = value
            androidx.compose.material3.Slider(
                state = valueSliderState,
                onValueChange = { value = it },
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = cs.primary,
                    activeTrackColor = cs.primary,
                    inactiveTrackColor = cs.surfaceContainerHigh,
                ),
                modifier = Modifier.weight(1f),
            )
        }
        // Hien thi HEX / RGB / HSV + preview
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(32.dp) // iOS preview 32
                    .clip(RoundedCornerShape(M3ETokens.Corner.XSmall))
                    .background(currentColor)
                    .border(M3ETokens.Border.Thin, cs.outlineVariant, RoundedCornerShape(M3ETokens.Corner.XSmall)),
            )
            Column(Modifier.weight(1f)) {
                Text("HEX $hexString", style = MaterialTheme.typography.bodySmall)
                Text("RGB $rgbString", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Text("HSV $hsvString", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            Box(
                Modifier
                    .height(36.dp) // iOS nut Ap dung cao 36
                    .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
                    .background(cs.primaryContainer)
                    .pressMorph(pressedScale = 0.92f) {
                        val c = currentColor
                        val argb = (0xFF000000L or
                            ((c.red * 255).toInt().toLong() shl 16) or
                            ((c.green * 255).toInt().toLong() shl 8) or
                            (c.blue * 255).toInt().toLong())
                        onApplyCustom(argb)
                        feedback = "Đã áp dụng màu tùy chỉnh $hexString" to false // iOS kem HEX
                    }
                    .padding(horizontal = 16.dp), // iOS pad ngang 16
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Áp dụng",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onPrimaryContainer,
                )
            }
        }
        feedback?.let { (msg, isError) ->
            Text(
                msg,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isError) cs.error else cs.primary,
                modifier = Modifier.padding(start = 4.dp), // iOS leading 4, khe 8 tu VStack
            )
        }
        }
        }
    }
}

/** Khoang cach RGB binh phuong — de tim seed gan nhat. */
private fun colorDistance(a: Color, b: Color): Float {
    val dr = a.red - b.red
    val dg = a.green - b.green
    val db = a.blue - b.blue
    return dr * dr + dg * dg + db * db
}

// (A-16) Khong map mau seed tay nua — dung primary cua scheme
// (colorSchemeFor(seed, dark).primary); doi primary o scheme thi dot
// mau tu doi theo, khong lech nhu map tay truoc day.

private val seedNames = mapOf(
    M3ESeed.Cam to "Cam Hume",
    M3ESeed.Green to "Xanh lá",
    M3ESeed.Blue to "Xanh dương",
    M3ESeed.Violet to "Tím",
    M3ESeed.Red to "Đỏ",
    M3ESeed.Pink to "Hồng",
    M3ESeed.Teal to "Ngọc",
    M3ESeed.Amber to "Vàng",
    M3ESeed.Lime to "Xanh nõn",
    M3ESeed.Indigo to "Chàm",
)

/**
 * SeedRow demo (.seeds): flex-wrap, gap 14px; seed 58px circle, press scale .86;
 * check hien opacity/scale spring .3s; ring ::after inset -7px border 2px mau seed.
 */
@OptIn(ExperimentalLayoutApi::class)
/** Hang mau chu dao: 2 hang x 5 mau (2026-09-30, user yeu cau) —
 *  moi hang la Row SpaceBetween de luon du 5 dot/hang, khong wrap lech.
 *  selected = null khi mau tuy chinh dang kich hoat (khong tick seed nao). */
@Composable
private fun SeedRow(selected: M3ESeed?, dark: Boolean, onSelect: (M3ESeed) -> Unit) {
    Column(
        // Nam trong card nen chi can khoang cach voi label phia tren
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp), // iOS MeSeedCard spacing 8
        verticalArrangement = Arrangement.spacedBy(6.dp), // iOS rows spacing 6
    ) {
        M3ESeed.entries.chunked(5).forEach { rowSeeds ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                rowSeeds.forEach { s ->
                    SeedDot(
                        seed = s,
                        selected = s == selected,
                        dark = dark,
                        onSelect = onSelect,
                    )
                }
            }
        }
    }
}

@Composable
private fun SeedDot(
    seed: M3ESeed,
    selected: Boolean,
    dark: Boolean,
    onSelect: (M3ESeed) -> Unit,
) {
    // (A-16) Mau dot = primary cua scheme theo dark/light hien tai.
    val color = colorSchemeFor(seed, dark).primary
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // State (khong delegate): doc trong graphicsLayer tung dot/check.
    // Snappy vat ly: cham/chon lien tuc dao chieu giu van toc, tween
    // 300 restart du thoi gian moi lan.
    val scale = animateFloatAsState(
        if (pressed) 0.86f else 1f,
        M3EMotion.snappy(),
        label = "seedScale",
    )
    val checkAlpha = animateFloatAsState(
        if (selected) 1f else 0f,
        M3EMotion.snappy(),
        label = "seedCheckAlpha",
    )
    val checkScale = animateFloatAsState(
        if (selected) 1f else 0.5f,
        M3EMotion.snappy(),
        label = "seedCheckScale",
    )
    // ring ::after: inset -7px => khung ngoai 72dp, border 2px mau seed
    Box(
        Modifier
            .size(44.dp) // iOS SeedDot: khung cham 44, dot ve 36 (v109)
            .then(
                if (selected) Modifier.border(M3ETokens.Border.Medium, color, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(CircleShape)
                .background(color)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = { onSelect(seed) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            MsIcon(
                M3EIcons.Check,
                contentDescription = seedNames[seed],
                tint = Color.White,
                modifier = Modifier
                    .size(18.dp) // glyph/disc = 18/36 = 0.5
                    .graphicsLayer {
                        scaleX = checkScale.value
                        scaleY = checkScale.value
                        alpha = checkAlpha.value
                    },
            )
        }
    }
}

/**
 * Card mo Quan ly phong & thiet bi (port iOS RoomManagementView).
 */
@Composable
private fun RoomManagementCard(onOpen: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    // iOS rooms section: HStack spacing 12, icon khung 24, text
    // bodyMedium semibold, chevron phai, padding 16/12, bo 20 glass
    // (Android tonal surfaceContainerHighest).
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cs.surfaceContainerHighest)
            .pressMorph(pressedScale = 0.97f, onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.width(24.dp),
        ) {
            MsIcon(
                com.smarthome.hume.core.ui.components.Ms.home,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            "Quản lý phòng & thiết bị",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = cs.onSurface,
            modifier = Modifier.weight(1f),
        )
        MsIcon(
            com.smarthome.hume.core.ui.components.Ms.chevron_right,
            contentDescription = null,
            tint = cs.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Thong tin sua the muc Ho so (iOS M3EMeView customizeInfo). */
private fun meCustomizeInfo(
    section: String,
): com.smarthome.hume.core.ui.components.CardCustomizeInfo {
    val (name, iconKey) = when (section) {
        "avatar" -> "Ảnh đại diện" to "house"
        "ai" -> "Trí tuệ nhân tạo" to "sparkles"
        "camera" -> "Camera" to "house"
        "rooms" -> "Phòng & thiết bị" to "house"
        "theme" -> "Chế độ hiển thị" to "sun"
        "seed" -> "Màu chủ đạo" to "sun"
        "custom" -> "Màu tùy chỉnh" to "sun"
        "wallpaper" -> "Hình nền" to "house"
        "font" -> "Font chữ" to "house"
        else -> section to "house"
    }
    return com.smarthome.hume.core.ui.components.CardCustomizeInfo(
        name = name, iconKey = iconKey, kind = "section",
    )
}
