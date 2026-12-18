package com.example.data

import com.example.model.CheatSheetCategory
import com.example.model.CheatSheetItem
import com.example.model.CyberBadge
import com.example.model.CyberRankInfo
import com.example.model.PracticeTarget
import com.example.model.PythonTemplate
import com.example.model.RouterLabState

enum class PhishingSignal(val label: String) {
    FAKE_DOMAIN("Dominio falso / Typosquatting"),
    REDIRECT_OR_SHORTENER("Redirección o acortador"),
    URGENCY_FEAR("Urgencia o miedo artificial"),
    INSECURE_HTTP_OR_FILE("HTTP inseguro o descarga .exe")
}

data class PhishingCase(
    val id: String,
    val channel: String,
    val sender: String,
    val subject: String,
    val body: String,
    val visibleLinkText: String,
    val urlPreview: String,
    val isPhishing: Boolean,
    val expectedSignals: Set<PhishingSignal>,
    val redFlags: List<String>,
    val explanation: String
)

data class SamplePhotoFile(
    val id: String,
    val filename: String,
    val description: String,
    val camera: String,
    val timestamp: String,
    val gpsLocation: String,
    val software: String,
    val hiddenStegoMessage: String?,
    val riskSummary: String
)

object CyberAdvancedModules {

    fun computeRankInfo(xp: Int): CyberRankInfo = when {
        xp < 250 -> CyberRankInfo(
            level = 1,
            title = "Principiante",
            currentXp = xp,
            levelMinXp = 0,
            nextLevelXp = 250
        )
        xp < 600 -> CyberRankInfo(
            level = 2,
            title = "Explorador de Red",
            currentXp = xp,
            levelMinXp = 250,
            nextLevelXp = 600
        )
        xp < 1050 -> CyberRankInfo(
            level = 3,
            title = "Programador Ético",
            currentXp = xp,
            levelMinXp = 600,
            nextLevelXp = 1050
        )
        xp < 1600 -> CyberRankInfo(
            level = 4,
            title = "Defensor Digital",
            currentXp = xp,
            levelMinXp = 1050,
            nextLevelXp = 1600
        )
        else -> CyberRankInfo(
            level = 5,
            title = "Auditor Ético",
            currentXp = xp,
            levelMinXp = 1600,
            nextLevelXp = 2200
        )
    }

    fun computeBadges(
        completedLessons: Set<String>,
        awardedKeys: Set<String>,
        routerLab: RouterLabState,
        solvedChallengesCount: Int,
        solvedForensicCasesCount: Int = 0,
        solvedCtfCount: Int = 0,
        androidChecklistDone: Boolean = false,
        certificateEarned: Boolean = false,
        inspectedPacketsCount: Int = 0,
        dailyRoundsCompleted: Int = 0,
        pentestRemediatedCount: Int = 0
    ): List<CyberBadge> {
        val pythonLessonsDone = listOf("m2_l1", "m2_l2", "m2_l3", "m2_l4", "m2_l5").all { it in completedLessons }
        return listOf(
            CyberBadge(
                id = "badge_scan",
                title = "Primer Escaneo",
                description = "Mapea CasaLab_WiFi con nmap o el Lab Módem",
                unlocked = routerLab.networkScanCompleted || "mission:m1_discover" in awardedKeys
            ),
            CyberBadge(
                id = "badge_creds",
                title = "Cazador de Claves",
                description = "Elimina las credenciales admin/admin del módem",
                unlocked = routerLab.adminPasswordHardened || "mission:m2_credentials" in awardedKeys
            ),
            CyberBadge(
                id = "badge_wpa3",
                title = "Escudo WPA3",
                description = "Migra de WEP a WPA2-AES/WPA3 y apaga WPS",
                unlocked = (routerLab.encryption.isSecure && !routerLab.wpsEnabled) || "mission:m3_encryption" in awardedKeys
            ),
            CyberBadge(
                id = "badge_hardening",
                title = "Módem Blindado",
                description = "Completa las 4 defensas del Módem Virtual",
                unlocked = routerLab.securityScore >= 95 || "mission:m4_hardening" in awardedKeys
            ),
            CyberBadge(
                id = "badge_python",
                title = "Python Ético",
                description = "Completa el Módulo 2 de Python desde cero",
                unlocked = pythonLessonsDone
            ),
            CyberBadge(
                id = "badge_phishing",
                title = "Ojo Anti-Phishing",
                description = "Supera el simulador ¿Real o Phishing?",
                unlocked = "sim:phishing" in awardedKeys
            ),
            CyberBadge(
                id = "badge_websec",
                title = "Escudo Web",
                description = "Prueba y corrige SQLi/XSS en el Lab Web",
                unlocked = "sim:websec" in awardedKeys
            ),
            CyberBadge(
                id = "badge_forensics",
                title = "Analista EXIF",
                description = "Limpia metadatos GPS y extrae esteganografía",
                unlocked = "sim:metadata" in awardedKeys
            ),
            CyberBadge(
                id = "badge_ai_challenge",
                title = "Maestro de Retos IA",
                description = "Resuelve un reto generado por Gemini Flash",
                unlocked = solvedChallengesCount > 0
            ),
            CyberBadge(
                id = "badge_android_shield",
                title = "Escudo Android",
                description = "Completa el Checklist de Seguridad Real para Android",
                unlocked = androidChecklistDone || "android_checklist_all" in awardedKeys
            ),
            CyberBadge(
                id = "badge_forensic_cases",
                title = "Investigador Forense",
                description = "Resuelve los 3 Casos Prácticos de investigación",
                unlocked = solvedForensicCasesCount >= 3
            ),
            CyberBadge(
                id = "badge_ctf_hunter",
                title = "Cazador CTF",
                description = "Captura al menos 3 banderas FLAG{...} en la Arena CTF",
                unlocked = solvedCtfCount >= 3
            ),
            CyberBadge(
                id = "badge_packet_analyst",
                title = "Analista de Paquetes",
                description = "Audita los 8 paquetes en el Inspector Mini-Wireshark",
                unlocked = inspectedPacketsCount >= 8 || "pkt:all_complete" in awardedKeys
            ),
            CyberBadge(
                id = "badge_daily_soc",
                title = "Racha SOC",
                description = "Completa un Reto Diario cronometrado de 5 preguntas",
                unlocked = dailyRoundsCompleted > 0
            ),
            CyberBadge(
                id = "badge_ethical_pentester",
                title = "Auditor Ético Sandbox",
                description = "Captura banderas y completa 3 fichas de remediación ética",
                unlocked = pentestRemediatedCount >= 3
            ),
            CyberBadge(
                id = "badge_graduate",
                title = "Graduado CyberLab",
                description = "Aprueba el Examen Práctico Final (≥ 80%)",
                unlocked = certificateEarned || "final_exam_passed" in awardedKeys
            )
        )
    }

    fun getBlueTeamTemplates(): List<PythonTemplate> = listOf(
        PythonTemplate(
            id = "tpl_blueteam_logs",
            title = "Blue Team: Logs",
            levelLabel = "Módulo 8",
            description = "Analiza registros de acceso simulados y detecta ataques de fuerza bruta por IP.",
            code = """# Reto Blue Team: Detector de Fuerza Bruta en Logs
logs_acceso = [
    "10:01:02 | 192.168.1.10 | admin | OK",
    "10:02:11 | 192.168.1.88 | admin | FAIL",
    "10:02:13 | 192.168.1.88 | root  | FAIL",
    "10:02:15 | 192.168.1.88 | admin | FAIL",
    "10:02:17 | 192.168.1.88 | guest | FAIL",
    "10:04:00 | 192.168.1.15 | ana   | OK"
]

fallos_por_ip = {}
for linea in logs_acceso:
    partes = [p.strip() for p in linea.split("|")]
    ip = partes[1]
    estado = partes[3]
    if estado == "FAIL":
        fallos_por_ip[ip] = fallos_por_ip.get(ip, 0) + 1

print("=== Reporte Blue Team ===")
for ip, total in fallos_por_ip.items():
    if total >= 3:
        print("[ALERTA FUERZA BRUTA]", ip, "->", total, "fallos (Bloquear!)")
    else:
        print("[VIGILAR]", ip, "->", total, "fallos")
"""
        ),
        PythonTemplate(
            id = "tpl_blueteam_sha256",
            title = "Blue Team: SHA-256",
            levelLabel = "Módulo 8",
            description = "Calcula y compara hashes SHA-256 reales para verificar integridad de archivos.",
            code = """# Reto Blue Team: Verificador de Integridad SHA-256
import hashlib

archivo_oficial = "firewall=ON;encryption=WPA3_SAE;wps=OFF"
hash_esperado = hashlib.sha256(archivo_oficial.encode()).hexdigest()

archivos_en_router = {
    "config_actual.cfg": "firewall=ON;encryption=WPA3_SAE;wps=OFF",
    "config_sospechosa.cfg": "firewall=OFF;encryption=WEP;wps=ON"
}

print("Hash oficial:", hash_esperado[:24] + "...")
for nombre, contenido in archivos_en_router.items():
    huella = hashlib.sha256(contenido.encode()).hexdigest()
    if huella == hash_esperado:
        print("[ÍNTEGRO]", nombre)
    else:
        print("[ALTERADO]", nombre, "-> Hash distinto!")
"""
        )
    )

    fun getCheatSheetItems(): List<CheatSheetItem> = listOf(
        CheatSheetItem(
            id = "cs_ifconfig",
            title = "ifconfig — Ver tu IP y red actual",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "ifconfig",
            explanation = "Muestra tus tarjetas de red (como wlan0), tu dirección IP local (192.168.1.10), máscara de subred y puerta de enlace.",
            tip = "Úsalo primero para saber en qué red estás conectado antes de hacer pruebas.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_ping",
            title = "ping — Comprobar si un equipo responde",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "ping 192.168.1.254",
            explanation = "Envía paquetes de prueba (ICMP) a una IP para verificar si está encendida, alcanzable y cuánto tarda en responder.",
            tip = "Si un equipo está bloqueado en el Firewall del módem, el ping fallará.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_arp",
            title = "arp -a — Tabla de IPs y direcciones MAC",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "arp -a",
            explanation = "Lista las direcciones IP locales junto con la dirección física (MAC) y fabricante de cada dispositivo visto recientemente.",
            tip = "Ideal para detectar adaptadores desconocidos o MACs sospechosas en tu Wi-Fi.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_nmap_net",
            title = "nmap 192.168.1.0/24 — Escanear la red",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "nmap 192.168.1.0/24",
            explanation = "Descubre todos los dispositivos activos dentro de tu subred doméstica y resume qué puertos tienen abiertos.",
            tip = "En CyberLab ejecuta este comando para completar la Misión 1 del módem.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_nmap_sv",
            title = "nmap -sV <ip> — Detectar servicios y riesgos",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "nmap -sV 192.168.1.45",
            explanation = "Inspecciona en detalle los puertos abiertos de una IP específica e identifica qué servicio corre en cada puerto.",
            tip = "Prueba con 192.168.1.45 para ver el puerto 23 (Telnet) abierto en la cámara.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_curl_router",
            title = "curl 192.168.1.254 — Revisar panel HTTP",
            category = CheatSheetCategory.DEFENSE,
            commandOrCode = "curl 192.168.1.254",
            explanation = "Consulta las cabeceras y estado de seguridad del panel web de tu módem virtual sin abrir un navegador.",
            tip = "Te confirma al instante si siguen activas la clave por defecto o la gestión WAN.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_nslookup",
            title = "nslookup — Consultar resolución DNS",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "nslookup casita.local",
            explanation = "Pregunta al servidor DNS del módem (puerto 53) qué dirección IP corresponde a un nombre de dominio.",
            tip = "Útil para verificar que tu DNS local no esté apuntando a direcciones falsas.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_whois_domain",
            title = "whois — Información de registro de dominio",
            category = CheatSheetCategory.TERMUX,
            commandOrCode = "whois cloudflare.com",
            explanation = "Consulta datos públicos de registro de un dominio (registrador, fechas de vigencia y servidores de nombres NS) directamente en Termux.",
            tip = "Si Termux indica que whois no existe, instálalo con: pkg install whois -y.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_curl_headers",
            title = "curl -I — Auditar cabeceras HTTP reales",
            category = CheatSheetCategory.TERMUX,
            commandOrCode = "curl -I https://cloudflare.com",
            explanation = "Realiza una petición HEAD real para inspeccionar cabeceras de seguridad como HSTS, CSP y Server sin descargar el cuerpo completo.",
            tip = "Ideal para ejecutar en Termux Real y comprobar la configuración HTTPS de tus propios sitios.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_termux_update",
            title = "pkg update — Actualizar catálogo en Termux",
            category = CheatSheetCategory.TERMUX,
            commandOrCode = "pkg update -y",
            explanation = "Descarga la lista más reciente de herramientas oficiales disponibles dentro de Termux en Android.",
            tip = "Ejecútalo siempre antes de instalar nuevas herramientas para evitar errores de versión.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_termux_nmap",
            title = "pkg install nmap — Instalar escáner en Termux",
            category = CheatSheetCategory.TERMUX,
            commandOrCode = "pkg install nmap -y",
            explanation = "Instala el escáner de redes Nmap en tu terminal Termux para auditar únicamente tu propia red local.",
            tip = "Puedes practicar los mismos comandos de Nmap aquí en CyberLab sin salir de la app.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_termux_storage",
            title = "termux-setup-storage — Carpeta compartida",
            category = CheatSheetCategory.TERMUX,
            commandOrCode = "termux-setup-storage",
            explanation = "Conecta Termux de forma segura con tus carpetas de descargas para guardar reportes de auditoría.",
            tip = "Solo concede acceso cuando realmente necesites exportar o leer archivos propios.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_py_vars_list",
            title = "Listas y bucles for en Python",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "puertos = [22, 23, 80, 443]\nfor p in puertos:\n    print(\"Puerto:\", p)",
            explanation = "Una lista [] guarda varios elementos ordenados; el bucle 'for' recorre cada uno automáticamente sin repetir código.",
            tip = "En Python la indentación (4 espacios con TAB) define qué código va dentro del bucle.",
            targetTab = PracticeTarget.PYTHON
        ),
        CheatSheetItem(
            id = "cs_py_dict_if",
            title = "Diccionarios {} y condicional if/else",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "servicios = {23: \"Telnet\", 443: \"HTTPS\"}\nfor p, s in servicios.items():\n    if p == 23:\n        print(\"[ALERTA]\", s)\n    else:\n        print(\"[OK]\", s)",
            explanation = "Los diccionarios relacionan clave y valor (puerto -> nombre). Con 'if' tomas decisiones según si un puerto es riesgoso.",
            tip = "Usa .items() para recorrer clave y valor al mismo tiempo.",
            targetTab = PracticeTarget.PYTHON
        ),
        CheatSheetItem(
            id = "cs_py_def",
            title = "Funciones def y len()",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "def es_clave_larga(clave):\n    return len(clave) >= 12\n\nprint(\"admin:\", es_clave_larga(\"admin\"))\nprint(\"segura:\", es_clave_larga(\"C4s4Lab_2026!\"))",
            explanation = "Con 'def' creas bloques reutilizables. 'len()' mide cuántos caracteres tiene una contraseña.",
            tip = "Siempre exige al menos 12 caracteres para claves de router o cuentas importantes.",
            targetTab = PracticeTarget.PYTHON
        ),
        CheatSheetItem(
            id = "cs_py_sha256",
            title = "hashlib.sha256 — Verificar integridad",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "import hashlib\nprint(hashlib.sha256(\"CyberLab\".encode()).hexdigest())",
            explanation = "Calcula la huella digital SHA-256 única de cualquier texto o archivo para comprobar que nadie lo modificó.",
            tip = "Compara siempre el hash completo con el oficial antes de confiar en un archivo.",
            targetTab = PracticeTarget.PYTHON
        )
    )

    fun getPhishingCases(): List<PhishingCase> = listOf(
        PhishingCase(
            id = "ph_1",
            channel = "Correo Electrónico",
            sender = "soporte@banc0-seguro-alerta.com",
            subject = "URGENTE: Tu cuenta será suspendida en 2 horas",
            body = "Detectamos un acceso no autorizado. Verifica tu identidad y contraseña inmediatamente aquí para evitar el bloqueo definitivo.",
            visibleLinkText = "https://www.mibanco.com/verificar",
            urlPreview = "http://banc0-seguro-alerta.com/verificar-clave",
            isPhishing = true,
            expectedSignals = setOf(
                PhishingSignal.FAKE_DOMAIN,
                PhishingSignal.URGENCY_FEAR,
                PhishingSignal.INSECURE_HTTP_OR_FILE
            ),
            redFlags = listOf(
                "Typosquatting: escribe 'banc0' con cero en lugar de 'o'",
                "Usa HTTP sin cifrado (sin candado HTTPS)",
                "Presiona con urgencia artificial ('2 horas')"
            ),
            explanation = "Es Phishing clásico: combina dominio falso ('banc0'), HTTP inseguro y miedo para robar tu contraseña."
        ),
        PhishingCase(
            id = "ph_2",
            channel = "Notificación Web",
            sender = "no-reply@accounts.google.com",
            subject = "Nuevo inicio de sesión en dispositivo Pixel",
            body = "Se inició sesión en tu cuenta. Si fuiste tú, no necesitas hacer nada. Si no fuiste tú, revisa tu actividad entrando desde la configuración de tu cuenta.",
            visibleLinkText = "https://myaccount.google.com/security-checkup",
            urlPreview = "https://myaccount.google.com/security-checkup",
            isPhishing = false,
            expectedSignals = emptySet(),
            redFlags = listOf(
                "Dominio oficial exacto: accounts.google.com y myaccount.google.com",
                "Usa HTTPS válido y sin redirecciones ocultas",
                "No pide contraseña por enlace ni amenaza con cierre inmediato"
            ),
            explanation = "Es Legítimo: el dominio raíz es exactamente google.com y te invita a revisar tu cuenta sin pedir contraseñas en un formulario sospechoso."
        ),
        PhishingCase(
            id = "ph_3",
            channel = "SMS / Mensajería",
            sender = "+34 600 918 221",
            subject = "Paquete retenido en aduana",
            body = "Tu envío está retenido por falta de pago de 1,99 EUR. Paga aquí ahora o se devolverá hoy mismo.",
            visibleLinkText = "Rastrear y pagar envío ahora",
            urlPreview = "https://bit.ly/3xPaqueteUrgente",
            isPhishing = true,
            expectedSignals = setOf(
                PhishingSignal.REDIRECT_OR_SHORTENER,
                PhishingSignal.URGENCY_FEAR
            ),
            redFlags = listOf(
                "Remitente móvil personal desconocido",
                "Enlace acortado (bit.ly) que oculta la redirección final",
                "Presiona con devolución inmediata hoy mismo"
            ),
            explanation = "Es Smishing (Phishing por SMS): busca capturar los datos de tu tarjeta usando un cobro mínimo, urgencia y un enlace acortado."
        ),
        PhishingCase(
            id = "ph_4",
            channel = "Alerta Técnica Simulada",
            sender = "admin@router-actualizacion-192.xyz",
            subject = "Actualización obligatoria de Firmware Módem",
            body = "Descarga e instala este archivo urgente para corregir el Wi-Fi de tu casa e ingresa tu clave de administrador.",
            visibleLinkText = "Descargar actualización oficial router",
            urlPreview = "http://router-actualizacion-192.xyz/firmware.exe",
            isPhishing = true,
            expectedSignals = setOf(
                PhishingSignal.FAKE_DOMAIN,
                PhishingSignal.URGENCY_FEAR,
                PhishingSignal.INSECURE_HTTP_OR_FILE
            ),
            redFlags = listOf(
                "Dominio externo .xyz imitando la IP local 192.168.x.x",
                "Pide descargar un ejecutable sospechoso (.exe) por HTTP",
                "Los routers se actualizan desde su panel local oficial, nunca por correo"
            ),
            explanation = "Es Phishing / Malware: ningún fabricante te envía firmware ejecutable por correo desde un dominio .xyz."
        ),
        PhishingCase(
            id = "ph_5",
            channel = "Correo Corporativo Simulado",
            sender = "facturacion@pagos-clientes.top",
            subject = "Confirmación de factura vencida · Último aviso",
            body = "Haz clic en el enlace oficial de tu portal bancario para cancelar el cargo automático programado para esta noche.",
            visibleLinkText = "https://portal.banco-nacional.com/cancelar",
            urlPreview = "https://banco-nacional.com.acceso-seguro.top/redir?next=robo-sesion",
            isPhishing = true,
            expectedSignals = setOf(
                PhishingSignal.FAKE_DOMAIN,
                PhishingSignal.REDIRECT_OR_SHORTENER,
                PhishingSignal.URGENCY_FEAR
            ),
            redFlags = listOf(
                "El texto visible dice banco-nacional.com, pero el dominio real es acceso-seguro.top",
                "Usa parámetro de redirección (?next=...) hacia una página falsa",
                "Crea presión con un cargo automático 'esta noche'"
            ),
            explanation = "Es Phishing con redirección y subdominio engañoso: siempre inspecciona el destino real del enlace antes de pulsar."
        ),
        PhishingCase(
            id = "ph_6",
            channel = "Aviso Interno",
            sender = "seguridad@cyberlab.edu",
            subject = "Recordatorio mensual de cambio de clave Wi-Fi",
            body = "Recuerda revisar los dispositivos conectados en tu router local 192.168.1.254 y mantener activo WPA2-AES o WPA3.",
            visibleLinkText = "https://cyberlab.edu/guias/hardening-wifi",
            urlPreview = "https://cyberlab.edu/guias/hardening-wifi",
            isPhishing = false,
            expectedSignals = emptySet(),
            redFlags = listOf(
                "Consejo educativo preventivo sin redirecciones ocultas",
                "Dominio coherente y HTTPS",
                "No solicita contraseñas, PIN ni descargas urgentes"
            ),
            explanation = "Es Legítimo: es un recordatorio educativo seguro que coincide con su dominio oficial y no pide credenciales."
        )
    )

    fun getSamplePhotos(): List<SamplePhotoFile> = listOf(
        SamplePhotoFile(
            id = "photo_home",
            filename = "foto_vacaciones_casa.jpg",
            description = "Foto tomada en la sala antes de salir de viaje",
            camera = "Pixel 8 Pro · f/1.7 · 1/120s",
            timestamp = "2026-12-04 18:42:10",
            gpsLocation = "19.4326° N, 99.1332° W (Domicilio privado)",
            software = "Android Camera 9.4",
            hiddenStegoMessage = null,
            riskSummary = "RIESGO ALTO DE PRIVACIDAD: Revela dirección GPS exacta y confirma cuándo la casa puede estar vacía."
        ),
        SamplePhotoFile(
            id = "photo_stego",
            filename = "imagen_reto_estego.png",
            description = "Fondo de pantalla aparentemente normal enviado en un ejercicio",
            camera = "Sin datos de cámara",
            timestamp = "2026-12-05 09:15:00",
            gpsLocation = "Sin coordenadas GPS",
            software = "CyberLab StegoEncoder v1",
            hiddenStegoMessage = "FLAG_ETICA{CyberLab_Defensa_LSB_2026}",
            riskSummary = "AVISO FORENSE: Se detectó alteración en el canal LSB (Bit Menos Significativo) con un mensaje oculto."
        ),
        SamplePhotoFile(
            id = "photo_clean",
            filename = "captura_trabajo.png",
            description = "Captura de pantalla de presentación educativa",
            camera = "N/A (Captura digital)",
            timestamp = "2026-12-05 11:00:00",
            gpsLocation = "Sin coordenadas GPS",
            software = "System Screenshot",
            hiddenStegoMessage = null,
            riskSummary = "RIESGO BAJO: No contiene GPS, aunque muestra marca temporal y herramienta de captura."
        )
    )
}
