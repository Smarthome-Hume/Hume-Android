package com.smarthome.hume.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import javax.net.SocketFactory

/**
 * Bind socket theo mang WiFi vat ly cho dia chi LAN.
 *
 * May that 01/01/2027: Chrome vao HA LAN binh thuong nhung OkHttp
 * trong app TCP connect timeout 10s toi cung IP:port. Process app
 * co the bi route qua mang VPN/per-app (WireGuard allowed-apps)
 * trong khi Chrome di thang WiFi; socket mac dinh theo route cua
 * process nen SYN khong toi HA. Gan socketFactory cua Network WiFi
 * (TRANSPORT_WIFI, khong VPN) thi ket noi LAN di thang WiFi bat ke
 * route mac dinh cua process.
 */
object LanNetwork {

    /** Mang WiFi vat ly hien tai, null neu khong co WiFi. */
    fun wifiNetwork(context: Context?): Network? {
        if (context == null) return null
        return runCatching {
            val cm = context.getSystemService(ConnectivityManager::class.java)
                ?: return null
            val wifi = cm.allNetworks.firstOrNull { network ->
                val caps = cm.getNetworkCapabilities(network)
                caps != null &&
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                    !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            }
            if (wifi != null) {
                Log.i("LanNetwork", "wifi network=$wifi")
            } else {
                Log.i("LanNetwork", "no wifi network")
            }
            wifi
        }.getOrNull()
    }

    /** SocketFactory cua mang WiFi hien tai, null neu khong co WiFi. */
    fun wifiSocketFactory(context: Context?): SocketFactory? =
        wifiNetwork(context)?.socketFactory

    /** Host la IP private/loopback/link-local thi coi la LAN. */
    fun isPrivateHost(url: String): Boolean {
        val host = runCatching { java.net.URI(url).host }.getOrNull()
            ?: return false
        if (host.equals("localhost", ignoreCase = true)) return true
        val parts = host.split(".")
        if (parts.size != 4) return false
        val nums = parts.map { it.toIntOrNull() ?: return false }
        return when {
            nums[0] == 10 -> true
            nums[0] == 172 && nums[1] in 16..31 -> true
            nums[0] == 192 && nums[1] == 168 -> true
            nums[0] == 127 -> true
            nums[0] == 169 && nums[1] == 254 -> true
            else -> false
        }
    }
}
