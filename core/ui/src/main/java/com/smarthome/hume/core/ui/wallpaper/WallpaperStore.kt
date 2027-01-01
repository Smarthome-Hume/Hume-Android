package com.smarthome.hume.core.ui.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Che do hinh nen (user chot 01/01/2027): Chung = mot anh dung ca
 * sang va toi; Sang/Toi = anh rieng tung che do. Khong tung trang.
 */
enum class WallpaperMode { COMMON, LIGHT, DARK }

/**
 * Anh nen toan app: file trong filesDir/wallpaper (wp_common.jpg cho
 * che do Chung, wp_light.jpg / wp_dark.jpg cho Sang/Toi rieng), che
 * do chon luu SharedPreferences. Go = xoa het anh (giu che do).
 * Khong co anh -> nen trang trang/den thuan
 * (LocalHumeExtraColors.pageBackground, quy tac user 24/11).
 * Video nen dong cua iOS chua port (the Ho so chi chon anh tinh).
 *
 * State dung chung qua companion de the Ho so doi anh/che do thi root
 * (WallpaperBackground) cap nhat ngay, khong can khoi dong lai.
 * [WallpaperState.version] tang moi lan doi file: duong dan file
 * khong doi nen Coil can version de bo cache anh cu.
 */
data class WallpaperState(
    val mode: WallpaperMode = WallpaperMode.COMMON,
    val common: File? = null,
    val light: File? = null,
    val dark: File? = null,
    val version: Int = 0,
) {
    val hasAny: Boolean get() = common != null || light != null || dark != null

    /** Anh ap cho theme hien tai theo che do da chon. */
    fun fileForTheme(darkTheme: Boolean): File? = when (mode) {
        // Chung: mot anh ca sang/toi. Ban cu dat chung ghi ca
        // wp_light/wp_dark nen fallback sang 2 file do khi chua co
        // wp_common (nang cap tu ban truoc khong mat hinh nen).
        WallpaperMode.COMMON -> common ?: light ?: dark
        WallpaperMode.LIGHT -> if (darkTheme) null else light
        WallpaperMode.DARK -> if (darkTheme) dark else null
    }
}

object WallpaperStore {
    private val _state = MutableStateFlow(WallpaperState())
    val state: StateFlow<WallpaperState> = _state.asStateFlow()

    private fun dir(context: Context) =
        File(context.filesDir, "wallpaper").also { it.mkdirs() }

    private fun fileFor(context: Context, mode: WallpaperMode) = File(
        dir(context),
        when (mode) {
            WallpaperMode.COMMON -> "wp_common.jpg"
            WallpaperMode.LIGHT -> "wp_light.jpg"
            WallpaperMode.DARK -> "wp_dark.jpg"
        },
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences("hume_wallpaper", Context.MODE_PRIVATE)

    private fun savedMode(context: Context): WallpaperMode =
        runCatching {
            WallpaperMode.valueOf(
                prefs(context).getString("mode", null) ?: WallpaperMode.COMMON.name,
            )
        }.getOrDefault(WallpaperMode.COMMON)

    /** Nap trang thai tu dia (goi khi root / the Ho so mo). */
    fun reload(context: Context) {
        val mode = savedMode(context)
        val common = fileFor(context, WallpaperMode.COMMON).takeIf { it.exists() }
        val light = fileFor(context, WallpaperMode.LIGHT).takeIf { it.exists() }
        val dark = fileFor(context, WallpaperMode.DARK).takeIf { it.exists() }
        val cur = _state.value
        if (cur.mode != mode || cur.common != common ||
            cur.light != light || cur.dark != dark
        ) {
            _state.value = WallpaperState(mode, common, light, dark, cur.version + 1)
        }
    }

    /** Doi che do Chung/Sang/Toi, persist ngay, root ap lai tuc thi. */
    fun setMode(context: Context, mode: WallpaperMode) {
        prefs(context).edit().putString("mode", mode.name).apply()
        reload(context)
        if (_state.value.mode != mode) {
            _state.value = _state.value.copy(
                mode = mode,
                version = _state.value.version + 1,
            )
        }
    }

    /**
     * Dat anh tinh theo che do: Chung ghi wp_common (ap ca sang/toi),
     * Sang/Toi ghi file rieng che do do. Anh che do khac giu nguyen
     * de doi che do khong mat anh da dat. Downsample canh dai toi da
     * 1920px + JPEG 0.85 nhu iOS de khong giu bitmap 12MP lam nen
     * fullscreen (ton RAM/GPU, gay lag).
     */
    suspend fun setImage(
        context: Context,
        source: Uri,
        mode: WallpaperMode,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val bitmap = decodeDownsampled(context, source, maxDimension = 1920)
                ?: return@withContext Result.failure(
                    IllegalStateException("Không đọc được ảnh đã chọn"),
                )
            FileOutputStream(fileFor(context, mode)).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            bitmap.recycle()
            prefs(context).edit().putString("mode", mode.name).apply()
            val cur = _state.value
            _state.value = WallpaperState(
                mode = mode,
                common = fileFor(context, WallpaperMode.COMMON)
                    .takeIf { it.exists() },
                light = fileFor(context, WallpaperMode.LIGHT)
                    .takeIf { it.exists() },
                dark = fileFor(context, WallpaperMode.DARK)
                    .takeIf { it.exists() },
                version = cur.version + 1,
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w("WallpaperStore", "setImage failed", e)
            Result.failure(e)
        }
    }

    /** Tuong thich call site cu: dat anh Chung ca sang/toi. */
    suspend fun setImageBoth(context: Context, source: Uri): Result<Unit> =
        setImage(context, source, WallpaperMode.COMMON)

    /** Go hinh nen: xoa moi anh, giu che do, ve nen trang/den thuan. */
    suspend fun reset(context: Context): Unit = withContext(Dispatchers.IO) {
        WallpaperMode.entries.forEach { fileFor(context, it).delete() }
        _state.value = WallpaperState(
            mode = savedMode(context),
            version = _state.value.version + 1,
        )
    }

    /** Decode co sample + xoay theo EXIF (anh chup doc tu thu vien). */
    private fun decodeDownsampled(context: Context, source: Uri, maxDimension: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxDimension) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = context.contentResolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return null
        val rotation = runCatching {
            context.contentResolver.openInputStream(source)?.use { input ->
                when (
                    ExifInterface(input).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL,
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)
        if (rotation == 0f) return decoded
        val matrix = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (rotated !== decoded) decoded.recycle()
        return rotated
    }
}

/**
 * Nen trang o root: anh theo che do Chung/Sang/Toi da chon (Chung =
 * mot anh ca hai theme), khong co anh thi nen trang/den thuan.
 * Phu den 0.08 tren anh (iOS overlay). Ve o lop day duoi noi dung
 * cac tab, chung moi trang.
 */
@Composable
fun WallpaperBackground(darkTheme: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { WallpaperStore.reload(context) }
    val state by WallpaperStore.state.collectAsState()
    val file = state.fileForTheme(darkTheme)
    Box(
        modifier
            .fillMaxSize()
            .background(LocalHumeExtraColors.current.pageBackground),
    ) {
        if (file != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(file)
                    // Duong dan khong doi khi doi anh: version lam khoa
                    // cache de Coil khong tra anh cu.
                    .memoryCacheKey("wallpaper_${file.name}_${state.version}")
                    .diskCacheKey("wallpaper_${file.name}_${state.version}")
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.08f)),
            )
        }
    }
}
