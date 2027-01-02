package com.smarthome.hume.core.ui.avatar

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.theme.M3ETokens
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Goi mo viewer avatar o tang root (phu TOAN man hinh, ke ca navbar).
 * HomeScreen chi tao request nay roi callback ra ngoai, khong tu ve overlay.
 */
data class AvatarViewerRequest(
    val name: String,
    val avatar: UserAvatar?,
    val haAvatarUrl: String?,
    /** Vi tri avatar trong header, theo toa do window (de bay ve khi dong). */
    val targetRect: Rect?,
)

/**
 * Nhan vao avatar -> popup hinh TRON phong to giua man hinh, kieu kinh lup.
 * - Khong co icon but, khong co nut X, khong nut Doi/Go: chi de ngam avatar.
 * - Mo ra: hinh tron bay tu vi tri avatar trong header -> phong to giua man hinh.
 * - Nhan vao vung mo ngoai khung tron: hinh tron tu dong thu be bay ve dung
 *   vi tri avatar trong header roi moi dong popup.
 * - Nen xung quanh mo di (noi dung trang ben duoi duoc blur + phu lop mo).
 */
@Composable
fun AvatarViewerOverlay(
    name: String,
    avatar: UserAvatar?,
    haAvatarUrl: String?,
    /** Vi tri avatar trong header, theo toa do window (de bay ve khi dong). */
    targetRect: Rect?,
    onDismiss: () -> Unit,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var overlayRect by remember { mutableStateOf<Rect?>(null) }
    var closing by remember { mutableStateOf(false) }

    val circleDp = (LocalConfiguration.current.screenWidthDp * 0.78f).dp
    val circlePx = with(density) { circleDp.toPx() }

    // Hinh tron lon nam giua overlay, theo toa do window
    fun bigRect(): Rect? {
        val o = overlayRect ?: return null
        val c = o.center
        return Rect(c.x - circlePx / 2f, c.y - circlePx / 2f, c.x + circlePx / 2f, c.y + circlePx / 2f)
    }

    // Ve hinh tron NGAY tu frame dau tai dung vi tri avatar trong header
    // (targetRect): truoc day phai doi overlayRect do xong moi ve -> avatar
    // bien mat 1-2 frame (bong ma da bi xoa khoi anh nen) roi hinh tron moi
    // hien ra = nhin nhu "nhay" tai vi tri avatar (user 2026-10-01).
    val rectAnim = remember(targetRect) {
        Animatable(targetRect ?: Rect(0f, 0f, 1f, 1f), Rect.VectorConverter)
    }
    // Scrim fade-in mem thay vi pop 0.55 ngay frame dau.
    var scrimOn by remember { mutableStateOf(false) }
    val scrimAlpha = animateFloatAsState(
        targetValue = if (closing) 0f else if (scrimOn) 0.55f else 0f,
        animationSpec = tween(250, easing = M3EMotion.emphasized),
        label = "scrim",
    )

    // Mo ra: tu avatar -> phong to giua man hinh.
    // Chay dung 1 lan (khoa Unit): khong lay targetRect/overlayRect lam key vi khi
    // mo viewer, content bi blur -> header do lai vi tri -> onGloballyPositioned ban
    // lai -> key doi -> effect relaunch giua chung -> animateTo bi huy.
    // Chi doi overlayRect de tinh dich den (bigRect); vi tri bat dau da snap
    // san tu targetRect o tren nen khong con khoang trong nhay hinh.
    LaunchedEffect(Unit) {
        scrimOn = true
        snapshotFlow { overlayRect }.filterNotNull().first()
        val big = bigRect() ?: return@LaunchedEffect
        rectAnim.animateTo(
            big,
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    fun requestClose() {
        if (closing) return
        closing = true
        scope.launch {
            val big = bigRect()
            val small = targetRect
            if (big != null && small != null) {
                rectAnim.animateTo(
                    small,
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            onDismiss()
        }
    }

    // rectAnim doc trong offset/layer phase (ban cu doc composition ->
    // recompose viewer + AsyncImage moi frame spring phong to/thu nho).
    val origin = overlayRect?.topLeft ?: Offset.Zero
    val scrimColor = MaterialTheme.colorScheme.background

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                val rect = coords.boundsInWindow()
                if (overlayRect != rect) overlayRect = rect
            }
            .drawBehind { drawRect(scrimColor.copy(alpha = scrimAlpha.value)) }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = ::requestClose,
            ),
    ) {
        // Hinh tron ve ngay tu frame dau (rectAnim da khoi tao tu targetRect)
        // de khong nhay mat avatar khi mo viewer.
        //
        // Kho CO DINH = kho dich (circleDp), morph bang graphicsLayer
        // scale + offset theo tam rect dang animate. Ban cu ep layout
        // size theo rect moi frame: relayout + do lai AsyncImage/
        // AndroidView (surface video resize moi frame) + shadow 28dp
        // blur lai o kho moi moi frame spring — 3 chi phi nang nhat
        // chong len cung luc mo/dong. Layer scale: shadow/anh/video ve
        // mot lan o kho dich, GPU scale; o kho dich scale = 1 nen hinh
        // cuoi giong het ban cu (border/shadow chi nho theo ti le giua
        // chuyen dong, dung tinh than phong dai). Chu cai dau cung
        // scale theo thay vi bi cat o kho nho nhu ban cu.
        Box(
                Modifier
                    .offset {
                        val r = rectAnim.value
                        IntOffset(
                            (r.center.x - circlePx / 2f - origin.x).roundToInt(),
                            (r.center.y - circlePx / 2f - origin.y).roundToInt(),
                        )
                    }
                    .size(circleDp)
                    .graphicsLayer {
                        val scale = if (circlePx > 0f) {
                            rectAnim.value.width / circlePx
                        } else {
                            1f
                        }
                        scaleX = scale
                        scaleY = scale
                    }
                    // B-13: shadow 28dp -> Shadow.Avatar; border 1dp -> Border.Thin.
                    // fontSize ti le 0.4x rectSize TUYET DOI KHONG DUNG (dung thiet ke).
                    .shadow(M3ETokens.Shadow.Avatar, CircleShape)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(M3ETokens.Border.Thin, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), CircleShape)
                    // Chan tap tren hinh tron: nhan vao avatar khong dong popup
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    avatar?.isVideo == true -> MagnifiedVideoAvatar(file = avatar.file)
                    avatar != null || haAvatarUrl != null -> AsyncImage(
                        model = avatar?.file ?: haAvatarUrl,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> Text(
                        name.trim().firstOrNull()?.uppercase() ?: "?",
                        fontSize = with(density) { (circlePx * 0.4f).toSp() },
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
    }
}

/**
 * Video phong to trong khung tron: lap lai vo han, tat tieng.
 * Chi de ngam hieu ung phong dai - khong co tuong tac.
 */
@Composable
private fun MagnifiedVideoAvatar(file: File) {
    val context = LocalContext.current
    val player = remember(file) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(file)))
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
            playWhenReady = true
            prepare()
        }
    }
    DisposableEffect(file) { onDispose { player.release() } }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            }
        },
        update = { view -> if (view.player !== player) view.player = player },
        modifier = Modifier.fillMaxSize(),
    )
}
