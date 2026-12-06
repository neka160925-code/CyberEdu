package com.example.data.curriculum

import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.LabValidationRule
import com.example.model.LessonPractice
import com.example.model.LessonQuizQuestion
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.RealWorldCaseStudy

object BootcampModules3To4 {

    fun getModules(): List<CourseModule> = listOf(module3Audit(), module4Defense())

    private fun module3Audit(): CourseModule = CourseModule(
        id = "mod3",
        number = 3,
        title = "Auditoría Ética Simulada",
        subtitle = "Metodología, reconocimiento Nmap, análisis HTTP, cifrado WEP y riesgo IoT",
        category = ModuleCategory.AUDIT,
        lessons = listOf(
            CourseLesson(
                id = "m3_l1",
                moduleId = "mod3",
                order = 1,
                title = "1. Marco Legal, Alcance (Scope) y Metodología PTES",
                durationMinutes = 11,
                analogy = "Un auditor ético trabaja como un inspector de bomberos con orden firmada: inspecciona exclusivamente el edificio autorizado, documenta cada puerta bloqueada y entrega un plan para salvar vidas.",
                explanation = "El Hacking Ético se rige por autorización previa por escrito, alcance definido (Scope: qué IPs y horarios están permitidos) y divulgación responsable. La metodología estándar (PTES) sigue 5 fases: 1) Pre-interacción (definir alcance), 2) Reconocimiento, 3) Enumeración y Análisis de Vulnerabilidades, 4) Validación controlada sin causar daño y 5) Reporte con remediación. Escanear redes ajenas sin permiso es delito.",
                diagram = """
                [1. Alcance Escrito] -> [2. Reconocimiento] -> [3. Análisis Fallos] -> [4. Reporte Defensivo]
                     Scope: 192.168.1.0/24 (CasaLab_WiFi)   |   PROHIBIDO salir del rango permitido
                """.trimIndent(),
                keyTerms = listOf(
                    "Scope (Alcance)" to "Lista exacta de direcciones IP, dominios y pruebas autorizadas.",
                    "Reglas de Enfrentamiento" to "Acuerdo que prohíbe causar caída de servicio o robar datos reales.",
                    "Divulgación Responsable" to "Reportar el fallo al dueño para corregirlo antes de hacerlo público."
                ),
                codeOrCommandExample = "whoami\npwd\nls\ncat notas_auditoria.txt",
                lineByLineBreakdown = listOf(
                    "whoami" to "Confirma el usuario ético actual dentro del entorno aislado.",
                    "pwd" to "Muestra el directorio de trabajo del laboratorio.",
                    "ls" to "Lista los archivos de evidencias y notas del alcance autorizado.",
                    "cat notas_auditoria.txt" to "Lee el alcance aprobado antes de lanzar cualquier escaneo."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Importancia crítica de respetar el Scope en pruebas autorizadas",
                    incidentScenario = "Un técnico realizó pruebas de conectividad sobre una IP externa por error al teclear mal un octeto fuera de la subred del cliente.",
                    impact = "Generó alertas de intrusión en infraestructura ajena que no estaba en el contrato.",
                    defenseSteps = listOf(
                        "1. Lee y verifica dos veces el archivo de alcance (`cat notas_auditoria.txt`) antes de usar `nmap`.",
                        "2. Confirma que tu interfaz (`ifconfig`) está en la red de laboratorio correcta.",
                        "3. Documenta cada comando ejecutado con fecha y resultado."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "cat notas_auditoria.txt",
                    objective = "Verifica tu entorno y lee el documento de alcance autorizado ejecutando 'cat notas_auditoria.txt' en la Terminal.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Objetivo autorizado", "192.168.1.0/24"),
                        requiredInputFragment = "notas_auditoria.txt",
                        successMessage = "¡Alcance verificado! Siempre confirmas el Scope antes de auditar."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué elemento distingue de manera absoluta a un auditor ético de un atacante malicioso?",
                        options = listOf(
                            "Contar con autorización explícita del propietario dentro de un alcance definido",
                            "Usar Linux en modo oscuro",
                            "Trabajar desde una cafetería pública"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La autorización documentada y el respeto del Scope definen el marco ético y legal.",
                            "Incorrecto: El sistema operativo o tema visual no otorgan permiso legal.",
                            "Incorrecto: Las redes públicas no dan autorización para auditar terceros."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En las Reglas de Enfrentamiento (RoE), ¿qué significa respetar el `Scope`?",
                        options = listOf(
                            "Probar únicamente las IPs y sistemas explícitamente autorizados",
                            "Escanear todo Internet para comparar resultados",
                            "Cambiar las contraseñas de otros vecinos"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Nunca debes salir de los rangos aprobados en el documento de alcance.",
                            "Incorrecto: Escanear fuera del alcance viola las reglas y puede ser ilegal.",
                            "Incorrecto: Modificar sistemas ajenos sin permiso es intrusión."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si encuentras una vulnerabilidad crítica durante una auditoría autorizada, ¿qué corresponde hacer según la ética profesional?",
                        options = listOf(
                            "Publicarla en redes sociales inmediatamente con instrucciones de ataque",
                            "Documentar la evidencia mínima necesaria y entregar la solución defensiva al dueño",
                            "Copiar las bases de datos de los usuarios a tu USB"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Publicarla sin dar tiempo a parchar expone a los usuarios a ataques reales.",
                            "Correcto: La divulgación responsable prioriza proteger y remediar el fallo.",
                            "Incorrecto: Exfiltrar datos privados viola la confidencialidad y la ética."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué en CyberLab AI auditamos `CasaLab_WiFi (192.168.1.0/24)`?",
                        options = listOf(
                            "Porque es un entorno simulado controlado donde practicar sin afectar redes reales",
                            "Porque no existen contraseñas reales en ese rango",
                            "Porque bloquea el acceso al Mentor IA"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los laboratorios virtuales permiten experimentar fallos y defensas sin riesgo legal ni técnico.",
                            "Incorrecto: El rango 192.168.1.0/24 sí se usa en casas reales, por eso aquí está aislado y simulado.",
                            "Incorrecto: El Mentor IA funciona independientemente."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál debe ser siempre la última fase de una auditoría ética?",
                        options = listOf(
                            "Dejar una puerta trasera oculta por si acaso",
                            "Entregar un reporte claro con riesgos y pasos concretos de remediación (Hardening)",
                            "Borrar todos los registros del servidor"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Dejar backdoors es ilegal y peligroso.",
                            "Correcto: El objetivo final es que el propietario pueda cerrar cada vulnerabilidad.",
                            "Incorrecto: Borrar logs corresponde a ocultamiento de ataques, no auditoría."
                        )
                    )
                ),
                mentorPrompt = "Explícame las 5 fases de una auditoría ética profesional (PTES) aplicadas a revisar la seguridad de una red doméstica."
            ),
            CourseLesson(
                id = "m3_l2",
                moduleId = "mod3",
                order = 2,
                title = "2. Descubrimiento de Red y Huella de Intrusos con Nmap",
                durationMinutes = 13,
                analogy = "Hacer `nmap 192.168.1.0/24` es como pasar lista en una clase a oscuras encendiendo una linterna sobre cada pupitre: sabes exactamente quién respondió, qué marca trae y qué ventanas dejó abiertas.",
                explanation = "El reconocimiento activo en LAN combina descubrimiento de hosts (Host Discovery) con sondeo de puertos comunes. Cada equipo devuelve su IP, dirección MAC y fabricante. Al cruzar el inventario esperado de la casa (Router, Laptop, Teléfono, TV, Cámara) contra el resultado de `nmap`, resaltan anomalías como MACs desconocidas o puertos atípicos (ej. puerto 4444 en `192.168.1.88`).",
                diagram = """
                nmap 192.168.1.0/24:
                 .10  Laptop-Estudiante  [22/SSH]              -> Esperado
                 .15  Pixel-Ana          [Sin puertos]         -> Esperado
                 .45  Camara-Pasillo     [23/Telnet, 554/RTSP] -> Riesgo IoT
                 .88  Dispositivo-Desc.  [4444/listener]       -> ¡INTRUSO!
                 .254 CasaLab-Gateway    [53, 80, 8080]        -> Auditar panel
                """.trimIndent(),
                keyTerms = listOf(
                    "Inventario de Activos" to "Lista de equipos legítimos que conoces y autorizas en tu red.",
                    "Host Discovery" to "Fase que identifica qué direcciones IP dentro de /24 están activas.",
                    "Puerto 4444" to "Puerto clásico no estándar asociado a listeners de prueba o conexiones sospechosas."
                ),
                codeOrCommandExample = "nmap 192.168.1.0/24\nnmap -sV 192.168.1.88",
                lineByLineBreakdown = listOf(
                    "nmap 192.168.1.0/24" to "Barre toda la subred de 254 hosts para descubrir dispositivos activos.",
                    "nmap -sV 192.168.1.88" to "Profundiza específicamente sobre la IP sospechosa para confirmar el puerto 4444."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Dispositivo oculto conectado por contraseña Wi-Fi compartida",
                    incidentScenario = "Tras compartir la clave Wi-Fi de casa en una reunión, alguien conectó un adaptador sin identificar que quedó realizando escaneos internos.",
                    impact = "Consumo de ancho de banda y exposición de carpetas y cámaras locales.",
                    defenseSteps = listOf(
                        "1. Ejecuta `nmap 192.168.1.0/24` para obtener el censo completo de hosts activos.",
                        "2. Identifica cualquier host fuera de tu inventario y revisa sus puertos (`nmap -sV`).",
                        "3. Bloquea la IP/MAC en el Módem Virtual y rota la contraseña Wi-Fi."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "nmap 192.168.1.0/24",
                    objective = "Ejecuta 'nmap 192.168.1.0/24' para completar el descubrimiento de red y localizar la alerta del equipo 192.168.1.88.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("192.168.1.88", "4444/unknown-listener"),
                        requiredInputFragment = "nmap",
                        successMessage = "¡Escaneo completo! Descubriste los hosts activos y localizaste el puerto 4444 en .88."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "Al ejecutar `nmap 192.168.1.0/24`, ¿por qué el equipo `192.168.1.88` dispara una alerta prioritaria?",
                        options = listOf(
                            "No pertenece al inventario conocido y tiene abierto el puerto sospechoso 4444",
                            "Porque usa la IP 192.168.1.88 que termina en número par",
                            "Porque su nombre incluye el fabricante Google LLC"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Una MAC anómala sumada a un listener en el puerto 4444 requiere investigación y bloqueo.",
                            "Incorrecto: Las IPs pares o impares son igualmente válidas en DHCP.",
                            "Incorrecto: El dispositivo .88 muestra 'Adaptador Genérico (MAC aleatoria)', no Google LLC."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es el beneficio de comparar un escaneo `nmap` contra un inventario previo de tu hogar?",
                        options = listOf(
                            "Permite detectar en segundos cualquier dispositivo nuevo no reconocido",
                            "Aumenta la señal Wi-Fi en paredes de concreto",
                            "Evita tener que usar contraseñas en el correo"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Sin conocer tus propios dispositivos, es imposible distinguir un intruso de tu televisor.",
                            "Incorrecto: Un escaneo de software no altera la potencia física RF.",
                            "Incorrecto: No sustituye la autenticación de tus cuentas."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si necesitas inspeccionar únicamente un equipo puntual (192.168.1.88) tras el barrido general, ¿qué comando ejecutas?",
                        options = listOf("nmap -sV 192.168.1.88", "clear", "ping 127.0.0.1"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Apuntar con `-sV` a la IP específica devuelve la tabla detallada de puertos y servicios.",
                            "Incorrecto: `clear` solo limpia la consola.",
                            "Incorrecto: `127.0.0.1` prueba únicamente tu propia máquina local."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué efecto tiene bloquear `192.168.1.88` en el panel del router sobre los futuros escaneos `nmap` o `ping`?",
                        options = listOf(
                            "Aparece como bloqueado/inaccesible y el firewall corta su conectividad",
                            "Su puerto 4444 cambia a 443",
                            "Cambia su IP automáticamente a 192.168.1.254"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Al bloquearlo en el router, pierde acceso a la red y ya no responde.",
                            "Incorrecto: El bloqueo impide su tráfico, no reconfigura el servicio interno.",
                            "Incorrecto: El Gateway .254 es único y reservado al router."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué `nmap 192.168.1.0/24` escanea hasta 254 direcciones útiles en lugar de solo una?",
                        options = listOf(
                            "Porque `/24` indica todo el bloque completo de la red local doméstica",
                            "Porque `nmap` ignora las máscaras de subred",
                            "Porque /24 significa 24 horas"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La notación CIDR `/24` especifica el rango completo de 192.168.1.1 a 192.168.1.254.",
                            "Incorrecto: Precisamente `/24` es la máscara que guía el rango de nmap.",
                            "Incorrecto: `/24` es longitud en bits del prefijo de red."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo interpretar paso a paso la salida de `nmap 192.168.1.0/24` para priorizar qué dispositivo revisar primero."
            ),
            CourseLesson(
                id = "m3_l3",
                moduleId = "mod3",
                order = 3,
                title = "3. Auditoría HTTP del Router, Credenciales Default y WAN 8080",
                durationMinutes = 12,
                analogy = "Consultar el panel del router con `curl` es como leer el cartel de la puerta trasera del banco: ves de un vistazo si dejaron la llave `admin/admin` puesta y si esa puerta da directamente a la calle (Internet/WAN).",
                explanation = "Muchos routers domésticos llegan de fábrica con credenciales universales (`admin/admin`, `1234`, `user/user`) y servicios HTTP en puerto 80 (LAN) y 8080 (gestión remota WAN). Cuando `WAN Admin` está encendido, buscadores globales de dispositivos expuestos (como Shodan) indexan la IP pública del hogar en horas. Usar `curl 192.168.1.254` permite inspeccionar cabeceras y detectar configuraciones inseguras antes de iniciar sesión.",
                diagram = """
                Internet (WAN) ---> [:8080 ABIERTO] ---> [Panel Módem 192.168.1.254]
                                                           ├── Login: admin / admin  [CRÍTICO]
                                                           ├── HTTP :80 (sin HTTPS)  [RIESGO]
                                                           └── X-WPS: ACTIVADO       [RIESGO]
                """.trimIndent(),
                keyTerms = listOf(
                    "Credenciales Default" to "Usuario y clave idénticos en millones de routers del mismo fabricante.",
                    "Cabeceras HTTP (X-*)" to "Metadatos que devuelve el servidor web del router al consultarlo.",
                    "Gestión Remota WAN" to "Exposición del panel administrativo hacia Internet en lugar de solo LAN."
                ),
                codeOrCommandExample = "curl 192.168.1.254",
                lineByLineBreakdown = listOf(
                    "curl 192.168.1.254" to "Realiza una petición HTTP GET al panel del módem mostrando código 200 OK y cabeceras de estado."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Toma masiva de routers SOHO por administración remota en puerto 8080",
                    incidentScenario = "Un modelo popular de router traía activado por defecto el acceso remoto en el puerto 8080 junto a `admin/admin`.",
                    impact = "Bots en Internet entraron desde el exterior y modificaron el DNS de miles de hogares sin que los dueños tocaran ningún enlace.",
                    defenseSteps = listOf(
                        "1. Verifica con `curl 192.168.1.254` el estado de credenciales, WPS y puerto WAN.",
                        "2. Entra al Lab Módem y sustituye `admin/admin` por una clave de 12+ caracteres.",
                        "3. Apaga inmediatamente la Administración Remota WAN."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "curl 192.168.1.254",
                    objective = "Ejecuta 'curl 192.168.1.254' para auditar las cabeceras HTTP del módem virtual y detectar los avisos críticos del panel.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("HTTP/1.1 200 OK", "CyberGate-WebAdmin"),
                        requiredInputFragment = "curl",
                        successMessage = "¡Auditoría HTTP completada! Leíste las cabeceras y advertencias del panel del módem."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué las credenciales de fábrica `admin/admin` siguen siendo una de las fallas #1 en redes domésticas?",
                        options = listOf(
                            "Porque son públicas en manuales y listas automatizadas de ataque",
                            "Porque el router las cambia solo cada semana",
                            "Porque impiden usar cables Ethernet"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los atacantes prueban bases de datos enteras de claves de fábrica en milisegundos.",
                            "Incorrecto: Permanecen iguales hasta que el dueño las cambia.",
                            "Incorrecto: No afectan a los puertos Ethernet físicos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué peligro introduce dejar la Administración Remota WAN abierta en el puerto 8080?",
                        options = listOf(
                            "Permite que cualquier bot en Internet intente ingresar al panel de tu router",
                            "Acelera el consumo de electricidad",
                            "Desactiva el teclado de tu laptop"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Expone la pantalla de login de tu módem fuera de tu red local.",
                            "Incorrecto: El impacto es de seguridad lógica, no consumo eléctrico.",
                            "Incorrecto: No afecta hardware periférico local."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Al ejecutar `curl 192.168.1.254`, ¿qué indica ver `HTTP/1.1 200 OK`?",
                        options = listOf(
                            "Que el servidor web del panel administrativo respondió correctamente y está accesible",
                            "Que tu conexión está cifrada con WPA3",
                            "Que el firewall bloqueó la petición"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El código HTTP 200 confirma respuesta positiva del panel web del router.",
                            "Incorrecto: 200 OK es un código de estado HTTP, no Wi-Fi.",
                            "Incorrecto: Si estuviera bloqueado habría timeout o error de conexión."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si necesitas configurar el módem cuando estás fuera de casa en un caso excepcional, ¿cuál es la alternativa segura a abrir el puerto 8080?",
                        options = listOf(
                            "Usar una VPN cifrada hacia tu red local y mantener el panel cerrado a la WAN",
                            "Poner la contraseña '1234'",
                            "Activar Telnet"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Una VPN autentica criptográficamente tu equipo antes de darte acceso LAN interno.",
                            "Incorrecto: Debilitaría aún más la autenticación.",
                            "Incorrecto: Telnet expone texto plano."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué diferencia hay entre acceder al panel por `http://192.168.1.254` (80) vs `https://192.168.1.254` (443)?",
                        options = listOf(
                            "Con HTTPS tu nueva contraseña de admin viaja cifrada dentro de la red Wi-Fi",
                            "Con HTTP carga páginas externas más rápido",
                            "No existe diferencia de seguridad en casa"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Evita que otro dispositivo comprometido en la LAN capture la contraseña en claro.",
                            "Incorrecto: Solo cambia el cifrado entre tu navegador y el router.",
                            "Incorrecto: En una LAN compartida (ej. con IoT vulnerable), HTTPS local protege tu clave."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué información busca un auditor ético al hacer `curl` contra el panel web de un módem."
            ),
            CourseLesson(
                id = "m3_l4",
                moduleId = "mod3",
                order = 4,
                title = "4. Debilidades Inalámbricas: Por qué WEP, TKIP y WPS fallan",
                durationMinutes = 13,
                analogy = "WEP es un candado de juguete que se abre contando clics; WPS es un teclado numérico que te avisa si acertaste los primeros 4 dígitos de 8, reduciendo millones de intentos a unos pocos miles.",
                explanation = "El antiguo protocolo WEP (1997) usa cifrado de flujo RC4 con vectores de inicialización (IV) de solo 24 bits: tras capturar unos miles de paquetes se repiten los IVs y se recupera la clave matemáticamente. WPA-TKIP heredó parches temporales débiles. Por su parte, WPS (Wi-Fi Protected Setup) utiliza un PIN de 8 dígitos donde el último dígito es de comprobación (checksum) y el protocolo valida los primeros 4 dígitos y los siguientes 3 por separado, reduciendo 100 millones de combinaciones a solo ~11,000 intentos (ataque Reaver/Pixie Dust).",
                diagram = """
                WPS PIN de 8 dígitos: [ D1 D2 D3 D4 ] - [ D5 D6 D7 ] - [Checksum]
                                        10,000 comb.     1,000 comb.
                Sin dividir: 100,000,000 intentos  |  Con fallo WPS: ~11,000 intentos (Minutos)
                """.trimIndent(),
                keyTerms = listOf(
                    "Vector IV de 24 bits (WEP)" to "Espacio tan pequeño que fuerza colisiones frecuentes y rompe la clave RC4.",
                    "Split-PIN en WPS" to "Fallo de diseño que valida la primera y segunda mitad del PIN por separado.",
                    "Pixie Dust Attack" to "Explota generadores de números aleatorios débiles en chips WPS antiguos."
                ),
                codeOrCommandExample = "cat router_config.cfg\ncurl 192.168.1.254",
                lineByLineBreakdown = listOf(
                    "cat router_config.cfg" to "Inspecciona en texto la configuración actual de `encryption=` y `wps=` del router.",
                    "curl 192.168.1.254" to "Confirma desde cabeceras HTTP si el módem sigue anunciando WEP y WPS activo."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Auditoría vecinal revela red corporativa usando WPS activo sobre WPA2",
                    incidentScenario = "Una empresa pequeña puso una contraseña WPA2 fuerte de 20 letras, pero olvidó apagar WPS en el router de recepción.",
                    impact = "Un atacante pudo deducir la clave real mediante fuerza bruta rápida contra el PIN WPS de 8 dígitos.",
                    defenseSteps = listOf(
                        "1. Revisa la configuración actual con `cat router_config.cfg`.",
                        "2. Migra cualquier red WEP o WPA2-TKIP a WPA2-AES o WPA3-SAE.",
                        "3. Desactiva completamente WPS (PIN y botón físico) en el panel 192.168.1.254."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "cat router_config.cfg",
                    objective = "Ejecuta 'cat router_config.cfg' en la Terminal para auditar los parámetros de cifrado Wi-Fi y el estado de WPS.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("encryption=", "wps="),
                        requiredInputFragment = "router_config.cfg",
                        successMessage = "¡Configuración auditada! Ya sabes comprobar rápidamente el cifrado y WPS."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué el PIN de 8 dígitos de WPS puede descifrarse en ~11,000 intentos en lugar de 100 millones?",
                        options = listOf(
                            "Porque el último dígito es checksum y el router valida las dos mitades del PIN por separado",
                            "Porque todos los routers usan el PIN 00000000",
                            "Porque WPS solo acepta letras A-F"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Dividir 7 dígitos efectivos en grupos de 4 (10^4) + 3 (10^3) colapsa la complejidad a 11,000.",
                            "Incorrecto: Aunque algunos tengan PIN fijo, el fallo matemático existe con cualquier PIN.",
                            "Incorrecto: El PIN WPS es puramente numérico."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es la debilidad fundamental de WEP que lo hace inseguro incluso con claves largas?",
                        options = listOf(
                            "Su vector de inicialización (IV) de 24 bits se repite muy rápido permitiendo recuperar la clave RC4",
                            "No funciona en frecuencias de 2.4 GHz",
                            "Requiere cuenta de correo"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Las colisiones de IV en RC4 rompen la confidencialidad con apenas minutos de tráfico.",
                            "Incorrecto: WEP operaba precisamente en 2.4 GHz.",
                            "Incorrecto: WEP no usa cuentas de correo."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si tienes una contraseña WPA2 de 18 caracteres aleatorios pero dejas `WPS = ACTIVADO`, ¿tu Wi-Fi está protegido contra el fallo de PIN?",
                        options = listOf(
                            "Sí, la clave larga anula WPS",
                            "No, porque al acertar el PIN WPS el router entrega la contraseña real automáticamente",
                            "Sí, mientras uses el protocolo DHCP"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: WPS es una puerta paralela independiente de la longitud de la passphrase.",
                            "Correcto: El flujo WPS devuelve la clave precompartida al cliente una vez validado el PIN.",
                            "Incorrecto: DHCP solo reparte direcciones IP."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Entre WPA2-TKIP y WPA2-AES (CCMP), ¿cuál debe elegirse hoy?",
                        options = listOf("WPA2-TKIP", "WPA2-AES (CCMP) o WPA3-SAE", "WEP 128-bit"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: TKIP está obsoleto y degrada velocidad y seguridad.",
                            "Correcto: AES-CCMP (o WPA3-SAE) es el estándar criptográfico robusto.",
                            "Incorrecto: WEP es completamente inseguro."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué ventaja clave añade WPA3-SAE frente a WPA2-Personal tradicional?",
                        options = listOf(
                            "Protección contra ataques de diccionario offline gracias al intercambio Dragonfly (SAE)",
                            "Elimina la necesidad de usar contraseñas",
                            "Desactiva el Firewall SPI"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: En WPA3 capturar el handshake ya no permite probar millones de contraseñas sin conexión.",
                            "Incorrecto: WPA3-Personal sigue utilizando contraseña.",
                            "Incorrecto: No guarda relación con desactivar firewalls."
                        )
                    )
                ),
                mentorPrompt = "Explícame con números sencillos por qué el fallo de dos mitades en el PIN de WPS reduce tanto la seguridad del Wi-Fi."
            ),
            CourseLesson(
                id = "m3_l5",
                moduleId = "mod3",
                order = 5,
                title = "5. Auditoría de Logs y Detección de Fuerza Bruta en Router",
                durationMinutes = 12,
                analogy = "El archivo `auth.log` es la cámara grabando cada toque en la puerta del módem. Usar `grep` es avanzar la cinta directo al momento en que alguien probó llaves falsas una y otra vez.",
                explanation = "Ninguna auditoría está completa sin revisar los registros del sistema (`auth.log`). Los intentos de acceso legítimos muestran `Accepted` desde IPs conocidas (`192.168.1.10`, `192.168.1.15`). En cambio, un atacante ejecutando un diccionario de contraseñas deja ráfagas continuas de `FAIL login` en pocos segundos desde la misma IP origen (`192.168.1.88`). En Linux, `cat` y `grep` permiten filtrar esa evidencia al instante.",
                diagram = """
                auth.log:
                  10:01:02  192.168.1.10  Accepted   (Normal)
                  10:02:11  192.168.1.88  FAIL admin \
                  10:02:13  192.168.1.88  FAIL root   |-- RÁFAGA FUERZA BRUTA
                  10:02:15  192.168.1.88  FAIL admin /
                """.trimIndent(),
                keyTerms = listOf(
                    "auth.log" to "Bitácora de autenticación donde Linux/routers registran éxitos y fallos.",
                    "grep <patrón>" to "Filtro de texto ultrarrápido para extraer solo las líneas con 'FAIL'.",
                    "IOC (Indicador de Compromiso)" to "Evidencia observable (IP, MAC, patrón) que señala actividad maliciosa."
                ),
                codeOrCommandExample = "cat auth.log\ngrep FAIL auth.log",
                lineByLineBreakdown = listOf(
                    "cat auth.log" to "Muestra todo el contenido cronológico del registro de accesos.",
                    "grep FAIL auth.log" to "Aísla únicamente las líneas con intentos de inicio de sesión fallidos."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Detección temprana de ataque de fuerza bruta interno antes de éxito",
                    incidentScenario = "Un dispositivo comprometido dentro de la red comenzó a probar usuarios `admin` y `root` contra el panel HTTP local cada 2 segundos.",
                    impact = "Si la contraseña hubiera sido débil habría caído en minutos; al monitorear `auth.log`, el administrador bloqueó la IP a tiempo.",
                    defenseSteps = listOf(
                        "1. Revisa registros con `cat auth.log` y `grep FAIL auth.log`.",
                        "2. Identifica qué IP genera múltiples errores seguidos (`192.168.1.88`).",
                        "3. Bloquea al equipo en el Lab Módem y rota credenciales afectadas."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "grep FAIL auth.log",
                    objective = "Ejecuta 'grep FAIL auth.log' en la Terminal para aislar las líneas de fuerza bruta y confirmar la IP atacante.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("FAIL login", "192.168.1.88"),
                        requiredInputFragment = "grep",
                        successMessage = "¡Evidencia extraída! Aislaste el ataque de fuerza bruta desde 192.168.1.88."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué hace exactamente el comando `grep FAIL auth.log` en Linux?",
                        options = listOf(
                            "Imprime únicamente las líneas de `auth.log` que contienen la palabra 'FAIL'",
                            "Borra todos los usuarios del archivo",
                            "Reinicia el demonio SSH"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `grep` busca líneas que coincidan con el patrón especificado en el archivo.",
                            "Incorrecto: `grep` es una herramienta de lectura y filtrado, no modifica el archivo.",
                            "Incorrecto: No interactúa con servicios del sistema."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Al analizar `auth.log`, ves 3 intentos `FAIL` en 4 segundos contra `admin` y `root` desde `.88`. ¿Qué patrón representa?",
                        options = listOf(
                            "Un intento automatizado de fuerza bruta / diccionario",
                            "Una copia de seguridad automática de Android",
                            "Sincronización normal del reloj NTP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Cambiar de usuario rápidamente (`admin` -> `root`) en intervalos de 2 segundos es típico de un script.",
                            "Incorrecto: Las copias de respaldo no prueban credenciales `root` fallidas en HTTP.",
                            "Incorrecto: NTP usa puerto 123 UDP sin logins HTTP."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué conviene conservar los logs (`auth.log`) intactos en vez de borrarlos tras detectar un intruso?",
                        options = listOf(
                            "Porque sirven como evidencia forense para saber qué cuentas intentó vulnerar y desde cuándo",
                            "Porque ocupan espacio necesario para acelerar la RAM",
                            "Porque el Wi-Fi se desconecta si se borran"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los registros permiten reconstruir la línea temporal del incidente.",
                            "Incorrecto: Los archivos en disco no aceleran la RAM.",
                            "Incorrecto: El enlace Wi-Fi no depende de `auth.log`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál de las siguientes líneas de `auth.log` indica un acceso legítimo esperado?",
                        options = listOf(
                            "Accepted key for estudiante from 192.168.1.10",
                            "FAIL login root from 192.168.1.88",
                            "FAIL login admin from 192.168.1.88"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Autenticación por llave aceptada (`Accepted key`) desde la laptop conocida `.10`.",
                            "Incorrecto: Es un fallo hacia el usuario privilegiado `root` desde el intruso `.88`.",
                            "Incorrecto: Es un fallo contra `admin` desde `.88`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué medida técnica detiene los intentos repetidos de acceso en un panel o SSH?",
                        options = listOf(
                            "Limitación de tasa (Rate Limiting / Fail2Ban) + bloqueo de la IP atacante + contraseñas robustas",
                            "Poner el mismo usuario `admin` como contraseña",
                            "Dejar el Firewall en política ACCEPT"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Bloquear tras varios fallos seguidos inutiliza los diccionarios automatizados.",
                            "Incorrecto: Facilita que el primer intento tenga éxito.",
                            "Incorrecto: Aceptar todo tráfico no frena los intentos."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo funciona una herramienta como Fail2Ban leyendo `auth.log` para bloquear automáticamente ataques de fuerza bruta."
            )
        )
    )

    private fun module4Defense(): CourseModule = CourseModule(
        id = "mod4",
        number = 4,
        title = "Protección y Defensa (Hardening)",
        subtitle = "Cierre WAN, WPA3-SAE, Firewall SPI, segmentación IoT y mantenimiento",
        category = ModuleCategory.DEFENSE,
        lessons = listOf(
            CourseLesson(
                id = "m4_l1",
                moduleId = "mod4",
                order = 1,
                title = "1. Hardening del Panel Administrativo y Cierre WAN",
                durationMinutes = 11,
                analogy = "El panel `192.168.1.254` es el cuarto de llaves maestras. Blindarlo significa cambiar la cerradura universal de fábrica por una única de alta seguridad y tapiar la ventana que daba a la calle (puerto WAN 8080).",
                explanation = "El principio de Defensa en Profundidad comienza asegurando el plano de gestión (Management Plane) del módem. Esto exige: 1) sustituir `admin/admin` por una frase secreta >= 12 caracteres con mayúsculas, minúsculas, números y símbolos; 2) deshabilitar la administración remota por interfaz WAN para restringir el acceso únicamente a la LAN cableada/Wi-Fi local; y 3) usar HTTPS local cuando esté soportado.",
                diagram = """
                ANTES:  [Internet] --> [:8080 WAN OPEN] --> [admin/admin]  [VULNERABLE]
                DESPUÉS:[Internet] --X [:8080 DROP]
                        [LAN Casa] --> [HTTPS :443] --> [C4s4Lab_Segura2026!] [BLINDADO]
                """.trimIndent(),
                keyTerms = listOf(
                    "Plano de Gestión" to "Interfaz web/SSH destinada a configurar el router; debe estar aislada.",
                    "Política Deny-WAN" to "Regla que descarta todo intento de entrar al panel desde Internet.",
                    "Rotación de Claves" to "Sustituir credenciales predeterminadas antes de conectar el equipo a la red."
                ),
                codeOrCommandExample = "iptables -L\ncurl 192.168.1.254",
                lineByLineBreakdown = listOf(
                    "iptables -L" to "Muestra las reglas activas del firewall para comprobar si el puerto 8080 WAN está cerrado (DROP) o abierto (ACCEPT).",
                    "curl 192.168.1.254" to "Valida si el panel sigue reportando clave `admin/admin` o WAN remota habilitada."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Secuestro de router doméstico resuelto mediante cierre de plano de gestión",
                    incidentScenario = "Una familia notaba anuncios inyectados en todas sus páginas web aunque cambiaban de teléfono o laptop.",
                    impact = "Alguien externo entraba por el puerto 8080 con la clave del ISP escrita en la etiqueta del módem.",
                    defenseSteps = listOf(
                        "1. Cambia la contraseña administrativa en Lab Módem (192.168.1.254) por una frase única de 12+ caracteres.",
                        "2. Desactiva 'Administración Remota WAN' en el Lab Módem.",
                        "3. Verifica con `iptables -L` y `curl 192.168.1.254` que WAN Admin aparezca desactivada."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "iptables -L",
                    objective = "Ejecuta 'iptables -L' en la Terminal para revisar la regla del puerto 8080 y la política de entrada del firewall simulado.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Chain INPUT", "dpt:8080"),
                        requiredInputFragment = "iptables",
                        successMessage = "¡Reglas verificadas! Ahora puedes validar en Terminal si WAN 8080 está DROP o ACCEPT."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué consigues técnicamente al desactivar la Administración Remota WAN en tu router?",
                        options = listOf(
                            "El firewall descarta conexiones externas hacia el panel web (puerto 8080), dejándolo accesible solo desde casa",
                            "Bloqueas todas las páginas web con HTTPS",
                            "Apagas las antenas Wi-Fi"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Solo dispositivos dentro de tu subred LAN podrán alcanzar la interfaz de administración.",
                            "Incorrecto: El tráfico saliente hacia sitios HTTPS continúa funcionando normal.",
                            "Incorrecto: No desactiva el Wi-Fi local."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es el error más común al cambiar la contraseña del router?",
                        options = listOf(
                            "Usar la misma contraseña del Wi-Fi o variantes obvias como `admin2026`",
                            "Usar 14 caracteres combinando mayúsculas, minúsculas, números y símbolos",
                            "Guardarla en un gestor de contraseñas confiable"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La clave de administración debe ser única y distinta a la clave Wi-Fi que compartes con visitas.",
                            "Incorrecto: Esa es precisamente una excelente práctica de hardening.",
                            "Incorrecto: Usar un gestor seguro es recomendable."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `iptables -L` muestra `DROP tcp dpt:8080 /* WAN Admin cerrada */`, ¿qué hará el módem ante un escaneo desde Internet al puerto 8080?",
                        options = listOf(
                            "Descartará silenciosamente el paquete sin entregar acceso al panel",
                            "Mostrará la pantalla de inicio de sesión",
                            "Reiniciará la computadora cliente"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La acción `DROP` descarta los paquetes entrantes que coinciden con el puerto destino 8080.",
                            "Incorrecto: Eso ocurría solo cuando la regla era `ACCEPT`.",
                            "Incorrecto: Un firewall de router filtra tráfico de red, no reinicia PCs."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué la clave de administrador del router debe ser diferente a la clave de tu red Wi-Fi?",
                        options = listOf(
                            "Para que un invitado con acceso al Wi-Fi no pueda entrar al panel `192.168.1.254` y cambiar tu configuración",
                            "Porque el router no permite letras repetidas",
                            "Porque el Wi-Fi usa solo números"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Separar privilegios impide que cualquier usuario del Wi-Fi administre el módem.",
                            "Incorrecto: Técnicamente el router no lo impide, pero es mala práctica de seguridad.",
                            "Incorrecto: Las claves WPA2/WPA3 aceptan cualquier carácter ASCII."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué comando te confirma al instante desde la Terminal si la clave admin ya fue cambiada respecto a `admin/admin`?",
                        options = listOf("curl 192.168.1.254", "pwd", "whoami"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `curl 192.168.1.254` muestra el estado de credenciales por defecto y gestión WAN en las cabeceras.",
                            "Incorrecto: `pwd` imprime la ruta de tu carpeta actual.",
                            "Incorrecto: `whoami` muestra tu nombre de usuario en consola."
                        )
                    )
                ),
                mentorPrompt = "Explícame por qué separar la contraseña del Wi-Fi de la contraseña de administración `192.168.1.254` es fundamental en defensa."
            ),
            CourseLesson(
                id = "m4_l2",
                moduleId = "mod4",
                order = 2,
                title = "2. Cifrado Wi-Fi Moderno: WPA2-AES, WPA3-SAE y Desactivar WPS",
                durationMinutes = 12,
                analogy = "Actualizar a WPA3-SAE es pasar de gritar una palabra clave cifrada frente a desconocidos a negociar una clave efímera privada en persona (Dragonfly) donde escuchar la conversación no sirve para adivinar tu contraseña.",
                explanation = "El estándar definitivo actual es WPA3-Personal usando SAE (Simultaneous Authentication of Equals), que neutraliza ataques offline sobre capturas de 4-way handshake y ofrece Forward Secrecy (si la clave se filtra en el futuro, el tráfico pasado capturado sigue indescifrable). Cuando existan dispositivos más antiguos incompatibles con WPA3, usa WPA2-Personal exclusivamente con AES-CCMP y desactiva por completo WPS.",
                diagram = """
                WPA2 (4-way Handshake): Capturable -> Ataque de diccionario offline posible con GPU
                WPA3 (SAE Dragonfly):   Intercambio activo -> Imposible probar claves offline
                WPS (PIN 8 dígitos):    [DESACTIVAR SIEMPRE] -> Elimina atajo de fuerza bruta
                """.trimIndent(),
                keyTerms = listOf(
                    "WPA3-SAE" to "Protocolo Dragonfly que impide crackeo offline de contraseñas Wi-Fi.",
                    "AES-CCMP" to "Cifrado simétrico estándar de alta seguridad obligatorio en WPA2/WPA3.",
                    "Forward Secrecy" to "Propiedad que impide descifrar sesiones pasadas incluso si se conoce la clave después."
                ),
                codeOrCommandExample = """
                # Script Python de validación de política inalámbrica
                modo = "WPA3_SAE"
                wps_activo = False
                if modo in {"WPA2_AES", "WPA3_SAE"} and not wps_activo:
                    print("[CUMPLE] Política Wi-Fi segura:", modo)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "modo = \"WPA3_SAE\"" to "Define el protocolo configurado en la interfaz inalámbrica.",
                    "wps_activo = False" to "Confirma que el módulo de emparejamiento por PIN está apagado.",
                    "if modo in {...} and not wps_activo:" to "Verifica simultáneamente cifrado fuerte y ausencia de WPS."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Crackeo offline de diccionario sobre captura WPA2 débil",
                    incidentScenario = "Un atacante capturó el handshake de 4 vías desde la calle sin conectarse y probó millones de contraseñas comunes con una tarjeta gráfica.",
                    impact = "Al usar una palabra corta de diccionario en WPA2, recuperó acceso a la red en horas.",
                    defenseSteps = listOf(
                        "1. Activa WPA3-SAE (o WPA2-AES si tienes equipos antiguos) en Lab Módem.",
                        "2. Desactiva WPS por completo.",
                        "3. Utiliza una frase secreta de 14+ caracteres única."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Verifica la política Wi-Fi segura evaluando dos perfiles de módem
perfiles = [
    {"nombre": "Módem Fábrica", "modo": "WEP", "wps": True},
    {"nombre": "Módem Blindado", "modo": "WPA3_SAE", "wps": False}
]

for p in perfiles:
    es_seguro = p["modo"] in {"WPA2_AES", "WPA3_SAE"} and not p["wps"]
    estado = "APROBADO" if es_seguro else "RECHAZADO"
    print(p["nombre"], "->", estado)
""",
                    objective = "Ejecuta el validador de política Wi-Fi en Python para aprobar únicamente al perfil con WPA2_AES/WPA3_SAE y WPS desactivado.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Módem Fábrica -> RECHAZADO", "Módem Blindado -> APROBADO"),
                        requiredInputFragment = "WPA3_SAE",
                        successMessage = "¡Política validada! Has automatizado la verificación de cifrado Wi-Fi seguro."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué ataque específico neutraliza WPA3-SAE en comparación con WPA2-PSK?",
                        options = listOf(
                            "El ataque de diccionario offline tras capturar el handshake de conexión",
                            "El envío de correos de phishing",
                            "La falta de energía eléctrica"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: SAE requiere interacción activa en tiempo real con el router para cada intento, bloqueando pruebas offline masivas.",
                            "Incorrecto: El phishing ocurre en capa humana/web, no en autenticación Wi-Fi.",
                            "Incorrecto: No guarda relación con el suministro eléctrico."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué significa 'Forward Secrecy' en WPA3?",
                        options = listOf(
                            "Que aunque un atacante obtenga la contraseña Wi-Fi en el futuro, no podrá descifrar capturas de tráfico antiguas",
                            "Que tu Wi-Fi se conecta automáticamente sin clave",
                            "Que el router comparte tu clave con los vecinos"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Cada sesión genera claves efímeras independientes que no se derivan únicamente de la contraseña estática.",
                            "Incorrecto: No elimina la contraseña.",
                            "Incorrecto: Nunca comparte claves externamente."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si un televisor viejo no soporta WPA3-SAE, ¿qué configuración sigue siendo sólida y recomendada?",
                        options = listOf("WEP 64-bit", "WPA2-Personal exclusivamente con AES (CCMP) + clave larga + WPS Off", "Red abierta sin contraseña"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: WEP se rompe en minutos.",
                            "Correcto: WPA2-AES con una contraseña larga y WPS apagado sigue siendo altamente seguro.",
                            "Incorrecto: Una red abierta transmite tráfico inalámbrico legible sin cifrado."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué el botón físico WPS también debe deshabilitarse en entornos exigentes?",
                        options = listOf(
                            "Porque mantiene activo el subsistema WPS y en muchos routers deja habilitado el vector de PIN",
                            "Porque daña el puerto USB del router",
                            "Porque bloquea el DNS"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Desactivar WPS por completo cierra toda la superficie asociada a ese servicio.",
                            "Incorrecto: No afecta puertos USB.",
                            "Incorrecto: No interfiere con DNS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En nuestro script de política Wi-Fi, ¿qué hace `not p['wps']`?",
                        options = listOf(
                            "Exige que el valor de `wps` sea `False` (desactivado) para aprobar",
                            "Activa WPS automáticamente",
                            "Borra la clave del diccionario"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `not False` evalúa a `True`, validando que WPS esté apagado.",
                            "Incorrecto: Es una condición booleana de lectura, no modifica configuraciones.",
                            "Incorrecto: No elimina entradas."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué es el Forward Secrecy de WPA3-SAE y por qué protege incluso tráfico capturado en el pasado."
            ),
            CourseLesson(
                id = "m4_l3",
                moduleId = "mod4",
                order = 3,
                title = "3. Firewall SPI, Segmentación IoT y Bloqueo de Intrusos",
                durationMinutes = 12,
                analogy = "Un Firewall SPI es el guardia que solo deja entrar por la puerta paquetes que tú pediste primero desde adentro. La segmentación IoT es poner a las cámaras y bombillas en un cuarto separado sin puerta hacia tu laptop.",
                explanation = "Un Firewall con Inspección de Estado (SPI - Stateful Packet Inspection) recuerda qué conexiones iniciaste desde dentro de casa y descarta cualquier conexión entrante espontánea desde Internet. Por otro lado, la segmentación (VLAN o Red de Invitados con Aislamiento de Clientes) aplica el principio de 'movimiento lateral cero': si una cámara IoT barata es comprometida, no puede ver ni escanear los puertos de tu computadora o teléfono.",
                diagram = """
                [Red Principal 192.168.1.x] Laptop + Teléfono  <--X AISLAMIENTO X-->  [Red IoT/Invitados] Cámara + TV
                                                  |
                                          [Firewall SPI: DROP no solicitado]
                """.trimIndent(),
                keyTerms = listOf(
                    "Firewall SPI" to "Rastrea el estado de sesiones activas y bloquea tráfico entrante no solicitado.",
                    "Movimiento Lateral" to "Desplazamiento de un atacante desde un equipo débil (cámara) hacia tu laptop.",
                    "Aislamiento de Clientes" to "Impide que dispositivos conectados hablen directamente entre sí en la LAN."
                ),
                codeOrCommandExample = "iptables -L\nping 192.168.1.88",
                lineByLineBreakdown = listOf(
                    "iptables -L" to "Lista la política por defecto (`DROP` o `ACCEPT`) y filtros del puerto 23 y 8080.",
                    "ping 192.168.1.88" to "Permite comprobar si el equipo intruso ya fue bloqueado o aún responde en la LAN."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Salto lateral desde impresora/cámara Wi-Fi hacia computadora de trabajo",
                    incidentScenario = "Un atacante aprovechó una vulnerabilidad web en una cámara Wi-Fi doméstica sin parches y desde allí escaneó carpetas compartidas SMB (puerto 445) en la PC del hogar.",
                    impact = "Exposición de documentos privados almacenados en la computadora personal.",
                    defenseSteps = listOf(
                        "1. Activa el Firewall SPI en tu módem.",
                        "2. Enciende 'Aislamiento de Red IoT / Invitados' para que dispositivos inteligentes no alcancen tus equipos personales.",
                        "3. Bloquea equipos desconocidos como `192.168.1.88` en el Lab Módem."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "iptables -L",
                    objective = "Ejecuta 'iptables -L' para verificar qué reglas de bloqueo de Telnet (23) y WAN (8080) tiene aplicadas el firewall simulado.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("DROP", "dpt:23"),
                        requiredInputFragment = "iptables",
                        successMessage = "¡Correcto! Verificaste las reglas de inspección y bloqueo de puertos riesgosos."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué distingue a un Firewall SPI (Stateful) de un filtro simple sin estado?",
                        options = listOf(
                            "Rastrea si un paquete pertenece a una conexión legítima iniciada desde la red interna",
                            "Bloquea todo el tráfico saliente incluido HTTPS",
                            "Solo funciona en redes WEP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: SPI mantiene una tabla de estados para permitir respuestas válidas y descartar ataques entrantes.",
                            "Incorrecto: Permite las conexiones que tú inicias desde dentro.",
                            "Incorrecto: Trabaja en capa 3/4 independientemente del cifrado Wi-Fi."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es el objetivo defensivo principal de activar 'Aislamiento de Red IoT / Invitados'?",
                        options = listOf(
                            "Evitar que un dispositivo IoT vulnerable o un invitado pueda escanear o atacar tu laptop y móvil",
                            "Aumentar la resolución de video de la Smart TV",
                            "Permitir el acceso remoto WAN"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Impide el movimiento lateral dentro de la red doméstica.",
                            "Incorrecto: No altera la calidad multimedia.",
                            "Incorrecto: No abre acceso remoto externo."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En `iptables`, ¿qué significa la regla `DROP tcp dpt:23`?",
                        options = listOf(
                            "Descartar todo tráfico TCP dirigido al puerto 23 (Telnet)",
                            "Redirigir el puerto 23 al 8080",
                            "Permitir contraseñas en texto plano"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `dpt:23` significa Destination Port 23 y `DROP` elimina los paquetes.",
                            "Incorrecto: `DROP` descarta, no redirige.",
                            "Incorrecto: Precisamente bloquea Telnet."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué el bloqueo por dirección MAC en un router se considera una medida complementaria y no la única defensa?",
                        options = listOf(
                            "Porque un atacante experimentado puede clonar/suplantar (spoof) una MAC permitida",
                            "Porque la MAC cambia sola cada segundo en todos los cables",
                            "Porque impide usar DNS"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El filtrado MAC ayuda a expulsar intrusos básicos, pero debe acompañarse de WPA2/WPA3 y rotación de clave.",
                            "Incorrecto: Los cables Ethernet suelen tener MAC fija salvo cambio manual.",
                            "Incorrecto: No interfiere con DNS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si ves el puerto 445 (SMB) abierto en una PC dentro de casa, ¿qué empeoraría el riesgo?",
                        options = listOf(
                            "Tener desactivado el Firewall y el aislamiento de invitados",
                            "Usar WPA3-SAE",
                            "Desactivar WPS"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Sin firewall ni segmentación, cualquier dispositivo IoT comprometido podría intentar explotar SMB.",
                            "Incorrecto: WPA3 protege la capa inalámbrica externa.",
                            "Incorrecto: Apagar WPS mejora la seguridad."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué es el 'movimiento lateral' en una red doméstica y cómo lo frena el aislamiento de red IoT."
            ),
            CourseLesson(
                id = "m4_l4",
                moduleId = "mod4",
                order = 4,
                title = "4. Actualizaciones de Firmware, Parches y Ciclo de Vida IoT",
                durationMinutes = 11,
                analogy = "El firmware es el sistema nervioso de tu módem y cámaras. Si un modelo lleva años abandonado sin parches de seguridad conocidos, es como conducir un coche con frenos defectuosos ya publicados en las noticias.",
                explanation = "Cada año se descubren vulnerabilidades críticas (CVE) en el firmware Linux embebido de routers, impresoras y cámaras IP. Sin actualizaciones, esos dispositivos siguen vulnerables indefinidamente. Además, debemos comprobar la integridad criptográfica (SHA-256) de cualquier archivo de firmware oficial descargado antes de instalarlo, y desactivar funciones heredadas peligrosas como UPnP automático.",
                diagram = """
                Descarga Firmware Oficial ---> [sha256sum firmware.bin]
                                                      |
                            ¿Coincide 100% con hash del fabricante?
                             ├── SÍ -> Instalar actualización (parcha CVEs)
                             └── NO -> ¡ARCHIVO ALTERADO O CORRUPTO! Rechazar
                """.trimIndent(),
                keyTerms = listOf(
                    "Firmware" to "Software interno integrado en la memoria del router o dispositivo IoT.",
                    "CVE" to "Identificador público estándar de una vulnerabilidad de seguridad conocida.",
                    "UPnP" to "Protocolo que permite a apps abrir puertos del router automáticamente; conviene desactivarlo."
                ),
                codeOrCommandExample = "sha256sum router_config.cfg",
                lineByLineBreakdown = listOf(
                    "sha256sum router_config.cfg" to "Calcula la huella SHA-256 real del archivo local para compararla contra la oficial."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Inyección de firmware modificado mediante sitios falsos de soporte",
                    incidentScenario = "Un usuario buscó en un foro 'actualización para su módem' en vez del portal oficial del fabricante y descargó un binario alterado.",
                    impact = "El archivo incluía un acceso remoto oculto permanente.",
                    defenseSteps = listOf(
                        "1. Descarga firmware únicamente desde la app oficial del router o sitio HTTPS del fabricante.",
                        "2. Verifica siempre su huella con `sha256sum` antes de aplicarlo.",
                        "3. Reemplaza equipos IoT que hayan alcanzado fin de soporte (End-of-Life) o aíslalos estrictamente."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "sha256sum router_config.cfg",
                    objective = "Ejecuta 'sha256sum router_config.cfg' en la Terminal para generar la huella SHA-256 del archivo de configuración.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("router_config.cfg", "e3b0c44298fc"),
                        requiredInputFragment = "sha256sum",
                        successMessage = "¡Integridad verificada! Calculaste la huella SHA-256 con sha256sum."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué es vital verificar el hash `sha256sum` tras descargar un firmware oficial?",
                        options = listOf(
                            "Para confirmar que el archivo no fue alterado ni corrompido durante la descarga",
                            "Para comprimir el archivo a la mitad de tamaño",
                            "Para aumentar la potencia de la antena"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Si el hash calculado difiere en un solo carácter respecto al oficial, el archivo fue modificado.",
                            "Incorrecto: SHA-256 produce un resumen de longitud fija, no comprime archivos.",
                            "Incorrecto: No afecta hardware inalámbrico."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué riesgo implica mantener activo UPnP (Universal Plug and Play) en un router doméstico?",
                        options = listOf(
                            "Permite que software o malware dentro de casa abra puertos hacia Internet automáticamente sin pedir permiso",
                            "Apaga la pantalla del teléfono",
                            "Borra las copias de seguridad"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: UPnP automatiza el Port Forwarding sin intervención del administrador, exponiendo servicios internos.",
                            "Incorrecto: No interactúa con la pantalla de dispositivos.",
                            "Incorrecto: No elimina archivos locales."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué es un dispositivo en estado End-of-Life (EoL)?",
                        options = listOf(
                            "Un equipo que ya no recibe actualizaciones de seguridad del fabricante frente a nuevos fallos",
                            "Un dispositivo recién salido de fábrica",
                            "Un router con WPA3 activado"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los dispositivos EoL acumulan vulnerabilidades públicas sin parche oficial.",
                            "Incorrecto: Al contrario, está al final de su ciclo de soporte.",
                            "Incorrecto: WPA3 es un estándar moderno presente en hardware actual."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si tienes una cámara antigua que ya no recibe parches del fabricante pero debes seguir usándola temporalmente, ¿qué haces?",
                        options = listOf(
                            "La colocas en una red IoT aislada, bloqueas su salida/entrada innecesaria en el Firewall y desactivas Telnet/UPnP",
                            "Le abres el puerto 8080 hacia Internet",
                            "La conectas con WEP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Compensas la falta de parches con segmentación estricta y reglas de firewall.",
                            "Incorrecto: Exponerla a Internet garantizaría su compromiso.",
                            "Incorrecto: WEP facilitaría el acceso a la red."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué es un código CVE (por ejemplo, CVE-2024-XXXX)?",
                        options = listOf(
                            "Un identificador único mundial que cataloga una vulnerabilidad pública conocida",
                            "Un tipo de cable de fibra óptica",
                            "La contraseña maestra del router"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Common Vulnerabilities and Exposures estandariza el registro de fallos para poder parcharlos.",
                            "Incorrecto: Es un catálogo de seguridad, no hardware.",
                            "Incorrecto: No es una contraseña."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué es un código CVE y qué debo revisar en las notas de actualización de mi router."
            ),
            CourseLesson(
                id = "m4_l5",
                moduleId = "mod4",
                order = 5,
                title = "5. Verificación Post-Hardening y Respuesta ante Incidentes",
                durationMinutes = 12,
                analogy = "Aplicar defensas sin volver a auditar es como poner una cerradura nueva y no comprobar si la puerta realmente encaja al girar la llave. Siempre verificamos el resultado final.",
                explanation = "Todo ciclo profesional de Hardening cierra con una auditoría de verificación (Re-test). Ejecutamos un escaneo completo `nmap`, inspeccionamos cabeceras con `curl 192.168.1.254` y validamos en Python la lista de controles: 1) Score >= 95%, 2) Cifrado WPA2-AES/WPA3, 3) WPS Off, 4) Clave admin fuerte, 5) Firewall activo, 6) WAN cerrada, 7) IoT aislado y 8) Intruso bloqueado.",
                diagram = """
                [Cambios Aplicados] ---> [Re-Test: nmap + curl + Python Audit]
                                               |
                   ¿Puerto 8080 cerrado + WPS OFF + Intruso bloqueado?
                    ├── SÍ -> Certificación de Red Doméstica Segura (Score ~100%)
                    └── NO -> Corregir control faltante en 192.168.1.254
                """.trimIndent(),
                keyTerms = listOf(
                    "Re-test (Verificación)" to "Repetir las pruebas iniciales tras aplicar defensas para confirmar el cierre.",
                    "Plan de Respuesta" to "Pasos ordenados ante un incidente: Contener, Erradicar, Recuperar y Aprender.",
                    "Hardening Score" to "Indicador medible del porcentaje de controles defensivos activos."
                ),
                codeOrCommandExample = """
                # Verificación automática de checklist de Hardening
                controles = {
                    "clave_admin_fuerte": True,
                    "wpa3_o_wpa2_aes": True,
                    "wps_apagado": True,
                    "firewall_spi": True,
                    "wan_cerrada": True
                }
                cumplidos = sum(1 for v in controles.values() if v)
                print("Controles activos:", cumplidos, "/", len(controles))
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "controles = {...}" to "Diccionario representando los 5 pilares críticos de defensa del módem.",
                    "cumplidos = sum(...)" to "Cuenta cuántos controles tienen estado verdadero (`True`).",
                    "print(...)" to "Emite el resumen cuantitativo de cumplimiento."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Regla de Firewall mal aplicada descubierta durante el Re-test",
                    incidentScenario = "Un administrador creyó haber cerrado la gestión WAN en el router, pero olvidó guardar los cambios o reiniciar el servicio web.",
                    impact = "Sin un Re-test final con `curl` y `nmap`, el puerto 8080 habría quedado abierto meses.",
                    defenseSteps = listOf(
                        "1. Nunca des por cerrado un fallo hasta verificarlo nuevamente con herramientas.",
                        "2. Ejecuta periódicamente un script de checklist en Python y escaneo en Terminal.",
                        "3. Si detectas un intruso, contiene (bloquea), erradica (cambia claves) y verifica."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Calcula el puntaje de Hardening sobre 100% y valida si la red está blindada
controles = {
    "clave_admin_fuerte": True,
    "cifrado_wpa3": True,
    "wps_desactivado": True,
    "firewall_spi": True,
    "wan_cerrada": True
}

activos = sum(1 for estado in controles.values() if estado)
porcentaje = int((activos * 100) / len(controles))
print("Puntaje Hardening:", porcentaje, "%")
print("Estado:", "BLINDADO" if porcentaje == 100 else "PENDIENTE")
""",
                    objective = "Ejecuta el verificador de Hardening en Python para calcular el porcentaje de cumplimiento y confirmar el estado 'BLINDADO'.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("100 %", "BLINDADO"),
                        requiredInputFragment = "controles",
                        successMessage = "¡Verificación aprobada! Tu checklist programático confirmó el 100% de blindaje."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué es obligatorio ejecutar un Re-test después de aplicar medidas de Hardening?",
                        options = listOf(
                            "Para comprobar empíricamente que los puertos peligrosos quedaron cerrados y los cambios surtieron efecto",
                            "Para borrar el firmware del módem",
                            "Para volver a activar WEP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Solo re-auditando confirmas que no hubo errores de guardado ni reglas incompletas.",
                            "Incorrecto: Re-testear no elimina el firmware.",
                            "Incorrecto: Jamás se debe reactivar WEP."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es el orden lógico ante la detección confirmada de un intruso activo en CasaLab_WiFi?",
                        options = listOf(
                            "Contener (bloquear IP/MAC) -> Erradicar (cambiar claves Wi-Fi/admin) -> Verificar con nmap",
                            "Apagar el monitor de la PC sin tocar el router",
                            "Publicar la contraseña en redes"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Primero cortas el acceso (contención), eliminas su vía de regreso (rotación de claves) y verificas.",
                            "Incorrecto: Apagar la pantalla no detiene conexiones de red.",
                            "Incorrecto: Agravaría el incidente."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En nuestro Lab Módem (192.168.1.254), ¿qué indica alcanzar un puntaje cercano al 100%?",
                        options = listOf(
                            "Que se corrigieron clave admin, cifrado Wi-Fi, WPS, Firewall SPI, WAN remota, aislamiento IoT y bloqueo del intruso",
                            "Que tu Internet aumentó a 10 Gbps",
                            "Que el módem apagó el servidor DNS"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Refleja la activación integral de todas las capas de defensa.",
                            "Incorrecto: Mide seguridad, no ancho de banda contratado.",
                            "Incorrecto: El DNS local permanece operando de forma segura."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En el script de verificación, si `len(controles)` es 5 y uno de ellos está en `False`, ¿qué porcentaje resulta?",
                        options = listOf("80%", "100%", "50%"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: 4 de 5 controles equivalen al 80%.",
                            "Incorrecto: 100% requiere los 5 controles en True.",
                            "Incorrecto: 50% correspondería a la mitad."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Con qué frecuencia mínima conviene revisar los dispositivos conectados y estado del router doméstico?",
                        options = listOf(
                            "De forma periódica (ej. mensual) o cada vez que notes lentitud o conectes equipos nuevos",
                            "Únicamente una vez cada diez años",
                            "Nunca después de instalarlo"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La seguridad es un proceso continuo de revisión y mantenimiento.",
                            "Incorrecto: En diez años aparecen cientos de vulnerabilidades y dispositivos nuevos.",
                            "Incorrecto: Dejarlo sin revisión acumula riesgos ocultos."
                        )
                    )
                ),
                mentorPrompt = "Resume el protocolo completo de Respuesta a Incidentes y Re-test aplicado a una red doméstica."
            )
        )
    )
}
