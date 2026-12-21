package com.example.data.curriculum

import com.example.model.CommandVariantGuide
import com.example.model.LessonDeepStudyContent
import com.example.model.OutputLineInterpretation

/**
 * Contenido técnico profundo para los 4 bloques de estudio de los Módulos 7 y 8
 * (10 lecciones: m7_l1..m7_l5 y m8_l1..m8_l5).
 */
object DeepStudyModules7To8 {

    fun getEntries(): Map<String, LessonDeepStudyContent> = mapOf(
        // =====================================================================
        // MÓDULO 7: METADATOS, PRIVACIDAD Y ESTEGANOGRAFÍA
        // =====================================================================
        "m7_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Los archivos JPEG, HEIC y TIFF almacenan bloques binarios estructurados antes de los datos de píxeles conocidos como segmentos `APP1` (EXIF - Exchangeable Image File Format) e `IPTC/XMP`. Allí la cámara del teléfono escribe automáticamente etiquetas clave-valor: fabricante y modelo exacto, número de serie del lente, fecha y hora con huso horario (`DateTimeOriginal`), software de edición y, si la geolocalización está activa, latitud, longitud y altitud GPS precisas hasta pocos metros.",
            securityRiskOriginParagraph = "Mientras muchas redes sociales eliminan EXIF al recomprimir imágenes, enviar fotos originales como 'Documento' por mensajería, correo electrónico, foros o portales de anuncios conserva intacto el segmento `APP1`. Esto provoca fugas involuntarias de privacidad (doxing), revelando el domicilio exacto, rutinas horarias o ubicación de oficinas internas a partir de una simple fotografía.",
            exchangeFlowSteps = listOf(
                "El sensor de la cámara captura la fotografía y la app de cámara solicita la última coordenada GPS al sistema operativo.",
                "El codificador JPEG escribe la cabecera `FF D8` (SOI), inserta el bloque `APP1` con todas las etiquetas EXIF/GPS y luego guarda la imagen comprimida.",
                "Al ejecutar `exiftool foto_casa.jpg`, la herramienta analiza las etiquetas binarias sin alterar el archivo original.",
                "El analista evalúa qué campos sensibles (`GPS Position`, `Make/Model`, `Author`) deben eliminarse antes de compartir el archivo."
            ),
            secureIndicator = "Ausencia total de etiquetas `GPS Latitude/Longitude`, `Author` y rutas locales tras inspeccionar el archivo con `exiftool`.",
            exposedIndicator = "Presencia de `GPS Position` con coordenadas exactas, modelo de teléfono y marcas temporales originales en archivos destinados a publicación.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Lectura completa de metadatos EXIF de una fotografía",
                    command = "exiftool foto_casa.jpg",
                    purpose = "Muestra todas las etiquetas incrustadas: cámara, fecha exacta, software y coordenadas GPS si están presentes."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Búsqueda enfocada únicamente en etiquetas de ubicación y autoría",
                    command = "exiftool -gps:all -Author -Creator -Model foto_casa.jpg",
                    purpose = "Filtra de manera directa los campos críticos de privacidad en lotes de imágenes o documentos."
                )
            ),
            sampleTerminalOutput = """File Name       : foto_casa.jpg
Camera Model    : Pixel 8 Pro
Date/Time Orig  : 2026:03:14 19:42:10
GPS Position    : 19 deg 25' 57.36" N, 99 deg 7' 59.52" W  [RIESGO PRIVACIDAD]""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Camera Model: Pixel 8 Pro", "Identifica exactamente el hardware utilizado para capturar la imagen."),
                OutputLineInterpretation("Date/Time Orig: 2026:03:14 19:42:10", "Permite reconstruir horarios habituales y presencia física en el lugar."),
                OutputLineInterpretation("GPS Position: 19 deg 25' ... N, 99 deg 7' ... W", "Coordenadas exactas ubicables en un mapa; fuga crítica si la foto se publica.")
            ),
            documentedAuditCase = "Incidente OSINT muy documentado en investigación periodística y ventas en línea: múltiples usuarios publicaron fotos originales de objetos de valor en foros técnicos; las coordenadas EXIF señalaban directamente la vivienda exacta donde se tomaron las fotografías.",
            hardeningConfigSnippet = """# Prevención en origen y limpieza previa a publicación
1. En Android/iOS: Cámara -> Ajustes -> Desactivar "Guardar ubicación" (Geotagging).
2. Antes de compartir fotos originales o PDFs públicos, limpiar metadatos:
exiftool -all= -overwrite_original foto_casa.jpg""",
            verificationCommand = "exiftool -gps:all foto_casa.jpg",
            verificationExpectedResult = "No debe devolver ninguna línea de `GPS Latitude`, `GPS Longitude` ni `GPS Position`."
        ),

        "m7_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "La sanitización de archivos elimina metadatos residuales sin destruir el contenido útil (píxeles de la foto o texto del PDF). En imágenes, `exiftool -all=` borra bloques EXIF, XMP, IPTC y miniaturas incrustadas (`ThumbnailImage`, que a veces conservan una versión sin recortar de la foto original). En documentos PDF y Office (`.docx`/`.xlsx`, que internamente son archivos ZIP con XML), la sanitización depura `docProps/core.xml`, rutas de red locales (`C:\\Users\\...`), nombres de autores y revisiones históricas.",
            securityRiskOriginParagraph = "Los documentos públicos de empresas (licitaciones, comunicados, currículums) suelen filtrar involuntariamente nombres de usuario internos del dominio Active Directory, versiones exactas de software de oficina y rutas de servidores internos que facilitan campañas dirigidas de ingeniería social.",
            exchangeFlowSteps = listOf(
                "El analista inspecciona el archivo original (`exiftool`) para inventariar todos los metadatos sensibles presentes.",
                "Crea una copia de trabajo (preservando el original si es evidencia) y ejecuta la limpieza completa de metadatos (`exiftool -all=`).",
                "En documentos PDF/Office, purga propiedades de autoría, comentarios ocultos y miniaturas cacheadas.",
                "Re-ejecuta `exiftool` y calcula `sha256sum` del archivo limpio para verificar la sanitización antes de distribuirlo."
            ),
            secureIndicator = "Solo permanecen los atributos técnicos mínimos indispensables (dimensiones, formato, espacio de color) y cero datos personales, GPS o rutas internas.",
            exposedIndicator = "Etiquetas `Creator`, `LastModifiedBy`, `ThumbnailImage` o rutas del sistema de archivos visibles en un archivo listo para publicación externa.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Eliminación integral de metadatos en una imagen",
                    command = "exiftool -all= foto_casa.jpg",
                    purpose = "Borra todas las etiquetas EXIF/GPS/XMP generando una copia de respaldo automática (`foto_casa.jpg_original`)."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Limpieza sin residuo preservando orientación y verificación posterior",
                    command = "exiftool -all= -tagsFromFile @ -Orientation -overwrite_original foto_casa.jpg && exiftool foto_casa.jpg",
                    purpose = "Elimina toda metadata sensible conservando únicamente la rotación visual correcta y verifica de inmediato el resultado."
                )
            ),
            sampleTerminalOutput = """    1 image files updated
File Name       : foto_casa.jpg
Image Size      : 1920x1080
MIME Type       : image/jpeg
[OK] 0 etiquetas GPS, Author o Camera Model presentes""",
            outputInterpretations = listOf(
                OutputLineInterpretation("1 image files updated", "Confirma que ExifTool reescribió la estructura binaria eliminando los bloques sensibles."),
                OutputLineInterpretation("Image Size: 1920x1080 | MIME Type: image/jpeg", "Propiedades estructurales básicas necesarias para que cualquier visor abra la imagen."),
                OutputLineInterpretation("0 etiquetas GPS, Author o Camera Model", "Certifica que el archivo es seguro para distribución externa.")
            ),
            documentedAuditCase = "Auditoría OSINT a entidad gubernamental: al analizar 120 PDFs públicos de su portal web se recopilaron 45 nombres de usuario reales de empleados, nombres de servidores de archivos internos y versiones obsoletas de software de oficina. Implementar sanitización automática en el flujo de publicación eliminó la fuga.",
            hardeningConfigSnippet = """# Flujo automatizado de sanitización previa a publicación
# 1. Limpiar metadatos de imágenes en carpeta pública
exiftool -all= -overwrite_original ./publicar/*.jpg
# 2. Verificar que no quede ningún campo GPS o autor
exiftool -gps:all -Author -Creator ./publicar/""",
            verificationCommand = "exiftool foto_casa.jpg && sha256sum foto_casa.jpg",
            verificationExpectedResult = "Salida mínima sin GPS/modelo/autor y nuevo hash SHA-256 distinto al archivo original con metadatos."
        ),

        "m7_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "La esteganografía LSB (Least Significant Bit) oculta información modificando únicamente el bit menos significativo (el último bit de la derecha, valor `±1`) de los canales de color Rojo, Verde y Azul (RGB, 8 bits por canal) en imágenes sin pérdida como PNG o BMP. Cambiar un píxel de `10110100` (180) a `10110101` (181) resulta completamente imperceptible para el ojo humano, pero permite almacenar 3 bits secretos por píxel. Por ejemplo, una imagen PNG de `1000x1000` píxeles ofrece hasta `375 KB` de capacidad oculta sin alterar su apariencia.",
            securityRiskOriginParagraph = "En ciberseguridad defensiva, la esteganografía importa porque puede utilizarse para exfiltrar datos confidenciales desde una red corporativa eludiendo filtros DLP simples, o para incrustar configuraciones ocultas dentro de imágenes descargadas por malware. En análisis forense, detectar anomalías estadísticas en LSB o cadenas incrustadas tras el marcador de fin de archivo (`EOF`) revela estos canales encubiertos.",
            exchangeFlowSteps = listOf(
                "El emisor convierte un mensaje secreto a flujo binario (ej. `'A' = 01000001`) y recorre secuencialmente los canales RGB de la imagen portadora PNG.",
                "Sustituye únicamente el bit menos significativo (`pixel & 0xFE | bit_mensaje`) generando una imagen visualmente idéntica.",
                "El analista forense inspecciona el archivo con herramientas de texto/binario (`strings`, `xxd`, análisis LSB en Python) y compara su hash contra la imagen original.",
                "Al detectar datos tras el marcador `IEND`/`FF D9` o patrones LSB anómalos, extrae el artefacto y documenta el canal oculto."
            ),
            secureIndicator = "Hash SHA-256 coincide con la imagen oficial, sin datos extra añadidos después del marcador de cierre (`IEND`/`FF D9`) y distribución normal de LSB.",
            exposedIndicator = "Bytes legibles o firmas de archivo adicionales pegadas después de `IEND`/`FF D9`, peso anómalo para la resolución o hash alterado frente a la copia original.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Búsqueda de cadenas incrustadas y metadatos anómalos",
                    command = "strings imagen_muestra.png | tail -n 15",
                    purpose = "Extrae secuencias ASCII legibles del binario para detectar mensajes pegados al final del archivo o en comentarios."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Inspección hexadecimal del cierre de archivo y verificación con Python",
                    command = "xxd imagen_muestra.png | tail -n 10",
                    purpose = "Revisa los últimos bytes hexadecimales para confirmar si existen datos ocultos después del bloque final `IEND`."
                )
            ),
            sampleTerminalOutput = """00004a10: 0000 0000 4945 4e44 ae42 6082 464c 4147  ....IEND.B`.FLAG
00004a20: 7b73 7465 676f 5f64 6574 6563 7461 6461  {stego_detectada
00004a30: 7d0a                                     }.""",
            outputInterpretations = listOf(
                OutputLineInterpretation("4945 4e44 ae42 6082 (IEND)", "Marcador oficial que indica el final legítimo de cualquier imagen PNG."),
                OutputLineInterpretation("Bytes posteriores a IEND: 464c 4147...", "Todo byte posterior a `IEND` es ignorado por el visor pero evidencia datos adjuntos ocultos."),
                OutputLineInterpretation("Comparación de hash SHA-256", "Incluso un cambio de 1 bit en LSB modifica el 50% de los bits del hash SHA-256.")
            ),
            documentedAuditCase = "Incidente documentado de campaña StegoLoader / exfiltración corporativa: empleados detectaron tráfico inusual de imágenes PNG grandes hacia un almacenamiento externo; el análisis forense demostró que las fotos contenían archivos de configuración comprimidos incrustados en los bits LSB.",
            hardeningConfigSnippet = """# Controles defensivos contra esteganografía y exfiltración
1. Re-codificar/sanitizar imágenes subidas por usuarios en servidores web (elimina payload tras EOF y altera LSB).
2. Monitorear integridad de activos críticos con SHA-256 (FIM).
3. Inspeccionar archivos sospechosos con 'file', 'strings', 'xxd' y scripts de auditoría LSB.""",
            verificationCommand = "strings imagen_muestra.png | tail -n 10 && sha256sum imagen_muestra.png",
            verificationExpectedResult = "Confirma ausencia de cadenas ocultas tras el marcador de cierre y registra el hash íntegro de la imagen limpia."
        ),

        "m7_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Los sistemas operativos modernos identifican el formato real de un archivo por sus **Firmas Mágicas (Magic Bytes)**: los primeros bytes hexadecimales fijos de la cabecera del binario, totalmente independientes de la extensión del nombre (`.pdf`, `.jpg`, `.txt`). Por ejemplo, un PDF real siempre comienza con `25 50 44 46` (`%PDF`), un PNG con `89 50 4E 47 0D 0A 1A 0A`, un JPEG con `FF D8 FF`, un archivo ZIP/DOCX/APK con `50 4B 03 04` (`PK..`), y un ejecutable Linux ELF con `7F 45 4C 46` (`\\x7fELF`) o Windows PE con `4D 5A` (`MZ`).",
            securityRiskOriginParagraph = "Confiar únicamente en la extensión del nombre (`CV_Juan.pdf`) o en la cabecera `Content-Type` declarada por el navegador permite ataques de carga de archivos disfrazados (File Upload Bypass): un archivo llamado `factura.pdf` o `avatar.jpg` puede ser en realidad un script ejecutable o binario malicioso esperando engañar al servidor o a un empleado.",
            exchangeFlowSteps = listOf(
                "Un usuario sube un archivo llamado `CV_Juan.pdf` a un portal o lo recibe como adjunto en correo.",
                "El servidor defensivo lee los primeros 8 bytes reales del flujo binario antes de guardarlo o procesarlo.",
                "Ejecuta verificación de Magic Bytes (`file` / `xxd -l 16` / librería de firmas): detecta `7F 45 4C 46` (`ELF`) o `4D 5A` (`MZ`) en lugar de `25 50 44 46` (`%PDF`).",
                "El sistema rechaza inmediatamente el archivo por discrepancia entre extensión declarada y firma binaria real."
            ),
            secureIndicator = "Validación en backend de Magic Bytes reales contra lista blanca estricta + renombrado con UUID aleatorio + almacenamiento fuera de la carpeta ejecutable.",
            exposedIndicator = "Validación basada únicamente en `filename.endswith('.pdf')` o en `Content-Type` enviado por el cliente sin inspeccionar el binario.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Identificación del tipo real de archivo mediante Magic Bytes",
                    command = "file adjunto_sospechoso.pdf",
                    purpose = "Lee automáticamente la cabecera binaria del archivo para revelar su formato verdadero sin importar su extensión."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Inspección hexadecimal manual de los primeros 16 bytes",
                    command = "xxd -l 16 adjunto_sospechoso.pdf",
                    purpose = "Muestra en crudo los bytes iniciales en hexadecimal y ASCII para comprobar manualmente firmas como `%PDF`, `PK`, `MZ` o `ELF`."
                )
            ),
            sampleTerminalOutput = """adjunto_sospechoso.pdf: ELF 64-bit LSB executable, x86-64
00000000: 7f45 4c46 0201 0100 0000 0000 0000 0000  .ELF............
[ALERTA] Extensión declarada .pdf NO coincide con cabecera real ELF""",
            outputInterpretations = listOf(
                OutputLineInterpretation("7f45 4c46 (.ELF)", "Firma mágica inequívoca de un binario ejecutable Linux, no de un documento PDF."),
                OutputLineInterpretation("Esperado para PDF: 2550 4446 (%PDF)", "Un documento PDF legítimo siempre arranca con esos 4 bytes exactos."),
                OutputLineInterpretation("Discrepancia extensión vs Magic Bytes", "Criterio objetivo para poner en cuarentena el archivo antes de abrirlo.")
            ),
            documentedAuditCase = "Auditoría de portal de recursos humanos: el formulario de envío de currículums solo verificaba que el nombre terminara en `.pdf`. Al subir un archivo de prueba con cabecera no-PDF, el servidor lo aceptó. Implementar validación de Magic Bytes (`%PDF-`) + almacenamiento aislado mitigó completamente el riesgo.",
            hardeningConfigSnippet = """# Validación de Magic Bytes por lista blanca en Python
FIRMAS_PERMITIDAS = {
    "pdf": b"%PDF-",
    "png": b"\x89PNG\r\n\x1a\n",
    "jpg": b"\xff\xd8\xff"
}
def validar_firma(bytes_inicio: bytes, tipo: str) -> bool:
    return bytes_inicio.startswith(FIRMAS_PERMITIDAS.get(tipo, b"__INVALID__"))""",
            verificationCommand = "file adjunto_sospechoso.pdf && xxd -l 16 adjunto_sospechoso.pdf",
            verificationExpectedResult = "Permite comprobar en 1 segundo si la firma binaria real coincide con la extensión declarada."
        ),

        "m7_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En informática forense, la **Cadena de Custodia** es el registro cronológico e inmutable que demuestra quién recolectó una evidencia digital, cuándo, con qué herramienta, dónde se almacenó y que ningún byte fue alterado desde su adquisición. Su pilar técnico es el hash criptográfico **SHA-256** (256 bits, resistente a colisiones) calculado sobre una copia de solo lectura de la evidencia original (`chmod 444`), acompañado de marcas temporales UTC y registro firmado de cada transferencia.",
            securityRiskOriginParagraph = "Abrir, guardar o analizar directamente un archivo original modifica metadatos del sistema de archivos (fechas de acceso/modificación `atime`/`mtime`) o altera bytes internos, cambiando por completo su hash SHA-256. En una auditoría corporativa o proceso legal, una evidencia sin hash inicial ni copia de trabajo puede ser invalidada al no poderse demostrar su integridad.",
            exchangeFlowSteps = listOf(
                "Al detectar un incidente, el analista adquiere el archivo de evidencia (ej. `auth.log`) sin editarlo y calcula inmediatamente su hash `SHA-256` original.",
                "Crea una copia de trabajo dedicada (`cp auth.log trabajo_auth.log`) y protege el archivo original en modo solo lectura (`chmod 444`).",
                "Realiza todas las búsquedas y análisis únicamente sobre la copia de trabajo, anotando fecha UTC, comando y responsable en el acta forense.",
                "Al entregar el reporte, recalcula `sha256sum` sobre la evidencia original confirmando coincidencia exacta bit a bit."
            ),
            secureIndicator = "Hash SHA-256 registrado en el momento de adquisición, evidencia original en solo lectura (`-r--r--r--`) y análisis ejecutado exclusivamente sobre copias.",
            exposedIndicator = "Edición accidental del archivo original, uso de algoritmos rotos como MD5 sin SHA-256 o ausencia de registro de fecha/responsable.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Generación de huella SHA-256 y protección de solo lectura",
                    command = "sha256sum auth.log > custodia.sha256 && chmod 444 auth.log",
                    purpose = "Sella la integridad matemática de la evidencia y bloquea escrituras accidentales en el sistema de archivos."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación automática de cadena de custodia",
                    command = "sha256sum -c custodia.sha256 && ls -la auth.log",
                    purpose = "Demuestra objetivamente que la evidencia sigue intacta (`OK`) y mantiene permisos de solo lectura."
                )
            ),
            sampleTerminalOutput = """auth.log: OK
-r--r--r-- 1 estudiante estudiante 1420 Mar 15 10:15 auth.log
SHA-256: 4f8c2a1b9e73d504... (Coincidencia 100% con adquisición inicial)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("auth.log: OK", "El hash actual coincide exactamente con el guardado al momento de la recolección."),
                OutputLineInterpretation("-r--r--r-- (chmod 444)", "Permisos de solo lectura para dueño, grupo y otros, previniendo modificaciones accidentales."),
                OutputLineInterpretation("Coincidencia 100%", "Garantiza validez técnica y auditable de la evidencia durante todo el proceso.")
            ),
            documentedAuditCase = "Auditoría forense interna por fuga de información: un técnico abrió la hoja de cálculo original y pulsó 'Guardar' al cerrar, actualizando su marca temporal y cambiando el hash. La evidencia tuvo que descartarse; tras adoptar copias de trabajo y sellado `sha256sum`, todos los casos posteriores mantuvieron integridad impecable.",
            hardeningConfigSnippet = """# Protocolo mínimo de Cadena de Custodia en Linux
cp evidencia.log evidencia_original.log
chmod 444 evidencia_original.log
sha256sum evidencia_original.log > cadena_custodia.sha256
# Todo análisis se realiza SOLO sobre evidencia_trabajo.log""",
            verificationCommand = "sha256sum -c cadena_custodia.sha256",
            verificationExpectedResult = "Debe imprimir `evidencia_original.log: OK` sin advertencias de alteración."
        ),

        // =====================================================================
        // MÓDULO 8: AUTOMATIZACIÓN BLUE TEAM CON PYTHON
        // =====================================================================
        "m8_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Los logs de sistemas heterogéneos (Linux syslog, Nginx, routers, firewalls) llegan como líneas semi-estructuradas de texto. Un parser Blue Team en Python lee el flujo línea por línea (en streaming, sin saturar la RAM), divide los campos mediante delimitadores o expresiones regulares (`re.compile(...)`) y normaliza cada evento a un diccionario tipado (`timestamp`, `src_ip`, `user`, `status`), preparando los datos para detección de anomalías y correlación en un SIEM.",
            securityRiskOriginParagraph = "Cuando los registros permanecen dispersos en texto crudo sin normalizar, un analista humano no puede detectar patrones sutiles distribuidos en miles de líneas. Además, expresiones regulares mal construidas (catastrophic backtracking / ReDoS) pueden congelar el colector de logs ante líneas diseñadas deliberadamente largas.",
            exchangeFlowSteps = listOf(
                "El demonio del sistema escribe eventos crudos en `auth.log` (`10:02:11 | 192.168.1.88 | admin | FAIL`).",
                "El script Python lee cada línea con un iterador de archivo y aplica `.strip().split('|')` o regex segura.",
                "Descarta líneas vacías o malformadas registrando el conteo de errores de formato, y crea un diccionario estructurado por evento.",
                "Agrupa métricas clave (eventos por usuario, por IP y por estado) listas para alimentar reglas de alerta."
            ),
            secureIndicator = "Lectura en streaming (`for linea in f:`), validación estricta del número de campos, regex sin retroceso catastrófico y salida estructurada JSON/CSV.",
            exposedIndicator = "Carga completa de logs gigantes en memoria con `.read()`, suposición ciega de índices (`partes[3]` sin verificar `len(partes)`) o descarte silencioso de líneas sospechosas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección y ejecución del parser estructurado de logs",
                    command = "cat parse_logs.py && python3 parse_logs.py",
                    purpose = "Extrae timestamp, IP, usuario y estado de cada evento en `auth.log` en formato normalizado."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Contraste directo desde terminal con grep y awk",
                    command = "grep '|' auth.log | awk -F'|' '{print $2, $3, $4}'",
                    purpose = "Valida rápidamente la estructura de columnas del log original antes de automatizar reglas en Python."
                )
            ),
            sampleTerminalOutput = """[PARSER] Eventos válidos normalizados: 6 | Malformados: 0
{'hora': '10:02:11', 'ip': '192.168.1.88', 'usuario': 'admin', 'estado': 'FAIL'}
{'hora': '10:02:13', 'ip': '192.168.1.88', 'usuario': 'root',  'estado': 'FAIL'}""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Eventos válidos normalizados: 6 | Malformados: 0", "Confirma cobertura completa del log sin pérdida silenciosa de registros."),
                OutputLineInterpretation("'ip': '192.168.1.88', 'estado': 'FAIL'", "Campos limpios sin espacios sobrantes, listos para agrupar y correlacionar."),
                OutputLineInterpretation("Estructura diccionario uniforme", "Permite conectar este parser con alertas, gráficas o exportación JSON.")
            ),
            documentedAuditCase = "Operación SOC en universidad: tras normalizar los logs de 8 servidores distintos con un parser Python común, el equipo descubrió que una misma cuenta de servicio era probada secuencialmente en todos los nodos durante la madrugada, patrón invisible revisando cada servidor por separado.",
            hardeningConfigSnippet = """def parsear_linea(linea: str):
    partes = [p.strip() for p in linea.split("|")]
    if len(partes) != 4:
        return None
    return {"hora": partes[0], "ip": partes[1], "usuario": partes[2], "estado": partes[3]}""",
            verificationCommand = "python3 parse_logs.py && grep -c '|' auth.log",
            verificationExpectedResult = "El total de eventos normalizados coincide con las líneas estructuradas de `auth.log`."
        ),

        "m8_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Un detector automático de fuerza bruta utiliza estructuras de conteo rápido (`collections.Counter` o `defaultdict(int)`) y ventanas de tiempo deslizantes para medir cuántos eventos `FAIL` genera cada dirección IP origen. Cuando una IP supera el umbral configurado (por ejemplo, `>= 3` intentos fallidos consecutivos en menos de 60 segundos), el detector eleva una alerta priorizada con recomendación de bloqueo temporal o permanente.",
            securityRiskOriginParagraph = "Un umbral demasiado alto (ej. 500 fallos) permite que un atacante pruebe cientos de contraseñas comunes antes de disparar alerta; un umbral mal calibrado sin lista blanca de excepciones o sin distinguir `OK` de `FAIL` puede provocar bloqueos accidentales a usuarios legítimos (denegación de servicio auto-infligida).",
            exchangeFlowSteps = listOf(
                "El script ingesta cada evento normalizado de `auth.log` y filtra los registros cuyo estado sea `FAIL`.",
                "Incrementa el contador en memoria por clave `src_ip` y guarda la lista de usuarios probados por esa IP.",
                "Evalúa cada IP contra los umbrales de severidad: `>= 3` = `[BLOQUEAR]`, `1-2` = `[VIGILAR]`.",
                "Emite la regla sugerida de contención (`ufw deny from <IP> to any`) y registra el incidente."
            ),
            secureIndicator = "Umbral calibrado (3–5 fallos en ventana corta), alerta automática con IP/usuarios atacados y bloqueo temporal automatizado (Fail2Ban/UFW).",
            exposedIndicator = "Ausencia de conteo de fallos, cuentas sin límite de intentos y ninguna visibilidad sobre ráfagas de autenticación fallida.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Ejecución del detector de fuerza bruta en Python",
                    command = "python3 detect_bruteforce.py",
                    purpose = "Agrupa fallos por IP origen y señala automáticamente las direcciones que superan el umbral de bloqueo."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Contención inmediata de la IP detectada en UFW",
                    command = "ufw insert 1 deny from 192.168.1.88 to any && ufw status",
                    purpose = "Traduce el hallazgo del detector Python en una regla defensiva activa de firewall."
                )
            ),
            sampleTerminalOutput = """=== Detector de Fuerza Bruta (Umbral >= 3 FAIL) ===
[BLOQUEAR] 192.168.1.88 -> 4 intentos fallidos (usuarios: admin, root, guest)
[OK]       192.168.1.10 -> 0 fallos (actividad normal)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("[BLOQUEAR] 192.168.1.88 -> 4 intentos fallidos", "Supera el umbral defensivo de 3 fallos; acción recomendada: bloqueo inmediato."),
                OutputLineInterpretation("usuarios: admin, root, guest", "Múltiples cuentas distintas probadas desde una misma IP confirman enumeración/fuerza bruta."),
                OutputLineInterpretation("192.168.1.10 -> 0 fallos", "Confirma cero falsos positivos sobre la estación legítima.")
            ),
            documentedAuditCase = "Respuesta Blue Team en plataforma educativa: un detector Python ejecutado cada minuto identificó una ráfaga de 14 fallos sobre cuentas de docentes antes de que lograran acertar una contraseña débil, bloqueando la IP origen en menos de 45 segundos.",
            hardeningConfigSnippet = """from collections import Counter
fallos = Counter(ev["ip"] for ev in eventos if ev["estado"] == "FAIL")
UMBRAL_BLOQUEO = 3
for ip, total in fallos.items():
    accion = "BLOQUEAR" if total >= UMBRAL_BLOQUEO else "VIGILAR"
    print(f"[{accion}] {ip} -> {total} fallos")""",
            verificationCommand = "python3 detect_bruteforce.py && ufw status",
            verificationExpectedResult = "Identifica `192.168.1.88` como `[BLOQUEAR]` y confirma la regla activa en el firewall."
        ),

        "m8_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Un Monitor de Integridad de Archivos (FIM - File Integrity Monitoring) implementa el principio de línea base criptográfica: en un estado limpio conocido, calcula el hash `SHA-256` (`hashlib.sha256()`) de cada archivo crítico (`/etc/ssh/sshd_config`, `router_config.cfg`, `nginx_portal.conf`) y almacena ese manifiesto de referencia en una ubicación protegida de solo lectura. En cada ciclo de vigilancia, recalcula los hashes actuales por bloques de lectura (`chunk = 65536` bytes) y compara bit a bit contra la línea base para alertar modificaciones, creaciones o eliminaciones no autorizadas.",
            securityRiskOriginParagraph = "Tras comprometer un equipo, los atacantes suelen buscar persistencia alterando archivos de configuración (`sshd_config`, `cron`, `nginx.conf`) o reemplazando scripts administrativos. Sin FIM, un cambio de una sola línea (como activar `PermitRootLogin yes` o abrir un puerto) puede pasar completamente desapercibido durante meses.",
            exchangeFlowSteps = listOf(
                "Fase de línea base: el script FIM recorre los archivos críticos en estado limpio y guarda `ruta -> sha256_esperado`.",
                "Fase de monitoreo periódico: vuelve a leer cada archivo y recalcula su hash `SHA-256` actual.",
                "Compara `hash_actual == hash_esperado`: si difiere aunque sea en un solo carácter, dispara alerta `[ALTERADO]`.",
                "El analista investiga el cambio (`diff`), restaura desde respaldo íntegro y revisa quién tuvo acceso de escritura."
            ),
            secureIndicator = "100% de archivos críticos reportan `[ÍNTEGRO]` frente a la línea base firmada y el manifiesto de referencia está protegido fuera del alcance de usuarios comunes.",
            exposedIndicator = "Cualquier discrepancia `[ALTERADO]` sin ticket de cambio autorizado, o línea base almacenada con permisos modificables por cualquiera.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Ejecución del monitor FIM en Python",
                    command = "python3 fim_monitor.py",
                    purpose = "Compara los hashes SHA-256 actuales de archivos clave contra la línea base y señala alteraciones al instante."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación paralela de integridad con herramienta del sistema",
                    command = "sha256sum router_config.cfg nginx_portal.conf",
                    purpose = "Contrasta directamente las huellas SHA-256 generadas por el sistema operativo frente a las del script Python."
                )
            ),
            sampleTerminalOutput = """=== Monitor de Integridad FIM (SHA-256) ===
[ÍNTEGRO]  router_config.cfg  (a7c91e4f0b32...)
[ALTERADO] sshd_config.lab    (esperado: 91bc... | actual: 3f02...)
[ALERTA] Cambio no autorizado detectado: restaurar respaldo verificado""",
            outputInterpretations = listOf(
                OutputLineInterpretation("[ÍNTEGRO] router_config.cfg", "Ningún byte fue modificado desde la última auditoría aprobada."),
                OutputLineInterpretation("[ALTERADO] sshd_config.lab", "Efecto avalancha de SHA-256: aunque solo haya cambiado 1 línea, el hash cambia entero."),
                OutputLineInterpretation("Restaurar respaldo verificado", "Acción de remediación inmediata tras investigar la causa del cambio.")
            ),
            documentedAuditCase = "Caso real en servidor web de producción (PCI-DSS Requisito 11.5): un monitor FIM detectó en 3 minutos la modificación no autorizada de un archivo JavaScript del carrito de compras (skimmer Magecart), permitiendo revertir el archivo antes de que afectara a clientes.",
            hardeningConfigSnippet = """import hashlib

def sha256_archivo(ruta: str) -> str:
    h = hashlib.sha256()
    with open(ruta, "rb") as f:
        for bloque in iter(lambda: f.read(65536), b""):
            h.update(bloque)
    return h.hexdigest()""",
            verificationCommand = "python3 fim_monitor.py && sha256sum router_config.cfg",
            verificationExpectedResult = "Todos los archivos críticos reportan `[ÍNTEGRO]` una vez restaurada y aprobada la configuración segura."
        ),

        "m8_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Los Indicadores de Compromiso (IOCs) son artefactos técnicos verificables de actividad maliciosa: direcciones IP de servidores C2, dominios sospechosos, hashes SHA-256 de archivos no autorizados o puertos inusuales (`4444/tcp`). Un motor de correlación en Python carga feeds de inteligencia de amenazas (Threat Intelligence) en conjuntos (`set`) para búsqueda `O(1)` y los cruza simultáneamente contra conexiones activas, consultas DNS y registros `auth.log`, elevando la confianza de cada alerta al combinar múltiples señales.",
            securityRiskOriginParagraph = "Revisar un solo indicador aislado genera falsos positivos; ignorar las conexiones salientes de equipos internos permite que un dispositivo IoT comprometido mantenga comunicación periódica (beaconing) hacia un servidor externo sin disparar firewalls que solo filtran tráfico entrante.",
            exchangeFlowSteps = listOf(
                "El script carga las listas de IOCs conocidos (`ips_maliciosas`, `dominios_bloqueados`, `puertos_anomalo = {4444, 23}`).",
                "Ingesta los eventos de red, tabla de sockets y logs locales observados en la red CasaLab.",
                "Realiza intersecciones rápidas (`conexiones_observadas & iocs_conocidos`) y asigna puntuación de riesgo combinada.",
                "Genera alertas enriquecidas indicando qué host interno inició el contacto, hacia qué IOC y qué acción de contención aplicar."
            ),
            secureIndicator = "Cero coincidencias contra listas de IOCs en conexiones salientes, DNS y hashes de archivos; alertas enriquecidas con contexto del activo.",
            exposedIndicator = "Un dispositivo interno (`192.168.1.45` o `192.168.1.88`) intentando conectarse a una IP/dominio listado como IOC o escuchando en puerto `4444`.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Correlación de IOCs contra telemetría local en Python",
                    command = "python3 correlate_iocs.py",
                    purpose = "Cruza IPs, dominios y puertos observados contra el feed defensivo de IOCs para detectar compromisos activos."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Inspección de conexiones de red activas y puertos locales",
                    command = "ss -tunap && arp -a",
                    purpose = "Verifica en vivo si algún proceso local mantiene sesiones establecidas hacia direcciones externas sospechosas."
                )
            ),
            sampleTerminalOutput = """=== Correlación de IOCs (Blue Team) ===
[COINCIDENCIA CRÍTICA] Host 192.168.1.88 -> Puerto IOC 4444/tcp
[COINCIDENCIA ALTA]    Consulta DNS a dominio IOC: update-c2.malicioso.xyz
Acción: Aislar host 192.168.1.88 y bloquear dominio en DNS local""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Host 192.168.1.88 -> Puerto IOC 4444/tcp", "Correlación directa de activo interno con puerto característico de canal no autorizado."),
                OutputLineInterpretation("Consulta DNS a dominio IOC", "Demuestra por qué registrar consultas DNS internas es vital para detectar compromiso temprano."),
                OutputLineInterpretation("Acción: Aislar host y bloquear dominio", "Contención dual en red (IP) y en capa de nombres (DNS Sinkhole).")
            ),
            documentedAuditCase = "Detección SOC en red corporativa: una impresora conectada comenzó a resolver un dominio recién registrado cada 15 minutos. Al correlacionar los logs DNS contra un feed de IOCs en Python, el equipo Blue Team aisló la impresora en su VLAN antes de que pudiera propagarse.",
            hardeningConfigSnippet = """iocs_ips = {"192.168.1.88", "203.0.113.99"}
iocs_puertos = {23, 4444, 31337}
for conn in conexiones:
    if conn["ip"] in iocs_ips or conn["puerto"] in iocs_puertos:
        print(f"[IOC MATCH] Contener {conn['ip']}:{conn['puerto']}")""",
            verificationCommand = "python3 correlate_iocs.py && ss -tulnp",
            verificationExpectedResult = "Reporta todas las coincidencias IOC detectadas y confirma tras la contención que no persisten sockets hacia esos indicadores."
        ),

        "m8_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Un Playbook automatizado (SOAR ligero en Python) orquesta en una secuencia repetible y auditable las cuatro fases de respuesta ante incidentes: **1) Detección** (parsing de logs + correlación de IOCs), **2) Validación** (verificación FIM de integridad y descarte de falsos positivos), **3) Contención controlada** (generación o aplicación de reglas de aislamiento/firewall con aprobación) y **4) Reporte Ejecutivo y Técnico** (resumen claro con línea de tiempo, evidencia SHA-256 y recomendaciones preventivas).",
            securityRiskOriginParagraph = "Improvisar manualmente bajo el estrés de un incidente activo alarga el tiempo medio de contención (MTTC) de minutos a horas y aumenta los errores humanos (borrar logs por accidente, olvidar rotar una clave o dejar un puerto secundario abierto).",
            exchangeFlowSteps = listOf(
                "El Playbook ejecuta automáticamente el análisis de `auth.log`, la verificación FIM y la correlación de IOCs.",
                "Consolida los hallazgos priorizados por severidad (`CRÍTICO`, `ALTO`, `MEDIO`) eliminando duplicados.",
                "Propone o ejecuta los pasos de contención seguros (bloqueo de `192.168.1.88`, cierre de puertos inseguros, rotación de claves).",
                "Exporta `reporte_ejecutivo.txt` junto con su huella `sha256sum` para dirección técnica y auditoría."
            ),
            secureIndicator = "Playbook versionado, probado periódicamente, con salida clara (técnica y ejecutiva), acciones reversibles registradas y evidencias selladas con SHA-256.",
            exposedIndicator = "Respuesta improvisada sin procedimiento documentado, falta de registro de acciones ejecutadas o bloqueos automáticos sin control que desconectan servicios críticos.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Ejecución del Playbook completo de respuesta y reporte",
                    command = "python3 playbook_respuesta.py",
                    purpose = "Ejecuta el flujo completo de detección, correlación y generación automática del reporte ejecutivo de incidentes."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Revisión y sellado criptográfico del reporte final",
                    command = "cat reporte_ejecutivo.txt && sha256sum reporte_ejecutivo.txt",
                    purpose = "Inspecciona el informe consolidado y certifica su integridad para entrega formal."
                )
            ),
            sampleTerminalOutput = """=== PLAYBOOK BLUE TEAM · RESPUESTA AUTOMATIZADA ===
[1/4] Logs analizados: 1 IP en fuerza bruta (192.168.1.88)
[2/4] Integridad FIM: router_config.cfg OK
[3/4] Contención: Regla UFW DENY preparada para 192.168.1.88
[4/4] Reporte generado: reporte_ejecutivo.txt (SHA-256 sellado)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("[1/4] a [4/4] secuencia completa", "Garantiza que ninguna etapa crítica de NIST SP 800-61 se omita bajo presión."),
                OutputLineInterpretation("Contención preparada para 192.168.1.88", "Reduce el tiempo de reacción de horas manuales a segundos consistentes."),
                OutputLineInterpretation("SHA-256 sellado", "Deja evidencia auditable lista para revisión post-incidente y lecciones aprendidas.")
            ),
            documentedAuditCase = "Ejercicio Tabletop y respuesta real en equipo PyME: estandarizar un playbook en Python redujo el tiempo de recolección de logs, correlación y redacción de reporte de 3 horas a menos de 90 segundos, permitiendo contener intentos de intrusión antes de que escalaran.",
            hardeningConfigSnippet = """# Estructura modular de Playbook defensivo
pasos = [
    ("1. Detectar", analizar_logs_y_iocs),
    ("2. Validar", verificar_integridad_fim),
    ("3. Contener", generar_reglas_aislamiento),
    ("4. Reportar", exportar_reporte_con_sha256),
]""",
            verificationCommand = "python3 playbook_respuesta.py && sha256sum reporte_ejecutivo.txt",
            verificationExpectedResult = "Completa las 4 etapas sin errores y genera `reporte_ejecutivo.txt` con su huella SHA-256."
        )
    )
}
