package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WebOwaspPortalFlags(
    val routesHardened: Boolean = false,
    val idorOwnerCheckEnabled: Boolean = false,
    val queriesParameterized: Boolean = false,
    val headersHardened: Boolean = false
)

data class WebPortalHttpResponse(
    val normalizedUrl: String,
    val pathWithQuery: String,
    val statusCode: Int,
    val statusText: String,
    val headers: List<Pair<String, String>>,
    val pageTitle: String,
    val bodyPreview: String,
    val securityNote: String,
    val isRiskDetected: Boolean,
    val suggestedCurlCommand: String,
    val serverLogEntry: String
)

data class WebOwaspBrowserState(
    val currentUrl: String = "http://portal-auditoria.lab/",
    val flags: WebOwaspPortalFlags = WebOwaspPortalFlags(),
    val lastResponse: WebPortalHttpResponse = WebOwaspPortalEngine.requestUrl(
        rawUrl = "http://portal-auditoria.lab/",
        flags = WebOwaspPortalFlags()
    ),
    val serverLogs: List<String> = listOf(
        "[10:00:01] INFO  nginx/portal-auditoria.lab iniciado en entorno aislado (10.10.50.80:80)",
        "[10:00:02] INFO  Sesión demo activa: user_id=102 (Ana Torres · rol=ESTANDAR)"
    )
)

data class WebPortalTerminalOutcome(
    val result: TerminalCommandResult,
    val updatedFlags: WebOwaspPortalFlags,
    val serverLogEntry: String? = null,
    val browserSyncUrl: String? = null
)

data class WebPortalUrlPreset(
    val label: String,
    val url: String
)

/**
 * Isolated educational HTTP & config simulator for http://portal-auditoria.lab (Module 10).
 * Drives both the simulated terminal commands (curl, gobuster, cat, grep, sed) and the
 * interactive mini-browser view so terminal hardening changes update the live HTTP responses.
 */
object WebOwaspPortalEngine {

    private const val BASE_HOST = "http://portal-auditoria.lab"

    fun isWebOwaspLesson(lessonId: String?): Boolean =
        lessonId != null && lessonId.startsWith("m10_")

    fun getInitialUrlForLesson(lessonId: String): String = when (lessonId) {
        "m10_l1" -> "$BASE_HOST/"
        "m10_l2" -> "$BASE_HOST/perfil?user_id=102"
        "m10_l3" -> "$BASE_HOST/buscar?q=manual"
        "m10_l4" -> "$BASE_HOST/login"
        else -> "$BASE_HOST/"
    }

    fun getQuickPresetsForLesson(lessonId: String?): List<WebPortalUrlPreset> = when (lessonId) {
        "m10_l1" -> listOf(
            WebPortalUrlPreset("/", "$BASE_HOST/"),
            WebPortalUrlPreset("/.env", "$BASE_HOST/.env"),
            WebPortalUrlPreset("/admin", "$BASE_HOST/admin"),
            WebPortalUrlPreset("/respaldo", "$BASE_HOST/respaldo")
        )
        "m10_l2" -> listOf(
            WebPortalUrlPreset("?user_id=102 (tuyo)", "$BASE_HOST/perfil?user_id=102"),
            WebPortalUrlPreset("?user_id=101 (ajeno)", "$BASE_HOST/perfil?user_id=101"),
            WebPortalUrlPreset("?user_id=100 (admin)", "$BASE_HOST/perfil?user_id=100")
        )
        "m10_l3" -> listOf(
            WebPortalUrlPreset("?q=manual", "$BASE_HOST/buscar?q=manual"),
            WebPortalUrlPreset("?q=audit'", "$BASE_HOST/buscar?q=audit'"),
            WebPortalUrlPreset("?q=<b>test</b>", "$BASE_HOST/buscar?q=<b>test</b>")
        )
        "m10_l4" -> listOf(
            WebPortalUrlPreset("/login", "$BASE_HOST/login"),
            WebPortalUrlPreset("/", "$BASE_HOST/"),
            WebPortalUrlPreset("/perfil?user_id=102", "$BASE_HOST/perfil?user_id=102")
        )
        else -> listOf(
            WebPortalUrlPreset("/", "$BASE_HOST/"),
            WebPortalUrlPreset("/.env", "$BASE_HOST/.env"),
            WebPortalUrlPreset("/perfil?user_id=101", "$BASE_HOST/perfil?user_id=101"),
            WebPortalUrlPreset("/buscar?q=audit'", "$BASE_HOST/buscar?q=audit'"),
            WebPortalUrlPreset("/login", "$BASE_HOST/login")
        )
    }

    fun isPortalCommand(rawCommand: String): Boolean {
        val lower = rawCommand.trim().lowercase()
        return lower.contains("portal-auditoria.lab") ||
            lower.startsWith("gobuster") ||
            lower.startsWith("dirb") ||
            lower.contains("nginx_portal.conf") ||
            lower.contains("access_control.conf") ||
            lower.contains("db_portal.py") ||
            lower.contains("portal_headers.conf")
    }

    fun requestUrl(
        rawUrl: String,
        flags: WebOwaspPortalFlags,
        sourceTag: String = "BROWSER"
    ): WebPortalHttpResponse {
        val trimmed = rawUrl.trim()
        val normalized = when {
            trimmed.isEmpty() -> "$BASE_HOST/"
            trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("portal-auditoria.lab", ignoreCase = true) -> "http://$trimmed"
            trimmed.startsWith("/") -> "$BASE_HOST$trimmed"
            else -> "$BASE_HOST/$trimmed"
        }

        val afterHost = normalized
            .removePrefix("http://")
            .removePrefix("https://")
            .substringAfter("/", "")
        val pathWithQuery = "/$afterHost"
        val pathOnly = pathWithQuery.substringBefore("?").lowercase().ifBlank { "/" }
        val queryString = pathWithQuery.substringAfter("?", "")
        val queryParams = parseQueryParams(queryString)
        val ts = nowTimestamp()

        val baseHeaders = buildResponseHeaders(flags, includeSessionCookie = pathOnly == "/login" || pathOnly == "/perfil")

        return when (pathOnly) {
            "/", "/index.html" -> {
                val headersNote = if (flags.headersHardened) {
                    "Portal endurecido: HSTS, CSP y X-Frame-Options activos."
                } else {
                    "Aviso OWASP: faltan cabeceras defensivas (HSTS, CSP, X-Frame-Options)."
                }
                WebPortalHttpResponse(
                    normalizedUrl = normalized,
                    pathWithQuery = pathWithQuery,
                    statusCode = 200,
                    statusText = "OK",
                    headers = baseHeaders,
                    pageTitle = "Portal de Auditoría Educativa — Inicio",
                    bodyPreview = "Bienvenido a portal-auditoria.lab (entorno aislado).\nSecciones activas: /login · /perfil?user_id=102 · /buscar?q=manual",
                    securityNote = headersNote,
                    isRiskDetected = !flags.headersHardened,
                    suggestedCurlCommand = "curl -v $BASE_HOST/",
                    serverLogEntry = "[$ts] $sourceTag GET $pathWithQuery -> 200 OK (headers=${if (flags.headersHardened) "HARDENED" else "MISSING_SEC_HEADERS"})"
                )
            }

            "/.env" -> {
                if (flags.routesHardened) {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 403,
                        statusText = "Forbidden",
                        headers = baseHeaders,
                        pageTitle = "403 Forbidden — Acceso Bloqueado",
                        bodyPreview = "Nginx bloqueó la lectura de archivos ocultos (`location ~ /\\. { deny all; }`).",
                        securityNote = "PROTEGIDO: /.env ya no es accesible desde la web.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -I $BASE_HOST/.env",
                        serverLogEntry = "[$ts] $sourceTag GET /.env -> 403 Forbidden [DENIED by nginx_portal.conf]"
                    )
                } else {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders + ("Content-Type" to "text/plain; charset=utf-8"),
                        pageTitle = "Archivo /.env EXPUESTO (OWASP A05)",
                        bodyPreview = "APP_ENV=lab_simulado\nDB_HOST=127.0.0.1\nDB_USER=portal_readonly\nDB_PASS=LabDemo_RotarClave_2026\nAPP_KEY=base64:DEMO_EXPOSED_KEY",
                        securityNote = "CRÍTICO (OWASP A05): archivo .env legible públicamente. Bloquea archivos ocultos en nginx_portal.conf.",
                        isRiskDetected = true,
                        suggestedCurlCommand = "curl -I $BASE_HOST/.env",
                        serverLogEntry = "[$ts] $sourceTag GET /.env -> 200 OK [ALERTA: archivo de configuración expuesto]"
                    )
                }
            }

            "/admin" -> {
                if (flags.routesHardened) {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 403,
                        statusText = "Forbidden",
                        headers = baseHeaders,
                        pageTitle = "403 Forbidden — Panel Restringido",
                        bodyPreview = "El panel /admin solo permite conexiones desde red interna autorizada y MFA.",
                        securityNote = "PROTEGIDO: /admin restringido en nginx_portal.conf.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -I $BASE_HOST/admin",
                        serverLogEntry = "[$ts] $sourceTag GET /admin -> 403 Forbidden [ACL interna aplicada]"
                    )
                } else {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Panel /admin Sin Restricción de IP",
                        bodyPreview = "Consola de Administración (Demo)\nEstado: expuesto públicamente sin restricción de red ni MFA.",
                        securityNote = "RIESGO (OWASP A05): /admin accesible sin filtro de red. Endurece nginx_portal.conf.",
                        isRiskDetected = true,
                        suggestedCurlCommand = "curl -I $BASE_HOST/admin",
                        serverLogEntry = "[$ts] $sourceTag GET /admin -> 200 OK [ALERTA: panel administrativo expuesto]"
                    )
                }
            }

            "/respaldo", "/respaldo/" -> {
                if (flags.routesHardened) {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 403,
                        statusText = "Forbidden",
                        headers = baseHeaders,
                        pageTitle = "403 Forbidden — Listado Desactivado",
                        bodyPreview = "autoindex off; activo. El directorio /respaldo ya no lista ni entrega archivos.",
                        securityNote = "PROTEGIDO: listado de directorios desactivado.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -I $BASE_HOST/respaldo",
                        serverLogEntry = "[$ts] $sourceTag GET /respaldo -> 403 Forbidden [autoindex off]"
                    )
                } else {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Index of /respaldo (autoindex ON)",
                        bodyPreview = "Listado abierto de carpeta:\n- portal_2026_demo.sql (42 KB)\n- config_anterior.bak (3 KB)",
                        securityNote = "RIESGO (OWASP A05): listado de directorio activo (autoindex on). Desactívalo en nginx_portal.conf.",
                        isRiskDetected = true,
                        suggestedCurlCommand = "curl -I $BASE_HOST/respaldo",
                        serverLogEntry = "[$ts] $sourceTag GET /respaldo -> 200 OK [ALERTA: autoindex exponiendo respaldos]"
                    )
                }
            }

            "/perfil" -> {
                val requestedId = queryParams["user_id"]?.trim().orEmpty().ifBlank { "102" }
                if (requestedId == "102") {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Perfil de Usuario #102 (Tu Sesión)",
                        bodyPreview = "{\n  \"user_id\": 102,\n  \"nombre\": \"Ana Torres\",\n  \"rol\": \"ESTANDAR\",\n  \"correo\": \"ana.torres@portal-auditoria.lab\"\n}",
                        securityNote = "Acceso legítimo: session.user_id (102) coincide con el parámetro solicitado.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -i $BASE_HOST/perfil?user_id=102",
                        serverLogEntry = "[$ts] $sourceTag GET /perfil?user_id=102 (session=102) -> 200 OK [PROPIETARIO VÁLIDO]"
                    )
                } else if (flags.idorOwnerCheckEnabled) {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 403,
                        statusText = "Forbidden",
                        headers = baseHeaders,
                        pageTitle = "403 Forbidden — Acceso Denegado",
                        bodyPreview = "{\n  \"error\": \"Acceso denegado\",\n  \"detalle\": \"La sesión activa (102) no está autorizada para consultar user_id=$requestedId\"\n}",
                        securityNote = "PROTEGIDO (OWASP A01): ENFORCE_OWNER_CHECK=true bloqueó la consulta de otro usuario.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -i $BASE_HOST/perfil?user_id=$requestedId",
                        serverLogEntry = "[$ts] $sourceTag GET /perfil?user_id=$requestedId (session=102) -> 403 Forbidden [IDOR BLOQUEADO]"
                    )
                } else {
                    val (name, role, email) = when (requestedId) {
                        "101" -> Triple("Carlos Méndez", "AUDITOR_INTERNO", "carlos.mendez@portal-auditoria.lab")
                        "100" -> Triple("Laura Vega", "ADMIN_SISTEMA", "laura.vega@portal-auditoria.lab")
                        else -> Triple("Usuario Demo #$requestedId", "ESTANDAR", "user$requestedId@portal-auditoria.lab")
                    }
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Perfil Expuesto #$requestedId (IDOR Detectado)",
                        bodyPreview = "{\n  \"user_id\": $requestedId,\n  \"nombre\": \"$name\",\n  \"rol\": \"$role\",\n  \"correo\": \"$email\",\n  \"aviso\": \"Devuelto sin validar que session.user_id == $requestedId\"\n}",
                        securityNote = "CRÍTICO (OWASP A01 - IDOR): la sesión 102 leyó el perfil $requestedId. Activa ENFORCE_OWNER_CHECK=true en access_control.conf.",
                        isRiskDetected = true,
                        suggestedCurlCommand = "curl -i $BASE_HOST/perfil?user_id=$requestedId",
                        serverLogEntry = "[$ts] $sourceTag GET /perfil?user_id=$requestedId (session=102) -> 200 OK [ALERTA IDOR: propietario distinto]"
                    )
                }
            }

            "/buscar" -> {
                val q = queryParams["q"] ?: ""
                val hasSpecialSql = q.contains("'") || q.contains("\"") || q.contains("--") || q.contains(";")
                val hasHtmlTags = q.contains("<") || q.contains(">")
                if (flags.queriesParameterized) {
                    val escapedQ = q.replace("<", "&lt;").replace(">", "&gt;")
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Buscador Seguro (Consulta Parametrizada)",
                        bodyPreview = "Consulta segura: WHERE titulo LIKE ?  |  Parámetro: \"$escapedQ\"\nResultados: 1 guía encontrada (Guía de Seguridad Web OWASP).",
                        securityNote = "PROTEGIDO (OWASP A03): entrada validada, consulta parametrizada y salida HTML escapada.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -i \"$BASE_HOST/buscar?q=${q.ifBlank { "manual" }}\"",
                        serverLogEntry = "[$ts] $sourceTag GET /buscar?q=$q -> 200 OK [PreparedStatement seguro]"
                    )
                } else if (hasSpecialSql) {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 500,
                        statusText = "Internal Server Error",
                        headers = baseHeaders,
                        pageTitle = "500 Error SQL — Entrada Sin Parametrizar",
                        bodyPreview = "SQLiteError: SQL syntax error near \"$q\"\nConsulta concatenada en db_portal.py:\nSELECT id, titulo FROM guias WHERE titulo LIKE '%$q%'",
                        securityNote = "CRÍTICO (OWASP A03): la comilla rompió la consulta SQL concatenada. Activa PARAMETRIZED=true en db_portal.py.",
                        isRiskDetected = true,
                        suggestedCurlCommand = "curl -i \"$BASE_HOST/buscar?q=audit'\"",
                        serverLogEntry = "[$ts] $sourceTag GET /buscar?q=$q -> 500 SQL syntax error [ALERTA: consulta sin parametrizar]"
                    )
                } else if (hasHtmlTags) {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Búsqueda con Salida Sin Escapar",
                        bodyPreview = "Resultados para: $q  <-- Etiqueta HTML reflejada sin escapar (&lt; / &gt;).\nRecomendación: activar validación y escape en db_portal.py.",
                        securityNote = "RIESGO (OWASP A03): etiquetas HTML reflejadas sin escape de salida.",
                        isRiskDetected = true,
                        suggestedCurlCommand = "curl -i \"$BASE_HOST/buscar?q=audit'\"",
                        serverLogEntry = "[$ts] $sourceTag GET /buscar?q=$q -> 200 OK [ALERTA: salida HTML sin escapar]"
                    )
                } else {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Buscador de Guías Técnicas",
                        bodyPreview = "Resultados para \"${q.ifBlank { "manual" }}\":\n1. Manual de Configuración Segura Nginx\n2. Checklist OWASP Top 10\nPrueba escribir un apóstrofe (ej. ?q=audit') para auditar la validación.",
                        securityNote = "Entrada limpia procesada. Prueba ?q=audit' para auditar si la consulta está parametrizada.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -i \"$BASE_HOST/buscar?q=audit'\"",
                        serverLogEntry = "[$ts] $sourceTag GET /buscar?q=${q.ifBlank { "manual" }} -> 200 OK"
                    )
                }
            }

            "/login" -> {
                if (flags.headersHardened) {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Inicio de Sesión — Cabeceras y Cookies Seguras",
                        bodyPreview = "Portal de acceso protegido:\n• Strict-Transport-Security activo\n• Content-Security-Policy: default-src 'self'\n• X-Frame-Options: DENY\n• Cookie con HttpOnly; Secure; SameSite=Strict",
                        securityNote = "PROTEGIDO: todas las cabeceras HTTP defensivas y banderas de cookie están activas.",
                        isRiskDetected = false,
                        suggestedCurlCommand = "curl -v $BASE_HOST/login",
                        serverLogEntry = "[$ts] $sourceTag GET /login -> 200 OK [HSTS+CSP+XFO+HttpOnly/Secure/SameSite OK]"
                    )
                } else {
                    WebPortalHttpResponse(
                        normalizedUrl = normalized,
                        pathWithQuery = pathWithQuery,
                        statusCode = 200,
                        statusText = "OK",
                        headers = baseHeaders,
                        pageTitle = "Inicio de Sesión — Cabeceras Incompletas",
                        bodyPreview = "Formulario de acceso activo.\nHallazgos detectados:\n- Falta Strict-Transport-Security (HSTS)\n- Falta Content-Security-Policy (CSP)\n- Falta X-Frame-Options\n- Set-Cookie sin HttpOnly, Secure ni SameSite",
                        securityNote = "RIESGO: faltan cabeceras HTTP defensivas y banderas seguras en Set-Cookie. Audita con curl -v y endurece portal_headers.conf.",
                        isRiskDetected = true,
                        suggestedCurlCommand = "curl -v $BASE_HOST/login",
                        serverLogEntry = "[$ts] $sourceTag GET /login -> 200 OK [ALERTA: faltan HSTS/CSP/X-Frame-Options y Cookie flags]"
                    )
                }
            }

            else -> WebPortalHttpResponse(
                normalizedUrl = normalized,
                pathWithQuery = pathWithQuery,
                statusCode = 404,
                statusText = "Not Found",
                headers = baseHeaders,
                pageTitle = "404 Not Found",
                bodyPreview = "La ruta '$pathOnly' no existe en http://portal-auditoria.lab.\nRutas del laboratorio: /, /.env, /admin, /respaldo, /perfil?user_id=102, /buscar?q=manual, /login",
                securityNote = "Ruta inexistente (404 Not Found).",
                isRiskDetected = false,
                suggestedCurlCommand = "curl -I $normalized",
                serverLogEntry = "[$ts] $sourceTag GET $pathWithQuery -> 404 Not Found"
            )
        }
    }

    fun executeTerminalCommand(
        rawCommand: String,
        flags: WebOwaspPortalFlags
    ): WebPortalTerminalOutcome {
        val trimmed = rawCommand.trim()
        val parts = trimmed.split(Regex("\\s+"))
        val effective = if (parts.firstOrNull()?.equals("sudo", ignoreCase = true) == true && parts.size > 1) {
            parts.drop(1)
        } else {
            parts
        }
        val cmd = effective.firstOrNull()?.lowercase().orEmpty()
        val args = effective.drop(1)
        val joined = args.joinToString(" ")
        val ts = nowTimestamp()

        return when (cmd) {
            "gobuster", "dirb" -> {
                val statusText = if (flags.routesHardened) "403 Forbidden [PROTEGIDO]" else "200 OK [EXPUESTO]"
                val out = """
                ===============================================================
                Gobuster v3.6 (Auditoría Autorizada · Entorno Aislado)
                ===============================================================
                [+] Url:       $BASE_HOST
                [+] Wordlist:  common.txt
                ===============================================================
                /index.html           (Status: 200 OK)          [Size: 1842]
                /login                (Status: 200 OK)          [Size: 1290]
                /perfil               (Status: 200 OK)          [Size: 418]
                /buscar               (Status: 200 OK)          [Size: 612]
                /admin                (Status: $statusText)     [Size: 940]
                /.env                 (Status: $statusText)     [Size: 168]
                /respaldo             (Status: $statusText)     [Size: 520]
                ===============================================================
                ${if (flags.routesHardened) "[OK] Todas las rutas sensibles están bloqueadas con 403." else "[HALLAZGO OWASP A05] Verifica /.env con: curl -I $BASE_HOST/.env"}
                """.trimIndent()
                WebPortalTerminalOutcome(
                    result = TerminalCommandResult(out),
                    updatedFlags = flags,
                    serverLogEntry = "[$ts] TERMINAL $cmd scan -> 7 rutas evaluadas (sensibles=${if (flags.routesHardened) "403" else "200"})",
                    browserSyncUrl = "$BASE_HOST/.env"
                )
            }

            "curl" -> {
                val targetToken = args.lastOrNull {
                    it.contains("portal-auditoria.lab", ignoreCase = true)
                }?.trim('"', '\'') ?: "$BASE_HOST/"
                val response = requestUrl(targetToken, flags, sourceTag = "CURL")
                val isHeadOnly = args.any { it == "-I" || it == "--head" }
                val isVerbose = args.any { it == "-v" || it == "--verbose" }

                val formatted = buildString {
                    if (isVerbose) {
                        appendLine("* Conectando a portal-auditoria.lab (10.10.50.80) puerto 80...")
                        appendLine("> GET ${response.pathWithQuery} HTTP/1.1")
                        appendLine("> Host: portal-auditoria.lab")
                        appendLine("> User-Agent: CyberLab-Auditor/1.0")
                        appendLine("> Cookie: session_user=102")
                        appendLine(">")
                        appendLine("< HTTP/1.1 ${response.statusCode} ${response.statusText}")
                        response.headers.forEach { (k, v) -> appendLine("< $k: $v") }
                        if (!flags.headersHardened) {
                            appendLine("* [AUDITORÍA] Faltan: Strict-Transport-Security, Content-Security-Policy, X-Frame-Options")
                            appendLine("* [AUDITORÍA] Cookie sin HttpOnly, Secure ni SameSite")
                        } else {
                            appendLine("* [OK] Cabeceras HSTS, CSP, X-Frame-Options y Cookie segura verificadas")
                        }
                    } else {
                        appendLine("HTTP/1.1 ${response.statusCode} ${response.statusText}")
                        response.headers.forEach { (k, v) -> appendLine("$k: $v") }
                    }
                    if (!isHeadOnly) {
                        appendLine()
                        appendLine(response.bodyPreview)
                    }
                    appendLine()
                    append("[Resumen] ${response.securityNote}")
                }
                WebPortalTerminalOutcome(
                    result = TerminalCommandResult(formatted),
                    updatedFlags = flags,
                    serverLogEntry = response.serverLogEntry,
                    browserSyncUrl = response.normalizedUrl
                )
            }

            "cat", "grep" -> {
                val fileName = args.lastOrNull { !it.startsWith("-") }?.substringAfterLast('/')?.lowercase().orEmpty()
                val content = buildPortalConfigFile(fileName, flags)
                if (content == null) {
                    WebPortalTerminalOutcome(
                        result = TerminalCommandResult("$cmd: archivo '$fileName' no encontrado.", isError = true),
                        updatedFlags = flags
                    )
                } else if (cmd == "grep") {
                    val nonFlags = args.filter { !it.startsWith("-") }
                    val pattern = nonFlags.firstOrNull()?.trim('"', '\'').orEmpty()
                    val numbered = args.any { it.contains("n") }
                    val matches = content.lines().mapIndexedNotNull { idx, line ->
                        if (pattern.isBlank() || line.contains(pattern, ignoreCase = true)) {
                            if (numbered) "${idx + 1}:$line" else line
                        } else {
                            null
                        }
                    }
                    val out = if (matches.isEmpty()) "(Sin coincidencias para '$pattern' en $fileName)" else matches.joinToString("\n")
                    WebPortalTerminalOutcome(
                        result = TerminalCommandResult(out),
                        updatedFlags = flags,
                        serverLogEntry = "[$ts] TERMINAL grep '$pattern' $fileName -> ${matches.size} línea(s)"
                    )
                } else {
                    WebPortalTerminalOutcome(
                        result = TerminalCommandResult(content),
                        updatedFlags = flags,
                        serverLogEntry = "[$ts] TERMINAL cat $fileName (inspección de configuración)"
                    )
                }
            }

            "sed" -> {
                val lowerJoined = joined.lowercase()
                when {
                    lowerJoined.contains("nginx_portal.conf") -> {
                        val updated = flags.copy(routesHardened = true)
                        WebPortalTerminalOutcome(
                            result = TerminalCommandResult(
                                """
                                [OK] nginx_portal.conf actualizado y recargado en portal-auditoria.lab:
                                  autoindex off;
                                  location ~ /\. { deny all; return 403; }
                                  location ^~ /respaldo { deny all; return 403; }
                                  location ^~ /admin { allow 10.10.50.0/24; deny all; return 403; }
                                [VERIFICACIÓN] /.env, /admin y /respaldo ahora responden HTTP 403 Forbidden.
                                """.trimIndent()
                            ),
                            updatedFlags = updated,
                            serverLogEntry = "[$ts] CONFIG nginx_portal.conf recargado -> /.env, /admin, /respaldo = 403 Forbidden",
                            browserSyncUrl = "$BASE_HOST/.env"
                        )
                    }
                    lowerJoined.contains("access_control.conf") -> {
                        val updated = flags.copy(idorOwnerCheckEnabled = true)
                        WebPortalTerminalOutcome(
                            result = TerminalCommandResult(
                                """
                                [OK] access_control.conf actualizado en portal-auditoria.lab:
                                  ENFORCE_OWNER_CHECK=true
                                  ALLOW_ADMIN_ROLE_ONLY=true
                                  AUDIT_LOG_FORBIDDEN=true
                                [VERIFICACIÓN] /perfil?user_id=101 desde sesión 102 ahora devuelve 403 Forbidden.
                                """.trimIndent()
                            ),
                            updatedFlags = updated,
                            serverLogEntry = "[$ts] CONFIG access_control.conf -> ENFORCE_OWNER_CHECK=true (IDOR mitigado)",
                            browserSyncUrl = "$BASE_HOST/perfil?user_id=101"
                        )
                    }
                    lowerJoined.contains("db_portal.py") -> {
                        val updated = flags.copy(queriesParameterized = true)
                        WebPortalTerminalOutcome(
                            result = TerminalCommandResult(
                                """
                                [OK] db_portal.py actualizado con consultas parametrizadas:
                                  PARAMETRIZED=true
                                  OUTPUT_HTML_ESCAPE=true
                                  cursor.execute("SELECT id, titulo FROM guias WHERE titulo LIKE ?", (patron,))
                                [VERIFICACIÓN] /buscar?q=audit' ahora se procesa de forma segura sin errores SQL.
                                """.trimIndent()
                            ),
                            updatedFlags = updated,
                            serverLogEntry = "[$ts] CONFIG db_portal.py -> PARAMETRIZED=true (Prepared Statements activos)",
                            browserSyncUrl = "$BASE_HOST/buscar?q=audit'"
                        )
                    }
                    lowerJoined.contains("portal_headers.conf") -> {
                        val updated = flags.copy(headersHardened = true)
                        WebPortalTerminalOutcome(
                            result = TerminalCommandResult(
                                """
                                [OK] portal_headers.conf endurecido y aplicado en portal-auditoria.lab:
                                  HARDENED_HEADERS=true
                                  Strict-Transport-Security: max-age=31536000; includeSubDomains
                                  Content-Security-Policy: default-src 'self'
                                  X-Frame-Options: DENY
                                  X-Content-Type-Options: nosniff
                                  Set-Cookie: session_id=...; HttpOnly; Secure; SameSite=Strict
                                """.trimIndent()
                            ),
                            updatedFlags = updated,
                            serverLogEntry = "[$ts] CONFIG portal_headers.conf -> HARDENED_HEADERS=true (HSTS/CSP/XFO/Cookies OK)",
                            browserSyncUrl = "$BASE_HOST/login"
                        )
                    }
                    else -> WebPortalTerminalOutcome(
                        result = TerminalCommandResult(
                            "sed: indica uno de los archivos del portal web (nginx_portal.conf, access_control.conf, db_portal.py, portal_headers.conf).",
                            isError = true
                        ),
                        updatedFlags = flags
                    )
                }
            }

            else -> WebPortalTerminalOutcome(
                result = TerminalCommandResult(
                    "Comando web no reconocido para portal-auditoria.lab. Prueba: gobuster, curl -I, curl -v, cat, grep o sed.",
                    isError = true
                ),
                updatedFlags = flags
            )
        }
    }

    private fun buildPortalConfigFile(fileName: String, flags: WebOwaspPortalFlags): String? = when (fileName) {
        "nginx_portal.conf" -> """
            # Configuración Nginx · http://portal-auditoria.lab
            server_name portal-auditoria.lab;
            autoindex ${if (flags.routesHardened) "off" else "on"};
            # Bloqueo de archivos ocultos (.env) y respaldos
            ${if (flags.routesHardened) "location ~ /\\. { deny all; return 403; }" else "# PENDIENTE: location ~ /\\. { deny all; return 403; }"}
            ${if (flags.routesHardened) "location ^~ /respaldo { deny all; return 403; }" else "# PENDIENTE: bloquear /respaldo y /admin"}
        """.trimIndent()

        "access_control.conf" -> """
            # Política de Autorización · http://portal-auditoria.lab/perfil
            SESSION_SOURCE=server_signed_cookie
            ENFORCE_OWNER_CHECK=${flags.idorOwnerCheckEnabled}
            DEFAULT_DENY_STATUS=403
            LOG_DENIED_ACCESS=true
        """.trimIndent()

        "db_portal.py" -> """
            # Módulo de búsqueda · http://portal-auditoria.lab/buscar
            PARAMETRIZED=${flags.queriesParameterized}
            OUTPUT_HTML_ESCAPE=${flags.queriesParameterized}
            def buscar_guias(cursor, q):
                if PARAMETRIZED:
                    return cursor.execute("SELECT id, titulo FROM guias WHERE titulo LIKE ?", (f"%{q}%",))
                # Línea vulnerable actual:
                sql = "SELECT id, titulo FROM guias WHERE titulo LIKE '%" + q + "%'"
                return cursor.execute(sql)
        """.trimIndent()

        "portal_headers.conf" -> """
            # Cabeceras HTTP y Cookies · http://portal-auditoria.lab
            HARDENED_HEADERS=${flags.headersHardened}
            Strict-Transport-Security=${if (flags.headersHardened) "max-age=31536000; includeSubDomains" else "DESACTIVADA"}
            Content-Security-Policy=${if (flags.headersHardened) "default-src 'self'" else "DESACTIVADA"}
            X-Frame-Options=${if (flags.headersHardened) "DENY" else "DESACTIVADA"}
            COOKIE_FLAGS=${if (flags.headersHardened) "HttpOnly; Secure; SameSite=Strict" else "NINGUNA (RIESGO)"}
        """.trimIndent()

        else -> null
    }

    private fun buildResponseHeaders(
        flags: WebOwaspPortalFlags,
        includeSessionCookie: Boolean
    ): List<Pair<String, String>> {
        val headers = mutableListOf(
            "Server" to if (flags.headersHardened) "nginx" else "nginx/1.18.0 (Ubuntu)",
            "Content-Type" to "text/html; charset=utf-8"
        )
        if (flags.headersHardened) {
            headers += "Strict-Transport-Security" to "max-age=31536000; includeSubDomains"
            headers += "Content-Security-Policy" to "default-src 'self'"
            headers += "X-Frame-Options" to "DENY"
            headers += "X-Content-Type-Options" to "nosniff"
        }
        if (includeSessionCookie) {
            val cookieValue = if (flags.headersHardened) {
                "portal_sid=lab_9f2a8c; Path=/; HttpOnly; Secure; SameSite=Strict"
            } else {
                "portal_sid=lab_9f2a8c; Path=/"
            }
            headers += "Set-Cookie" to cookieValue
        }
        return headers
    }

    private fun parseQueryParams(query: String): Map<String, String> {
        if (query.isBlank()) return emptyMap()
        return query.split("&").mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) null
            else pair.substring(0, idx).lowercase() to pair.substring(idx + 1)
        }.toMap()
    }

    private fun nowTimestamp(): String =
        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
}
