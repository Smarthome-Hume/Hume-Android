package com.smarthome.hume.core.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.ui.theme.M3ETokens
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Lop noi khung chinh sua the (Dot 3 audit, iOS v115-v117) vao cac be
 * mat, dung API that cua CardCustomization.kt (da doi chieu khi nhom
 * khung land): CardOverride/AddedCard(iconKey/entityId nullable)/
 * CardCustomStore/CardEditField/CardEditSheet/TemplateLibrarySheet
 * (kind chuoi "room"/"light"/"device"/"sensor").
 *
 * Luu y store khong tu phat tin hieu render lai: be mat tu tang
 * version state sau moi lan sua roi doc lai override/the them.
 *
 * CANH BAO: CardCustomStore.restoreSurface xoa MOI override + MOI
 * the them cua be mat (reset han), KHONG phai "hien lai the an" nhu
 * iOS restoreHidden. Be mat dung [unhideAllCards] cho khoi phuc the
 * an va clearOverride cho khoi phuc tung the.
 */

// ---------- store wrappers ----------

fun cardOverrideOf(context: Context, surface: String, key: String): CardOverride? =
    CardCustomStore.override(context, surface, key)

fun saveCardOverride(context: Context, surface: String, key: String, override: CardOverride) =
    CardCustomStore.saveOverride(context, surface, key, override)

fun clearCardOverride(context: Context, surface: String, key: String) =
    CardCustomStore.clearOverride(context, surface, key)

/** Xoa the = hidden (giu nguyen ten/icon/binding da sua, khoi phuc duoc). */
fun hideCard(context: Context, surface: String, key: String) {
    val cur = cardOverrideOf(context, surface, key) ?: CardOverride()
    saveCardOverride(context, surface, key, cur.copy(hidden = true))
}

/**
 * Reset han be mat: xoa moi override + moi the them (uy quyen
 * CardCustomStore.restoreSurface). Chi dung khi user chu dong reset;
 * khoi phuc the an dung [unhideAllCards].
 */
fun restoreCardSurface(context: Context, surface: String) =
    CardCustomStore.restoreSurface(context, surface)

/** Hien lai moi the an trong [keys], giu nguyen override khac. */
fun unhideAllCards(context: Context, surface: String, keys: List<String>) {
    keys.forEach { key ->
        val cur = cardOverrideOf(context, surface, key)
        if (cur?.hidden == true) {
            saveCardOverride(context, surface, key, cur.copy(hidden = false))
        }
    }
}

/** AddedCard.iconKey/entityId nullable trong API that. */
val AddedCard.iconKeyOrEmpty: String get() = iconKey.orEmpty()
val AddedCard.entityIdOrEmpty: String get() = entityId.orEmpty()

fun addedCardsOf(context: Context, surface: String): List<AddedCard> =
    CardCustomStore.addedCards(context, surface)

fun addAddedCard(context: Context, surface: String, card: AddedCard) =
    CardCustomStore.addCard(context, surface, card)

fun removeAddedCard(context: Context, surface: String, id: String) =
    CardCustomStore.removeAddedCard(context, surface, id)

/**
 * Sua the da them: addCard trung id thay the the cu (the chuyen
 * xuong cuoi danh sach them — gioi han ghi trong bao cao Dot 3).
 */
fun updateAddedCard(context: Context, surface: String, card: AddedCard) =
    addAddedCard(context, surface, card)

/**
 * Luu ket qua form sua vao override: ten/icon trong = bo override
 * (ve mac dinh), binding trong = bo binding do; giu templateId +
 * hidden hien co.
 */
fun saveCardEdit(
    context: Context,
    surface: String,
    key: String,
    name: String,
    iconKey: String,
    bindings: Map<String, String>,
) {
    val cur = cardOverrideOf(context, surface, key) ?: CardOverride()
    saveCardOverride(
        context, surface, key,
        cur.copy(
            name = name.trim().takeIf { it.isNotEmpty() },
            iconKey = iconKey.trim().takeIf { it.isNotEmpty() },
            entityBindings = bindings
                .mapValues { it.value.trim() }
                .filterValues { it.isNotEmpty() },
        ),
    )
}

// ---------- mau the (templateId) ap khi render ----------

/** Mau Gon (suffix .compact cua registry). */
fun String?.isCompactTemplate(): Boolean = this?.endsWith(".compact") == true

/** Mau Toi gian (suffix .minimal cua registry). */
fun String?.isMinimalTemplate(): Boolean = this?.endsWith(".minimal") == true

/** Mau mac dinh chung loai khi the chua doi mau (dau "Dang dung"). */
fun defaultTemplateId(kind: String): String? =
    CardTemplates.defaultForKind(kind)?.id

/** Chung loai mau theo domain entity (iOS CardKind.fromEntity). */
fun cardKindForEntity(entityId: String): String = when {
    entityId.startsWith("light.") -> "light"
    entityId.startsWith("climate.") -> "ac"
    entityId.startsWith("camera.") -> "camera"
    entityId.startsWith("binary_sensor.") ||
        entityId.startsWith("sensor.") -> "sensor"
    else -> "device"
}

/** Luu mau moi cho the co san, giu ten/icon/binding/an hien tai. */
fun saveCardTemplate(
    context: Context,
    surface: String,
    key: String,
    templateId: String,
) {
    val cur = cardOverrideOf(context, surface, key) ?: CardOverride()
    saveCardOverride(context, surface, key, cur.copy(templateId = templateId))
}

// ---------- entity da biet cho form sua ----------

/**
 * Danh sach entity da biet de chon trong form sua (iOS
 * knownEntities tu entityCache, tran 60): loc theo [prefixes]
 * (rong = moi domain) va [hint] chua trong id (vd "temperature",
 * "humidity", "power"); entity cung domain voi [currentEntityId]
 * xep truoc de khong bi tran 60 cat mat nhom dang dung.
 */
fun knownEntityIds(
    allIds: Collection<String>,
    prefixes: List<String> = emptyList(),
    hint: String = "",
    currentEntityId: String = "",
): List<String> {
    val currentDomain = currentEntityId.substringBefore('.', "")
    return allIds
        .filter { id ->
            (prefixes.isEmpty() || prefixes.any { id.startsWith(it) }) &&
                (hint.isEmpty() || id.contains(hint))
        }
        .sortedWith(
            compareBy<String> {
                if (currentDomain.isNotEmpty() &&
                    it.substringBefore('.') == currentDomain
                ) {
                    0
                } else {
                    1
                }
            }.thenBy { it },
        )
        .take(60)
}

/** Entity da biet theo chung loai the (iOS knownEntities theo kind). */
fun knownEntityIdsForKind(
    allIds: Collection<String>,
    kind: String,
    currentEntityId: String = "",
): List<String> = when (kind) {
    "light" -> knownEntityIds(allIds, listOf("light."), currentEntityId = currentEntityId)
    "ac", "climate" -> knownEntityIds(
        allIds, listOf("climate."), currentEntityId = currentEntityId,
    )
    "camera" -> knownEntityIds(allIds, listOf("camera."), currentEntityId = currentEntityId)
    "sensor" -> knownEntityIds(
        allIds, listOf("binary_sensor.", "sensor."),
        currentEntityId = currentEntityId,
    )
    "room" -> knownEntityIds(
        allIds, listOf("sensor."), hint = "temperature",
        currentEntityId = currentEntityId,
    )
    else -> knownEntityIds(allIds, currentEntityId = currentEntityId)
}

// ---------- ten title muc (che do sua trang) ----------
// API chot cua CardCustomStore khong co title muc (iOS co
// sectionTitle/setSectionTitle) nen luu rieng SharedPreferences o
// day; co API that thi chuyen 2 ham nay sang store.

fun sectionTitleOf(context: Context, surface: String, default: String): String =
    context.getSharedPreferences("hume_cardcustom_titles", 0)
        .getString("$surface|$default", null) ?: default

fun saveSectionTitle(context: Context, surface: String, default: String, newTitle: String) {
    val prefs = context.getSharedPreferences("hume_cardcustom_titles", 0)
    val trimmed = newTitle.trim()
    if (trimmed.isEmpty() || trimmed == default) {
        prefs.edit().remove("$surface|$default").apply()
    } else {
        prefs.edit().putString("$surface|$default", trimmed).apply()
    }
}

// ---------- icon key theo chung loai ----------
// Khoa phai khop map render that: phong = M3EIcons.room(key),
// den/thiet bi = M3EIcons.device(key)/DeviceIcon, cam bien =
// SensorCard when(iconKey).

val roomCardIconKeys = listOf(
    "home", "sofa", "bed", "child", "bath", "kitchen",
    "washer", "hallway", "archive", "sparkles",
)

val lightCardIconKeys = listOf(
    "bulb", "sun", "desk", "house", "switch", "plug",
)

val deviceCardIconKeys = listOf(
    "plug", "switch", "bulb", "tv", "fan", "washer", "dryer",
    "fridge", "dishwasher", "cooking", "airfryer", "snowflake",
    "door", "stairs", "house", "sun",
)

val sensorCardIconKeys = listOf(
    "door", "motion", "presence", "smoke", "leak",
)

val acCardIconKeys = listOf(
    "snowflake", "fan", "sun", "house", "switch", "plug",
)

val cameraCardIconKeys = listOf(
    "house", "door", "motion", "presence", "sun", "plug",
)

/** Icon key theo chung loai mau the. */
fun cardIconKeysForKind(kind: String): List<String> = when (kind) {
    "room" -> roomCardIconKeys
    "light" -> lightCardIconKeys
    "sensor" -> sensorCardIconKeys
    "ac", "climate" -> acCardIconKeys
    "camera" -> cameraCardIconKeys
    else -> deviceCardIconKeys
}

// ---------- sheet wrappers ----------

@Composable
fun CardEditSheetHost(
    title: String,
    initialName: String,
    initialIconKey: String,
    fields: List<CardEditField>,
    iconKeys: List<String>,
    onDismiss: () -> Unit,
    onSave: (name: String, iconKey: String, bindings: Map<String, String>) -> Unit,
    onDelete: (() -> Unit)? = null,
    onRestore: (() -> Unit)? = null,
    onChangeTemplate: (() -> Unit)? = null,
) {
    CardEditSheet(
        title = title,
        initialName = initialName,
        initialIconKey = initialIconKey,
        fields = fields,
        iconKeys = iconKeys,
        onDismiss = onDismiss,
        // API that: iconKey nullable (null = bo chon icon).
        onSave = { name, iconKey, bindings ->
            onSave(name, iconKey.orEmpty(), bindings)
        },
        onDelete = onDelete,
        onRestore = onRestore,
        onChangeTemplate = onChangeTemplate,
    )
}

/**
 * Thu vien mau 1 cot preview (iOS v117): [onPick] nhan templateId,
 * [preview] ve the mau du lieu gia theo templateId.
 */
@Composable
fun TemplateLibraryHost(
    kind: String,
    onDismiss: () -> Unit,
    onPick: (templateId: String) -> Unit,
    preview: @Composable (templateId: String) -> Unit,
    /** Mau dang dung de danh dau trong thu vien; null = them moi. */
    currentTemplateId: String? = null,
) {
    TemplateLibrarySheet(
        kind = kind,
        onDismiss = onDismiss,
        onPick = { template -> onPick(template.id) },
        preview = { template -> preview(template.id) },
        currentTemplateId = currentTemplateId,
    )
}

// ---------- thanh phan che do sua / them the ----------

/**
 * Badge tru do goc tren phai the trong che do sua trang (iOS v118
 * muc 4: chi badge rung +-9 do trong 1,5s roi dung, the dung yen).
 */
@Composable
fun CardDeleteBadge(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    // v118 muc 4: chi badge tru rung +-9 do, ~1,5s roi dung han;
    // the dung yen. Reduce Motion: khong rung.
    val reduceMotion = rememberReduceMotion()
    val rotAnim = remember { Animatable(0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) return@LaunchedEffect
        val job = launch {
            rotAnim.snapTo(-9f)
            rotAnim.animateTo(
                9f,
                infiniteRepeatable(
                    animation = tween(140, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            )
        }
        delay(1500)
        job.cancel()
        rotAnim.animateTo(0f, tween(150, easing = LinearEasing))
    }
    val rot = rotAnim.value
    Box(
        modifier = modifier
            .offset(x = 6.dp, y = (-6).dp)
            .size(26.dp)
            .graphicsLayer { rotationZ = rot }
            .clip(CircleShape)
            .background(cs.error)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        MsIcon(
            Ms.remove, contentDescription = "Xóa thẻ",
            tint = cs.onError,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** O "+ Them the" cuoi luoi / trong che do sua, mo thu vien mau. */
@Composable
fun AddCardTile(
    label: String = "Thêm thẻ",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(M3ETokens.Corner.Card))
            .background(cs.surfaceContainerHighest)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(cs.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            MsIcon(
                Ms.add, contentDescription = null,
                tint = cs.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.size(10.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = cs.onSurface,
        )
    }
}

/**
 * The nguoi dung them (AddedCard) render trong luoi: icon + ten +
 * trang thai entity + switch neu entity bat/tat duoc. Sua/xoa qua
 * an giu yen (onCardEditMenu cua DragCardGrid) hoac badge tru o che
 * do sua trang.
 */
@Composable
fun AddedCardTile(
    card: AddedCard,
    stateText: String,
    isOn: Boolean,
    onToggle: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    // Mau Gon/Toi gian ap ca the them (iOS AddedCardView): gon disc
    // nho + dem chat, toi gian an dong trang thai.
    val compact = card.templateId.isCompactTemplate()
    val minimal = card.templateId.isMinimalTemplate()
    val discSize = if (compact) 32.dp else 38.dp
    val glyphSize = if (compact) 18.dp else 22.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .clip(RoundedCornerShape(M3ETokens.Corner.Card))
            .background(
                if (isOn) cs.primaryContainer else cs.surfaceContainerHighest,
            )
            .padding(
                horizontal = if (compact) 12.dp else 16.dp,
                vertical = if (compact) 10.dp else 14.dp,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isOn) cs.primary else cs.surfaceContainer,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // Icon theo khoa: phong qua map phong, cam bien qua
                // glyph cam bien, con lai qua DeviceIcon.
                val iconTint =
                    if (isOn) cs.onPrimary else cs.onSurfaceVariant
                when (card.iconKeyOrEmpty) {
                    in roomCardIconKeys -> MsIcon(
                        M3EIcons.room(card.iconKeyOrEmpty), null,
                        tint = iconTint,
                        modifier = Modifier.size(glyphSize),
                    )
                    "door" -> MsIcon(
                        M3EIcons.Door, null, tint = iconTint,
                        modifier = Modifier.size(glyphSize),
                    )
                    "motion" -> MsIcon(
                        M3EIcons.Motion, null, tint = iconTint,
                        modifier = Modifier.size(glyphSize),
                    )
                    "presence" -> MsIcon(
                        M3EIcons.Presence, null, tint = iconTint,
                        modifier = Modifier.size(glyphSize),
                    )
                    "smoke" -> MsIcon(
                        M3EIcons.Smoke, null, tint = iconTint,
                        modifier = Modifier.size(glyphSize),
                    )
                    "leak" -> MsIcon(
                        M3EIcons.Leak, null, tint = iconTint,
                        modifier = Modifier.size(glyphSize),
                    )
                    else -> DeviceIcon(
                        card.iconKeyOrEmpty, null,
                        tint = iconTint,
                        modifier = Modifier.size(glyphSize),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (onToggle != null) {
                M3ESwitch(checked = isOn, onCheckedChange = { onToggle() })
            }
        }
        Spacer(Modifier.height(if (minimal) 6.dp else 10.dp))
        Text(
            card.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isOn) cs.onPrimaryContainer else cs.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        if (!minimal) {
            Text(
                stateText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isOn) {
                    cs.onPrimaryContainer.copy(alpha = 0.75f)
                } else {
                    cs.onSurfaceVariant
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}

/** Entity bat/tat duoc bang switch (den/o cam/quat...). */
fun isToggleableEntity(entityId: String): Boolean =
    entityId.substringBefore('.') in
        setOf("light", "switch", "fan", "input_boolean", "humidifier")

// ---------- che do sua trang (title muc) ----------


/**
 * Hang dieu khien che do sua (v118 muc 3): nut + (52x36) va Xong
 * (cao 36) cung kich thuoc, cung hang; Khoi phuc (neu co) cung cao
 * 36. Khong con chu "Che do sua" (v118 muc 1).
 */
@Composable
fun PageEditControls(
    onAdd: () -> Unit,
    onDone: () -> Unit,
    onRestore: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onRestore != null) {
            Box(
                Modifier
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceContainerHigh)
                    .clickable(onClick = onRestore)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Khôi phục",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                )
            }
            Spacer(Modifier.size(8.dp))
        }
        Box(
            Modifier
                .width(52.dp)
                .height(36.dp)
                .clip(CircleShape)
                .background(cs.primaryContainer)
                .clickable(onClick = onAdd),
            contentAlignment = Alignment.Center,
        ) {
            MsIcon(
                Ms.add, "Thêm thẻ",
                tint = cs.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.size(8.dp))
        Box(
            Modifier
                .height(36.dp)
                .clip(CircleShape)
                .background(cs.primary)
                .clickable(onClick = onDone)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Xong",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
        }
    }
}

/**
 * Hang dieu khien che do sua trang (iOS v118 pageEditHeader, giu
 * M3E): Khoi phuc (neu co) + nut + + Xong cung cao 36, mot hang
 * duy nhat, khong chu "Che do sua". Dung trong sheet/be mat khong
 * co title muc rieng; muc co title dung [EditableSectionTitle].
 */
@Composable
fun PageEditHeader(
    onAdd: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    onRestore: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.weight(1f))
        PageEditControls(onAdd = onAdd, onDone = onDone, onRestore = onRestore)
    }
}

/**
 * Title muc an giu vao che do sua trang (iOS M3ESectionTitle
 * editSurface): an giu title -> [onEnterEditMode]; trong che do sua
 * cham title doi ten (persist sectionTitleOf/saveSectionTitle, icon
 * but chi), hang title kem Khoi phuc / nut + / Xong. Bo cuc/padding
 * nhu M3ESectionHeader (top 20, bottom 12, ngang 4) de thay the
 * thang title muc cu khong doi nhip trang.
 */
@Composable
fun EditableSectionTitle(
    defaultTitle: String,
    surface: String,
    editMode: Boolean,
    onEnterEditMode: () -> Unit,
    onAdd: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    onRestore: (() -> Unit)? = null,
    delayMs: Int = 0,
    /** Trong sheet: padding gon top 4/bottom 0 thay vi muc trang. */
    compact: Boolean = false,
    /** v118: hang +/Xong duy nhat cua trang; muc khac chi doi ten. */
    showControls: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var titleVersion by remember { mutableIntStateOf(0) }
    var renaming by remember { mutableStateOf(false) }
    val shown = remember(titleVersion, surface, defaultTitle) {
        sectionTitleOf(context, surface, defaultTitle)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = if (compact) 4.dp else M3ETokens.Spacing.Xl,
                bottom = if (compact) 0.dp else M3ETokens.Spacing.Md,
            )
            .padding(horizontal = M3ETokens.Spacing.Xs)
            .riseIn(delayMs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.pointerInput(editMode, surface) {
                detectTapGestures(
                    onLongPress = { onEnterEditMode() },
                    onTap = { if (editMode) renaming = true },
                )
            },
        ) {
            Text(
                shown,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = M3ETokens.Text.SectionTitle.fontSize,
                    lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                ),
                fontWeight = FontWeight.Bold,
                letterSpacing = M3ETokens.LetterSpacing.Tight,
                color = cs.onSurface,
            )
            if (editMode) {
                Spacer(Modifier.size(6.dp))
                MsIcon(
                    Ms.edit, "Đổi tên mục",
                    tint = cs.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (editMode && showControls) {
            Spacer(Modifier.weight(1f))
            PageEditControls(
                onAdd = onAdd, onDone = onDone, onRestore = onRestore,
            )
        }
    }
    if (renaming) {
        var draft by remember(shown) { mutableStateOf(shown) }
        AlertDialog(
            onDismissRequest = { renaming = false },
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
                        saveSectionTitle(context, surface, defaultTitle, draft)
                        titleVersion++
                        renaming = false
                    },
                ) { Text("Lưu") }
            },
            dismissButton = {
                TextButton(onClick = { renaming = false }) { Text("Hủy") }
            },
        )
    }
}

// ---------- tuy chon cap trang (v118 muc 2) ----------

/**
 * Trang lon cua app: be mat luoi thuoc trang + be mat nhan the lon
 * khi them tu title trang (iOS PageEditTarget, khoa be mat Android).
 * KHONG hinh nen tung trang: user chot hinh nen chung sang/toi.
 */
data class PageEditTarget(
    val pageKey: String,
    val defaultTitle: String,
    val surfaces: List<String>,
    val addSurface: String,
    val addKind: String,
    /** Be mat hien hang +/Xong duy nhat cua trang. */
    val headerSurface: String,
) {
    companion object {
        val home = PageEditTarget(
            "home", "Nhà",
            listOf("home_sections", "home_rooms"),
            addSurface = "home_rooms", addKind = "room",
            headerSurface = "home_rooms",
        )
        val energy = PageEditTarget(
            "energy", "Năng lượng",
            listOf("energy_electric", "energy_solar", "energy_water"),
            addSurface = "energy_electric", addKind = "section",
            headerSurface = "energy_electric",
        )
        val security = PageEditTarget(
            "security", "An ninh",
            listOf("security_door", "security_motion", "security_env"),
            addSurface = "security_door", addKind = "sensor",
            headerSurface = "security_door",
        )
        val profile = PageEditTarget(
            "profile", "Thông tin",
            listOf("me_sections"),
            addSurface = "me_sections", addKind = "section",
            headerSurface = "me_sections",
        )
        val brief = PageEditTarget(
            "brief", "Brief",
            listOf("brief_yesterday", "brief_month_closed", "brief_month_live"),
            addSurface = "brief_yesterday", addKind = "section",
            headerSurface = "brief_yesterday",
        )
        val all = listOf(home, energy, security, profile, brief)
        fun pageOfSurface(surface: String): PageEditTarget? =
            all.firstOrNull { surface in it.surfaces }
    }
}

/**
 * Trang thai che do sua cap trang dung chung (iOS
 * CardCustomizationStore.pageEditSurfaces + pageEditHeaderSurface):
 * vao sua tu title trang thi moi be mat cua trang cung sua, hang
 * +/Xong chi hien o headerSurface; Xong thoat ca trang. Be mat mount
 * sau (doi sub-tab) doc trang thai nay tu vao theo.
 */
object PageEditState {
    var surfaces by mutableStateOf<Set<String>>(emptySet())
        private set
    var headerSurface by mutableStateOf<String?>(null)
        private set
    /** Tang moi lan the them/xoa o cap trang de be mat doc lai. */
    var addedVersion by mutableIntStateOf(0)
        private set

    fun isEditing(surface: String): Boolean = surface in surfaces

    fun enterPage(target: PageEditTarget) {
        headerSurface = target.headerSurface
        surfaces = surfaces + target.surfaces
    }

    fun enterSurface(surface: String) {
        if (surfaces.isEmpty()) {
            headerSurface =
                PageEditTarget.pageOfSurface(surface)?.headerSurface ?: surface
        }
        surfaces = surfaces + surface
    }

    /** Xong: thoat ca trang chua be mat (be mat le chi thoat minh no). */
    fun exit(surface: String) {
        val page = PageEditTarget.pageOfSurface(surface)
        surfaces = surfaces - (page?.surfaces?.toSet() ?: setOf(surface))
        if (surfaces.isEmpty()) headerSurface = null
    }

    fun bumpAdded() { addedVersion++ }
}

/** Ten title trang user doi (khoa "page|<pageKey>", iOS pageTitle). */
fun pageTitleOf(context: Context, target: PageEditTarget): String =
    context.getSharedPreferences("hume_cardcustom_titles", 0)
        .getString("page|${target.pageKey}", null) ?: target.defaultTitle

fun savePageTitle(context: Context, target: PageEditTarget, newTitle: String) {
    val prefs = context.getSharedPreferences("hume_cardcustom_titles", 0)
    val trimmed = newTitle.trim()
    if (trimmed.isEmpty() || trimmed == target.defaultTitle) {
        prefs.edit().remove("page|${target.pageKey}").apply()
    } else {
        prefs.edit().putString("page|${target.pageKey}", trimmed).apply()
    }
}

/**
 * Boc title trang: cham hoac an giu title -> menu cap trang (Sua
 * trang / Them the lon / Doi ten trang; khong hinh nen tung trang
 * theo chot user). [title] nhan ten trang hien tai (da doi ten thi
 * hien ten moi) de ve title. Them the lon mo thu vien mau chung
 * loai cua trang, them vao addSurface roi mo form gan entity.
 */
@Composable
fun PageTitleOptions(
    target: PageEditTarget,
    modifier: Modifier = Modifier,
    /** Gia tri hien tai cua entity the them (cho form sua). */
    entityValueText: (String) -> String = { it },
    knownEntities: (String) -> List<String> = { emptyList() },
    title: @Composable (String) -> Unit,
) {
    val context = LocalContext.current
    var titleVersion by remember { mutableIntStateOf(0) }
    val shown = remember(titleVersion, target.pageKey) {
        pageTitleOf(context, target)
    }
    var showMenu by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var showLibrary by remember { mutableStateOf(false) }
    var editAdded by remember { mutableStateOf<AddedCard?>(null) }

    var titleAnchor by remember {
        mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    }
    // Anh iOS 22:43: che do sua trang, nut + va Xong pill cung hang
    // title trang, goc phai. + mo thu vien the lon cua trang.
    val pageEditing = target.surfaces.any { PageEditState.isEditing(it) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    titleAnchor = androidx.compose.ui.geometry.Rect(
                        pos.x, pos.y,
                        pos.x + coords.size.width,
                        pos.y + coords.size.height,
                    )
                }
                .pointerInput(target.pageKey) {
                    detectTapGestures(
                        onTap = { showMenu = true },
                        onLongPress = { showMenu = true },
                    )
                },
        ) {
            title(shown)
        }
        if (pageEditing) {
            Spacer(Modifier.weight(1f))
            PageEditControls(
                onAdd = { showLibrary = true },
                onDone = { PageEditState.exit(target.headerSurface) },
            )
        }
    }
    if (showMenu) {
        // Menu title trang neo title (iOS v119 SwiftUI Menu native):
        // icon+nhan ngan, nhom divider, khong chu thua.
        AnchoredMenu(
            anchor = titleAnchor,
            groups = listOf(
                listOf(
                    Triple("Sửa trang", Ms.edit_note) {
                        PageEditState.enterPage(target)
                    },
                    Triple("Thêm thẻ lớn", Ms.add_box) { showLibrary = true },
                ),
                listOf(
                    Triple("Đổi tên trang", Ms.edit) { renaming = true },
                ),
            ),
            onDismiss = { showMenu = false },
        )
    }
    if (renaming) {
        var draft by remember(shown) { mutableStateOf(shown) }
        AlertDialog(
            onDismissRequest = { renaming = false },
            title = { Text("Đổi tên trang") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    label = { Text("Tên trang") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    savePageTitle(context, target, draft)
                    titleVersion++
                    renaming = false
                }) { Text("Lưu") }
            },
            dismissButton = {
                TextButton(onClick = { renaming = false }) { Text("Hủy") }
            },
        )
    }
    if (showLibrary) {
        TemplateLibraryHost(
            kind = target.addKind,
            onDismiss = { showLibrary = false },
            onPick = { templateId ->
                val card = AddedCard(
                    id = UUID.randomUUID().toString(),
                    templateId = templateId,
                    name = "Thẻ mới",
                    iconKey = cardIconKeysForKind(target.addKind).firstOrNull(),
                    entityId = "",
                )
                addAddedCard(context, target.addSurface, card)
                PageEditState.bumpAdded()
                showLibrary = false
                editAdded = card
            },
            preview = { templateId ->
                AddedCardTile(
                    card = AddedCard(
                        id = "sample", templateId = templateId,
                        name = "Thẻ mẫu",
                        iconKey = cardIconKeysForKind(target.addKind)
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
    editAdded?.let { card ->
        CardEditSheetHost(
            title = "Sửa thẻ đã thêm",
            initialName = card.name,
            initialIconKey = card.iconKeyOrEmpty,
            fields = listOf(
                CardEditField(
                    key = "main",
                    label = "Entity ID",
                    entityId = card.entityIdOrEmpty,
                    valueText = if (card.entityIdOrEmpty.isBlank()) {
                        "Chưa gắn"
                    } else {
                        entityValueText(card.entityIdOrEmpty)
                    },
                    knownEntities = knownEntities(card.entityIdOrEmpty),
                ),
            ),
            iconKeys = cardIconKeysForKind(target.addKind),
            onDismiss = { editAdded = null },
            onSave = { name, iconKey, bindings ->
                updateAddedCard(
                    context, target.addSurface,
                    card.copy(
                        name = name.trim().ifEmpty { card.name },
                        iconKey = iconKey.trim()
                            .ifEmpty { card.iconKeyOrEmpty },
                        entityId = bindings["main"]?.trim() ?: "",
                    ),
                )
                PageEditState.bumpAdded()
                editAdded = null
            },
            onDelete = {
                removeAddedCard(context, target.addSurface, card.id)
                PageEditState.bumpAdded()
                editAdded = null
            },
        )
    }
}

/**
 * The lon user them o be mat section (Energy/Me/Brief — luoi section
 * khong tu render the them nhu phong/cam bien): ve duoi luoi, trong
 * che do sua trang co badge tru xoa + hang +/Xong duy nhat cua trang
 * khi [surface] la headerSurface.
 */
@Composable
fun AddedSectionCards(
    surface: String,
    stateText: (AddedCard) -> String,
    isOn: (AddedCard) -> Boolean = { false },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val version = PageEditState.addedVersion
    val added = remember(version, surface) { addedCardsOf(context, surface) }
    val editing = PageEditState.isEditing(surface)
    var showLibrary by remember { mutableStateOf(false) }
    if (added.isEmpty() && !editing) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        added.forEach { card ->
            Box {
                AddedCardTile(
                    card = card,
                    stateText = stateText(card),
                    isOn = isOn(card),
                    onToggle = null,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (editing) {
                    CardDeleteBadge(
                        onClick = {
                            removeAddedCard(context, surface, card.id)
                            PageEditState.bumpAdded()
                        },
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                }
            }
        }
    }
    if (showLibrary) {
        TemplateLibraryHost(
            kind = "section",
            onDismiss = { showLibrary = false },
            onPick = { templateId ->
                addAddedCard(
                    context, surface,
                    AddedCard(
                        id = UUID.randomUUID().toString(),
                        templateId = templateId,
                        name = "Thẻ mới",
                        iconKey = cardIconKeysForKind("section").firstOrNull(),
                        entityId = "",
                    ),
                )
                PageEditState.bumpAdded()
                showLibrary = false
            },
            preview = { templateId ->
                AddedCardTile(
                    card = AddedCard(
                        id = "sample", templateId = templateId,
                        name = "Thẻ mẫu",
                        iconKey = cardIconKeysForKind("section").firstOrNull(),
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
}

// ---------- menu an giu the (iOS v119 NativeMenuView) ----------

/**
 * Menu chinh sua tung the neo dung the (iOS v119: popover 240dp,
 * nhom cach nhau divider, Xoa do cuoi; bo Khoi phuc khoi menu —
 * nam trong form sua). [anchor] la khung the theo toa do cua so
 * (px, DragCardGrid cap): menu mo duoi the, the sat day thi mo len
 * tren, kep ngang trong man hinh. Muc nao action null thi an;
 * nhom rong tu bien mat. Chi icon + nhan ngan, khong chu thich.
 */
@Composable
fun CardEditMenu(
    anchor: androidx.compose.ui.geometry.Rect,
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onChangeTemplate: (() -> Unit)? = null,
    onAdd: (() -> Unit)? = null,
    onPageEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val groups = listOf(
        listOfNotNull(
            onEdit?.let { Triple("Sửa thẻ", Ms.edit, it) },
            onChangeTemplate?.let { Triple("Đổi mẫu thẻ", Ms.grid_view, it) },
        ),
        listOfNotNull(
            onAdd?.let { Triple("Thêm thẻ mới", Ms.add_box, it) },
            onPageEdit?.let { Triple("Sửa trang", Ms.edit_note, it) },
        ),
        listOfNotNull(
            onDelete?.let { Triple("Xóa thẻ", Ms.delete, it) },
        ),
    ).filter { it.isNotEmpty() }
    AnchoredMenu(anchor = anchor, groups = groups, onDismiss = onDismiss)
}

/**
 * Popup menu neo [anchor] (khung the/title, toa do cua so px),
 * khop anh iOS 22:43: rong 240dp, bo 24dp, hang 48dp nhan trai
 * icon phai, nhom cach divider inset, "Xóa thẻ" do, mui ten chi
 * vao the (menu duoi the mui ten len, menu tren the mui ten
 * xuong, mui ten canh giua the). Mo duoi anchor, sat day thi mo
 * len tren.
 */
@Composable
private fun AnchoredMenu(
    anchor: androidx.compose.ui.geometry.Rect,
    groups: List<List<Triple<String, String, () -> Unit>>>,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val density = androidx.compose.ui.platform.LocalDensity.current
    val config = LocalConfiguration.current
    if (groups.isEmpty()) return
    val menuWidthDp = 240.dp
    val rowHeightDp = 48.dp
    val arrowHeightDp = 10.dp
    val marginPx = with(density) { 12.dp.toPx() }
    val gapPx = with(density) { 4.dp.toPx() }
    val rowCount = groups.sumOf { it.size }
    val menuHeightPx = with(density) {
        (rowHeightDp * rowCount + arrowHeightDp + 16.dp +
            (groups.size - 1).dp).toPx()
    }
    val windowHeightPx = with(density) { config.screenHeightDp.dp.toPx() }
    val windowWidthPx = with(density) { config.screenWidthDp.dp.toPx() }
    // Provider toa do cua so tuyet doi: menu neo dung the ke ca khi
    // composable long sau (LazyColumn item, sheet). Cung cong thuc
    // chon duoi/tren voi mui ten ben duoi de khong lech huong.
    val below = anchor.bottom + gapPx + menuHeightPx <=
        windowHeightPx - marginPx
    val menuXPx = anchor.left.coerceIn(
        marginPx,
        (windowWidthPx - with(density) { menuWidthDp.toPx() } - marginPx)
            .coerceAtLeast(marginPx),
    )
    val arrowXPx = (anchor.center.x - menuXPx).coerceIn(
        with(density) { 28.dp.toPx() },
        with(density) { (menuWidthDp - 28.dp).toPx() },
    )
    val positionProvider = remember(anchor, marginPx, gapPx, below) {
        object : androidx.compose.ui.window.PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: androidx.compose.ui.unit.IntRect,
                windowSize: androidx.compose.ui.unit.IntSize,
                layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                popupContentSize: androidx.compose.ui.unit.IntSize,
            ): androidx.compose.ui.unit.IntOffset {
                val x = anchor.left.coerceIn(
                    marginPx,
                    (windowSize.width - popupContentSize.width - marginPx)
                        .coerceAtLeast(marginPx),
                )
                val y = if (below) {
                    anchor.bottom + gapPx
                } else {
                    (anchor.top - gapPx - popupContentSize.height)
                        .coerceAtLeast(marginPx)
                }
                return androidx.compose.ui.unit.IntOffset(
                    x.toInt(), y.toInt(),
                )
            }
        }
    }
    androidx.compose.ui.window.Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Column(modifier = Modifier.width(menuWidthDp)) {
            if (below) {
                MenuArrow(
                    pointingUp = true,
                    color = cs.surfaceContainerHigh,
                    centerXPx = arrowXPx,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cs.surfaceContainerHigh)
                    .padding(vertical = 8.dp),
            ) {
                groups.forEachIndexed { groupIndex, group ->
                    if (groupIndex > 0) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .height(1.dp)
                                .background(cs.outlineVariant),
                        )
                    }
                    group.forEach { (label, glyph, action) ->
                        val destructive = label == "Xóa thẻ"
                        val tint = if (destructive) cs.error else cs.onSurface
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeightDp)
                                .clickable {
                                    onDismiss()
                                    action()
                                }
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.bodyMedium
                                    .copy(fontSize = 16.sp, lineHeight = 20.sp),
                                fontWeight = FontWeight.Medium,
                                color = tint,
                                modifier = Modifier.weight(1f),
                            )
                            MsIcon(
                                glyph, null,
                                modifier = Modifier.size(22.dp),
                                tint = tint,
                            )
                        }
                    }
                }
            }
            if (!below) {
                MenuArrow(
                    pointingUp = false,
                    color = cs.surfaceContainerHigh,
                    centerXPx = arrowXPx,
                )
            }
        }
    }
}

/** Mui ten tam giac cua menu popover chi vao the (anh iOS). */
@Composable
private fun MenuArrow(
    pointingUp: Boolean,
    color: androidx.compose.ui.graphics.Color,
    centerXPx: Float,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    Box(Modifier.fillMaxWidth().height(10.dp)) {
        Canvas(
            Modifier
                .offset(x = with(density) { (centerXPx).toDp() } - 10.dp)
                .size(width = 20.dp, height = 10.dp),
        ) {
            val path = Path().apply {
                if (pointingUp) {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                } else {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width / 2f, size.height)
                }
                close()
            }
            drawPath(path, color)
        }
    }
}

/** Xac nhan xoa the tu menu (iOS alert "Xóa thẻ này?"). */
@Composable
fun CardDeleteConfirm(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xóa thẻ này?") },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onConfirm()
            }) {
                Text(
                    "Xóa",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}
