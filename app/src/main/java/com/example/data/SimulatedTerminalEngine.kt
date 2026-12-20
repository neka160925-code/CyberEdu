package com.example.data

import com.example.model.RouterLabState
import com.example.model.VirtualDevice

data class TerminalCommandResult(
    val output: String,
    val isError: Boolean = false,
    val shouldClear: Boolean = false,
    val triggeredNetworkScan: Boolean = false
)

object SimulatedTerminalEngine {

    fun execute(rawCommand: String, labState: RouterLabState): TerminalCommandResult {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) {
            return TerminalCommandResult(output = "")
        }

        val lowerAll = trimmed.lowercase()
        when {
            lowerAll.contains("10.10.20.11") ->
                return PentestSandboxRepository.executeSandboxCommand("pm_01_web_corp", trimmed)
            lowerAll.contains("10.10.20.22") ->
                return PentestSandboxRepository.executeSandboxCommand("pm_02_internal_api", trimmed)
            lowerAll.contains("10.10.20.33") || lowerAll.startsWith("sudo -l") ||
                lowerAll.contains("/etc/crontab") || lowerAll.contains("/var/backups/audit_flag") ->
                return PentestSandboxRepository.executeSandboxCommand("pm_03_linux_perms", trimmed)
        }

        val rawParts = trimmed.split(Regex("\\s+"))
        val effectiveParts = if (rawParts.firstOrNull()?.equals("sudo", ignoreCase = true) == true && rawParts.size > 1) {
            rawParts.drop(1)
        } else {
            rawParts
        }
        val cmd = effectiveParts[0].lowercase()
        val args = effectiveParts.drop(1)
        val virtualFiles = SimulatedTerminalLabFiles.buildVirtualFiles(labState)

        return when (cmd) {
            "clear", "cls" -> TerminalCommandResult(output = "", shouldClear = true)

            "help", "ayuda" -> TerminalCommandResult(
                output = """
                Comandos de administración, diagnóstico y hardening (CasaLab_WiFi):
                  ifconfig / ip         Muestra tu interfaz Wi-Fi, IP local y tabla de vecinos
                  ping <ip>             Verifica conectividad ICMP (ej. ping 192.168.1.254)
                  traceroute <destino>  Muestra saltos de red hasta el gateway o Internet
                  arp -a                Lista IPs y direcciones MAC en la red local
                  ss -tulnp / netstat   Muestra puertos y sockets en escucha
                  nmap 192.168.1.0/24   Escanea los dispositivos activos de la subred
                  nmap -sV <ip>         Inspecciona puertos y versiones de servicios
                  nslookup / dig <dom>  Consulta resolución DNS y registros TXT (SPF/DMARC)
                  curl -I <destino>     Inspecciona cabeceras HTTP/HTTPS de configuración
                  openssl x509 ...      Audita certificados TLS locales (cert_portal.pem)
                  tcpdump -i wlan0      Captura tráfico simulado (HTTP vs TLSv1.3)
                  ufw / iptables        Gestiona y audita reglas de firewall defensivo
                  systemctl <acc> <srv> Controla y audita servicios del sistema
                  iwlist wlan0 scan     Diagnostica perfil de cifrado inalámbrico Wi-Fi
                  ls / cat / grep       Lista, lee y filtra archivos y logs del laboratorio
                  chmod / passwd / sed  Endurece permisos, claves y archivos de configuración
                  sha256sum / file      Verifica integridad SHA-256 y firmas mágicas (Magic Bytes)
                  exiftool / strings    Audita y limpia metadatos EXIF/PDF en archivos
                  python3 <script.py>   Ejecuta scripts defensivos Blue Team del laboratorio
                  adb devices / kill-server  Audita y cierra depuración USB local
                  clear                 Limpia la pantalla de la terminal
                """.trimIndent()
            )

            "whoami" -> TerminalCommandResult("estudiante_etico")
            "id" -> TerminalCommandResult("uid=1000(estudiante_etico) gid=1000(cyberlab) groups=1000(cyberlab),27(audit)")
            "pwd" -> TerminalCommandResult("/home/estudiante_etico/cyberlab")
            "ls", "dir" -> TerminalCommandResult(
                """
                auth.log              router_config.cfg     sshd_config          notas_auditoria.txt
                foto_casa.jpg         documento_publico.pdf muestra_cv.pdf       correo_muestra.eml
                cert_portal.pem       web_headers.conf      nginx_sec.conf       mfa_policy.conf
                firmware_info.txt     ioc_feed.txt          reporte_auditoria.txt
                app_manifest.xml      shared_prefs_audit.xml network_security_config.xml
                parse_ips.py          filter_iocs.py        audit_ports.py       check_pass.py
                gen_report.py         db_query.py           log_parser.py        bruteforce_detector.py
                fim_baseline.py       ioc_correlator.py     playbook_soc.py
                """.trimIndent()
            )

            "cat", "head", "tail", "less" -> {
                val file = args.lastOrNull { !it.startsWith("-") }?.substringAfterLast('/')?.lowercase().orEmpty()
                val content = virtualFiles[file]
                if (content != null) {
                    TerminalCommandResult(content)
                } else {
                    TerminalCommandResult(
                        "$cmd: archivo '$file' no encontrado. Usa 'ls' para ver los archivos del laboratorio.",
                        isError = true
                    )
                }
            }

            "grep" -> {
                val nonFlags = args.filter { !it.startsWith("-") }
                if (nonFlags.size < 2) {
                    TerminalCommandResult("Uso: grep <patrón> <archivo> (ej. grep FAIL auth.log)", isError = true)
                } else {
                    val pattern = nonFlags[0].replace("\"", "").replace("'", "")
                    val file = nonFlags.last().substringAfterLast('/').lowercase()
                    val content = virtualFiles[file]
                    if (content != null) {
                        val lines = content.lines().filter { it.contains(pattern, ignoreCase = true) }
                        if (lines.isEmpty()) {
                            TerminalCommandResult("(Sin coincidencias para '$pattern' en $file)")
                        } else {
                            TerminalCommandResult(lines.joinToString("\n"))
                        }
                    } else {
                        TerminalCommandResult("grep: '$file' no encontrado. Usa 'ls' para ver archivos disponibles.", isError = true)
                    }
                }
            }

            "ifconfig", "ip" -> {
                val joinedArgs = args.joinToString(" ").lowercase()
                if (cmd == "ip" && (joinedArgs.contains("neigh") || joinedArgs.contains("neighbor"))) {
                    val sb = StringBuilder()
                    sb.appendLine("Tabla de vecinos IP (ip neigh):")
                    labState.devices.filter { !it.isBlocked }.forEach { d ->
                        sb.appendLine("${d.ip} dev wlan0 lladdr ${d.mac} REACHABLE  # ${d.hostname}")
                    }
                    TerminalCommandResult(sb.toString().trimEnd())
                } else {
                    TerminalCommandResult(
                        output = """
                        wlan0: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500
                                inet 192.168.1.10  netmask ${labState.subnetMask}  broadcast 192.168.1.255
                                ether dc:a6:32:4f:91:02  txqueuelen 1000  (Ethernet)
                                SSID: ${labState.ssid} | Gateway: ${labState.gatewayIp}
                                Cifrado actual: ${labState.encryption.displayName}
                        """.trimIndent()
                    )
                }
            }

            "traceroute", "tracepath" -> {
                val target = args.firstOrNull { !it.startsWith("-") } ?: "8.8.8.8"
                TerminalCommandResult(
                    """
                    $cmd hacia $target, 30 saltos máx:
                     1  CasaLab-Gateway (192.168.1.254)  1.8 ms  1.6 ms  1.7 ms
                     2  isp-nodo-regional.net (10.40.0.1)  9.4 ms  9.1 ms  9.3 ms
                     3  backbone-core.net (172.16.20.4)   18.2 ms 17.9 ms 18.0 ms
                     4  $target                           24.5 ms 24.1 ms 24.3 ms
                    """.trimIndent()
                )
            }

            "ss", "netstat" -> TerminalCommandResult(
                """
                Netid  State   Local Address:Port      Peer Address:Port   Proceso
                tcp    LISTEN  192.168.1.10:22         0.0.0.0:*           sshd (OpenSSH)
                tcp    ESTAB   192.168.1.10:51422      192.168.1.254:443   https-client
                udp    UNCONN  192.168.1.10:68         192.168.1.254:67    dhclient
                """.trimIndent()
            )

            "tcpdump" -> TerminalCommandResult(
                """
                tcpdump: escuchando en wlan0 (captura simulada de laboratorio)...
                10:12:01.104 IP 192.168.1.10.50214 > 192.168.1.254.80: HTTP POST /login -> [TEXTO PLANO] user=admin&pass=admin
                10:12:02.418 IP 192.168.1.10.50218 > 93.184.216.34.443: TLSv1.3 Application Data -> [CIFRADO AES-GCM]
                10:12:03.009 IP 192.168.1.88.49102 > 192.168.1.45.23: Telnet SYN [ALERTA PUERTO 23]
                """.trimIndent()
            )

            "ufw" -> {
                val sub = args.joinToString(" ").lowercase()
                when {
                    sub.startsWith("status") -> TerminalCommandResult(
                        """
                        Estado: activo (Política predeterminada: deny incoming, allow outgoing)
                        Para                       Acción      Desde
                        ----                       ------      -----
                        22/tcp                     ALLOW       192.168.1.0/24
                        23/tcp                     DENY        Anywhere
                        8080/tcp                   DENY        Anywhere
                        """.trimIndent()
                    )
                    sub.startsWith("enable") -> TerminalCommandResult(
                        "Firewall UFW activado y habilitado al inicio del sistema."
                    )
                    sub.contains("deny") || sub.contains("reject") -> TerminalCommandResult(
                        "Regla UFW añadida: DENY aplicado correctamente (${args.joinToString(" ")})."
                    )
                    sub.contains("allow") -> TerminalCommandResult(
                        "Regla UFW añadida: ALLOW aplicado correctamente (${args.joinToString(" ")})."
                    )
                    else -> TerminalCommandResult(
                        "Uso de UFW: ufw status | ufw enable | ufw deny 8080/tcp | ufw deny from 192.168.1.88",
                        isError = true
                    )
                }
            }

            "iptables" -> {
                val joined = args.joinToString(" ").lowercase()
                if (joined.contains("-a") || joined.contains("-i") || joined.contains("-p") || joined.contains("drop")) {
                    TerminalCommandResult("iptables: regla defensiva aplicada en tabla filter (${args.joinToString(" ")}).")
                } else {
                    val policy = if (labState.firewallEnabled) "DROP (Bloqueo por defecto)" else "ACCEPT (Permisivo - Riesgo)"
                    TerminalCommandResult(
                        """
                        Chain INPUT (policy $policy)
                        target     prot opt source               destination
                        ACCEPT     all  --  192.168.1.0/24       0.0.0.0/0    /* Red LAN local */
                        DROP       tcp  --  0.0.0.0/0            0.0.0.0/0    tcp dpt:23 /* Bloquear Telnet */
                        ${if (!labState.remoteWanEnabled) "DROP       tcp  --  !192.168.1.0/24      0.0.0.0/0    tcp dpt:8080 /* WAN Admin cerrada */" else "ACCEPT     tcp  --  0.0.0.0/0            0.0.0.0/0    tcp dpt:8080 /* ALERTA WAN ABIERTA */"}
                        """.trimIndent()
                    )
                }
            }

            "systemctl" -> {
                val action = args.firstOrNull()?.lowercase().orEmpty()
                val service = args.getOrNull(1) ?: "sshd"
                when (action) {
                    "status", "is-active" -> TerminalCommandResult(
                        "● $service.service - Servicio auditado en CasaLab\n   Active: active (running) | Configuración validada."
                    )
                    "stop", "disable" -> TerminalCommandResult(
                        "systemctl: acción '$action' ejecutada correctamente sobre $service.service (superficie reducida)."
                    )
                    "start", "restart", "reload", "enable" -> TerminalCommandResult(
                        "systemctl: servicio $service.service actualizado correctamente ($action)."
                    )
                    else -> TerminalCommandResult(
                        "Uso: systemctl <status|stop|disable|reload> <servicio>",
                        isError = true
                    )
                }
            }

            "chmod" -> {
                if (args.size < 2) {
                    TerminalCommandResult("Uso: chmod <permisos> <archivo> (ej. chmod 600 sshd_config)", isError = true)
                } else {
                    TerminalCommandResult(
                        "Permisos de '${args.last()}' actualizados a '${args.first()}' (principio de mínimo privilegio aplicado)."
                    )
                }
            }

            "passwd" -> {
                val user = args.firstOrNull() ?: "estudiante_etico"
                TerminalCommandResult(
                    "passwd: clave robusta actualizada correctamente para el usuario '$user'."
                )
            }

            "sed" -> {
                val targetFile = args.lastOrNull() ?: "router_config.cfg"
                TerminalCommandResult(
                    "sed: configuración actualizada de forma segura en '$targetFile' (perfil WPA3_SAE aplicado)."
                )
            }

            "openssl" -> {
                TerminalCommandResult(
                    """
                    Certificate:
                        Subject: CN = portal.local, O = CasaLab Defensa, C = ES
                        Issuer: CN = CasaLab Internal Root CA
                        Validity: Not Before: Jan 01 2026 | Not After: Jan 01 2027
                        Public Key Algorithm: rsaEncryption (2048 bit) | TLSv1.3 Ready
                        SHA-256 Pin: 47DEQpj8HBSa+/TImW+5JCeuQeRkm5NMpJWZG3hSuFU=
                    """.trimIndent()
                )
            }

            "iwlist", "iw", "nmcli" -> TerminalCommandResult(
                """
                wlan0     Escaneo inalámbrico de diagnóstico (CasaLab):
                          ESSID:"${labState.ssid}"
                          Protocol:IEEE 802.11ax  Channel:6  Signal:-42 dBm
                          Encryption key:on  Mode:${labState.encryption.displayName}
                          WPS:${if (labState.wpsEnabled) "ENABLED (Recomendación: desactivar)" else "DISABLED (Seguro)"}
                """.trimIndent()
            )

            "fail2ban-client" -> {
                val joined = args.joinToString(" ").lowercase()
                if (joined.contains("banip")) {
                    val ip = args.lastOrNull() ?: "192.168.1.88"
                    TerminalCommandResult("fail2ban-client: IP $ip añadida a la lista de bloqueo de la cárcel activa.")
                } else {
                    TerminalCommandResult(
                        """
                        Status
                        |- Number of jail: 2
                        `- Jail list: sshd, httpd-auth
                        """.trimIndent()
                    )
                }
            }

            "nikto", "gobuster", "dirb" -> TerminalCommandResult(
                """
                Auditoría de configuración HTTP sobre ${labState.gatewayIp} (Modo Laboratorio):
                  + Server: CyberGate-WebAdmin/2.4
                  + /admin (200 OK) -> Panel administrativo visible sin HTTPS obligatorio
                  + Cabecera faltante: Strict-Transport-Security (HSTS)
                  + Cabecera faltante: X-Frame-Options
                  + Puerto 8080 WAN abierto -> Recomendación: cerrar con ufw deny 8080/tcp
                """.trimIndent()
            )

            "sha256sum" -> {
                val file = args.lastOrNull { !it.startsWith("-") }?.substringAfterLast('/')?.lowercase() ?: "router_config.cfg"
                val content = virtualFiles[file] ?: "lab_file:$file"
                val hash = SimulatedTerminalLabFiles.sha256Hex(content)
                TerminalCommandResult("$hash  $file")
            }

            "exiftool" -> {
                val isStrip = args.any { it.contains("-all=", ignoreCase = true) || it.contains("-gps:all=", ignoreCase = true) }
                val file = args.lastOrNull { !it.startsWith("-") }?.substringAfterLast('/')?.lowercase() ?: "foto_casa.jpg"
                when {
                    isStrip -> TerminalCommandResult(
                        "1 archivo de imagen/documento actualizado: metadatos EXIF/GPS eliminados de '$file'."
                    )
                    file.contains("foto") -> TerminalCommandResult(
                        """
                        File Name                       : $file
                        Camera Model Name               : Pixel 8 Pro
                        Create Date                     : 2026:12:04 18:42:10
                        GPS Latitude                    : 19 deg 25' 57.36" N
                        GPS Longitude                   : 99 deg 7' 59.52" W
                        [ADVERTENCIA] Coordenadas GPS exactas detectadas en metadatos EXIF.
                        """.trimIndent()
                    )
                    file.contains("documento") -> TerminalCommandResult(
                        """
                        File Name                       : $file
                        Author                          : admin_interno
                        Creator Tool                    : LibreOffice 7.6 (/srv/intranet/borradores)
                        [ADVERTENCIA] Metadatos revelan usuario interno y ruta del servidor.
                        """.trimIndent()
                    )
                    else -> TerminalCommandResult("File Name: $file | GPS: Sin datos | Software: CleanStrip")
                }
            }

            "file" -> {
                val file = args.lastOrNull { !it.startsWith("-") }?.substringAfterLast('/')?.lowercase().orEmpty()
                when (file) {
                    "muestra_cv.pdf" -> TerminalCommandResult(
                        "muestra_cv.pdf: Bourne-Again shell script, ASCII text executable [ALERTA: NO es %PDF]"
                    )
                    "foto_casa.jpg" -> TerminalCommandResult(
                        "foto_casa.jpg: JPEG image data (Magic Bytes FF D8 FF E1), EXIF standard, 1920x1080"
                    )
                    "documento_publico.pdf" -> TerminalCommandResult(
                        "documento_publico.pdf: PDF document, version 1.7 (Magic Bytes 25 50 44 46)"
                    )
                    "" -> TerminalCommandResult("Uso: file <archivo> (ej. file muestra_cv.pdf)", isError = true)
                    else -> TerminalCommandResult("$file: ASCII text (archivo de laboratorio verificado)")
                }
            }

            "xxd", "hexdump" -> {
                val file = args.lastOrNull { !it.startsWith("-") }?.substringAfterLast('/')?.lowercase().orEmpty()
                when (file) {
                    "muestra_cv.pdf" -> TerminalCommandResult(
                        "00000000: 2321 2f62 696e 2f62 6173 680a 2320 6465  #!/bin/bash.# de\n" +
                            "[HALLAZGO] Firma real: 23 21 (script #!) en lugar de 25 50 44 46 (%PDF)."
                    )
                    "foto_casa.jpg" -> TerminalCommandResult(
                        "00000000: ffd8 ffe1 0048 4578 6966 0000 4d4d 002a  .....HExif..MM.*"
                    )
                    "" -> TerminalCommandResult("Uso: $cmd <archivo> (ej. xxd muestra_cv.pdf)", isError = true)
                    else -> TerminalCommandResult("00000000: 4379 6265 724c 6162 2041 7564 6974 0a00  CyberLab Audit..")
                }
            }

            "strings" -> {
                val file = args.lastOrNull { !it.startsWith("-") }?.substringAfterLast('/')?.lowercase().orEmpty()
                when (file) {
                    "foto_casa.jpg" -> TerminalCommandResult(
                        "Exif\nPixel 8 Pro\nGPS_TAG_19N_99W\n[ANOMALÍA DETECTADA] COMMENT_TRAILER: canal_oculto_auditoria_dlp"
                    )
                    "" -> TerminalCommandResult("Uso: strings <archivo> (ej. strings foto_casa.jpg)", isError = true)
                    else -> TerminalCommandResult("Cadenas ASCII extraídas de '$file': encabezados estándar verificados.")
                }
            }

            "python3", "python" -> {
                val script = args.firstOrNull { !it.startsWith("-") }
                if (script.isNullOrBlank()) {
                    TerminalCommandResult("Uso: python3 <script.py> (ej. python3 log_parser.py)", isError = true)
                } else {
                    SimulatedTerminalLabFiles.runPythonScript(script)
                }
            }

            "adb" -> {
                val sub = args.firstOrNull()?.lowercase().orEmpty()
                when (sub) {
                    "devices" -> TerminalCommandResult(
                        "List of devices attached\nemulator-5554\tdevice (Depuración USB activa - puerto local 5037)"
                    )
                    "kill-server" -> TerminalCommandResult(
                        "Servidor ADB detenido correctamente. Superficie de depuración USB cerrada."
                    )
                    "start-server" -> TerminalCommandResult(
                        "* daemon started successfully on tcp:5037 *"
                    )
                    else -> TerminalCommandResult("Uso defensivo: adb devices | adb kill-server", isError = true)
                }
            }

            "ping" -> {
                val target = args.lastOrNull { !it.startsWith("-") }
                if (target.isNullOrBlank()) {
                    TerminalCommandResult("Uso: ping <dirección_ip>  (ej. ping 192.168.1.254)", isError = true)
                } else {
                    val device = labState.devices.find { it.ip == target }
                    when {
                        target == "127.0.0.1" || target == "localhost" -> TerminalCommandResult(
                            "PING 127.0.0.1: 64 bytes icmp_seq=1 ttl=64 tiempo=0.04 ms\n" +
                                "PING 127.0.0.1: 64 bytes icmp_seq=2 ttl=64 tiempo=0.03 ms\n" +
                                "--- 2 paquetes transmitidos, 2 recibidos, 0% pérdida ---"
                        )
                        device == null -> TerminalCommandResult(
                            "PING $target: Host inalcanzable (Destination Host Unreachable)\n" +
                                "--- 2 paquetes transmitidos, 0 recibidos, 100% pérdida ---",
                            isError = true
                        )
                        device.isBlocked -> TerminalCommandResult(
                            "PING $target (${device.hostname}): Tiempo agotado. Dispositivo bloqueado por el Firewall del módem.\n" +
                                "--- 2 paquetes transmitidos, 0 recibidos, 100% pérdida ---",
                            isError = true
                        )
                        else -> TerminalCommandResult(
                            "PING $target (${device.hostname}): 56 bytes de datos.\n" +
                                "64 bytes desde $target: icmp_seq=1 ttl=64 tiempo=2.14 ms\n" +
                                "64 bytes desde $target: icmp_seq=2 ttl=64 tiempo=1.98 ms\n" +
                                "64 bytes desde $target: icmp_seq=3 ttl=64 tiempo=2.05 ms\n" +
                                "--- Estadísticas: 3 transmitidos, 3 recibidos, 0% pérdida ---"
                        )
                    }
                }
            }

            "arp" -> {
                val sb = StringBuilder()
                sb.appendLine("Tabla ARP local (${labState.ssid}):")
                labState.devices.filter { !it.isBlocked }.forEach { d ->
                    sb.appendLine("? (${d.ip}) en ${d.mac} [ether] en wlan0  # ${d.hostname} (${d.vendor})")
                }
                TerminalCommandResult(sb.toString().trimEnd())
            }

            "nmap" -> handleNmap(args, labState)

            "nslookup", "dig", "host" -> {
                val domain = args.lastOrNull { !it.startsWith("@") && !it.startsWith("-") && !it.equals("txt", true) }
                    ?.lowercase() ?: "casita.local"
                val isTxtQuery = args.any { it.equals("txt", true) } || domain.startsWith("_dmarc")
                val resolvedIp = when (domain) {
                    "casita.local", "router.local", "gateway.local", "portal.local" -> labState.gatewayIp
                    "camara.local" -> "192.168.1.45"
                    "tv.local" -> "192.168.1.22"
                    "cyberlab.edu", "_dmarc.cyberlab.edu" -> "192.168.1.10"
                    else -> "93.184.216.34 (Simulado externo)"
                }
                val txtBlock = if (isTxtQuery || domain.contains("cyberlab.edu")) {
                    "\nTXT:     \"v=spf1 ip4:192.168.1.10 -all\"\nDMARC:   \"v=DMARC1; p=reject; rua=mailto:sec@cyberlab.edu\""
                } else ""
                TerminalCommandResult(
                    output = """
                    Servidor DNS:  ${labState.dnsServer}
                    Dirección:     ${labState.dnsServer}#53

                    Nombre:  $domain
                    Address: $resolvedIp$txtBlock
                    """.trimIndent()
                )
            }

            "curl" -> handleCurl(args, labState)

            "pkg", "apt" -> {
                val sub = args.firstOrNull()?.lowercase().orEmpty()
                when (sub) {
                    "update" -> TerminalCommandResult(
                        "Termux Simulado: actualizando repositorios oficiales...\n" +
                            "Hit:1 https://packages-cf.termux.dev/apt/termux-main stable InRelease\n" +
                            "Todos los paquetes están al día."
                    )
                    "install" -> {
                        val pkgName = args.firstOrNull { !it.startsWith("-") && it.lowercase() != "install" } ?: "nmap"
                        TerminalCommandResult(
                            "Termux Simulado: instalando '$pkgName'...\n" +
                                "Descargando $pkgName... 100%\n" +
                                "Listo: '$pkgName' disponible en tu entorno de práctica."
                        )
                    }
                    else -> TerminalCommandResult(
                        "Uso en Termux: pkg update -y  o  pkg install nmap -y",
                        isError = true
                    )
                }
            }

            "termux-setup-storage" -> TerminalCommandResult(
                "Termux Simulado: enlace ~/storage configurado correctamente (Downloads, Documents, Pictures).\n" +
                    "Consejo ético: concede solo permisos necesarios para guardar tus reportes."
            )

            else -> TerminalCommandResult(
                output = "bash: $cmd: comando no encontrado. Escribe 'help' para ver los comandos del laboratorio.",
                isError = true
            )
        }
    }

    private fun handleCurl(args: List<String>, labState: RouterLabState): TerminalCommandResult {
        val target = args.firstOrNull { !it.startsWith("-") } ?: labState.gatewayIp
        val normalized = target.lowercase().removePrefix("http://").removePrefix("https://").substringBefore("/")
        return when {
            normalized.contains(labState.gatewayIp) || normalized == "casita.local" -> {
                val wanNote = if (labState.remoteWanEnabled) {
                    "ADVERTENCIA: Administración remota WAN activa en puerto 8080"
                } else {
                    "OK: Administración remota WAN desactivada"
                }
                val authNote = if (!labState.adminPasswordHardened) {
                    "CRÍTICO: Panel responde con credenciales por defecto (admin/admin)"
                } else {
                    "OK: Contraseña de administrador personalizada"
                }
                TerminalCommandResult(
                    output = """
                    HTTP/1.1 200 OK
                    Server: CyberGate-WebAdmin/2.4
                    X-SSID: ${labState.ssid}
                    X-Encryption: ${labState.encryption.displayName}
                    X-WPS: ${if (labState.wpsEnabled) "ACTIVADO (RIESGO)" else "DESACTIVADO"}
                    $authNote
                    $wanNote
                    """.trimIndent()
                )
            }
            normalized == "portal.local" || normalized.startsWith("127.0.0.1") || normalized.startsWith("localhost") -> {
                TerminalCommandResult(
                    output = """
                    HTTP/1.1 200 OK
                    Server: nginx/1.24 (CasaLab)
                    Strict-Transport-Security: max-age=31536000; includeSubDomains
                    Content-Security-Policy: default-src 'self'
                    X-Frame-Options: DENY
                    Set-Cookie: session_id=lab_demo; HttpOnly; Secure; SameSite=Strict
                    """.trimIndent()
                )
            }
            else -> TerminalCommandResult(
                "curl: No se pudo conectar al destino HTTP '$target' en el laboratorio. Prueba con 192.168.1.254 o portal.local.",
                isError = true
            )
        }
    }

    private fun handleNmap(args: List<String>, labState: RouterLabState): TerminalCommandResult {
        if (args.isEmpty()) {
            return TerminalCommandResult(
                output = "Uso: nmap 192.168.1.0/24  o  nmap -sV 192.168.1.254",
                isError = true
            )
        }

        // Order-independent target discovery (supports `nmap -sV -p 23 192.168.1.45` and `nmap 192.168.1.45 -sV`)
        val targetArg = args.firstOrNull { arg ->
            arg == "192.168.1.0/24" || arg == "192.168.1.*" ||
                labState.devices.any { it.ip == arg }
        } ?: args.lastOrNull { !it.startsWith("-") } ?: args.last()

        if (targetArg == "192.168.1.0/24" || targetArg == "192.168.1.*") {
            val sb = StringBuilder()
            sb.appendLine("Iniciando Nmap Simulado sobre ${labState.ssid} (192.168.1.0/24)...")
            sb.appendLine("-----------------------------------------------------------")
            var activeCount = 0
            labState.devices.forEach { dev ->
                if (dev.isBlocked) {
                    sb.appendLine("Host ${dev.ip} (${dev.hostname}) -> [BLOQUEADO / INACCESIBLE]")
                } else {
                    activeCount++
                    val openPorts = effectivePorts(dev, labState).filter { it.state == "abierto" }
                    val portSummary = if (openPorts.isEmpty()) {
                        "Sin puertos TCP abiertos"
                    } else {
                        openPorts.joinToString(", ") { "${it.port}/${it.service}" }
                    }
                    val flag = if (dev.isSuspicious) "  <-- [ALERTA: EQUIPO NO RECONOCIDO]" else ""
                    sb.appendLine("Host activo: ${dev.ip} | ${dev.hostname}$flag")
                    sb.appendLine("  MAC: ${dev.mac} (${dev.vendor})")
                    sb.appendLine("  Puertos: $portSummary")
                }
            }
            sb.appendLine("-----------------------------------------------------------")
            sb.appendLine("Escaneo finalizado: $activeCount hosts activos detectados.")
            return TerminalCommandResult(
                output = sb.toString().trimEnd(),
                triggeredNetworkScan = true
            )
        }

        val device = labState.devices.find { it.ip == targetArg }
            ?: return TerminalCommandResult(
                output = "Nmap: 0 hosts activos en '$targetArg'. Prueba con 192.168.1.254 o 192.168.1.0/24.",
                isError = true
            )

        if (device.isBlocked) {
            return TerminalCommandResult(
                output = "Host ${device.ip} (${device.hostname}) está bloqueado por el router. Todos los puertos filtrados.",
                isError = true
            )
        }

        val ports = effectivePorts(device, labState)
        val sb = StringBuilder()
        sb.appendLine("Reporte Nmap para ${device.hostname} (${device.ip})")
        sb.appendLine("MAC: ${device.mac} | Fabricante: ${device.vendor}")
        if (ports.isEmpty()) {
            sb.appendLine("Todos los 1000 puertos escaneados están cerrados/filtrados.")
        } else {
            sb.appendLine("PUERTO     ESTADO    SERVICIO")
            ports.forEach { p ->
                val padPort = "${p.port}/${p.protocol}".padEnd(10)
                val padState = p.state.padEnd(9)
                val note = if (p.riskNote != null) " (${p.riskNote})" else ""
                sb.appendLine("$padPort $padState ${p.service}$note")
            }
        }
        return TerminalCommandResult(output = sb.toString().trimEnd())
    }

    private fun effectivePorts(device: VirtualDevice, labState: RouterLabState) =
        if (device.id != "dev_router") {
            device.ports
        } else {
            device.ports.map { port ->
                when (port.port) {
                    8080 -> if (!labState.remoteWanEnabled) {
                        port.copy(state = "cerrado", riskNote = "Protegido: WAN Admin desactivada")
                    } else port
                    443 -> if (labState.firewallEnabled) {
                        port.copy(state = "abierto", riskNote = "Panel HTTPS habilitado")
                    } else port
                    else -> port
                }
            }
        }
}
