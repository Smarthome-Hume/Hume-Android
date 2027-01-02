package com.smarthome.hume.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.model.BatteryUi
import com.smarthome.hume.core.ui.components.HorizontalBatteryIcon
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.NumberFlowText
import com.smarthome.hume.core.ui.components.borderBeam
import com.smarthome.hume.core.ui.components.toSmartPower
import com.smarthome.hume.core.ui.components.WavyBatteryBar
import com.smarthome.hume.core.ui.theme.M3ETokens

/**
 * The pin — LAYOUT theo anh mau user gui, MAU SAC + CHU + WAVY giu theo M3E:
 * - Hang 1: "Hieu nang pin" + tron icon pin ben phai
 * - "DANG SAC/XA" (text, khong badge)
 * - Thoi gian lon "6h 50m" + "KET THUC LUC / hh:mm" ben phai
 * - Thanh wavy M3E (flat du tru + wavy su dung + track)
 * - Legend: "Du tru 20%" | "Su dung 2%"
 */
@Composable
fun BatteryCard(
    battery: BatteryUi,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    /** Mau muc section.*: vo SectionTemplateShell boc that (v121). */
    templateId: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    val soc = battery.soc.coerceIn(0, 100)
    val reserve = battery.reservePct
    val usage = battery.usagePct
    // timeText = "H:MM" tu BatteryTimeCalc v70 (null khi NGHỈ); bien "—" /
    // "Đã đầy" / "Đã cạn" hien thang nhu iOS HomeBatteryCard:88-101, khong an
    // nhu text rac cua sensor template cu (parseDurationBig tra null cho
    // text khong phai duration — chi 3 chuoi nay duoc hien thang).
    // v118 muc 6: sac nho hien SOC% (vd "72%") thay dau gach.
    val bigTime = parseDurationBig(battery.timeText)
        ?: battery.timeText?.takeIf {
            it == "Đã đầy" || it == "Đã cạn" || it.endsWith("%")
        }
    // Dot 2B: tong phut cho NumberFlow gio lon (iOS .numberFlow tren
    // bigTime, HomeBatteryCard.swift:203); null khi bigTime la
    // chuoi khong so ("—"/"Đã đầy"/"Đã cạn") -> giu Text thuong.
    val bigMinutes = parseDurationMinutes(battery.timeText)

    // lineHeight: iOS KHONG dat lineHeight o dau ca (M3EType chi co
    // Font.custom(size, weight) — M3ETheme.swift; grep 0 hit "lineHeight"
    // trong M3ETheme.swift / HomeBatteryCard.swift) nen SwiftUI dung line
    // height tu nhien cua Montserrat (hhea ascent 968 + descent 251 = 1.219em,
    // do tu Hume/Fonts/Montserrat-*.ttf). Typography M3 cua Android gan
    // lineHeight co dinh (16/20/28/52) nen lech iOS: pill + legend thua
    // 1.37dp moi cho, gio lon thieu 2.86dp. Moi Text trong the nay deu dung
    // .copy(lineHeight = TextUnit.Unspecified) de Compose dung line height
    // tu nhien cua cung font Montserrat -> khop iOS theo cau truc, khong
    // tu chon so. Tong chieu cao sau fix (tinh tu code): NGHI 173.3dp,
    // SAC/XA 230.1dp = iOS (20 pad + 48 + 10 + 26.6 pill + [2 + 54.9 gio
    // lon] + 10 + 14 bar + 10 + 14.6 legend + 20 pad).
    // A5 border beam (iOS HomeBatteryCard.swift:131-139,245-249): SOC
    // duoi limit hieu dung (backupSoc khi co dien, overdischarge khi
    // mat dien) ma khong sac -> tertiary 170 do/s + cham pulse; dang
    // sac primary 85 do/s; binh thuong tat. KHONG so voi reserve
    // (= min(soc, limit)) — dieu kien do khong bao gio dung.
    val lowSoc = battery.isLowSoc
    com.smarthome.hume.core.ui.components.SectionTemplateShell(
        templateId = templateId,
        modifier = modifier.fillMaxWidth(),
    ) {
    M3ECard(
        shape = RoundedCornerShape(M3ETokens.Corner.CardLarge),
        contentPadding = M3ETokens.Spacing.Xl,
        modifier = Modifier.fillMaxWidth().borderBeam(
            active = lowSoc || battery.isCharging,
            color = if (lowSoc) cs.tertiary else cs.primary,
            cornerRadius = M3ETokens.Corner.CardLarge,
            degreesPerSecond = if (lowSoc) 170f else 85f,
            showDot = lowSoc,
        ),
        onClick = onClick,
    ) {
        // Hang 1: title + tron icon pin (layout anh mau, mau M3E)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                "Hiệu năng pin",
                // iOS cardTitle 20 semibold.
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 20.sp,
                    lineHeight = 24.4.sp,
                ),
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(M3ETokens.Icon.IconBoxLarge)
                    .clip(CircleShape)
                    .background(cs.primaryContainer),
            ) {
                // Chuan icon 02/01: disc 48 -> glyph rong = disc/2 = 24,
                // cao 14 theo ti le than pin ngang (ngoai le glyph ngang).
                HorizontalBatteryIcon(
                    soc = soc,
                    color = cs.onPrimaryContainer,
                    modifier = Modifier.size(width = 24.dp, height = 14.dp),
                )
            }
        }
        // Token hoa 18/11: khe title->pill 10dp = Spacing.CardGap
        // (0,60 x title 17 = 10,2 -> 10dp, dung ti le Ratio.TitleToContent).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        // Trang thai 3 che do theo BatteryFlowState ESP (v122: duong
        // Sac / am Xa / dung 0 Nghi, nhan giu 3s trong
        // BatteryStateStore; BatteryUi.flowState): DANG SAC / DANG
        // XA / NGHI. Pill dung mau theme (khong hardcode xanh/cam)
        // de dong bo voi seed dang chon.
        // Nghi khong to mau (iOS v120 muc 2): pill trong suot, chu
        // trung tinh nhu the thuong; chi sac/xa giu mau phan biet.
        val (pillBg, pillFg) = when {
            battery.isCharging -> cs.primaryContainer to cs.onPrimaryContainer
            battery.isDischarging -> cs.secondaryContainer to cs.onSecondaryContainer
            else -> androidx.compose.ui.graphics.Color.Transparent to cs.onSurfaceVariant
        }
        // Pill trang thai + cong suat sac/xa W/kW (iOS
        // HomeBatteryCard.swift:160-182): dang sac/xa luon co chi so
        // that |powerW| ESP (ap x dong BMS, v122) NumberFlow
        // smartPower canh pill (spacing 10), ke ca khi gio lon
        // khong uoc luong duoc; nghi thi an.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(pillBg)
                    .padding(
                        horizontal = M3ETokens.Spacing.Md,
                        vertical = 6.dp,
                    ),
            ) {
                Text(
                    battery.statusText,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = TextUnit.Unspecified),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = pillFg,
                )
            }
            if (!battery.isResting) {
                NumberFlowText(
                    value = kotlin.math.abs(battery.powerW),
                    format = { it.toSmartPower() },
                    // iOS M3EType.titleMedium = 16 semibold.
                    style = MaterialTheme.typography.titleMedium.copy(
                        lineHeight = TextUnit.Unspecified,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    // Dot 1 da co NumberFlow; dot 2B kiem lai +
                    // throttle 0 nhu iOS HomeBatteryCard.swift:185-188.
                    throttleMs = 0,
                )
            }
        }
        // Hume goc: chi hien thoi gian lon + ket thuc luc khi KHONG nghi
        // VA chi khi parse duoc duration that (null = template tra text trang thai).
        if (!battery.isResting && bigTime != null) {
        Spacer(Modifier.height(2.dp))
        // Thoi gian lon + ket thuc luc (layout anh mau)
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (bigMinutes != null) {
                // Dot 2B: gio lon NumberFlow theo tong phut, format
                // lai dung "Hh Mm"/"Mm" nhu parseDurationBig; style
                // displayMedium Light + tracking -0.5 (nhung vao
                // style.copy vi NumberFlowText khong co param
                // letterSpacing rieng) giu nguyen Text cu.
                NumberFlowText(
                    value = bigMinutes.toDouble(),
                    format = { formatDurationBig(it.toInt()) },
                    style = MaterialTheme.typography.displayMedium.copy(
                        // iOS batteryBig 45 light co dinh, khong thu khi >=24h.
                        fontSize = MaterialTheme.typography.displayMedium.fontSize,
                        lineHeight = TextUnit.Unspecified,
                        letterSpacing = (-0.5).sp,
                    ),
                    fontWeight = FontWeight.Light,
                    color = cs.onSurface,
                    throttleMs = 0,
                )
            } else {
                Text(
                    bigTime,
                    style = MaterialTheme.typography.displayMedium.copy(lineHeight = TextUnit.Unspecified),
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp,
                    color = cs.onSurface,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.weight(1f))
            battery.endTime?.let { et ->
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "KẾT THÚC LÚC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp, // iOS labelSmall 12 semibold
                            lineHeight = TextUnit.Unspecified,
                        ),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                    )
                    // Dot 2B: gio ket thuc NumberFlow (iOS
                    // .numberFlow tren endTime, HomeBatteryCard
                    // .swift:217): encode "HH:mm" thanh phut
                    // trong ngay, format lai %02d:%02d dung chuoi cu.
                    // et luon HH:mm 24h (AppHomeRepository) nen parse
                    // chac; parse loi thi fallback Text nguyen van.
                    val endMinutes = parseClockMinutes(et)
                    if (endMinutes != null) {
                        NumberFlowText(
                            value = endMinutes.toDouble(),
                            format = { formatClockMinutes(it.toInt()) },
                            style = MaterialTheme.typography.headlineSmall.copy(lineHeight = TextUnit.Unspecified),
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                            modifier = Modifier.padding(top = 2.dp),
                            throttleMs = 0,
                        )
                    } else {
                        Text(
                            et,
                            style = MaterialTheme.typography.headlineSmall.copy(lineHeight = TextUnit.Unspecified),
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                            modifier = Modifier.padding(top = 2.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        }
        // Token hoa 18/11: khe gio lon->bar 10dp = Spacing.CardGap (khong doi so).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        // Thanh wavy M3E (giu nguyen kieu flat/wavy hien tai)
        // reserveLimit = limit hieu dung (backupSoc khi co dien, overdischarge_soc
        // khi mat dien) — port iOS d624be1: truyen limit, KHONG truyen min(soc,limit).
        // Thanh wavy M3E dung chung voi popup pin (core/ui WavyBatteryBar).
        WavyBatteryBar(soc = soc, reserveLimit = battery.effectiveLimit, modifier = Modifier.fillMaxWidth())
        // Token hoa 18/11: khe bar->legend 10dp = Spacing.CardGap (khong doi so).
        Spacer(Modifier.height(M3ETokens.Spacing.CardGap))
        // Legend (mau M3E, vi tri theo anh mau: trai/phai)
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(M3ETokens.Spacing.Sm)
                        .clip(CircleShape)
                        .background(cs.primary),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Dự trữ",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = TextUnit.Unspecified),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurfaceVariant,
                )
                // Dot 2B: legend NumberFlow thang (iOS
                // HomeBatteryCard.swift:236, throttle 0), bo
                // OvershootNumber trung gian.
                NumberFlowText(
                    value = reserve.toDouble(),
                    format = { "${it.toInt().coerceIn(0, 100)}%" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    modifier = Modifier.padding(start = M3ETokens.Spacing.Xs),
                    throttleMs = 0,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon song demo: viewBox 28x14
                Canvas(Modifier.size(24.dp, 12.dp)) {
                    val s = size.width / 28f
                    fun X(v: Float) = v * s
                    fun Y(v: Float) = v * s
                    val path = Path().apply {
                        moveTo(X(2f), Y(7f))
                        quadraticBezierTo(X(5f), Y(-1f), X(8f), Y(7f))
                        quadraticBezierTo(X(11f), Y(15f), X(14f), Y(7f))
                        quadraticBezierTo(X(17f), Y(-1f), X(20f), Y(7f))
                        quadraticBezierTo(X(23f), Y(15f), X(26f), Y(7f))
                    }
                    drawPath(
                        path, cs.primary,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    "Sử dụng",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = TextUnit.Unspecified),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurfaceVariant,
                )
                // Dot 2B: legend NumberFlow thang (iOS
                // HomeBatteryCard.swift:249, throttle 0).
                NumberFlowText(
                    value = usage.toDouble(),
                    format = { "${it.toInt().coerceIn(0, 100)}%" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    modifier = Modifier.padding(start = M3ETokens.Spacing.Xs),
                    throttleMs = 0,
                )
            }
        }
    }
    } // SectionTemplateShell
}

/**
 * friendly_time dang "6:50" -> "6h 50m"; neu da dang doc duoc thi giu nguyen.
 * Null (khi NGHI) -> "".
 */
/**
 * Parse duration kieu Solis/template: "6:50:00" | "6:50" | "410" (phut).
 * Tra ve tong so phut; null neu khong phai duration (template tra text
 * trang thai nhu "Dang sac/Cho") -> UI an dong gio lon, khong hien rac
 * nhu "\"Dang sac/C".
 * (2026-09-30) Truoc day chi hieu H:MM nen so phut thuan bi an oan.
 */
private fun parseDurationMinutes(timeText: String?): Int? {
    if (timeText.isNullOrBlank()) return null
    val m = Regex("""(\d+):(\d{1,2})(?::\d{1,2})?""").find(timeText)
    if (m != null) {
        val h = m.groupValues[1].toIntOrNull() ?: 0
        val min = m.groupValues[2].toIntOrNull() ?: 0
        return h * 60 + min
    }
    // Tieng Viet tu template sensor: "6 giờ 50 phút", "2 giờ", "45 phút",
    // "3 tiếng 15p". (2026-09-30) Truoc 0c61975 hien take(12) nen van thay
    // thong tin; sau 0c61975 bi an oan vi parser khong hieu.
    val lower = timeText.lowercase()
    val hM = Regex("""(\d+)\s*(giờ|gio|tiếng|tieng|h)\b""").find(lower)
    val pM = Regex("""(\d+)\s*(phút|phut|p)\b""").find(lower)
    if (hM != null || pM != null) {
        val h = hM?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val min = pM?.groupValues?.get(1)?.toIntOrNull() ?: 0
        return h * 60 + min
    }
    val mins = timeText.trim().toDoubleOrNull()?.toInt()
    if (mins != null && mins >= 0) return mins
    return null
}

private fun parseDurationBig(timeText: String?): String? {
    val mins = parseDurationMinutes(timeText) ?: return null
    return formatDurationBig(mins)
}

/** Tong phut -> "Hh Mm" / "Mm" (format gio lon, dung ca NumberFlow). */
private fun formatDurationBig(mins: Int): String {
    val safe = mins.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

/** "HH:mm" 24h -> phut trong ngay (0..1439); null neu khong dung dang. */
private fun parseClockMinutes(clock: String): Int? {
    val parts = clock.split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

/** Phut trong ngay -> "HH:mm" %02d:%02d (format gio ket thuc NumberFlow). */
private fun formatClockMinutes(mins: Int): String {
    val safe = mins.coerceIn(0, 1439)
    val h = (safe / 60).toString().padStart(2, '0')
    val m = (safe % 60).toString().padStart(2, '0')
    return "$h:$m"
}
