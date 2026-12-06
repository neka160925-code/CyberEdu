package com.example.data

import com.example.data.curriculum.BootcampModules1To2
import com.example.data.curriculum.BootcampModules3To4
import com.example.data.curriculum.BootcampModules5To6
import com.example.data.curriculum.BootcampModules7To8
import com.example.model.CourseModule
import com.example.model.DeviceKind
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

    fun getModules(): List<CourseModule> =
        BootcampModules1To2.getModules() +
            BootcampModules3To4.getModules() +
            BootcampModules5To6.getModules() +
            BootcampModules7To8.getModules()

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
