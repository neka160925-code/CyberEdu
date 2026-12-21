package com.example.model

enum class ModuleCategory(val label: String) {
    NETWORKING("Redes e Internet"),
    PYTHON("Python Ético"),
    AUDIT("Auditoría Simulada"),
    DEFENSE("Hardening y Defensa"),
    PHISHING("Ingeniería Social"),
    WEB_SECURITY("Seguridad Web"),
    FORENSICS("Metadatos y Estego"),
    BLUE_TEAM("Blue Team Python"),
    MOBILE_SECURITY("Seguridad Móvil · OWASP"),
    WEB_OWASP_AUDIT("Auditoría Web · OWASP")
}

data class LessonQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val optionExplanations: List<String>
)

data class RealWorldCaseStudy(
    val title: String,
    val incidentScenario: String,
    val impact: String,
    val defenseSteps: List<String>
)

enum class LabPhaseRole(val label: String, val shortLabel: String) {
    RECON("Reconocimiento", "Recon"),
    AUDIT("Análisis y Auditoría", "Auditoría"),
    EXPLOIT_OR_DIAG("Diagnóstico y Verificación", "Diagnóstico"),
    MITIGATION("Mitigación y Hardening (Blue Team)", "Defensa")
}

data class PhaseCommandMatcher(
    /** Accepted base command names (e.g. setOf("nmap"), setOf("gobuster", "dirb"), setOf("ip", "ifconfig")). */
    val acceptedTools: Set<String>,
    /**
     * Each inner Set is an OR-group; ALL outer groups must be satisfied (AND of ORs).
     * Tokens are normalized so `-p23` matches `-p` + `23`, combined flags like `-tulnp` expand to `-t`, `-u`, `-l`, `-n`, `-p`,
     * and argument order does not matter.
     */
    val requiredArgGroups: List<Set<String>> = emptyList(),
    /** Optional substring checks on the simulated terminal output (all must match if non-empty). */
    val requiredOutputKeywords: List<String> = emptyList(),
    /** Optional alternative full-command matchers for equivalent ways to complete the same phase. */
    val alternativeMatchers: List<PhaseCommandMatcher> = emptyList()
)

data class LabPhaseStep(
    val id: String,
    val phaseNumber: Int,
    val role: LabPhaseRole,
    /** Technical mission title without spoiling the literal command. */
    val title: String,
    /** Realistic technical prompt describing what to investigate, verify, or remediate without giving away the exact command. */
    val objective: String,
    /** Level 1 Hint: Recommended tool and investigative approach (no full command). */
    val hintLevel1: String,
    /** Level 2 Hint: Recommended command structure, flags, and target syntax. */
    val hintLevel2: String,
    /** Canonical reference command (used for Termux export / anatomy ONLY when unlocked or explicitly requested, never spoiled upfront). */
    val referenceCommand: String,
    /** Realistic clue summary explaining what was uncovered to unlock the next phase. */
    val clueRevealed: String,
    val matcher: PhaseCommandMatcher
)

data class LabValidationRule(
    val expectedKeywordsInOutput: List<String>,
    val requireAnyKeyword: Boolean = false,
    val requiredInputFragment: String? = null,
    val successMessage: String
)

data class LessonPractice(
    val label: String = "Ir al Laboratorio de esta Clase",
    val targetTab: PracticeTarget,
    val payload: String,
    val objective: String,
    val validationRule: LabValidationRule,
    val phases: List<LabPhaseStep> = emptyList(),
    val completionFlag: String = "",
    val optionalPythonSnippet: String? = null
)

data class ActiveLessonLab(
    val lessonId: String,
    val lessonTitle: String,
    val targetTab: PracticeTarget,
    val objective: String,
    val validationRule: LabValidationRule,
    val isValidated: Boolean = false,
    val expectedCommand: String = "",
    val phases: List<LabPhaseStep> = emptyList(),
    val completedPhaseIds: Set<String> = emptySet(),
    val completionFlag: String = "",
    /** Current progressive hint level unlocked for the active phase: 0 = none, 1 = approach/tool, 2 = structure/flags. */
    val revealedHintLevel: Int = 0,
    val lastPhaseFeedback: String? = null,
    val isDynamicAiCtf: Boolean = false,
    val bonusXpReward: Int = 50,
    /** Simulated terminal output keyed by LabPhaseStep.id for AI-generated dynamic CTF scenarios. */
    val dynamicPhaseOutputs: Map<String, String> = emptyMap()
) {
    val totalPhases: Int
        get() = phases.size

    val currentPhaseIndex: Int
        get() {
            if (phases.isEmpty()) return 0
            val idx = phases.indexOfFirst { it.id !in completedPhaseIds }
            return if (idx == -1) phases.lastIndex else idx
        }

    val currentPhase: LabPhaseStep?
        get() = phases.getOrNull(currentPhaseIndex)

    val completedPhasesCount: Int
        get() = phases.count { it.id in completedPhaseIds }
}

enum class PracticeTarget {
    TERMINAL,
    PYTHON,
    PHISHING_SIM,
    WEB_SEC_SIM,
    METADATA_SIM
}

data class CommandVariantGuide(
    val levelLabel: String,
    val title: String,
    val command: String,
    val purpose: String
)

data class OutputLineInterpretation(
    val outputLine: String,
    val meaning: String
)

data class LessonDeepStudyContent(
    /** Block 1 - Paragraph 1: Internal operation of protocol, service, headers, packets, or permissions */
    val technicalMechanismParagraph: String,
    /** Block 1 - Paragraph 2: Why the security risk arises and what attack/failure vector it opens */
    val securityRiskOriginParagraph: String,
    /** Block 2 - Numbered step-by-step client-server exchange */
    val exchangeFlowSteps: List<String>,
    /** Block 2 - Secure configuration indicator vs exposed configuration indicator */
    val secureIndicator: String,
    val exposedIndicator: String,
    /** Block 3 - At least 2 usage variants (Basic and Advanced) */
    val commandVariants: List<CommandVariantGuide>,
    /** Block 3 - Realistic terminal output + line-by-line reading guide */
    val sampleTerminalOutput: String,
    val outputInterpretations: List<OutputLineInterpretation>,
    /** Block 4 - Documented audit/incident case + concrete secure config + post-hardening verification command */
    val documentedAuditCase: String,
    val hardeningConfigSnippet: String,
    val verificationCommand: String,
    val verificationExpectedResult: String
)

data class CourseLesson(
    val id: String,
    val moduleId: String,
    val order: Int,
    val title: String,
    val durationMinutes: Int,
    val analogy: String,
    val explanation: String,
    val diagram: String,
    val keyTerms: List<Pair<String, String>>,
    val codeOrCommandExample: String,
    val lineByLineBreakdown: List<Pair<String, String>>,
    val caseStudy: RealWorldCaseStudy,
    val practice: LessonPractice,
    val simulatorShortcut: Pair<String, PracticeTarget>? = null,
    val quizzes: List<LessonQuizQuestion>,
    val mentorPrompt: String,
    val deepStudy: LessonDeepStudyContent? = null
)

data class CourseModule(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val category: ModuleCategory,
    val lessons: List<CourseLesson>
)

enum class DeviceKind(val label: String) {
    ROUTER("Módem / Router"),
    LAPTOP("Portátil"),
    PHONE("Smartphone"),
    TV("Smart TV"),
    IOT("IoT / Cámara"),
    UNKNOWN("Desconocido")
}

data class VirtualPort(
    val port: Int,
    val protocol: String,
    val service: String,
    val state: String,
    val riskNote: String? = null
)

data class VirtualDevice(
    val id: String,
    val hostname: String,
    val ip: String,
    val mac: String,
    val vendor: String,
    val kind: DeviceKind,
    val ports: List<VirtualPort>,
    val isSuspicious: Boolean = false,
    val isBlocked: Boolean = false
)

enum class WifiEncryption(
    val displayName: String,
    val securityLevel: String,
    val isSecure: Boolean,
    val explanation: String
) {
    WEP(
        displayName = "WEP (64/128-bit)",
        securityLevel = "Crítico",
        isSecure = false,
        explanation = "Protocolo obsoleto de 1997. Puede descifrarse en pocos minutos capturando paquetes."
    ),
    WPA2_TKIP(
        displayName = "WPA2-TKIP (Mixto)",
        securityLevel = "Débil",
        isSecure = false,
        explanation = "TKIP hereda debilidades antiguas. Se recomienda usar exclusivamente AES (CCMP)."
    ),
    WPA2_AES(
        displayName = "WPA2-Personal (AES)",
        securityLevel = "Seguro",
        isSecure = true,
        explanation = "Estándar sólido con cifrado AES-CCMP. Muy recomendable con contraseña larga."
    ),
    WPA3_SAE(
        displayName = "WPA3-Personal (SAE)",
        securityLevel = "Máximo",
        isSecure = true,
        explanation = "Estándar moderno con protección contra ataques de diccionario offline."
    )
}

data class LabMission(
    val id: String,
    val number: Int,
    val title: String,
    val description: String,
    val hintTopic: String,
    val isCompleted: Boolean
)

data class RouterLabState(
    val ssid: String = "CasaLab_WiFi",
    val gatewayIp: String = "192.168.1.254",
    val subnetMask: String = "255.255.255.0",
    val dnsServer: String = "192.168.1.254",
    val adminUsername: String = "admin",
    val adminPassword: String = "admin",
    val adminPasswordHardened: Boolean = false,
    val encryption: WifiEncryption = WifiEncryption.WEP,
    val wpsEnabled: Boolean = true,
    val firewallEnabled: Boolean = false,
    val remoteWanEnabled: Boolean = true,
    val guestIsolationEnabled: Boolean = false,
    val networkScanCompleted: Boolean = false,
    val adminPanelLoggedIn: Boolean = false,
    val devices: List<VirtualDevice> = emptyList()
) {
    val securityScore: Int
        get() {
            var score = 10
            if (adminPasswordHardened) score += 25
            if (encryption.isSecure) score += 25
            if (!wpsEnabled) score += 15
            if (firewallEnabled) score += 10
            if (!remoteWanEnabled) score += 5
            if (guestIsolationEnabled) score += 5
            val rogueBlocked = devices.find { it.isSuspicious }?.isBlocked == true
            if (rogueBlocked) score += 5
            return score.coerceIn(0, 100)
        }

    val missions: List<LabMission>
        get() {
            val rogueBlocked = devices.find { it.isSuspicious }?.isBlocked == true
            return listOf(
                LabMission(
                    id = "m1_discover",
                    number = 1,
                    title = "Descubrir dispositivos en CasaLab_WiFi",
                    description = "Ejecuta un escaneo de red (nmap 192.168.1.0/24 o botón Escanear) para detectar todos los equipos y localizar el dispositivo intruso.",
                    hintTopic = "Misión 1 del Lab Módem: cómo descubrir dispositivos con nmap o arp -a en 192.168.1.0/24 y detectar el equipo sospechoso.",
                    isCompleted = networkScanCompleted
                ),
                LabMission(
                    id = "m2_credentials",
                    number = 2,
                    title = "Detectar y cambiar clave por defecto",
                    description = "Accede al panel 192.168.1.254 usando la contraseña de fábrica (admin/admin) y cámbiala por una contraseña robusta de al menos 12 caracteres.",
                    hintTopic = "Misión 2 del Lab Módem: por qué las credenciales por defecto admin/admin son peligrosas y cómo crear una contraseña robusta.",
                    isCompleted = adminPasswordHardened
                ),
                LabMission(
                    id = "m3_encryption",
                    number = 3,
                    title = "Corregir cifrado WEP y desactivar WPS",
                    description = "Actualiza el cifrado Wi-Fi de WEP a WPA2-AES o WPA3-SAE y desactiva el botón/PIN WPS vulnerable.",
                    hintTopic = "Misión 3 del Lab Módem: diferencia entre WEP, WPA2-AES y WPA3, y por qué el PIN de WPS debe apagarse.",
                    isCompleted = encryption.isSecure && !wpsEnabled
                ),
                LabMission(
                    id = "m4_hardening",
                    number = 4,
                    title = "Blindar Firewall, aislar IoT y bloquear intruso",
                    description = "Activa el Firewall SPI, desactiva administración remota WAN, aísla la red IoT/Invitados y bloquea la IP sospechosa 192.168.1.88.",
                    hintTopic = "Misión 4 del Lab Módem: cómo funciona el firewall del router, el aislamiento de red IoT y la administración remota WAN.",
                    isCompleted = firewallEnabled && !remoteWanEnabled && guestIsolationEnabled && rogueBlocked
                )
            )
        }
}

data class TerminalEntry(
    val id: Long,
    val command: String,
    val output: String,
    val isError: Boolean = false
)

data class PythonTemplate(
    val id: String,
    val title: String,
    val levelLabel: String,
    val description: String,
    val code: String,
    val fileName: String = "",
    val isTermuxRecommended: Boolean = false
)

data class SavedPythonScript(
    val id: String,
    val title: String,
    val code: String,
    val updatedAtMs: Long
)

data class MentorMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class CyberRankInfo(
    val level: Int,
    val title: String,
    val currentXp: Int,
    val levelMinXp: Int,
    val nextLevelXp: Int
) {
    val levelProgress: Float
        get() {
            val span = (nextLevelXp - levelMinXp).coerceAtLeast(1)
            return ((currentXp - levelMinXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
}

data class CyberBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

enum class CheatSheetCategory(val label: String) {
    LINUX_NET("Linux y Redes"),
    TERMUX("Termux Android"),
    PYTHON("Python"),
    DEFENSE("Defensa Módem")
}

data class CheatSheetItem(
    val id: String,
    val title: String,
    val category: CheatSheetCategory,
    val commandOrCode: String,
    val explanation: String,
    val tip: String,
    val targetTab: PracticeTarget
)

data class AiChallenge(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val prompt: String,
    val starterHint: String,
    val xpReward: Int = 75
)

data class ChallengeEvaluation(
    val passed: Boolean,
    val feedback: String,
    val improvedTip: String
)

enum class CtfCategory(val label: String) {
    BASE64_HEX("Base64 / Hex"),
    LOGS("Análisis de Logs"),
    HASHES("Validación Hash"),
    PATTERNS("Patrones y Red"),
    CRYPTO("Criptografía")
}

data class CtfChallenge(
    val id: String,
    val level: Int,
    val title: String,
    val category: CtfCategory,
    val xpReward: Int,
    val scenario: String,
    val artifactText: String,
    val hints: List<String>,
    val expectedFlag: String,
    val starterPythonCode: String,
    val solutionExplanation: String
)

data class ActiveCtfMission(
    val ctfId: String,
    val title: String,
    val categoryLabel: String,
    val expectedFlag: String,
    val isSolved: Boolean = false
)

enum class DynamicCtfTopic(val label: String, val focusSummary: String) {
    REDES("Redes", "diagnóstico de subred, puertos, DNS, ARP y firewall defensivo"),
    WEB("Web", "auditoría de cabeceras HTTP/HTTPS, cookies seguras, CSP y configuración web"),
    LINUX("Linux", "inspección de logs, permisos de archivos, servicios systemd y hardening local"),
    CRIPTOGRAFIA("Criptografía", "certificados TLS con OpenSSL, huellas SHA-256 e integridad de archivos")
}

enum class DynamicCtfDifficulty(val label: String, val xpReward: Int) {
    BASICO("Básico", 100),
    INTERMEDIO("Intermedio", 150),
    AVANZADO("Avanzado", 200)
}

data class DynamicAiCtfScenario(
    val id: String,
    val title: String,
    val topic: DynamicCtfTopic,
    val difficulty: DynamicCtfDifficulty,
    val missionSummary: String,
    val completionFlag: String,
    val phases: List<LabPhaseStep>,
    val phaseOutputs: Map<String, String>
)


