package com.example.data.curriculum

import com.example.model.CommandVariantGuide
import com.example.model.LessonDeepStudyContent
import com.example.model.OutputLineInterpretation

/**
 * Contenido técnico profundo para los 4 bloques de estudio de los Módulos 3 y 4
 * (10 lecciones: m3_l1..m3_l5 y m4_l1..m4_l5).
 */
object DeepStudyModules3To4 {

    fun getEntries(): Map<String, LessonDeepStudyContent> = mapOf(
        // =====================================================================
        // MÓDULO 3: AUDITORÍA ÉTICA SIMULADA
        // =====================================================================
        "m3_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Toda auditoría de seguridad profesional sigue estándares estructurados como PTES (Penetration Testing Execution Standard) y NIST SP 800-115. El proceso se inicia con la Fase de Pre-Interacción, donde se documentan formalmente las Reglas de Compromiso (RoE), las direcciones IP/subredes exactas dentro del alcance (`Scope`), las ventanas de horario aprobadas y los contactos de emergencia. Solo después de validar este alcance autorizado se ejecutan las fases de Reconocimiento, Análisis de Vulnerabilidades, Verificación Controlada y Reporte con Remediación.",
            securityRiskOriginParagraph = "Ejecutar escaneos o pruebas fuera de un entorno propio o sin autorización escrita viola leyes informáticas en casi todo el mundo y puede provocar interrupciones operativas (caída de equipos sensibles, bloqueo automático de IPs o alertas falsas en un SOC). Igualmente, auditar sin documentar el alcance impide distinguir hallazgos legítimos de activos de terceros.",
            exchangeFlowSteps = listOf(
                "El auditor revisa el documento de alcance (`notas_auditoria.txt`) para confirmar qué subred (`192.168.1.0/24`) y activos están autorizados.",
                "Verifica su propia identidad de red local (`ifconfig` / `ip a`) asegurando que se encuentra dentro del laboratorio aislado CasaLab.",
                "Define el límite técnico: solo pruebas no destructivas de diagnóstico, configuración y verificación.",
                "Documenta cada comando ejecutado y su hora exacta en la bitácora para garantizar trazabilidad y repetibilidad."
            ),
            secureIndicator = "Alcance explícito por escrito (`192.168.1.0/24`), activos prohibidos claramente excluidos y bitácora actualizada con cada prueba.",
            exposedIndicator = "Pruebas ejecutadas sobre IPs externas o redes ajenas sin permiso, ausencia de documento de alcance o ejecución de pruebas destructivas sin respaldo.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Lectura del documento de alcance autorizado",
                    command = "cat notas_auditoria.txt",
                    purpose = "Muestra los límites legales, IPs permitidas y reglas de compromiso del laboratorio antes de lanzar cualquier herramienta."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación de entorno local y generación de evidencia inicial",
                    command = "whoami && ifconfig && sha256sum notas_auditoria.txt",
                    purpose = "Documenta el usuario activo, la interfaz de red y la integridad criptográfica del documento de alcance al iniciar la auditoría."
                )
            ),
            sampleTerminalOutput = """=== ALCANCE AUTORIZADO (SCOPE) ===
Red autorizada: 192.168.1.0/24 (CasaLab_WiFi)
Prohibido: IPs públicas externas, ataques DoS
Usuario actual: estudiante | Interfaz: wlan0 (192.168.1.10)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Red autorizada: 192.168.1.0/24", "Define el rango exacto permitido; cualquier IP fuera de 192.168.1.x está estrictamente excluida."),
                OutputLineInterpretation("Prohibido: IPs públicas externas, ataques DoS", "Establece límites éticos y operativos para evitar daños a servicios."),
                OutputLineInterpretation("Interfaz: wlan0 (192.168.1.10)", "Confirma que la estación de auditoría pertenece a la red autorizada.")
            ),
            documentedAuditCase = "Caso real en consultoría de seguridad: un equipo contratado escaneó un rango CIDR `/22` equivocado por un error tipográfico en su hoja de alcance, afectando servidores de un cliente distinto en el mismo centro de datos. Desde entonces el estándar exige doble verificación del alcance antes del primer paquete.",
            hardeningConfigSnippet = """# Plantilla mínima de Reglas de Compromiso (RoE)
SCOPE_CIDR="192.168.1.0/24"
EXCLUDED_HOSTS="equipos_medicos, produccion_externa"
MODE="auditoria_no_destructiva"
LOGGING="bitacora_sellada_sha256"""",
            verificationCommand = "cat notas_auditoria.txt && ifconfig",
            verificationExpectedResult = "La IP local `192.168.1.10` coincide con el rango `192.168.1.0/24` declarado en `notas_auditoria.txt`."
        ),

        "m3_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "El descubrimiento de hosts en una LAN con Nmap combina solicitudes ARP en capa 2 (el método más rápido y fiable dentro de la misma subred) con sondeos TCP SYN/ACK e ICMP Echo para construir el inventario vivo de equipos. Posteriormente, el análisis de puertos y huella de servicios (`-sV`) identifica qué demonios escuchan en cada dirección IP y qué fabricante OUI corresponde a cada dirección MAC, permitiendo distinguir dispositivos conocidos de equipos anómalos.",
            securityRiskOriginParagraph = "No se puede proteger lo que no se conoce: dispositivos no autorizados (Shadow IT, adaptadores ajenos o cámaras IoT olvidadas) suelen operar sin actualizaciones, exponen puertos inesperados como `4444/tcp` o `23/tcp` y sirven como pivote interno para moverse lateralmente hacia computadoras y teléfonos personales dentro de la misma red.",
            exchangeFlowSteps = listOf(
                "Nmap envía solicitudes ARP a las 254 direcciones utilizables de `192.168.1.0/24` para localizar equipos encendidos.",
                "Cada host activo responde con su dirección MAC; Nmap cruza los primeros 3 bytes (OUI) con su base de fabricantes.",
                "Sobre cada host activo, Nmap evalúa los puertos principales y lista servicios `open` junto con alertas de riesgo.",
                "El auditor compara la lista resultante contra el inventario oficial de CasaLab, detectando el dispositivo desconocido `192.168.1.88`."
            ),
            secureIndicator = "Todos los hosts descubiertos coinciden con el inventario autorizado, tienen fabricante reconocible y solo exponen puertos estrictamente justificados.",
            exposedIndicator = "Aparece un host no reconocido (`192.168.1.88`) con MAC anómala y un puerto inusual abierto (`4444/tcp unknown-listener`).",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Escaneo completo de la subred local autorizada",
                    command = "nmap 192.168.1.0/24",
                    purpose = "Descubre todos los dispositivos conectados a CasaLab_WiFi y muestra sus puertos principales abiertos."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Inspección de versiones sobre un host sospechoso concreto",
                    command = "nmap -sV 192.168.1.88",
                    purpose = "Profundiza únicamente sobre la IP sospechosa detectada para identificar qué servicio está escuchando en el puerto 4444."
                )
            ),
            sampleTerminalOutput = """Nmap scan report for CasaLab-Gateway (192.168.1.254)
PORT     STATE SERVICE
53/udp   open  dnsmasq 2.85
8080/tcp open  http-proxy (WAN Admin)
Nmap scan report for Dispositivo-Desconocido (192.168.1.88)
4444/tcp open  unknown-listener  [ALERTA]""",
            outputInterpretations = listOf(
                OutputLineInterpretation("192.168.1.254 -> 8080/tcp open (WAN Admin)", "Expone la gestión remota del router; hallazgo de alta prioridad para cierre."),
                OutputLineInterpretation("192.168.1.88 -> Dispositivo-Desconocido", "Host fuera del inventario oficial de dispositivos autorizados."),
                OutputLineInterpretation("4444/tcp open unknown-listener [ALERTA]", "Puerto atípico sin justificación de negocio que requiere bloqueo y revisión física.")
            ),
            documentedAuditCase = "Auditoría en clínica dental: un escaneo trimestral de inventario con Nmap descubrió una Raspberry Pi conectada detrás de un televisor en recepción desde hacía 6 meses, olvidada por un exproveedor de cartelería digital y exponiendo SSH con contraseña por defecto.",
            hardeningConfigSnippet = """# Bloqueo inmediato del host no autorizado en firewall / router
ufw deny from 192.168.1.88 to any
# Política de inventario continuo:
# - Asignar reservas DHCP por MAC para equipos conocidos
# - Habilitar notificación ante nuevo dispositivo conectado en el router""",
            verificationCommand = "nmap -sn 192.168.1.0/24 && arp -a",
            verificationExpectedResult = "Solo deben responder los equipos autorizados del inventario y el host intruso debe figurar bloqueado/aislado."
        ),

        "m3_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Los routers domésticos y empresariales ofrecen un panel web de administración sobre HTTP (puerto 80) o un puerto alternativo como 8080. Cuando se consulta mediante `curl -I` o `curl`, el servidor responde con una línea de estado (`HTTP/1.1 200 OK`), cabeceras de identificación (`Server: CyberGate-Web/1.0`) y mecanismos de autenticación (Basic Auth o formulario web). Si el panel está enlazado a la interfaz WAN (puerto 8080) y opera en HTTP sin TLS, las cabeceras `Authorization: Basic` viajan simplemente codificadas en Base64.",
            securityRiskOriginParagraph = "La combinación de administración remota WAN activa en el puerto 8080, transporte HTTP sin cifrar y credenciales de fábrica (`admin/admin`) constituye una de las vías más rápidas de compromiso total de una red: quien obtenga acceso al panel puede cambiar los servidores DNS del módem (DNS Hijacking), leer la clave Wi-Fi o desactivar el firewall perimetral.",
            exchangeFlowSteps = listOf(
                "El auditor envía una solicitud HTTP `GET` o `HEAD` hacia `http://192.168.1.254` y hacia `http://192.168.1.254:8080`.",
                "El servidor web del módem responde con `200 OK`, banner `Server:` y formulario de acceso indicando que acepta HTTP sin cifrado.",
                "Se verifica si la interfaz administrativa está habilitada en WAN (`remote_wan=true`) y si mantiene las credenciales de fábrica.",
                "Se aplica hardening: cierre de WAN 8080, cambio de contraseña robusta (>=12 chars) y migración de gestión local a HTTPS (443)."
            ),
            secureIndicator = "Puerto 8080 WAN cerrado (`filtered`/`closed`), acceso administrativo limitado exclusivamente a la LAN por HTTPS (443) y contraseña única de alta entropía.",
            exposedIndicator = "Respuesta `200 OK` en el puerto `8080/tcp` desde el exterior, panel en HTTP plano sin redirección a HTTPS y credenciales `admin/admin` activas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección rápida del panel web del router",
                    command = "curl 192.168.1.254",
                    purpose = "Recupera la respuesta HTTP del módem para confirmar si expone el panel en texto claro y qué información divulga."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría de cabeceras y puerto administrativo WAN 8080",
                    command = "curl -I http://192.168.1.254:8080 && nmap -sV -p 80,443,8080 192.168.1.254",
                    purpose = "Comprueba simultáneamente el código HTTP, el banner del servicio y el estado exacto de los puertos de administración."
                )
            ),
            sampleTerminalOutput = """HTTP/1.1 200 OK
Server: CyberGate-Admin/1.0 (HTTP Sin Cifrar)
X-Remote-WAN: enabled (port 8080)
<title>Panel Admin CasaLab - Usuario default: admin</title>""",
            outputInterpretations = listOf(
                OutputLineInterpretation("HTTP/1.1 200 OK (HTTP Sin Cifrar)", "El panel responde sin TLS; las contraseñas enviadas pueden leerse en la LAN."),
                OutputLineInterpretation("X-Remote-WAN: enabled (port 8080)", "Hallazgo crítico: la consola administrativa es accesible desde Internet."),
                OutputLineInterpretation("Usuario default: admin", "Divulgación de información + riesgo de credenciales de fábrica sin cambiar.")
            ),
            documentedAuditCase = "Auditoría de pequeñas oficinas con routers provistos por ISP: en el 27% de los locales evaluados el puerto 8080 seguía accesible por WAN con la clave impresa en la etiqueta o `admin/admin`, permitiendo reconfigurar los DNS hacia páginas de phishing bancario.",
            hardeningConfigSnippet = """# Endurecimiento del panel administrativo del router
remote_wan_admin=disabled
admin_http_port_80=redirect_to_443
admin_https_lan_only=enabled
admin_password_min_length=14
ufw deny 8080/tcp""",
            verificationCommand = "nmap -p 8080,443 192.168.1.254 && curl -I http://192.168.1.254:8080",
            verificationExpectedResult = "El puerto 8080 debe aparecer cerrado o filtrado y la conexión a `:8080` debe ser rechazada."
        ),

        "m3_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Las redes Wi-Fi 802.11 protegen las tramas de radiofrecuencia mediante protocolos de cifrado en capa 2. WEP utiliza el cifrado de flujo RC4 con un Vector de Inicialización (IV) de apenas 24 bits, lo que provoca repeticiones estadísticas de IV en minutos y permite recuperar la clave matemáticamente. TKIP (WPA/WPA2 mixto) también hereda RC4 con parches obsoletos. Por su parte, WPS (Wi-Fi Protected Setup) valida un PIN de 8 dígitos en dos mitades independientes (4 + 3 dígitos más 1 dígito de control), reduciendo el espacio de búsqueda de 100 millones a apenas 11,000 combinaciones.",
            securityRiskOriginParagraph = "Cualquier red Wi-Fi configurada con WEP, WPA2-TKIP o WPS activado puede ser comprometida desde el exterior físico del inmueble (calle o edificio vecino) sin tocar ningún cable. Una vez dentro de la red inalámbrica, el intruso obtiene una IP local por DHCP, evade el firewall perimetral WAN y puede escanear todos los dispositivos domésticos u oficinas.",
            exchangeFlowSteps = listOf(
                "El punto de acceso transmite tramas `Beacon` cada ~100 ms anunciando el SSID (`CasaLab_WiFi`), el protocolo de cifrado (WEP/WPA2/WPA3) y si WPS está habilitado.",
                "El auditor revisa el archivo de configuración del router (`router_config.cfg`) o los anuncios inalámbricos (`iwlist`) para evaluar el cifrado real.",
                "Si figura `encryption=WEP` o `wps=ON`, el riesgo de acceso inalámbrico no autorizado es crítico.",
                "Al migrar a `WPA3-SAE` (o `WPA2-AES CCMP`) y desactivar WPS, el intercambio de claves usa criptografía robusta resistente a ataques offline."
            ),
            secureIndicator = "Configuración exclusiva en `WPA3-Personal (SAE)` o `WPA2-AES (CCMP)`, `WPS=OFF` y frase de paso aleatoria de 16+ caracteres.",
            exposedIndicator = "Cifrado `WEP` o modo mixto `TKIP`, o parámetro `WPS=ON` habilitado aunque la contraseña principal sea larga.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de la configuración inalámbrica del router",
                    command = "cat router_config.cfg",
                    purpose = "Lee los parámetros actuales de cifrado Wi-Fi, estado de WPS y firewall definidos en el módem de laboratorio."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría de protocolos inalámbricos anunciados en la interfaz",
                    command = "iwlist wlan0 scan | grep -E 'ESSID|Encryption|IE:|WPS'",
                    purpose = "Filtra los campos de seguridad exactos que el punto de acceso difunde por aire para comprobar que WEP/TKIP y WPS están apagados."
                )
            ),
            sampleTerminalOutput = """ssid=CasaLab_WiFi
encryption=WEP_128        # [CRÍTICO] Algoritmo roto (RC4 / IV 24-bit)
wps=ON                    # [CRÍTICO] PIN divisible en 11,000 pruebas
firewall_spi=OFF""",
            outputInterpretations = listOf(
                OutputLineInterpretation("encryption=WEP_128", "Protocolo obsoleto desde 2004; debe sustituirse de inmediato por WPA3-SAE o WPA2-AES."),
                OutputLineInterpretation("wps=ON", "Puerta trasera de facto que permite eludir incluso contraseñas Wi-Fi complejas."),
                OutputLineInterpretation("firewall_spi=OFF", "Sin inspección con estado, el perímetro carece de filtro defensivo activo.")
            ),
            documentedAuditCase = "Incidente histórico en comercios minoristas (caso TJX): el uso de cifrado WEP en puntos de acceso de tiendas permitió capturar tráfico inalámbrico desde el estacionamiento y acceder a la red interna de cajas registradoras, impulsando la prohibición total de WEP en PCI-DSS.",
            hardeningConfigSnippet = """# Configuración Wi-Fi segura (router_config.cfg)
ssid=CasaLab_WiFi
encryption=WPA3_SAE
fallback_cipher=AES_CCMP_ONLY
tkip=OFF
wps=OFF
pmf=required""",
            verificationCommand = "cat router_config.cfg && grep -E 'encryption|wps' router_config.cfg",
            verificationExpectedResult = "Debe mostrar `encryption=WPA3_SAE` (o `WPA2_AES`) y `wps=OFF` sin referencias a WEP ni TKIP."
        ),

        "m3_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Los sistemas Linux, routers y servidores SSH registran cada intento de autenticación en bitácoras estructuradas (`/var/log/auth.log` o `journalctl`) con marca de tiempo, dirección IP origen, cuenta objetivo y resultado (`OK` / `FAIL`). Mediante herramientas de filtrado de texto (`grep`, `awk`, `sort`, `uniq -c`) un auditor puede detectar patrones anómalos de alta frecuencia: múltiples fallos consecutivos desde una misma IP en pocos segundos (fuerza bruta) o un fallo por usuario sobre muchas cuentas (password spraying).",
            securityRiskOriginParagraph = "Sin revisión periódica de logs ni límites automáticos de reintentos (rate limiting / Fail2Ban), un script automatizado puede probar miles de combinaciones contra cuentas administrativas (`admin`, `root`, `support`) hasta dar con una contraseña débil sin que el dueño de la red se entere jamás.",
            exchangeFlowSteps = listOf(
                "Un equipo no autorizado (`192.168.1.88`) envía solicitudes repetidas de inicio de sesión contra el router o servicio SSH.",
                "El demonio de autenticación valida cada credencial, rechaza las incorrectas y escribe una línea `FAIL` con timestamp e IP en `auth.log`.",
                "El auditor filtra `auth.log` con `grep FAIL` para aislar la ráfaga de intentos fallidos y localizar la IP atacante.",
                "Con la evidencia confirmada, aplica bloqueo de IP en el firewall y activa protección automática por umbral de intentos."
            ),
            secureIndicator = "Los intentos fallidos disparan bloqueo temporal automático tras 3–5 fallos, `PermitRootLogin no` está activo y los logs se conservan sin alterar.",
            exposedIndicator = "Decenas o cientos de líneas `FAIL` consecutivas desde la misma IP (`192.168.1.88`) sin bloqueo ni alerta, o login de `root` por contraseña habilitado.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Filtrado directo de intentos fallidos de inicio de sesión",
                    command = "grep FAIL auth.log",
                    purpose = "Extrae únicamente las líneas donde falló la autenticación para identificar rápidamente IPs y cuentas atacadas."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Conteo de frecuencia y ranking de IPs con más fallos",
                    command = "grep -i 'FAIL' auth.log | cut -d'|' -f2 | sort | uniq -c | sort -nr",
                    purpose = "Agrupa y ordena de mayor a menor las IPs con más rechazos para priorizar bloqueos inmediatos."
                )
            ),
            sampleTerminalOutput = """10:02:11 | 192.168.1.88 | admin | FAIL
10:02:13 | 192.168.1.88 | root  | FAIL
10:02:15 | 192.168.1.88 | admin | FAIL
10:02:17 | 192.168.1.88 | guest | FAIL""",
            outputInterpretations = listOf(
                OutputLineInterpretation("10:02:11 -> 10:02:17 (cada 2 segundos)", "Cadencia mecánica característica de herramienta automatizada, no de un error humano."),
                OutputLineInterpretation("192.168.1.88", "Dirección IP origen concentrando el 100% de los fallos; candidata directa a bloqueo."),
                OutputLineInterpretation("admin / root / guest", "Rotación de cuentas comunes típica de ataques de diccionario.")
            ),
            documentedAuditCase = "Auditoría Blue Team en servidor VPS recién desplegado: en sus primeras 24 horas en Internet registró 4,800 líneas `Failed password for root` en `/var/log/auth.log`. Tras deshabilitar acceso `root` por contraseña, activar llaves SSH y configurar Fail2Ban, los intentos efectivos cayeron a cero.",
            hardeningConfigSnippet = """# Regla Fail2Ban (/etc/fail2ban/jail.local) + SSH seguro
[sshd]
enabled = true
maxretry = 4
bantime = 1h
findtime = 10m
# En /etc/ssh/sshd_config:
PermitRootLogin no
PasswordAuthentication no""",
            verificationCommand = "grep FAIL auth.log && ufw status",
            verificationExpectedResult = "La IP `192.168.1.88` queda registrada como origen del ataque y bloqueada explícitamente en las reglas del firewall."
        ),

        // =====================================================================
        // MÓDULO 4: PROTECCIÓN Y DEFENSA (HARDENING)
        // =====================================================================
        "m4_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "El hardening del plano de administración consiste en reducir drásticamente dónde y cómo se puede gestionar el router o servidor. A nivel de red, el firewall (`iptables`/`nftables`/`ufw`) filtra en la cadena `INPUT` todo paquete destinado a puertos de gestión (`80`, `8080`, `23`) proveniente de la interfaz externa (`WAN`), permitiendo únicamente sesiones cifradas (HTTPS 443 o SSH 22) desde subredes internas explícitas (`192.168.1.0/24`). A nivel de aplicación, se sustituyen las credenciales por defecto y se habilita cierre de sesión por inactividad.",
            securityRiskOriginParagraph = "El plano administrativo concentra el control absoluto sobre DNS, enrutamiento, VPN y firewall. Si permanece accesible desde Internet o sin cifrado, cualquier vulnerabilidad en la interfaz web del fabricante (que rara vez recibe parches inmediatos) o cualquier credencial reutilizada otorga control total sobre todo el tráfico de la red.",
            exchangeFlowSteps = listOf(
                "El administrador inspecciona las reglas actuales del firewall (`iptables -L` / `ufw status`) y los puertos abiertos del Gateway.",
                "Cierra la gestión remota WAN (`8080/tcp`) agregando una regla `DROP`/`DENY` para tráfico entrante no autorizado.",
                "Habilita HTTPS (443) solo en la interfaz LAN y reemplaza la clave `admin/admin` por una contraseña única de 14+ caracteres.",
                "Comprueba desde consola que las peticiones a `:8080` son rechazadas y las reglas de `INPUT` protegen el plano de control."
            ),
            secureIndicator = "Política `INPUT` en `DROP/DENY`, puerto WAN 8080 bloqueado, administración únicamente local por HTTPS y contraseña endurecida.",
            exposedIndicator = "Política `INPUT` en `ACCEPT` sin filtros, puerto 8080 accesible desde cualquier origen y credenciales de fábrica activas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Auditoría de reglas actuales del firewall",
                    command = "iptables -L -n -v",
                    purpose = "Lista las cadenas INPUT, FORWARD y OUTPUT con direcciones numéricas y contadores reales de paquetes bloqueados o permitidos."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Cierre explícito del puerto de administración remota WAN",
                    command = "ufw deny 8080/tcp && ufw allow from 192.168.1.0/24 to any port 443 proto tcp",
                    purpose = "Bloquea el puerto administrativo expuesto y restringe la gestión HTTPS exclusivamente a la subred local autorizada."
                )
            ),
            sampleTerminalOutput = """Chain INPUT (policy DROP)
target     prot opt source               destination
ACCEPT     all  --  192.168.1.0/24       0.0.0.0/0    ctstate RELATED,ESTABLISHED
ACCEPT     tcp  --  192.168.1.0/24       0.0.0.0/0    tcp dpt:443
DROP       tcp  --  0.0.0.0/0            0.0.0.0/0    tcp dpt:8080""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Chain INPUT (policy DROP)", "Principio de denegar por defecto: todo paquete no permitido explícitamente se descarta."),
                OutputLineInterpretation("ACCEPT tcp 192.168.1.0/24 dpt:443", "Solo equipos dentro de la LAN pueden acceder al panel seguro HTTPS."),
                OutputLineInterpretation("DROP tcp 0.0.0.0/0 dpt:8080", "Descarta silenciosamente cualquier intento hacia el puerto administrativo remoto.")
            ),
            documentedAuditCase = "Campaña real de secuestro de routers SOHO (DNSChanger/VPNFilter): routers con administración web WAN activa fueron reconfigurados masivamente para redirigir consultas bancarias hacia servidores falsos sin que los usuarios vieran errores de conexión.",
            hardeningConfigSnippet = """# Reglas defensivas mínimas para el plano administrativo
ufw default deny incoming
ufw deny 8080/tcp
ufw deny 23/tcp
ufw allow from 192.168.1.0/24 to any port 443 proto tcp
ufw enable""",
            verificationCommand = "iptables -L -n && nmap -p 8080,443 192.168.1.254",
            verificationExpectedResult = "La cadena `INPUT` muestra bloqueo sobre `8080` y Nmap confirma `8080/tcp filtered/closed`."
        ),

        "m4_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "WPA2-AES emplea el protocolo CCMP basado en AES-128 en modo contador con CBC-MAC para confidencialidad e integridad de cada trama inalámbrica, autenticándose mediante un 4-Way Handshake derivado de la clave precompartida (PSK). WPA3-Personal da un salto estructural al sustituir el intercambio vulnerable a captura offline por SAE (Simultaneous Authentication of Equals, intercambio Dragonfly), que brinda Secreto Perfecto hacia Adelante (Forward Secrecy) y obliga al uso de Tramas de Gestión Protegidas (PMF / 802.11w) para mitigar desconexiones forzadas.",
            securityRiskOriginParagraph = "En WPA2 con contraseñas cortas, un atacante pasivo solo necesita capturar los 4 paquetes del 4-Way Handshake para intentar millones de contraseñas por segundo offline en su propia tarjeta gráfica sin volver a tocar tu red. Si además el router deja activado WPS o compatibilidad TKIP, la seguridad real desciende al eslabón más débil.",
            exchangeFlowSteps = listOf(
                "El cliente y el router negocian el estándar en las tramas de asociación; en WPA3-SAE ejecutan un intercambio criptográfico interactivo resistente a diccionario offline.",
                "Ambas partes derivan una llave maestra única por sesión (PMK/PTK) sin transmitir jamás la contraseña Wi-Fi por el aire.",
                "Con PMF (802.11w) activo, incluso las tramas de desautenticación llevan integridad criptográfica, bloqueando ataques de desconexión falsificada.",
                "Con `WPS=OFF`, se elimina por completo el vector de fuerza bruta por PIN de 8 dígitos."
            ),
            secureIndicator = "Modo `WPA3-Personal (SAE)` o `WPA2-AES (CCMP)` puro, `PMF=Required/Capable`, `WPS=OFF` y contraseña aleatoria de 16+ caracteres.",
            exposedIndicator = "Modo mixto `WPA/WPA2-TKIP`, `WEP` activo, `WPS` encendido o contraseña igual al nombre de la red / teléfono del dueño.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Verificación de parámetros inalámbricos endurecidos",
                    command = "cat router_config.cfg",
                    purpose = "Confirma que el perfil del módem utiliza cifrado moderno AES/WPA3 y tiene deshabilitado WPS."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Validación de capacidades de seguridad en la interfaz Wi-Fi",
                    command = "iwlist wlan0 scan | grep -E 'ESSID|WPA|CCMP|SAE|WPS'",
                    purpose = "Comprueba directamente en el aire que el SSID anuncia CCMP/SAE y no publica soporte TKIP ni WPS."
                )
            ),
            sampleTerminalOutput = """ESSID:"CasaLab_WiFi"
IE: IEEE 802.11i/WPA2-WPA3 (SAE/CCMP)
Group Cipher : CCMP (AES)
Pairwise Ciphers : CCMP (AES)
WPS Status: Disabled""",
            outputInterpretations = listOf(
                OutputLineInterpretation("SAE/CCMP", "Confirma cifrado moderno AES-CCMP con intercambio SAE resistente a ataques offline."),
                OutputLineInterpretation("Group/Pairwise Ciphers: CCMP (AES)", "Garantiza ausencia total de TKIP/RC4 en el cifrado de tramas."),
                OutputLineInterpretation("WPS Status: Disabled", "Elimina el vector histórico de ataque por PIN de 8 dígitos.")
            ),
            documentedAuditCase = "Auditoría en coworking: una red corporativa usaba una contraseña de 10 letras comunes en WPA2-PSK; tras capturar un único handshake de reconexión, el equipo auditor la descifró offline en 4 minutos. Migrar a WPA3-SAE y frase aleatoria de 20 caracteres eliminó por completo el riesgo.",
            hardeningConfigSnippet = """# Perfil inalámbrico endurecido (hostapd / router_config.cfg)
wpa=2
wpa_key_mgmt=SAE
rsn_pairwise=CCMP
ieee80211w=2
wps_state=0""",
            verificationCommand = "grep -E 'encryption|wps|pmf' router_config.cfg",
            verificationExpectedResult = "Muestra `encryption=WPA3_SAE` (o `WPA2_AES`), `wps=OFF` y protección de tramas de gestión habilitada."
        ),

        "m4_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Un Firewall SPI (Stateful Packet Inspection) mantiene en memoria una tabla de estados de conexiones activas (`NEW`, `ESTABLISHED`, `RELATED`). A diferencia de un filtro sin estado que solo mira puertos, SPI valida que cada paquete entrante corresponda a una secuencia TCP legítima iniciada desde adentro, descartando tráfico no solicitado y paquetes malformados. Al combinar SPI con segmentación de red (VLAN o red de Invitados/IoT con aislamiento de clientes), se bloquea el tráfico lateral (Este-Oeste) entre cámaras/bombillas IoT y computadoras con datos sensibles.",
            securityRiskOriginParagraph = "Sin segmentación ni firewall con estado, la red entera opera bajo un modelo plano de confianza implícita: si una cámara barata o un televisor con firmware desactualizado es comprometido, el atacante puede escanear desde allí las laptops, celulares y el NAS doméstico sin que ningún filtro se interponga.",
            exchangeFlowSteps = listOf(
                "Una laptop en la VLAN Principal (`192.168.1.10`) inicia una petición HTTPS saliente; el Firewall SPI crea una entrada `ESTABLISHED` en la tabla `conntrack`.",
                "Las respuestas del servidor web coinciden con la sesión registrada y atraviesan el router de regreso a la laptop.",
                "Un dispositivo IoT en la red aislada (`192.168.50.x`) intenta abrir un socket hacia `192.168.1.10:22`; la regla inter-VLAN de aislamiento lo descarta.",
                "Cualquier paquete procedente de la IP bloqueada (`192.168.1.88`) es eliminado en la primera regla de `INPUT/FORWARD`."
            ),
            secureIndicator = "Firewall SPI activo, red IoT/Invitados aislada sin acceso a la LAN principal ni al panel del router, y bloqueo explícito de hosts no autorizados.",
            exposedIndicator = "Dispositivos IoT compartiendo la misma subred que equipos laborales con acceso libre al Gateway y sin reglas `DROP` por defecto.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de reglas activas del firewall SPI",
                    command = "iptables -L -v -n",
                    purpose = "Verifica las políticas por defecto y qué reglas están bloqueando conexiones entrantes y equipos intrusos."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Bloqueo inmediato de IP intrusa y verificación de estado",
                    command = "ufw insert 1 deny from 192.168.1.88 to any && ufw status numbered",
                    purpose = "Inserta la regla de bloqueo en la posición 1 para asegurar precedencia sobre reglas de red general y lista el orden exacto."
                )
            ),
            sampleTerminalOutput = """Status: active
     To                         Action      From
     --                         ------      ----
[ 1] Anywhere                   DENY IN     192.168.1.88
[ 2] 22/tcp                     ALLOW IN    192.168.1.0/24
[ 3] 8080/tcp                   DENY IN     Anywhere""",
            outputInterpretations = listOf(
                OutputLineInterpretation("[ 1] Anywhere DENY IN 192.168.1.88", "Al estar en prioridad 1, bloquea cualquier paquete del intruso antes de evaluar la regla 2."),
                OutputLineInterpretation("[ 2] 22/tcp ALLOW IN 192.168.1.0/24", "Permite SSH únicamente desde equipos confiables de la LAN."),
                OutputLineInterpretation("[ 3] 8080/tcp DENY IN Anywhere", "Mantiene sellado el puerto de administración externa.")
            ),
            documentedAuditCase = "Incidente famoso en casino norteamericano: un termómetro inteligente conectado a una pecera operaba en la misma red sin segmentar que servidores internos. Tras comprometer el sensor IoT, los atacantes pivotaron hacia la base de datos de clientes. La segmentación IoT estricta habría contenido el incidente en el primer salto.",
            hardeningConfigSnippet = """# Aislamiento de subred IoT y bloqueo de host intruso
ufw default deny incoming
ufw insert 1 deny from 192.168.1.88 to any
# Regla de aislamiento en router (Guest/IoT VLAN -> LAN Principal = DENY)
guest_iot_isolation=ON
firewall_spi=ON""",
            verificationCommand = "ufw status numbered && iptables -L INPUT -n",
            verificationExpectedResult = "Confirma `Status: active`, la regla `DENY IN 192.168.1.88` en posición 1 y política entrante restrictiva."
        ),

        "m4_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "El firmware de un router o dispositivo IoT es un sistema operativo embebido completo (frecuentemente Linux + BusyBox + servidor web ligero + pila Wi-Fi) almacenado en memoria flash. Las actualizaciones oficiales corrigen fallos de memoria en el kernel, vulnerabilidades en `dnsmasq` o bibliotecas OpenSSL y errores de autenticación en el panel web. Antes de aplicar cualquier archivo de firmware o configuración crítica, verificar su huella criptográfica (`SHA-256`) contra la publicada por el fabricante garantiza que el binario no fue corrompido ni manipulado en tránsito.",
            securityRiskOriginParagraph = "Los dispositivos IoT y routers olvidados durante años acumulan vulnerabilidades públicas (CVE) con exploits automatizados ampliamente conocidos. Peor aún, descargar firmware desde sitios no oficiales sin comprobar su firma o hash SHA-256 expone el dispositivo a implantes persistentes imposibles de detectar desde el panel normal.",
            exchangeFlowSteps = listOf(
                "El administrador consulta la versión actual de firmware y servicios (`dnsmasq`, kernel, OpenSSL) frente al boletín de seguridad oficial del fabricante.",
                "Descarga el paquete oficial únicamente desde el portal HTTPS del fabricante junto con el checksum SHA-256 publicado.",
                "Ejecuta `sha256sum` sobre el archivo descargado y compara carácter por carácter los 64 dígitos hexadecimales.",
                "Realiza un respaldo de la configuración, aplica la actualización, reinicia el equipo y revalida los puertos y el hash de configuración."
            ),
            secureIndicator = "Firmware con soporte activo (no EoL), última versión estable aplicada y verificación SHA-256 coincidente al 100% antes de instalar.",
            exposedIndicator = "Dispositivo sin parches por más de 2 años, modelo en fin de vida (End-of-Life) expuesto a la red principal o archivos instalados sin comprobar checksum.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Cálculo de huella SHA-256 de configuración o firmware",
                    command = "sha256sum router_config.cfg",
                    purpose = "Genera el resumen criptográfico único del archivo para compararlo con la línea base oficial."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Comprobación automatizada contra manifiesto oficial de hashes",
                    command = "sha256sum -c firmware_checksums.sha256",
                    purpose = "Verifica automáticamente uno o múltiples archivos devolviendo `OK` o `FAILED` sin depender de comparación visual humana."
                )
            ),
            sampleTerminalOutput = """a7c91e4f0b32d8195c1e...  router_config.cfg
firmware_v2.4.1.bin: OK
[INFO] Integridad verificada: 0 bytes alterados""",
            outputInterpretations = listOf(
                OutputLineInterpretation("a7c91e4f0b32d8195c1e... router_config.cfg", "Huella SHA-256 de 256 bits; cambiar un solo bit altera completamente esta cadena."),
                OutputLineInterpretation("firmware_v2.4.1.bin: OK", "Confirmación matemática de que el binario coincide exactamente con el publicado por el fabricante."),
                OutputLineInterpretation("FAILED (en caso de discrepancia)", "Señal de alarma: nunca instales un paquete cuya suma SHA-256 no coincida.")
            ),
            documentedAuditCase = "Vulnerabilidad DNSpooq en `dnsmasq` (< 2.83) presente en millones de routers domésticos: permitía envenenamiento de caché DNS y desbordamiento de búfer. Las redes que mantuvieron ciclos trimestrales de actualización de firmware mitigaron el fallo antes de su explotación masiva.",
            hardeningConfigSnippet = """# Procedimiento de actualización segura y verificación de integridad
# 1. Respaldar configuración y registrar hash previo
sha256sum router_config.cfg > baseline_hashes.sha256
# 2. Verificar firmware oficial antes de aplicar
sha256sum -c firmware_checksums.sha256
# 3. Retirar o aislar en VLAN sin Internet equipos EoL sin soporte""",
            verificationCommand = "sha256sum router_config.cfg && nmap -sV 192.168.1.254",
            verificationExpectedResult = "Hash SHA-256 validado y versión de servicios (`dnsmasq`, panel) actualizada sin alertas de versión obsoleta."
        ),

        "m4_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En ingeniería de seguridad nunca se asume que un cambio de hardening funcionó hasta demostrarlo empíricamente: esta fase se denomina Verificación Post-Hardening. Consiste en re-ejecutar las mismas pruebas de diagnóstico previas (escaneo de puertos, estado de firewall, inspección de configuración y revisión de logs) y comparar el 'antes' contra el 'después'. Ante un incidente confirmado, el ciclo NIST SP 800-61 guía 4 etapas: Preparación, Detección y Análisis, Contención/Erradicación/Recuperación, y Lecciones Aprendidas.",
            securityRiskOriginParagraph = "Aplicar cambios de configuración sin verificarlos deja brechas ocultas frecuentes: reglas de firewall que no se guardaron de forma persistente tras un reinicio, servicios que vuelven a levantarse con `systemd` o credenciales antiguas que siguen vigentes en sesiones abiertas.",
            exchangeFlowSteps = listOf(
                "El defensor ejecuta un escaneo de verificación (`nmap -sV 192.168.1.254`) para comprobar que los puertos `23` y `8080` ya no aceptan conexiones.",
                "Inspecciona el estado de servicios (`systemctl status`) y reglas activas (`ufw status`) confirmando persistencia tras reinicio.",
                "Revisa `auth.log` para confirmar que no persisten intentos exitosos anómalos ni accesos desde `192.168.1.88`.",
                "Genera y firma con `sha256sum` la evidencia post-hardening para cerrar formalmente el ciclo de auditoría."
            ),
            secureIndicator = "Cero puertos inseguros abiertos en la re-evaluación, firewall activo en el arranque, configuración respaldada con hash y bitácora cerrada.",
            exposedIndicator = "Cambios aplicados solo en memoria (se pierden al reiniciar), ausencia de prueba posterior o alertas antiguas sin investigar causa raíz.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Batería rápida de verificación post-hardening",
                    command = "ufw status && ss -tulnp",
                    purpose = "Confirma en un solo paso qué políticas de firewall están activas y qué puertos siguen realmente en escucha local."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Re-auditoría de red y sellado de evidencia final",
                    command = "nmap -sV 192.168.1.254 && sha256sum router_config.cfg",
                    purpose = "Contrasta desde fuera que los servicios riesgosos cerraron y fija la nueva huella criptográfica de la configuración segura."
                )
            ),
            sampleTerminalOutput = """Status: active | Default: deny (incoming), allow (outgoing)
PORT     STATE    SERVICE
443/tcp  open     https (TLS 1.3 LAN-only)
8080/tcp filtered http-proxy
23/tcp   closed   telnet""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Default: deny (incoming)", "Confirma postura defensiva estricta frente a conexiones no solicitadas."),
                OutputLineInterpretation("8080/tcp filtered | 23/tcp closed", "Prueba empírica de que las dos exposiciones críticas quedaron mitigadas."),
                OutputLineInterpretation("443/tcp open https (TLS 1.3)", "Único canal administrativo permitido, cifrado y restringido a la LAN.")
            ),
            documentedAuditCase = "Auditoría de cierre en empresa logística: tras un incidente por administración remota expuesta, el equipo cerró el puerto en el router pero olvidó persistir la regla. La verificación post-hardening posterior a un reinicio controlado detectó que la regla se había revertido, evitando una re-infección.",
            hardeningConfigSnippet = """# Checklist de cierre Post-Hardening (NIST SP 800-61)
1. Persistir reglas de firewall y verificar tras reinicio
2. Re-escanear superficie externa e interna con nmap -sV
3. Rotar credenciales y sesiones activas previas al incidente
4. Archivar reporte final + sha256sum como línea base""",
            verificationCommand = "ufw status && nmap -sV 192.168.1.254",
            verificationExpectedResult = "Firewall activo y re-escaneo limpio sin puertos `23`, `8080` ni `4444` expuestos."
        )
    )
}
