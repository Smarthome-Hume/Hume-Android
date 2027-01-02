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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
@Immutable
data class CardOverride(
    val name: String? = null,
    val iconKey: String? = null,
    val templateId: String? = null,
    val hidden: Boolean = false,
    val entityBindings: Map<String, String> = emptyMap(),
)

/** Thẻ người dùng tự thêm vào một bề mặt. */
@Immutable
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

    // Cache bo nho: override()/addedCards() duoc goi trong composition
    // (DragCardGrid loc the an, moi be mat doc override tung the) —
    // khong cache thi moi tick entity la doc SharedPreferences + parse
    // JSON lai cho tung the, ngay tren duong animation. Moi ghi qua
    // store nay deu cap nhat/xoa cache tuong ung; prefs chi ghi o day.
    private val overrideCache = HashMap<String, CardOverride?>()
    private val addedCache = HashMap<String, List<AddedCard>>()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun overridePrefix(surface: String): String =
        "override|${surface.length}|$surface|"

    private fun overrideKey(surface: String, key: String): String =
        overridePrefix(surface) + key

    private fun addedKey(surface: String): String =
        "added|${surface.length}|$surface"

    fun override(context: Context, surface: String, key: String): CardOverride? {
        val cacheKey = overrideKey(surface, key)
        synchronized(lock) {
            if (overrideCache.containsKey(cacheKey)) return overrideCache[cacheKey]
        }
        val raw = prefs(context).getString(cacheKey, null)
        val parsed = raw?.let {
            runCatching { overrideFromJson(JSONObject(it)) }.getOrNull()
        }
        synchronized(lock) { overrideCache[cacheKey] = parsed }
        return parsed
    }

    fun saveOverride(context: Context, surface: String, key: String, override: CardOverride) {
        synchronized(lock) {
            prefs(context).edit()
                .putString(overrideKey(surface, key), overrideToJson(override).toString())
                .apply()
            overrideCache[overrideKey(surface, key)] = override
        }
    }

    fun clearOverride(context: Context, surface: String, key: String) {
        synchronized(lock) {
            prefs(context).edit().remove(overrideKey(surface, key)).apply()
            overrideCache[overrideKey(surface, key)] = null
        }
    }

    fun addedCards(context: Context, surface: String): List<AddedCard> {
        synchronized(lock) { addedCache[surface]?.let { return it } }
        val raw = prefs(context).getString(addedKey(surface), null)
        val parsed = if (raw == null) {
            emptyList()
        } else {
            runCatching {
                val array = JSONArray(raw)
                List(array.length()) { i -> addedFromJson(array.getJSONObject(i)) }
            }.getOrDefault(emptyList())
        }
        synchronized(lock) { addedCache[surface] = parsed }
        return parsed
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
            overrideCache.keys.filter { it.startsWith(prefix) }
                .forEach { overrideCache[it] = null }
            addedCache[surface] = emptyList()
        }
    }

    private fun saveAdded(context: Context, surface: String, cards: List<AddedCard>) {
        val array = JSONArray()
        cards.forEach { array.put(addedToJson(it)) }
        prefs(context).edit().putString(addedKey(surface), array.toString()).apply()
        synchronized(lock) { addedCache[surface] = cards }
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

@Immutable
data class CardTemplate(
    val id: String,
    val kind: String,
    val label: String,
    /** Mo ta mau (registry iOS CardTemplate.desc). */
    val desc: String = "",
)

object CardTemplates {
    // v120/v121 iOS: 5 mau cau truc/chung, bieu do 9 mau, muc trang
    // 5 mau (vo section). Id/label/desc dung registry iOS
    // CardTemplateRegistry @3661f5d; dieu hoa kind Android "ac"
    // nhung id giu "climate.*".
    val all: List<CardTemplate> = listOf(
        CardTemplate("light.standard", "light", "Chuẩn", "Disc và toggle trên, tên và trạng thái dưới"),
        CardTemplate("light.row", "light", "Hàng ngang", "Một dòng icon, tên, trạng thái và toggle"),
        CardTemplate("light.ring", "light", "Vòng sáng", "Icon trong vòng trạng thái, tên ở đáy thẻ"),
        CardTemplate("light.column", "light", "Cột sáng", "Cột sáng dọc bên trái, tên và trạng thái bên phải"),
        CardTemplate("light.minimal", "light", "Tối giản", "Icon lớn căn giữa và tên, không dòng trạng thái"),
        CardTemplate("device.standard", "device", "Chuẩn", "Disc và toggle trên, tên và trạng thái dưới"),
        CardTemplate("device.row", "device", "Hàng ngang", "Một dòng icon, tên, trạng thái và toggle"),
        CardTemplate("device.meter", "device", "Số lớn", "Công suất hoặc trạng thái số lớn ở trung tâm"),
        CardTemplate("device.sentence", "device", "Câu trạng thái", "Một câu trạng thái lớn, icon nhỏ ở góc"),
        CardTemplate("device.minimal", "device", "Tối giản", "Icon lớn căn giữa và tên"),
        CardTemplate("climate.standard", "ac", "Chuẩn", "Icon, nhiệt độ và trạng thái xếp dọc"),
        CardTemplate("climate.dial", "ac", "Dial tròn", "Vòng nhiệt độ lớn ở trung tâm, tên ở đáy"),
        CardTemplate("climate.stepper", "ac", "Stepper ngang", "Nhiệt độ lớn một hàng, trạng thái dạng chip dưới"),
        CardTemplate("climate.compare", "ac", "Hai nhiệt", "Nhiệt hiện tại lớn, mục tiêu và chênh lệch bên dưới"),
        CardTemplate("climate.sentence", "ac", "Câu trạng thái", "Câu trạng thái lớn, icon nhỏ ở góc"),
        CardTemplate("camera.standard", "camera", "Chuẩn", "Icon camera và trạng thái xếp dọc"),
        CardTemplate("camera.viewfinder", "camera", "Khung ngắm", "Khung 16:9, badge trạng thái và tên dưới khung"),
        CardTemplate("camera.row", "camera", "Hàng ngang", "Ảnh tròn nhỏ, tên và trạng thái một hàng"),
        CardTemplate("camera.badge", "camera", "Badge sự kiện", "Icon lớn, badge trạng thái nổi góc phải"),
        CardTemplate("camera.minimal", "camera", "Tối giản", "Icon lớn căn giữa và tên"),
        CardTemplate("sensor.standard", "sensor", "Chuẩn", "Icon, tên, thời gian và pill trạng thái"),
        CardTemplate("sensor.hero", "sensor", "Trạng thái lớn", "Pill trạng thái lớn ở trung tâm, tên ở đáy"),
        CardTemplate("sensor.row", "sensor", "Hàng ngang", "Icon, tên và trạng thái trên một hàng"),
        CardTemplate("sensor.timeline", "sensor", "Dòng thời gian", "Đường dọc mốc sự kiện, thời gian gần nhất nổi bật"),
        CardTemplate("sensor.minimal", "sensor", "Tối giản", "Icon lớn, chấm trạng thái và tên"),
        CardTemplate("room.standard", "room", "Chuẩn", "Icon phòng, nhiệt độ, tên và số thiết bị bật"),
        CardTemplate("room.row", "room", "Một dòng tóm tắt", "Icon, tên, nhiệt độ và số bật trên một hàng"),
        CardTemplate("room.tempHero", "room", "Nhiệt lớn", "Nhiệt độ số lớn trung tâm, tên và số bật ở đáy"),
        CardTemplate("room.attention", "room", "Cần chú ý", "Số thiết bị bật dạng badge lớn, tên phòng nổi bật"),
        CardTemplate("room.minimal", "room", "Tối giản", "Icon lớn căn giữa, tên và chấm trạng thái"),
        CardTemplate("chart.bar", "chart", "Cột tuần", "Cột theo ngày, đường trung bình"),
        CardTemplate("chart.pill", "chart", "Cột pill", "Cột capsule, hôm nay nổi bật"),
        CardTemplate("chart.line", "chart", "Đường", "Đường xu hướng và điểm từng ngày"),
        CardTemplate("chart.area", "chart", "Vùng", "Vùng tô dưới đường xu hướng, đỉnh nổi bật"),
        CardTemplate("chart.ranking", "chart", "Xếp hạng ngang", "Cột ngang xếp ngày cao xuống thấp"),
        CardTemplate("chart.target", "chart", "Thanh mục tiêu", "Hôm nay so với ngày cao nhất trong tuần"),
        CardTemplate("chart.range", "chart", "Dải min–max", "Mỗi ngày một dải từ thấp tới cao, chấm giá trị"),
        CardTemplate("chart.donut", "chart", "Donut", "Vòng tỉ trọng hôm nay trong tuần"),
        CardTemplate("chart.gauge", "chart", "Đồng hồ", "Cung đo hôm nay so với ngày cao nhất"),
        CardTemplate("section.standard", "section", "Chuẩn", "Thẻ mục như hiện tại"),
        CardTemplate("section.rail", "section", "Thanh ray", "Ray màu dọc bên trái ôm toàn bộ mục"),
        CardTemplate("section.band", "section", "Dải tiêu đề", "Dải kính phía trên, nội dung lùi vào trong"),
        CardTemplate("section.list", "section", "Danh sách gọn", "Đệm chặt, viền mảnh, nhịp danh sách"),
        CardTemplate("section.minimal", "section", "Tối giản", "Không vỏ bao, nội dung đứng trực tiếp trên nền"),
    )

    fun forKind(kind: String): List<CardTemplate> {
        val normalized = when (kind.trim().lowercase()) {
            "climate" -> "ac"
            else -> kind.trim().lowercase()
        }
        return all.filter { it.kind == normalized }
    }

    /**
     * Chuan hoa id mau cu (truoc v120 ".compact" da bo): anh xa sang
     * hang ngang nhu iOS template(id:); rieng section.compact (dem
     * chat) -> section.list. Id la giu nguyen de render mac dinh.
     */
    fun normalizeId(id: String?): String? {
        if (id == null) return null
        if (id == "section.compact") return "section.list"
        if (id.endsWith(".compact")) {
            val mapped = id.removeSuffix(".compact") + ".row"
            if (all.any { it.id == mapped }) return mapped
        }
        return id
    }

    /** Hau to layout da chuan hoa ("row"/"ring"/...), null = chuan. */
    fun layoutOf(id: String?): String? =
        normalizeId(id)?.substringAfterLast('.', "")?.ifEmpty { null }

    fun byId(id: String?): CardTemplate? =
        normalizeId(id)?.let { n -> all.firstOrNull { it.id == n } }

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


/**
 * Nut Huy/Luu form sua boc nen kinh capsule (iOS v121 muc 3:
 * glass .regular cao 36, padding ngang 16, cung co/font voi nut
 * Xong). Android M3E: nen tonal surfaceContainerHigh + vien manh
 * outlineVariant trong capsule — khong Liquid Glass.
 */
@Composable
private fun GlassCapsuleButton(
    text: String,
    iconGlyph: String? = null,
    contentColor: androidx.compose.ui.graphics.Color? = null,
    enabled: Boolean = true,
    bold: Boolean = false,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val fg = when {
        !enabled -> cs.onSurfaceVariant
        contentColor != null -> contentColor
        else -> cs.primary
    }
    Box(
        modifier = Modifier
            .height(36.dp)
            .widthIn(min = 64.dp)
            .clip(CircleShape)
            .background(cs.surfaceContainerHigh)
            .border(1.dp, cs.outlineVariant.copy(alpha = 0.6f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (iconGlyph != null) {
                MsIcon(iconGlyph, null, tint = fg, modifier = Modifier.size(16.dp)) // chuan menu/form 16dp
            }
            Text(
                text,
                style = MaterialTheme.typography.labelLarge, // iOS labelLarge 14
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardCustomSheetContainer(
    title: String,
    onDismiss: () -> Unit,
    /** Nut hanh dong phai header (Luu cua form sua, iOS toolbar). */
    headerAction: (@Composable () -> Unit)? = null,
    /**
     * Che do danh sach luoi (thu vien mau): noi dung la LazyListScope
     * de chi compose preview dang nhin thay. Ban cu Column+verticalScroll
     * compose CA 5-9 preview (bieu do Canvas, the song) ngay frame dau
     * sheet truot len — spike compose trung luc animation mo sheet.
     * Form sua giu Column scroll (bringIntoView o nhap khi ban phim mo
     * can scroll trong mot khoi lien, LazyColumn mot item khong lam duoc).
     */
    lazyContent: (LazyListScope.() -> Unit)? = null,
    content: @Composable () -> Unit = {},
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
        val isForm = headerAction != null

        @Composable
        fun SheetHeader() {
            // Header kieu iOS toolbar: Huy | title | Luu (form sua)
            // hoac title | X (thu vien). Khong chu thua.
            Row(
                modifier = Modifier.fillMaxWidth().height(44.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (headerAction != null) {
                    GlassCapsuleButton(
                        "Hủy", iconGlyph = Ms.close,
                        contentColor = cs.onSurfaceVariant,
                        onClick = onDismiss,
                    )
                }
                Text(
                    title,
                    // iOS form title titleMedium 16; thu vien nav inline ~17.
                    style = if (isForm) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp, lineHeight = 20.7.sp,
                        )
                    },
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
        }

        if (lazyContent != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 760.dp),
                // Thu vien: pad ngang 20, day 20 (nhu Column cu).
                contentPadding = PaddingValues(
                    start = 20.dp, end = 20.dp, bottom = 20.dp,
                ),
            ) {
                item(key = "sheetHeader") {
                    Column {
                        SheetHeader()
                        Spacer(Modifier.height(16.dp))
                    }
                }
                lazyContent()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    // iOS form: content ngang 18, day 24; thu vien: pad 20.
                    .padding(horizontal = if (isForm) 18.dp else 20.dp)
                    .padding(bottom = if (isForm) 24.dp else 20.dp),
            ) {
                SheetHeader()
                Spacer(Modifier.height(if (isForm) 6.dp else 16.dp))
                content()
            }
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
    iconGlyph: String? = null,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // iOS editSection: bo popup 24, padding 14, spacing 10.
            .clip(RoundedCornerShape(24.dp))
            .background(cs.surfaceContainer)
            .padding(14.dp),
    ) {
        if (title != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (iconGlyph != null) {
                    MsIcon(
                        iconGlyph, null, tint = cs.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge, // iOS 14
                    color = cs.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
        }
        content()
    }
}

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
            GlassCapsuleButton(
                "Lưu",
                iconGlyph = Ms.check,
                enabled = entitiesValid,
                bold = true,
            ) {
                onSave(
                    name.trim(),
                    iconKey,
                    fields.associate {
                        it.key to (bindings[it.key] ?: it.entityId).trim()
                    },
                )
                onDismiss()
            }
        },
    ) {
        CardCustomSectionCard(title = "Tên hiển thị", iconGlyph = Ms.edit) {
            M3ETextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Tên thẻ",
                containerColor = cs.surfaceContainerHighest,
            )
        }

        if (shownIconKeys.isNotEmpty()) {
            Spacer(Modifier.height(12.dp)) // iOS VStack spacing 12
            CardCustomSectionCard(title = "Icon", iconGlyph = Ms.grid_view) {
                // chunked cap phat list con moi recompose (go phim ten
                // the recompose ca form) — remember theo danh sach icon.
                val iconRows = remember(shownIconKeys) { shownIconKeys.chunked(6) }
                iconRows.forEachIndexed { rowIndex, rowKeys ->
                    if (rowIndex > 0) Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowKeys.forEach { key ->
                            val selected = key == iconKey
                            Box(
                                modifier = Modifier
                                    .size(44.dp) // iOS o icon 44
                                    .clip(CircleShape)
                                    .background(
                                        // Disc tonal ca khi chua chon: highest
                                        // tren the muc surfaceContainer, tuong
                                        // phan ro sang/toi (truoc trong suot).
                                        if (selected) cs.primaryContainer
                                        else cs.surfaceContainerHighest
                                    )
                                    .then(
                                        if (selected) {
                                            Modifier.border(1.5.dp, cs.primary, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable {
                                        iconKey = if (selected) null else key
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                CardCustomIcon(
                                    iconKey = key,
                                    modifier = Modifier.size(22.dp), // glyph/disc = 22/44 = 0.5
                                    tint = if (selected) cs.primary
                                    else cs.onSurfaceVariant,
                                )
                            }
                        }
                        // Ô đệm giữ icon cùng khổ ở hàng cuối thiếu cột.
                        repeat(6 - rowKeys.size) { Spacer(Modifier.size(44.dp)) }
                    }
                }
            }
        }

        fields.forEach { field ->
            val value = bindings[field.key] ?: field.entityId
            Spacer(Modifier.height(12.dp))
            CardCustomSectionCard(
                title = field.label,
                iconGlyph = Ms.sensors,
            ) {
                M3ETextField(
                    value = value,
                    onValueChange = { bindings = bindings + (field.key to it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "vd light.phong_khach",
                    textStyle = MaterialTheme.typography.bodyMedium, // iOS 14
                    containerColor = cs.surfaceContainerHighest,
                )
                // iOS currentValueRow duoi o nhap.
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Giá trị hiện tại",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        field.valueText.ifBlank { "Không rõ" },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        maxLines = 1,
                    )
                }
                if (!isValidEntityId(value)) {
                    Spacer(Modifier.height(10.dp))
                    // Icon + chu nhu iOS Label exclamationmark.circle.fill.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MsIcon(
                            Ms.error, null,
                            modifier = Modifier.size(16.dp),
                            tint = cs.error,
                        )
                        Spacer(Modifier.width(6.dp))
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
                if (field.knownEntities.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    var menuOpen by remember(stateKey, field.key) {
                        mutableStateOf(false)
                    }
                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp) // iOS minHeight 44
                                .clickable { menuOpen = true },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MsIcon(
                                Ms.edit_note, null, tint = cs.primary,
                                modifier = Modifier.size(16.dp), // chuan menu/form 16dp
                            )
                            Text(
                                "Chọn entity đã biết",
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.primary,
                                modifier = Modifier.weight(1f),
                            )
                            MsIcon(
                                M3EIcons.ChevronDown, null,
                                modifier = Modifier.size(16.dp), // chuan menu/form 16dp
                                tint = cs.onSurfaceVariant,
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            modifier = Modifier.heightIn(max = 360.dp),
                        ) {
                            field.knownEntities.forEach { entity ->
                                DropdownMenuItem(
                                    // Icon sensor nhu iOS
                                    // Button(systemImage: "sensor.fill").
                                    leadingIcon = {
                                        MsIcon(
                                            Ms.sensors, null,
                                            modifier = Modifier.size(16.dp), // chuan menu/form 16dp
                                            tint = if (entity == value) {
                                                cs.primary
                                            } else {
                                                cs.onSurfaceVariant
                                            },
                                        )
                                    },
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
            Spacer(Modifier.height(12.dp))
            CardCustomSectionCard(
                title = if (onRestore != null) "Khôi phục" else null,
                iconGlyph = Ms.archive,
            ) {
                if (onChangeTemplate != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(onClick = onChangeTemplate),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            "Đổi mẫu thẻ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        MsIcon(
                            Ms.palette, null,
                            modifier = Modifier.size(16.dp),
                            tint = cs.primary,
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
                            .heightIn(min = 44.dp)
                            .clickable {
                                onRestore()
                                onDismiss()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            "Khôi phục mặc định",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        MsIcon(
                            Ms.archive, null,
                            modifier = Modifier.size(16.dp),
                            tint = cs.primary,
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
    // forKind filter + normalizeId: remember thay vi chay lai moi
    // recompose (normalizeId cu chay lai cho tung mau trong vong lap).
    val templates = remember(kind) { CardTemplates.forKind(kind) }
    val normalizedCurrent = remember(currentTemplateId) {
        CardTemplates.normalizeId(currentTemplateId)
    }

    // Lazy: chi compose preview dang nhin thay (~2-3) thay vi ca 5-9
    // mau ngay frame dau sheet truot len.
    CardCustomSheetContainer(
        title = "Thư viện mẫu thẻ",
        onDismiss = onDismiss,
        lazyContent = {
            if (templates.isEmpty()) {
                item(key = "emptyTemplates") {
                    Text(
                        "Chưa có mẫu cho chủng loại này.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = M3ETokens.Text.Body.fontSize,
                            lineHeight = M3ETokens.Text.Body.lineHeight,
                        ),
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            itemsIndexed(
                templates,
                key = { _, template -> template.id },
            ) { templateIndex, template ->
            val isCurrent = template.id == normalizedCurrent
            // Mot node goc duy nhat cho item (nhieu node goc trong lazy
            // item se xep chong len nhau, Spacer mat tac dung).
            Column {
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        template.label,
                        style = MaterialTheme.typography.labelLarge, // iOS 14
                        color = cs.onSurface,
                    )
                    if (isCurrent) {
                        MsIcon(
                            M3EIcons.Check, null,
                            modifier = Modifier.size(16.dp),
                            tint = cs.primary,
                        )
                        Text(
                            "Đang dùng",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.primary,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
                if (template.desc.isNotBlank()) {
                    Spacer(Modifier.height(12.dp)) // iOS VStack spacing 12
                    Text(
                        template.desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (templateIndex < templates.lastIndex) {
                Spacer(Modifier.height(16.dp))
            }
            }
            }
        },
    )
}

// =====================================================================
// Bieu do theo template (iOS TemplateChartView v120/v121): cung du
// lieu tuan, 9 mau chart.bar/pill/line/area/ranking/target/range/
// donut/gauge. Don vi chi hien o tooltip cot (bar) nhu WeekChartD;
// donut/gauge/target/range hien so hom nay + nhan don vi (iOS ghi
// cung kWh, Android truyen unit that — nuoc RO la L).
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
        "chart.area" -> AreaTemplateChart(values, labels, modifier)
        "chart.ranking" -> RankingTemplateChart(values, labels, unit, modifier)
        "chart.target" -> TargetTemplateChart(values, unit, modifier)
        "chart.range" -> RangeTemplateChart(values, labels, unit, modifier)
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
            // Khong cap phat list diem moi lan draw: tinh toa do truc
            // tiep tu values (draw chay lai moi lan cuon sheet/preview
            // vao khung, bieu do ap dung thi moi tick du lieu).
            val step = if (values.size > 1) {
                size.width / (values.size - 1)
            } else {
                size.width
            }
            fun pointY(v: Float): Float =
                size.height - size.height * (v / maxV)
            for (i in 0 until values.lastIndex) {
                drawLine(
                    color = cs.primary,
                    start = Offset(i * step, pointY(values[i])),
                    end = Offset((i + 1) * step, pointY(values[i + 1])),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            values.forEachIndexed { i, v ->
                drawCircle(
                    color = if (i == values.lastIndex) {
                        cs.primary
                    } else {
                        cs.primaryContainer
                    },
                    radius = 4.dp.toPx(),
                    center = Offset(i * step, pointY(v)),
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
            val density = LocalDensity.current
            val trackStroke = remember(density) {
                Stroke(width = with(density) { 16.dp.toPx() })
            }
            val valueStroke = remember(density) {
                Stroke(
                    width = with(density) { 16.dp.toPx() },
                    cap = StrokeCap.Round,
                )
            }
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
                    style = trackStroke,
                )
                drawArc(
                    color = cs.primary,
                    startAngle = -90f,
                    sweepAngle = 360f * frac,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = valueStroke,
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
        // iOS GaugeTemplateChart: khung 180x120, Circle noi tiep
        // duong kinh 120 o giua, net 16; ban cu cung duong kinh 180
        // cao 104 + cham dau cung (iOS khong co).
        Box(
            modifier = Modifier.size(width = 180.dp, height = 120.dp),
            contentAlignment = Alignment.Center,
        ) {
            val density = LocalDensity.current
            val gaugeStroke = remember(density) {
                Stroke(
                    width = with(density) { 16.dp.toPx() },
                    cap = StrokeCap.Round,
                )
            }
            Canvas(Modifier.size(width = 180.dp, height = 120.dp)) {
                val stroke = 16.dp.toPx()
                val dia = size.height - stroke
                val topLeft = Offset((size.width - dia) / 2, stroke / 2)
                val arcSize = Size(dia, dia)
                drawArc(
                    color = cs.primaryContainer,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = gaugeStroke,
                )
                drawArc(
                    color = cs.primary,
                    startAngle = 180f,
                    sweepAngle = 180f * frac,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = gaugeStroke,
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                // iOS cot so offset y 18 tu tam khung.
                modifier = Modifier.offset(y = 18.dp),
            ) {
                Text(
                    "%.1f".format(today),
                    // iOS headlineMedium 24 medium (ban cu 28 semibold).
                    style = MaterialTheme.typography.headlineMedium,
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


// =====================================================================
// Vo mau muc trang (iOS SectionTemplateShell v121): the khong phai
// bieu do tuan nhung khai kind section thi 5 mau phai boc THAT ca
// preview lan the da ap — truoc day chi doi dem (compact) nen preview
// giong het nhau. standard/minimal = noi dung tran nhu iOS.
// Noi dung PHAI xep doc (Column), khong Box: muc Ho so phat 2 node
// anh em (tieu de muc + the), Box xep chong lam the de mat tieu de,
// chi nho mau chu den o goc bo tren trai the (anh user 02/01).
// =====================================================================

@Composable
fun SectionTemplateShell(
    templateId: String?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    when (CardTemplates.layoutOf(templateId)) {
        "rail" -> Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 4.dp),
        ) {
            Box(
                Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(cs.primary),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { content() }
        }
        "band" -> Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(M3ETokens.Corner.Card))
                .background(cs.surfaceContainer)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.55f)),
            )
            Column(Modifier.padding(horizontal = 10.dp)) { content() }
        }
        "list" -> Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(M3ETokens.Corner.Card))
                .border(
                    1.dp, cs.onSurfaceVariant.copy(alpha = 0.25f),
                    RoundedCornerShape(M3ETokens.Corner.Card),
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            content()
            HorizontalDivider(
                color = cs.outlineVariant.copy(alpha = 0.35f),
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        else -> Column(modifier) { content() }
    }
}

@Composable
private fun ChartDayLabels(labels: List<String>) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth()) {
        labels.forEach { label ->
            Text(
                label,
                // iOS labelSmall 12pt (StatLabel 12/14,6).
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = M3ETokens.Text.StatLabel.fontSize,
                    lineHeight = M3ETokens.Text.StatLabel.lineHeight,
                ),
                color = cs.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AreaTemplateChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val maxV = (values.maxOrNull() ?: 1f).coerceAtLeast(0.001f)
    // Path dung lai (reset moi draw) thay vi cap phat Path + list diem
    // moi lan draw.
    val areaPath = remember { Path() }
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val step = if (values.size > 1) {
                size.width / (values.size - 1)
            } else {
                size.width
            }
            fun pointY(v: Float): Float =
                size.height - size.height * (v / maxV)
            areaPath.reset()
            areaPath.moveTo(0f, size.height)
            values.forEachIndexed { i, v ->
                areaPath.lineTo(i * step, pointY(v))
            }
            areaPath.lineTo(size.width, size.height)
            areaPath.close()
            drawPath(areaPath, cs.primary.copy(alpha = 0.24f))
            for (i in 0 until values.lastIndex) {
                drawLine(
                    color = cs.primary,
                    start = Offset(i * step, pointY(values[i])),
                    end = Offset((i + 1) * step, pointY(values[i + 1])),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            // iOS AreaTemplateChart khong co cham dinh — ban cu tu
            // them drawCircle radius 4, da bo.
        }
        Spacer(Modifier.height(8.dp))
        ChartDayLabels(labels)
    }
}

@Composable
private fun RankingTemplateChart(
    values: List<Float>,
    labels: List<String>,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val maxV = (values.maxOrNull() ?: 1f).coerceAtLeast(0.001f)
    val ranked = values.indices.sortedByDescending { values[it] }.take(5)
    Column(
        modifier = modifier.fillMaxWidth().height(140.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterVertically),
    ) {
        ranked.forEach { i ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    labels.getOrElse(i) { "" },
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                    maxLines = 1,
                )
                // Thanh ve bang drawBehind: ban cu Box long
                // fillMaxWidth(frac) relayout moi lan du lieu doi.
                val trackColor = cs.primaryContainer
                val fillColor = cs.primary
                val frac = (values[i] / maxV).coerceIn(0f, 1f)
                Box(
                    Modifier
                        .weight(1f)
                        .height(14.dp)
                        .drawBehind {
                            val radius = CornerRadius(size.height / 2f)
                            drawRoundRect(color = trackColor, cornerRadius = radius)
                            drawRoundRect(
                                color = fillColor,
                                size = Size(size.width * frac, size.height),
                                cornerRadius = radius,
                            )
                        },
                )
                Text(
                    "%.1f".format(values[i]),
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurface,
                    modifier = Modifier.width(42.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun TargetTemplateChart(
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
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "%.1f %s".format(today, unit),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                "%.0f%%".format(frac * 100),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.primary,
            )
        }
        val trackColor = cs.primaryContainer
        val fillColor = cs.primary
        Box(
            Modifier
                .fillMaxWidth()
                .height(22.dp)
                .drawBehind {
                    val radius = CornerRadius(size.height / 2f)
                    drawRoundRect(color = trackColor, cornerRadius = radius)
                    drawRoundRect(
                        color = fillColor,
                        size = Size(size.width * frac, size.height),
                        cornerRadius = radius,
                    )
                },
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(cs.onSurface),
            )
        }
        Row(Modifier.fillMaxWidth()) {
            Text(
                "Hôm nay",
                style = MaterialTheme.typography.labelMedium,
                color = cs.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                "Mốc cao nhất %.1f %s".format(maxV, unit),
                style = MaterialTheme.typography.labelMedium,
                color = cs.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RangeTemplateChart(
    values: List<Float>,
    labels: List<String>,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val maxV = (values.maxOrNull() ?: 1f).coerceAtLeast(0.001f)
    val minV = (values.minOrNull() ?: 0f).coerceAtMost(maxV)
    Column(modifier.fillMaxWidth().height(140.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            values.forEachIndexed { i, v ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        Modifier.height(104.dp).width(12.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .width(12.dp)
                                .clip(CircleShape)
                                .background(
                                    cs.primaryContainer.copy(alpha = 0.55f),
                                ),
                        )
                        val fracH = (v / maxV).coerceIn(0f, 1f)
                        Box(
                            Modifier
                                .fillMaxHeight(fracH)
                                .width(12.dp)
                                .clip(CircleShape)
                                .background(cs.primary.copy(alpha = 0.45f)),
                        )
                        Box(
                            Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = ((1f - fracH) * 94f).dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(cs.primary),
                        )
                    }
                    Text(
                        labels.getOrElse(i) { "" },
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Thấp %.1f · Cao %.1f %s".format(minV, maxV, unit),
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
        )
    }
}
