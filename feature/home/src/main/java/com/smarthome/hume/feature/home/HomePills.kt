package com.smarthome.hume.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.smarthome.hume.core.model.AlarmUi
import com.smarthome.hume.core.model.domain.SecurityMode
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MarqueeText
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Kich thuoc pill theo iOS HomePills.swift v117: pill 150x72, disc 44,
// glyph 24, padding 14, khe disc->chu 8; the che do 92x72. Ban Android cu
// 136x60 / disc 36 / the 88x60 la redesign demo, khong co lenh cat rieng
// cua user trong code (dot 4 audit: ra lai theo iOS).
private val PillWidth = 150.dp
private val PillHeight = 72.dp
private val PillInset = 14.dp
private val PillIconSlot = 44.dp
private val PillContentGap = 8.dp

/**
 * Be ngang animate doc trong layout lambda thay vi Modifier.width(dp)
 * voi delegate doc trong composition: moi frame chi relayout pill +
 * Row cha (vi tri SpaceBetween phai theo be ngang that), khong
 * recompose ca hang pill/mode/marquee. Semantics nhu Modifier.width:
 * co dinh min=max=width, kep trong constraints den.
 */
private fun Modifier.animatedWidth(width: State<Dp>): Modifier =
    this.layout { measurable, constraints ->
        val widthPx = width.value.roundToPx()
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val placeable = measurable.measure(
            constraints.copy(minWidth = widthPx, maxWidth = widthPx),
        )
        layout(widthPx, placeable.height) { placeable.place(0, 0) }
    }

/**
 * Hang pills trang Nha [secPill][secmodes][bulbPill] (iOS HomePills.swift):
 * - Compact: hai pill 150x72 neo hai mep (man hep hon thi chia doi be
 *   ngang con lai), trang thai dai marquee.
 * - Expanded: ca hang scroll-x, sec/bulb giu nguyen 150x72, cum the che
 *   do 92x72 gap 10 o giua; chon xong tu thu gon sau 30000ms.
 * - .smode: card 92x72dp, bo 26px, padding 10dp, gap 6dp;
 *   icon 24dp + nhan 12sp; chon = primaryContainer;
 *   vao smIn + stagger, :active scale(.92).
 */
@Composable
fun PillsRow(
    alarm: AlarmUi?,
    lightsOnCount: Int,
    securityExpanded: Boolean,
    onToggleSecurity: () -> Unit,
    onAutoCollapse: () -> Unit,
    onArm: (mode: String, label: String) -> Unit,
    onDisarm: () -> Unit,
    onLights: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var idleActivityRevision by remember { mutableIntStateOf(0) }
    var securityInteractionActive by remember { mutableStateOf(false) }
    val latestOnAutoCollapse by rememberUpdatedState(onAutoCollapse)
    // The effect is cancelled when collapsed or removed from composition.
    // Pointer activity pauses the timeout until release, then starts a fresh 30s
    // (port iOS HomePills: mo ra chua kip chon da thu ve o 2s cu).
    // MOT timer 30s duy nhat cho ca idle lan sau-chon-che-do: chon che
    // do tang idleActivityRevision -> effect restart dem lai 30s tu luc
    // chon. Ban cu co them timer rieng trong tung SecModeCard (launch
    // delay 30s moi lan bam, khong huy khi thu/mo lai) -> timer cu ban
    // thu gon cum vua mo lai, nhieu lan bam xep nhieu timer chong nhau.
    LaunchedEffect(
        securityExpanded,
        idleActivityRevision,
        securityInteractionActive,
    ) {
        if (!securityExpanded || securityInteractionActive) {
            return@LaunchedEffect
        }
        delay(30_000)
        latestOnAutoCollapse()
    }
    val haptic = rememberHaptic()
    val mode = when (alarm?.state) {
        "armed_home" -> SecurityMode.Home
        "armed_away" -> SecurityMode.Away
        "armed_night" -> SecurityMode.Night
        else -> SecurityMode.Off
    }
    // Chuoi va cham khi thu gon (port iOS HomePills.swift compactTask, 2026-10-04).
    // Phase 1 (0-300ms): cum secmodes exit (fadeOut 300 + shrink 350) -> bulb
    //   pill truot ve sat pill an ninh nho layout tu dich chuyen.
    // Tai diem sat nhat (t=300ms): NEN bulbSquash 1.0 -> 0.82 trong 120ms
    //   easeIn, nhu dap vao tuong (fire-and-forget de Phase 2 bat dau dung
    //   t=700ms nhu iOS).
    // Phase 2 (t=700ms): compact=true DONG THOI dan squash ve 1.0 bang
    //   spring 1.2s (tween 1200 + M3EMotion.spring, co overshoot = nay) ->
    //   pill bay ve phai vua dan vua nay, ve toi noi la vua het nay.
    // Mo rong: compact=false ngay + squash ve 1.0; doi lai giua chung thi
    //   LaunchedEffect restart se huy chuoi dang chay (nhu iOS cancel task).
    var compact by remember { mutableStateOf(!securityExpanded) }
    var wasExpanded by remember { mutableStateOf(securityExpanded) }
    val rootView = LocalView.current.rootView
    var expandedViewportWidthPx by remember { mutableIntStateOf(0) }
    val bulbSquashAnim = remember { Animatable(1f) }
    // Scroll ngang hang expanded hoist len day: khi thu gon phai cuon ve 0
    // TRUOC khi compact lat layout, khong thi offset cuon bi huy dot ngot
    // (compact bo horizontalScroll) -> ca hang nhay ngang 1 frame.
    val expandedScrollState = rememberScrollState()
    // Offset bay cua bulb pill khi compact lat SpaceBetween: layout x nhay
    // tu sat sec pill (160dp) ve mep phai ngay 1 frame; offset am bu dung
    // khoang nhay roi spring ve 0 -> pill truot lien mach thay vi dich
    // chuyen tuc thoi roi moi nay squash tai cho.
    val bulbFlyOffsetPx = remember { Animatable(0f) }
    val density = LocalDensity.current
    LaunchedEffect(securityExpanded) {
        val collapsing = wasExpanded && !securityExpanded
        wasExpanded = securityExpanded
        if (securityExpanded) {
            compact = false
            launch {
                // Spring vat ly: mo lai giua chuoi nen thi giu van toc
                // squash, tween restart lam pill dung hinh mot nhip.
                bulbSquashAnim.animateTo(1f, M3EMotion.snappy())
            }
        } else if (collapsing) {
            launch {
                expandedScrollState.animateScrollTo(
                    0, tween(350, easing = M3EMotion.emphasized),
                )
            }
            delay(300)
            launch {
                bulbSquashAnim.animateTo(
                    0.82f, tween(120, easing = FastOutLinearInEasing),
                )
            }
            delay(400)
            compact = true
            // Bouncy vat ly (nay ro, settle ~1s) thay tween 1200 spring
            // easing: dao chieu giua chung giu van toc, khong reset pha.
            bulbSquashAnim.animateTo(1f, M3EMotion.bouncy())
        } else {
            // Lan dau composition da o trang thai dong: khong chay chuoi
            compact = true
        }
    }
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().onGloballyPositioned { coordinates ->
            val leftPx = coordinates.positionInWindow().x.roundToInt()
            // Preserve this row's normal left edge; use only the remaining
            // window width to extend the expanded viewport to the right edge.
            val remainingWindowWidthPx = (rootView.width - leftPx).coerceAtLeast(0)
            if (expandedViewportWidthPx != remainingWindowWidthPx) {
                expandedViewportWidthPx = remainingWindowWidthPx
            }
        },
    ) {
        val halfPill = (maxWidth - 10.dp) / 2
        val compactPillWidth = minOf(halfPill, PillWidth)
        // State (khong delegate): animatedWidth doc trong layout lambda.
        val secW = animateDpAsState(
            targetValue = if (compact) compactPillWidth else PillWidth,
            // Spring vat ly thay tween: mo/thu dao chieu giua chung thi
            // giu van toc, tween restart du 300ms tu dau -> pill khựng.
            animationSpec = M3EMotion.smooth(),
            label = "secPillW",
        )
        // Expanded pill giu 150dp nhu compact (iOS); compact man hep thi chia doi.
        val bulbW = animateDpAsState(
            targetValue = if (compact) compactPillWidth else PillWidth,
            animationSpec = M3EMotion.smooth(),
            label = "bulbPillW",
        )
        // Khoang bulb nhay khi compact lat: mep phai (maxWidth - pillW)
        // tru vi tri sat sec pill (PillWidth + khe 10). Chi bay khi vua
        // thu gon tu expanded; lan dau composition compact san thi khong.
        val bulbJumpPx = with(density) {
            (maxWidth - compactPillWidth - PillWidth - 10.dp).toPx()
        }
        var prevCompact by remember { mutableStateOf(compact) }
        LaunchedEffect(compact) {
            val justCollapsed = compact && !prevCompact
            prevCompact = compact
            if (justCollapsed && bulbJumpPx > 0f) {
                bulbFlyOffsetPx.snapTo(-bulbJumpPx)
                bulbFlyOffsetPx.animateTo(
                    0f, tween(700, easing = M3EMotion.emphasized),
                )
            } else if (!compact) {
                bulbFlyOffsetPx.snapTo(0f)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (compact) {
                Arrangement.SpaceBetween
            } else {
                Arrangement.spacedBy(10.dp)
            },
            modifier = Modifier
                .then(
                    // Preserve bdfd18c full-bleed Security row while keeping the
                    // redesigned compact/expanded pill grouping intact.
                    if (!compact) Modifier
                        // LazyColumn contentPadding (and any future parent inset)
                        // moves this item inward. Preserve its original start
                        // and extend the expanded scroll viewport only through
                        // the remaining window width to the right edge.
                        .layout { measurable, constraints ->
                            val viewportWidthPx = expandedViewportWidthPx
                            if (viewportWidthPx <= 0) {
                                val placeable = measurable.measure(constraints)
                                layout(placeable.width, placeable.height) {
                                    placeable.place(0, 0)
                                }
                            } else {
                                val viewportConstraints = constraints.copy(
                                    minWidth = viewportWidthPx,
                                    maxWidth = viewportWidthPx,
                                )
                                val placeable = measurable.measure(viewportConstraints)
                                layout(
                                    width = constraints.maxWidth,
                                    height = placeable.height,
                                ) {
                                    placeable.place(0, 0)
                                }
                            }
                        }
                        .horizontalScroll(expandedScrollState)
                    else Modifier.fillMaxWidth(),
                ),
        ) {
            // This wrapper deliberately excludes the adjacent Light pill.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (compact) Arrangement.Start
                else Arrangement.spacedBy(10.dp),
                modifier = Modifier.pointerInput(securityExpanded) {
                    if (securityExpanded) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            if (!securityInteractionActive) {
                                securityInteractionActive = true
                                idleActivityRevision++
                            }
                            try {
                                var pointerPressed: Boolean
                                do {
                                    val event = awaitPointerEvent()
                                    pointerPressed = event.changes.any { it.pressed }
                                } while (pointerPressed)
                            } finally {
                                securityInteractionActive = false
                                idleActivityRevision++
                            }
                        }
                    }
                },
            ) {
                SecPill(
                    mode = mode,
                    onClick = onToggleSecurity,
                    modifier = Modifier.animatedWidth(secW).height(PillHeight),
                )
                // .secmodes: chi hien khi expanded. Exit shrink layout width
                // (fadeOut + shrinkHorizontally) de cum mode thu dan 400->0dp;
                // nho two-phase o tren, Row van giu layout expanded trong luc exit
                // nen 2 pill khong bi don width.
                AnimatedVisibility(
                    visible = securityExpanded,
                    // expandHorizontally: cum mode mo dan be ngang day bulb
                    // truot sang phai; chi fade thi be ngang full ngay frame
                    // dau -> bulb dich chuyen tuc thoi (khung mo).
                    enter = fadeIn(tween(450, easing = M3EMotion.emphasized)) +
                        expandHorizontally(
                            animationSpec = tween(350, easing = M3EMotion.emphasized),
                            expandFrom = Alignment.Start,
                        ),
                    exit = fadeOut(tween(300)) + shrinkHorizontally(
                        animationSpec = tween(350, easing = M3EMotion.emphasizedAcc),
                        shrinkTowards = Alignment.Start,
                    ),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SecurityMode.entries.forEachIndexed { i, m ->
                            SecModeCard(
                                mode = m,
                                selected = m == mode,
                                entranceDelay = i * 60,
                                onClick = {
                                    // Post-select collapse 30s (port iOS
                                    // HomePills): tang revision de timer
                                    // chung o tren dem lai tu luc chon.
                                    idleActivityRevision++
                                    haptic()
                                    if (m == SecurityMode.Off) onDisarm()
                                    else onArm(
                                        when (m) {
                                            SecurityMode.Home -> "home"
                                            SecurityMode.Away -> "away"
                                            else -> "night"
                                        },
                                        when (m) {
                                            SecurityMode.Home -> "Ở nhà"
                                            SecurityMode.Away -> "Vắng nhà"
                                            else -> "Ban đêm"
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
        }
            BulbPill(
                count = lightsOnCount,
                onClick = onLights,
                // He so squash tu chuoi va cham khi thu gon (port iOS
                // bulbSquash). Truyen State: doc .value o day se recompose
                // ca PillsRow moi frame suot chuoi squash 120+1200ms.
                squashState = bulbSquashAnim,
                modifier = Modifier
                    .offset { IntOffset(bulbFlyOffsetPx.value.roundToInt(), 0) }
                    .animatedWidth(bulbW).height(PillHeight),
            )
        }
    }
}

/** .pill.secpill: nen surfaceContainerHighest co dinh; chi .pic/icon/ps doi theo mode.
 * :active = scale(.93) + bo 28->18 + nen primaryContainer (nhu demo).
 * (2026-09-30) revert animateContentSize: no canh tranh voi exit animation
 * cua secmodes + horizontalScroll, gay remeasure moi frame khi scroll. */
@Composable
private fun SecPill(
    mode: SecurityMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val extra = LocalHumeExtraColors.current
    val haptic = rememberHaptic()
    val (icon, picBg, picFg, ps) = when (mode) {
        SecurityMode.Home -> Quad(
            M3EIcons.Shield, extra.successContainer,
            extra.onSuccessContainer, "Đang bật")
        SecurityMode.Away -> Quad(
            M3EIcons.FlightTakeoff, cs.tertiaryContainer,
            cs.onTertiaryContainer, "Vắng nhà · đã khóa")
        SecurityMode.Night -> Quad(
            M3EIcons.Bedtime, cs.secondaryContainer,
            cs.onSecondaryContainer, "Ban đêm · giám sát")
        SecurityMode.Off -> Quad(
            // Disc tat secondaryContainer lech ro khoi pill Highest (chuan 02/01).
            M3EIcons.Shield, cs.secondaryContainer,
            cs.onSecondaryContainer, "Đã tắt")
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // State (khong delegate): scale/radius doc trong graphicsLayer
    // lambda, bg trong drawBehind -> nhan pill chi invalidate
    // layer/draw, khong recompose pill+marquee moi frame.
    val scale = animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        // Snappy vat ly nhu pressMorph: nhan/tha nhanh lien tuc khong
        // restart tween 300ms moi lan (van toc reset -> scale tre tay).
        animationSpec = M3EMotion.snappy(),
        label = "pillScale",
    )
    val radius = animateDpAsState(
        targetValue = if (pressed) 18.dp else 28.dp,
        animationSpec = M3EMotion.snappy(),
        label = "pillRadius",
    )
    val bg = animateColorAsState(
        // iOS HomePills.swift:186: idleBg = c.surfaceContainerHighest.
        // Truoc day extra.surfaceHighest — voi seed Indigo/Lime, extra
        // fallback ve Cam nen pill nau 35302A thay vi cham 1A203B.
        targetValue = if (pressed) cs.primaryContainer else cs.surfaceContainerHighest,
        animationSpec = M3EMotion.snappy(),
        label = "pillBg",
    )
    val pillModifier = modifier
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            shape = RoundedCornerShape(radius.value)
            clip = true
        }
        .drawBehind { drawRect(bg.value) }
        .clickable(
            interactionSource = interaction,
            indication = null,
        ) {
            haptic()
            onClick()
        }

    PillContent(
        title = "An ninh",
        status = ps,
        icon = icon,
        iconBackground = picBg,
        iconTint = picFg,
        modifier = pillModifier,
        // Trang thai dai marquee 1 dong (iOS HomePills.swift secPill);
        // fade theo nen pill bg de khong halo o 2 mep.
        statusFadeColor = bg,
    )
}

@Composable
private fun PillContent(
    title: String,
    status: String,
    icon: Any,
    iconBackground: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    // Dot 2B: non-null = status marquee + fade 2 mep theo mau nen
    // pill nay (chi SecPill truyen); null = Text ellipsis nhu cu
    // (BulbPill khong doi). State de bg animate khong recompose
    // ca PillContent: chi MarqueeStatus (la) doc .value.
    statusFadeColor: State<Color>? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(PillInset),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(PillIconSlot)
                .clip(CircleShape)
                .background(iconBackground),
        ) {
            // Disc 44 -> glyph 22 (chuan icon 02/01).
            MsIcon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = PillContentGap),
            )
            if (statusFadeColor != null) {
                MarqueeStatus(
                    text = status,
                    fadeColor = statusFadeColor,
                    modifier = Modifier.padding(top = 1.dp),
                )
            } else {
                Text(
                    status,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 1.dp, start = PillContentGap),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * La doc fadeColor: MarqueeText (core:ui, ngoai pham vi sua) nhan
 * Color gia tri, nen bg animate phai doc trong composition o dau do.
 * Co lap o composable la nay -> moi frame bg doi chi recompose la +
 * MarqueeText, khong keo theo SecPill/PillContent/icon/title.
 */
@Composable
private fun MarqueeStatus(
    text: String,
    fadeColor: State<Color>,
    modifier: Modifier = Modifier,
) {
    MarqueeText(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
        // Viewport sat mep disc, chu nghi cach disc PillContentGap.
        startPadding = PillContentGap,
        fadeColor = fadeColor.value,
    )
}

/** .pill#bulbPill: khong co chevron trong HTML; :active giong secpill.
 *
 * Port iOS PillPressStyle + bulbSquash (2026-10-04):
 * - Nhan: scaleX = scaleY = 0.93 (ghi de squash, nhu iOS p ? 0.93).
 * - Khong nhan: scaleX theo squash, scaleY bu Poisson
 *   1 + (1 - squash) * 0.5 (nen ngang -> phinh doc).
 * - Nen pill ve bang [SquashPillShape]: khi squash < 1.0, canh tren/duoi
 *   cong loi bang bezier (hieu ung cao su).
 * - Noi dung can giua pill (iOS: frame maxWidth .infinity, center).
 */
@Composable
private fun BulbPill(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    squashState: Animatable<Float, AnimationVector1D>,
) {
    val cs = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Scale nhan: Animatable rieng chi animate khi pressed doi (spring
    // snappy nhu pressMorph). Squash doc TRUC TIEP trong graphicsLayer:
    // ban cu cap squash qua snapshotFlow+collectLatest+animateTo(tween)
    // -> moi frame squash doi lai huy animation dang chay va restart
    // tween tu dau, van toc reset lien tuc -> scale tre pha, pill meo
    // oval keo dai (anh user 02/01). Doc thang gia tri squash (von da
    // duoc animate bang tween/spring o PillsRow) thi scaleX/Y luon dong
    // pha voi SquashPillShape, chi invalidate layer.
    val pressScaleAnim = remember { Animatable(1f) }
    LaunchedEffect(pressed) {
        pressScaleAnim.animateTo(
            if (pressed) 0.93f else 1f, M3EMotion.snappy(),
        )
    }
    // State (khong delegate): radius doc trong graphicsLayer lambda,
    // bg trong drawBehind.
    val radius = animateDpAsState(
        targetValue = if (pressed) 18.dp else 28.dp,
        animationSpec = M3EMotion.snappy(),
        label = "bulbRadius",
    )
    val bg = animateColorAsState(
        // iOS HomePills.swift:215: idleBg = c.surfaceContainerHighest.
        // Truoc day extra.surfaceHighest — kẹt Cam khi seed Indigo/Lime.
        targetValue = if (pressed) cs.primaryContainer else cs.surfaceContainerHighest,
        animationSpec = M3EMotion.snappy(),
        label = "bulbBg",
    )
    val cardModifier = modifier
        .graphicsLayer {
            val squash = if (pressed) 1f else squashState.value
            scaleX = pressScaleAnim.value * squash
            scaleY = pressScaleAnim.value * (1f + (1f - squash) * 0.5f)
            // Nen ngang neo mep trai (diem va cham voi sec pill): mep trai
            // dung yen, than pill nen ve phia phai; nhan thi scale tam.
            transformOrigin = if (pressed) {
                TransformOrigin.Center
            } else {
                TransformOrigin(0f, 0.5f)
            }
            // iOS: khi nhan thi shape squash reset ve 1.0 (p ? 1.0 : squash)
            shape = SquashPillShape(
                squash = if (pressed) 1f else squashState.value,
                cornerRadius = radius.value,
            )
            clip = true
        }
        .drawBehind { drawRect(bg.value) }
        .clickable(
            interactionSource = interaction,
            indication = null,
        ) {
            haptic()
            onClick()
        }

    PillContent(
        title = if (count > 0) "$count bóng" else "Không có",
        status = if (count > 0) "Đang sáng" else "Đèn tắt",
        icon = Ms.lightbulb,
        // Den tat: disc secondaryContainer/onSecondaryContainer tonal
        // nhat hon active, nhin thay tren pill Highest.
        iconBackground = if (count > 0) cs.tertiaryContainer
        else cs.secondaryContainer,
        iconTint = if (count > 0) cs.onTertiaryContainer
        else cs.onSecondaryContainer,
        modifier = cardModifier,
    )
}

/**
 * .smode: card 92x72dp (iOS SecModeCard); chon = primaryContainer; :active scale(.92);
 * vao smIn .45s spring + stagger; chon xong tu thu gon sau 30000ms (port iOS, truoc day 1000ms).
 */
@Composable
private fun SecModeCard(
    mode: SecurityMode,
    selected: Boolean,
    entranceDelay: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val density = LocalDensity.current
    var vis by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(entranceDelay.toLong())
        vis = true
    }
    AnimatedVisibility(
        visible = vis,
        // smIn: translateX(18px) + scale(.9) + fade, .45s spring
        enter = fadeIn(tween(450, easing = M3EMotion.emphasized)) +
            slideInHorizontally(
                animationSpec = tween(450, easing = M3EMotion.spring),
            ) { with(density) { 18.dp.roundToPx() } } +
            scaleIn(
                animationSpec = tween(450, easing = M3EMotion.spring),
                initialScale = 0.9f,
            ),
        exit = fadeOut(tween(200)),
    ) {
        val fg = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant
        val labelColor = if (selected) cs.onPrimaryContainer else cs.onSurface
        Column(
            horizontalAlignment = Alignment.Start,
            // Can giua doc de chu khong bi don xuong day
            verticalArrangement = Arrangement.Center,
            modifier = modifier
                .width(92.dp)
                .height(PillHeight)
                .clip(RoundedCornerShape(18.dp)) // iOS M3EShape.largeInner 18
                .background(if (selected) cs.primaryContainer else cs.surfaceContainerHighest)
                .pressMorph(
                    pressedScale = 0.92f,
                    onClick = onClick,
                )
                // iOS SecModeCard padding 10dp ca bon mep.
                .padding(10.dp),
        ) {
            MsIcon(
                when (mode) {
                    SecurityMode.Home -> Ms.home
                    SecurityMode.Away -> M3EIcons.FlightTakeoff
                    SecurityMode.Night -> M3EIcons.Bedtime
                    SecurityMode.Off -> Ms.power_settings_new // iOS glyph power_settings_new
                },
                null,
                tint = fg,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                when (mode) {
                    SecurityMode.Home -> "Ở nhà"
                    SecurityMode.Away -> "Vắng nhà"
                    SecurityMode.Night -> "Ban đêm"
                    SecurityMode.Off -> "Tắt"
                },
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = labelColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

/**
 * Shape pill bien dang theo he so squash (port iOS SquashPillShape,
 * 2026-10-04) — mo phong cao su:
 * - squash = 1.0: pill binh thuong, bo goc = [cornerRadius].
 * - squash < 1.0: nen ngang + phinh doc (Poisson): canh tren/duoi cong loi
 *   bang bezier, ban kinh goc giam nhe de khong bi tu.
 */
private class SquashPillShape(
    private val squash: Float,
    private val cornerRadius: Dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val w = size.width
        val h = size.height
        val k = squash.coerceIn(0f, 1f)
        // Do phinh doc (Poisson): cang nen cang phinh
        val bulge = (1f - k) * h * 0.25f
        // Ban kinh goc: giu nguyen khi binh thuong, giam nhe khi nen
        val cr = with(density) { cornerRadius.toPx() } * (0.7f + 0.3f * k)
        val midX = w / 2f
        // Ve pill: bat dau giua canh trai, di theo chieu kim dong ho
        val path = Path().apply {
            // Goc trai-tren
            moveTo(cr, 0f)
            // Canh tren: cong loi len khi bi nen
            quadraticBezierTo(midX, -bulge * 2f, w - cr, 0f)
            // Goc phai-tren
            quadraticBezierTo(w, 0f, w, cr)
            // Canh phai: thang dung
            lineTo(w, h - cr)
            // Goc phai-duoi
            quadraticBezierTo(w, h, w - cr, h)
            // Canh duoi: cong loi xuong khi bi nen
            quadraticBezierTo(midX, h + bulge * 2f, cr, h)
            // Goc trai-duoi
            quadraticBezierTo(0f, h, 0f, h - cr)
            // Canh trai: thang dung
            lineTo(0f, cr)
            // Goc trai-tren (dong)
            quadraticBezierTo(0f, 0f, cr, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}
