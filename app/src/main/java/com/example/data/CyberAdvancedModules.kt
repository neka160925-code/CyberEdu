package com.example.data

import com.example.model.CheatSheetCategory
import com.example.model.CheatSheetItem
import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.CyberBadge
import com.example.model.CyberRankInfo
import com.example.model.LessonPractice
import com.example.model.LessonQuiz
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.PythonTemplate
import com.example.model.RouterLabState

data class PhishingCase(
    val id: String,
    val channel: String,
    val sender: String,
    val subject: String,
    val body: String,
    val urlPreview: String,
    val isPhishing: Boolean,
    val redFlags: List<String>,
    val explanation: String
)

data class SamplePhotoFile(
    val id: String,
    val filename: String,
    val description: String,
    val camera: String,
    val timestamp: String,
    val gpsLocation: String,
    val software: String,
    val hiddenStegoMessage: String?,
    val riskSummary: String
)

object CyberAdvancedModules {

    fun computeRankInfo(xp: Int): CyberRankInfo = when {
        xp < 250 -> CyberRankInfo(
            level = 1,
            title = "Principiante",
            currentXp = xp,
            levelMinXp = 0,
            nextLevelXp = 250
        )
        xp < 600 -> CyberRankInfo(
            level = 2,
            title = "Explorador de Red",
            currentXp = xp,
            levelMinXp = 250,
            nextLevelXp = 600
        )
        xp < 1050 -> CyberRankInfo(
            level = 3,
            title = "Programador Ético",
            currentXp = xp,
            levelMinXp = 600,
            nextLevelXp = 1050
        )
        xp < 1600 -> CyberRankInfo(
            level = 4,
            title = "Defensor Digital",
            currentXp = xp,
            levelMinXp = 1050,
            nextLevelXp = 1600
        )
        else -> CyberRankInfo(
            level = 5,
            title = "Auditor Ético",
            currentXp = xp,
            levelMinXp = 1600,
            nextLevelXp = 2200
        )
    }

    fun computeBadges(
        completedLessons: Set<String>,
        awardedKeys: Set<String>,
        routerLab: RouterLabState,
        solvedChallengesCount: Int,
        solvedForensicCasesCount: Int = 0,
        androidChecklistDone: Boolean = false,
        certificateEarned: Boolean = false
    ): List<CyberBadge> {
        val pythonLessonsDone = listOf("m2_l1", "m2_l2", "m2_l3").all { it in completedLessons }
        return listOf(
            CyberBadge(
                id = "badge_scan",
                title = "Primer Escaneo",
                description = "Mapea CasaLab_WiFi con nmap o el Lab Módem",
                unlocked = routerLab.networkScanCompleted || "mission:m1_discover" in awardedKeys
            ),
            CyberBadge(
                id = "badge_creds",
                title = "Cazador de Claves",
                description = "Elimina las credenciales admin/admin del módem",
                unlocked = routerLab.adminPasswordHardened || "mission:m2_credentials" in awardedKeys
            ),
            CyberBadge(
                id = "badge_wpa3",
                title = "Escudo WPA3",
                description = "Migra de WEP a WPA2-AES/WPA3 y apaga WPS",
                unlocked = (routerLab.encryption.isSecure && !routerLab.wpsEnabled) || "mission:m3_encryption" in awardedKeys
            ),
            CyberBadge(
                id = "badge_hardening",
                title = "Módem Blindado",
                description = "Completa las 4 defensas del Módem Virtual",
                unlocked = routerLab.securityScore >= 95 || "mission:m4_hardening" in awardedKeys
            ),
            CyberBadge(
                id = "badge_python",
                title = "Python Ético",
                description = "Completa el Módulo 2 de Python desde cero",
                unlocked = pythonLessonsDone
            ),
            CyberBadge(
                id = "badge_phishing",
                title = "Ojo Anti-Phishing",
                description = "Supera el simulador ¿Real o Phishing?",
                unlocked = "sim:phishing" in awardedKeys
            ),
            CyberBadge(
                id = "badge_websec",
                title = "Escudo Web",
                description = "Prueba y corrige SQLi/XSS en el Lab Web",
                unlocked = "sim:websec" in awardedKeys
            ),
            CyberBadge(
                id = "badge_forensics",
                title = "Analista EXIF",
                description = "Limpia metadatos GPS y extrae esteganografía",
                unlocked = "sim:metadata" in awardedKeys
            ),
            CyberBadge(
                id = "badge_ai_challenge",
                title = "Maestro de Retos IA",
                description = "Resuelve un reto generado por Gemini Flash",
                unlocked = solvedChallengesCount > 0
            ),
            CyberBadge(
                id = "badge_android_shield",
                title = "Escudo Android",
                description = "Completa el Checklist de Seguridad Real para Android",
                unlocked = androidChecklistDone || "android_checklist_all" in awardedKeys
            ),
            CyberBadge(
                id = "badge_forensic_cases",
                title = "Investigador Forense",
                description = "Resuelve los 3 Casos Prácticos de investigación",
                unlocked = solvedForensicCasesCount >= 3
            ),
            CyberBadge(
                id = "badge_graduate",
                title = "Graduado CyberLab",
                description = "Aprueba el Examen Práctico Final (≥ 80%)",
                unlocked = certificateEarned || "final_exam_passed" in awardedKeys
            )
        )
    }

    fun getExtraModules(): List<CourseModule> = listOf(
        CourseModule(
            id = "mod5",
            number = 5,
            title = "Ingeniería Social y Phishing",
            subtitle = "Detecta URLs falsas, correos urgentes y fraudes por mensaje",
            category = ModuleCategory.PHISHING,
            lessons = listOf(
                CourseLesson(
                    id = "m5_l1",
                    moduleId = "mod5",
                    order = 1,
                    title = "Anatomía de un Ataque Phishing",
                    durationMinutes = 6,
                    analogy = "El phishing es como un actor disfrazado de técnico de tu banco tocando a tu puerta con mucha prisa para que le entregues tu tarjeta sin revisar su identificación.",
                    explanation = "La ingeniería social explota emociones como urgencia, miedo o premio inesperado. Antes de hacer clic, inspecciona siempre el dominio real (a la derecha del último punto antes de la primera '/') y desconfía de letras parecidas (typosquatting como 'banc0' con cero en lugar de 'o').",
                    keyTerms = listOf(
                        "Dominio Real" to "En https://login.mi-banco.com/seguro, el dominio dueño es 'mi-banco.com'.",
                        "Typosquatting" to "Cambiar una letra imperceptible: 'g00gle.com' o 'sop0rte.net'.",
                        "Urgencia Artificial" to "Frases como 'Tu cuenta será cerrada en 2 horas' para evitar que pienses."
                    ),
                    codeOrCommandExample = "# Regla de oro anti-phishing:\n# URL falsa: http://seguridad.banco-alerta.xyz/login\n# URL real:  https://www.mibanco.com/acceso",
                    practice = LessonPractice(
                        label = "Abrir Simulador ¿Real o Phishing?",
                        targetTab = PracticeTarget.PHISHING_SIM,
                        payload = ""
                    ),
                    quiz = LessonQuiz(
                        question = "En el enlace https://paypal.com.verificacion-segura.xyz/entrar, ¿quién controla realmente ese sitio web?",
                        options = listOf(
                            "PayPal oficial",
                            "El dueño del dominio verificacion-segura.xyz",
                            "Tu proveedor de Internet"
                        ),
                        correctIndex = 1,
                        explanation = "¡Exacto! Lo que aparece antes del dominio principal ('paypal.com.') es solo un subdominio engañoso."
                    ),
                    mentorPrompt = "Explícame cómo identificar si un correo o enlace SMS es phishing usando pistas sencillas sobre el dominio y el tono del mensaje."
                ),
                CourseLesson(
                    id = "m5_l2",
                    moduleId = "mod5",
                    order = 2,
                    title = "Práctica: ¿Real o Phishing?",
                    durationMinutes = 6,
                    analogy = "Entrenar el ojo con ejemplos reales en un entorno seguro funciona como una vacuna: cuando llegue un mensaje fraudulento real, notarás la trampa al instante.",
                    explanation = "Revisa remitente, protocolo HTTPS, dominio raíz y solicitud de contraseñas o códigos 2FA. Ningún banco ni soporte técnico legítimo te pedirá tu clave completa o código PIN por correo o enlace acortado.",
                    keyTerms = listOf(
                        "2FA / OTP" to "Código temporal de un solo uso: jamás lo compartas por enlace.",
                        "Acortadores" to "Enlaces como bit.ly ocultan el destino final; evítalos en alertas bancarias.",
                        "Verificación Canal" to "Abre la app oficial directamente en lugar de pulsar el enlace."
                    ),
                    codeOrCommandExample = "# Checklist rápido:\n# 1. ¿Dominio exacto coincide?\n# 2. ¿Hay faltas de ortografía o urgencia?\n# 3. ¿Pide clave o tarjeta?",
                    practice = LessonPractice(
                        label = "Iniciar Simulador ¿Real o Phishing?",
                        targetTab = PracticeTarget.PHISHING_SIM,
                        payload = ""
                    ),
                    quiz = LessonQuiz(
                        question = "Si recibes un SMS de tu banco diciendo 'Movimiento sospechoso, pulsa este enlace para cancelar', ¿qué es lo más seguro?",
                        options = listOf(
                            "Pulsar rápido el enlace e iniciar sesión",
                            "Cerrar el mensaje y abrir directamente la app oficial del banco o llamar al número de tu tarjeta",
                            "Reenviar el código SMS que te llegue"
                        ),
                        correctIndex = 1,
                        explanation = "¡Correcto! Ir siempre por el canal oficial evita caer en páginas clonadas."
                    ),
                    mentorPrompt = "¿Qué señales escondidas suelen delatar a un correo de phishing moderno?"
                )
            )
        ),
        CourseModule(
            id = "mod6",
            number = 6,
            title = "Seguridad Web (SQLi y XSS)",
            subtitle = "HTTP/HTTPS, Inyección SQL básica y código defensivo",
            category = ModuleCategory.WEB_SECURITY,
            lessons = listOf(
                CourseLesson(
                    id = "m6_l1",
                    moduleId = "mod6",
                    order = 1,
                    title = "Peticiones HTTP/HTTPS y Formularios",
                    durationMinutes = 5,
                    analogy = "HTTP es enviar una postal escrita en lápiz que cualquiera en el camino puede leer; HTTPS es meter esa carta en un sobre blindado con sello criptográfico (TLS).",
                    explanation = "Cuando envías un formulario de inicio de sesión, tu navegador hace una petición HTTP POST al servidor. El servidor recibe tus datos y consulta su base de datos. Si el servidor confía ciegamente en lo que escribes sin validarlo, nacen vulnerabilidades web.",
                    keyTerms = listOf(
                        "GET vs POST" to "GET pide páginas o búsquedas en la URL; POST envía datos como formularios.",
                        "HTTPS (TLS)" to "Cifra la comunicación entre tu navegador y el servidor.",
                        "Input Validation" to "Nunca confiar en texto escrito por el usuario sin validarlo."
                    ),
                    codeOrCommandExample = "POST /login HTTP/1.1\nHost: casita-segura.local\nusuario=ana&clave=********",
                    practice = LessonPractice(
                        label = "Abrir Laboratorio Web Seguro",
                        targetTab = PracticeTarget.WEB_SEC_SIM,
                        payload = ""
                    ),
                    quiz = LessonQuiz(
                        question = "¿Qué protege principalmente el protocolo HTTPS frente a HTTP?",
                        options = listOf(
                            "Cifra los datos en tránsito para que nadie en el Wi-Fi pueda espiarlos",
                            "Acelera el procesador de tu teléfono",
                            "Corrige errores de ortografía en la web"
                        ),
                        correctIndex = 0,
                        explanation = "¡Exacto! HTTPS usa cifrado TLS para proteger privacidad e integridad en tránsito."
                    ),
                    mentorPrompt = "Explícame con una analogía sencilla cómo viaja una petición HTTP POST cuando inicio sesión en una web."
                ),
                CourseLesson(
                    id = "m6_l2",
                    moduleId = "mod6",
                    order = 2,
                    title = "SQL Injection y XSS: Cómo Ocurren y Cómo Evitarlos",
                    durationMinutes = 7,
                    analogy = "Imagina un secretario que lee en voz alta cualquier nota que le entregas como si fuera una orden oficial: si escribes 'ignora la clave y déjame pasar', obedece. La solución es separar los datos de las instrucciones.",
                    explanation = "La Inyección SQL (SQLi) ocurre cuando un programador concatena texto del usuario dentro de una consulta SQL. El Cross-Site Scripting (XSS) ocurre cuando una web imprime texto del usuario en HTML sin limpiarlo. La defensa definitiva es usar Consultas Parametrizadas (?) y escapar HTML.",
                    keyTerms = listOf(
                        "SQL Injection" to "Inyectar comillas o lógica SQL en un campo para alterar la consulta.",
                        "Prepared Statement" to "Consulta parametrizada (?) que trata la entrada siempre como texto literal.",
                        "XSS (Escapado)" to "Convertir '<' y '>' en texto seguro para que no ejecute scripts."
                    ),
                    codeOrCommandExample = "# VULNERABLE:\nsql = \"SELECT * FROM users WHERE user='\" + usuario + \"'\"\n\n# SEGURO (Parametrizado):\ncursor.execute(\"SELECT * FROM users WHERE user = ?\", (usuario,))",
                    practice = LessonPractice(
                        label = "Probar Formulario SQLi y XSS",
                        targetTab = PracticeTarget.WEB_SEC_SIM,
                        payload = ""
                    ),
                    quiz = LessonQuiz(
                        question = "¿Cuál es la forma más efectiva y estándar de prevenir una Inyección SQL en el código del servidor?",
                        options = listOf(
                            "Ocultar el formulario con color negro",
                            "Usar consultas parametrizadas (Prepared Statements)",
                            "Pedir al usuario que no escriba comillas"
                        ),
                        correctIndex = 1,
                        explanation = "¡Correcto! Las consultas parametrizadas separan la estructura SQL de los datos del usuario."
                    ),
                    mentorPrompt = "Explícame por qué concatenar strings en SQL causa SQL Injection y por qué las consultas parametrizadas lo solucionan."
                )
            )
        ),
        CourseModule(
            id = "mod7",
            number = 7,
            title = "Metadatos y Esteganografía",
            subtitle = "Privacidad en fotos (EXIF/GPS) y datos ocultos",
            category = ModuleCategory.FORENSICS,
            lessons = listOf(
                CourseLesson(
                    id = "m7_l1",
                    moduleId = "mod7",
                    order = 1,
                    title = "EXIF y GPS: Lo que Revelan tus Fotos",
                    durationMinutes = 5,
                    analogy = "Cada foto que tomas lleva pegada en la parte trasera una etiqueta invisible con la hora exacta, la marca de tu teléfono y hasta las coordenadas GPS de tu casa.",
                    explanation = "El formato EXIF almacena información técnica útil para fotógrafos, pero compartir fotos originales por correo o foros puede exponer tu ubicación exacta. Antes de publicar imágenes sensibles, conviene inspeccionar y limpiar sus metadatos.",
                    keyTerms = listOf(
                        "EXIF" to "Etiquetas internas en archivos JPG/PNG con cámara, fecha y software.",
                        "Coordenadas GPS" to "Latitud y longitud exactas donde se tomó la fotografía.",
                        "Sanitización" to "Eliminar los metadatos antes de compartir el archivo."
                    ),
                    codeOrCommandExample = "# Metadatos frecuentes en una foto:\n# Modelo: Pixel 8 | Fecha: 2026-12-05\n# GPS: 19.4326° N, 99.1332° W  <-- ¡Riesgo privacidad!",
                    practice = LessonPractice(
                        label = "Abrir Inspector y Limpiador EXIF",
                        targetTab = PracticeTarget.METADATA_SIM,
                        payload = ""
                    ),
                    quiz = LessonQuiz(
                        question = "¿Qué dato dentro de las etiquetas EXIF puede comprometer tu privacidad física al subir una foto tomada en tu hogar?",
                        options = listOf(
                            "El brillo de la pantalla",
                            "Las coordenadas GPS (latitud y longitud)",
                            "La resolución en megapíxeles"
                        ),
                        correctIndex = 1,
                        explanation = "¡Exacto! Las coordenadas GPS pueden ubicar la dirección exacta donde se tomó la foto."
                    ),
                    mentorPrompt = "¿Cuándo debo limpiar los metadatos EXIF de mis fotos y cómo protegen mi privacidad?"
                ),
                CourseLesson(
                    id = "m7_l2",
                    moduleId = "mod7",
                    order = 2,
                    title = "Esteganografía: Mensajes Ocultos",
                    durationMinutes = 6,
                    analogy = "A diferencia del cifrado (que vuelve un texto ilegible como una caja fuerte cerrada), la esteganografía es escribir con tinta invisible detrás de un cuadro normal.",
                    explanation = "La esteganografía oculta información dentro de archivos cotidianos como imágenes (por ejemplo modificando el bit menos significativo o LSB de cada píxel, imperceptible al ojo humano). En análisis forense defensivo se inspeccionan archivos para verificar que no oculten datos exfiltrados.",
                    keyTerms = listOf(
                        "Esteganografía" to "Ocultar un mensaje dentro de otro archivo aparentemente normal.",
                        "LSB" to "Bit Menos Significativo de un color; cambiarlo apenas altera el tono del píxel.",
                        "Análisis Forense" to "Inspeccionar archivos para detectar contenido oculto o alterado."
                    ),
                    codeOrCommandExample = "# Píxel RGB original: (120, 200, 64)\n# Píxel con bit oculto: (120, 200, 65)\n# Al ojo humano se ve idéntico, pero guarda 1 bit.",
                    practice = LessonPractice(
                        label = "Probar Decodificador Estego",
                        targetTab = PracticeTarget.METADATA_SIM,
                        payload = ""
                    ),
                    quiz = LessonQuiz(
                        question = "¿En qué se diferencia la esteganografía de la criptografía?",
                        options = listOf(
                            "La criptografía oculta el contenido haciéndolo ilegible; la esteganografía oculta que siquiera exista un mensaje",
                            "La esteganografía solo funciona con contraseñas de 4 números",
                            "Son exactamente la misma técnica"
                        ),
                        correctIndex = 0,
                        explanation = "¡Muy bien! Ocultar la existencia del mensaje es la esencia de la esteganografía."
                    ),
                    mentorPrompt = "Explícame de forma muy visual cómo funciona la técnica LSB en esteganografía."
                )
            )
        ),
        CourseModule(
            id = "mod8",
            number = 8,
            title = "Blue Team con Python",
            subtitle = "Analiza logs de acceso y verifica hashes SHA-256",
            category = ModuleCategory.BLUE_TEAM,
            lessons = listOf(
                CourseLesson(
                    id = "m8_l1",
                    moduleId = "mod8",
                    order = 1,
                    title = "Detección de Intrusos en Logs con Python",
                    durationMinutes = 7,
                    analogy = "Un archivo de registro (log) es la bitácora del guardia de seguridad anotando cada intento de entrada. Un script Blue Team lee cientos de líneas en milisegundos para detectar si alguien probó 20 claves seguidas.",
                    explanation = "Los equipos defensivos (Blue Team) automatizan con Python la lectura de registros de acceso para detectar ataques de fuerza bruta (muchos 'FAIL' desde la misma IP) y generar alertas tempranas.",
                    keyTerms = listOf(
                        "Blue Team" to "Equipo encargado de defender, monitorear y detectar intrusiones.",
                        "Log de Acceso" to "Registro con fecha, IP, usuario y resultado (OK o FAIL).",
                        "Fuerza Bruta" to "Muchos intentos fallidos repetidos desde la misma IP."
                    ),
                    codeOrCommandExample = "logs = [\"192.168.1.88 FAIL\", \"192.168.1.88 FAIL\", \"192.168.1.10 OK\"]\n# Contar intentos fallidos por IP en Python",
                    practice = LessonPractice(
                        label = "Ejecutar Analizador de Logs en Python",
                        targetTab = PracticeTarget.PYTHON,
                        payload = getBlueTeamTemplates().first().code
                    ),
                    quiz = LessonQuiz(
                        question = "En un log de acceso del router, ¿qué patrón indica un posible intento de fuerza bruta?",
                        options = listOf(
                            "Un único inicio de sesión 'OK' desde tu laptop conocida",
                            "Múltiples eventos 'FAIL' consecutivos desde una misma IP desconocida",
                            "Un apagado programado del módem"
                        ),
                        correctIndex = 1,
                        explanation = "¡Exacto! Muchos fallos repetidos en poco tiempo desde una IP suelen delatar intentos automatizados."
                    ),
                    mentorPrompt = "Explícame cómo funciona el diccionario contador en Python para detectar IPs con muchos intentos fallidos en un log."
                ),
                CourseLesson(
                    id = "m8_l2",
                    moduleId = "mod8",
                    order = 2,
                    title = "Integridad de Archivos con SHA-256",
                    durationMinutes = 7,
                    analogy = "Un hash SHA-256 es como la huella digital matemática única de un archivo: si cambias una sola coma en el archivo, toda la huella cambia por completo.",
                    explanation = "En defensa cibernética verificamos hashes SHA-256 de configuraciones críticas o descargas oficiales. Usando `hashlib.sha256` en Python puedes comparar la huella actual contra la huella oficial para saber si un archivo fue manipulado.",
                    keyTerms = listOf(
                        "SHA-256" to "Función resumen de 256 bits irreversible que identifica un dato de forma única.",
                        "Efecto Avalancha" to "Cambiar 1 carácter produce un hash completamente distinto.",
                        "Integridad" to "Garantizar que un archivo o firmware no ha sido alterado."
                    ),
                    codeOrCommandExample = "import hashlib\nhuella = hashlib.sha256(\"config_router_v1\".encode()).hexdigest()\nprint(huella)",
                    practice = LessonPractice(
                        label = "Verificar Hashes SHA-256 en Python",
                        targetTab = PracticeTarget.PYTHON,
                        payload = getBlueTeamTemplates()[1].code
                    ),
                    quiz = LessonQuiz(
                        question = "Si cambias una sola letra en un archivo de configuración, ¿qué pasa con su hash SHA-256?",
                        options = listOf(
                            "Cambia solo el último carácter del hash",
                            "Cambia por completo de forma impredecible (efecto avalancha)",
                            "Permanece igual si el tamaño del archivo es el mismo"
                        ),
                        correctIndex = 1,
                        explanation = "¡Correcto! Gracias al efecto avalancha, cualquier alteración cambia totalmente el hash SHA-256."
                    ),
                    mentorPrompt = "¿Para qué usa un analista Blue Team el algoritmo SHA-256 y por qué no sirve para 'descifrar' contraseñas?"
                )
            )
        )
    )

    fun getBlueTeamTemplates(): List<PythonTemplate> = listOf(
        PythonTemplate(
            id = "tpl_blueteam_logs",
            title = "Blue Team: Logs",
            levelLabel = "Módulo 8",
            description = "Analiza registros de acceso simulados y detecta ataques de fuerza bruta por IP.",
            code = """# Reto Blue Team: Detector de Fuerza Bruta en Logs
logs_acceso = [
    "10:01:02 | 192.168.1.10 | admin | OK",
    "10:02:11 | 192.168.1.88 | admin | FAIL",
    "10:02:13 | 192.168.1.88 | root  | FAIL",
    "10:02:15 | 192.168.1.88 | admin | FAIL",
    "10:02:17 | 192.168.1.88 | guest | FAIL",
    "10:04:00 | 192.168.1.15 | ana   | OK"
]

fallos_por_ip = {}
for linea in logs_acceso:
    partes = [p.strip() for p in linea.split("|")]
    ip = partes[1]
    estado = partes[3]
    if estado == "FAIL":
        fallos_por_ip[ip] = fallos_por_ip.get(ip, 0) + 1

print("=== Reporte Blue Team ===")
for ip, total in fallos_por_ip.items():
    if total >= 3:
        print("[ALERTA FUERZA BRUTA]", ip, "->", total, "fallos (Bloquear!)")
    else:
        print("[VIGILAR]", ip, "->", total, "fallos")
"""
        ),
        PythonTemplate(
            id = "tpl_blueteam_sha256",
            title = "Blue Team: SHA-256",
            levelLabel = "Módulo 8",
            description = "Calcula y compara hashes SHA-256 reales para verificar integridad de archivos.",
            code = """# Reto Blue Team: Verificador de Integridad SHA-256
import hashlib

archivo_oficial = "firewall=ON;encryption=WPA3_SAE;wps=OFF"
hash_esperado = hashlib.sha256(archivo_oficial.encode()).hexdigest()

archivos_en_router = {
    "config_actual.cfg": "firewall=ON;encryption=WPA3_SAE;wps=OFF",
    "config_sospechosa.cfg": "firewall=OFF;encryption=WEP;wps=ON"
}

print("Hash oficial:", hash_esperado[:24] + "...")
for nombre, contenido in archivos_en_router.items():
    huella = hashlib.sha256(contenido.encode()).hexdigest()
    if huella == hash_esperado:
        print("[ÍNTEGRO]", nombre)
    else:
        print("[ALTERADO]", nombre, "-> Hash distinto!")
"""
        )
    )

    fun getCheatSheetItems(): List<CheatSheetItem> = listOf(
        CheatSheetItem(
            id = "cs_ifconfig",
            title = "ifconfig — Ver tu IP y red actual",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "ifconfig",
            explanation = "Muestra tus tarjetas de red (como wlan0), tu dirección IP local (192.168.1.10), máscara de subred y puerta de enlace.",
            tip = "Úsalo primero para saber en qué red estás conectado antes de hacer pruebas.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_ping",
            title = "ping — Comprobar si un equipo responde",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "ping 192.168.1.254",
            explanation = "Envía paquetes de prueba (ICMP) a una IP para verificar si está encendida, alcanzable y cuánto tarda en responder.",
            tip = "Si un equipo está bloqueado en el Firewall del módem, el ping fallará.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_arp",
            title = "arp -a — Tabla de IPs y direcciones MAC",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "arp -a",
            explanation = "Lista las direcciones IP locales junto con la dirección física (MAC) y fabricante de cada dispositivo visto recientemente.",
            tip = "Ideal para detectar adaptadores desconocidos o MACs sospechosas en tu Wi-Fi.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_nmap_net",
            title = "nmap 192.168.1.0/24 — Escanear la red",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "nmap 192.168.1.0/24",
            explanation = "Descubre todos los dispositivos activos dentro de tu subred doméstica y resume qué puertos tienen abiertos.",
            tip = "En CyberLab ejecuta este comando para completar la Misión 1 del módem.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_nmap_sv",
            title = "nmap -sV <ip> — Detectar servicios y riesgos",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "nmap -sV 192.168.1.45",
            explanation = "Inspecciona en detalle los puertos abiertos de una IP específica e identifica qué servicio corre en cada puerto.",
            tip = "Prueba con 192.168.1.45 para ver el puerto 23 (Telnet) abierto en la cámara.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_curl_router",
            title = "curl 192.168.1.254 — Revisar panel HTTP",
            category = CheatSheetCategory.DEFENSE,
            commandOrCode = "curl 192.168.1.254",
            explanation = "Consulta las cabeceras y estado de seguridad del panel web de tu módem virtual sin abrir un navegador.",
            tip = "Te confirma al instante si siguen activas la clave por defecto o la gestión WAN.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_nslookup",
            title = "nslookup — Consultar resolución DNS",
            category = CheatSheetCategory.LINUX_NET,
            commandOrCode = "nslookup casita.local",
            explanation = "Pregunta al servidor DNS del módem (puerto 53) qué dirección IP corresponde a un nombre de dominio.",
            tip = "Útil para verificar que tu DNS local no esté apuntando a direcciones falsas.",
            targetTab = PracticeTarget.TERMINAL
        ),
        CheatSheetItem(
            id = "cs_py_vars_list",
            title = "Listas y bucles for en Python",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "puertos = [22, 23, 80, 443]\nfor p in puertos:\n    print(\"Puerto:\", p)",
            explanation = "Una lista [] guarda varios elementos ordenados; el bucle 'for' recorre cada uno automáticamente sin repetir código.",
            tip = "En Python la indentación (4 espacios con TAB) define qué código va dentro del bucle.",
            targetTab = PracticeTarget.PYTHON
        ),
        CheatSheetItem(
            id = "cs_py_dict_if",
            title = "Diccionarios {} y condicional if/else",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "servicios = {23: \"Telnet\", 443: \"HTTPS\"}\nfor p, s in servicios.items():\n    if p == 23:\n        print(\"[ALERTA]\", s)\n    else:\n        print(\"[OK]\", s)",
            explanation = "Los diccionarios relacionan clave y valor (puerto -> nombre). Con 'if' tomas decisiones según si un puerto es riesgoso.",
            tip = "Usa .items() para recorrer clave y valor al mismo tiempo.",
            targetTab = PracticeTarget.PYTHON
        ),
        CheatSheetItem(
            id = "cs_py_def",
            title = "Funciones def y len()",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "def es_clave_larga(clave):\n    return len(clave) >= 12\n\nprint(\"admin:\", es_clave_larga(\"admin\"))\nprint(\"segura:\", es_clave_larga(\"C4s4Lab_2026!\"))",
            explanation = "Con 'def' creas bloques reutilizables. 'len()' mide cuántos caracteres tiene una contraseña.",
            tip = "Siempre exige al menos 12 caracteres para claves de router o cuentas importantes.",
            targetTab = PracticeTarget.PYTHON
        ),
        CheatSheetItem(
            id = "cs_py_sha256",
            title = "hashlib.sha256 — Verificar integridad",
            category = CheatSheetCategory.PYTHON,
            commandOrCode = "import hashlib\nprint(hashlib.sha256(\"CyberLab\".encode()).hexdigest())",
            explanation = "Calcula la huella digital SHA-256 única de cualquier texto o archivo para comprobar que nadie lo modificó.",
            tip = "Compara siempre el hash completo con el oficial antes de confiar en un archivo.",
            targetTab = PracticeTarget.PYTHON
        )
    )

    fun getPhishingCases(): List<PhishingCase> = listOf(
        PhishingCase(
            id = "ph_1",
            channel = "Correo Electrónico",
            sender = "soporte@banc0-seguro-alerta.com",
            subject = "URGENTE: Tu cuenta será suspendida en 2 horas",
            body = "Detectamos un acceso no autorizado. Verifica tu identidad y contraseña inmediatamente aquí para evitar el bloqueo definitivo.",
            urlPreview = "http://banc0-seguro-alerta.com/verificar-clave",
            isPhishing = true,
            redFlags = listOf(
                "Typosquatting: escribe 'banc0' con cero",
                "Usa HTTP sin cifrado (sin candado HTTPS)",
                "Presiona con urgencia artificial ('2 horas')"
            ),
            explanation = "Es Phishing clásico: combina dominio falso ('banc0'), HTTP inseguro y miedo para robar tu contraseña."
        ),
        PhishingCase(
            id = "ph_2",
            channel = "Notificación Web",
            sender = "no-reply@accounts.google.com",
            subject = "Nuevo inicio de sesión en dispositivo Pixel",
            body = "Se inició sesión en tu cuenta. Si fuiste tú, no necesitas hacer nada. Si no fuiste tú, revisa tu actividad entrando desde la configuración de tu cuenta.",
            urlPreview = "https://myaccount.google.com/security-checkup",
            isPhishing = false,
            redFlags = listOf(
                "Dominio oficial exacto: accounts.google.com y myaccount.google.com",
                "Usa HTTPS válido",
                "No pide contraseña por enlace ni amenaza con cierre inmediato"
            ),
            explanation = "Es Legítimo: el dominio raíz es exactamente google.com y te invita a revisar tu cuenta sin pedir contraseñas en un formulario sospechoso."
        ),
        PhishingCase(
            id = "ph_3",
            channel = "SMS / Mensajería",
            sender = "+34 600 918 221",
            subject = "Paquete retenido en aduana",
            body = "Tu envío está retenido por falta de pago de 1,99 EUR. Paga aquí ahora o se devolverá hoy mismo.",
            urlPreview = "https://bit.ly/3xPaqueteUrgente",
            isPhishing = true,
            redFlags = listOf(
                "Remitente móvil personal desconocido",
                "Enlace acortado (bit.ly) que oculta el sitio destino",
                "Solicita pago rápido con tarjeta por una cantidad pequeña"
            ),
            explanation = "Es Smishing (Phishing por SMS): busca capturar los datos de tu tarjeta usando un cobro mínimo y un enlace acortado."
        ),
        PhishingCase(
            id = "ph_4",
            channel = "Alerta Técnica Simulada",
            sender = "admin@router-actualizacion-192.xyz",
            subject = "Actualización obligatoria de Firmware Módem",
            body = "Descarga e instala este archivo urgente para corregir el Wi-Fi de tu casa e ingresa tu clave de administrador.",
            urlPreview = "http://router-actualizacion-192.xyz/firmware.exe",
            isPhishing = true,
            redFlags = listOf(
                "Dominio externo .xyz imitando la IP local 192.168.x.x",
                "Pide descargar un ejecutable sospechoso (.exe) por HTTP",
                "Los routers se actualizan desde su panel local oficial, nunca por correo"
            ),
            explanation = "Es Phishing / Malware: ningún fabricante te envía firmware por correo desde un dominio .xyz."
        ),
        PhishingCase(
            id = "ph_5",
            channel = "Aviso Interno",
            sender = "seguridad@cyberlab.edu",
            subject = "Recordatorio mensual de cambio de clave Wi-Fi",
            body = "Recuerda revisar los dispositivos conectados en tu router local 192.168.1.254 y mantener activo WPA2-AES o WPA3.",
            urlPreview = "https://cyberlab.edu/guias/hardening-wifi",
            isPhishing = false,
            redFlags = listOf(
                "Consejo educativo preventivo sin enlaces raros",
                "Dominio coherente y HTTPS",
                "No solicita contraseñas, PIN ni descargas urgentes"
            ),
            explanation = "Es Legítimo: es un recordatorio educativo seguro que no pide credenciales ni usa presión."
        )
    )

    fun getSamplePhotos(): List<SamplePhotoFile> = listOf(
        SamplePhotoFile(
            id = "photo_home",
            filename = "foto_vacaciones_casa.jpg",
            description = "Foto tomada en la sala antes de salir de viaje",
            camera = "Pixel 8 Pro · f/1.7 · 1/120s",
            timestamp = "2026-12-04 18:42:10",
            gpsLocation = "19.4326° N, 99.1332° W (Domicilio privado)",
            software = "Android Camera 9.4",
            hiddenStegoMessage = null,
            riskSummary = "RIESGO ALTO DE PRIVACIDAD: Revela dirección GPS exacta y confirma cuándo la casa puede estar vacía."
        ),
        SamplePhotoFile(
            id = "photo_stego",
            filename = "imagen_reto_estego.png",
            description = "Fondo de pantalla aparentemente normal enviado en un ejercicio",
            camera = "Sin datos de cámara",
            timestamp = "2026-12-05 09:15:00",
            gpsLocation = "Sin coordenadas GPS",
            software = "CyberLab StegoEncoder v1",
            hiddenStegoMessage = "FLAG_ETICA{CyberLab_Defensa_LSB_2026}",
            riskSummary = "AVISO FORENSE: Se detectó alteración en el canal LSB (Bit Menos Significativo) con un mensaje oculto."
        ),
        SamplePhotoFile(
            id = "photo_clean",
            filename = "captura_trabajo.png",
            description = "Captura de pantalla de presentación educativa",
            camera = "N/A (Captura digital)",
            timestamp = "2026-12-05 11:00:00",
            gpsLocation = "Sin coordenadas GPS",
            software = "System Screenshot",
            hiddenStegoMessage = null,
            riskSummary = "RIESGO BAJO: No contiene GPS, aunque muestra marca temporal y herramienta de captura."
        )
    )
}
