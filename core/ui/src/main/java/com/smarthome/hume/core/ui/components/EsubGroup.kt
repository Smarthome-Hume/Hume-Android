package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Nhom subtab kieu demo v4 (.esub/.dvsegi):
 * nen surfaceContainer pill, padding 4dp, gap 2dp;
 * tab chon = primaryContainer + chu onPrimaryContainer (khong icon check
 * truoc title, 2026-10-01 user yeu cau), tab thuong = chu onSurfaceVariant.
 *
 * (A6, port iOS v93/v106/v108) Pill chon la MOT lop duy nhat truot bang
 * offset (snappy) toi o duoc chon — bam la pill chay ngay, khong doi
 * pane nang rebuild. Cao 48dp, chu segment Nang luong 15sp (truyen o
 * call site).
 */
@Composable
fun EsubGroup(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Cho phep spec khac nhau giua cac tab (Dien: 15sp/700/pad 10-10; An ninh: icon). */
    fontSize: TextUnit = M3ETokens.Text.BodySmall.fontSize,
    fontWeight: FontWeight = FontWeight.Bold,
    itemPadding: PaddingValues = PaddingValues(vertical = M3ETokens.Spacing.CardGap, horizontal = M3ETokens.Spacing.CardGap),
    /** Neu co: hien icon thay vi chu (vd camera picker khong du cho). */
    icons: List<String>? = null,
) {
    val pill = RoundedCornerShape(M3ETokens.Corner.Pill)
    val density = LocalDensity.current
    // Bounds tung o (px, toa do trong Box chua) de pill truot toi dung o.
    var itemBounds by remember(items.size) { mutableStateOf<List<Triple<Float, Float, Float>>>(emptyList()) }
    val pillX = remember { Animatable(0f) }
    val pillW = remember { Animatable(0f) }
    val pillH = remember { Animatable(0f) }
    var pillPlaced by remember { mutableStateOf(false) }
    LaunchedEffect(selectedIndex, itemBounds) {
        val b = itemBounds.getOrNull(selectedIndex) ?: return@LaunchedEffect
        if (!pillPlaced) {
            // Lan dau co bounds: dat thang, khong truot tu mep trai.
            pillX.snapTo(b.first)
            pillW.snapTo(b.second)
            pillH.snapTo(b.third)
            pillPlaced = true
        } else {
            // Truot bang snappy (A2); X va W chay song song cung spec.
            kotlinx.coroutines.coroutineScope {
                launch { pillX.animateTo(b.first, M3EMotion.snappy()) }
                launch { pillW.animateTo(b.second, M3EMotion.snappy()) }
                launch { pillH.animateTo(b.third, M3EMotion.snappy()) }
            }
        }
    }
    Box(
        modifier = modifier
            .clip(pill)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Tong chieu cao chuan 48dp (A6, iOS v106): min 48dp — padding/text
            // tieu chuan van du 48dp, noi dung lon hon thi tu gian (khong clip).
            .heightIn(min = M3ETokens.Height.EsubGroup)
            .padding(M3ETokens.Spacing.Xs),
    ) {
        // Lop pill truot (sau chu, truoc nen track).
        if (pillPlaced) {
            Box(
                Modifier
                    .offset { IntOffset(pillX.value.roundToInt(), 0) }
                    .width(with(density) { pillW.value.toDp() })
                    .height(with(density) { pillH.value.toDp() })
                    .clip(pill)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { i, label ->
                val isSel = i == selectedIndex
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(pill)
                        .onGloballyPositioned { coords ->
                            val x = coords.positionInParent().x
                            val w = coords.size.width.toFloat()
                            val h = coords.size.height.toFloat()
                            val cur = itemBounds
                            if (cur.size != items.size || cur.getOrNull(i) != Triple(x, w, h)) {
                                val next = MutableList(items.size) { cur.getOrNull(it) ?: Triple(0f, 0f, 0f) }
                                next[i] = Triple(x, w, h)
                                itemBounds = next
                            }
                        }
                        .pressMorph(0.94f) { onSelect(i) }
                        .padding(itemPadding),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        val iconKey = icons?.getOrNull(i)
                        if (iconKey != null) {
                            // Che do icon: hien icon thay chu.
                            MsIcon(
                                iconKey,
                                contentDescription = label,
                                modifier = Modifier.size(22.dp),
                                tint = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                label,
                                fontSize = fontSize,
                                // iOS native segment: chon SemiBold, thuong Medium.
                                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                // demo .esubi{white-space:nowrap}: nhan khong xuong dong
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
