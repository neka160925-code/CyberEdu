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

        val parts = trimmed.split(Regex("\\s+"))
        val cmd = parts[0].lowercase()
        val args = parts.drop(1)

        return when (cmd) {
            "clear", "cls" -> TerminalCommandResult(output = "", shouldClear = true)

            "help", "ayuda" -> TerminalCommandResult(
                output = """
                Comandos disponibles en el laboratorio CasaLab_WiFi:
                  ifconfig              Muestra tu interfaz Wi-Fi e IP local
                  ping <ip>             Verifica conectividad (ej. ping 192.168.1.254)
                  arp -a                Lista IPs y direcciones MAC en la red local
                  nmap 192.168.1.0/24   Escanea todos los dispositivos de la red
                  nmap -sV <ip>         Inspecciona puertos y servicios de una IP
                  nslookup <dominio>    Consulta DNS al módem (ej. nslookup casita.local)
                  curl 192.168.1.254    Analiza cabeceras del panel del módem
                  whoami / ls / pwd     Comandos básicos de Linux
                  clear                 Limpia la pantalla de la terminal
                """.trimIndent()
            )

            "whoami" -> TerminalCommandResult("estudiante_etico")
            "pwd" -> TerminalCommandResult("/home/estudiante_etico/cyberlab")
            "ls" -> TerminalCommandResult("notas_auditoria.txt   escaner_puertos.py   validador_claves.py")

            "ifconfig", "ip" -> TerminalCommandResult(
                output = """
                wlan0: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500
                        inet 192.168.1.10  netmask ${labState.subnetMask}  broadcast 192.168.1.255
                        ether dc:a6:32:4f:91:02  txqueuelen 1000  (Ethernet)
                        SSID: ${labState.ssid} | Gateway: ${labState.gatewayIp}
                        Cifrado actual: ${labState.encryption.displayName}
                """.trimIndent()
            )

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

            "nslookup" -> {
                val domain = args.firstOrNull()?.lowercase() ?: "casita.local"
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
                val target = args.firstOrNull() ?: labState.gatewayIp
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
