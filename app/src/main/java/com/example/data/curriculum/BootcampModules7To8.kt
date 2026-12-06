package com.example.data.curriculum

import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.LabValidationRule
import com.example.model.LessonPractice
import com.example.model.LessonQuizQuestion
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.RealWorldCaseStudy

object BootcampModules7To8 {

    fun getModules(): List<CourseModule> = listOf(module7Forensics(), module8BlueTeam())

    private fun module7Forensics(): CourseModule = CourseModule(
        id = "mod7",
        number = 7,
        title = "Metadatos, Privacidad y Esteganografía",
        subtitle = "Estructura EXIF/GPS, sanitización forense, estego LSB y análisis de archivos",
        category = ModuleCategory.FORENSICS,
        lessons = listOf(
            CourseLesson(
                id = "m7_l1",
                moduleId = "mod7",
                order = 1,
                title = "1. Anatomía Interna de Metadatos EXIF y Privacidad GPS",
                durationMinutes = 11,
                analogy = "Una fotografía JPG no es solo píxeles de colores: dentro de los primeros kilobytes del archivo hay un expediente invisible que anota la marca del móvil, fecha al segundo y coordenadas GPS exactas del lugar.",
                explanation = "El estándar **EXIF** (Exchangeable Image File Format) incrusta bloques de metadatos (`APP1` tras la cabecera JPEG `FF D8`) en fotos tomadas por smartphones y cámaras digitales. Al compartir fotos originales por correo electrónico, foro o nube sin recompresión automática, cualquier persona con `exiftool` puede extraer `GPS Latitude` y `GPS Longitude` y ubicar exactamente tu vivienda, lugar de trabajo o rutinas diarias.",
                diagram = """
                Archivo JPEG: [FF D8 Inicio] [APP1: EXIF -> Pixel 8 | 18:42 | GPS: 19.4326 N, 99.1332 W] [Píxeles Imagen...]
                                                  |
                                         exiftool foto_casa.jpg  --> ¡EXPONE DIRECCIÓN!
                """.trimIndent(),
                keyTerms = listOf(
                    "Bloque EXIF (APP1)" to "Sección interna de una imagen donde la cámara guarda ajustes, fecha y GPS.",
                    "Geolocalización" to "Coordenadas exactas de latitud y longitud incrustadas por defecto si Cámara tiene Ubicación.",
                    "exiftool" to "Utilidad forense estándar para leer, auditar y limpiar metadatos de archivos."
                ),
                codeOrCommandExample = "ls\nexiftool foto_casa.jpg",
                lineByLineBreakdown = listOf(
                    "ls" to "Muestra las imágenes disponibles en tu carpeta de trabajo forense.",
                    "exiftool foto_casa.jpg" to "Lee los metadatos internos de `foto_casa.jpg` revelando modelo de cámara, hora y coordenadas GPS."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Ubicación domiciliaria filtrada al vender artículos en línea con fotos originales",
                    incidentScenario = "Un usuario publicó en un foro de compraventa fotos originales de electrónica tomadas en la sala de su hogar adjuntas como archivos sin limpiar.",
                    impact = "Quien descargó el archivo original pudo consultar las coordenadas GPS exactas del domicilio.",
                    defenseSteps = listOf(
                        "1. Inspecciona fotos sensibles con `exiftool` antes de compartirlas.",
                        "2. Desactiva 'Guardar ubicación' en los ajustes de la app Cámara si no la necesitas.",
                        "3. Limpia etiquetas EXIF/GPS antes de publicar imágenes en foros o correos."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.TERMINAL,
                    payload = "exiftool foto_casa.jpg",
                    objective = "Ejecuta 'exiftool foto_casa.jpg' en la Terminal Linux para extraer los metadatos EXIF y localizar la advertencia de coordenadas GPS.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("GPS Latitude", "Coordenadas GPS exactas"),
                        requiredInputFragment = "exiftool",
                        successMessage = "¡Inspección exitosa! Descubriste la fuga de coordenadas GPS dentro del archivo."
                    )
                ),
                simulatorShortcut = "Abrir Inspector EXIF y Estego" to PracticeTarget.METADATA_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es el dato dentro de EXIF que mayor riesgo físico inmediato representa al subir una foto tomada en casa?",
                        options = listOf(
                            "Las coordenadas GPS (latitud y longitud exactas)",
                            "La apertura del lente (f/1.7)",
                            "El ancho en píxeles de la imagen"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Las coordenadas GPS permiten ubicar el edificio o calle exacta en un mapa.",
                            "Incorrecto: Es solo un dato técnico fotográfico inocuo.",
                            "Incorrecto: Las dimensiones de la foto no revelan tu dirección."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué compartir una foto 'como documento' por mensajería o por correo electrónico conlleva más riesgo EXIF que enviarla comprimida?",
                        options = listOf(
                            "Porque enviarla como documento o archivo original conserva íntegros todos los metadatos EXIF/GPS",
                            "Porque los documentos siempre tienen contraseña",
                            "Porque cambia el formato a MP3"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Muchas apps limpian EXIF al recomprimir como foto, pero lo dejan intacto si se adjunta como archivo/documento.",
                            "Incorrecto: No agrega cifrado ni contraseñas.",
                            "Incorrecto: Sigue siendo un archivo de imagen."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué hace el comando `exiftool foto_casa.jpg` en análisis forense?",
                        options = listOf(
                            "Lee y muestra las etiquetas internas (cámara, fecha, GPS, software) incrustadas en la imagen",
                            "Cambia la contraseña del router",
                            "Sube la foto automáticamente a Internet"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `exiftool` analiza las cabeceras de metadatos locales sin alterar la foto ni conectarse a la red.",
                            "Incorrecto: No interactúa con routers.",
                            "Incorrecto: Es una herramienta 100% local."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué información indirecta puede revelar la etiqueta `Create Date` + `GPS` en fotos de vacaciones?",
                        options = listOf(
                            "Confirmar la dirección exacta de una casa y en qué fechas sus habitantes están fuera",
                            "La contraseña del Wi-Fi WPA3",
                            "El saldo bancario"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Combinar geolocalización previa en casa + fotos recientes lejos en tiempo real expone ausencia del hogar.",
                            "Incorrecto: Las cámaras no guardan claves de Wi-Fi en EXIF.",
                            "Incorrecto: No incluye información financiera."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál medida preventiva reduce el riesgo desde el origen al tomar fotografías con Android?",
                        options = listOf(
                            "Revisar el permiso de Ubicación de la cámara o desactivar etiquetas de ubicación cuando no sean indispensables",
                            "Apagar el firewall del módem",
                            "Usar solo HTTP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Si no grabas el GPS al disparar la foto, no puede filtrarse accidentalmente después.",
                            "Incorrecto: Empeoraría la seguridad de red.",
                            "Incorrecto: HTTP expone los archivos en tránsito."
                        )
                    )
                ),
                mentorPrompt = "Explícame en qué casos una plataforma limpia los metadatos EXIF automáticamente y cuándo permanecen intactos."
            ),
            CourseLesson(
                id = "m7_l2",
                moduleId = "mod7",
                order = 2,
                title = "2. Sanitización de Archivos y Limpieza de Metadatos",
                durationMinutes = 11,
                analogy = "Sanitizar una imagen antes de enviarla es como pasarle goma de borrar por detrás de la fotografía física para dejar la imagen nítida al frente, pero sin tu nombre, fecha ni dirección escritos al reverso.",
                explanation = "Para garantizar privacidad al distribuir documentos PDF, fotos o capturas, aplicamos **Sanitización de Metadatos**: eliminamos las etiquetas `EXIF`, `IPTC`, `XMP` y `GPS` dejando únicamente los datos visuales de los píxeles. Además de limpiar GPS, también eliminamos nombre de autor (`Author`), versión de software (`Software`) y rutas locales de carpetas que a menudo quedan incrustadas en capturas y documentos de oficina.",
                diagram = """
                [Foto Original: Píxeles + EXIF + GPS + Software]
                                    |  (Sanitizar Metadatos)
                                    v
                [Foto Limpia:   Píxeles + Sin GPS + Sin Cámara]  --> Lista para compartir
                """.trimIndent(),
                keyTerms = listOf(
                    "Sanitización" to "Proceso de suprimir metadatos identificativos antes de publicar un archivo.",
                    "Huella de Software" to "Etiqueta que revela qué programa y sistema generó o editó el archivo.",
                    "Minimización de Datos" to "Principio de privacidad: compartir solo la información estrictamente necesaria."
                ),
                codeOrCommandExample = """
                # Simulador de sanitización de metadatos antes de compartir archivo
                foto = {"archivo": "vacaciones.jpg", "gps": "19.4326 N, 99.1332 W", "camara": "Pixel 8", "pixeles_ok": True}
                foto_limpia = {k: ("ELIMINADO" if k in {"gps", "camara"} else v) for k, v in foto.items()}
                print("Archivo sanitizado:", foto_limpia)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "foto = {...}" to "Representa el diccionario de propiedades internas de una imagen antes de limpiarla.",
                    "{k: (\"ELIMINADO\" if ...)}" to "Borra los campos sensibles (`gps`, `camara`) conservando intacto el contenido visual.",
                    "print(...)" to "Confirma que los campos sensibles quedaron eliminados."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Fuga de usuario interno y rutas de servidor en metadatos de documentos públicos",
                    incidentScenario = "Al publicar un reporte PDF en una web pública, nadie limpió los metadatos del autor.",
                    impact = "Los metadatos revelaron el nombre de usuario interno del empleado y la versión exacta del software de edición.",
                    defenseSteps = listOf(
                        "1. Implementa limpieza automática de EXIF/XMP en tu flujo de publicación.",
                        "2. Verifica la imagen resultante (puedes usar el Simulador EXIF de CyberLab) confirmando `Sin coordenadas GPS`.",
                        "3. Revisa también documentos PDF y capturas antes de enviarlos externamente."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Sanitiza un diccionario de metadatos eliminando GPS, cámara y autor
metadatos = {
    "nombre": "foto_sala.jpg",
    "gps": "19.4326 N, 99.1332 W",
    "camara": "Pixel 8 Pro",
    "autor": "juan_perez",
    "contenido_visual": "OK"
}

sensibles = {"gps", "camara", "autor"}
limpio = {k: v for k, v in metadatos.items() if k not in sensibles}
print("Metadatos restantes:", limpio)
""",
                    objective = "Ejecuta el script sanitizador en Python y comprueba que el diccionario resultante conserve solo `nombre` y `contenido_visual`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("foto_sala.jpg", "contenido_visual"),
                        requiredInputFragment = "sensibles",
                        successMessage = "¡Sanitización completa! Eliminaste GPS, cámara y autor manteniendo la imagen útil."
                    )
                ),
                simulatorShortcut = "Probar Limpiador EXIF" to PracticeTarget.METADATA_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Afecta la eliminación de metadatos EXIF a la nitidez visual de los píxeles de una fotografía?",
                        options = listOf(
                            "No, si solo se suprimen los bloques de metadatos sin recomprimir la imagen",
                            "Sí, la convierte a blanco y negro",
                            "Sí, borra la mitad de la foto"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los metadatos viven en encabezados separados de la matriz de píxeles.",
                            "Incorrecto: Los canales RGB de color permanecen iguales.",
                            "Incorrecto: No recorta la imagen."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué principio de seguridad y privacidad aplicas al limpiar metadatos antes de publicar un archivo?",
                        options = listOf("Minimización de datos", "Fuerza bruta", "DNS Hijacking"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Publicas únicamente los datos visuales necesarios sin exponer información adicional oculta.",
                            "Incorrecto: Fuerza bruta es un ataque sobre contraseñas.",
                            "Incorrecto: DNS Hijacking es manipulación de resolución de nombres."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Además de fotos, ¿qué otros archivos comunes suelen filtrar nombres de usuario y rutas internas en sus metadatos?",
                        options = listOf(
                            "Documentos PDF, Word (.docx) y hojas de cálculo",
                            "Únicamente archivos `.mp3` vacíos",
                            "Direcciones IPv4"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Las suites ofimáticas suelen grabar nombre de autor, empresa, historial y equipo.",
                            "Incorrecto: PDF y Office son fuentes muy frecuentes de fuga de metadatos.",
                            "Incorrecto: Una IPv4 es un número de 32 bits, no un contenedor de archivos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En nuestro código Python, ¿qué hace `{k: v for k, v in metadatos.items() if k not in sensibles}`?",
                        options = listOf(
                            "Construye un diccionario nuevo conservando exclusivamente las claves que NO están en el conjunto `sensibles`",
                            "Envía los metadatos sensibles por Internet",
                            "Convierte las coordenadas GPS a Base64"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Es una comprensión de diccionario que filtra y descarta cualquier etiqueta sensible.",
                            "Incorrecto: No realiza ninguna conexión de red.",
                            "Incorrecto: No usa Base64."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál es el paso final recomendado después de ejecutar una herramienta limpiadora de metadatos?",
                        options = listOf(
                            "Volver a inspeccionar el archivo resultante para verificar que GPS y autor estén vacíos",
                            "Subir el archivo original por error junto al limpio",
                            "Activar Telnet"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Verificar el resultado confirma que la sanitización se aplicó al archivo correcto.",
                            "Incorrecto: Anularía la protección.",
                            "Incorrecto: Telnet no tiene relación y es inseguro."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué metadatos ocultos suelen llevar los PDFs y fotos y cómo asegurarme de que quedaron limpios."
            ),
            CourseLesson(
                id = "m7_l3",
                moduleId = "mod7",
                order = 3,
                title = "3. Esteganografía Técnica: Ocultamiento LSB en Píxeles",
                durationMinutes = 13,
                analogy = "Cada color RGB es un número entre 0 y 255. Cambiar el número de 200 a 201 en un píxel verde es tan imperceptible que ningún ojo humano notará la diferencia, pero ese último bit (LSB) guarda un 0 o un 1 de un mensaje secreto.",
                explanation = "Mientras la criptografía transforma un mensaje en texto ilegible evidente (`Ciphertext`), la **esteganografía** oculta el hecho mismo de que exista comunicación secreta dentro de un medio portador normal (una imagen PNG, audio WAV). La técnica más clásica es **LSB (Least Significant Bit)**: en un byte de 8 bits (ej. `11001000` = 200), alterar el último bit (`11001001` = 201) cambia el brillo apenas en 1/255 (~0.4%), permitiendo incrustar bits secretos a razón de 3 bits por píxel RGB.",
                diagram = """
                Carácter 'A' = binario 01000001 (8 bits)
                Píxel 1 R=200 (1100100[0]) -> cambia bit final a [0]
                Píxel 1 G=140 (1000110[0]) -> cambia bit final a [1]
                Píxel 1 B=90  (0101101[0]) -> cambia bit final a [0] ... ¡Invisible al ojo!
                """.trimIndent(),
                keyTerms = listOf(
                    "Bit Menos Significativo (LSB)" to "El bit de menor peso (valor 1) en un byte de color de 0..255.",
                    "Portador (Cover File)" to "Archivo inocente (ej. PNG sin compresión con pérdida) que transporta el dato.",
                    "Por qué PNG y no JPG" to "JPG aplica compresión con pérdida que destruye los bits LSB alterados."
                ),
                codeOrCommandExample = """
                # Demostración de lectura/escritura LSB en un byte de píxel
                canal_rojo = 200          # binario 11001000
                bit_secreto = 1
                pixel_modificado = (canal_rojo & 0b11111110) | bit_secreto
                bit_extraido = pixel_modificado & 1
                print("Original:", canal_rojo, "-> Modificado:", pixel_modificado, "| Bit extraído:", bit_extraido)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "canal_rojo = 200" to "Valor original del canal rojo (termina en bit 0).",
                    "(canal_rojo & 0b11111110)" to "Limpia a 0 únicamente el último bit usando máscara AND binaria.",
                    "| bit_secreto" to "Inserta el bit secreto (0 o 1) en esa última posición.",
                    "pixel_modificado & 1" to "Extrae el bit menos significativo oculto con una operación AND 1."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Exfiltración encubierta de datos dentro de imágenes en tráfico saliente",
                    incidentScenario = "Un atacante dentro de una red corporativa ocultó pequeñas credenciales dentro de imágenes PNG aparentemente normales subidas como avatares.",
                    impact = "El firewall tradicional no detectó texto sospechoso en las imágenes.",
                    defenseSteps = listOf(
                        "1. Monitorea y analiza archivos anómalos mediante análisis forense (estegoanálisis y entropía).",
                        "2. Re-codifica o normaliza imágenes subidas por usuarios externos (lo cual destruye canales LSB ocultos).",
                        "3. Verifica hashes e integridad de recursos oficiales de tu sistema."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Oculta y extrae los bits '101' dentro de una lista de 3 canales RGB usando LSB
canales = [120, 200, 64]
bits_mensaje = [1, 0, 1]

alterados = [(c & 0b11111110) | b for c, b in zip(canales, bits_mensaje)]
extraidos = [p & 1 for p in alterados]

print("Píxeles originales:", canales)
print("Píxeles con estego:", alterados)
print("Bits recuperados:  ", extraidos)
""",
                    objective = "Ejecuta la codificación y extracción LSB bit a bit en Python y confirma que `Bits recuperados` coincida exactamente con `[1, 0, 1]`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Píxeles con estego: [121, 200, 65]", "Bits recuperados:   [1, 0, 1]"),
                        requiredInputFragment = "0b11111110",
                        successMessage = "¡Estego LSB dominado! Ocultaste y extrajiste bits modificando apenas ±1 el color."
                    )
                ),
                simulatorShortcut = "Probar Decodificador Estego" to PracticeTarget.METADATA_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es la diferencia esencial entre Criptografía y Esteganografía?",
                        options = listOf(
                            "La criptografía vuelve ilegible un mensaje visible; la esteganografía oculta la existencia misma del mensaje dentro de otro archivo",
                            "La esteganografía usa solo contraseñas de 4 números",
                            "No existe diferencia alguna"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: A menudo incluso se combinan: primero se cifra el mensaje y luego se oculta por esteganografía.",
                            "Incorrecto: No está limitada a PINs de 4 dígitos.",
                            "Incorrecto: Son disciplinas complementarias con distinto propósito."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué alterar el bit menos significativo (LSB) de 200 a 201 resulta invisible al ojo humano?",
                        options = listOf(
                            "Porque cambia la intensidad del canal en apenas 1 nivel de 256 posibles (~0.4%)",
                            "Porque apaga el píxel por completo",
                            "Porque convierte la imagen a sonido"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El ojo humano no distingue una variación de 1 unidad en escala 0-255.",
                            "Incorrecto: Apagar el píxel sería ponerlo en 0.",
                            "Incorrecto: Sigue siendo un valor RGB visual."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué la esteganografía LSB suele usar formatos sin pérdida como PNG o BMP en lugar de JPG?",
                        options = listOf(
                            "Porque la compresión con pérdida de JPG recalcula colores y destruye los bits LSB ocultos",
                            "Porque JPG no soporta colores verdes",
                            "Porque PNG es más antiguo que TCP/IP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La transformada DCT de JPEG altera ligeramente cada píxel al guardar, borrando el mensaje LSB.",
                            "Incorrecto: JPG soporta millones de colores RGB.",
                            "Incorrecto: TCP/IP es mucho anterior."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué hace la operación bit a bit `pixel & 1` en Python?",
                        options = listOf(
                            "Devuelve exactamente el último bit (0 o 1) del número `pixel`",
                            "Multiplica el brillo por 100",
                            "Borra la imagen del disco"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El operador AND con 1 (`0b00000001`) aísla únicamente el bit de menor peso.",
                            "Incorrecto: No multiplica valores.",
                            "Incorrecto: Es una operación matemática en memoria."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué acción defensiva en un servidor web rompe automáticamente cualquier mensaje LSB oculto en avatares subidos?",
                        options = listOf(
                            "Re-escalar y re-comprimir todas las imágenes subidas por usuarios en el servidor",
                            "Activar Telnet en el servidor",
                            "Permitir archivos `.exe`"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Re-procesar la imagen modifica los píxeles y elimina cualquier payload oculto en LSB o cabeceras.",
                            "Incorrecto: Telnet no protege imágenes.",
                            "Incorrecto: Abrir ejecutables introduce malware."
                        )
                    )
                ),
                mentorPrompt = "Explícame paso a paso cómo un análisis forense detecta cuándo una imagen podría tener datos ocultos mediante LSB (Estegoanálisis)."
            ),
            CourseLesson(
                id = "m7_l4",
                moduleId = "mod7",
                order = 4,
                title = "4. Firmas Mágicas (Magic Bytes) y Detección de Archivos Disfrazados",
                durationMinutes = 12,
                analogy = "Cambiar la extensión `.exe` por `.jpg` es como pegar una etiqueta que dice 'Leche' sobre una botella de cloro: quien solo lea el nombre se equivoca, pero un análisis químico (Magic Bytes) lee los primeros bytes reales del líquido.",
                explanation = "El nombre y extensión de un archivo (`imagen.jpg`) son simples letras que cualquiera puede renombrar. Sin embargo, cada formato real comienza con una firma hexadecimal única en sus primeros bytes llamada **Magic Bytes** (ej. PNG empieza siempre con `89 50 4E 47`, JPEG con `FF D8 FF`, PDF con `25 50 44 46` = `%PDF`, y un ejecutable Windows MZ/PE con `4D 5A`). Los equipos forenses y antivirus validan los Magic Bytes en lugar de confiar ciegamente en la extensión.",
                diagram = """
                Archivo: "factura_urgente.pdf.exe" o "foto_falsa.jpg"
                Primeros bytes reales: 4D 5A ("MZ")  ---> ¡ES UN EJECUTABLE, NO UNA FOTO!
                Tabla Magic Bytes:
                  PNG: 89 50 4E 47   |  JPEG: FF D8 FF   |  PDF: 25 50 44 46
                """.trimIndent(),
                keyTerms = listOf(
                    "Magic Bytes" to "Secuencia fija de bytes al inicio de un archivo que identifica su formato real.",
                    "Extension Spoofing" to "Renombrar un archivo peligroso con extensión `.jpg` o `.pdf` para engañar.",
                    "Validación de Contenido" to "Inspeccionar la cabecera binaria antes de abrir o aceptar un archivo."
                ),
                codeOrCommandExample = """
                # Detector de Magic Bytes para validar archivos recibidos
                firmas = {"89504E47": "PNG", "FFD8FF": "JPEG", "25504446": "PDF", "4D5A": "EJECUTABLE_MZ"}
                cabecera = "4D5A9000"
                tipo_real = next((t for sig, t in firmas.items() if cabecera.startswith(sig)), "DESCONOCIDO")
                print("Tipo binario real:", tipo_real)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "firmas = {...}" to "Diccionario con las firmas hexadecimales reales más comunes.",
                    "cabecera = \"4D5A9000\"" to "Simula los primeros 4 bytes en hexadecimal de un archivo sospechoso.",
                    "next((t for sig ...))" to "Busca qué firma coincide con el inicio real de la cabecera."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Portal de empleo bloquea carga de malware disfrazado como 'CV_Juan.pdf'",
                    incidentScenario = "Un atacante renombró un programa malicioso a `.pdf` e intentó subirlo en el formulario de currículum.",
                    impact = "Si el servidor hubiera confiado solo en `.endswith('.pdf')`, habría almacenado un binario peligroso.",
                    defenseSteps = listOf(
                        "1. Valida tanto la extensión como los Magic Bytes (`25 50 44 46` para PDF) en el servidor.",
                        "2. Desconfía de archivos con doble extensión (`documento.pdf.exe` o `foto.jpg.apk`).",
                        "3. Sirve archivos subidos desde dominios aislados con `Content-Disposition: attachment`."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Detecta qué archivo dice ser .jpg o .pdf pero en sus Magic Bytes es un ejecutable
firmas = {"89504E47": "PNG", "FFD8FF": "JPEG", "25504446": "PDF", "4D5A": "EJECUTABLE_PELIGROSO"}

archivos = [
    ("foto_legal.png", "89504E470D0A1A0A"),
    ("factura_trampa.pdf", "4D5A900003000000")
]

for nombre, hex_inicio in archivos:
    real = next((tipo for sig, tipo in firmas.items() if hex_inicio.startswith(sig)), "OTRO")
    print(nombre, "-> Formato real:", real)
""",
                    objective = "Ejecuta el inspector de Magic Bytes en Python y descubre cuál archivo dice ser `.pdf` pero es un `EJECUTABLE_PELIGROSO`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("foto_legal.png -> Formato real: PNG", "factura_trampa.pdf -> Formato real: EJECUTABLE_PELIGROSO"),
                        requiredInputFragment = "4D5A",
                        successMessage = "¡Ojo forense! Detectaste el archivo disfrazado inspeccionando su cabecera binaria."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué nunca es suficiente comprobar `nombre.endswith('.png')` para validar si un archivo es seguro?",
                        options = listOf(
                            "Porque cualquiera puede renombrar un archivo peligroso para que termine en `.png` sin cambiar su contenido binario",
                            "Porque `.endswith()` no funciona con letras minúsculas",
                            "Porque PNG no tiene Magic Bytes"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La extensión es solo parte del nombre; los Magic Bytes revelan el formato interno real.",
                            "Incorrecto: Sí funciona, pero el nombre de archivo es falsificable.",
                            "Incorrecto: PNG tiene la firma fija `89 50 4E 47`."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si inspeccionas en hexadecimal un archivo llamado `recibo.jpg` y comienza con `4D 5A` ('MZ'), ¿qué es realmente?",
                        options = listOf("Un archivo ejecutable disfrazado como imagen", "Una imagen JPEG normal", "Un archivo PDF"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `4D 5A` es la firma clásica de ejecutables Windows PE/MZ.",
                            "Incorrecto: JPEG inicia con `FF D8 FF`.",
                            "Incorrecto: PDF inicia con `25 50 44 46` (`%PDF`)."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué firma hexadecimal identifica a un documento PDF legítimo en sus primeros 4 bytes?",
                        options = listOf("25 50 44 46 (%PDF)", "FF D8 FF", "4D 5A"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: En ASCII los bytes 25 50 44 46 corresponden exactamente a `%PDF`.",
                            "Incorrecto: Corresponde a JPEG.",
                            "Incorrecto: Corresponde a ejecutables MZ."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué truco visual aprovechan nombres como `factura_marzo.pdf.exe` en sistemas con extensiones ocultas?",
                        options = listOf(
                            "Que el sistema oculta `.exe` y el usuario solo lee `.pdf` confiando en abrirlo",
                            "Que comprime dos PDF juntos",
                            "Que cifra el correo automáticamente"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Es una técnica clásica de ingeniería social conocida como doble extensión.",
                            "Incorrecto: Es un único archivo ejecutable.",
                            "Incorrecto: No aplica cifrado."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cómo mejora la seguridad servir archivos subidos por usuarios con `Content-Disposition: attachment`?",
                        options = listOf(
                            "Fuerza la descarga en lugar de que el navegador intente renderizar/ejecutar el archivo inline",
                            "Elimina todos los archivos del usuario",
                            "Cambia la IP del servidor"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Previene ataques XSS basados en archivos HTML/SVG subidos por usuarios.",
                            "Incorrecto: Solo indica al navegador que descargue el archivo.",
                            "Incorrecto: No afecta IPs."
                        )
                    )
                ),
                mentorPrompt = "Explícame qué son los Magic Bytes y por qué todo formulario seguro de subida de archivos debe validarlos."
            ),
            CourseLesson(
                id = "m7_l5",
                moduleId = "mod7",
                order = 5,
                title = "5. Cadena de Custodia Forense y Trazabilidad Hash",
                durationMinutes = 11,
                analogy = "La cadena de custodia es una bolsa sellada con número de serie y huella digital matemática: demuestra ante cualquiera que la evidencia digital de hoy es idéntica bit por bit a la recolectada el día del incidente.",
                explanation = "Cuando investigas un incidente real o de laboratorio, jamás trabajas directamente sobre el archivo de evidencia original. Primero creas una copia de trabajo, calculas inmediatamente el hash criptográfico **SHA-256** del original y anotas fecha, hora y responsable. Cualquier análisis posterior sobre la copia puede repetirse verificando siempre que la huella SHA-256 original permanece intacta.",
                diagram = """
                [Evidencia Original] --(sha256sum)--> [Hash Maestro Registrado]
                         |
                    (Copiar solo lectura)
                         v
                [Copia de Análisis] ---> Limpiar EXIF / Buscar LSB / Auditar Logs
                """.trimIndent(),
                keyTerms = listOf(
                    "Cadena de Custodia" to "Registro cronológico que garantiza que una evidencia digital no fue manipulada.",
                    "Principio de No Alteración" to "Trabajar siempre sobre una copia, nunca modificando el archivo original.",
                    "Integridad Bit-a-Bit" to "Confirmada por coincidencia exacta de SHA-256 antes y después del traslado."
                ),
                codeOrCommandExample = """
                import hashlib
                evidencia = "registro_incidente_casalab_v1"
                hash_custodia = hashlib.sha256(evidencia.encode()).hexdigest()
                print("Hash Cadena Custodia:", hash_custodia)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "import hashlib" to "Importa la biblioteca estándar criptográfica.",
                    "evidencia = \"...\"" to "Representa los bytes de la evidencia capturada originalmente.",
                    "hashlib.sha256(...).hexdigest()" to "Genera la huella única de 64 caracteres hexadecimales para sellar la custodia."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Evidencia rechazada por modificar fecha de archivo al abrirlo directamente",
                    incidentScenario = "Un técnico abrió un disco de evidencia en modo escritura modificando marcas temporales y archivos temporales antes de sacar su copia y hash.",
                    impact = "No pudo demostrarse posteriormente qué cambios fueron previos o posteriores a la recolección.",
                    defenseSteps = listOf(
                        "1. Calcula el SHA-256 inmediatamente al adquirir el archivo o log.",
                        "2. Trabaja siempre sobre una copia separada (`copia_analisis`) para limpiar EXIF o extraer estego.",
                        "3. Documenta cada comando ejecutado y conserva los hashes de verificación."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Sella una evidencia con SHA-256 y verifica que la copia sea idéntica bit a bit
import hashlib

evidencia_original = "2026-12-05 FAIL login admin from 192.168.1.88"
copia_trabajo = "2026-12-05 FAIL login admin from 192.168.1.88"

h_orig = hashlib.sha256(evidencia_original.encode()).hexdigest()
h_copia = hashlib.sha256(copia_trabajo.encode()).hexdigest()

print("Hash Original:", h_orig[:24] + "...")
print("Custodia Íntegra:", h_orig == h_copia)
""",
                    objective = "Ejecuta el sellado de cadena de custodia con `hashlib.sha256` en Python y verifica `Custodia Íntegra: True`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Hash Original:", "Custodia Íntegra: True"),
                        requiredInputFragment = "sha256",
                        successMessage = "¡Custodia sellada! Verificaste integridad bit a bit con SHA-256."
                    )
                ),
                simulatorShortcut = "Abrir Inspector EXIF y Estego" to PracticeTarget.METADATA_SIM,
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es la primera regla forense antes de abrir o limpiar una evidencia digital capturada?",
                        options = listOf(
                            "Calcular su hash SHA-256 y crear una copia separada sobre la cual trabajar",
                            "Editar el archivo original directamente para corregirlo",
                            "Reiniciar el teléfono sin guardar registros"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Preservas el original intacto y demuestras integridad con su hash inicial.",
                            "Incorrecto: Modificar el original destruye las marcas temporales y la cadena de custodia.",
                            "Incorrecto: Puede perder evidencia volátil en memoria."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué garantiza que el hash SHA-256 de la copia coincida al 100% con el hash original?",
                        options = listOf(
                            "Que la copia es idéntica bit a bit y no sufrió alteraciones ni corrupción",
                            "Que el archivo está cifrado con WPA3",
                            "Que no tiene coordenadas GPS"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Cualquier cambio de un solo bit alteraría por completo el resumen SHA-256.",
                            "Incorrecto: SHA-256 verifica integridad, no es un protocolo Wi-Fi.",
                            "Incorrecto: Si el original tenía GPS, una copia idéntica también lo conserva hasta sanitizar una copia derivada."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué MD5 y SHA-1 ya no se recomiendan como única prueba forense crítica frente a SHA-256?",
                        options = listOf(
                            "Porque se han demostrado colisiones prácticas donde dos archivos distintos producen el mismo MD5/SHA-1",
                            "Porque SHA-256 ocupa menos caracteres que MD5",
                            "Porque MD5 solo funciona en redes WEP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Las colisiones conocidas debilitan la garantía de unicidad; SHA-256 es el estándar seguro actual.",
                            "Incorrecto: SHA-256 tiene 64 caracteres hexadecimales (más largo que los 32 de MD5).",
                            "Incorrecto: Es un algoritmo de hash independiente de Wi-Fi."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué información acompaña siempre al hash en un registro de cadena de custodia?",
                        options = listOf(
                            "Fecha/hora, nombre del archivo, fuente de origen y responsable que lo recolectó",
                            "Únicamente la contraseña del administrador",
                            "El color del cable Ethernet"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Permite reconstruir quién, cuándo y de dónde se obtuvo la evidencia.",
                            "Incorrecto: Jamás se deben publicar contraseñas en bitácoras.",
                            "Incorrecto: Dato irrelevante."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si tras limpiar metadatos EXIF de una copia calculas su SHA-256, ¿será igual al del archivo original con EXIF?",
                        options = listOf(
                            "No, cambiar los bytes de metadatos produce un SHA-256 completamente diferente en el archivo limpio",
                            "Sí, porque los píxeles siguen iguales",
                            "Solo si lo guardas en PNG"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: SHA-256 procesa todo el archivo completo (cabeceras + píxeles); por eso se conserva el original + su hash y el limpio + su propio hash.",
                            "Incorrecto: El efecto avalancha cambia el hash ante cualquier byte suprimido.",
                            "Incorrecto: Aplica a cualquier formato binario."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo documentarías paso a paso la cadena de custodia de un archivo de evidencia en una investigación."
            )
        )
    )

    private fun module8BlueTeam(): CourseModule = CourseModule(
        id = "mod8",
        number = 8,
        title = "Automatización Blue Team con Python",
        subtitle = "Parsing de logs, detección de fuerza bruta, hashes SHA-256, IOCs y respuesta",
        category = ModuleCategory.BLUE_TEAM,
        lessons = listOf(
            CourseLesson(
                id = "m8_l1",
                moduleId = "mod8",
                order = 1,
                title = "1. Parsing de Logs Estructurados y Extracción de Campos",
                durationMinutes = 12,
                analogy = "Un archivo de registros en bruto es un diario gigante escrito en renglones largos. El parser de Python recorta cada renglón en columnas limpias (Hora, IP, Usuario, Estado) para poder consultarlas como una base de datos.",
                explanation = "Los equipos **Blue Team** (defensa y monitoreo) procesan logs de firewalls, servidores HTTP y routers (`auth.log`). Cada línea suele usar delimitadores como `|`, espacios o comas. En Python, dividir líneas con `.split('|')`, limpiar espacios con comprensión de listas `[p.strip() for p in partes]` y validar la longitud mínima permite extraer datos limpios listos para correlación.",
                diagram = """
                Log crudo: "10:02:11 | 192.168.1.88 | admin | FAIL"
                               |  [p.strip() for p in linea.split("|")]
                               v
                Campos:    hora="10:02:11", ip="192.168.1.88", user="admin", estado="FAIL"
                """.trimIndent(),
                keyTerms = listOf(
                    "Blue Team" to "Equipo defensivo encargado de monitoreo, detección de intrusiones y respuesta.",
                    "Log Parsing" to "Transformar líneas de texto plano en campos estructurados analizables.",
                    "Normalización" to "Unificar formatos y eliminar espacios para correlacionar múltiples fuentes."
                ),
                codeOrCommandExample = """
                linea = "10:02:11 | 192.168.1.88 | admin | FAIL"
                hora, ip, usuario, estado = [p.strip() for p in linea.split("|")]
                print("Evento:", hora, "| IP:", ip, "| Usuario:", usuario, "| Estado:", estado)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "linea.split(\"|\")" to "Divide la cadena en 4 partes donde aparece cada barra vertical.",
                    "[p.strip() for p in ...]" to "Quita los espacios sobrantes alrededor de cada columna.",
                    "hora, ip, usuario, estado = ..." to "Desempaqueta las 4 columnas directamente en variables legibles."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Detección de cuenta objetivo tras normalizar logs dispersos",
                    incidentScenario = "Los registros llegaban con distintos espaciados y mayúsculas entre servicios HTTP y SSH.",
                    impact = "Antes de normalizar, las búsquedas manuales pasaban por alto intentos contra el usuario `root`.",
                    defenseSteps = listOf(
                        "1. Escribe un parser limpio que separe y normalice cada columna de tus logs.",
                        "2. Extrae siempre Marca Temporal, IP Origen, Usuario y Resultado.",
                        "3. Cuenta eventos por IP y Usuario para descubrir anomalías."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Parsea todas las líneas del log y lista únicamente los eventos FAIL con su usuario
logs = [
    "10:01:02 | 192.168.1.10 | estudiante | OK",
    "10:02:11 | 192.168.1.88 | admin      | FAIL",
    "10:02:13 | 192.168.1.88 | root       | FAIL",
    "10:04:00 | 192.168.1.15 | ana        | OK"
]

for linea in logs:
    hora, ip, usuario, estado = [p.strip() for p in linea.split("|")]
    if estado == "FAIL":
        print("[FALLO]", hora, ip, "usuario:", usuario)
""",
                    objective = "Ejecuta el parser de logs en Python y extrae los eventos FAIL limpios mostrando IP y usuario atacado.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[FALLO] 10:02:11 192.168.1.88 usuario: admin", "usuario: root"),
                        requiredInputFragment = "split(\"|\")",
                        successMessage = "¡Parser funcionando! Extrajiste los campos exactos de los intentos fallidos."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál es el objetivo principal de normalizar y parsear logs en un equipo Blue Team?",
                        options = listOf(
                            "Convertir texto crudo heterogéneo en campos estructurados (IP, usuario, estado) para automatizar alertas",
                            "Ocultar errores del firewall",
                            "Cambiar la contraseña del Wi-Fi"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Solo con datos estructurados un script o SIEM puede correlacionar ataques en milisegundos.",
                            "Incorrecto: Busca visibilidad, no ocultar errores.",
                            "Incorrecto: No modifica el router."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En `hora, ip, user, estado = [p.strip() for p in linea.split('|')]`, ¿qué ocurre si una línea tiene solo 3 campos en vez de 4?",
                        options = listOf(
                            "Lanza `ValueError` al desempaquetar (por eso en producción validamos `len(partes) == 4` o usamos `try/except`)",
                            "Rellena el cuarto campo con una IP aleatoria",
                            "Borra el archivo"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El desempaquetado exige que la cantidad de elementos coincida con las variables.",
                            "Incorrecto: Python nunca inventa datos aleatorios.",
                            "Incorrecto: No borra archivos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué hace `[p.strip() for p in lista]` sobre `' root       '`?",
                        options = listOf(
                            "Devuelve `'root'` sin espacios al inicio ni al final",
                            "Convierte `'root'` a mayúsculas",
                            "Borra la letra 'r'"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `.strip()` limpia espacios sobrantes facilitando comparaciones exactas.",
                            "Incorrecto: Para mayúsculas es `.upper()`.",
                            "Incorrecto: Solo quita espacios en blanco en extremos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué cuatro datos mínimos requiere casi toda correlación de seguridad en un log de autenticación?",
                        options = listOf(
                            "Fecha/hora, IP origen, usuario objetivo y resultado (OK/FAIL)",
                            "Color del tema, fuente, tamaño de pantalla y batería",
                            "Solo el nombre del archivo"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Responden cuándo, desde dónde, contra quién y si tuvo éxito.",
                            "Incorrecto: Datos irrelevantes para detectar intrusión.",
                            "Incorrecto: Insuficiente para investigar un ataque."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué rol cumple el Blue Team dentro de la ciberseguridad?",
                        options = listOf(
                            "Defender infraestructura, monitorear alertas, investigar logs y endurecer sistemas",
                            "Vender contraseñas filtradas",
                            "Desactivar las actualizaciones del sistema"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Blue Team representa la defensa continua y respuesta a incidentes.",
                            "Incorrecto: Eso es actividad criminal.",
                            "Incorrecto: Las actualizaciones son pilar defensivo."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo funciona el desempaquetado de listas en Python y por qué conviene validar `len(partes)` al leer logs reales."
            ),
            CourseLesson(
                id = "m8_l2",
                moduleId = "mod8",
                order = 2,
                title = "2. Detector Automático de Fuerza Bruta y Umbrales de Alerta",
                durationMinutes = 13,
                analogy = "Equivocarse una vez al teclear tu clave es humano; equivocarse 15 veces en 30 segundos contra `admin` y `root` es una máquina intentando entrar.",
                explanation = "Para distinguir errores humanos cotidianos de ataques reales, los analizadores Blue Team acumulan contadores por IP origen dentro de diccionarios y aplican **umbrales (Thresholds)**. Usando `conteo[ip] = conteo.get(ip, 0) + 1`, cuando una IP alcanza o supera el umbral (ej. >= 3 fallos en ventana corta), emitimos una alerta `[ALERTA FUERZA BRUTA]` y podemos generar automáticamente la regla de bloqueo recomendada.",
                diagram = """
                Flujo Eventos -> [Filtro estado == "FAIL"] -> [Diccionario conteo[ip] += 1]
                                                                    |
                                                   ¿conteo[ip] >= 3?
                                                    ├── SÍ -> [ALERTA CRÍTICA + BLOQUEO]
                                                    └── NO -> [REGISTRAR / VIGILAR]
                """.trimIndent(),
                keyTerms = listOf(
                    "Umbral (Threshold)" to "Cantidad límite de eventos que separa un error normal de una alerta de ataque.",
                    "Falso Positivo" to "Alerta disparada por actividad legítima (ej. umbral demasiado estricto de 1 fallo).",
                    "Password Spraying" to "Probar una sola contraseña común contra muchas cuentas para evadir bloqueos por cuenta."
                ),
                codeOrCommandExample = """
                # Detector Blue Team completo de fuerza bruta por IP
                logs = ["192.168.1.88|FAIL", "192.168.1.88|FAIL", "192.168.1.88|FAIL", "192.168.1.10|FAIL"]
                fallos = {}
                for l in logs:
                    ip, estado = l.split("|")
                    if estado == "FAIL":
                        fallos[ip] = fallos.get(ip, 0) + 1
                for ip, total in fallos.items():
                    if total >= 3:
                        print("[ALERTA BLOQUEAR]", ip, total, "fallos")
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "fallos = {}" to "Inicializa el diccionario acumulador vacío.",
                    "fallos[ip] = fallos.get(ip, 0) + 1" to "Incrementa en 1 el contador de fallos de esa IP sin fallar la primera vez.",
                    "if total >= 3:" to "Aplica el umbral de 3 intentos para diferenciar un error puntual de fuerza bruta."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Detección de ataque automatizado antes de comprometer cuenta secundaria",
                    incidentScenario = "Un equipo interno comprometido realizó 40 intentos de login en 1 minuto contra distintas cuentas del panel local.",
                    impact = "Al aplicar un detector de umbral >= 3 por IP en Python, la alerta saltó al tercer intento en menos de 6 segundos.",
                    defenseSteps = listOf(
                        "1. Define umbrales razonables (ej. >= 3-5 fallos por IP) para evitar falsos positivos molestos.",
                        "2. Monitorea tanto múltiples fallos en una cuenta como muchos fallos desde una misma IP (Password Spraying).",
                        "3. Integra la salida del detector con bloqueo en el router o firewall."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Ejecuta el analizador de logs Blue Team y detecta qué IP supera el umbral >= 3 fallos
logs_acceso = [
    "10:01:02 | 192.168.1.10 | admin | OK",
    "10:02:11 | 192.168.1.88 | admin | FAIL",
    "10:02:13 | 192.168.1.88 | root  | FAIL",
    "10:02:15 | 192.168.1.88 | admin | FAIL",
    "10:02:17 | 192.168.1.88 | guest | FAIL",
    "10:04:00 | 192.168.1.15 | ana   | FAIL"
]

fallos_por_ip = {}
for linea in logs_acceso:
    _, ip, _, estado = [p.strip() for p in linea.split("|")]
    if estado == "FAIL":
        fallos_por_ip[ip] = fallos_por_ip.get(ip, 0) + 1

for ip, total in fallos_por_ip.items():
    etiqueta = "[ALERTA FUERZA BRUTA]" if total >= 3 else "[VIGILAR]"
    print(etiqueta, ip, "->", total, "fallos")
""",
                    objective = "Ejecuta el script Blue Team en Python y comprueba que marque `[ALERTA FUERZA BRUTA]` para `192.168.1.88` (4 fallos) y `[VIGILAR]` para `.15` (1 fallo).",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[ALERTA FUERZA BRUTA] 192.168.1.88 -> 4", "[VIGILAR] 192.168.1.15 -> 1"),
                        requiredInputFragment = "fallos_por_ip.get",
                        successMessage = "¡Intrusión detectada! Tu motor de correlación distinguió fuerza bruta real de un error aislado."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué no solemos bloquear una IP inmediatamente al primer intento fallido (`total >= 1`)?",
                        options = listOf(
                            "Para evitar falsos positivos cuando un usuario legítimo se equivoca una vez al escribir su clave",
                            "Porque Python no sabe comparar `>= 1`",
                            "Porque un fallo nunca es error"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Bloquear al primer fallo afectaría la usabilidad de usuarios reales.",
                            "Incorrecto: Es una decisión de diseño de seguridad, no limitación del lenguaje.",
                            "Incorrecto: Equivocarse al escribir es común."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿En qué consiste un ataque de **Password Spraying**?",
                        options = listOf(
                            "Probar una o dos claves comunes contra muchos usuarios diferentes para no disparar bloqueos por cuenta individual",
                            "Limpiar los puertos con aire comprimido",
                            "Usar WPA3"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Por eso conviene contar también fallos totales agrupados por **IP origen** y no solo por usuario.",
                            "Incorrecto: Es una técnica de ataque lógico sobre cuentas.",
                            "Incorrecto: No guarda relación con WPA3."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué hace el guion bajo `_` en `_, ip, _, estado = ...` en Python?",
                        options = listOf(
                            "Convención estándar para indicar que esas columnas (hora y usuario) se descartan porque no se usarán aquí",
                            "Cifra la variable `ip`",
                            "Detiene el bucle `for`"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `_` funciona como marcador visual limpio para variables ignoradas.",
                            "Incorrecto: No realiza cifrado.",
                            "Incorrecto: No detiene ciclos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `192.168.1.88` tiene 4 líneas `FAIL` y 1 línea `OK` al final, ¿qué acaba de suceder probablemente?",
                        options = listOf(
                            "Un atacante logró adivinar finalmente la contraseña tras varios intentos fallidos (¡Alerta crítica!)",
                            "Todo es normal y seguro",
                            "El servidor DNS se apagó"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Ráfagas `FAIL` seguidas de `OK` desde la misma IP son señal de compromiso exitoso urgente.",
                            "Incorrecto: Requiere respuesta inmediata y rotación de credenciales.",
                            "Incorrecto: No guarda relación con DNS."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuál acción sigue tras confirmar `[ALERTA FUERZA BRUTA] 192.168.1.88`?",
                        options = listOf(
                            "Bloquear esa IP en el router/firewall, revisar si logró entrar (`OK`) y fortalecer contraseñas",
                            "Desactivar el registro de logs",
                            "Compartir la IP pública en un foro sin hacer cambios"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Contención + verificación de impacto + remediación.",
                            "Incorrecto: Apagar logs te dejaría ciego ante futuros ataques.",
                            "Incorrecto: No remedia el problema en tu red."
                        )
                    )
                ),
                mentorPrompt = "Explícame cómo detectar un ataque de Password Spraying en Python agrupando por IP en vez de por nombre de usuario."
            ),
            CourseLesson(
                id = "m8_l3",
                moduleId = "mod8",
                order = 3,
                title = "3. Monitor de Integridad (FIM) con SHA-256 en Python",
                durationMinutes = 13,
                analogy = "Un Monitor de Integridad (FIM) toma las huellas digitales SHA-256 de los archivos vitales del sistema cuando está sano y las vuelve a revisar periódicamente: si alguien altera aunque sea una línea del firewall, la huella cambia por completo.",
                explanation = "El algoritmo **SHA-256** genera una huella irreversible de 256 bits (64 caracteres hexadecimales). Gracias al **Efecto Avalancha**, cambiar una sola letra en un archivo de 10 megabytes altera aproximadamente el 50% de los bits del hash resultante. Un sistema FIM (File Integrity Monitoring) compara una línea base oficial de hashes (`baseline`) contra el estado actual para detectar manipulación de configuraciones (`config_router.cfg`) o malware.",
                diagram = """
                Baseline Oficial:
                  "firewall=ON;wps=OFF"  --SHA-256--> a8f3c1...92b0 (Guardado seguro)

                Chequeo Actual:
                  "firewall=OFF;wps=ON"  --SHA-256--> 7d110e...4a19 != a8f3c1...92b0
                                                           └──> [¡ARCHIVO ALTERADO!]
                """.trimIndent(),
                keyTerms = listOf(
                    "FIM (File Integrity Monitoring)" to "Vigilancia automatizada de cambios no autorizados en archivos clave.",
                    "Efecto Avalancha" to "Propiedad criptográfica por la cual un cambio mínimo altera totalmente el hash.",
                    "Baseline (Línea Base)" to "Tabla de referencia con los hashes SHA-256 conocidos y confiables."
                ),
                codeOrCommandExample = """
                import hashlib
                baseline = hashlib.sha256("firewall=ON;wpa3=ON".encode()).hexdigest()
                actual = hashlib.sha256("firewall=OFF;wpa3=ON".encode()).hexdigest()
                print("¿Íntegro?:", baseline == actual)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "import hashlib" to "Carga el módulo estándar de resúmenes criptográficos.",
                    ".encode()" to "Convierte el string a secuencia de bytes UTF-8 requerida por SHA-256.",
                    ".hexdigest()" to "Devuelve la representación hexadecimal legible de 64 caracteres.",
                    "baseline == actual" to "Compara ambas huellas para detectar cualquier modificación."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Detección de backdoor en archivo de configuración gracias a FIM",
                    incidentScenario = "Un atacante modificó una sola línea en el archivo de configuración de un servidor para habilitar un usuario oculto.",
                    impact = "Aunque el tamaño del archivo apenas varió unos bytes, el monitor FIM detectó la diferencia SHA-256 en minutos.",
                    defenseSteps = listOf(
                        "1. Calcula y resguarda la línea base SHA-256 de tus configuraciones limpias.",
                        "2. Ejecuta verificaciones periódicas comparando contra la línea base.",
                        "3. Ante cualquier alerta `[ALTERADO]`, compara el contenido y restaura la copia segura."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Ejecuta el monitor FIM SHA-256 y detecta qué archivo de configuración fue manipulado
import hashlib

config_oficial = "firewall=ON;encryption=WPA3_SAE;wps=OFF"
hash_baseline = hashlib.sha256(config_oficial.encode()).hexdigest()

archivos = {
    "router_ok.cfg": "firewall=ON;encryption=WPA3_SAE;wps=OFF",
    "router_hacked.cfg": "firewall=OFF;encryption=WEP;wps=ON"
}

for nombre, contenido in archivos.items():
    huella = hashlib.sha256(contenido.encode()).hexdigest()
    if huella == hash_baseline:
        print("[ÍNTEGRO]", nombre)
    else:
        print("[ALTERADO]", nombre, "-> Hash distinto!")
""",
                    objective = "Ejecuta el monitor FIM en Python con `hashlib.sha256` y verifica que detecte `[ALTERADO]` en `router_hacked.cfg`.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[ÍNTEGRO] router_ok.cfg", "[ALTERADO] router_hacked.cfg"),
                        requiredInputFragment = "hashlib.sha256",
                        successMessage = "¡Integridad verificada! Implementaste un monitor FIM funcional con SHA-256."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Por qué `hashlib.sha256(texto.encode())` requiere llamar a `.encode()`?",
                        options = listOf(
                            "Porque las funciones hash procesan secuencias binarias de bytes, no cadenas Unicode directamente",
                            "Porque cifra la clave del Wi-Fi",
                            "Porque borra los espacios"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: `.encode()` convierte el `str` en `bytes` UTF-8.",
                            "Incorrecto: No cifra Wi-Fi.",
                            "Incorrecto: Conserva exactamente todos los espacios en bytes."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si cambias un único espacio al final de un archivo de configuración, ¿cuánto cambia su SHA-256?",
                        options = listOf(
                            "Cambia por completo de forma impredecible (efecto avalancha)",
                            "Cambia únicamente el primer dígito",
                            "No cambia si el cambio es menor a 5 bytes"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Incluso 1 solo bit distinto altera radicalmente toda la cadena de 64 caracteres.",
                            "Incorrecto: Cambia en toda la longitud del digest.",
                            "Incorrecto: Incluso 1 bit modifica todo el hash."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Puede revertirse un hash SHA-256 para recuperar el archivo original completo?",
                        options = listOf(
                            "No, SHA-256 es una función unidireccional sin pérdida reversible (no es cifrado)",
                            "Sí, llamando a `.decode_sha256()`",
                            "Sí, multiplicando por 256"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Un hash comprime datos arbitrarios a 256 bits fijos destruyendo la reversibilidad.",
                            "Incorrecto: No existe función inversa.",
                            "Incorrecto: No es reversible aritméticamente."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Dónde conviene guardar la 'Línea Base' (Baseline) de hashes oficiales de un router o servidor?",
                        options = listOf(
                            "En un lugar separado de solo lectura o fuera del equipo vigilado para que un intruso no pueda actualizar el hash falso",
                            "En el mismo archivo manipulado",
                            "En un cartel público en redes"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Si el atacante puede editar el archivo baseline, anularía las alertas FIM.",
                            "Incorrecto: Si está en el mismo sitio comprometido, perdería validez.",
                            "Incorrecto: No debe exponerse configuración interna."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Cuántos caracteres hexadecimales devuelve `hashlib.sha256(...).hexdigest()`?",
                        options = listOf("64 caracteres (256 bits / 4 bits por carácter hex)", "16 caracteres", "8 caracteres"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Cada dígito hexadecimal representa 4 bits; 256 / 4 = 64 caracteres.",
                            "Incorrecto: 16 caracteres serían solo 64 bits.",
                            "Incorrecto: 8 caracteres serían 32 bits."
                        )
                    )
                ),
                mentorPrompt = "Explícame con una analogía por qué el efecto avalancha de SHA-256 lo hace perfecto para verificar integridad de configuraciones."
            ),
            CourseLesson(
                id = "m8_l4",
                moduleId = "mod8",
                order = 4,
                title = "4. Correlación de Indicadores de Compromiso (IOCs) con Python",
                durationMinutes = 12,
                analogy = "Un agente de seguridad no memoriza una sola pista: revisa una lista de sospechosos conocidos (IPs atacantes, puertos prohibidos, dominios phishing) contra todo lo que entra y sale de la red.",
                explanation = "En operaciones Blue Team llamamos **IOC (Indicadores de Compromiso)** a artefactos técnicos asociados a actividad maliciosa: IPs de botnets, hashes de malware conocidos, puertos anómalos (`4444`) o dominios falsos (`banc0-seguro-alerta.com`). Un script de Threat Hunting cruza automáticamente eventos locales (conexiones activas, URLs en logs, hashes) contra un conjunto de IOCs para disparar alertas inmediatas.",
                diagram = """
                Telemetría Local (IPs + Dominios + Puertos)
                                 |
                    Cruce O(1) contra Feed IOCs conocidos
                                 |
                    ¿Coincidencia? -> [INCIDENTE CONFIRMADO + PRIORIDAD ALTA]
                """.trimIndent(),
                keyTerms = listOf(
                    "IOC (Indicador de Compromiso)" to "Evidencia técnica medible (IP, hash, dominio, puerto) de intrusión.",
                    "Threat Hunting" to "Búsqueda proactiva de amenazas dentro de tus registros sin esperar alarmas.",
                    "Enriquecimiento" to "Cruzar eventos propios con listas de inteligencia de amenazas."
                ),
                codeOrCommandExample = """
                iocs_dominios = {"banc0-seguro-alerta.com", "router-actualizacion-192.xyz"}
                iocs_puertos = {23, 4444}
                trafico = [("192.168.1.88", "router-actualizacion-192.xyz", 4444)]
                for ip, dom, p in trafico:
                    if dom in iocs_dominios or p in iocs_puertos:
                        print("[IOC MATCH]", ip, dom, p)
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "iocs_dominios / iocs_puertos" to "Sets con indicadores conocidos de fraude o acceso no autorizado.",
                    "trafico = [...]" to "Lista de tuplas representando conexiones observadas en casa.",
                    "if dom in iocs_dominios or p in iocs_puertos:" to "Correlaciona simultáneamente dominio y puerto contra los IOCs."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Detección instantánea de dispositivo IoT conectándose a servidor malicioso",
                    incidentScenario = "Una cámara barata intentaba contactar un dominio externo catalogado por inteligencia de amenazas a través de un puerto atípico.",
                    impact = "Al cruzar los registros DNS con el listado de IOCs, el administrador descubrió el compromiso antes de que exfiltrara video.",
                    defenseSteps = listOf(
                        "1. Mantén listas actualizadas (sets) de dominios maliciosos y puertos prohibidos.",
                        "2. Corre scripts periódicos de correlación sobre tus logs de DNS y conexiones.",
                        "3. Aísla o desconecta de inmediato cualquier equipo que dispare coincidencia IOC."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Cruza la telemetría de CasaLab_WiFi contra los conjuntos de IOCs
iocs_ips = {"192.168.1.88"}
iocs_dominios = {"banc0-seguro-alerta.com", "router-actualizacion-192.xyz"}
iocs_puertos = {23, 4444}

eventos = [
    ("192.168.1.10", "cyberlab.edu", 443),
    ("192.168.1.45", "camara.local", 23),
    ("192.168.1.88", "router-actualizacion-192.xyz", 4444)
]

for ip, dom, puerto in eventos:
    motivos = []
    if ip in iocs_ips: motivos.append("IP")
    if dom in iocs_dominios: motivos.append("DOMINIO")
    if puerto in iocs_puertos: motivos.append("PUERTO")
    if motivos:
        print("[ALERTA IOC]", ip, dom, puerto, "-> Motivos:", motivos)
""",
                    objective = "Ejecuta el correlador de IOCs en Python y verifica que detecte las alertas sobre la cámara (puerto 23) y el intruso .88 (IP, DOMINIO y PUERTO).",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("[ALERTA IOC] 192.168.1.45", "[ALERTA IOC] 192.168.1.88", "DOMINIO"),
                        requiredInputFragment = "iocs_dominios",
                        successMessage = "¡Correlación completada! Cruzaste múltiples dimensiones de IOCs automáticamente."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Cuál de los siguientes elementos es un Indicador de Compromiso (IOC) de tipo archivo?",
                        options = listOf(
                            "El hash SHA-256 único de un binario malicioso conocido",
                            "El idioma español del teclado",
                            "La marca de la pantalla"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Hashes, IPs, URLs/dominios y puertos inusuales son categorías clásicas de IOC.",
                            "Incorrecto: No es un indicador de intrusión.",
                            "Incorrecto: Hardware de visualización irrelevante."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué ventaja aporta correlacionar varios tipos de IOC juntos (IP + Dominio + Puerto) en un evento?",
                        options = listOf(
                            "Aumenta la confianza de la alerta cuando coinciden múltiples motivos y ayuda a priorizar incidentes críticos",
                            "Borra el historial de Python",
                            "Convierte TCP en UDP"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Un evento que dispara IP, dominio y puerto sospechoso simultáneamente tiene máxima prioridad de respuesta.",
                            "Incorrecto: No borra datos.",
                            "Incorrecto: No altera protocolos de transporte."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿En qué se diferencia el Threat Hunting reactivo del proactivo?",
                        options = listOf(
                            "El proactivo busca activamente pistas ocultas (IOCs) en logs antes de que suene una alerta automática",
                            "El proactivo apaga el servidor",
                            "No existe diferencia"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: El Threat Hunting asume que podría haber actividad sigilosa sin detectar y la busca activamente.",
                            "Incorrecto: Busca detectar amenazas manteniendo el servicio.",
                            "Incorrecto: Tienen enfoques distintos."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué guardamos `iocs_dominios` como un `set()` (`{...}`) en Python?",
                        options = listOf(
                            "Porque comprobar `if dom in iocs_dominios:` en un set es instantáneo aunque tengas miles de dominios maliciosos",
                            "Porque `set()` traduce los dominios al inglés",
                            "Porque una lista no acepta strings"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: La búsqueda O(1) de un `set` es ideal para feeds grandes de inteligencia de amenazas.",
                            "Incorrecto: No realiza traducciones.",
                            "Incorrecto: Las listas sí aceptan strings, pero buscan de forma lineal más lenta."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Si `192.168.1.10` visita `cyberlab.edu` por puerto `443`, ¿por qué el script NO imprime alerta?",
                        options = listOf(
                            "Porque la lista `motivos` queda vacía (`if motivos:` evalúa a False) al no coincidir ningún IOC",
                            "Porque 443 es un número impar",
                            "Porque el bucle se rompió"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: En Python una lista vacía `[]` es falsy, evitando ruido de alertas sobre tráfico legítimo.",
                            "Incorrecto: Además 443 es HTTPS estándar.",
                            "Incorrecto: El bucle continúa evaluando el resto de eventos."
                        )
                    )
                ),
                mentorPrompt = "Explícame la Pirámide del Dolor de los IOCs: por qué bloquear solo una IP es fácil de evadir para un atacante frente a detectar su comportamiento."
            ),
            CourseLesson(
                id = "m8_l5",
                moduleId = "mod8",
                order = 5,
                title = "5. Playbook Automatizado de Respuesta y Reporte Ejecutivo",
                durationMinutes = 13,
                analogy = "Un Playbook SOAR es el libro de jugadas de un equipo de emergencias: en cuanto el detector detecta humo (fuerza bruta + archivo alterado), genera al instante las órdenes exactas de contención y el resumen claro para el dueño de la red.",
                explanation = "El paso final en automatización Blue Team es unir detección, verificación de integridad y generación de acciones defensivas en un **Playbook** reproducible. Un buen script defensivo no se limita a imprimir errores técnicos dispersos: consolida severidad (`CRÍTICA`, `ALTA`), recomienda comandos concretos de mitigación (bloqueo en firewall, rotación de clave, aislamiento IoT) y emite un reporte estructurado listo para actuar.",
                diagram = """
                [1. Logs] --------\
                [2. FIM SHA-256] ---> [Motor Playbook Python] ---> [Acciones: Bloquear + Rotar]
                [3. Config Router]--/                                    + [Reporte Ejecutivo]
                """.trimIndent(),
                keyTerms = listOf(
                    "Playbook (SOAR)" to "Guía codificada y repetible de pasos de análisis y respuesta ante un incidente.",
                    "Severidad" to "Clasificación del riesgo (Crítico/Alto/Medio) para atender primero lo más urgente.",
                    "Mitigación Accionable" to "Instrucción concreta que cierra el problema en vez de solo describirlo."
                ),
                codeOrCommandExample = """
                # Playbook compacto Blue Team: correlaciona hallazgos y genera acciones
                hallazgos = [("CRÍTICO", "Fuerza bruta 192.168.1.88"), ("ALTO", "Puerto 8080 WAN abierto")]
                for sev, desc in hallazgos:
                    print(f"[{sev}] {desc}")
                """.trimIndent(),
                lineByLineBreakdown = listOf(
                    "hallazgos = [...]" to "Lista de tuplas `(severidad, descripción)` recopiladas en la auditoría.",
                    "for sev, desc in hallazgos:" to "Itera sobre cada incidente ordenando acciones defensivas.",
                    "print(...)" to "Genera la salida estructurada del reporte."
                ),
                caseStudy = RealWorldCaseStudy(
                    title = "Reducción del tiempo de respuesta de horas a segundos mediante Playbook",
                    incidentScenario = "Tras automatizar en un único script el análisis de `auth.log`, verificación de hashes y estado del router, el diagnóstico completo tomó menos de 1 segundo.",
                    impact = "El administrador aplicó exactamente las 3 medidas correctivas en el Lab Módem sin olvidar ningún punto.",
                    defenseSteps = listOf(
                        "1. Integra parsing de logs + hashes SHA-256 + checklist de configuración en un flujo ordenado.",
                        "2. Verifica siempre que cada alerta genere una acción defensiva clara.",
                        "3. Ya estás listo para resolver los Casos Prácticos Forenses y presentar el Examen Final de CyberLab AI."
                    )
                ),
                practice = LessonPractice(
                    label = "Ir al Laboratorio de esta Clase",
                    targetTab = PracticeTarget.PYTHON,
                    payload = """# Objetivo: Ejecuta el Playbook Blue Team integral y genera el plan de mitigación
import hashlib

config_actual = "firewall=OFF;wan=OPEN"
hash_sano = hashlib.sha256("firewall=ON;wan=CLOSED".encode()).hexdigest()
integridad_ok = hashlib.sha256(config_actual.encode()).hexdigest() == hash_sano

fallos_intruso = 4
acciones = []
if not integridad_ok:
    acciones.append("[ALTO] Restaurar firewall=ON y cerrar WAN 8080")
if fallos_intruso >= 3:
    acciones.append("[CRÍTICO] Bloquear IP 192.168.1.88 en el módem")

print("=== PLAYBOOK BLUE TEAM CYBERLAB ===")
print("Total acciones urgentes:", len(acciones))
for a in acciones:
    print(" ->", a)
""",
                    objective = "Ejecuta el Playbook integral Blue Team en Python y confirma la generación de las 2 acciones urgentes de mitigación.",
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf("Total acciones urgentes: 2", "[CRÍTICO] Bloquear IP 192.168.1.88"),
                        requiredInputFragment = "acciones",
                        successMessage = "¡Bootcamp Técnico Dominado! Has completado tu Playbook defensivo Blue Team."
                    )
                ),
                quizzes = listOf(
                    LessonQuizQuestion(
                        question = "¿Qué beneficio principal ofrece codificar un Playbook Blue Team frente a revisar todo manualmente?",
                        options = listOf(
                            "Garantiza rapidez, cero olvidos bajo presión y resultados repetibles ante incidentes",
                            "Elimina la necesidad de actualizar el sistema operativo",
                            "Permite abrir el puerto Telnet con seguridad"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Durante un incidente real el estrés provoca errores humanos; un playbook automatizado asegura método.",
                            "Incorrecto: Los parches siguen siendo obligatorios.",
                            "Incorrecto: Telnet continúa siendo inseguro."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Por qué un reporte Blue Team clasifica las alertas por severidad (`CRÍTICO`, `ALTO`, `MEDIO`)?",
                        options = listOf(
                            "Para atender primero los riesgos con mayor probabilidad e impacto de compromiso activo",
                            "Para adornar la consola con más líneas",
                            "Porque Python no ordena texto sin corchetes"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Priorizar evita gastar tiempo en alertas menores mientras ocurre una intrusión crítica.",
                            "Incorrecto: Responde a gestión de riesgos.",
                            "Incorrecto: Es criterio operativo de ciberseguridad."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "En nuestro Playbook, si `integridad_ok` es `False` y `fallos_intruso` es `0`, ¿cuántas acciones agrega?",
                        options = listOf("1 acción ([ALTO])", "2 acciones", "0 acciones"),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Solo se cumple `if not integridad_ok:` añadiendo la acción de restauración de configuración.",
                            "Incorrecto: La condición `fallos_intruso >= 3` es falsa.",
                            "Incorrecto: Sí entra en la primera condición."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "¿Qué significa que una salida de reporte sea 'accionable'?",
                        options = listOf(
                            "Que indica exactamente qué comando o ajuste defensivo aplicar para resolver la alerta",
                            "Que solo dice 'Error 99' sin contexto",
                            "Que abre anuncios en pantalla"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Decir 'Bloquear 192.168.1.88 y cerrar WAN 8080' permite actuar sin ambigüedad.",
                            "Incorrecto: Los códigos crípticos sin guía retrasan la defensa.",
                            "Incorrecto: Nada que ver con publicidad."
                        )
                    ),
                    LessonQuizQuestion(
                        question = "Tras cerrar todo el plan de 8 módulos de CyberLab AI, ¿cuál es el siguiente paso ideal para demostrar tu dominio práctico?",
                        options = listOf(
                            "Resolver los 3 Casos Prácticos Forenses en el entorno integrado y presentar el Examen Práctico Final",
                            "Volver a configurar el módem con WEP y admin/admin",
                            "Desactivar el firewall SPI"
                        ),
                        correctIndex = 0,
                        optionExplanations = listOf(
                            "Correcto: Los Casos Forenses y el Examen Final validan todas tus habilidades juntas para obtener tu Diploma.",
                            "Incorrecto: Eso dejaría la red totalmente vulnerable.",
                            "Incorrecto: Nunca desactives el firewall sin motivo."
                        )
                    )
                ),
                mentorPrompt = "Ayúdame a repasar cómo se conectan los 8 módulos de CyberLab AI desde Redes e IP hasta la automatización Blue Team en Python."
            )
        )
    )
}
