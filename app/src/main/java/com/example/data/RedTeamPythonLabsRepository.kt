package com.example.data

data class RedTeamPythonLab(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val objective: String,
    val defenseLesson: String,
    val steps: List<String>,
    val expectedOutputMarker: String,
    val starterCode: String
)

object RedTeamPythonLabsRepository {

    fun getLabs(): List<RedTeamPythonLab> = listOf(
        RedTeamPythonLab(
            id = "rt_py_01_subdomains",
            number = 1,
            title = "Enumerador de Subdominios (Simulado)",
            subtitle = "Reconocimiento Pasivo/Activo · Zona DNS de Pruebas",
            objective = "Recorre una lista de subdominios comunes en Python contra una tabla DNS simulada para identificar entornos olvidados como dev o staging.",
            defenseLesson = "Defensa: Elimina registros DNS huérfanos (dangling DNS), restringe paneles internos con VPN y usa certificados sin filtrar nombres internos si no es necesario.",
            steps = listOf(
                "1. Define el diccionario de prefijos ('www', 'api', 'dev', 'staging', 'admin').",
                "2. Consulta el mapa DNS simulado zona_dns sin generar tráfico externo.",
                "3. Marca qué subdominios apuntan a servicios internos que requieren autenticación."
            ),
            expectedOutputMarker = "[LAB1-SUBDOMINIOS-OK]",
            starterCode = """# Taller Red Team Nivel 3 · Lab 1: Enumerador de Subdominios (Simulado)
dominio_base = "academia-demo.local"
diccionario = ["www", "api", "mail", "dev", "staging", "admin-old", "vpn"]

# Tabla DNS simulada (100% offline/educativa)
zona_dns_simulada = {
    "www.academia-demo.local": "10.10.20.10 (Web pública)",
    "api.academia-demo.local": "10.10.20.15 (API REST v2)",
    "dev.academia-demo.local": "10.10.99.4 (Entorno desarrollo sin WAF)",
    "admin-old.academia-demo.local": "10.10.99.8 (Panel legado expuesto)"
}

hallados = []
for sub in diccionario:
    fqdn = sub + "." + dominio_base
    if fqdn in zona_dns_simulada:
        hallados.append(fqdn)
        print("[+] Encontrado:", fqdn, "->", zona_dns_simulada[fqdn])

print("Total descubiertos:", len(hallados))
print("[LAB1-SUBDOMINIOS-OK]")"""
        ),
        RedTeamPythonLab(
            id = "rt_py_02_xor",
            number = 2,
            title = "Transformador XOR Educativo",
            subtitle = "Bitwise XOR (^) · Ofuscación vs Cifrado Real",
            objective = "Implementa una función XOR byte a byte sobre una cadena de auditoría benigna, muestra su forma hexadecimal y comprueba la reversibilidad exacta.",
            defenseLesson = "Defensa: XOR simple con clave corta NO es cifrado seguro (no reemplaza a AES-256-GCM) y los motores YARA/SOC detectan bucles XOR por análisis de frecuencia.",
            steps = listOf(
                "1. Convierte cada carácter con ord(c) y aplica XOR (^) con clave numérica 0x5A.",
                "2. Imprime la salida en hexadecimal legible usando hex().",
                "3. Aplica nuevamente la misma clave XOR para recuperar el texto original."
            ),
            expectedOutputMarker = "[LAB2-XOR-OK]",
            starterCode = """# Taller Red Team Nivel 3 · Lab 2: Transformador XOR Educativo
mensaje = "CYBERLAB_AUDIT_TOKEN_2026"
clave_byte = 0x5A  # 90 decimal

def transformar_xor(texto, clave):
    resultado = []
    for ch in texto:
        resultado.append(chr(ord(ch) ^ clave))
    return "".join(resultado)

codificado = transformar_xor(mensaje, clave_byte)
en_hex = "".join(["%02x" % ord(c) for c in codificado])
recuperado = transformar_xor(codificado, clave_byte)

print("Original  :", mensaje)
print("XOR (Hex) :", en_hex)
print("Revertido :", recuperado)
if recuperado == mensaje:
    print("Simetria XOR comprobada (educativo: usa AES-256 en produccion).")
    print("[LAB2-XOR-OK]")"""
        ),
        RedTeamPythonLab(
            id = "rt_py_03_hash_audit",
            number = 3,
            title = "Auditor de Hashes y Diccionarios",
            subtitle = "hashlib.sha256 · Política de Contraseñas",
            objective = "Verifica una tabla simulada de hashes SHA-256 sin Salt frente a un diccionario corporativo débil para demostrar por qué las claves simples caen al instante.",
            defenseLesson = "Defensa: Usa Argon2id o bcrypt con Salt aleatorio único de 16+ bytes por usuario y exige longitud >= 14 caracteres.",
            steps = listOf(
                "1. Importa hashlib y calcula sha256(candidato.encode()).hexdigest().",
                "2. Compara cada hash calculado con la lista filtrada sin Salt.",
                "3. Reporta qué cuentas deben rotar su contraseña de inmediato."
            ),
            expectedOutputMarker = "[LAB3-HASH-AUDIT-OK]",
            starterCode = """# Taller Red Team Nivel 3 · Lab 3: Auditor de Hashes y Diccionario
import hashlib

hashes_sin_salt = {
    "soporte": "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9",
    "backup":  "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92",
    "ciso":    "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08"
}
diccionario = ["123456", "qwerty", "admin123", "empresa2026", "test", "clave123"]

comprometidas = 0
for cuenta, objetivo in hashes_sin_salt.items():
    for palabra in diccionario:
        digest = hashlib.sha256(palabra.encode("utf-8")).hexdigest()
        if digest == objetivo:
            print("[DEBIL]", cuenta, "usa clave de diccionario:", palabra)
            comprometidas += 1
            break

print("Cuentas auditadas con debilidad:", comprometidas)
print("[LAB3-HASH-AUDIT-OK]")"""
        ),
        RedTeamPythonLab(
            id = "rt_py_04_log_cred_parser",
            number = 4,
            title = "Analizador de Logs y Credenciales",
            subtitle = "Detección de Tokens Filtrados y Fuerza Bruta",
            objective = "Analiza registros HTTP/Auth en Python para encontrar credenciales filtradas en parámetros GET y detectar IPs con múltiples intentos fallidos.",
            defenseLesson = "Defensa: Nunca envíes tokens en URLs (van a logs y historial); envíalos en cabecera Authorization y aplica rate-limiting tras 5 fallos.",
            steps = listOf(
                "1. Divide el log simulado línea por línea.",
                "2. Detecta URLs con 'token=' o 'api_key=' expuestas en texto plano.",
                "3. Cuenta códigos 401 por IP para generar una alerta SOC automática."
            ),
            expectedOutputMarker = "[LAB4-LOG-PARSER-OK]",
            starterCode = """# Taller Red Team Nivel 3 · Lab 4: Analizador de Logs y Credenciales
logs_servidor = [
    "192.168.1.25 GET /index.html 200",
    "10.10.5.44 GET /api/report?token=SECRET_9912_LEAK 200",
    "198.51.100.77 POST /login 401",
    "198.51.100.77 POST /login 401",
    "198.51.100.77 POST /login 401",
    "10.10.5.44 GET /export?api_key=KEY_DEMO_7741 200"
]

fallos_por_ip = {}
fugas = []

for linea in logs_servidor:
    partes = linea.split()
    ip, ruta, codigo = partes[0], partes[2], partes[3]
    if "token=" in ruta or "api_key=" in ruta:
        fugas.append((ip, ruta))
    if codigo == "401":
        fallos_por_ip[ip] = fallos_por_ip.get(ip, 0) + 1

for ip, ruta in fugas:
    print("[FUGA EN LOG]", ip, "expuso secreto en URL:", ruta)

for ip, conteo in fallos_por_ip.items():
    if conteo >= 3:
        print("[ALERTA BRUTE FORCE]", ip, "acumulo", conteo, "fallos 401")

print("[LAB4-LOG-PARSER-OK]")"""
        )
    )
}
