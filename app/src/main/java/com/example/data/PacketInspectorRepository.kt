package com.example.data

enum class PacketProtocol(val label: String) {
    HTTP("HTTP"),
    HTTPS("HTTPS"),
    DNS("DNS"),
    ARP("ARP")
}

data class SimulatedPacket(
    val id: String,
    val number: Int,
    val timestamp: String,
    val sourceIp: String,
    val destinationIp: String,
    val protocol: PacketProtocol,
    val lengthBytes: Int,
    val summary: String,
    val headers: List<Pair<String, String>>,
    val payloadPreview: String,
    val isInsecure: Boolean,
    val threatCategory: String,
    val technicalExplanation: String,
    val defenseTip: String
)

object PacketInspectorRepository {

    fun getCapturedPackets(): List<SimulatedPacket> = listOf(
        SimulatedPacket(
            id = "pkt_01_http_login",
            number = 1,
            timestamp = "00:00.142",
            sourceIp = "192.168.1.10",
            destinationIp = "192.168.1.254",
            protocol = PacketProtocol.HTTP,
            lengthBytes = 412,
            summary = "POST /login HTTP/1.1 (application/x-www-form-urlencoded)",
            headers = listOf(
                "Capa 2 (Ethernet)" to "Src: A4:5E:60:11:22:33 -> Dst: 00:1A:2B:3C:4D:01",
                "Capa 3 (IPv4)" to "192.168.1.10 -> 192.168.1.254 (TTL=64)",
                "Capa 4 (TCP)" to "Src Port: 51422 -> Dst Port: 80 [PSH, ACK]",
                "Capa 7 (HTTP)" to "POST /login HTTP/1.1 · Host: router.casalab.local · Sin TLS"
            ),
            payloadPreview = """POST /login HTTP/1.1
Host: 192.168.1.254
Content-Type: application/x-www-form-urlencoded

usuario=admin&clave=CasaLab2026!&recordar=true""",
            isInsecure = true,
            threatCategory = "Credenciales en texto plano (HTTP puerto 80)",
            technicalExplanation = "El tráfico HTTP sin TLS viaja completamente legible por la red. Cualquier atacante en el mismo Wi-Fi o con acceso a un punto intermedio puede leer la contraseña 'CasaLab2026!' al instante.",
            defenseTip = "Usa siempre HTTPS (TLS 1.3 en puerto 443) y activa HSTS para impedir degradaciones a HTTP."
        ),
        SimulatedPacket(
            id = "pkt_02_https_bank",
            number = 2,
            timestamp = "00:00.890",
            sourceIp = "192.168.1.10",
            destinationIp = "142.250.190.46",
            protocol = PacketProtocol.HTTPS,
            lengthBytes = 684,
            summary = "TLSv1.3 Application Data [Cifrado AES_256_GCM]",
            headers = listOf(
                "Capa 2 (Ethernet)" to "Src: A4:5E:60:11:22:33 -> Dst: 00:1A:2B:3C:4D:01",
                "Capa 3 (IPv4)" to "192.168.1.10 -> 142.250.190.46 (TTL=64)",
                "Capa 4 (TCP)" to "Src Port: 51488 -> Dst Port: 443 [PSH, ACK]",
                "Capa 7 (TLS 1.3)" to "Cipher: TLS_AES_256_GCM_SHA384 · Certificado X.509 válido"
            ),
            payloadPreview = """TLSv1.3 Record Layer: Application Data Protocol: http-over-tls
Encrypted Application Data (hex):
9f 4b 81 c2 0e 77 d4 1a 63 8b f0 21 5c e9 44 a1
3b 7c 19 88 04 d2 55 90 a7 ee 62 11 0d f3 7a c8""",
            isInsecure = false,
            threatCategory = "Tráfico web cifrado seguro (HTTPS / TLS 1.3)",
            technicalExplanation = "Este paquete utiliza TLS 1.3 con cifrado autenticado AES-256-GCM sobre el puerto 443. Aunque alguien capture el paquete en la red local, solo verá bytes cifrados ilegibles.",
            defenseTip = "Mantén TLS 1.2/1.3 actualizado y verifica que los certificados no muestren advertencias en el navegador."
        ),
        SimulatedPacket(
            id = "pkt_03_dns_normal",
            number = 3,
            timestamp = "00:01.305",
            sourceIp = "192.168.1.15",
            destinationIp = "1.1.1.1",
            protocol = PacketProtocol.DNS,
            lengthBytes = 78,
            summary = "Standard query A docs.python.org",
            headers = listOf(
                "Capa 3 (IPv4)" to "192.168.1.15 -> 1.1.1.1 (Cloudflare DNS)",
                "Capa 4 (UDP)" to "Src Port: 59014 -> Dst Port: 53",
                "Capa 7 (DNS)" to "Transaction ID: 0x4a21 · Flags: Standard Query (RD=1)",
                "Pregunta DNS" to "Name: docs.python.org · Type: A (IPv4)"
            ),
            payloadPreview = """Queries:
  docs.python.org: type A, class IN
Answer:
  docs.python.org -> 151.101.64.223 (TTL 300s)""",
            isInsecure = false,
            threatCategory = "Resolución DNS estándar legítima",
            technicalExplanation = "Consulta DNS normal hacia un dominio oficial conocido (docs.python.org) y a un servidor DNS confiable (1.1.1.1) con longitud y formato esperados.",
            defenseTip = "Como buena práctica adicional de privacidad, puedes activar DNS sobre HTTPS (DoH) o DNS Privado en Android."
        ),
        SimulatedPacket(
            id = "pkt_04_arp_spoof",
            number = 4,
            timestamp = "00:02.118",
            sourceIp = "192.168.1.88",
            destinationIp = "192.168.1.10",
            protocol = PacketProtocol.ARP,
            lengthBytes = 42,
            summary = "ARP Reply gratuito: 192.168.1.254 está en DE:AD:BE:EF:88:99",
            headers = listOf(
                "Capa 2 (Ethernet)" to "Src: DE:AD:BE:EF:88:99 -> Dst: A4:5E:60:11:22:33",
                "Capa 2.5 (ARP)" to "Opcode: Reply (2) · Sin solicitud previa (Gratuitous ARP)",
                "IP Suplantada" to "Sender IP: 192.168.1.254 (Puerta de enlace / Módem)",
                "MAC Real del Módem" to "Esperada: 00:1A:2B:3C:4D:01 · Recibida: DE:AD:BE:EF:88:99"
            ),
            payloadPreview = """Address Resolution Protocol (reply)
  Sender MAC address: DE:AD:BE:EF:88:99 (Dispositivo intruso .88)
  Sender IP address:  192.168.1.254     (¡Suplanta al Router!)
  Target IP address:  192.168.1.10""",
            isInsecure = true,
            threatCategory = "Ataque ARP Spoofing / Envenenamiento caché ARP (MITM)",
            technicalExplanation = "El equipo intruso (MAC DE:AD:BE:EF:88:99) envía respuestas ARP falsas diciendo que él es el módem 192.168.1.254 para interceptar todo tu tráfico en un ataque Hombre en el Medio (MITM).",
            defenseTip = "Usa inspección ARP dinámica (DAI) en redes corporativas, bloquea el dispositivo intruso y exige HTTPS/VPN."
        ),
        SimulatedPacket(
            id = "pkt_05_http_cookie",
            number = 5,
            timestamp = "00:02.974",
            sourceIp = "192.168.1.10",
            destinationIp = "198.51.100.24",
            protocol = PacketProtocol.HTTP,
            lengthBytes = 356,
            summary = "GET /panel HTTP/1.1 [Cookie de sesión sin cifrar]",
            headers = listOf(
                "Capa 3 (IPv4)" to "192.168.1.10 -> 198.51.100.24",
                "Capa 4 (TCP)" to "Src Port: 51610 -> Dst Port: 80 [PSH, ACK]",
                "Capa 7 (HTTP)" to "GET /panel HTTP/1.1 · Cookie expuesta sin atributo Secure"
            ),
            payloadPreview = """GET /panel HTTP/1.1
Host: intranet-legada.ejemplo.net
Cookie: PHPSESSID=9a8b7c6d5e4f3a2b1c0d; role=admin
User-Agent: Mozilla/5.0 (Android)""",
            isInsecure = true,
            threatCategory = "Secuestro de sesión (Cookie enviada por HTTP sin cifrado)",
            technicalExplanation = "Aunque no se envíe una contraseña en este paquete, la cookie 'PHPSESSID' viaja en texto plano. Quien la copie puede suplantar la sesión de administrador sin conocer la clave.",
            defenseTip = "Configura todas las cookies de sesión con los atributos Secure, HttpOnly y SameSite=Strict sobre HTTPS."
        ),
        SimulatedPacket(
            id = "pkt_06_arp_normal",
            number = 6,
            timestamp = "00:03.410",
            sourceIp = "192.168.1.10",
            destinationIp = "Broadcast",
            protocol = PacketProtocol.ARP,
            lengthBytes = 42,
            summary = "Who has 192.168.1.254? Tell 192.168.1.10",
            headers = listOf(
                "Capa 2 (Ethernet)" to "Src: A4:5E:60:11:22:33 -> Dst: FF:FF:FF:FF:FF:FF",
                "Capa 2.5 (ARP)" to "Opcode: Request (1) · Consulta normal de descubrimiento LAN",
                "IP Origen" to "192.168.1.10 (Tu equipo de laboratorio)",
                "IP Buscada" to "192.168.1.254 (Gateway)"
            ),
            payloadPreview = """Address Resolution Protocol (request)
  Sender MAC address: A4:5E:60:11:22:33
  Sender IP address:  192.168.1.10
  Target MAC address: 00:00:00:00:00:00
  Target IP address:  192.168.1.254""",
            isInsecure = false,
            threatCategory = "Solicitud ARP normal en red local",
            technicalExplanation = "Es el funcionamiento normal de ARP: tu dispositivo pregunta mediante broadcast cuál es la dirección MAC del router antes de enviar paquetes fuera de la red local.",
            defenseTip = "Compara siempre las solicitudes legítimas con respuestas duplicadas o cambios repentinos de MAC en `arp -a`."
        ),
        SimulatedPacket(
            id = "pkt_07_dns_tunnel",
            number = 7,
            timestamp = "00:04.225",
            sourceIp = "192.168.1.88",
            destinationIp = "203.0.113.77",
            protocol = PacketProtocol.DNS,
            lengthBytes = 194,
            summary = "Standard query TXT 6461746f735f726f6261646f73.c2-exfil.xyz",
            headers = listOf(
                "Capa 3 (IPv4)" to "192.168.1.88 -> 203.0.113.77 (Servidor DNS externo no autorizado)",
                "Capa 4 (UDP)" to "Src Port: 49812 -> Dst Port: 53",
                "Capa 7 (DNS)" to "Type: TXT · Subdominio hexadecimal sospechosamente largo"
            ),
            payloadPreview = """Queries:
  6461746f735f726f6261646f73.c2-exfil.xyz: type TXT, class IN
  (Nota: 6461746f735f726f6261646f73 en Hex = "datos_robados")""",
            isInsecure = true,
            threatCategory = "Exfiltración de datos por DNS Tunneling",
            technicalExplanation = "El equipo sospechoso (.88) codifica datos en hexadecimal dentro de subdominios DNS dirigidos a un servidor externo no autorizado (.xyz) para evadir firewalls que dejan abierto el puerto 53.",
            defenseTip = "Bloquea DNS saliente directo a IPs externas en el firewall, fuerza un resolver interno y monitorea consultas TXT anómalas."
        ),
        SimulatedPacket(
            id = "pkt_08_https_api",
            number = 8,
            timestamp = "00:05.012",
            sourceIp = "192.168.1.10",
            destinationIp = "140.82.121.4",
            protocol = PacketProtocol.HTTPS,
            lengthBytes = 520,
            summary = "TLSv1.3 Client Hello -> api.github.com (SNI verificado)",
            headers = listOf(
                "Capa 3 (IPv4)" to "192.168.1.10 -> 140.82.121.4 (GitHub)",
                "Capa 4 (TCP)" to "Src Port: 51704 -> Dst Port: 443 [PSH, ACK]",
                "Capa 7 (TLS 1.3)" to "Handshake TLS 1.3 · SNI: api.github.com · ALPN: h2"
            ),
            payloadPreview = """TLSv1.3 Handshake Protocol: Client Hello
  Supported Versions: TLS 1.3 (0x0304)
  Server Name Indication: api.github.com
  Key Share: x25519 (Intercambio de claves efímero PFS)""",
            isInsecure = false,
            threatCategory = "Negociación segura TLS 1.3 con Perfect Forward Secrecy",
            technicalExplanation = "El cliente inicia una conexión cifrada moderna TLS 1.3 usando curvas elípticas efímeras (x25519), garantizando confidencialidad e integridad de la API.",
            defenseTip = "Deshabilita protocolos obsoletos (SSLv3, TLS 1.0 y 1.1) en tus servidores y servicios."
        )
    )
}
