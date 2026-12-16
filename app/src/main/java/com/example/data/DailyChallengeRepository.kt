package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DailyTopic(val label: String) {
    LOGS("Análisis de Logs"),
    COMMANDS("Comandos Linux/Red"),
    DEFENSE("Defensa Práctica")
}

data class DailyChallengeQuestion(
    val id: String,
    val topic: DailyTopic,
    val title: String,
    val codeSnippet: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AnalystRankTier(
    val level: Int,
    val title: String,
    val minXp: Int,
    val nextXp: Int,
    val tagline: String
)

data class AnalystRankProgress(
    val currentTier: AnalystRankTier,
    val currentXp: Int,
    val allTiers: List<AnalystRankTier>
) {
    val progressToNext: Float
        get() {
            val span = (currentTier.nextXp - currentTier.minXp).coerceAtLeast(1)
            return ((currentXp - currentTier.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
}

object DailyChallengeRepository {

    const val QUESTIONS_PER_DAILY = 5
    const val SECONDS_PER_QUESTION = 30

    val analystTiers: List<AnalystRankTier> = listOf(
        AnalystRankTier(1, "Novato", 0, 250, "Fundamentos de redes, terminal y defensa básica"),
        AnalystRankTier(2, "Operador Junior", 250, 600, "Inspección de paquetes, logs y hardening Wi-Fi"),
        AnalystRankTier(3, "Analista SOC", 600, 1100, "Detección de intrusiones, SQLi/XSS y respuesta"),
        AnalystRankTier(4, "Cazador de Amenazas", 1100, 1650, "Automatización Python, forense y retos CTF"),
        AnalystRankTier(5, "Especialista", 1650, 2400, "Dominio integral de ciberseguridad defensiva")
    )

    fun computeAnalystRank(xp: Int): AnalystRankProgress {
        val tier = analystTiers.lastOrNull { xp >= it.minXp } ?: analystTiers.first()
        return AnalystRankProgress(
            currentTier = tier,
            currentXp = xp,
            allTiers = analystTiers
        )
    }

    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun getAllQuestions(): List<DailyChallengeQuestion> = listOf(
        DailyChallengeQuestion(
            id = "dq_01_ssh_bruteforce",
            topic = DailyTopic.LOGS,
            title = "Alerta en auth.log",
            codeSnippet = """02:14:01 sshd: Failed password for root from 192.168.1.88
02:14:02 sshd: Failed password for admin from 192.168.1.88
02:14:03 sshd: Failed password for ubuntu from 192.168.1.88
02:14:04 sshd: Failed password for root from 192.168.1.88""",
            question = "¿Qué patrón de ataque muestran estos registros y cuál es la primera defensa?",
            options = listOf(
                "Ataque de fuerza bruta SSH; bloquear la IP con Fail2Ban/Firewall y desactivar login root por contraseña",
                "Mantenimiento automático del router; no requiere acción",
                "Fallo de DNS interno; reiniciar el servidor DHCP",
                "Ataque XSS reflejado; limpiar caché del navegador"
            ),
            correctIndex = 0,
            explanation = "Múltiples fallos consecutivos en segundos desde la misma IP indican fuerza bruta SSH. Bloquear la IP y exigir llaves SSH en lugar de contraseñas neutraliza el ataque."
        ),
        DailyChallengeQuestion(
            id = "dq_02_nmap_port4444",
            topic = DailyTopic.COMMANDS,
            title = "Hallazgo con Nmap",
            codeSnippet = """$ nmap -sV 192.168.1.88
PORT     STATE SERVICE
23/tcp   open  telnet
4444/tcp open  krb524? (unknown shell)""",
            question = "¿Por qué estos dos puertos abiertos representan un riesgo crítico?",
            options = listOf(
                "Son los puertos obligatorios para navegar en HTTPS",
                "Telnet (23) transmite texto plano y el puerto 4444 suele asociarse a shells inversas no autorizadas",
                "El puerto 23 cifra mejor que SSH y el 4444 es solo para impresoras",
                "Solo afectan a computadoras sin antivirus instalado"
            ),
            correctIndex = 1,
            explanation = "Telnet carece de cifrado (expone contraseñas) y el puerto 4444 es comúnmente usado por payloads de reverse shell. Debes aislar el equipo e investigarlo."
        ),
        DailyChallengeQuestion(
            id = "dq_03_http_plaintext",
            topic = DailyTopic.DEFENSE,
            title = "Captura de Red HTTP",
            codeSnippet = """POST /login HTTP/1.1 (Puerto 80)
usuario=ana&clave=Verano2026!""",
            question = "¿Qué mecanismo impide que un sniffer en la red Wi-Fi lea esta contraseña?",
            options = listOf(
                "Codificar la contraseña en Base64 dentro de HTTP",
                "Migrar el servicio a HTTPS (TLS 1.3 en puerto 443) con HSTS",
                "Cambiar el puerto 80 por el puerto 8080 sin cifrado",
                "Ocultar el campo con type='password' en HTML"
            ),
            correctIndex = 1,
            explanation = "Ni Base64 ni cambiar el puerto ni type='password' cifran el tráfico en red. Solo TLS/HTTPS protege los datos en tránsito."
        ),
        DailyChallengeQuestion(
            id = "dq_04_sqli_fix",
            topic = DailyTopic.DEFENSE,
            title = "Prevención de SQL Injection",
            codeSnippet = """# Código vulnerable:
sql = f"SELECT * FROM users WHERE name = '{user}'"
cursor.execute(sql)""",
            question = "¿Cuál es la corrección definitiva para impedir SQL Injection aquí?",
            options = listOf(
                "Usar consultas parametrizadas: cursor.execute('SELECT * FROM users WHERE name = ?', (user,))",
                "Convertir la consulta a minúsculas antes de ejecutarla",
                "Cambiar el nombre de la tabla 'users' por 'clientes'",
                "Limitar la consulta a 200 caracteres en el botón del formulario"
            ),
            correctIndex = 0,
            explanation = "Las consultas parametrizadas (Prepared Statements) separan la estructura SQL de los datos del usuario, haciendo imposible que la entrada altere la lógica de la consulta."
        ),
        DailyChallengeQuestion(
            id = "dq_05_grep_logs",
            topic = DailyTopic.COMMANDS,
            title = "Filtrado Rápido en Terminal",
            codeSnippet = """Archivo: access.log (12,000 líneas)
Objetivo: encontrar peticiones con código HTTP 500 o intentos SQLi""",
            question = "¿Qué comando Linux filtra líneas que contienen 'UNION' sin distinguir mayúsculas?",
            options = listOf(
                "grep -i 'UNION' access.log",
                "ping -c 4 access.log",
                "chmod 777 access.log",
                "arp -a access.log"
            ),
            correctIndex = 0,
            explanation = "`grep -i` realiza una búsqueda insensible a mayúsculas/minúsculas dentro de archivos de log, indispensable en triaje rápido SOC."
        ),
        DailyChallengeQuestion(
            id = "dq_06_xss_defense",
            topic = DailyTopic.DEFENSE,
            title = "Defensa contra XSS",
            codeSnippet = """Payload recibido en buscador:
<img src=x onerror=alert(document.cookie)>""",
            question = "¿Qué combinación bloquea eficazmente el XSS reflejado y el robo de cookies?",
            options = listOf(
                "Escapado de salida HTML + cookies HttpOnly + cabecera Content-Security-Policy (CSP)",
                "Permitir HTML libre pero ocultar la barra de direcciones",
                "Usar solo MD5 en el formulario de búsqueda",
                "Desactivar HTTPS para que los scripts no carguen"
            ),
            correctIndex = 0,
            explanation = "Escapar caracteres (<, >, \", ') evita que el navegador ejecute HTML/JS inyectado; CSP restringe scripts y HttpOnly impide que JavaScript lea cookies de sesión."
        ),
        DailyChallengeQuestion(
            id = "dq_07_arp_spoofing",
            topic = DailyTopic.LOGS,
            title = "Anomalía en Tabla ARP",
            codeSnippet = """$ arp -a
192.168.1.254  -> DE:AD:BE:EF:88:99
192.168.1.88   -> DE:AD:BE:EF:88:99""",
            question = "Dos IPs distintas (incluido el router) comparten la misma MAC. ¿Qué está ocurriendo?",
            options = listOf(
                "Un posible ataque ARP Spoofing (Man-in-the-Middle) desde 192.168.1.88",
                "El router activó automáticamente el modo ahorro de energía",
                "Es normal cuando hay Wi-Fi de 5 GHz",
                "Se agotaron las direcciones IPv4 del módem"
            ),
            correctIndex = 0,
            explanation = "Que un host normal y la puerta de enlace compartan la misma MAC es la firma clásica de envenenamiento ARP para interceptar tráfico LAN."
        ),
        DailyChallengeQuestion(
            id = "dq_08_ss_ports",
            topic = DailyTopic.COMMANDS,
            title = "Auditoría de Puertos Locales",
            codeSnippet = """Objetivo: listar todos los puertos TCP y UDP en escucha
en tu máquina Linux sin resolver nombres DNS.""",
            question = "¿Qué comando entrega esa información de forma rápida?",
            options = listOf(
                "ss -tuln",
                "ls -la /tmp",
                "cat /etc/hostname",
                "whoami"
            ),
            correctIndex = 0,
            explanation = "`ss -tuln` muestra sockets TCP (-t) y UDP (-u) en escucha (-l) con puertos numéricos (-n), ideal para detectar servicios inesperados."
        ),
        DailyChallengeQuestion(
            id = "dq_09_hash_vs_encode",
            topic = DailyTopic.DEFENSE,
            title = "Criptografía Aplicada",
            codeSnippet = """Cadena encontrada: RkxBR3tzZWNyZXRvfQ==
Huella encontrada: e3b0c44298fc1c149afbf4c8996fb924...""",
            question = "¿Cuál afirmación diferencia correctamente Base64 de SHA-256?",
            options = listOf(
                "Base64 es codificación reversible sin clave; SHA-256 es un hash criptográfico irreversible",
                "Ambos son algoritmos de cifrado simétrico con contraseña",
                "SHA-256 se puede decodificar fácilmente con un visor online",
                "Base64 es más seguro que SHA-256 para guardar contraseñas"
            ),
            correctIndex = 0,
            explanation = "Base64 solo transforma bytes a texto ASCII y cualquiera puede revertirlo. SHA-256 es unidireccional y sirve para verificar integridad."
        ),
        DailyChallengeQuestion(
            id = "dq_10_web_log_sqli",
            topic = DailyTopic.LOGS,
            title = "Triaje de Access Log Web",
            codeSnippet = """203.0.113.55 - "GET /producto?id=1'%20OR%201=1-- HTTP/1.1" 200 18420""",
            question = "¿Qué alerta clave revela el código 200 y el tamaño inusual de 18420 bytes?",
            options = listOf(
                "El intento de SQL Injection pudo haber tenido éxito devolviendo demasiados registros",
                "El WAF bloqueó correctamente la petición",
                "La página no existe (Not Found)",
                "Solo es un bot de posicionamiento SEO legítimo"
            ),
            correctIndex = 0,
            explanation = "Un HTTP 200 con respuesta mucho más grande de lo normal ante un payload `' OR 1=1--` sugiere que la aplicación ejecutó la inyección y devolvió múltiples filas."
        ),
        DailyChallengeQuestion(
            id = "dq_11_wifi_hardening",
            topic = DailyTopic.DEFENSE,
            title = "Endurecimiento de Router Wi-Fi",
            codeSnippet = """Router 192.168.1.254:
Cifrado: WEP | WPS: Activo | WAN Remota: Puerto 8080""",
            question = "¿Cuál configuración elimina las 3 vulnerabilidades críticas del módem?",
            options = listOf(
                "Migrar a WPA3-SAE (o WPA2-AES), desactivar WPS y cerrar administración remota WAN",
                "Ocultar el SSID y dejar WEP activado",
                "Activar WPS por PIN y abrir el puerto 23 Telnet",
                "Reducir la contraseña Wi-Fi a 8 números para recordarla mejor"
            ),
            correctIndex = 0,
            explanation = "WEP se rompe en minutos, el PIN WPS sufre ataques de fuerza bruta y exponer el panel en WAN permite ataques desde Internet."
        ),
        DailyChallengeQuestion(
            id = "dq_12_dns_exfil",
            topic = DailyTopic.LOGS,
            title = "Tráfico DNS Anómalo",
            codeSnippet = """DNS Query TXT: 70617373776f726473.exfil-drop.xyz -> 203.0.113.77
Frecuencia: 120 consultas por minuto desde 192.168.1.88""",
            question = "¿Qué técnica defensiva detecta y frena este comportamiento?",
            options = listOf(
                "Detección de DNS Tunneling: bloquear resolvers externos en firewall y alertar subdominios largos/alta entropía",
                "Desactivar el cifrado HTTPS en todos los equipos",
                "Permitir cualquier tráfico UDP hacia cualquier IP de Internet",
                "Cambiar la dirección IP del equipo afectado sin analizarlo"
            ),
            correctIndex = 0,
            explanation = "Los atacantes abusan de consultas DNS TXT con subdominios codificados para sacar datos. Forzar DNS corporativo/local y filtrar dominios anómalos bloquea el canal."
        )
    )

    fun getDailyQuestions(dateKey: String = todayKey(), roundOffset: Int = 0): List<DailyChallengeQuestion> {
        val pool = getAllQuestions()
        val seed = (dateKey.hashCode() + roundOffset * 31).let { if (it < 0) -it else it }
        val start = seed % pool.size
        return List(QUESTIONS_PER_DAILY) { i ->
            pool[(start + i * 2) % pool.size]
        }.distinctBy { it.id }.let { selected ->
            if (selected.size == QUESTIONS_PER_DAILY) selected
            else (selected + pool.filterNot { q -> selected.any { it.id == q.id } }).take(QUESTIONS_PER_DAILY)
        }
    }
}
