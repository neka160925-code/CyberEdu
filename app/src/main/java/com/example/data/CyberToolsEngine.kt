package com.example.data

import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.math.log2

data class HashAndEncodingResult(
    val md5: String,
    val sha1: String,
    val sha256: String,
    val base64Encoded: String,
    val hexEncoded: String
)

data class JwtInspectionResult(
    val headerJson: String,
    val payloadJson: String,
    val algorithm: String,
    val hasWeakOrNoSignature: Boolean,
    val findings: List<String>
)

data class PasswordAnalysisResult(
    val entropyBits: Double,
    val strengthLabel: String,
    val estimatedCrackTime: String,
    val checks: List<Pair<String, Boolean>>
)

data class UrlInspectionResult(
    val normalizedHost: String,
    val riskScore: Int,
    val verdict: String,
    val findings: List<Pair<String, Boolean>> // text to isDanger
)

data class PortDictionaryEntry(
    val port: Int,
    val protocol: String,
    val service: String,
    val description: String,
    val riskLevel: String,
    val isHighRisk: Boolean
)

data class SubnetCalculationResult(
    val cidrNotation: String,
    val subnetMask: String,
    val networkAddress: String,
    val broadcastAddress: String,
    val firstHost: String,
    val lastHost: String,
    val usableHosts: Long
)

object CyberToolsEngine {

    private val secureRandom = SecureRandom()

    @OptIn(ExperimentalEncodingApi::class)
    fun computeHashesAndEncodings(input: String): HashAndEncodingResult {
        val bytes = input.toByteArray(Charsets.UTF_8)
        return HashAndEncodingResult(
            md5 = digestHex("MD5", bytes),
            sha1 = digestHex("SHA-1", bytes),
            sha256 = digestHex("SHA-256", bytes),
            base64Encoded = Base64.encode(bytes),
            hexEncoded = bytes.joinToString("") { "%02x".format(it) }
        )
    }

    private fun digestHex(algorithm: String, bytes: ByteArray): String {
        val md = MessageDigest.getInstance(algorithm)
        return md.digest(bytes).joinToString("") { "%02x".format(it) }
    }

    fun caesarCipher(input: String, shift: Int): String {
        val normalizedShift = ((shift % 26) + 26) % 26
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in 'A'..'Z' -> sb.append((((ch - 'A') + normalizedShift) % 26 + 'A'.code).toChar())
                in 'a'..'z' -> sb.append((((ch - 'a') + normalizedShift) % 26 + 'a'.code).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun decodeBase64(encoded: String): Result<String> = runCatching {
        val cleaned = encoded.trim()
        require(cleaned.isNotEmpty()) { "Ingresa texto Base64 para decodificar." }
        val decoded = Base64.decode(cleaned)
        String(decoded, Charsets.UTF_8)
    }

    fun decodeHex(hex: String): Result<String> = runCatching {
        val cleaned = hex.trim().replace(" ", "")
        require(cleaned.isNotEmpty() && cleaned.length % 2 == 0) {
            "El texto Hexadecimal debe tener una cantidad par de caracteres."
        }
        val bytes = ByteArray(cleaned.length / 2) { i ->
            cleaned.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        String(bytes, Charsets.UTF_8)
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun inspectJwtToken(rawToken: String): Result<JwtInspectionResult> = runCatching {
        val parts = rawToken.trim().split(".")
        require(parts.size == 3) { "Un token JWT válido tiene 3 segmentos separados por '.' (Header.Payload.Signature)." }

        fun decodeBase64Url(segment: String): String {
            val standard = segment.replace('-', '+').replace('_', '/')
            val padded = standard + "=".repeat((4 - standard.length % 4) % 4)
            return String(Base64.decode(padded), Charsets.UTF_8)
        }

        val header = decodeBase64Url(parts[0])
        val payload = decodeBase64Url(parts[1])
        val signature = parts[2].trim()

        val algMatch = Regex("\"alg\"\\s*:\\s*\"([^\"]+)\"").find(header)
        val alg = algMatch?.groupValues?.getOrNull(1) ?: "desconocido"

        val findings = mutableListOf<String>()
        var weak = false
        if (alg.equals("none", ignoreCase = true)) {
            weak = true
            findings.add("CRÍTICO: 'alg: none' permite falsificar tokens si el servidor no restringe algoritmos.")
        } else {
            findings.add("Algoritmo declarado en cabecera: $alg (validar siempre en whitelist del servidor).")
        }
        if (signature.isEmpty()) {
            weak = true
            findings.add("CRÍTICO: Token sin firma criptográfica.")
        } else {
            findings.add("Firma presente (${signature.length} chars) · Recuerda que Header y Payload son Base64Url visibles, nunca guardes secretos sin cifrar.")
        }
        if (!payload.contains("\"exp\"")) {
            findings.add("ALERTA: Falta reclamo 'exp' (expiración), el token podría no caducar.")
        }

        JwtInspectionResult(
            headerJson = header,
            payloadJson = payload,
            algorithm = alg,
            hasWeakOrNoSignature = weak,
            findings = findings
        )
    }

    fun analyzePassword(password: String): PasswordAnalysisResult {
        if (password.isEmpty()) {
            return PasswordAnalysisResult(
                entropyBits = 0.0,
                strengthLabel = "Vacía",
                estimatedCrackTime = "0 segundos",
                checks = listOf(
                    "Al menos 12 caracteres" to false,
                    "Mayúsculas (A-Z)" to false,
                    "Minúsculas (a-z)" to false,
                    "Números (0-9)" to false,
                    "Símbolos (!@#...)" to false,
                    "No es clave común de fábrica" to false
                )
            )
        }

        val hasLower = password.any { it.isLowerCase() }
        val hasUpper = password.any { it.isUpperCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }
        val isLong = password.length >= 12
        val commonWeak = setOf("admin", "1234", "123456", "12345678", "password", "qwerty", "root", "wifi123")
        val notCommon = password.lowercase() !in commonWeak && !password.lowercase().contains("admin123")

        var charsetSize = 0
        if (hasLower) charsetSize += 26
        if (hasUpper) charsetSize += 26
        if (hasDigit) charsetSize += 10
        if (hasSymbol) charsetSize += 32
        charsetSize = charsetSize.coerceAtLeast(10)

        val entropy = if (notCommon) password.length * log2(charsetSize.toDouble()) else 8.0

        val strengthLabel = when {
            !notCommon || entropy < 35 -> "Muy Débil"
            entropy < 52 -> "Moderada"
            entropy < 72 -> "Fuerte"
            else -> "Muy Fuerte (Criptográfica)"
        }

        val crackTime = when {
            !notCommon || entropy < 32 -> "Menos de 1 segundo"
            entropy < 45 -> "Unos minutos u horas"
            entropy < 60 -> "Varios meses a años"
            entropy < 78 -> "Siglos"
            else -> "Millones de años"
        }

        return PasswordAnalysisResult(
            entropyBits = entropy,
            strengthLabel = strengthLabel,
            estimatedCrackTime = crackTime,
            checks = listOf(
                "Al menos 12 caracteres (${password.length})" to isLong,
                "Mayúsculas (A-Z)" to hasUpper,
                "Minúsculas (a-z)" to hasLower,
                "Números (0-9)" to hasDigit,
                "Símbolos (!@#...)" to hasSymbol,
                "Evita claves comunes" to notCommon
            )
        )
    }

    fun generateSecurePassword(
        length: Int,
        includeUppercase: Boolean,
        includeDigits: Boolean,
        includeSymbols: Boolean
    ): String {
        val lower = "abcdefghijkmnpqrstuvwxyz"
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val digits = "23456789"
        val symbols = "!@#$%&*_-+="

        val pools = mutableListOf(lower)
        if (includeUppercase) pools.add(upper)
        if (includeDigits) pools.add(digits)
        if (includeSymbols) pools.add(symbols)

        val allChars = pools.joinToString("")
        val result = mutableListOf<Char>()

        pools.forEach { pool ->
            result.add(pool[secureRandom.nextInt(pool.length)])
        }
        while (result.size < length.coerceIn(8, 32)) {
            result.add(allChars[secureRandom.nextInt(allChars.length)])
        }
        result.shuffle(secureRandom)
        return result.joinToString("")
    }

    fun inspectUrl(rawUrl: String): UrlInspectionResult {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return UrlInspectionResult(
                normalizedHost = "-",
                riskScore = 0,
                verdict = "Ingresa una URL",
                findings = emptyList()
            )
        }

        val withScheme = if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val uri = runCatching { URI(withScheme) }.getOrNull()
        val host = uri?.host?.lowercase().orEmpty().ifEmpty {
            withScheme.substringAfter("://").substringBefore("/").substringBefore("?").lowercase()
        }
        val fullLower = trimmed.lowercase()

        val findings = mutableListOf<Pair<String, Boolean>>()
        var risk = 0

        if (withScheme.startsWith("http://", ignoreCase = true)) {
            risk += 25
            findings.add("Usa HTTP sin cifrado (sin TLS/candado)" to true)
        } else {
            findings.add("Protocolo HTTPS cifrado presente" to false)
        }

        if (Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+$").matches(host)) {
            risk += 30
            findings.add("Usa una dirección IP directa en lugar de dominio oficial" to true)
        }

        val shorteners = listOf("bit.ly", "tinyurl.com", "t.co", "cutt.ly", "is.gd", "rb.gy")
        if (shorteners.any { host == it || host.endsWith(".$it") }) {
            risk += 25
            findings.add("Enlace acortado: oculta el destino real" to true)
        }

        val riskyTlds = listOf(".xyz", ".top", ".tk", ".click", ".zip", ".gq", ".ml")
        if (riskyTlds.any { host.endsWith(it) }) {
            risk += 20
            findings.add("Extensión de dominio frecuente en campañas phishing" to true)
        }

        val typos = listOf("banc0", "g00gle", "paypa1", "micr0soft", "amaz0n", "app1e", "netf1ix")
        if (typos.any { host.contains(it) }) {
            risk += 35
            findings.add("Posible typosquatting (sustitución de letras por números)" to true)
        }

        val dotCount = host.count { it == '.' }
        if (dotCount >= 3) {
            risk += 20
            findings.add("Múltiples subdominios ($dotCount puntos) para disfrazar el dominio raíz" to true)
        }

        if ("@" in fullLower) {
            risk += 25
            findings.add("Contiene '@' en la URL (truco para ocultar dominio real)" to true)
        }

        val baitWords = listOf("verificar", "urgente", "suspendid", "firmware.exe", "premio", "clave")
        if (baitWords.any { it in fullLower }) {
            risk += 15
            findings.add("Contiene palabras gancho de urgencia o descarga sospechosa" to true)
        }

        if (findings.none { it.second }) {
            findings.add("No se detectaron patrones clásicos de phishing en la estructura" to false)
        }

        val clampedRisk = risk.coerceIn(0, 100)
        val verdict = when {
            clampedRisk >= 50 -> "Alto Riesgo Phishing"
            clampedRisk >= 20 -> "Precaución / Revisar"
            else -> "Estructura Aparentemente Segura"
        }

        return UrlInspectionResult(
            normalizedHost = host.ifEmpty { "No reconocido" },
            riskScore = clampedRisk,
            verdict = verdict,
            findings = findings
        )
    }

    fun getPortDictionary(): List<PortDictionaryEntry> = listOf(
        PortDictionaryEntry(21, "TCP", "FTP", "Transferencia de archivos sin cifrar. Usa SFTP (22) en su lugar.", "Alto", true),
        PortDictionaryEntry(22, "TCP", "SSH / SFTP", "Acceso remoto y transferencia de archivos cifrados.", "Seguro", false),
        PortDictionaryEntry(23, "TCP", "Telnet", "Consola remota en texto plano; expone contraseñas en la red.", "Crítico", true),
        PortDictionaryEntry(25, "TCP", "SMTP", "Envío de correo entre servidores.", "Medio", false),
        PortDictionaryEntry(53, "UDP/TCP", "DNS", "Traduce nombres de dominio a direcciones IP.", "Esencial", false),
        PortDictionaryEntry(67, "UDP", "DHCP", "Asigna IPs automáticas en tu red doméstica.", "Esencial", false),
        PortDictionaryEntry(80, "TCP", "HTTP", "Web sin cifrar. Evita enviar claves por este puerto.", "Medio", true),
        PortDictionaryEntry(443, "TCP", "HTTPS", "Tráfico web cifrado mediante TLS.", "Seguro", false),
        PortDictionaryEntry(445, "TCP", "SMB", "Carpetas compartidas Windows; nunca debe exponerse a Internet.", "Alto", true),
        PortDictionaryEntry(554, "TCP", "RTSP", "Transmisión de video en cámaras IP locales.", "Medio", false),
        PortDictionaryEntry(3306, "TCP", "MySQL", "Base de datos relacional; mantener solo en red interna.", "Alto", true),
        PortDictionaryEntry(3389, "TCP", "RDP", "Escritorio remoto Windows; blanco frecuente de fuerza bruta.", "Alto", true),
        PortDictionaryEntry(4444, "TCP", "Listener genérico", "Puerto típico en pruebas de laboratorio o conexiones no autorizadas.", "Crítico", true),
        PortDictionaryEntry(8080, "TCP", "HTTP-Alt / WAN Admin", "Usado en paneles alternativos o gestión remota de routers.", "Alto", true)
    )

    fun calculateSubnet(cidrInput: String): Result<SubnetCalculationResult> = runCatching {
        val parts = cidrInput.trim().split("/")
        require(parts.size == 2) { "Usa formato IP/CIDR, por ejemplo 192.168.1.0/24" }

        val octets = parts[0].split(".")
        require(octets.size == 4) { "La IP debe tener 4 números separados por puntos." }
        val ipInt = octets.fold(0L) { acc, s ->
            val v = s.toIntOrNull() ?: error("Octeto inválido: $s")
            require(v in 0..255) { "Cada octeto debe estar entre 0 y 255." }
            (acc shl 8) or v.toLong()
        }

        val prefix = parts[1].toIntOrNull() ?: error("Prefijo CIDR inválido.")
        require(prefix in 8..30) { "Usa un prefijo entre /8 y /30 para cálculo práctico." }

        val mask = (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        val network = ipInt and mask
        val broadcast = network or (mask.inv() and 0xFFFFFFFFL)
        val firstHost = network + 1
        val lastHost = broadcast - 1
        val usableHosts = (broadcast - network - 1).coerceAtLeast(0)

        SubnetCalculationResult(
            cidrNotation = "${longToIp(network)}/$prefix",
            subnetMask = longToIp(mask),
            networkAddress = longToIp(network),
            broadcastAddress = longToIp(broadcast),
            firstHost = longToIp(firstHost),
            lastHost = longToIp(lastHost),
            usableHosts = usableHosts
        )
    }

    private fun longToIp(value: Long): String = listOf(
        (value shr 24) and 0xFF,
        (value shr 16) and 0xFF,
        (value shr 8) and 0xFF,
        value and 0xFF
    ).joinToString(".")
}
