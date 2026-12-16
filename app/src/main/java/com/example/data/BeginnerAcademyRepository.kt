package com.example.data

data class AnalogyConcept(
    val id: String,
    val title: String,
    val analogyTitle: String,
    val simpleExplanation: String,
    val everydayAnalogy: String,
    val visualDiagram: String,
    val realWorldTip: String
)

data class LevelZeroMiniQuiz(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GlossaryEntry(
    val id: String,
    val term: String,
    val category: String,
    val simpleDefinition: String,
    val realExample: String,
    val defenseTip: String
)

data class GuidedStepItem(
    val stepNumber: Int,
    val title: String,
    val commandOrCode: String,
    val anatomyExplanation: String,
    val howToReadOutput: String
)

object BeginnerAcademyRepository {

    fun getLevelZeroConcepts(): List<AnalogyConcept> = listOf(
        AnalogyConcept(
            id = "l0_ip",
            title = "Dirección IP",
            analogyTitle = "La dirección postal de tu casa",
            simpleExplanation = "Es un número único que identifica a tu teléfono, laptop o router dentro de una red para que los datos sepan exactamente a dónde llegar.",
            everydayAnalogy = "Igual que un repartidor necesita tu calle y número para entregarte un paquete, Internet usa tu IP (por ejemplo, 192.168.1.10) para enviarte una página web.",
            visualDiagram = "[Tu Celular: 192.168.1.10]  <--paquetes-->  [Módem: 192.168.1.254]",
            realWorldTip = "Las IPs 192.168.x.x son privadas (solo dentro de tu casa). Nunca te asustes si ves una IP 192.168 en tu red doméstica."
        ),
        AnalogyConcept(
            id = "l0_port",
            title = "Puerto de Red",
            analogyTitle = "Las puertas numeradas de un edificio",
            simpleExplanation = "Un mismo dispositivo puede ofrecer varios servicios a la vez. El puerto es un número (del 1 al 65535) que indica a qué programa específico va dirigido el tráfico.",
            everydayAnalogy = "Si la IP es la dirección del edificio, el puerto es el número de departamento: puerta 443 para web segura (HTTPS), puerta 22 para SSH, puerta 53 para DNS.",
            visualDiagram = "IP 192.168.1.254 : [443 = HTTPS] | [53 = DNS] | [23 = Telnet ¡Inseguro!]",
            realWorldTip = "Mientras menos puertos innecesarios tenga abiertos un equipo o router, más difícil será atacarlo."
        ),
        AnalogyConcept(
            id = "l0_dns",
            title = "DNS (Sistema de Nombres)",
            analogyTitle = "La agenda de contactos de tu celular",
            simpleExplanation = "Traduce nombres fáciles de recordar (como google.com) a direcciones IP numéricas que las computadoras entienden.",
            everydayAnalogy = "Tú no memorizas el número telefónico de cada amigo: buscas su nombre en Contactos y el celular marca el número. DNS hace exactamente eso en Internet.",
            visualDiagram = "Escribes 'google.com' --> [DNS 1.1.1.1] --> Devuelve '142.250.190.46'",
            realWorldTip = "Activa 'DNS Privado' en Android (como 1dot1dot1dot1.cloudflare-dns.com) para evitar que alguien espíe qué sitios visitas en Wi-Fi públicos."
        ),
        AnalogyConcept(
            id = "l0_firewall",
            title = "Firewall (Cortafuegos)",
            analogyTitle = "El guardia de seguridad en la entrada",
            simpleExplanation = "Es un filtro que revisa todo el tráfico que entra y sale de tu red o dispositivo, permitiendo solo conexiones autorizadas y bloqueando las sospechosas.",
            everydayAnalogy = "Como un portero con lista de invitados: deja pasar a tus paquetes esperados, pero cierra la puerta a desconocidos que tocan puertos peligrosos como el 23 o el 4444.",
            visualDiagram = "Internet --> [🛡️ FIREWALL: ¿Permitido?] --SÍ--> Tu Red | --NO--> BLOQUEADO",
            realWorldTip = "Mantén siempre activo el Firewall SPI de tu módem y desactiva la administración remota desde Internet (WAN)."
        ),
        AnalogyConcept(
            id = "l0_vpn",
            title = "VPN (Red Privada Virtual)",
            analogyTitle = "Un túnel blindado y privado en la autopista",
            simpleExplanation = "Crea una conexión cifrada entre tu dispositivo y un servidor seguro, ocultando el contenido de tu tráfico frente a curiosos en la misma red Wi-Fi.",
            everydayAnalogy = "Si navegas en el Wi-Fi de una cafetería, todos ven pasar tus sobres. Una VPN mete tu auto entero dentro de un túnel opaco y blindado hasta su destino.",
            visualDiagram = "[Tu Celular] ===(Túnel Cifrado VPN)===> [Servidor VPN] ---> Internet",
            realWorldTip = "Usa VPN confiable cuando te conectes a redes Wi-Fi abiertas (aeropuertos, hoteles, cafeterías), especialmente si revisas cuentas importantes."
        ),
        AnalogyConcept(
            id = "l0_encryption",
            title = "Cifrado (Encriptación)",
            analogyTitle = "Un cofre con llave secreta",
            simpleExplanation = "Transforma un mensaje legible en texto aparentemente sin sentido usando una clave matemática. Quien tenga la llave correcta puede volver a leerlo.",
            everydayAnalogy = "Guardas una carta en una caja fuerte con combinación. Si alguien la roba en el camino, no puede leerla sin la llave correcta (como pasa en HTTPS o WPA3).",
            visualDiagram = "'Hola' + [🔑 Clave AES-256] --> '9f4b81c2...' + [🔑 Clave] --> 'Hola'",
            realWorldTip = "Verifica siempre el candado HTTPS antes de escribir contraseñas y configura tu Wi-Fi con WPA2-AES o WPA3."
        ),
        AnalogyConcept(
            id = "l0_hash",
            title = "Hash Criptográfico",
            analogyTitle = "Una licuadora o huella digital única",
            simpleExplanation = "Convierte cualquier texto o archivo en un código de longitud fija (como SHA-256). Es IRREVERSIBLE: no puedes recuperar el archivo original a partir del hash.",
            everydayAnalogy = "Si licúas una manzana obtienes un jugo único, pero nunca puedes volver a armar la manzana desde el jugo. Y si cambias una sola letra del archivo, el hash cambia por completo.",
            visualDiagram = "'Clave2026' --> [SHA-256] --> '8a3f...c912' (Irreversible · Verifica integridad)",
            realWorldTip = "Los sitios seguros no guardan tu contraseña real: guardan un hash con Salt (Argon2/bcrypt) para validarte sin conocer tu texto original."
        )
    )

    fun getLevelZeroQuiz(): List<LevelZeroMiniQuiz> = listOf(
        LevelZeroMiniQuiz(
            id = "l0_q1",
            question = "Si tu celular es como un edificio, ¿qué representa un 'Puerto' (ej. 443 o 22)?",
            options = listOf(
                "La puerta numerada de un servicio específico dentro del dispositivo",
                "La contraseña del Wi-Fi de tu casa",
                "El tamaño de la memoria RAM del celular"
            ),
            correctIndex = 0,
            explanation = "¡Exacto! La IP identifica el edificio (equipo) y el puerto identifica la puerta exacta del servicio (HTTPS=443, SSH=22, DNS=53)."
        ),
        LevelZeroMiniQuiz(
            id = "l0_q2",
            question = "¿Cuál es la gran diferencia entre Cifrado (AES/HTTPS) y Hash (SHA-256)?",
            options = listOf(
                "El cifrado es reversible con la clave correcta; el hash es irreversible (unidireccional)",
                "El hash se puede decodificar fácilmente sin clave; el cifrado no",
                "Son exactamente lo mismo con distinto nombre"
            ),
            correctIndex = 0,
            explanation = "¡Muy bien! El cifrado es un cofre con llave (se abre y cierra); el hash es una huella digital irreversible para verificar integridad y contraseñas."
        ),
        LevelZeroMiniQuiz(
            id = "l0_q3",
            question = "Te conectas al Wi-Fi gratis de una cafetería. ¿Qué herramienta protege tu tráfico como un 'túnel blindado'?",
            options = listOf(
                "Una VPN combinada con sitios HTTPS",
                "Desactivar el Firewall del dispositivo",
                "Usar HTTP en puerto 80 sin cifrado"
            ),
            correctIndex = 0,
            explanation = "¡Correcto! Una VPN cifra todo tu tráfico desde tu dispositivo hasta el servidor VPN, evitando que otros usuarios en el Wi-Fi público lo espíen."
        )
    )

    fun getTerminalGuidedSteps(): List<GuidedStepItem> = listOf(
        GuidedStepItem(
            stepNumber = 1,
            title = "Conoce tu propia IP y red Wi-Fi",
            commandOrCode = "ifconfig",
            anatomyExplanation = "`ifconfig` (Interface Configuration) muestra tus tarjetas de red, tu IP privada (`192.168.1.10`) y el cifrado actual.",
            howToReadOutput = "Busca la línea `inet 192.168.1.10` (tu dirección) y `Gateway: 192.168.1.254` (tu módem)."
        ),
        GuidedStepItem(
            stepNumber = 2,
            title = "Descubre quién está conectado a tu Wi-Fi",
            commandOrCode = "nmap 192.168.1.0/24",
            anatomyExplanation = "`nmap` = escáner de red; `192.168.1.0/24` = todos los equipos del 1 al 254 de tu red local autorizada.",
            howToReadOutput = "Revisa la lista de hosts activos y presta atención a cualquier línea marcada con `[ALERTA]` o puertos raros como `4444`."
        ),
        GuidedStepItem(
            stepNumber = 3,
            title = "Inspecciona el módem y busca fallos en logs",
            commandOrCode = "grep FAIL auth.log",
            anatomyExplanation = "`grep` = buscador de texto; `FAIL` = palabra a filtrar; `auth.log` = archivo de registros de inicio de sesión.",
            howToReadOutput = "Si una misma IP (como `192.168.1.88`) repite varios `FAIL` seguidos, estás viendo un intento de fuerza bruta."
        )
    )

    fun getPythonGuidedSteps(): List<GuidedStepItem> = listOf(
        GuidedStepItem(
            stepNumber = 1,
            title = "Tu primer mensaje y variable en Python",
            commandOrCode = "ip_router = \"192.168.1.254\"\nprint(\"Auditando módem:\", ip_router)",
            anatomyExplanation = "`ip_router = ...` guarda texto en una variable; `print(...)` muestra el resultado en la consola verde de abajo.",
            howToReadOutput = "Al pulsar 'Ejecutar Python', verás `Auditando módem: 192.168.1.254` sin errores rojos."
        ),
        GuidedStepItem(
            stepNumber = 2,
            title = "Analizar una lista de puertos con un bucle for",
            commandOrCode = "puertos = [22, 23, 80, 443]\nfor p in puertos:\n    if p == 23 or p == 80:\n        print(\"[RIESGO] Puerto sin cifrado:\", p)\n    else:\n        print(\"[SEGURO] Puerto cifrado:\", p)",
            anatomyExplanation = "`for p in puertos:` revisa cada número uno por uno; `if` toma decisiones de seguridad automáticamente.",
            howToReadOutput = "Verás etiquetados con `[RIESGO]` los puertos 23 (Telnet) y 80 (HTTP), y como `[SEGURO]` el 22 (SSH) y 443 (HTTPS)."
        ),
        GuidedStepItem(
            stepNumber = 3,
            title = "Calcular una huella SHA-256 en 3 líneas",
            commandOrCode = "import hashlib\ntexto = \"CyberLab2026\"\nprint(\"SHA-256:\", hashlib.sha256(texto.encode()).hexdigest())",
            anatomyExplanation = "`import hashlib` carga funciones hash; `.encode()` pasa texto a bytes; `.hexdigest()` entrega los 64 caracteres hexadecimales.",
            howToReadOutput = "Obtendrás una cadena única de 64 caracteres. Prueba cambiar una letra y verás que el hash cambia entero."
        )
    )

    fun getGlossaryTerms(): List<GlossaryEntry> = listOf(
        GlossaryEntry("g01", "Dirección IP", "Redes", "Número único que identifica a un dispositivo dentro de una red local o en Internet.", "Tu celular tiene 192.168.1.10 en casa y el módem suele ser 192.168.1.254.", "No compartas tu IP pública sin motivo y mantén tu firewall doméstico encendido."),
        GlossaryEntry("g02", "Puerto (TCP/UDP)", "Redes", "Puerta numerada dentro de una IP que dirige el tráfico hacia un programa o servicio concreto.", "El puerto 443 atiende páginas HTTPS y el puerto 22 atiende conexiones SSH.", "Cierra en el router todos los puertos que no utilices (como 23 Telnet o 8080 WAN)."),
        GlossaryEntry("g03", "DNS", "Redes", "Agenda automática de Internet que traduce nombres de dominio legibles a direcciones IP.", "Cuando escribes github.com, el DNS responde con la IP real del servidor.", "Usa DNS Privado (DoT/DoH) en tu teléfono para evitar manipulaciones en Wi-Fi públicos."),
        GlossaryEntry("g04", "Firewall", "Defensa", "Barrera de seguridad que filtra qué conexiones de red pueden entrar o salir de un equipo.", "Bloquea peticiones externas hacia el puerto 8080 o 4444 de tu red local.", "Aplica la regla de 'denegar por defecto' todo tráfico entrante no solicitado."),
        GlossaryEntry("g05", "VPN", "Privacidad", "Túnel cifrado que protege tu conexión a Internet frente a observadores en la misma red.", "Al usar Wi-Fi de un aeropuerto con VPN, nadie cercano puede leer tus paquetes.", "Elige servicios VPN auditados y evita VPNs gratuitas desconocidas que vendan datos."),
        GlossaryEntry("g06", "HTTP vs HTTPS", "Web", "HTTP envía datos en texto plano legible; HTTPS añade cifrado TLS para mantenerlos privados.", "Un formulario en http:// expone tu contraseña; en https:// viaja cifrada.", "Nunca ingreses contraseñas ni tarjetas en páginas sin HTTPS válido."),
        GlossaryEntry("g07", "TLS / SSL", "Criptografía", "Protocolo criptográfico que cifra las comunicaciones web (el candado de HTTPS) y verifica identidad.", "TLS 1.3 negocia llaves temporales seguras al abrir tu banco o correo.", "Mantén navegador y sistema actualizados para usar siempre TLS 1.3."),
        GlossaryEntry("g08", "Cifrado (Encriptación)", "Criptografía", "Proceso reversible con clave secreta que vuelve ilegible un mensaje para terceros.", "AES-256 cifra el almacenamiento de tu teléfono Android automáticamente.", "Usa algoritmos modernos (AES-256, ChaCha20) y protege bien tus llaves de recuperación."),
        GlossaryEntry("g09", "Hash Criptográfico", "Criptografía", "Huella digital irreversible y de tamaño fijo calculada a partir de cualquier dato o archivo.", "SHA-256 permite comprobar si un archivo descargado fue modificado o dañado.", "Usa SHA-256 para integridad de archivos y Argon2/bcrypt para contraseñas (nunca MD5)."),
        GlossaryEntry("g10", "Salt (Sal Criptográfica)", "Criptografía", "Texto aleatorio único añadido a cada contraseña antes de calcular su hash.", "Dos usuarios con la misma clave obtienen hashes completamente distintos gracias al Salt.", "En desarrollo web, usa librerías estándar que generen un salt único automático por usuario."),
        GlossaryEntry("g11", "Base64", "Criptografía", "Codificación reversible sin clave para representar bytes como texto ASCII seguro.", "'Hola' en Base64 es 'SG9sYQ==' y cualquiera puede revertirlo al instante.", "Jamás uses Base64 para ocultar claves: es solo un formato de transporte, no cifrado."),
        GlossaryEntry("g12", "Phishing", "Ingeniería Social", "Engaño por correo, SMS o mensaje que finge ser una entidad legítima para robar credenciales.", "Un correo de 'banc0-alerta.xyz' exigiendo verificar tu cuenta en 10 minutos.", "Revisa el dominio real antes de hacer clic y entra siempre desde la app oficial."),
        GlossaryEntry("g13", "Typosquatting", "Ingeniería Social", "Registro de dominios casi idénticos a uno famoso cambiando una letra o número.", "Usar 'g00gle-seguridad.com' o 'paypaI.com' (con 'i' mayúscula en vez de 'l').", "Lee letra por letra el dominio principal (justo antes de .com/.org) antes de iniciar sesión."),
        GlossaryEntry("g14", "Ingeniería Social", "Ingeniería Social", "Manipulación psicológica basada en urgencia, miedo o autoridad para engañar a personas.", "Una llamada falsa de 'soporte técnico' pidiendo tu código SMS de verificación.", "Desconfía de cualquier urgencia extrema y jamás compartas códigos OTP con nadie."),
        GlossaryEntry("g15", "2FA / MFA", "Autenticación", "Autenticación en dos o más factores: algo que sabes (clave) más algo que tienes (app/llave).", "Ingresar tu contraseña y confirmar con un código temporal de app autenticadora.", "Activa 2FA con app autenticadora o Passkey en correo, banco y redes sociales."),
        GlossaryEntry("g16", "Fuerza Bruta", "Ataques", "Intento automatizado de probar miles de contraseñas o PINs hasta adivinar el correcto.", "Un bot probando 500 claves por minuto contra un panel SSH o el PIN WPS del módem.", "Usa contraseñas largas (12+ caracteres), limita reintentos y apaga WPS en tu router."),
        GlossaryEntry("g17", "SQL Injection (SQLi)", "Web", "Fallo donde un atacante inyecta código SQL en un formulario para manipular la base de datos.", "Escribir `admin' OR '1'='1` en un login mal programado que concatena texto.", "Usa siempre consultas parametrizadas (Prepared Statements) en el backend."),
        GlossaryEntry("g18", "XSS (Cross-Site Scripting)", "Web", "Vulnerabilidad que permite inyectar código JavaScript malicioso en una página vista por otros.", "Un buscador que imprime `<script>...</script>` sin escapar los símbolos `<` y `>`.", "Escapa toda salida HTML, usa cookies HttpOnly y activa Content-Security-Policy (CSP)."),
        GlossaryEntry("g19", "IDOR (Control de Acceso Roto)", "Web", "Fallo en APIs donde cambiar un número de ID en la URL permite ver datos de otro usuario.", "Cambiar `/api/users/10` por `/api/users/1` y leer datos del administrador sin permiso.", "Valida siempre en el servidor que el usuario autenticado tenga permiso sobre ese recurso."),
        GlossaryEntry("g20", "ARP Spoofing / MITM", "Redes", "Ataque en red local donde un intruso finge ser el router para interceptar tráfico ajeno.", "En `arp -a`, la IP del módem y la del intruso muestran exactamente la misma MAC.", "Bloquea equipos desconocidos en tu router y exige HTTPS/VPN para que no puedan leer nada."),
        GlossaryEntry("g21", "MAC Address", "Redes", "Identificador físico de 6 pares hexadecimales asignado a cada tarjeta Wi-Fi o Ethernet.", "Ejemplo: `A4:5E:60:11:22:33` identifica al fabricante y adaptador en tu LAN.", "Activa 'MAC aleatoria' en los ajustes Wi-Fi de Android para mayor privacidad fuera de casa."),
        GlossaryEntry("g22", "WPA3 / WPA2-AES", "Redes", "Estándares modernos de cifrado Wi-Fi que protegen tu red doméstica frente a intrusos.", "Cambiar de WEP (obsoleto y roto) a WPA3-SAE protege la negociación de clave.", "Configura tu módem en WPA3 o WPA2-AES exclusivamente y desactiva WEP/TKIP/WPS."),
        GlossaryEntry("g23", "WPS", "Redes", "Función de conexión rápida por PIN de 8 dígitos en routers que presenta fallos históricos.", "El PIN de WPS puede dividirse y adivinarse rápidamente con herramientas automatizadas.", "Desactiva WPS en el panel de tu módem (192.168.1.254) aunque no lo uses."),
        GlossaryEntry("g24", "Logs (Registros)", "Blue Team", "Bitácora cronológica donde sistemas y servidores anotan accesos, errores y eventos.", "`auth.log` registra cada inicio de sesión exitoso (`OK`) o fallido (`FAIL`).", "Revisa registros periódicamente y usa scripts Python/SIEM para alertar anomalías."),
        GlossaryEntry("g25", "SIEM / SOC", "Blue Team", "Centro de Operaciones de Seguridad (SOC) y plataforma (SIEM) que correlacionan alertas en vivo.", "Un analista SOC recibe alerta de 20 fallos SSH en 10 segundos y bloquea la IP.", "Centraliza logs y define alertas claras para detectar intrusiones antes de que escalen."),
        GlossaryEntry("g26", "Metadatos EXIF", "Privacidad", "Datos ocultos dentro de una foto: modelo de cámara, fecha exacta y coordenadas GPS.", "Una foto subida sin limpiar puede revelar exactamente la dirección de tu casa.", "Desactiva la etiqueta de ubicación en la cámara o limpia metadatos EXIF antes de publicar."),
        GlossaryEntry("g27", "Esteganografía", "Forense", "Técnica para ocultar mensajes secretos dentro de archivos aparentemente normales como imágenes.", "Alterar el bit menos significativo (LSB) de píxeles en un PNG sin cambio visual.", "Verifica la procedencia de archivos y usa inspección forense si sospechas canales ocultos."),
        GlossaryEntry("g28", "Mínimo Privilegio", "Defensa", "Principio de otorgar a cada usuario o app solo los permisos mínimos necesarios para su tarea.", "No usar la cuenta `root` ni dar `chmod 777` para tareas cotidianas en Linux.", "Revisa permisos de apps en Android y limita reglas `sudo` en servidores."),
        GlossaryEntry("g29", "CTF (Capture The Flag)", "Hacking Ético", "Competencia o entrenamiento legal donde resuelves retos técnicos para encontrar una bandera `FLAG{...}`.", "Decodificar un artefacto o auditar una máquina sandbox para obtener la bandera.", "Practica siempre en entornos autorizados o sandboxes como CyberLab AI."),
        GlossaryEntry("g30", "Pentesting Ético", "Hacking Ético", "Auditoría autorizada que simula ataques de forma controlada para encontrar y parchar fallos.", "Detectar un `.env` expuesto en un sandbox y entregar una Ficha de Remediación.", "Regla de oro: nunca audites sistemas de terceros sin permiso explícito por escrito.")
    )
}
