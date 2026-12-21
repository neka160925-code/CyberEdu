package com.example.data

import com.example.model.CourseLesson
import com.example.model.CourseModule

enum class CommandTokenRole(val label: String) {
    TOOL("Herramienta"),
    FLAG("Opción / Bandera"),
    TARGET("Objetivo / Ruta"),
    ARGUMENT("Parámetro")
}

data class CommandTokenBlock(
    val token: String,
    val role: CommandTokenRole,
    val explanation: String
)

data class FriendlyCommandDiagnostic(
    val headline: String,
    val explanation: String,
    val suggestedCommand: String,
    val breakdown: List<CommandTokenBlock>
)

enum class RecommendedDestination {
    LEVEL_ZERO,
    LESSON,
    PENTEST_SANDBOX,
    REAL_AUDIT_LAB,
    PYTHON_WORKSHOP,
    CTF_ARENA,
    RED_TEAM_OPS,
    FINAL_EXAM
}

data class NextRecommendedStep(
    val badge: String,
    val title: String,
    val reason: String,
    val ctaLabel: String,
    val destination: RecommendedDestination,
    val lessonId: String? = null,
    val levelNumber: Int
)

data class ProgressiveLevelInfo(
    val level: Int,
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val progress: Float,
    val isUnlocked: Boolean,
    val unlockHint: String
)

object CommandAnatomyEngine {

    private val knownTools: Map<String, String> = mapOf(
        "nmap" to "Escáner de red: descubre dispositivos conectados y qué puertos tienen abiertos.",
        "ping" to "Prueba de conexión: envía pulsos cortos para ver si un equipo responde.",
        "ifconfig" to "Inspector de red: muestra tu dirección IP local, subred y tarjeta Wi-Fi.",
        "ip" to "Herramienta moderna de red en Linux para consultar interfaces, IPs y rutas.",
        "arp" to "Lista los equipos cercanos en tu Wi-Fi con su IP y su dirección física MAC.",
        "ss" to "Muestra qué puertos y conexiones están escuchando activamente en tu equipo.",
        "netstat" to "Lista conexiones de red y puertos abiertos en el sistema local.",
        "curl" to "Cliente web en terminal: descarga páginas o inspecciona cabeceras HTTP sin navegador.",
        "dirb" to "Buscador de rutas web: prueba nombres comunes como /admin o /robots.txt.",
        "gobuster" to "Fuzzer rápido de directorios y archivos ocultos en servidores web.",
        "grep" to "Buscador de texto: filtra únicamente las líneas que contienen una palabra clave.",
        "cat" to "Lector de archivos: muestra en pantalla todo el contenido de un archivo de texto.",
        "ls" to "Lista los archivos y carpetas que existen en el directorio actual.",
        "sudo" to "Ejecuta acciones o consulta permisos de administrador (superusuario).",
        "nslookup" to "Pregunta al servidor DNS qué dirección IP corresponde a un dominio.",
        "dig" to "Consulta registros DNS detallados (A, MX, TXT, NS) de un dominio.",
        "tcpdump" to "Captura y muestra paquetes de red para ver si el tráfico viaja cifrado o en texto plano.",
        "iptables" to "Firewall de Linux: muestra o configura reglas para permitir o bloquear tráfico.",
        "ufw" to "Firewall sencillo de Linux (Uncomplicated Firewall) para permitir o bloquear puertos e IPs.",
        "systemctl" to "Administrador de servicios de Linux: revisa estado, detiene o desactiva servicios.",
        "openssl" to "Herramienta criptográfica para auditar certificados TLS/SSL y claves.",
        "iwlist" to "Herramienta de diagnóstico inalámbrico para revisar cifrado Wi-Fi y estado de WPS.",
        "file" to "Inspecciona los bytes reales (Magic Bytes) para confirmar el formato verdadero de un archivo.",
        "xxd" to "Visor hexadecimal para revisar firmas y encabezados binarios de un archivo.",
        "strings" to "Extrae texto legible oculto dentro de imágenes, documentos o binarios.",
        "adb" to "Android Debug Bridge: audita y cierra la depuración USB local.",
        "fail2ban-client" to "Monitor defensivo que consulta y bloquea IPs con múltiples intentos fallidos.",
        "traceroute" to "Muestra paso a paso los saltos de routers por los que pasa tu tráfico.",
        "sha256sum" to "Calcula la huella digital SHA-256 única de un archivo para verificar integridad.",
        "exiftool" to "Inspecciona metadatos ocultos (como modelo de cámara o GPS) en fotos y archivos.",
        "whoami" to "Muestra con qué nombre de usuario estás conectado actualmente en Linux.",
        "pwd" to "Muestra la ruta completa de la carpeta donde estás ubicado ahora mismo.",
        "chmod" to "Cambia permisos de lectura, escritura o ejecución de un archivo en Linux.",
        "pkg" to "Gestor oficial de paquetes en Termux (Android) para instalar y actualizar herramientas.",
        "apt" to "Gestor de paquetes de Linux/Termux para descargar programas seguros.",
        "termux-setup-storage" to "Comando de Termux que solicita permiso controlado para acceder al almacenamiento compartido.",
        "ssh" to "Conexión remota cifrada hacia otro equipo o servidor Linux.",
        "nginx" to "Servidor web y proxy inverso donde se configuran reglas de bloqueo, autoindex y cabeceras HTTP.",
        "sed" to "Editor de texto en línea de comandos para aplicar parches y endurecer archivos de configuración.",
        "python" to "Ejecuta scripts escritos en lenguaje Python desde la terminal.",
        "python3" to "Ejecuta scripts escritos en Python 3 desde la terminal.",
        "help" to "Muestra la lista completa de comandos disponibles en este laboratorio.",
        "clear" to "Limpia la pantalla de la terminal para trabajar con más orden."
    )

    private val knownFlags: Map<String, String> = mapOf(
        "-sv" to "Detecta qué programa y versión exacta corre en cada puerto abierto.",
        "-sn" to "Solo descubre equipos encendidos sin escanear todos sus puertos.",
        "-a" to "Muestra todas las entradas registradas (por ejemplo, toda la tabla ARP o archivos ocultos).",
        "-l" to "Lista permisos detallados o reglas activas (en sudo -l muestra comandos con privilegios).",
        "-la" to "Lista todos los archivos incluyendo ocultos, permisos y tamaño.",
        "-s" to "Modo silencioso: oculta la barra de progreso y muestra solo la respuesta limpia.",
        "-i" to "Incluye las cabeceras HTTP en la respuesta (con -I envía solo HEAD; en sed edita el archivo).",
        "-v" to "Modo detallado (verbose): muestra cabeceras enviadas (>), recibidas (<) y cookies completas.",
        "-w" to "Indica el archivo de diccionario (wordlist) de rutas comunes a auditar.",
        "-n" to "Muestra el número exacto de línea donde aparece cada coincidencia en el archivo.",
        "-tuln" to "Muestra puertos TCP (-t) y UDP (-u) en escucha (-l) usando números (-n).",
        "-tulnp" to "Lista puertos TCP/UDP en escucha con números y el nombre del programa (-p).",
        "-p" to "Indica qué puerto o rango de puertos específicos quieres revisar.",
        "-x" to "Define el método HTTP a enviar (por ejemplo GET, POST u OPTIONS).",
        "-h" to "Agrega una cabecera personalizada a la solicitud HTTP.",
        "-u" to "Especifica un usuario o URL objetivo.",
        "-y" to "Acepta automáticamente la confirmación para instalar o actualizar sin pausa."
    )

    fun parseCommandAnatomy(command: String): List<CommandTokenBlock> {
        val rawTokens = tokenizePreservingQuotes(command.trim())
        if (rawTokens.isEmpty()) return emptyList()

        val result = mutableListOf<CommandTokenBlock>()
        val tool = rawTokens.first().lowercase()

        rawTokens.forEachIndexed { index, token ->
            val lower = token.lowercase()
            if (index == 0) {
                val explanation = knownTools[lower]
                    ?: "Programa o comando principal que inicia la acción en la terminal."
                result += CommandTokenBlock(
                    token = token,
                    role = CommandTokenRole.TOOL,
                    explanation = explanation
                )
            } else if (token.startsWith("-")) {
                val explanation = explainFlag(tool, lower)
                result += CommandTokenBlock(
                    token = token,
                    role = CommandTokenRole.FLAG,
                    explanation = explanation
                )
            } else if (isSubcommand(tool, index, lower)) {
                result += CommandTokenBlock(
                    token = token,
                    role = CommandTokenRole.FLAG,
                    explanation = explainSubcommand(tool, lower)
                )
            } else if (isTargetToken(token)) {
                result += CommandTokenBlock(
                    token = token,
                    role = CommandTokenRole.TARGET,
                    explanation = explainTarget(token)
                )
            } else {
                result += CommandTokenBlock(
                    token = token,
                    role = CommandTokenRole.ARGUMENT,
                    explanation = explainArgument(tool, token)
                )
            }
        }
        return result
    }

    fun diagnoseFailedCommand(
        enteredCommand: String,
        expectedCommand: String? = null,
        terminalOutput: String = ""
    ): FriendlyCommandDiagnostic {
        val entered = enteredCommand.trim()
        val fallback = expectedCommand?.trim()?.takeIf { it.isNotBlank() } ?: "nmap 192.168.1.0/24"
        val breakdown = parseCommandAnatomy(fallback)

        if (entered.isEmpty()) {
            return FriendlyCommandDiagnostic(
                headline = "¿No sabes qué escribir? Te ayudo",
                explanation = "El campo estaba vacío. Toca el botón de abajo para colocar el comando correcto y ver cómo funciona.",
                suggestedCommand = fallback,
                breakdown = breakdown
            )
        }

        val tokens = tokenizePreservingQuotes(entered)
        val first = tokens.firstOrNull().orEmpty()
        val firstLower = first.lowercase()
        val expectedTokens = tokenizePreservingQuotes(fallback)
        val expectedTool = expectedTokens.firstOrNull()?.lowercase().orEmpty()

        // 1. Uppercase mistake
        if (first != firstLower && firstLower in knownTools) {
            return FriendlyCommandDiagnostic(
                headline = "Ojo con las mayúsculas en Linux",
                explanation = "Escribiste \"$first\", pero en Linux los comandos van siempre en minúsculas (\"$firstLower\").",
                suggestedCommand = fallback,
                breakdown = breakdown
            )
        }

        // 2. Typo / unrecognized command
        if (firstLower !in knownTools && !terminalOutput.contains("Uso:", ignoreCase = true)) {
            val closest = findClosestTool(firstLower) ?: expectedTool.ifBlank { "help" }
            val extraHint = if (closest == expectedTool && expectedCommand != null) {
                "Parece un pequeño error al escribir \"$first\". El comando que necesitas aquí empieza con \"$closest\"."
            } else {
                "La terminal no reconoció \"$first\". Tal vez quisiste escribir \"$closest\"."
            }
            return FriendlyCommandDiagnostic(
                headline = "Pequeño error de escritura detectado",
                explanation = extraHint,
                suggestedCommand = fallback,
                breakdown = breakdown
            )
        }

        // 3. Tool recognized, missing required target or arguments
        if (tokens.size == 1 && expectedTokens.size > 1) {
            return FriendlyCommandDiagnostic(
                headline = "Falta indicar el objetivo o archivo",
                explanation = "Escribiste la herramienta \"$firstLower\", pero todavía necesitas decirle sobre qué IP, dirección o archivo trabajar.",
                suggestedCommand = fallback,
                breakdown = breakdown
            )
        }

        // 4. Different tool than expected for the active mission
        if (expectedCommand != null && expectedTool.isNotBlank() && firstLower != expectedTool) {
            return FriendlyCommandDiagnostic(
                headline = "Para este paso usa \"$expectedTool\"",
                explanation = "Probaste con \"$firstLower\", pero esta misión se resuelve usando \"$expectedTool\". Mira abajo qué hace cada parte.",
                suggestedCommand = fallback,
                breakdown = breakdown
            )
        }

        // 5. Missing flag or wrong IP/path
        val missingFlag = expectedTokens.firstOrNull { it.startsWith("-") && it !in tokens }
        if (missingFlag != null) {
            return FriendlyCommandDiagnostic(
                headline = "Falta la opción $missingFlag",
                explanation = "Vas por buen camino con \"$firstLower\", solo te faltó añadir la bandera \"$missingFlag\" para obtener la información exacta.",
                suggestedCommand = fallback,
                breakdown = breakdown
            )
        }

        return FriendlyCommandDiagnostic(
            headline = "Ajustemos el objetivo del comando",
            explanation = "El comando \"$entered\" no devolvió el resultado esperado para este reto. Prueba el comando exacto de abajo y observa sus bloques.",
            suggestedCommand = fallback,
            breakdown = breakdown
        )
    }

    fun computeNextRecommendedStep(
        modules: List<CourseModule>,
        completedLessonIds: Set<String>,
        levelZeroCompleted: Boolean,
        pentestSolvedCount: Int,
        realServerSolvedCount: Int,
        homeAuditChecklistCount: Int,
        redTeamPythonLabsCount: Int,
        hasEarnedDiploma: Boolean
    ): NextRecommendedStep {
        if (!levelZeroCompleted) {
            return NextRecommendedStep(
                badge = "NIVEL 1 · PASO INICIAL",
                title = "Empieza Aquí: Nivel 0 con Analogías",
                reason = "Ideal si empiezas desde cero: aprende qué es una IP, puerto y firewall con ejemplos cotidianos.",
                ctaLabel = "Abrir Nivel 0 ahora",
                destination = RecommendedDestination.LEVEL_ZERO,
                levelNumber = 1
            )
        }

        fun firstIncompleteLessonIn(modRange: IntRange): Pair<CourseModule, CourseLesson>? {
            modules.filter { it.number in modRange }.forEach { mod ->
                val pending = mod.lessons.firstOrNull { it.id !in completedLessonIds }
                if (pending != null) return mod to pending
            }
            return null
        }

        val level1Lesson = firstIncompleteLessonIn(1..2)
        if (level1Lesson != null) {
            val (mod, lesson) = level1Lesson
            return NextRecommendedStep(
                badge = "NIVEL 1 · MÓDULO ${mod.number}",
                title = lesson.title,
                reason = "Siguiente clase recomendada en ${mod.title} (${lesson.durationMinutes} min).",
                ctaLabel = "Continuar lección",
                destination = RecommendedDestination.LESSON,
                lessonId = lesson.id,
                levelNumber = 1
            )
        }

        if (pentestSolvedCount == 0) {
            return NextRecommendedStep(
                badge = "NIVEL 2 · PRIMERA AUDITORÍA",
                title = "Hacking Ético Sandbox (Primera Máquina)",
                reason = "Pon en práctica tus comandos Linux con guía paso a paso en una máquina segura.",
                ctaLabel = "Entrar al Sandbox Pentest",
                destination = RecommendedDestination.PENTEST_SANDBOX,
                levelNumber = 2
            )
        }

        val level2Lesson = firstIncompleteLessonIn(3..6) ?: firstIncompleteLessonIn(10..10)
        if (level2Lesson != null) {
            val (mod, lesson) = level2Lesson
            return NextRecommendedStep(
                badge = "NIVEL 2 · MÓDULO ${mod.number}",
                title = lesson.title,
                reason = "Continúa tu entrenamiento de auditoría y defensa en ${mod.title}.",
                ctaLabel = "Continuar lección",
                destination = RecommendedDestination.LESSON,
                lessonId = lesson.id,
                levelNumber = 2
            )
        }

        if (realServerSolvedCount < 3 || homeAuditChecklistCount < 5) {
            return NextRecommendedStep(
                badge = "NIVEL 2 · PRÁCTICA REAL",
                title = "Laboratorio Real (Wi-Fi y Blanco 8085)",
                reason = "Audita tu puerta de enlace Wi-Fi y resuelve los retos locales en 127.0.0.1:8085.",
                ctaLabel = "Abrir Laboratorio Real",
                destination = RecommendedDestination.REAL_AUDIT_LAB,
                levelNumber = 2
            )
        }

        val level3Lesson = firstIncompleteLessonIn(7..8)
        if (level3Lesson != null) {
            val (mod, lesson) = level3Lesson
            return NextRecommendedStep(
                badge = "NIVEL 3 · MÓDULO ${mod.number}",
                title = lesson.title,
                reason = "Avanza hacia análisis forense y automatización con Python en ${mod.title}.",
                ctaLabel = "Continuar lección",
                destination = RecommendedDestination.LESSON,
                lessonId = lesson.id,
                levelNumber = 3
            )
        }

        if (redTeamPythonLabsCount < 4) {
            return NextRecommendedStep(
                badge = "NIVEL 3 · PYTHON RED TEAM",
                title = "Taller Python Red Team (Skulpt)",
                reason = "Crea tus propios scripts éticos de análisis y enumeración directo en tu teléfono.",
                ctaLabel = "Abrir Taller Python",
                destination = RecommendedDestination.PYTHON_WORKSHOP,
                levelNumber = 3
            )
        }

        val level4MobileLesson = firstIncompleteLessonIn(9..9)
        if (level4MobileLesson != null) {
            val (mod, lesson) = level4MobileLesson
            return NextRecommendedStep(
                badge = "NIVEL 4 · SEGURIDAD MÓVIL",
                title = lesson.title,
                reason = "Domina OWASP Mobile y protege tu Android en ${mod.title}.",
                ctaLabel = "Continuar lección",
                destination = RecommendedDestination.LESSON,
                lessonId = lesson.id,
                levelNumber = 4
            )
        }

        if (!hasEarnedDiploma) {
            return NextRecommendedStep(
                badge = "NIVEL 4 · CERTIFICACIÓN",
                title = "Examen Final y Diploma Digital",
                reason = "Ya dominaste los fundamentos y prácticas. Demuestra tu nivel y obtén tu diploma.",
                ctaLabel = "Presentar Examen Final",
                destination = RecommendedDestination.FINAL_EXAM,
                levelNumber = 4
            )
        }

        return NextRecommendedStep(
            badge = "NIVEL 4 · OPERADOR RED TEAM",
            title = "Operaciones Red Team (AD · C2 · MITRE)",
            reason = "Entrena tácticas avanzadas de Active Directory, sigilo y matriz MITRE ATT&CK.",
            ctaLabel = "Abrir Operaciones Red Team",
            destination = RecommendedDestination.RED_TEAM_OPS,
            levelNumber = 4
        )
    }

    fun computeProgressiveLevels(
        freeExplorationMode: Boolean,
        levelZeroCompleted: Boolean,
        completedLessonsCount: Int,
        pentestSolvedCount: Int,
        solvedCtfCount: Int,
        level1Progress: Float,
        level2Progress: Float,
        level3Progress: Float,
        level4Progress: Float
    ): List<ProgressiveLevelInfo> {
        val l2Unlocked = freeExplorationMode || levelZeroCompleted || completedLessonsCount >= 2 || level1Progress >= 0.25f
        val l3Unlocked = freeExplorationMode || pentestSolvedCount >= 1 || completedLessonsCount >= 10 || level2Progress >= 0.25f
        val l4Unlocked = freeExplorationMode || solvedCtfCount >= 2 || completedLessonsCount >= 22 || level3Progress >= 0.25f

        return listOf(
            ProgressiveLevelInfo(
                level = 1,
                shortTitle = "Nivel 1",
                title = "Fundamentos desde Cero",
                subtitle = "Analogías, redes domésticas, comandos Linux básicos y primeros pasos en Python.",
                progress = level1Progress,
                isUnlocked = true,
                unlockHint = "Disponible desde el primer día."
            ),
            ProgressiveLevelInfo(
                level = 2,
                shortTitle = "Nivel 2",
                title = "Pentesting Web y Auditoría Real",
                subtitle = "Máquinas Sandbox guiadas, Blanco local 8085, auditoría Wi-Fi/Router y SQLi/XSS.",
                progress = level2Progress,
                isUnlocked = l2Unlocked,
                unlockHint = "Completa Nivel 0 o 2 lecciones del Nivel 1 para desbloquear (o activa Vista libre)."
            ),
            ProgressiveLevelInfo(
                level = 3,
                shortTitle = "Nivel 3",
                title = "Python Red Team y Retos CTF",
                subtitle = "Scripts éticos en Skulpt, análisis forense, metadatos y captura de banderas FLAG{...}.",
                progress = level3Progress,
                isUnlocked = l3Unlocked,
                unlockHint = "Resuelve 1 máquina Sandbox o avanza en Nivel 2 para desbloquear (o activa Vista libre)."
            ),
            ProgressiveLevelInfo(
                level = 4,
                shortTitle = "Nivel 4",
                title = "Operaciones Red Team y Certificación",
                subtitle = "Rutas Active Directory, beacons C2, matriz MITRE ATT&CK y Examen Final con Diploma.",
                progress = level4Progress,
                isUnlocked = l4Unlocked,
                unlockHint = "Captura 2 banderas CTF o avanza en Nivel 3 para desbloquear (o activa Vista libre)."
            )
        )
    }

    private fun tokenizePreservingQuotes(input: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        var quoteChar: Char? = null
        for (ch in input) {
            when {
                quoteChar != null -> {
                    current.append(ch)
                    if (ch == quoteChar) quoteChar = null
                }
                ch == '"' || ch == '\'' -> {
                    quoteChar = ch
                    current.append(ch)
                }
                ch.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        tokens += current.toString()
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) tokens += current.toString()
        return tokens
    }

    private fun isSubcommand(tool: String, index: Int, tokenLower: String): Boolean {
        if (index != 1) return false
        return ((tool == "pkg" || tool == "apt") && tokenLower in setOf("update", "upgrade", "install", "search", "list")) ||
            (tool == "ip" && tokenLower in setOf("a", "addr", "route", "link", "neigh", "neighbor")) ||
            (tool == "ufw" && tokenLower in setOf("status", "enable", "disable", "deny", "allow", "reject")) ||
            (tool == "systemctl" && tokenLower in setOf("status", "start", "stop", "restart", "reload", "enable", "disable")) ||
            (tool == "gobuster" && tokenLower in setOf("dir", "dns", "vhost")) ||
            (tool == "openssl" && tokenLower in setOf("x509", "s_client", "dgst")) ||
            (tool == "adb" && tokenLower in setOf("devices", "kill-server", "start-server"))
    }

    private fun explainSubcommand(tool: String, sub: String): String = when {
        (tool == "pkg" || tool == "apt") && sub == "update" -> "Actualiza el catálogo de paquetes disponibles."
        (tool == "pkg" || tool == "apt") && sub == "upgrade" -> "Instala las versiones más recientes de tus herramientas."
        (tool == "pkg" || tool == "apt") && sub == "install" -> "Descarga e instala una herramienta nueva en Termux/Linux."
        tool == "ip" && (sub == "a" || sub == "addr") -> "Subcomando para mostrar todas tus direcciones IP."
        tool == "ip" && sub == "route" -> "Muestra la ruta por defecto (puerta de enlace / router)."
        tool == "ip" && (sub == "neigh" || sub == "neighbor") -> "Lista los equipos vecinos con su IP y dirección MAC."
        tool == "ufw" && sub == "status" -> "Muestra el estado del firewall y todas las reglas activas."
        tool == "ufw" && sub == "enable" -> "Activa el firewall UFW con protección entrante por defecto."
        tool == "ufw" && sub == "deny" -> "Bloquea el tráfico entrante hacia el puerto o desde la IP indicada."
        tool == "ufw" && sub == "allow" -> "Permite explícitamente el acceso al puerto o IP indicada."
        tool == "systemctl" && sub == "status" -> "Consulta si el servicio está activo y sin errores."
        tool == "systemctl" && (sub == "stop" || sub == "disable") -> "Detiene o deshabilita el servicio para reducir superficie de riesgo."
        tool == "systemctl" && (sub == "reload" || sub == "restart") -> "Recarga el servicio aplicando los nuevos ajustes de seguridad."
        tool == "gobuster" && sub == "dir" -> "Modo enumeración de directorios y archivos en un servidor web."
        tool == "openssl" && sub == "x509" -> "Inspecciona los detalles y vigencia de un certificado TLS/SSL."
        tool == "adb" && sub == "devices" -> "Lista dispositivos con depuración USB conectada."
        tool == "adb" && sub == "kill-server" -> "Detiene el servidor local ADB para cerrar la depuración."
        else -> "Subcomando que indica la acción específica a realizar."
    }

    private fun explainFlag(tool: String, flagLower: String): String {
        if (tool == "iptables" && flagLower == "-l") {
            return "Lista todas las reglas activas del firewall sin modificar nada."
        }
        if (tool == "sudo" && flagLower == "-l") {
            return "Muestra qué comandos tienes permiso de ejecutar como administrador."
        }
        if (tool == "curl" && flagLower == "-s") {
            return "Modo silencioso: muestra la respuesta directa sin barras de descarga."
        }
        if (tool == "exiftool" && (flagLower == "-all=" || flagLower == "-gps:all=")) {
            return "Elimina todos los metadatos EXIF/GPS embebidos en el archivo."
        }
        return knownFlags[flagLower] ?: "Bandera u opción que modifica el comportamiento de $tool."
    }

    private fun isTargetToken(token: String): Boolean {
        val lower = token.lowercase()
        return lower.startsWith("http://") ||
            lower.startsWith("https://") ||
            lower.startsWith("/") ||
            Regex("^\\d{1,3}(\\.\\d{1,3}){3}(/\\d{1,2})?$").matches(token) ||
            Regex("^\\d{1,5}(/(tcp|udp))?$").matches(lower) ||
            lower.endsWith(".log") ||
            lower.endsWith(".cfg") ||
            lower.endsWith(".conf") ||
            lower.endsWith(".txt") ||
            lower.endsWith(".py") ||
            lower.endsWith(".pem") ||
            lower.endsWith(".xml") ||
            lower.endsWith(".eml") ||
            lower.endsWith(".pdf") ||
            lower.endsWith(".jpg") ||
            lower.endsWith(".local") ||
            lower.endsWith(".lab") ||
            lower.endsWith(".edu") ||
            lower.endsWith(".com")
    }

    private fun explainTarget(token: String): String {
        val lower = token.lowercase()
        return when {
            Regex("^\\d{1,5}/(tcp|udp)$").matches(lower) -> {
                val port = lower.substringBefore("/")
                val proto = lower.substringAfter("/").uppercase()
                "Puerto $port sobre protocolo $proto al que se aplica la regla de firewall."
            }
            Regex("^\\d{1,5}$").matches(lower) -> "Número de puerto o permiso ($token) sobre el que actúa el comando."
            token.endsWith("/24") -> "Subred completa ($token): analiza todos los equipos conectados en ese rango."
            token == "192.168.1.254" -> "IP del módem/router virtual (puerta de enlace del laboratorio)."
            token == "192.168.1.45" -> "IP de la cámara IP simulada en el laboratorio."
            token == "127.0.0.1" -> "Tu propio dispositivo (dirección local loopback)."
            token.startsWith("10.10.20.") -> "IP de la máquina objetivo dentro del Sandbox Pentest."
            lower.contains("portal-auditoria.lab") -> "URL del servidor web educativo aislado (OWASP Lab)."
            Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(token) -> "Dirección IP del dispositivo objetivo a consultar."
            lower.startsWith("http://") || lower.startsWith("https://") -> "Dirección web (URL) que se va a inspeccionar."
            lower.startsWith("/") -> "Ruta exacta del archivo o carpeta dentro del sistema Linux."
            lower.endsWith(".log") -> "Archivo de registro (log) donde se guardan eventos y accesos."
            lower.endsWith(".cfg") || lower.endsWith(".conf") || lower.endsWith(".txt") -> "Archivo de configuración o texto del laboratorio."
            lower.endsWith(".py") -> "Script Python defensivo que vamos a revisar o ejecutar."
            lower.endsWith(".pem") -> "Archivo de certificado digital TLS/SSL."
            lower.endsWith(".xml") -> "Archivo de configuración o manifiesto Android."
            lower.endsWith(".jpg") || lower.endsWith(".pdf") -> "Archivo objetivo para revisar metadatos o firma real."
            else -> "Dominio o destino sobre el que actúa el comando."
        }
    }

    private fun explainArgument(tool: String, token: String): String {
        val lower = token.lowercase()
        return when {
            tool == "ufw" && lower == "from" -> "Indica que la regla se aplica al tráfico originado desde la IP siguiente."
            tool == "chmod" && Regex("^[0-7]{3,4}$").matches(lower) -> "Permisos Linux ($token): define quién puede leer, escribir o ejecutar."
            tool == "sed" && lower.startsWith("s/") -> "Regla de sustitución: reemplaza el ajuste inseguro por la versión endurecida."
            tool == "grep" -> "Palabra o patrón de texto que queremos buscar dentro del archivo."
            tool == "pkg" || tool == "apt" -> "Nombre de la herramienta que vas a instalar (ej. $token)."
            else -> "Valor o parámetro adicional para completar el comando."
        }
    }

    private fun findClosestTool(input: String): String? {
        if (input.isBlank()) return null
        return knownTools.keys
            .map { tool -> tool to levenshtein(input, tool) }
            .filter { (tool, dist) -> dist <= 2 || tool.startsWith(input.take(2)) && dist <= 3 }
            .minByOrNull { it.second }
            ?.first
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
                prev = temp
            }
        }
        return dp[b.length]
    }
}
