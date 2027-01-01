package com.smarthome.hume.core.ui.components

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * (A19, port iOS: switch native look) Dung Switch Material 3 goc cua
 * Android thay switch custom demo (.tgl) — cung tinh than iOS bo custom
 * segment ve native. Giu nguyen API + haptic khi bat/tat.
 */
@Composable
fun M3ESwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptic = rememberHaptic()
    Switch(
        checked = checked,
        onCheckedChange = {
            haptic()
            onCheckedChange(it)
        },
        modifier = modifier,
        enabled = enabled,
    )
}
