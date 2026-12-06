package com.example.data.curriculum

import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.LabValidationRule
import com.example.model.LessonPractice
import com.example.model.LessonQuizQuestion
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.RealWorldCaseStudy

object BootcampModules5To6 {

    fun getModules(): List<CourseModule> = listOf(module5Phishing(), module6WebSecurity())

    private fun module5Phishing(): CourseModule = CourseModule(
        id = "mod5",
        number = 5,
        title = "Ingeniería Social y Phishing",
        subtitle = "Psicología del engaño, anatomía de URLs, SPF/DKIM, Smishing y 2FA",
        category = ModuleCategory.PHISHING,
        lessons = listOf(
            CourseLesson(
                id = "m5_l1",
                moduleId = "mod5",
                order = 1,
                title = "1. Psicología de la Ingeniería Social y Vectores Humanos",
                durationMinutes = 11,
                analogy = "Incluso con la bóveda más blindada de acero, si un actor con uniforme falso convence al guardia asustado de abrirle por 'emergencia urgente', toda la cerradura técnica deja de importar.",
                explanation = "La ingeniería social explota sesgos cognitivos humanos en vez de fallos de software: Autoridad (suplantar jefes o soporte técnico), Urgencia artificial ('tu cuenta vence en 2 horas'), Miedo ('cargo fraudulento de $900') y Escasez/Premio. En un correo o mensaje, el atacante busca acelerar tu pulso para desactivar tu pensamiento crítico antes de revisar el remitente o dominio real.",
                diagram = """
                [Pretexto: Urgencia + Autoridad] ---> [Emoción: Miedo / Prisa]
                                                            |
                  (Sin pausa) Clic impulsivo -> Sitio Clonado -> Robo de Credenciales
                  (Con pausa) Verificar canal oficial -> Ataque frustrado
                """.trimIndent(),
                keyTerms = listOf(
                    "Pretexting" to "Inventar una historia creíble (soporte, aduana, banco) para ganar confianza.",
                    "Sesgo de Urgencia" to "Presión temporal falsa para impedir que verifiques por otro medio.",
                    "Verificación Out-of-Band" to "Confirmar por un canal oficial independiente (app oficial o teléfono)."
                ),
                codeOrCommandExample = """
                # Detector básico de palabras gancho de urgencia en mensajes
                mensaje = "URGENTE: Tu cuenta sera bloqueada en 2 horas, verifica tu clave ahora"
                ganchos = ["urgente", "bloqueada", "clave", "2 horas", "premio"]
                detectados = [g for g in ganchos if g in mensaje.lower()]
                print("Señales psicológicas detectadas:", detectados)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "mensaje = \"...\"" to "Representa el texto recibido en un correo o SMS sospechoso.",
                    "ganchos = [...]" to "Lista de palabras típicas que inducen prisa o miedo.",
                    "detectados = [g for g in ganchos ...]" to "Normaliza a minúsculas y recopila todas las alertas encontradas.",
                    "print(...)" to "Reporta cuántos disparadores emocionales usó el mensaje."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Fraude de 'Falso Soporte IT' mediante presión en viernes por la tarde",
                    incidentScenario = "Un empleado recibió un correo 'URGENTE: Cambio obligatorio de contraseña antes de las 18:00 o perderás acceso' justo al cierre laboral.",
                    impact = "Por la prisa de irse a casa, ingresó su usuario corporativo y código temporal en el enlace adjunto.",
                    defenseSteps = listOf(
                        "1. Aplica la regla de los 30 segundos ante cualquier mensaje con urgencia extrema.",
                        "2. Analiza si el mensaje pide acciones inmediatas sobre credenciales o dinero.",
                        "3. Verifica siempre entrando por la app o web oficial escrita a mano por ti."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Analiza el mensaje y detecta al menos 3 señales de urgencia/ingeniería social
mensaje = "ALERTA URGENTE: Su cuenta bancaria sera suspendida hoy. Verifica tu clave y PIN aqui."
senales = ["urgente", "suspendida", "verifica", "clave", "pin", "hoy"]

halladas = [s for s in senales if s in mensaje.lower()]
print("Total señales:", len(halladas))
print("Patrones:", halladas)
""",
                    objective = "Ejecuta el analizador en Python para extraer las señales psicológicas de presión presentes en el mensaje sospechoso.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Total señales:", "urgente", "clave"),
                        requiredInputFragment = "mensaje.lower()",
                        successMessage = "¡Excelente! Identificaste los detonantes psicológicos automatizando la detección."
                    )
                ),
                simulatorShortcut = "Abrir Simulador ¿Real o Phishing?" to PracticeTarget.PHISHING_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué los atacantes de phishing insisten casi siempre en plazos límite cortos ('en 2 horas', 'hoy mismo')?",
                        options = listOf(
                            "Para generar estrés e impedir que te detengas a verificar el enlace o llamar al soporte real",
                            "Porque los servidores DNS caducan cada 2 horas",
                            "Porque la ley exige avisar en 2 horas"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La urgencia artificial busca anular el análisis racional.",
                            "Incorrecto: No obedece a limitaciones técnicas de DNS.",
                            "Incorrecto: Es un pretexto falso del atacante."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Recibes una llamada diciendo ser 'Seguridad de tu Banco' pidiendo el código de 6 dígitos que acaba de llegar por SMS para 'cancelar un cobro'. ¿Qué debes hacer?",
                        options = listOf(
                            "Dictar el código rápido para cancelar",
                            "Colgar inmediatamente y llamar al número impreso en tu tarjeta física o abrir la app oficial",
                            "Reenviar el SMS al mismo número"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Ese código autoriza precisamente una compra o cambio de clave del atacante.",
                            "Correcto: La verificación fuera de banda (Out-of-Band) neutraliza la suplantación telefónica.",
                            "Incorrecto: Entregaría el código de verificación al estafador."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál de estos principios de influencia explota un correo que dice 'De: Dirección General — Compra urgente de tarjetas regalo'?",
                        options = listOf("Principio de Autoridad y Urgencia", "Cifrado simétrico", "Segmentación VLAN"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Suplanta una figura de autoridad para inhibir cuestionamientos.",
                            "Incorrecto: Es un concepto criptográfico, no psicológico.",
                            "Incorrecto: Es un concepto de redes."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué significa realizar una verificación 'Out-of-Band'?",
                        options = listOf(
                            "Confirmar la solicitud por un canal oficial independiente diferente al mensaje recibido",
                            "Responder '¿Eres real?' al mismo correo sospechoso",
                            "Hacer clic en el enlace para ver si el diseño es bonito"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Usar un canal independiente (ej. abrir la app oficial manualmente) evita la trampa.",
                            "Incorrecto: Responder al mismo hilo sigue conectándote con el atacante.",
                            "Incorrecto: Los sitios clonados copian exactamente el diseño visual oficial."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué el phishing sigue siendo efectivo incluso en empresas con antivirus y firewalls caros?",
                        options = listOf(
                            "Porque apunta a las decisiones humanas y credenciales legítimas en lugar de explotar software",
                            "Porque los firewalls solo protegen cables azules",
                            "Porque desactiva el procesador"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Un atacante con una contraseña real entregada por engaño entra como si fuera el usuario legítimo.",
                            "Incorrecto: El color de cable no influye en seguridad.",
                            "Incorrecto: No afecta físicamente al CPU."
                        )
                    )
                ),
                mentorPrompt = "Explícame los principales sesgos psicológicos que usa la ingeniería social y cómo entrenar el hábito de pausa verificadora."
            ),
            CourseLesson(
                id = "m5_l2",
                moduleId = "mod5",
                order = 2,
                title = "2. Anatomía Técnica de URLs, Subdominios y Typosquatting",
                durationMinutes = 13,
                analogy = "Una dirección web se lee de atrás hacia adelante antes de la primera barra `/`: en `https://mi-banco.com.soporte-alerta.xyz/login`, la palabra `mi-banco.com` es solo un disfraz delante del dueño real `soporte-alerta.xyz`.",
                explanation = "Toda URL sigue la estructura `esquema://usuario@host:puerto/ruta?parametros`. El dominio registrable real (Registrable Domain) son únicamente las etiquetas inmediatamente a la izquierda de la primera barra `/` (o `:` de puerto). Los atacantes abusan de: 1) subdominios largos (`paypal.com.login-seguro.xyz`), 2) typosquatting (`banc0` con cero, `paypa1` con uno), 3) ataques homográficos IDN (`xn--`) con letras cirílicas idénticas, y 4) el truco `@` (`https://banco.com@sitio-malo.xyz`).",
                diagram = """
                https://paypal.com.verificacion-segura.xyz/entrar
                        |________| |_____________________| |_____|
                        Subdominio     DOMINIO DUEÑO         Ruta
                        (Falso)     (Quien controla DNS)
                """.trimIndent(),
                keyTerms = listOf(
                    "Dominio Registrable" to "Las dos últimas etiquetas antes de la primera `/` (ej. `ejemplo.com`).",
                    "Typosquatting" to "Registrar dominios con errores sutiles o números (`g00gle`, `banc0`).",
                    "Truco con '@'" to "El navegador interpreta todo lo anterior a `@` como usuario y conecta al host de la derecha."
                ),
                codeOrCommandExample = """
                url = "https://paypal.com.verificacion-segura.xyz/login"
                sin_esquema = url.split("://")[1]
                host = sin_esquema.split("/")[0]
                partes = host.split(".")
                dominio_real = ".".join(partes[-2:])
                print("Host completo:", host)
                print("Dueño real:", dominio_real)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "sin_esquema = url.split(\"://\")[1]" to "Quita `https://` para trabajar con host y ruta.",
                    "host = sin_esquema.split(\"/\")[0]" to "Extrae únicamente el nombre de host antes de la primera barra `/`.",
                    "partes = host.split(\".\")" to "Divide el host en subdominios y dominio raíz.",
                    "dominio_real = \".\".join(partes[-2:])" to "Toma las dos últimas partes que revelan al propietario real."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Robo de cuentas mediante subdominio engañoso en móviles",
                    incidentScenario = "En pantallas pequeñas de celular, una URL larga solo dejaba visible `https://banco-oficial.com.seguridad...` ocultando el dominio real `.top` al final.",
                    impact = "Decenas de usuarios creyeron estar en su banco por ver el inicio de la barra de direcciones.",
                    defenseSteps = listOf(
                        "1. Extrae mentalmente (o con Python/CyberTools) el host antes de la primera `/` y lee las últimas dos etiquetas.",
                        "2. Desconfía de 3 o más puntos en un enlace de login o presencia de `@`.",
                        "3. Revisa letra por letra evitando ceros (`0`) por `o` o `1` por `l`."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Extrae el dominio registrable real de las 2 URLs sospechosas
urls = [
    "https://paypal.com.verificacion-segura.xyz/entrar",
    "http://banc0-seguro-alerta.com/login"
]

for u in urls:
    host = u.split("://")[1].split("/")[0]
    raiz = ".".join(host.split(".")[-2:])
    print("URL:", u)
    print(" -> Dominio real:", raiz)
""",
                    objective = "Ejecuta el extractor de dominios en Python y observa qué dominio real controla realmente cada enlace engañoso.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("verificacion-segura.xyz", "banc0-seguro-alerta.com"),
                        requiredInputFragment = "split(\".\")",
                        successMessage = "¡Dominio real expuesto! Nunca te volverán a engañar con subdominios falsos."
                    )
                ),
                simulatorShortcut = "Probar en Simulador ¿Real o Phishing?" to PracticeTarget.PHISHING_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "En `https://google.com.acceso-seguro.top/auth`, ¿a qué servidor enviará tus datos el navegador?",
                        options = listOf(
                            "Al servidor controlado por `acceso-seguro.top`",
                            "A Google oficial (`google.com`)",
                            "Al módem local `192.168.1.254`"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `google.com` actúa aquí únicamente como subdominio dentro de `acceso-seguro.top`.",
                            "Incorrecto: El dominio dueño siempre está pegado a la derecha antes de la primera `/`.",
                            "Incorrecto: Es un dominio público externo."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Para qué abusan algunos enlaces phishing del símbolo `@`, como `https://mibanco.com@evil.xyz`?",
                        options = listOf(
                            "Para mostrar el nombre confiable al inicio mientras el navegador conecta realmente con `evil.xyz`",
                            "Para enviar un correo electrónico automático",
                            "Para activar TLSv1.3"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: En la sintaxis URI `user@host`, la parte izquierda de `@` es un nombre de usuario ignorado o falso.",
                            "Incorrecto: En HTTP no envía correos.",
                            "Incorrecto: No afecta la versión de TLS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿En qué consiste un ataque de Typosquatting?",
                        options = listOf(
                            "Registrar dominios casi idénticos cambiando letras (ej. `banc0` con cero o `rn` por `m`)",
                            "Escribir un script en Python demasiado largo",
                            "Cambiar el puerto 80 por el 443"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Aprovecha distracciones visuales al leer rápidamente el nombre del dominio.",
                            "Incorrecto: No guarda relación con longitud de código.",
                            "Incorrecto: No es cambio de puerto."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué los acortadores como `bit.ly/3xPaquete` son peligrosos en alertas financieras o de paquetería?",
                        options = listOf(
                            "Porque ocultan completamente el dominio destino real hasta que haces clic",
                            "Porque borran el historial de DNS",
                            "Porque consumen más batería"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Te impiden inspeccionar el dominio antes de enviar la petición HTTP.",
                            "Incorrecto: No borran historial DNS.",
                            "Incorrecto: El problema es opacidad del destino, no batería."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué parte de `https://seguro.ejemplo.com:8443/panel?id=1` delimita el final del host?",
                        options = listOf(
                            "Los dos puntos `:` del puerto o la primera barra `/`",
                            "El signo `?` de parámetros",
                            "El final completo de la URL"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Tras `://`, el host termina al encontrar `:puerto` o `/`.",
                            "Incorrecto: `?id=1` ya está dentro de la ruta de consulta.",
                            "Incorrecto: El final incluye rutas y parámetros que controla cualquier sitio."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo funciona el ataque homográfico IDN (`xn--`) y por qué se parece al typosquatting."
            ),
            CourseLesson(
                id = "m5_l3",
                moduleId = "mod5",
                order = 3,
                title = "3. Autenticación de Correos: SPF, DKIM y DMARC",
                durationMinutes = 12,
                analogy = "Cualquiera puede escribir un remitente falso en el sobre de una carta física. SPF es la lista oficial de carteros autorizados, DKIM es el sello de lacre criptográfico y DMARC la regla de tirar a la basura toda carta falsa.",
                explanation = "El protocolo original de correo (SMTP) no verificaba el campo `From:`, permitiendo suplantar fácilmente correos de bancos o jefes (Email Spoofing). Para defender los dominios legítimos existen 3 registros DNS: SPF (lista qué IPs tienen permiso de enviar correos por ese dominio), DKIM (firma criptográfica asimétrica que garantiza que nadie alteró el mensaje) y DMARC (`p=reject` indica rechazar correos que fallen SPF y DKIM).",
                diagram = """
                Correo entrante ("De: soporte@banco.com")
                   ├── 1. SPF: ¿IP emisora autorizada en DNS de banco.com?  [PASS / FAIL]
                   ├── 2. DKIM: ¿Firma digital válida e íntegra?            [PASS / FAIL]
                   └── 3. DMARC: Si fallan ambos y p=reject -> [BLOQUEAR / SPAM]
                """.trimIndent(),
                keyTerms = listOf(
                    "SPF" to "Registro DNS TXT con las direcciones IP autorizadas para enviar correo de un dominio.",
                    "DKIM" to "Firma criptográfica en las cabeceras del correo verificable con clave pública DNS.",
                    "DMARC" to "Política que une SPF+DKIM y ordena qué hacer (`none`, `quarantine`, `reject`) si fallan."
                ),
                codeOrCommandExample = """
                # Simulador de evaluación DMARC en Python
                spf_pass = False
                dkim_pass = False
                politica_dmarc = "reject"
                if not spf_pass and not dkim_pass and politica_dmarc == "reject":
                    print("[RECHAZADO] Correo suplantado bloqueado por DMARC")
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "spf_pass = False / dkim_pass = False" to "Representa un correo que falsificó el remitente sin estar autorizado ni firmado.",
                    "politica_dmarc = \"reject\"" to "Configuración estricta publicada por el dominio legítimo.",
                    "if not spf_pass and not dkim_pass ..." to "Si ambas validaciones fallan bajo `reject`, el servidor descarta el fraude."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Suplantación exacta de correo de facturación por política DMARC permisiva",
                    incidentScenario = "Una empresa publicó DMARC con `p=none` (solo monitoreo). Atacantes enviaron facturas falsas usando exactamente el dominio oficial en `From:`.",
                    impact = "Los correos llegaron a la bandeja principal de clientes confiados.",
                    defenseSteps = listOf(
                        "1. Inspecciona siempre el correo real completo (`soporte@banc0-alerta.com`) y no solo el nombre mostrado.",
                        "2. En dominios propios, configura SPF, DKIM y migra DMARC de `p=none` a `p=reject`.",
                        "3. Verifica en cabeceras de correo que SPF y DKIM indiquen `PASS`."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Evalúa 2 correos entrantes aplicando reglas SPF, DKIM y DMARC
correos = [
    {"remitente": "alerta@banco.com", "spf": False, "dkim": False, "dmarc": "reject"},
    {"remitente": "avisos@cyberlab.edu", "spf": True, "dkim": True, "dmarc": "reject"}
]

for c in correos:
    autentico = c["spf"] or c["dkim"]
    accion = "ENTREGAR" if autentico else ("BLOQUEAR (" + c["dmarc"] + ")")
    print(c["remitente"], "->", accion)
""",
                    objective = "Ejecuta el motor de verificación SPF/DKIM/DMARC en Python y comprueba que bloquee el correo falsificado y entregue el legítimo.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("alerta@banco.com -> BLOQUEAR", "avisos@cyberlab.edu -> ENTREGAR"),
                        requiredInputFragment = "dmarc",
                        successMessage = "¡Excelente! Comprendiste cómo SPF, DKIM y DMARC frenan la suplantación de correos."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué verifica específicamente el registro DNS **SPF**?",
                        options = listOf(
                            "Si la dirección IP del servidor que envió el correo está autorizada por el dominio remitente",
                            "Si el archivo adjunto es un PDF bonito",
                            "Si el usuario escribió una contraseña larga"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: SPF lista las IPs o rangos de servidores legítimos del dominio.",
                            "Incorrecto: SPF no analiza archivos adjuntos.",
                            "Incorrecto: No evalúa contraseñas de usuarios."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué protege la firma criptográfica **DKIM** en un correo electrónico?",
                        options = listOf(
                            "La autenticidad del dominio firmante y que el cuerpo/cabeceras no fueron alterados en tránsito",
                            "Oculta la dirección IP del destinatario",
                            "Cifra la red Wi-Fi de casa"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: DKIM usa criptografía de clave pública publicada en DNS para verificar integridad y origen.",
                            "Incorrecto: DKIM firma el mensaje, no oculta IPs.",
                            "Incorrecto: Pertenece al correo electrónico, no a Wi-Fi."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál política DMARC protege de forma efectiva bloqueando correos falsificados que fallan SPF y DKIM?",
                        options = listOf("p=none", "p=reject", "p=allow_all"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: `p=none` solo envía reportes estadísticos sin bloquear el fraude.",
                            "Correcto: `p=reject` ordena rechazar correos no autenticados que intenten suplantar tu dominio.",
                            "Incorrecto: `allow_all` no existe como política protectora DMARC."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué el campo visible 'Nombre para mostrar' (Display Name) en Gmail/Outlook puede seguir engañando aunque DMARC esté activo?",
                        options = listOf(
                            "Porque alguien puede crear un correo nuevo `juan99@otrodominio.xyz` y poner como nombre visible 'Soporte Banco'",
                            "Porque DMARC apaga el monitor",
                            "Porque SPF solo funciona los lunes"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Si usan otro dominio legítimo que sí tiene su propio SPF/DKIM, el correo pasa técnico pero suplanta el nombre visible.",
                            "Incorrecto: No afecta pantallas.",
                            "Incorrecto: Funciona 24/7."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿En qué protocolo DNS se almacenan los registros SPF, DKIM y DMARC?",
                        options = listOf("Registros TXT", "Registros MP3", "Puertos Telnet"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Todos se publican como registros DNS de tipo texto (`TXT`).",
                            "Incorrecto: MP3 es formato de audio.",
                            "Incorrecto: Telnet no almacena registros DNS."
                        )
                    )
                ),
                mentorPrompt = "Explícame con una analogía sencilla cómo trabajan juntos SPF, DKIM y DMARC para detener correos falsos."
            ),
            CourseLesson(
                id = "m5_l4",
                moduleId = "mod5",
                order = 4,
                title = "4. Smishing, QRishing y Estafas en Mensajería Móvil",
                durationMinutes = 11,
                analogy = "Un código QR pegado encima de un parquímetro o enviado en un mensaje es un enlace acortado invisible: tu ojo no puede leer a qué dominio apunta hasta que la cámara lo traduce.",
                explanation = "El phishing ya no vive solo en el correo. El **Smishing** usa SMS falsos ('paquete retenido en aduana, paga 1.99 EUR'), **Vishing** emplea llamadas con voz suplantada, y **Quishing** oculta URLs maliciosas dentro de códigos QR impresos o digitales para eludir filtros corporativos de correo. En Android nunca debes instalar archivos `.apk` enviados por enlaces ni introducir tarjetas tras escanear un QR sin previsualizar el dominio.",
                diagram = """
                [SMS Paquete: bit.ly/3x]  --\
                [QR en cartel público]    ---> [Previsualizar URL ANTES de abrir]
                                                    |
                                 ¿Es .apk o dominio extraño? -> [CERRAR / NO ABRIR]
                """.trimIndent(),
                keyTerms = listOf(
                    "Smishing" to "Phishing ejecutado por SMS o apps de mensajería aprovechando remitentes móviles.",
                    "Quishing" to "Uso de códigos QR para ocultar URLs sospechosas a la vista humana y filtros de correo.",
                    "Sideloading (.apk)" to "Instalar apps fuera de Google Play Store desde enlaces sospechosos (alto riesgo malware)."
                ),
                codeOrCommandExample = """
                # Filtro defensivo anti-Smishing y descargas peligrosas
                sms_url = "http://router-actualizacion-192.xyz/firmware.apk"
                peligro = sms_url.endswith((".apk", ".exe")) or sms_url.startswith("http://")
                print("¿Bloquear enlace SMS?:", peligro)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "sms_url = \"...\"" to "Simula un enlace extraído de un SMS técnico fraudulento.",
                    ".endswith((\".apk\", \".exe\"))" to "Detecta si el enlace apunta directamente a un instalador ejecutable.",
                    "or sms_url.startswith(\"http://\")" to "Añade alerta si carece de cifrado HTTPS.",
                    "print(...)" to "Devuelve True para advertir antes de abrir el recurso."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Robo bancario vía SMS de paquetería + descarga de app espía (.apk)",
                    incidentScenario = "Un SMS pedía pagar un envío mínimo e invitaba a descargar una 'app de seguimiento.apk' desde fuera de la tienda oficial.",
                    impact = "Al conceder permisos de accesibilidad y SMS al APK malicioso, el malware leyó códigos bancarios 2FA.",
                    defenseSteps = listOf(
                        "1. Jamás instales archivos `.apk` recibidos por SMS, WhatsApp o enlaces web.",
                        "2. Mantén desactivado 'Instalar apps desconocidas' en navegadores y apps de chat.",
                        "3. Previsualiza siempre la URL completa de cualquier código QR antes de pulsarla."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Filtra mensajes SMS y detecta enlaces acortados o descargas peligrosas
mensajes = [
    "https://cyberlab.edu/guias/wifi",
    "https://bit.ly/3xPaqueteUrgente",
    "http://soporte-192.xyz/app_banco.apk"
]

for url in mensajes:
    riesgosa = ("bit.ly" in url) or url.endswith(".apk") or url.startswith("http://")
    print("[BLOQUEAR]" if riesgosa else "[SEGURA]", url)
""",
                    objective = "Ejecuta el filtro anti-Smishing en Python y comprueba que marque `[BLOQUEAR]` sobre el acortador bit.ly y la descarga `.apk` HTTP.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[SEGURA]", "[BLOQUEAR] https://bit.ly", "[BLOQUEAR] http://soporte"),
                        requiredInputFragment = ".apk",
                        successMessage = "¡Filtro activo! Has automatizado la detección de Smishing y descargas peligrosas."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué los atacantes utilizan códigos QR (Quishing) dentro de correos o carteles?",
                        options = listOf(
                            "Porque muchos filtros de correo solo leen texto y no decodifican la URL oculta dentro de la imagen QR",
                            "Porque el código QR cifra la tarjeta SIM",
                            "Porque el QR impide usar el botón atrás en Android"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Además traslada la víctima al teléfono personal donde suele haber menos protecciones corporativas.",
                            "Incorrecto: No afecta a la tarjeta SIM.",
                            "Incorrecto: No altera la navegación del sistema."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es el peligro extremo de instalar un archivo `.apk` recibido por un enlace de mensajería?",
                        options = listOf(
                            "Elude la revisión de Google Play Protect / Play Store y puede robar notificaciones SMS o contraseñas",
                            "Reduce la memoria del router Wi-Fi",
                            "Desactiva el GPS permanentemente"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los troyanos bancarios en Android casi siempre se distribuyen como `.apk` externos por Smishing.",
                            "Incorrecto: Se instala en el teléfono, no en el router.",
                            "Incorrecto: Al contrario, suele abusar de permisos sensibles."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Recibes un SMS de 'Aduana' pidiendo $1.50 USD con tarjeta para liberar un paquete que no pediste. ¿Cuál es el verdadero objetivo?",
                        options = listOf(
                            "Robar los datos completos de tu tarjeta y CVV (y suscribirte a cargos ocultos)",
                            "Acelerar la entrega postal",
                            "Actualizar tu versión de Android"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Usan montos diminutos para bajar la guardia y capturar los datos bancarios.",
                            "Incorrecto: Es un engaño sin relación con envíos reales.",
                            "Incorrecto: Las actualizaciones vienen solo por Ajustes del sistema."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Al escanear un código QR en la calle o restaurante, ¿qué debes revisar antes de tocar el enlace emergente?",
                        options = listOf(
                            "La URL completa que muestra la cámara (esquema HTTPS y dominio raíz esperado)",
                            "Únicamente si el código QR es blanco y negro",
                            "El nivel de brillo de la pantalla"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Previsualizar la URL revelará si un QR fue pegado encima para dirigir a un dominio fraudulento.",
                            "Incorrecto: Cualquier atacante genera códigos QR estándar.",
                            "Incorrecto: Irrelevante para seguridad."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué ajuste en Android reduce drásticamente el riesgo de malware por Smishing?",
                        options = listOf(
                            "Mantener desactivado 'Instalar aplicaciones desconocidas' para WhatsApp, SMS y navegador + Play Protect activo",
                            "Activar Bluetooth todo el día",
                            "Guardar todas las contraseñas en un archivo .txt"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Impide la ejecución accidental de APKs maliciosos bajados desde mensajes.",
                            "Incorrecto: Bluetooth no previene APKs.",
                            "Incorrecto: Un texto plano sin cifrar expone tus claves."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué permisos abusan los troyanos Android distribuidos por Smishing y cómo proteger mi dispositivo."
            ),
            CourseLesson(
                id = "m5_l5",
                moduleId = "mod5",
                order = 5,
                title = "5. Defensa Avanzada: MFA Resistente a Phishing y Gestores",
                durationMinutes = 11,
                analogy = "Si un ladrón copia tu llave principal (contraseña), un segundo factor (2FA) por app pide un código cambiante; pero una llave física Passkey/FIDO2 ni siquiera se abre frente a una puerta falsa (`banc0.com`) porque verifica criptográficamente el dominio real.",
                explanation = "No todos los segundos factores son iguales: el código por SMS puede interceptarse por SIM Swapping o introducirse en un phishing proxy en tiempo real (AiTM). Las apps autenticadoras (TOTP) evitan el robo de SIM. Y el estándar más alto actual son las **Passkeys / FIDO2**: vinculan la firma criptográfica al dominio exacto en el navegador; si estás en una web falsa (`banc0-alerta.com`), tu teléfono o llave física jamás firmará el acceso.",
                diagram = """
                Nivel 1 (Solo Clave):       Vulnerable a filtración y phishing
                Nivel 2 (SMS OTP):          Vulnerable a SIM Swapping y phishing proxy
                Nivel 3 (App TOTP):         Protege contra SIM Swapping
                Nivel 4 (Passkey / FIDO2):  Verifica dominio criptográfico -> ¡INVULNERABLE A PHISHING!
                """.trimIndent(),
                keyTerms = listOf(
                    "SIM Swapping" to "Transferir tu número móvil a otra SIM engañando a la operadora para robar códigos SMS.",
                    "TOTP (App Autenticadora)" to "Códigos temporales de 30s generados localmente en el teléfono sin red móvil.",
                    "Passkeys / FIDO2" to "Autenticación criptográfica vinculada al dominio real que bloquea el phishing por diseño."
                ),
                codeOrCommandExample = """
                # Evaluación comparativa de resistencia MFA
                niveles = {"solo_clave": 10, "sms_2fa": 45, "app_totp": 75, "passkey_fido2": 100}
                for metodo, score in niveles.items():
                    print(metodo, "-> Protección:", score, "%")
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "niveles = {...}" to "Mapea cada mecanismo de autenticación con su nivel relativo frente a phishing.",
                    "for metodo, score in niveles.items():" to "Recorre cada opción mostrando por qué Passkey/FIDO2 alcanza el 100%."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Por qué un gestor de contraseñas también protege contra phishing",
                    incidentScenario = "Un usuario intentó iniciar sesión en un enlace clonado casi idéntico a su correo corporativo.",
                    impact = "Al intentar usar el autocompletado, su gestor de contraseñas no mostró ninguna credencial guardada porque el dominio real no coincidía.",
                    defenseSteps = listOf(
                        "1. Usa un gestor de contraseñas confiable: nunca autocompletará tu clave en un dominio falso.",
                        "2. Sustituye 2FA por SMS por una App Autenticadora (TOTP) siempre que puedas.",
                        "3. Activa Passkeys / llaves FIDO2 en tus cuentas críticas (correo principal, banco)."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Simula un gestor de contraseñas verificando el dominio exacto antes de autocompletar
boveda = {"google.com": "ClaveSuperUnica_2026!", "cyberlab.edu": "LabPass_99!"}

dominio_visitado = "google.com.alerta-falsa.xyz"
raiz = ".".join(dominio_visitado.split(".")[-2:])

if raiz in boveda:
    print("[AUTOCOMPLETAR OK] Dominio verificado:", raiz)
else:
    print("[BLOQUEO ANTI-PHISHING] Dominio no coincide:", raiz)
""",
                    objective = "Ejecuta el simulador de gestor de contraseñas en Python para comprobar cómo bloquea el autocompletado ante dominios impostores.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[BLOQUEO ANTI-PHISHING]", "alerta-falsa.xyz"),
                        requiredInputFragment = "boveda",
                        successMessage = "¡Excelente! Comprendiste por qué gestores y Passkeys frenan el phishing en la URL."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué un gestor de contraseñas ayuda a prevenir caer en sitios phishing visualmente idénticos?",
                        options = listOf(
                            "Porque solo sugiere/autocompleta la contraseña si el dominio registrable exacto coincide con el guardado",
                            "Porque envía correos de advertencia a tu banco",
                            "Porque borra los cookies cada minuto"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Si estás en `banc0.com`, el gestor no ofrecerá la clave guardada para `banco.com`, alertándote de inmediato.",
                            "Incorrecto: No envía correos externos.",
                            "Incorrecto: No funciona borrando cookies."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué vulnerabilidad afecta específicamente a recibir códigos 2FA mediante **SMS**?",
                        options = listOf(
                            "SIM Swapping (secuestro de línea móvil) e interceptación en red celular",
                            "Falta de protocolo HTTPS en el cable Ethernet",
                            "Exposición de metadatos EXIF"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Si transfieren tu número a otra SIM, el atacante recibe tus códigos SMS.",
                            "Incorrecto: No depende de Ethernet.",
                            "Incorrecto: EXIF aplica a fotografías."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué **Passkeys / FIDO2** se consideran el estándar más resistente contra phishing?",
                        options = listOf(
                            "Porque la firma criptográfica se vincula al dominio real y se niega a responder ante un dominio falso",
                            "Porque utilizan un PIN fijo de 4 dígitos igual en todas las webs",
                            "Porque desactivan JavaScript"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El navegador valida criptográficamente el origen exacto antes de firmar el desafío.",
                            "Incorrecto: Cada sitio posee su propio par de claves asimétricas únicas.",
                            "Incorrecto: No desactivan JavaScript."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué ventaja tiene una App Autenticadora (TOTP) frente a códigos por SMS?",
                        options = listOf(
                            "Los códigos se generan localmente con una semilla secreta sin depender de la operadora telefónica",
                            "Funciona únicamente con WEP",
                            "Comparte la contraseña con tus contactos"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Aunque te roben el número por SIM Swapping, no tendrán el secreto TOTP almacenado en tu app.",
                            "Incorrecto: Funciona offline sin Wi-Fi siquiera.",
                            "Incorrecto: Nunca comparte claves."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Tras completar las lecciones de Ingeniería Social, ¿qué práctica recomienda el Simulador `¿Real o Phishing?` antes de escribir tu clave?",
                        options = listOf(
                            "Comprobar dominio registrable real, presencia de HTTPS y ausencia de urgencia o solicitud de OTP/tarjeta",
                            "Confiar en cualquier correo si tiene el logotipo oficial en la cabecera",
                            "Usar la misma contraseña corta en todos los sitios"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los logotipos se copian en segundos; el dominio real y el contexto verifican la legitimidad.",
                            "Incorrecto: Cualquiera puede pegar una imagen de logotipo oficial en un HTML falso.",
                            "Incorrecto: Reutilizar contraseñas provoca compromiso en cadena."
                        )
                    )
                ),
                mentorPrompt = "Explícame de forma sencilla la diferencia entre SMS 2FA, App TOTP y Passkeys/FIDO2."
            )
        )
    )

    private fun module6WebSecurity(): CourseModule = CourseModule(
        id = "mod6",
        number = 6,
        title = "Seguridad Web (SQLi y XSS)",
        subtitle = "HTTP/HTTPS, Inyección SQL en AST, Prepared Statements, XSS/CSP y cabeceras",
        category = ModuleCategory.WEB_SECURITY,
        lessons = listOf(
            CourseLesson(
                id = "m6_l1",
                moduleId = "mod6",
                order = 1,
                title = "1. Anatomía de HTTP/HTTPS: Métodos, Códigos y Cookies",
                durationMinutes = 11,
                analogy = "HTTP es el idioma de preguntas y respuestas entre tu navegador y el servidor web: `GET` pide leer el menú, `POST` entrega una orden cerrada, y las `Cookies` son la pulsera de entrada que demuestra quién eres tras iniciar sesión.",
                explanation = "Cada visita web envía peticiones HTTP con método (`GET`, `POST`, `PUT`, `DELETE`), ruta, cabeceras (`Host`, `Cookie`, `User-Agent`) y cuerpo opcional. El servidor responde con un código de estado (`200 OK`, `302 Redirect`, `401 Unauthorized`, `403 Forbidden`, `500 Internal Error`). Las cookies de sesión deben llevar siempre tres banderas defensivas: `Secure` (solo viaja por HTTPS), `HttpOnly` (JavaScript no puede leerla ante XSS) y `SameSite=Lax/Strict`.",
                diagram = """
                [Navegador] --POST /login (HTTPS TLS)--> [Servidor Web]
                            <-- 200 OK + Set-Cookie: sid=abc; Secure; HttpOnly; SameSite=Strict
                """.trimIndent(),
                keyTerms = listOf(
                    "GET vs POST" to "GET envía parámetros visibles en la URL; POST los envía en el cuerpo (protegido bajo TLS).",
                    "HttpOnly" to "Bandera que impide a JavaScript (`document.cookie`) robar la cookie de sesión.",
                    "Secure Flag" to "Garantiza que la cookie nunca se envíe por HTTP sin cifrar."
                ),
                codeOrCommandExample = """
                # Auditoría básica de cabeceras de cookie de sesión en Python
                cookie_header = "Set-Cookie: session=xyz123; Secure; HttpOnly; SameSite=Strict"
                for flag in ["Secure", "HttpOnly", "SameSite"]:
                    print(flag, "presente:", flag in cookie_header)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "cookie_header = \"...\"" to "Simula la cabecera `Set-Cookie` devuelta por un servidor tras el login.",
                    "for flag in [\"Secure\", ...]:" to "Comprueba cada atributo de seguridad obligatorio en la cookie.",
                    "print(...)" to "Verifica True/False para detectar si falta protección."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Secuestro de sesión (Session Hijacking) por cookies sin HttpOnly ni Secure",
                    incidentScenario = "Una web educativa omitió la bandera `Secure` en su cookie de sesión. Al cargarse un recurso por HTTP en una red compartida, la cookie viajó sin cifrar.",
                    impact = "Quien capturó el identificador `session=...` pudo entrar a la cuenta sin necesitar la contraseña.",
                    defenseSteps = listOf(
                        "1. Sirve toda la aplicación web exclusivamente sobre HTTPS con HSTS.",
                        "2. Configura siempre `Secure; HttpOnly; SameSite=Strict` en cookies de autenticación.",
                        "3. Nunca envíes contraseñas ni tokens sensibles en parámetros de URL (`GET`)."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Audita dos cabeceras Set-Cookie y detecta cuál es vulnerable
cookies = {
    "app_antigua": "Set-Cookie: sid=9981; Path=/",
    "app_segura": "Set-Cookie: sid=9981; Path=/; Secure; HttpOnly; SameSite=Strict"
}

for app, header in cookies.items():
    ok = ("Secure" in header) and ("HttpOnly" in header)
    print(app, "->", "SEGURA" if ok else "VULNERABLE (Faltan flags)")
""",
                    objective = "Ejecuta el auditor de cookies HTTP en Python y confirma qué aplicación carece de las banderas `Secure` y `HttpOnly`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("app_antigua -> VULNERABLE", "app_segura -> SEGURA"),
                        requiredInputFragment = "HttpOnly",
                        successMessage = "¡Excelente! Ya sabes auditar las banderas defensivas de cookies HTTP."
                    )
                ),
                simulatorShortcut = "Abrir Lab SQLi y XSS" to PracticeTarget.WEB_SEC_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué protege específicamente la bandera `HttpOnly` dentro de una cookie de sesión?",
                        options = listOf(
                            "Impide que scripts JavaScript en el navegador lean la cookie mediante `document.cookie`",
                            "Hace que la cookie funcione sin Internet",
                            "Aumenta la duración de la batería"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Mitiga el robo directo de sesión en caso de que ocurra un fallo XSS en la página.",
                            "Incorrecto: No tiene relación con conectividad offline.",
                            "Incorrecto: Es una bandera de seguridad de navegador."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué jamás deben enviarse contraseñas mediante parámetros URL en una petición `GET`?",
                        options = listOf(
                            "Porque la URL queda guardada en historial del navegador, logs del servidor y proxies en claro",
                            "Porque GET solo acepta números pares",
                            "Porque GET bloquea el teclado"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Aunque haya HTTPS, los registros del navegador y acceso del servidor almacenan la URL completa.",
                            "Incorrecto: GET acepta texto normal.",
                            "Incorrecto: No afecta al teclado."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué significa recibir un código de estado HTTP `403 Forbidden`?",
                        options = listOf(
                            "El servidor entendió la petición pero deniega el acceso al recurso por falta de permisos",
                            "La página cargó con éxito completo",
                            "La base de datos fue borrada"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: 403 indica prohibición explícita de acceso autorizado.",
                            "Incorrecto: Éxito es código `200 OK`.",
                            "Incorrecto: Un fallo interno de servidor es `500`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué garantiza el atributo `Secure` en una cookie?",
                        options = listOf(
                            "Que el navegador únicamente transmitirá esa cookie cuando la conexión use HTTPS cifrado",
                            "Que la contraseña del usuario tenga 12 letras",
                            "Que el servidor use DNS puerto 53"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Evita fugas accidentales de sesión si existe algún enlace HTTP sin cifrar.",
                            "Incorrecto: No evalúa políticas de contraseña.",
                            "Incorrecto: Pertenece a la capa HTTP."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué diferencia básica hay entre `401 Unauthorized` y `403 Forbidden`?",
                        options = listOf(
                            "401 indica que falta autenticarse (login inválido/ausente); 403 indica que estás identificado pero no tienes permiso",
                            "401 es para Wi-Fi y 403 para Bluetooth",
                            "Son códigos idénticos sin diferencia"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: 401 exige credenciales válidas; 403 rechaza incluso tras identificarse por falta de privilegio.",
                            "Incorrecto: Ambos son códigos estándar HTTP.",
                            "Incorrecto: Expresan condiciones distintas en control de acceso."
                        )
                    )
                ),
                mentorPrompt = "Explícame con un ejemplo sencillo cómo trabajan juntas las banderas Secure, HttpOnly y SameSite en una cookie de sesión."
            ),
            CourseLesson(
                id = "m6_l2",
                moduleId = "mod6",
                order = 2,
                title = "2. Cómo Ocurre la Inyección SQL (SQLi) por Dentro",
                durationMinutes = 14,
                analogy = "Imagina darle una tarjeta en blanco al cajero para escribir tu nombre y en vez de 'Ana' escribes: `Ana' O cualquier cliente`. Si el cajero lee todo junto como una sola orden, te entrega la cuenta de todos.",
                explanation = "La Inyección SQL ocurre cuando el código del backend construye una consulta concatenando texto del usuario directamente dentro del comando SQL (`\"SELECT * FROM users WHERE user='\" + entrada + \"'\"`). El motor SQL no sabe dónde termina el comando del programador y dónde empiezan los datos. Si la entrada contiene `' OR '1'='1`, la sintaxis SQL cambia su árbol lógico (AST): `WHERE user='' OR '1'='1'` siempre evalúa a verdadero, devolviendo filas o saltándose el login.",
                diagram = """
                Consulta Vulnerable:
                  "SELECT * FROM users WHERE user='" + ENTRADA + "'"
                Si ENTRADA = ' OR '1'='1 :
                  SELECT * FROM users WHERE user='' OR '1'='1'  <-- ¡SIEMPRE TRUE!
                """.trimIndent(),
                keyTerms = listOf(
                    "Concatenación Insegura" to "Unir strings directamente para formar sentencias SQL ejecutables.",
                    "Tautología ('1'='1')" to "Expresión lógica siempre verdadera inyectada para burlar condiciones WHERE.",
                    "SQL AST (Árbol Sintáctico)" to "Estructura lógica que interpreta la base de datos antes de ejecutar."
                ),
                codeOrCommandExample = """
                # Demostración educativa de por qué concatenar texto rompe la lógica SQL
                usuario = "' OR '1'='1"
                sql_vulnerable = "SELECT * FROM users WHERE user = '" + usuario + "'"
                print("Consulta alterada:", sql_vulnerable)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "usuario = \"' OR '1'='1\"" to "Simula una entrada maliciosa cerrando la comilla simple y añadiendo OR verdadero.",
                    "sql_vulnerable = ..." to "Muestra cómo concatenar altera la estructura original del SELECT.",
                    "print(...)" to "Imprime la consulta resultante para ver cómo `OR '1'='1'` invalida el filtro."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Bypass de autenticación en panel de tienda por SQLi clásica",
                    incidentScenario = "Un formulario de acceso construía `SELECT id FROM admins WHERE email='...' AND pass='...'` concatenando directamente los campos del POST.",
                    impact = "Sin conocer ninguna contraseña, una entrada con comilla y comentario SQL (`--`) permitió entrar como primer administrador.",
                    defenseSteps = listOf(
                        "1. Identifica y elimina toda concatenación de variables en consultas SQL.",
                        "2. Usa exclusivamente Consultas Parametrizadas (`Prepared Statements` con `?`).",
                        "3. Aplica principio de mínimo privilegio en el usuario de base de datos y nunca muestres errores SQL crudos al navegador."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Visualiza cómo la concatenación altera el comando SQL y detecta la inyección
entradas = ["ana", "admin' OR '1'='1", "carlos"]

for u in entradas:
    consulta = "SELECT * FROM usuarios WHERE nombre = '" + u + "'"
    alterada = ("' OR " in consulta) or ("--" in consulta)
    print("Input:", u)
    print("  SQL:", consulta)
    print("  ¿Inyección detectada?:", alterada)
""",
                    objective = "Ejecuta el simulador en Python para observar la consulta SQL vulnerable resultante e identificar la entrada con inyección.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("SELECT * FROM usuarios", "¿Inyección detectada?: True"),
                        requiredInputFragment = "SELECT * FROM",
                        successMessage = "¡Comprendido! Viste exactamente cómo la concatenación permite alterar la lógica SQL."
                    )
                ),
                simulatorShortcut = "Probar en Lab SQLi y XSS" to PracticeTarget.WEB_SEC_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es la causa raíz técnica de una vulnerabilidad de Inyección SQL (SQLi)?",
                        options = listOf(
                            "Mezclar y concatenar entrada no confiable del usuario directamente dentro de la sentencia SQL como código ejecutable",
                            "Usar HTTPS en el formulario de login",
                            "Tener demasiadas filas en la base de datos"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Al no separar el código SQL de los datos, la entrada puede inyectar nueva sintaxis SQL.",
                            "Incorrecto: HTTPS protege el transporte, pero SQLi ocurre dentro del servidor tras descifrar la petición.",
                            "Incorrecto: La cantidad de filas no causa SQLi."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Al inyectar `' OR '1'='1` en un filtro `WHERE user = '...'`, ¿por qué suele devolver registros?",
                        options = listOf(
                            "Porque la comilla cierra el string y `OR '1'='1'` vuelve verdadera toda la condición WHERE",
                            "Porque reinicia la base de datos",
                            "Porque traduce SQL a Python"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: En lógica booleana, `FALSO o VERDADERO` siempre da `VERDADERO`.",
                            "Incorrecto: No reinicia el motor.",
                            "Incorrecto: Sigue siendo sintaxis SQL."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué función cumplen los caracteres `--` o `#` al final de ciertos payloads de SQLi?",
                        options = listOf(
                            "Comentar e ignorar el resto de la consulta SQL original (como la comprobación de contraseña)",
                            "Cifrar la base de datos",
                            "Acelerar la consulta"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: En SQL `-- ` inicia un comentario, anulando lo que el programador escribió después.",
                            "Incorrecto: No cifra datos.",
                            "Incorrecto: No optimiza rendimiento."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué ocultar mensajes de error SQL detallados (`Syntax error near ...`) es una buena práctica defensiva?",
                        options = listOf(
                            "Evita filtrar al atacante nombres de tablas, columnas y versión exacta de la base de datos",
                            "Porque aumenta el espacio en disco",
                            "Porque elimina la necesidad de contraseñas"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los errores crudos facilitan enormemente mapear la estructura interna de la base de datos.",
                            "Incorrecto: No busca ahorrar disco.",
                            "Incorrecto: Sigue siendo necesaria autenticación."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿El cifrado HTTPS por sí solo protege contra SQL Injection?",
                        options = listOf(
                            "No, porque el atacante envía el payload SQL dentro de una petición HTTPS perfectamente válida",
                            "Sí, HTTPS limpia todas las comillas",
                            "Sí, mientras sea puerto 443"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: HTTPS cifra el túnel hasta el servidor, donde la app descifra la entrada y la concatena igual.",
                            "Incorrecto: TLS no modifica la semántica del contenido de formularios.",
                            "Incorrecto: El puerto no corrige lógica SQL del servidor."
                        )
                    )
                ),
                mentorPrompt = "Explícame paso a paso por qué concatenar cadenas en SQL permite que un dato se convierta en instrucción."
            ),
            CourseLesson(
                id = "m6_l3",
                moduleId = "mod6",
                order = 3,
                title = "3. Defensa SQLi: Consultas Parametrizadas y ORM",
                durationMinutes = 12,
                analogy = "Una consulta parametrizada es como un formulario oficial con casillas selladas: el contrato SQL ya está compilado en piedra, y lo que escriba el usuario dentro de la casilla `?` jamás puede convertirse en cláusula del contrato.",
                explanation = "La solución definitiva contra SQLi no es intentar prohibir palabras como `OR` o `SELECT` mediante filtros frágiles (que suelen evadirse), sino usar **Consultas Parametrizadas (Prepared Statements)** con marcadores (`?`, `%s`, `:param`). El motor de base de datos compila primero el árbol sintáctico (AST) del SQL con el marcador vacío y después inserta la entrada del usuario estrictamente como valor literal inerte.",
                diagram = """
                1. Compilar plantilla SQL:  SELECT * FROM users WHERE user = [PARÁMETRO_1]
                2. Vincular dato literal:   PARÁMETRO_1 <- "' OR '1'='1" (Tratado 100% como texto)
                3. Resultado:               Busca literalmente alguien llamado "' OR '1'='1" -> 0 filas [SEGURO]
                """.trimIndent(),
                keyTerms = listOf(
                    "Prepared Statement" to "Consulta precompilada donde el código SQL y los parámetros viajan separados.",
                    "Placeholder (?)" to "Marcador de posición donde el driver inserta el dato escapado/tipado con seguridad.",
                    "ORM (Object-Relational)" to "Librerías modernas que parametrizan consultas automáticamente si se usan bien."
                ),
                codeOrCommandExample = """
                # Simulación del principio de Consulta Parametrizada segura
                def ejecutar_parametrizada(plantilla, parametros):
                    # El driver trata cada parámetro como literal, nunca como sintaxis SQL
                    print("SQL Fijo:", plantilla)
                    print("Parámetros seguros (literales):", parametros)

                ejecutar_parametrizada("SELECT * FROM users WHERE user = ?", ("' OR '1'='1",))
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "def ejecutar_parametrizada(...):" to "Modela cómo `cursor.execute(sql, (param,))` separa plantilla y datos.",
                    "plantilla" to "Estructura SQL fija con `?` que nunca cambia sin importar qué escriba el usuario.",
                    "(\" ' OR '1'='1\",)" to "Tupla de parámetros tratados literalmente como cadena inofensiva."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Evasión de lista negra (Blacklist) frente a eficacia total de Prepared Statements",
                    incidentScenario = "Un equipo intentó frenar SQLi eliminando la palabra `OR` con `.replace('OR', '')`. Un atacante envió `OORr` y burló el filtro al reconstruirse `OR`.",
                    impact = "El filtro de texto falló y la base de datos siguió vulnerable.",
                    defenseSteps = listOf(
                        "1. Nunca dependas solo de filtros `.replace()` para SQLi.",
                        "2. Reescribe todas las consultas usando `cursor.execute('SELECT ... WHERE user = ?', (user,))`.",
                        "3. Verifica con pruebas automatizadas que inyectar comillas devuelva 0 accesos."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Simula la diferencia entre consulta parametrizada segura y tabla real
base_datos = {"ana": "hash_ana", "carlos": "hash_carlos"}

def login_parametrizado(usuario_input):
    # Busca coincidencia literal exacta sin interpretar comillas ni OR
    if usuario_input in base_datos:
        return "[ACCESO PERMITIDO] Usuario real: " + usuario_input
    return "[DENEGADO] Literal no encontrado (SQLi neutralizada)"

print(login_parametrizado("ana"))
print(login_parametrizado("' OR '1'='1"))
""",
                    objective = "Ejecuta la simulación de consulta parametrizada en Python y verifica que el payload `' OR '1'='1` sea tratado como texto literal y denegado.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[ACCESO PERMITIDO]", "[DENEGADO] Literal no encontrado"),
                        requiredInputFragment = "login_parametrizado",
                        successMessage = "¡Blindado! Comprobaste cómo separar código y datos neutraliza por completo la SQLi."
                    )
                ),
                simulatorShortcut = "Probar en Lab SQLi y XSS" to PracticeTarget.WEB_SEC_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué las Consultas Parametrizadas (Prepared Statements) detienen el 100% de las inyecciones SQL en valores?",
                        options = listOf(
                            "Porque el motor SQL compila la estructura de la consulta antes de recibir el dato, tratándolo siempre como texto literal",
                            "Porque apagan la base de datos si ven una comilla",
                            "Porque cifran la pantalla del usuario"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Al compilar primero el SQL con `?`, ninguna comilla o `OR` dentro del parámetro puede cambiar la estructura.",
                            "Incorrecto: Aceptan comillas normalmente como texto seguro (ej. apellido `O'Connor`).",
                            "Incorrecto: No modifican la interfaz visual."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál de las siguientes llamadas en Python `sqlite3` es SEGURA contra Inyección SQL?",
                        options = listOf(
                            "cursor.execute(f\"SELECT * FROM users WHERE name='{u}'\")",
                            "cursor.execute(\"SELECT * FROM users WHERE name = ?\", (u,))",
                            "cursor.execute(\"SELECT * FROM users WHERE name = '\" + u + \"'\")"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Usar f-strings `f\"...{u}...\"` sigue siendo concatenación directa vulnerable.",
                            "Correcto: Pasar la tupla `(u,)` como segundo argumento de `execute` utiliza parametrización real.",
                            "Incorrecto: Concatenar con `+` es el patrón clásico vulnerable."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué intentar bloquear SQLi borrando palabras con `texto.replace('SELECT', '')` es mala idea?",
                        options = listOf(
                            "Porque es frágil y puede evadirse fácilmente (mayúsculas, duplicaciones como `SELSELECTECT`) y rompe textos legítimos",
                            "Porque `.replace()` no existe en Python",
                            "Porque borra los archivos del disco"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Las listas negras de palabras siempre tienen formas de evasión y causan falsos positivos.",
                            "Incorrecto: `.replace()` sí existe en Python.",
                            "Incorrecto: Solo transforma strings en memoria."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si un usuario legítimo se apellida `O'Connor`, ¿qué ocurre con una consulta parametrizada vs una concatenada?",
                        options = listOf(
                            "La parametrizada funciona perfecto guardando `O'Connor`; la concatenada falla con error de sintaxis SQL",
                            "Ambas bloquean al usuario",
                            "La concatenada lo traduce a hexadecimal"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los Prepared Statements manejan cualquier carácter especial sin errores ni riesgos.",
                            "Incorrecto: Las consultas parametrizadas procesan comillas simples con normalidad.",
                            "Incorrecto: No realiza traducciones."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué medida adicional reduce el daño máximo si alguna parte heredada tuviera un fallo?",
                        options = listOf(
                            "Dar a la cuenta de base de datos de la app solo los permisos mínimos necesarios (ej. nunca `DROP` o `ADMIN`)",
                            "Ejecutar la web como usuario root del sistema operativo",
                            "Guardar todas las contraseñas en texto plano"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El principio de mínimo privilegio limita el impacto ante cualquier brecha.",
                            "Incorrecto: Ejecutar como root amplificaría el daño al servidor completo.",
                            "Incorrecto: Las contraseñas deben guardarse con hash lento (Argon2/bcrypt)."
                        )
                    )
                ),
                mentorPrompt = "Explícame con un ejemplo en Python cómo un f-string `f\"SELECT ... {u}\"` es vulnerable y cómo reescribirlo con `?`."
            ),
            CourseLesson(
                id = "m6_l4",
                moduleId = "mod6",
                order = 4,
                title = "4. Cross-Site Scripting (XSS): Reflejado, Almacenado y Escape HTML",
                durationMinutes = 13,
                analogy = "XSS ocurre cuando un tablón de anuncios imprime tal cual lo que escribió un visitante, incluyendo órdenes ocultas en tinta HTML (`<script>`), y el navegador de quien lee la página ejecuta esas órdenes creyendo que vienen del sitio oficial.",
                explanation = "En **XSS**, un atacante inyecta código JavaScript malicioso en entradas que luego la web renderiza sin sanitizar (`XSS Reflejado` en búsquedas o `XSS Almacenado` en comentarios guardados en BD). Si la web imprime `<script>...</script>` directamente en el HTML, el navegador del visitante lo ejecuta pudiendo acceder al DOM o cookies sin `HttpOnly`. La defensa base es **Output Encoding (Escapado HTML)**: convertir `<` en `&lt;`, `>` en `&gt;`, `\"` en `&quot;` antes de renderizar.",
                diagram = """
                Entrada: "<script>alerta()</script>"
                  ├── SIN ESCAPAR -> HTML interpreta etiqueta <script> -> [EJECUTA CÓDIGO!]
                  └── ESCAPADA    -> "&lt;script&gt;alerta()&lt;/script&gt;" -> [SOLO TEXTO INOFENSIVO]
                """.trimIndent(),
                keyTerms = listOf(
                    "XSS Reflejado vs Almacenado" to "Reflejado viaja en la petición/URL; Almacenado queda guardado para todas las víctimas.",
                    "Output Encoding" to "Convertir `< > \" ' &` en entidades HTML seguras antes de mostrar texto en pantalla.",
                    "DOM Sink" to "Punto peligroso donde JavaScript inserta HTML sin limpiar (ej. `innerHTML`)."
                ),
                codeOrCommandExample = """
                def escapar_html(texto):
                    return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;")

                payload = '<script>alert("XSS")</script>'
                print("Seguro para mostrar:", escapar_html(payload))
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "def escapar_html(texto):" to "Define una función de sanitización para salidas HTML.",
                    ".replace(\"&\", \"&amp;\")..." to "Escapa primero `&` y luego `<`, `>` y comillas para neutralizar etiquetas.",
                    "print(...)" to "Muestra cómo `<script>` se transforma en entidades visuales inofensivas."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Comentario malicioso en foro que robaba sesiones de lectores (XSS Almacenado)",
                    incidentScenario = "Un formulario de reseñas de productos guardaba el comentario crudo en la base de datos y lo imprimía directamente en la ficha del producto.",
                    impact = "Cada usuario o moderador que abría la página ejecutaba el script oculto.",
                    defenseSteps = listOf(
                        "1. Aplica Output Encoding (como `html.escape()` o plantillas auto-escapadas de React/Compose/Jinja2).",
                        "2. Configura cookies de sesión con `HttpOnly` para bloquear el acceso desde JavaScript.",
                        "3. Añade cabecera Content-Security-Policy (CSP) restringiendo scripts en línea."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Implementa el escapado HTML para neutralizar un payload XSS
def escapar_html(texto):
    reemplazos = [("&", "&amp;"), ("<", "&lt;"), (">", "&gt;"), ('"', "&quot;")]
    res = texto
    for orig, seguro in reemplazos:
        res = res.replace(orig, seguro)
    return res

ataque = '<img src=x onerror="robo()">'
limpio = escapar_html(ataque)
print("Original:", ataque)
print("Escapado:", limpio)
""",
                    objective = "Ejecuta el sanitizador HTML en Python y verifica que las etiquetas `<` y `>` se conviertan en `&lt;` y `&gt;` neutralizando el evento `onerror`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("&lt;img", "&gt;"),
                        requiredInputFragment = "&lt;",
                        successMessage = "¡XSS neutralizado! El navegador ahora mostrará texto literal sin ejecutar código."
                    )
                ),
                simulatorShortcut = "Probar en Lab SQLi y XSS" to PracticeTarget.WEB_SEC_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué diferencia existe entre XSS Almacenado (Stored) y XSS Reflejado (Reflected)?",
                        options = listOf(
                            "En el Almacenado el payload queda guardado en la base de datos y afecta a cualquiera que visite la página",
                            "El Reflejado solo funciona apagando el monitor",
                            "El Almacenado ataca únicamente redes Wi-Fi WEP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El XSS Almacenado es persistente (ej. comentarios o perfiles), mientras el Reflejado requiere abrir un enlace manipulado.",
                            "Incorrecto: Ambos se ejecutan en el navegador de la víctima.",
                            "Incorrecto: Ocurre en aplicaciones web HTTP/HTTPS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué logra convertir `<script>` en `&lt;script&gt;` antes de enviarlo al navegador?",
                        options = listOf(
                            "El navegador dibuja las letras `<script>` en pantalla como texto normal sin ejecutarlo como código",
                            "Ejecuta el script el doble de rápido",
                            "Borra el usuario de la base de datos"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Las entidades HTML `&lt;` y `&gt;` se interpretan como texto plano, nunca como nodos ejecutables del DOM.",
                            "Incorrecto: Al contrario, impide completamente su ejecución.",
                            "Incorrecto: No modifica la base de datos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué en `escapar_html()` debemos reemplazar `&` por `&amp;` ANTES de `<` por `&lt;`?",
                        options = listOf(
                            "Para no volver a reemplazar el `&` que acabamos de introducir dentro de `&lt;` convirtiéndolo en `&amp;lt;`",
                            "Por orden alfabético obligatorio de Python",
                            "Porque `>` es un número"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Reemplazar `&` al final corrompería las entidades recién generadas.",
                            "Incorrecto: Es por lógica de reemplazo secuencial.",
                            "Incorrecto: Son caracteres de texto."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué eliminar solo la palabra `<script>` no detiene todos los ataques XSS?",
                        options = listOf(
                            "Porque existen muchos otros vectores como atributos de eventos en imágenes (`<img onerror=...>`) o enlaces `javascript:`",
                            "Porque Python no distingue `<script>`",
                            "Porque HTML solo usa JSON"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Por eso la defensa estándar es escapar todos los metacaracteres (`<`, `>`, `\"`, `'`), nunca solo filtrar `<script>`.",
                            "Incorrecto: No depende de Python sino de la riqueza de eventos HTML5.",
                            "Incorrecto: HTML usa etiquetas y atributos, no JSON."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué cabecera HTTP ayuda como segunda línea de defensa bloqueando scripts inline si fallara algún escapado?",
                        options = listOf("Content-Security-Policy (CSP)", "X-SSID", "User-Agent"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: CSP restringe desde qué orígenes puede el navegador cargar y ejecutar JavaScript.",
                            "Incorrecto: X-SSID era solo informativa en nuestro router lab.",
                            "Incorrecto: User-Agent identifica el navegador del cliente."
                        )
                    )
                ),
                mentorPrompt = "Explícame la diferencia práctica entre SQL Injection (que ataca la base de datos del servidor) y XSS (que ataca el navegador del usuario)."
            ),
            CourseLesson(
                id = "m6_l5",
                moduleId = "mod6",
                order = 5,
                title = "5. Defensa Web Integral: CSP, HSTS, CSRF y Cabeceras Seguras",
                durationMinutes = 12,
                analogy = "Las cabeceras de seguridad HTTP son el manual de reglas que el servidor entrega al navegador al abrir la puerta: 'Solo usa HTTPS (HSTS), solo ejecuta scripts míos (CSP) y no permitas que otras páginas abran esta dentro de un marco oculto (X-Frame-Options)'.",
                explanation = "Además de parametrizar SQL y escapar HTML, una aplicación web robusta envía cabeceras HTTP defensivas en cada respuesta: **HSTS** (`Strict-Transport-Security`) fuerza HTTPS evitando degradación a HTTP; **CSP** (`Content-Security-Policy`) limita orígenes de scripts e impide XSS inline; **X-Frame-Options: DENY** bloquea Clickjacking en iframes invisibles; y **Tokens Anti-CSRF** verifican que un formulario realmente provenga de tu sesión y no de otra pestaña maliciosa.",
                diagram = """
                Respuesta HTTP Protegida:
                 ├── Strict-Transport-Security: max-age=31536000   (Fuerza HTTPS)
                 ├── Content-Security-Policy: default-src 'self'   (Bloquea scripts externos)
                 ├── X-Frame-Options: DENY                         (Evita Clickjacking)
                 └── X-Content-Type-Options: nosniff               (Evita confusión MIME)
                """.trimIndent(),
                keyTerms = listOf(
                    "CSP (Content-Security-Policy)" to "Lista blanca estricta de dónde puede cargar scripts, estilos e imágenes la web.",
                    "HSTS" to "Obliga al navegador a recordar usar siempre HTTPS para ese dominio.",
                    "CSRF (Cross-Site Request Forgery)" to "Engañar al navegador autenticado para que envíe una acción desde otro sitio."
                ),
                codeOrCommandExample = """
                cabeceras_requeridas = [
                    "Strict-Transport-Security",
                    "Content-Security-Policy",
                    "X-Frame-Options",
                    "X-Content-Type-Options"
                ]
                respuesta_web = {"Strict-Transport-Security": "max-age=31536000", "X-Frame-Options": "DENY"}
                faltantes = [h for h in cabeceras_requeridas if h not in respuesta_web]
                print("Cabeceras faltantes:", faltantes)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "cabeceras_requeridas = [...]" to "Define la línea base estándar OWASP de cabeceras de seguridad HTTP.",
                    "respuesta_web = {...}" to "Simula las cabeceras recibidas de un servidor real.",
                    "faltantes = [h for h ...]" to "Detecta qué protecciones debe agregar todavía el equipo de desarrollo."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Ataque Clickjacking en botón oculto sobre panel administrativo",
                    incidentScenario = "Un panel de router/web sin `X-Frame-Options` fue cargado dentro de un `<iframe>` transparente encima de un juego falso de 'Haz clic para ganar'.",
                    impact = "Al pulsar el botón del juego, la víctima en realidad hacía clic en 'Desactivar Firewall' dentro de su sesión abierta.",
                    defenseSteps = listOf(
                        "1. Envía `X-Frame-Options: DENY` o `Content-Security-Policy: frame-ancestors 'none'`.",
                        "2. Protege acciones críticas (cambiar clave, transferir) con tokens Anti-CSRF y `SameSite=Strict`.",
                        "3. Audita tus sitios con un checklist automatizado de cabeceras OWASP."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Audita las cabeceras de seguridad OWASP y calcula la cobertura
requeridas = [
    "Strict-Transport-Security",
    "Content-Security-Policy",
    "X-Frame-Options",
    "X-Content-Type-Options"
]

servidor = {
    "Strict-Transport-Security": "max-age=31536000",
    "Content-Security-Policy": "default-src 'self'",
    "X-Frame-Options": "DENY",
    "X-Content-Type-Options": "nosniff"
}

presentes = [h for h in requeridas if h in servidor]
print("Cobertura OWASP:", len(presentes), "/", len(requeridas))
print("Faltantes:", [h for h in requeridas if h not in servidor])
""",
                    objective = "Ejecuta el auditor de cabeceras OWASP en Python y verifica cobertura `4 / 4` sin cabeceras faltantes.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Cobertura OWASP: 4 / 4", "Faltantes: []"),
                        requiredInputFragment = "Content-Security-Policy",
                        successMessage = "¡Auditoría OWASP 4/4! Sabes comprobar las cabeceras web defensivas esenciales."
                    )
                ),
                simulatorShortcut = "Abrir Lab SQLi y XSS" to PracticeTarget.WEB_SEC_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué ataque previene directamente incluir `X-Frame-Options: DENY` en una aplicación web?",
                        options = listOf("Clickjacking (incrustar tu página en iframes invisibles)", "SQL Injection", "Fuerza bruta SSH"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Impide que otros sitios web carguen tus páginas dentro de un `<iframe/>`.",
                            "Incorrecto: SQLi se previene con consultas parametrizadas.",
                            "Incorrecto: SSH no usa cabeceras HTTP."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué instrucción da al navegador la cabecera `Strict-Transport-Security` (HSTS)?",
                        options = listOf(
                            "Conectarse siempre exclusivamente por HTTPS y rechazar degradaciones a HTTP sin cifrar",
                            "Desactivar las cookies `HttpOnly`",
                            "Abrir el puerto 8080"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: HSTS protege contra ataques SSL Stripping en redes Wi-Fi públicas.",
                            "Incorrecto: Nunca desactiva `HttpOnly`.",
                            "Incorrecto: No abre puertos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `Content-Security-Policy` define `default-src 'self'`, ¿qué bloquea el navegador?",
                        options = listOf(
                            "Scripts cargados desde dominios externos no autorizados o código inline inyectado",
                            "El acceso a tu propia página principal",
                            "El uso de HTTPS"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `'self'` permite recursos únicamente del propio origen oficial.",
                            "Incorrecto: Los archivos legítimos del propio dominio siguen cargando normalmente.",
                            "Incorrecto: No bloquea HTTPS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Para qué sirve un Token Anti-CSRF en formularios sensibles?",
                        options = listOf(
                            "Demostrar que el envío proviene realmente de la página legítima del usuario y no de un formulario oculto en otra web",
                            "Cifrar la contraseña del Wi-Fi",
                            "Limpiar los metadatos EXIF de una foto"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Un sitio externo no puede leer el token secreto por la política del mismo origen.",
                            "Incorrecto: No tiene relación con Wi-Fi.",
                            "Incorrecto: No procesa imágenes."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué protege la cabecera `X-Content-Type-Options: nosniff`?",
                        options = listOf(
                            "Impide que el navegador 'adivine' o ejecute un archivo de texto/imagen subido por un usuario como si fuera JavaScript",
                            "Bloquea `tcpdump` en el router",
                            "Cambia la máscara /24 a /16"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Obliga al navegador a respetar estrictamente el MIME Type declarado por el servidor.",
                            "Incorrecto: No afecta herramientas de red de capa 2/3.",
                            "Incorrecto: No altera subredes."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué es Clickjacking y CSRF con ejemplos simples y cómo se previenen."
            )
        )
    )
}
