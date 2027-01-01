package com.smarthome.hume.core.network

import android.util.Log
import com.smarthome.hume.core.model.AuthResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

/**
 * Kiem tra URL + token co noi duoc Home Assistant khong.
 * GET {url}/api/ kem Bearer token -> 200 + {"message":"API running"}.
 *
 * Dung HttpURLConnection thay OkHttp: may that 01/01/2027 OkHttp TCP
 * connect timeout 10s toi HA LAN ca khi bind wifi socketFactory,
 * trong khi Chrome va nc tu shell ket noi binh thuong. Dia chi LAN
 * mo connection qua Network WiFi (Network.openConnection) de di thang
 * WiFi vat ly; remote https dung connection mac dinh.
 */
class HaAuthValidator(
    private val context: android.content.Context? = null,
) {
    private data class HttpResult(val code: Int, val body: String)

    private fun get(url: String, token: String? = null): HttpResult {
        val target = URL(url)
        val wifi = if (LanNetwork.isPrivateHost(url)) {
            LanNetwork.wifiNetwork(context)
        } else {
            null
        }
        Log.i(
            "HaAuth",
            "GET $url via " + if (wifi != null) {
                "HttpURLConnection wifi Network"
            } else {
                "HttpURLConnection default"
            },
        )
        val conn = (wifi?.openConnection(target)
            ?: target.openConnection(Proxy.NO_PROXY)) as HttpURLConnection
        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.requestMethod = "GET"
            conn.setRequestProperty("Accept", "application/json")
            if (!token.isNullOrBlank()) {
                conn.setRequestProperty("Authorization", "Bearer $token")
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            return HttpResult(code, body)
        } finally {
            conn.disconnect()
        }
    }

    suspend fun validate(rawUrl: String, rawToken: String): AuthResult = withContext(Dispatchers.IO) {
        val url = normalizeUrl(rawUrl)
            ?: return@withContext AuthResult.Error("Địa chỉ máy chủ chưa đúng. Ví dụ: http://192.168.1.10:8123")
        val token = rawToken.trim()
        if (token.isEmpty()) {
            return@withContext AuthResult.Error("Hãy dán Long-Lived Access Token của Home Assistant.")
        }
        try {
            Log.i("HaAuth", "validate $url")
            val resp = get("$url/api/", token)
            when {
                resp.code == 200 && isApiRunning(resp.body) -> AuthResult.Success
                resp.code == 401 -> AuthResult.Error("Token không đúng hoặc đã hết hạn. Hãy tạo token mới trong HA.")
                resp.code == 404 -> AuthResult.Error("Địa chỉ này không phải máy chủ Home Assistant.")
                else -> AuthResult.Error("Máy chủ trả về lỗi HTTP ${resp.code}.")
            }
        } catch (e: UnknownHostException) {
            AuthResult.Error("Không tìm thấy máy chủ. Kiểm tra địa chỉ hoặc kết nối mạng.")
        } catch (e: ConnectException) {
            AuthResult.Error("Không kết nối được tới $url. Máy chủ có đang bật không?")
        } catch (e: SocketTimeoutException) {
            Log.w("HaAuth", "timeout $url", e)
            AuthResult.Error("Máy chủ phản hồi quá chậm. Thử lại sau.")
        } catch (e: SSLHandshakeException) {
            AuthResult.Error("Lỗi chứng chỉ bảo mật (HTTPS). Kiểm tra lại địa chỉ https.")
        } catch (e: IllegalArgumentException) {
            AuthResult.Error("Địa chỉ máy chủ chưa đúng định dạng.")
        } catch (e: Exception) {
            AuthResult.Error("Không kết nối được: ${e.message ?: "lỗi không xác định"}")
        }
    }

    private fun isApiRunning(body: String): Boolean = try {
        Json.parseToJsonElement(body)
            .let { it is kotlinx.serialization.json.JsonObject && it["message"]?.toString()?.contains("API running") == true }
    } catch (e: Exception) {
        false
    }

    /**
     * Lay avatar user tu HA: GET /api/auth/current_user -> user id,
     * roi tim person entity co attributes.user_id khop -> attributes.entity_picture.
     * Tra ve URL tuyet doi hoac "" neu khong co.
     */
    suspend fun fetchAvatarUrl(rawUrl: String, rawToken: String): String =
        withContext(Dispatchers.IO) {
            val url = normalizeUrl(rawUrl) ?: return@withContext ""
            val token = rawToken.trim()
            if (token.isEmpty()) return@withContext ""
            try {
                val userResp = get("$url/api/auth/current_user", token)
                if (userResp.code != 200) return@withContext ""
                val obj = Json.parseToJsonElement(userResp.body)
                    as? kotlinx.serialization.json.JsonObject ?: return@withContext ""
                val userId = obj["id"]?.toString()?.trim('"').orEmpty()
                if (userId.isEmpty()) return@withContext ""
                val statesResp = get("$url/api/states", token)
                if (statesResp.code != 200) return@withContext ""
                val arr = Json.parseToJsonElement(statesResp.body)
                    as? kotlinx.serialization.json.JsonArray ?: return@withContext ""
                for (el in arr) {
                    val item = el as? kotlinx.serialization.json.JsonObject ?: continue
                    val eid = item["entity_id"]?.toString()?.trim('"').orEmpty()
                    if (!eid.startsWith("person.")) continue
                    val attrs = item["attributes"]
                        as? kotlinx.serialization.json.JsonObject ?: continue
                    if (attrs["user_id"]?.toString()?.trim('"') != userId) continue
                    val pic = attrs["entity_picture"]?.toString()?.trim('"').orEmpty()
                    if (pic.isBlank()) return@withContext ""
                    return@withContext if (pic.startsWith("http")) pic else "$url$pic"
                }
                ""
            } catch (e: Exception) {
                ""
            }
        }

    companion object {
        /** Chuan hoa URL: them http:// neu thieu scheme, bo dau / thua. */
        fun normalizeUrl(raw: String): String? {
            var u = raw.trim().trimEnd('/')
            if (u.isEmpty()) return null
            if (!u.contains("://")) u = "http://$u"
            return try {
                val parsed = java.net.URI(u)
                if (parsed.host.isNullOrBlank()) null else u
            } catch (e: Exception) {
                null
            }
        }
    }
}
