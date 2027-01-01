package com.smarthome.hume.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.model.ClimateUi
import com.smarthome.hume.core.model.DeviceUi
import com.smarthome.hume.core.model.HomeEntity
import com.smarthome.hume.core.model.HomeNotification
import com.smarthome.hume.core.model.RoomUi
import com.smarthome.hume.core.ui.components.AddCardTile
import com.smarthome.hume.core.ui.components.EsubGroup
import com.smarthome.hume.core.ui.components.AddedCard
import com.smarthome.hume.core.ui.components.AddedCardTile
import com.smarthome.hume.core.ui.components.CardDeleteBadge
import com.smarthome.hume.core.ui.components.CardEditField
import com.smarthome.hume.core.ui.components.CardEditSheetHost
import com.smarthome.hume.core.ui.components.CardOverride
import com.smarthome.hume.core.ui.components.EditableSectionTitle
import com.smarthome.hume.core.ui.components.TemplateLibraryHost
import com.smarthome.hume.core.ui.components.cardKindForEntity
import com.smarthome.hume.core.ui.components.defaultTemplateId
import com.smarthome.hume.core.ui.components.isCompactTemplate
import com.smarthome.hume.core.ui.components.isMinimalTemplate
import com.smarthome.hume.core.ui.components.templateLayout
import com.smarthome.hume.core.ui.components.knownEntityIds
import com.smarthome.hume.core.ui.components.knownEntityIdsForKind
import com.smarthome.hume.core.ui.components.saveCardTemplate
import com.smarthome.hume.core.ui.components.unhideAllCards
import com.smarthome.hume.core.ui.components.addAddedCard
import com.smarthome.hume.core.ui.components.addedCardsOf
import com.smarthome.hume.core.ui.components.cardOverrideOf
import com.smarthome.hume.core.ui.components.clearCardOverride
import com.smarthome.hume.core.ui.components.deviceCardIconKeys
import com.smarthome.hume.core.ui.components.entityIdOrEmpty
import com.smarthome.hume.core.ui.components.hideCard
import com.smarthome.hume.core.ui.components.iconKeyOrEmpty
import com.smarthome.hume.core.ui.components.isToggleableEntity
import com.smarthome.hume.core.ui.components.removeAddedCard
import com.smarthome.hume.core.ui.components.roomCardIconKeys
import com.smarthome.hume.core.ui.components.saveCardEdit
import com.smarthome.hume.core.ui.components.updateAddedCard
import java.util.UUID
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.components.DeviceIcon
import com.smarthome.hume.core.ui.components.M3EHeaderFade
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.M3ESwitch
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.theme.M3ETokens
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.layout.onGloballyPositioned
import java.util.Locale

/**
 * (GAP-27) Format cong suat phong, port 1:1 iOS roomPowerText /
 * sheetPowerText (HomeRooms.swift:174-179, :401-404): <1000W hien W
 * nguyen, >=1000W hien kW 1 so le. Nguong cu 100W (user 2026-10-05)
 * khong khop iOS nen bo.
 */
private fun formatRoomPowerText(w: Double): String =
    if (w >= 1000) "%.1fkW".format(w / 1000) else "%.0fW".format(w)

/**
 * Luoi the phong theo demo rev12 (.roomc): layout DOC — nut den 48px tren,
 * ten 13.5px/700, sub 11.5px/500; padding 19px 14px (GAP-30, iOS vertical
 * 19); cham bao cua mo .rdot2;
 * :active{scale(.95); radius 20px} spring; rise stagger .36s + i*.03s.
 * (Tieu de "Phong" do HomeScreen ve — khong ve trung o day.)
 */
/** Be mat luoi phong (khoa override/the them + persist DragCardGrid). */
internal const val HOME_ROOMS_SURFACE = "home_rooms"

/** Item luoi phong: the phong that hoac the nguoi dung them. */
private data class RoomGridItem(
    val key: String,
    val room: RoomUi?,
    val added: AddedCard?,
)

/**
 * Ap override the phong khi render (Dot 3): ten/icon override +
 * rebind nhiet do/do am qua entityStates (entity khong co trong
 * entityStates thi giu gia tri goc cua phong).
 */
internal fun effectiveRoom(
    room: RoomUi,
    override: CardOverride?,
    entityStates: Map<String, HomeEntity>,
): RoomUi {
    if (override == null) return room
    val b = override.entityBindings
    return room.copy(
        name = override.name ?: room.name,
        iconKey = override.iconKey ?: room.iconKey,
        tempC = b["temp"]?.let { entityStates[it]?.numericState }
            ?: room.tempC,
        humidityPct = b["humidity"]?.let { entityStates[it]?.numericState }
            ?: room.humidityPct,
    )
}

/**
 * Ap override the thiet bi/den khi render (Dot 3): ten/icon override,
 * rebind entity chinh (trang thai + toggle theo entity moi) va entity
 * cong suat qua entityStates.
 */
internal fun effectiveDevice(
    d: DeviceUi,
    override: CardOverride?,
    entityStates: Map<String, HomeEntity>,
): DeviceUi {
    if (override == null) return d
    val b = override.entityBindings
    val mainId = b["main"]?.takeIf { it.isNotBlank() }
    val mainEntity = mainId?.let { entityStates[it] }
    return d.copy(
        entityId = mainId ?: d.entityId,
        label = override.name ?: d.label,
        iconKey = override.iconKey ?: d.iconKey,
        isOn = mainEntity?.isOn ?: d.isOn,
        powerW = b["power"]?.let { entityStates[it]?.numericState }
            ?: d.powerW,
        powerEntityId = b["power"] ?: d.powerEntityId,
    )
}

/** Gia tri hien trong form sua: so -> dang gon, con lai state tho. */
internal fun entityValueText(entity: HomeEntity?): String = when {
    entity == null -> "—"
    entity.numericState != null -> "%.1f".format(Locale.US, entity.numericState)
    else -> entity.state
}

@Composable
fun RoomGrid(
    rooms: List<RoomUi>,
    notifications: List<HomeNotification>,
    onRoom: (RoomUi) -> Unit,
    onToggleLight: (String) -> Unit,
    onToggleLights: ((List<String>) -> Unit)? = null,
    modifier: Modifier = Modifier,
    // Dot 3: trang thai tho HA de ap rebind + the them; che do sua
    // trang (badge tru + o them the); addRequest tang = mo thu vien
    // mau tu nut + tren title muc (HomeScreen).
    entityStates: Map<String, HomeEntity> = emptyMap(),
    editMode: Boolean = false,
    addRequest: Int = 0,
    restoreRequest: Int = 0,
) {
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    var editKey by remember { mutableStateOf<String?>(null) }
    var showLibrary by remember { mutableStateOf(false) }
    // Doi mau the co san: khoa the dang chon mau (null = them moi).
    var templateTargetKey by remember { mutableStateOf<String?>(null) }
    var menuKey by remember { mutableStateOf<String?>(null) }
    var menuAnchor by remember {
        mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    }
    var deleteKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(addRequest) {
        if (addRequest > 0) showLibrary = true
    }
    // Nut Khoi phuc o title muc (HomeScreen) da ghi store; tang
    // version de luoi doc lai override (the an hien lai).
    LaunchedEffect(restoreRequest) {
        if (restoreRequest > 0) version++
    }
    // Doc version de recompose sau moi lan luu/xoa/khoi phuc.
    val v = version
    val overrides = remember(v, rooms) {
        rooms.associate { it.key to cardOverrideOf(context, HOME_ROOMS_SURFACE, it.key) }
    }
    val added = remember(
        v,
        com.smarthome.hume.core.ui.components.PageEditState.addedVersion,
    ) { addedCardsOf(context, HOME_ROOMS_SURFACE) }
    val items = buildList {
        rooms.filter { overrides[it.key]?.hidden != true }
            .forEach { add(RoomGridItem(it.key, it, null)) }
        added.forEach { add(RoomGridItem("added:${it.id}", null, it)) }
    }
    Column(modifier) {
        // v111: DragCardGrid dung chung (keo-tha + mat do 2/3/4 +
        // resize). Dot 3: an giu yen 0,7s sau nhac -> menu sua the.
        com.smarthome.hume.core.ui.components.DragCardGrid(
            items = items,
            surfaceKey = HOME_ROOMS_SURFACE,
            keyOf = { it.key },
            onCardEditMenuAnchored = { key, rect ->
                menuKey = key
                menuAnchor = rect
            },
        ) { item ->
            Box {
                val room = item.room
                if (room != null) {
                    RoomCard(
                        room = effectiveRoom(room, overrides[room.key], entityStates),
                        templateId = overrides[room.key]?.templateId,
                        onOpen = { onRoom(room) },
                        onToggleLight = {
                            val ids = room.devices.filter {
                                it.entityId.startsWith("light.")
                            }.map { it.entityId }
                            if (ids.isNotEmpty()) {
                                if (onToggleLights != null) {
                                    onToggleLights(ids)
                                } else {
                                    room.devices.filter {
                                        it.entityId.startsWith("light.") &&
                                            it.isOn == room.lightOn
                                    }.forEach { onToggleLight(it.entityId) }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (item.added != null) {
                    val card = item.added
                    val entity = entityStates[card.entityIdOrEmpty]
                    AddedCardTile(
                        card = card,
                        stateText = when {
                            card.entityIdOrEmpty.isBlank() -> "Chưa gắn entity"
                            entity == null -> card.entityIdOrEmpty
                            else -> entityValueText(entity)
                        },
                        isOn = entity?.isOn == true,
                        onToggle = if (isToggleableEntity(card.entityIdOrEmpty)) {
                            { onToggleLight(card.entityIdOrEmpty) }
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
                                    context, HOME_ROOMS_SURFACE, item.added.id,
                                )
                            } else {
                                hideCard(context, HOME_ROOMS_SURFACE, item.key)
                            }
                            version++
                        },
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                }
            }
        }
        if (editMode) {
            Spacer(Modifier.height(12.dp))
            AddCardTile(onClick = { showLibrary = true })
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
            onPageEdit = {
                com.smarthome.hume.core.ui.components.PageEditState.enterSurface(HOME_ROOMS_SURFACE)
            },
            onDelete = { deleteKey = key },
        )
    }
    deleteKey?.let { key ->
        com.smarthome.hume.core.ui.components.CardDeleteConfirm(
            onDismiss = { deleteKey = null },
            onConfirm = {
                val addedCard = added.firstOrNull { "added:${it.id}" == key }
                if (addedCard != null) {
                    removeAddedCard(context, HOME_ROOMS_SURFACE, addedCard.id)
                } else {
                    hideCard(context, HOME_ROOMS_SURFACE, key)
                }
                version++
            },
        )
    }
    // Form sua the phong / the them (Dot 3).
    editKey?.let { key ->
        val room = rooms.firstOrNull { it.key == key }
        val addedCard = added.firstOrNull { "added:${it.id}" == key }
        when {
            room != null -> {
                val override = overrides[room.key]
                val b = override?.entityBindings.orEmpty()
                val eff = effectiveRoom(room, override, entityStates)
                val climateId = b["climate"] ?: room.climate?.entityId ?: ""
                CardEditSheetHost(
                    title = "Sửa thẻ phòng",
                    initialName = override?.name ?: room.name,
                    initialIconKey = override?.iconKey ?: room.iconKey,
                    fields = listOf(
                        CardEditField(
                            key = "temp",
                            label = "Entity nhiệt độ",
                            entityId = b["temp"] ?: room.tempEntityId ?: "",
                            valueText = eff.tempC
                                ?.let { "%.1f°".format(Locale.US, it) } ?: "—",
                            knownEntities = knownEntityIds(
                                entityStates.keys, listOf("sensor."),
                                hint = "temperature",
                                currentEntityId = b["temp"]
                                    ?: room.tempEntityId ?: "",
                            ),
                        ),
                        CardEditField(
                            key = "humidity",
                            label = "Entity độ ẩm",
                            entityId = b["humidity"]
                                ?: room.humidityEntityId ?: "",
                            valueText = eff.humidityPct
                                ?.let { "%.0f%%".format(it) } ?: "—",
                            knownEntities = knownEntityIds(
                                entityStates.keys, listOf("sensor."),
                                hint = "humidity",
                                currentEntityId = b["humidity"]
                                    ?: room.humidityEntityId ?: "",
                            ),
                        ),
                        CardEditField(
                            key = "climate",
                            label = "Entity điều hòa",
                            entityId = climateId,
                            valueText = entityStates[climateId]?.let { e ->
                                val cur = (e.attributes["current_temperature"]
                                    as? JsonPrimitive)?.doubleOrNull
                                if (cur != null) {
                                    "${e.state} · %.1f°".format(Locale.US, cur)
                                } else {
                                    e.state
                                }
                            } ?: room.climate?.let {
                                "${it.hvacMode}" + (it.currentTemp?.let { t ->
                                    " · %.1f°".format(Locale.US, t)
                                } ?: "")
                            } ?: "Chưa gắn",
                            knownEntities = knownEntityIds(
                                entityStates.keys, listOf("climate."),
                                currentEntityId = climateId,
                            ),
                        ),
                    ),
                    iconKeys = roomCardIconKeys,
                    onDismiss = { editKey = null },
                    onSave = { name, iconKey, bindings ->
                        saveCardEdit(
                            context, HOME_ROOMS_SURFACE, room.key,
                            name, iconKey, bindings,
                        )
                        version++
                        editKey = null
                    },
                    onDelete = {
                        hideCard(context, HOME_ROOMS_SURFACE, room.key)
                        version++
                        editKey = null
                    },
                    onRestore = {
                        clearCardOverride(context, HOME_ROOMS_SURFACE, room.key)
                        version++
                        editKey = null
                    },
                    onChangeTemplate = {
                        editKey = null
                        templateTargetKey = room.key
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
                            valueText = entityValueText(
                                entityStates[addedCard.entityIdOrEmpty],
                            ),
                            knownEntities = knownEntityIdsForKind(
                                entityStates.keys, "room",
                                addedCard.entityIdOrEmpty,
                            ),
                        ),
                    ),
                    iconKeys = roomCardIconKeys,
                    onDismiss = { editKey = null },
                    onSave = { name, iconKey, bindings ->
                        updateAddedCard(
                            context, HOME_ROOMS_SURFACE,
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
                        removeAddedCard(
                            context, HOME_ROOMS_SURFACE, addedCard.id,
                        )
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
    // Thu vien mau phong: preview bang chinh RoomCard du lieu gia.
    if (showLibrary) {
        val targetKey = templateTargetKey
        val targetAdded = added.firstOrNull { "added:${it.id}" == targetKey }
        TemplateLibraryHost(
            kind = "room",
            onDismiss = {
                showLibrary = false
                templateTargetKey = null
            },
            currentTemplateId = when {
                targetAdded != null -> targetAdded.templateId
                targetKey != null -> overrides[targetKey]?.templateId
                    ?: defaultTemplateId("room")
                else -> null
            },
            onPick = { templateId ->
                if (targetAdded != null) {
                    updateAddedCard(
                        context, HOME_ROOMS_SURFACE,
                        targetAdded.copy(templateId = templateId),
                    )
                    version++
                    showLibrary = false
                    templateTargetKey = null
                    return@TemplateLibraryHost
                }
                if (targetKey != null) {
                    saveCardTemplate(
                        context, HOME_ROOMS_SURFACE, targetKey, templateId,
                    )
                    version++
                    showLibrary = false
                    templateTargetKey = null
                    return@TemplateLibraryHost
                }
                val card = AddedCard(
                    id = UUID.randomUUID().toString(),
                    templateId = templateId,
                    name = "Phòng mới",
                    iconKey = "home",
                    entityId = "",
                )
                addAddedCard(context, HOME_ROOMS_SURFACE, card)
                version++
                showLibrary = false
                // Mo ngay form sua de gan entity/ten cho the vua them.
                editKey = "added:${card.id}"
            },
            preview = { templateId ->
                RoomCard(
                    templateId = templateId,
                    room = RoomUi(
                        key = "sample",
                        name = "Phòng mẫu",
                        iconKey = "sofa",
                        tempC = 24.5,
                        humidityPct = 58.0,
                        lightOn = true,
                        devicesOn = 2,
                        deviceCount = 5,
                        roomPowerW = 320.0,
                    ),
                    onOpen = {},
                    onToggleLight = {},
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        )
    }
}

/** Item luoi thiet bi/den: the that hoac the nguoi dung them. */
internal data class DeviceGridItem(
    val key: String,
    val device: DeviceUi?,
    val added: AddedCard?,
)

/**
 * Form sua the thiet bi/den + the them dung chung sheet phong va
 * sheet den (Dot 3): ten/icon, entity chinh + entity cong suat
 * (neu co) kem gia tri that, xoa = hidden, khoi phuc ca be mat.
 */
@Composable
internal fun DeviceCardEditSheets(
    surface: String,
    editKey: String?,
    devices: List<DeviceUi>,
    added: List<AddedCard>,
    entityStates: Map<String, HomeEntity>,
    iconKeys: List<String>,
    editTitle: String,
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
    /** Doi mau the co san/the them theo khoa luoi (entityId/added:id). */
    onChangeTemplate: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val key = editKey ?: return
    val device = devices.firstOrNull { it.entityId == key }
    val addedCard = added.firstOrNull { "added:${it.id}" == key }
    when {
        device != null -> {
            val override = cardOverrideOf(context, surface, device.entityId)
            val b = override?.entityBindings.orEmpty()
            val eff = effectiveDevice(device, override, entityStates)
            val powerId = b["power"] ?: device.powerEntityId
            CardEditSheetHost(
                title = editTitle,
                initialName = override?.name ?: device.label,
                initialIconKey = override?.iconKey ?: device.iconKey,
                fields = buildList {
                    add(
                        CardEditField(
                            key = "main",
                            label = "Entity ID",
                            entityId = b["main"] ?: device.entityId,
                            valueText = buildString {
                                append(if (eff.isOn) "Đang bật" else "Đang tắt")
                                eff.powerW?.takeIf { it > 0 }?.let {
                                    append(" · %.0f W".format(it))
                                }
                            },
                            knownEntities = knownEntityIdsForKind(
                                entityStates.keys,
                                cardKindForEntity(
                                    b["main"] ?: device.entityId,
                                ),
                                b["main"] ?: device.entityId,
                            ),
                        ),
                    )
                    if (powerId != null) {
                        add(
                            CardEditField(
                                key = "power",
                                label = "Entity công suất",
                                entityId = powerId,
                                valueText = eff.powerW
                                    ?.let { "%.0f W".format(it) } ?: "—",
                                knownEntities = knownEntityIds(
                                    entityStates.keys, listOf("sensor."),
                                    hint = "power",
                                    currentEntityId = powerId,
                                ),
                            ),
                        )
                    }
                },
                iconKeys = iconKeys,
                onDismiss = onDismiss,
                onSave = { name, iconKey, bindings ->
                    saveCardEdit(
                        context, surface, device.entityId,
                        name, iconKey, bindings,
                    )
                    onChanged()
                    onDismiss()
                },
                onDelete = {
                    hideCard(context, surface, device.entityId)
                    onChanged()
                    onDismiss()
                },
                onRestore = {
                    clearCardOverride(context, surface, device.entityId)
                    onChanged()
                    onDismiss()
                },
                onChangeTemplate = onChangeTemplate?.let { cb ->
                    {
                        onDismiss()
                        cb(device.entityId)
                    }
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
                        valueText = entityValueText(
                            entityStates[addedCard.entityIdOrEmpty],
                        ),
                        knownEntities = knownEntityIdsForKind(
                            entityStates.keys,
                            cardKindForEntity(addedCard.entityIdOrEmpty),
                            addedCard.entityIdOrEmpty,
                        ),
                    ),
                ),
                iconKeys = iconKeys,
                onDismiss = onDismiss,
                onSave = { name, iconKey, bindings ->
                    updateAddedCard(
                        context, surface,
                        addedCard.copy(
                            name = name.trim().ifEmpty { addedCard.name },
                            iconKey = iconKey.trim()
                                .ifEmpty { addedCard.iconKeyOrEmpty },
                            entityId = bindings["main"]?.trim() ?: "",
                        ),
                    )
                    onChanged()
                    onDismiss()
                },
                onDelete = {
                    removeAddedCard(context, surface, addedCard.id)
                    onChanged()
                    onDismiss()
                },
                onChangeTemplate = onChangeTemplate?.let { cb ->
                    {
                        onDismiss()
                        cb("added:${addedCard.id}")
                    }
                },
            )
        }
        else -> Unit // khoa cu (the da xoa): khong mo sheet
    }
}

/**
 * Thu vien mau den/thiet bi: preview bang chinh DeviceRow du lieu
 * gia; chon mau -> them AddedCard roi bao ve de mo form gan entity.
 */
@Composable
internal fun DeviceTemplateLibrary(
    surface: String,
    kind: String,
    defaultName: String,
    defaultIconKey: String,
    sampleLabel: String,
    onDismiss: () -> Unit,
    onAdded: (AddedCard) -> Unit,
    /** Mau dang dung (doi mau the co san); null = them the moi. */
    currentTemplateId: String? = null,
    /** Co thi chon mau ap cho the co san thay vi them the moi. */
    onPickTemplate: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    TemplateLibraryHost(
        kind = kind,
        onDismiss = onDismiss,
        currentTemplateId = currentTemplateId,
        onPick = { templateId ->
            if (onPickTemplate != null) {
                onPickTemplate(templateId)
                return@TemplateLibraryHost
            }
            val card = AddedCard(
                id = UUID.randomUUID().toString(),
                templateId = templateId,
                name = defaultName,
                iconKey = defaultIconKey,
                entityId = "",
            )
            addAddedCard(context, surface, card)
            onAdded(card)
        },
        preview = { templateId ->
            DeviceRow(
                templateId = templateId,
                d = DeviceUi(
                    entityId = "light.sample",
                    label = sampleLabel,
                    sub = "",
                    iconKey = defaultIconKey,
                    isOn = true,
                    powerW = 12.0,
                ),
                compact = true,
                onToggle = {},
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}

@Composable
private fun RoomCard(
    room: RoomUi,
    onOpen: () -> Unit,
    onToggleLight: () -> Unit,
    modifier: Modifier = Modifier,
    /** Mau the phong: gon ep cap trung, toi gian ep cap hep (iOS). */
    templateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    // Chan nested clickable: trong Compose nut con + the cha deu fire onClick
    // khi bam nut den. Nut con ghi timestamp, the cha bo qua tap trong 400ms
    // sau do (fix 2026-09-30).
    var lastLightTapMs by remember { mutableLongStateOf(0L) }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .pressMorphCard(
                pressedScale = 0.95f,
                corner = M3ETokens.Corner.Card,
                pressedCorner = M3ETokens.Corner.SheetInner,
                onClick = {
                    if (SystemClock.uptimeMillis() - lastLightTapMs > 400) {
                        haptic(); onOpen()
                    }
                },
            )
            .background(
                if (room.lightOn) cs.primaryContainer
                else cs.surfaceContainerHighest,
            )
    ) {
          BoxWithConstraints {
            // Cap be rong (v112 iOS): the hep 3-4/dong thi icon/spacer/
            // nhiet do thu theo, khong tran thanh phan.
            val templateCompact = templateId.isCompactTemplate()
            val templateMinimal = templateId.isMinimalTemplate()
            val narrow = templateMinimal || maxWidth < 150.dp
            // NGUYEN TAC TU RESIZE (user 18:31): moi thanh phan trong
            // the scale theo ti le be rong the so voi the chuan 176dp
            // (2/dong), san 0,55. The hep thi icon/chu/khoang cach
            // cung thu theo ti le, khong thanh phan nao giu nguyen
            // kich thuoc chuan gay tran/che noi dung.
            // Mau gon/toi gian ep ti le thanh phan xuong cap trung/hep
            // bat ke mat do hang (iOS tier: compact=.medium disc 36,
            // minimal=.narrow disc 32 so voi chuan 48).
            // Mau cau truc v120/v121 (light row/ring/column, device
            // row/meter/sentence, climate dial/stepper/compare/
            // sentence, camera viewfinder/row/badge, sensor hero/
            // row/timeline, minimal moi chung): render qua
            // AddedCardTile — cung duong voi preview thu vien va the
            // them, preview = ap that. standard giu DeviceRow cu;
            // the mo rong (expandedContent) giu duong cu de khong
            // mat noi dung mo rong.
            val deviceLayout = templateId.templateLayout()
            if (deviceLayout != null && deviceLayout != "standard" &&
                expandedContent == null
            ) {
                val powerText = d.powerW?.takeIf { d.isOn && it > 0 }
                    ?.let { w ->
                        if (w >= 1000) "%.1f kW".format(w / 1000)
                        else "%.0f W".format(w)
                    }
                AddedCardTile(
                    card = AddedCard(
                        id = d.entityId,
                        templateId = templateId ?: "",
                        name = d.label,
                        iconKey = d.iconKey,
                        entityId = d.entityId,
                    ),
                    stateText = buildString {
                        append(
                            when {
                                contactOpen == true -> "Đang mở"
                                contactOpen == false -> "Đang đóng"
                                d.isOn -> "Đang bật"
                                else -> "Đang tắt"
                            },
                        )
                        if (powerText != null) append(" · $powerText")
                        if (!roomLabel.isNullOrBlank()) {
                            append(" · $roomLabel")
                        }
                    },
                    isOn = d.isOn,
                    onToggle = if (contactOpen == null) onToggle else null,
                    modifier = Modifier.fillMaxSize(),
                )
                return@BoxWithConstraints
            }
            val s = (maxWidth / 176.dp).coerceIn(0.55f, 1f)
                .let {
                    when {
                        templateMinimal -> minOf(it, 0.67f)
                        templateCompact -> minOf(it, 0.75f)
                        else -> it
                    }
                }
            // Mau phong v120/v121 (5 mau cau truc): row/tempHero/
            // attention/minimal render rieng nhu iOS HomeRooms
            // templateContent, preview thu vien = the that nay.
            // standard (va id la) di duong cu ben duoi. Thanh phan
            // scale theo s (nguyen tac tu resize user 18:31).
            val roomLayout = templateId.templateLayout()
            if (roomLayout in setOf(
                    "row", "tempHero", "attention", "minimal",
                )
            ) {
                val nameColor = if (room.lightOn) {
                    cs.onPrimaryContainer
                } else {
                    cs.onSurface
                }
                val subColor = if (room.lightOn) {
                    cs.onPrimaryContainer.copy(alpha = 0.75f)
                } else {
                    cs.onSurfaceVariant
                }
                val metaText = buildString {
                    append("${room.deviceCount} thiết bị")
                    append(" · ${room.devicesOn} bật")
                    if (room.roomPowerW > 0) {
                        append(" · " + formatRoomPowerText(room.roomPowerW))
                    }
                }
                @Composable
                fun roomDisc(discDp: Float, glyphDp: Float) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(discDp.dp)
                            .clip(CircleShape)
                            .background(
                                if (room.lightOn) cs.primary
                                else cs.surfaceContainer,
                            )
                            .pressMorph(pressedScale = 0.85f) {
                                lastLightTapMs =
                                    SystemClock.uptimeMillis()
                                haptic()
                                onToggleLight()
                            },
                    ) {
                        MsIcon(
                            M3EIcons.room(room.iconKey), null,
                            tint = if (room.lightOn) cs.onPrimary
                            else cs.onSurfaceVariant,
                            modifier = Modifier.size(glyphDp.dp),
                        )
                    }
                }
                @Composable
                fun roomName(sizeSp: Float, center: Boolean = false) {
                    com.smarthome.hume.core.ui.components.MarqueeText(
                        text = room.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = sizeSp.sp,
                            lineHeight = (sizeSp * 1.219f).sp,
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = nameColor,
                        modifier = if (center) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier
                        },
                    )
                }
                @Composable
                fun roomMeta(sizeSp: Float = 11f) {
                    Text(
                        metaText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = sizeSp.sp,
                            lineHeight = (sizeSp * 1.219f).sp,
                            fontFeatureSettings = "",
                        ),
                        fontWeight = FontWeight.Medium,
                        color = subColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                when (roomLayout) {
                    "row" -> Row(
                        modifier = Modifier.padding(
                            horizontal = (12f * s).dp,
                            vertical = (12f * s).dp,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            (10f * s).dp,
                        ),
                    ) {
                        roomDisc(
                            if (maxWidth < 110.dp) 34f else 42f * s,
                            if (maxWidth < 110.dp) 18f else 21f * s,
                        )
                        Column(Modifier.weight(1f)) {
                            roomName(if (maxWidth < 110.dp) 12f else 14f * s)
                            roomMeta(11f)
                        }
                        room.tempC?.let { t ->
                            NumberFlowText(
                                value = t,
                                format = { "%.0f°".format(Locale.US, it) },
                                style = MaterialTheme.typography
                                    .headlineMedium.copy(
                                        fontSize = (if (maxWidth < 110.dp) {
                                            19f
                                        } else {
                                            24f * s
                                        }).sp,
                                        lineHeight = TextUnit.Unspecified,
                                        fontFeatureSettings = "",
                                    ),
                                fontWeight = FontWeight.Light,
                                color = nameColor,
                            )
                        }
                    }
                    "tempHero" -> Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = (12f * s).dp,
                                vertical = (14f * s).dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            roomDisc(34f * s, 18f * s)
                            Spacer(Modifier.weight(1f))
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (room.lightOn) cs.primary
                                        else cs.onSurfaceVariant
                                            .copy(alpha = 0.45f),
                                    ),
                            )
                        }
                        val t = room.tempC
                        if (t != null) {
                            NumberFlowText(
                                value = t,
                                format = { "%.1f°".format(Locale.US, it) },
                                style = MaterialTheme.typography
                                    .displaySmall.copy(
                                        fontSize = (if (maxWidth < 110.dp) {
                                            34f
                                        } else {
                                            46f * s
                                        }).sp,
                                        lineHeight = TextUnit.Unspecified,
                                        fontFeatureSettings = "",
                                    ),
                                fontWeight = FontWeight.Light,
                                color = nameColor,
                            )
                        } else {
                            Text(
                                "Không rõ",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = subColor,
                            )
                        }
                        roomName(14f * s, center = true)
                        roomMeta(12f)
                    }
                    "attention" -> Column(
                        modifier = Modifier.padding(
                            horizontal = (14f * s).dp,
                            vertical = (14f * s).dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            roomDisc(40f * s, 20f * s)
                            Spacer(Modifier.weight(1f))
                            Box(
                                Modifier
                                    .size((38f * s).dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (room.lightOn) cs.primary
                                        else cs.surfaceContainer,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${room.devicesOn}",
                                    style = MaterialTheme.typography
                                        .titleMedium.copy(
                                            fontSize = (18f * s).sp,
                                        ),
                                    fontWeight = FontWeight.Bold,
                                    color = if (room.lightOn) cs.onPrimary
                                    else cs.onSurfaceVariant,
                                )
                            }
                        }
                        roomName(17f * s)
                        Text(
                            if (room.lightOn) {
                                "Đang có ${room.devicesOn} thiết bị bật"
                            } else {
                                "Ổn · không thiết bị nào bật"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = subColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        room.tempC?.let { t ->
                            Text(
                                "%.1f° · %s".format(Locale.US, t, metaText),
                                style = MaterialTheme.typography.bodySmall
                                    .copy(fontSize = 11.sp),
                                fontWeight = FontWeight.Medium,
                                color = subColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    else -> Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = (10f * s).dp,
                                vertical = (14f * s).dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        roomDisc(
                            if (maxWidth < 110.dp) 46f else 58f * s,
                            if (maxWidth < 110.dp) 24f else 29f * s,
                        )
                        roomName(
                            if (maxWidth < 110.dp) 12f else 14f * s,
                            center = true,
                        )
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (room.lightOn) cs.primary
                                    else cs.onSurfaceVariant
                                        .copy(alpha = 0.45f),
                                ),
                        )
                    }
                }
                return@BoxWithConstraints
            }
            Column(
                Modifier.padding(
                    horizontal = (16f * s).dp,
                    vertical = (20f * s).dp,
                ),
            ) {
                // Hang tren: icon phong trai + nhiet do DAY PHAI (A8, iOS
                // v89: mep phai so cach mep phai the = icon cach mep trai
                // = 16dp doi xung).
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Nut den 48px (icon phong): tat = surfaceContainer, bat = primary
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size((48f * s).dp)
                            .clip(CircleShape)
                            .background(
                                if (room.lightOn) cs.primary else cs.surfaceContainer,
                            )
                            .pressMorph(pressedScale = 0.85f) {
                                lastLightTapMs = SystemClock.uptimeMillis()
                                haptic()
                                onToggleLight()
                            },
                    ) {
                        MsIcon(
                            M3EIcons.room(room.iconKey), null,
                            tint = if (room.lightOn) cs.onPrimary
                            else cs.onSurfaceVariant,
                            modifier = Modifier.size((24f * s).dp),
                        )
                    }
                    // Nhiet do sat icon; do chinh xac chuoi de chon co chu lon nhat
                    // vua phan rong, tranh tran o ca nhiet do am tren the hep.
                    val temp = room.tempC
                    if (temp != null) {
                        val temperatureText = if (templateCompact || templateMinimal) {
                            "%.0f°".format(Locale.US, temp)
                        } else {
                            "%.1f°".format(Locale.US, temp)
                        }
                        val textMeasurer = rememberTextMeasurer()
                        val baseTemperatureStyle = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Light,
                            // (2026-11-17) iOS tempValue khong co tnum
                            // (M3ETheme.swift:135) — bo tnum tang bien an toan.
                            fontFeatureSettings = "",
                        )
                        BoxWithConstraints(
                            contentAlignment = Alignment.CenterEnd,
                            // Cung slot cao 48dp voi icon; spacer 25dp phia duoi
                            // tao cung khoang cach den tieu de cho ca icon va gia tri.
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = M3ETokens.Spacing.RowGap)
                                .height(M3ETokens.Icon.IconBoxLarge),
                        ) {
                            val maxTextWidthPx = with(androidx.compose.ui.platform.LocalDensity.current) {
                                maxWidth.roundToPx()
                            }
                            // A8: 32sp light nhu iOS tempValue; thu dan chi khi tran slot hep.
                            val temperatureFontSize = listOf(26, 24, 22, 20, 18, 16, 14, 12, 11, 10).map { (it * s).toInt().coerceAtLeast(10) }.distinct()
                                .firstOrNull { fontSize ->
                                    val candidateStyle = baseTemperatureStyle.copy(
                                        fontSize = fontSize.sp,
                                        lineHeight = M3ETokens.naturalLineHeight(fontSize.sp),
                                    )
                                    !textMeasurer.measure(
                                        text = AnnotatedString(temperatureText),
                                        style = candidateStyle,
                                        overflow = TextOverflow.Clip,
                                        softWrap = false,
                                        maxLines = 1,
                                        constraints = Constraints(maxWidth = maxTextWidthPx),
                                    ).hasVisualOverflow
                                }?.sp ?: M3ETokens.Text.BodySmall.fontSize
                            // A3 NumberFlow: nhiet do cuon digit nhu iOS.
                            com.smarthome.hume.core.ui.components.NumberFlowText(
                                value = temp,
                                format = {
                                    if (templateCompact || templateMinimal) {
                                        "%.0f°".format(Locale.US, it)
                                    } else {
                                        "%.1f°".format(Locale.US, it)
                                    }
                                },
                                style = baseTemperatureStyle.copy(
                                    fontSize = temperatureFontSize,
                                    lineHeight = M3ETokens.naturalLineHeight(temperatureFontSize),
                                ),
                                fontWeight = if (narrow) FontWeight.Normal else FontWeight.Light,
                                color = if (room.lightOn) cs.onPrimaryContainer
                                else cs.onSurface,
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
                // Khoang cach icon-ten phong 25dp (iOS: Spacer().frame(height: 25))
                Spacer(
                    Modifier.height(
                        when {
                            templateMinimal -> 6.dp
                            templateCompact -> (14f * s).dp
                            else -> (24f * s).dp
                        },
                    ),
                )
                // (2026-11-17) Ten phong ghim fontScale = 1f nhu subtitle:
                // iOS Font.custom 14pt cung, khong scale theo Dynamic Type
                // (o fontScale 1,15 ten dai nhat 144,4dp > slot 140dp va
                // bat dau cuon, trong khi iOS khong bao gio cuon).
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = LocalDensity.current.density,
                        fontScale = 1f,
                    ),
                ) {
                    com.smarthome.hume.core.ui.components.MarqueeText(
                        text = room.name,
                        // 16:31 user: ten phong be lai vua the (14->13sp).
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = if (templateMinimal) {
                                12.sp
                            } else {
                                (13f * s).coerceAtLeast(10f).sp
                            },
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = if (room.lightOn) cs.onPrimaryContainer
                        else cs.onSurface,
                    )
                }
                // (GAP-27) Sub luon "N thiet bi · M bat · power" khi co
                // cong suat, nhu iOS HomeRooms.swift:224-225.
                // (2026-11-17, the phong trang chinh: cong suat bi che)
                // NGUYEN NHAN DO THAT: sub la 1 Text duy nhat, maxLines=1 +
                // Ellipsis o CUOI — cong suat nam cuoi chuoi nen bat cu tran
                // nao cung an mat no truoc. Do that bang Montserrat-Medium
                // 12 (file iOS Hume/Fonts/Montserrat-Medium.ttf, cung font
                // Android tai qua Google Fonts): "5 thiết bị · 3 bật · 816W"
                // = 136.5pt; Android them tnum (bodySmall co
                // fontFeatureSettings="tnum", iOS M3EType khong co) lam
                // "816" rong them toi +4.4 (tabular = rong so 0) -> 140.9dp. Slot chu Android:
                // (411 - 18*2 - 12)/2 - 14*2 = 153.5dp — vua o fontScale
                // 1.0 (thua 12.6dp) nhung vo o fontScale >= ~1.09, trong khi
                // iOS chu 12pt CUNG (Font.custom khong scale theo Dynamic
                // Type) + slot 144pt nen van vua. Man hinh khong phai ly do:
                // S26U 411dp con RONG hon iPhone 402pt, the Android
                // (181.5dp) rong hon the iOS (172pt).
                // FIX: tach sub thanh Row — phan dem weight(1f) + Ellipsis,
                // phan cong suat co dinh, KHONG bao gio bi cat. O fontScale
                // 1.0 render giong het 1 Text cu (cung chuoi, cung style);
                // khi chu phong to, chi phan dem bi "...", cong suat van
                // hien du. Khong thu nho chu, khong cat thong tin.
                val subColor = if (room.lightOn) cs.onPrimaryContainer
                else cs.onSurfaceVariant
                // (2026-11-17, sub van bi "1 ..." — anh 4870, ban 04b900e)
                // iOS M3EType.bodySmall KHONG co tnum; Android bodySmall co
                // fontFeatureSettings="tnum" (theme toan cuc, HumeM3ETheme.kt)
                // lam so rong them (tabular = rong so 0). Do that bang
                // Montserrat-Medium 12 (fontTools, UPM 1000), slot S26U 140dp
                // (the 168dp - padding 14x2): "2 thiet bi · 1 bat · 537W"
                // tnum = 143.2dp VUOT 3.2dp -> "..." an "bat"; bo tnum =
                // 135.4dp VUA (thua 4.6dp). "7 thiet bi · 5 bat · 1,2kW":
                // 145.3 -> 138.7dp vua. Ghi de CUC BO o sub nay (style
                // copy), khong doi theme — tnum toan cuc giu cho cac cho
                // khac can so thang hang. Row tach (7f2ab6b) giu nguyen:
                // truong hop cuc doan ("9 thiet bi · 9 bat · 9999W" = 147.6dp
                // ca khi bo tnum) thi chi phan dem bi "...", cong suat van
                // hien — iOS slot 144pt cung cat chuoi nay.
                val subStyle = MaterialTheme.typography.bodySmall.copy(
                    fontFeatureSettings = "",
                    // (2026-11-17) lineHeight tu nhien 14,6sp (= 12 x 1,219):
                    // M3 bodySmall 16dp thua 1,4dp/the so voi iOS.
                    lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                )
                // (2026-11-17, LỖI 3 vòng fix 2: sub vẫn bị "N ..." — ảnh 4842)
                // iOS sub thẻ phòng là Font.custom 12pt CỨNG (M3EType.bodySmall,
                // HomeRooms.swift:223-229 + M3ETheme.swift:143: f(12, .medium) ->
                // Font.custom, không scale theo Dynamic Type), slot 144pt nên
                // "7 thiết bị · 5 bật · 1,2kW" ~139pt luôn vừa. Android bodySmall
                // là 12.sp nên scale theo fontScale hệ thống: ở fontScale > 1.0,
                // Row tách của fix 7f2ab6b giữ được công suất nhưng phần đếm
                // weight(1f) vẫn bị "..." ("5 ..." trong ảnh). Ghim fontScale =
                // 1f CHỈ cho sub này để render đúng 12sp như iOS 12pt ở mọi cỡ
                // chữ hệ thống. Không đổi chuỗi (đã là dạng ngắn "bật" như iOS),
                // không thu nhỏ chữ, không đổi layout.
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = LocalDensity.current.density,
                        fontScale = 1f,
                    ),
                ) {
                    // (2026-11-17, sub van bi "N ..." khi cong suat >= 2,0kW)
                    // Slot 140dp; "7 thiet bi · 7 bat · 2,0kW" = 142,5dp,
                    // "4 thiet bi · 4 bat · 2,0kW" = 144,2dp ngay ca khi da
                    // bo tnum; iOS vua duoc chi nho slot 163pt. Thu chu
                    // xuong 11sp CHI khi do thay tran (pattern nhiet do):
                    // ca xau nhat 144,2 -> 132,2dp vua, ca cuc doan
                    // 147,6 -> 135,3dp vua. lineHeight giu 14,6sp ca 2 co
                    // de chieu cao the khong doi khi doi co.
                    val textMeasurer = rememberTextMeasurer()
                    // The hep (4/dong): rut gon chu de khong ellipsis
                    // an mat phan bat/cong suat.
                    val countPart = if (templateMinimal) {
                        // Toi gian: meta chi cham trang thai + so bat.
                        "● ${room.devicesOn} bật"
                    } else if (templateCompact && room.roomPowerW > 0) {
                        "${room.deviceCount} tb · ${room.devicesOn} bật"
                    } else if (templateCompact) {
                        "${room.deviceCount} tb · ${room.devicesOn} bật"
                    } else if (s < 0.65f && room.roomPowerW > 0) {
                        "${room.deviceCount} · ${room.devicesOn} bật"
                    } else if (s < 0.65f) {
                        "${room.deviceCount} tb · ${room.devicesOn} bật"
                    } else {
                        "${room.deviceCount} thiết bị · ${room.devicesOn} bật"
                    }
                    val fullSub = if (!templateMinimal && room.roomPowerW > 0) {
                        countPart + " · " + formatRoomPowerText(room.roomPowerW)
                    } else {
                        countPart
                    }
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val maxWpx = with(LocalDensity.current) {
                            maxWidth.roundToPx()
                        }
                        val subFontSize = if (textMeasurer.measure(
                            text = AnnotatedString(fullSub),
                            style = subStyle,
                            overflow = TextOverflow.Clip,
                            softWrap = false,
                            maxLines = 1,
                            constraints = Constraints(maxWidth = maxWpx),
                        ).hasVisualOverflow) (12f * s).coerceAtLeast(9f).sp else (12f * s).coerceAtLeast(9f).sp
                        val sizedSubStyle = subStyle.copy(fontSize = subFontSize)
                        if (!templateMinimal && room.roomPowerW > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    countPart,
                                    style = sizedSubStyle,
                                    fontWeight = FontWeight.Medium,
                                    color = subColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    " · " + formatRoomPowerText(room.roomPowerW),
                                    style = sizedSubStyle,
                                    fontWeight = FontWeight.Medium,
                                    color = subColor,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        } else {
                            Text(
                                countPart,
                                style = sizedSubStyle,
                                fontWeight = FontWeight.Medium,
                                color = subColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                    }
          }
                }
            }
        }
    }

/** Tay cam keo sheet (.grab 44x5). Dung chung cho RoomSheet + cac sheet trong Overlays. */
@Composable
internal fun GrabHandle() {
    Box(
        modifier = Modifier
            .padding(top = M3ETokens.Spacing.Xs, bottom = M3ETokens.Spacing.Lg)
            .size(44.dp, 5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.outline),
    )
}

/**
 * Sheet chi tiet phong theo demo rev12 (.sheet): nen surfaceContainer,
 * grab, tieu de 24px/500 + dong sub "N thiet bi · M dang bat" 12px/500.
 * Dung ModalBottomSheet cua M3 de giu day du chuc nang (keo dong, scrim...).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomSheet(
    room: RoomUi,
    notifications: List<HomeNotification>,
    onDismiss: () -> Unit,
    onToggle: (String) -> Unit,
    onClimateTemp: (String, Double) -> Unit,
    onHvacMode: (String, String) -> Unit,
    onToggleClimate: (String) -> Unit,
    // (Batch D, GAP-07) Trang thai tho HA + hanh dong cho the mo rong.
    entityStates: Map<String, com.smarthome.hume.core.model.HomeEntity> = emptyMap(),
    expandedActions: ExpandedActions = ExpandedActions(),
) {
    val cs = MaterialTheme.colorScheme
    // Dot 3: chinh sua the thiet bi trong sheet phong + override the
    // phong (nhiet do/do am/dieu hoa) ap vao env tile + ClimateCard.
    val context = LocalContext.current
    val deviceSurface = "room_devices_" + room.key
    var customVersion by remember { mutableIntStateOf(0) }
    var editDeviceKey by remember { mutableStateOf<String?>(null) }
    var showDeviceLibrary by remember { mutableStateOf(false) }
    var templateTargetKey by remember { mutableStateOf<String?>(null) }
    var menuDeviceKey by remember { mutableStateOf<String?>(null) }
    var menuDeviceAnchor by remember {
        mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    }
    var deleteDeviceKey by remember { mutableStateOf<String?>(null) }
    var devicesEditMode by remember { mutableStateOf(false) }
    // v118 muc 7: form sua nhiet do/do am ngay trong sheet phong.
    var showRoomEdit by remember { mutableStateOf(false) }
    // Menu an giu yen 2s cho tile nhiet/am + the dieu hoa (truoc day
    // tile mo thang form, dieu hoa khong co menu). Neo rect de menu
    // hien tren sheet, cung tang compose trong ModalBottomSheet.
    var envMenuAnchor by remember {
        mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    }
    var climateMenuAnchor by remember {
        mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    }
    var showRoomLibrary by remember { mutableStateOf(false) }
    var deleteClimate by remember { mutableStateOf(false) }
    val customV = customVersion
    val roomOverride = remember(customV, room.key) {
        cardOverrideOf(context, HOME_ROOMS_SURFACE, room.key)
    }
    val effRoom = effectiveRoom(room, roomOverride, entityStates)
    // Rebind dieu hoa: entity moi co trong entityStates thi dung
    // trang thai/nhiet do/mode cua no, cong suat giu cua dieu hoa cu.
    val effClimate: ClimateUi? = run {
        val boundId = roomOverride?.entityBindings?.get("climate")
            ?.takeIf { it.isNotBlank() && it != room.climate?.entityId }
        val bound = boundId?.let { entityStates[it] }
        if (boundId != null && bound != null) {
            ClimateUi(
                entityId = boundId,
                currentTemp = (bound.attributes["current_temperature"]
                    as? JsonPrimitive)?.doubleOrNull,
                targetTemp = (bound.attributes["temperature"]
                    as? JsonPrimitive)?.doubleOrNull,
                hvacMode = bound.state,
                isOn = bound.state != "off" && bound.state != "unavailable",
                modes = (bound.attributes["hvac_modes"] as? JsonArray)
                    ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                    ?.filter { it != "off" }
                    .orEmpty(),
                powerW = room.climate?.powerW,
            )
        } else {
            room.climate
        }
    }
    val deviceOverrides = remember(customV, room.devices) {
        room.devices.associate {
            it.entityId to cardOverrideOf(context, deviceSurface, it.entityId)
        }
    }
    val addedDevices = remember(customV, room.key) {
        addedCardsOf(context, deviceSurface)
    }
    // Thiet bi dang mo rong (tap don vao cum icon+ten) — 1 the mo 1 luc,
    // nho theo entityId nhu iOS expandedDevice (HomeRooms.swift).
    var expandedDeviceId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    // Vi tri item cua thiet bi trong LazyColumn (N-07: header da doi ra
    // dai co dinh nen khong con item header): env(0) + climate?(1) +
    // tieu de "Thiet bi"(1) + vi tri thiet bi.
    val deviceItemIndex: (String) -> Int = { id ->
        val base = 1 + (if (room.climate != null) 1 else 0) +
            (if (room.devices.isNotEmpty()) 1 else 0)
        base + room.devices.indexOfFirst { it.entityId == id }
    }
    // Mo xong cuon giu the o DAU khung nhin (iOS: delay 100ms + scrollTo
    // anchor .top + re-check expandedDevice — neo .center cat 2 dau khi
    // the cao hon man hinh, fix iOS c45e206).
    LaunchedEffect(expandedDeviceId) {
        val id = expandedDeviceId ?: return@LaunchedEffect
        delay(100)
        if (expandedDeviceId != id) return@LaunchedEffect
        val idx = deviceItemIndex(id)
        if (idx >= 0) listState.animateScrollToItem(idx)
    }
    // Thiet bi switch dang cho xac nhan tat (bao ve Zigbee mesh, port iOS 0e855dd).
    // (N-07b) Chieu cao sheet tinh TU MAN HINH (screenHeightDp * 0.85),
    // khong dung fillMaxHeight(0.85f): fillMaxHeight lay ti le theo
    // constraint noi dung ma M3 cap cho ModalBottomSheet.
    // (N-07d) Chieu cao sheet = 0.85 * screenHeightDp, KHONG tru inset nua.
    // Do lai tu anh that (ti le that 2.633 px/dp — grab 44dp = 115.7px,
    // bo 60dp = 158.0px, rong anh 1011px / man 384dp; S26U 1440x3120 @
    // density 3.75 -> man 384x832dp, khop probe SM-S948B):
    // - Anh 1011x2048 bi cat ~39.5dp tren (status bar: status_bar_height_
    //   portrait 7.54mm ~ 148px ~ 39.5dp; anh khong thay status bar) nen
    //   "top gap 93dp" tinh tu mep anh la SAI. Gap that 4848 = 223.5px /
    //   2.633 + 39.5 = 124.4dp; mo hinh: content 0.85*832 - 14.8 = 692.4
    //   + B (M3 cong them, do duoc 14.8dp) = 707.2 -> gap 124.8dp. Anh
    //   4840 khop y he: 184.5px/2.633 + 39.5 = 109.6dp vs mo hinh
    //   832 - (707.2 + 14.8) = 110.0dp. "Lech ~31dp" = 39.5 (crop tren
    //   bi bo qua) - 8.6 (sai ti le 2.46 thay vi 2.633) — khong con phan
    //   lech nao chua giai thich. May dung cu chi nen B = navRead = ~15dp
    //   (KHONG phai 48dp); vong 2 da dat 124dp, khong phai 93dp.
    // - Phep tru vong 2 (614c381) chi dung nho B (M3 doc trong Dialog)
    //   == navRead (doc o activity): doi che do nav, IME mo (mac dinh
    //   modalWindowInsets gom ca IME), hay M3 doi dinh nghia thi lech
    //   lai. Cach ben: tu nam contentWindowInsets = 0 (M3 khong cong
    //   them gi — pattern chinh thuc trong doc M3 "Use Material 3
    //   insets"), va do nav inset TRONG Dialog. RoomSheet khong co o
    //   nhap lieu nen tat IME padding la an toan. So "826dp" o comment
    //   cu khong co nguon goc do duoc (0.15*826 = 123.9dp, van ~124dp);
    //   mo hinh anh khop 832dp.
    // (fix 3d, 2026-11-17 — BAN CHOT theo anh iOS user gui 19:27)
    // The nam TREN navbar (che navbar) — dung nhu iOS; ModalBottomSheet
    // (Dialog) da dat the tren navbar, GIU nguyen, khong refactor.
    // 3 canh (2 ben + day) cach deu mep man hinh 8dp (tinh toi bounding
    // box). Bo 20dp ca 4 goc (user 20:44: bo 14dp van be so voi bo
    // man hinh, cho len 20dp). 14dp la gia tri dong tam (R_man Samsung
    // 22dp - khe 8dp) nhung nhin van be nen user chot 20dp truc quan.
    // KHONG copy bo 60pt cua iOS — man Samsung bo khac iPhone (man
    // iPhone bo ~60pt, man S26U bo ~22dp). Chieu cao the theo iOS
    // (user 19:44: the Android cao hon
    // iOS): the iOS cao 737pt/956pt = 77%, top gap 211pt/956pt = 22%
    // (do tu anh iOS 19:27) → top gap Android = 22% * 832dp = 183dp,
    // the cao 641dp = 77%. Kich thuoc the suy ra tu gia tri runtime
    // (KHONG hardcode 411/826): rong = screenW - 2*8,
    // cao = screenH - 183 - 8.
    val screenH = LocalConfiguration.current.screenHeightDp.dp
    val sheetMargin = M3ETokens.Spacing.Sm
    val topGap = M3ETokens.Height.SheetTopGap
    // (18/11, user 11:25 + anh Phong tam: sheet cao co dinh thua ~275dp
    // trang duoi hang cuoi) cardH cu = screenH - topGap - 8dp ep CUNG
    // 641dp (S26U 832dp) bat ke noi dung: LazyColumn fillMaxSize trong
    // the cao co dinh nen noi dung it van thua gan nua sheet trang.
    // Do lai noi dung mau Phong tam (2 EnvTile 70dp + 2 DeviceRow 70dp):
    // 93 (top inset = dai header) + 70 + 6 + 21,1 ("Thiet bi": pad 4dp +
    // LH 17,1) + 6 + 70 + 6 + 70 + 24 (Spacer cuoi) = ~366dp — thua
    // 641 - 366 = ~275dp, khop anh (trang thua ~1/2 sheet).
    // FIX: maxCardH chi la TRAN (top gap 183dp GIU NGUYEN lam gioi han
    // tren); the om noi dung nho heightIn(max) tren ca Box lan LazyColumn
    // (LazyColumn khong fillMaxSize nua) — noi dung it thi the thap
    // xuong, noi dung dai vuot tran thi LazyColumn cuon ben trong nhu cu.
    // Khoang trong duoi noi dung cuoi = Spacer 24dp cuoi list (giu
    // nguyen, nam trong khoang 16-24dp user chap nhan) + margin day 8dp.
    val maxCardH = screenH - topGap - sheetMargin
    // Dai header co dinh KHONG co chieu cao co dinh: title 24sp khong
    // ghim fontScale (chi sub ghim 1f) va ten dai/font lon thi title
    // xuong 2 dong — header that cao hon inset cung 93dp thi title+sub
    // de len tile nhiet do/do am (anh user 03:11 02/01). Do header
    // that: chi khi vuot 81dp (= 93 - khe 12) moi ghi state va noi
    // inset/fade theo header + 12dp; font chuan header ~77,6dp nen
    // inset giu nguyen 93dp, khong them recompose luc mo sheet.
    val sheetDensity = LocalDensity.current
    var headerOverflowPx by remember { mutableIntStateOf(0) }
    val headerInset = if (headerOverflowPx > 0) {
        with(sheetDensity) { headerOverflowPx.toDp() } + 12.dp
    } else {
        93.dp
    }
    // Uoc luong cao the compact theo BE RONG THAT cua o 2/dong trong
    // sheet (man - margin 2*8 - padding 2*20 - khe 12, chia 2; S26U
    // 384dp -> o 158dp, scale 158/176 = 0,90) va cong thuc cell
    // compact o DeviceRow (padV/disc/ten/trang thai scale theo o,
    // chu nhan fontScale). Uoc luong cu 109dp la cao o the chuan
    // 176dp (scale 1) — thua ~11,5dp/hang so voi the that ~97,5dp,
    // luoi spring co lai giua animation mo sheet (khung user 03:11).
    val estCardW = (LocalConfiguration.current.screenWidthDp.dp -
        sheetMargin * 2 - M3ETokens.Spacing.Xl * 2 - 12.dp) / 2
    val estScale = (estCardW / 176.dp).coerceIn(0.55f, 1f)
    val estCardH = run {
        val s = estScale
        val fs = sheetDensity.fontScale
        val padV = (13f * s).coerceAtLeast(7f)
        val disc = (38f * s).coerceAtLeast(26f)
        val nameTop = (10f * s).coerceAtLeast(6f)
        val nameLH = (14f * s).coerceAtLeast(11f) * 1.219f * fs
        val statusTop = (3f * s).coerceAtLeast(2f)
        val statusLH = (12f * s).coerceAtLeast(10f) * 1.219f * fs
        (padV * 2 + disc + nameTop + nameLH + statusTop + statusLH).dp
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        // (fix 3d) Container M3 TRONG SUOT + hinh chu nhat: the NHIN THAY
        // ve BEN TRONG content (bo 20dp ca 4 goc, nen surfaceContainer).
        // Ly do: M3 neo day container vao mep duoi man hinh va container
        // full-width — muon the noi cach mep 8dp thi container phai trong
        // suot, the that nam trong. Shape container de chu nhat co tinh:
        // neu de bo 20dp, Surface cat content theo shape se cat vao goc
        // cua the. Scrim + vuot dong cua M3 giu nguyen.
        shape = RectangleShape,
        containerColor = Color.Transparent,
        // (N-07d) Tu kiem soat inset: M3 khong cong them bottom inset
        // (mac dinh modalWindowInsets = bottom insets, ap qua
        // windowInsetsPadding duoi content) — ly do xem (N-07d) o tren.
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        // (N-07) Khong dung dragHandle slot cua M3: GrabHandle nam trong
        // dai header co dinh de fade 93dp phu kin tu dinh sheet nhu iOS
        // (GrabHandle + header trong VStack co dinh, HomeRooms.swift:376-377).
        dragHandle = null,
    ) {
        Column(
            Modifier.fillMaxWidth(),
        ) {
            // The noi: rong = screenW - 2*8, cao = min(noi dung, maxCardH)
            // (om noi dung, tran = screenH - 183 - 8 — xem maxCardH o tren),
            // bo 20dp CA 4 GOC (user chot 20:44, xem (fix 3d) o tren),
            // nen surfaceContainer.
            Box(
                Modifier
                    .padding(horizontal = sheetMargin)
                    .fillMaxWidth()
                    .heightIn(max = maxCardH)
                    .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                    .background(LocalHumeExtraColors.current.pageBackground),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxCardH)
                        .padding(horizontal = M3ETokens.Spacing.Xl),
                    // (N-07) Top inset = dai header co dinh + khe 12dp
                    // (mac dinh 93dp = 25 GrabHandle + 56 header + 12;
                    // header do that cao hon thi inset noi theo —
                    // xem headerInset o tren) de tile dau tien bat dau
                    // duoi header (iOS HomeRooms.swift:355).
                    // Bottom trong the = 0dp: noi dung cuoi cach day the
                    // 24dp nho item Spacer cuoi list.
                    contentPadding = PaddingValues(top = headerInset, bottom = 0.dp),
                    // (2026-11-18) Giam 6dp: khe doc giua cac the con 12->6dp (user 10:14).
                    verticalArrangement = Arrangement.spacedBy(M3ETokens.RoomSheet.CardGap),
                ) {
                // 2 tile nhiet do / do am (.shenv .tile: khong press morph)
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.RowGap)) {
                        Box(
                            Modifier.weight(1f)
                                .com.smarthome.hume.core.ui.components
                                    .cardLongPressMenu { rect ->
                                        envMenuAnchor = rect
                                    },
                        ) {
                        EnvTile(
                            icon = Icons.Outlined.Thermostat, label = "Nhiệt độ",
                            // Dot 2B: so EnvTile NumberFlow (format giu
                            // nguyen chuoi cu); null -> "—" nhu cu.
                            value = effRoom.tempC,
                            format = { "%.1f°".format(Locale.US, it) },
                            container = cs.primaryContainer,
                            onContainer = cs.onPrimaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        }
                        Box(
                            Modifier.weight(1f)
                                .com.smarthome.hume.core.ui.components
                                    .cardLongPressMenu { rect ->
                                        envMenuAnchor = rect
                                    },
                        ) {
                        EnvTile(
                            icon = Icons.Outlined.WaterDrop, label = "Độ ẩm",
                            value = effRoom.humidityPct,
                            format = { "%.0f%%".format(it.coerceIn(0.0, 100.0)) },
                            // A16 (iOS v94): icon do am theo primary nhu nhiet do.
                            container = cs.primaryContainer,
                            onContainer = cs.onPrimaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        }
                    }
                }
                // Dieu hoa (da ap rebind tu form sua the phong)
                effClimate?.takeIf {
                    deviceOverrides[it.entityId]?.hidden != true
                }?.let { c ->
                    item {
                        Box(
                            Modifier.com.smarthome.hume.core.ui
                                .components.cardLongPressMenu { rect ->
                                    climateMenuAnchor = rect
                                },
                        ) {
                            ClimateCard(
                                c, onClimateTemp, onHvacMode,
                                onToggleClimate,
                                templateId = deviceOverrides[c.entityId]
                                    ?.templateId,
                            )
                        }
                    }
                }
                // Thiet bi
                if (room.devices.isNotEmpty() || addedDevices.isNotEmpty()) {
                    item {
                        // An giu title "Thiet bi" -> che do sua trang
                        // muc nay (badge tru rung, +, Xong, doi ten).
                        EditableSectionTitle(
                            defaultTitle = "Thiết bị",
                            surface = deviceSurface,
                            editMode = devicesEditMode,
                            onEnterEditMode = { devicesEditMode = true },
                            onAdd = {
                                templateTargetKey = null
                                showDeviceLibrary = true
                            },
                            onDone = { devicesEditMode = false },
                            onRestore = {
                                unhideAllCards(
                                    context, deviceSurface,
                                    room.devices.map { it.entityId } +
                                        listOfNotNull(
                                            effClimate?.entityId,
                                        ),
                                )
                                customVersion++
                            },
                            compact = true,
                        )
                    }
                    // A9+v111: thiet bi DragCardGrid (keo-tha, mat do
                    // 2/3/4, resize); the mo rong chiem tron dong tren.
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.RowGap)) {
                            val expandedDev = room.devices.firstOrNull {
                                it.entityId == expandedDeviceId
                            }?.let {
                                effectiveDevice(
                                    it, deviceOverrides[it.entityId],
                                    entityStates,
                                )
                            }
                            if (expandedDev != null) {
                                Box(
                                    Modifier.com.smarthome.hume.core
                                        .ui.components
                                        .cardLongPressMenu { rect ->
                                            menuDeviceKey =
                                                expandedDev.entityId
                                            menuDeviceAnchor = rect
                                        },
                                ) {
                                DeviceRow(
                                    expandedDev,
                                    contactOpen = contactOpenForDevice(
                                        expandedDev.iconKey, expandedDev.label, notifications,
                                    ),
                                    onToggle = { onToggle(expandedDev.entityId) },
                                    expanded = true,
                                    onToggleExpand = { expandedDeviceId = null },
                                    expandedContent = {
                                        RoomExpandedContent(
                                            expandedDev, entityStates, expandedActions,
                                        )
                                    },
                                    templateId = deviceOverrides[
                                        expandedDeviceId
                                    ]?.templateId,
                                )
                                }
                            }
                            // Dot 3: an the hidden, them the nguoi dung
                            // them, an giu yen mo form sua.
                            val deviceItems = buildList {
                                room.devices
                                    .filter { it.entityId != expandedDeviceId }
                                    .filter {
                                        deviceOverrides[it.entityId]?.hidden != true
                                    }
                                    .forEach {
                                        add(DeviceGridItem(it.entityId, it, null))
                                    }
                                addedDevices.forEach {
                                    add(DeviceGridItem("added:${it.id}", null, it))
                                }
                            }
                            com.smarthome.hume.core.ui.components.DragCardGrid(
                                items = deviceItems,
                                surfaceKey = deviceSurface,
                                keyOf = { it.key },
                                onCardEditMenuAnchored = { key, rect ->
                                    menuDeviceKey = key
                                    menuDeviceAnchor = rect
                                },
                                // Uoc luong theo be rong o that +
                                // fontScale (estCardH o tren, S26U
                                // ~97,5dp): giu cho chieu cao ngay
                                // frame dau sat chieu cao that,
                                // sheet khong no/co giua animation mo.
                                estimatedCardHeight = estCardH,
                            ) { item ->
                              Box {
                                val raw = item.device
                                if (raw != null) {
                                    val d = effectiveDevice(
                                        raw, deviceOverrides[raw.entityId],
                                        entityStates,
                                    )
                                    DeviceRow(
                                        d,
                                        compact = true,
                                        contactOpen = contactOpenForDevice(
                                            d.iconKey, d.label, notifications,
                                        ),
                                        onToggle = { onToggle(d.entityId) },
                                        expanded = false,
                                        onToggleExpand = {
                                            expandedDeviceId = raw.entityId
                                        },
                                        expandedContent = {
                                            RoomExpandedContent(d, entityStates, expandedActions)
                                        },
                                        templateId = deviceOverrides[
                                            raw.entityId
                                        ]?.templateId,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                } else if (item.added != null) {
                                    val card = item.added
                                    val entity = entityStates[card.entityIdOrEmpty]
                                    AddedCardTile(
                                        card = card,
                                        stateText = when {
                                            card.entityIdOrEmpty.isBlank() ->
                                                "Chưa gắn entity"
                                            entity == null -> card.entityIdOrEmpty
                                            else -> entityValueText(entity)
                                        },
                                        isOn = entity?.isOn == true,
                                        onToggle = if (
                                            isToggleableEntity(card.entityIdOrEmpty)
                                        ) {
                                            { onToggle(card.entityIdOrEmpty) }
                                        } else {
                                            null
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                if (devicesEditMode) {
                                    CardDeleteBadge(
                                        onClick = {
                                            if (item.added != null) {
                                                removeAddedCard(
                                                    context, deviceSurface,
                                                    item.added.id,
                                                )
                                            } else {
                                                hideCard(
                                                    context, deviceSurface,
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
                            if (devicesEditMode) {
                                AddCardTile(
                                    label = "Thêm thẻ thiết bị",
                                    onClick = {
                                        templateTargetKey = null
                                        showDeviceLibrary = true
                                    },
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
                }
                // (N-07) Fade gradient kieu Zalo o dai top
                // (M3EHeaderFade, iOS HomeRooms.swift:376-377).
                M3EHeaderFade(
                    color = LocalHumeExtraColors.current.pageBackground,
                    height = headerInset,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
                // (N-07) Dai top co dinh — GrabHandle + header, noi dung
                // cuon ben duoi tan dan qua lop fade (iOS v62/v63).
                // onSizeChanged: header cao hon 81dp (font lon/ten 2
                // dong) thi bao len de inset noi theo, khong de tile.
                Column(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            val thresholdPx = with(sheetDensity) {
                                81.dp.roundToPx()
                            }
                            val next =
                                if (size.height > thresholdPx) size.height else 0
                            if (next != headerOverflowPx) {
                                headerOverflowPx = next
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GrabHandle()
                    Column(
                        Modifier
                            .fillMaxWidth()
                            // (N-07) Bo the 6dp nen goc tren bo nhe
                            // hon — doi header sang phai 8dp cho khoi sat
                            // mep cong (iOS v59).
                            .padding(start = M3ETokens.Spacing.Sm)
                            .padding(horizontal = M3ETokens.Spacing.Xl),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MsIcon(
                                M3EIcons.room(effRoom.iconKey), null,
                                tint = cs.primary,
                                modifier = Modifier.size(30.dp),
                            )
                            Spacer(Modifier.width(M3ETokens.Spacing.RowGap))
                            Text(
                                effRoom.name,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = M3ETokens.Text.SheetTitle.fontSize,
                                    lineHeight = M3ETokens.Text.SheetTitle.lineHeight,
                                ),
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface,
                            )
                        }
                        // (2026-11-17) Sub sheet ap cung subStyle (bo tnum,
                        // lineHeight 14,6sp) + ghim fontScale = 1f nhu sub
                        // the phong, cho dong nhat (slot sheet ~328dp nen
                        // chi ket khi fontScale >= ~1,8, khong phai viec gap).
                        CompositionLocalProvider(
                            LocalDensity provides Density(
                                density = LocalDensity.current.density,
                                fontScale = 1f,
                            ),
                        ) {
                            // Dot 2B: sub sheet NumberFlow (iOS
                            // .numberFlow tren chuoi ghep, HomeRooms
                            // .swift:733) — tach 3 phan so, chu
                            // noi giu nguyen "N thiết bị · M đang bật
                            // · X" (GAP-27: sheet luon kem power ke ca
                            // 0W). Style/mau/padding nhu Text cu.
                            val subStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = "",
                                lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                            )
                            Row(
                                modifier = Modifier.padding(
                                    top = M3ETokens.Spacing.Xs,
                                    bottom = M3ETokens.Spacing.Xs,
                                ),
                            ) {
                                NumberFlowText(
                                    value = room.deviceCount.toDouble(),
                                    format = { "${it.toInt().coerceAtLeast(0)} thiết bị · " },
                                    style = subStyle,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurfaceVariant,
                                    throttleMs = 0,
                                )
                                NumberFlowText(
                                    value = room.devicesOn.toDouble(),
                                    format = { "${it.toInt().coerceAtLeast(0)} đang bật · " },
                                    style = subStyle,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurfaceVariant,
                                    throttleMs = 0,
                                )
                                NumberFlowText(
                                    value = room.roomPowerW,
                                    format = { formatRoomPowerText(it.coerceAtLeast(0.0)) },
                                    style = subStyle,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurfaceVariant,
                                    throttleMs = 0,
                                )
                            }
                        }
                    }
                }
            }
            // (fix 3c) Spacer TRONG SUOT duoi the: day the cach mep duoi
            // dung 16dp — day moi la co che tao margin day (M3 neo day
            // container vao mep duoi). Vuot dong van hoat dong ca tren
            // vung nay vi no nam trong container cua sheet.
            Spacer(Modifier.height(sheetMargin))
            // Menu sua the compose TRONG sheet: Popup phai thuoc
            // cua so Dialog cua sheet moi nam TREN sheet; compose
            // ngoai ModalBottomSheet thi Popup o cua so activity,
            // bi sheet che (user 23:27).
            menuDeviceKey?.let { key ->
                com.smarthome.hume.core.ui.components.CardEditMenu(
                    anchor = menuDeviceAnchor,
                    onDismiss = { menuDeviceKey = null },
                    onEdit = { editDeviceKey = key },
                    onChangeTemplate = {
                        templateTargetKey = key
                        showDeviceLibrary = true
                    },
                    onAdd = {
                        templateTargetKey = null
                        showDeviceLibrary = true
                    },
                    onPageEdit = { devicesEditMode = true },
                    onDelete = { deleteDeviceKey = key },
                )
            }
            envMenuAnchor?.let { anchor ->
                com.smarthome.hume.core.ui.components.CardEditMenu(
                    anchor = anchor,
                    onDismiss = { envMenuAnchor = null },
                    onEdit = { showRoomEdit = true },
                    onChangeTemplate = { showRoomLibrary = true },
                    onAdd = {
                        templateTargetKey = null
                        showDeviceLibrary = true
                    },
                    onPageEdit = { devicesEditMode = true },
                )
            }
            climateMenuAnchor?.let { anchor ->
                com.smarthome.hume.core.ui.components.CardEditMenu(
                    anchor = anchor,
                    onDismiss = { climateMenuAnchor = null },
                    onEdit = { showRoomEdit = true },
                    onChangeTemplate = {
                        templateTargetKey = effClimate?.entityId
                        showDeviceLibrary = true
                    },
                    onAdd = {
                        templateTargetKey = null
                        showDeviceLibrary = true
                    },
                    onPageEdit = { devicesEditMode = true },
                    onDelete = { deleteClimate = true },
                )
            }
            if (deleteClimate) {
                com.smarthome.hume.core.ui.components
                    .CardDeleteConfirm(
                        onDismiss = { deleteClimate = false },
                        onConfirm = {
                            effClimate?.entityId?.let { id ->
                                com.smarthome.hume.core.ui.components
                                    .hideCard(context, deviceSurface, id)
                            }
                            customVersion++
                        },
                    )
            }
            if (showRoomLibrary) {
                com.smarthome.hume.core.ui.components
                    .TemplateLibraryHost(
                        kind = "room",
                        onDismiss = { showRoomLibrary = false },
                        currentTemplateId = roomOverride?.templateId
                            ?: defaultTemplateId("room"),
                        onPick = { templateId ->
                            saveCardTemplate(
                                context, HOME_ROOMS_SURFACE, room.key,
                                templateId,
                            )
                            customVersion++
                            showRoomLibrary = false
                        },
                        preview = { templateId ->
                            RoomCard(
                                room = effRoom,
                                onOpen = {},
                                onToggleLight = {},
                                modifier = Modifier.fillMaxWidth(),
                                templateId = templateId,
                            )
                        },
                    )
            }
        }
    }
    // v118 muc 7: sua ten/icon/nhiet do/do am/dieu hoa ngay trong
    // sheet — cung form + cung override the phong Home, sua o dau
    // cung dong bo hai noi.
    if (showRoomEdit) {
        val b = roomOverride?.entityBindings.orEmpty()
        val climateId = b["climate"] ?: room.climate?.entityId ?: ""
        CardEditSheetHost(
            title = "Sửa thẻ phòng",
            initialName = roomOverride?.name ?: room.name,
            initialIconKey = roomOverride?.iconKey ?: room.iconKey,
            fields = listOf(
                CardEditField(
                    key = "temp",
                    label = "Entity nhiệt độ",
                    entityId = b["temp"] ?: room.tempEntityId ?: "",
                    valueText = effRoom.tempC
                        ?.let { "%.1f°".format(Locale.US, it) } ?: "—",
                    knownEntities = knownEntityIds(
                        entityStates.keys, listOf("sensor."),
                        hint = "temperature",
                        currentEntityId = b["temp"] ?: room.tempEntityId ?: "",
                    ),
                ),
                CardEditField(
                    key = "humidity",
                    label = "Entity độ ẩm",
                    entityId = b["humidity"] ?: room.humidityEntityId ?: "",
                    valueText = effRoom.humidityPct
                        ?.let { "%.0f%%".format(it) } ?: "—",
                    knownEntities = knownEntityIds(
                        entityStates.keys, listOf("sensor."),
                        hint = "humidity",
                        currentEntityId = b["humidity"]
                            ?: room.humidityEntityId ?: "",
                    ),
                ),
                CardEditField(
                    key = "climate",
                    label = "Entity điều hòa",
                    entityId = climateId,
                    valueText = entityStates[climateId]?.state
                        ?: room.climate?.hvacMode ?: "Chưa gắn",
                    knownEntities = knownEntityIds(
                        entityStates.keys, listOf("climate."),
                        currentEntityId = climateId,
                    ),
                ),
            ),
            iconKeys = roomCardIconKeys,
            onDismiss = { showRoomEdit = false },
            onSave = { name, iconKey, bindings ->
                saveCardEdit(
                    context, HOME_ROOMS_SURFACE, room.key,
                    name, iconKey, bindings,
                )
                customVersion++
                showRoomEdit = false
            },
            onRestore = {
                clearCardOverride(context, HOME_ROOMS_SURFACE, room.key)
                customVersion++
                showRoomEdit = false
            },
        )
    }
    deleteDeviceKey?.let { key ->
        com.smarthome.hume.core.ui.components.CardDeleteConfirm(
            onDismiss = { deleteDeviceKey = null },
            onConfirm = {
                val addedCard = addedDevices.firstOrNull {
                    "added:${it.id}" == key
                }
                if (addedCard != null) {
                    removeAddedCard(context, deviceSurface, addedCard.id)
                } else {
                    hideCard(context, deviceSurface, key)
                }
                customVersion++
            },
        )
    }
    // Dot 3: form sua the thiet bi + thu vien mau (sheet tren sheet).
    DeviceCardEditSheets(
        surface = deviceSurface,
        editKey = editDeviceKey,
        devices = room.devices,
        added = addedDevices,
        entityStates = entityStates,
        iconKeys = deviceCardIconKeys,
        editTitle = "Sửa thẻ thiết bị",
        onDismiss = { editDeviceKey = null },
        onChanged = { customVersion++ },
        onChangeTemplate = { key ->
            templateTargetKey = key
            showDeviceLibrary = true
        },
    )
    if (showDeviceLibrary) {
        val targetKey = templateTargetKey
        val targetAdded = addedDevices.firstOrNull {
            "added:${it.id}" == targetKey
        }
        val targetDevice = room.devices.firstOrNull {
            it.entityId == targetKey
        }
        val targetKind = when {
            targetAdded != null -> cardKindForEntity(
                targetAdded.entityIdOrEmpty,
            )
            targetDevice != null -> cardKindForEntity(targetDevice.entityId)
            targetKey != null -> cardKindForEntity(targetKey)
            else -> "device"
        }
        DeviceTemplateLibrary(
            surface = deviceSurface,
            kind = targetKind,
            defaultName = "Thiết bị mới",
            defaultIconKey = "plug",
            sampleLabel = "Thiết bị mẫu",
            onDismiss = {
                showDeviceLibrary = false
                templateTargetKey = null
            },
            onAdded = { card ->
                customVersion++
                showDeviceLibrary = false
                editDeviceKey = "added:${card.id}"
            },
            currentTemplateId = when {
                targetAdded != null -> targetAdded.templateId
                targetKey != null -> deviceOverrides[targetKey]
                    ?.templateId ?: defaultTemplateId(targetKind)
                else -> null
            },
            onPickTemplate = if (targetKey != null) {
                { templateId ->
                    if (targetAdded != null) {
                        updateAddedCard(
                            context, deviceSurface,
                            targetAdded.copy(templateId = templateId),
                        )
                    } else {
                        saveCardTemplate(
                            context, deviceSurface, targetKey, templateId,
                        )
                    }
                    customVersion++
                    showDeviceLibrary = false
                    templateTargetKey = null
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun EnvTile(
    icon: ImageVector,
    label: String,
    // Dot 2B: value so + format de NumberFlow; null -> "—" nhu cu.
    value: Double?,
    format: (Double) -> String,
    container: Color,
    onContainer: Color,
    modifier: Modifier = Modifier,
    onLongPress: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .then(
                if (onLongPress != null) {
                    Modifier.pointerInput(onLongPress) {
                        detectTapGestures(onLongPress = { onLongPress() })
                    }
                } else {
                    Modifier
                },
            )
            .clip(RoundedCornerShape(M3ETokens.Corner.EnvTile)) // NGOAI LE: bo 30dp giu nguyen (iOS 24pt, audit 11.5)
            .background(cs.surfaceContainerHighest)
            // (2026-11-18) Giam 6dp: padding EnvTile 14->13dp (the 13+44+13 = 70dp). Bo 30dp GIU NGUYEN.
            .padding(M3ETokens.RoomSheet.EnvTilePadding),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    // (2026-11-18) Giam 6dp: vong tron icon EnvTile 48->44dp, icon 24->22dp (token).
                    .size(M3ETokens.Icon.EnvTileBox)
                    .clip(CircleShape)
                    .background(container),
            ) {
                Icon(icon, null, tint = onContainer, modifier = Modifier.size(M3ETokens.Icon.EnvTile))
            }
            Spacer(Modifier.width(M3ETokens.Spacing.Md))
            Column {
                // (GAP-30) EnvTile value titleMedium, nhu iOS
                // HomeRooms.swift:490 (comment iOS :473 ghi titleLarge
                // la sai so voi code).
                val valueStyle = MaterialTheme.typography.titleMedium.copy(
                    fontSize = M3ETokens.Text.StatValue.fontSize,
                    lineHeight = M3ETokens.Text.StatValue.lineHeight,
                )
                if (value != null) {
                    // Dot 2B: so EnvTile NumberFlow, throttle mac
                    // dinh 1000ms (cam bien moi truong cap nhat cham).
                    NumberFlowText(
                        value = value,
                        format = format,
                        style = valueStyle,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface,
                    )
                } else {
                    Text(
                        "—",
                        style = valueStyle,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface,
                    )
                }
                Text(
                    label,
                    // (Viec 5) lineHeight tu nhien thay vi M3 16sp
                    // (iOS bodySmall 12pt tu nhien ~14,6): chi dong nhat
                    // chu, khong doi chieu cao the (icon 48dp ap dao).
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = M3ETokens.Text.BodySmall.fontSize,
                        lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                    ),
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurfaceVariant,
                    // Khe nhan->gia tri 2->3dp = 0,20 x 16sp (Ratio.LabelToValue).
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
    }
}

private val hvacLabels = mapOf(
    "cool" to "Làm lạnh",
    "heat" to "Sưởi",
    "auto" to "Tự động",
    "fan_only" to "Quạt",
    "dry" to "Hút ẩm",
)

/**
 * The dieu hoa theo demo rev12: .ac-top (stepper + nut nguon, khong title)
 * + .ac-modes chua cum .rmm. Tat dieu hoa -> stepper + modes mo di (opacity .35).
 */
@Composable
private fun ClimateCard(
    c: ClimateUi,
    onTemp: (String, Double) -> Unit,
    onMode: (String, String) -> Unit,
    onToggle: (String) -> Unit,
    /** Mau dieu hoa: gon = mot dong stepper/nguon, an cum che do. */
    templateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val target = c.targetTemp ?: 26.0
    val dim = if (c.isOn) 1f else 0.35f
    val haptic = rememberHaptic()
    // .ac-top: surfaceHighest, bo 24px, padding 14px 16px
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(dim)
            .clip(RoundedCornerShape(M3ETokens.Corner.ClimateBox))
            .background(cs.surfaceContainerHighest)
            // (2026-11-18) Khoi phuc: padding doc 8->14dp, ngang 12->16dp (iOS 14/16pt).
            // Giam 6dp vong 18/11: thu cum stepper 54->48dp + nut nguon 54->48dp, GIU padding 14dp (hop 14+48+14 = 76dp).
            .padding(horizontal = M3ETokens.RoomSheet.ClimatePaddingH, vertical = M3ETokens.RoomSheet.ClimatePaddingV),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Stepper: - | nhiet do | + (nen rieng, bo "Muc tieu")
            // iOS HomeRooms.swift:535 HStack(spacing: 12), :549 .padding(6),
            // :551 corner 18 — Android cu: khong spacing, padding 4, bo 16.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                // (2026-11-18) Khoi phuc: khe stepper 8->12dp, padding 4->6dp (iOS 12/6pt).
                horizontalArrangement = Arrangement.spacedBy(M3ETokens.RoomSheet.StepperGap),
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(cs.surfaceContainer)
                    .padding(M3ETokens.RoomSheet.StepperPadding),
            ) {
                StepperButton(Icons.Outlined.Remove, enabled = c.isOn) {
                    haptic()
                    onTemp(c.entityId, (target - 1).coerceIn(16.0, 31.0))
                }
                // Dot 2B: nhiet stepper NumberFlow throttleMs = 0
                // (phan hoi tay tuc thi; iOS HomeRooms.swift:872-875
                // throttle: 0). (GAP-28) "21°C" font titleLarge;
                // (Viec 5) lineHeight tu nhien thay vi M3 28sp.
                NumberFlowText(
                    value = target,
                    format = { "%.0f°C".format(it) },
                    style = MaterialTheme.typography.titleLarge.copy(
                        lineHeight = M3ETokens.naturalLineHeight(22.sp),
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    modifier = Modifier.padding(horizontal = M3ETokens.RoomSheet.TempPaddingH),
                    throttleMs = 0,
                )
                StepperButton(Icons.Outlined.Add, enabled = c.isOn) {
                    haptic()
                    onTemp(c.entityId, (target + 1).coerceIn(16.0, 31.0))
                }
            }
            // Nut nguon tron 54px: bat = primaryContainer, tat = surfaceContainer
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    // (2026-11-18) Giam 6dp: nut nguon dieu hoa 54->48dp, icon 26->24dp (token).
                    .size(M3ETokens.Icon.ClimatePowerButton)
                    .clip(CircleShape)
                    .background(if (c.isOn) cs.primaryContainer else cs.surfaceContainer)
                    .pressMorph(pressedScale = 0.88f) {
                        haptic()
                        onToggle(c.entityId)
                    },
            ) {
                Icon(
                    Icons.Outlined.PowerSettingsNew, null,
                    tint = if (c.isOn) cs.onPrimaryContainer else cs.onSurfaceVariant,
                    modifier = Modifier.size(M3ETokens.Icon.ClimatePowerIcon),
                )
            }
        }
    }
    if (templateId.isCompactTemplate()) return
    // (2026-11-18) Khoi phuc: khe 2 hop dieu hoa 6->10dp (iOS 10pt).
    Spacer(Modifier.height(M3ETokens.RoomSheet.ClimateGap))
    // .ac-modes: surfaceHighest, bo 24px. Padding ngang 14dp nhu iOS;
    // padding doc 14 -> 9dp de tong hop giu 66dp (9+48+9) theo lenh
    // giam 6dp 18/11 (chip cu 38dp trong hop 14+38+14), trong khi
    // segment ve chuan 48dp cua he EsubGroup.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(dim)
            .clip(RoundedCornerShape(M3ETokens.Corner.ClimateBox))
            .background(cs.surfaceContainerHighest)
            .padding(horizontal = M3ETokens.RoomSheet.ClimatePaddingV, vertical = 9.dp),
    ) {
        ClimateModeGroup(c = c, enabled = c.isOn, onMode = onMode)
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            // (GAP-28) Port iOS HomeRooms.swift:580-592: nut stepper tron 42pt, icon 22.
            // (2026-11-18) Giam 6dp: nut 42->36dp, icon 22->20dp (token); padding cum 6dp giu -> cum 36+12 = 48dp.
            .size(M3ETokens.Icon.ClimateStepperButton)
            .clip(CircleShape)
            .background(cs.surfaceContainerHighest)
            .pressMorph(pressedScale = 0.85f, onClick = if (enabled) onClick else null),
    ) {
        Icon(
            icon, null,
            tint = cs.onSurface,
            modifier = Modifier.size(M3ETokens.Icon.ClimateStepperIcon),
        )
    }
}

/**
 * Cum che do dieu hoa: segment duy nhat EsubGroup (iOS v92+ Picker
 * segmented native controlSize .large, bo neighbor-press chip tu dung).
 * Chu 11sp (Caption) de 5 che do vua be ngang sheet; tat dieu hoa thi
 * enabled=false (hop ngoai da mo 0,35).
 */
@Composable
private fun ClimateModeGroup(
    c: ClimateUi,
    enabled: Boolean,
    onMode: (String, String) -> Unit,
) {
    val modes = c.modes.filter { it in hvacLabels }.takeIf { it.isNotEmpty() }
        ?: listOf("cool", "heat", "auto", "fan_only")
    val selectedMode = c.hvacMode.takeIf { it in modes } ?: modes.first()
    EsubGroup(
        items = modes.map { hvacLabels[it] ?: it },
        selectedIndex = modes.indexOf(selectedMode),
        onSelect = { onMode(c.entityId, modes[it]) },
        fontSize = M3ETokens.Text.Caption.fontSize,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Kiem tra thiet bi co can xac nhan inline khi tat khong (GAP-10, port
 * 1:1 iOS HomeRooms.swift:858): MOI switch (switch.*) deu can xac nhan
 * vi switch Zigbee la router mesh (user 2026-10-09); den (light.*)
 * khong anh huong mesh nen toggle truc tiep.
 */
private fun needsConfirmOff(d: DeviceUi): Boolean {
    return d.entityId.startsWith("switch.")
}

/**
 * Switch M3 thu theo ti le the (cell compact): khung layout co lai
 * dung ti le (52x32 chuan M3 x scale) de khong tran o hep, hinh ve
 * scale bang graphicsLayer tren kich thuoc chuan requiredSize.
 */
@Composable
private fun CompactScaledSwitch(
    checked: Boolean,
    enabled: Boolean,
    scale: Float,
    onCheckedChange: (Boolean) -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size((52f * scale).dp, (32f * scale).dp),
    ) {
        M3ESwitch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .requiredSize(52.dp, 32.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale),
        )
    }
}

/**
 * 1 hang thiet bi theo demo rev12 (.dev): gap 13px, surfaceHighest,
 * bo 28px -> 18px khi nhan, padding 14px 16px;
 * icon 48px: tat = surfaceHigh, bat = primaryContainer;
 * ten 14px/700, trang thai 12px/500;
 * cam bien cua: chip .cchip ("DONG" surfaceContainer / "MO" errorContainer,
 * 11px/800) thay switch, sub "Dang dong"/"Dang mo".
 */
@Composable
fun DeviceRow(
    d: DeviceUi,
    onToggle: () -> Unit,
    compact: Boolean = false,
    contactOpen: Boolean? = null,
    modifier: Modifier = Modifier,
    // Ten phong hien tren dong trang thai (search, 2026-09-30): null = khong hien.
    roomLabel: String? = null,
    // (Batch D, GAP-07) The mo rong: chi RoomSheet truyen 3 param nay.
    expanded: Boolean = false,
    onToggleExpand: (() -> Unit)? = null,
    expandedContent: @Composable (() -> Unit)? = null,
    /**
     * Mau the den/thiet bi/dieu hoa/camera/cam bien (theo domain):
     * gon disc nho + dem chat + trang thai rut gon, toi gian an
     * dong trang thai (iOS HomeDeviceGridCell).
     */
    templateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    // Xac nhan tat switch inline (port iOS HomeDeviceRow, user 2026-10-09):
    // switch Zigbee la router mesh nen tat can xac nhan, hien 2 nut ngay
    // trong the thay vi popup.
    var isConfirming by remember { mutableStateOf(false) }
    // (Batch D, GAP-29) Switch mo dan bang opacity + scale 0.7 khi chuyen
    // sang cum xac nhan (iOS spring 0.3/0.85).
    val switchAlpha by animateFloatAsState(
        targetValue = if (isConfirming) 0f else 1f,
        animationSpec = tween(350, easing = M3EMotion.spring),
        label = "confirmSwitchAlpha",
    )
    val switchScale by animateFloatAsState(
        targetValue = if (isConfirming) 0.7f else 1f,
        animationSpec = tween(350, easing = M3EMotion.spring),
        label = "confirmSwitchScale",
    )
    if (compact) {
        // Cell luoi thiet bi/den (sheet phong + sheet den): tu resize
        // theo nguyen tac user 18:31 01/01 — moi thanh phan (disc,
        // glyph, chu, padding, khoang cach, switch) scale theo ti le
        // be rong the so voi the chuan 176dp (2/dong), co san doc
        // duoc; the cung hang cao bang nhau (fillMaxHeight, DragCardGrid
        // da ep chieu cao hang = the cao nhat). Be rong that lay bang
        // BoxWithConstraints, khong doi API DragCardGrid.
        BoxWithConstraints(modifier.fillMaxWidth().fillMaxHeight()) {
            if (maxWidth >= 260.dp) {
                // Dong le tron dong / mat do 1 (iOS density==1 ->
                // HomeDeviceRow): bo cuc hang goc thay vi cell doc
                // keo dai het be rong.
                DeviceRow(
                    d,
                    onToggle = onToggle,
                    contactOpen = contactOpen,
                    roomLabel = roomLabel,
                    expanded = expanded,
                    onToggleExpand = onToggleExpand,
                    expandedContent = expandedContent,
                    templateId = templateId,
                    modifier = Modifier.fillMaxSize(),
                )
                return@BoxWithConstraints
            }
            val s = (maxWidth / 176.dp).coerceIn(0.55f, 1f)
            // Hep <110dp (4/dong): switch xuong duoi ten nhu iOS cap
            // narrow, khong chen canh disc gay tran.
            val narrow = maxWidth < 110.dp
            val templateCompact = templateId.isCompactTemplate()
            val templateMinimal = templateId.isMinimalTemplate()
            val disc = ((if (templateCompact) 32f else 38f) * s)
                .coerceAtLeast(26f).dp
            val glyph = ((if (templateCompact) 18f else 22f) * s)
                .coerceAtLeast(15f).dp
            val padH = ((if (templateCompact) 12f else 16f) * s)
                .coerceAtLeast(9f).dp
            val padV = ((if (templateCompact) 10f else 13f) * s)
                .coerceAtLeast(7f).dp
            val nameSize = (14f * s).coerceAtLeast(11f)
            val statusSize = (12f * s).coerceAtLeast(10f)
            val switchScale = s.coerceIn(0.8f, 1f)
            val powerText = d.powerW?.takeIf { d.isOn && it > 0 }?.let { w ->
                if (w >= 1000) "%.1f kW".format(w / 1000)
                else "%.0f W".format(w)
            }
            val statusText = buildString {
                append(
                    when {
                        isConfirming -> "Tắt thiết bị này?"
                        contactOpen == true -> "Đang mở"
                        contactOpen == false -> "Đang đóng"
                        narrow || templateCompact ->
                            if (d.isOn) "Bật" else "Tắt"
                        d.isOn -> "Đang bật"
                        else -> "Đang tắt"
                    },
                )
                if (!isConfirming && contactOpen == null && powerText != null) {
                    append(" · ").append(powerText)
                }
                if (!narrow && !roomLabel.isNullOrBlank()) {
                    append(" · ").append(roomLabel)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .pressMorphCard(
                        pressedScale = 1f,
                        corner = M3ETokens.Corner.Card,
                        pressedCorner = 18.dp,
                        onClick = null,
                    )
                    .background(cs.surfaceContainerHighest)
                    .padding(horizontal = padH, vertical = padV),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(disc)
                            .clip(CircleShape)
                            .background(
                                if (d.isOn) cs.primaryContainer else cs.surfaceContainer,
                            )
                            .clickable(enabled = onToggleExpand != null) {
                                onToggleExpand?.invoke()
                            },
                    ) {
                        DeviceIcon(
                            d.iconKey, null,
                            tint = if (d.isOn) cs.onPrimaryContainer else cs.onSurfaceVariant,
                            modifier = Modifier.size(glyph),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (narrow) {
                        // Cham trang thai canh disc (iOS cap narrow).
                        Box(
                            Modifier
                                .size((8f * s).coerceAtLeast(7f).dp)
                                .clip(CircleShape)
                                .background(
                                    if (d.isOn) cs.primary else cs.outlineVariant,
                                ),
                        )
                    } else if (contactOpen != null) {
                        Text(
                            if (contactOpen) "MỞ" else "ĐÓNG",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = (11f * s).coerceAtLeast(10f).sp,
                                lineHeight = ((11f * s).coerceAtLeast(10f) * 1.219f).sp,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = if (contactOpen) cs.onErrorContainer else cs.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    } else {
                        CompactScaledSwitch(
                            checked = d.isOn,
                            enabled = !isConfirming,
                            scale = switchScale,
                            onCheckedChange = {
                                if (!isConfirming) {
                                    haptic()
                                    if (needsConfirmOff(d) && d.isOn) {
                                        isConfirming = true
                                    } else {
                                        onToggle()
                                    }
                                }
                            },
                        )
                    }
                }
                Text(
                    d.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = nameSize.sp,
                        lineHeight = (nameSize * 1.219f).sp,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = (10f * s).coerceAtLeast(6f).dp)
                        .clickable(enabled = onToggleExpand != null) {
                            onToggleExpand?.invoke()
                        },
                )
                if (!templateMinimal || isConfirming) {
                    Text(
                        statusText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = statusSize.sp,
                            lineHeight = (statusSize * 1.219f).sp,
                        ),
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(
                            top = (3f * s).coerceAtLeast(2f).dp,
                        ),
                    )
                }
                if (!templateMinimal && narrow && !roomLabel.isNullOrBlank()) {
                    // Cap narrow: ten phong xuong dong rieng (iOS),
                    // khong chen vao dong trang thai ngan.
                    Text(
                        roomLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = statusSize.sp,
                            lineHeight = (statusSize * 1.219f).sp,
                        ),
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = (3f * s).coerceAtLeast(2f).dp),
                    )
                }
                if (narrow && contactOpen == null) {
                    Spacer(Modifier.height((8f * s).coerceAtLeast(6f).dp))
                    CompactScaledSwitch(
                        checked = d.isOn,
                        enabled = !isConfirming,
                        scale = switchScale,
                        onCheckedChange = {
                            if (!isConfirming) {
                                haptic()
                                if (needsConfirmOff(d) && d.isOn) {
                                    isConfirming = true
                                } else {
                                    onToggle()
                                }
                            }
                        },
                    )
                }
                if (isConfirming) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(
                            (8f * s).coerceAtLeast(6f).dp,
                        ),
                        modifier = Modifier.padding(top = (8f * s).coerceAtLeast(6f).dp),
                    ) {
                        Text(
                            "Hủy",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = (12f * s).coerceAtLeast(10.5f).sp,
                                lineHeight = ((12f * s).coerceAtLeast(10.5f) * 1.219f).sp,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.clickable { isConfirming = false },
                        )
                        Text(
                            "Tắt",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = (12f * s).coerceAtLeast(10.5f).sp,
                                lineHeight = ((12f * s).coerceAtLeast(10.5f) * 1.219f).sp,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = cs.error,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.clickable {
                                isConfirming = false
                                onToggle()
                            },
                        )
                    }
                }
            }
        }
        return
    }
    // Column thay cho Row cu: hang header + slot noi dung mo rong trong
    // CUNG the, cung nen surfaceContainerHighest bo 28dp (iOS :814).
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressMorphCard(
                pressedScale = 1f,
                corner = M3ETokens.Corner.Card,
                pressedCorner = 18.dp,
                onClick = null,
            )
            .background(cs.surfaceContainerHighest)
            // (2026-11-18) Giam 6dp: padding doc DeviceRow 14->13dp (the 13+44+13 = 70dp; ngang 16 giu).
            // Mau gon: dem chat 12/10 nhu cell luoi.
            .padding(
                horizontal = if (templateId.isCompactTemplate()) {
                    12.dp
                } else {
                    M3ETokens.Spacing.Lg
                },
                vertical = if (templateId.isCompactTemplate()) {
                    10.dp
                } else {
                    M3ETokens.RoomSheet.DeviceRowPaddingV
                },
            ),
    ) {
        // (GAP-29) Tap than the (hang header, ngoai cum icon+ten) huy
        // xac nhan — port iOS HomeRooms.swift:833-837. Tap vao cum
        // icon+ten do clickable con xu ly (huy hoac mo the); switch khi
        // dang xac nhan bi disable (iOS allowsHitTesting(false)) nen
        // tap roi xuong day va huy xac nhan; khi khong xac nhan thi
        // handler nay khong lam gi, switch van nhan tap binh thuong.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            // iOS HomeRooms.swift:737 HStack(spacing: 13) ngoai (cum
            // icon+ten -> trailing switch/chip) — Android cu: khong spacing.
            horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Md),
            modifier = Modifier.clickable {
                if (isConfirming) isConfirming = false
            },
        ) headerRow@ {
            // Vung tap mo/thu: CHI cum icon+ten (khong gom vung switch,
            // de bam switch khong bi hieu thanh mo the). Dang xac nhan
            // tat thi tap nay CHI huy xac nhan, khong mo the (GAP-29).
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        if (isConfirming) {
                            isConfirming = false
                        } else {
                            onToggleExpand?.invoke()
                        }
                    },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        // (2026-11-18) Giam 6dp: icon thiet bi 48->44dp, glyph 24->22dp
                        // (token rieng RoomSheet.DeviceRowIconBox/Icon — IconBoxLarge/Standard goc dung chung, khong doi).
                        // Mau gon disc 36 nhu cap trung iOS.
                        .size(
                            if (templateId.isCompactTemplate()) {
                                36.dp
                            } else {
                                M3ETokens.RoomSheet.DeviceRowIconBox
                            },
                        )
                        .clip(CircleShape)
                        .background(
                            if (d.isOn) cs.primaryContainer
                            else cs.surfaceContainer, // iOS HomeRooms.swift:556 (extra.surfaceHigh fallback Cam = nau khi seed Indigo/Lime)
                        ),
                ) {
                    DeviceIcon(
                        d.iconKey, null,
                        tint = if (d.isOn) cs.onPrimaryContainer
                        else cs.onSurfaceVariant,
                        modifier = Modifier.size(M3ETokens.RoomSheet.DeviceRowIcon),
                    )
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        d.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = M3ETokens.Text.Body.fontSize,
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                    )
                    val powerW = d.powerW
                    val roomSuffix =
                        if (!roomLabel.isNullOrBlank()) " · $roomLabel" else ""
                    if (!templateId.isMinimalTemplate()) Text(
                        when {
                            contactOpen == true -> "Đang mở"
                            contactOpen == false -> "Đang đóng"
                            d.isOn -> "Đang bật"
                            else -> "Đang tắt"
                        } + (if (d.isOn && powerW != null && powerW > 0)
                            " · ${if (powerW >= 1000) "%.1f kW".format(powerW / 1000) else "%.0f W".format(powerW)}"
                        else "") + roomSuffix,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = M3ETokens.Text.BodySmall.fontSize,
                            lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                        ),
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                        // Khe ten->trang thai 2->3dp = 0,20 x 14sp (Ratio.LabelToValue).
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }
            if (contactOpen != null) {
                // Chip contact .cchip
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (contactOpen) cs.errorContainer
                            else cs.surfaceContainer,
                        )
                        // (2026-11-18) Giam 6dp: padding doc chip 7->4dp (chip 21,4dp; token MinHeight.OpenCloseChip 27,4->21,4dp).
                        .heightIn(min = M3ETokens.MinHeight.OpenCloseChip)
                        .padding(horizontal = 14.dp, vertical = M3ETokens.RoomSheet.OpenCloseChipPaddingV),
                ) {
                    Text(
                        if (contactOpen) "MỞ" else "ĐÓNG",
                        // (Viec 5) lineHeight tu nhien thay vi M3 16sp
                        // (iOS labelSmall 11pt tu nhien ~13,4): chip
                        // 30dp -> 27,4dp nhu iOS; khong doi chieu cao the
                        // (icon 48dp ap dao).
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = M3ETokens.Text.ChipText.fontSize,
                            lineHeight = M3ETokens.Text.ChipText.lineHeight,
                        ),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        color = if (contactOpen) cs.onErrorContainer
                        else cs.onSurfaceVariant,
                    )
                }
            } else {
                // Trailing: switch hoac 2 nut xac nhan (overlay — switch
                // mo dan thay vi bien mat dot ngot, nut hien co animation).
                Box(contentAlignment = Alignment.CenterEnd) {
                    Box(
                        modifier = Modifier
                            .alpha(switchAlpha)
                            .graphicsLayer(scaleX = switchScale, scaleY = switchScale),
                    ) {
                        M3ESwitch(
                            checked = d.isOn,
                            // (GAP-29) Switch khong nhan hit khi dang xac
                            // nhan — iOS allowsHitTesting(!isConfirming) —
                            // de tap roi xuong tap handler muc the va huy
                            // xac nhan thay vi bi switch nuot.
                            enabled = !isConfirming,
                            onCheckedChange = {
                                if (isConfirming) return@M3ESwitch
                                haptic()
                                // Switch (switch.*) can xac nhan khi tat —
                                // router mesh (user 2026-10-09)
                                if (needsConfirmOff(d) && d.isOn) {
                                    isConfirming = true
                                } else {
                                    onToggle()
                                }
                            },
                        )
                    }
                    // Receiver tuong minh: AnimatedVisibility o day nam trong
                    // Box (BoxScope) long trong Row — overload RowScope chi
                    // goi duoc qua receiver hien, khong goi kieu implicit.
                    this@headerRow.AnimatedVisibility(
                        visible = isConfirming,
                        enter = fadeIn(tween(350, easing = M3EMotion.spring)) +
                            scaleIn(tween(350, easing = M3EMotion.spring)),
                        exit = fadeOut(tween(350, easing = M3EMotion.spring)) +
                            scaleOut(tween(350, easing = M3EMotion.spring)),
                    ) {
                        // 2 nut xac nhan inline (thay popup, user 2026-10-09)
                        Row(horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Sm)) {
                            // Nut Huy
                            // iOS HomeRooms.swift:805 .frame(minHeight: 40)
                            // — Android cu: labelMedium 12/16 + padding 20
                            // = 36dp, thap hon iOS 4dp.
                            // (2026-11-18) Giam 6dp: minHeight 40->34dp, padding doc 10->9dp (token);
                            // nut max(34; 9+14,6+9=32,6) = 34dp, chu 12sp giu.
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .heightIn(min = M3ETokens.MinHeight.ConfirmCancelButton)
                                    .clip(CircleShape)
                                    .background(cs.surfaceContainerHigh)
                                    .clickable { isConfirming = false }
                                    .padding(horizontal = M3ETokens.RoomSheet.ConfirmCancelPaddingH, vertical = M3ETokens.RoomSheet.ConfirmCancelPaddingV),
                            ) {
                                Text(
                                    "Hủy",
                                    // (Viec 5) lineHeight tu nhien thay vi M3 16sp
                                    // (iOS labelMedium 12pt tu nhien ~14,6): noi
                                    // dung 36dp -> 34,6dp; nut van minHeight 40dp
                                    // nhu iOS nen khong doi chieu cao nut.
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = M3ETokens.Text.ButtonTextSmall.fontSize,
                                        lineHeight = M3ETokens.Text.ButtonTextSmall.lineHeight,
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                )
                            }
                            // Nut Xac nhan (do)
                            // iOS HomeRooms.swift:819 .frame(minHeight: 40).
                            // (2026-11-18) Giam 6dp: minHeight 40->34dp, padding doc 10->9dp (token); nut 34dp nhu nut Huy.
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .heightIn(min = M3ETokens.MinHeight.ConfirmCancelButton)
                                    .clip(CircleShape)
                                    .background(cs.error)
                                    .clickable {
                                        isConfirming = false
                                        onToggle()
                                    }
                                    .padding(horizontal = M3ETokens.RoomSheet.ConfirmCancelPaddingH, vertical = M3ETokens.RoomSheet.ConfirmCancelPaddingV),
                            ) {
                                Text(
                                    "Xác nhận",
                                    // (Viec 5) lineHeight tu nhien thay vi M3 16sp
                                    // (iOS labelMedium 12pt tu nhien ~14,6): nhu
                                    // nut Huy — nut van minHeight 40dp nhu iOS.
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = M3ETokens.Text.ButtonTextSmall.fontSize,
                                        lineHeight = M3ETokens.Text.ButtonTextSmall.lineHeight,
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onError,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
        // Slot noi dung mo rong (GAP-07): mo 450ms / dong 700ms theo
        // dung curve the an ninh iOS (spring 0.45 mo / 0.7 dong).
        if (expandedContent != null) {
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(450, easing = M3EMotion.spring)) +
                    fadeIn(tween(450, easing = M3EMotion.spring)),
                exit = shrinkVertically(tween(700, easing = M3EMotion.spring)) +
                    fadeOut(tween(700, easing = M3EMotion.spring)),
            ) {
                // (2026-11-18) Khoi phuc: khe tren slot mo rong 6->12dp (iOS 12pt).
                Column(modifier = Modifier.padding(top = M3ETokens.RoomSheet.ExpandedGap)) {
                    expandedContent()
                }
            }
        }
    }
}

