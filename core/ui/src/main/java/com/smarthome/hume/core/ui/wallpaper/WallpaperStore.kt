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
 * Anh nen toan app (port iOS WallpaperManager.swift): file rieng cho
 * sang/toi trong filesDir/wallpaper (wp_light.jpg / wp_dark.jpg),
 * the Hinh nen o Ho so dat chung ca 2 che do (setImage .both),
 * Go = xoa het (reset). Khong co anh -> nen trang trang/den thuan
 * (LocalHumeExtraColors.pageBackground, quy tac user 24/11).
 * Video nen dong cua iOS chua port (the Ho so chi chon anh tinh).
 *
 * State dung chung qua companion de the Ho so doi anh thi root
 * (WallpaperBackground) cap nhat ngay, khong can khoi dong lai.
 * [WallpaperState.version] tang moi lan doi file: duong dan file
 * khong doi nen Coil can version de bo cache anh cu.
 */
data class WallpaperState(
    val light: File? = null,
    val dark: File? = null,
    val version: Int = 0,
) {
    val hasAny: Boolean get() = light != null || dark != null
}

object WallpaperStore {
    private val _state = MutableStateFlow(WallpaperState())
    val state: StateFlow<WallpaperState> = _state.asStateFlow()

    private fun dir(context: Context) =
        File(context.filesDir, "wallpaper").also { it.mkdirs() }

    private fun fileFor(context: Context, dark: Boolean) =
        File(dir(context), if (dark) "wp_dark.jpg" else "wp_light.jpg")

    /** Nap trang thai tu dia (goi khi root / the Ho so mo). */
    fun reload(context: Context) {
        val light = fileFor(context, dark = false).takeIf { it.exists() }
        val dark = fileFor(context, dark = true).takeIf { it.exists() }
        val cur = _state.value
        if (cur.light != light || cur.dark != dark) {
            _state.value = WallpaperState(light, dark, cur.version + 1)
        }
    }

    /**
     * Dat anh tinh cho ca 2 che do sang/toi (iOS setImage for: .both).
     * Downsample canh dai toi da 1920px + JPEG 0.85 nhu iOS de khong
     * giu bitmap 12MP lam nen fullscreen (ton RAM/GPU, gay lag).
     */
    suspend fun setImageBoth(context: Context, source: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val bitmap = decodeDownsampled(context, source, maxDimension = 1920)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Không đọc được ảnh đã chọn"),
                    )
                for (dark in listOf(false, true)) {
                    FileOutputStream(fileFor(context, dark)).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    }
                }
                bitmap.recycle()
                _state.value = WallpaperState(
                    light = fileFor(context, dark = false),
                    dark = fileFor(context, dark = true),
                    version = _state.value.version + 1,
                )
                Result.success(Unit)
            } catch (e: Exception) {
                Log.w("WallpaperStore", "setImageBoth failed", e)
                Result.failure(e)
            }
        }

    /** Go hinh nen: xoa ca 2 file, ve nen trang/den thuan (iOS reset). */
    suspend fun reset(context: Context): Unit = withContext(Dispatchers.IO) {
        fileFor(context, dark = false).delete()
        fileFor(context, dark = true).delete()
        _state.value = WallpaperState(version = _state.value.version + 1)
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
 * Nen trang o root (port iOS WallpaperBackground): anh theo che do
 * sang/toi hien tai, thieu che do nay thi dung che do kia, khong co
 * anh thi nen trang/den thuan. Phu den 0.08 tren anh (iOS overlay).
 * Ve o lop day duoi noi dung cac tab.
 */
@Composable
fun WallpaperBackground(darkTheme: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { WallpaperStore.reload(context) }
    val state by WallpaperStore.state.collectAsState()
    val file = if (darkTheme) state.dark ?: state.light else state.light ?: state.dark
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
