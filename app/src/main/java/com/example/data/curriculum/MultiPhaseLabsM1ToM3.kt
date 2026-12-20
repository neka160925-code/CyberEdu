package com.example.data.curriculum

import com.example.model.LabPhaseRole
import com.example.model.LabPhaseStep
import com.example.model.PhaseCommandMatcher

/**
 * 3-step chained defensive diagnostic and auditing labs for Modules 1, 2, and 3 (15 lessons).
 */
object MultiPhaseLabsM1ToM3 {

    fun getSpecs(): List<MultiPhaseLabSpec> = module1Specs() + module2Specs() + module3Specs()

    // =========================================================================
    // MÓDULO 1: FUNDAMENTOS DE REDES E INTERNET
    // =========================================================================
    private fun module1Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m1_l1",
            missionSummary = "Identifica tu interfaz local y gateway, verifica conectividad hacia el router y comprueba el enrutamiento.",
            completionFlag = "FLAG{m1_l1_network_basics_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m1_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Consultar IP local y máscara de subred",
                    objective = "Inspecciona tu interfaz de red activa para identificar tu IP local (192.168.1.10) y el gateway.",
                    hintLevel1 = "Usa ifconfig o ip addr para consultar la interfaz wlan0.",
                    hintLevel2 = "Estructura sugerida: ifconfig",
                    referenceCommand = "ifconfig",
                    clueRevealed = "Interfaz wlan0 activa en 192.168.1.10 con gateway 192.168.1.254.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("ifconfig", "ip"))
                ),
                LabPhaseStep(
                    id = "m1_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Comprobar conectividad ICMP con el gateway",
                    objective = "Envía paquetes ICMP al gateway doméstico 192.168.1.254 para medir latencia y disponibilidad.",
                    hintLevel1 = "Usa ping hacia la IP del gateway 192.168.1.254.",
                    hintLevel2 = "Estructura sugerida: ping 192.168.1.254",
                    referenceCommand = "ping 192.168.1.254",
                    clueRevealed = "El gateway 192.168.1.254 responde con 0% pérdida de paquetes.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ping"),
                        requiredArgGroups = listOf(setOf("192.168.1.254"))
                    )
                ),
                LabPhaseStep(
                    id = "m1_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Verificar ruta de salida hacia Internet",
                    objective = "Traza los saltos de red hacia 8.8.8.8 para comprobar que el primer salto sea tu gateway legítimo.",
                    hintLevel1 = "Usa traceroute hacia 8.8.8.8.",
                    hintLevel2 = "Estructura sugerida: traceroute 8.8.8.8",
                    referenceCommand = "traceroute 8.8.8.8",
                    clueRevealed = "Ruta validada: primer salto confirmado en CasaLab-Gateway (192.168.1.254).",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("traceroute", "tracepath")
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m1_l2",
            missionSummary = "Audita el gateway predeterminado, valida el primer salto de ruta y verifica el firewall local.",
            completionFlag = "FLAG{m1_l2_gateway_route_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m1_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Confirmar puerta de enlace en interfaz local",
                    objective = "Consulta la configuración IP local con ifconfig o ip para validar el gateway actual.",
                    hintLevel1 = "Ejecuta ifconfig o ip a.",
                    hintLevel2 = "Estructura sugerida: ip a",
                    referenceCommand = "ip a",
                    clueRevealed = "Gateway configurado en 192.168.1.254 sobre la red CasaLab_WiFi.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("ip", "ifconfig"))
                ),
                LabPhaseStep(
                    id = "m1_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Trazar saltos hacia 8.8.8.8",
                    objective = "Verifica con traceroute que el tráfico salga a través de 192.168.1.254 sin saltos desconocidos.",
                    hintLevel1 = "Usa traceroute 8.8.8.8.",
                    hintLevel2 = "Estructura sugerida: traceroute 8.8.8.8",
                    referenceCommand = "traceroute 8.8.8.8",
                    clueRevealed = "Primer salto confirmado en 192.168.1.254 sin desvío de ruta.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("traceroute", "tracepath"))
                ),
                LabPhaseStep(
                    id = "m1_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Comprobar política activa de firewall",
                    objective = "Consulta el estado del firewall defensivo UFW para validar la política deny incoming.",
                    hintLevel1 = "Ejecuta ufw status.",
                    hintLevel2 = "Estructura sugerida: ufw status",
                    referenceCommand = "ufw status",
                    clueRevealed = "Firewall activo con política predeterminada de bloqueo entrante.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("ufw", "iptables"))
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m1_l3",
            missionSummary = "Inspecciona puertos locales en escucha, audita los servicios del gateway y valida las reglas de firewall.",
            completionFlag = "FLAG{m1_l3_ports_surface_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m1_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Listar puertos TCP/UDP locales en escucha",
                    objective = "Usa ss -tulnp (o netstat) para inspeccionar qué servicios escuchan en tu equipo local.",
                    hintLevel1 = "Ejecuta ss -tulnp para ver puertos abiertos localmente.",
                    hintLevel2 = "Estructura sugerida: ss -tulnp",
                    referenceCommand = "ss -tulnp",
                    clueRevealed = "Solo SSH (puerto 22) escucha en el equipo local; continúa auditando el gateway.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("ss", "netstat"))
                ),
                LabPhaseStep(
                    id = "m1_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Inspeccionar puertos y versiones del gateway",
                    objective = "Ejecuta un escaneo de versiones con nmap -sV sobre 192.168.1.254 para auditar servicios expuestos.",
                    hintLevel1 = "Usa nmap -sV apuntando a 192.168.1.254.",
                    hintLevel2 = "Estructura sugerida: nmap -sV 192.168.1.254",
                    referenceCommand = "nmap -sV 192.168.1.254",
                    clueRevealed = "Detectados puertos 53, 80 y 8080 en el gateway; revisa el firewall.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nmap"),
                        requiredArgGroups = listOf(setOf("192.168.1.254", "192.168.1.0/24"))
                    )
                ),
                LabPhaseStep(
                    id = "m1_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Bloquear puerto riesgoso con UFW",
                    objective = "Aplica una regla defensiva en UFW (por ejemplo ufw deny 23 o ufw deny 8080) para reducir la superficie expuesta.",
                    hintLevel1 = "Usa ufw deny seguido del puerto innecesario (23 o 8080).",
                    hintLevel2 = "Estructura sugerida: ufw deny 23",
                    referenceCommand = "ufw deny 23",
                    clueRevealed = "Superficie de red reducida con regla explícita en UFW.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("deny", "status"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m1_l4",
            missionSummary = "Revisa la tabla ARP local, descubre hosts en la subred y audita tráfico sospechoso.",
            completionFlag = "FLAG{m1_l4_arp_table_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m1_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar tabla ARP de vecinos",
                    objective = "Consulta la correspondencia IP-MAC en tu red local con arp -a (o ip neigh).",
                    hintLevel1 = "Usa arp -a o ip neigh para revisar las direcciones MAC.",
                    hintLevel2 = "Estructura sugerida: arp -a",
                    referenceCommand = "arp -a",
                    clueRevealed = "Se detectó un equipo desconocido en 192.168.1.88 con MAC aleatoria.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("arp", "ip")
                    )
                ),
                LabPhaseStep(
                    id = "m1_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Inventariar subred local con Nmap",
                    objective = "Escanea 192.168.1.0/24 con nmap para confirmar los equipos activos en CasaLab_WiFi.",
                    hintLevel1 = "Usa nmap sobre el rango 192.168.1.0/24.",
                    hintLevel2 = "Estructura sugerida: nmap 192.168.1.0/24",
                    referenceCommand = "nmap 192.168.1.0/24",
                    clueRevealed = "Inventario de subred completado con el equipo no autorizado 192.168.1.88.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nmap"),
                        requiredArgGroups = listOf(setOf("192.168.1.0/24", "192.168.1.88"))
                    )
                ),
                LabPhaseStep(
                    id = "m1_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Capturar y verificar cifrado de tráfico local",
                    objective = "Ejecuta tcpdump -i wlan0 para comprobar qué tráfico viaja cifrado y detectar sesiones inseguras.",
                    hintLevel1 = "Usa tcpdump -i wlan0 para auditar paquetes locales.",
                    hintLevel2 = "Estructura sugerida: tcpdump -i wlan0",
                    referenceCommand = "tcpdump -i wlan0",
                    clueRevealed = "Auditoría ARP y captura de red completadas.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("tcpdump"))
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m1_l5",
            missionSummary = "Audita la resolución DNS, inspecciona paquetes HTTP vs TLS y verifica cabeceras de seguridad.",
            completionFlag = "FLAG{m1_l5_dns_tls_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m1_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Consultar resolución DNS de un dominio",
                    objective = "Ejecuta nslookup (o dig) para comprobar qué servidor DNS responde tus consultas.",
                    hintLevel1 = "Usa nslookup casita.local o dig casita.local.",
                    hintLevel2 = "Estructura sugerida: nslookup casita.local",
                    referenceCommand = "nslookup casita.local",
                    clueRevealed = "Servidor DNS local verificado en 192.168.1.254.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("nslookup", "dig"))
                ),
                LabPhaseStep(
                    id = "m1_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Comparar tráfico HTTP vs TLS con tcpdump",
                    objective = "Analiza una captura simulada con tcpdump -i wlan0 para distinguir datos en texto plano frente a TLSv1.3.",
                    hintLevel1 = "Ejecuta tcpdump -i wlan0.",
                    hintLevel2 = "Estructura sugerida: tcpdump -i wlan0",
                    referenceCommand = "tcpdump -i wlan0",
                    clueRevealed = "Diferencia confirmada: HTTP expone texto plano mientras TLSv1.3 cifra los datos.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("tcpdump"))
                ),
                LabPhaseStep(
                    id = "m1_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Verificar certificado TLS del portal",
                    objective = "Inspecciona cert_portal.pem con openssl x509 -in cert_portal.pem -text -noout.",
                    hintLevel1 = "Usa openssl x509 sobre cert_portal.pem.",
                    hintLevel2 = "Estructura sugerida: openssl x509 -in cert_portal.pem -text -noout",
                    referenceCommand = "openssl x509 -in cert_portal.pem -text -noout",
                    clueRevealed = "Certificado TLS validado correctamente.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("openssl"),
                        requiredArgGroups = listOf(setOf("cert_portal.pem"))
                    )
                )
            )
        )
    )

    // =========================================================================
    // MÓDULO 2: PYTHON PARA CIBERSEGURIDAD
    // =========================================================================
    private fun module2Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m2_l1",
            missionSummary = "Inspecciona el script parse_ips.py, ejecútalo en la terminal y valida su integridad SHA-256.",
            completionFlag = "FLAG{m2_l1_python_ip_parser}",
            phases = listOf(
                LabPhaseStep(
                    id = "m2_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Revisar el código fuente de parse_ips.py",
                    objective = "Lee el contenido de parse_ips.py con cat para revisar cómo limpia espacios y valida IPs.",
                    hintLevel1 = "Usa cat parse_ips.py.",
                    hintLevel2 = "Estructura sugerida: cat parse_ips.py",
                    referenceCommand = "cat parse_ips.py",
                    clueRevealed = "Script parse_ips.py revisado: limpia espacios invisibles con .strip().",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("parse_ips.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar parse_ips.py con python3",
                    objective = "Corre python3 parse_ips.py para verificar el filtrado limpio de direcciones IP.",
                    hintLevel1 = "Ejecuta python3 parse_ips.py.",
                    hintLevel2 = "Estructura sugerida: python3 parse_ips.py",
                    referenceCommand = "python3 parse_ips.py",
                    clueRevealed = "IPs normalizadas correctamente sin espacios invisibles.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("parse_ips.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Sellar integridad del script con SHA-256",
                    objective = "Calcula el hash SHA-256 de parse_ips.py con sha256sum para controlar futuras modificaciones.",
                    hintLevel1 = "Usa sha256sum parse_ips.py.",
                    hintLevel2 = "Estructura sugerida: sha256sum parse_ips.py",
                    referenceCommand = "sha256sum parse_ips.py",
                    clueRevealed = "Integridad de parse_ips.py registrada con SHA-256.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("parse_ips.py"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m2_l2",
            missionSummary = "Audita filter_iocs.py, ejecuta el filtrado de indicadores y busca fallos en auth.log.",
            completionFlag = "FLAG{m2_l2_python_sets_iocs}",
            phases = listOf(
                LabPhaseStep(
                    id = "m2_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Leer filter_iocs.py",
                    objective = "Inspecciona filter_iocs.py con cat para ver cómo usa conjuntos (sets) para eliminar duplicados.",
                    hintLevel1 = "Usa cat filter_iocs.py.",
                    hintLevel2 = "Estructura sugerida: cat filter_iocs.py",
                    referenceCommand = "cat filter_iocs.py",
                    clueRevealed = "Conjuntos de Python identificados para cruce rápido de indicadores.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("filter_iocs.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar filter_iocs.py",
                    objective = "Ejecuta python3 filter_iocs.py para detectar IPs sospechosas únicas.",
                    hintLevel1 = "Usa python3 filter_iocs.py.",
                    hintLevel2 = "Estructura sugerida: python3 filter_iocs.py",
                    referenceCommand = "python3 filter_iocs.py",
                    clueRevealed = "Indicadores correlacionados con éxito.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("filter_iocs.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Correlacionar alertas en auth.log",
                    objective = "Filtra eventos FAIL en auth.log usando grep para confirmar la IP fuente.",
                    hintLevel1 = "Usa grep FAIL auth.log.",
                    hintLevel2 = "Estructura sugerida: grep FAIL auth.log",
                    referenceCommand = "grep FAIL auth.log",
                    clueRevealed = "Eventos correlacionados en auth.log listos para mitigación.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("auth.log"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m2_l3",
            missionSummary = "Revisa audit_ports.py, ejecútalo para clasificar puertos riesgosos y verifica permisos del script.",
            completionFlag = "FLAG{m2_l3_python_port_audit}",
            phases = listOf(
                LabPhaseStep(
                    id = "m2_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar audit_ports.py",
                    objective = "Lee audit_ports.py con cat para revisar el diccionario de puertos y reglas de clasificación.",
                    hintLevel1 = "Usa cat audit_ports.py.",
                    hintLevel2 = "Estructura sugerida: cat audit_ports.py",
                    referenceCommand = "cat audit_ports.py",
                    clueRevealed = "Diccionario de puertos revisado (23, 80, 8080 marcados para revisión).",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("audit_ports.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar audit_ports.py",
                    objective = "Corre python3 audit_ports.py para generar el diagnóstico de puertos.",
                    hintLevel1 = "Usa python3 audit_ports.py.",
                    hintLevel2 = "Estructura sugerida: python3 audit_ports.py",
                    referenceCommand = "python3 audit_ports.py",
                    clueRevealed = "Puertos riesgosos reportados automáticamente.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("audit_ports.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Proteger permisos del script",
                    objective = "Aplica chmod 700 audit_ports.py para limitar la ejecución al propietario.",
                    hintLevel1 = "Usa chmod 700 audit_ports.py.",
                    hintLevel2 = "Estructura sugerida: chmod 700 audit_ports.py",
                    referenceCommand = "chmod 700 audit_ports.py",
                    clueRevealed = "Permisos de audit_ports.py endurecidos (700).",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("audit_ports.py"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m2_l4",
            missionSummary = "Audita check_pass.py, evalúa la fortaleza de contraseñas y valida la política de acceso.",
            completionFlag = "FLAG{m2_l4_password_policy_checked}",
            phases = listOf(
                LabPhaseStep(
                    id = "m2_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Revisar check_pass.py",
                    objective = "Lee check_pass.py con cat para inspeccionar los criterios de longitud y complejidad.",
                    hintLevel1 = "Usa cat check_pass.py.",
                    hintLevel2 = "Estructura sugerida: cat check_pass.py",
                    referenceCommand = "cat check_pass.py",
                    clueRevealed = "Reglas de validación de contraseñas revisadas.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("check_pass.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar auditor de contraseñas",
                    objective = "Ejecuta python3 check_pass.py para comprobar qué claves de ejemplo son débiles.",
                    hintLevel1 = "Usa python3 check_pass.py.",
                    hintLevel2 = "Estructura sugerida: python3 check_pass.py",
                    referenceCommand = "python3 check_pass.py",
                    clueRevealed = "Claves débiles detectadas por baja longitud/complejidad.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("check_pass.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Verificar política MFA local",
                    objective = "Revisa mfa_policy.conf con cat para validar el refuerzo de autenticación.",
                    hintLevel1 = "Usa cat mfa_policy.conf.",
                    hintLevel2 = "Estructura sugerida: cat mfa_policy.conf",
                    referenceCommand = "cat mfa_policy.conf",
                    clueRevealed = "Política de contraseñas y MFA auditadas.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("mfa_policy.conf"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m2_l5",
            missionSummary = "Revisa gen_report.py, genera el reporte defensivo y sella su integridad con SHA-256.",
            completionFlag = "FLAG{m2_l5_audit_report_sealed}",
            phases = listOf(
                LabPhaseStep(
                    id = "m2_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar manejo de errores en gen_report.py",
                    objective = "Lee gen_report.py con cat para verificar el uso de bloques try/except.",
                    hintLevel1 = "Usa cat gen_report.py.",
                    hintLevel2 = "Estructura sugerida: cat gen_report.py",
                    referenceCommand = "cat gen_report.py",
                    clueRevealed = "Bloques try/except confirmados para tolerar líneas corruptas.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("gen_report.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar gen_report.py",
                    objective = "Corre python3 gen_report.py para compilar el reporte de auditoría.",
                    hintLevel1 = "Usa python3 gen_report.py.",
                    hintLevel2 = "Estructura sugerida: python3 gen_report.py",
                    referenceCommand = "python3 gen_report.py",
                    clueRevealed = "Reporte de hallazgos generado sin excepciones.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("gen_report.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m2_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Calcular huella SHA-256 del reporte",
                    objective = "Usa sha256sum reporte_auditoria.txt para garantizar integridad del informe.",
                    hintLevel1 = "Ejecuta sha256sum reporte_auditoria.txt.",
                    hintLevel2 = "Estructura sugerida: sha256sum reporte_auditoria.txt",
                    referenceCommand = "sha256sum reporte_auditoria.txt",
                    clueRevealed = "Reporte sellado con huella SHA-256.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("reporte_auditoria.txt"))
                    )
                )
            )
        )
    )

    // =========================================================================
    // MÓDULO 3: AUDITORÍA ÉTICA SIMULADA
    // =========================================================================
    private fun module3Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m3_l1",
            missionSummary = "Revisa las notas de alcance autorizado, inventaría los archivos del entorno y confirma tu interfaz local.",
            completionFlag = "FLAG{m3_l1_scope_authorized}",
            phases = listOf(
                LabPhaseStep(
                    id = "m3_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Leer alcance autorizado en notas_auditoria.txt",
                    objective = "Inspecciona notas_auditoria.txt con cat para validar el alcance (Scope) permitido antes de escanear.",
                    hintLevel1 = "Usa cat notas_auditoria.txt.",
                    hintLevel2 = "Estructura sugerida: cat notas_auditoria.txt",
                    referenceCommand = "cat notas_auditoria.txt",
                    clueRevealed = "Alcance autorizado confirmado: subred 192.168.1.0/24 (CasaLab_WiFi).",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("notas_auditoria.txt"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Confirmar dirección local dentro del alcance",
                    objective = "Verifica con ifconfig o ip que tu equipo pertenezca a la subred autorizada.",
                    hintLevel1 = "Ejecuta ifconfig o ip a.",
                    hintLevel2 = "Estructura sugerida: ifconfig",
                    referenceCommand = "ifconfig",
                    clueRevealed = "Equipo confirmado dentro de 192.168.1.0/24.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("ifconfig", "ip"))
                ),
                LabPhaseStep(
                    id = "m3_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Validar configuración del router de laboratorio",
                    objective = "Inspecciona router_config.cfg con cat para documentar el estado inicial.",
                    hintLevel1 = "Usa cat router_config.cfg.",
                    hintLevel2 = "Estructura sugerida: cat router_config.cfg",
                    referenceCommand = "cat router_config.cfg",
                    clueRevealed = "Línea base documentada respetando el alcance ético.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("router_config.cfg"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m3_l2",
            missionSummary = "Descubre todos los dispositivos en CasaLab_WiFi, analiza al host desconocido 192.168.1.88 y bloquea su tráfico.",
            completionFlag = "FLAG{m3_l2_rogue_host_contained}",
            phases = listOf(
                LabPhaseStep(
                    id = "m3_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Descubrir dispositivos activos en 192.168.1.0/24",
                    objective = "Ejecuta nmap 192.168.1.0/24 para inventariar los hosts conectados a la red local.",
                    hintLevel1 = "Usa nmap 192.168.1.0/24.",
                    hintLevel2 = "Estructura sugerida: nmap 192.168.1.0/24",
                    referenceCommand = "nmap 192.168.1.0/24",
                    clueRevealed = "Host no reconocido identificado en 192.168.1.88.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nmap"),
                        requiredArgGroups = listOf(setOf("192.168.1.0/24"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar puertos del equipo 192.168.1.88",
                    objective = "Ejecuta nmap -sV 192.168.1.88 para identificar servicios sospechosos.",
                    hintLevel1 = "Usa nmap -sV 192.168.1.88.",
                    hintLevel2 = "Estructura sugerida: nmap -sV 192.168.1.88",
                    referenceCommand = "nmap -sV 192.168.1.88",
                    clueRevealed = "Puerto 4444 abierto detectado en 192.168.1.88.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nmap"),
                        requiredArgGroups = listOf(setOf("192.168.1.88"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Bloquear el host sospechoso en el firewall",
                    objective = "Aplica ufw deny from 192.168.1.88 para aislar el equipo no autorizado.",
                    hintLevel1 = "Usa ufw deny from 192.168.1.88.",
                    hintLevel2 = "Estructura sugerida: ufw deny from 192.168.1.88",
                    referenceCommand = "ufw deny from 192.168.1.88",
                    clueRevealed = "Host 192.168.1.88 aislado mediante regla defensiva UFW.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("192.168.1.88", "4444"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m3_l3",
            missionSummary = "Inspecciona el panel HTTP del gateway, audita el puerto WAN 8080 y cierra su acceso remoto.",
            completionFlag = "FLAG{m3_l3_router_wan_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m3_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar cabeceras HTTP del gateway",
                    objective = "Ejecuta curl -I 192.168.1.254 para auditar el panel de administración del router.",
                    hintLevel1 = "Usa curl -I 192.168.1.254.",
                    hintLevel2 = "Estructura sugerida: curl -I 192.168.1.254",
                    referenceCommand = "curl -I 192.168.1.254",
                    clueRevealed = "Panel HTTP detectado en 192.168.1.254 sin redirección HTTPS.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(setOf("192.168.1.254"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Verificar puertos administrativos del gateway",
                    objective = "Audita 192.168.1.254 con nmap -sV para confirmar si el puerto WAN 8080 sigue expuesto.",
                    hintLevel1 = "Usa nmap -sV 192.168.1.254.",
                    hintLevel2 = "Estructura sugerida: nmap -sV 192.168.1.254",
                    referenceCommand = "nmap -sV 192.168.1.254",
                    clueRevealed = "Puerto 8080 (gestión remota WAN) detectado abierto.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("nmap"),
                        requiredArgGroups = listOf(setOf("192.168.1.254"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Cerrar acceso externo al puerto 8080",
                    objective = "Bloquea el puerto 8080 con ufw deny 8080.",
                    hintLevel1 = "Ejecuta ufw deny 8080.",
                    hintLevel2 = "Estructura sugerida: ufw deny 8080",
                    referenceCommand = "ufw deny 8080",
                    clueRevealed = "Puerto WAN 8080 bloqueado correctamente.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("8080"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m3_l4",
            missionSummary = "Audita el perfil de cifrado Wi-Fi, revisa router_config.cfg y valida la configuración inalámbrica.",
            completionFlag = "FLAG{m3_l4_wifi_encryption_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m3_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Diagnosticar cifrado Wi-Fi en wlan0",
                    objective = "Ejecuta iwlist wlan0 scan para inspeccionar el perfil inalámbrico y detectar WEP/WPS.",
                    hintLevel1 = "Usa iwlist wlan0 scan.",
                    hintLevel2 = "Estructura sugerida: iwlist wlan0 scan",
                    referenceCommand = "iwlist wlan0 scan",
                    clueRevealed = "Perfil Wi-Fi inspeccionado: verifica las políticas de WPA3 y WPS en router_config.cfg.",
                    matcher = PhaseCommandMatcher(acceptedTools = setOf("iwlist"))
                ),
                LabPhaseStep(
                    id = "m3_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar router_config.cfg",
                    objective = "Revisa router_config.cfg con cat o grep para comprobar el modo de cifrado y WPS.",
                    hintLevel1 = "Usa cat router_config.cfg.",
                    hintLevel2 = "Estructura sugerida: cat router_config.cfg",
                    referenceCommand = "cat router_config.cfg",
                    clueRevealed = "Parámetros inalámbricos auditados en router_config.cfg.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("router_config.cfg"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Restringir permisos del archivo de configuración",
                    objective = "Aplica chmod 600 router_config.cfg para proteger los ajustes del router.",
                    hintLevel1 = "Usa chmod 600 router_config.cfg.",
                    hintLevel2 = "Estructura sugerida: chmod 600 router_config.cfg",
                    referenceCommand = "chmod 600 router_config.cfg",
                    clueRevealed = "Configuración inalámbrica auditada y protegida.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("router_config.cfg"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m3_l5",
            missionSummary = "Audita auth.log para detectar intentos fallidos repetidos, identifica la IP origen y bloquéala en UFW.",
            completionFlag = "FLAG{m3_l5_bruteforce_blocked}",
            phases = listOf(
                LabPhaseStep(
                    id = "m3_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Filtrar intentos fallidos en auth.log",
                    objective = "Ejecuta grep FAIL auth.log para localizar intentos repetidos de acceso.",
                    hintLevel1 = "Usa grep FAIL auth.log.",
                    hintLevel2 = "Estructura sugerida: grep FAIL auth.log",
                    referenceCommand = "grep FAIL auth.log",
                    clueRevealed = "Múltiples eventos FAIL provenientes de 192.168.1.88.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("auth.log"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar detector de fuerza bruta",
                    objective = "Corre python3 bruteforce_detector.py para confirmar si supera el umbral de alerta.",
                    hintLevel1 = "Usa python3 bruteforce_detector.py.",
                    hintLevel2 = "Estructura sugerida: python3 bruteforce_detector.py",
                    referenceCommand = "python3 bruteforce_detector.py",
                    clueRevealed = "Alerta confirmada: 192.168.1.88 superó el umbral de intentos fallidos.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("bruteforce_detector.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m3_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Bloquear IP de origen en UFW",
                    objective = "Bloquea el origen de los intentos fallidos ejecutando ufw deny from 192.168.1.88.",
                    hintLevel1 = "Usa ufw deny from 192.168.1.88.",
                    hintLevel2 = "Estructura sugerida: ufw deny from 192.168.1.88",
                    referenceCommand = "ufw deny from 192.168.1.88",
                    clueRevealed = "Origen de fuerza bruta bloqueado y documentado.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("192.168.1.88"))
                    )
                )
            )
        )
    )
}
