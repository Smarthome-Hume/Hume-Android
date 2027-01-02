package com.smarthome.hume

import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.smarthome.hume.core.data.HumeGraph
import com.smarthome.hume.core.ha.TempAlertWatcher
import com.smarthome.hume.core.ha.ZoneArrivalManager
import com.smarthome.hume.core.datastore.ThemeSettings
import com.smarthome.hume.core.ha.HistoryFetcher
import com.smarthome.hume.core.model.isLocalHaUrl
import com.smarthome.hume.core.ui.theme.HumeM3ETheme
import com.smarthome.hume.core.ui.theme.M3ESeed
import com.smarthome.hume.feature.auth.LOCAL_NETWORK_PERMISSION
import com.smarthome.hume.feature.auth.LocalNetworkPermissionPromptState
import com.smarthome.hume.feature.auth.LoginScreen
import com.smarthome.hume.feature.auth.hasLocalNetworkPermission
import com.smarthome.hume.ui.root.M3ERootScreen
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15 always draws edge to edge. Nen bar TRANSPARENT giu
        // nguyen o day; rieng MAU ICON (sang/toi) KHONG de SystemBarStyle.auto
        // quyet theo uiMode he thong nua — auto de icon den khi user ep dark
        // trong app trong khi he thong dang light (icon den xi tren nen toi,
        // user 05:44 19/11). Mau icon duoc dong bo theo theme THUC cua app
        // trong SideEffect o setContent ben duoi (chay lai moi khi theme doi).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val app = application as HumeApplication
        val graph = HumeGraph.get()

        // Lifecycle-aware connection: socket only while the UI is visible.
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                app.haRepository.onAppForeground()
                // (GAP-42) Port iOS HumeApp.onAppActive: ZoneArrival time
                // triggers (60s ticker) + bat geofence nha khi
                // arrival_auto_enabled; TempAlert watch sensor nhiet do.
                // Geofence chi dang ky duoc khi da cap FINE location
                // (xem ZoneArrivalManager.startHomeMonitoring).
                ZoneArrivalManager.onAppActive(applicationContext)
                if (ZoneArrivalManager.isArrivalAutoEnabled(applicationContext)) {
                    ZoneArrivalManager.startHomeMonitoring(applicationContext)
                }
                TempAlertWatcher.start(applicationContext, app.haRepository)
            }

            override fun onStop(owner: LifecycleOwner) {
                app.haRepository.onAppBackground()
                // (GAP-42) Dung ticker gio ZoneArrival + watch nhiet do khi
                // xuong background (socket cung ngat o tren).
                ZoneArrivalManager.onAppBackground()
                TempAlertWatcher.stop()
            }
        })

        // Doi mang (bat/tat WireGuard, WiFi <-> 4G) -> tu chuyen local <-> remote.
        val connectivityManager = getSystemService(ConnectivityManager::class.java)
        connectivityManager?.registerDefaultNetworkCallback(
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    app.haRepository.noteNetworkChanged()
                }

                override fun onLost(network: Network) {
                    app.haRepository.noteNetworkChanged()
                }
            },
            Handler(Looper.getMainLooper()),
        )

        setContent {
            // (fontScale 1f, user 21:06) Ghim fontScale = 1f toan app: chu sp
            // khong scale theo font he thong, khop iOS dung pt cung -> cac the
            // co ngan ve dung kich thuoc thiet ke. Neu khong on thi revert
            // commit nay (ve ban cu). Chi doi fontScale, giu nguyen density
            // (dp -> px khong doi) nen chi anh huong chu sp, khong anh huong
            // layout dp hay dp -> px (vd swipe threshold).
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = 1f),
            ) {
            // (status bar 2026-11-19) Icon thanh status + thanh dieu huong
            // theo theme THUC cua app (themeSettings.darkMode ?:
            // isSystemInDarkTheme()), KHONG theo uiMode he thong:
            // app dark + he thong light -> icon phai SANG (trang), app light
            // -> icon TOI (den). SideEffect chay sau moi composition nen doi
            // theme trong app (hoac doi he thong khi de che do tu dong) doi
            // icon ngay, khong can restart. Dat o root setContent nen phu
            // ca 2 nhanh (M3ERootScreen da login + LoginScreen chua login);
            // chi doi co appearance (mau icon), nen bar van TRANSPARENT nhu
            // enableEdgeToEdge o tren, khong doi theme.
            // Chi slice darkMode o root (cho mau icon status bar): truoc day
            // collect ca ThemeSettings o day + M3ERootScreen collect lai ca
            // bo, doi seed/font/mau custom recompose ca setContent du root
            // chi can biet sang/toi. Phan theme con lai do M3ERootScreen
            // (da login) / LoginRoot (chua login) tu collect o la cua minh.
            // remember flow slice: map/distinct tao Flow moi neu de inline
            // -> collectAsState restart subscription moi recompose.
            val darkModeFlow = remember(graph) {
                graph.themeStore.settings.map { it.darkMode }.distinctUntilChanged()
            }
            val darkMode by darkModeFlow.collectAsState(initial = null)
            val appDarkTheme = darkMode ?: isSystemInDarkTheme()
            val rootView = LocalView.current
            SideEffect {
                WindowInsetsControllerCompat(window, rootView).apply {
                    isAppearanceLightStatusBars = !appDarkTheme
                    isAppearanceLightNavigationBars = !appDarkTheme
                }
            }
            // Nguon su that cho gate dang nhap: AuthRepository cua kien truc moi.
            // (Doc chung file "hume_settings"/"hume_secrets" voi SettingsStore cu.)
            // Chi slice isLoggedIn o root: session doi token/URL/avatar ma
            // van dang nhap thi khong recompose ca cay; chi tiet session doc
            // mot lan trong LaunchedEffect ben duoi khi gate lat.
            // (Bo collect settingsStore.settings: gia tri chi truyen vao
            // M3ERootScreen nhung ben do khong dung — collect thua o root.)
            val isLoggedInFlow = remember(graph) {
                graph.authRepository.session.map { it.isLoggedIn }.distinctUntilChanged()
            }
            val isLoggedIn by isLoggedInFlow.collectAsState(initial = false)
            var connectAfterLocalNetworkPermission by remember { mutableStateOf(false) }
            val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { granted ->
                LocalNetworkPermissionPromptState.requestedThisProcess = true
                if (!granted) {
                    Toast.makeText(
                        this@MainActivity,
                        "Cần cấp quyền mạng nội bộ để kết nối qua WiFi nhà. " +
                            "Vào Cài đặt → Ứng dụng → Hume → Quyền → Thiết bị ở gần.",
                        Toast.LENGTH_LONG,
                    ).show()
                }
                if (connectAfterLocalNetworkPermission) {
                    connectAfterLocalNetworkPermission = false
                    // Tu choi quyen local van cho VPN/domain chay; chi WiFi
                    // nha bi Android 17 chan cho den khi user cap quyen.
                    app.haRepository.connect()
                }
            }
            LaunchedEffect(isLoggedIn) {
                if (isLoggedIn) {
                    // Doc session day du tai thoi diem gate lat sang dang
                    // nhap (tuong duong gia tri composition cu tai lan lat
                    // do). Token/URL doi ma gate khong lat thi khong
                    // reconfigure — giu nguyen hanh vi cu (key effect cu
                    // cung chi la isLoggedIn).
                    val session = graph.authRepository.session.first { it.isLoggedIn }
                    // Dong bo lai SettingsStore cu (tokenFlow cua no khong tu refresh).
                    app.settingsStore.refresh()
                    app.haRepository.configure(session.localUrl, session.remoteUrl, session.token)
                    // Duong lay lich su rieng (timeout dai) cho bieu do 7 ngay.
                    HistoryFetcher.configure(app.haRepository.endpoint, session.token)
                    val needsLocalNetwork =
                        session.localUrl.isNotBlank() || isLocalHaUrl(session.remoteUrl)
                    if (
                        needsLocalNetwork &&
                        !hasLocalNetworkPermission() &&
                        !LocalNetworkPermissionPromptState.requestedThisProcess
                    ) {
                        // Phien da luu tu ban cu: xin quyen truoc lan ket noi
                        // local dau tien, khong de probe/WS timeout am tham.
                        connectAfterLocalNetworkPermission = true
                        localNetworkPermissionLauncher.launch(LOCAL_NETWORK_PERMISSION)
                    } else {
                        app.haRepository.connect()
                    }
                } else {
                    connectAfterLocalNetworkPermission = false
                    // Vua dang xuat (hoac session het han): ngat socket cu ngay.
                    app.haRepository.disconnect()
                }
            }
            // Chua dang nhap -> man hinh login M3E moi (feature/auth).
            if (isLoggedIn) {
                M3ERootScreen(ha = app.haRepository)
            } else {
                LoginRoot(graph = graph)
            }
            } // CompositionLocalProvider(LocalDensity fontScale=1f)
        }
    }
}

/**
 * Nhanh chua dang nhap: collect ca ThemeSettings tai la nay (chi compose
 * khi chua login) thay vi o root setContent — da login thi doi seed/font
 * khong con di qua MainActivity nua, M3ERootScreen tu ap theme.
 */
@androidx.compose.runtime.Composable
private fun LoginRoot(graph: HumeGraph) {
    // Theme mot lan o root login (thay cho wrapper long trong LoginScreen).
    val themeFlow = remember(graph) {
        graph.themeStore.settings.distinctUntilChanged()
    }
    val themeSettings by themeFlow.collectAsState(initial = ThemeSettings())
    val appDarkTheme = themeSettings.darkMode ?: isSystemInDarkTheme()
    val seed = runCatching { M3ESeed.valueOf(themeSettings.seedName) }
        .getOrDefault(M3ESeed.Cam)
    // Mau tuy chinh: tach ARGB qua ham chung (audit C-02).
    val customColor = themeSettings.customColor?.let(::colorFromArgb)
    HumeM3ETheme(
        seed = seed,
        darkTheme = appDarkTheme,
        customSeedColor = customColor,
        fontFamily = themeSettings.fontFamily,
    ) {
        LoginScreen()
    }
}
