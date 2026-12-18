package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.net.URL
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

data class LocalNetworkInfo(
    val localIp: String,
    val subnetPrefix: String, // e.g. "192.168.1"
    val cidrDisplay: String,  // e.g. "192.168.1.0/24"
    val isWifi: Boolean,
    val interfaceName: String
)

data class LanHostResult(
    val ip: String,
    val hostName: String,
    val latencyMs: Long,
    val isLocalDevice: Boolean,
    val detectionMethod: String
)

enum class PortRiskLevel(val label: String) {
    HIGH("Riesgo Alto"),
    MEDIUM("Riesgo Medio"),
    LOW("Estándar / Seguro")
}

data class CommonTcpPortSpec(
    val port: Int,
    val serviceName: String,
    val riskLevel: PortRiskLevel,
    val defenseAdvice: String
)

data class TcpPortScanResult(
    val port: Int,
    val serviceName: String,
    val isOpen: Boolean,
    val latencyMs: Long,
    val riskLevel: PortRiskLevel,
    val defenseAdvice: String,
    val banner: String? = null
)

data class SecurityHeaderAudit(
    val headerName: String,
    val present: Boolean,
    val rawValue: String?,
    val maxPoints: Int,
    val earnedPoints: Int,
    val recommendation: String
)

data class SslCertificateInfo(
    val subject: String,
    val issuer: String,
    val validFrom: String,
    val validUntil: String,
    val daysRemaining: Long,
    val isExpired: Boolean,
    val cipherSuite: String
)

data class WebSecurityAuditResult(
    val normalizedUrl: String,
    val httpStatusCode: Int,
    val certificate: SslCertificateInfo?,
    val headers: List<SecurityHeaderAudit>,
    val scorePercent: Int,
    val summaryAdvice: String
)

enum class DnsRecordType(val code: String, val explanation: String) {
    A("A", "Asocia el dominio a una dirección IPv4 (ej. 93.184.216.34) para que tu dispositivo sepa a qué servidor conectarse."),
    AAAA("AAAA", "Asocia el dominio a una dirección IPv6 moderna de 128 bits."),
    MX("MX", "Mail Exchange: indica qué servidores reciben los correos electrónicos de ese dominio y su prioridad."),
    TXT("TXT", "Registros de texto usados para seguridad de correo (SPF, DMARC, DKIM) y verificación de propiedad del dominio."),
    NS("NS", "Name Server: identifica los servidores DNS autoritativos que administran la zona del dominio.")
}

data class DnsRecordItem(
    val type: DnsRecordType,
    val name: String,
    val ttlSeconds: Int,
    val data: String
)

data class DnsLookupBundle(
    val domain: String,
    val recordsByType: Map<DnsRecordType, List<DnsRecordItem>>,
    val queriedAt: String
)

enum class RouterRiskRating(val label: String) {
    LOW("Riesgo Bajo"),
    MEDIUM("Riesgo Medio"),
    HIGH("Riesgo Alto"),
    CRITICAL("Riesgo Crítico")
}

data class RouterGatewayAuditResult(
    val gatewayIp: String,
    val adminPanelUrl: String,
    val scannedPorts: List<TcpPortScanResult>,
    val riskRating: RouterRiskRating,
    val riskSummary: String,
    val recommendations: List<String>
)

data class HomeAuditChecklistStep(
    val id: String,
    val phaseNumber: Int,
    val title: String,
    val description: String,
    val targetToolTab: Int, // 0=LAN, 1=Router, 2=Puertos, 3=BlancoLocal, 4=WebSSL, -1=LabModem
    val actionLabel: String
)

object RealNetworkAuditEngine {

    const val SOCKET_CONNECT_TIMEOUT_MS = 300
    private const val BANNER_READ_TIMEOUT_MS = 650
    private const val LAN_PING_TIMEOUT_MS = 260
    private const val LAN_TCP_PROBE_TIMEOUT_MS = 180
    private val LAN_PROBE_PORTS = listOf(80, 443, 445, 53)
    val ROUTER_AUDIT_PORTS = listOf(21, 22, 23, 80, 8080)
    val BANNER_GRAB_PORTS = setOf(21, 22, 23, 25, 80, 110, 443, 8080)
    private val HTTP_BANNER_PORTS = setOf(80, 443, 8080, 8085)

    fun getHomeAuditChecklist(): List<HomeAuditChecklistStep> = listOf(
        HomeAuditChecklistStep(
            id = "home_step_1_inventory",
            phaseNumber = 1,
            title = "1. Inventario de Dispositivos Wi-Fi",
            description = "Escanea tu subred local para identificar cada teléfono, PC, TV y cámara conectados y detectar equipos desconocidos.",
            targetToolTab = 0,
            actionLabel = "Abrir Escáner Wi-Fi"
        ),
        HomeAuditChecklistStep(
            id = "home_step_2_ports",
            phaseNumber = 2,
            title = "2. Puertos del Módem y Equipos",
            description = "Audita la puerta de enlace y tus equipos en busca de puertos riesgosos abiertos (Telnet 23, FTP 21, SMB 445 o paneles 8080).",
            targetToolTab = 1,
            actionLabel = "Auditar Router"
        ),
        HomeAuditChecklistStep(
            id = "home_step_3_wpa_wps",
            phaseNumber = 3,
            title = "3. Seguridad WPA2-AES / WPA3 y Apagar WPS",
            description = "Verifica en tu router real (y practica en el Lab Módem) que el Wi-Fi use WPA2-AES o WPA3 y que WPS esté desactivado.",
            targetToolTab = -1,
            actionLabel = "Practicar en Lab Módem"
        ),
        HomeAuditChecklistStep(
            id = "home_step_4_guest_net",
            phaseNumber = 4,
            title = "4. Red de Invitados y Aislamiento IoT",
            description = "Activa una red Wi-Fi separada con aislamiento AP para visitas, focos y cámaras inteligentes sin acceso a tu laptop.",
            targetToolTab = -1,
            actionLabel = "Ver Aislamiento en Lab"
        ),
        HomeAuditChecklistStep(
            id = "home_step_5_web_ssl",
            phaseNumber = 5,
            title = "5. Auditoría Web y Certificados SSL/TLS",
            description = "Inspecciona un servidor HTTPS real verificando vigencia del certificado SSL y las 5 cabeceras defensivas (HSTS, CSP, etc.).",
            targetToolTab = 4,
            actionLabel = "Abrir Auditor Web/SSL"
        )
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    val commonTcpPorts: List<CommonTcpPortSpec> = listOf(
        CommonTcpPortSpec(21, "FTP", PortRiskLevel.HIGH, "FTP transmite credenciales en texto plano. Reemplázalo por SFTP (puerto 22) o desactívalo si no transfieres archivos."),
        CommonTcpPortSpec(22, "SSH", PortRiskLevel.MEDIUM, "Acceso remoto cifrado. Protege SSH usando llaves criptográficas, deshabilitando login root y aplicando Fail2Ban."),
        CommonTcpPortSpec(23, "Telnet", PortRiskLevel.HIGH, "Telnet carece de cifrado: cualquier equipo en la red puede leer contraseñas. Desactívalo de inmediato y usa SSH."),
        CommonTcpPortSpec(25, "SMTP", PortRiskLevel.MEDIUM, "Servidor de correo saliente. Exige STARTTLS, autenticación y evita configurarlo como Open Relay."),
        CommonTcpPortSpec(53, "DNS", PortRiskLevel.LOW, "Resolución de nombres (habitual en routers). Asegúrate de no exponerlo a Internet (WAN) para evitar amplificación DDoS."),
        CommonTcpPortSpec(80, "HTTP", PortRiskLevel.MEDIUM, "Tráfico web sin cifrar. Redirige todo tráfico hacia HTTPS (443) y activa HSTS si administra credenciales."),
        CommonTcpPortSpec(110, "POP3", PortRiskLevel.HIGH, "Descarga de correo sin cifrado. Migra a POP3S (995) o IMAPS (993) con TLS."),
        CommonTcpPortSpec(135, "MSRPC", PortRiskLevel.HIGH, "Servicio RPC de Windows. Mantenlo estrictamente dentro de la LAN y bloqueado en el firewall perimetral."),
        CommonTcpPortSpec(139, "NetBIOS", PortRiskLevel.HIGH, "Protocolo legado de carpetas compartidas. Deshabilita NetBIOS sobre TCP/IP si no compartes recursos en red."),
        CommonTcpPortSpec(143, "IMAP", PortRiskLevel.HIGH, "Correo sin cifrado obligatorio. Configura STARTTLS o utiliza IMAPS (puerto 993)."),
        CommonTcpPortSpec(443, "HTTPS", PortRiskLevel.LOW, "Servicio web cifrado con TLS. Mantén certificados vigentes, TLS 1.2/1.3 y cabeceras de seguridad activas."),
        CommonTcpPortSpec(445, "SMB", PortRiskLevel.HIGH, "Compartición de archivos Windows/Samba. Bloquea SMB en el firewall externo, desactiva SMBv1 y aplica parches."),
        CommonTcpPortSpec(3306, "MySQL", PortRiskLevel.HIGH, "Base de datos MySQL/MariaDB. Nunca la expongas a toda la red; enlázala solo a 127.0.0.1 o red privada con TLS."),
        CommonTcpPortSpec(3389, "RDP", PortRiskLevel.HIGH, "Escritorio Remoto Windows. Nunca lo abras directo a Internet; protégelo detrás de una VPN y activa NLA + MFA."),
        CommonTcpPortSpec(5432, "PostgreSQL", PortRiskLevel.HIGH, "Base de datos PostgreSQL. Restringe pg_hba.conf a IPs autorizadas y exige autenticación scram-sha-256 + SSL."),
        CommonTcpPortSpec(8080, "HTTP-Alt", PortRiskLevel.MEDIUM, "Panel web alternativo o proxy. Verifica que no sea un panel administrativo expuesto sin contraseña o sin HTTPS.")
    )

    fun detectLocalNetwork(context: Context): LocalNetworkInfo? {
        // 1. Primary path: ConnectivityManager LinkProperties (Android API 24+)
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            val caps = if (activeNetwork != null) cm.getNetworkCapabilities(activeNetwork) else null
            val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val linkProps = if (activeNetwork != null) cm.getLinkProperties(activeNetwork) else null

            val ipv4 = linkProps?.linkAddresses
                ?.mapNotNull { it.address as? Inet4Address }
                ?.firstOrNull { !it.isLoopbackAddress && !it.isLinkLocalAddress }

            if (ipv4 != null) {
                val ipText = ipv4.hostAddress.orEmpty()
                val prefix = extractIpv4Prefix(ipText)
                if (prefix != null) {
                    return LocalNetworkInfo(
                        localIp = ipText,
                        subnetPrefix = prefix,
                        cidrDisplay = "$prefix.0/24",
                        isWifi = isWifi,
                        interfaceName = linkProps.interfaceName ?: if (isWifi) "wlan0" else "lan"
                    )
                }
            }
        } catch (_: Exception) {
            // Fall through to NetworkInterface enumeration
        }

        // 2. Fallback path: NetworkInterface enumeration
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            val candidate = interfaces
                .filter { iface ->
                    try {
                        iface.isUp && !iface.isLoopback
                    } catch (_: Exception) {
                        false
                    }
                }
                .sortedByDescending { it.name.startsWith("wlan", ignoreCase = true) || it.name.startsWith("eth", ignoreCase = true) }
                .firstNotNullOfOrNull { iface ->
                    val ipv4 = iface.inetAddresses.toList()
                        .filterIsInstance<Inet4Address>()
                        .firstOrNull { !it.isLoopbackAddress && !it.isLinkLocalAddress }
                    if (ipv4 != null) iface to ipv4 else null
                }

            candidate?.let { (iface, addr) ->
                val ipText = addr.hostAddress.orEmpty()
                val prefix = extractIpv4Prefix(ipText) ?: return null
                LocalNetworkInfo(
                    localIp = ipText,
                    subnetPrefix = prefix,
                    cidrDisplay = "$prefix.0/24",
                    isWifi = iface.name.startsWith("wlan", ignoreCase = true),
                    interfaceName = iface.name
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    fun detectGatewayIp(context: Context): String? {
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            val linkProps = if (activeNetwork != null) cm.getLinkProperties(activeNetwork) else null
            val routeGateway = linkProps?.routes
                ?.firstOrNull { route ->
                    route.isDefaultRoute && route.gateway is Inet4Address && !(route.gateway as Inet4Address).isAnyLocalAddress
                }
                ?.gateway as? Inet4Address
            val gwIp = routeGateway?.hostAddress
            if (!gwIp.isNullOrBlank() && isValidIpv4(gwIp)) {
                return gwIp
            }
        } catch (_: Exception) {
            // Fall back to subnet prefix heuristic
        }
        val net = detectLocalNetwork(context) ?: return null
        return "${net.subnetPrefix}.1"
    }

    suspend fun auditRouterGateway(gatewayIp: String): RouterGatewayAuditResult = withContext(Dispatchers.IO) {
        val cleanIp = gatewayIp.trim()
        val specs = commonTcpPorts.filter { it.port in ROUTER_AUDIT_PORTS }
        val results = coroutineScope {
            specs.map { spec ->
                async(Dispatchers.IO) {
                    val startNs = System.nanoTime()
                    val isOpen = try {
                        Socket().use { socket ->
                            socket.connect(InetSocketAddress(cleanIp, spec.port), SOCKET_CONNECT_TIMEOUT_MS)
                            true
                        }
                    } catch (_: Exception) {
                        false
                    }
                    val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                    TcpPortScanResult(
                        port = spec.port,
                        serviceName = spec.serviceName,
                        isOpen = isOpen,
                        latencyMs = elapsedMs,
                        riskLevel = spec.riskLevel,
                        defenseAdvice = spec.defenseAdvice
                    )
                }
            }.awaitAll().sortedBy { it.port }
        }
        evaluateRouterGatewayRisk(cleanIp, results)
    }

    fun evaluateRouterGatewayRisk(
        gatewayIp: String,
        scannedPorts: List<TcpPortScanResult>
    ): RouterGatewayAuditResult {
        val openPorts = scannedPorts.filter { it.isOpen }.map { it.port }.toSet()
        val rating = when {
            23 in openPorts || 21 in openPorts -> RouterRiskRating.CRITICAL
            8080 in openPorts || (22 in openPorts && 80 in openPorts) -> RouterRiskRating.HIGH
            80 in openPorts || 22 in openPorts -> RouterRiskRating.MEDIUM
            else -> RouterRiskRating.LOW
        }
        val recs = mutableListOf<String>()
        if (23 in openPorts) {
            recs.add("CRÍTICO: Desactiva Telnet (puerto 23) en el router; transmite contraseñas sin cifrar.")
        }
        if (21 in openPorts) {
            recs.add("CRÍTICO: Desactiva FTP (puerto 21) en el módem si no lo necesitas.")
        }
        if (8080 in openPorts) {
            recs.add("ALTO: Revisa el puerto 8080 y confirma que la administración remota desde Internet (WAN) esté apagada.")
        }
        if (80 in openPorts) {
            recs.add("MEDIO: Panel web HTTP (80) detectado en LAN. Cambia la clave predeterminada del módem (admin/admin) por una frase de 12+ caracteres.")
        }
        if (22 in openPorts) {
            recs.add("MEDIO: SSH (22) activo en el router. Limítalo solo a LAN y cambia la contraseña por defecto.")
        }
        if (recs.isEmpty()) {
            recs.add("No se detectaron puertos inseguros (21, 22, 23, 80, 8080) abiertos en la puerta de enlace. Verifica igualmente WPA3/WPA2-AES y WPS apagado.")
        }

        val summary = when (rating) {
            RouterRiskRating.CRITICAL -> "Se detectaron servicios inseguros en texto plano (Telnet/FTP) en tu módem $gatewayIp."
            RouterRiskRating.HIGH -> "Exposición elevada detectada en $gatewayIp; revisa administración remota y credenciales."
            RouterRiskRating.MEDIUM -> "Panel de administración local detectado en $gatewayIp; asegura una contraseña robusta y desactiva WPS."
            RouterRiskRating.LOW -> "Superficie mínima en puertos auditados de $gatewayIp. Buen estado base."
        }

        return RouterGatewayAuditResult(
            gatewayIp = gatewayIp,
            adminPanelUrl = "http://$gatewayIp",
            scannedPorts = scannedPorts,
            riskRating = rating,
            riskSummary = summary,
            recommendations = recs
        )
    }

    fun extractIpv4Prefix(ip: String): String? {
        val parts = ip.trim().split(".")
        if (parts.size != 4) return null
        val nums = parts.map { it.toIntOrNull() ?: return null }
        if (nums.any { it !in 0..255 }) return null
        return "${nums[0]}.${nums[1]}.${nums[2]}"
    }

    fun isValidIpv4(ip: String): Boolean = extractIpv4Prefix(ip) != null

    suspend fun scanLanSubnet(
        networkInfo: LocalNetworkInfo,
        onProgress: (scannedCount: Int, hostFound: LanHostResult?) -> Unit
    ): List<LanHostResult> = withContext(Dispatchers.IO) {
        val semaphore = Semaphore(32)
        val scannedCounter = AtomicInteger(0)

        val results = coroutineScope {
            (1..254).map { lastOctet ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        ensureActive()
                        val targetIp = "${networkInfo.subnetPrefix}.$lastOctet"
                        val isSelf = targetIp == networkInfo.localIp
                        val hostResult = if (isSelf) {
                            LanHostResult(
                                ip = targetIp,
                                hostName = "Este dispositivo Android",
                                latencyMs = 1L,
                                isLocalDevice = true,
                                detectionMethod = "Interfaz local"
                            )
                        } else {
                            probeSingleHost(targetIp)
                        }
                        val done = scannedCounter.incrementAndGet()
                        onProgress(done, hostResult)
                        hostResult
                    }
                }
            }.awaitAll().filterNotNull()
        }

        results.sortedBy { it.ip.substringAfterLast('.').toIntOrNull() ?: 999 }
    }

    private fun probeSingleHost(ip: String): LanHostResult? {
        val startNs = System.nanoTime()
        try {
            val address = InetAddress.getByName(ip)
            if (address.isReachable(LAN_PING_TIMEOUT_MS)) {
                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                val resolvedName = resolveHostNameSafe(address, ip)
                return LanHostResult(
                    ip = ip,
                    hostName = resolvedName,
                    latencyMs = elapsedMs,
                    isLocalDevice = false,
                    detectionMethod = "ICMP/Reachable"
                )
            }
        } catch (_: Exception) {
            // Continue to fast TCP probes
        }

        // Fast TCP probe on common local ports (80, 443, 445, 53)
        for (port in LAN_PROBE_PORTS) {
            val probeStart = System.nanoTime()
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(ip, port), LAN_TCP_PROBE_TIMEOUT_MS)
                    val elapsedMs = ((System.nanoTime() - probeStart) / 1_000_000L).coerceAtLeast(1L)
                    val resolvedName = try {
                        resolveHostNameSafe(InetAddress.getByName(ip), ip)
                    } catch (_: Exception) {
                        ip
                    }
                    return LanHostResult(
                        ip = ip,
                        hostName = resolvedName,
                        latencyMs = elapsedMs,
                        isLocalDevice = false,
                        detectionMethod = "TCP/$port"
                    )
                }
            } catch (_: Exception) {
                // Closed or timed out
            }
        }
        return null
    }

    private fun resolveHostNameSafe(address: InetAddress, fallbackIp: String): String {
        return try {
            val host = address.canonicalHostName
            if (host.isNullOrBlank() || host == fallbackIp) "Dispositivo LAN" else host
        } catch (_: Exception) {
            "Dispositivo LAN"
        }
    }

    suspend fun scanCommonTcpPorts(
        targetIp: String,
        onProgress: (completedPorts: Int, result: TcpPortScanResult) -> Unit
    ): List<TcpPortScanResult> = withContext(Dispatchers.IO) {
        val cleanIp = targetIp.trim()
        require(cleanIp.isNotEmpty()) { "Introduce una dirección IP o host válido." }

        val semaphore = Semaphore(8)
        val completed = AtomicInteger(0)

        val results = coroutineScope {
            commonTcpPorts.map { spec ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        ensureActive()
                        val startNs = System.nanoTime()
                        var detectedBanner: String? = null
                        val isOpen = try {
                            Socket().use { socket ->
                                socket.connect(InetSocketAddress(cleanIp, spec.port), SOCKET_CONNECT_TIMEOUT_MS)
                                if (spec.port in BANNER_GRAB_PORTS) {
                                    detectedBanner = if (spec.port == 443) {
                                        grabTlsHttpBanner(cleanIp, spec.port)
                                            ?: readBannerFromConnectedSocket(socket, spec.port)
                                    } else {
                                        readBannerFromConnectedSocket(socket, spec.port)
                                    }
                                }
                                true
                            }
                        } catch (_: Exception) {
                            false
                        }
                        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                        val res = TcpPortScanResult(
                            port = spec.port,
                            serviceName = spec.serviceName,
                            isOpen = isOpen,
                            latencyMs = elapsedMs,
                            riskLevel = spec.riskLevel,
                            defenseAdvice = spec.defenseAdvice,
                            banner = detectedBanner
                        )
                        onProgress(completed.incrementAndGet(), res)
                        res
                    }
                }
            }.awaitAll()
        }

        results.sortedWith(compareByDescending<TcpPortScanResult> { it.isOpen }.thenBy { it.port })
    }

    suspend fun grabServiceBanner(targetIp: String, port: Int): String? = withContext(Dispatchers.IO) {
        val cleanIp = targetIp.trim()
        if (cleanIp.isEmpty() || port !in 1..65535) return@withContext null
        try {
            if (port == 443) {
                return@withContext grabTlsHttpBanner(cleanIp, port)
            }
            Socket().use { socket ->
                socket.connect(InetSocketAddress(cleanIp, port), SOCKET_CONNECT_TIMEOUT_MS.coerceAtLeast(500))
                readBannerFromConnectedSocket(socket, port, allowHttpFallback = true)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun grabTlsHttpBanner(targetIp: String, port: Int): String? {
        return try {
            val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
            (factory.createSocket() as SSLSocket).use { sslSocket ->
                sslSocket.connect(InetSocketAddress(targetIp, port), 700)
                sslSocket.soTimeout = BANNER_READ_TIMEOUT_MS
                sslSocket.startHandshake()
                val out = sslSocket.outputStream
                out.write("HEAD / HTTP/1.0\r\n\r\n".toByteArray(Charsets.US_ASCII))
                out.flush()
                val bytes = readSocketSample(sslSocket.inputStream)
                formatBannerBytes(bytes, isHttpPort = true)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readBannerFromConnectedSocket(
        socket: Socket,
        port: Int,
        allowHttpFallback: Boolean = false
    ): String? {
        return try {
            socket.soTimeout = BANNER_READ_TIMEOUT_MS
            val isHttp = port in HTTP_BANNER_PORTS
            if (isHttp) {
                val out = socket.getOutputStream()
                out.write("HEAD / HTTP/1.0\r\n\r\n".toByteArray(Charsets.US_ASCII))
                out.flush()
                val bytes = readSocketSample(socket.getInputStream())
                return formatBannerBytes(bytes, isHttpPort = true)
            }
            var bytes = readSocketSample(socket.getInputStream())
            if (bytes.isEmpty() && allowHttpFallback && port !in setOf(21, 22, 23, 25, 110)) {
                val out = socket.getOutputStream()
                out.write("HEAD / HTTP/1.0\r\n\r\n".toByteArray(Charsets.US_ASCII))
                out.flush()
                bytes = readSocketSample(socket.getInputStream())
                return formatBannerBytes(bytes, isHttpPort = true)
            }
            formatBannerBytes(bytes, isHttpPort = false)
        } catch (_: Exception) {
            null
        }
    }

    private fun readSocketSample(input: java.io.InputStream): ByteArray {
        val buf = ByteArray(1024)
        val total = java.io.ByteArrayOutputStream()
        return try {
            var read = input.read(buf)
            while (read > 0 && total.size() < 1024) {
                total.write(buf, 0, read)
                if (total.size() >= 512 || input.available() <= 0) break
                read = input.read(buf)
            }
            total.toByteArray()
        } catch (_: Exception) {
            total.toByteArray()
        }
    }

    fun formatBannerBytes(rawBytes: ByteArray, isHttpPort: Boolean): String? {
        if (rawBytes.isEmpty()) return null
        val cleaned = buildString {
            for (b in rawBytes) {
                val u = b.toInt() and 0xFF
                when {
                    u == 0x0A || u == 0x0D -> append('\n')
                    u == 0x09 -> append(' ')
                    u in 0x20..0x7E -> append(u.toChar())
                }
            }
        }
        val lines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) {
            // If Telnet sends pure binary negotiation bytes (IAC 0xFF ...)
            val firstBytesHex = rawBytes.take(8).joinToString(" ") { "%02X".format(it) }
            return "Negociación binaria recibida ($firstBytesHex)"
        }
        if (isHttpPort) {
            val statusLine = lines.firstOrNull { it.startsWith("HTTP/", ignoreCase = true) } ?: lines.first()
            val serverHeader = lines.firstOrNull { it.startsWith("Server:", ignoreCase = true) }
            val poweredBy = lines.firstOrNull {
                it.startsWith("X-Powered-By:", ignoreCase = true) ||
                    it.startsWith("X-Lab-Server:", ignoreCase = true)
            }
            return listOfNotNull(statusLine, serverHeader, poweredBy)
                .distinct()
                .joinToString(" | ")
                .take(240)
        }
        return lines.take(2).joinToString(" | ").take(240)
    }

    fun normalizeHttpsUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return ""
        return when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.substring(7)
            else -> "https://$trimmed"
        }
    }

    suspend fun auditWebSecurityAndSsl(rawUrl: String): Result<WebSecurityAuditResult> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizeHttpsUrl(rawUrl)
            require(normalized.isNotBlank()) { "Introduce una URL válida (ej. https://cloudflare.com)." }

            val url = URL(normalized)
            val conn = (url.openConnection() as? HttpsURLConnection)
                ?: error("Solo se pueden auditar conexiones HTTPS con certificado TLS.")

            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.instanceFollowRedirects = true
            conn.requestMethod = "GET"
            conn.setRequestProperty("User-Agent", "CyberLabAI-WebAuditor/1.0")

            try {
                conn.connect()
                val statusCode = conn.responseCode

                val certInfo = try {
                    val leaf = conn.serverCertificates.firstOrNull() as? X509Certificate
                    if (leaf != null) {
                        val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-ES"))
                        val nowMs = System.currentTimeMillis()
                        val remainingDays = (leaf.notAfter.time - nowMs) / (1000L * 60L * 60L * 24L)
                        SslCertificateInfo(
                            subject = extractCnOrDn(leaf.subjectX500Principal.name),
                            issuer = extractCnOrDn(leaf.issuerX500Principal.name),
                            validFrom = fmt.format(leaf.notBefore),
                            validUntil = fmt.format(leaf.notAfter),
                            daysRemaining = remainingDays,
                            isExpired = nowMs > leaf.notAfter.time,
                            cipherSuite = conn.cipherSuite ?: "TLS"
                        )
                    } else null
                } catch (_: Exception) {
                    null
                }

                val headerMap = mutableMapOf<String, String>()
                conn.headerFields.forEach { (key, values) ->
                    if (!key.isNullOrBlank() && !values.isNullOrEmpty()) {
                        headerMap[key.lowercase(Locale.US)] = values.joinToString("; ")
                    }
                }

                evaluateWebHeadersAndScore(
                    normalizedUrl = conn.url?.toString() ?: normalized,
                    statusCode = statusCode,
                    certificate = certInfo,
                    lowerCaseHeaders = headerMap
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    fun evaluateWebHeadersAndScore(
        normalizedUrl: String,
        statusCode: Int,
        certificate: SslCertificateInfo?,
        lowerCaseHeaders: Map<String, String>
    ): WebSecurityAuditResult {
        val specs = listOf(
            Triple(
                "Strict-Transport-Security",
                20,
                "Activa HSTS (ej. max-age=31536000; includeSubDomains) para forzar siempre HTTPS y evitar ataques SSL Strip."
            ),
            Triple(
                "Content-Security-Policy",
                20,
                "Define una política CSP estricta para limitar qué scripts y recursos puede cargar el navegador, mitigando XSS."
            ),
            Triple(
                "X-Frame-Options",
                15,
                "Agrega 'X-Frame-Options: DENY' o 'SAMEORIGIN' (o frame-ancestors en CSP) para impedir ataques Clickjacking."
            ),
            Triple(
                "X-Content-Type-Options",
                15,
                "Configura 'X-Content-Type-Options: nosniff' para evitar que el navegador ejecute archivos con MIME engañoso."
            ),
            Triple(
                "Referrer-Policy",
                10,
                "Configura 'strict-origin-when-cross-origin' para evitar filtrar rutas privadas en el encabezado Referer."
            )
        )

        val audits = specs.map { (name, points, tip) ->
            val value = lowerCaseHeaders[name.lowercase(Locale.US)]?.trim()
            val present = !value.isNullOrEmpty()
            SecurityHeaderAudit(
                headerName = name,
                present = present,
                rawValue = value,
                maxPoints = points,
                earnedPoints = if (present) points else 0,
                recommendation = if (present) "Correctamente configurada en el servidor." else tip
            )
        }

        val sslPoints = when {
            certificate != null && !certificate.isExpired -> 20
            certificate != null -> 5
            else -> 0
        }
        val totalScore = (audits.sumOf { it.earnedPoints } + sslPoints).coerceIn(0, 100)
        val summary = when {
            totalScore >= 85 -> "Excelente postura HTTPS y cabeceras defensivas sólidas."
            totalScore >= 60 -> "Seguridad intermedia: HTTPS activo, pero faltan cabeceras recomendadas contra XSS o Clickjacking."
            else -> "Riesgo elevado en cabeceras web: aplica las recomendaciones listadas para endurecer el servidor."
        }

        return WebSecurityAuditResult(
            normalizedUrl = normalizedUrl,
            httpStatusCode = statusCode,
            certificate = certificate,
            headers = audits,
            scorePercent = totalScore,
            summaryAdvice = summary
        )
    }

    private fun extractCnOrDn(dn: String): String {
        val cnPart = dn.split(",").map { it.trim() }.firstOrNull { it.startsWith("CN=", ignoreCase = true) }
        val orgPart = dn.split(",").map { it.trim() }.firstOrNull { it.startsWith("O=", ignoreCase = true) }
        return when {
            cnPart != null && orgPart != null -> "${cnPart.substring(3)} (${orgPart.substring(2)})"
            cnPart != null -> cnPart.substring(3)
            else -> dn
        }
    }

    fun cleanDomainInput(rawInput: String): String {
        var cleaned = rawInput.trim().lowercase(Locale.US)
        cleaned = cleaned.removePrefix("https://").removePrefix("http://")
        cleaned = cleaned.substringBefore("/").substringBefore(":")
        return cleaned
    }

    suspend fun queryDnsOverHttps(rawDomain: String): Result<DnsLookupBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val domain = cleanDomainInput(rawDomain)
            require(domain.contains(".") && !domain.contains(" ")) {
                "Introduce un dominio válido (ej. cloudflare.com o github.com)."
            }

            val map = coroutineScope {
                DnsRecordType.entries.map { recordType ->
                    async(Dispatchers.IO) {
                        val url = "https://1.1.1.1/dns-query?name=$domain&type=${recordType.code}"
                        val request = Request.Builder()
                            .url(url)
                            .header("Accept", "application/dns-json")
                            .header("User-Agent", "CyberLabAI-DoH/1.0")
                            .build()

                        val records = httpClient.newCall(request).execute().use { response ->
                            if (!response.isSuccessful) {
                                emptyList()
                            } else {
                                val body = response.body?.string().orEmpty()
                                parseDohResponse(recordType, body)
                            }
                        }
                        recordType to records
                    }
                }.awaitAll().toMap()
            }

            val now = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("es-ES")).format(Date())
            DnsLookupBundle(
                domain = domain,
                recordsByType = map,
                queriedAt = now
            )
        }
    }

    fun parseDohResponse(expectedType: DnsRecordType, jsonText: String): List<DnsRecordItem> {
        if (jsonText.isBlank()) return emptyList()
        return try {
            val root = JSONObject(jsonText)
            val answers = root.optJSONArray("Answer") ?: return emptyList()
            buildList {
                for (i in 0 until answers.length()) {
                    val obj = answers.optJSONObject(i) ?: continue
                    val data = obj.optString("data").trim()
                    if (data.isNotEmpty()) {
                        add(
                            DnsRecordItem(
                                type = expectedType,
                                name = obj.optString("name", ""),
                                ttlSeconds = obj.optInt("TTL", 0),
                                data = data
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
