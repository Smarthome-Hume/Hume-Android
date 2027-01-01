package com.smarthome.hume.feature.auth

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Android 17 (API 37): app targetSdk 37 bi chan TCP/UDP toi dia chi LAN
 * (WiFi/Ethernet) cho den khi user cap ACCESS_LOCAL_NETWORK. VPN va
 * internet khong thuoc local network nen van thong khi chua cap — do la
 * ly do VPN noi duoc con WiFi nha timeout.
 */
val LOCAL_NETWORK_PERMISSION: String = Manifest.permission.ACCESS_LOCAL_NETWORK

/** Duoi API 37 local network duoc cap ngam qua INTERNET, khong xin runtime. */
fun Context.hasLocalNetworkPermission(): Boolean =
    Build.VERSION.SDK_INT < 37 ||
        ContextCompat.checkSelfPermission(this, LOCAL_NETWORK_PERMISSION) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Chi nho trong tien trinh hien tai de MainActivity khong hoi lai ngay sau
 * khi man hinh dang nhap vua hoi. Dang nhap thu cong van hoi lai moi lan
 * user bam Ket noi neu quyen van chua duoc cap.
 */
object LocalNetworkPermissionPromptState {
    @Volatile
    var requestedThisProcess: Boolean = false
}
