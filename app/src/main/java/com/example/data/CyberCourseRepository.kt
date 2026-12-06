package com.example.data

import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.DeviceKind
import com.example.model.LessonPractice
import com.example.model.LessonQuiz
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.PythonTemplate
import com.example.model.VirtualDevice
import com.example.model.VirtualPort

object CyberCourseRepository {

    fun getInitialDevices(): List<VirtualDevice> = listOf(
        VirtualDevice(
            id = "dev_router",
            hostname = "CasaLab-Gateway",
            ip = "192.168.1.254",
            mac = "A4:2B:8C:10:00:FE",
            vendor = "CyberGate Home AX1800",
            kind = DeviceKind.ROUTER,
            ports = listOf(
                VirtualPort(53, "UDP", "dnsmasq 2.85", "abierto", "Servicio DNS local"),
                VirtualPort(80, "TCP", "http (Panel Admin)", "abierto", "Panel web sin HTTPS"),
                VirtualPort(443, "TCP", "https", "cerrado", "Admin segura desactivada"),
                VirtualPort(8080, "TCP", "http-proxy (WAN Admin)", "abierto", "Riesgo: gestión remota expuesta")
            )
        ),
        VirtualDevice(
            id = "dev_laptop",
            hostname = "Laptop-Estudiante",
            ip = "192.168.1.10",
            mac = "DC:A6:32:4F:91:02",
            vendor = "Dell Inc.",
            kind = DeviceKind.LAPTOP,
            ports = listOf(
                VirtualPort(22, "TCP", "OpenSSH 8.9", "abierto", "Acceso remoto cifrado")
            )
        ),
        VirtualDevice(
            id = "dev_phone",
            hostname = "Pixel-Ana",
            ip = "192.168.1.15",
            mac = "94:65:2D:7A:11:34",
            vendor = "Google LLC",
            kind = DeviceKind.PHONE,
            ports = emptyList()
        ),
        VirtualDevice(
            id = "dev_tv",
            hostname = "SmartTV-Sala",
            ip = "192.168.1.22",
            mac = "00:1E:C9:88:40:19",
            vendor = "Samsung Electronics",
            kind = DeviceKind.TV,
            ports = listOf(
                VirtualPort(8008, "TCP", "chromecast-http", "abierto")
            )
        ),
        VirtualDevice(
            id = "dev_camera",
            hostname = "Camara-Pasillo",
            ip = "192.168.1.45",
            mac = "B8:27:EB:55:21:08",
            vendor = "Generic IoT Cam",
            kind = DeviceKind.IOT,
            ports = listOf(
                VirtualPort(23, "TCP", "telnetd", "abierto", "Riesgo alto: Telnet envía claves sin cifrar"),
                VirtualPort(554, "TCP", "rtsp", "abierto", "Flujo de video local")
            )
        ),
        VirtualDevice(
            id = "dev_rogue",
            hostname = "Dispositivo-Desconocido",
            ip = "192.168.1.88",
            mac = "DE:AD:BE:EF:42:99",
            vendor = "Adaptador Genérico (MAC aleatoria)",
            kind = DeviceKind.UNKNOWN,
            ports = listOf(
                VirtualPort(4444, "TCP", "unknown-listener", "abierto", "Puerto sospechoso no reconocido en casa")
            ),
            isSuspicious = true
        )
    )

    fun getModules(): List<CourseModule> = getBaseModules() + CyberAdvancedModules.getExtraModules()

    private fun getBaseModules(): List<CourseModule> = listOf(
        CourseModule(
            id = "mod1",
            number = 1,
            title = "Redes e Internet",
            subtitle = "IP, Puertos, DNS y el rol de tu módem doméstico",
            category = ModuleCategory.NETWORKING,
            lessons = listOf(
                CourseLesson(
                    id = "m1_l1",
                    moduleId = "mod1",
                    order = 1,
                    title = "¿Qué es una IP y tu Módem?",
                    durationMinutes = 5,
                    analogy = "Imagina que tu casa es un edificio de departamentos: la IP pública es la dirección de la calle para el correo de Internet, y las IP privadas (192.168.1.x) son el número interno de cada puerta. El módem es el conserje que reparte los paquetes al cuarto correcto.",
                    explanation = "Cada dispositivo conectado a tu Wi-Fi recibe una dirección IP privada (como 192.168.1.10 para tu laptop). El módem/router actúa como puerta de enlace (Gateway), normalmente en 192.168.1.1 o 192.168.1.254, conectando tu red local (LAN) con el mundo exterior (WAN).",
                    keyTerms = listOf(
                        "IP Privada" to "Dirección interna dentro de tu casa (ej. 192.168.1.10).",
                        "Gateway" to "La IP del módem (192.168.1.254) por donde sale todo el tráfico.",
                        "Subred /24" to "Rango de 254 direcciones disponibles en tu red local."
                    ),
                    codeOrCommandExample = "ifconfig\nping 192.168.1.254",
                    practice = LessonPractice(
                        label = "Probar ifconfig y ping en Terminal",
                        targetTab = PracticeTarget.TERMINAL,
                        payload = "ping 192.168.1.254"
                    ),
                    quiz = LessonQuiz(
                        question = "En una red doméstica típica, ¿qué representa la dirección 192.168.1.254 en nuestro laboratorio?",
                        options = listOf(
                            "La página principal de Google en Internet",
                            "La puerta de enlace (Gateway) de tu módem doméstico",
                            "La contraseña del Wi-Fi cifrada"
                        ),
                        correctIndex = 1,
                        explanation = "¡Exacto! 192.168.1.254 es la IP privada del módem que conecta todos tus dispositivos locales con Internet."
                    ),
                    mentorPrompt = "Explícame con un ejemplo sencillo qué diferencia hay entre una IP pública y una IP privada como 192.168.1.254."
                ),
                CourseLesson(
                    id = "m1_l2",
                    moduleId = "mod1",
                    order = 2,
                    title = "Puertos y Servicios",
                    durationMinutes = 6,
                    analogy = "Si la IP es la dirección del edificio, los puertos (del 1 al 65535) son las ventanas y puertas numeradas. Por la puerta 443 entra tráfico web seguro (HTTPS), mientras que la puerta 23 (Telnet) es una ventana sin cerradura.",
                    explanation = "Un mismo dispositivo puede ejecutar varios servicios a la vez escuchando en distintos puertos. En auditoría ética revisamos qué puertos están abiertos para cerrar los innecesarios o inseguros (como Telnet 23 o paneles HTTP sin cifrar).",
                    keyTerms = listOf(
                        "Puerto 80 / 443" to "Web normal (HTTP sin cifrar) vs Web cifrada (HTTPS).",
                        "Puerto 22 (SSH)" to "Control remoto seguro y cifrado.",
                        "Puerto 23 (Telnet)" to "Control remoto obsoleto en texto plano. ¡Peligroso!"
                    ),
                    codeOrCommandExample = "nmap -sV 192.168.1.45",
                    practice = LessonPractice(
                        label = "Escanear cámara IoT en Terminal",
                        targetTab = PracticeTarget.TERMINAL,
                        payload = "nmap -sV 192.168.1.45"
                    ),
                    quiz = LessonQuiz(
                        question = "¿Por qué encontrar el puerto 23 (Telnet) abierto en una cámara IoT es una alerta de seguridad?",
                        options = listOf(
                            "Porque transmite usuarios y contraseñas en texto plano sin cifrar",
                            "Porque consume demasiada batería del router",
                            "Porque bloquea el acceso a YouTube"
                        ),
                        correctIndex = 0,
                        explanation = "¡Correcto! Telnet no cifra la comunicación, por lo que cualquiera en la red local podría leer la contraseña."
                    ),
                    mentorPrompt = "¿Por qué los puertos 23 (Telnet) y 80 (HTTP) se consideran menos seguros que SSH (22) y HTTPS (443)?"
                ),
                CourseLesson(
                    id = "m1_l3",
                    moduleId = "mod1",
                    order = 3,
                    title = "DNS: La Agenda de Internet",
                    durationMinutes = 5,
                    analogy = "Nadie memoriza los números de teléfono de sus amigos; usamos contactos con nombre. DNS hace lo mismo en Internet: traduce 'casita.local' o 'ejemplo.com' a su IP numérica real.",
                    explanation = "El Sistema de Nombres de Dominio (DNS) suele configurarse en el propio módem (puerto 53). Si un atacante manipula el DNS de un router mal protegido (DNS Hijacking), podría redirigir a los usuarios a sitios falsos aunque escriban bien la dirección.",
                    keyTerms = listOf(
                        "DNS (Puerto 53)" to "Traduce nombres de dominio a direcciones IP.",
                        "DNS Hijacking" to "Cambiar el DNS del módem para desviar tráfico a webs falsas.",
                        "nslookup" to "Herramienta para consultar qué IP responde por un dominio."
                    ),
                    codeOrCommandExample = "nslookup casita.local",
                    practice = LessonPractice(
                        label = "Consultar DNS con nslookup",
                        targetTab = PracticeTarget.TERMINAL,
                        payload = "nslookup casita.local"
                    ),
                    quiz = LessonQuiz(
                        question = "¿Qué puerto utiliza tradicionalmente el servicio DNS para traducir nombres a IPs?",
                        options = listOf("Puerto 22", "Puerto 53", "Puerto 8080"),
                        correctIndex = 1,
                        explanation = "¡Muy bien! El puerto 53 (UDP/TCP) es el puerto estándar del servicio DNS."
                    ),
                    mentorPrompt = "Explícame cómo funciona el DNS y por qué es importante proteger la configuración DNS de mi módem."
                )
            )
        ),
        CourseModule(
            id = "mod2",
            number = 2,
            title = "Python desde Cero",
            subtitle = "Automatiza verificaciones éticas con scripts reales",
            category = ModuleCategory.PYTHON,
            lessons = listOf(
                CourseLesson(
                    id = "m2_l1",
                    moduleId = "mod2",
                    order = 1,
                    title = "Variables y Listas de Red",
                    durationMinutes = 6,
                    analogy = "Una variable es una caja etiquetada donde guardas un dato (como la IP del router), y una lista es un estante ordenado donde guardas varios datos (como los puertos que quieres revisar).",
                    explanation = "En ciberseguridad usamos Python para no repetir tareas manuales. Con cadenas (strings), números y listas podemos representar direcciones IP, nombres de equipos y puertos de forma ordenada.",
                    keyTerms = listOf(
                        "String" to "Texto entre comillas, como \"192.168.1.254\".",
                        "Lista []" to "Colección ordenada, como [22, 80, 443].",
                        "print()" to "Muestra resultados en pantalla."
                    ),
                    codeOrCommandExample = "gateway = \"192.168.1.254\"\npuertos = [22, 53, 80, 443]\nprint(\"Analizando módem:\", gateway)\nprint(\"Puertos a revisar:\", puertos)",
                    practice = LessonPractice(
                        label = "Ejecutar en Consola Python",
                        targetTab = PracticeTarget.PYTHON,
                        payload = "gateway = \"192.168.1.254\"\npuertos = [22, 53, 80, 443]\nprint(\"Analizando módem:\", gateway)\nprint(\"Total de puertos:\", len(puertos))\nfor p in puertos:\n    print(\" -> Revisando puerto\", p)"
                    ),
                    quiz = LessonQuiz(
                        question = "En Python, ¿cómo se define correctamente una lista de puertos?",
                        options = listOf(
                            "puertos = [22, 80, 443]",
                            "puertos = \"22, 80, 443\" + 1",
                            "lista puertos (22; 80)"
                        ),
                        correctIndex = 0,
                        explanation = "¡Correcto! Las listas en Python se escriben entre corchetes [] separados por comas."
                    ),
                    mentorPrompt = "Soy principiante en Python: explícame línea por línea cómo funcionan las variables y las listas para guardar IPs y puertos."
                ),
                CourseLesson(
                    id = "m2_l2",
                    moduleId = "mod2",
                    order = 2,
                    title = "Bucles e if: Detector de Puertos",
                    durationMinutes = 7,
                    analogy = "Un bucle 'for' es como un guardia que pasa lista puerta por puerta; la condición 'if' es la regla que decide si suena la alarma cuando una puerta peligrosa está abierta.",
                    explanation = "Combinando diccionarios, bucles `for` y condicionales `if`, puedes crear tu primer auditor automático que clasifique puertos seguros frente a puertos riesgosos como Telnet (23) o administración WAN expuesta (8080).",
                    keyTerms = listOf(
                        "for ... in" to "Repite un bloque de código por cada elemento.",
                        "if / else" to "Toma decisiones según una condición verdadera o falsa.",
                        "Diccionario {}" to "Asocia clave y valor, ej. puerto -> nombre del servicio."
                    ),
                    codeOrCommandExample = "puertos_router = {23: \"Telnet\", 80: \"HTTP\", 443: \"HTTPS\"}\nriesgosos = [23, 8080]\nfor puerto, servicio in puertos_router.items():\n    if puerto in riesgosos:\n        print(\"[ALERTA]\", puerto, servicio)\n    else:\n        print(\"[OK]\", puerto, servicio)",
                    practice = LessonPractice(
                        label = "Probar Detector en Python",
                        targetTab = PracticeTarget.PYTHON,
                        payload = "puertos_router = {23: \"Telnet\", 53: \"DNS\", 80: \"HTTP\", 443: \"HTTPS\", 8080: \"WAN-Admin\"}\nriesgosos = [23, 8080]\n\nfor puerto, servicio in puertos_router.items():\n    if puerto in riesgosos:\n        print(\"[ALERTA] Puerto inseguro:\", puerto, \"-\", servicio)\n    else:\n        print(\"[INFO] Puerto estándar:\", puerto, \"-\", servicio)"
                    ),
                    quiz = LessonQuiz(
                        question = "¿Para qué sirve la palabra clave 'if' en un script de auditoría en Python?",
                        options = listOf(
                            "Para borrar la memoria del dispositivo",
                            "Para evaluar una condición y actuar solo cuando se cumple",
                            "Para conectarse al Wi-Fi automáticamente"
                        ),
                        correctIndex = 1,
                        explanation = "¡Exacto! 'if' permite verificar condiciones, por ejemplo comprobar si un puerto peligroso está en la lista."
                    ),
                    mentorPrompt = "Ayúdame a entender cómo funciona un bucle 'for' combinado con 'if' en Python usando un ejemplo de revisión de puertos."
                ),
                CourseLesson(
                    id = "m2_l3",
                    moduleId = "mod2",
                    order = 3,
                    title = "Validador de Contraseñas Seguras",
                    durationMinutes = 7,
                    analogy = "Una contraseña corta es como un candado de equipaje de 3 dígitos: se prueba en segundos. Tu función en Python medirá si la cerradura tiene suficiente longitud y variedad.",
                    explanation = "Antes de configurar un módem, podemos usar Python para verificar si una clave supera los 12 caracteres y combina mayúsculas, minúsculas y números, evitando palabras débiles como 'admin' o '123456'.",
                    keyTerms = listOf(
                        "def funcion():" to "Define un bloque reutilizable con nombre propio.",
                        "len(texto)" to "Cuenta cuántos caracteres tiene una cadena.",
                        "any(...)" to "Comprueba si al menos un carácter cumple una regla."
                    ),
                    codeOrCommandExample = "def evaluar_clave(clave):\n    larga = len(clave) >= 12\n    tiene_num = any(c.isdigit() for c in clave)\n    return larga and tiene_num",
                    practice = LessonPractice(
                        label = "Ejecutar Validador en Python",
                        targetTab = PracticeTarget.PYTHON,
                        payload = "def evaluar_clave(clave):\n    if len(clave) < 12:\n        return \"DÉBIL: debe tener al menos 12 caracteres\"\n    tiene_mayus = any(c.isupper() for c in clave)\n    tiene_num = any(c.isdigit() for c in clave)\n    if tiene_mayus and tiene_num:\n        return \"FUERTE: cumple criterios básicos\"\n    return \"MEDIA: añade mayúsculas y números\"\n\nfor prueba in [\"admin\", \"casita2024\", \"C4s4Lab_Segura99\"]:\n    print(prueba, \"->\", evaluar_clave(prueba))"
                    ),
                    quiz = LessonQuiz(
                        question = "¿Qué hace `len(clave)` en Python?",
                        options = listOf(
                            "Cifra la contraseña con AES",
                            "Devuelve el número de caracteres que tiene la contraseña",
                            "Envía la contraseña al router"
                        ),
                        correctIndex = 1,
                        explanation = "¡Correcto! `len()` devuelve la longitud exacta de una cadena o lista."
                    ),
                    mentorPrompt = "¿Qué hace que una contraseña sea resistente y cómo puedo mejorar mi validador de contraseñas en Python?"
                )
            )
        ),
        CourseModule(
            id = "mod3",
            number = 3,
            title = "Auditoría Ética Simulada",
            subtitle = "Aprende a auditar tu módem de casa con permiso y método",
            category = ModuleCategory.AUDIT,
            lessons = listOf(
                CourseLesson(
                    id = "m3_l1",
                    moduleId = "mod3",
                    order = 1,
                    title = "Reglas de Oro del Hacking Ético",
                    durationMinutes = 5,
                    analogy = "Un cerrajero profesional y un ladrón saben abrir cerraduras, pero el cerrajero solo trabaja con permiso del dueño para mejorar la seguridad de la puerta.",
                    explanation = "La regla absoluta en ciberseguridad es el consentimiento: nunca escanees redes ajenas ni routers públicos sin autorización escrita. En CyberLab AI practicas dentro de tu red virtual segura 'CasaLab_WiFi' (192.168.1.0/24) con fines 100% defensivos.",
                    keyTerms = listOf(
                        "Alcance (Scope)" to "Límites exactos de qué IPs tienes permiso para revisar.",
                        "Laboratorio Seguro" to "Entorno simulado donde probar sin dañar redes reales.",
                        "Enfoque Defensivo" to "Encontrar fallos para corregirlos antes que un atacante."
                    ),
                    codeOrCommandExample = "# Regla 1: Solo audita redes propias o laboratorios autorizados\n# Objetivo permitido: 192.168.1.0/24 (CasaLab_WiFi)",
                    practice = null,
                    quiz = LessonQuiz(
                        question = "¿Cuál es el requisito indispensable antes de realizar cualquier prueba de auditoría en una red?",
                        options = listOf(
                            "Contar con autorización explícita del propietario de la red",
                            "Hacerlo únicamente de noche",
                            "Usar una conexión Wi-Fi pública"
                        ),
                        correctIndex = 0,
                        explanation = "¡Exacto! Sin autorización explícita es ilegal y contrario a la ética profesional."
                    ),
                    mentorPrompt = "¿Cuál es la diferencia legal y ética entre un auditor de seguridad (hacking ético) y un atacante malicioso?"
                ),
                CourseLesson(
                    id = "m3_l2",
                    moduleId = "mod3",
                    order = 2,
                    title = "Descubrimiento de Red (ARP y Nmap)",
                    durationMinutes = 6,
                    analogy = "Entrar a auditar sin mapear la red es como revisar una casa a oscuras. Comandos como `arp -a` y `nmap` encienden la luz para listar quién está conectado.",
                    explanation = "ARP relaciona cada IP privada con la dirección física (MAC) de cada tarjeta de red. Luego, un escaneo `nmap 192.168.1.0/24` revela dispositivos activos y puertos abiertos para detectar equipos desconocidos o servicios expuestos.",
                    keyTerms = listOf(
                        "Dirección MAC" to "Identificador único de fábrica de cada tarjeta Wi-Fi/Ethernet.",
                        "arp -a" to "Muestra la tabla local de IPs y MACs conocidas.",
                        "nmap" to "Mapeador de red para descubrir equipos y puertos abiertos."
                    ),
                    codeOrCommandExample = "arp -a\nnmap 192.168.1.0/24",
                    practice = LessonPractice(
                        label = "Ejecutar nmap 192.168.1.0/24",
                        targetTab = PracticeTarget.TERMINAL,
                        payload = "nmap 192.168.1.0/24"
                    ),
                    quiz = LessonQuiz(
                        question = "¿Qué información adicional te muestra la tabla `arp -a` junto a cada dirección IP?",
                        options = listOf(
                            "La contraseña del usuario",
                            "La dirección física MAC del dispositivo",
                            "La velocidad contratada con el proveedor"
                        ),
                        correctIndex = 1,
                        explanation = "¡Muy bien! ARP asocia direcciones IP con direcciones físicas MAC dentro de la red local."
                    ),
                    mentorPrompt = "Explícame cómo leer los resultados de 'arp -a' y 'nmap 192.168.1.0/24' para detectar si hay un intruso en casa."
                ),
                CourseLesson(
                    id = "m3_l3",
                    moduleId = "mod3",
                    order = 3,
                    title = "Fallos Típicos: Credenciales, WEP y WPS",
                    durationMinutes = 6,
                    analogy = "Dejar 'admin/admin' en el módem es como esconder la llave bajo el tapete. Usar WEP es tener una puerta de cartón, y dejar WPS activo es tener un código corto fácil de adivinar.",
                    explanation = "La mayoría de incidentes en hogares ocurren por tres descuidos: 1) mantener contraseñas de fábrica en 192.168.1.254, 2) usar cifrado antiguo WEP o TKIP, y 3) mantener activo WPS (PIN de 8 dígitos vulnerable a fuerza bruta).",
                    keyTerms = listOf(
                        "Credenciales Default" to "Usuario/clave de fábrica como admin/admin o 1234.",
                        "WEP" to "Cifrado roto matemáticamente; nunca debe usarse.",
                        "WPS" to "Emparejamiento por PIN de 8 dígitos vulnerable a adivinación."
                    ),
                    codeOrCommandExample = "curl 192.168.1.254",
                    practice = LessonPractice(
                        label = "Inspeccionar panel 192.168.1.254",
                        targetTab = PracticeTarget.TERMINAL,
                        payload = "curl 192.168.1.254"
                    ),
                    quiz = LessonQuiz(
                        question = "¿Por qué se recomienda desactivar WPS en los routers domésticos?",
                        options = listOf(
                            "Porque su PIN de 8 dígitos puede probarse rápidamente en ataques automatizados",
                            "Porque apaga el Wi-Fi de 5 GHz",
                            "Porque impide conectar teléfonos Android"
                        ),
                        correctIndex = 0,
                        explanation = "¡Correcto! El diseño del PIN de WPS permite verificar mitades por separado, haciéndolo vulnerable."
                    ),
                    mentorPrompt = "¿Por qué WEP y WPS representan un riesgo real en un router doméstico moderno?"
                )
            )
        ),
        CourseModule(
            id = "mod4",
            number = 4,
            title = "Protección y Defensa",
            subtitle = "Aplica Hardening paso a paso para blindar tu red",
            category = ModuleCategory.DEFENSE,
            lessons = listOf(
                CourseLesson(
                    id = "m4_l1",
                    moduleId = "mod4",
                    order = 1,
                    title = "Blindar el Panel del Módem",
                    durationMinutes = 5,
                    analogy = "El panel de administración (192.168.1.254) es el tablero eléctrico de tu casa: solo tú debes tener la llave, y nadie desde la calle (Internet/WAN) debería poder tocarlo.",
                    explanation = "El primer paso de Hardening es sustituir 'admin/admin' por una frase secreta larga y única. Además, debes desactivar la administración remota por WAN para que el panel solo sea accesible estando físicamente dentro de tu casa.",
                    keyTerms = listOf(
                        "Hardening" to "Proceso de reducir superficie de ataque y cerrar fallos.",
                        "Admin WAN" to "Acceso al panel desde Internet; debe estar desactivado.",
                        "Frase Secreta" to "Contraseña larga (12+ caracteres) fácil de recordar y difícil de adivinar."
                    ),
                    codeOrCommandExample = "# Checklist de acceso seguro:\n# 1. Cambiar clave admin de fábrica (>= 12 caracteres)\n# 2. Desactivar Gestión Remota WAN (puerto 8080)",
                    practice = null,
                    quiz = LessonQuiz(
                        question = "¿Qué consigues al desactivar la 'Administración Remota WAN' en tu router?",
                        options = listOf(
                            "Evitas que desconocidos desde Internet intenten entrar al panel de tu módem",
                            "Aumentas la potencia de la antena Wi-Fi",
                            "Borras el historial de navegación"
                        ),
                        correctIndex = 0,
                        explanation = "¡Exacto! Solo los dispositivos dentro de tu red local podrán abrir la página de configuración."
                    ),
                    mentorPrompt = "Explícame paso a paso cómo elegir una buena contraseña de administrador para un módem y por qué desactivar la gestión WAN."
                ),
                CourseLesson(
                    id = "m4_l2",
                    moduleId = "mod4",
                    order = 2,
                    title = "WPA2-AES vs WPA3 y Apagar WPS",
                    durationMinutes = 6,
                    analogy = "Cambiar de WEP a WPA3 es pasar de un sobre transparente a una caja fuerte blindada que negocia una llave única cada vez que te conectas.",
                    explanation = "Configura tu red inalámbrica en WPA3-Personal (SAE) si tus equipos son compatibles, o en WPA2-Personal con cifrado exclusivo AES (evita TKIP). Al mismo tiempo, apaga WPS para cerrar la puerta trasera del PIN.",
                    keyTerms = listOf(
                        "WPA2-AES" to "Cifrado robusto universalmente compatible.",
                        "WPA3-SAE" to "Estándar actual resistente a captura y prueba offline de claves.",
                        "WPS Off" to "Elimina el vector de ataque por PIN de 8 dígitos."
                    ),
                    codeOrCommandExample = "# Configuración Wi-Fi recomendada:\n# Modo: WPA3-Personal (o WPA2-AES)\n# WPS: Desactivado",
                    practice = null,
                    quiz = LessonQuiz(
                        question = "Si tu router te ofrece elegir entre WEP, WPA2-TKIP y WPA3-SAE, ¿cuál ofrece la mayor protección?",
                        options = listOf("WEP", "WPA2-TKIP", "WPA3-SAE"),
                        correctIndex = 2,
                        explanation = "¡Correcto! WPA3-SAE es el estándar más moderno y resistente frente a ataques de diccionario."
                    ),
                    mentorPrompt = "¿Qué diferencia práctica existe entre WPA2-AES y WPA3-SAE para un usuario de casa?"
                ),
                CourseLesson(
                    id = "m4_l3",
                    moduleId = "mod4",
                    order = 3,
                    title = "Firewall, Red IoT y Bloqueo de Intrusos",
                    durationMinutes = 6,
                    analogy = "Si compras una cámara barata o bombillas inteligentes, ponlas en una 'sala de visitas' separada (red de invitados/IoT) para que no puedan tocar tu laptop de trabajo.",
                    explanation = "Activar el Firewall SPI del router filtra conexiones entrantes no solicitadas. Activar el aislamiento de clientes/IoT impide que un dispositivo comprometido escanee tus computadoras. Finalmente, revisa la lista de clientes periódicamente y bloquea MACs desconocidas.",
                    keyTerms = listOf(
                        "Firewall SPI" to "Inspecciona paquetes entrantes y bloquea tráfico no solicitado.",
                        "Aislamiento IoT" to "Separa cámaras y dispositivos inteligentes de tus equipos personales.",
                        "Bloqueo MAC" to "Impide que un dispositivo intruso vuelva a conectarse."
                    ),
                    codeOrCommandExample = "# Defensa en profundidad:\n# [x] Firewall SPI Activo\n# [x] Red de Invitados / Aislamiento IoT\n# [x] Bloquear dispositivos desconocidos",
                    practice = null,
                    quiz = LessonQuiz(
                        question = "¿Por qué conviene aislar cámaras o dispositivos IoT en una red separada?",
                        options = listOf(
                            "Para que consuman menos electricidad",
                            "Para evitar que un dispositivo IoT vulnerable pueda alcanzar tu laptop o teléfono",
                            "Para que descarguen actualizaciones más rápido"
                        ),
                        correctIndex = 1,
                        explanation = "¡Excelente! Segmentar y aislar dispositivos IoT limita el alcance de cualquier vulnerabilidad."
                    ),
                    mentorPrompt = "Dame una lista práctica de verificación para mantener seguro el Wi-Fi de mi casa cada mes."
                )
            )
        )
    )

    fun getPythonTemplates(): List<PythonTemplate> = listOf(
        PythonTemplate(
            id = "tpl_ports",
            title = "Auditor de Puertos",
            levelLabel = "Módulo 2",
            description = "Analiza un diccionario de puertos simulados del módem y detecta servicios riesgosos.",
            code = """# Auditor ético básico de puertos del módem virtual
gateway = "192.168.1.254"
puertos_detectados = {
    53: "DNS",
    80: "HTTP (Panel sin cifrar)",
    443: "HTTPS (Cerrado)",
    23: "Telnet (Texto plano)",
    8080: "Admin Remota WAN"
}

puertos_riesgosos = [23, 80, 8080]

print("=== Auditoría Rápida:", gateway, "===")
for puerto, nombre in puertos_detectados.items():
    if puerto in puertos_riesgosos:
        print("[ALERTA] Puerto", puerto, "->", nombre)
    else:
        print("[SEGURO] Puerto", puerto, "->", nombre)
"""
        ),
        PythonTemplate(
            id = "tpl_password",
            title = "Validador de Claves",
            levelLabel = "Seguridad",
            description = "Evalúa la fortaleza de contraseñas de router según longitud y variedad de caracteres.",
            code = """# Validador defensivo de contraseñas para tu router
def analizar_clave(clave):
    puntaje = 0
    if len(clave) >= 12:
        puntaje += 2
    elif len(clave) >= 8:
        puntaje += 1

    if any(c.isupper() for c in clave):
        puntaje += 1
    if any(c.islower() for c in clave):
        puntaje += 1
    if any(c.isdigit() for c in clave):
        puntaje += 1

    if puntaje >= 5:
        return "FUERTE (Apta para router)"
    elif puntaje >= 3:
        return "MEDIA (Falta longitud o complejidad)"
    return "DÉBIL (Cambiar de inmediato)"

pruebas = ["admin", "wifi2024", "CasaLab_Segura2026"]
for clave in pruebas:
    print(clave, "=>", analizar_clave(clave))
"""
        ),
        PythonTemplate(
            id = "tpl_inventory",
            title = "Detector de Intrusos",
            levelLabel = "Red Local",
            description = "Compara dispositivos escaneados contra tu lista blanca de equipos autorizados.",
            code = """# Compara IPs encontradas frente a dispositivos conocidos en casa
dispositivos_conocidos = {
    "192.168.1.10": "Laptop-Estudiante",
    "192.168.1.15": "Pixel-Ana",
    "192.168.1.22": "SmartTV-Sala",
    "192.168.1.45": "Camara-Pasillo",
    "192.168.1.254": "CasaLab-Gateway"
}

escaneo_actual = [
    "192.168.1.10",
    "192.168.1.15",
    "192.168.1.45",
    "192.168.1.88",
    "192.168.1.254"
]

for ip in escaneo_actual:
    if ip in dispositivos_conocidos:
        print("[OK]", ip, "->", dispositivos_conocidos[ip])
    else:
        print("[INTRUSO DETECTADO]", ip, "-> Revisar y bloquear en router!")
"""
        ),
        PythonTemplate(
            id = "tpl_caesar",
            title = "Cifrado César Educativo",
            levelLabel = "Criptografía",
            description = "Comprende cómo funciona el desplazamiento básico de letras y por qué los algoritmos antiguos son débiles.",
            code = """# Ejemplo educativo de cifrado clásico (César)
def cifrar_cesar(texto, desplazamiento):
    resultado = ""
    for ch in texto:
        if ch.isalpha():
            base = ord('A') if ch.isupper() else ord('a')
            nueva = chr((ord(ch) - base + desplazamiento) % 26 + base)
            resultado += nueva
        else:
            resultado += ch
    return resultado

mensaje = "CyberLab Seguro"
cifrado = cifrar_cesar(mensaje, 5)
descifrado = cifrar_cesar(cifrado, -5)

print("Original:  ", mensaje)
print("Cifrado:   ", cifrado)
print("Descifrado:", descifrado)
"""
        )
    )
}
