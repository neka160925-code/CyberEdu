package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class WifiLiveDetails(
    val isConnectedWifi: Boolean,
    val ssid: String,
    val bssid: String,
    val requiresLocationPermission: Boolean,
    val frequencyGhz: String,
    val rssiDbm: Int?,
    val signalQualityLabel: String,
    val linkSpeedMbps: Int?,
    val localIp: String,
    val gatewayIp: String,
    val dnsServers: List<String>,
    val subnetCidr: String,
    val refreshedAt: String
)

data class WakeOnLanResult(
    val normalizedMac: String,
    val broadcastIp: String,
    val udpPort: Int,
    val packetHexPreview: String,
    val sentAt: String
)

data class CustomHttpRequestSpec(
    val method: String = "GET",
    val url: String = "http://127.0.0.1:8085/",
    val userAgent: String = "CyberLabAI-HttpTester/1.0",
    val authorization: String = "",
    val cookie: String = "",
    val body: String = ""
)

data class CustomHttpResponseResult(
    val method: String,
    val finalUrl: String,
    val statusCode: Int,
    val statusMessage: String,
    val elapsedMs: Long,
    val responseHeaders: List<Pair<String, String>>,
    val rawBody: String,
    val bodyTruncated: Boolean
)

data class PwnedPasswordCheckResult(
    val sha1HexUpper: String,
    val prefix5: String,
    val suffix35: String,
    val isPwned: Boolean,
    val breachCount: Long,
    val checkedAt: String
)

object FieldSwissKnifeEngine {

    private const val MAX_RAW_BODY_CHARS = 16_384

    private val apiTesterClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .followRedirects(false)
            .build()
    }

    private val hibpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    @Suppress("DEPRECATION")
    fun inspectCurrentWifi(context: Context): WifiLiveDetails {
        val now = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-ES")).format(Date())
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = if (activeNetwork != null) cm.getNetworkCapabilities(activeNetwork) else null
        val linkProps = if (activeNetwork != null) cm.getLinkProperties(activeNetwork) else null
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        val ipv4LinkAddr = linkProps?.linkAddresses
            ?.firstOrNull { addr ->
                val ip = addr.address as? Inet4Address ?: return@firstOrNull false
                !ip.isLoopbackAddress && !ip.isLinkLocalAddress
            }
        val detectedNet = RealNetworkAuditEngine.detectLocalNetwork(context)
        val localIp = (ipv4LinkAddr?.address as? Inet4Address)?.hostAddress
            ?: detectedNet?.localIp
            ?: "Sin IP local"
        val prefixLen = ipv4LinkAddr?.prefixLength?.takeIf { it in 8..30 } ?: 24
        val subnetCidr = if (localIp != "Sin IP local") {
            CyberToolsEngine.calculateSubnet("$localIp/$prefixLen").getOrNull()?.cidrNotation
                ?: detectedNet?.cidrDisplay
                ?: "$localIp/$prefixLen"
        } else {
            "N/D"
        }

        val gatewayIp = RealNetworkAuditEngine.detectGatewayIp(context) ?: "N/D"
        val dnsServers = linkProps?.dnsServers
            ?.mapNotNull { it.hostAddress?.takeIf(String::isNotBlank) }
            .orEmpty()

        var wifiInfo: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            caps?.transportInfo as? WifiInfo
        } else {
            null
        }
        if (wifiInfo == null) {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            wifiInfo = try {
                wm?.connectionInfo
            } catch (_: Exception) {
                null
            }
        }

        val rawSsid = wifiInfo?.ssid?.trim()?.removePrefix("\"")?.removeSuffix("\"")
        val rawBssid = wifiInfo?.bssid?.trim()
        val ssidRedacted = rawSsid.isNullOrBlank() ||
            rawSsid.equals("<unknown ssid>", ignoreCase = true)
        val bssidRedacted = rawBssid.isNullOrBlank() ||
            rawBssid == "02:00:00:00:00:00"

        val ssidDisplay = when {
            !isWifi -> "Sin conexión Wi-Fi activa"
            !ssidRedacted -> rawSsid!!
            !hasFineLocation -> "Oculto (requiere permiso de ubicación)"
            else -> "No disponible"
        }
        val bssidDisplay = when {
            !isWifi -> "N/D"
            !bssidRedacted -> rawBssid!!.uppercase(Locale.US)
            !hasFineLocation -> "02:00:00:00:00:00 (protegido)"
            else -> "N/D"
        }

        val freqMhz = wifiInfo?.frequency ?: -1
        val freqText = if (isWifi && freqMhz > 0) {
            val ghz = String.format(Locale.US, "%.3f", freqMhz / 1000.0)
            val band = when {
                freqMhz in 2400..2500 -> "2.4 GHz"
                freqMhz in 4900..5900 -> "5 GHz"
                freqMhz >= 5925 -> "6 GHz"
                else -> "Wi-Fi"
            }
            "$ghz GHz (Banda $band)"
        } else {
            "N/D"
        }

        val rssi = wifiInfo?.rssi?.takeIf { isWifi && it in -120..-1 }
        val signalLabel = when {
            rssi == null -> "N/D"
            rssi >= -55 -> "Excelente"
            rssi >= -67 -> "Buena"
            rssi >= -78 -> "Regular"
            else -> "Débil"
        }
        val speed = wifiInfo?.linkSpeed?.takeIf { isWifi && it > 0 }

        return WifiLiveDetails(
            isConnectedWifi = isWifi,
            ssid = ssidDisplay,
            bssid = bssidDisplay,
            requiresLocationPermission = isWifi && !hasFineLocation && (ssidRedacted || bssidRedacted),
            frequencyGhz = freqText,
            rssiDbm = rssi,
            signalQualityLabel = signalLabel,
            linkSpeedMbps = speed,
            localIp = localIp,
            gatewayIp = gatewayIp,
            dnsServers = dnsServers,
            subnetCidr = subnetCidr,
            refreshedAt = now
        )
    }

    fun buildMagicPacket(rawMac: String): Result<Pair<String, ByteArray>> = runCatching {
        val hexOnly = rawMac.trim()
            .replace(":", "")
            .replace("-", "")
            .replace(".", "")
            .uppercase(Locale.US)
        require(hexOnly.length == 12 && hexOnly.all { it in '0'..'9' || it in 'A'..'F' }) {
            "Formato MAC inválido. Usa XX:XX:XX:XX:XX:XX (ej. AA:BB:CC:DD:EE:FF)."
        }

        val macBytes = ByteArray(6) { idx ->
            hexOnly.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
        val normalizedMac = macBytes.joinToString(":") { "%02X".format(it) }

        val packet = ByteArray(6 + 16 * 6)
        for (i in 0 until 6) {
            packet[i] = 0xFF.toByte()
        }
        for (rep in 0 until 16) {
            System.arraycopy(macBytes, 0, packet, 6 + rep * 6, 6)
        }
        normalizedMac to packet
    }

    suspend fun sendWakeOnLanPacket(
        rawMac: String,
        broadcastIp: String = "255.255.255.255",
        port: Int = 9
    ): Result<WakeOnLanResult> = withContext(Dispatchers.IO) {
        runCatching {
            val (normalizedMac, magicBytes) = buildMagicPacket(rawMac).getOrThrow()
            val cleanBroadcast = broadcastIp.trim().ifEmpty { "255.255.255.255" }
            require(RealNetworkAuditEngine.isValidIpv4(cleanBroadcast)) {
                "Introduce una IP de broadcast IPv4 válida (ej. 192.168.1.255 o 255.255.255.255)."
            }
            require(port in 1..65535) { "Puerto UDP inválido." }

            val targetAddr = InetAddress.getByName(cleanBroadcast)
            DatagramSocket().use { socket ->
                socket.broadcast = true
                val datagram = DatagramPacket(magicBytes, magicBytes.size, targetAddr, port)
                socket.send(datagram)
            }

            val hexPreview = magicBytes.take(18).joinToString(" ") { "%02X".format(it) } + " … (${magicBytes.size} bytes)"
            val now = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-ES")).format(Date())
            WakeOnLanResult(
                normalizedMac = normalizedMac,
                broadcastIp = cleanBroadcast,
                udpPort = port,
                packetHexPreview = hexPreview,
                sentAt = now
            )
        }
    }

    suspend fun executeHttpApiRequest(spec: CustomHttpRequestSpec): Result<CustomHttpResponseResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawUrl = spec.url.trim()
                require(rawUrl.isNotEmpty()) { "Introduce una URL válida (ej. http://127.0.0.1:8085/)." }
                val normalizedUrl = if (
                    rawUrl.startsWith("http://", ignoreCase = true) ||
                    rawUrl.startsWith("https://", ignoreCase = true)
                ) {
                    rawUrl
                } else {
                    "https://$rawUrl"
                }

                val method = spec.method.trim().uppercase(Locale.US)
                require(method in setOf("GET", "POST", "OPTIONS")) {
                    "Método no soportado ($method). Usa GET, POST u OPTIONS."
                }

                val builder = Request.Builder().url(normalizedUrl)
                if (spec.userAgent.isNotBlank()) {
                    builder.header("User-Agent", spec.userAgent.trim())
                }
                if (spec.authorization.isNotBlank()) {
                    builder.header("Authorization", spec.authorization.trim())
                }
                if (spec.cookie.isNotBlank()) {
                    builder.header("Cookie", spec.cookie.trim())
                }

                val reqBody = if (method == "POST") {
                    val trimmedBody = spec.body
                    val contentType = when {
                        trimmedBody.trimStart().startsWith("{") || trimmedBody.trimStart().startsWith("[") ->
                            "application/json; charset=utf-8"
                        trimmedBody.contains("=") ->
                            "application/x-www-form-urlencoded; charset=utf-8"
                        else ->
                            "text/plain; charset=utf-8"
                    }
                    trimmedBody.toRequestBody(contentType.toMediaType())
                } else {
                    null
                }
                builder.method(method, reqBody)

                val startNs = System.nanoTime()
                apiTesterClient.newCall(builder.build()).execute().use { response ->
                    val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                    val headersList = response.headers.names().sorted().flatMap { name ->
                        response.headers.values(name).map { value -> name to value }
                    }
                    val fullBody = response.body?.string().orEmpty()
                    val truncated = fullBody.length > MAX_RAW_BODY_CHARS
                    val bodyPreview = if (truncated) fullBody.take(MAX_RAW_BODY_CHARS) else fullBody

                    CustomHttpResponseResult(
                        method = method,
                        finalUrl = response.request.url.toString(),
                        statusCode = response.code,
                        statusMessage = response.message.ifBlank { httpReasonPhrase(response.code) },
                        elapsedMs = elapsedMs,
                        responseHeaders = headersList,
                        rawBody = bodyPreview,
                        bodyTruncated = truncated
                    )
                }
            }
        }

    private fun httpReasonPhrase(code: Int): String = when (code) {
        200 -> "OK"
        201 -> "Created"
        204 -> "No Content"
        301 -> "Moved Permanently"
        302 -> "Found"
        400 -> "Bad Request"
        401 -> "Unauthorized"
        403 -> "Forbidden"
        404 -> "Not Found"
        405 -> "Method Not Allowed"
        500 -> "Internal Server Error"
        else -> "HTTP $code"
    }

    fun computeSha1Upper(input: String): String {
        val digest = MessageDigest.getInstance("SHA-1")
            .digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02X".format(it) }
    }

    fun parsePwnedRangeResponse(suffix35Upper: String, responseBody: String): Long {
        if (suffix35Upper.length != 35 || responseBody.isBlank()) return 0L
        val target = suffix35Upper.uppercase(Locale.US)
        for (line in responseBody.lineSequence()) {
            val idx = line.indexOf(':')
            if (idx <= 0) continue
            val hashSuffix = line.substring(0, idx).trim().uppercase(Locale.US)
            if (hashSuffix == target) {
                return line.substring(idx + 1).trim().toLongOrNull() ?: 1L
            }
        }
        return 0L
    }

    suspend fun checkPasswordPwnedKAnonymity(password: String): Result<PwnedPasswordCheckResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(password.isNotEmpty()) { "Introduce una contraseña de prueba para verificar." }
                val sha1Upper = computeSha1Upper(password)
                val prefix5 = sha1Upper.substring(0, 5)
                val suffix35 = sha1Upper.substring(5)

                val request = Request.Builder()
                    .url("https://api.pwnedpasswords.com/range/$prefix5")
                    .header("Add-Padding", "true")
                    .header("User-Agent", "CyberLabAI-kAnonymity/1.0")
                    .get()
                    .build()

                val count = hibpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("Error HTTP ${response.code} al consultar api.pwnedpasswords.com")
                    }
                    val body = response.body?.string().orEmpty()
                    parsePwnedRangeResponse(suffix35, body)
                }

                val now = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-ES")).format(Date())
                PwnedPasswordCheckResult(
                    sha1HexUpper = sha1Upper,
                    prefix5 = prefix5,
                    suffix35 = suffix35,
                    isPwned = count > 0L,
                    breachCount = count,
                    checkedAt = now
                )
            }
        }
}
