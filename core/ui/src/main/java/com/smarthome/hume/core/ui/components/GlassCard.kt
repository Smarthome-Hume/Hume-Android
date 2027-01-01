package com.smarthome.hume.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Mat kinh cho the trong danh sach cuon (A13 huong glass-only nhu iOS):
 * fill mo + vien mong + highlight mep tren. The nam trong cung lop noi
 * dung nen khong dung drawBackdrop that (feedback lop); phan tu NOI tren
 * noi dung (navbar, sheet, popup) moi dung Backdrop blur/khuc xa that.
 */
@Composable
fun Modifier.glassCard(
    shape: Shape,
    tint: Color,
    alpha: Float = 0.78f,
): Modifier {
    val dark = isSystemInDarkTheme()
    val borderColor = if (dark) Color.White.copy(alpha = 0.14f)
    else Color.Black.copy(alpha = 0.08f)
    val highlight = if (dark) Color.White.copy(alpha = 0.10f)
    else Color.White.copy(alpha = 0.65f)
    return this
        .clip(shape)
        .background(tint.copy(alpha = alpha))
        .drawBehind {
            // Highlight mep tren: dai sang mo dan xuong 40% chieu cao the.
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(highlight, Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.4f,
                ),
            )
        }
        .border(1.dp, borderColor, shape)
}

/** Tint the kinh mac dinh theo theme (surfaceContainerHighest). */
@Composable
fun glassTint(): Color = MaterialTheme.colorScheme.surfaceContainerHighest
