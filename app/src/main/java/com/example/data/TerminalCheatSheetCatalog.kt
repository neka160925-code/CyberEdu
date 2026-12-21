package com.example.data

import com.example.model.ActiveLessonLab

data class TerminalCheatEntry(
    val id: String,
    val title: String,
    val syntax: String,
    val exampleCommand: String,
    val explanation: String,
    val categoryTag: String
)

data class ModuleCheatSheetGroup(
    val moduleId: String,
    val moduleTitle: String,
    val entries: List<TerminalCheatEntry>
)

/**
 * Curated, defensive, module-aware terminal command cheat sheet and incomplete-command helper
 * so students always know the exact syntax and can insert examples with one tap.
 */
object TerminalCheatSheetCatalog {

    private val groupsByModule: Map<String, ModuleCheatSheetGroup> = listOf(
        ModuleCheatSheetGroup(
            moduleId = "mod1",
            moduleTitle = "Módulo 1 · Redes e Internet",
            entries = listOf(
                TerminalCheatEntry("m1_ifconfig", "Ver IP local y Wi-Fi", "ifconfig  |  ip a", "ifconfig", "Muestra tu dirección IP (192.168.1.10), máscara y gateway.", "Red"),
                TerminalCheatEntry("m1_ping", "Probar conectividad ICMP", "ping <direccion_ip>", "ping 192.168.1.254", "Comprueba si el gateway o un equipo responde y mide la latencia.", "Diagnóstico"),
                TerminalCheatEntry("m1_trace", "Trazar saltos de red", "traceroute <destino>", "traceroute 8.8.8.8", "Muestra cada router por el que pasa tu tráfico hasta el destino.", "Rutas"),
                TerminalCheatEntry("m1_ss", "Ver puertos abiertos locales", "ss -tulnp", "ss -tulnp", "Lista los puertos TCP/UDP en escucha y el programa asociado.", "Puertos"),
                TerminalCheatEntry("m1_arp", "Consultar tabla ARP (IP-MAC)", "arp -a  |  ip neigh", "arp -a", "Relaciona cada dirección IP local con su dirección física MAC.", "Capa 2"),
                TerminalCheatEntry("m1_nslookup", "Consultar resolución DNS", "nslookup <dominio>", "nslookup casita.local", "Traduce un nombre de dominio a su dirección IP.", "DNS")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod2",
            moduleTitle = "Módulo 2 · Python Defensivo",
            entries = listOf(
                TerminalCheatEntry("m2_cat", "Leer código de un script", "cat <archivo.py>", "cat parse_ips.py", "Imprime en consola el contenido completo del archivo.", "Lectura"),
                TerminalCheatEntry("m2_py", "Ejecutar script Python", "python3 <script.py>", "python3 parse_ips.py", "Corre scripts de auditoría y análisis de logs del laboratorio.", "Python"),
                TerminalCheatEntry("m2_grep", "Buscar alertas en registros", "grep <patron> <archivo>", "grep FAIL auth.log", "Filtra solo las líneas que contienen la palabra clave indicada.", "Logs"),
                TerminalCheatEntry("m2_sha", "Verificar integridad SHA-256", "sha256sum <archivo>", "sha256sum parse_ips.py", "Genera la huella digital única para comprobar si un archivo cambió.", "Integridad"),
                TerminalCheatEntry("m2_chmod", "Restringir permisos de archivo", "chmod <modo> <archivo>", "chmod 700 audit_ports.py", "Limita quién puede leer, editar o ejecutar un script o configuración.", "Permisos")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod3",
            moduleTitle = "Módulo 3 · Auditoría Simulada",
            entries = listOf(
                TerminalCheatEntry("m3_nmap_net", "Inventariar subred local", "nmap <subred/mascara>", "nmap 192.168.1.0/24", "Descubre todos los dispositivos activos dentro de CasaLab_WiFi.", "Inventario"),
                TerminalCheatEntry("m3_nmap_sv", "Auditar servicios y versiones", "nmap -sV <ip>", "nmap -sV 192.168.1.254", "Detecta puertos abiertos y versión del servicio que corre en ellos.", "Puertos"),
                TerminalCheatEntry("m3_curl", "Inspeccionar panel HTTP", "curl -I <ip_o_url>", "curl -I 192.168.1.254", "Consulta las cabeceras HTTP y el estado del panel del router.", "HTTP"),
                TerminalCheatEntry("m3_iwlist", "Auditar perfil Wi-Fi", "iwlist wlan0 scan", "iwlist wlan0 scan", "Revisa el cifrado (WPA2/WPA3) y si WPS sigue activo.", "Wi-Fi"),
                TerminalCheatEntry("m3_ufw_ip", "Bloquear IP sospechosa", "ufw deny from <ip>", "ufw deny from 192.168.1.88", "Bloquea el tráfico entrante desde un equipo no autorizado.", "Firewall")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod4",
            moduleTitle = "Módulo 4 · Hardening y Defensa",
            entries = listOf(
                TerminalCheatEntry("m4_ufw_status", "Ver reglas del firewall UFW", "ufw status", "ufw status", "Muestra si el firewall está activo y qué puertos permite o bloquea.", "Firewall"),
                TerminalCheatEntry("m4_ufw_deny", "Bloquear puerto TCP/UDP", "ufw deny <puerto>/tcp", "ufw deny 23/tcp", "Cierra el tráfico entrante hacia un puerto innecesario o inseguro.", "Firewall"),
                TerminalCheatEntry("m4_ufw_wan", "Cerrar administración WAN", "ufw deny 8080/tcp", "ufw deny 8080/tcp", "Bloquea el acceso remoto al puerto administrativo 8080.", "Hardening"),
                TerminalCheatEntry("m4_systemctl", "Detener servicio innecesario", "systemctl <accion> <servicio>", "systemctl disable telnet", "Controla servicios del sistema (status, stop, disable, reload).", "Servicios"),
                TerminalCheatEntry("m4_chmod", "Proteger archivo de config", "chmod 600 <archivo>", "chmod 600 router_config.cfg", "Permite lectura/escritura únicamente al usuario propietario.", "Permisos"),
                TerminalCheatEntry("m4_iptables", "Ver tabla de reglas iptables", "iptables -L", "iptables -L", "Muestra las cadenas INPUT y políticas activas del kernel.", "Firewall")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod5",
            moduleTitle = "Módulo 5 · Correo, DNS y TLS",
            entries = listOf(
                TerminalCheatEntry("m5_dig", "Consultar registros SPF/DMARC", "dig txt <dominio>", "dig txt cyberlab.edu", "Verifica políticas DNS que previenen suplantación de correo.", "DNS"),
                TerminalCheatEntry("m5_openssl", "Auditar certificado TLS", "openssl x509 -in <cert.pem> -text -noout", "openssl x509 -in cert_portal.pem -text -noout", "Inspecciona emisor, vigencia y algoritmo de un certificado digital.", "TLS"),
                TerminalCheatEntry("m5_cat_eml", "Inspeccionar cabeceras de correo", "cat correo_muestra.eml", "cat correo_muestra.eml", "Permite verificar Return-Path, SPF y dominio real del remitente.", "Phishing"),
                TerminalCheatEntry("m5_tcpdump", "Distinguir HTTP vs TLS", "tcpdump -i wlan0", "tcpdump -i wlan0", "Observa qué tráfico viaja cifrado (TLSv1.3) vs texto plano.", "Tráfico")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod6",
            moduleTitle = "Módulo 6 · Seguridad Web",
            entries = listOf(
                TerminalCheatEntry("m6_curl_i", "Auditar cabeceras web", "curl -I <url>", "curl -I portal.local", "Comprueba si existen HSTS, CSP, X-Frame-Options y cookies seguras.", "HTTP"),
                TerminalCheatEntry("m6_cat_hdr", "Revisar config de cabeceras", "cat web_headers.conf", "cat web_headers.conf", "Muestra la configuración actual de cabeceras defensivas.", "Config"),
                TerminalCheatEntry("m6_grep_sql", "Auditar consultas en código", "grep -n SELECT <archivo.py>", "grep -n SELECT db_query.py", "Ubica consultas SQL para confirmar si están parametrizadas.", "Código"),
                TerminalCheatEntry("m6_sed", "Aplicar endurecimiento con sed", "sed -i 's/anterior/nuevo/' <archivo>", "sed -i 's/off/on/' nginx_sec.conf", "Actualiza una directiva de configuración directamente en el archivo.", "Parche")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod7",
            moduleTitle = "Módulo 7 · Metadatos y Forense",
            entries = listOf(
                TerminalCheatEntry("m7_exif", "Ver metadatos EXIF/GPS", "exiftool <archivo>", "exiftool foto_casa.jpg", "Detecta cámara, autor, rutas internas y coordenadas GPS ocultas.", "Metadatos"),
                TerminalCheatEntry("m7_exif_clean", "Limpiar todos los metadatos", "exiftool -all= <archivo>", "exiftool -all= foto_casa.jpg", "Elimina metadatos sensibles antes de compartir una foto o PDF.", "Limpieza"),
                TerminalCheatEntry("m7_file", "Verificar tipo real de archivo", "file <archivo>", "file muestra_cv.pdf", "Inspecciona los Magic Bytes para detectar extensiones falsas.", "Forense"),
                TerminalCheatEntry("m7_xxd", "Ver bytes mágicos en Hex", "xxd <archivo>", "xxd muestra_cv.pdf", "Muestra el encabezado hexadecimal real del archivo.", "Hex"),
                TerminalCheatEntry("m7_strings", "Extraer cadenas legibles", "strings <archivo>", "strings foto_casa.jpg", "Encuentra texto embebido o comentarios anexados en binarios.", "Análisis"),
                TerminalCheatEntry("m7_sha", "Generar huella SHA-256", "sha256sum <archivo>", "sha256sum foto_casa.jpg", "Sella la integridad forense antes y después de sanitizar.", "Integridad")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod8",
            moduleTitle = "Módulo 8 · Blue Team y Logs",
            entries = listOf(
                TerminalCheatEntry("m8_grep", "Filtrar fallos en auth.log", "grep <patron> auth.log", "grep FAIL auth.log", "Detecta intentos fallidos repetidos de autenticación.", "SIEM"),
                TerminalCheatEntry("m8_py_bf", "Ejecutar detector fuerza bruta", "python3 bruteforce_detector.py", "python3 bruteforce_detector.py", "Analiza umbrales de fallos por IP en segundos.", "Automatización"),
                TerminalCheatEntry("m8_py_fim", "Comprobar integridad FIM", "python3 fim_baseline.py", "python3 fim_baseline.py", "Compara hashes SHA-256 contra la línea base oficial.", "FIM"),
                TerminalCheatEntry("m8_f2b", "Consultar cárceles Fail2Ban", "fail2ban-client status", "fail2ban-client status", "Muestra protección activa contra intentos repetidos de acceso.", "Defensa")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod9",
            moduleTitle = "Módulo 9 · Seguridad Móvil Android",
            entries = listOf(
                TerminalCheatEntry("m9_manifest", "Auditar permisos en Manifest", "grep permission app_manifest.xml", "grep permission app_manifest.xml", "Revisa permisos críticos como Accesibilidad o SMS.", "Android"),
                TerminalCheatEntry("m9_prefs", "Buscar fugas en SharedPreferences", "cat shared_prefs_audit.xml", "cat shared_prefs_audit.xml", "Detecta tokens o claves guardadas sin cifrar.", "OWASP M9"),
                TerminalCheatEntry("m9_netsec", "Auditar Network Security Config", "cat network_security_config.xml", "cat network_security_config.xml", "Verifica cleartextTrafficPermitted=false y Certificate Pinning.", "TLS Móvil"),
                TerminalCheatEntry("m9_adb_dev", "Comprobar depuración ADB", "adb devices", "adb devices", "Lista dispositivos conectados con depuración USB activa.", "ADB"),
                TerminalCheatEntry("m9_adb_kill", "Cerrar servidor ADB local", "adb kill-server", "adb kill-server", "Detiene el demonio ADB para reducir exposición física.", "Hardening")
            )
        ),
        ModuleCheatSheetGroup(
            moduleId = "mod10",
            moduleTitle = "Módulo 10 · 🌐 Auditoría Web y OWASP Lab",
            entries = listOf(
                TerminalCheatEntry("m10_gobuster", "Enumerar directorios ocultos", "gobuster dir -u <url> -w common.txt", "gobuster dir -u http://portal-auditoria.lab -w common.txt", "Descubre rutas expuestas como /admin, /.env y /respaldo.", "OWASP A05"),
                TerminalCheatEntry("m10_curl_head", "Confirmar exposición con HEAD", "curl -I <url_recurso>", "curl -I http://portal-auditoria.lab/.env", "Comprueba si /.env responde 200 OK (expuesto) o 403 Forbidden.", "HTTP HEAD"),
                TerminalCheatEntry("m10_sed_nginx", "Bloquear rutas en Nginx", "sed -i 's/autoindex on/autoindex off/' nginx_portal.conf", "sed -i 's/autoindex on/autoindex off/' nginx_portal.conf", "Desactiva autoindex y bloquea /.env, /admin y /respaldo con 403.", "Mitigación"),
                TerminalCheatEntry("m10_idor", "Auditar control de acceso (IDOR)", "curl -i <url>/perfil?user_id=<id>", "curl -i http://portal-auditoria.lab/perfil?user_id=101", "Comprueba si el servidor valida propiedad al cambiar user_id.", "OWASP A01"),
                TerminalCheatEntry("m10_sed_idor", "Activar validación de dueño", "sed -i 's/ENFORCE_OWNER_CHECK=false/ENFORCE_OWNER_CHECK=true/' access_control.conf", "sed -i 's/ENFORCE_OWNER_CHECK=false/ENFORCE_OWNER_CHECK=true/' access_control.conf", "Obliga al backend a validar sesión vs propietario (403 Forbidden).", "Mitigación"),
                TerminalCheatEntry("m10_sqli_test", "Diagnosticar entrada en buscador", "curl -i \"<url>/buscar?q=audit'\"", "curl -i \"http://portal-auditoria.lab/buscar?q=audit'\"", "Detecta errores SQL por falta de consultas parametrizadas.", "OWASP A03"),
                TerminalCheatEntry("m10_grep_db", "Localizar consulta en db_portal.py", "grep -n SELECT db_portal.py", "grep -n SELECT db_portal.py", "Encuentra la línea exacta de la consulta SQL concatenada.", "Código"),
                TerminalCheatEntry("m10_sed_db", "Activar consultas parametrizadas", "sed -i 's/PARAMETRIZED=false/PARAMETRIZED=true/' db_portal.py", "sed -i 's/PARAMETRIZED=false/PARAMETRIZED=true/' db_portal.py", "Habilita Prepared Statements (`WHERE titulo LIKE ?`) y escape HTML.", "Mitigación"),
                TerminalCheatEntry("m10_curl_v", "Auditar cabeceras y cookies", "curl -v <url>/login", "curl -v http://portal-auditoria.lab/login", "Muestra HSTS, CSP, X-Frame-Options y atributos Set-Cookie.", "Cabeceras"),
                TerminalCheatEntry("m10_sed_hdr", "Endurecer cabeceras y cookies", "sed -i 's/HARDENED_HEADERS=false/HARDENED_HEADERS=true/' portal_headers.conf", "sed -i 's/HARDENED_HEADERS=false/HARDENED_HEADERS=true/' portal_headers.conf", "Activa HSTS, CSP, X-Frame-Options: DENY y HttpOnly; Secure; SameSite.", "Hardening")
            )
        )
    ).associateBy { it.moduleId }

    fun resolveModuleId(lessonId: String?): String {
        if (lessonId.isNullOrBlank()) return "mod1"
        val match = Regex("^m(\\d+)_").find(lessonId.lowercase())
        val modNum = match?.groupValues?.getOrNull(1) ?: return "mod1"
        val key = "mod$modNum"
        return if (key in groupsByModule) key else "mod1"
    }

    fun getModuleGroup(lessonId: String?): ModuleCheatSheetGroup {
        val modId = resolveModuleId(lessonId)
        return groupsByModule[modId] ?: groupsByModule.getValue("mod1")
    }

    fun getAllGroups(): List<ModuleCheatSheetGroup> =
        (1..10).mapNotNull { groupsByModule["mod$it"] }

    /**
     * Detects when a student types an incomplete base command (e.g. just `ufw`, `ufw deny`, `curl`, `nmap`)
     * and builds a clear, helpful Spanish suggestion with syntax + ready example right in the terminal.
     */
    fun buildIncompleteCommandGuidance(
        rawCommand: String,
        activeLab: ActiveLessonLab? = null
    ): String? {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return null
        val rawParts = trimmed.split(Regex("\\s+"))
        val parts = if (rawParts.firstOrNull()?.equals("sudo", ignoreCase = true) == true && rawParts.size > 1) {
            rawParts.drop(1)
        } else {
            rawParts
        }
        val cmd = parts.firstOrNull()?.lowercase().orEmpty()
        val args = parts.drop(1)

        val currentRef = activeLab?.currentPhase?.referenceCommand?.takeIf { it.isNotBlank() }
        val contextHint = if (currentRef != null && currentRef.lowercase().startsWith(cmd)) {
            "\n🎯 Para el paso actual prueba: $currentRef"
        } else {
            ""
        }

        return when {
            cmd == "ufw" && args.isEmpty() ->
                "💡 Comando incompleto: 'ufw' necesita una acción (status, enable, allow o deny).\n" +
                    "  • Sintaxis: ufw deny <puerto>/tcp  |  ufw deny from <ip>  |  ufw status\n" +
                    "  • Ejemplo:  ufw deny 23/tcp$contextHint\n" +
                    "  • Tip: Toca '📖 Chuleta' arriba para ver e insertar comandos listos."

            cmd == "ufw" && args.size == 1 && args[0].lowercase() in setOf("deny", "allow", "reject") ->
                "💡 Te falta indicar el puerto o la IP después de 'ufw ${args[0]}'.\n" +
                    "  • Sintaxis: ufw ${args[0]} <puerto>/tcp  o  ufw ${args[0]} from <ip>\n" +
                    "  • Ejemplo:  ufw ${args[0]} 23/tcp$contextHint"

            cmd == "nmap" && args.isEmpty() ->
                "💡 Comando incompleto: 'nmap' necesita una IP o subred objetivo.\n" +
                    "  • Sintaxis: nmap <subred/mascara>  |  nmap -sV <ip>\n" +
                    "  • Ejemplo:  nmap 192.168.1.0/24  o  nmap -sV 192.168.1.254$contextHint"

            cmd == "nmap" && args.all { it.startsWith("-") } ->
                "💡 Agregaste opciones (${args.joinToString(" ")}), pero falta la IP o subred objetivo al final.\n" +
                    "  • Ejemplo:  nmap ${args.joinToString(" ")} 192.168.1.254$contextHint"

            cmd == "curl" && args.isEmpty() ->
                "💡 Comando incompleto: 'curl' necesita la URL o IP que quieres inspeccionar.\n" +
                    "  • Sintaxis: curl -I <url>  (cabeceras)  |  curl -v <url>  (detallado)\n" +
                    "  • Ejemplo:  curl -I 192.168.1.254  o  curl -v http://portal-auditoria.lab/login$contextHint"

            cmd == "curl" && args.all { it.startsWith("-") } ->
                "💡 Falta la dirección web o IP después de '${args.joinToString(" ")}'.\n" +
                    "  • Ejemplo:  curl ${args.joinToString(" ")} http://portal-auditoria.lab/.env$contextHint"

            cmd == "gobuster" && args.isEmpty() ->
                "💡 Comando incompleto: 'gobuster' necesita el modo (dir), la URL (-u) y el diccionario (-w).\n" +
                    "  • Sintaxis: gobuster dir -u <url> -w <diccionario>\n" +
                    "  • Ejemplo:  gobuster dir -u http://portal-auditoria.lab -w common.txt$contextHint"

            cmd == "grep" && args.filter { !it.startsWith("-") }.size < 2 ->
                "💡 Comando incompleto: 'grep' necesita 2 datos: qué texto buscar y en qué archivo.\n" +
                    "  • Sintaxis: grep <palabra> <archivo>\n" +
                    "  • Ejemplo:  grep FAIL auth.log  o  grep -n SELECT db_portal.py$contextHint"

            cmd == "cat" && args.isEmpty() ->
                "💡 Comando incompleto: 'cat' necesita el nombre del archivo a leer.\n" +
                    "  • Sintaxis: cat <archivo>\n" +
                    "  • Ejemplo:  cat router_config.cfg  (usa 'ls' para ver archivos)$contextHint"

            cmd == "chmod" && args.size < 2 ->
                "💡 Comando incompleto: 'chmod' necesita los permisos numéricos y el archivo.\n" +
                    "  • Sintaxis: chmod <permisos> <archivo>\n" +
                    "  • Ejemplo:  chmod 600 router_config.cfg$contextHint"

            cmd == "sed" && args.size < 2 ->
                "💡 Comando incompleto: 'sed' necesita la expresión de reemplazo y el archivo.\n" +
                    "  • Sintaxis: sed -i 's/valor_actual/valor_nuevo/' <archivo>\n" +
                    "  • Ejemplo:  sed -i 's/autoindex on/autoindex off/' nginx_portal.conf$contextHint"

            cmd == "systemctl" && args.size < 2 ->
                "💡 Comando incompleto: 'systemctl' necesita la acción y el nombre del servicio.\n" +
                    "  • Sintaxis: systemctl <status|stop|disable|reload> <servicio>\n" +
                    "  • Ejemplo:  systemctl status sshd  o  systemctl disable telnet$contextHint"

            cmd == "ping" && args.isEmpty() ->
                "💡 Comando incompleto: 'ping' necesita la dirección IP del equipo a comprobar.\n" +
                    "  • Sintaxis: ping <ip>\n" +
                    "  • Ejemplo:  ping 192.168.1.254$contextHint"

            cmd == "openssl" && args.isEmpty() ->
                "💡 Comando incompleto: indica el subcomando y archivo de certificado para 'openssl'.\n" +
                    "  • Sintaxis: openssl x509 -in <certificado.pem> -text -noout\n" +
                    "  • Ejemplo:  openssl x509 -in cert_portal.pem -text -noout$contextHint"

            cmd == "sha256sum" && args.isEmpty() ->
                "💡 Comando incompleto: 'sha256sum' necesita el archivo para calcular su huella.\n" +
                    "  • Sintaxis: sha256sum <archivo>\n" +
                    "  • Ejemplo:  sha256sum foto_casa.jpg$contextHint"

            cmd == "exiftool" && args.isEmpty() ->
                "💡 Comando incompleto: 'exiftool' necesita el archivo a inspeccionar o limpiar.\n" +
                    "  • Sintaxis: exiftool <archivo>  |  exiftool -all= <archivo>\n" +
                    "  • Ejemplo:  exiftool foto_casa.jpg$contextHint"

            (cmd == "python3" || cmd == "python") && args.isEmpty() ->
                "💡 Comando incompleto: indica el nombre del script .py a ejecutar.\n" +
                    "  • Sintaxis: python3 <script.py>\n" +
                    "  • Ejemplo:  python3 log_parser.py$contextHint"

            cmd == "adb" && args.isEmpty() ->
                "💡 Comando incompleto: indica la subacción defensiva para 'adb'.\n" +
                    "  • Sintaxis: adb devices  |  adb kill-server$contextHint"

            else -> null
        }
    }
}
