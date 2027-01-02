package com.smarthome.hume.feature.auth

import com.smarthome.hume.core.ui.theme.LocalHumeExtraColors

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.hume.core.model.isLocalHaUrl
import com.smarthome.hume.core.ui.components.M3ECard
import com.smarthome.hume.core.ui.components.EsubGroup
import com.smarthome.hume.core.ui.components.M3EIcons
import com.smarthome.hume.core.ui.components.M3ESwitch
import com.smarthome.hume.core.ui.components.M3ETextField
import com.smarthome.hume.core.ui.components.Ms
import com.smarthome.hume.core.ui.components.MsIcon
import com.smarthome.hume.core.ui.components.PasswordOutputTransformation
import com.smarthome.hume.core.ui.components.riseIn
import com.smarthome.hume.core.ui.theme.M3ETokens

private val TokenEntryMode.label: String
    get() = when (this) {
        TokenEntryMode.Manual -> "Nhập tay"
        TokenEntryMode.Scan -> "Quét"
    }

// List nhan segment co dinh: ban cu entries.map { } tao list moi moi
// recompose (moi phim go) nen EsubGroup khong skip duoc, pill/row
// recompose theo tung ky tu nhap URL/token.
private val entryModeLabels: List<String> =
    TokenEntryMode.entries.map { it.label }

/**
 * Man hinh dang nhap M3E: chon Noi bo/Domain, nhap URL + token theo 2 cach
 * (nhap tay / quet camera nhu iOS; khong co che do hien ma QR chua token),
 * tick ghi nho dang nhap. URL trong + placeholder dung iOS.
 * Token chi duoc luu SAU KHI ket noi thu thanh cong.
 */
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.factory()),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val context = LocalContext.current
    var awaitingLocalNetworkPermission by remember { mutableStateOf(false) }
    val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        awaitingLocalNetworkPermission = false
        LocalNetworkPermissionPromptState.requestedThisProcess = true
        if (granted) {
            viewModel.onLogin()
        } else {
            viewModel.onLocalNetworkPermissionDenied()
        }
    }

    // Android 17: phai cap ACCESS_LOCAL_NETWORK truoc khi mo TCP toi HA
    // qua WiFi nha; chua cap thi ket noi local timeout du mang/HA binh
    // thuong. Chi xin khi form hop le va co dia chi local de tranh hoi
    // quyen thua cho dang nhap chi dung domain/VPN.
    fun submitLogin() {
        val needsLocalNetwork =
            state.localUrl.isNotBlank() || isLocalHaUrl(state.remoteUrl)
        if (
            state.canSubmit &&
            needsLocalNetwork &&
            !context.hasLocalNetworkPermission() &&
            !awaitingLocalNetworkPermission
        ) {
            awaitingLocalNetworkPermission = true
            localNetworkPermissionLauncher.launch(LOCAL_NETWORK_PERMISSION)
        } else {
            viewModel.onLogin()
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = LocalHumeExtraColors.current.pageBackground) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = M3ETokens.Spacing.Xxl, vertical = M3ETokens.Spacing.PageTop),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Logo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(88.dp)
                        .riseIn(0)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                ) {
                    MsIcon(
                        glyph = Ms.home,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(44.dp),
                    )
                }
                Spacer(Modifier.height(20.dp))
                // Style copy remember theo typography: ban cu copy +
                // TextUnit moi moi recompose (moi phim go).
                val typography = MaterialTheme.typography
                val titleStyle = remember(typography) {
                    typography.displayLarge.copy(
                        fontSize = androidx.compose.ui.unit.TextUnit(
                            56f, androidx.compose.ui.unit.TextUnitType.Sp,
                        ),
                    )
                }
                Text(
                    text = "Hume",
                    // iOS displayLarge 56pt (Android token 57sp) + riseIn 50ms.
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.riseIn(50),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Ngôi nhà thông minh của bạn",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.riseIn(100),
                )
                Spacer(Modifier.height(28.dp))

                // Form card 28dp M3E
                M3ECard(modifier = Modifier.fillMaxWidth().riseIn(150)) {
                    Text(
                        text = "Kết nối Home Assistant",
                        // iOS M3ELoginView: titleLarge 22pt semibold.
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(20.dp))

                    // 2 duong song song: noi bo (WireGuard/WiFi nha) + domain (Cloudflare)
                    Text(
                        text = "Địa chỉ máy chủ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    UrlField(
                        value = state.localUrl,
                        onValueChange = viewModel::onLocalUrlChange,
                        label = "Nội bộ (Local)",
                        placeholder = "http://192.168.102.22:8123",
                        focus = focus,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Qua WireGuard hoặc WiFi nhà — nhanh, không qua internet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    UrlField(
                        value = state.remoteUrl,
                        onValueChange = viewModel::onRemoteUrlChange,
                        label = "Từ xa (Domain)",
                        placeholder = "https://haiha93.xyz",
                        focus = focus,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Qua Cloudflare — dùng khi không bật VPN",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))

                    // 2 cach nhap token (iOS: Nhap tay / Quet)
                    Text(
                        text = "Long-Lived Access Token",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    // Segment duy nhat EsubGroup (iOS M3ELoginView dung
                    // EsubGroup native 48pt) — bo ConnectedButtonGroup
                    // vien+check rieng.
                    EsubGroup(
                        items = entryModeLabels,
                        selectedIndex = state.entryMode.ordinal,
                        onSelect = { viewModel.onEntryModeChange(TokenEntryMode.entries[it]) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    when (state.entryMode) {
                        TokenEntryMode.Manual -> ManualTokenField(
                            state = state,
                            viewModel = viewModel,
                            focus = focus,
                            onSubmit = ::submitLogin,
                        )
                        TokenEntryMode.Scan -> {
                            QrScanner(
                                onScanned = viewModel::onScanResult,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            QrScanHint()
                        }
                    }

                    // Ghi nho dang nhap
                    Spacer(Modifier.height(20.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Ghi nhớ đăng nhập",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        M3ESwitch(
                            checked = state.rememberMe,
                            onCheckedChange = viewModel::onRememberMeChange,
                        )
                    }
                    Text(
                        text = if (state.rememberMe) {
                            "Lưu địa chỉ + token mã hóa trên máy này."
                        } else {
                            "Không lưu — mở app lại sẽ phải đăng nhập lại."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                // Thong bao thanh cong tam thoi (quet)
                AnimatedVisibility(
                    visible = state.notice != null,
                    enter = expandVertically(),
                    exit = shrinkVertically(),
                ) {
                    Card(
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(M3ETokens.Spacing.Lg),
                        ) {
                            MsIcon(
                                M3EIcons.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = state.notice.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = viewModel::onDismissNotice) {
                                Text("Đóng")
                            }
                        }
                    }
                }

                // Loi
                AnimatedVisibility(
                    visible = state.error != null,
                    enter = expandVertically(),
                    exit = shrinkVertically(),
                ) {
                    Card(
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(M3ETokens.Spacing.Lg),
                        ) {
                            MsIcon(
                                Ms.error,
                                contentDescription = null,
                                // Nen the surfaceContainerHighest (khong phai
                                // errorContainer) -> tint error tuong phan
                                // ro ca sang/toi.
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = state.error.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = ::submitLogin,
                    enabled = state.canSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(M3ETokens.Height.ButtonLarge)
                        .riseIn(200),
                    shape = RoundedCornerShape(M3ETokens.Corner.TextField),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        // iOS: nen primary opacity 0.5 khi chua du dieu kien.
                        disabledContainerColor = MaterialTheme.colorScheme.primary
                            .copy(alpha = 0.5f),
                        disabledContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            strokeWidth = 3.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    } else {
                        Text("Kết nối", style = MaterialTheme.typography.titleMedium)
                    }
                }
                // iOS footer duoi nut (top 16, bodySmall, can giua).
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Token chỉ lưu mã hóa trên máy này.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ManualTokenField(
    state: LoginUiState,
    viewModel: LoginViewModel,
    focus: androidx.compose.ui.focus.FocusManager,
    onSubmit: () -> Unit,
) {
    M3ETextField(
        value = state.token,
        onValueChange = viewModel::onTokenChange,
        label = "Token",
        placeholder = "Dán token vào đây",
        leadingIcon = { MsIcon(Ms.key, null, modifier = Modifier.size(20.dp)) },
        trailingIcon = {
            IconButton(onClick = viewModel::onToggleTokenVisibility) {
                MsIcon(
                    if (state.tokenVisible) Ms.visibility_off else Ms.visibility,
                    contentDescription = if (state.tokenVisible) "Ẩn token" else "Hiện token",
                    modifier = Modifier.size(20.dp),
                )
            }
        },
        textStyle = MaterialTheme.typography.bodyMedium,
        outputTransformation = if (state.tokenVisible) null
        else PasswordOutputTransformation,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            focus.clearFocus()
            onSubmit()
        }),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Tạo token trong Home Assistant: Hồ sơ → Bảo mật → Token truy cập dài hạn.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** O nhap URL dung chung cho 2 duong noi bo / domain. */
@Composable
private fun UrlField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    focus: androidx.compose.ui.focus.FocusManager,
) {
    M3ETextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        leadingIcon = { MsIcon(Ms.link, null, modifier = Modifier.size(20.dp)) },
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(
            onNext = { focus.moveFocus(FocusDirection.Down) },
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}
