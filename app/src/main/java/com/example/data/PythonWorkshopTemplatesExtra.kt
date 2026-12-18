package com.example.data

import com.example.model.PythonTemplate

internal object PythonWorkshopTemplatesExtra {

    fun getAdditionalTemplates(): List<PythonTemplate> = listOf(
        PythonTemplate(
            id = "tpl_real_analizador_logs_ssh",
            title = "analizador_logs_ssh.py",
            fileName = "analizador_logs_ssh.py",
            levelLabel = "Blue Team",
            isTermuxRecommended = true,
            description = "Analiza registros de acceso SSH, cuenta IPs con intentos fallidos repetidos y sugiere reglas de bloqueo defensivo.",
            code = """# ============================================================
# analizador_logs_ssh.py - Detector defensivo de fallos SSH
# Uso educativo y defensivo en tus propios servidores o logs.
# ============================================================
import os        # Permite comprobar si existe un archivo de log real
import re        # Expresiones regulares para extraer direcciones IP
from collections import Counter  # Contador rapido de repeticiones

RUTA_LOG = os.path.expanduser("~/cyberlab_scripts/auth_muestra.log")
UMBRAL_ALERTA = 3  # Numero minimo de fallos para recomendar bloqueo

# Expresion regular para detectar lineas con acceso fallido e IPv4
PATRON_FALLO = re.compile(r"(?:Failed password|Invalid user).*?(\d{1,3}(?:\.\d{1,3}){3})")

# Lineas de demostracion si todavia no cargas un archivo auth.log propio
LOGS_DEMO = [
    "Dec 18 10:01:05 srv sshd[201]: Failed password for root from 192.168.1.88 port 51200 ssh2",
    "Dec 18 10:01:09 srv sshd[202]: Failed password for admin from 192.168.1.88 port 51204 ssh2",
    "Dec 18 10:01:14 srv sshd[203]: Invalid user test from 192.168.1.88 port 51209 ssh2",
    "Dec 18 10:02:00 srv sshd[204]: Accepted publickey for dev from 192.168.1.15 port 51240 ssh2",
    "Dec 18 10:03:12 srv sshd[205]: Failed password for root from 10.0.0.44 port 49811 ssh2",
]

def cargar_lineas(ruta):
    # Si el archivo existe en Termux, lo leemos; si no, usamos los datos demo
    if os.path.isfile(ruta):
        with open(ruta, "r", encoding="utf-8", errors="ignore") as f:
            print(f"[INFO] Leyendo log real: {ruta}")
            return f.readlines()
    print("[INFO] Usando registro de ejemplo (puedes colocar tu log en ~/cyberlab_scripts/auth_muestra.log)")
    return LOGS_DEMO

def analizar():
    conteo = Counter()
    for linea in cargar_lineas(RUTA_LOG):
        hallazgo = PATRON_FALLO.search(linea)
        if hallazgo:
            ip = hallazgo.group(1)
            conteo[ip] += 1

    print("\n=== Reporte Defensivo de Accesos SSH ===")
    if not conteo:
        print("No se detectaron intentos fallidos repetidos.")
        return

    for ip, total in conteo.most_common():
        if total >= UMBRAL_ALERTA:
            print(f"[ALERTA] {ip} -> {total} fallos | Sugerencia: sudo ufw deny from {ip}")
        else:
            print(f"[OBSERVAR] {ip} -> {total} fallo(s)")

if __name__ == "__main__":
    analizar()
"""
        ),
        PythonTemplate(
            id = "tpl_real_monitor_integridad",
            title = "monitor_integridad_sha256.py",
            fileName = "monitor_integridad_sha256.py",
            levelLabel = "Integridad",
            isTermuxRecommended = true,
            description = "Calcula huellas SHA-256 de una carpeta y alerta si algun archivo fue modificado, agregado o borrado.",
            code = """# ============================================================
# monitor_integridad_sha256.py - Verificador de integridad local
# Detecta cambios no autorizados en archivos de tu propia carpeta.
# ============================================================
import hashlib  # Algoritmo criptografico SHA-256
import json     # Guarda la linea base de hashes en formato JSON
import os       # Recorre archivos y carpetas en Termux

CARPETA_OBJETIVO = os.path.expanduser("~/cyberlab_scripts")
ARCHIVO_BASE = os.path.expanduser("~/cyberlab_scripts/baseline_sha256.json")

def calcular_sha256(ruta_archivo):
    # Leemos el archivo por bloques de 64 KB para no saturar la memoria
    h = hashlib.sha256()
    with open(ruta_archivo, "rb") as f:
        while True:
            bloque = f.read(65536)
            if not bloque:
                break
            h.update(bloque)
    return h.hexdigest()

def escanear_carpeta(carpeta):
    # Crea un diccionario {ruta_relativa: huella_sha256}
    mapa = {}
    os.makedirs(carpeta, exist_ok=True)
    for raiz, _, archivos in os.walk(carpeta):
        for nombre in sorted(archivos):
            ruta = os.path.join(raiz, nombre)
            if os.path.abspath(ruta) == os.path.abspath(ARCHIVO_BASE):
                continue  # Ignoramos el propio archivo de linea base
            rel = os.path.relpath(ruta, carpeta)
            mapa[rel] = calcular_sha256(ruta)
    return mapa

def verificar_integridad():
    estado_actual = escanear_carpeta(CARPETA_OBJETIVO)
    if not os.path.isfile(ARCHIVO_BASE):
        # Primera ejecucion: guardamos la fotografia inicial confiable
        with open(ARCHIVO_BASE, "w", encoding="utf-8") as f:
            json.dump(estado_actual, f, indent=2)
        print(f"[BASE CREADA] Se registraron {len(estado_actual)} archivos en {ARCHIVO_BASE}")
        print("Vuelve a ejecutar el script tras editar un archivo para ver la deteccion.")
        return

    with open(ARCHIVO_BASE, "r", encoding="utf-8") as f:
        estado_previo = json.load(f)

    nuevos = sorted(set(estado_actual) - set(estado_previo))
    eliminados = sorted(set(estado_previo) - set(estado_actual))
    alterados = sorted(
        k for k in set(estado_actual) & set(estado_previo)
        if estado_actual[k] != estado_previo[k]
    )

    print("=== Auditoria de Integridad SHA-256 ===")
    print(f"Archivos revisados: {len(estado_actual)}")
    for a in alterados:
        print(f"[ALTERADO]  {a}")
    for n in nuevos:
        print(f"[NUEVO]     {n}")
    for e in eliminados:
        print(f"[ELIMINADO] {e}")
    if not (alterados or nuevos or eliminados):
        print("[OK] Todos los archivos coinciden con la linea base confiable.")

if __name__ == "__main__":
    verificar_integridad()
"""
        ),
        PythonTemplate(
            id = "tpl_real_rastreador_enlaces",
            title = "rastreador_enlaces.py",
            fileName = "rastreador_enlaces.py",
            levelLabel = "Anti-Phishing",
            isTermuxRecommended = true,
            description = "Inspecciona saltos y redirecciones HTTP de un enlace sospechoso sin abrir navegador ni ejecutar JavaScript.",
            code = """# ============================================================
# rastreador_enlaces.py - Inspector seguro de redirecciones HTTP
# Verifica a donde lleva un enlace sin abrirlo en tu navegador.
# ============================================================
import urllib.request  # Cliente HTTP nativo de Python 3
import urllib.parse    # Construye rutas absolutas ante redirecciones relativas
import urllib.error    # Captura codigos 3xx y errores HTTP

URL_INICIAL = "http://github.com"  # Cambia por el enlace a inspeccionar
MAX_SALTOS = 8                     # Limite para evitar bucles infinitos

class SinRedireccionAutomatica(urllib.request.HTTPRedirectHandler):
    # Desactiva redirecciones automaticas para registrar cada salto uno a uno
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None

def inspeccionar_enlace(url_origen):
    opener = urllib.request.build_opener(SinRedireccionAutomatica())
    actual = url_origen
    print(f"=== Rastreo Seguro de Enlace ===\nOrigen: {actual}\n")

    for paso in range(1, MAX_SALTOS + 1):
        req = urllib.request.Request(
            actual,
            method="HEAD",
            headers={"User-Agent": "CyberLab-LinkInspector/1.0"}
        )
        try:
            with opener.open(req, timeout=8) as resp:
                print(f"[{paso}] HTTP {resp.status} -> DESTINO FINAL: {actual}")
                print(f"    Servidor: {resp.headers.get('Server', 'No indicado')}")
                print(f"    Tipo:     {resp.headers.get('Content-Type', 'Desconocido')}")
                return
        except urllib.error.HTTPError as err:
            if err.code in (301, 302, 303, 307, 308):
                destino = err.headers.get("Location", "")
                siguiente = urllib.parse.urljoin(actual, destino)
                print(f"[{paso}] HTTP {err.code} (Redireccion) -> {siguiente}")
                actual = siguiente
            else:
                print(f"[{paso}] HTTP {err.code} en {actual}")
                return
        except Exception as exc:
            print(f"[ERROR] No se pudo consultar {actual}: {exc}")
            return

    print("[AVISO] Se alcanzo el maximo de saltos configurados.")

if __name__ == "__main__":
    inspeccionar_enlace(URL_INICIAL)
"""
        ),
        PythonTemplate(
            id = "tpl_real_enumerador_subdominios",
            title = "enumerador_subdominios.py",
            fileName = "enumerador_subdominios.py",
            levelLabel = "DNS Propio",
            isTermuxRecommended = true,
            description = "Consulta registros DNS reales de subdominios comunes en un dominio propio para inventariar servicios expuestos.",
            code = """# ============================================================
# enumerador_subdominios.py - Inventario DNS de dominio propio
# Ejecutalo solo sobre dominios que administres o tengas permiso.
# ============================================================
import socket  # Resolucion DNS nativa del sistema operativo

DOMINIO_PROPIO = "cloudflare.com"  # Reemplaza por tu dominio autorizado
PREFIJOS = [
    "www", "mail", "api", "blog", "docs",
    "status", "cdn", "dns", "support", "portal"
]

def inventariar_dns(dominio, prefijos):
    print(f"=== Inventario DNS para {dominio} ===")
    encontrados = []

    for sub in prefijos:
        host = f"{sub}.{dominio}"
        try:
            # Consulta DNS real (IPv4 e IPv6) usando el resolver del dispositivo
            info = socket.getaddrinfo(host, None)
            ips = sorted({entrada[4][0] for entrada in info})
            print(f"[ACTIVO] {host:28s} -> {', '.join(ips[:3])}")
            encontrados.append((host, ips))
        except socket.gaierror:
            # Sin registro DNS publicado para este prefijo
            print(f"[ - ]    {host:28s} -> Sin registro")

    print(f"\nResumen: {len(encontrados)} de {len(prefijos)} subdominios resueltos.")

if __name__ == "__main__":
    inventariar_dns(DOMINIO_PROPIO, PREFIJOS)
"""
        ),
        PythonTemplate(
            id = "tpl_real_limpiador_metadatos",
            title = "limpiador_metadatos_lote.py",
            fileName = "limpiador_metadatos_lote.py",
            levelLabel = "Privacidad",
            isTermuxRecommended = true,
            description = "Audita y elimina bloques EXIF/GPS/comentarios ocultos en imagenes JPEG de una carpeta usando Python puro.",
            code = """# ============================================================
# limpiador_metadatos_lote.py - Limpiador EXIF/GPS para JPEG
# Protege tu privacidad antes de compartir fotos desde Android.
# ============================================================
import os  # Gestion de carpetas y archivos de imagen

CARPETA_ORIGEN = os.path.expanduser("~/cyberlab_scripts/fotos_entrada")
CARPETA_SALIDA = os.path.expanduser("~/cyberlab_scripts/fotos_limpias")

def limpiar_jpeg_bytes(datos):
    # Verifica la firma magica JPEG (FF D8)
    if len(datos) < 4 or datos[0:2] != b"\xff\xd8":
        return None, 0

    salida = bytearray(b"\xff\xd8")
    pos = 2
    eliminados = 0

    while pos + 2 <= len(datos):
        if datos[pos] != 0xFF:
            salida.extend(datos[pos:])
            break
        marcador = datos[pos + 1]
        if marcador == 0xDA:  # Start of Scan (inicio de pixeles reales)
            salida.extend(datos[pos:])
            break
        if marcador in (0xD8, 0xD9) or (0xD0 <= marcador <= 0xD7):
            salida.extend(datos[pos:pos + 2])
            pos += 2
            continue
        if pos + 4 > len(datos):
            break
        longitud = int.from_bytes(datos[pos + 2:pos + 4], "big")
        fin = pos + 2 + longitud
        # 0xE1..0xEF (EXIF/XMP/GPS) y 0xFE (Comentarios) se omiten para limpiar metadatos
        if (0xE1 <= marcador <= 0xEF) or marcador == 0xFE:
            eliminados += 1
        else:
            salida.extend(datos[pos:fin])
        pos = fin

    return bytes(salida), eliminados

def procesar_lote():
    os.makedirs(CARPETA_ORIGEN, exist_ok=True)
    os.makedirs(CARPETA_SALIDA, exist_ok=True)
    imagenes = [
        f for f in sorted(os.listdir(CARPETA_ORIGEN))
        if f.lower().endswith((".jpg", ".jpeg"))
    ]

    print("=== Auditor y Limpiador de Metadatos JPEG ===")
    if not imagenes:
        print(f"Coloca copias de fotos .jpg en: {CARPETA_ORIGEN}")
        print(f"Las copias limpias sin EXIF/GPS se guardaran en: {CARPETA_SALIDA}")
        return

    for nombre in imagenes:
        origen = os.path.join(CARPETA_ORIGEN, nombre)
        destino = os.path.join(CARPETA_SALIDA, f"limpia_{nombre}")
        with open(origen, "rb") as f:
            crudo = f.read()
        limpio, quitados = limpiar_jpeg_bytes(crudo)
        if limpio is None:
            print(f"[OMITIDA] {nombre} no es un JPEG valido.")
            continue
        with open(destino, "wb") as f:
            f.write(limpio)
        ahorro = len(crudo) - len(limpio)
        print(f"[LIMPIA] {nombre} -> {quitados} bloque(s) EXIF/GPS borrados ({ahorro} bytes) -> {destino}")

if __name__ == "__main__":
    procesar_lote()
"""
        )
    )
}
