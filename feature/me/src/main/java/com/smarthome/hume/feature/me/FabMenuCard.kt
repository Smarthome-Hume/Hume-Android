package com.smarthome.hume.feature.me

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.datastore.FabActionConfig
import com.smarthome.hume.core.datastore.FabFunction
import com.smarthome.hume.core.datastore.FabMenuStore
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.M3ETextField
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.pressMorph
import com.smarthome.hume.core.ui.theme.M3ETokens
import kotlinx.coroutines.launch

/**
 * The "FAB menu" trong tab Toi: nhan vao mo trang tuy chinh cho tung chuc nang
 * cua FAB menu (nhap entity + chon trang thai).
 */
@Composable
fun FabMenuCard(
    store: FabMenuStore,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var showSheet by remember { mutableStateOf(false) }

    Box(
        modifier
            .clip(RoundedCornerShape(M3ETokens.Corner.Card))
            .background(cs.surfaceContainerHigh)
            // Press scale nhu moi the (ban cu clickable indication null,
            // interaction tao ra nhung khong dung de scale).
            .pressMorph(pressedScale = 0.97f) { showSheet = true }
            .padding(M3ETokens.Spacing.Xl),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(M3ETokens.Spacing.Lg),
        ) {
            Box(
                Modifier
                    .size(M3ETokens.Icon.IconBoxLarge)
                    .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
                    .background(cs.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                MsIcon(M3EIcons.Fab, null, tint = cs.onPrimaryContainer, modifier = Modifier.size(M3ETokens.Icon.Standard))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "FAB menu",
                    // Chuan hoa 18/11: ten hang -> SectionTitle 16/19,5
                    // (giu 16sp, chi LH 24 -> 19,5).
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = M3ETokens.Text.SectionTitle.fontSize,
                        lineHeight = M3ETokens.Text.SectionTitle.lineHeight,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                )
            }
            MsIcon(M3EIcons.ChevronRight, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(M3ETokens.Icon.Small))
        }
    }

    if (showSheet) {
        FabMenuConfigSheet(store = store, onDismiss = { showSheet = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FabMenuConfigSheet(
    store: FabMenuStore,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = M3ETokens.Corner.SheetTop, topEnd = M3ETokens.Corner.SheetTop),
        containerColor = LocalHumeExtraColors.current.pageBackground,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = M3ETokens.Spacing.Xxl)
                .padding(bottom = M3ETokens.Spacing.PageTop),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                "FAB menu",
                // Chuan hoa 18/11: title sheet -> SheetTitle 24/29,3
                // (22 -> 24sp).
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = M3ETokens.Text.SheetTitle.fontSize,
                    lineHeight = M3ETokens.Text.SheetTitle.lineHeight,
                ),
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
            )
            FabFunction.entries.forEach { func ->
                FabFunctionConfigRow(func = func, store = store)
            }
            // Nut Dong
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(cs.primary)
                    .pressMorph(pressedScale = 0.97f) {
                        scope.launch {
                            sheetState.hide()
                            onDismiss()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Xong",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun FabFunctionConfigRow(
    func: FabFunction,
    store: FabMenuStore,
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    // configFlow tao Flow moi moi lan goi: remember de khong huy/tao lai
    // subscription DataStore moi recompose (collectAsState restart theo
    // identity cua flow).
    val configFlow = remember(store, func) { store.configFlow(func) }
    val config by configFlow.collectAsState(initial = FabActionConfig())
    var entityId by remember(config) { mutableStateOf(config.entityId) }
    var targetState by remember(config) { mutableStateOf(config.targetState) }
    var dirty by remember { mutableStateOf(false) }

    fun doSave() {
        scope.launch {
            store.saveConfig(func, FabActionConfig(entityId.trim(), targetState))
            dirty = false
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cs.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            func.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = cs.onSurface,
        )
        // Entity ID
        M3ETextField(
            value = entityId,
            onValueChange = { entityId = it; dirty = true },
            label = "Entity ID",
            placeholder = "vd: light.phong_khach",
            modifier = Modifier.fillMaxWidth(),
        )
        // Trang thai + nut Luu
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StateDropdown(
                value = targetState,
                onSelect = { targetState = it; dirty = true },
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .width(72.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (dirty) cs.primary else cs.surfaceContainerHigh)
                    .pressMorph(pressedScale = 0.92f, onClick = ::doSave),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Lưu",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (dirty) cs.onPrimary else cs.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StateDropdown(
    value: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf("on", "off", "toggle")
    val labels = mapOf("on" to "Bật", "off" to "Tắt", "toggle" to "Đảo trạng thái")
    var expanded by remember { mutableStateOf(false) }
    val chev = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = M3EMotion.smooth(),
        label = "fabDropdownChev",
    )
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        M3ETextField(
            value = labels[value] ?: value,
            onValueChange = {},
            readOnly = true,
            label = "Trạng thái",
            trailingIcon = {
                // Chevron Lucide 20dp dong tier form (thay TrailingIcon
                // Material mac dinh 24dp khong phai Lucide).
                MsIcon(
                    Ms.expand_more, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = chev.value },
                )
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { opt ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(labels[opt] ?: opt, maxLines = 1) },
                    onClick = { expanded = false; onSelect(opt) },
                )
            }
        }
    }
}
