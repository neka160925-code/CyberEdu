package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

data class LocalHttpResponse(
    val statusCode: Int,
    val path: String,
    val rawHtml: String,
    val executedSqlOrAction: String,
    val detectedAlert: String?,
    val capturedChallengeId: String?,
    val flagFound: String?,
    val patchedCodeComparison: String?
)

data class LocalServerChallenge(
    val id: String,
    val number: Int,
    val title: String,
    val endpoint: String,
    val objective: String,
    val samplePayload: String,
    val vulnerableCode: String,
    val patchedCode: String
)

/**
 * Lightweight native Kotlin HTTP server bound STRICTLY to loopback (127.0.0.1:8085)
 * for safe local hands-on web security auditing (SQLi, Reflected XSS, Weak Admin Password).
 */
class LocalVulnerableHttpServer(
    val port: Int = DEFAULT_PORT,
    private val onRequestLogged: (String) -> Unit = {}
) {
    companion object {
        const val DEFAULT_PORT = 8085
        const val LOOPBACK_HOST = "127.0.0.1"

        const val CHALLENGE_SQLI = "local_sqli"
        const val CHALLENGE_XSS = "local_xss"
        const val CHALLENGE_ADMIN = "local_admin"
        const val CHALLENGE_FUZZER = "local_fuzz"

        const val FLAG_SQLI = "FLAG{local_8085_sqli_auditado}"
        const val FLAG_XSS = "FLAG{local_8085_xss_reflejado}"
        const val FLAG_ADMIN = "FLAG{local_8085_admin_clave_debil}"
        const val FLAG_FUZZER = "FLAG{local_8085_env_expuesto}"

        val controlledWeakWordlist = listOf("123456", "password", "root", "qwerty", "admin123", "cyber2026")

        fun getChallenges(): List<LocalServerChallenge> = listOf(
            LocalServerChallenge(
                id = CHALLENGE_SQLI,
                number = 1,
                title = "Login Vulnerable a Inyección SQL",
                endpoint = "/login",
                objective = "Envía una inyección clásica (' OR '1'='1) en el campo usuario hacia http://127.0.0.1:8085/login para comprobar cómo la concatenación SQL omite la contraseña.",
                samplePayload = "admin' OR '1'='1",
                vulnerableCode = """// ❌ SERVIDOR VULNERABLE (Concatenación directa)
val sql = "SELECT * FROM users WHERE user = '${'$'}user' AND pass = '${'$'}pass'"
val row = db.rawQuery(sql)""",
                patchedCode = """// ✅ SERVIDOR PARCHADO (Consulta parametrizada + Argon2)
val stmt = db.prepareStatement("SELECT id, hash FROM users WHERE user = ?")
stmt.setString(1, user)
val ok = argon2.verify(row.hash, pass)"""
            ),
            LocalServerChallenge(
                id = CHALLENGE_XSS,
                number = 2,
                title = "Buscador Vulnerable a XSS Reflejado",
                endpoint = "/search",
                objective = "Prueba un payload con etiqueta <script> en http://127.0.0.1:8085/search?q=... y observa cómo el servidor devuelve HTML sin escapar.",
                samplePayload = "<script>alert('XSS')</script>",
                vulnerableCode = """// ❌ SERVIDOR VULNERABLE (HTML sin escapar)
val html = "<p>Resultados para: " + queryParam + "</p>"
sendHtml(html)""",
                patchedCode = """// ✅ SERVIDOR PARCHADO (Escapado HTML + Cabecera CSP)
val safeQuery = HtmlEscaper.escape(queryParam)
response.setHeader("Content-Security-Policy", "default-src 'self'")
sendHtml("<p>Resultados para: ${'$'}safeQuery</p>")"""
            ),
            LocalServerChallenge(
                id = CHALLENGE_ADMIN,
                number = 3,
                title = "Panel Admin con Contraseña Débil",
                endpoint = "/admin",
                objective = "Ejecuta una auditoría controlada de diccionario contra http://127.0.0.1:8085/admin (usuario 'admin') para detectar la contraseña débil sin bloqueo de intentos.",
                samplePayload = "admin123",
                vulnerableCode = """// ❌ SERVIDOR VULNERABLE (Sin límite de intentos + clave débil)
if (user == "admin" && pass == "admin123") {
    return grantAdminPanel()
}""",
                patchedCode = """// ✅ SERVIDOR PARCHADO (Rate-Limit + Clave fuerte + MFA)
if (rateLimiter.isBlocked(clientIp)) return http429TooManyRequests()
val valid = passwordHasher.verifyStrongHash(pass) && verifyTotp(code)
if (!valid) rateLimiter.recordFailure(clientIp)"""
            ),
            LocalServerChallenge(
                id = CHALLENGE_FUZZER,
                number = 4,
                title = "Fuzzer de Rutas Ocultas (/robots.txt, /.env)",
                endpoint = "/.env",
                objective = "Enumera rutas sensibles en http://127.0.0.1:8085 (/robots.txt, /.env, /admin) para detectar archivos de configuración expuestos por error.",
                samplePayload = "/.env",
                vulnerableCode = """// ❌ SERVIDOR VULNERABLE (Sirve archivos ocultos sin filtro)
server.staticRoot("/var/www/html") // expone .env, .git, backups""",
                patchedCode = """// ✅ SERVIDOR PARCHADO (Bloquear dot-files en Nginx/Apache)
location ~ /\.(?!well-known) { deny all; return 404; }
// Nunca guardes archivos .env dentro del DocumentRoot público."""
            )
        )
    }

    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null
    private val running = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val isRunning: Boolean
        get() = running.get() && serverSocket?.isClosed == false

    val actualPort: Int
        get() = serverSocket?.localPort ?: port

    val baseUrl: String
        get() = "http://$LOOPBACK_HOST:$actualPort"

    fun start(): Result<Int> = runCatching {
        if (isRunning) return@runCatching actualPort
        val bindAddress = InetAddress.getByName(LOOPBACK_HOST)
        val socket = ServerSocket(port, 16, bindAddress)
        serverSocket = socket
        running.set(true)
        log("Servidor loopback iniciado en http://$LOOPBACK_HOST:${socket.localPort}")

        acceptJob = scope.launch {
            while (isActive && running.get()) {
                try {
                    val client = socket.accept()
                    launch { handleClient(client) }
                } catch (_: Exception) {
                    if (!running.get()) break
                }
            }
        }
        socket.localPort
    }

    fun stop() {
        running.set(false)
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }
        serverSocket = null
        acceptJob?.cancel()
        acceptJob = null
        log("Servidor loopback detenido.")
    }

    private fun log(entry: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        onRequestLogged("[$ts] $entry")
    }

    private fun handleClient(client: Socket) {
        client.use { sock ->
            sock.soTimeout = 3000
            val reader = BufferedReader(InputStreamReader(sock.getInputStream(), Charsets.UTF_8))
            val requestLine = reader.readLine() ?: return
            val parts = requestLine.split(" ")
            val method = parts.getOrNull(0)?.uppercase(Locale.US) ?: "GET"
            val fullPath = parts.getOrNull(1) ?: "/"

            var contentLength = 0
            val receivedHeaders = mutableMapOf<String, String>()
            while (true) {
                val header = reader.readLine() ?: break
                if (header.isEmpty()) break
                val colon = header.indexOf(':')
                if (colon > 0) {
                    val hName = header.substring(0, colon).trim()
                    val hVal = header.substring(colon + 1).trim()
                    receivedHeaders[hName.lowercase(Locale.US)] = hVal
                }
                if (header.startsWith("Content-Length:", ignoreCase = true)) {
                    contentLength = header.substringAfter(":").trim().toIntOrNull() ?: 0
                }
            }

            val body = if (contentLength > 0 && contentLength <= 8192) {
                val buf = CharArray(contentLength)
                var readTotal = 0
                while (readTotal < contentLength) {
                    val n = reader.read(buf, readTotal, contentLength - readTotal)
                    if (n <= 0) break
                    readTotal += n
                }
                String(buf, 0, readTotal)
            } else {
                ""
            }

            val effectiveMethod = if (method == "HEAD") "GET" else method
            val (statusLine, htmlBody) = if (method == "OPTIONS") {
                "204 No Content" to ""
            } else {
                routeRequest(effectiveMethod, fullPath, body)
            }
            log("$method $fullPath -> $statusLine")

            val bodyBytes = htmlBody.toByteArray(Charsets.UTF_8)
            val responseHeader = buildString {
                append("HTTP/1.1 $statusLine\r\n")
                append("Server: CyberLab-Loopback-HTTP/1.0\r\n")
                append("Content-Type: text/html; charset=UTF-8\r\n")
                append("Content-Length: ${bodyBytes.size}\r\n")
                append("Allow: GET, POST, HEAD, OPTIONS\r\n")
                append("Access-Control-Allow-Methods: GET, POST, HEAD, OPTIONS\r\n")
                append("X-Lab-Server: CyberLab-Loopback-Sandbox\r\n")
                receivedHeaders["user-agent"]?.let { ua ->
                    append("X-Received-User-Agent: ${ua.take(80)}\r\n")
                }
                if (receivedHeaders.containsKey("authorization")) {
                    append("X-Auth-Header-Detected: true\r\n")
                }
                if (receivedHeaders.containsKey("cookie")) {
                    append("X-Cookie-Header-Detected: true\r\n")
                }
                append("Connection: close\r\n\r\n")
            }
            val out = sock.getOutputStream()
            out.write(responseHeader.toByteArray(Charsets.UTF_8))
            if (method != "HEAD" && bodyBytes.isNotEmpty()) {
                out.write(bodyBytes)
            }
            out.flush()
        }
    }

    private fun routeRequest(method: String, fullPath: String, body: String): Pair<String, String> {
        val path = fullPath.substringBefore("?")
        val queryString = fullPath.substringAfter("?", "")
        val params = parseFormParams(if (method == "POST") body else queryString)

        return when (path) {
            "/" -> "200 OK" to """
                <html><body>
                <h1>Blanco Web Local (127.0.0.1:$actualPort)</h1>
                <p>Servidor HTTP educativo activo en loopback. Endpoints: /login (SQLi), /search (XSS), /admin (Clave débil), /robots.txt, /.env.</p>
                </body></html>
            """.trimIndent()

            "/login" -> {
                val user = params["user"].orEmpty()
                val pass = params["pass"].orEmpty()
                val sql = "SELECT * FROM users WHERE user = '$user' AND pass = '$pass'"
                val lower = user.lowercase(Locale.US)
                val isSqli = lower.contains("' or '1'='1") ||
                    lower.contains("' or 1=1") ||
                    lower.contains("\" or \"1\"=\"1") ||
                    lower.contains("or 1=1--")
                if (isSqli) {
                    "200 OK" to """
                        <html><body>
                        <h2>[ACCESO CONCEDIDO POR SQL INJECTION]</h2>
                        <p>SQL ejecutado: $sql</p>
                        <p>Sesión iniciada como: admin (sin validar contraseña)</p>
                        <p>Bandera: $FLAG_SQLI</p>
                        </body></html>
                    """.trimIndent()
                } else {
                    "401 Unauthorized" to """
                        <html><body>
                        <h2>Credenciales inválidas</h2>
                        <p>SQL ejecutado: $sql</p>
                        <p>Pista: Prueba inyectar una condición siempre verdadera como: admin' OR '1'='1</p>
                        </body></html>
                    """.trimIndent()
                }
            }

            "/search" -> {
                val q = params["q"].orEmpty()
                val lower = q.lowercase(Locale.US)
                val isXss = lower.contains("<script") || lower.contains("onerror=") || lower.contains("onload=")
                if (isXss) {
                    "200 OK" to """
                        <html><body>
                        <h2>[XSS REFLEJADO DETECTADO]</h2>
                        <p>Salida HTML sin sanitizar: $q</p>
                        <p>El navegador habría ejecutado JavaScript inyectado en el origen 127.0.0.1:$actualPort.</p>
                        <p>Bandera: $FLAG_XSS</p>
                        </body></html>
                    """.trimIndent()
                } else {
                    "200 OK" to """
                        <html><body>
                        <h2>Resultados de búsqueda</h2>
                        <p>Buscaste: $q (0 artículos)</p>
                        <p>Pista: Prueba inyectar &lt;script&gt;alert('XSS')&lt;/script&gt;</p>
                        </body></html>
                    """.trimIndent()
                }
            }

            "/admin" -> {
                val user = params["user"].orEmpty()
                val pass = params["pass"].orEmpty()
                if (user.equals("admin", ignoreCase = true) && pass == "admin123") {
                    "200 OK" to """
                        <html><body>
                        <h2>[PANEL ADMIN ABIERTO — CLAVE DÉBIL DETECTADA]</h2>
                        <p>Usuario: admin · Contraseña débil encontrada: admin123 (sin bloqueo por intentos)</p>
                        <p>Bandera: $FLAG_ADMIN</p>
                        </body></html>
                    """.trimIndent()
                } else {
                    "401 Unauthorized" to """
                        <html><body>
                        <h2>Panel Admin: Acceso denegado</h2>
                        <p>Intento fallido para usuario '$user'. El servidor NO aplica rate-limiting.</p>
                        </body></html>
                    """.trimIndent()
                }
            }

            "/robots.txt" -> "200 OK" to """
                <html><body>
                <h2>/robots.txt (Índice de rastreo expuesto)</h2>
                <pre>User-agent: *
Disallow: /admin
Disallow: /.env
Disallow: /backup_db.sql</pre>
                <p>Pista: Los atacantes revisan robots.txt para descubrir rutas administrativas u ocultas. Prueba ahora GET /.env</p>
                </body></html>
            """.trimIndent()

            "/.env" -> "200 OK" to """
                <html><body>
                <h2>[ARCHIVO .ENV EXPUESTO EN DOCUMENT ROOT]</h2>
                <pre>APP_NAME=CyberLabLocalSandbox
APP_ENV=staging
JWT_SECRET=clave_demo_insegura_local
Bandera: $FLAG_FUZZER</pre>
                <p>Riesgo crítico: nunca coloques archivos .env ni .git dentro de carpetas públicas web.</p>
                </body></html>
            """.trimIndent()

            else -> "404 Not Found" to "<html><body><h2>404 Recurso no encontrado: $path</h2></body></html>"
        }
    }

    private fun parseFormParams(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return raw.split("&").mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) return@mapNotNull null
            val k = try { URLDecoder.decode(pair.substring(0, idx), "UTF-8") } catch (_: Exception) { pair.substring(0, idx) }
            val v = try { URLDecoder.decode(pair.substring(idx + 1), "UTF-8") } catch (_: Exception) { pair.substring(idx + 1) }
            k to v
        }.toMap()
    }

    suspend fun sendClientRequest(
        method: String,
        endpoint: String,
        formParams: Map<String, String> = emptyMap()
    ): Result<LocalHttpResponse> = withContext(Dispatchers.IO) {
        runCatching {
            require(isRunning) { "Enciende primero el Blanco Local (127.0.0.1:$port)." }

            val encodedParams = formParams.entries.joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }
            val targetUrl = if (method == "GET" && encodedParams.isNotEmpty()) {
                "$baseUrl$endpoint?$encodedParams"
            } else {
                "$baseUrl$endpoint"
            }

            val conn = (URL(targetUrl).openConnection() as HttpURLConnection)
            conn.requestMethod = method
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            if (method == "POST") {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                conn.outputStream.use { it.write(encodedParams.toByteArray(Charsets.UTF_8)) }
            }

            val code = conn.responseCode
            val stream = if (code in 200..399) conn.inputStream else conn.errorStream
            val html = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            conn.disconnect()

            val challenges = getChallenges()
            val (capturedId, flag, alert, patch) = when {
                html.contains(FLAG_SQLI) -> Quad(
                    CHALLENGE_SQLI,
                    FLAG_SQLI,
                    "Bypass SQLi confirmado en 127.0.0.1:$actualPort/login",
                    challenges.first { it.id == CHALLENGE_SQLI }.patchedCode
                )
                html.contains(FLAG_XSS) -> Quad(
                    CHALLENGE_XSS,
                    FLAG_XSS,
                    "Alerta simulada del navegador: XSS reflejado ejecutado en /search",
                    challenges.first { it.id == CHALLENGE_XSS }.patchedCode
                )
                html.contains(FLAG_ADMIN) -> Quad(
                    CHALLENGE_ADMIN,
                    FLAG_ADMIN,
                    "Contraseña débil 'admin123' descubierta en /admin sin rate-limiting",
                    challenges.first { it.id == CHALLENGE_ADMIN }.patchedCode
                )
                html.contains(FLAG_FUZZER) -> Quad(
                    CHALLENGE_FUZZER,
                    FLAG_FUZZER,
                    "Archivo /.env expuesto detectado mediante fuzzing de rutas",
                    challenges.first { it.id == CHALLENGE_FUZZER }.patchedCode
                )
                else -> Quad(null, null, null, null)
            }

            LocalHttpResponse(
                statusCode = code,
                path = targetUrl,
                rawHtml = html,
                executedSqlOrAction = when (endpoint) {
                    "/login" -> "SQL: SELECT * FROM users WHERE user = '${formParams["user"].orEmpty()}' AND pass = '${formParams["pass"].orEmpty()}'"
                    "/search" -> "GET $targetUrl"
                    "/admin" -> "POST /admin (user=${formParams["user"].orEmpty()})"
                    else -> "$method $targetUrl"
                },
                detectedAlert = alert,
                capturedChallengeId = capturedId,
                flagFound = flag,
                patchedCodeComparison = patch
            )
        }
    }

    private data class Quad(
        val a: String?,
        val b: String?,
        val c: String?,
        val d: String?
    )
}
