package com.example.data

import kotlin.math.roundToInt

data class AdGraphNode(
    val id: String,
    val label: String,
    val role: String,
    val xFraction: Float,
    val yFraction: Float
)

data class AdTacticalOption(
    val id: String,
    val label: String,
    val isStealthy: Boolean,
    val noiseDelta: Int,
    val feedback: String
)

data class AdAttackStep(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val targetNodeId: String,
    val mitreTag: String,
    val scenario: String,
    val defenseFix: String,
    val options: List<AdTacticalOption>
)

data class LinuxPersistenceCase(
    val id: String,
    val title: String,
    val artifactPath: String,
    val mechanismSummary: String,
    val socDetectionCommand: String,
    val hardeningFix: String
)

data class WafEducationalCase(
    val id: String,
    val title: String,
    val attackerConcept: String,
    val whyModernWafBlocksIt: String,
    val definitiveCodeFix: String
)

data class MitreTacticMission(
    val id: String,
    val tacticId: String,
    val tacticName: String,
    val techniqueSummary: String,
    val scenarioPrompt: String,
    val stealthyChoice: String,
    val noisyChoice: String,
    val stealthyNoiseDelta: Int,
    val noisyNoiseDelta: Int,
    val remediationControl: String
)

object RedTeamOpsRepository {

    const val MAX_SOC_NOISE = 100

    fun getAdGraphNodes(): List<AdGraphNode> = listOf(
        AdGraphNode("usr_estandar", "Usuario", "Cuenta base sin privilegios", 0.14f, 0.50f),
        AdGraphNode("ws_01", "WS-01", "Estación Windows 11", 0.34f, 0.25f),
        AdGraphNode("svc_sql", "svc_sql", "Cuenta Servicio (SPN)", 0.52f, 0.72f),
        AdGraphNode("filesrv", "FileSrv-01", "Servidor Archivos", 0.70f, 0.30f),
        AdGraphNode("dc_01", "DC-01", "Domain Admin (Meta)", 0.88f, 0.52f)
    )

    fun getAdAttackSteps(): List<AdAttackStep> = listOf(
        AdAttackStep(
            id = "ad_01_bloodhound",
            stepNumber = 1,
            title = "Mapeo de Rutas BloodHound (LDAP)",
            targetNodeId = "ws_01",
            mitreTag = "T1087 · Account Discovery",
            scenario = "Acabas de obtener un usuario estándar auditado en WS-01. Necesitas descubrir relaciones de confianza y grupos delegados hacia servidores internos sin disparar alertas en el Controlador de Dominio.",
            defenseFix = "Mitigación: Limita permisos de lectura LDAP innecesarios, segmenta estaciones con firewall local y monitorea consultas LDAP masivas (Event ID 4662 / MDI).",
            options = listOf(
                AdTacticalOption(
                    id = "ad_01_stealth",
                    label = "Consultar solo grupos y ACLs específicas de WS-01 (baja tasa)",
                    isStealthy = true,
                    noiseDelta = 15,
                    feedback = "Correcto (+15% ruido): Consulta acotada que traza la ruta Usuario → WS-01 → svc_sql sin inundar los logs de LDAP."
                ),
                AdTacticalOption(
                    id = "ad_01_noisy",
                    label = "Volcar todo el árbol AD con hilos masivos (-CollectionMethod All agresivo)",
                    isStealthy = false,
                    noiseDelta = 45,
                    feedback = "¡Mucho ruido! (+45% ruido): Consultas LDAP masivas dispararon alertas de comportamiento en el SOC."
                )
            )
        ),
        AdAttackStep(
            id = "ad_02_kerberoast",
            stepNumber = 2,
            title = "Auditoría de Cuentas SPN (Kerberoasting Conceptual)",
            targetNodeId = "svc_sql",
            mitreTag = "T1558.003 · Kerberoasting",
            scenario = "El mapa muestra que svc_sql posee un Service Principal Name (SPN) con cifrado RC4 heredado y permisos sobre FileSrv-01. ¿Cómo verificas este riesgo de forma controlada?",
            defenseFix = "Mitigación: Migra cuentas de servicio a gMSA (Group Managed Service Accounts) de rotación automática, desactiva RC4 en favor de AES-256 y exige claves > 25 caracteres.",
            options = listOf(
                AdTacticalOption(
                    id = "ad_02_stealth",
                    label = "Solicitar 1 ticket TGS específico para auditar si permite RC4 débil",
                    isStealthy = true,
                    noiseDelta = 15,
                    feedback = "Correcto (+15% ruido): Confirmas que svc_sql negocia RC4 (Event ID 4769) sin generar miles de peticiones."
                ),
                AdTacticalOption(
                    id = "ad_02_noisy",
                    label = "Solicitar TGS de todos los SPN del dominio en 1 segundo",
                    isStealthy = false,
                    noiseDelta = 45,
                    feedback = "¡Alerta SOC! (+45% ruido): Ráfaga de eventos 4769 RC4 detectada inmediatamente por el SIEM."
                )
            )
        ),
        AdAttackStep(
            id = "ad_03_pth",
            stepNumber = 3,
            title = "Control de Movimiento Lateral (Pass-the-Hash Conceptual)",
            targetNodeId = "filesrv",
            mitreTag = "T1550.002 · Pass the Hash",
            scenario = "En FileSrv-01 existen sesiones administrativas cacheadas en memoria por reutilización de credenciales locales. Evalúas si el dominio bloquea la reutilización lateral de hashes NTLM.",
            defenseFix = "Mitigación: Activa Windows Defender Credential Guard, usa Microsoft LAPS para claves locales únicas, agrega cuentas sensibles a Protected Users y restringe NTLM.",
            options = listOf(
                AdTacticalOption(
                    id = "ad_03_stealth",
                    label = "Auditar postura de LAPS, Credential Guard y firma SMB en FileSrv-01",
                    isStealthy = true,
                    noiseDelta = 15,
                    feedback = "Correcto (+15% ruido): Validaste la ruta de movimiento lateral y la ausencia de LAPS / Protected Users."
                ),
                AdTacticalOption(
                    id = "ad_03_noisy",
                    label = "Intentar autenticación NTLM paralela contra 50 servidores de la subred",
                    isStealthy = false,
                    noiseDelta = 50,
                    feedback = "¡Bloqueo inminente! (+50% ruido): Múltiples eventos 4625/4624 tipo 3 disparan el EDR."
                )
            )
        ),
        AdAttackStep(
            id = "ad_04_domain_admin",
            stepNumber = 4,
            title = "Validación de Camino Crítico a Domain Admin (DC-01)",
            targetNodeId = "dc_01",
            mitreTag = "T1484 · Domain Policy",
            scenario = "Has trazado la cadena completa hasta DC-01 mediante GPOs delegadas sin revisión. Cierra el ejercicio validando las evidencias mínimas para el reporte ejecutivo.",
            defenseFix = "Mitigación: Aplica el modelo Tiering (Tier 0 aislado para DC-01), elimina delegación de GPOs a grupos no administrativos y exige MFA + PAM.",
            options = listOf(
                AdTacticalOption(
                    id = "ad_04_stealth",
                    label = "Documentar ACL/GPO vulnerable y validar lectura mínima autorizada",
                    isStealthy = true,
                    noiseDelta = 10,
                    feedback = "¡Meta alcanzada (+10% ruido)! Ruta completa hasta Domain Admin documentada sin detonar el SOC."
                ),
                AdTacticalOption(
                    id = "ad_04_noisy",
                    label = "Crear nuevo usuario administrador persistente en DC-01 sin autorización",
                    isStealthy = false,
                    noiseDelta = 55,
                    feedback = "¡Infracción crítica (+55% ruido)! Event ID 4720 + 4728 en DC-01 dispara aislamiento automático."
                )
            )
        )
    )

    fun calculateBeaconIntervals(
        sleepSeconds: Int,
        jitterPercent: Int,
        count: Int = 8
    ): List<Float> {
        val base = sleepSeconds.coerceIn(5, 300).toFloat()
        val jitterRatio = jitterPercent.coerceIn(0, 60) / 100f
        // Deterministic pseudo-random offsets for clear educational telemetry visualization
        val factors = listOf(-0.85f, 0.70f, -0.35f, 0.95f, -0.60f, 0.40f, -0.90f, 0.55f)
        return List(count) { idx ->
            val factor = factors[idx % factors.size]
            val delta = base * jitterRatio * factor
            ((base + delta).coerceAtLeast(1f) * 10f).roundToInt() / 10f
        }
    }

    fun getLinuxPersistenceCases(): List<LinuxPersistenceCase> = listOf(
        LinuxPersistenceCase(
            id = "lin_cron",
            title = "1. Tareas Programadas (cron)",
            artifactPath = "/etc/crontab · /etc/cron.d/* · /var/spool/cron/",
            mechanismSummary = "Los sistemas Linux ejecutan scripts periódicos según calendario. Una mala configuración o permisos escribibles permite que tareas no autorizadas corran cada minuto.",
            socDetectionCommand = "ls -la /etc/cron* && crontab -l && grep CRON /var/log/syslog",
            hardeningFix = "Restringe archivos cron a root:root (chmod 600), audita hashes con AIDE y activa reglas auditd (-w /etc/cron.d -p wa)."
        ),
        LinuxPersistenceCase(
            id = "lin_systemd",
            title = "2. Servicios Systemd Activos",
            artifactPath = "/etc/systemd/system/*.service",
            mechanismSummary = "Los servicios systemd se ejecutan al arrancar el sistema operativo. Servicios sin privilegios mínimos o rutas modificables facilitan persistencia de larga duración.",
            socDetectionCommand = "systemctl list-unit-files --type=service --state=enabled",
            hardeningFix = "Usa User= dedicado en unidades systemd, protege /etc/systemd/system con permisos 755/644 y revisa unidades nuevas con sha256."
        ),
        LinuxPersistenceCase(
            id = "lin_ssh_keys",
            title = "3. Llaves SSH (authorized_keys)",
            artifactPath = "~/.ssh/authorized_keys",
            mechanismSummary = "Cualquier clave pública añadida a authorized_keys otorga acceso SSH directo sin contraseña si PubkeyAuthentication está habilitado.",
            socDetectionCommand = "find /home -name authorized_keys -exec cat {} + && stat ~/.ssh/authorized_keys",
            hardeningFix = "Centraliza claves SSH con certificados firmados (SSH CA), desactiva PermitRootLogin y vigila cambios en ~/.ssh con auditd."
        )
    )

    fun getWafEducationalCases(): List<WafEducationalCase> = listOf(
        WafEducationalCase(
            id = "waf_case_sqli",
            title = "Normalización frente a SQLi Oculto",
            attackerConcept = "Variaciones de mayúsculas/comentarios (UnIoN/**/SeLeCt) intentan esquivar filtros ingenuos por palabras clave exactas.",
            whyModernWafBlocksIt = "Un WAF moderno normaliza espacios, comentarios SQL, decodifica URL/Unicode antes de evaluar la firma y bloquea patrones estructurales.",
            definitiveCodeFix = "Usa consultas parametrizadas (PreparedStatement) en la aplicación: así ningún payload altera la estructura SQL aunque supere el WAF."
        ),
        WafEducationalCase(
            id = "waf_case_xss",
            title = "XSS Polimórfico (on* / SVG)",
            attackerConcept = "Etiquetas HTML alternativas (<svg/onload=...>) intentan eludir listas negras que solo buscan '<script>'.",
            whyModernWafBlocksIt = "Los motores de reglas OWASP CRS inspeccionan manejadores de eventos HTML (on*) y URI peligrosas (javascript:).",
            definitiveCodeFix = "Aplica escapado contextual de salida HTML y cabecera estricta Content-Security-Policy (CSP sin unsafe-inline)."
        ),
        WafEducationalCase(
            id = "waf_case_encoding",
            title = "Doble Codificación URL (%2527)",
            attackerConcept = "Doble codificación URL (%2527) busca confundir proxies que solo decodifican una capa.",
            whyModernWafBlocksIt = "Los WAF con prevención de path/encoding confusion rechazan solicitudes con doble codificación anómala (HTTP 400).",
            definitiveCodeFix = "Valida tipos estrictos en el backend mediante listas blancas (allowlist) y evita concatenar entradas de usuario."
        )
    )

    fun getMitreTacticMissions(): List<MitreTacticMission> = listOf(
        MitreTacticMission(
            id = "mitre_recon",
            tacticId = "TA0043",
            tacticName = "Reconocimiento",
            techniqueSummary = "T1595 / T1590 · Recopilación de superficie expuesta antes de interactuar.",
            scenarioPrompt = "Debes conocer los subdominios y certificados públicos de una organización autorizada sin generar ruido en sus servidores.",
            stealthyChoice = "Consultar registros públicos DNS, DoH y transparencia de certificados (OSINT pasivo)",
            noisyChoice = "Lanzar escaneo agresivo SYN/UDP a máxima velocidad sobre todo el rango público",
            stealthyNoiseDelta = 10,
            noisyNoiseDelta = 40,
            remediationControl = "Minimizar metadatos públicos y auditar DNS huérfanos periódicamente."
        ),
        MitreTacticMission(
            id = "mitre_initial",
            tacticId = "TA0001",
            tacticName = "Acceso Inicial",
            techniqueSummary = "T1190 · Validación de aplicaciones orientadas a Internet.",
            scenarioPrompt = "Encuentras un formulario web público bajo auditoría y verificas si existe exposición de archivos o validaciones débiles.",
            stealthyChoice = "Verificar manualmente respuestas HTTP de /.env, cabeceras TLS y 1 prueba puntual de validación",
            noisyChoice = "Ejecutar miles de peticiones automáticas de fuerza bruta por segundo contra /login",
            stealthyNoiseDelta = 15,
            noisyNoiseDelta = 45,
            remediationControl = "Bloquear archivos sensibles en proxy, activar MFA y rate-limiting."
        ),
        MitreTacticMission(
            id = "mitre_exec",
            tacticId = "TA0002",
            tacticName = "Ejecución",
            techniqueSummary = "T1059 · Intérpretes de comandos y automatización controlada.",
            scenarioPrompt = "Necesitas automatizar una comprobación de integridad local durante la auditoría autorizada.",
            stealthyChoice = "Ejecutar scripts firmados de solo lectura registrando evidencia en memoria controlada",
            noisyChoice = "Descargar ejecutables externos desconocidos sin validar hash ni firma",
            stealthyNoiseDelta = 10,
            noisyNoiseDelta = 45,
            remediationControl = "Aplicar AppLocker / WDAC y política Constrained Language Mode en PowerShell."
        ),
        MitreTacticMission(
            id = "mitre_persist",
            tacticId = "TA0003",
            tacticName = "Persistencia",
            techniqueSummary = "T1053 / T1098 · Supervisión de tareas y llaves autorizadas.",
            scenarioPrompt = "Auditas si el servidor Linux del laboratorio permite modificar tareas programadas o llaves SSH sin supervisión.",
            stealthyChoice = "Inspeccionar permisos de /etc/cron.d y ~/.ssh/authorized_keys en modo lectura",
            noisyChoice = "Sobrescribir servicios systemd del sistema sin respaldo ni ventana aprobada",
            stealthyNoiseDelta = 10,
            noisyNoiseDelta = 40,
            remediationControl = "Monitorear con auditd rutas cron, systemd y authorized_keys."
        ),
        MitreTacticMission(
            id = "mitre_privesc",
            tacticId = "TA0004",
            tacticName = "Escalación de Privilegios",
            techniqueSummary = "T1548 · Abuso de controles de elevación (sudo / permisos).",
            scenarioPrompt = "En una cuenta Linux estándar revisas si existen permisos sudo excesivos sobre binarios editores o intérpretes.",
            stealthyChoice = "Ejecutar 'sudo -l' y verificar permisos de binarios con lectura controlada",
            noisyChoice = "Lanzar scripts automáticos ruidosos probando fallos del kernel en producción",
            stealthyNoiseDelta = 10,
            noisyNoiseDelta = 45,
            remediationControl = "Aplicar mínimo privilegio en /etc/sudoers evitando NOPASSWD en intérpretes."
        ),
        MitreTacticMission(
            id = "mitre_lateral",
            tacticId = "TA0008",
            tacticName = "Movimiento Lateral",
            techniqueSummary = "T1021 / T1550 · Desplazamiento entre segmentos internos.",
            scenarioPrompt = "Evalúas la segmentación entre red de usuarios y servidores críticos en el simulador de dominio.",
            stealthyChoice = "Auditar reglas de firewall interno y políticas de Credential Guard / LAPS",
            noisyChoice = "Sondear puertos RDP/SMB de toda la red corporativa simultáneamente",
            stealthyNoiseDelta = 15,
            noisyNoiseDelta = 45,
            remediationControl = "Microsegmentación de red, LAPS, Credential Guard y MFA en accesos internos."
        ),
        MitreTacticMission(
            id = "mitre_exfil",
            tacticId = "TA0010",
            tacticName = "Exfiltración (Simulada)",
            techniqueSummary = "T1041 · Verificación de controles DLP y tráfico saliente.",
            scenarioPrompt = "Compruebas si los controles DLP detectan el envío de una marca sintética de prueba (archivo canary sin datos reales).",
            stealthyChoice = "Enviar marcador sintético cifrado de prueba de 1 KB hacia entorno de auditoría aprobado",
            noisyChoice = "Transferir archivos masivos sin cifrar por HTTP plano ignorando el monitoreo DLP",
            stealthyNoiseDelta = 15,
            noisyNoiseDelta = 45,
            remediationControl = "Implementar DLP, inspección egress TLS autorizada y alertas de anomalías DNS/HTTP."
        )
    )
}
