package com.smarthome.hume.core.ui.components

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.json.JSONArray
import org.json.JSONObject

// =====================================================================
// CardCustomization — khung chỉnh sửa/tùy biến thẻ (port iOS v115–v117,
// CardCustomization.swift @659a0c5). Giữ M3E Android, không Liquid Glass.
//
// - Override theo (surface, key): tên/icon/mẫu/ẩn + entityBindings
//   (entity phụ theo khóa trường, vd nhiệt độ/độ ẩm/điều hòa của thẻ
//   phòng, công suất của thẻ thiết bị — iOS v117 extraEntities).
// - Thẻ người dùng thêm theo bề mặt (AddedCard).
// - Thư viện mẫu theo chủng loại, preview sống 1 cột full-width (v117
//   phương án B): preview phía trên nhãn, chạm mẫu là áp + đóng sheet.
// - Persist SharedPreferences "hume_cardcustom_v1", JSON org.json
//   (tương ứng UserDefaults `hume.cardcustom.v1` bên iOS).
// Chưa tùy biến thì bề mặt hiển thị đúng mặc định như trước.
// =====================================================================

/** Ghi đè hiển thị của một thẻ có sẵn trên một bề mặt. */
data class CardOverride(
    val name: String? = null,
    val iconKey: String? = null,
    val templateId: String? = null,
    val hidden: Boolean = false,
    val entityBindings: Map<String, String> = emptyMap(),
)

/** Thẻ người dùng tự thêm vào một bề mặt. */
data class AddedCard(
    val id: String,
    val templateId: String,
    val name: String,
    val iconKey: String?,
    val entityId: String?,
)

/**
 * Kho tùy biến thẻ. Mọi thao tác đọc/ghi đồng bộ trên
 * SharedPreferences "hume_cardcustom_v1" (apply — ghi đĩa bất đồng bộ),
 * khóa nội bộ có tiền tố độ dài surface nên surface/key chứa "|" vẫn
 * không lẫn nhau. An toàn gọi từ nhiều thread (khóa nội bộ).
 *
 * Lưu ý: store không tự phát tín hiệu render lại — bề mặt gọi đọc lại
 * sau khi sửa (vd tăng version state của mình) như iOS dùng
 * `version` của CardCustomizationStore.
 */
object CardCustomStore {
    private const val PREFS_NAME = "hume_cardcustom_v1"
    private val lock = Any()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun overridePrefix(surface: String): String =
        "override|${surface.length}|$surface|"

    private fun overrideKey(surface: String, key: String): String =
        overridePrefix(surface) + key

    private fun addedKey(surface: String): String =
        "added|${surface.length}|$surface"

    fun override(context: Context, surface: String, key: String): CardOverride? {
        val raw = prefs(context).getString(overrideKey(surface, key), null) ?: return null
        return runCatching { overrideFromJson(JSONObject(raw)) }.getOrNull()
    }

    fun saveOverride(context: Context, surface: String, key: String, override: CardOverride) {
        synchronized(lock) {
            prefs(context).edit()
                .putString(overrideKey(surface, key), overrideToJson(override).toString())
                .apply()
        }
    }

    fun clearOverride(context: Context, surface: String, key: String) {
        synchronized(lock) {
            prefs(context).edit().remove(overrideKey(surface, key)).apply()
        }
    }

    fun addedCards(context: Context, surface: String): List<AddedCard> {
        val raw = prefs(context).getString(addedKey(surface), null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { i -> addedFromJson(array.getJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    /** Thêm thẻ; trùng id thì thay thế thẻ cũ cùng id (không nhân đôi). */
    fun addCard(context: Context, surface: String, card: AddedCard) {
        synchronized(lock) {
            val next = addedCards(context, surface).filterNot { it.id == card.id } + card
            saveAdded(context, surface, next)
        }
    }

    fun removeAddedCard(context: Context, surface: String, id: String) {
        synchronized(lock) {
            saveAdded(context, surface, addedCards(context, surface).filterNot { it.id == id })
        }
    }

    /**
     * Khôi phục mặc định toàn bề mặt: xóa mọi override (kể cả thẻ đang
     * ẩn) và mọi thẻ người dùng thêm của bề mặt đó.
     */
    fun restoreSurface(context: Context, surface: String) {
        synchronized(lock) {
            val prefs = prefs(context)
            val editor = prefs.edit()
            val prefix = overridePrefix(surface)
            prefs.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
            editor.remove(addedKey(surface))
            editor.apply()
        }
    }

    private fun saveAdded(context: Context, surface: String, cards: List<AddedCard>) {
        val array = JSONArray()
        cards.forEach { array.put(addedToJson(it)) }
        prefs(context).edit().putString(addedKey(surface), array.toString()).apply()
    }

    // ---- JSON (org.json) ----

    private fun overrideToJson(o: CardOverride): JSONObject = JSONObject().apply {
        o.name?.let { put("name", it) }
        o.iconKey?.let { put("iconKey", it) }
        o.templateId?.let { put("templateId", it) }
        put("hidden", o.hidden)
        if (o.entityBindings.isNotEmpty()) {
            put("entityBindings", JSONObject(o.entityBindings))
        }
    }

    private fun overrideFromJson(json: JSONObject): CardOverride {
        val bindings = mutableMapOf<String, String>()
        json.optJSONObject("entityBindings")?.let { obj ->
            obj.keys().forEach { k -> bindings[k] = obj.optString(k) }
        }
        return CardOverride(
            name = json.optStringOrNull("name"),
            iconKey = json.optStringOrNull("iconKey"),
            templateId = json.optStringOrNull("templateId"),
            hidden = json.optBoolean("hidden", false),
            entityBindings = bindings,
        )
    }

    private fun addedToJson(card: AddedCard): JSONObject = JSONObject().apply {
        put("id", card.id)
        put("templateId", card.templateId)
        put("name", card.name)
        card.iconKey?.let { put("iconKey", it) }
        card.entityId?.let { put("entityId", it) }
    }

    private fun addedFromJson(json: JSONObject): AddedCard = AddedCard(
        id = json.optString("id"),
        templateId = json.optString("templateId"),
        name = json.optString("name"),
        iconKey = json.optStringOrNull("iconKey"),
        entityId = json.optStringOrNull("entityId"),
    )

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (has(key) && !isNull(key)) optString(key) else null
}

// =====================================================================
// Thư viện mẫu thẻ — id/label đúng registry iOS (CardTemplateRegistry).
// Chủng loại (kind): "room" | "device" | "sensor" | "light" | "ac" |
// "camera" | "section" | "chart". Điều hòa dùng kind "ac" phía Android
// nhưng id mẫu giữ nguyên iOS "climate.*"; forKind("climate") cũng
// trả cùng danh sách để hai phía gọi kiểu nào cũng khớp.
// =====================================================================

data class CardTemplate(
    val id: String,
    val kind: String,
    val label: String,
    /** Mo ta mau (registry iOS CardTemplate.desc). */
    val desc: String = "",
)

object CardTemplates {
    val all: List<CardTemplate> = listOf(
        CardTemplate("light.standard", "light", "Chuẩn", "Icon, toggle, tên và trạng thái như hiện tại"),
        CardTemplate("light.compact", "light", "Gọn", "Disc nhỏ, đệm chặt, trạng thái rút gọn"),
        CardTemplate("light.minimal", "light", "Tối giản", "Chỉ icon, tên và toggle"),
        CardTemplate("device.standard", "device", "Chuẩn", "Icon, toggle, tên và trạng thái như hiện tại"),
        CardTemplate("device.compact", "device", "Gọn", "Disc nhỏ, đệm chặt, trạng thái rút gọn"),
        CardTemplate("device.minimal", "device", "Tối giản", "Chỉ icon, tên và toggle"),
        CardTemplate("climate.standard", "ac", "Chuẩn", "Trạng thái điều hòa và nhiệt độ"),
        CardTemplate("climate.compact", "ac", "Gọn", "Một dòng trạng thái + nhiệt độ"),
        CardTemplate("camera.standard", "camera", "Chuẩn", "Icon camera và trạng thái luồng"),
        CardTemplate("camera.compact", "camera", "Gọn", "Icon nhỏ và trạng thái rút gọn"),
        CardTemplate("sensor.standard", "sensor", "Chuẩn", "Icon, tên, thời gian và pill trạng thái"),
        CardTemplate("sensor.compact", "sensor", "Gọn", "Disc nhỏ, thời gian rút gọn"),
        CardTemplate("sensor.minimal", "sensor", "Tối giản", "Icon, tên và chấm trạng thái"),
        CardTemplate("room.standard", "room", "Chuẩn", "Icon phòng, nhiệt độ, tên và số thiết bị bật"),
        CardTemplate("room.compact", "room", "Gọn", "Bố cục cấp trung bất kể mật độ hàng"),
        CardTemplate("room.minimal", "room", "Tối giản", "Bố cục dọc cấp hẹp, meta chỉ số bật"),
        CardTemplate("chart.bar", "chart", "Cột tuần", "Cột theo ngày, đường trung bình (mẫu hiện tại)"),
        CardTemplate("chart.pill", "chart", "Cột pill", "Cột capsule, hôm nay nổi bật"),
        CardTemplate("chart.line", "chart", "Đường", "Đường xu hướng theo ngày"),
        CardTemplate("chart.donut", "chart", "Donut", "Vòng tỉ trọng hôm nay trong tuần"),
        CardTemplate("chart.gauge", "chart", "Đồng hồ", "Cung đo hôm nay so với ngày cao nhất"),
        CardTemplate("section.standard", "section", "Chuẩn", "Thẻ mục như hiện tại"),
        CardTemplate("section.compact", "section", "Gọn", "Thẻ mục đệm chặt"),
    )

    fun forKind(kind: String): List<CardTemplate> {
        val normalized = when (kind.trim().lowercase()) {
            "climate" -> "ac"
            else -> kind.trim().lowercase()
        }
        return all.filter { it.kind == normalized }
    }

    fun byId(id: String?): CardTemplate? =
        if (id == null) null else all.firstOrNull { it.id == id }

    /** Mau mac dinh cua chung loai (iOS defaultTemplate): mau dau danh sach. */
    fun defaultForKind(kind: String): CardTemplate? = forKind(kind).firstOrNull()
}

// =====================================================================
// Form sửa thẻ
// =====================================================================

/**
 * Một trường entity của thẻ trong form sửa (v117: form hiện đúng nội
 * dung thẻ đang có — entity thật + giá trị hiện tại — không chỉ id
 * trống/generic). [valueText] do bề mặt cấp từ state hiện tại của
 * [entityId]; rỗng = hiện "Không rõ".
 */
data class CardEditField(
    val key: String,
    val label: String,
    val entityId: String,
    val valueText: String,
    /**
     * Entity da biet de chon thay nhap tay (iOS knownEntities tu
     * entityCache; Android be mat loc tu entityStates, toi da 60).
     * Rong = khong hien menu chon.
     */
    val knownEntities: List<String> = emptyList(),
)

private val ENTITY_ID_REGEX = Regex("^[a-z0-9_]+\\.[a-z0-9_]+$")

/** Entity id hợp lệ: rỗng (gỡ gắn) hoặc đúng dạng domain.tên như iOS. */
private fun isValidEntityId(raw: String): Boolean {
    val e = raw.trim()
    return e.isEmpty() || ENTITY_ID_REGEX.matches(e)
}

/**
 * Icon theo iconKey người dùng chọn: key phòng của [M3EIcons.room]
 * (bed/sofa/bath/kitchen/hallway/archive/child/sparkles) đi qua map
 * phòng, còn lại qua [DeviceIcon] (tên glyph Ms trực tiếp, vector tự
 * vẽ fridge/fan/tv/snowflake, hoặc key thiết bị bulb/plug/switch...).
 */
@Composable
private fun CardCustomIcon(
    iconKey: String,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color,
) {
    when (iconKey) {
        "bed", "child", "sparkles", "sofa", "bath", "kitchen", "hallway",
        "archive", "home", "washer" ->
            MsIcon(M3EIcons.room(iconKey), iconKey, modifier = modifier, tint = tint)
        // Cam bien: cung map SensorCard dung, truoc day roi qua
        // DeviceIcon -> fallback Power (tia set) cho moi key cam bien.
        "door" -> MsIcon(M3EIcons.Door, iconKey, modifier = modifier, tint = tint)
        "motion" -> MsIcon(M3EIcons.Motion, iconKey, modifier = modifier, tint = tint)
        "presence" -> MsIcon(M3EIcons.Presence, iconKey, modifier = modifier, tint = tint)
        "smoke" -> MsIcon(M3EIcons.Smoke, iconKey, modifier = modifier, tint = tint)
        "leak" -> MsIcon(M3EIcons.Leak, iconKey, modifier = modifier, tint = tint)
        else -> DeviceIcon(iconKey, iconKey, modifier = modifier, tint = tint)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardCustomSheetContainer(
    title: String,
    onDismiss: () -> Unit,
    /** Nut hanh dong phai header (Luu cua form sua, iOS toolbar). */
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = M3ETokens.Corner.SheetTop,
            topEnd = M3ETokens.Corner.SheetTop,
        ),
        containerColor = LocalHumeExtraColors.current.pageBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) {
            // Header kieu iOS toolbar: Huy | title | Luu (form sua)
            // hoac title | X (thu vien). Khong chu thua.
            Row(
                modifier = Modifier.fillMaxWidth().height(44.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (headerAction != null) {
                    Text(
                        "Hủy",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = M3ETokens.Text.Body.fontSize,
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ),
                        fontWeight = FontWeight.Medium,
                        color = cs.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = M3ETokens.Text.SheetTitle.fontSize,
                        lineHeight = M3ETokens.Text.SheetTitle.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    textAlign = if (headerAction != null) {
                        androidx.compose.ui.text.style.TextAlign.Center
                    } else {
                        androidx.compose.ui.text.style.TextAlign.Start
                    },
                )
                if (headerAction != null) {
                    headerAction()
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceContainer)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        MsIcon(
                            M3EIcons.Close, "Đóng",
                            modifier = Modifier.size(20.dp),
                            tint = cs.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

/**
 * The nhom cua mot muc form: MOT nen tonal duy nhat cho ca muc —
 * nhan muc + gia tri hien tai nam TRONG the (hang dau), noi dung
 * ben duoi. O nhap/disc ben trong dung surfaceContainerHighest
 * (cao hon nen the 1 bac) de phan cap, khong 2 lop nen trung nhau,
 * khong nhan treo ngoai nen. [title] null = the hanh dong thuan.
 */
@Composable
private fun CardCustomSectionCard(
    title: String? = null,
    trailing: String? = null,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(M3ETokens.Corner.Card))
            .background(cs.surfaceContainer)
            .padding(16.dp),
    ) {
        if (title != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = M3ETokens.Text.BodySmall.fontSize,
                        lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (!trailing.isNullOrBlank()) {
                    Text(
                        trailing,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = M3ETokens.Text.BodySmall.fontSize,
                            lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        content()
    }
}

/** Nhan muc entity ngan: bo tien to "Entity " thua ("Entity ID" -> "Entity"). */
private fun shortFieldLabel(label: String): String =
    label.removePrefix("Entity ").ifBlank { "Entity" }
        .replaceFirstChar { it.uppercase() }

/**
 * Sheet sửa một thẻ, cấu trúc Form iOS v119: header Hủy | title |
 * Lưu; các muc nhom the tonal — Tên, Icon, từng entity (nhan ngan +
 * gia tri hien tai o dau muc, o nhap, chon entity), Đổi mẫu, Khôi
 * phục. Khong chu thich, khong nhan trung. Xoa the nam o menu an
 * giu (destructive cuoi) nhu iOS — [onDelete] giu cho API cu, form
 * khong con nut xoa. [onSave] nhan ten da trim, iconKey chon va
 * bindings theo khoa truong; sheet tu dong sau Luu/Khoi phuc.
 */
@Composable
fun CardEditSheet(
    title: String,
    initialName: String,
    initialIconKey: String?,
    fields: List<CardEditField>,
    iconKeys: List<String>,
    onDismiss: () -> Unit,
    onSave: (name: String, iconKey: String?, bindings: Map<String, String>) -> Unit,
    onDelete: (() -> Unit)? = null,
    onRestore: (() -> Unit)? = null,
    /** Mo thu vien mau cho chinh the nay (iOS menu "Doi mau the"). */
    onChangeTemplate: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    // Khóa state theo nội dung đầu vào: caller recompose với list mới
    // cùng nội dung không làm mất phần đang sửa dở.
    val stateKey = remember(initialName, initialIconKey, fields) {
        initialName + "|" + initialIconKey + "|" +
            fields.joinToString(",") { it.key + "=" + it.entityId }
    }
    var name by remember(stateKey) { mutableStateOf(initialName) }
    var iconKey by remember(stateKey) { mutableStateOf(initialIconKey) }
    var bindings by remember(stateKey) {
        mutableStateOf(fields.associate { it.key to it.entityId })
    }

    val entitiesValid = fields.all { isValidEntityId(bindings[it.key] ?: it.entityId) }
    // Icon hiện tại luôn có mặt trong lưới kể cả khi caller không liệt kê.
    val shownIconKeys = remember(iconKeys, initialIconKey) {
        if (initialIconKey != null && initialIconKey !in iconKeys) {
            listOf(initialIconKey) + iconKeys
        } else {
            iconKeys
        }
    }

    CardCustomSheetContainer(
        title = title,
        onDismiss = onDismiss,
        headerAction = {
            Text(
                "Lưu",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = M3ETokens.Text.Body.fontSize,
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                fontWeight = FontWeight.Bold,
                color = if (entitiesValid) cs.primary
                else cs.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = entitiesValid) {
                        onSave(
                            name.trim(),
                            iconKey,
                            fields.associate {
                                it.key to (bindings[it.key] ?: it.entityId).trim()
                            },
                        )
                        onDismiss()
                    }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            )
        },
    ) {
        CardCustomSectionCard(title = "Tên") {
            M3ETextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Tên thẻ",
                containerColor = cs.surfaceContainerHighest,
            )
        }

        if (shownIconKeys.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            CardCustomSectionCard(title = "Icon") {
                shownIconKeys.chunked(6).forEachIndexed { rowIndex, rowKeys ->
                    if (rowIndex > 0) Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowKeys.forEach { key ->
                            val selected = key == iconKey
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) cs.primaryContainer
                                        else cs.surfaceContainerHighest
                                    )
                                    .clickable {
                                        iconKey = if (selected) null else key
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                CardCustomIcon(
                                    iconKey = key,
                                    modifier = Modifier.size(24.dp),
                                    tint = if (selected) cs.onPrimaryContainer
                                    else cs.onSurfaceVariant,
                                )
                            }
                        }
                        // Ô đệm giữ icon cùng khổ ở hàng cuối thiếu cột.
                        repeat(6 - rowKeys.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        fields.forEach { field ->
            val value = bindings[field.key] ?: field.entityId
            Spacer(Modifier.height(16.dp))
            CardCustomSectionCard(
                title = shortFieldLabel(field.label),
                trailing = field.valueText.ifBlank { null },
            ) {
                M3ETextField(
                    value = value,
                    onValueChange = { bindings = bindings + (field.key to it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "vd sensor.phong_khach",
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    containerColor = cs.surfaceContainerHighest,
                )
                if (!isValidEntityId(value)) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Sai định dạng domain.tên",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = M3ETokens.Text.BodySmall.fontSize,
                            lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                        ),
                        color = cs.error,
                    )
                }
                if (field.knownEntities.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))
                    var menuOpen by remember(stateKey, field.key) {
                        mutableStateOf(false)
                    }
                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                                .clickable { menuOpen = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "Chọn entity",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = M3ETokens.Text.Body.fontSize,
                                    lineHeight = M3ETokens.Text.Body.lineHeight,
                                ),
                                fontWeight = FontWeight.Medium,
                                color = cs.primary,
                                modifier = Modifier.weight(1f),
                            )
                            MsIcon(
                                M3EIcons.ChevronDown, null,
                                modifier = Modifier.size(20.dp),
                                tint = cs.primary,
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            modifier = Modifier.heightIn(max = 360.dp),
                        ) {
                            field.knownEntities.forEach { entity ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            entity,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (entity == value) {
                                                cs.primary
                                            } else {
                                                cs.onSurface
                                            },
                                            fontWeight = if (entity == value) {
                                                FontWeight.SemiBold
                                            } else {
                                                FontWeight.Normal
                                            },
                                        )
                                    },
                                    onClick = {
                                        bindings = bindings + (field.key to entity)
                                        menuOpen = false
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (onChangeTemplate != null || onRestore != null) {
            Spacer(Modifier.height(16.dp))
            CardCustomSectionCard {
                if (onChangeTemplate != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                            .clickable(onClick = onChangeTemplate)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MsIcon(
                            Ms.palette, null,
                            modifier = Modifier.size(22.dp),
                            tint = cs.onSurfaceVariant,
                        )
                        Spacer(Modifier.size(12.dp))
                        Text(
                            "Đổi mẫu thẻ",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = M3ETokens.Text.Body.fontSize,
                                lineHeight = M3ETokens.Text.Body.lineHeight,
                            ),
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        MsIcon(
                            M3EIcons.ChevronRight, null,
                            modifier = Modifier.size(20.dp),
                            tint = cs.onSurfaceVariant,
                        )
                    }
                }
                if (onChangeTemplate != null && onRestore != null) {
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))
                }
                if (onRestore != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                            .clickable {
                                onRestore()
                                onDismiss()
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MsIcon(
                            Ms.archive, null,
                            modifier = Modifier.size(22.dp),
                            tint = cs.onSurfaceVariant,
                        )
                        Spacer(Modifier.size(12.dp))
                        Text(
                            "Khôi phục mặc định",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = M3ETokens.Text.Body.fontSize,
                                lineHeight = M3ETokens.Text.Body.lineHeight,
                            ),
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// Thư viện mẫu thẻ (v117 phương án B: MỘT cột full chiều rộng, mỗi mẫu
// preview sống phía trên nhãn; chạm mẫu áp ngay + đóng sheet, giữ
// nguyên tên/icon/entity/vị trí — phần giữ do bề mặt xử lý ở onPick).
// =====================================================================

private fun cardKindTitle(kind: String): String = when (kind.trim().lowercase()) {
    "light" -> "đèn"
    "ac", "climate" -> "điều hòa"
    "camera" -> "camera"
    "sensor" -> "cảm biến"
    "room" -> "phòng"
    "device" -> "thiết bị"
    "chart" -> "biểu đồ"
    "section" -> "mục trang"
    else -> kind
}

@Composable
fun TemplateLibrarySheet(
    kind: String,
    onDismiss: () -> Unit,
    onPick: (CardTemplate) -> Unit,
    preview: @Composable (CardTemplate) -> Unit,
    /**
     * Mau the dang dung (iOS currentTemplateId): danh dau
     * "Dang dung" + vien primary. Null khi them the moi.
     * Be mat truyen override.templateId ?: mau mac dinh chung loai.
     */
    currentTemplateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val templates = CardTemplates.forKind(kind)

    CardCustomSheetContainer(title = "Thư viện mẫu thẻ", onDismiss = onDismiss) {
        if (templates.isEmpty()) {
            Text(
                "Chưa có mẫu cho chủng loại này.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = M3ETokens.Text.Body.fontSize,
                    lineHeight = M3ETokens.Text.Body.lineHeight,
                ),
                color = cs.onSurfaceVariant,
            )
        }

        templates.forEach { template ->
            val isCurrent = template.id == currentTemplateId
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(M3ETokens.Corner.Card))
                    .background(cs.surfaceContainer)
                    .then(
                        if (isCurrent) {
                            Modifier.border(
                                2.dp, cs.primary,
                                RoundedCornerShape(M3ETokens.Corner.Card),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clickable {
                        onPick(template)
                        onDismiss()
                    }
                    .padding(16.dp),
            ) {
                // Preview sống bằng chính thẻ của bề mặt, căn giữa khổ
                // thật; lớp phủ trong suốt hứng chạm để control trong
                // preview (toggle...) không nuốt mất cú chạm chọn mẫu.
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    preview(template)
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                onPick(template)
                                onDismiss()
                            },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        template.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = M3ETokens.Text.Body.fontSize,
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (isCurrent) {
                        MsIcon(
                            M3EIcons.Check, null,
                            modifier = Modifier.size(18.dp),
                            tint = cs.primary,
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(
                            "Đang dùng",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = M3ETokens.Text.BodySmall.fontSize,
                                lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// =====================================================================
// Bieu do theo template (iOS TemplateChartView): cung du lieu tuan,
// 5 mau chart.bar/pill/line/donut/gauge. Don vi chi hien o tooltip
// cot (bar) nhu WeekChartD; donut/gauge hien so hom nay + nhan don vi.
// =====================================================================

@Composable
fun TemplateChartView(
    templateId: String?,
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    unit: String = "kWh",
) {
    if (values.isEmpty()) return
    when (templateId) {
        "chart.pill" -> PillBarChart(values = values, labels = labels, modifier = modifier)
        "chart.line" -> LineTemplateChart(values, labels, modifier)
        "chart.donut" -> DonutTemplateChart(values, unit, modifier)
        "chart.gauge" -> GaugeTemplateChart(values, unit, modifier)
        else -> WeekChartD(vals = values, labels = labels, modifier = modifier, unit = unit)
    }
}

@Composable
private fun LineTemplateChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val maxV = (values.maxOrNull() ?: 1f).coerceAtLeast(0.001f)
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val step = if (values.size > 1) {
                size.width / (values.size - 1)
            } else {
                size.width
            }
            val points = values.mapIndexed { i, v ->
                Offset(i * step, size.height - size.height * (v / maxV))
            }
            for (i in 0 until points.lastIndex) {
                drawLine(
                    color = cs.primary,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            points.forEachIndexed { i, pt ->
                drawCircle(
                    color = if (i == points.lastIndex) {
                        cs.primary
                    } else {
                        cs.primaryContainer
                    },
                    radius = 4.dp.toPx(),
                    center = pt,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            labels.forEach { label ->
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DonutTemplateChart(
    values: List<Float>,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val total = values.sum().coerceAtLeast(0.001f)
    val today = values.lastOrNull() ?: 0f
    val frac = (today / total).coerceIn(0f, 1f)
    Row(
        modifier = modifier.fillMaxWidth().height(140.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Box(
            modifier = Modifier.size(120.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(120.dp)) {
                val stroke = 16.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = cs.primaryContainer,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke),
                )
                drawArc(
                    color = cs.primary,
                    startAngle = -90f,
                    sweepAngle = 360f * frac,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Text(
                "%.0f%%".format(frac * 100),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Hôm nay",
                style = MaterialTheme.typography.labelMedium,
                color = cs.onSurfaceVariant,
            )
            Text(
                "%.1f %s".format(today, unit),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
            Text(
                "Tuần %.1f %s".format(total, unit),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GaugeTemplateChart(
    values: List<Float>,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val maxV = (values.maxOrNull() ?: 1f).coerceAtLeast(0.001f)
    val today = values.lastOrNull() ?: 0f
    val frac = (today / maxV).coerceIn(0f, 1f)
    Column(
        modifier = modifier.fillMaxWidth().height(140.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(width = 180.dp, height = 104.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Canvas(Modifier.size(width = 180.dp, height = 104.dp)) {
                val stroke = 16.dp.toPx()
                val inset = stroke / 2
                // Cung nua tren: duong kinh 180, tam o day khung.
                val arcSize = Size(size.width - stroke, (size.width - stroke))
                drawArc(
                    color = cs.primaryContainer,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = cs.primary,
                    startAngle = 180f,
                    sweepAngle = 180f * frac,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                // Cham dau cung theo frac (kiem chung hinh hoc bang
                // toa do, khong chi dua vao sweep).
                val angle = PI * (1.0 - frac)
                val radius = (size.width - stroke) / 2
                val center = Offset(size.width / 2, inset + radius)
                drawCircle(
                    color = cs.primary,
                    radius = 5.dp.toPx(),
                    center = Offset(
                        center.x + (radius * cos(angle)).toFloat(),
                        center.y - (radius * sin(angle)).toFloat(),
                    ),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "%.1f".format(today),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 28.sp,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                )
                Text(
                    "$unit hôm nay",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Cao nhất tuần %.1f %s".format(maxV, unit),
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
        )
    }
}
