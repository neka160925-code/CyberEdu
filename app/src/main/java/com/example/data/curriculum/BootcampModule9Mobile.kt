package com.example.data.curriculum

import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.LabValidationRule
import com.example.model.LessonPractice
import com.example.model.LessonQuizQuestion
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.RealWorldCaseStudy

object BootcampModule9Mobile {

    fun getModule(): CourseModule = CourseModule(
        id = "mod9",
        number = 9,
        title = "Seguridad Móvil y Auditoría Android (OWASP Mobile)",
        subtitle = "Permisos abusivos, almacenamiento local, Wi-Fi público/MITM, Certificate Pinning, ADB y Juice Jacking",
        category = ModuleCategory.MOBILE_SECURITY,
        lessons = listOf(
            CourseLesson(
                id = "m9_l1",
                moduleId = "mod9",
                order = 1,
                title = "1. Permisos Abusivos, APKs Maliciosos y Accesibilidad",
                durationMinutes = 10,
                analogy = "Instalar un APK desconocido con permiso de Accesibilidad es como darle a un extraño las llaves de tu casa, una cámara frente a tu teclado y permiso para pulsar botones en tu nombre.",
                explanation = "Según **OWASP Mobile Top 10 (M1/M6)**, uno de los vectores más efectivos en Android es la ingeniería social: apps falsas de 'limpieza', 'linterna' o 'envío de paquetes' enviadas fuera de tiendas oficiales que solicitan permisos desproporcionados. El más peligroso es el **Servicio de Accesibilidad (`BIND_ACCESSIBILITY_SERVICE`)**, pensado para ayudar a personas con discapacidad visual, pero abusado por malware bancario para leer lo que escribes en pantalla, capturar códigos 2FA por SMS (`READ_SMS`) e incluso aprobar transferencias automáticamente.",
                diagram = """
                [APK Falso: "Limpiador Pro"]
                     |
                     +--> Pide READ_SMS  ------------> Lee códigos OTP del banco
                     +--> Pide Accesibilidad --------> Lee contraseñas y toca "Aceptar"
                     +--> Pide REQUEST_INSTALL ------> Instala otros módulos ocultos
                """.trimIndent(),
                keyTerms = listOf(
                    "OWASP Mobile Top 10" to "Lista global de referencia con los 10 riesgos más críticos en aplicaciones móviles.",
                    "Servicio de Accesibilidad" to "Permiso privilegiado que puede leer toda la pantalla y simular toques; solo debe concederse a apps 100% confiables.",
                    "Principio de Mínimo Privilegio" to "Una app solo debe tener los permisos estrictamente necesarios para su función real."
                ),
                codeOrCommandExample = """# Auditoría ética en Python: detectar permisos críticos en un manifiesto
permisos_app = ["INTERNET", "READ_SMS", "BIND_ACCESSIBILITY_SERVICE"]
criticos = {"READ_SMS", "BIND_ACCESSIBILITY_SERVICE", "REQUEST_INSTALL_PACKAGES"}

hallazgos = [p for p in permisos_app if p in criticos]
print("Permisos críticos detectados:", hallazgos)""",
                lineByLineBreakdown = listOf(
                    "permisos_app = [...]" to "Simula los permisos declarados dentro del archivo AndroidManifest.xml de una app.",
                    "criticos = {...}" to "Define un conjunto de permisos de alto impacto en privacidad y seguridad.",
                    "[p for p in permisos_app if p in criticos]" to "Filtra automáticamente cuáles permisos coinciden con la lista de riesgo."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Troyano bancario disfrazado de rastreador de paquetería",
                    incidentScenario = "Un usuario recibió un SMS indicando 'Tu paquete fue retenido, descarga el comprobante.apk'. Al abrir la app, esta pidió activar Accesibilidad para 'mostrar notificaciones'.",
                    impact = "El malware leyó los SMS bancarios y capturó la pantalla al abrir la app del banco.",
                    defenseSteps = listOf(
                        "1. Nunca instales APKs enviados por SMS, WhatsApp o anuncios emergentes.",
                        "2. Revisa periódicamente Ajustes > Accesibilidad y desactiva servicios desconocidos.",
                        "3. Audita los permisos concedidos con el Auditor Real de Apps en CyberLab."
                    )
                ),
                practice = LessonPractice(
                    label = "Probar Script Auditor de Permisos",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Auditor ético de permisos Android (OWASP Mobile)
permisos_app = ["INTERNET", "CAMERA", "READ_SMS", "BIND_ACCESSIBILITY_SERVICE"]
criticos = {"READ_SMS", "BIND_ACCESSIBILITY_SERVICE", "ACCESS_BACKGROUND_LOCATION", "REQUEST_INSTALL_PACKAGES"}

alertas = [p for p in permisos_app if p in criticos]
print("Total analizados:", len(permisos_app))
print("ALERTA PERMISOS:", alertas)""",
                    objective = "Ejecuta el script Python para detectar qué permisos críticos aparecen en el manifiesto analizado.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("ALERTA PERMISOS", "READ_SMS", "BIND_ACCESSIBILITY_SERVICE"),
                        successMessage = "¡Excelente! Identificaste los permisos abusivos de mayor riesgo en Android."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué el permiso de Servicio de Accesibilidad es uno de los más peligrosos cuando lo pide una app desconocida?",
                        options = listOf(
                            "Porque permite leer el contenido de otras apps en pantalla y realizar clics automáticos",
                            "Porque solo cambia el tamaño de la fuente del reloj",
                            "Porque mejora la velocidad del Wi-Fi doméstico"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Accesibilidad puede leer contraseñas en pantalla y aprobar diálogos sin que el usuario lo note.",
                            "Incorrecto: Su alcance es muchísimo mayor que la tipografía.",
                            "Incorrecto: No tiene relación con la velocidad del Wi-Fi."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Una aplicación de calculadora simple te pide permiso de Leer SMS y Ubicación en segundo plano. ¿Qué debes hacer?",
                        options = listOf(
                            "Rechazar los permisos y desinstalar la app por violar el principio de mínimo privilegio",
                            "Aceptarlos para que calcule más rápido",
                            "Reiniciar el router de casa"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Una calculadora nunca necesita SMS ni GPS continuo; es una señal clara de abuso de privacidad.",
                            "Incorrecto: Ningún permiso sensible acelera operaciones matemáticas.",
                            "Incorrecto: El riesgo está en la aplicación instalada, no en el módem."
                        )
                    )
                ),
                mentorPrompt = "Explícame con ejemplos cotidianos cómo funciona el abuso de permisos de Accesibilidad y SMS en Android (OWASP Mobile) y cómo proteger mi teléfono."
            ),
            CourseLesson(
                id = "m9_l2",
                moduleId = "mod9",
                order = 2,
                title = "2. Almacenamiento Inseguro de Datos y Tokens (OWASP M9)",
                durationMinutes = 11,
                analogy = "Guardar contraseñas o tokens de sesión en SharedPreferences sin cifrar es como anotar el PIN de tu tarjeta en un post-it pegado detrás del celular.",
                explanation = "En **OWASP Mobile M9 (Insecure Data Storage)**, muchas apps guardan contraseñas, llaves API o tokens JWT en texto plano dentro de `SharedPreferences`, bases SQLite sin cifrar o archivos en almacenamiento externo. Si el teléfono sufre un respaldo inseguro (`android:allowBackup=\"true\"`), acceso físico por ADB o malware con privilegios elevados, esos secretos se leen al instante. La defensa moderna en Android consiste en usar **Android Keystore** (cifrado respaldado por hardware) y librerías cifradas o tokens de corta duración que nunca almacenen la contraseña en texto plano.",
                diagram = """
                [App Vulnerable]  --> SharedPreferences("auth.xml"): password="MiClave123"  [TEXTO PLANO]
                [App Protegida]   --> Android Keystore (AES-256-GCM) -> Token cifrado + sin guardar clave
                """.trimIndent(),
                keyTerms = listOf(
                    "SharedPreferences" to "Archivo XML ligero de Android para ajustes simples; NO es seguro para secretos sin cifrar.",
                    "Android Keystore" to "Bóveda criptográfica aislada (a menudo en hardware seguro) donde las llaves no pueden extraerse.",
                    "android:allowBackup" to "Bandera del Manifest que decide si los datos locales de la app pueden copiarse en respaldos."
                ),
                codeOrCommandExample = """# Verificar si un archivo de configuración expone secretos en texto plano
lineas = [
    "theme=dark",
    "session_token=eyJhbGciOiJIUzI1NiJ9.secreto",
    "user_password=admin1234"
]
for l in lineas:
    if "password" in l or "token" in l:
        print("[FUGA DETECTADA]", l)""",
                lineByLineBreakdown = listOf(
                    "lineas = [...]" to "Representa claves guardadas dentro de un archivo local de preferencias.",
                    "if \"password\" in l or \"token\" in l:" to "Busca palabras clave típicas de credenciales almacenadas sin cifrar.",
                    "print(\"[FUGA DETECTADA]\", l)" to "Reporta exactamente qué línea expone un secreto sensible."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Tokens de sesión robados desde respaldos locales sin cifrar",
                    incidentScenario = "Una app de comercio guardaba el token de acceso permanente en SharedPreferences en texto plano y tenía habilitado `allowBackup=true`.",
                    impact = "Al copiar el archivo XML desde un respaldo local, se pudo suplantar la sesión del usuario sin conocer su contraseña.",
                    defenseSteps = listOf(
                        "1. Nunca guardes contraseñas en texto plano en SharedPreferences, SQLite ni logs (`Log.d`).",
                        "2. Usa Android Keystore con cifrado autenticado AES-256-GCM para tokens.",
                        "3. Excluye archivos sensibles de respaldos automáticos mediante reglas de backup."
                    )
                ),
                practice = LessonPractice(
                    label = "Auditar Archivo de Preferencias en Python",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Detector defensivo de secretos en texto plano (OWASP M9)
prefs = [
    "language=es",
    "api_token=tok_live_987654",
    "saved_password=MiPasswordReal!"
]
for item in prefs:
    if "password" in item or "token" in item:
        print("SECRETO EXPUESTO:", item)""",
                    objective = "Ejecuta el auditor en Python para detectar las credenciales almacenadas sin cifrar.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("SECRETO EXPUESTO", "api_token", "saved_password"),
                        successMessage = "¡Correcto! Detectaste el almacenamiento inseguro de tokens y contraseñas."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es la forma segura recomendada en Android para proteger llaves criptográficas locales?",
                        options = listOf(
                            "Utilizar Android Keystore con cifrado AES-GCM respaldado por el sistema",
                            "Guardar las contraseñas en un archivo .txt en la carpeta Descargas",
                            "Imprimir el token con Log.d() para recordarlo"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Android Keystore protege el material criptográfico y evita que otras apps lo lean.",
                            "Incorrecto: La carpeta Descargas es accesible y totalmente insegura para secretos.",
                            "Incorrecto: Los logs pueden leerse por ADB y jamás deben contener credenciales."
                        )
                    )
                ),
                mentorPrompt = "Explícame de forma sencilla qué es OWASP Mobile M9 (Almacenamiento Inseguro) y cómo funciona Android Keystore frente a SharedPreferences normal."
            ),
            CourseLesson(
                id = "m9_l3",
                moduleId = "mod9",
                order = 3,
                title = "3. Wi-Fi Público, Man-in-the-Middle y Certificate Pinning",
                durationMinutes = 11,
                analogy = "Conectarte a un Wi-Fi abierto sin cifrado es como hablar en voz alta dentro de una cafetería llena: cualquiera sentado en la mesa de al lado puede escuchar, y si además usan un certificado falso, alguien podría hacerse pasar por el mesero.",
                explanation = "En **OWASP Mobile M5 (Insecure Communication)**, las apps que permiten tráfico HTTP sin cifrar (`usesCleartextTraffic=\"true\"`) exponen contraseñas, cookies y datos bancarios a ataques **Man-in-the-Middle (MitM)** en redes Wi-Fi públicas (aeropuertos, hoteles, cafés). Incluso con HTTPS, si un atacante engaña al usuario para instalar un certificado raíz falso, podría interceptar tráfico. Por ello las apps de alta seguridad implementan **Network Security Config** (bloqueando HTTP plano) y **Certificate Pinning**, que verifica que la huella SHA-256 del certificado del servidor coincida exactamente con la esperada.",
                diagram = """
                [Teléfono] --(HTTP sin cifrar)--> [Wi-Fi Público / MitM] --> ¡LEE CONTRASEÑA!
                [Teléfono] --(TLS 1.3 + Pinning)--> [Servidor Oficial]  --> Tráfico cifrado y verificado
                """.trimIndent(),
                keyTerms = listOf(
                    "Man-in-the-Middle (MitM)" to "Intermediario oculto en la red que intercepta o altera el tráfico entre tu móvil y el servidor.",
                    "usesCleartextTraffic" to "Opción de Android que debe mantenerse en `false` para prohibir conexiones HTTP inseguras.",
                    "Certificate Pinning" to "Verificación estricta que solo confía en la huella criptográfica específica del certificado oficial."
                ),
                codeOrCommandExample = "tcpdump",
                lineByLineBreakdown = listOf(
                    "tcpdump" to "Simula una captura de red para comparar tráfico HTTP en texto plano frente a tráfico cifrado TLS 1.3."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Portal cautivo falso en cafetería capturando sesiones HTTP",
                    incidentScenario = "Un atacante creó un punto de acceso gratuito llamado 'Cafe_WiFi_Gratis'. Una app móvil desactualizada enviaba su login por HTTP (puerto 80).",
                    impact = "Las credenciales se capturaron en texto plano al instante en la red local.",
                    defenseSteps = listOf(
                        "1. Configura `cleartextTrafficPermitted=\"false\"` en `network_security_config.xml`.",
                        "2. Evita operaciones bancarias en Wi-Fi abiertos o utiliza una VPN confiable.",
                        "3. Nunca instales certificados CA desconocidos que pida una red pública."
                    )
                ),
                practice = LessonPractice(
                    label = "Observar HTTP vs TLS en Terminal",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "tcpdump",
                    objective = "Ejecuta 'tcpdump' en la Terminal simulada para distinguir qué conexión viaja en texto plano y cuál viaja cifrada con TLSv1.3.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("TEXTO PLANO", "TLSv1.3"),
                        requiredInputFragment = "tcpdump",
                        successMessage = "¡Bien hecho! Ya sabes distinguir tráfico vulnerable en texto plano frente a tráfico cifrado TLS."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Para qué sirve el Certificate Pinning en una aplicación móvil?",
                        options = listOf(
                            "Para verificar que el servidor presente exactamente el certificado esperado y frenar ataques MitM",
                            "Para desactivar el cifrado HTTPS y ahorrar batería",
                            "Para compartir tu contraseña de Wi-Fi automáticamente"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Rechaza certificados falsos o proxies interceptores aunque estén instalados en el dispositivo.",
                            "Incorrecto: Al contrario, refuerza la seguridad de HTTPS/TLS.",
                            "Incorrecto: No comparte contraseñas de Wi-Fi."
                        )
                    )
                ),
                mentorPrompt = "Explícame con una analogía sencilla cómo ocurre un ataque Man-in-the-Middle en un Wi-Fi público y cómo nos protegen HTTPS, VPN y Certificate Pinning."
            ),
            CourseLesson(
                id = "m9_l4",
                moduleId = "mod9",
                order = 4,
                title = "4. Riesgos de Depuración USB (ADB) y Juice Jacking",
                durationMinutes = 9,
                analogy = "Conectar tu teléfono a un puerto USB público desconocido con la Depuración USB activada es como dejar la puerta de servicio de tu casa abierta mientras conectas una manguera que no sabes de dónde viene.",
                explanation = "El **Android Debug Bridge (ADB)** es una herramienta genial para desarrolladores, pero dejar activada la **Depuración USB** en tu teléfono personal amplía innecesariamente la superficie de ataque: si conectas el móvil a una computadora comprometida o estación de carga maliciosa (**Juice Jacking**), el cable USB transporta tanto energía como datos. Un puerto USB manipulado podría intentar leer archivos, inyectar comandos de teclado (BadUSB) o solicitar autorización ADB aprovechando un descuido.",
                diagram = """
                [Puerto USB Público Sospechoso] ==(Energía + Datos)==> [Móvil con ADB ON]  --> Riesgo de extracción
                [Tu Cargador de Pared / Bloqueador Datos] ==(Solo Energía)==> [Móvil con ADB OFF] --> Carga Segura
                """.trimIndent(),
                keyTerms = listOf(
                    "Depuración USB (ADB)" to "Modo de desarrollador que permite enviar comandos y leer logs por cable USB; mantenlo apagado en uso diario.",
                    "Juice Jacking" to "Ataque físico mediante estaciones de carga USB públicas modificadas para transferir datos o instalar software.",
                    "Modo Solo Carga" to "Configuración USB de Android que bloquea la transferencia de archivos mientras el equipo recibe electricidad."
                ),
                codeOrCommandExample = """# Checklist automatizado de endurecimiento físico Android
estado_movil = {
    "depuracion_usb_adb": False,
    "bloqueo_pantalla_biometrico": True,
    "usa_cargador_propio": True
}
riesgos = [k for k, ok in estado_movil.items() if (k == "depuracion_usb_adb" and ok) or (k != "depuracion_usb_adb" and not ok)]
print("Riesgos físicos activos:", len(riesgos))""",
                lineByLineBreakdown = listOf(
                    "depuracion_usb_adb: False" to "Confirma que la Depuración USB está desactivada en el uso diario.",
                    "usa_cargador_propio: True" to "Evita conectarse directo a puertos USB públicos desconocidos.",
                    "len(riesgos)" to "Cuenta cuántos riesgos físicos siguen abiertos; lo ideal es 0."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Teléfono desbloqueado conectado a puerto USB de quiosco público",
                    incidentScenario = "Un viajero conectó su teléfono con Depuración USB activa a un puerto USB de aeropuerto y pulsó 'Permitir' por inercia en un aviso emergente.",
                    impact = "El puerto USB pudo listar archivos multimedia y consultar metadatos del dispositivo.",
                    defenseSteps = listOf(
                        "1. Apaga Opciones de Desarrollador y Depuración USB cuando no estés programando.",
                        "2. Usa tu propio enchufe de pared, batería portátil (power bank) o un bloqueador físico de datos USB.",
                        "3. Mantén el USB en modo 'Solo carga' y nunca aceptes claves RSA ADB desconocidas."
                    )
                ),
                practice = LessonPractice(
                    label = "Ejecutar Verificador de Seguridad Física",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Verificador ético de higiene física Android (ADB & Juice Jacking)
adb_activo = False
solo_carga = True
cargador_propio = True

if not adb_activo and solo_carga and cargador_propio:
    print("ESTADO SEGURO: Protegido contra ADB abusivo y Juice Jacking")
else:
    print("REVISAR: Desactiva ADB y usa tu propio cargador")""",
                    objective = "Ejecuta el verificador en Python para confirmar la configuración segura contra ADB y Juice Jacking.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("ESTADO SEGURO", "Juice Jacking"),
                        successMessage = "¡Excelente! Dominaste los fundamentos de Seguridad Móvil y Auditoría Android."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es la mejor defensa práctica contra el Juice Jacking en aeropuertos o terminales?",
                        options = listOf(
                            "Usar tu propio cargador de pared o batería portátil y mantener la Depuración USB desactivada",
                            "Activar Depuración USB y Modo Transferencia de Archivos",
                            "Quitar el PIN de bloqueo de pantalla"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Un enchufe de pared o power bank propio solo suministra corriente eléctrica, sin línea de datos.",
                            "Incorrecto: Eso abre la puerta a transferencias de datos no autorizadas.",
                            "Incorrecto: Nunca desactives el bloqueo de pantalla."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué es el Juice Jacking y por qué debo mantener desactivada la Depuración USB (ADB) en mi teléfono de uso diario."
            )
        )
    )
}
