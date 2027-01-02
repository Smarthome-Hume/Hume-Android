package com.smarthome.hume.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Segment DUY NHAT cua app (dot 4 audit 2027-01-01): moi cho chon 1-trong-N
 * dang thanh pill deu dung component nay — subtab Nang luong, camera picker
 * An ninh, tab Brief, che do nhap token Dang nhap, Che do hien thi (Ho so),
 * Cong suat/Nang luong (the Thiet bi), che do dieu hoa (sheet phong).
 * Ban cu co 3 he tu dung (EsubGroup pill truot / M3EConnectedButtonGroup
 * vien+check / BriefTab + chip neighbor-press) — da hop nhat ve day, gan
 * native nhat Android lam duoc theo mau Picker segmented iOS v106/v117:
 * track surfaceContainer pill, padding 4dp, gap 2dp, cao chuan 48dp
 * (controlSize .large iOS), chi AN chon (khong keo), pill chon la MOT lop
 * duy nhat truot snappy toi o duoc chon, chon = primaryContainer +
 * onPrimaryContainer SemiBold, thuong = onSurfaceVariant Medium, rung tick
 * khi DOI lua chon (nhu sensoryFeedback .selection iOS), semantics
 * selectableGroup + RadioButton cho TalkBack.
 *
 * [hapticOnSelect] = false khi caller tu rung/staging (vd selectTab Nang
 * luong fade pane 180ms) — tranh rung kep, nhu onSelect cua EsubGroup iOS.
 * [enabled] = false: mo 0,38 + khong an duoc (vd che do dieu hoa khi tat).
 */
@Composable
fun EsubGroup(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Co chu theo be mat (Nang luong 14sp user cat tu 15; cum day 11-12sp). */
    fontSize: TextUnit = M3ETokens.Text.BodySmall.fontSize,
    /** Neu co: hien icon thay vi chu (vd camera picker khong du cho). */
    icons: List<String>? = null,
    enabled: Boolean = true,
    hapticOnSelect: Boolean = true,
) {
    val pill = RoundedCornerShape(M3ETokens.Corner.Pill)
    val haptic = rememberHaptic()
    // Bounds tung o (px, toa do trong Box chua) de pill truot toi dung o.
    // Ref thuong, KHONG state: ghi bounds trong onGloballyPositioned ma
    // la state thi moi lan layout doi (segment trong sheet dang mo rong,
    // xoay man, font scale) lai recompose ca segment + LaunchedEffect
    // retarget pill animateTo moi frame (huy/restart spring lien tuc ->
    // pill tre pha, khựng). Chi pillPlaced la state de kich hoat dat pill
    // lan dau; chon o thi effect doc ref moi nhat.
    val itemBounds = remember(items.size) {
        arrayOfNulls<ItemBounds>(items.size)
    }
    val pillX = remember { Animatable(0f) }
    val pillY = remember { Animatable(0f) }
    val pillW = remember { Animatable(0f) }
    val pillH = remember { Animatable(0f) }
    var pillPlaced by remember { mutableStateOf(false) }
    // Trigger rieng: bounds o chon vua co lan dau (pillPlaced do effect
    // tu set sau khi snap; dung chung mot state se lam effect chay vao
    // nhanh animate truot tu goc 0,0).
    var boundsReady by remember { mutableStateOf(false) }
    // Bounds o chon doi SAU khi pill da dat (segment doi be ngang: xoay
    // man, the cha mo rong, font scale, items doi so luong) thi pill
    // phai bam theo ngay — ban cu effect chi chay khi selectedIndex doi
    // nen pill nam sai o/cu kich thuoc toi lan chon ke tiep. Snap (khong
    // animateTo): bounds doi tung frame luc resize ma animateTo thi moi
    // frame huy/restart spring (retarget chain), pill tre pha sau o.
    // Chi o dang chon moi kich hoat, va chi khi bounds that su doi nen
    // luc pill truot (bounds tinh) khong co launch nao chen vao.
    val scope = rememberCoroutineScope()
    val latestSelected by rememberUpdatedState(selectedIndex)
    val pillPlacedRef = rememberUpdatedState(pillPlaced)
    var snapJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    LaunchedEffect(selectedIndex, boundsReady) {
        val b = itemBounds.getOrNull(selectedIndex) ?: return@LaunchedEffect
        if (!pillPlaced) {
            // Lan dau co bounds: dat thang, khong truot tu mep trai.
            pillX.snapTo(b.x)
            pillY.snapTo(b.y)
            pillW.snapTo(b.w)
            pillH.snapTo(b.h)
            pillPlaced = true
        } else {
            // Truot bang snappy (A2); X/Y/W/H chay song song cung spec.
            kotlinx.coroutines.coroutineScope {
                launch { pillX.animateTo(b.x, M3EMotion.snappy()) }
                launch { pillY.animateTo(b.y, M3EMotion.snappy()) }
                launch { pillW.animateTo(b.w, M3EMotion.snappy()) }
                launch { pillH.animateTo(b.h, M3EMotion.snappy()) }
            }
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f)
            .clip(pill)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Tong chieu cao chuan 48dp (iOS v106 controlSize .large):
            // min 48dp — noi dung lon hon (font scale) thi tu gian.
            .height(M3ETokens.Height.EsubGroup)
            .padding(M3ETokens.Spacing.Xs)
            .selectableGroup(),
    ) {
        // Lop pill truot (sau chu, truoc nen track).
        if (pillPlaced) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            pillX.value.roundToInt(),
                            pillY.value.roundToInt(),
                        )
                    }
                    // Doc pillW/H trong layout phase: doc trong composition
                    // (width/height dp) recompose + relayout ca segment moi
                    // frame pill truot.
                    .layout { measurable, _ ->
                        val w = pillW.value.roundToInt().coerceAtLeast(0)
                        val h = pillH.value.roundToInt().coerceAtLeast(0)
                        val placeable = measurable.measure(Constraints.fixed(w, h))
                        layout(w, h) { placeable.place(0, 0) }
                    }
                    .clip(pill)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )
        }
        // Hang cao it nhat 40dp (= 48 - padding track 4x2) va o keo day
        // chieu cao hang: bounds pill khop track, khong lech doc khi chu
        // thap hon 40dp.
        Row(
            modifier = Modifier.heightIn(min = M3ETokens.Height.EsubGroup - 8.dp),
            horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { i, label ->
                val isSel = i == selectedIndex
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale = animateFloatAsState(
                    targetValue = if (pressed) 0.94f else 1f,
                    animationSpec = M3EMotion.snappy(),
                    label = "esubPress$i",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                        .clip(pill)
                        .onGloballyPositioned { coords ->
                            val bounds = ItemBounds(
                                x = coords.positionInParent().x,
                                y = coords.positionInParent().y,
                                w = coords.size.width.toFloat(),
                                h = coords.size.height.toFloat(),
                            )
                            if (itemBounds.getOrNull(i) != bounds) {
                                itemBounds[i] = bounds
                                if (i == latestSelected) {
                                    if (!boundsReady) {
                                        // Lan dau o duoc chon co bounds: kich
                                        // hoat effect dat pill (snap).
                                        boundsReady = true
                                    } else if (pillPlacedRef.value) {
                                        // Resize sau khi da dat: snap theo
                                        // bounds moi, huy snap cu chua chay
                                        // de khong xep hang launch tung frame.
                                        snapJob?.cancel()
                                        snapJob = scope.launch {
                                            pillX.snapTo(bounds.x)
                                            pillY.snapTo(bounds.y)
                                            pillW.snapTo(bounds.w)
                                            pillH.snapTo(bounds.h)
                                        }
                                    }
                                }
                            }
                        }
                        .selectable(
                            selected = isSel,
                            enabled = enabled,
                            role = Role.RadioButton,
                            interactionSource = interaction,
                            indication = null,
                        ) {
                            if (i != selectedIndex && hapticOnSelect) haptic()
                            onSelect(i)
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                ) {
                    val iconKey = icons?.getOrNull(i)
                    if (iconKey != null) {
                        // Che do icon: hien icon thay chu.
                        MsIcon(
                            iconKey,
                            contentDescription = label,
                            modifier = Modifier.size(20.dp), // chuan chrome tran 20dp
                            tint = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            label,
                            fontSize = fontSize,
                            lineHeight = M3ETokens.naturalLineHeight(fontSize),
                            // iOS native segment: chon SemiBold, thuong Medium.
                            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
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

private data class ItemBounds(val x: Float, val y: Float, val w: Float, val h: Float)
