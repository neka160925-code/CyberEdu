package com.example.data.curriculum

import com.example.model.LabPhaseRole
import com.example.model.LabPhaseStep
import com.example.model.PhaseCommandMatcher

/**
 * 3-step chained defensive labs for Modules 4, 5, and 6 (15 lessons).
 * Strictly focused on network administration, defensive diagnostics,
 * configuration auditing, and server hardening.
 */
object MultiPhaseLabsM4ToM6 {

    fun getSpecs(): List<MultiPhaseLabSpec> = module4Specs() + module5Specs() + module6Specs()

    // =========================================================================
    // MÓDULO 4: HARDENING DE ROUTER, WI-FI MODERNO Y DEFENSA PERIMETRAL
    // =========================================================================
    private fun module4Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m4_l1",
            missionSummary = "Audita el panel administrativo del router 192.168.1.254, verifica cabeceras y cierra el acceso remoto WAN 8080.",
            completionFlag = "FLAG{m4_l1_admin_panel_wan_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m4_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Identificar puertos de administración del gateway",
                    objective = "Verifica qué servicios y versiones están escuchando en la puerta de enlace 192.168.1.254 para confirmar la exposición del puerto 8080.",
                    hintLevel1 = "Usa la herramienta de diagnóstico de servicios de red apuntando a la IP del router.",
                    hintLevel2 = "Estructura sugerida: nmap -sV <ip_del_router> (192.168.1.254).",
                    referenceCommand = "nmap -sV 192.168.1.254",
                    clueRevealed = "Confirmado: 192.168.1.254 expone HTTP (80) y administración remota WAN en el puerto 8080.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nmap"),
                        requiredArgGroups = listOf(setOf("-sv", "-s"), setOf("192.168.1.254")),
                        requiredOutputKeywords = listOf("8080")
                    )
                ),
                LabPhaseStep(
                    id = "m4_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Inspeccionar cabeceras y estado del panel web",
                    objective = "Consulta únicamente las cabeceras HTTP del panel administrativo en 192.168.1.254 para verificar el estado de credenciales y gestión remota.",
                    hintLevel1 = "Emplea un cliente HTTP en modo de inspección de cabeceras contra el gateway.",
                    hintLevel2 = "Estructura sugerida: curl -I 192.168.1.254",
                    referenceCommand = "curl -I 192.168.1.254",
                    clueRevealed = "El panel responde con CyberGate-WebAdmin/2.4 y alerta administración WAN activa en 8080.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(setOf("-i", "--head"), setOf("192.168.1.254", "http://192.168.1.254")),
                        requiredOutputKeywords = listOf("CyberGate-WebAdmin")
                    )
                ),
                LabPhaseStep(
                    id = "m4_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Bloquear el puerto administrativo WAN 8080",
                    objective = "Aplica una regla de firewall defensiva para denegar tráfico entrante hacia el puerto TCP 8080.",
                    hintLevel1 = "Utiliza el firewall UFW (o iptables) para denegar conexiones en 8080/tcp.",
                    hintLevel2 = "Estructura sugerida: ufw deny 8080/tcp",
                    referenceCommand = "ufw deny 8080/tcp",
                    clueRevealed = "Puerto 8080/tcp bloqueado en el perímetro. Panel administrativo restringido a la LAN local.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("deny"), setOf("8080", "8080/tcp")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("iptables"),
                                requiredArgGroups = listOf(setOf("8080"), setOf("drop", "reject"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m4_l2",
            missionSummary = "Diagnostica el perfil inalámbrico actual, audita router_config.cfg y migra la configuración de WEP a WPA3-SAE.",
            completionFlag = "FLAG{m4_l2_wifi_wpa3_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m4_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Escanear configuración inalámbrica en wlan0",
                    objective = "Realiza un diagnóstico inalámbrico sobre la interfaz wlan0 para inspeccionar el cifrado anunciado por CasaLab_WiFi.",
                    hintLevel1 = "Usa una utilidad de diagnóstico Wi-Fi de Linux como iwlist o nmcli sobre wlan0.",
                    hintLevel2 = "Estructura sugerida: iwlist wlan0 scan",
                    referenceCommand = "iwlist wlan0 scan",
                    clueRevealed = "CasaLab_WiFi anuncia cifrado heredado WEP y WPS habilitado en canal 6.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("iwlist", "iw", "nmcli"),
                        requiredArgGroups = listOf(setOf("scan", "wlan0", "dev", "wifi"))
                    )
                ),
                LabPhaseStep(
                    id = "m4_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar parámetros de cifrado y WPS en router_config.cfg",
                    objective = "Inspecciona las líneas de configuración de cifrado dentro del archivo router_config.cfg.",
                    hintLevel1 = "Filtra o lee el contenido de router_config.cfg con grep o cat.",
                    hintLevel2 = "Estructura sugerida: grep encryption router_config.cfg (o cat router_config.cfg).",
                    referenceCommand = "grep encryption router_config.cfg",
                    clueRevealed = "Confirmado en router_config.cfg: encryption=WEP y wps=true.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep", "cat"),
                        requiredArgGroups = listOf(setOf("router_config.cfg")),
                        requiredOutputKeywords = listOf("encryption=")
                    )
                ),
                LabPhaseStep(
                    id = "m4_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Endurecer la configuración a WPA3-SAE y proteger permisos",
                    objective = "Actualiza el parámetro WEP a WPA3_SAE en router_config.cfg (o restringe sus permisos a solo propietario con chmod 600).",
                    hintLevel1 = "Usa sed para reemplazar WEP por WPA3_SAE en router_config.cfg, o chmod 600 para asegurar el archivo.",
                    hintLevel2 = "Estructura sugerida: sed -i 's/WEP/WPA3_SAE/g' router_config.cfg",
                    referenceCommand = "sed -i 's/WEP/WPA3_SAE/g' router_config.cfg",
                    clueRevealed = "Configuración inalámbrica migrada a WPA3_SAE con perfil de cifrado moderno.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sed"),
                        requiredArgGroups = listOf(setOf("router_config.cfg")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("chmod"),
                                requiredArgGroups = listOf(setOf("600", "400"), setOf("router_config.cfg"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m4_l3",
            missionSummary = "Revisa la tabla de firewall SPI, localiza el host no reconocido en la subred y aplica reglas de aislamiento defensivo.",
            completionFlag = "FLAG{m4_l3_firewall_iot_isolated}",
            phases = listOf(
                LabPhaseStep(
                    id = "m4_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar tabla de interfaces y vecinos locales",
                    objective = "Verifica tu interfaz de red y los equipos visibles en la LAN local para identificar direcciones activas.",
                    hintLevel1 = "Consulta tus interfaces de red con ip o revisa la tabla ARP local.",
                    hintLevel2 = "Estructura sugerida: ip addr (o ifconfig / arp -a).",
                    referenceCommand = "ip addr",
                    clueRevealed = "Interfaz wlan0 en 192.168.1.10/24 con gateway 192.168.1.254.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ip", "ifconfig", "arp"),
                        requiredOutputKeywords = listOf("192.168.1.")
                    )
                ),
                LabPhaseStep(
                    id = "m4_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar la política activa del firewall",
                    objective = "Lista las reglas actuales del firewall del sistema para verificar si la política por defecto es permisiva.",
                    hintLevel1 = "Inspecciona las reglas cargadas con iptables o el estado de ufw.",
                    hintLevel2 = "Estructura sugerida: iptables -L (o ufw status).",
                    referenceCommand = "iptables -L",
                    clueRevealed = "Política INPUT revisada; es necesario bloquear explícitamente el origen no reconocido 192.168.1.88.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("iptables"),
                        requiredArgGroups = listOf(setOf("-l")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("ufw"),
                                requiredArgGroups = listOf(setOf("status"))
                            )
                        )
                    )
                ),
                LabPhaseStep(
                    id = "m4_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Aislar al host no autorizado 192.168.1.88",
                    objective = "Crea una regla en el firewall para denegar todo tráfico entrante desde 192.168.1.88.",
                    hintLevel1 = "Aplica una regla deny en ufw o DROP en iptables dirigida a 192.168.1.88.",
                    hintLevel2 = "Estructura sugerida: ufw deny from 192.168.1.88",
                    referenceCommand = "ufw deny from 192.168.1.88",
                    clueRevealed = "Tráfico desde 192.168.1.88 bloqueado y segmentación perimetral reforzada.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("deny"), setOf("192.168.1.88")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("iptables"),
                                requiredArgGroups = listOf(setOf("192.168.1.88"), setOf("drop"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m4_l4",
            missionSummary = "Inspecciona el firmware y servicios de la cámara IoT 192.168.1.45, verifica su integridad SHA-256 y deshabilita Telnet.",
            completionFlag = "FLAG{m4_l4_iot_firmware_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m4_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Identificar servicios expuestos en el dispositivo IoT",
                    objective = "Ejecuta un escaneo de versiones sobre la cámara IP 192.168.1.45 para detectar protocolos heredados.",
                    hintLevel1 = "Usa nmap con detección de versiones apuntando a la cámara en 192.168.1.45.",
                    hintLevel2 = "Estructura sugerida: nmap -sV 192.168.1.45",
                    referenceCommand = "nmap -sV 192.168.1.45",
                    clueRevealed = "Cámara IoT expone puerto 23/tcp (telnetd) y 554/tcp (rtsp).",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nmap"),
                        requiredArgGroups = listOf(setOf("-sv", "-s"), setOf("192.168.1.45")),
                        requiredOutputKeywords = listOf("telnetd")
                    )
                ),
                LabPhaseStep(
                    id = "m4_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Verificar huella SHA-256 del paquete de firmware",
                    objective = "Calcula el resumen criptográfico SHA-256 de firmware_info.txt antes de aplicar mantenimiento.",
                    hintLevel1 = "Utiliza el comando estándar de Linux para calcular sumas SHA-256.",
                    hintLevel2 = "Estructura sugerida: sha256sum firmware_info.txt",
                    referenceCommand = "sha256sum firmware_info.txt",
                    clueRevealed = "Huella SHA-256 verificada; paquete de actualización íntegro y listo para despliegue.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("firmware_info.txt", "router_config.cfg"))
                    )
                ),
                LabPhaseStep(
                    id = "m4_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Deshabilitar servicio Telnet heredado",
                    objective = "Detén o deshabilita el servicio telnetd mediante systemctl (o cierra el puerto 23/tcp con ufw).",
                    hintLevel1 = "Usa systemctl para deshabilitar telnetd o ufw para bloquear el puerto 23/tcp.",
                    hintLevel2 = "Estructura sugerida: systemctl disable telnetd (o ufw deny 23/tcp).",
                    referenceCommand = "systemctl disable telnetd",
                    clueRevealed = "Servicio telnetd deshabilitado y superficie IoT endurecida.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("systemctl"),
                        requiredArgGroups = listOf(setOf("disable", "stop"), setOf("telnetd", "telnet")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("ufw"),
                                requiredArgGroups = listOf(setOf("deny"), setOf("23", "23/tcp"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m4_l5",
            missionSummary = "Verifica sockets activos tras el hardening, audita intentos fallidos en auth.log y valida el estado del firewall.",
            completionFlag = "FLAG{m4_l5_post_hardening_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m4_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Verificar puertos locales en escucha post-hardening",
                    objective = "Lista los sockets TCP/UDP en escucha en el host local para confirmar que solo operan servicios autorizados.",
                    hintLevel1 = "Usa la utilidad moderna de sockets ss (o netstat) con banderas de escucha numérica.",
                    hintLevel2 = "Estructura sugerida: ss -tulnp",
                    referenceCommand = "ss -tulnp",
                    clueRevealed = "Solo OpenSSH (puerto 22) está en estado LISTEN en la interfaz local.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ss", "netstat"),
                        requiredArgGroups = listOf(setOf("-t", "-l", "-u", "-n")),
                        requiredOutputKeywords = listOf("LISTEN")
                    )
                ),
                LabPhaseStep(
                    id = "m4_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar eventos fallidos en la bitácora auth.log",
                    objective = "Filtra todas las líneas con FAIL en auth.log para documentar el origen de los intentos rechazados.",
                    hintLevel1 = "Usa grep para buscar la palabra FAIL dentro de auth.log.",
                    hintLevel2 = "Estructura sugerida: grep FAIL auth.log",
                    referenceCommand = "grep FAIL auth.log",
                    clueRevealed = "Se confirman 3 intentos fallidos provenientes de 192.168.1.88 documentados para el reporte.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("fail"), setOf("auth.log")),
                        requiredOutputKeywords = listOf("192.168.1.88")
                    )
                ),
                LabPhaseStep(
                    id = "m4_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Confirmar estado activo y política del firewall",
                    objective = "Verifica el estado del firewall del sistema con ufw status (o habilítalo con ufw enable) para cerrar la verificación.",
                    hintLevel1 = "Consulta el estado o activa el firewall mediante ufw.",
                    hintLevel2 = "Estructura sugerida: ufw status (o ufw enable).",
                    referenceCommand = "ufw status",
                    clueRevealed = "Verificación post-hardening completada con firewall operativo y bitácora auditada.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("status", "enable")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("systemctl"),
                                requiredArgGroups = listOf(setOf("status", "is-active"), setOf("ufw", "firewalld"))
                            )
                        )
                    )
                )
            )
        )
    )

    // =========================================================================
    // MÓDULO 5: VERIFICACIÓN DE DOMINIOS, CORREO Y AUTENTICACIÓN DEFENSIVA
    // =========================================================================
    private fun module5Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m5_l1",
            missionSummary = "Inspecciona un correo sospechoso de laboratorio, identifica indicadores técnicos en sus cabeceras y documenta su huella.",
            completionFlag = "FLAG{m5_l1_email_header_triage}",
            phases = listOf(
                LabPhaseStep(
                    id = "m5_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Revisar el mensaje muestra guardado en el entorno",
                    objective = "Inspecciona el archivo correo_muestra.eml para examinar remitente, asunto y cabeceras técnicas.",
                    hintLevel1 = "Muestra el contenido completo del archivo correo_muestra.eml.",
                    hintLevel2 = "Estructura sugerida: cat correo_muestra.eml",
                    referenceCommand = "cat correo_muestra.eml",
                    clueRevealed = "El correo aparenta ser de soporte interno pero el campo Return-Path apunta a un dominio externo distinto.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("correo_muestra.eml"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Extraer cabeceras de origen del correo",
                    objective = "Filtra la cabecera Return-Path o Received dentro de correo_muestra.eml para comprobar la discrepancia de remitente.",
                    hintLevel1 = "Usa grep para aislar las líneas con Return-Path o From en correo_muestra.eml.",
                    hintLevel2 = "Estructura sugerida: grep Return-Path correo_muestra.eml",
                    referenceCommand = "grep Return-Path correo_muestra.eml",
                    clueRevealed = "Discrepancia confirmada entre el remitente visible y el dominio real de retorno.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("return-path", "received", "from", "spf"), setOf("correo_muestra.eml"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Generar huella SHA-256 de la muestra para cuarentena",
                    objective = "Calcula el hash SHA-256 de correo_muestra.eml para registrar la evidencia en el sistema de alertas defensivas.",
                    hintLevel1 = "Usa sha256sum sobre el archivo del correo analizado.",
                    hintLevel2 = "Estructura sugerida: sha256sum correo_muestra.eml",
                    referenceCommand = "sha256sum correo_muestra.eml",
                    clueRevealed = "Evidencia registrada con huella SHA-256 lista para bloqueo preventivo en pasarela de correo.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("correo_muestra.eml"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m5_l2",
            missionSummary = "Audita la resolución DNS de un dominio local, inspecciona cabeceras HTTP sin seguir redirecciones y verifica su certificado TLS.",
            completionFlag = "FLAG{m5_l2_domain_tls_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m5_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Resolver el dominio hacia su dirección IP real",
                    objective = "Consulta el servidor DNS para verificar a qué dirección IP resuelve el nombre casita.local.",
                    hintLevel1 = "Usa una herramienta de consulta DNS como nslookup o dig.",
                    hintLevel2 = "Estructura sugerida: nslookup casita.local",
                    referenceCommand = "nslookup casita.local",
                    clueRevealed = "casita.local resuelve correctamente al gateway interno 192.168.1.254.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nslookup", "dig", "host"),
                        requiredArgGroups = listOf(setOf("casita.local", "cyberlab.edu", "portal.local"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Inspeccionar cabeceras de respuesta sin ejecutar contenido",
                    objective = "Solicita únicamente las cabeceras HTTP de portal.local con curl -I para revisar redirecciones y servidor.",
                    hintLevel1 = "Usa curl con la opción de solo cabeceras (-I) apuntando a portal.local.",
                    hintLevel2 = "Estructura sugerida: curl -I portal.local",
                    referenceCommand = "curl -I portal.local",
                    clueRevealed = "Las cabeceras muestran redirección hacia HTTPS y configuración de cabeceras del portal.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(setOf("-i", "--head"), setOf("portal.local", "http://portal.local", "https://portal.local", "192.168.1.254"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Validar identidad del certificado TLS del portal",
                    objective = "Inspecciona el archivo de certificado cert_portal.pem con openssl para verificar emisor y sujeto (CN).",
                    hintLevel1 = "Utiliza openssl x509 para leer el certificado local cert_portal.pem.",
                    hintLevel2 = "Estructura sugerida: openssl x509 -in cert_portal.pem -text -noout",
                    referenceCommand = "openssl x509 -in cert_portal.pem -text -noout",
                    clueRevealed = "Certificado verificado: sujeto CN y vigencia auditados antes de confiar credenciales.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("openssl"),
                        requiredArgGroups = listOf(setOf("x509", "s_client"), setOf("cert_portal.pem", "portal.local:443", "192.168.1.254:443"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m5_l3",
            missionSummary = "Verifica registros DNS SPF/DMARC, audita resultados de autenticación en correo_muestra.eml y protege la política de dominio.",
            completionFlag = "FLAG{m5_l3_spf_dkim_dmarc_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m5_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Consultar registros TXT (SPF/DMARC) del dominio",
                    objective = "Consulta los registros DNS tipo TXT del dominio cyberlab.edu para verificar si publica políticas SPF y DMARC.",
                    hintLevel1 = "Usa dig o nslookup consultando el dominio cyberlab.edu.",
                    hintLevel2 = "Estructura sugerida: dig TXT cyberlab.edu (o nslookup cyberlab.edu).",
                    referenceCommand = "dig TXT cyberlab.edu",
                    clueRevealed = "Registro TXT detectado: v=spf1 ip4:192.168.1.10 -all y política DMARC p=reject.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("dig", "nslookup", "host"),
                        requiredArgGroups = listOf(setOf("cyberlab.edu", "_dmarc.cyberlab.edu"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Verificar Authentication-Results en la muestra de correo",
                    objective = "Filtra el resultado de SPF o DKIM dentro de correo_muestra.eml para confirmar si pasó la validación.",
                    hintLevel1 = "Busca SPF o DKIM en correo_muestra.eml con grep.",
                    hintLevel2 = "Estructura sugerida: grep SPF correo_muestra.eml",
                    referenceCommand = "grep SPF correo_muestra.eml",
                    clueRevealed = "La cabecera Authentication-Results muestra spf=fail y dkim=none: remitente no autorizado.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("spf", "dkim", "dmarc", "authentication-results"), setOf("correo_muestra.eml"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Asegurar permisos de la evidencia de auditoría de correo",
                    objective = "Protege el archivo correo_muestra.eml como solo lectura para el propietario usando chmod 400.",
                    hintLevel1 = "Usa chmod con permisos restrictivos (400 o 600) sobre correo_muestra.eml.",
                    hintLevel2 = "Estructura sugerida: chmod 400 correo_muestra.eml",
                    referenceCommand = "chmod 400 correo_muestra.eml",
                    clueRevealed = "Archivo de evidencia protegido y reglas SPF/DKIM/DMARC documentadas correctamente.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("400", "600"), setOf("correo_muestra.eml"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m5_l4",
            missionSummary = "Analiza un enlace sospechoso de mensajería sin abrirlo en el navegador: resuelve su DNS, inspecciona cabeceras y captura tráfico seguro.",
            completionFlag = "FLAG{m5_l4_safe_link_inspection}",
            phases = listOf(
                LabPhaseStep(
                    id = "m5_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Resolver destino DNS de enlace recibido",
                    objective = "Consulta el DNS para averiguar la IP detrás del destino portal.local antes de abrir cualquier enlace.",
                    hintLevel1 = "Usa nslookup o dig para consultar portal.local.",
                    hintLevel2 = "Estructura sugerida: nslookup portal.local",
                    referenceCommand = "nslookup portal.local",
                    clueRevealed = "Resolución DNS verificada sin exponer el navegador del dispositivo.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nslookup", "dig", "host"),
                        requiredArgGroups = listOf(setOf("portal.local", "casita.local"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Revisar redirecciones HTTP de forma pasiva",
                    objective = "Inspecciona las cabeceras HTTP de portal.local con curl -I para identificar encabezados Location o TLS.",
                    hintLevel1 = "Emplea curl con la bandera -I para ver solo cabeceras sin descargar contenido.",
                    hintLevel2 = "Estructura sugerida: curl -I portal.local",
                    referenceCommand = "curl -I portal.local",
                    clueRevealed = "Cabeceras revisadas de forma segura; se verifican políticas HSTS y destino final.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(setOf("-i", "--head"), setOf("portal.local", "http://portal.local", "https://portal.local", "192.168.1.254"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Monitorear tráfico cifrado vs texto plano en wlan0",
                    objective = "Ejecuta una captura defensiva breve con tcpdump para distinguir conexiones HTTP en texto plano frente a TLSv1.3.",
                    hintLevel1 = "Usa tcpdump sobre la interfaz wlan0 para revisar el cifrado del tráfico.",
                    hintLevel2 = "Estructura sugerida: tcpdump -i wlan0",
                    referenceCommand = "tcpdump -i wlan0",
                    clueRevealed = "Tráfico verificado: se distinguen conexiones sin cifrar frente a sesiones protegidas con TLSv1.3.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("tcpdump"),
                        requiredOutputKeywords = listOf("TLSv1.3")
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m5_l5",
            missionSummary = "Audita la política de autenticación SSH/MFA del servidor, refuerza permisos de configuración y valida el servicio.",
            completionFlag = "FLAG{m5_l5_mfa_ssh_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m5_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar política de autenticación en mfa_policy.conf",
                    objective = "Revisa el archivo mfa_policy.conf para comprobar si la autenticación multifactor FIDO2/TOTP está activa.",
                    hintLevel1 = "Lee el contenido de mfa_policy.conf con cat o grep.",
                    hintLevel2 = "Estructura sugerida: cat mfa_policy.conf",
                    referenceCommand = "cat mfa_policy.conf",
                    clueRevealed = "mfa_policy.conf indica PasswordAuthentication=yes y FIDO2 requerido para cuentas admin.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep", "head", "less"),
                        requiredArgGroups = listOf(setOf("mfa_policy.conf", "sshd_config"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar acceso por contraseña en sshd_config",
                    objective = "Busca directivas de autenticación (PasswordAuthentication o PermitRootLogin) en sshd_config.",
                    hintLevel1 = "Usa grep sobre sshd_config para inspeccionar políticas de acceso.",
                    hintLevel2 = "Estructura sugerida: grep Password sshd_config (o cat sshd_config).",
                    referenceCommand = "grep Password sshd_config",
                    clueRevealed = "Detectado: sshd_config debe priorizar llaves públicas + MFA y restringir permisos del archivo.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep", "cat"),
                        requiredArgGroups = listOf(setOf("sshd_config"))
                    )
                ),
                LabPhaseStep(
                    id = "m5_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Asegurar permisos y recargar el servicio SSH",
                    objective = "Aplica chmod 600 a mfa_policy.conf (o sshd_config) o verifica el servicio sshd con systemctl.",
                    hintLevel1 = "Restringe permisos con chmod 600 o valida el estado del demonio con systemctl.",
                    hintLevel2 = "Estructura sugerida: chmod 600 mfa_policy.conf",
                    referenceCommand = "chmod 600 mfa_policy.conf",
                    clueRevealed = "Política MFA protegida con permisos mínimos (0600) y lista para autenticación robusta.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("600", "400"), setOf("mfa_policy.conf", "sshd_config")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("systemctl"),
                                requiredArgGroups = listOf(setOf("status", "restart", "reload"), setOf("ssh", "sshd"))
                            )
                        )
                    )
                )
            )
        )
    )

    // =========================================================================
    // MÓDULO 6: AUDITORÍA DE CONFIGURACIÓN WEB, CONSULTAS SEGURAS Y CABECERAS
    // =========================================================================
    private fun module6Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m6_l1",
            missionSummary = "Audita cabeceras HTTP/HTTPS del portal local, verifica el certificado TLS y revisa flags seguros de cookies.",
            completionFlag = "FLAG{m6_l1_http_cookies_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m6_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar cabeceras de respuesta HTTP",
                    objective = "Consulta las cabeceras HTTP de portal.local para inspeccionar código de estado, servidor y cookies.",
                    hintLevel1 = "Usa curl con la bandera -I apuntando a portal.local.",
                    hintLevel2 = "Estructura sugerida: curl -I portal.local",
                    referenceCommand = "curl -I portal.local",
                    clueRevealed = "Respuesta HTTP/1.1 200 OK obtenida con detalle de Set-Cookie y cabeceras de seguridad.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(setOf("-i", "--head"), setOf("portal.local", "http://portal.local", "https://portal.local", "192.168.1.254"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Revisar atributos de cookies en web_headers.conf",
                    objective = "Verifica que la configuración web_headers.conf incluya los atributos HttpOnly, Secure y SameSite.",
                    hintLevel1 = "Inspecciona web_headers.conf usando grep o cat.",
                    hintLevel2 = "Estructura sugerida: grep Cookie web_headers.conf (o cat web_headers.conf).",
                    referenceCommand = "grep Cookie web_headers.conf",
                    clueRevealed = "Se identificó la configuración de cookies; es necesario mantener HttpOnly y Secure activos.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep", "cat"),
                        requiredArgGroups = listOf(setOf("web_headers.conf"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Verificar certificado TLS del servidor web",
                    objective = "Inspecciona el certificado cert_portal.pem con openssl para confirmar cifrado moderno en transporte.",
                    hintLevel1 = "Usa openssl x509 para inspeccionar cert_portal.pem.",
                    hintLevel2 = "Estructura sugerida: openssl x509 -in cert_portal.pem -text -noout",
                    referenceCommand = "openssl x509 -in cert_portal.pem -text -noout",
                    clueRevealed = "Transporte HTTPS y configuración de cookies auditados con éxito.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("openssl"),
                        requiredArgGroups = listOf(setOf("x509", "s_client"), setOf("cert_portal.pem", "portal.local:443"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m6_l2",
            missionSummary = "Realiza una revisión estática defensiva del código de acceso a datos en db_query.py y verifica el patrón seguro parametrizado.",
            completionFlag = "FLAG{m6_l2_sql_code_audit_done}",
            phases = listOf(
                LabPhaseStep(
                    id = "m6_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar el archivo de consultas db_query.py",
                    objective = "Lee el archivo db_query.py para identificar cómo se construyen las consultas a la base de datos.",
                    hintLevel1 = "Usa cat para inspeccionar el código fuente de db_query.py.",
                    hintLevel2 = "Estructura sugerida: cat db_query.py",
                    referenceCommand = "cat db_query.py",
                    clueRevealed = "Se detectó concatenación directa de cadenas en consulta_legacy y una versión segura parametrizada.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("db_query.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Localizar patrones de consulta en el código",
                    objective = "Usa grep para localizar las líneas con SELECT o execute dentro de db_query.py y comparar ambos enfoques.",
                    hintLevel1 = "Filtra las sentencias SQL dentro de db_query.py usando grep.",
                    hintLevel2 = "Estructura sugerida: grep SELECT db_query.py",
                    referenceCommand = "grep SELECT db_query.py",
                    clueRevealed = "Línea vulnerable aislada; los marcadores de posición (?) separan lógica SQL de los datos del usuario.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("select", "execute", "where"), setOf("db_query.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Ejecutar prueba unitaria de consulta parametrizada",
                    objective = "Ejecuta db_query.py con python3 para validar que la consulta parametrizada trata la entrada como dato literal.",
                    hintLevel1 = "Corre el script de verificación con el intérprete python3.",
                    hintLevel2 = "Estructura sugerida: python3 db_query.py",
                    referenceCommand = "python3 db_query.py",
                    clueRevealed = "Prueba defensiva aprobada: la consulta parametrizada impide alterar la estructura SQL.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("db_query.py"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m6_l3",
            missionSummary = "Audita el módulo de consultas parametrizadas, valida su ejecución segura y sella la integridad del código con SHA-256.",
            completionFlag = "FLAG{m6_l3_parameterized_queries_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m6_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Revisar implementación de Prepared Statements",
                    objective = "Verifica el uso de marcadores de parámetros (?) dentro de db_query.py.",
                    hintLevel1 = "Usa grep o cat sobre db_query.py para confirmar la función segura.",
                    hintLevel2 = "Estructura sugerida: grep cursor db_query.py (o cat db_query.py).",
                    referenceCommand = "grep cursor db_query.py",
                    clueRevealed = "Confirmado: cursor.execute usa tupla de parámetros en lugar de concatenación.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep", "cat"),
                        requiredArgGroups = listOf(setOf("db_query.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Validar la suite de pruebas de db_query.py",
                    objective = "Ejecuta db_query.py con python3 para confirmar que todos los casos de entrada pasan la validación.",
                    hintLevel1 = "Ejecuta db_query.py usando python3.",
                    hintLevel2 = "Estructura sugerida: python3 db_query.py",
                    referenceCommand = "python3 db_query.py",
                    clueRevealed = "Suite defensiva ejecutada: 100% de las entradas validadas mediante Prepared Statement.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("db_query.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Registrar huella SHA-256 del código endurecido",
                    objective = "Genera el hash SHA-256 de db_query.py para garantizar su integridad antes del despliegue.",
                    hintLevel1 = "Calcula el resumen criptográfico de db_query.py con sha256sum.",
                    hintLevel2 = "Estructura sugerida: sha256sum db_query.py",
                    referenceCommand = "sha256sum db_query.py",
                    clueRevealed = "Código parametrizado verificado y sellado con SHA-256.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("db_query.py"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m6_l4",
            missionSummary = "Audita la política Content-Security-Policy (CSP), verifica el escape HTML en cabeceras y endurece la configuración web.",
            completionFlag = "FLAG{m6_l4_csp_html_escape_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m6_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar cabeceras defensivas del portal",
                    objective = "Consulta las cabeceras HTTP de portal.local para revisar si existe la directiva Content-Security-Policy.",
                    hintLevel1 = "Usa curl en modo de solo cabeceras contra portal.local.",
                    hintLevel2 = "Estructura sugerida: curl -I portal.local",
                    referenceCommand = "curl -I portal.local",
                    clueRevealed = "Cabeceras recibidas; ahora verifica la configuración en nginx_sec.conf.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(setOf("-i", "--head"), setOf("portal.local", "http://portal.local", "https://portal.local", "192.168.1.254"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar directiva CSP en nginx_sec.conf",
                    objective = "Busca Content-Security-Policy dentro de nginx_sec.conf para verificar que bloquea scripts en línea no autorizados.",
                    hintLevel1 = "Usa grep para buscar Content-Security-Policy en nginx_sec.conf.",
                    hintLevel2 = "Estructura sugerida: grep Content-Security-Policy nginx_sec.conf",
                    referenceCommand = "grep Content-Security-Policy nginx_sec.conf",
                    clueRevealed = "Directiva default-src 'self' verificada en nginx_sec.conf.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep", "cat"),
                        requiredArgGroups = listOf(setOf("nginx_sec.conf", "web_headers.conf"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Proteger permisos y recargar el servidor web",
                    objective = "Restringe los permisos de nginx_sec.conf con chmod 644 (o 600) o recarga nginx con systemctl.",
                    hintLevel1 = "Usa chmod sobre nginx_sec.conf o recarga el servicio con systemctl.",
                    hintLevel2 = "Estructura sugerida: chmod 600 nginx_sec.conf (o systemctl reload nginx).",
                    referenceCommand = "chmod 600 nginx_sec.conf",
                    clueRevealed = "Configuración CSP protegida; defensa contra inyección de scripts reforzada.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("600", "644", "400"), setOf("nginx_sec.conf")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("systemctl"),
                                requiredArgGroups = listOf(setOf("reload", "restart", "status"), setOf("nginx", "apache2"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m6_l5",
            missionSummary = "Audita el conjunto completo de cabeceras de endurecimiento web (CSP, HSTS, X-Frame-Options) y valida el servicio HTTPS.",
            completionFlag = "FLAG{m6_l5_web_headers_hardening_ok}",
            phases = listOf(
                LabPhaseStep(
                    id = "m6_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar perfil de cabeceras en web_headers.conf",
                    objective = "Lee el archivo web_headers.conf para revisar las políticas HSTS, CSP y X-Frame-Options configuradas.",
                    hintLevel1 = "Muestra el archivo web_headers.conf usando cat.",
                    hintLevel2 = "Estructura sugerida: cat web_headers.conf",
                    referenceCommand = "cat web_headers.conf",
                    clueRevealed = "Confirmadas políticas HSTS max-age=31536000, X-Frame-Options: DENY y CSP estricta.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("web_headers.conf", "nginx_sec.conf"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Verificar Strict-Transport-Security en la configuración",
                    objective = "Filtra la cabecera Strict-Transport-Security en web_headers.conf para confirmar protección contra degradación HTTP.",
                    hintLevel1 = "Usa grep para buscar Strict-Transport-Security en web_headers.conf.",
                    hintLevel2 = "Estructura sugerida: grep Strict-Transport-Security web_headers.conf",
                    referenceCommand = "grep Strict-Transport-Security web_headers.conf",
                    clueRevealed = "HSTS verificado con includeSubDomains para forzar HTTPS.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("strict-transport-security", "hsts", "x-frame-options", "csp"), setOf("web_headers.conf", "nginx_sec.conf"))
                    )
                ),
                LabPhaseStep(
                    id = "m6_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Verificar el estado del servicio nginx y firewall HTTPS",
                    objective = "Comprueba el estado de nginx con systemctl (o permite explícitamente 443/tcp en ufw).",
                    hintLevel1 = "Usa systemctl status nginx o ufw allow 443/tcp.",
                    hintLevel2 = "Estructura sugerida: systemctl status nginx",
                    referenceCommand = "systemctl status nginx",
                    clueRevealed = "Servicio HTTPS activo con cabeceras de defensa integral verificadas.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("systemctl"),
                        requiredArgGroups = listOf(setOf("status", "reload", "restart"), setOf("nginx", "apache2")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("ufw"),
                                requiredArgGroups = listOf(setOf("allow", "deny"), setOf("443", "443/tcp", "80", "80/tcp"))
                            )
                        )
                    )
                )
            )
        )
    )
}
