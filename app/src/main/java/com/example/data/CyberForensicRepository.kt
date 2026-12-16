package com.example.data

import com.example.model.PracticeTarget
import com.example.model.RouterLabState

data class ForensicStep(
    val id: String,
    val title: String,
    val instruction: String,
    val toolTarget: PracticeTarget?, // null -> Router Lab
    val toolPayload: String,
    val isCompleted: Boolean
)

data class ForensicCase(
    val id: String,
    val codeName: String,
    val title: String,
    val scenario: String,
    val xpReward: Int,
    val steps: List<ForensicStep>
) {
    val isSolved: Boolean
        get() = steps.all { it.isCompleted }
}

data class AndroidSecurityCheckItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String
)

data class FinalExamQuestion(
    val id: String,
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

object CyberForensicRepository {

    fun buildForensicCases(
        labState: RouterLabState,
        executedTerminalCommands: Set<String>,
        hasRunPython: Boolean
    ): List<ForensicCase> {
        val rogueBlocked = labState.devices.find { it.isSuspicious }?.isBlocked == true
        val ranNmapNet = labState.networkScanCompleted || executedTerminalCommands.any { it.contains("nmap") && it.contains("192.168.1.0/24") }
        val ranNmapCam = executedTerminalCommands.any { it.contains("nmap") && it.contains("192.168.1.45") }
        val ranCurlRouter = executedTerminalCommands.any { it.contains("curl") && it.contains("192.168.1.254") }

        return listOf(
            ForensicCase(
                id = "case_intruder",
                codeName = "CASO 01",
                title = "El Intruso Silencioso en CasaLab_WiFi",
                scenario = "El dueño de casa nota lentitud en la red. Investiga qué equipo desconocido está escuchando en el puerto 4444 y neutralízalo.",
                xpReward = 150,
                steps = listOf(
                    ForensicStep(
                        id = "c1_s1",
                        title = "1. Mapear la subred en Terminal",
                        instruction = "Ejecuta 'nmap 192.168.1.0/24' en la Terminal Linux para identificar la IP sospechosa.",
                        toolTarget = PracticeTarget.TERMINAL,
                        toolPayload = "nmap 192.168.1.0/24",
                        isCompleted = ranNmapNet
                    ),
                    ForensicStep(
                        id = "c1_s2",
                        title = "2. Correr Parser de Logs en Python",
                        instruction = "Ejecuta la plantilla 'Parser de Logs' en la consola Python para detectar la IP atacante.",
                        toolTarget = PracticeTarget.PYTHON,
                        toolPayload = CyberCourseRepository.getPythonTemplates().firstOrNull { it.id == "tpl_log_parser" }?.code
                            ?: CyberCourseRepository.getPythonTemplates().first().code,
                        isCompleted = hasRunPython
                    ),
                    ForensicStep(
                        id = "c1_s3",
                        title = "3. Bloquear 192.168.1.88 y activar Firewall",
                        instruction = "En Lab Módem (192.168.1.254), bloquea la IP 192.168.1.88 y enciende el Firewall SPI.",
                        toolTarget = null,
                        toolPayload = "",
                        isCompleted = rogueBlocked && labState.firewallEnabled
                    )
                )
            ),
            ForensicCase(
                id = "case_iot",
                codeName = "CASO 02",
                title = "Cámara IoT Expuesta y Wi-Fi Débil",
                scenario = "La cámara del pasillo (192.168.1.45) usa un protocolo inseguro en texto plano y el Wi-Fi aún opera con cifrado roto WEP.",
                xpReward = 150,
                steps = listOf(
                    ForensicStep(
                        id = "c2_s1",
                        title = "1. Auditar puertos de la cámara",
                        instruction = "Ejecuta 'nmap -sV 192.168.1.45' en Terminal para descubrir el servicio Telnet (puerto 23).",
                        toolTarget = PracticeTarget.TERMINAL,
                        toolPayload = "nmap -sV 192.168.1.45",
                        isCompleted = ranNmapCam
                    ),
                    ForensicStep(
                        id = "c2_s2",
                        title = "2. Migrar a WPA2-AES o WPA3 y apagar WPS",
                        instruction = "Abre Lab Módem, inicia sesión en 192.168.1.254, cambia WEP por WPA2-AES o WPA3-SAE y desactiva WPS.",
                        toolTarget = null,
                        toolPayload = "",
                        isCompleted = labState.encryption.isSecure && !labState.wpsEnabled
                    ),
                    ForensicStep(
                        id = "c2_s3",
                        title = "3. Aislar red IoT / Invitados",
                        instruction = "Activa 'Aislamiento de Red IoT / Invitados' en el router para separar la cámara de tu laptop.",
                        toolTarget = null,
                        toolPayload = "",
                        isCompleted = labState.guestIsolationEnabled
                    )
                )
            ),
            ForensicCase(
                id = "case_integrity",
                codeName = "CASO 03",
                title = "Auditoría de Panel y Verificación SHA-256",
                scenario = "Sospechas que el panel del módem es visible desde Internet (puerto 8080) y necesitas comprobar la integridad de su configuración.",
                xpReward = 150,
                steps = listOf(
                    ForensicStep(
                        id = "c3_s1",
                        title = "1. Inspeccionar cabeceras del módem",
                        instruction = "Ejecuta 'curl 192.168.1.254' en Terminal para comprobar credenciales y gestión WAN.",
                        toolTarget = PracticeTarget.TERMINAL,
                        toolPayload = "curl 192.168.1.254",
                        isCompleted = ranCurlRouter
                    ),
                    ForensicStep(
                        id = "c3_s2",
                        title = "2. Verificar hash SHA-256 en Python",
                        instruction = "Ejecuta la plantilla 'Blue Team: SHA-256' en Consola Python para detectar el archivo alterado.",
                        toolTarget = PracticeTarget.PYTHON,
                        toolPayload = CyberAdvancedModules.getBlueTeamTemplates().first { it.id == "tpl_blueteam_sha256" }.code,
                        isCompleted = hasRunPython
                    ),
                    ForensicStep(
                        id = "c3_s3",
                        title = "3. Cambiar clave admin y cerrar WAN 8080",
                        instruction = "En el panel 192.168.1.254, cambia la clave por defecto 'admin' y desactiva Administración Remota WAN.",
                        toolTarget = null,
                        toolPayload = "",
                        isCompleted = labState.adminPasswordHardened && !labState.remoteWanEnabled
                    )
                )
            )
        )
    }

    fun getAndroidSecurityChecklist(): List<AndroidSecurityCheckItem> = listOf(
        AndroidSecurityCheckItem(
            id = "and_play_protect",
            title = "Google Play Protect activo",
            description = "Verifica en Play Store > Play Protect que el análisis automático de apps esté activado.",
            category = "Apps"
        ),
        AndroidSecurityCheckItem(
            id = "and_pin_bio",
            title = "Bloqueo con PIN de 6+ dígitos y biometría",
            description = "Evita patrones simples o PIN de 4 dígitos; activa bloqueo inmediato tras apagar pantalla.",
            category = "Acceso"
        ),
        AndroidSecurityCheckItem(
            id = "and_2fa",
            title = "Verificación en 2 pasos (2FA) con app autenticadora",
            description = "Protege tu correo principal y cuentas bancarias usando app autenticadora o llave física en vez de solo SMS.",
            category = "Cuentas"
        ),
        AndroidSecurityCheckItem(
            id = "and_unknown_sources",
            title = "Restringir instalación de orígenes desconocidos",
            description = "Mantén desactivado el permiso 'Instalar aplicaciones desconocidas' para navegadores y mensajería.",
            category = "Apps"
        ),
        AndroidSecurityCheckItem(
            id = "and_permissions",
            title = "Auditoría de Ubicación, Cámara y Micrófono",
            description = "Configura permisos sensibles en 'Solo mientras se usa la app' y revoca accesos que no necesites.",
            category = "Privacidad"
        ),
        AndroidSecurityCheckItem(
            id = "and_updates",
            title = "Parches de seguridad y sistema al día",
            description = "Comprueba en Ajustes > Seguridad que el teléfono reciba actualizaciones del sistema y Google Play.",
            category = "Sistema"
        ),
        AndroidSecurityCheckItem(
            id = "and_public_wifi",
            title = "Evitar transacciones en Wi-Fi públicos abiertos",
            description = "Usa datos móviles o una VPN confiable al conectarte desde cafeterías o aeropuertos.",
            category = "Red"
        ),
        AndroidSecurityCheckItem(
            id = "and_find_device",
            title = "Encontrar mi dispositivo habilitado",
            description = "Activa 'Encontrar mi dispositivo' para localizar o borrar tu teléfono de forma remota ante robo o extravío.",
            category = "Respaldo"
        )
    )

    fun getFinalExamQuestions(): List<FinalExamQuestion> = listOf(
        FinalExamQuestion(
            id = "ex_1",
            topic = "Redes e IP",
            question = "¿Qué función cumple la dirección 192.168.1.254 en una red doméstica como CasaLab_WiFi?",
            options = listOf(
                "Es la puerta de enlace (Gateway) del módem que conecta la red local con Internet",
                "Es la dirección pública asignada a cada sitio web externo",
                "Es un protocolo de cifrado inalámbrico"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_2",
            topic = "Puertos y Servicios",
            question = "Al ejecutar nmap -sV encuentras el puerto 23 (Telnet) abierto en una cámara IoT. ¿Por qué representa un riesgo?",
            options = listOf(
                "Porque transmite usuarios y contraseñas en texto plano sin cifrar",
                "Porque bloquea el servidor DNS del router",
                "Porque solo funciona con WPA3"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_3",
            topic = "Python Ético",
            question = "En Python, ¿qué estructura resulta ideal para asociar cada número de puerto con el nombre de su servicio?",
            options = listOf(
                "Un diccionario como {22: \"SSH\", 443: \"HTTPS\"}",
                "Un comentario con #",
                "Un valor booleano True/False"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_4",
            topic = "Auditoría Ética",
            question = "¿Cuál es el primer requisito indispensable antes de auditar cualquier red o sistema?",
            options = listOf(
                "Contar con autorización explícita del propietario dentro de un alcance definido",
                "Cambiar la dirección MAC del equipo",
                "Desactivar el firewall local"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_5",
            topic = "Hardening Wi-Fi",
            question = "¿Qué combinación ofrece mejor defensa inalámbrica para un módem doméstico?",
            options = listOf(
                "Cifrado WPA3-SAE (o WPA2-AES) + WPS desactivado + clave admin robusta",
                "Cifrado WEP + WPS activado",
                "Administración Remota WAN abierta en puerto 8080"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_6",
            topic = "Ingeniería Social",
            question = "Observas el enlace http://mi-banco.com.alerta-segura.xyz/login. ¿Quién controla realmente ese dominio?",
            options = listOf(
                "El propietario del dominio alerta-segura.xyz (probable phishing)",
                "El banco oficial mi-banco.com",
                "El servidor DNS local 192.168.1.254"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_7",
            topic = "Seguridad Web",
            question = "¿Cuál es la defensa estándar y definitiva contra ataques de Inyección SQL (SQLi) en el código del servidor?",
            options = listOf(
                "Usar consultas parametrizadas (Prepared Statements) en lugar de concatenar cadenas",
                "Ocultar el botón de enviar formulario",
                "Usar HTTP en lugar de HTTPS"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_8",
            topic = "Metadatos y Privacidad",
            question = "¿Qué información sensible suelen contener las etiquetas EXIF de una fotografía tomada con el móvil?",
            options = listOf(
                "Modelo de cámara, fecha/hora exacta y coordenadas GPS",
                "El historial completo de navegación del usuario",
                "La contraseña del Wi-Fi doméstico"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_9",
            topic = "Blue Team & Logs",
            question = "Al analizar un archivo de registros con Python, detectas 15 eventos 'FAIL' seguidos desde 192.168.1.88. ¿Qué indica?",
            options = listOf(
                "Un posible intento automatizado de fuerza bruta contra las credenciales",
                "Una actualización exitosa de firmware",
                "Que el cifrado WPA3 está activo"
            ),
            correctIndex = 0
        ),
        FinalExamQuestion(
            id = "ex_10",
            topic = "Integridad SHA-256",
            question = "¿Para qué se compara el hash SHA-256 de un archivo de configuración contra el hash oficial?",
            options = listOf(
                "Para verificar la integridad del archivo y detectar si fue alterado",
                "Para descifrar contraseñas guardadas",
                "Para aumentar la velocidad de descarga"
            ),
            correctIndex = 0
        )
    )
}
