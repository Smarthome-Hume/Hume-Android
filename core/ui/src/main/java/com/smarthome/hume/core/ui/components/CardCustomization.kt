package com.smarthome.hume.core.ui.components

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import com.smarthome.hume.core.ui.theme.M3ETokens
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
)

object CardTemplates {
    val all: List<CardTemplate> = listOf(
        CardTemplate("light.standard", "light", "Chuẩn"),
        CardTemplate("light.compact", "light", "Gọn"),
        CardTemplate("light.minimal", "light", "Tối giản"),
        CardTemplate("device.standard", "device", "Chuẩn"),
        CardTemplate("device.compact", "device", "Gọn"),
        CardTemplate("device.minimal", "device", "Tối giản"),
        CardTemplate("climate.standard", "ac", "Chuẩn"),
        CardTemplate("climate.compact", "ac", "Gọn"),
        CardTemplate("camera.standard", "camera", "Chuẩn"),
        CardTemplate("camera.compact", "camera", "Gọn"),
        CardTemplate("sensor.standard", "sensor", "Chuẩn"),
        CardTemplate("sensor.compact", "sensor", "Gọn"),
        CardTemplate("sensor.minimal", "sensor", "Tối giản"),
        CardTemplate("room.standard", "room", "Chuẩn"),
        CardTemplate("room.compact", "room", "Gọn"),
        CardTemplate("room.minimal", "room", "Tối giản"),
        CardTemplate("chart.bar", "chart", "Cột tuần"),
        CardTemplate("chart.pill", "chart", "Cột pill"),
        CardTemplate("chart.line", "chart", "Đường"),
        CardTemplate("chart.donut", "chart", "Donut"),
        CardTemplate("chart.gauge", "chart", "Đồng hồ"),
        CardTemplate("section.standard", "section", "Chuẩn"),
        CardTemplate("section.compact", "section", "Gọn"),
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
        "bed", "child", "sparkles", "sofa", "bath", "kitchen", "hallway", "archive" ->
            MsIcon(M3EIcons.room(iconKey), iconKey, modifier = modifier, tint = tint)
        else -> DeviceIcon(iconKey, iconKey, modifier = modifier, tint = tint)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardCustomSheetContainer(
    title: String,
    onDismiss: () -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = M3ETokens.Text.SheetTitle.fontSize,
                        lineHeight = M3ETokens.Text.SheetTitle.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    modifier = Modifier.weight(1f),
                )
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
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun CardCustomSectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = M3ETokens.Text.SectionTitle.fontSize,
            lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
        ),
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

/**
 * Sheet sửa một thẻ: ô tên, lưới chọn icon từ [iconKeys] (chạm lại icon
 * đang chọn để bỏ icon → iconKey null), từng [fields] hiện entity thật
 * + giá trị hiện tại + ô sửa entity id (validate domain.tên, rỗng =
 * gỡ gắn), nút Lưu / Khôi phục / Xóa (xóa có bước xác nhận như iOS).
 * [onSave] nhận tên đã trim, iconKey chọn và bindings theo khóa trường
 * (đủ mọi trường trong [fields], giá trị đã trim); sheet tự đóng sau
 * Lưu/Xóa/Khôi phục. [onDelete]/[onRestore] null thì ẩn nút tương ứng.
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
    var confirmingDelete by remember(stateKey) { mutableStateOf(false) }

    val entitiesValid = fields.all { isValidEntityId(bindings[it.key] ?: it.entityId) }
    // Icon hiện tại luôn có mặt trong lưới kể cả khi caller không liệt kê.
    val shownIconKeys = remember(iconKeys, initialIconKey) {
        if (initialIconKey != null && initialIconKey !in iconKeys) {
            listOf(initialIconKey) + iconKeys
        } else {
            iconKeys
        }
    }

    CardCustomSheetContainer(title = title, onDismiss = onDismiss) {
        CardCustomSectionLabel("Tên hiển thị")
        Spacer(Modifier.height(8.dp))
        M3ETextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Tên thẻ",
            placeholder = "Tên thẻ",
        )

        if (shownIconKeys.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            CardCustomSectionLabel("Icon")
            Spacer(Modifier.height(8.dp))
            shownIconKeys.chunked(6).forEach { rowKeys ->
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
                                    else cs.surfaceContainer
                                )
                                .clickable { iconKey = if (selected) null else key },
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
                Spacer(Modifier.height(10.dp))
            }
        }

        fields.forEach { field ->
            val value = bindings[field.key] ?: field.entityId
            Spacer(Modifier.height(20.dp))
            CardCustomSectionLabel(field.label)
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Giá trị hiện tại",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = M3ETokens.Text.BodySmall.fontSize,
                        lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                    ),
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    field.valueText.ifBlank { "Không rõ" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = M3ETokens.Text.BodySmall.fontSize,
                        lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                )
            }
            Spacer(Modifier.height(8.dp))
            M3ETextField(
                value = value,
                onValueChange = { bindings = bindings + (field.key to it) },
                modifier = Modifier.fillMaxWidth(),
                label = "Entity ID",
                placeholder = "vd sensor.phong_khach",
            )
            if (!isValidEntityId(value)) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Entity ID chưa đúng định dạng domain.tên",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = M3ETokens.Text.BodySmall.fontSize,
                        lineHeight = M3ETokens.Text.BodySmall.lineHeight,
                    ),
                    color = cs.error,
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        M3EButton(
            text = "Lưu",
            onClick = {
                onSave(
                    name.trim(),
                    iconKey,
                    fields.associate { it.key to (bindings[it.key] ?: it.entityId).trim() },
                )
                onDismiss()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = entitiesValid,
        )

        if (onRestore != null || onDelete != null) {
            Spacer(Modifier.height(10.dp))
            if (confirmingDelete && onDelete != null) {
                Text(
                    "Xóa thẻ này khỏi bề mặt?",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = M3ETokens.Text.Body.fontSize,
                        lineHeight = M3ETokens.Text.Body.lineHeight,
                    ),
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    M3EButton(
                        text = "Hủy",
                        onClick = { confirmingDelete = false },
                        modifier = Modifier.weight(1f),
                        variant = M3EButtonVariant.Secondary,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(M3ETokens.Height.ButtonLarge)
                            .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                            .background(cs.error)
                            .clickable {
                                onDelete()
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Xóa",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = M3ETokens.Text.ButtonText.fontSize,
                                lineHeight = M3ETokens.Text.ButtonText.lineHeight,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onError,
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (onRestore != null) {
                        M3EButton(
                            text = "Khôi phục mặc định",
                            onClick = {
                                onRestore()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f),
                            variant = M3EButtonVariant.Secondary,
                        )
                    }
                    if (onDelete != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(M3ETokens.Height.ButtonLarge)
                                .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                                .background(cs.errorContainer)
                                .clickable { confirmingDelete = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "Xóa thẻ",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = M3ETokens.Text.ButtonText.fontSize,
                                    lineHeight = M3ETokens.Text.ButtonText.lineHeight,
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onErrorContainer,
                            )
                        }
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
) {
    val cs = MaterialTheme.colorScheme
    val templates = CardTemplates.forKind(kind)

    CardCustomSheetContainer(title = "Thư viện mẫu thẻ", onDismiss = onDismiss) {
        Text(
            "Mẫu thẻ ${cardKindTitle(kind)} — chạm để áp, giữ nguyên tên, icon, entity và vị trí.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = M3ETokens.Text.BodySmall.fontSize,
                lineHeight = M3ETokens.Text.BodySmall.lineHeight,
            ),
            color = cs.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(M3ETokens.Corner.Card))
                    .background(cs.surfaceContainer)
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
                    Text(
                        template.id,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = M3ETokens.Text.Caption.fontSize,
                            lineHeight = M3ETokens.Text.Caption.lineHeight,
                        ),
                        color = cs.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
