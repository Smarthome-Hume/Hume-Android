package com.smarthome.hume.feature.home

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.model.DeviceUi
import com.smarthome.hume.core.model.HomeEntity
import com.smarthome.hume.core.model.RoomUi
import com.smarthome.hume.core.ui.components.AddCardTile
import com.smarthome.hume.core.ui.components.AddedCardTile
import com.smarthome.hume.core.ui.components.CardDeleteBadge
import com.smarthome.hume.core.ui.components.PageEditHeader
import com.smarthome.hume.core.ui.components.cardKindForEntity
import com.smarthome.hume.core.ui.components.defaultTemplateId
import com.smarthome.hume.core.ui.components.longPress2s
import com.smarthome.hume.core.ui.components.hideCard
import com.smarthome.hume.core.ui.components.removeAddedCard
import com.smarthome.hume.core.ui.components.saveCardTemplate
import com.smarthome.hume.core.ui.components.unhideAllCards
import com.smarthome.hume.core.ui.components.updateAddedCard
import com.smarthome.hume.core.ui.components.addedCardsOf
import com.smarthome.hume.core.ui.components.cardOverrideOf
import com.smarthome.hume.core.ui.components.entityIdOrEmpty
import com.smarthome.hume.core.ui.components.isToggleableEntity
import com.smarthome.hume.core.ui.components.lightCardIconKeys
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.theme.M3ETokens

/** Sheet den dang sang — the noi giong RoomSheet/PackSheet (fix 3d): container M3 trong suot + RectangleShape, the cach deu 3 canh 8dp, bo 20dp ca 4 goc, top gap 183dp. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightsSheet(
    lights: List<DeviceUi>,
    onDismiss: () -> Unit,
    onToggle: (String) -> Unit,
    // Phong de gan ten phong + cong suat vao trang thai tung den
    // (iOS roomLabel(for:) + powerEntity, HomeSheets.swift:20-25).
    // lightsOn o repository khong mang 2 truong nay nen tra cuu tu
    // rooms theo entityId; mac dinh rong = khong hien ten phong.
    rooms: List<RoomUi> = emptyList(),
    // Dot 3: trang thai tho HA de ap rebind den/cong suat + the them.
    entityStates: Map<String, HomeEntity> = emptyMap(),
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val surface = "home_lights"
    var customVersion by remember { mutableIntStateOf(0) }
    var editKey by remember { mutableStateOf<String?>(null) }
    var showLibrary by remember { mutableStateOf(false) }
    var templateTargetKey by remember { mutableStateOf<String?>(null) }
    var editMode by remember { mutableStateOf(false) }
    var menuKey by remember { mutableStateOf<String?>(null) }
    var menuAnchor by remember {
        mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    }
    var deleteKey by remember { mutableStateOf<String?>(null) }
    val customV = customVersion
    val distinctLights = lights.distinctBy { it.entityId }
    val overrides = remember(customV, distinctLights.map { it.entityId }) {
        distinctLights.associate {
            it.entityId to cardOverrideOf(context, surface, it.entityId)
        }
    }
    val added = remember(customV) { addedCardsOf(context, surface) }
    // The noi giong RoomSheet (fix 3d): top gap 183dp, the cao = screenH - 183 - 8, cach deu 3 canh 8dp.
    val screenH = LocalConfiguration.current.screenHeightDp.dp
    val sheetMargin = 8.dp
    val topGap = 183.dp
    val cardH = screenH - topGap - sheetMargin
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        // (fix 3d, nhu RoomSheet) Container M3 TRONG SUOT + hinh chu nhat:
        // the NHIN THAY ve BEN TRONG content. Scrim + vuot dong cua M3 giu nguyen.
        shape = RectangleShape,
        containerColor = Color.Transparent,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        // Khong dung dragHandle slot cua M3: GrabHandle ve trong the (can giua o dinh).
        dragHandle = null,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .height(screenH - topGap),
        ) {
            // The noi: rong = screenW - 2*8, cao = screenH - 183 - 8,
            // bo 20dp CA 4 GOC, nen surfaceContainer.
            Box(
                Modifier
                    .padding(horizontal = sheetMargin)
                    .fillMaxWidth()
                    .height(cardH)
                    .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                    .background(LocalHumeExtraColors.current.pageBackground),
            ) {
                // Title co dinh + fade v116 (iOS HomeSheets.swift
                // :35-125): luoi cuon duoi lop fade, GrabHandle +
                // title o dai co dinh tren fade; fade dac peak het
                // dai title (60dp) roi gradient 40dp mo dan xuong
                // duoi, khong nen dac sau title.
                Box(Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        // Inset tren 88dp = dai header co dinh (iOS
                        // Header.Height.lightsSheet), the dau bat dau
                        // duoi title; ngang 20 nhu iOS.
                        contentPadding = PaddingValues(
                            start = 20.dp, end = 20.dp, top = 88.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (editMode) {
                            item {
                                PageEditHeader(
                                    onAdd = {
                                        templateTargetKey = null
                                        showLibrary = true
                                    },
                                    onDone = { editMode = false },
                                    onRestore = {
                                        unhideAllCards(
                                            context, surface,
                                            distinctLights.map { it.entityId },
                                        )
                                        customVersion++
                                    },
                                )
                            }
                        }
                        if (lights.isEmpty() && added.isEmpty()) {
                            item {
                                Column(
                                    verticalArrangement =
                                        Arrangement.spacedBy(16.dp),
                                ) {
                                    Text(
                                        "Không có đèn nào đang sáng.",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = M3ETokens.Text.Body.fontSize,
                                            lineHeight = M3ETokens.Text.Body.lineHeight,
                                        ),
                                        color = cs.onSurfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 24.dp),
                                        textAlign = TextAlign.Center,
                                    )
                                    AddCardTile(
                                        label = "Thêm thẻ đèn",
                                        onClick = { showLibrary = true },
                                    )
                                }
                            }
                        } else {
                            item {
                                Column(
                                    verticalArrangement =
                                        Arrangement.spacedBy(10.dp),
                                ) {
                                    // v111 iOS home.lights: 2 den/dong,
                                    // keo-tha doi thu tu + mat do hang tu
                                    // do; dong le 1 den tron dong (cell
                                    // rong >=260dp tu chuyen bo cuc hang
                                    // goc trong DeviceRow compact).
                                    // Dot 3: an the hidden, them the
                                    // nguoi dung them, an giu yen mo
                                    // form sua (ten/icon/entity/cong suat).
                                    val lightItems = buildList {
                                        distinctLights
                                            .filter {
                                                overrides[it.entityId]
                                                    ?.hidden != true
                                            }
                                            .forEach {
                                                add(
                                                    DeviceGridItem(
                                                        it.entityId, it, null,
                                                    ),
                                                )
                                            }
                                        added.forEach {
                                            add(
                                                DeviceGridItem(
                                                    "added:${it.id}", null, it,
                                                ),
                                            )
                                        }
                                    }
                                    com.smarthome.hume.core.ui.components.DragCardGrid(
                                        items = lightItems,
                                        surfaceKey = surface,
                                        keyOf = { it.key },
                                        defaultColumns = 2,
                                        spacing = 10.dp,
                                        estimatedCardHeight = 105.dp, // cell base iOS disc48/pad12 scale theo o ~159dp
                                        onCardEditMenuAnchored = { key, rect ->
                                            menuKey = key
                                            menuAnchor = rect
                                        },
                                    ) { item ->
                                      Box {
                                        val raw = item.device
                                        if (raw != null) {
                                            val room = rooms.firstOrNull { r ->
                                                r.devices.any {
                                                    it.entityId == raw.entityId
                                                }
                                            }
                                            val roomDevice = room?.devices
                                                ?.firstOrNull {
                                                    it.entityId == raw.entityId
                                                }
                                            // Bo sung cong suat + powerEntity
                                            // tu thiet bi trong phong neu
                                            // lightsOn thieu, roi ap override.
                                            val base = raw.copy(
                                                powerW = raw.powerW
                                                    ?: roomDevice?.powerW,
                                                powerEntityId =
                                                    raw.powerEntityId
                                                        ?: roomDevice
                                                            ?.powerEntityId,
                                            )
                                            val d = effectiveDevice(
                                                base,
                                                overrides[raw.entityId],
                                                entityStates,
                                            )
                                            DeviceRow(
                                                d,
                                                compact = true,
                                                roomLabel = room?.name,
                                                onToggle = {
                                                    onToggle(d.entityId)
                                                },
                                                templateId = overrides[
                                                    raw.entityId
                                                ]?.templateId,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        } else if (item.added != null) {
                                            val card = item.added
                                            val entity =
                                                entityStates[card.entityIdOrEmpty]
                                            AddedCardTile(
                                                card = card,
                                                stateText = when {
                                                    card.entityIdOrEmpty.isBlank() ->
                                                        "Chưa gắn entity"
                                                    entity == null ->
                                                        card.entityIdOrEmpty
                                                    else ->
                                                        entityValueText(entity)
                                                },
                                                isOn = entity?.isOn == true,
                                                onToggle = if (
                                                    isToggleableEntity(
                                                        card.entityIdOrEmpty,
                                                    )
                                                ) {
                                                    { onToggle(card.entityIdOrEmpty) }
                                                } else {
                                                    null
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                        if (editMode) {
                                            CardDeleteBadge(
                                                onClick = {
                                                    if (item.added != null) {
                                                        removeAddedCard(
                                                            context, surface,
                                                            item.added.id,
                                                        )
                                                    } else {
                                                        hideCard(
                                                            context, surface,
                                                            item.key,
                                                        )
                                                    }
                                                    customVersion++
                                                },
                                                modifier = Modifier.align(
                                                    Alignment.TopEnd,
                                                ),
                                            )
                                        }
                                      }
                                    }
                                    if (editMode) {
                                        AddCardTile(
                                            label = "Thêm thẻ đèn",
                                            onClick = {
                                                templateTargetKey = null
                                                showLibrary = true
                                            },
                                        )
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                    LightsHeaderFade(
                        color = LocalHumeExtraColors.current.pageBackground,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                    Column(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SheetGrabHandle()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                // iOS v114: title ha 10 duoi tay cam,
                                // doi phai 8 khoi mep cong sheet.
                                // An giu title -> che do sua trang muc
                                // den (title dem dong, khong doi ten).
                                // Title muc: giu yen 2s (iOS v121).
                                .longPress2s(
                                    onLongPress = { editMode = true },
                                )
                                .padding(top = 10.dp, start = 8.dp)
                                .padding(horizontal = 20.dp),
                        ) {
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
                                    Ms.lightbulb, null,
                                    tint = cs.onPrimaryContainer,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            // Dot 2B: dem den title NumberFlow (iOS
                            // .numberFlow tren onDevices.count,
                            // HomeSheets.swift:123); format ghep
                            // nguyen chuoi cu, style/mau khong doi.
                            NumberFlowText(
                                value = lights.size.toDouble(),
                                format = { "${it.toInt().coerceAtLeast(0)} đèn đang sáng" },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = M3ETokens.Text.SheetTitle.fontSize,
                                    lineHeight = M3ETokens.Text.SheetTitle.lineHeight,
                                ),
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface,
                                throttleMs = 0,
                            )
                        }
                    }
                }
            }
            // Spacer TRONG SUOT duoi the: day the cach mep duoi dung 8dp.
            Spacer(Modifier.height(sheetMargin))
            // Menu sua the compose TRONG sheet de Popup nam tren
            // sheet (ngoai ModalBottomSheet bi cua so Dialog che).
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
                    onPageEdit = { editMode = true },
                    onDelete = { deleteKey = key },
                )
            }
        }
    }
    deleteKey?.let { key ->
        com.smarthome.hume.core.ui.components.CardDeleteConfirm(
            onDismiss = { deleteKey = null },
            onConfirm = {
                val addedCard = added.firstOrNull { "added:${it.id}" == key }
                if (addedCard != null) {
                    com.smarthome.hume.core.ui.components.removeAddedCard(context, surface, addedCard.id)
                } else {
                    com.smarthome.hume.core.ui.components.hideCard(context, surface, key)
                }
                customVersion++
            },
        )
    }
    // Dot 3: form sua the den + thu vien mau den (sheet tren sheet).
    DeviceCardEditSheets(
        surface = surface,
        editKey = editKey,
        devices = distinctLights.map { d ->
            val roomDevice = rooms.firstOrNull { r ->
                r.devices.any { it.entityId == d.entityId }
            }?.devices?.firstOrNull { it.entityId == d.entityId }
            d.copy(
                powerW = d.powerW ?: roomDevice?.powerW,
                powerEntityId = d.powerEntityId ?: roomDevice?.powerEntityId,
            )
        },
        added = added,
        entityStates = entityStates,
        iconKeys = lightCardIconKeys,
        editTitle = "Sửa thẻ đèn",
        onDismiss = { editKey = null },
        onChanged = { customVersion++ },
        onChangeTemplate = { key ->
            templateTargetKey = key
            showLibrary = true
        },
    )
    if (showLibrary) {
        val targetKey = templateTargetKey
        val targetAdded = added.firstOrNull { "added:${it.id}" == targetKey }
        val targetDevice = distinctLights.firstOrNull {
            it.entityId == targetKey
        }
        val targetKind = when {
            targetAdded != null -> cardKindForEntity(
                targetAdded.entityIdOrEmpty,
            )
            targetDevice != null -> cardKindForEntity(targetDevice.entityId)
            else -> "light"
        }
        DeviceTemplateLibrary(
            surface = surface,
            kind = targetKind,
            defaultName = "Đèn mới",
            defaultIconKey = "bulb",
            sampleLabel = "Đèn mẫu",
            onDismiss = {
                showLibrary = false
                templateTargetKey = null
            },
            onAdded = { card ->
                customVersion++
                showLibrary = false
                editKey = "added:${card.id}"
            },
            currentTemplateId = when {
                targetAdded != null -> targetAdded.templateId
                targetKey != null -> overrides[targetKey]?.templateId
                    ?: defaultTemplateId(targetKind)
                else -> null
            },
            onPickTemplate = if (targetKey != null) {
                { templateId ->
                    if (targetAdded != null) {
                        updateAddedCard(
                            context, surface,
                            targetAdded.copy(templateId = templateId),
                        )
                    } else {
                        saveCardTemplate(
                            context, surface, targetKey, templateId,
                        )
                    }
                    customVersion++
                    showLibrary = false
                    templateTargetKey = null
                }
            } else {
                null
            },
        )
    }
}

/**
 * Tay cam sheet theo demo (.grab): 44x5, bo 3px, mau outline,
 * margin 4px auto 16px. M3 khong co GrabHandle public.
 */
@Composable
private fun SheetGrabHandle() {
    Box(
        Modifier
            .padding(top = 4.dp, bottom = 16.dp)
            .size(44.dp, 5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.outline),
    )
}


/**
 * Fade dai title sheet den theo iOS v116 (M3EHeaderFade
 * gradientLength=40, height=100): dac peak 0,95 phu het dai title
 * (60dp dau) roi gradient smoothstep 40dp mo dan xuong duoi.
 * Ban core M3EHeaderFade co dinh gradient 72dp nen ve rieng o day;
 * khong chan cham (chi la Box nen, khong clickable).
 */
@Composable
private fun LightsHeaderFade(color: Color, modifier: Modifier = Modifier) {
    val peak = 0.95f
    val stops = (0..<24).map { i ->
        val t = i / 23f
        val s = t * t * (3 - 2 * t)
        t to color.copy(alpha = peak * (1 - s))
    }
    Column(modifier.fillMaxWidth().height(100.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(color.copy(alpha = peak)),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Brush.verticalGradient(*stops.toTypedArray())),
        )
    }
}
