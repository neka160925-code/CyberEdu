package com.example.data

import com.example.data.curriculum.BootcampModule10WebOwasp
import com.example.data.curriculum.BootcampModule9Mobile
import com.example.data.curriculum.BootcampModules1To2
import com.example.data.curriculum.BootcampModules3To4
import com.example.data.curriculum.BootcampModules5To6
import com.example.data.curriculum.BootcampModules7To8
import com.example.data.curriculum.DeepLessonContentCatalog
import com.example.data.curriculum.MultiPhaseLabsCatalog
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

    fun getModules(): List<CourseModule> = DeepLessonContentCatalog.enrichModules(
        MultiPhaseLabsCatalog.enrichModules(
            BootcampModules1To2.getModules() +
                BootcampModules3To4.getModules() +
                BootcampModules5To6.getModules() +
                BootcampModules7To8.getModules() +
                listOf(
                    BootcampModule9Mobile.getModule(),
                    BootcampModule10WebOwasp.getModule()
                )
        )
    )

    fun getPythonTemplates(): List<PythonTemplate> = listOf(
        PythonTemplate(
            id = "tpl_gen_password",
            title = "Generador Claves",
            levelLabel = "Rápido",
            description = "Genera contraseñas seguras con mayúsculas, minúsculas, números y símbolos.",
            code = """# Generador rápido de contraseñas seguras (offline)
import random

minusculas = "abcdefghijkmnpqrstuvwxyz"
mayusculas = "ABCDEFGHJKLMNPQRSTUVWXYZ"
digitos = "23456789"
simbolos = "!@#%&*_-+="
todos = minusculas + mayusculas + digitos + simbolos

def generar_clave(longitud=16):
    clave = [
        random.choice(minusculas),
        random.choice(mayusculas),
        random.choice(digitos),
        random.choice(simbolos)
    ]
    while len(clave) < longitud:
        clave.append(random.choice(todos))
    random.shuffle(clave)
    return "".join(clave)

print("=== Claves Recomendadas (16 chars) ===")
for i in range(3):
    print("Opción", i + 1, "->", generar_clave(16))
"""
        ),
        PythonTemplate(
            id = "tpl_entropy",
            title = "Analizador Entropía",
            levelLabel = "Cripto",
            description = "Calcula la entropía en bits de una contraseña para medir su resistencia a fuerza bruta.",
            code = """# Analizador de entropía de contraseñas (bits)
import math

def medir_entropia(clave):
    alfabeto = 0
    if any(c.islower() for c in clave): alfabeto += 26
    if any(c.isupper() for c in clave): alfabeto += 26
    if any(c.isdigit() for c in clave): alfabeto += 10
    if any(not c.isalnum() for c in clave): alfabeto += 32
    if alfabeto == 0:
        return 0.0
    return round(len(clave) * math.log(alfabeto, 2), 1)

muestras = ["admin", "wifi2026", "CasaLab_Segura#2026"]
for m in muestras:
    bits = medir_entropia(m)
    nivel = "FUERTE" if bits >= 60 else ("MEDIA" if bits >= 40 else "DÉBIL")
    print(m, "=>", bits, "bits ->", nivel)
"""
        ),
        PythonTemplate(
            id = "tpl_codec_b64_hex",
            title = "Codec Base64/Hex",
            levelLabel = "CTF",
            description = "Codifica y decodifica cadenas Base64 y Hexadecimal para retos CTF y análisis forense.",
            code = """# Decodificador y Codificador Base64 / Hexadecimal
import base64

mensaje_b64 = "RkxBR3tiYXNlNjRfZGVjb2RlX2RlZmVuc2l2b30="
decodificado_b64 = base64.b64decode(mensaje_b64).decode("utf-8")
print("Base64 -> Texto:", decodificado_b64)

hex_str = "464c41477b6865785f615f746578746f5f323032367d"
decodificado_hex = ""
for i in range(0, len(hex_str), 2):
    decodificado_hex += chr(int(hex_str[i:i+2], 16))
print("Hex    -> Texto:", decodificado_hex)
"""
        ),
        PythonTemplate(
            id = "tpl_log_parser",
            title = "Parser de Logs",
            levelLabel = "Blue Team",
            description = "Analiza logs de acceso simulados y alerta IPs con múltiples intentos fallidos (fuerza bruta).",
            code = """# Parser Blue Team de registros de acceso
logs = [
    "10:01:02 | 192.168.1.10 | admin | OK",
    "10:02:11 | 192.168.1.88 | admin | FAIL",
    "10:02:13 | 192.168.1.88 | root  | FAIL",
    "10:02:15 | 192.168.1.88 | admin | FAIL",
    "10:02:17 | 192.168.1.88 | guest | FAIL",
    "10:04:00 | 192.168.1.15 | ana   | OK"
]

fallos_por_ip = {}
for linea in logs:
    partes = [p.strip() for p in linea.split("|")]
    ip, estado = partes[1], partes[3]
    if estado == "FAIL":
        fallos_por_ip[ip] = fallos_por_ip.get(ip, 0) + 1

print("=== Reporte de Intrusiones ===")
for ip, total in fallos_por_ip.items():
    etiqueta = "[BLOQUEAR]" if total >= 3 else "[VIGILAR]"
    print(etiqueta, ip, "->", total, "intentos fallidos")
"""
        ),
        PythonTemplate(
            id = "tpl_sha256_check",
            title = "Hash SHA-256",
            levelLabel = "Integridad",
            description = "Calcula y compara huellas SHA-256 reales con hashlib para detectar alteraciones.",
            code = """# Verificador de integridad con hashlib.sha256
import hashlib

config_oficial = "firewall=ON;encryption=WPA3_SAE;wps=OFF"
hash_esperado = hashlib.sha256(config_oficial.encode()).hexdigest()

muestras = {
    "router_ok.cfg": "firewall=ON;encryption=WPA3_SAE;wps=OFF",
    "router_alterado.cfg": "firewall=OFF;encryption=WEP;wps=ON"
}

print("SHA-256 oficial:", hash_esperado[:24] + "...")
for nombre, contenido in muestras.items():
    huella = hashlib.sha256(contenido.encode()).hexdigest()
    estado = "[ÍNTEGRO]" if huella == hash_esperado else "[ALTERADO]"
    print(estado, nombre)
"""
        ),
        PythonTemplate(
            id = "tpl_ports",
            title = "Auditor Puertos",
            levelLabel = "Red",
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
            id = "tpl_caesar",
            title = "Cifrado César",
            levelLabel = "Clásico",
            description = "Comprende el desplazamiento de letras y cómo revertir un cifrado César clásico.",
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

    fun getTermuxPythonTemplates(): List<PythonTemplate> =
        PythonWorkshopTemplatesExtra.getAdditionalTemplates()

    fun getAllPythonWorkshopTemplates(): List<PythonTemplate> =
        getPythonTemplates() + getTermuxPythonTemplates()
}
