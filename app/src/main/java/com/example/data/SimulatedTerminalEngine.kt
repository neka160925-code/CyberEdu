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

        val parts = trimmed.split(Regex("\\s+"))
        val cmd = parts[0].lowercase()
        val args = parts.drop(1)

        return when (cmd) {
            "clear", "cls" -> TerminalCommandResult(output = "", shouldClear = true)

            "help", "ayuda" -> TerminalCommandResult(
                output = """
                Comandos disponibles en el laboratorio CasaLab_WiFi:
                  ifconfig / ip         Muestra tu interfaz Wi-Fi, IP local y subred
                  ping <ip>             Verifica conectividad ICMP (ej. ping 192.168.1.254)
                  traceroute <destino>  Muestra saltos de red hasta el gateway o Internet
                  arp -a                Lista IPs y direcciones MAC en la red local
                  ss -tulnp / netstat   Muestra puertos y sockets abiertos localmente
                  nmap 192.168.1.0/24   Escanea todos los dispositivos de la red
                  nmap -sV <ip>         Inspecciona puertos y servicios de una IP
                  nslookup / dig <dom>  Consulta resolución DNS al módem (puerto 53)
                  curl 192.168.1.254    Analiza cabeceras HTTP del panel del módem
                  tcpdump               Captura paquetes simulados HTTP vs HTTPS
                  iptables -L           Muestra reglas de Firewall simuladas
                  ls / cat <archivo>    Lista e inspecciona logs y archivos locales
                  grep <patrón> <arch>  Filtra líneas sospechosas en archivos de log
                  sha256sum <archivo>   Calcula huella SHA-256 de un archivo del lab
                  exiftool <imagen>     Inspecciona metadatos EXIF y GPS simulados
                  dirb / sudo -l        Herramientas de auditoría para Sandbox Pentest (10.10.20.x)
                  clear                 Limpia la pantalla de la terminal
                """.trimIndent()
            )

            "whoami" -> TerminalCommandResult("estudiante_etico")
            "pwd" -> TerminalCommandResult("/home/estudiante_etico/cyberlab")
            "ls" -> TerminalCommandResult("auth.log   router_config.cfg   foto_casa.jpg   notas_auditoria.txt")

            "cat" -> {
                val file = args.firstOrNull()?.lowercase().orEmpty()
                when (file) {
                    "auth.log" -> TerminalCommandResult(
                        """
                        2026-12-05 10:01:02 sshd[412]: Accepted key for estudiante from 192.168.1.10
                        2026-12-05 10:02:11 httpd[80]: FAIL login admin from 192.168.1.88
                        2026-12-05 10:02:13 httpd[80]: FAIL login root from 192.168.1.88
                        2026-12-05 10:02:15 httpd[80]: FAIL login admin from 192.168.1.88
                        2026-12-05 10:04:00 sshd[419]: Accepted key for ana from 192.168.1.15
                        """.trimIndent()
                    )
                    "router_config.cfg" -> TerminalCommandResult(
                        """
                        ssid=${labState.ssid}
                        gateway=${labState.gatewayIp}
                        encryption=${labState.encryption.name}
                        wps=${labState.wpsEnabled}
                        firewall_spi=${labState.firewallEnabled}
                        remote_wan_8080=${labState.remoteWanEnabled}
                        """.trimIndent()
                    )
                    "notas_auditoria.txt" -> TerminalCommandResult(
                        "Objetivo autorizado: 192.168.1.0/24 (CasaLab_WiFi). Verificar puertos 23, 8080 y 4444."
                    )
                    else -> TerminalCommandResult(
                        "cat: archivo '$file' no encontrado. Usa 'ls' para ver archivos (ej. cat auth.log).",
                        isError = true
                    )
                }
            }

            "grep" -> {
                if (args.size < 2) {
                    TerminalCommandResult("Uso: grep <patrón> <archivo> (ej. grep FAIL auth.log)", isError = true)
                } else {
                    val pattern = args[0].replace("\"", "").replace("'", "")
                    val file = args.last().lowercase()
                    if (file == "auth.log") {
                        val lines = listOf(
                            "2026-12-05 10:01:02 sshd[412]: Accepted key for estudiante from 192.168.1.10",
                            "2026-12-05 10:02:11 httpd[80]: FAIL login admin from 192.168.1.88",
                            "2026-12-05 10:02:13 httpd[80]: FAIL login root from 192.168.1.88",
                            "2026-12-05 10:02:15 httpd[80]: FAIL login admin from 192.168.1.88",
                            "2026-12-05 10:04:00 sshd[419]: Accepted key for ana from 192.168.1.15"
                        ).filter { it.contains(pattern, ignoreCase = true) }
                        if (lines.isEmpty()) {
                            TerminalCommandResult("(Sin coincidencias para '$pattern' en auth.log)")
                        } else {
                            TerminalCommandResult(lines.joinToString("\n"))
                        }
                    } else {
                        TerminalCommandResult("grep: '$file' no encontrado. Prueba 'grep FAIL auth.log'.", isError = true)
                    }
                }
            }

            "ifconfig", "ip" -> TerminalCommandResult(
                output = """
                wlan0: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500
                        inet 192.168.1.10  netmask ${labState.subnetMask}  broadcast 192.168.1.255
                        ether dc:a6:32:4f:91:02  txqueuelen 1000  (Ethernet)
                        SSID: ${labState.ssid} | Gateway: ${labState.gatewayIp}
                        Cifrado actual: ${labState.encryption.displayName}
                """.trimIndent()
            )

            "traceroute" -> {
                val target = args.firstOrNull() ?: "8.8.8.8"
                TerminalCommandResult(
                    """
                    traceroute hacia $target, 30 saltos máx:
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

            "iptables" -> {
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

            "sha256sum" -> {
                val file = args.firstOrNull()?.lowercase() ?: "router_config.cfg"
                if (file == "router_config.cfg") {
                    TerminalCommandResult("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855  router_config.cfg")
                } else {
                    TerminalCommandResult("9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08  $file")
                }
            }

            "exiftool" -> {
                val file = args.firstOrNull()?.lowercase() ?: "foto_casa.jpg"
                if (file.contains("foto")) {
                    TerminalCommandResult(
                        """
                        File Name                       : $file
                        Camera Model Name               : Pixel 8 Pro
                        Create Date                     : 2026:12:04 18:42:10
                        GPS Latitude                    : 19 deg 25' 57.36" N
                        GPS Longitude                   : 99 deg 7' 59.52" W
                        [ADVERTENCIA] Coordenadas GPS exactas detectadas en metadatos EXIF.
                        """.trimIndent()
                    )
                } else {
                    TerminalCommandResult("File Name: $file | GPS: Sin datos | Software: CleanStrip")
                }
            }

            "ping" -> {
                val target = args.firstOrNull()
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

            "nslookup", "dig" -> {
                val domain = args.firstOrNull { !it.startsWith("@") }?.lowercase() ?: "casita.local"
                val resolvedIp = when (domain) {
                    "casita.local", "router.local", "gateway.local" -> labState.gatewayIp
                    "camara.local" -> "192.168.1.45"
                    "tv.local" -> "192.168.1.22"
                    "cyberlab.edu" -> "192.168.1.10"
                    else -> "93.184.216.34 (Simulado externo)"
                }
                TerminalCommandResult(
                    output = """
                    Servidor DNS:  ${labState.dnsServer}
                    Dirección:     ${labState.dnsServer}#53

                    Nombre:  $domain
                    Address: $resolvedIp
                    """.trimIndent()
                )
            }

            "curl" -> {
                val target = args.firstOrNull { !it.startsWith("-") } ?: labState.gatewayIp
                if (target.contains(labState.gatewayIp)) {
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
                } else {
                    TerminalCommandResult("curl: No se pudo conectar al destino HTTP '$target' en el laboratorio.", isError = true)
                }
            }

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

    private fun handleNmap(args: List<String>, labState: RouterLabState): TerminalCommandResult {
        if (args.isEmpty()) {
            return TerminalCommandResult(
                output = "Uso: nmap 192.168.1.0/24  o  nmap -sV 192.168.1.254",
                isError = true
            )
        }

        val targetArg = args.last()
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
