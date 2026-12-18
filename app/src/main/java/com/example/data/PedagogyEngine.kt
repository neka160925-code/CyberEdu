package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class MemoryWeakPointItem(
    val id: String,
    val topic: String,
    val category: String,
    val promptQuestion: String,
    val expectedAnswer: String,
    val explanation: String,
    val mistakeCount: Int = 1,
    val masteryStreak: Int = 0,
    val lastMissedAtMs: Long = 0L,
    val nextReviewAtMs: Long = 0L,
    val isUserMistake: Boolean = true
) {
    val isMastered: Boolean
        get() = masteryStreak >= 3
}

data class RedTeamWriteup(
    val id: String,
    val labTitle: String,
    val category: String,
    val findingsNote: String,
    val defenseTakeaway: String,
    val createdAtMs: Long
)

data class StudyStreakSummary(
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val studiedToday: Boolean,
    val totalStudyDays: Int
)

object PedagogyEngine {

    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L

    fun todayDateKey(nowMs: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMs))
    }

    fun computeStudyStreak(
        activeDates: Set<String>,
        savedBestStreak: Int = 0,
        todayKey: String = todayDateKey()
    ): StudyStreakSummary {
        if (activeDates.isEmpty()) {
            return StudyStreakSummary(
                currentStreakDays = 0,
                bestStreakDays = savedBestStreak.coerceAtLeast(0),
                studiedToday = false,
                totalStudyDays = 0
            )
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayCal = Calendar.getInstance().apply {
            time = runCatching { sdf.parse(todayKey) }.getOrNull() ?: Date()
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val studiedToday = todayKey in activeDates
        val cursor = todayCal.clone() as Calendar
        if (!studiedToday) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        var streak = 0
        while (true) {
            val key = sdf.format(cursor.time)
            if (key in activeDates) {
                streak++
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        val best = maxOf(savedBestStreak, streak)
        return StudyStreakSummary(
            currentStreakDays = streak,
            bestStreakDays = best,
            studiedToday = studiedToday,
            totalStudyDays = activeDates.size
        )
    }

    fun applyReviewOutcome(
        item: MemoryWeakPointItem,
        remembered: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): MemoryWeakPointItem {
        return if (remembered) {
            val newStreak = (item.masteryStreak + 1).coerceAtMost(5)
            val intervalDays = when (newStreak) {
                1 -> 1L
                2 -> 3L
                else -> 7L
            }
            item.copy(
                masteryStreak = newStreak,
                nextReviewAtMs = nowMs + intervalDays * ONE_DAY_MS
            )
        } else {
            item.copy(
                mistakeCount = item.mistakeCount + 1,
                masteryStreak = 0,
                lastMissedAtMs = nowMs,
                nextReviewAtMs = nowMs
            )
        }
    }

    fun buildTwoMinuteReviewDeck(
        savedWeakPoints: List<MemoryWeakPointItem>,
        nowMs: Long = System.currentTimeMillis(),
        maxCards: Int = 6
    ): List<MemoryWeakPointItem> {
        val byId = LinkedHashMap<String, MemoryWeakPointItem>()
        // Prioritize user mistakes that are due and not mastered yet
        savedWeakPoints
            .sortedWith(
                compareBy<MemoryWeakPointItem> { it.isMastered }
                    .thenBy { it.nextReviewAtMs > nowMs }
                    .thenByDescending { it.mistakeCount }
                    .thenByDescending { it.lastMissedAtMs }
            )
            .forEach { byId[it.id] = it }

        // Fill remaining slots with high-value foundational flashcards so 2-min review is always ready
        if (byId.size < maxCards) {
            getCoreStarterFlashcards().forEach { starter ->
                if (starter.id !in byId && byId.size < maxCards) {
                    byId[starter.id] = starter
                }
            }
        }
        return byId.values.take(maxCards)
    }

    fun countDueWeakPoints(
        savedWeakPoints: List<MemoryWeakPointItem>,
        nowMs: Long = System.currentTimeMillis()
    ): Int {
        return savedWeakPoints.count { !it.isMastered && it.nextReviewAtMs <= nowMs }
    }

    fun inferWeakPointFromTerminalCommand(
        enteredCommand: String,
        expectedCommand: String? = null
    ): MemoryWeakPointItem {
        val clean = enteredCommand.trim()
        val lower = clean.lowercase()
        return when {
            lower.contains("nmap") || expectedCommand?.contains("nmap", ignoreCase = true) == true -> MemoryWeakPointItem(
                id = "wp_cmd_nmap",
                topic = "Comando nmap (-sV y subred /24)",
                category = "Linux y Redes",
                promptQuestion = "¿Qué comando usas para descubrir equipos en la subred 192.168.1.0/24 o detectar versiones de servicios en una IP?",
                expectedAnswer = "nmap 192.168.1.0/24  |  nmap -sV <IP>",
                explanation = "nmap escanea hosts activos y puertos abiertos; la bandera -sV identifica la versión exacta del servicio (Banner/Service Version).",
                isUserMistake = true
            )
            lower.contains("arp") -> MemoryWeakPointItem(
                id = "wp_cmd_arp",
                topic = "Comando arp -a (Tabla IP ↔ MAC)",
                category = "Linux y Redes",
                promptQuestion = "¿Para qué sirve ejecutar 'arp -a' durante una auditoría de red local?",
                expectedAnswer = "Muestra la tabla que asocia cada IP local con su dirección física MAC.",
                explanation = "Sirve para identificar fabricantes de dispositivos y detectar adaptadores desconocidos o suplantación ARP en tu Wi-Fi.",
                isUserMistake = true
            )
            lower.contains("curl") -> MemoryWeakPointItem(
                id = "wp_cmd_curl",
                topic = "Comando curl -I (Cabeceras HTTP)",
                category = "Pentesting Web",
                promptQuestion = "¿Qué hace la bandera -I en 'curl -I https://ejemplo.com'?",
                expectedAnswer = "Solicita únicamente las cabeceras HTTP (petición HEAD) sin descargar el HTML completo.",
                explanation = "Permite verificar rápido si un servidor incluye cabeceras de seguridad como HSTS, CSP y X-Frame-Options.",
                isUserMistake = true
            )
            lower.contains("grep") -> MemoryWeakPointItem(
                id = "wp_cmd_grep",
                topic = "Comando grep (Búsqueda en logs)",
                category = "Linux y Blue Team",
                promptQuestion = "¿Cómo filtras rápidamente los intentos fallidos dentro de un archivo auth.log en Linux?",
                expectedAnswer = "grep FAIL auth.log  (o grep 'Failed password' auth.log)",
                explanation = "grep busca patrones de texto línea por línea, siendo fundamental para detectar ataques de fuerza bruta en registros.",
                isUserMistake = true
            )
            lower.contains("ss") || lower.contains("netstat") -> MemoryWeakPointItem(
                id = "wp_cmd_ss",
                topic = "Comando ss -tuln (Puertos en escucha)",
                category = "Linux y Redes",
                promptQuestion = "¿Qué muestra 'ss -tuln' en un servidor Linux?",
                expectedAnswer = "Lista los sockets TCP (-t) y UDP (-u) en escucha (-l) con puertos numéricos (-n).",
                explanation = "Te permite auditar qué servicios locales están exponiendo puertos abiertos sin necesidad de un escáner externo.",
                isUserMistake = true
            )
            else -> {
                val targetRef = expectedCommand?.takeIf { it.isNotBlank() } ?: clean.take(32).ifBlank { "help" }
                val slug = targetRef.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(24).ifBlank { "general" }
                MemoryWeakPointItem(
                    id = "wp_cmd_$slug",
                    topic = "Sintaxis Linux: $targetRef",
                    category = "Terminal Linux",
                    promptQuestion = "Cometiste un error al escribir '$clean'. ¿Cuál es la forma exacta del comando en Linux (recuerda que Linux distingue mayúsculas/minúsculas)?",
                    expectedAnswer = targetRef,
                    explanation = "En Linux los comandos siempre van en minúsculas y respetan espacios exactos entre herramienta, bandera y objetivo.",
                    isUserMistake = true
                )
            }
        }
    }

    fun getCoreStarterFlashcards(): List<MemoryWeakPointItem> = listOf(
        MemoryWeakPointItem(
            id = "core_port_23",
            topic = "Puerto TCP 23 (Telnet)",
            category = "Puertos y Riesgos",
            promptQuestion = "¿Por qué el puerto TCP 23 (Telnet) abierto en un router o cámara IoT es un riesgo crítico?",
            expectedAnswer = "Porque transmite usuario, contraseña y comandos en texto plano sin cifrado.",
            explanation = "Cualquier persona en la misma red puede interceptar la contraseña. La solución es desactivar Telnet y usar SSH (puerto 22).",
            mistakeCount = 0,
            isUserMistake = false
        ),
        MemoryWeakPointItem(
            id = "core_cmd_nmap_sv",
            topic = "Nmap · Bandera -sV",
            category = "Linux y Redes",
            promptQuestion = "¿Qué diferencia hay entre 'nmap 192.168.1.1' y 'nmap -sV 192.168.1.1'?",
            expectedAnswer = "-sV realiza detección de versión de servicio leyendo banners en cada puerto abierto.",
            explanation = "Conocer la versión exacta (ej. OpenSSH 8.9 o nginx 1.18) permite comprobar si requiere actualización de seguridad.",
            mistakeCount = 0,
            isUserMistake = false
        ),
        MemoryWeakPointItem(
            id = "core_port_443_hsts",
            topic = "Puerto 443 · HTTPS y HSTS",
            category = "Pentesting Web",
            promptQuestion = "¿Qué protege la cabecera Strict-Transport-Security (HSTS) en un sitio HTTPS?",
            expectedAnswer = "Obliga al navegador a usar siempre HTTPS y evita ataques de degradación (SSL Strip).",
            explanation = "Sin HSTS, un atacante en un Wi-Fi público podría interceptar la primera petición HTTP antes de la redirección a HTTPS.",
            mistakeCount = 0,
            isUserMistake = false
        ),
        MemoryWeakPointItem(
            id = "core_sqli_fix",
            topic = "Defensa contra SQL Injection",
            category = "Seguridad Web",
            promptQuestion = "¿Cuál es la defensa definitiva contra inyección SQL (como admin' OR '1'='1)?",
            expectedAnswer = "Usar Consultas Parametrizadas (Prepared Statements), nunca concatenar texto del usuario en SQL.",
            explanation = "Las consultas parametrizadas separan el código SQL de los datos del usuario, impidiendo que comillas alteren la lógica.",
            mistakeCount = 0,
            isUserMistake = false
        ),
        MemoryWeakPointItem(
            id = "core_python_sha256",
            topic = "Python · Hash SHA-256",
            category = "Python Defensivo",
            promptQuestion = "¿Qué módulo estándar de Python 3 usas para verificar la integridad de un archivo con SHA-256?",
            expectedAnswer = "import hashlib  →  hashlib.sha256(datos).hexdigest()",
            explanation = "Un cambio de un solo byte en el archivo produce un hash SHA-256 completamente distinto (efecto avalancha).",
            mistakeCount = 0,
            isUserMistake = false
        ),
        MemoryWeakPointItem(
            id = "core_port_445",
            topic = "Puerto TCP 445 (SMB)",
            category = "Puertos y Riesgos",
            promptQuestion = "¿Qué servicio corre en el puerto TCP 445 y por qué nunca debe exponerse a Internet?",
            expectedAnswer = "SMB (carpetas compartidas Windows). Exponerlo facilita propagación de ransomware y movimiento lateral.",
            explanation = "Bloquea el puerto 445 en el firewall perimetral y aplica parches del sistema para prevenir vulnerabilidades como EternalBlue.",
            mistakeCount = 0,
            isUserMistake = false
        )
    )

    // --- Pure-Kotlin Base64 codecs for DataStore persistence ---

    fun encodeWeakPoints(items: List<MemoryWeakPointItem>): String {
        if (items.isEmpty()) return ""
        return items.joinToString("\n") { item ->
            val safeId = item.id.replace("|", "_").replace("\n", "")
            listOf(
                safeId,
                TermuxBridge.encodeBase64Utf8(item.topic),
                TermuxBridge.encodeBase64Utf8(item.category),
                TermuxBridge.encodeBase64Utf8(item.promptQuestion),
                TermuxBridge.encodeBase64Utf8(item.expectedAnswer),
                TermuxBridge.encodeBase64Utf8(item.explanation),
                item.mistakeCount.toString(),
                item.masteryStreak.toString(),
                item.lastMissedAtMs.toString(),
                item.nextReviewAtMs.toString(),
                if (item.isUserMistake) "1" else "0"
            ).joinToString("|")
        }
    }

    fun decodeWeakPoints(raw: String?): List<MemoryWeakPointItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val p = line.split("|")
                if (p.size != 11) return@mapNotNull null
                val id = p[0]
                val topic = TermuxBridge.decodeBase64Utf8(p[1])
                if (id.isBlank() || topic.isBlank()) return@mapNotNull null
                MemoryWeakPointItem(
                    id = id,
                    topic = topic,
                    category = TermuxBridge.decodeBase64Utf8(p[2]),
                    promptQuestion = TermuxBridge.decodeBase64Utf8(p[3]),
                    expectedAnswer = TermuxBridge.decodeBase64Utf8(p[4]),
                    explanation = TermuxBridge.decodeBase64Utf8(p[5]),
                    mistakeCount = p[6].toIntOrNull() ?: 1,
                    masteryStreak = p[7].toIntOrNull() ?: 0,
                    lastMissedAtMs = p[8].toLongOrNull() ?: 0L,
                    nextReviewAtMs = p[9].toLongOrNull() ?: 0L,
                    isUserMistake = p[10] == "1"
                )
            }
            .toList()
    }

    fun encodeWriteups(items: List<RedTeamWriteup>): String {
        if (items.isEmpty()) return ""
        return items.joinToString("\n") { w ->
            val safeId = w.id.replace("|", "_").replace("\n", "")
            listOf(
                safeId,
                TermuxBridge.encodeBase64Utf8(w.labTitle),
                TermuxBridge.encodeBase64Utf8(w.category),
                TermuxBridge.encodeBase64Utf8(w.findingsNote),
                TermuxBridge.encodeBase64Utf8(w.defenseTakeaway),
                w.createdAtMs.toString()
            ).joinToString("|")
        }
    }

    fun decodeWriteups(raw: String?): List<RedTeamWriteup> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val p = line.split("|")
                if (p.size != 6) return@mapNotNull null
                val id = p[0]
                val title = TermuxBridge.decodeBase64Utf8(p[1])
                if (id.isBlank() || title.isBlank()) return@mapNotNull null
                RedTeamWriteup(
                    id = id,
                    labTitle = title,
                    category = TermuxBridge.decodeBase64Utf8(p[2]),
                    findingsNote = TermuxBridge.decodeBase64Utf8(p[3]),
                    defenseTakeaway = TermuxBridge.decodeBase64Utf8(p[4]),
                    createdAtMs = p[5].toLongOrNull() ?: 0L
                )
            }
            .sortedByDescending { it.createdAtMs }
            .toList()
    }
}
