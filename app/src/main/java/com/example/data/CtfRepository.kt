package com.example.data

import com.example.model.CtfCategory
import com.example.model.CtfChallenge

object CtfRepository {

    fun getChallenges(): List<CtfChallenge> = listOf(
        CtfChallenge(
            id = "ctf_b64_01",
            level = 1,
            title = "Mensaje Interceptado en Base64",
            category = CtfCategory.BASE64_HEX,
            xpReward = 100,
            scenario = "El monitor defensivo capturó una cadena codificada en Base64 dentro de una cabecera HTTP sospechosa. Decodifícala con Python para recuperar la bandera oculta.",
            artifactText = "RkxBR3tiYXNlNjRfZGVjb2RlX2RlZmVuc2l2b30=",
            hints = listOf(
                "Base64 es una codificación reversible (no cifrado) que suele terminar con '=' como relleno.",
                "En la consola Python de CyberLab puedes usar `import base64` y `base64.b64decode(texto).decode('utf-8')`."
            ),
            expectedFlag = "FLAG{base64_decode_defensivo}",
            starterPythonCode = """# CTF Nivel 1: Decodificación Base64
import base64

cadena_b64 = "RkxBR3tiYXNlNjRfZGVjb2RlX2RlZmVuc2l2b30="

# Decodifica la cadena Base64 a texto UTF-8
resultado = base64.b64decode(cadena_b64).decode("utf-8")
print("Bandera encontrada:", resultado)
""",
            solutionExplanation = "Base64 convierte datos binarios a texto ASCII seguro para transporte. Nunca debe usarse para proteger secretos, pues cualquiera puede revertirlo en un segundo."
        ),
        CtfChallenge(
            id = "ctf_hex_02",
            level = 1,
            title = "Volcado Hexadecimal del Router",
            category = CtfCategory.BASE64_HEX,
            xpReward = 100,
            scenario = "En un volcado de memoria de red encontraste una secuencia en formato hexadecimal (pares de bytes 0-9, a-f). Convierte cada par hexadecimal a carácter ASCII con Python.",
            artifactText = "464c41477b6865785f615f746578746f5f323032367d",
            hints = listOf(
                "Cada carácter ASCII ocupa exactamente 2 dígitos hexadecimales (ej. '46' = 70 = 'F').",
                "Recorre la cadena de 2 en 2 usando `int(hex_str[i:i+2], 16)` y convierte cada número con `chr(...)`."
            ),
            expectedFlag = "FLAG{hex_a_texto_2026}",
            starterPythonCode = """# CTF Nivel 1: Decodificador Hexadecimal
hex_capturado = "464c41477b6865785f615f746578746f5f323032367d"

texto = ""
for i in range(0, len(hex_capturado), 2):
    byte_val = int(hex_capturado[i:i+2], 16)
    texto += chr(byte_val)

print("Bandera encontrada:", texto)
""",
            solutionExplanation = "La representación hexadecimal muestra bytes crudos de paquetes de red o archivos binarios. Saber convertir Hex a ASCII te permite leer payloads y cabeceras en análisis forense."
        ),
        CtfChallenge(
            id = "ctf_logs_03",
            level = 2,
            title = "Cacería de Fuerza Bruta en Logs",
            category = CtfCategory.LOGS,
            xpReward = 125,
            scenario = "Analiza el registro de autenticación del servidor doméstico. Identifica la IP atacante que superó 3 intentos 'FAIL' consecutivos y forma la bandera con formato FLAG{<IP>_fuerza_bruta}.",
            artifactText = "10:01 | 192.168.1.10 | OK\n10:02 | 192.168.1.88 | FAIL\n10:02 | 192.168.1.88 | FAIL\n10:03 | 192.168.1.15 | FAIL\n10:03 | 192.168.1.88 | FAIL\n10:04 | 192.168.1.88 | FAIL",
            hints = listOf(
                "Separa cada línea por '|' y cuenta cuántas veces aparece el estado 'FAIL' por cada dirección IP.",
                "La IP con 4 fallos es la intrusa. Imprime `FLAG{` + ip_atacante + `_fuerza_bruta}`."
            ),
            expectedFlag = "FLAG{192.168.1.88_fuerza_bruta}",
            starterPythonCode = """# CTF Nivel 2: Análisis de Logs Sospechosos
logs = [
    "10:01 | 192.168.1.10 | OK",
    "10:02 | 192.168.1.88 | FAIL",
    "10:02 | 192.168.1.88 | FAIL",
    "10:03 | 192.168.1.15 | FAIL",
    "10:03 | 192.168.1.88 | FAIL",
    "10:04 | 192.168.1.88 | FAIL"
]

conteo = {}
for linea in logs:
    partes = [p.strip() for p in linea.split("|")]
    ip, estado = partes[1], partes[2]
    if estado == "FAIL":
        conteo[ip] = conteo.get(ip, 0) + 1

for ip, fallos in conteo.items():
    print(ip, "-> fallos:", fallos)
    if fallos >= 4:
        print("FLAG{" + ip + "_fuerza_bruta}")
""",
            solutionExplanation = "Contar fallos por IP en un diccionario permite automatizar reglas SIEM/Fail2Ban para bloquear ataques de fuerza bruta sin afectar a usuarios legítimos con un solo error."
        ),
        CtfChallenge(
            id = "ctf_hash_04",
            level = 2,
            title = "Verificación de Integridad SHA-256",
            category = CtfCategory.HASHES,
            xpReward = 125,
            scenario = "Una lista de palabras clave auditadas dejó un hash SHA-256 en el reporte de seguridad. Usa `hashlib.sha256` en Python para descubrir cuál palabra candidata coincide exactamente con la huella y forma FLAG{<palabra>}.",
            artifactText = "SHA-256 objetivo:\ndb6ffb402a881ff40fb9c97787f9ac8d033ac6061a6c282fcce0d1ed5c35f24b",
            hints = listOf(
                "Recuerda: un hash SHA-256 no se 'descifra', se valida comparando el hash de cada candidato contra el hash objetivo.",
                "Usa `hashlib.sha256(candidato.encode()).hexdigest()` dentro de un bucle `for` sobre la lista."
            ),
            expectedFlag = "FLAG{clave_auditoria_2026}",
            starterPythonCode = """# CTF Nivel 2: Validación de Hash SHA-256
import hashlib

hash_objetivo = "db6ffb402a881ff40fb9c97787f9ac8d033ac6061a6c282fcce0d1ed5c35f24b"
candidatos = [
    "admin123",
    "router_seguro",
    "clave_auditoria_2026",
    "cyberlab_guest"
]

for palabra in candidatos:
    huella = hashlib.sha256(palabra.encode()).hexdigest()
    if huella == hash_objetivo:
        print("[COINCIDENCIA]", palabra)
        print("FLAG{" + palabra + "}")
""",
            solutionExplanation = "Las funciones hash criptográficas como SHA-256 son unidireccionales. Por eso, en seguridad defensiva las contraseñas se almacenan con hash + salt (como Argon2/bcrypt) y nunca en texto plano."
        ),
        CtfChallenge(
            id = "ctf_pattern_05",
            level = 3,
            title = "Detector de Patrones Phishing en URLs",
            category = CtfCategory.PATTERNS,
            xpReward = 150,
            scenario = "Un proxy defensivo registró 4 enlaces enviados por correo. Filtra con Python cuál URL contiene simultáneamente HTTP sin cifrado y un dominio fraudulento `.xyz` o typosquatting (`banc0`), e imprime la bandera asociada a su etiqueta defensiva.",
            artifactText = "URLs a inspeccionar:\n1) https://docs.cyberlab.edu/guia\n2) https://myaccount.google.com/security\n3) http://banc0-alerta.xyz/login?tag=patron_phishing_bloqueado\n4) https://soporte.github.com/status",
            hints = listOf(
                "Busca la URL que empieza con `'http://'` y contiene `'banc0'` o `'.xyz'`.",
                "Extrae el valor después de `'tag='` usando `.split('tag=')[1]` y envuélvelo en `FLAG{...}`."
            ),
            expectedFlag = "FLAG{patron_phishing_bloqueado}",
            starterPythonCode = """# CTF Nivel 3: Detección de Patrones Phishing
urls = [
    "https://docs.cyberlab.edu/guia",
    "https://myaccount.google.com/security",
    "http://banc0-alerta.xyz/login?tag=patron_phishing_bloqueado",
    "https://soporte.github.com/status"
]

for u in urls:
    es_http = u.startswith("http://")
    tiene_riesgo = ("banc0" in u) or (".xyz" in u)
    if es_http and tiene_riesgo:
        token = u.split("tag=")[1]
        print("[PHISHING DETECTADO]", u)
        print("FLAG{" + token + "}")
""",
            solutionExplanation = "Combinar heurísticas (esquema sin TLS, TLDs abusados y sustitución de caracteres) es la base de los filtros automáticos anti-phishing en gateways de correo."
        ),
        CtfChallenge(
            id = "ctf_caesar_06",
            level = 3,
            title = "Cifrado César en Telemetría Antigua",
            category = CtfCategory.CRYPTO,
            xpReward = 150,
            scenario = "Un dispositivo IoT legado ofuscó su mensaje de diagnóstico usando un Cifrado César con desplazamiento +7. Aplica el desplazamiento inverso (-7) en Python para recuperar la bandera original.",
            artifactText = "MSHN{jlzhy_klzjpmyhkv_hgbs}",
            hints = listOf(
                "Las primeras 4 letras 'MSHN' al retroceder 7 posiciones en el alfabeto se convierten en 'FLAG'.",
                "Usa `chr((ord(ch) - base - 7) % 26 + base)` solo para letras A-Z / a-z, dejando intactos '{', '}' y '_'."
            ),
            expectedFlag = "FLAG{cesar_descifrado_azul}",
            starterPythonCode = """# CTF Nivel 3: Descifrado César (-7)
cifrado = "MSHN{jlzhy_klzjpmyhkv_hgbs}"

def descifrar_cesar(texto, shift):
    salida = ""
    for ch in texto:
        if 'A' <= ch <= 'Z':
            salida += chr((ord(ch) - ord('A') - shift) % 26 + ord('A'))
        elif 'a' <= ch <= 'z':
            salida += chr((ord(ch) - ord('a') - shift) % 26 + ord('a'))
        else:
            salida += ch
    return salida

print("Descifrado:", descifrar_cesar(cifrado, 7))
""",
            solutionExplanation = "El cifrado César solo tiene 25 claves posibles, por lo que puede romperse al instante por fuerza bruta. En producción siempre se usan algoritmos modernos como AES-256-GCM o ChaCha20."
        )
    )

    fun validateFlag(challenge: CtfChallenge, submittedInput: String): Boolean {
        val cleaned = submittedInput.trim()
        return cleaned.equals(challenge.expectedFlag, ignoreCase = false) ||
            cleaned.equals(challenge.expectedFlag, ignoreCase = true)
    }

    fun extractFlagFromOutput(output: String): String? {
        val match = Regex("FLAG\\{[A-Za-z0-9_.-]+\\}").find(output)
        return match?.value
    }
}
