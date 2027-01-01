package com.smarthome.hume.core.ui.wallpaper

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Hai hoa mau tu dong theo hinh nen — port iOS v120 muc 8
 * (Hume/M3E/Theme/WallpaperPalette.swift, user chot 01/01 22:47).
 *
 * Chuan bang mau/token (giong iOS, khong tu che so khac):
 * - Seed = mau bao hoa chu dao trich tu anh + do sang trung binh.
 * - Primary = hue seed; secondary = hue +32 do; tertiary = hue +64
 *   do (xoay hue co gioi han, khong nhay ho mau la).
 * - Neutral/surface = hue seed, bao hoa thap, thang do sang theo
 *   lop: nen < the thap < the < the cao < noi dung.
 * - Chu chinh/phu + mau nhan chinh do sang de tuong phan voi
 *   surface >= 4,5:1 (vong lap chinh lightness, do bang WCAG
 *   luminance).
 * - Scrim tu chinh theo do sang anh: dark dung den, light dung
 *   trang; anh cang nguoc cuc voi chu thi scrim cang dam.
 * - Glass tint: lop tint seed 7% phu tren anh duoi the kinh.
 * - Mau ngu nghia error/success/info/violet/pink giu nguyen tu bang
 *   hien tai (bao dong do, sac/xa pin khong doi theo anh) — phan
 *   extra nam o HumeM3ETheme, o day chi giu error cua [ColorScheme].
 * - Chua dat hinh nen: khong palette, giu den/trang tuyen + mau cu.
 */
data class WallpaperPalette(
    val seedRed: Double,
    val seedGreen: Double,
    val seedBlue: Double,
    /** Do sang tuong doi trung binh cua anh (WCAG luminance 0...1). */
    val luminance: Double,
) {
    val seedColor: Color
        get() = Color(
            red = seedRed.toFloat(),
            green = seedGreen.toFloat(),
            blue = seedBlue.toFloat(),
        )

    /** Scrim phu anh duoi the: dark den dam dan theo do sang anh,
     * light trang dam dan khi anh toi (cong thuc iOS). */
    fun scrimOpacity(dark: Boolean): Double = if (dark) {
        min(0.55, max(0.18, 0.18 + luminance * 0.45))
    } else {
        min(0.55, max(0.18, 0.55 - luminance * 0.45))
    }

    fun scrimColor(dark: Boolean): Color =
        (if (dark) Color.Black else Color.White)
            .copy(alpha = scrimOpacity(dark).toFloat())

    /** Tint seed 7% cho lop kinh phia tren anh (iOS). */
    val glassTint: Color get() = seedColor.copy(alpha = 0.07f)
}

private data class Hsb(val h: Double, val s: Double, val b: Double)

private object WallpaperColorMath {
    fun hsb(r: Double, g: Double, b: Double): Hsb {
        val maxV = max(r, max(g, b))
        val minV = min(r, min(g, b))
        val d = maxV - minV
        var h = 0.0
        if (d > 0.0001) {
            h = when (maxV) {
                r -> ((g - b) / d) % 6.0
                g -> (b - r) / d + 2.0
                else -> (r - g) / d + 4.0
            }
            h /= 6.0
            if (h < 0) h += 1.0
        }
        return Hsb(h, if (maxV == 0.0) 0.0 else d / maxV, maxV)
    }

    /** HSB -> RGB (cung phep bien doi HSV chuan nhu UIColor iOS). */
    fun rgb(h: Double, s: Double, b: Double): Triple<Double, Double, Double> {
        var hue = h % 1.0
        if (hue < 0) hue += 1.0
        val sat = s.coerceIn(0.0, 1.0)
        val bri = b.coerceIn(0.0, 1.0)
        val c = bri * sat
        val x = c * (1.0 - kotlin.math.abs((hue * 6.0) % 2.0 - 1.0))
        val m = bri - c
        val (r1, g1, b1) = when {
            hue < 1.0 / 6 -> Triple(c, x, 0.0)
            hue < 2.0 / 6 -> Triple(x, c, 0.0)
            hue < 3.0 / 6 -> Triple(0.0, c, x)
            hue < 4.0 / 6 -> Triple(0.0, x, c)
            hue < 5.0 / 6 -> Triple(x, 0.0, c)
            else -> Triple(c, 0.0, x)
        }
        return Triple(r1 + m, g1 + m, b1 + m)
    }

    fun luminance(r: Double, g: Double, b: Double): Double {
        fun lin(v: Double): Double =
            if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)
    }

    fun contrast(
        a: Triple<Double, Double, Double>,
        b: Triple<Double, Double, Double>,
    ): Double {
        val la = luminance(a.first, a.second, a.third)
        val lb = luminance(b.first, b.second, b.third)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    /** Chinh brightness cua mau (h,s) toi khi tuong phan voi nen dat
     * muc tieu; dark tang sang, light giam sang (iOS). */
    fun adjusted(
        h: Double,
        s: Double,
        start: Double,
        against: Triple<Double, Double, Double>,
        target: Double = 4.5,
        dark: Boolean,
    ): Triple<Double, Double, Double> {
        var b = start
        repeat(40) {
            val rgb = rgb(h, s, b)
            if (contrast(rgb, against) >= target) return rgb
            b += if (dark) 0.025 else -0.025
            if (b > 1.0 || b < 0.0) return rgb(h, s, b.coerceIn(0.0, 1.0))
        }
        return rgb(h, s, b.coerceIn(0.0, 1.0))
    }

    fun color(rgb: Triple<Double, Double, Double>): Color = Color(
        red = rgb.first.toFloat(),
        green = rgb.second.toFloat(),
        blue = rgb.third.toFloat(),
    )

    fun onColor(bg: Triple<Double, Double, Double>): Color =
        if (contrast(Triple(1.0, 1.0, 1.0), bg) >=
            contrast(Triple(0.0, 0.0, 0.0), bg)
        ) {
            Color.White
        } else {
            Color.Black
        }
}

/**
 * Trich palette tu anh: thu 32x32, gom bucket hue 24 o, chon o diem
 * bao hoa x so pixel cao nhat lam seed; luminance trung binh toan
 * anh cho scrim. Anh xam/trang/den: seed = mau trung binh (iOS).
 */
fun extractWallpaperPalette(bitmap: Bitmap): WallpaperPalette? {
    if (bitmap.width <= 0 || bitmap.height <= 0) return null
    val size = 32
    val scaled = Bitmap.createScaledBitmap(bitmap, size, size, true)
    val pixels = IntArray(size * size)
    scaled.getPixels(pixels, 0, size, 0, 0, size, size)
    if (scaled !== bitmap) scaled.recycle()

    data class Bucket(
        var score: Double = 0.0,
        var r: Double = 0.0,
        var g: Double = 0.0,
        var b: Double = 0.0,
        var n: Double = 0.0,
    )
    val buckets = HashMap<Int, Bucket>()
    var sumR = 0.0
    var sumG = 0.0
    var sumB = 0.0
    var lumSum = 0.0
    val total = (size * size).toDouble()
    for (px in pixels) {
        val r = ((px shr 16) and 0xFF) / 255.0
        val g = ((px shr 8) and 0xFF) / 255.0
        val b = (px and 0xFF) / 255.0
        sumR += r; sumG += g; sumB += b
        lumSum += WallpaperColorMath.luminance(r, g, b)
        val hsb = WallpaperColorMath.hsb(r, g, b)
        if (hsb.s <= 0.18 || hsb.b <= 0.12) continue
        val bucket = (hsb.h * 24).toInt() % 24
        val entry = buckets.getOrPut(bucket) { Bucket() }
        entry.score += hsb.s * (0.35 + hsb.b)
        entry.r += r; entry.g += g; entry.b += b; entry.n += 1.0
    }
    val luminance = lumSum / total
    val best = buckets.values.maxByOrNull { it.score }
    return if (best != null && best.n > 0) {
        WallpaperPalette(best.r / best.n, best.g / best.n, best.b / best.n, luminance)
    } else {
        WallpaperPalette(sumR / total, sumG / total, sumB / total, luminance)
    }
}

/** Trich palette tu file anh da luu (decode sample nho, chi dung
 * khi nang cap tu ban cu chua co palette luu san). */
fun extractWallpaperPalette(file: File): WallpaperPalette? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 64) {
        sample *= 2
    }
    val bitmap = BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sample },
    ) ?: return null
    val palette = extractWallpaperPalette(bitmap)
    bitmap.recycle()
    return palette
}

/** Cac bac neutral suy tu palette (dung cho ca ColorScheme lan
 * HumeExtraColors.surfaceLow/High/Highest/Lowest o theme). */
data class WallpaperNeutrals(
    val surface: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surfaceContainer: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
)

fun wallpaperNeutrals(palette: WallpaperPalette, dark: Boolean): WallpaperNeutrals {
    val seed = WallpaperColorMath.hsb(palette.seedRed, palette.seedGreen, palette.seedBlue)
    fun neutral(brightness: Double, saturation: Double = 0.12): Color =
        WallpaperColorMath.color(WallpaperColorMath.rgb(seed.h, saturation, brightness))
    return WallpaperNeutrals(
        surface = neutral(if (dark) 0.09 else 0.96),
        surfaceLowest = neutral(if (dark) 0.06 else 0.99),
        surfaceLow = neutral(if (dark) 0.12 else 0.97),
        surfaceContainer = neutral(if (dark) 0.15 else 0.94),
        surfaceHigh = neutral(if (dark) 0.19 else 0.91),
        surfaceHighest = neutral(if (dark) 0.24 else 1.0, 0.08),
    )
}

/**
 * Suy bang token day du tu palette tren nen [base]; mau ngu nghia
 * error (va cac truong khong liet ke) giu nguyen tu base.
 * Cong thuc trung iOS m3eWallpaperColors.
 */
fun wallpaperColorScheme(
    palette: WallpaperPalette,
    dark: Boolean,
    base: ColorScheme,
): ColorScheme {
    val m = WallpaperColorMath
    val seed = m.hsb(palette.seedRed, palette.seedGreen, palette.seedBlue)
    val h = seed.h
    val sat = seed.s.coerceIn(0.35, 0.85)

    fun neutralRgb(brightness: Double, saturation: Double = 0.12) =
        m.rgb(h, saturation, brightness)
    val surface = neutralRgb(if (dark) 0.09 else 0.96)
    val neutrals = wallpaperNeutrals(palette, dark)

    // Chu chinh/phu: chinh toi tuong phan >=4,5:1 voi surface.
    val onSurface = m.adjusted(h, 0.10, if (dark) 0.95 else 0.12, surface, dark = dark)
    val onSurfaceVariant =
        m.adjusted(h, 0.16, if (dark) 0.78 else 0.34, surface, dark = dark)

    // Ho nhan xoay hue co gioi han quanh seed.
    fun accent(hueOffset: Double, saturation: Double, brightness: Double) =
        m.adjusted(h + hueOffset, saturation, brightness, surface, target = 4.5, dark = dark)
    val primary = accent(0.0, sat, if (dark) 0.80 else 0.42)
    val secondary = accent(32.0 / 360, sat * 0.55, if (dark) 0.74 else 0.44)
    val tertiary = accent(64.0 / 360, sat * 0.72, if (dark) 0.76 else 0.42)

    fun container(hueOffset: Double, saturation: Double) =
        m.rgb(h + hueOffset, saturation, if (dark) 0.26 else 0.90)
    val primaryContainer = container(0.0, sat * 0.65)
    val secondaryContainer = container(32.0 / 360, sat * 0.4)
    val tertiaryContainer = container(64.0 / 360, sat * 0.5)
    fun onContainer(hueOffset: Double, bg: Triple<Double, Double, Double>) =
        m.adjusted(h + hueOffset, sat * 0.55, if (dark) 0.94 else 0.18, bg, dark = dark)

    return base.copy(
        primary = m.color(primary),
        onPrimary = m.onColor(primary),
        primaryContainer = m.color(primaryContainer),
        onPrimaryContainer = m.color(onContainer(0.0, primaryContainer)),
        secondary = m.color(secondary),
        onSecondary = m.onColor(secondary),
        secondaryContainer = m.color(secondaryContainer),
        onSecondaryContainer = m.color(onContainer(32.0 / 360, secondaryContainer)),
        tertiary = m.color(tertiary),
        onTertiary = m.onColor(tertiary),
        tertiaryContainer = m.color(tertiaryContainer),
        onTertiaryContainer = m.color(onContainer(64.0 / 360, tertiaryContainer)),
        // error/onError/errorContainer/onErrorContainer: ngu nghia,
        // giu nguyen tu base (khong ghi de o day).
        background = neutrals.surface,
        onBackground = m.color(onSurface),
        surface = neutrals.surface,
        onSurface = m.color(onSurface),
        surfaceVariant = neutrals.surfaceHigh,
        onSurfaceVariant = m.color(onSurfaceVariant),
        surfaceTint = m.color(primary),
        inverseSurface = m.color(onSurface),
        inverseOnSurface = neutrals.surface,
        inversePrimary = m.color(primary),
        outline = m.color(neutralRgb(if (dark) 0.55 else 0.48, 0.22)),
        outlineVariant = m.color(neutralRgb(if (dark) 0.26 else 0.80, 0.16)),
        scrim = Color.Black,
        surfaceBright = neutrals.surfaceHighest,
        surfaceDim = neutrals.surfaceLowest,
        surfaceContainer = neutrals.surfaceContainer,
        surfaceContainerHigh = neutrals.surfaceHigh,
        surfaceContainerHighest = neutrals.surfaceHighest,
        surfaceContainerLow = neutrals.surfaceLow,
        surfaceContainerLowest = neutrals.surfaceLowest,
    )
}

/** Tuong phan chu chinh/phu cua bang suy ra (evidence/test do, iOS
 * wallpaperContrastReport). */
fun wallpaperContrastReport(
    palette: WallpaperPalette,
    dark: Boolean,
): Pair<Double, Double> {
    val m = WallpaperColorMath
    val seed = m.hsb(palette.seedRed, palette.seedGreen, palette.seedBlue)
    val surface = m.rgb(seed.h, 0.12, if (dark) 0.09 else 0.96)
    val main = m.adjusted(seed.h, 0.10, if (dark) 0.95 else 0.12, surface, dark = dark)
    val secondary =
        m.adjusted(seed.h, 0.16, if (dark) 0.78 else 0.34, surface, dark = dark)
    return m.contrast(main, surface) to m.contrast(secondary, surface)
}
