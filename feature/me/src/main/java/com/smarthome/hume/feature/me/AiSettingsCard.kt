package com.smarthome.hume.feature.me

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.smarthome.hume.core.ui.theme.M3ETokens
import com.smarthome.hume.core.ui.components.M3ETextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.hume.core.datastore.AiProvider
import com.smarthome.hume.core.ui.components.M3ESwitch
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.PasswordOutputTransformation
import com.smarthome.hume.core.ui.components.rememberHaptic
import com.smarthome.hume.core.ui.components.M3EMotion
import com.smarthome.hume.core.ui.components.pressMorph

/**
 * The cau hinh AI (tab Toi): provider, base URL, model, API key (ma hoa),
 * nut kiem tra ket noi. Style theo card dong bo: surfaceContainerHighest 26dp.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSettingsCard(vm: MeViewModel) {
    val settings by vm.aiSettings.collectAsStateWithLifecycle()
    val testing by vm.aiTesting.collectAsStateWithLifecycle()
    val testResult by vm.aiTestResult.collectAsStateWithLifecycle()
    val haptic = rememberHaptic()
    val cs = MaterialTheme.colorScheme

    // State nhap lieu cuc bo (khoi tao tu settings khi load xong)
    var enabled by remember { mutableStateOf(false) }
    var provider by remember { mutableStateOf(AiProvider.OpenAI) }
    var baseUrl by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var keyVisible by remember { mutableStateOf(false) }
    var dirty by remember { mutableStateOf(false) }
    // v117 iOS: the thu gon mac dinh, chevron mo rong (user 18:54).
    var expanded by remember { mutableStateOf(false) }
    // Chevron xoay smooth doc trong graphicsLayer: ban cu rotationZ
    // nhay thang 0<->180 trong khi noi dung expand dan.
    val chev = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = M3EMotion.smooth(),
        label = "expanderChev",
    )

    fun doSave() {
        haptic()
        vm.saveAi(
            enabled = enabled, provider = provider,
            baseUrl = baseUrl, model = model, apiKey = apiKey,
        )
        if (apiKey.isNotBlank()) apiKey = ""
        dirty = false
    }

    LaunchedEffect(settings) {
        if (!dirty) {
            enabled = settings.enabled
            provider = settings.provider
            baseUrl = settings.customBaseUrl
            model = settings.model
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp)) // iOS largeInner 26
            .background(cs.surfaceContainerHighest)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MsIcon(Ms.auto_awesome, null, tint = cs.primary, modifier = Modifier.size(20.dp)) // chuan chrome tran 20dp
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Trí tuệ nhân tạo",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                )
                Text(
                    if (settings.hasApiKey) "Đã lưu API key · ${settings.provider.label}"
                    else "Chưa cấu hình — gợi ý dùng luật có sẵn",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            M3ESwitch(
                checked = enabled,
                onCheckedChange = {
                    haptic(); enabled = it; dirty = true
                    vm.saveAi(enabled = it, provider = provider, baseUrl = baseUrl, model = model, apiKey = apiKey)
                    if (apiKey.isNotBlank()) apiKey = ""
                },
            )
            // Chevron mo rong/thu gon (v117): cham mo, cham lai thu;
            // switch doc lap. Glyph expand_more xoay 180 khi mo
            // (tuong duong chevron.up/down iOS, khung cham 44dp).
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(M3ETokens.Corner.Cell))
                    .pressMorph(pressedScale = 0.88f) { haptic(); expanded = !expanded }
                    .semantics {
                        contentDescription = if (expanded) "Thu gọn" else "Mở rộng"
                    },
                contentAlignment = Alignment.Center,
            ) {
                MsIcon(
                    Ms.expand_more, null,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = chev.value },
                )
            }
        }

        // O nhap hien khi mo rong (v117 thu gon mac dinh). Tat AI
        // khong an o nhap: mo rong van sua duoc provider/model/key.
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(M3EMotion.smooth()) +
                expandVertically(animationSpec = M3EMotion.smooth()),
            exit = fadeOut(M3EMotion.smooth()) +
                shrinkVertically(animationSpec = M3EMotion.smooth()),
        ) {
        Column(Modifier.padding(top = 10.dp)) { // iOS expanded top 10
            // Hang 1: provider + model canh nhau, moi cai weight 1f
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AiDropdown(
                    label = "Nhà cung cấp",
                    value = provider.label,
                    options = AiProvider.values().map { it.label },
                    onSelect = { label ->
                        val p = AiProvider.values().first { it.label == label }
                        haptic(); provider = p; model = ""; dirty = true
                    },
                )
                if (provider == AiProvider.Custom) {
                    // Custom: model tu do (endpoint OpenAI-compatible bat ky)
                    M3ETextField(
                        value = model,
                        onValueChange = { model = it; dirty = true },
                        label = "Model",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    AiDropdown(
                        label = "Model",
                        value = if (model.isBlank()) "Mặc định (${defaultModelFor(provider)})"
                        else model,
                        options = listOf("Mặc định") + modelPresetsFor(provider),
                        onSelect = { opt ->
                            haptic()
                            model = if (opt == "Mặc định") "" else opt
                            dirty = true
                        },
                    )
                }
            }

            // Base URL chi hien cho Custom
            if (provider == AiProvider.Custom) {
                Spacer(Modifier.height(8.dp)) // iOS spacing 8
                M3ETextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it; dirty = true },
                    label = "Base URL (OpenAI-compatible)",
                    placeholder = "https://example.com/v1",
                    leadingIcon = { MsIcon(Ms.link, null, modifier = Modifier.size(20.dp)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Spacer(Modifier.height(8.dp)) // iOS spacing 8
                Text(
                    // Hien URL mac dinh de user biet diem den
                    "Endpoint: ${providerDefaultUrl(provider)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }

            Spacer(Modifier.height(8.dp)) // iOS spacing 8
            // Hang 2: API key 1 dong + nut Luu nho ben canh (width co dinh).
            // Can day de nut thang hang voi o nhap (nhan M3E nam ngoai phia tren).
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                M3ETextField(
                    value = apiKey,
                    onValueChange = { apiKey = it; dirty = true },
                    label = "API key",
                    placeholder = if (settings.hasApiKey) "Trống = giữ key cũ" else "",
                    leadingIcon = { MsIcon(Ms.key, null, modifier = Modifier.size(20.dp)) },
                    trailingIcon = {
                        IconButton(onClick = { keyVisible = !keyVisible }) {
                            MsIcon(
                                if (keyVisible) Ms.visibility_off else Ms.visibility, null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    outputTransformation = if (keyVisible) null
                    else PasswordOutputTransformation,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .width(72.dp) // iOS nut Luu 72x40
                        .height(40.dp)
                        .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                        .background(cs.primary)
                        .pressMorph(pressedScale = 0.92f, onClick = ::doSave),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Lưu",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onPrimary,
                    )
                }
            }

            Spacer(Modifier.height(8.dp)) // iOS spacing 8
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Nut kiem tra ket noi (giu nguyen)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(M3ETokens.Corner.SheetInner))
                        .background(cs.primaryContainer)
                        .pressMorph(pressedScale = 0.94f) {
                            if (!testing) {
                                doSave()
                                vm.testAiConnection()
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp), // iOS 14/8
                ) {
                    if (testing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = cs.onPrimaryContainer,
                        )
                    } else {
                        MsIcon(Ms.check, null, tint = cs.onPrimaryContainer, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (testing) "Đang kiểm tra…" else "Kiểm tra kết nối",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onPrimaryContainer,
                    )
                }
            }

            // Ket qua test
            if (testResult != null) Spacer(Modifier.height(8.dp))
            testResult?.let { msg ->
                Text(
                    msg,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = if (msg.startsWith("Kết nối thành công")) cs.primary else cs.error,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
        }
    }
}

/** Dropdown gon dung chung cho provider/model: weight 1f trong Row.
 * Menu popup theo template M3E: bo 24dp + nen surfaceContainerHigh. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RowScope.AiDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }
    val chev = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = M3EMotion.smooth(),
        label = "aiDropdownChev",
    )
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.weight(1f),
    ) {
        M3ETextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = label,
            trailingIcon = {
                // Chevron Lucide 20dp dong tier form (thay TrailingIcon
                // Material mac dinh 24dp khong phai Lucide).
                MsIcon(
                    Ms.expand_more, null,
                    tint = cs.onSurfaceVariant,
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
            shape = RoundedCornerShape(M3ETokens.Corner.Popup),
            containerColor = cs.surfaceContainerHigh,
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, maxLines = 1) },
                    onClick = { expanded = false; onSelect(opt) },
                )
            }
        }
    }
}

/** Model goi y theo provider (chon "Mặc định" = de trong, dung model mac dinh). */
private fun modelPresetsFor(p: AiProvider): List<String> = when (p) {
    AiProvider.OpenAI -> listOf("gpt-4o-mini", "gpt-4o", "gpt-4.1-mini", "o4-mini")
    AiProvider.Anthropic -> listOf("claude-3-5-haiku-latest", "claude-sonnet-4-5-20250929", "claude-opus-4-1-20250805")
    AiProvider.Google -> listOf("gemini-2.0-flash", "gemini-2.5-flash", "gemini-2.5-pro")
    AiProvider.DeepSeek -> listOf("deepseek-chat", "deepseek-reasoner")
    AiProvider.Custom -> emptyList()
}

private fun providerDefaultUrl(p: AiProvider): String = when (p) {
    AiProvider.OpenAI -> "https://api.openai.com/v1"
    AiProvider.Anthropic -> "https://api.anthropic.com/v1"
    AiProvider.Google -> "https://generativelanguage.googleapis.com/v1beta/openai"
    AiProvider.DeepSeek -> "https://api.deepseek.com/v1"
    AiProvider.Custom -> "(nhập bên dưới)"
}

private fun defaultModelFor(p: AiProvider): String = when (p) {
    AiProvider.OpenAI -> "gpt-4o-mini"
    AiProvider.Anthropic -> "claude-3-5-haiku-latest"
    AiProvider.Google -> "gemini-2.0-flash"
    AiProvider.DeepSeek -> "deepseek-chat"
    AiProvider.Custom -> ""
}
