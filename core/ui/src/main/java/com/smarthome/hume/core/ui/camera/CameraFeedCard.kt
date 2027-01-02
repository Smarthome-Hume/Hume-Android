package com.smarthome.hume.core.ui.camera

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.smarthome.hume.core.ui.components.LocalTabActive
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.blink
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlinx.coroutines.delay

/**
 * The camera Frigate dung chung: tab An ninh + popup tren trang Nha.
 * Dual-path (2026-10-05, port iOS MjpegLiveView): stream MJPEG lien tuc
 * (multipart/x-mixed-replace) qua [MjpegView]; MJPEG loi hoac mjpegUrl null
 * thi fallback ve snapshot refresh moi 3s. Khoa thi blur + overlay
 * "Cham de mo khoa" (khong stream khi khoa).
 */
@Composable
fun CameraFeedCard(
    camKey: String,
    camName: String,
    snapshotUrl: String,
    unlocked: Boolean,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier,
    mjpegUrl: String? = null,
    /** HLS URL cho fullscreen native player (port iOS LiveNativePlayer, #13); null = an nut. */
    hlsUrl: String? = null,
    onFullscreen: (() -> Unit)? = null,
    /**
     * false = chi ve vo the (nen gradient, khong feed/blur/badge).
     * Popup camera truyen !closing: luc thu gon, feed (AsyncImage blur
     * 16dp / MjpegView live) phai ve lai + do lai moi frame theo kich
     * thuoc the dang thu nho — vuot ngan sach 8.3ms/frame o 120Hz nen
     * animation rot frame, nhin nhu khung. Chi ve vo thi moi frame chi
     * la 1 rounded rect, chay du 120Hz. (2026-11-19, user bao van khung
     * sau fix delay 300ms — delay chi doi luc an, khong giam chi phi
     * moi frame.)
     */
    showFeed: Boolean = true,
) {
    val haptic = rememberHaptic()
    // MJPEG that bai: fallback ve snapshot thay vi den man hinh.
    var mjpegFailed by remember(camKey) { mutableStateOf(false) }

    // Chi poll snapshot khi khong stream MJPEG. State frame/poll nam
    // trong SnapshotFeed: ban cu o day nen tick 3s recompose ca the
    // (badge, placeholder, nut fullscreen) du chi anh doi.
    val streaming = unlocked && mjpegUrl != null && !mjpegFailed

    // demo .scfeed.locked .scview: blur(16px) brightness(.8), transition .5s
    val blurDp = animateDpAsState(
        targetValue = if (unlocked) 0.dp else 16.dp,
        animationSpec = tween(500),
        label = "lockBlur",
    )
    val dimAlpha = animateFloatAsState(
        targetValue = if (unlocked) 0f else 0.2f, // brightness(.8) ~ lop den 20%
        animationSpec = tween(500),
        label = "lockDim",
    )
    // Lop dim chi ton tai khi alpha > 0: ban cu Box den alpha 0 + layer
    // phu kin the vinh vien ke ca luc mo khoa yen (compositing thua moi
    // frame, nhat la luc popup morph). derivedStateOf chi lat 1 lan o
    // hai dau animation, khong recompose theo tung frame fade.
    val dimVisible by remember {
        derivedStateOf { dimAlpha.value > 0.001f }
    }
    // Gradient nen co dinh: tao Brush mot lan thay vi moi recompose.
    val baseGradient = remember {
        Brush.linearGradient(M3ETokens.CameraColors.Gradient)
    }
    val radialCache = remember { RadialBrushCache() }

    M3ECard(
        shape = RoundedCornerShape(32.dp),
        contentPadding = M3ETokens.Spacing.Md,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest, // iOS M3ESecurityCamera.swift:75 (extra.surfaceHighest fallback Cam = nau khi seed Indigo/Lime)
        modifier = modifier,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(22.dp))
                // demo .scfeed: gradient + 2 radial highlight
                // B-12: gradient nen camera toi co dinh -> CameraColors.Gradient.
                // Cac alpha scrim (0.09/0.06/0.35/0.5) GIU NGUYEN literal — khong co token.
                .background(baseGradient)
                // (2026-11-19) showFeed=false (luc thu popup): bo 2 radial
                // gradient — chung ve lai moi frame theo kich thuoc the.
                // Brush radial cache theo kich thuoc: ban cu cap phat
                // 2 Brush + 2 list mau moi lan draw (moi frame luc popup
                // mo morph doi kich thuoc the).
                .then(
                    if (showFeed) {
                        Modifier.drawBehind {
                            radialCache.ensure(size.width, size.height, density)
                            drawCircle(
                                brush = radialCache.brush1,
                                radius = 120.dp.toPx(),
                                center = Offset(size.width * 0.2f, size.height * 0.3f),
                            )
                            drawCircle(
                                brush = radialCache.brush2,
                                radius = 200.dp.toPx(),
                                center = Offset(size.width * 0.75f, size.height * 0.7f),
                            )
                        }
                    } else {
                        Modifier
                    },
                )
                // demo scfeed keyboard: Enter/Space mo khoa
                .focusable()
                .onKeyEvent {
                    if ((it.key == Key.Enter || it.key == Key.Spacebar) && it.type == KeyEventType.KeyUp) {
                        onUnlock(); haptic(); true
                    } else false
                }
                .pressMorph(
                    onClick = { onUnlock(); haptic() }, // demo vibrate(8) mo khoa
                ),
        ) {
            // Placeholder videocam hero 64dp (empty-state, ngoai tier
            // chrome), tint trang dac dong nhat icon overlay, render
            // duoi anh. showFeed=false (vo the luc thu popup) thi bo:
            // icon ve lai moi frame morph du khong ai thay.
            if (showFeed) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    MsIcon(
                        M3EIcons.Videocam,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(64.dp),
                    )
                }
            }
            // (2026-11-19) showFeed=false (luc thu popup): khong ve feed —
            // MJPEG/anh blur phai ve lai + do lai moi frame theo the dang thu.
            if (showFeed && streaming) {
                // Live that: MJPEG multipart stream (port iOS MjpegLiveView).
                // Loi → mjpegFailed=true → tu roi ve snapshot 3s.
                AndroidView(
                    factory = { ctx ->
                        MjpegView(ctx).apply {
                            setOnErrorListener { mjpegFailed = true }
                            start(mjpegUrl!!)
                        }
                    },
                    update = { it.start(mjpegUrl!!) },
                    onRelease = { it.stop() },
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (showFeed) {
                SnapshotFeed(
                    camKey = camKey,
                    camName = camName,
                    snapshotUrl = snapshotUrl,
                    unlocked = unlocked,
                    blurDp = blurDp,
                )
            }
            if (showFeed && dimVisible) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = dimAlpha.value }
                        .background(Color.Black),
                )
            }

            // (2026-11-19) showFeed=false (luc thu popup): an badge + tat
            // blink (no recompose lien tuc trong luc animation thu).
            if (showFeed) {
            // LIVE badge (demo .scfeed .live: top/left 10px, padding 5px 10px, radius 8px,
            // 10px/800/ls 1px, dot 7px blink 1.4s)
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(M3ETokens.StatusColors.Recording)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .blink(1400),
                )
                Text(
                    "LIVE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Color.White,
                )
            }
            // name badge (demo .scname: radius 999px, padding 6px 12px)
            // + nut fullscreen HLS ben duoi khi unlock va co HLS (port iOS, #13).
            Column(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    camName,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
                if (unlocked && hlsUrl != null && onFullscreen != null) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable(onClick = { haptic(); onFullscreen() }),
                        contentAlignment = Alignment.Center,
                    ) {
                        MsIcon(
                            M3EIcons.Fullscreen,
                            contentDescription = "Xem toàn màn hình",
                            tint = Color.White,
                            // glyph/disc = 18/36 = 0.5.
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            } // if (showFeed) — badge

            if (showFeed && !unlocked) {
                // unlock overlay (demo .scunlock: 13px/600, icon 34px, gap 8px)
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    MsIcon(
                        M3EIcons.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        // Hero trang thai khoa tren overlay, ngoai tier chrome.
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Chạm để mở khoá",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            // (da bo floating toolbar theo yeu cau user)
        }
    }
}

/**
 * Anh snapshot refresh 3s khi khong stream MJPEG. Tach rieng de tick
 * frame chi recompose anh, khong recompose badge/nut/placeholder cua
 * the. ImageRequest remember theo (url, frame, unlocked): ban cu
 * Builder.build() moi recompose — cap phat + Coil nhan model moi co
 * the khoi dong lai request/decode du anh chua doi.
 */
@Composable
private fun SnapshotFeed(
    camKey: String,
    camName: String,
    snapshotUrl: String,
    unlocked: Boolean,
    blurDp: State<Dp>,
) {
    val context = LocalContext.current
    var frame by remember(camKey) { mutableStateOf(System.currentTimeMillis()) }
    // Tab an: dung poll snapshot 3s (anh cu giu nguyen tren the);
    // hien lai lay frame moi ngay roi poll tiep. LIVE blink gate
    // trong Modifier.blink (M3EMotion). MJPEG stream khong gate o
    // day — tab An ninh dispose khi roi tab, popup camera o root
    // ngoai provider nen mac dinh active.
    val tabActive = LocalTabActive.current
    LaunchedEffect(camKey, unlocked, tabActive) {
        if (!tabActive || !unlocked) return@LaunchedEffect
        while (true) {
            frame = System.currentTimeMillis()
            delay(3000)
        }
    }
    val request = remember(context, snapshotUrl, frame, unlocked) {
        ImageRequest.Builder(context)
            .data(if (unlocked) "$snapshotUrl?t=$frame" else snapshotUrl)
            // Downsample ve kich thuoc hien thi (fix nong may 2026-09-30):
            // truoc day decode full-res + upload texture moi 3s.
            .size(960, 540)
            .memoryCachePolicy(
                if (unlocked) CachePolicy.DISABLED else CachePolicy.ENABLED,
            )
            .build()
    }
    // Layer blur chi gan khi dang khoa/fade: mo khoa yen thi khong co
    // layer thua tren anh. Lat 1 lan o hai dau animation 500ms.
    val blurVisible by remember {
        derivedStateOf { blurDp.value.value > 0.01f }
    }
    val blurCache = remember { BlurEffectCache() }
    AsyncImage(
        model = request,
        contentDescription = camName,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (blurVisible) {
                    Modifier.graphicsLayer {
                        // Blur doc trong graphicsLayer: Modifier.blur(blurDp)
                        // delegate recompose ca the moi frame 500ms khoa/mo.
                        // Ban kinh luong tu hoa 1px + cache RenderEffect:
                        // ban cu tao BlurEffect moi moi frame fade.
                        renderEffect = blurCache.effectFor(blurDp.value.toPx())
                    }
                } else {
                    Modifier
                },
            ),
    )
}

/** Cache BlurEffect theo ban kinh px da luong tu hoa. */
private class BlurEffectCache {
    private var radiusPx: Int = -1
    private var effect: BlurEffect? = null

    fun effectFor(radius: Float): BlurEffect? {
        val quantized = radius.toInt()
        if (quantized <= 0) return null
        if (quantized != radiusPx) {
            radiusPx = quantized
            val r = quantized.toFloat()
            effect = BlurEffect(r, r, TileMode.Clamp)
        }
        return effect
    }
}

/** Cache 2 brush radial highlight theo kich thuoc the + density. */
private class RadialBrushCache {
    private var width: Float = -1f
    private var height: Float = -1f
    private var density: Float = -1f
    lateinit var brush1: Brush
        private set
    lateinit var brush2: Brush
        private set

    fun ensure(width: Float, height: Float, density: Float) {
        if (width == this.width && height == this.height &&
            density == this.density
        ) {
            return
        }
        this.width = width
        this.height = height
        this.density = density
        brush1 = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent),
            center = Offset(width * 0.2f, height * 0.3f),
            radius = 120f * density,
        )
        brush2 = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.06f), Color.Transparent),
            center = Offset(width * 0.75f, height * 0.7f),
            radius = 200f * density,
        )
    }
}
