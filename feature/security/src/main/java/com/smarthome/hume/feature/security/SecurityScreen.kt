package com.smarthome.hume.feature.security

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.components.borderBeam
import com.smarthome.hume.core.ui.components.cardLongPressMenu

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import com.smarthome.hume.core.ui.components.Ms
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.smarthome.hume.core.model.HomeEntity
import com.smarthome.hume.core.model.RecordingUi
import com.smarthome.hume.core.model.SensorKind
import com.smarthome.hume.core.model.SensorUi
import com.smarthome.hume.core.ui.components.AddCardTile
import com.smarthome.hume.core.ui.components.AddedCard
import com.smarthome.hume.core.ui.components.AddedCardTile
import com.smarthome.hume.core.ui.components.CardDeleteBadge
import com.smarthome.hume.core.ui.components.EditableSectionTitle
import com.smarthome.hume.core.ui.components.PageEditState
import com.smarthome.hume.core.ui.components.PageEditTarget
import com.smarthome.hume.core.ui.components.PageTitleOptions
import com.smarthome.hume.core.ui.components.defaultTemplateId
import com.smarthome.hume.core.ui.components.isCompactTemplate
import com.smarthome.hume.core.ui.components.isMinimalTemplate
import com.smarthome.hume.core.ui.components.templateLayout
import com.smarthome.hume.core.ui.components.knownEntityIdsForKind
import com.smarthome.hume.core.ui.components.saveCardTemplate
import com.smarthome.hume.core.ui.components.unhideAllCards
import com.smarthome.hume.core.ui.components.CardEditField
import com.smarthome.hume.core.ui.components.CardEditSheetHost
import com.smarthome.hume.core.ui.components.TemplateLibraryHost
import com.smarthome.hume.core.ui.components.addAddedCard
import com.smarthome.hume.core.ui.components.addedCardsOf
import com.smarthome.hume.core.ui.components.cardOverrideOf
import com.smarthome.hume.core.ui.components.clearCardOverride
import com.smarthome.hume.core.ui.components.entityIdOrEmpty
import com.smarthome.hume.core.ui.components.hideCard
import com.smarthome.hume.core.ui.components.iconKeyOrEmpty
import com.smarthome.hume.core.ui.components.removeAddedCard
import com.smarthome.hume.core.ui.components.saveCardEdit
import com.smarthome.hume.core.ui.components.sensorCardIconKeys
import com.smarthome.hume.core.ui.components.updateAddedCard
import java.util.UUID
import java.util.Locale
import com.smarthome.hume.core.ui.camera.CameraFeedCard
import com.smarthome.hume.core.ui.components.EsubGroup
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.M3EHeaderFade
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.M3ESectionHeader
import com.smarthome.hume.core.ui.components.m3ePageBottomPadding
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.components.riseIn
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.components.MarqueeText
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.theme.M3ETokens
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Tab An ninh — port 1:1 demo v4 rev12 (#page-security):
 * chon camera, feed Frigate (khoa/mo), clip gan day,
 * grid Cua/Chuyen dong/Moi truong.
 */

@Composable
fun SecurityScreen(
    vm: SecurityViewModel = viewModel(),
    onDownloadClip: ((RecordingUi) -> Unit)? = null,
    onShareClip: ((RecordingUi) -> Unit)? = null,
) {
    // Khong collect state o dinh: moi muc tu collect slice cua minh
    // o la (camera/recordings/tung luoi cam bien/overlay). Truoc day
    // collect ca SecurityUiState + ca map entityStates toan nha o
    // day nen entity nao tick cung recompose ca man hinh.
    val haptic = rememberHaptic()
    val cs = MaterialTheme.colorScheme

    Box(Modifier.fillMaxSize()) {
        // Full-bleed tran duoi status bar trong suot (2026-09-30): khong
        // statusBarsPadding o modifier; inset status bar la Spacer dau tien
        // de scroll lien mach (nhu tab Nha).
        val statusBarTop =
            WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp) // iOS M3ESecurityView margin ngang 16 (khong phai PageMargin 18)
                .m3ePageBottomPadding(),
        ) {
            // (N-06) Chua dung chieu cao pill title co dinh 66dp nhu iOS
            // (M3ESecurityView.swift: padding top 66 = top 8 + pill ~50
            // + gap 8); pill that nam o lop co dinh ben duoi.
            Spacer(Modifier.height(statusBarTop + 66.dp))

            SecurityCameraSection(
                vm = vm,
                haptic = haptic,
                onDownloadClip = onDownloadClip,
                onShareClip = onShareClip,
            )

            // Sensor grids: moi luoi collect slice cam bien cua minh
            // + slice entity (rebind/the them) ben trong SensorGrid.
            SensorGrid(
                vm = vm,
                title = "Cửa", delayMs = 500,
                sensorsFlow = vm.doorSensors, surfaceKey = "security_door",
            )
            SensorGrid(
                vm = vm,
                title = "Chuyển động", delayMs = 520,
                sensorsFlow = vm.motionSensors, surfaceKey = "security_motion",
            )
            SensorGrid(
                vm = vm,
                title = "Môi trường", delayMs = 540,
                sensorsFlow = vm.envSensors, surfaceKey = "security_env",
            )
        }

        // (N-06) Fade gradient + pill title co dinh (port iOS
        // M3ESecurityView.swift:69 + header co dinh): chi pill title co
        // dinh, noi dung cuon ben duoi tan dan qua lop fade.
        M3EHeaderFade(
            color = LocalHumeExtraColors.current.pageBackground,
            height = statusBarTop + 66.dp,
            modifier = Modifier.align(Alignment.TopStart),
        )
        // Header: chi title duoc boc nen (subtitle de ngoai, khong nen)
        Box(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp) // iOS M3ESecurityView margin ngang 16 (khong phai PageMargin 18)
                .padding(top = statusBarTop + 8.dp),
        ) {
            PageTitleOptions(target = PageEditTarget.security) { pageTitle ->
            Box(
                Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(cs.primaryContainer)
                    .padding(horizontal = M3ETokens.Spacing.Xl, vertical = M3ETokens.Spacing.Md)
                    .riseIn(0),
            ) {
                Text(
                    pageTitle,
                    color = cs.onPrimaryContainer,
                    // Chuan hoa 18/11: title trang -> PageTitle 20/24,4
                    // (giu 20sp, chi LH 28 -> 24,4).
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = M3ETokens.Text.PageTitle.fontSize,
                        lineHeight = M3ETokens.Text.PageTitle.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                )
            }
            }
        }

        // Clip viewer + live player: host la tu collect, chi
        // recompose khi mo/dong overlay.
        ClipOverlayHost(
            vm = vm,
            onDownloadClip = onDownloadClip,
            onShareClip = onShareClip,
        )
        LivePlayerHost(vm = vm)
    }
}

/**
 * Muc camera: collect cameras + selectedCam o la. Danh sach camera
 * gan nhu tinh (distinct trong ViewModel) nen tick cam bien/entity
 * khong recompose picker + the camera; recordings tach rieng o
 * [RecordingsSection] de tick tai clip khong keo picker/camera.
 */
@Composable
private fun SecurityCameraSection(
    vm: SecurityViewModel,
    haptic: () -> Unit,
    onDownloadClip: ((RecordingUi) -> Unit)?,
    onShareClip: ((RecordingUi) -> Unit)?,
) {
    val cameras by vm.cameras.collectAsState()
    val selectedCam by vm.selectedCam.collectAsState()
    if (cameras.isEmpty()) return
    // Camera picker (demo .esub: margin-bottom 14px; rise .42s)
    // Hien icon thay chu vi khong du chieu dai
    // remember theo cameras: map moi lan recompose tao List moi
    // (unstable) lam EsubGroup khong skip duoc.
    val pickerItems = remember(cameras) { cameras.map { it.name } }
    val pickerIcons = remember(cameras) {
        cameras.map { cam ->
            M3EIcons.room(when (cam.key) {
                "living" -> "sofa"
                "kitchen" -> "kitchen"
                "outdoor" -> "home"
                "server" -> "sparkles"
                "bedroom" -> "bed"
                "spareroom" -> "archive"
                else -> "home"
            })
        }
    }
    EsubGroup(
        items = pickerItems,
        icons = pickerIcons,
        selectedIndex = selectedCam,
        // Rung tick khi doi camera do EsubGroup tu lam.
        onSelect = { vm.selectCamera(it) },
        modifier = Modifier
            .fillMaxWidth()
            .riseIn(420),
    )
    // iOS camera cluster spacing 12 (picker->feed, feed->Video).
    Spacer(Modifier.height(12.dp))
    val cam = cameras.getOrNull(selectedCam) ?: return
    CameraCard(vm = vm, camKey = cam.key, camName = cam.name)
    Spacer(Modifier.height(12.dp))
    RecordingsSection(
        vm = vm,
        haptic = haptic,
        onDownloadClip = onDownloadClip,
        onShareClip = onShareClip,
    )
    Spacer(Modifier.height(4.dp))
}

/**
 * Muc Video: collect slice recordings cua camera dang chon o la
 * (danh sach clip, dang tai, loi, clip dang tai don le).
 */
@Composable
private fun RecordingsSection(
    vm: SecurityViewModel,
    haptic: () -> Unit,
    onDownloadClip: ((RecordingUi) -> Unit)?,
    onShareClip: ((RecordingUi) -> Unit)?,
) {
    val cs = MaterialTheme.colorScheme
    val recordings by vm.selectedRecordings.collectAsState()
    val downloading by vm.selectedCamDownloading.collectAsState()
    val recErr by vm.selectedRecordingError.collectAsState()
    val downloadingClips by vm.downloadingClips.collectAsState()
    // Recent recordings (rise .46s / .48s)
    M3ESectionHeader(
        title = "Video",
        action = "Tải video",
        delayMs = 460,
        onAction = {
            haptic()
            vm.refreshRecordings()
        },
        actionLoading = downloading,
    )
    // Loi tai recordings (port iOS lastError, #17)
    val recErrText = recErr
    if (recErrText != null && recordings.isEmpty()) {
        Text(
            recErrText,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = M3ETokens.Spacing.Xs, vertical = M3ETokens.Spacing.Xs),
        )
    }
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        // demo .reclist: padding 2px 2px 6px
        contentPadding = PaddingValues(start = M3ETokens.Spacing.Xxs, end = M3ETokens.Spacing.Xxs, top = M3ETokens.Spacing.Xxs, bottom = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .riseIn(480),
    ) {
        items(recordings, key = { it.id }) { rec ->
            // remember theo rec: lambda moi lan recompose lam moi
            // RecCard khong skip duoc khi 1 clip doi trang thai tai.
            // Khoa theo ca rec (clipPath doi sau khi tai xong phai
            // dung ban moi, khong bam nham ban cu chua co file).
            val onClick = remember(rec) {
                { vm.onRecCardClick(rec); haptic() }
            }
            val onDownload = remember(rec, onDownloadClip) {
                onDownloadClip?.let { cb -> { cb(rec) } }
            }
            val onShare = remember(rec, onShareClip) {
                onShareClip?.let { cb -> { cb(rec) } }
            }
            RecCard(
                rec = rec,
                // #15: co file → phat ngay; chua co → tai roi tu phat
                onClick = onClick,
                downloading = downloadingClips.contains(rec.id),
                onDownload = onDownload,
                // #16: nut share tren thumbnail (port iOS)
                onShare = onShare,
            )
        }
    }
}

/** Host clip viewer: collect clip o la. */
@Composable
private fun ClipOverlayHost(
    vm: SecurityViewModel,
    onDownloadClip: ((RecordingUi) -> Unit)?,
    onShareClip: ((RecordingUi) -> Unit)?,
) {
    val clip by vm.clip.collectAsState()
    // Clip viewer — Dialog full-screen: phu ca navbar (demo .clipov position:fixed z-index:200)
    clip?.let { c ->
        ClipOverlay(
            clip = c,
            onClose = vm::closeClip,
            onDownload = onDownloadClip?.let { { it(c) } },
            onShare = onShareClip?.let { { it(c) } },
        )
    }
}

/** Host live player: collect livePlayer o la. */
@Composable
private fun LivePlayerHost(vm: SecurityViewModel) {
    val livePlayer by vm.livePlayer.collectAsState()
    // Fullscreen HLS live player — port iOS LiveNativePlayer (#13).
    livePlayer?.let { (camKey, camName) ->
        vm.hlsUrl(camKey)?.let { hls ->
            LivePlayerOverlay(
                hlsUrl = hls,
                camName = camName,
                onClose = vm::closeLivePlayer,
            )
        }
    }
}

// ---------- camera ----------

@Composable
private fun CameraCard(vm: SecurityViewModel, camKey: String, camName: String) {
    val unlocked by vm.unlocked.collectAsState()
    // Menu an giu yen 2s cho the camera (truoc day khong co menu;
    // iOS cum camera cung ngoai luoi): Sua ten (ap len badge ten),
    // Doi mau camera Chuan/Gon, Them the cam bien, Sua trang, Xoa
    // (an the, khoi phuc o che do sua trang).
    val context = androidx.compose.ui.platform.LocalContext.current
    val surface = "security_camera"
    var version by remember { mutableIntStateOf(0) }
    var menuAnchor by remember {
        mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    }
    var showEdit by remember { mutableStateOf(false) }
    var showLibrary by remember { mutableStateOf(false) }
    var showAddLibrary by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    val override = remember(version, camKey) {
        cardOverrideOf(context, surface, camKey)
    }
    val shownName = override?.name ?: camName
    if (override?.hidden == true) {
        if (PageEditState.isEditing("security_door")) {
            AddCardTile(
                label = "Khôi phục thẻ camera",
                onClick = {
                    unhideAllCards(context, surface, listOf(camKey))
                    version++
                },
            )
        }
        return
    }
    Box(
        Modifier
            .riseIn(440)
            .then(
                if (override?.templateId.isCompactTemplate()) {
                    Modifier.padding(horizontal = 24.dp)
                } else {
                    Modifier
                },
            )

                .cardLongPressMenu { rect -> menuAnchor = rect },
    ) {
        CameraFeedCard(
            camKey = camKey,
            camName = shownName,
            snapshotUrl = vm.snapshotUrl(camKey),
            unlocked = unlocked,
            onUnlock = { vm.unlock() },
            mjpegUrl = vm.mjpegUrl(camKey),
            hlsUrl = vm.hlsUrl(camKey),
            onFullscreen = { vm.openLivePlayer(camKey, shownName) },
        )
    }
    menuAnchor?.let { anchor ->
        com.smarthome.hume.core.ui.components.CardEditMenu(
            anchor = anchor,
            onDismiss = { menuAnchor = null },
            onEdit = { showEdit = true },
            onChangeTemplate = { showLibrary = true },
            onAdd = { showAddLibrary = true },
            onPageEdit = { PageEditState.enterSurface("security_door") },
            onDelete = { showDelete = true },
        )
    }
    if (showEdit) {
        CardEditSheetHost(
            title = "Sửa thẻ camera",
            initialName = shownName,
            initialIconKey = override?.iconKey ?: "house",
            fields = emptyList(),
            iconKeys = com.smarthome.hume.core.ui.components
                .cameraCardIconKeys,
            onDismiss = { showEdit = false },
            onSave = { name, iconKey, bindings ->
                com.smarthome.hume.core.ui.components.saveCardEdit(
                    context, surface, camKey, name, iconKey, bindings,
                )
                version++
                showEdit = false
            },
            onRestore = {
                com.smarthome.hume.core.ui.components.clearCardOverride(
                    context, surface, camKey,
                )
                version++
                showEdit = false
            },
            onChangeTemplate = {
                showEdit = false
                showLibrary = true
            },
        )
    }
    if (showLibrary) {
        TemplateLibraryHost(
            kind = "camera",
            onDismiss = { showLibrary = false },
            currentTemplateId = override?.templateId
                ?: defaultTemplateId("camera"),
            onPick = { templateId ->
                saveCardTemplate(context, surface, camKey, templateId)
                version++
                showLibrary = false
            },
            preview = { templateId ->
                Box(
                    Modifier.then(
                        if (templateId.isCompactTemplate()) {
                            Modifier.padding(horizontal = 24.dp)
                        } else {
                            Modifier
                        },
                    ),
                ) {
                    CameraFeedCard(
                        camKey = camKey,
                        camName = shownName,
                        snapshotUrl = vm.snapshotUrl(camKey),
                        unlocked = false,
                        onUnlock = {},
                    )
                }
            },
        )
    }
    if (showAddLibrary) {
        TemplateLibraryHost(
            kind = "sensor",
            onDismiss = { showAddLibrary = false },
            onPick = { templateId ->
                addAddedCard(
                    context, "security_door",
                    AddedCard(
                        id = java.util.UUID.randomUUID().toString(),
                        templateId = templateId,
                        name = "Cảm biến mới",
                        iconKey = "motion",
                        entityId = "",
                    ),
                )
                PageEditState.bumpAdded()
                showAddLibrary = false
            },
            preview = { templateId ->
                SensorCard(
                    s = SensorUi(
                        entityId = "binary_sensor.sample",
                        name = "Cảm biến mẫu",
                        iconKey = "motion",
                        kind = SensorKind.Motion,
                        isOn = true,
                        lastChange = "Vừa xong",
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    templateId = templateId,
                )
            },
        )
    }
    if (showDelete) {
        com.smarthome.hume.core.ui.components.CardDeleteConfirm(
            onDismiss = { showDelete = false },
            onConfirm = {
                com.smarthome.hume.core.ui.components.hideCard(
                    context, surface, camKey,
                )
                version++
            },
        )
    }
}

// ---------- recordings ----------

@Composable
private fun RecCard(
    rec: RecordingUi,
    onClick: () -> Unit,
    onDownload: (() -> Unit)? = null,
    /** Dang tai don le — hien spinner tren thumbnail (port iOS downloadingClips, #15). */
    downloading: Boolean = false,
    /** Nut share tren thumbnail (port iOS shareClip, #16). */
    onShare: (() -> Unit)? = null,
) {
    Column(
        Modifier
            .width(132.dp)
            .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest) // iOS M3ERecCard: surfaceContainerHighest (extra.surfaceHighest fallback ve Cam = nau, sai khi seed Indigo)
            .pressMorph(pressedScale = 0.94f, onClick = onClick) // demo .rec:active scale(.94)
            .padding(M3ETokens.Spacing.Sm),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(150f / 86f)
                .clip(RoundedCornerShape(14.dp)) // iOS RecCard thumb bo 14 (demo cu 13)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF33414F), Color(0xFF1C2530)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Thumbnail that tu file local (port iOS M3ERecCard thumb);
            // chua co thi giu gradient + icon play.
            val thumbFile = rec.thumbPath?.let { File(it) }?.takeIf { it.exists() }
            if (thumbFile != null) {
                AsyncImage(
                    model = thumbFile,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // play_circle 34 (hero overlay) trang dac LUON hien ke ca co
                // thumb (tru dang tai thi spinner thay cho).
                if (!downloading) {
                    MsIcon(
                        M3EIcons.PlayCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            } else {
                MsIcon(
                    M3EIcons.PlayCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp),
                )
            }
            // Dang tai don le: spinner tren thumbnail (port iOS, #15)
            if (downloading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp),
                )
            }
            // Nut goc phai tren thumbnail (port iOS, #16):
            // co clip → nut share; chua co → badge download (bam the de tai).
            val clipReady = rec.clipPath?.let { File(it) }?.takeIf { it.exists() } != null
            if (onShare != null && clipReady && !downloading) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp) // disc 32 -> glyph 16
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(onClick = onShare),
                    contentAlignment = Alignment.Center,
                ) {
                    MsIcon(
                        M3EIcons.Share,
                        contentDescription = "Chia sẻ",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else if (!clipReady && !downloading) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp) // disc 32 -> glyph 16
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center,
                ) {
                    MsIcon(
                        M3EIcons.Download,
                        contentDescription = "Bấm để tải",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Text(
            "${rec.timeLabel} · ${rec.dateLabel}",
            // iOS labelSmall 12pt (StatLabel), khong phai 11.
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = M3ETokens.Text.StatLabel.fontSize,
                lineHeight = M3ETokens.Text.StatLabel.lineHeight,
            ),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 7.dp),
        )
    }
}

// ---------- sensors ----------

/**
 * Phan entity tho ma luoi cam bien that su hien: trang thai on/off,
 * state tho, gia tri so, phut tu luc doi. Chieu (project) truoc
 * distinct de tick attributes/lastUpdated khong keo recompose.
 * minutesAgo tinh lai trong map moi emission nen dong "X phut
 * truoc" van cap nhat khi qua moc phut nhu truoc.
 */
private data class EntitySlice(
    val isOn: Boolean,
    val state: String,
    val numericState: Double?,
    val minutesAgo: Int?,
)

private fun sliceEntities(
    states: Map<String, HomeEntity>,
    ids: Set<String>,
): Map<String, EntitySlice> = ids.mapNotNull { id ->
    states[id]?.let { e ->
        id to EntitySlice(
            isOn = e.isOn,
            state = e.state,
            numericState = e.numericState,
            minutesAgo = e.minutesAgo(),
        )
    }
}.toMap()

/** Item luoi cam bien: the that hoac the nguoi dung them. */
private data class SensorGridItem(
    val key: String,
    val sensor: SensorUi?,
    val added: AddedCard?,
)

@Composable
private fun SensorGrid(
    vm: SecurityViewModel,
    title: String,
    delayMs: Int,
    sensorsFlow: StateFlow<List<SensorUi>>,
    surfaceKey: String,
) {
    // Collect slice cam bien cua rieng luoi nay o la: tick cua luoi
    // khac / camera / entity la khong recompose luoi nay.
    val sensors by sensorsFlow.collectAsState()
    // v111: keo-tha + mat do 2/3/4 nhu the phong. Persist RIENG tung
    // luoi (iOS security.door/motion/env): truoc day 3 luoi chung
    // "security_sensors" ghi de thu tu/mat do cua nhau.
    // Dot 3: an giu yen mo form sua (ten/icon/entity), xoa = hidden,
    // khoi phuc ca luoi, them the qua thu vien mau cam bien.
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    var editKey by remember { mutableStateOf<String?>(null) }
    var showLibrary by remember { mutableStateOf(false) }
    var templateTargetKey by remember { mutableStateOf<String?>(null) }
    var editLocal by remember { mutableStateOf(false) }
    var menuKey by remember { mutableStateOf<String?>(null) }
    var menuAnchor by remember {
        mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    }
    var deleteKey by remember { mutableStateOf<String?>(null) }
    // v118: vao sua tu title trang An ninh thi ca 3 luoi cung sua;
    // hang +/Xong chi hien o luoi header (security_door) hoac luoi
    // vao sua tu title muc cua minh.
    val pageEditing = PageEditState.isEditing(surfaceKey)
    val editMode = editLocal || pageEditing
    val showControls = editLocal
    val v = version
    // Khoa override theo entityId: sensors doi moi tick trang thai
    // cam bien, khoa theo ca list thi doc lai override (prefs+parse)
    // cho moi the moi tick.
    val sensorIds = remember(sensors) { sensors.map { it.entityId } }
    val overrides = remember(v, sensorIds) {
        sensorIds.associate {
            it to cardOverrideOf(context, surfaceKey, it)
        }
    }
    val added = remember(
        v, surfaceKey, PageEditState.addedVersion,
    ) { addedCardsOf(context, surfaceKey) }

    // Slice entity tho: luoi chi can entity bi rebind (override) va
    // entity cua the them. Map ca nha tick lien tuc nhung slice chi
    // emit khi dung cac entity nay doi (isOn/state/so/phut truoc);
    // danh sach entityId cho form sua collect rieng khi form mo.
    val neededIds = remember(overrides, added) {
        buildSet {
            overrides.values.forEach { o ->
                o?.entityBindings?.get("main")
                    ?.takeIf { it.isNotBlank() }?.let(::add)
            }
            added.forEach { card ->
                card.entityIdOrEmpty.takeIf { it.isNotBlank() }?.let(::add)
            }
        }
    }
    val entitySliceFlow = remember(vm.rawEntityStates, neededIds) {
        vm.rawEntityStates
            .map { sliceEntities(it, neededIds) }
            .distinctUntilChanged()
    }
    val entityStates by entitySliceFlow.collectAsState(
        initial = remember(neededIds) {
            sliceEntities(vm.rawEntityStates.value, neededIds)
        },
    )

    fun effective(s: SensorUi): SensorUi {
        val o = overrides[s.entityId] ?: return s
        val boundId = o.entityBindings["main"]?.takeIf { it.isNotBlank() }
        val bound = boundId?.let { entityStates[it] }
        return s.copy(
            name = o.name ?: s.name,
            iconKey = o.iconKey ?: s.iconKey,
            // Rebind: trang thai theo entity moi (on/off); thoi gian
            // doi gan nhat lay tu entity moi neu tinh duoc.
            isOn = bound?.isOn ?: s.isOn,
            lastChange = bound?.minutesAgo?.let { mins ->
                when {
                    mins < 1 -> "Vừa xong"
                    mins < 60 -> "$mins phút trước"
                    mins < 1440 -> "${mins / 60} giờ trước"
                    else -> "${mins / 1440} ngày trước"
                }
            } ?: s.lastChange,
        )
    }

    // An giu title muc -> che do sua trang muc nay (badge tru rung,
    // nut +, Xong, doi ten title persist).
    EditableSectionTitle(
        defaultTitle = title,
        surface = surfaceKey,
        editMode = editMode,
        showControls = showControls,
        onEnterEditMode = { editLocal = true },
        onAdd = {
            templateTargetKey = null
            showLibrary = true
        },
        onDone = {
            editLocal = false
            PageEditState.exit(surfaceKey)
        },
        onRestore = {
            unhideAllCards(context, surfaceKey, sensors.map { it.entityId })
            version++
        },
        delayMs = delayMs,
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // remember: buildList moi lan recompose tao List moi
        // (unstable) lam DragCardGrid khong skip duoc.
        val items = remember(sensors, overrides, added) {
            buildList {
                sensors
                    .filter { overrides[it.entityId]?.hidden != true }
                    .forEach { add(SensorGridItem(it.entityId, it, null)) }
                added.forEach { add(SensorGridItem("added:${it.id}", null, it)) }
            }
        }
        com.smarthome.hume.core.ui.components.DragCardGrid(
            items = items,
            surfaceKey = surfaceKey,
            keyOf = { it.key },
            onCardEditMenuAnchored = { key, rect ->
                menuKey = key
                menuAnchor = rect
            },
        ) { item ->
          Box {
            val s = item.sensor
            if (s != null) {
                // Nho theo override + entity rebind cua the nay:
                // tick slice la khong copy SensorUi moi cho moi the.
                val sensorOverride = overrides[s.entityId]
                val boundSlice = sensorOverride?.entityBindings
                    ?.get("main")?.let { entityStates[it] }
                val effSensor = remember(s, sensorOverride, boundSlice) {
                    effective(s)
                }
                SensorCard(
                    effSensor, Modifier.fillMaxWidth(),
                    templateId = sensorOverride?.templateId,
                )
            } else if (item.added != null) {
                val card = item.added
                val entity = entityStates[card.entityIdOrEmpty]
                AddedCardTile(
                    card = card,
                    stateText = when {
                        card.entityIdOrEmpty.isBlank() -> "Chưa gắn entity"
                        entity == null -> card.entityIdOrEmpty
                        entity.numericState != null ->
                            "%.1f".format(Locale.US, entity.numericState)
                        else -> entity.state
                    },
                    isOn = entity?.isOn == true,
                    onToggle = null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (editMode) {
                CardDeleteBadge(
                    onClick = {
                        if (item.added != null) {
                            removeAddedCard(context, surfaceKey, item.added.id)
                        } else {
                            hideCard(context, surfaceKey, item.key)
                        }
                        version++
                    },
                    modifier = Modifier.align(Alignment.TopEnd),
                )
            }
          }
        }
        if (editMode) {
            AddCardTile(
                label = "Thêm thẻ cảm biến",
                onClick = {
                    templateTargetKey = null
                    showLibrary = true
                },
            )
        }
    }
    menuKey?.let { key ->
        com.smarthome.hume.core.ui.components.CardEditMenu(
            anchor = menuAnchor,
            onDismiss = { menuKey = null },
            onEdit = { editKey = key },
            onChangeTemplate = {
                templateTargetKey = key
                showLibrary = true
            },
            onAdd = {
                templateTargetKey = null
                showLibrary = true
            },
            onPageEdit = { PageEditState.enterSurface(surfaceKey) },
            onDelete = { deleteKey = key },
        )
    }
    deleteKey?.let { key ->
        com.smarthome.hume.core.ui.components.CardDeleteConfirm(
            onDismiss = { deleteKey = null },
            onConfirm = {
                val addedCard = added.firstOrNull { "added:${it.id}" == key }
                if (addedCard != null) {
                    removeAddedCard(context, surfaceKey, addedCard.id)
                } else {
                    hideCard(context, surfaceKey, key)
                }
                version++
            },
        )
    }
    // Form sua cam bien / the them.
    editKey?.let { key ->
        // Danh sach entityId cho picker: chi collect khi form mo,
        // distinct theo tap khoa (tick gia tri khong emit lai).
        val knownIds by remember(vm.rawEntityStates) {
            vm.rawEntityStates
                .map { it.keys.toList() }
                .distinctUntilChanged()
        }.collectAsState(
            initial = remember { vm.rawEntityStates.value.keys.toList() },
        )
        val sensor = sensors.firstOrNull { it.entityId == key }
        val addedCard = added.firstOrNull { "added:${it.id}" == key }
        when {
            sensor != null -> {
                val o = overrides[sensor.entityId]
                val eff = effective(sensor)
                CardEditSheetHost(
                    title = "Sửa thẻ cảm biến",
                    initialName = o?.name ?: sensor.name,
                    initialIconKey = o?.iconKey ?: sensor.iconKey,
                    fields = listOf(
                        CardEditField(
                            key = "main",
                            label = "Entity cảm biến",
                            entityId = o?.entityBindings?.get("main")
                                ?: sensor.entityId,
                            valueText = buildString {
                                append(
                                    when (sensor.kind) {
                                        SensorKind.Door ->
                                            if (eff.isOn) "Đang mở" else "Đang đóng"
                                        SensorKind.Motion ->
                                            if (eff.isOn) "Có chuyển động"
                                            else "Yên tĩnh"
                                        else ->
                                            if (eff.isOn) "Báo động" else "An toàn"
                                    },
                                )
                                if (eff.lastChange.isNotBlank()) {
                                    append(" · ").append(eff.lastChange)
                                }
                            },
                            knownEntities = knownEntityIdsForKind(
                                knownIds, "sensor",
                                o?.entityBindings?.get("main")
                                    ?: sensor.entityId,
                            ),
                        ),
                    ),
                    iconKeys = sensorCardIconKeys,
                    onDismiss = { editKey = null },
                    onSave = { name, iconKey, bindings ->
                        saveCardEdit(
                            context, surfaceKey, sensor.entityId,
                            name, iconKey, bindings,
                        )
                        version++
                        editKey = null
                    },
                    onDelete = {
                        hideCard(context, surfaceKey, sensor.entityId)
                        version++
                        editKey = null
                    },
                    onRestore = {
                        clearCardOverride(context, surfaceKey, sensor.entityId)
                        version++
                        editKey = null
                    },
                    onChangeTemplate = {
                        editKey = null
                        templateTargetKey = sensor.entityId
                        showLibrary = true
                    },
                )
            }
            addedCard != null -> {
                CardEditSheetHost(
                    title = "Sửa thẻ đã thêm",
                    initialName = addedCard.name,
                    initialIconKey = addedCard.iconKeyOrEmpty,
                    fields = listOf(
                        CardEditField(
                            key = "main",
                            label = "Entity ID",
                            entityId = addedCard.entityIdOrEmpty,
                            valueText = entityStates[addedCard.entityIdOrEmpty]
                                ?.state ?: "—",
                            knownEntities = knownEntityIdsForKind(
                                knownIds, "sensor",
                                addedCard.entityIdOrEmpty,
                            ),
                        ),
                    ),
                    iconKeys = sensorCardIconKeys,
                    onDismiss = { editKey = null },
                    onSave = { name, iconKey, bindings ->
                        updateAddedCard(
                            context, surfaceKey,
                            addedCard.copy(
                                name = name.trim().ifEmpty { addedCard.name },
                                iconKey = iconKey.trim()
                                    .ifEmpty { addedCard.iconKeyOrEmpty },
                                entityId = bindings["main"]?.trim() ?: "",
                            ),
                        )
                        version++
                        editKey = null
                    },
                    onDelete = {
                        removeAddedCard(context, surfaceKey, addedCard.id)
                        version++
                        editKey = null
                    },
                    onChangeTemplate = {
                        editKey = null
                        templateTargetKey = "added:${addedCard.id}"
                        showLibrary = true
                    },
                )
            }
            else -> Unit // khoa cu (the da xoa): khong mo sheet
        }
    }
    // Thu vien mau cam bien: preview bang chinh SensorCard du lieu gia.
    if (showLibrary) {
        val targetKey = templateTargetKey
        val targetAdded = added.firstOrNull { "added:${it.id}" == targetKey }
        TemplateLibraryHost(
            kind = "sensor",
            onDismiss = {
                showLibrary = false
                templateTargetKey = null
            },
            currentTemplateId = when {
                targetAdded != null -> targetAdded.templateId
                targetKey != null -> overrides[targetKey]?.templateId
                    ?: defaultTemplateId("sensor")
                else -> null
            },
            onPick = { templateId ->
                if (targetAdded != null) {
                    updateAddedCard(
                        context, surfaceKey,
                        targetAdded.copy(templateId = templateId),
                    )
                    version++
                    showLibrary = false
                    templateTargetKey = null
                    return@TemplateLibraryHost
                }
                if (targetKey != null) {
                    saveCardTemplate(context, surfaceKey, targetKey, templateId)
                    version++
                    showLibrary = false
                    templateTargetKey = null
                    return@TemplateLibraryHost
                }
                val card = AddedCard(
                    id = UUID.randomUUID().toString(),
                    templateId = templateId,
                    name = "Cảm biến mới",
                    iconKey = "motion",
                    entityId = "",
                )
                addAddedCard(context, surfaceKey, card)
                version++
                showLibrary = false
                editKey = "added:${card.id}"
            },
            preview = { templateId ->
                SensorCard(
                    s = SensorUi(
                        entityId = "binary_sensor.sample",
                        name = "Cảm biến mẫu",
                        iconKey = "motion",
                        kind = SensorKind.Motion,
                        isOn = true,
                        lastChange = "Vừa xong",
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    templateId = templateId,
                )
            },
        )
    }
}

@Composable
private fun SensorCard(
    s: SensorUi,
    modifier: Modifier = Modifier,
    /** Mau cam bien: gon ep cap trung, toi gian ep cap hep + an ago. */
    templateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val on = s.isOn
    // Active: dung primaryContainer/tertiaryContainer de doi mau theo theme
    // (khong dung errorContainer vi Material quy dinh error luon do).
    // Inactive: the surfaceContainerHighest (iOS M3ESecurityView.swift:146).
    // KHONG dung extra.surfaceHighest: M3ERawTokens thieu "indigo"/"lime"
    // nen fallback ve Cam = nau 35302A, sai khi seed la Indigo.
    // iOS M3ESensorCard: animation spring 0,4 khi active doi — nen
    // the/disc/pill chuyen mau dan (ban cu nhay thang).
    val colorSpec = remember {
        androidx.compose.animation.core.spring<Color>(
            dampingRatio = 0.86f, stiffness = 247f,
        )
    }
    // Mau animate doc o draw phase (drawBehind ben duoi), khong doc
    // trong composition: ban cu `by` delegate recompose ca the
    // (BoxWithConstraints + style copy + marquee) moi frame spring
    // mau khi cam bien doi trang thai.
    val cardBgState = animateColorAsState(
        when {
            on && s.warn -> cs.tertiaryContainer
            on -> cs.primaryContainer
            else -> cs.surfaceContainerHighest
        },
        colorSpec, label = "sensorCardBg",
    )
    val iconBgState = animateColorAsState(
        when { on && s.warn -> cs.tertiary; on -> cs.primary; else -> cs.secondaryContainer }, // disc tonal tuong phan ro bat/tat
        colorSpec, label = "sensorIconBg",
    )
    val iconTint = when {
        on && s.warn -> cs.onTertiary
        on -> cs.onPrimary
        else -> cs.onSecondaryContainer
    }
    val nameColor = when {
        on && s.warn -> cs.onTertiaryContainer
        on -> cs.onPrimaryContainer
        else -> cs.onSurface
    }
    val timeColor = when {
        on && s.warn -> cs.onTertiaryContainer.copy(alpha = M3ETokens.Alpha.SecondaryText)
        on -> cs.onPrimaryContainer.copy(alpha = M3ETokens.Alpha.SecondaryText)
        else -> cs.onSurfaceVariant
    }
    // Pill trang thai: active = nen dac (primary/tertiary) + chu trang/onContainer;
    // inactive = surfaceContainer + onSurfaceVariant.
    val pillBgState = animateColorAsState(
        when {
            on && s.warn -> cs.tertiary
            on -> cs.primary
            else -> cs.secondaryContainer
        },
        colorSpec, label = "sensorPillBg",
    )
    val pillText = when {
        on && s.warn -> cs.onTertiary
        on -> cs.onPrimary
        else -> cs.onSecondaryContainer
    }
    val chipLabel = when (s.kind) {
        SensorKind.Door -> if (on) "MỞ" else "ĐÓNG"
        SensorKind.Motion -> if (on) "CÓ" else "YÊN TĨNH"
        else -> if (on) "BÁO ĐỘNG" else if (s.iconKey == "smoke") "Bình thường" else "An toàn"
    }
    val icon = when (s.iconKey) {
        "door" -> M3EIcons.Door
        "motion" -> M3EIcons.Motion
        "presence" -> M3EIcons.Presence
        "smoke" -> M3EIcons.Smoke
        else -> M3EIcons.Leak
    }

    // Tu resize theo be rong the that (nguyen tac user 18:31 01/01):
    // moi thanh phan (disc/icon/chu/pill/padding/khoang cach/bo) scale
    // theo ti le be rong the so voi the chuan 176dp, co san doc duoc
    // lay tu tier iOS M3ESensorCard (wide >=160 / medium 110-160 /
    // narrow <110 xep doc). BoxWithConstraints lay be rong o that tu
    // DragCardGrid (khong doi API builder dot nay).
    BoxWithConstraints(modifier) {
        val cardWidth = maxWidth
        val templateCompact = templateId.isCompactTemplate()
        val templateMinimal = templateId.isMinimalTemplate()
        // Gon ep cap trung (disc 32/44), toi gian ep cap hep xep doc.
        val sc = (cardWidth / 176.dp).coerceIn(0.44f, 1f).let {
            if (templateCompact || templateMinimal) minOf(it, 0.73f) else it
        }
        val narrow = templateMinimal || cardWidth < 110.dp
        val disc = (44f * sc).coerceAtLeast(32f).dp
        val glyph = disc / 2 // glyph/disc = 0,5 moi tier (44/22 -> 32/16)
        val pad = (14f * sc).coerceAtLeast(10f).dp
        val corner = (28f * sc).coerceAtLeast(18f).dp
        val rowGap = (10f * sc).coerceAtLeast(6f).dp
        val nameGap = (12f * sc).coerceAtLeast(6f).dp
        // Style nho theo sc: tick entity khong copy TextStyle lai;
        // keo doi mat do sc doi tung frame thi style doi theo thiet
        // ke scale theo be rong the.
        val typography = MaterialTheme.typography
        val nameStyle = remember(sc, typography) {
            typography.bodyMedium.copy(
                fontSize = (14f * sc).coerceAtLeast(12f).sp,
                lineHeight = (17.1f * sc).coerceAtLeast(14.6f).sp,
            )
        }
        val agoStyle = remember(sc, typography) {
            typography.labelSmall.copy(
                fontSize = (11f * sc).coerceAtLeast(10f).sp,
                lineHeight = (13.4f * sc).coerceAtLeast(12.5f).sp,
            )
        }
        // Ago rut gon o tier medium/narrow (iOS agoString short):
        // "5 phut truoc" -> "5 phut", tranh min-width vuot o hep.
        val agoText = if (templateCompact || cardWidth < 160.dp) {
            s.lastChange.removeSuffix(" trước")
        } else {
            s.lastChange
        }
        // Pill 120 o the chuan, hep thi om het long the (khong vuot
        // long the o 3-4/dong): pillWidth = min(120, cardWidth-2*pad)
        // nhu iOS.
        val pillWidth = minOf(120.dp, (cardWidth - pad * 2).coerceAtLeast(0.dp))

        // Mau cam bien v120/v121 (5 mau): row/hero/timeline/minimal
        // render rieng nhu iOS M3ESensorCard template; standard di
        // duong cu ben duoi. Preview = the that nay.
        // iOS: sensor.row VA sensor.compact deu render rowTemplate;
        // ban cu compact roi ve standard scaled.
        val sensorLayout = templateId.templateLayout()
            ?.let { if (it == "compact") "row" else it }
        if (sensorLayout in setOf("row", "hero", "timeline", "minimal")) {
            @Composable
            fun sensorDisc() {
                Box(
                    Modifier.size(disc).clip(CircleShape).drawBehind { drawRect(iconBgState.value) },
                    contentAlignment = Alignment.Center,
                ) {
                    MsIcon(
                        icon, contentDescription = null,
                        tint = iconTint, modifier = Modifier.size(glyph),
                    )
                }
            }
            @Composable
            fun sensorPill(large: Boolean = false) {
                val pillStyle = remember(large, typography) {
                    typography.labelSmall.copy(
                        fontSize = if (large) 17.sp else 11.sp,
                        lineHeight = if (large) 20.7.sp else 13.4.sp,
                    )
                }
                Text(
                    chipLabel,
                    style = pillStyle,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (large) 0.2.sp else 0.8.sp,
                    textAlign = TextAlign.Center,
                    color = pillText,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(CircleShape)
                        .drawBehind { drawRect(pillBgState.value) }
                        .padding(
                            horizontal = if (large) 18.dp else 12.dp,
                            vertical = if (large) 11.dp else 6.dp,
                        ),
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (maxHeight != androidx.compose.ui.unit.Dp.Infinity) {
                            Modifier.height(maxHeight)
                        } else {
                            Modifier
                        },
                    )
                    .clip(RoundedCornerShape(corner))
                    .drawBehind { drawRect(cardBgState.value) }
                    .borderBeam(
                        active = on && s.warn,
                        color = cs.tertiary,
                        cornerRadius = corner,
                        degreesPerSecond = 170f,
                        showDot = true,
                    )
                    .padding(pad),
            ) {
                when (sensorLayout) {
                    "row" -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        sensorDisc()
                        Column(Modifier.weight(1f)) {
                            // Viewport marquee sat mep disc.
                            MarqueeText(
                                text = s.name, style = nameStyle,
                                fontWeight = FontWeight.SemiBold,
                                color = nameColor,
                                startPadding = 10.dp,
                            )
                            Text(
                                agoText, style = agoStyle,
                                fontWeight = FontWeight.Medium,
                                color = timeColor, maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 10.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        sensorPill()
                    }
                    "hero" -> Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        sensorDisc()
                        sensorPill(large = true)
                        MarqueeText(
                            text = s.name, style = nameStyle,
                            fontWeight = FontWeight.SemiBold,
                            color = nameColor,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            agoText, style = agoStyle,
                            fontWeight = FontWeight.Medium,
                            color = timeColor, maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    "timeline" -> Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 3.dp),
                        ) {
                            Box(
                                Modifier.size(10.dp).clip(CircleShape)
                                    .background(
                                        when {
                                            on && s.warn -> cs.tertiary
                                            on -> cs.primary
                                            else -> cs.onSurfaceVariant
                                        },
                                    ),
                            )
                            Box(
                                Modifier.width(2.dp).height(30.dp)
                                    .background(
                                        cs.onSurfaceVariant.copy(alpha = 0.3f),
                                    ),
                            )
                            Box(
                                Modifier.size(7.dp).clip(CircleShape)
                                    .background(
                                        cs.onSurfaceVariant.copy(alpha = 0.45f),
                                    ),
                            )
                            Box(
                                Modifier.width(2.dp).height(24.dp)
                                    .background(
                                        cs.onSurfaceVariant.copy(alpha = 0.3f),
                                    ),
                            )
                            Box(
                                Modifier.size(7.dp).clip(CircleShape)
                                    .background(
                                        cs.onSurfaceVariant.copy(alpha = 0.3f),
                                    ),
                            )
                        }
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            MarqueeText(
                                text = s.name, style = nameStyle,
                                fontWeight = FontWeight.SemiBold,
                                color = nameColor,
                            )
                            Text(
                                chipLabel,
                                style = MaterialTheme.typography.titleMedium
                                    .copy(
                                        fontSize = if (cardWidth < 110.dp) {
                                            15.sp
                                        } else {
                                            18.sp
                                        },
                                    ),
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    on && s.warn -> cs.tertiary
                                    on -> cs.primary
                                    else -> nameColor
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Lần gần nhất · $agoText",
                                style = agoStyle,
                                fontWeight = FontWeight.Medium,
                                color = timeColor, maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Đang giám sát",
                                style = agoStyle,
                                fontWeight = FontWeight.Medium,
                                color = timeColor, maxLines = 1,
                            )
                        }
                    }
                    else -> Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        sensorDisc()
                        MarqueeText(
                            text = s.name, style = nameStyle,
                            fontWeight = FontWeight.SemiBold,
                            color = nameColor,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Box(
                            Modifier.size(7.dp).clip(CircleShape)
                                .background(
                                    when {
                                        on && s.warn -> cs.tertiary
                                        on -> cs.primary
                                        else -> cs.onSurfaceVariant
                                            .copy(alpha = 0.45f)
                                    },
                                ),
                        )
                    }
                }
            }
            return@BoxWithConstraints
        }

        Box(
            Modifier
                .fillMaxWidth()
                // The cung hang cao bang nhau: DragCardGrid ep o cao
                // theo the cao nhat hang (maxHeight huu han) thi the
                // gian theo; frame dau chua ep (maxHeight vo han trong
                // trang cuon) thi cao tu nhien de do.
                .then(
                    if (maxHeight != androidx.compose.ui.unit.Dp.Infinity) {
                        Modifier.height(maxHeight)
                    } else {
                        Modifier
                    },
                )
                .clip(RoundedCornerShape(corner))
                .drawBehind { drawRect(cardBgState.value) }
                // A5: bao dong khoi/ro nuoc beam tertiary 170 do/s.
                .borderBeam(
                    active = on && s.warn,
                    color = cs.tertiary,
                    cornerRadius = corner,
                    degreesPerSecond = 170f,
                    showDot = true,
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(pad),
                verticalArrangement = Arrangement.spacedBy(rowGap),
            ) {
                if (narrow) {
                    // Hep (<110, 4/dong): disc tren, ten marquee tron
                    // long the, ago rut gon, pill tron long the — khong
                    // hang ngang disc+chu ep min-width vuot o (iOS tier
                    // narrow).
                    Box(
                        Modifier
                            .size(disc)
                            .clip(CircleShape)
                            .drawBehind { drawRect(iconBgState.value) },
                        contentAlignment = Alignment.Center,
                    ) {
                        MsIcon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(glyph))
                    }
                    MarqueeText(
                        text = s.name,
                        style = nameStyle,
                        fontWeight = FontWeight.SemiBold,
                        color = nameColor,
                    )
                    if (!templateMinimal) {
                        Text(
                            agoText,
                            style = agoStyle,
                            fontWeight = FontWeight.Medium,
                            color = timeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = false,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(disc)
                                .clip(CircleShape)
                                .drawBehind { drawRect(iconBgState.value) },
                            contentAlignment = Alignment.Center,
                        ) {
                            MsIcon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(glyph))
                        }
                        Column(Modifier.weight(1f)) {
                            // Ten sensor dai: marquee viewport mo sat
                            // mep disc, startPadding = khe disc->chu
                            // luc nghi (iOS M3ESecurityView standard).
                            MarqueeText(
                                text = s.name,
                                style = nameStyle,
                                fontWeight = FontWeight.SemiBold,
                                color = nameColor,
                                startPadding = nameGap,
                            )
                            if (!templateMinimal) {
                                Spacer(
                                    Modifier.height(
                                        (2f * sc).coerceAtLeast(1f).dp,
                                    ),
                                )
                                Text(
                                    agoText,
                                modifier = Modifier.padding(start = nameGap),
                                style = agoStyle,
                                fontWeight = FontWeight.Medium,
                                color = timeColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
                // demo .sst: 10.5px/800/ls .8px, padding 6px 12px, radius
                // 999px; chu/padding/letter-spacing scale theo sc, rong
                // pill co theo long the khi mat do cao.
                Text(
                    chipLabel,
                    // Trung agoStyle (labelSmall 11*sc/13,4*sc).
                    style = agoStyle,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (0.8f * sc).coerceAtLeast(0.4f).sp,
                    textAlign = TextAlign.Center,
                    color = pillText,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(pillWidth)
                        .clip(CircleShape)
                        .drawBehind { drawRect(pillBgState.value) }
                        .padding(vertical = (6f * sc).coerceAtLeast(4f).dp),
                )
            }
        }
    }
}

// ---------- clip overlay ----------

/**
 * Player video ghi hinh that: play mp4 da tai ve local (FrigateStore.clipPath)
 * bang ExoPlayer + PlayerView (media3-ui) qua AndroidView.
 */
@Composable
private fun ClipOverlay(
    clip: RecordingUi,
    onClose: () -> Unit,
    onDownload: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
) {
    val context = LocalContext.current

    // ExoPlayer that: tao 1 lan theo file, release ngay khi dialog dong.
    // File khong ton tai (hoac chua tai xong) -> player = null, hien message thay vi crash.
    val player = remember(clip.clipPath) {
        val file = clip.clipPath?.let(::File)?.takeIf { it.exists() }
        file?.let {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(Uri.fromFile(it)))
                prepare()
                playWhenReady = true
            }
        }
    }
    DisposableEffect(player) {
        onDispose { player?.release() }
    }

    // demo .clipov: position:fixed inset:0, nen #000 dac, z-index 200 (phu ca navbar)
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.88f)
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2B3A4A), Color(0xFF141C26)),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        player != null -> AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    this.player = player
                                    // Controller mac dinh: co nut play/pause, seek, fullscreen.
                                    useController = true
                                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                                }
                            },
                            update = { it.player = player },
                            modifier = Modifier.fillMaxSize(),
                        )
                        clip.clipPath == null -> Text(
                            "Đang tải...",
                            color = Color.White.copy(alpha = M3ETokens.Alpha.SecondaryText),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        else -> Text(
                            "Không tìm thấy file video",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                // demo .ct: margin-bottom 12px (gap 18 + 12 = 30px toi nut)
                Text(
                    "${clip.timeLabel} · ${clip.dateLabel}",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                // Hang nut chuc nang: Tai xuong | Chia se | Dong
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Nut Tai xuong hien ca khi clip chua co file
                    // (iOS player: chua co file van co Tai xuong/
                    // Chia se/Dong) — bam la tai clip ve may qua
                    // onDownloadClip. Truoc day chi hien khi da co
                    // clipPath nen clip thieu file khong co duong tai
                    // ngay trong player.
                    if (onDownload != null) {
                        Text(
                            "Tải xuống",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable(onClick = onDownload)
                                .padding(M3ETokens.Dialog.ButtonPadding),
                        )
                    }
                    if (onShare != null && clip.clipPath != null) {
                        Text(
                            "Chia sẻ",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable(onClick = onShare)
                                .padding(M3ETokens.Dialog.ButtonPadding),
                        )
                    }
                    Text(
                        "Đóng",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onClose)
                            .padding(horizontal = 28.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

// ---------- fullscreen HLS live player ----------

/**
 * Fullscreen native player cho live HLS — port iOS LiveNativePlayer
 * (NativeVideoPlayer.swift, #13): ExoPlayer stream HLS go2rtc + LIVE badge +
 * ten camera overlay + nut dong.
 */
@Composable
private fun LivePlayerOverlay(
    hlsUrl: String,
    camName: String,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val player = remember(hlsUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(hlsUrl))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                    }
                },
                update = { it.player = player },
                modifier = Modifier.fillMaxSize(),
            )
            // Overlay: LIVE badge + ten camera + nut dong (port iOS).
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(M3ETokens.Spacing.Lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(M3ETokens.StatusColors.Recording)
                        .padding(horizontal = M3ETokens.Spacing.CardGap, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                    Text(
                        "LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    camName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    MsIcon(
                        M3EIcons.Close,
                        contentDescription = "Đóng",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp), // disc 40 -> glyph 20
                    )
                }
            }
        }
    }
}
