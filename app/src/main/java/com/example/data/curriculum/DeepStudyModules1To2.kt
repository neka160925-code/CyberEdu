package com.example.data.curriculum

import com.example.model.CommandVariantGuide
import com.example.model.LessonDeepStudyContent
import com.example.model.OutputLineInterpretation

/**
 * Contenido técnico profundo para los 4 bloques de estudio de los Módulos 1 y 2
 * (10 lecciones: m1_l1..m1_l5 y m2_l1..m2_l5).
 */
object DeepStudyModules1To2 {

    fun getEntries(): Map<String, LessonDeepStudyContent> = mapOf(
        // =====================================================================
        // MÓDULO 1: REDES E INTERNET PROFUNDO
        // =====================================================================
        "m1_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En IPv4 cada paquete incluye una cabecera de 20 bytes con dirección IP de origen (32 bits) y destino (32 bits), TTL y protocolo de capa superior. Al aplicar una máscara CIDR /24 (255.255.255.0), el kernel realiza una operación lógica AND entre la IP y la máscara para decidir si el destino está en la misma subred local (entrega directa por Ethernet/Wi-Fi) o debe enviarse a la puerta de enlace por defecto (192.168.1.254). Cuando el tráfico sale a Internet, el router ejecuta PAT/NAT sobrecargado: reescribe la IP privada por su IP pública WAN y asigna un puerto efímero único en su tabla de estados con tiempo de vida limitado.",
            securityRiskOriginParagraph = "El riesgo surge cuando se confunde el aislamiento implícito de NAT con un firewall completo, o cuando servicios como UPnP, DMZ o reglas de Port Forwarding abren reenvíos permanentes desde la IP pública hacia equipos internos vulnerables (como una cámara IoT en 192.168.1.45). Además, una subred plana /24 donde conviven dispositivos personales y sensores IoT sin segmentación permite que cualquier equipo comprometido alcance libremente a los demás hosts locales sin atravesar ningún control perimetral.",
            exchangeFlowSteps = listOf(
                "Tu equipo (192.168.1.10) aplica la máscara /24 sobre el destino: si pertenece a 192.168.1.0/24 resuelve la MAC local; si es externo (ej. 8.8.8.8), dirige la trama al Gateway 192.168.1.254.",
                "El paquete ICMP Echo Request o TCP SYN sale con puerto origen efímero (ej. 51422) y llega a la interfaz LAN del router.",
                "El módulo NAT del router registra la tupla (192.168.1.10:51422 <-> IP_Pública:60120), sustituye la cabecera IP origen y reenvía el paquete hacia el ISP.",
                "Al volver la respuesta desde Internet hacia el puerto 60120, el router consulta su tabla NAT y solo entrega el paquete al host interno si existe una sesión saliente previa o una regla explícita."
            ),
            secureIndicator = "Solo existen sesiones NAT salientes temporales, UPnP está desactivado, la tabla de Port Forwarding está vacía y los equipos IoT operan en una subred/VLAN separada.",
            exposedIndicator = "Reglas UPnP automáticas activas, host interno configurado en DMZ o puertos 23/80/8080 reenviados desde la IP pública WAN hacia equipos de la LAN.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de interfaz e IP privada",
                    command = "ifconfig",
                    purpose = "Muestra las interfaces activas (wlan0, lo), la IP privada asignada, la máscara netmask 255.255.255.0 y el broadcast de la subred."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Diagnóstico con conteo exacto y tabla de rutas",
                    command = "ip -br addr && ping -c 4 192.168.1.254",
                    purpose = "Resume direcciones IPv4/CIDR por interfaz en formato compacto y ejecuta exactamente 4 sondas ICMP para medir pérdida de paquetes y latencia RTT."
                )
            ),
            sampleTerminalOutput = """wlan0: flags=4163<UP,BROADCAST,RUNNING,MULTICAST> mtu 1500
    inet 192.168.1.10  netmask 255.255.255.0  broadcast 192.168.1.255
64 bytes from 192.168.1.254: icmp_seq=1 ttl=64 time=1.42 ms
--- 192.168.1.254 ping statistics ---
4 packets transmitted, 4 received, 0% packet loss, time 3004ms""",
            outputInterpretations = listOf(
                OutputLineInterpretation("inet 192.168.1.10 netmask 255.255.255.0", "Confirma tu IP privada RFC 1918 y que tu subred abarca del .1 al .254 (máscara /24)."),
                OutputLineInterpretation("broadcast 192.168.1.255", "Dirección de difusión local; cualquier paquete dirigido aquí alcanza a todos los hosts de la LAN."),
                OutputLineInterpretation("icmp_seq=1 ttl=64 time=1.42 ms", "El Gateway respondió en 1.42 ms con TTL=64 (valor inicial típico de sistemas basados en Linux)."),
                OutputLineInterpretation("0% packet loss", "Confirma conectividad estable de capa 3 sin caídas ni filtrado ICMP entre tu host y el router.")
            ),
            documentedAuditCase = "Auditoría residencial y PyME (caso típico Shodan/Censys): un administrador habilitó UPnP en un router doméstico para una consola de juegos y, sin notarlo, una cámara IP con firmware antiguo abrió automáticamente el reenvío del puerto TCP 80 y 554 en la IP pública. En menos de 18 minutos el dispositivo recibió escaneos automatizados globales.",
            hardeningConfigSnippet = """# Configuración recomendada en router / firewall Linux
upnp_enabled=0
dmz_host=disabled
nat_filtering=strict_stateful
# Verificar que no haya reenvíos WAN innecesarios
ufw default deny incoming
ufw default allow outgoing""",
            verificationCommand = "ip route && ping -c 2 192.168.1.254",
            verificationExpectedResult = "Debe mostrar una única ruta por defecto vía 192.168.1.254 dev wlan0 y 0% de pérdida de paquetes internos."
        ),

        "m1_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "El modelo TCP/IP encapsula cada mensaje en cuatro capas: Aplicación (HTTP/DNS), Transporte (TCP con números de secuencia, banderas SYN/ACK y puertos; o UDP sin conexión), Internet (IP con direcciones origen/destino y campo TTL) y Acceso a Red (tramas Ethernet/Wi-Fi con direcciones MAC). Cada enrutador intermedio decrementa en 1 el valor TTL (Time To Live) de la cabecera IP; cuando llega a cero, descarta el paquete y devuelve un mensaje ICMP Time Exceeded, mecanismo exacto que aprovecha traceroute para mapear cada salto hasta el destino.",
            securityRiskOriginParagraph = "Cuando un administrador desconoce qué servicios escuchan en cada interfaz (0.0.0.0 frente a 127.0.0.1) o permite enrutamiento asimétrico sin firewall con estado, servicios diseñados únicamente para uso interno quedan expuestos a toda la red local o a redes vecinas. Además, en rutas con saltos intermedios no confiables (Wi-Fi públicos o ISPs con inspección), cualquier protocolo de capa de aplicación sin cifrado TLS deja expuesta toda la carga útil en cada salto.",
            exchangeFlowSteps = listOf(
                "El proceso cliente abre un socket local y genera el paquete TCP SYN (capa de transporte) encapsulado en IP con TTL=64.",
                "El Gateway 192.168.1.254 recibe la trama, valida su tabla de rutas, resta 1 al TTL (pasa a 63) y reenvía el paquete al primer router del proveedor ISP.",
                "Cada salto intermedio repite el reenvío basándose en el prefijo IP más específico (Longest Prefix Match) hasta entregar el paquete al servidor destino.",
                "El servidor destino responde con TCP SYN-ACK y luego tu equipo completa el Three-Way Handshake con ACK para iniciar la transferencia."
            ),
            secureIndicator = "Los servicios administrativos internos escuchan solo en 127.0.0.1 (loopback), el firewall filtra tráfico entrante no solicitado y los saltos locales corresponden únicamente al Gateway conocido.",
            exposedIndicator = "Servicios de depuración o bases de datos escuchando en 0.0.0.0:* accesibles desde toda la LAN, o saltos desconocidos interceptando el tráfico antes del Gateway oficial.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Trazado de saltos hasta Internet",
                    command = "traceroute 8.8.8.8",
                    purpose = "Envía sondas con TTL incremental (1, 2, 3...) para revelar cada router intermedio entre tu LAN y el servidor DNS 8.8.8.8."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría de sockets locales y estado del firewall",
                    command = "ss -tulnp && ufw status verbose",
                    purpose = "Lista todos los puertos TCP/UDP en escucha con dirección exacta (127.0.0.1 vs 0.0.0.0), proceso asociado y política activa del cortafuegos."
                )
            ),
            sampleTerminalOutput = """traceroute to 8.8.8.8 (8.8.8.8), 30 hops max
 1  192.168.1.254 (192.168.1.254)  1.51 ms  1.40 ms  1.38 ms
 2  10.40.0.1 (10.40.0.1)  9.82 ms  10.11 ms  9.74 ms
Netid State  Local Address:Port   Process
tcp   LISTEN 0.0.0.0:22           users:(("sshd",pid=812))
tcp   LISTEN 127.0.0.1:5432       users:(("postgres",pid=1044))""",
            outputInterpretations = listOf(
                OutputLineInterpretation("1  192.168.1.254  1.51 ms", "Confirma que el primer salto es tu Gateway autorizado y no un equipo intermedio no deseado."),
                OutputLineInterpretation("2  10.40.0.1  9.82 ms", "Primer nodo del proveedor de Internet (CGNAT/ISP); la latencia sube de ~1 ms a ~10 ms."),
                OutputLineInterpretation("tcp LISTEN 0.0.0.0:22 sshd", "El demonio SSH acepta conexiones en todas las interfaces; debe protegerse con reglas UFW y llaves."),
                OutputLineInterpretation("tcp LISTEN 127.0.0.1:5432 postgres", "Configuración segura: la base de datos solo acepta conexiones locales desde la propia máquina.")
            ),
            documentedAuditCase = "Auditoría interna de servidor Linux de desarrollo: al ejecutar `ss -tulnp` se descubrió que Redis (puerto 6379) estaba enlazado a `0.0.0.0:6379` en lugar de `127.0.0.1:6379` sin contraseña. Cualquier máquina en la misma subred podía leer y modificar claves en memoria.",
            hardeningConfigSnippet = """# Enlazar servicios internos únicamente a loopback (ejemplo redis.conf / postgresql.conf)
bind 127.0.0.1 ::1
# Aplicar política por defecto en UFW
ufw default deny incoming
ufw allow from 192.168.1.0/24 to any port 22 proto tcp
ufw enable""",
            verificationCommand = "ss -tulnp && ufw status",
            verificationExpectedResult = "Los servicios internos deben aparecer en 127.0.0.1 y `ufw status` debe reportar `Status: active` con las reglas mínimas necesarias."
        ),

        "m1_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "TCP y UDP utilizan identificadores de 16 bits (puertos 0 a 65535) para multiplexar múltiples servicios sobre una sola IP: puertos bien conocidos (0–1023 como 22 SSH, 23 Telnet, 53 DNS, 80 HTTP, 443 HTTPS), registrados (1024–49151) y efímeros (49152–65535). Durante un escaneo de puertos TCP, el cliente envía un segmento SYN al puerto destino; si el servicio escucha, responde SYN-ACK (puerto `open`); si no hay demonio escuchando, el sistema operativo responde RST (puerto `closed`); y si un firewall descarta silenciosamente el paquete sin respuesta, se clasifica como `filtered`. Con la detección de versión (`-sV`), Nmap completa la conexión y envía sondas de protocolo para leer el banner real del servicio.",
            securityRiskOriginParagraph = "Cada puerto abierto amplía la superficie de ataque: un servicio obsoleto o sin cifrado como Telnet (TCP 23) transmite credenciales en texto claro, mientras que servicios administrativos expuestos (como HTTP 8080 o SMB 445) permiten enumeración de versiones con fallos conocidos (CVE) y ataques de fuerza bruta automatizados. Dejar puertos olvidados tras pruebas o configuraciones de fábrica convierte un equipo normal en el punto de entrada de toda la red.",
            exchangeFlowSteps = listOf(
                "El auditor envía segmentos TCP SYN hacia los puertos del equipo objetivo (ej. 192.168.1.45) dentro del laboratorio autorizado.",
                "El puerto 23 (telnetd) responde SYN-ACK confirmando que el servicio está activo; el puerto 443 responde RST indicando que está cerrado.",
                "Con `-sV`, Nmap establece la sesión y lee el banner inicial (`Welcome to Generic IoT Cam telnetd`) para identificar software y versión.",
                "El defensor evalúa cada puerto `open`: desactiva servicios inseguros o los bloquea en firewall para que pasen a `closed` o `filtered`."
            ),
            secureIndicator = "Solo los puertos estrictamente necesarios aparecen en estado `open` (ej. 22 SSH actualizado o 443 HTTPS) y los protocolos en texto plano como Telnet (23) están cerrados o filtrados.",
            exposedIndicator = "Puertos legados o sospechosos en estado `open` (`23/tcp telnet`, `8080/tcp http-proxy`, `4444/tcp unknown-listener`) con versiones desactualizadas visibles en el banner.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Detección de puertos abiertos y versiones de servicio",
                    command = "nmap -sV 192.168.1.45",
                    purpose = "Escanea los puertos más comunes de la cámara IoT e interroga cada puerto abierto para conocer el nombre y versión del software."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría enfocada en puertos críticos y escucha local",
                    command = "nmap -sV -p 22,23,80,443,554,8080 192.168.1.254",
                    purpose = "Audita de forma rápida y precisa los puertos administrativos y de gestión sin generar ruido innecesario en el resto del rango."
                )
            ),
            sampleTerminalOutput = """PORT     STATE SERVICE VERSION
23/tcp   open  telnet  BusyBox telnetd (texto plano)
554/tcp  open  rtsp    Generic IoT RTSP 1.2
443/tcp  closed https""",
            outputInterpretations = listOf(
                OutputLineInterpretation("23/tcp open telnet BusyBox telnetd", "Hallazgo crítico: servicio de consola remota sin cifrado activo en la cámara IoT."),
                OutputLineInterpretation("554/tcp open rtsp", "Puerto de transmisión de video local; debe aislarse en VLAN IoT y exigir autenticación."),
                OutputLineInterpretation("443/tcp closed https", "El host respondió TCP RST: no existe servicio HTTPS escuchando en ese puerto.")
            ),
            documentedAuditCase = "Incidente global tipo Mirai en cámaras IP y routers domésticos: millones de dispositivos IoT llegaban con el puerto TCP 23 (Telnet) abierto por defecto y contraseñas de fábrica. Al escanear redes en busca del puerto 23 abierto, bots automatizados tomaban el control en segundos para lanzar ataques DDoS.",
            hardeningConfigSnippet = """# Desactivar Telnet y bloquear puerto 23 en firewall Linux
systemctl disable --now telnet.socket
ufw deny 23/tcp
# Mantener únicamente acceso cifrado SSH desde la LAN autorizada
ufw allow from 192.168.1.0/24 to any port 22 proto tcp""",
            verificationCommand = "nmap -p 23,22 192.168.1.45 && ufw status",
            verificationExpectedResult = "El puerto `23/tcp` debe cambiar a `filtered` o `closed` y la regla `23/tcp DENY` debe figurar activa en `ufw status`."
        ),

        "m1_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En la capa 2 (Ethernet / Wi-Fi 802.11), los dispositivos no se entregan tramas usando direcciones IP, sino direcciones físicas MAC de 48 bits (6 octetos hexadecimales, donde los 3 primeros conforman el OUI del fabricante). El protocolo ARP (Address Resolution Protocol) resuelve dinámicamente qué MAC corresponde a una IP local mediante un mensaje de difusión (`ARP Who-has 192.168.1.254?`) al que el dueño responde con un `ARP Reply` unicast. Cada sistema operativo guarda estas asociaciones en una caché ARP temporal durante pocos minutos para evitar repetir consultas constantes.",
            securityRiskOriginParagraph = "ARP es un protocolo sin estado y sin autenticación criptográfica: un equipo acepta respuestas ARP no solicitadas (Gratuitous ARP) y sobrescribe su tabla local sin comprobar quién las emitió. Por ello surge el riesgo de ARP Spoofing / MITM en LAN: un intruso conectado al mismo Wi-Fi puede anunciar su propia MAC haciéndose pasar por el Gateway 192.168.1.254, redirigiendo el tráfico de la víctima a través de su interfaz para inspeccionar sesiones sin cifrar o realizar denegación de servicio.",
            exchangeFlowSteps = listOf(
                "Tu laptop necesita enviar un paquete al Gateway 192.168.1.254 y verifica primero su caché ARP local.",
                "Si no existe entrada, difunde en capa 2 (`FF:FF:FF:FF:FF:FF`): `ARP Request: ¿Quién tiene 192.168.1.254?`.",
                "El router legítimo responde `ARP Reply: 192.168.1.254 está en A4:2B:8C:10:00:FE` y el host actualiza su tabla.",
                "En un escenario de suplantación, un host malicioso (`192.168.1.88`) envía respuestas falsas asociando `192.168.1.254` a su propia MAC, duplicando la MAC en `arp -a`."
            ),
            secureIndicator = "Cada IP en `arp -a` tiene una dirección MAC única, el fabricante OUI coincide con tus dispositivos conocidos y no existen dos IPs compartiendo la misma MAC.",
            exposedIndicator = "La IP del Gateway (`192.168.1.254`) y otro host (`192.168.1.88`) muestran exactamente la misma MAC en `arp -a`, o aparecen tramas ARP Reply masivas sin solicitud previa.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de la tabla caché ARP local",
                    command = "arp -a",
                    purpose = "Lista cada IP conocida de la subred junto con su dirección MAC asociada y la interfaz de red para detectar duplicados o equipos intrusos."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación con ip neigh y monitoreo de tramas ARP",
                    command = "ip neigh show && tcpdump -i wlan0 arp -c 10",
                    purpose = "Muestra el estado de vecinos (REACHABLE, STALE) y captura en vivo 10 paquetes ARP para detectar tormentas de respuestas no solicitadas."
                )
            ),
            sampleTerminalOutput = """? (192.168.1.254) at a4:2b:8c:10:00:fe [ether] on wlan0
? (192.168.1.45)  at b8:27:eb:55:21:08 [ether] on wlan0
? (192.168.1.88)  at de:ad:be:ef:42:99 [ether] on wlan0  [DESCONOCIDO]""",
            outputInterpretations = listOf(
                OutputLineInterpretation("192.168.1.254 at a4:2b:8c:10:00:fe", "Gateway legítimo CasaLab; guarda esta MAC de referencia para detectar cualquier cambio sospechoso."),
                OutputLineInterpretation("192.168.1.45 at b8:27:eb:55:21:08", "Dispositivo IoT reconocido; el prefijo OUI identifica el hardware de la cámara."),
                OutputLineInterpretation("192.168.1.88 at de:ad:be:ef:42:99", "Host no inventariado en tu LAN; requiere verificación física y aislamiento en el router.")
            ),
            documentedAuditCase = "Auditoría en oficina compartida: varios empleados reportaron alertas de certificado inválido al abrir un portal interno. Al ejecutar `arp -a` se comprobó que la IP del router compartía exactamente la misma dirección MAC que una laptop de invitado conectada al Wi-Fi corporativo sin aislamiento de clientes.",
            hardeningConfigSnippet = """# Entrada ARP estática para el Gateway en estaciones críticas (Linux)
ip neigh replace 192.168.1.254 lladdr a4:2b:8c:10:00:fe dev wlan0 nud permanent
# En switches administrables / routers empresariales:
# - Habilitar Dynamic ARP Inspection (DAI) y DHCP Snooping
# - Activar AP Isolation (Client Isolation) en Wi-Fi de invitados""",
            verificationCommand = "arp -a && nmap -sn 192.168.1.0/24",
            verificationExpectedResult = "Cada IP activa debe mapearse a una MAC única y reconocida, sin entradas duplicadas para `192.168.1.254`."
        ),

        "m1_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Antes de abrir cualquier página web, el sistema consulta DNS (habitualmente UDP/53) de forma recursiva para traducir el nombre de dominio (ej. `casita.local` o `portal.ejemplo.com`) en un registro `A` (IPv4) o `AAAA` (IPv6). Una vez obtenida la IP, si la conexión usa HTTP (TCP/80), las cabeceras, cookies y formularios viajan en texto ASCII legible en cada paquete capturado. En cambio, HTTPS (TCP/443) ejecuta primero un TLS Handshake donde el servidor presenta su certificado X.509 firmado por una Autoridad Certificadora (CA), se valida el nombre del dominio y se negocian llaves efímeras (ECDHE + AES-GCM/ChaCha20) que cifran todo el contenido posterior.",
            securityRiskOriginParagraph = "El riesgo aparece en dos frentes: primero, el DNS tradicional viaja sin cifrado en UDP/53, permitiendo que un intermediario en Wi-Fi público espíe todos los dominios visitados o inyecte respuestas falsas (DNS Spoofing). Segundo, cualquier servicio que siga operando en HTTP plano o con certificados autofirmados/caducados expone credenciales y cookies de sesión ante captura de paquetes (`tcpdump`) y ataques de degradación (SSL Strip).",
            exchangeFlowSteps = listOf(
                "El cliente envía una consulta `DNS Standard Query A` al servidor DNS configurado (ej. 192.168.1.254 o 1.1.1.1).",
                "El servidor DNS responde con el registro `A` (IP destino) y un TTL de caché.",
                "El navegador abre TCP/443 e inicia `TLS ClientHello` indicando versiones soportadas (TLS 1.3) y el nombre del sitio (SNI).",
                "El servidor envía su certificado X.509; el cliente comprueba firma CA, fecha de vigencia y dominio antes de cifrar las peticiones HTTP."
            ),
            secureIndicator = "Tráfico web en TCP/443 con TLS 1.3, certificado vigente emitido por CA confiable, DNS cifrado (DoT/DoH) activo y cabeceras HTTP ocultas en las capturas.",
            exposedIndicator = "Credenciales o cookies visibles en texto plano en capturas TCP/80 (`Authorization:` o `user=...&pass=...`), consultas DNS redirigidas a IPs desconocidas o certificado TLS vencido.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Resolución DNS y captura rápida de paquetes",
                    command = "nslookup casita.local && tcpdump -i wlan0",
                    purpose = "Verifica qué servidor DNS responde y qué IP devuelve, y observa el tráfico en la interfaz para distinguir texto plano de TLS."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Inspección criptográfica de certificado X.509 con OpenSSL",
                    command = "openssl x509 -in cert_portal.pem -text -noout",
                    purpose = "Extrae emisor (Issuer), sujeto (CN/SAN), fechas de validez y algoritmo de firma (SHA-256/RSA o ECDSA) del certificado del servidor."
                )
            ),
            sampleTerminalOutput = """Server:   192.168.1.254
Address:  192.168.1.254#53
Name:     casita.local
Address:  192.168.1.254
12:04:11 IP 192.168.1.10.52104 > 192.168.1.254.443: Flags [P.], TLSv1.3 Application Data
Issuer: CN=CyberLab Root CA | Not After : Dec 31 23:59:59 2027 GMT""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Server: 192.168.1.254#53", "Confirma qué resolvedor DNS atendió la consulta (puerto 53)."),
                OutputLineInterpretation("192.168.1.10.52104 > 192.168.1.254.443 TLSv1.3 Application Data", "La carga útil viaja cifrada: un observador en la LAN solo ve direcciones y puerto, nunca el contenido."),
                OutputLineInterpretation("Not After : Dec 31 23:59:59 2027 GMT", "Verifica que el certificado está vigente y no ha expirado.")
            ),
            documentedAuditCase = "Auditoría de intranet corporativa: los empleados iniciaban sesión en un portal interno en `http://portal.local` (puerto 80). Una captura pasiva autorizada con `tcpdump` demostró que el nombre de usuario y contraseña de administración eran legibles en texto claro en cada inicio de sesión.",
            hardeningConfigSnippet = """# Forzar redirección HTTP -> HTTPS y TLS moderno en Nginx
server {
    listen 80;
    return 301 https://${'$'}host${'$'}request_uri;
}
ssl_protocols TLSv1.2 TLSv1.3;
# En Android / cliente: activar DNS Privado (DoT)
# dns.quad9.net o 1dot1dot1dot1.cloudflare-dns.com""",
            verificationCommand = "openssl x509 -in cert_portal.pem -noout -dates -subject -issuer",
            verificationExpectedResult = "Muestra sujeto (CN) coincidente con el dominio, emisor confiable y vigencia activa sin errores de validación."
        ),

        // =====================================================================
        // MÓDULO 2: PYTHON PARA CIBERSEGURIDAD
        // =====================================================================
        "m2_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En Python 3 toda cadena (`str`) es inmutable y codificada internamente en Unicode UTF-8. Al procesar registros de red o archivos de configuración, operaciones como `.strip()` eliminan espacios y saltos de línea ocultos (`\\r\\n`), `.split('.')` divide una dirección IPv4 en una lista de 4 fragmentos, y la conversión controlada a enteros (`int()`) permite validar que cada octeto pertenezca al rango 0..255 (o usar el módulo estándar `ipaddress.ip_address()`). Trabajar con tipos bien definidos evita que entradas malformadas rompan scripts de auditoría automatizada.",
            securityRiskOriginParagraph = "Los errores de parsing en scripts de seguridad provocan falsos negativos críticos: si una línea de log contiene espacios adicionales, caracteres nulos o mayúsculas distintas (`192.168.1.88 ` vs `192.168.1.88`), una comparación ingenua de cadenas falla y deja pasar una IP sospechosa sin alertar. Además, aceptar cadenas sin validar antes de pasarlas a comandos del sistema puede abrir vulnerabilidades de inyección de comandos.",
            exchangeFlowSteps = listOf(
                "El script lee una línea cruda desde un archivo de log o entrada del auditor (`\" 192.168.1.88 | FAIL\\n \"`).",
                "Normaliza el texto con `.strip()` y separa los campos mediante `.split('|')` para aislar la dirección IP y el evento.",
                "Valida estructuralmente los 4 octetos numéricos (0–255) o usa `ipaddress.ip_address(ip)` para descartar líneas corruptas.",
                "Clasifica la IP como privada (RFC 1918) o pública y emite el resultado normalizado para las fases posteriores de correlación."
            ),
            secureIndicator = "El script limpia espacios, valida formato IP con `ipaddress` o verificación estricta de 4 octetos entre 0 y 255, y registra líneas inválidas sin detenerse.",
            exposedIndicator = "Parsing con índices fijos sin `.strip()` ni validación de formato, o concatenación directa de texto no validado en comandos `os.system()`.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección y ejecución del parser de IPs",
                    command = "cat parse_ips.py && python3 parse_ips.py",
                    purpose = "Permite leer el código fuente del script defensivo y ejecutarlo para validar y clasificar direcciones IP extraídas de registros."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación de integridad SHA-256 del script antes de ejecutar",
                    command = "sha256sum parse_ips.py && python3 -m py_compile parse_ips.py",
                    purpose = "Comprueba la huella criptográfica del script y valida su sintaxis antes de desplegarlo en un entorno de auditoría."
                )
            ),
            sampleTerminalOutput = """[OK] IP válida (Privada): 192.168.1.10
[OK] IP válida (Privada): 192.168.1.88
[DESCARTADA] Entrada malformada: 999.168.1.5
e3b0c44298fc1c149afbf4c8996fb924  parse_ips.py""",
            outputInterpretations = listOf(
                OutputLineInterpretation("[OK] IP válida (Privada): 192.168.1.88", "La cadena superó la validación de 4 octetos y pertenece a un rango privado RFC 1918."),
                OutputLineInterpretation("[DESCARTADA] Entrada malformada: 999.168.1.5", "El validador bloqueó un octeto fuera del rango 0..255 evitando un fallo en tiempo de ejecución."),
                OutputLineInterpretation("e3b0c442... parse_ips.py", "Huella SHA-256 única para confirmar que nadie alteró tu herramienta de auditoría.")
            ),
            documentedAuditCase = "Incidente en automatización de firewall corporativo: un script de ingestión de listas negras no limpiaba espacios ni validaba CIDR antes de cargar reglas; una línea corrupta con texto libre detuvo la actualización nocturna del bloqueo de IPs maliciosas durante 4 días.",
            hardeningConfigSnippet = """import ipaddress

def validar_ip(texto: str):
    limpia = texto.strip()
    try:
        obj = ipaddress.ip_address(limpia)
        return str(obj), obj.is_private
    except ValueError:
        return None, False""",
            verificationCommand = "python3 parse_ips.py && sha256sum parse_ips.py",
            verificationExpectedResult = "Todas las IPs válidas se clasifican sin excepciones no controladas y el hash SHA-256 se registra como línea base."
        ),

        "m2_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Python ofrece dos estructuras fundamentales para filtrar grandes volúmenes de datos de red: las listas (`list`), que conservan orden y duplicados con búsqueda lineal `O(n)`, y los conjuntos (`set`), implementados mediante tablas hash internas que garantizan elementos únicos y pertenencia en tiempo constante promedio `O(1)`. Al cruzar miles de eventos de `auth.log` contra una lista blanca de dispositivos autorizados, convertir la lista blanca en `set` permite calcular diferencias (`ips_detectadas - ips_autorizadas`) en milisegundos sin ciclos anidados lentos.",
            securityRiskOriginParagraph = "Cuando un analista revisa logs manualmente o usa estructuras con duplicados sin deduplicar, un ruido de miles de eventos legítimos oculta fácilmente una única IP intrusa (`192.168.1.88`). Además, filtrar listas extensas usando búsquedas `O(n²)` provoca cuellos de botella en servidores de monitoreo SOC cuando se produce un pico real de tráfico o fuerza bruta.",
            exchangeFlowSteps = listOf(
                "El script carga el inventario autorizado (`autorizadas = {\"192.168.1.10\", \"192.168.1.15\", \"192.168.1.254\"}`) como un `set` en memoria.",
                "Recorre cada línea de `auth.log`, extrae la IP origen y la añade al conjunto `observadas` eliminando duplicados automáticamente.",
                "Calcula la operación de conjuntos `intrusas = observadas - autorizadas` para aislar en `O(1)` por elemento cualquier IP fuera de inventario.",
                "Cruza el resultado con los eventos `FAIL` para priorizar alertas de bloqueo inmediato."
            ),
            secureIndicator = "La diferencia `observadas - autorizadas` devuelve un conjunto vacío (`set()`), confirmando que todas las IPs activas pertenecen al inventario aprobado.",
            exposedIndicator = "Aparecen IPs no registradas en la diferencia de conjuntos (ej. `192.168.1.88`) acompañadas de múltiples eventos `FAIL` en `auth.log`.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Ejecución del filtro de IPs y conjuntos",
                    command = "python3 filter_iocs.py",
                    purpose = "Deduplica IPs detectadas en los registros y calcula cuáles no pertenecen a la lista blanca de CasaLab."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Cruce rápido desde terminal con grep y conteo ordenado",
                    command = "grep FAIL auth.log | sort | uniq -c",
                    purpose = "Combina filtrado de patrones y conteo de ocurrencias directamente en shell para corroborar los resultados del script Python."
                )
            ),
            sampleTerminalOutput = """Total de registros analizados: 18
IPs únicas detectadas: {'192.168.1.10', '192.168.1.15', '192.168.1.88'}
[ALERTA] IPs fuera de inventario: {'192.168.1.88'}
10:02:11 | 192.168.1.88 | admin | FAIL (x4)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("IPs únicas detectadas: {...}", "El uso de `set` comprimió 18 líneas repetidas en solo 3 direcciones distintas."),
                OutputLineInterpretation("[ALERTA] IPs fuera de inventario: {'192.168.1.88'}", "Resultado exacto de la resta de conjuntos `detectadas - autorizadas`."),
                OutputLineInterpretation("FAIL (x4)", "Confirma intentos repetidos de autenticación fallida desde esa IP desconocida.")
            ),
            documentedAuditCase = "Revisión de acceso VPN en empresa mediana: al cruzar con un `set` de Python los registros de inicio de sesión mensual contra el inventario de IPs corporativas, se detectó una cuenta de proveedor antiguo intentando acceder desde 3 IPs no autorizadas durante fines de semana.",
            hardeningConfigSnippet = """autorizadas = {"192.168.1.10", "192.168.1.15", "192.168.1.254"}
detectadas = {linea.split("|")[1].strip() for linea in logs if "|" in linea}
no_autorizadas = detectadas - autorizadas
for ip in sorted(no_autorizadas):
    print(f"[BLOQUEO SUGERIDO] IP fuera de inventario: {ip}")""",
            verificationCommand = "python3 filter_iocs.py && grep FAIL auth.log",
            verificationExpectedResult = "Debe aislar con precisión `192.168.1.88` sin falsos positivos sobre las IPs legítimas del inventario."
        ),

        "m2_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Los diccionarios (`dict`) en Python asocian claves únicas con valores estructurados (`{23: 'telnetd', 443: 'https', 8080: 'http-proxy'}`) mediante tablas hash de acceso inmediato `O(1)`. Al iterar sobre `.items()` dentro de un bucle `for`, un script auditor puede evaluar simultáneamente el número de puerto, el nombre del servicio y su nivel de riesgo frente a una política declarativa de puertos permitidos versus prohibidos, generando salidas consistentes y reproducibles.",
            securityRiskOriginParagraph = "Evaluar resultados de escaneo de forma manual induce fatiga visual: en redes con 20 o 50 equipos es fácil pasar por alto un puerto 23 (Telnet) o 8080 (WAN admin) abierto en un único dispositivo secundario. Asimismo, almacenar scripts de auditoría con permisos demasiado amplios (`chmod 777`) permite que otros usuarios locales los alteren para ocultar puertos comprometidos.",
            exchangeFlowSteps = listOf(
                "El script define un diccionario con el inventario de puertos detectados por equipo y un conjunto de política de alto riesgo (`{23, 80, 445, 4444, 8080}`).",
                "Itera mediante `for puerto, servicio in puertos.items():` evaluando cada par clave-valor.",
                "Asigna severidad (`CRÍTICO`, `MEDIO`, `OK`) según si el puerto está cifrado y autorizado en la línea base.",
                "Imprime un resumen accionable con los puertos que deben cerrarse en el firewall o deshabilitarse en `systemctl`."
            ),
            secureIndicator = "El script clasifica todos los puertos abiertos contra una lista blanca estricta y el propio archivo `.py` tiene permisos restringidos (`chmod 700` o `600`).",
            exposedIndicator = "Puertos críticos (`23`, `8080`, `4444`) sin clasificar o script de auditoría modificable por cualquier usuario del sistema (`-rwxrwxrwx`).",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Revisión y ejecución del auditor de puertos en Python",
                    command = "cat audit_ports.py && python3 audit_ports.py",
                    purpose = "Inspecciona el diccionario de servicios y ejecuta la evaluación automatizada de riesgo por cada puerto."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Endurecimiento de permisos del script auditor en Linux",
                    command = "chmod 700 audit_ports.py && ls -la audit_ports.py",
                    purpose = "Restringe lectura, escritura y ejecución exclusivamente al propietario (`rwx------`) para proteger la integridad de la herramienta."
                )
            ),
            sampleTerminalOutput = """=== Auditoría de Puertos: 192.168.1.254 ===
[CRÍTICO] Puerto 23   -> telnetd (Sin cifrado: desactivar)
[ALERTA]  Puerto 8080 -> http-proxy WAN (Cerrar acceso externo)
[SEGURO]  Puerto 22   -> OpenSSH 8.9
-rwx------ 1 estudiante estudiante 812 audit_ports.py""",
            outputInterpretations = listOf(
                OutputLineInterpretation("[CRÍTICO] Puerto 23 -> telnetd", "Detectado por coincidencia exacta en el conjunto de puertos de texto plano."),
                OutputLineInterpretation("[ALERTA] Puerto 8080 -> http-proxy WAN", "Panel administrativo expuesto que requiere cierre inmediato en firewall."),
                OutputLineInterpretation("-rwx------ 1 estudiante", "Permisos 700 confirmados: solo el dueño puede leer, editar o ejecutar el script.")
            ),
            documentedAuditCase = "Auditoría de cumplimiento en laboratorio universitario: un inventario automatizado en Python con diccionarios de puertos permitió revisar 42 estaciones en 3 segundos y descubrió 4 máquinas con VNC (5900) y Telnet (23) heredados de prácticas anteriores.",
            hardeningConfigSnippet = """PUERTOS_PROHIBIDOS = {23: "Telnet sin cifrar", 8080: "Admin WAN", 4444: "Servicio no autorizado"}
for puerto, banner in escaneo.items():
    if puerto in PUERTOS_PROHIBIDOS:
        print(f"[BLOQUEAR] {puerto}/tcp ({banner}) -> {PUERTOS_PROHIBIDOS[puerto]}")""",
            verificationCommand = "python3 audit_ports.py && ls -la audit_ports.py",
            verificationExpectedResult = "El script reporta con exactitud los puertos de riesgo y los permisos del archivo figuran como `-rwx------`."
        ),

        "m2_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Encapsular lógica defensiva en funciones puras (`def evaluar_clave(clave: str) -> dict:`) mejora la legibilidad, facilita pruebas unitarias y evita duplicación de código. En evaluación de contraseñas, la entropía en bits se estima como `H = L * log2(N)`, donde `L` es la longitud y `N` es el tamaño del espacio de caracteres usado (26 minúsculas, 26 mayúsculas, 10 dígitos, ~32 símbolos). Además de la entropía matemática, las políticas modernas (NIST SP 800-63B) comprueban longitud mínima (>=12–14 caracteres) y rechazo de contraseñas comunes o filtradas en diccionarios.",
            securityRiskOriginParagraph = "Contraseñas cortas como `admin` o `wifi2026` tienen una entropía inferior a 35 bits y pueden ser adivinadas en milisegundos mediante ataques de diccionario offline cuando se filtra un hash débil (MD5/SHA-1) o un handshake WPA2. Peor aún, validar contraseñas únicamente con reglas rígidas sin longitud mínima ni bloqueo de palabras frecuentes produce claves predecibles como `Verano2026!`.",
            exchangeFlowSteps = listOf(
                "El usuario o política de auditoría entrega una contraseña candidata a la función `evaluar_clave()`.",
                "La función verifica longitud mínima (>=12), diversidad de clases de caracteres y ausencia en una lista de contraseñas prohibidas (`admin`, `123456`, `password`).",
                "Calcula la entropía estimada en bits con `math.log2()` y asigna un nivel (`DÉBIL`, `MEDIA`, `FUERTE`).",
                "Devuelve un diccionario estructurado con diagnóstico y recomendaciones concretas sin almacenar la contraseña en texto plano en logs."
            ),
            secureIndicator = "Contraseña de 14+ caracteres (o frase de paso de 4+ palabras aleatorias), entropía >= 65 bits, ausente en diccionarios comunes y acompañada de MFA.",
            exposedIndicator = "Credenciales de fábrica (`admin/admin`), longitud menor a 10 caracteres, patrones predecibles o almacenamiento de claves en texto plano dentro del código fuente.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Auditoría de fortaleza de contraseñas con Python",
                    command = "cat check_pass.py && python3 check_pass.py",
                    purpose = "Revisa la función modular de validación y evalúa ejemplos de claves débiles frente a contraseñas robustas."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Revisión de política corporativa de contraseñas y MFA",
                    command = "cat mfa_policy.conf",
                    purpose = "Comprueba los parámetros exigidos de longitud mínima, rotación ante incidente y obligatoriedad de autenticación multifactor."
                )
            ),
            sampleTerminalOutput = """admin              => 23.5 bits -> [DÉBIL] En lista de claves por defecto
wifi2026           => 41.4 bits -> [MEDIA] Longitud insuficiente (<12)
CasaLab_Segura#26! => 117.9 bits -> [FUERTE] Cumple política NIST + MFA""",
            outputInterpretations = listOf(
                OutputLineInterpretation("admin => 23.5 bits -> [DÉBIL]", "Credencial crítica que cae al instante frente a cualquier diccionario básico."),
                OutputLineInterpretation("wifi2026 => 41.4 bits -> [MEDIA]", "Solo usa minúsculas y dígitos con 8 caracteres; vulnerable a fuerza bruta con GPU."),
                OutputLineInterpretation("CasaLab_Segura#26! => 117.9 bits -> [FUERTE]", "Supera holgadamente los 65 bits recomendados combinando longitud y conjunto amplio.")
            ),
            documentedAuditCase = "Auditoría de cuentas en PyME: al ejecutar un script validador sobre políticas de acceso (sin exponer contraseñas en claro), se comprobó que el 38% de los paneles internos seguían aceptando contraseñas de 6 caracteres sin límite de reintentos ni 2FA.",
            hardeningConfigSnippet = """# Política recomendada (mfa_policy.conf / PAM pwquality)
minlen = 14
dictcheck = 1
maxrepeat = 3
mfa_required = true
password_hashing = argon2id""",
            verificationCommand = "python3 check_pass.py && cat mfa_policy.conf",
            verificationExpectedResult = "Las claves débiles quedan rechazadas automáticamente y `mfa_policy.conf` confirma `minlen >= 12` y `mfa_required = true`."
        ),

        "m2_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En automatización de seguridad, los archivos de log pueden faltar, estar corruptos o carecer de permisos de lectura. El manejo estructurado de excepciones (`try / except FileNotFoundError / PermissionError / ValueError / finally`) impide que un error en una sola línea aborte toda la auditoría. Al combinar `with open(..., encoding='utf-8') as f:` (gestor de contexto que cierra descriptores de archivo automáticamente) con la generación de un reporte determinista y su huella `SHA-256`, se asegura trazabilidad profesional.",
            securityRiskOriginParagraph = "Un script sin manejo de errores o con un bloque `except: pass` silencioso representa un grave peligro operativo: puede ocultar que nunca leyó el archivo `auth.log` y reportar erróneamente `0 alertas encontradas`, generando una falsa sensación de seguridad mientras un incidente permanece activo.",
            exchangeFlowSteps = listOf(
                "El script intenta abrir el archivo de registros usando `with open('auth.log', 'r', encoding='utf-8')` dentro de un bloque `try`.",
                "Captura excepciones específicas (`FileNotFoundError`, `PermissionError`, `ValueError`) registrando el motivo exacto del fallo en vez de silenciarlo.",
                "Genera el archivo `reporte_auditoria.txt` con marca de tiempo, hallazgos clasificados y recomendaciones defensivas.",
                "Calcula la huella criptográfica `sha256sum reporte_auditoria.txt` para certificar que el informe no sea alterado posteriormente."
            ),
            secureIndicator = "Excepciones específicas capturadas y registradas con claridad, cierre automático con `with open(...)`, y reporte sellado con hash SHA-256.",
            exposedIndicator = "Uso de `except: pass` que oculta fallos de lectura, trazas crudas con rutas sensibles mostradas a usuarios finales o reportes sin control de integridad.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Generación del reporte defensivo en Python",
                    command = "cat gen_report.py && python3 gen_report.py",
                    purpose = "Inspecciona el manejo de excepciones `try/except` y genera el informe técnico consolidado `reporte_auditoria.txt`."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Sellado de integridad del reporte con SHA-256",
                    command = "sha256sum reporte_auditoria.txt && cat reporte_auditoria.txt",
                    purpose = "Calcula el resumen criptográfico del reporte generado y verifica su contenido final antes de archivarlo."
                )
            ),
            sampleTerminalOutput = """[INFO] Leyendo auth.log de forma segura...
[WARN] Línea 7 ignorada por formato incompleto (ValueError controlado)
[OK] Reporte guardado en reporte_auditoria.txt (2 hallazgos)
9c81f4a2e710b3c5d8a1...  reporte_auditoria.txt""",
            outputInterpretations = listOf(
                OutputLineInterpretation("[WARN] Línea 7 ignorada (ValueError controlado)", "El script manejó una línea corrupta sin colapsar y dejó registro visible del aviso."),
                OutputLineInterpretation("[OK] Reporte guardado (2 hallazgos)", "Confirma escritura exitosa y cierre seguro del descriptor de archivo."),
                OutputLineInterpretation("9c81f4a2... reporte_auditoria.txt", "Firma SHA-256 que garantiza integridad documental del informe de auditoría.")
            ),
            documentedAuditCase = "Fallo real en monitoreo nocturno: un proceso de recolección de logs usaba `except Exception: pass`; tras una rotación de archivos que cambió permisos de lectura, el sistema envió reportes diarios de 'Sin incidentes' durante dos semanas sin haber leído una sola línea.",
            hardeningConfigSnippet = """try:
    with open("auth.log", "r", encoding="utf-8") as f:
        lineas = f.readlines()
except FileNotFoundError:
    print("[ERROR] Archivo auth.log no encontrado; auditoría incompleta.")
except PermissionError:
    print("[ERROR] Permisos insuficientes para leer auth.log.")""",
            verificationCommand = "python3 gen_report.py && sha256sum reporte_auditoria.txt",
            verificationExpectedResult = "Debe generar `reporte_auditoria.txt` sin traceback no manejado y devolver un hash SHA-256 de 64 caracteres hexadecimales."
        )
    )
}
