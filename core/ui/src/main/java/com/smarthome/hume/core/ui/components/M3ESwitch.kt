package com.smarthome.hume.core.ui.components

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier

/**
 * (A19, port iOS: switch native look) Dung Switch Material 3 goc cua
 * Android thay switch custom demo (.tgl) — cung tinh than iOS bo custom
 * segment ve native. Giu nguyen API + haptic khi bat/tat.
 *
 * Callback giu ON DINH qua rememberUpdatedState: ban cu tao lambda moi
 * moi recompose (rememberHaptic cung tra lambda moi) nen Switch khong
 * bao gio skip duoc — danh sach nhieu switch (sheet den, the thiet bi)
 * recompose toan bo theo tick entity cua be mat cha, ke ca giua luc
 * thumb dang truot. Lambda on dinh + checked/enabled/modifier khong doi
 * thi Switch skip; animation thumb/track noi bo cua M3 khong bi cham.
 */
@Composable
fun M3ESwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptic = rememberHaptic()
    val currentHaptic by rememberUpdatedState(haptic)
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val stableOnCheckedChange = remember {
        { value: Boolean ->
            currentHaptic()
            currentOnCheckedChange(value)
        }
    }
    Switch(
        checked = checked,
        onCheckedChange = stableOnCheckedChange,
        modifier = modifier,
        enabled = enabled,
    )
}
