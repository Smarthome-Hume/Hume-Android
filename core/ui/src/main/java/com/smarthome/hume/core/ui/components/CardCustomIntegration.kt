package com.smarthome.hume.core.ui.components

import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.ui.theme.M3ETokens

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
) {
    TemplateLibrarySheet(
        kind = kind,
        onDismiss = onDismiss,
        onPick = { template -> onPick(template.id) },
        preview = { template -> preview(template.id) },
    )
}

// ---------- thanh phan che do sua / them the ----------

/**
 * Badge tru do goc tren trai the trong che do sua trang (iOS v117:
 * badge do + jiggle). Rung nhe lien tuc khi con o che do sua
 * (don gian hoa M3E: chi badge rung, the khong rung).
 */
@Composable
fun CardDeleteBadge(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "cardJiggle")
    val rot by transition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(160, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cardJiggleRot",
    )
    Box(
        modifier = modifier
            .offset(x = (-6).dp, y = (-6).dp)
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
                tint = cs.onPrimaryContainer,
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .clip(RoundedCornerShape(M3ETokens.Corner.Card))
            .background(
                if (isOn) cs.primaryContainer else cs.surfaceContainerHighest,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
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
                        modifier = Modifier.size(22.dp),
                    )
                    "door" -> MsIcon(
                        M3EIcons.Door, null, tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                    "motion" -> MsIcon(
                        M3EIcons.Motion, null, tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                    "presence" -> MsIcon(
                        M3EIcons.Presence, null, tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                    "smoke" -> MsIcon(
                        M3EIcons.Smoke, null, tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                    "leak" -> MsIcon(
                        M3EIcons.Leak, null, tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                    else -> DeviceIcon(
                        card.iconKeyOrEmpty, null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (onToggle != null) {
                M3ESwitch(checked = isOn, onCheckedChange = { onToggle() })
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            card.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isOn) cs.onPrimaryContainer else cs.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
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

/** Entity bat/tat duoc bang switch (den/o cam/quat...). */
fun isToggleableEntity(entityId: String): Boolean =
    entityId.substringBefore('.') in
        setOf("light", "switch", "fan", "input_boolean", "humidifier")
