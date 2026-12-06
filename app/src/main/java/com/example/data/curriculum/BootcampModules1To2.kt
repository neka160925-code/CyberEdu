package com.example.data.curriculum

import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.LabValidationRule
import com.example.model.LessonPractice
import com.example.model.LessonQuizQuestion
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.RealWorldCaseStudy

object BootcampModules1To2 {

    fun getModules(): List<CourseModule> = listOf(module1Networking(), module2Python())

    private fun module1Networking(): CourseModule = CourseModule(
        id = "mod1",
        number = 1,
        title = "Redes e Internet Profundo",
        subtitle = "IPv4/NAT, Modelo TCP/IP, Puertos, DNS, ARP y captura de tráfico",
        category = ModuleCategory.NETWORKING,
        lessons = listOf(
            CourseLesson(
                id = "m1_l1",
                moduleId = "mod1",
                order = 1,
                title = "1. Direccionamiento IPv4, Subredes CIDR y NAT",
                durationMinutes = 12,
                analogy = "Tu red doméstica es un edificio privado con direcciones internas (192.168.1.x) y una sola puerta principal hacia la calle (IP pública). El traductor NAT del módem anota quién pidió cada paquete para devolverlo al cuarto exacto.",
                explanation = "IPv4 usa direcciones de 32 bits divididas en 4 octetos (0..255). La RFC 1918 reserva rangos privados (192.168.0.0/16, 10.0.0.0/8, 172.16.0.0/12) que no son enrutables en Internet. Una máscara /24 (255.255.255.0) fija los primeros 24 bits como identificador de red y deja 8 bits para hosts (256 direcciones: .0 red, .1-.254 usables, .255 broadcast). Para salir a Internet, el router ejecuta NAT (Network Address Translation), traduciendo tu IP privada al exterior.",
                diagram = """
                [Laptop 192.168.1.10] --\
                [Móvil  192.168.1.15] ---> [Módem NAT 192.168.1.254] ===(IP Pública)==> [Internet]
                [Cámara 192.168.1.45] --/      Tabla NAT: :51422 <-> 192.168.1.10
                """.trimIndent(),
                keyTerms = listOf(
                    "Octeto (8 bits)" to "Cada número entre puntos de una IPv4 va de 0 a 255 (2^8 = 256 valores).",
                    "Prefijo /24" to "Indica que 24 bits son la red (192.168.1) y 8 bits identifican dispositivos.",
                    "NAT (Traducción)" to "Permite que decenas de dispositivos en casa compartan una única IP pública."
                ),
                codeOrCommandExample = "ifconfig\nping 192.168.1.254",
                lineByLineBreakdown = listOf(
                    "ifconfig" to "Consulta las interfaces activas (wlan0), tu IP privada actual, máscara de subred y broadcast.",
                    "ping 192.168.1.254" to "Envía paquetes ICMP Echo Request hacia la puerta de enlace para medir latencia y verificar alcance."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Exposición accidental por confusión entre IP privada y pública",
                    incidentScenario = "Un usuario configuró redirección de puertos (Port Forwarding) en su módem creyendo que la IP 192.168.1.45 era privada y nadie externo llegaría. Al mapear el puerto a su IP pública NAT, expuso su cámara interna al mundo.",
                    impact = "Cualquier escáner automático en Internet pudo alcanzar directamente el servicio interno de la cámara.",
                    defenseSteps = listOf(
                        "1. Audita qué interfaces y subredes locales usas con ifconfig / ip.",
                        "2. Verifica que no existan reglas UPnP o Port Forwarding innecesarias en el router.",
                        "3. Mantén el NAT estricto y el Firewall SPI activo para bloquear tráfico entrante no solicitado."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "ping 192.168.1.254",
                    objective = "Ejecuta 'ping 192.168.1.254' (y opcionalmente 'ifconfig') en la Terminal Linux para verificar tu IP local y la respuesta ICMP del Gateway.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("192.168.1.254", "icmp_seq="),
                        requiredInputFragment = "ping",
                        successMessage = "¡Excelente! Verificaste la conectividad ICMP hacia el Gateway 192.168.1.254."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "En la red 192.168.1.0/24, ¿cuál es la dirección reservada de Broadcast para enviar un paquete a todos los hosts?",
                        options = listOf("192.168.1.1", "192.168.1.255", "192.168.1.0"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: .1 es la primera dirección utilizable asignable a un host o router.",
                            "Correcto: En una subred /24, la última dirección (.255) siempre es la dirección de Broadcast.",
                            "Incorrecto: .0 identifica a la red completa, no es la dirección de difusión (broadcast)."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál de las siguientes direcciones pertenece al rango privado RFC 1918?",
                        options = listOf("8.8.8.8", "172.16.40.12", "200.45.12.8"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: 8.8.8.8 es una IP pública enrutable de Google DNS.",
                            "Correcto: 172.16.0.0/12 (172.16.x.x a 172.31.x.x) forma parte de los bloques privados RFC 1918.",
                            "Incorrecto: 200.45.12.8 corresponde a direccionamiento público en Internet."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué función crítica cumple el protocolo NAT dentro de tu módem doméstico?",
                        options = listOf(
                            "Traducir las IPs privadas de tu LAN a una IP pública única al salir a Internet",
                            "Cifrar la contraseña del Wi-Fi con WPA3",
                            "Asignar nombres de dominio como google.com"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: NAT mantiene una tabla de conexiones para compartir la IP pública entre todos los equipos internos.",
                            "Incorrecto: El cifrado inalámbrico corresponde a WPA2/WPA3, no a NAT.",
                            "Incorrecto: La traducción de nombres a IP la realiza el servicio DNS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `ping 192.168.1.254` devuelve `0% pérdida`, ¿qué acabas de demostrar técnicamente?",
                        options = listOf(
                            "Que el servicio HTTPS del router tiene certificado válido",
                            "Que existe conectividad IP bidireccional (ICMP Echo/Reply) entre tu equipo y el Gateway",
                            "Que el puerto 22 SSH está abierto"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Ping usa ICMP en capa de red, no valida certificados TLS/HTTPS.",
                            "Correcto: Ping envía solicitudes ICMP Echo y confirma la respuesta del módem en la capa de red.",
                            "Incorrecto: Ping no inspecciona puertos TCP específicos como el 22; para eso se usa nmap."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuántas direcciones IP utilizables para dispositivos ofrece una máscara /24 (255.255.255.0)?",
                        options = listOf("254 dispositivos", "256 dispositivos", "128 dispositivos"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: De 256 totales (2^8), se restan la IP de red (.0) y la de broadcast (.255), quedando 254.",
                            "Incorrecto: 256 es el total teórico antes de restar dirección de red y broadcast.",
                            "Incorrecto: 128 direcciones corresponden a una subred más pequeña (/25)."
                        )
                    )
                ),
                mentorPrompt = "Explícame con un ejemplo paso a paso cómo funciona la tabla NAT de un router cuando dos celulares en casa visitan la misma página web al mismo tiempo."
            ),
            CourseLesson(
                id = "m1_l2",
                moduleId = "mod1",
                order = 2,
                title = "2. Enrutamiento, Saltos de Red y Modelo TCP/IP",
                durationMinutes = 11,
                analogy = "Enviar un paquete por Internet es como mandar una carta por relevos postales: sale de tu casa al buzón del barrio (Gateway), pasa por centros de distribución (ISP) y llega al destinatario leyendo en cada salto la etiqueta externa.",
                explanation = "El modelo TCP/IP organiza la comunicación en 4 capas: Acceso a Red (Ethernet/Wi-Fi + MAC), Internet (IP e ICMP), Transporte (TCP fiable con 3-way handshake vs UDP rápido sin conexión) y Aplicación (HTTP, DNS, SSH). Cuando envías tráfico fuera de tu subred /24, tu equipo lo entrega siempre al Gateway (192.168.1.254). El campo TTL (Time To Live) de cada paquete IP disminuye en 1 en cada router que cruza; `traceroute` explota ese TTL para revelar cada salto intermedio.",
                diagram = """
                [Capa Aplicación: HTTP / DNS / SSH]
                           |
                [Capa Transporte: TCP (SYN->SYN/ACK->ACK) | UDP]
                           |
                [Capa Internet:   IP Origen/Destino + TTL=64]
                           |
                [Capa Enlace:     Trama Wi-Fi / MAC Destino]
                """.trimIndent(),
                keyTerms = listOf(
                    "TCP 3-Way Handshake" to "Negociación SYN -> SYN-ACK -> ACK que garantiza entrega ordenada.",
                    "UDP" to "Protocolo ligero sin verificación de entrega; usado en DNS y streaming.",
                    "TTL (Time To Live)" to "Contador que evita bucles infinitos de paquetes entre routers."
                ),
                codeOrCommandExample = "traceroute 8.8.8.8\nss -tulnp",
                lineByLineBreakdown = listOf(
                    "traceroute 8.8.8.8" to "Envía paquetes incrementando el TTL (1, 2, 3...) para descubrir cada router en el camino.",
                    "ss -tulnp" to "Lista sockets TCP (-t) y UDP (-u) a la escucha (-l) con puertos numéricos (-n) y procesos (-p)."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Desvío silencioso de ruta (Rogue Gateway) en red compartida",
                    incidentScenario = "En una oficina o café, un equipo no autorizado se anunció como puerta de enlace falsa. El tráfico salía por ese equipo en lugar del router legítimo antes de ir a Internet.",
                    impact = "El atacante pudo observar las rutas, tiempos y tráfico no cifrado antes de reenviarlo.",
                    defenseSteps = listOf(
                        "1. Usa `traceroute` para comprobar que el primer salto siempre sea tu Gateway conocido (192.168.1.254).",
                        "2. Verifica tus conexiones abiertas localmente con `ss -tulnp`.",
                        "3. Exige HTTPS en sitios web y activa aislamiento de clientes en redes de invitados."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "ss -tulnp",
                    objective = "Ejecuta 'ss -tulnp' (y opcionalmente 'traceroute 8.8.8.8') en la Terminal para auditar sockets y puertos locales en escucha.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("LISTEN", "192.168.1.10:22"),
                        requiredInputFragment = "ss",
                        successMessage = "¡Bien hecho! Listaste y auditaste los sockets TCP/UDP activos en tu host."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es el orden exacto de mensajes del apretón de manos (3-Way Handshake) en TCP?",
                        options = listOf("ACK -> SYN -> FIN", "SYN -> SYN-ACK -> ACK", "GET -> POST -> OK"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: FIN se usa para cerrar conexiones, no para iniciarlas.",
                            "Correcto: El cliente envía SYN, el servidor responde SYN-ACK y el cliente confirma con ACK.",
                            "Incorrecto: GET y POST son métodos de capa de aplicación HTTP, no TCP."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué hace `traceroute` utilizando el campo TTL de los paquetes IP?",
                        options = listOf(
                            "Descubre cada router intermedio provocando respuestas ICMP de tiempo excedido en cada salto",
                            "Aumenta la velocidad de descarga del router",
                            "Descifra paquetes TLSv1.3"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Al ir enviando TTL=1, 2, 3..., cada router descarta el paquete y devuelve su IP.",
                            "Incorrecto: Traceroute es una herramienta de diagnóstico, no optimiza ancho de banda.",
                            "Incorrecto: El cifrado TLS no se ve afectado ni descifrado por traceroute."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `ss -tulnp` muestra `0.0.0.0:22` en estado `LISTEN`, ¿qué significa?",
                        options = listOf(
                            "Que el puerto 22 está cerrado por completo",
                            "Que el servicio SSH está aceptando conexiones en todas las interfaces locales",
                            "Que tu equipo está enviando correos SMTP"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: LISTEN indica activamente que un programa está esperando conexiones.",
                            "Correcto: 0.0.0.0:22 LISTEN significa que SSH escucha conexiones entrantes en cualquier interfaz.",
                            "Incorrecto: El puerto 22 corresponde a SSH, mientras SMTP usa el 25."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué DNS suele preferir UDP por encima de TCP para consultas rápidas habituales?",
                        options = listOf(
                            "Porque UDP evita la sobrecarga del 3-way handshake y responde en un solo paquete ida y vuelta",
                            "Porque UDP cifra automáticamente todas las peticiones",
                            "Porque TCP no funciona con direcciones IPv4"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Al no requerir saludo previo ni confirmación compleja, UDP resuelve dominios en milisegundos.",
                            "Incorrecto: UDP estándar no incluye cifrado; para DNS cifrado se usa DoH o DoT.",
                            "Incorrecto: TCP funciona perfectamente sobre IPv4."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En un `traceroute` desde CasaLab_WiFi, ¿qué IP debe aparecer siempre en el Salto 1?",
                        options = listOf("8.8.8.8", "192.168.1.254 (tu Gateway)", "127.0.0.1"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: 8.8.8.8 está fuera de tu casa, varios saltos después del proveedor ISP.",
                            "Correcto: Todo tráfico externo sale primero por tu puerta de enlace local (192.168.1.254).",
                            "Incorrecto: 127.0.0.1 es la interfaz interna loopback del propio dispositivo."
                        )
                    )
                ),
                mentorPrompt = "Explícame con un ejemplo cotidiano la diferencia entre una conexión TCP (con 3-way handshake) y un envío UDP."
            ),
            CourseLesson(
                id = "m1_l3",
                moduleId = "mod1",
                order = 3,
                title = "3. Puertos TCP/UDP y Análisis de Superficie de Ataque",
                durationMinutes = 12,
                analogy = "Cada servicio en ejecución es una puerta numerada del 1 al 65535. Cuantas más puertas innecesarias dejes abiertas y sin llave (como Telnet 23 o paneles 8080), mayor es tu superficie de ataque.",
                explanation = "Los puertos se dividen en bien conocidos (0-1023, ej. 22 SSH, 53 DNS, 80 HTTP, 443 HTTPS), registrados (1024-49151, ej. 3306 MySQL, 8080 HTTP-Alt) y efímeros (49152-65535). En seguridad, 'superficie de ataque' es la suma de todos los puertos expuestos y software detrás de ellos. Un escaneo `nmap -sV` identifica no solo si el puerto responde, sino qué servicio y versión corre allí.",
                diagram = """
                192.168.1.254 (Módem):
                 ├── 53/UDP   [ABIERTO] dnsmasq 2.85  -> Necesario LAN
                 ├── 80/TCP   [ABIERTO] HTTP Admin    -> Sin cifrado
                 ├── 443/TCP  [CERRADO] HTTPS Admin   -> Debería activarse
                 └── 8080/TCP [ABIERTO] WAN Admin     -> RIESGO CRÍTICO externo
                """.trimIndent(),
                keyTerms = listOf(
                    "Superficie de Ataque" to "Conjunto de puertos, servicios y puntos de entrada expuestos.",
                    "Estado OPEN vs FILTERED" to "OPEN acepta conexión; FILTERED indica que un firewall descarta paquetes.",
                    "Banner Grabbing (-sV)" to "Técnica para leer qué software y versión escucha en un puerto."
                ),
                codeOrCommandExample = "nmap -sV 192.168.1.45\nnmap -sV 192.168.1.254",
                lineByLineBreakdown = listOf(
                    "nmap -sV 192.168.1.45" to "Sonfea la cámara IoT y detecta los banners de Telnet (23) y video RTSP (554).",
                    "nmap -sV 192.168.1.254" to "Audita los puertos del router para localizar el panel HTTP (80) y WAN remota (8080)."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Botnet Mirai comprometiendo cámaras por Telnet (Puerto 23)",
                    incidentScenario = "En 2016, cientos de miles de cámaras IoT y routers domésticos tenían el puerto 23 (Telnet) abierto hacia Internet con contraseñas de fábrica.",
                    impact = "El malware Mirai escaneó masivamente el puerto 23, entró en segundos y usó esos equipos para tumbar servicios mundiales.",
                    defenseSteps = listOf(
                        "1. Escanea tus equipos IoT locales con `nmap -sV <ip>` para detectar Telnet (23) o FTP (21).",
                        "2. Desactiva Telnet y sustitúyelo por SSH (22) o HTTPS (443) solo en LAN.",
                        "3. Aísla los equipos IoT en una red separada y bloquea el puerto 23 en el Firewall."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "nmap -sV 192.168.1.45",
                    objective = "Ejecuta 'nmap -sV 192.168.1.45' para identificar el servicio de alto riesgo abierto en la Cámara del Pasillo.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("23/TCP", "telnetd"),
                        requiredInputFragment = "nmap",
                        successMessage = "¡Correcto! Detectaste el puerto 23/TCP (telnetd) expuesto en la cámara IoT."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué diferencia existe entre que nmap reporte un puerto como `abierto` frente a `filtrado/cerrado`?",
                        options = listOf(
                            "Abierto significa que un servicio escucha activamente; filtrado/cerrado impide establecer sesión",
                            "Filtrado significa que el equipo está apagado por falta de batería",
                            "Son términos equivalentes"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Un puerto abierto responde aceptando tráfico hacia un servicio; cerrado/filtrado rechaza o descarta.",
                            "Incorrecto: Un host encendido con firewall puede mostrar todos sus puertos como filtrados.",
                            "Incorrecto: Tienen significados técnicos distintos en auditoría de red."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál de estos pares de puertos corresponde a protocolos en texto plano que deben evitarse para administración?",
                        options = listOf("22 (SSH) y 443 (HTTPS)", "23 (Telnet) y 21 (FTP)", "53 (DNS) y 67 (DHCP)"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: SSH y HTTPS cifran todas las credenciales y datos en tránsito.",
                            "Correcto: Tanto Telnet (23) como FTP (21) envían usuario y contraseña sin cifrado.",
                            "Incorrecto: DNS y DHCP son servicios base de infraestructura LAN, no protocolos de login remoto."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Para qué sirve el parámetro `-sV` en el comando `nmap -sV 192.168.1.254`?",
                        options = listOf(
                            "Para apagar el router automáticamente",
                            "Para consultar la versión y servicio concreto que responde en cada puerto abierto",
                            "Para borrar la caché ARP"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Nmap es una herramienta de descubrimiento, no apaga routers.",
                            "Correcto: `-sV` realiza detección de servicios y versiones sobre los puertos hallados.",
                            "Incorrecto: La caché ARP no se modifica con `-sV`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si auditas tu router y ves `8080/TCP abierto (WAN Admin)`, ¿cuál es el riesgo principal?",
                        options = listOf(
                            "Que el panel de configuración del módem pueda ser alcanzado desde Internet",
                            "Que la televisión pierda señal HDMI",
                            "Que el DNS local deje de resolver nombres"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La administración remota en 8080 expone el login de tu router a atacantes externos.",
                            "Incorrecto: El puerto 8080 de red no guarda relación con HDMI.",
                            "Incorrecto: DNS utiliza el puerto 53."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué estrategia sigue el principio de 'menor superficie de ataque' en un servidor o router?",
                        options = listOf(
                            "Abrir los 65535 puertos por compatibilidad",
                            "Mantener activos únicamente los puertos estrictamente necesarios y cifrados",
                            "Cambiar el puerto 23 al 24 sin apagar el servicio"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Abrir puertos innecesarios multiplica los vectores de intrusión.",
                            "Correcto: Cerrar puertos superfluos y cifrar los necesarios reduce al mínimo las vulnerabilidades.",
                            "Incorrecto: Cambiar solo el número ('seguridad por oscuridad') no cifra ni corrige el protocolo."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo funciona el principio de reducción de superficie de ataque usando el ejemplo de los puertos de una cámara IoT y un router."
            ),
            CourseLesson(
                id = "m1_l4",
                moduleId = "mod1",
                order = 4,
                title = "4. Capa de Enlace: MAC, Tabla ARP y Ataques ARP Spoofing",
                durationMinutes = 12,
                analogy = "En la sala de tu casa todos gritan: '¿Quién tiene la IP 192.168.1.254?' y el router responde 'Yo, mi huella física MAC es A4:2B:8C...'. Si un impostor grita más rápido una MAC falsa, intercepta las cartas antes que el router.",
                explanation = "Dentro de una misma LAN, los dispositivos no se entregan paquetes por IP sino por dirección física MAC (48 bits en hexadecimal, donde los primeros 3 bytes identifican al fabricante u OUI). El protocolo ARP (Address Resolution Protocol) traduce IPs a MACs y guarda esa pareja en memoria temporal (`arp -a`). Como ARP no autentica respuestas, un atacante ya dentro del Wi-Fi puede enviar respuestas falsas (ARP Spoofing / MitM) para hacerse pasar por el módem.",
                diagram = """
                Flujo Normal:     [Laptop] ---> ARP: ¿IP .254? ---> [Router A4:2B:8C:10:00:FE]
                ARP Spoofing:     [Intruso .88] envía "Yo soy .254, MAC DE:AD:BE:EF:42:99"
                                  [Laptop] -> envía tráfico a [Intruso] -> [Router]
                """.trimIndent(),
                keyTerms = listOf(
                    "Dirección MAC" to "Identificador físico de 6 pares hexadecimales (ej. DC:A6:32:4F:91:02).",
                    "OUI (Fabricante)" to "Los primeros 3 octetos de la MAC indican la marca (Google, Dell, Samsung).",
                    "ARP Spoofing (MitM)" to "Suplantar la MAC del Gateway en la tabla ARP local para interceptar tráfico."
                ),
                codeOrCommandExample = "arp -a",
                lineByLineBreakdown = listOf(
                    "arp -a" to "Muestra todas las parejas IP <-> MAC almacenadas en tu equipo junto al fabricante asociado."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Interceptación Man-in-the-Middle (MitM) en red Wi-Fi compartida",
                    incidentScenario = "Un huésped no autorizado conectado a la red capturó sesiones HTTP mediante ARP Spoofing engañando tanto a una laptop como al módem.",
                    impact = "Cualquier inicio de sesión sin HTTPS viajó por el equipo intermediario quedando expuesto.",
                    defenseSteps = listOf(
                        "1. Revisa periódicamente `arp -a` buscando MACs desconocidas o IPs duplicando la MAC del router.",
                        "2. Activa Aislamiento de Clientes (AP Isolation) y separa invitados/IoT.",
                        "3. Usa siempre HTTPS (HSTS) para que ni un atacante MitM pueda leer datos cifrados."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "arp -a",
                    objective = "Ejecuta 'arp -a' para inspeccionar las direcciones MAC de CasaLab_WiFi y localizar la MAC anómala (DE:AD:BE:EF:42:99) del equipo .88.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("DE:AD:BE:EF:42:99", "192.168.1.88"),
                        requiredInputFragment = "arp",
                        successMessage = "¡Localizado! Identificaste la MAC sospechosa asociada a 192.168.1.88 en la tabla ARP."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué parte de una dirección MAC como `94:65:2D:7A:11:34` identifica al fabricante de la tarjeta de red?",
                        options = listOf(
                            "Los primeros tres octetos (OUI: 94:65:2D)",
                            "El último par hexadecimal (:34)",
                            "La máscara de subred"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los primeros 24 bits (3 octetos) forman el OUI asignado oficialmente a cada fabricante.",
                            "Incorrecto: Los últimos 3 octetos identifican de forma única a la interfaz dentro de ese fabricante.",
                            "Incorrecto: La máscara de subred pertenece a IPv4, no a la dirección MAC."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué el protocolo ARP tradicional es vulnerable a suplantación (ARP Spoofing)?",
                        options = listOf(
                            "Porque acepta respuestas ARP sin verificar criptográficamente la identidad de quien responde",
                            "Porque solo funciona con cables Ethernet largos",
                            "Porque utiliza contraseñas de 4 dígitos"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: ARP es un protocolo sin estado ni autenticación; un host acepta actualizaciones ARP no solicitadas.",
                            "Incorrecto: Funciona tanto en Ethernet como en redes Wi-Fi.",
                            "Incorrecto: ARP no usa contraseñas ni PINs."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si al ejecutar `arp -a` ves la misma dirección MAC asociada tanto a `192.168.1.254` (Gateway) como a `192.168.1.88`, ¿qué debes sospechar?",
                        options = listOf(
                            "Un posible ataque Man-in-the-Middle por envenenamiento ARP",
                            "Que el servicio DNS está acelerado",
                            "Que la batería del router está llena"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Dos IPs distintas compartiendo la MAC del Gateway es un síntoma clásico de ARP Spoofing.",
                            "Incorrecto: No tiene relación con optimización de DNS.",
                            "Incorrecto: Los routers domésticos normalmente no reportan estado de batería por ARP."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Incluso si alguien logra ubicarse en medio de tu red LAN mediante ARP Spoofing, ¿qué protege tus contraseñas web?",
                        options = listOf(
                            "El cifrado extremo a extremo HTTPS (TLS)",
                            "Desactivar el brillo automático del teléfono",
                            "Cambiar el nombre de tu carpeta personal"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: TLS cifra los datos desde tu navegador hasta el servidor web, haciendo ilegible el tráfico interceptado.",
                            "Incorrecto: El brillo de pantalla no interviene en la red.",
                            "Incorrecto: Los nombres locales de archivos no protegen la red."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué significa encontrar `MAC aleatoria` o un fabricante no reconocido en tu red doméstica?",
                        options = listOf(
                            "Un equipo moderno con privacidad MAC o un dispositivo externo que debes verificar y, si no es tuyo, bloquear",
                            "Un error obligatorio del sistema operativo Android",
                            "Que tu Wi-Fi está operando en modo WEP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Puede ser privacidad MAC de un teléfono conocido o un intruso real; siempre conviene contrastarlo en el router.",
                            "Incorrecto: No es un fallo del sistema, es una propiedad de la interfaz o adaptador.",
                            "Incorrecto: La MAC pertenece a Capa 2 independientemente del cifrado WEP/WPA3."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo funciona ARP Spoofing de forma visual y cómo HTTPS evita que un atacante lea mis claves si está en el mismo Wi-Fi."
            ),
            CourseLesson(
                id = "m1_l5",
                moduleId = "mod1",
                order = 5,
                title = "5. DNS Profundo y Análisis de Paquetes (HTTP vs TLS)",
                durationMinutes = 12,
                analogy = "DNS es la guía telefónica y `tcpdump` es un micrófono en el cable: si hablas por HTTP normal, cualquiera escucha tus claves; si usas HTTPS (TLS), solo escuchan ruido cifrado imposible de leer.",
                explanation = "Al abrir una web, primero preguntas al servidor DNS configurado en tu módem (puerto 53) qué IP tiene ese nombre (`nslookup` / `dig`). Si alguien altera los DNS del router (DNS Hijacking), puede enviarte a un servidor falso sin que notes el cambio de URL. Una vez resuelta la IP, al capturar paquetes (`tcpdump`), observas la diferencia abismal entre tráfico HTTP puerto 80 (texto plano legible) y HTTPS puerto 443 (cifrado TLSv1.3 AES-GCM).",
                diagram = """
                1) Consulta DNS (53/UDP): [Laptop] --"¿casita.local?"--> [DNS 192.168.1.254] -> 192.168.1.254
                2) Paquete HTTP  (80/TCP):  POST /login -> "user=admin&pass=admin"   [VISIBLE]
                3) Paquete HTTPS (443/TCP): TLSv1.3     -> 9f4a88c1e0b2...            [CIFRADO]
                """.trimIndent(),
                keyTerms = listOf(
                    "DNS Hijacking" to "Cambiar los servidores DNS del router para redirigir dominios legítimos a sitios falsos.",
                    "tcpdump" to "Analizador de paquetes en consola para inspeccionar tráfico de red en tiempo real.",
                    "TLSv1.3" to "Protocolo criptográfico moderno que protege confidencialidad e integridad en HTTPS."
                ),
                codeOrCommandExample = "nslookup casita.local\ntcpdump",
                lineByLineBreakdown = listOf(
                    "nslookup casita.local" to "Verifica qué servidor DNS responde (#53) y qué dirección IP devuelve para el dominio.",
                    "tcpdump" to "Captura paquetes simulados en wlan0 exponiendo credenciales HTTP en texto plano frente a tráfico cifrado TLS."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Campaña masiva de DNS Hijacking en routers con clave por defecto",
                    incidentScenario = "En 2019-2020 atacantes usaron scripts automatizados para entrar a miles de routers domésticos con `admin/admin` y cambiar su DNS primario hacia servidores maliciosos.",
                    impact = "Al escribir la dirección real de su banco, los usuarios eran dirigidos silenciosamente a páginas clonadas.",
                    defenseSteps = listOf(
                        "1. Cambia las credenciales de tu módem y desactiva la gestión remota WAN.",
                        "2. Comprueba con `nslookup` o `dig` que tu DNS apunte al Gateway (192.168.1.254) o un DNS confiable (1.1.1.1 / 9.9.9.9).",
                        "3. Verifica con `tcpdump` que nunca envíes contraseñas por puertos HTTP (80) sin cifrar."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "tcpdump",
                    objective = "Ejecuta 'nslookup casita.local' y 'tcpdump' en la Terminal para observar cómo viajan credenciales en HTTP (puerto 80) frente a HTTPS TLSv1.3 (puerto 443).",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("TEXTO PLANO", "TLSv1.3"),
                        requiredInputFragment = "tcpdump",
                        successMessage = "¡Excelente análisis! Comprobaste en captura de paquetes por qué HTTP expone claves y TLS las protege."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "En un ataque de DNS Hijacking sobre un módem doméstico, ¿qué cambia el atacante exactamente?",
                        options = listOf(
                            "Las direcciones IP de los servidores DNS configurados dentro del router",
                            "El color de los LEDs del router",
                            "La dirección MAC de fábrica del teléfono"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Al cambiar el DNS del módem, todas las consultas de nombres de la casa reciben IPs controladas por el atacante.",
                            "Incorrecto: Los indicadores físicos no participan en la resolución DNS.",
                            "Incorrecto: La MAC no define cómo se resuelven los dominios."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Al observar una captura `tcpdump` en el puerto 80 (HTTP), ¿qué peligro ves inmediatamente?",
                        options = listOf(
                            "Que los parámetros de formularios (`user=admin&pass=admin`) viajan legibles en texto plano",
                            "Que los paquetes no tienen dirección IP",
                            "Que la captura bloquea la red para siempre"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: HTTP sin TLS no cifra la carga útil, por lo que cualquier sniffer en la red la lee.",
                            "Incorrecto: Todo paquete HTTP sobre TCP/IP posee cabecera IP origen y destino.",
                            "Incorrecto: `tcpdump` escucha de forma pasiva sin interrumpir el flujo."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué el tráfico en el puerto 443 usando TLSv1.3 evita el robo pasivo de contraseñas?",
                        options = listOf(
                            "Porque cifra el contenido con llaves simétricas temporales negociadas de forma segura",
                            "Porque comprime el texto a formato ZIP",
                            "Porque solo funciona con cables de fibra óptica"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: TLS autentica el servidor con certificados y cifra los datos de aplicación (AES-GCM/ChaCha20).",
                            "Incorrecto: La compresión ZIP no ofrece confidencialidad.",
                            "Incorrecto: TLS funciona sobre Wi-Fi, datos móviles y cualquier medio."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `nslookup casita.local` muestra `Servidor DNS: 192.168.1.254#53`, ¿qué indica el `#53`?",
                        options = listOf(
                            "El puerto UDP/TCP 53 donde atiende el servicio DNS del módem",
                            "Que hay 53 dispositivos conectados",
                            "La versión del sistema operativo"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `nslookup` indica el puerto estándar 53 tras el símbolo `#`.",
                            "Incorrecto: No es un contador de dispositivos.",
                            "Incorrecto: No corresponde a la versión del OS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es la mejor defensa preventiva contra el secuestro de DNS en el hogar?",
                        options = listOf(
                            "Proteger el acceso admin del módem (clave fuerte + sin WAN) y verificar que tus DNS sean los oficiales",
                            "Dejar `admin/admin` para recordar la clave fácilmente",
                            "Navegar únicamente usando direcciones HTTP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Si nadie externo ni interno sin clave puede entrar al panel, no podrán alterar tu DNS.",
                            "Incorrecto: Las credenciales por defecto son la vía principal de DNS Hijacking doméstico.",
                            "Incorrecto: HTTP facilita manipulación e interceptación de tráfico."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo verificaría con `nslookup` y `tcpdump` si mi tráfico en una red local está siendo desviado o expuesto en texto plano."
            )
        )
    )

    private fun module2Python(): CourseModule = CourseModule(
        id = "mod2",
        number = 2,
        title = "Python para Ciberseguridad",
        subtitle = "Tipos, listas, diccionarios, funciones, manejo de errores y automatización",
        category = ModuleCategory.PYTHON,
        lessons = listOf(
            CourseLesson(
                id = "m2_l1",
                moduleId = "mod2",
                order = 1,
                title = "1. Tipos de Datos, Strings y Parsing de IPs",
                durationMinutes = 11,
                analogy = "Cuando lees un archivo de red o un log en bruto, todo llega como una cadena de texto larga. Saber cortar, limpiar y validar cadenas en Python es como usar un bisturí para extraer la IP exacta sin errores.",
                explanation = "Python maneja strings (`str`), enteros (`int`), decimales (`float`) y booleanos (`bool`). En seguridad automatizada recibimos líneas sucias con espacios o saltos (`\"  192.168.1.88  \"`). Métodos como `.strip()`, `.split('.')` y `f-strings` permiten limpiar datos, separar los 4 octetos de una IPv4 y verificar si están en rango 0..255 antes de pasarlos a otra herramienta.",
                diagram = """
                Entrada cruda: "  192.168.1.88  "
                      |  .strip()
                      v
                "192.168.1.88"  --(.split('.'))-->  ["192", "168", "1", "88"]
                                                         | len == 4 & 0..255?
                                                         v
                                                   [IP VÁLIDA]
                """.trimIndent(),
                keyTerms = listOf(
                    ".strip()" to "Elimina espacios en blanco y saltos de línea al inicio y final.",
                    ".split('.')" to "Divide un texto usando '.' y devuelve una lista con los fragmentos.",
                    "int(texto)" to "Convierte una cadena numérica en entero para hacer comparaciones."
                ),
                codeOrCommandExample = """
                entrada = "  192.168.1.88  "
                ip_limpia = entrada.strip()
                octetos = ip_limpia.split(".")
                print("IP limpia:", ip_limpia)
                print("Octetos:", octetos, "| Total:", len(octetos))
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "entrada = \"  192.168.1.88  \"" to "Guarda una cadena con espacios sobrantes simulando un registro sucio.",
                    "ip_limpia = entrada.strip()" to "Limpia los espacios extremos para evitar fallos al comparar IPs.",
                    "octetos = ip_limpia.split(\".\")" to "Separa la IP por cada punto generando una lista de 4 elementos.",
                    "print(...)" to "Muestra en consola la IP depurada y la cantidad de octetos."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Fallo silencioso de firewall por espacios invisibles en listas de bloqueo",
                    incidentScenario = "Un script de automatización leía IPs sospechosas de un reporte con espacios al final (`\"192.168.1.88 \"`). Al compararlas con `==`, nunca coincidían con los registros del firewall.",
                    impact = "El intruso siguió conectado porque el filtro de cadenas no normalizó los datos.",
                    defenseSteps = listOf(
                        "1. Aplica siempre `.strip()` a cualquier entrada externa (logs, usuarios, IPs).",
                        "2. Verifica la estructura exacta (`len(octetos) == 4`) antes de procesar.",
                        "3. Escribe salidas claras para auditar qué valores procesó tu script."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Limpia la IP, sepárala en octetos y verifica que tenga 4 partes
ip_cruda = "   192.168.1.88   "
ip = ip_cruda.strip()
octetos = ip.split(".")

print("IP normalizada:", ip)
print("Octetos:", octetos)
print("Es IPv4 de 4 octetos:", len(octetos) == 4)
""",
                    objective = "Ejecuta el script en Python para normalizar la IP cruda, dividir sus 4 octetos e imprimir 'IP normalizada: 192.168.1.88' y 'Es IPv4 de 4 octetos: True'.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("IP normalizada: 192.168.1.88", "True"),
                        requiredInputFragment = "split",
                        successMessage = "¡Correcto! Normalizaste la cadena y validaste la estructura de 4 octetos IPv4."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué devuelve `\"192.168.1.10\".split(\".\")` en Python?",
                        options = listOf(
                            "Una lista de strings: ['192', '168', '1', '10']",
                            "Un único número entero 192168110",
                            "Un error de sintaxis"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `.split('.')` divide el texto en cada punto y retorna una lista de 4 cadenas.",
                            "Incorrecto: `.split()` siempre produce una lista de cadenas.",
                            "Incorrecto: Es sintaxis completamente válida en Python."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué es obligatorio usar `.strip()` antes de comparar una IP leída de un archivo de texto?",
                        options = listOf(
                            "Para eliminar saltos de línea (\\n) o espacios ocultos que harían fallar la comparación",
                            "Para cifrar la IP en SHA-256",
                            "Para convertir el texto a binario"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `\"192.168.1.1\" != \"192.168.1.1\\n\"`, por lo que `.strip()` evita falsos negativos.",
                            "Incorrecto: `.strip()` solo recorta espacios/saltos en los extremos.",
                            "Incorrecto: No realiza conversión binaria."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `octetos = ['192', '168', '1']`, ¿qué valor devuelve `len(octetos) == 4`?",
                        options = listOf("True", "False", "4"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: La lista solo tiene 3 elementos.",
                            "Correcto: `len(octetos)` vale 3, y `3 == 4` evalúa a `False`.",
                            "Incorrecto: `len(...) == 4` es una comparación booleana, no devuelve un número."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué función convierte el texto `'254'` al entero `254` para comprobar si `0 <= valor <= 255`?",
                        options = listOf("str('254')", "int('254')", "len('254')"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: `str()` devuelve otra cadena de texto.",
                            "Correcto: `int()` transforma la cadena numérica en entero operable matemáticamente.",
                            "Incorrecto: `len('254')` devolvería 3 (cantidad de dígitos)."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué tipo de dato representa el resultado de una verificación como `puerto_abierto = True`?",
                        options = listOf("Booleano (bool)", "Lista (list)", "Diccionario (dict)"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `True` y `False` son valores booleanos esenciales para tomar decisiones.",
                            "Incorrecto: Las listas van entre corchetes `[]`.",
                            "Incorrecto: Los diccionarios usan llaves `{}` con clave:valor."
                        )
                    )
                ),
                mentorPrompt = "Explícame por qué en Python hay que convertir texto a `int()` cuando validamos octetos de una dirección IPv4."
            ),
            CourseLesson(
                id = "m2_l2",
                moduleId = "mod2",
                order = 2,
                title = "2. Listas, Conjuntos (Sets) y Filtrado de IPs",
                durationMinutes = 12,
                analogy = "Una lista es una fila donde puede haber nombres repetidos; un conjunto (`set`) es una lista VIP sin duplicados donde comprobar si alguien está dentro toma un instante sin importar cuántos haya.",
                explanation = "Al procesar miles de líneas de registro, una misma IP puede aparecer cientos de veces. Convertir una lista a `set()` elimina duplicados en O(1) promedio por búsqueda y permite usar operaciones matemáticas de conjuntos como diferencia (`ips_escaneo - lista_blanca`) para detectar al instante equipos no autorizados en la red.",
                diagram = """
                Escaneo (con repetidos): ["192.168.1.10", "192.168.1.88", "192.168.1.88"]
                               |  set(...)
                               v
                Únicas: {"192.168.1.10", "192.168.1.88"}  -  Conocidas: {"192.168.1.10"}
                               |  diferencia de conjuntos (-)
                               v
                Intrusos: {"192.168.1.88"}
                """.trimIndent(),
                keyTerms = listOf(
                    "set()" to "Colección desordenada sin duplicados y búsqueda ultrarrápida.",
                    "List Comprehension" to "Sintaxis compacta `[x for x in lista if condicion]` para filtrar datos.",
                    "Diferencia (A - B)" to "Devuelve elementos presentes en A que NO están en la lista blanca B."
                ),
                codeOrCommandExample = """
                escaneo = ["192.168.1.10", "192.168.1.88", "192.168.1.88", "192.168.1.254"]
                autorizadas = {"192.168.1.10", "192.168.1.254"}
                intrusos = set(escaneo) - autorizadas
                print("IPs no autorizadas:", intrusos)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "escaneo = [...]" to "Lista cruda simulando múltiples detecciones repetidas en la subred.",
                    "autorizadas = {...}" to "Conjunto (set) con las IPs de confianza que sí pertenecen al hogar.",
                    "intrusos = set(escaneo) - autorizadas" to "Elimina repetidos con set() y resta las autorizadas para aislar intrusos.",
                    "print(...)" to "Imprime las direcciones desconocidas halladas."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Detección rápida de escaneos masivos entre miles de registros",
                    incidentScenario = "Un analizador tardaba minutos recorriendo listas gigantes con bucles anidados para hallar IPs fuera de la lista blanca corporativa.",
                    impact = "La alerta de intrusión llegaba demasiado tarde tras saturarse el script.",
                    defenseSteps = listOf(
                        "1. Almacena tu lista blanca (allowlist) en un `set()` en lugar de una lista.",
                        "2. Deduplica las IPs observadas con `set()` antes de lanzar alertas.",
                        "3. Utiliza comprensión de listas para filtrar solo las IPs externas o sospechosas."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Usa set() y diferencia para encontrar únicamente las IPs intrusas
capturadas = ["192.168.1.10", "192.168.1.15", "192.168.1.88", "192.168.1.88", "192.168.1.254"]
blanca = {"192.168.1.10", "192.168.1.15", "192.168.1.254"}

sospechosas = sorted(list(set(capturadas) - blanca))
print("Total únicas:", len(set(capturadas)))
print("Sospechosas:", sospechosas)
""",
                    objective = "Ejecuta el script para deduplicar las IPs capturadas y filtrar la IP sospechosa ('192.168.1.88') usando diferencia de conjuntos.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Total únicas: 4", "192.168.1.88"),
                        requiredInputFragment = "set(",
                        successMessage = "¡Excelente! Aplicaste conjuntos (set) para deduplicar y aislar IPs sospechosas."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué ventaja clave aporta `set()` frente a una lista `[]` cuando manejas 50,000 IPs en Python?",
                        options = listOf(
                            "Elimina duplicados automáticamente y verificar pertenencia (`ip in blanca`) es casi instantáneo",
                            "Ordena las IPs alfabéticamente de forma obligatoria",
                            "Permite guardar claves y valores como un diccionario"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los sets usan tablas hash internas, evitando duplicados y búsquedas lentas.",
                            "Incorrecto: Un set no garantiza orden; para ordenar se usa `sorted()`.",
                            "Incorrecto: Para clave-valor se emplean diccionarios (`dict`)."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `A = {'192.168.1.10', '192.168.1.88'}` y `B = {'192.168.1.10'}`, ¿qué produce `A - B`?",
                        options = listOf("{'192.168.1.10'}", "{'192.168.1.88'}", "set() vacío"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: .10 está en B, así que la diferencia lo descarta.",
                            "Correcto: `A - B` conserva únicamente los elementos presentes en A que faltan en B.",
                            "Incorrecto: .88 permanece como elemento restante."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué hace `[ip for ip in lista if ip.startswith('192.168.')]`?",
                        options = listOf(
                            "Crea una nueva lista filtrando solo las IPs que empiezan por '192.168.'",
                            "Borra todas las IPs de la memoria RAM",
                            "Convierte las IPs a puertos TCP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Es una list comprehension que filtra elementos que cumplen una condición.",
                            "Incorrecto: Construye una lista filtrada sin destruir otros datos.",
                            "Incorrecto: No transforma IPs en puertos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuántos elementos quedan tras ejecutar `len(set(['10.0.0.1', '10.0.0.1', '10.0.0.2']))`?",
                        options = listOf("3", "2", "1"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: `set()` elimina la repetición de `'10.0.0.1'`.",
                            "Correcto: Quedan solo 2 elementos únicos: '10.0.0.1' y '10.0.0.2'.",
                            "Incorrecto: '10.0.0.2' es distinto y también se conserva."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En auditoría de red, ¿para qué usamos `sorted(...)` antes de imprimir un conjunto de IPs?",
                        options = listOf(
                            "Para mostrar los resultados en un orden legible y consistente",
                            "Para borrar los elementos impares",
                            "Para abrir puertos en el firewall"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Como los `set` no tienen orden fijo, `sorted()` genera una lista ordenada para reportes.",
                            "Incorrecto: No elimina elementos.",
                            "Incorrecto: `sorted()` solo ordena colecciones en memoria."
                        )
                    )
                ),
                mentorPrompt = "Explícame cuándo usar listas `[]` frente a conjuntos `set()` en scripts de análisis de seguridad."
            ),
            CourseLesson(
                id = "m2_l3",
                moduleId = "mod2",
                order = 3,
                title = "3. Diccionarios y Bucles: Auditoría de Puertos",
                durationMinutes = 13,
                analogy = "Un diccionario `{}` es como un tablero de etiquetas clave-valor: buscas el número de puerto `23` y te devuelve al instante `'Telnet (Texto plano)'` sin recorrer listas manualmente.",
                explanation = "Los diccionarios mapean claves únicas a valores (`{22: 'SSH', 23: 'Telnet'}`). Combinando `.items()` con bucles `for` y condiciones `if/elif/else`, creas motores de clasificación automáticos. Además, `.get(clave, 0)` es esencial en ciberseguridad para contar eventos (como intentos fallidos o puertos abiertos) sin lanzar errores `KeyError` si la clave aún no existe.",
                diagram = """
                puertos_router = {23: "Telnet", 80: "HTTP", 443: "HTTPS"}
                         |
                for puerto, servicio in puertos_router.items():
                   ├── si puerto in [23, 8080]  -> [CRÍTICO]
                   ├── si puerto == 80          -> [MEDIO]
                   └── en otro caso             -> [OK]
                """.trimIndent(),
                keyTerms = listOf(
                    "dict.items()" to "Itera al mismo tiempo sobre cada clave (puerto) y valor (servicio).",
                    "dict.get(k, defecto)" to "Lee una clave de forma segura devolviendo un valor por defecto si no existe.",
                    "if / elif / else" to "Estructura ramificada para clasificar niveles de riesgo."
                ),
                codeOrCommandExample = """
                puertos = {23: "Telnet", 53: "DNS", 80: "HTTP", 443: "HTTPS", 8080: "WAN-Admin"}
                criticos = {23, 8080}
                for p, srv in puertos.items():
                    if p in criticos:
                        print("[ALERTA]", p, srv)
                    else:
                        print("[OK]", p, srv)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "puertos = {23: ...}" to "Define un diccionario asociando número de puerto con nombre del servicio.",
                    "criticos = {23, 8080}" to "Conjunto con los puertos considerados peligrosos en el módem.",
                    "for p, srv in puertos.items():" to "Desempaqueta cada pareja puerto (`p`) y servicio (`srv`).",
                    "if p in criticos:" to "Evalúa pertenencia en O(1) para emitir alerta o confirmación OK."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Auditoría automatizada de inventarios IoT antes de desplegar en oficina",
                    incidentScenario = "Un equipo de soporte conectaba docenas de sensores nuevos y omitía revisar manualmente sus puertos abiertos.",
                    impact = "Varios sensores incluían Telnet y HTTP sin cifrar activos por defecto.",
                    defenseSteps = listOf(
                        "1. Modela los puertos hallados como un diccionario `{puerto: servicio}` en Python.",
                        "2. Define una política clara de puertos prohibidos (`{21, 23, 8080, 4444}`).",
                        "3. Genera reportes automáticos clasificando `[ALERTA]` vs `[OK]` antes de aprobar el dispositivo."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Clasifica los puertos del router en [CRÍTICO], [MEDIO] y [SEGURO]
puertos_router = {23: "Telnet", 53: "DNS", 80: "HTTP", 443: "HTTPS", 8080: "WAN-Admin"}
criticos = {23, 8080}

total_alertas = 0
for puerto, servicio in puertos_router.items():
    if puerto in criticos:
        print("[CRÍTICO]", puerto, "->", servicio)
        total_alertas += 1
    elif puerto == 80:
        print("[MEDIO]", puerto, "->", servicio)
    else:
        print("[SEGURO]", puerto, "->", servicio)

print("Alertas críticas:", total_alertas)
""",
                    objective = "Ejecuta el auditor de puertos en Python y verifica que identifique exactamente 2 alertas críticas (23 y 8080).",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[CRÍTICO] 23", "[CRÍTICO] 8080", "Alertas críticas: 2"),
                        requiredInputFragment = "items()",
                        successMessage = "¡Perfecto! Tu script recorrió el diccionario y clasificó los puertos riesgosos."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué conviene usar `conteo.get(ip, 0) + 1` al contar fallos en un diccionario?",
                        options = listOf(
                            "Porque si la IP aparece por primera vez no lanza `KeyError` y parte desde 0",
                            "Porque borra automáticamente las IPs viejas",
                            "Porque ordena las IPs de mayor a menor"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `.get(clave, 0)` devuelve 0 si la clave no existía aún, evitando excepciones.",
                            "Incorrecto: No elimina claves del diccionario.",
                            "Incorrecto: No ordena el diccionario."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Al recorrer `for p, s in puertos.items():`, ¿qué representan `p` y `s`?",
                        options = listOf(
                            "El índice numérico y la longitud de la lista",
                            "La clave y el valor de cada entrada del diccionario",
                            "Dos listas independientes"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Para índices y valores de listas se usa `enumerate()`, no `.items()`.",
                            "Correcto: `.items()` entrega tuplas `(clave, valor)` en cada iteración.",
                            "Incorrecto: Son las variables desempaquetadas de cada entrada del diccionario."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En una cadena `if ... elif ... else`, si se cumple el primer `if`, ¿se evalúa el `elif`?",
                        options = listOf(
                            "Sí, siempre se ejecutan todas las ramas",
                            "No, Python salta el resto de la estructura al entrar en la primera rama verdadera",
                            "Solo si `elif` es verdadero también"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: `if/elif/else` es mutuamente excluyente.",
                            "Correcto: Solo se ejecuta el primer bloque cuya condición sea verdadera.",
                            "Incorrecto: Ni siquiera se evalúa la condición de `elif` tras cumplirse `if`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es la forma correcta de acceder al servicio del puerto 443 en `srv = {443: 'HTTPS'}`?",
                        options = listOf("srv[443]", "srv(443)", "srv.443"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los diccionarios se indexan por clave usando corchetes `srv[443]`.",
                            "Incorrecto: Los paréntesis invocan funciones, no indexan diccionarios.",
                            "Incorrecto: Python no accede a claves numéricas con notación de punto."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si un diccionario guarda `{ '192.168.1.88': 4 }` (IP -> fallos), ¿qué condición detecta fuerza bruta (>= 3 fallos)?",
                        options = listOf("if fallos >= 3:", "if fallos == 'admin':", "if len(fallos) > 0:"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Compara el contador numérico entero contra el umbral de 3 intentos.",
                            "Incorrecto: El valor del contador es un entero, no el string `'admin'`.",
                            "Incorrecto: `len()` no aplica sobre un entero."
                        )
                    )
                ),
                mentorPrompt = "Muéstrame cómo usar un diccionario contador con `.get()` en Python para detectar qué IP hizo más intentos fallidos."
            ),
            CourseLesson(
                id = "m2_l4",
                moduleId = "mod2",
                order = 4,
                title = "4. Funciones Modulares y Validación de Contraseñas",
                durationMinutes = 13,
                analogy = "Una función `def` es una máquina etiquetada: metes una contraseña por un extremo, evalúa sus reglas internamente y te devuelve un veredicto reutilizable sin copiar y pegar código.",
                explanation = "El código profesional en seguridad se organiza en funciones pequeñas con entrada clara (parámetros) y salida definida (`return`). Para validar contraseñas medimos longitud (`len()`), diversidad de caracteres mediante expresiones generadoras (`any(c.isupper() for c in clave)`) y rechazo de listas negras (`clave.lower() in comunes`). Así puedes testear decenas de políticas en un instante.",
                diagram = """
                 [clave] ---> def evaluar_clave(clave):
                                ├── len >= 12?          (+2 pts)
                                ├── any(c.isupper())?   (+1 pt)
                                ├── any(c.isdigit())?   (+1 pt)
                                └── not in comunes?     (obligatorio)
                              ---> return "FUERTE" | "DÉBIL"
                """.trimIndent(),
                keyTerms = listOf(
                    "def nombre(param):" to "Declara una función reutilizable.",
                    "return valor" to "Devuelve el resultado al código que llamó la función y termina su ejecución.",
                    "any(condicion)" to "Retorna True en cuanto al menos un carácter cumple la regla."
                ),
                codeOrCommandExample = """
                def evaluar_clave(clave):
                    if clave.lower() in {"admin", "123456", "password"}:
                        return "CRÍTICA: clave de fábrica"
                    if len(clave) >= 12 and any(c.isupper() for c in clave) and any(c.isdigit() for c in clave):
                        return "FUERTE"
                    return "DÉBIL"
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "def evaluar_clave(clave):" to "Define la función recibiendo una cadena `clave`.",
                    "if clave.lower() in {...}:" to "Rechaza inmediatamente contraseñas comunes sin importar mayúsculas.",
                    "len(clave) >= 12 and any(...)" to "Exige longitud mínima de 12 y mezcla de mayúsculas y dígitos.",
                    "return ..." to "Devuelve el dictamen para imprimirlo o registrarlo."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Políticas débiles que permiten contraseñas como 'Password123!'",
                    incidentScenario = "Un portal exigía 8 caracteres, mayúscula y número, permitiendo claves predecibles presentes en cualquier diccionario de ataque.",
                    impact = "Ataques de relleno de credenciales (Credential Stuffing) comprometieron cuentas válidas.",
                    defenseSteps = listOf(
                        "1. Exige longitud mínima de 12-16 caracteres (la longitud aporta más entropía que un símbolo aislado).",
                        "2. Verifica contra una lista de contraseñas comunes antes de evaluar complejidad.",
                        "3. Escribe funciones unitarias para comprobar casos límite (vacías, cortas, comunes)."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Completa/ejecuta el validador de claves y prueba 3 contraseñas
def evaluar_clave(clave):
    comunes = {"admin", "123456", "password"}
    if clave.lower() in comunes:
        return "CRÍTICA (Común)"
    if len(clave) >= 12 and any(c.isupper() for c in clave) and any(c.isdigit() for c in clave):
        return "FUERTE"
    return "DÉBIL"

for prueba in ["admin", "casita2024", "C4s4Lab_Segura99"]:
    print(prueba, "->", evaluar_clave(prueba))
""",
                    objective = "Ejecuta la función `evaluar_clave` en Python y comprueba que clasifique `admin` como CRÍTICA, `casita2024` como DÉBIL y `C4s4Lab_Segura99` como FUERTE.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("CRÍTICA", "DÉBIL", "FUERTE"),
                        requiredInputFragment = "def evaluar_clave",
                        successMessage = "¡Excelente! Tu función modular validó correctamente los tres niveles de contraseña."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué en `evaluar_clave()` comparamos `clave.lower() in comunes` en lugar de solo `clave in comunes`?",
                        options = listOf(
                            "Para detectar variantes como 'Admin' o 'PASSWORD' convirtiéndolas antes a minúsculas",
                            "Porque `in` no funciona con mayúsculas en Python",
                            "Para acortar la longitud de la clave a 4 letras"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Normalizar a minúsculas evita burlar la lista negra cambiando solo una mayúscula.",
                            "Incorrecto: `in` sí distingue mayúsculas y minúsculas exactamente por defecto.",
                            "Incorrecto: `.lower()` no recorta caracteres."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué hace `return` dentro de una función Python?",
                        options = listOf(
                            "Imprime en pantalla pero no entrega ningún dato al llamador",
                            "Entrega el valor calculado al punto donde se invocó la función y finaliza su ejecución",
                            "Reinicia el bucle `for`"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Eso lo hace `print()`, no `return`.",
                            "Correcto: `return` devuelve el resultado para almacenarlo en una variable o evaluarlo.",
                            "Incorrecto: Para reiniciar un ciclo se usa `continue`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué evalúa `any(c.isdigit() for c in 'Casa2026')`?",
                        options = listOf("True, porque hay dígitos en la cadena", "False", "2026"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Al encontrar `'2'`, `any()` devuelve `True` de inmediato.",
                            "Incorrecto: La cadena sí contiene dígitos numéricos.",
                            "Incorrecto: `any()` siempre retorna un booleano."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Desde el punto de vista de entropía contra fuerza bruta, ¿qué aporta mayor seguridad?",
                        options = listOf(
                            "Una contraseña de 6 caracteres con un símbolo",
                            "Una frase secreta larga de 14+ caracteres combinando variedad",
                            "Escribir 'admin' dos veces"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: 6 caracteres se agotan muy rápido con GPUs modernas.",
                            "Correcto: La longitud crece exponencialmente el espacio de búsqueda.",
                            "Incorrecto: Repetir palabras comunes de diccionario sigue siendo predecible."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué ocurre si escribes una función `def revisar():` pero nunca la llamas en tu script?",
                        options = listOf(
                            "Python la ejecuta automáticamente al principio",
                            "El código dentro de la función se define en memoria pero nunca se ejecuta",
                            "Produce un error fatal de compilación"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Definir una función no la ejecuta.",
                            "Correcto: Solo se ejecuta cuando la invocas explícitamente (`revisar()`).",
                            "Incorrecto: Es código sintácticamente válido aunque no se llame."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo funciona `any(c.isupper() for c in clave)` por dentro para un principiante en Python."
            ),
            CourseLesson(
                id = "m2_l5",
                moduleId = "mod2",
                order = 5,
                title = "5. Manejo de Errores (try/except) y Reporte de Auditoría",
                durationMinutes = 12,
                analogy = "Un cinturón de seguridad (`try/except`) evita que todo el coche explote si pisas un bache (un dato mal formado en un log o puerto no numérico): capturas el fallo, lo registras y sigues analizando.",
                explanation = "Cuando procesamos entradas reales del mundo exterior, siempre aparecen líneas corruptas: puertos que dicen `'N/A'` en vez de `'80'`, campos faltantes o texto mal codificado. Si no usas bloques `try ... except ValueError:`, el script se detiene a mitad de una investigación forense. Manejar excepciones específicas mantiene tus herramientas Blue Team resilientes.",
                diagram = """
                Línea de reporte: "80", "443", "corrupto", "23"
                         |
                    try: int(dato)
                     ├── válido   --> añade a lista de puertos
                     └── ValueError -> captura en except, avisa y CONTINÚA con "23"
                """.trimIndent(),
                keyTerms = listOf(
                    "try / except" to "Aísla código propenso a fallar por datos externos sin colgar el programa.",
                    "ValueError" to "Excepción lanzada cuando `int('abc')` intenta convertir texto no numérico.",
                    "Resiliencia" to "Capacidad de una herramienta de seguridad de sobrevivir a entradas maliciosas."
                ),
                codeOrCommandExample = """
                entradas = ["22", "80", "ERROR_PUERTO", "443", "23"]
                validos = []
                for item in entradas:
                    try:
                        validos.append(int(item))
                    except ValueError:
                        print("[AVISO] Dato ignorado:", item)
                print("Puertos válidos:", validos)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "entradas = [...]" to "Simula datos mixtos recibidos de un escáner con un registro corrupto.",
                    "try: validos.append(int(item))" to "Intenta convertir el texto a entero y guardarlo.",
                    "except ValueError:" to "Captura únicamente el error de conversión sin ocultar otros fallos.",
                    "print(\"Puertos válidos:\", validos)" to "Confirma que el script terminó procesando '443' y '23'."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Caída de parser de logs ante carácter malicioso inyectado",
                    incidentScenario = "Un atacante envió cadenas no numéricas en cabeceras HTTP para provocar un `ValueError` en el colector de logs del servidor.",
                    impact = "El script recolector dejaba de ejecutarse y perdía visibilidad del resto del ataque.",
                    defenseSteps = listOf(
                        "1. Envuelve conversiones de datos no confiables (`int()`, parsing) en `try/except ValueError`.",
                        "2. Nunca captures `except:` genérico vacío; indica el tipo exacto de error y regístralo.",
                        "3. Verifica siempre después qué datos sí pudieron auditarse."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Usa try/except ValueError para procesar puertos válidos sin detener el script
datos = ["22", "80", "MALFORMADO", "23", "8080"]
puertos_limpios = []

for d in datos:
    try:
        puertos_limpios.append(int(d))
    except ValueError:
        print("[OMITIDO] Valor no numérico:", d)

print("Puertos analizados:", puertos_limpios)
""",
                    objective = "Ejecuta el script con `try/except` y verifica que omita 'MALFORMADO' sin fallar, imprimiendo `[22, 80, 23, 8080]`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[OMITIDO]", "22, 80, 23, 8080"),
                        requiredInputFragment = "except",
                        successMessage = "¡Excelente! Tu parser resistió datos corruptos con manejo seguro de excepciones."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué sucede si ejecutas `int('8080x')` fuera de un bloque `try/except`?",
                        options = listOf(
                            "Devuelve 8080 ignorando la 'x'",
                            "Lanza `ValueError` y detiene el resto del script inmediatamente",
                            "Devuelve `None`"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Python no descarta letras al convertir con `int()`.",
                            "Correcto: Al no poder convertir `'8080x'`, lanza `ValueError` e interrumpe la ejecución.",
                            "Incorrecto: `int()` nunca retorna `None`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué es mejor `except ValueError:` que un `except:` sin especificar error?",
                        options = listOf(
                            "Porque captura solo el error esperado sin ocultar fallos graves de sintaxis o lógica",
                            "Porque hace el código más lento",
                            "Porque elimina todas las variables"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Capturar excepciones específicas facilita detectar errores reales y depurar con seguridad.",
                            "Incorrecto: No afecta negativamente al rendimiento.",
                            "Incorrecto: Las variables existentes siguen disponibles."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En un analizador de logs Blue Team, si una línea viene dañada, ¿qué debe hacer el bloque `except`?",
                        options = listOf(
                            "Ignorarla silenciosamente sin avisar",
                            "Registrar una advertencia clara del dato anómalo y continuar con la siguiente línea",
                            "Borrar todo el archivo de log"
                        ),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: Silenciar fallos oculta posibles intentos de evasión en logs.",
                            "Correcto: Registrar la anomalía y seguir analizando garantiza visibilidad continua.",
                            "Incorrecto: Borrar evidencia destruye la investigación forense."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué tipo de valor queda guardado dentro de `puertos_limpios` tras `puertos_limpios.append(int('443'))`?",
                        options = listOf("Cadena `'443'`", "Entero `443`", "Diccionario `{443}`"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: `int('443')` convirtió la cadena a entero.",
                            "Correcto: Se almacena el número entero `443`, listo para comparaciones numéricas.",
                            "Incorrecto: No crea ningún diccionario."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `datos = ['22', 'x', '23']`, ¿cuántos elementos tendrá `puertos_limpios` al terminar el bucle con `try/except ValueError`?",
                        options = listOf("1", "2", "3"),
                        correctIndex = 1,
                        optionExplanations = listOf(
                            "Incorrecto: El script no se detiene en `'x'`, por lo que también procesa `'23'`.",
                            "Correcto: `'22'` y `'23'` se añaden correctamente mientras `'x'` se omite en el `except`.",
                            "Incorrecto: `'x'` no puede convertirse a entero."
                        )
                    )
                ),
                mentorPrompt = "Explícame cuándo usar `try/except` en scripts de ciberseguridad para evitar que datos maliciosos bloqueen nuestro análisis."
            )
        )
    )
}
