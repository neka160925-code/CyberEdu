package com.example.data.curriculum

import com.example.model.CommandVariantGuide
import com.example.model.LessonDeepStudyContent
import com.example.model.OutputLineInterpretation

/**
 * Contenido técnico profundo para los 4 bloques de estudio del Módulo 10
 * (Configuración Segura Web y Buenas Prácticas OWASP - 4 lecciones: m10_l1..m10_l4).
 */
object DeepStudyModule10 {

    fun getEntries(): Map<String, LessonDeepStudyContent> = mapOf(
        "m10_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Un servidor web como Nginx o Apache asigna cada ruta URL solicitada a un directorio físico configurado en `root` (por ejemplo `/var/www/portal`). Si no existen reglas explícitas de denegación por patrón (`location`), el servidor sirve cualquier archivo presente dentro de esa carpeta pública, incluyendo archivos de configuración que comienzan con punto, respaldos temporales o carpetas sin archivo índice cuando `autoindex` está habilitado. Al recibir una petición HTTP `HEAD` (`curl -I`), el servidor devuelve el código de estado (`200 OK`, `403 Forbidden`, `404 Not Found`) y el tamaño del recurso sin transferir el cuerpo.",
            securityRiskOriginParagraph = "Dentro de OWASP A05 (Configuración Incorrecta de Seguridad), dejar archivos de configuración de entorno, copias de respaldo o paneles internos dentro de la raíz pública permite acceso no autorizado a parámetros internos del servicio. Ocultar un enlace del menú visual no constituye una medida de control, ya que el protocolo HTTP responde a cualquier ruta válida que no esté protegida mediante reglas de acceso en el servidor.",
            exchangeFlowSteps = listOf(
                "El equipo de QA/defensa solicita cabeceras HTTP con `curl -I` sobre rutas administrativas y archivos de configuración dentro del laboratorio `http://portal-auditoria.lab`.",
                "Antes del endurecimiento, el servidor responde `HTTP/1.1 200 OK` indicando que el recurso interno quedó accesible desde la raíz pública.",
                "El administrador edita `nginx_portal.conf` añadiendo `autoindex off;` y reglas explícitas `deny all; return 403;` para archivos ocultos y carpetas de respaldo.",
                "Al repetir la comprobación de verificación, el servidor responde `HTTP/1.1 403 Forbidden`, confirmando el cierre de la exposición."
            ),
            secureIndicator = "Los archivos de configuración residen fuera de la raíz pública, `autoindex off;` está activo y todas las rutas internas devuelven `403 Forbidden` o `404 Not Found`.",
            exposedIndicator = "Rutas internas como `/admin`, `/.env` o `/respaldo` devuelven `200 OK` o muestran listado automático de archivos en el navegador.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Comprobación rápida del código HTTP de una ruta",
                    command = "curl -I http://portal-auditoria.lab/.env",
                    purpose = "Envía una petición HEAD ligera para verificar si una ruta sensible responde `200 OK` (expuesta) o `403 Forbidden` (protegida)."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación de reglas en la configuración de Nginx",
                    command = "cat nginx_portal.conf && grep -nE 'autoindex|deny all' nginx_portal.conf",
                    purpose = "Inspecciona directamente el archivo de configuración del servidor web para comprobar que las directivas defensivas estén activas."
                )
            ),
            sampleTerminalOutput = """HTTP/1.1 403 Forbidden
Server: nginx
Content-Type: text/html
[OK] Acceso bloqueado por regla 'location ~ /\. { deny all; return 403; }'""",
            outputInterpretations = listOf(
                OutputLineInterpretation("HTTP/1.1 200 OK (estado inicial)", "Indica que el archivo interno es accesible y requiere bloqueo inmediato."),
                OutputLineInterpretation("HTTP/1.1 403 Forbidden (tras hardening)", "Confirma que Nginx rechazó la solicitud gracias a la regla `deny all;`."),
                OutputLineInterpretation("autoindex off", "Garantiza que las carpetas sin página índice no enumeren su contenido.")
            ),
            documentedAuditCase = "Revisión previa a puesta en producción en un portal institucional: al validar la configuración de despliegue se detectó una carpeta de copias temporales accesible en el directorio raíz de Nginx. Mover las copias fuera de `/var/www` y aplicar `deny all;` en archivos ocultos evitó cualquier exposición antes del lanzamiento.",
            hardeningConfigSnippet = """# Endurecimiento de rutas y archivos ocultos en nginx_portal.conf
autoindex off;
location ~ /\. {
    deny all;
    return 403;
}
location ^~ /respaldo {
    deny all;
    return 403;
}""",
            verificationCommand = "curl -I http://portal-auditoria.lab/.env && curl -I http://portal-auditoria.lab/respaldo",
            verificationExpectedResult = "Ambas rutas deben responder `HTTP/1.1 403 Forbidden` sin exponer cabeceras de archivo ni listado."
        ),

        "m10_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En aplicaciones web orientadas a perfiles y APIs REST, las solicitudes incluyen identificadores de recurso en la URL o ruta (por ejemplo `/perfil?user_id=102`) junto con una cookie o token de sesión que identifica al usuario autenticado. La arquitectura correcta separa dos comprobaciones independientes en el servidor: **Autenticación** (confirmar quién inició sesión) y **Autorización** (validar que la sesión activa sea la propietaria legítima del registro solicitado o cuente con un rol administrativo autorizado).",
            securityRiskOriginParagraph = "El Control de Acceso Roto (OWASP A01: Broken Access Control / IDOR) aparece cuando el backend lee el parámetro `user_id` recibido desde el cliente y consulta la base de datos directamente sin compararlo contra `session.user_id`. En consecuencia, un usuario autenticado con identificador `102` podría consultar información del perfil `101` simplemente cambiando el número en la barra de direcciones.",
            exchangeFlowSteps = listOf(
                "El usuario autenticado (`session.user_id = 102`, rol `estudiante`) solicita su ficha mediante `GET /perfil?user_id=102`.",
                "Un controlador sin validación de propiedad acepta `GET /perfil?user_id=101` y devuelve `200 OK` con datos pertenecientes a otra cuenta.",
                "Tras aplicar control de acceso en el servidor (`if requested_id != session.user_id and session.role != 'admin': return 403`), el backend compara siempre contra la sesión confiable.",
                "Al verificar nuevamente la consulta cruzada, el servidor rechaza la petición con `HTTP/1.1 403 Forbidden`."
            ),
            secureIndicator = "Cada endpoint verifica autorización en el servidor usando `session.user_id` y el rol autenticado; cualquier acceso a un ID ajeno devuelve `403 Forbidden`.",
            exposedIndicator = "El servidor confía en parámetros visibles del cliente (`?user_id=`, campos ocultos HTML o cabeceras modificables) y responde `200 OK` con registros de terceros.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de respuesta del endpoint de perfil propio",
                    command = "curl -i http://portal-auditoria.lab/perfil?user_id=102",
                    purpose = "Muestra cabeceras y contenido devuelto para la sesión legítima `102` como línea base de comparación."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación de control de acceso y política en configuración",
                    command = "cat portal_access.conf && curl -i http://portal-auditoria.lab/perfil?user_id=101",
                    purpose = "Comprueba si la regla `ENFORCE_OWNER_CHECK` está activa y verifica que solicitar otro perfil devuelva `403 Forbidden`."
                )
            ),
            sampleTerminalOutput = """HTTP/1.1 403 Forbidden
Content-Type: application/json
{"error":"Acceso denegado: solo puedes consultar tu propio perfil (session_id=102)"}""",
            outputInterpretations = listOf(
                OutputLineInterpretation("HTTP/1.1 200 OK sobre user_id ajeno (antes)", "Evidencia clara de fallo de autorización OWASP A01."),
                OutputLineInterpretation("HTTP/1.1 403 Forbidden (después)", "Demuestra que el servidor aplicó la verificación de propiedad sobre la sesión."),
                OutputLineInterpretation("Identificadores UUID v4", "Complemento recomendado para evitar secuencias numéricas predecibles junto con la validación en servidor.")
            ),
            documentedAuditCase = "Auditoría interna en plataforma de gestión escolar: la ruta de descarga de boletines usaba identificadores consecutivos sin comprobar si el estudiante autenticado correspondía al propietario del documento. Añadir la validación `registro.owner_id == session.user_id` y pruebas automatizadas de autorización resolvió el hallazgo.",
            hardeningConfigSnippet = """# Validación obligatoria de propiedad en backend (OWASP A01)
def obtener_perfil(session, requested_id: int):
    if requested_id != session.user_id and session.role != "admin":
        return Response(status=403, body="Acceso denegado")
    return db.find_user_by_id(requested_id)""",
            verificationCommand = "curl -i http://portal-auditoria.lab/perfil?user_id=101",
            verificationExpectedResult = "Debe responder `HTTP/1.1 403 Forbidden` mientras la solicitud propia `?user_id=102` sigue respondiendo `200 OK`."
        ),

        "m10_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Cuando un formulario web o buscador procesa texto introducido por el usuario, los datos atraviesan dos fronteras críticas: el almacenamiento en base de datos y el renderizado en el navegador HTML. Para proteger ambas capas se combinan tres controles estándar: validación de entrada por lista blanca (longitud máxima y caracteres esperados), **Consultas Parametrizadas (Prepared Statements)** que separan la estructura SQL de los datos del usuario, y **Codificación de Salida HTML (Output Encoding)** que convierte `<`, `>`, `&` y comillas en entidades inofensivas antes de pintar el documento.",
            securityRiskOriginParagraph = "Construir consultas concatenando texto libre o devolver el término buscado directamente en la plantilla HTML sin escapar expone el portal a errores de integridad de datos (OWASP A03) y a ejecución no deseada de etiquetas en el cliente. Además, mostrar mensajes técnicos del motor de base de datos en producción revela detalles internos innecesarios.",
            exchangeFlowSteps = listOf(
                "El usuario introduce texto con símbolos especiales (como comillas simples o signos `< >`) en el formulario de búsqueda `/buscar?q=...`.",
                "Antes del hardening, el backend concatena el parámetro y genera un error interno `500` con detalles de sintaxis de base de datos.",
                "Al activar el modo de consultas parametrizadas (`USE_PARAM_QUERIES=true`) y escape HTML en la respuesta, el motor trata toda la entrada como dato literal.",
                "La prueba de verificación devuelve `HTTP/1.1 200 OK` sin errores internos y con cualquier carácter especial correctamente codificado."
            ),
            secureIndicator = "100% de consultas parametrizadas (`?` / `:q`), escape automático de salida HTML, validación estricta de longitud y mensajes de error genéricos para el usuario.",
            exposedIndicator = "Respuestas `500` mostrando trazas SQL del motor, consultas armadas con `+` o plantillas que imprimen texto del usuario sin codificar.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Diagnóstico del manejo de caracteres especiales en el buscador",
                    command = "curl -i \"http://portal-auditoria.lab/buscar?q=audit'\"",
                    purpose = "Comprueba si el buscador maneja limpiamente una comilla simple (`200 OK`) o falla con un error interno de sintaxis (`500`)."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Revisión de configuración segura de consultas y validación",
                    command = "cat portal_queries.conf && grep -n 'PARAM' portal_queries.conf",
                    purpose = "Verifica que el motor de consultas parametrizadas y el escape de salida estén habilitados en el portal."
                )
            ),
            sampleTerminalOutput = """HTTP/1.1 200 OK
Content-Type: text/html; charset=utf-8
<p>Búsqueda segura procesada con Prepared Statement: audit&#x27;</p>
[OK] 0 errores SQL expuestos · Salida codificada correctamente""",
            outputInterpretations = listOf(
                OutputLineInterpretation("HTTP/1.1 200 OK", "El carácter especial fue tratado como texto normal sin alterar la consulta."),
                OutputLineInterpretation("audit&#x27;", "La comilla fue codificada en entidad HTML segura al mostrarse en pantalla."),
                OutputLineInterpretation("0 errores SQL expuestos", "Cumple la práctica defensiva de nunca filtrar trazas internas del motor de BD.")
            ),
            documentedAuditCase = "Revisión de calidad en catálogo en línea: un buscador de productos arrojaba error `500` cada vez que un cliente buscaba nombres con apóstrofo (como `O'Connor`). Migrar la consulta a Prepared Statements y habilitar auto-escape de plantillas resolvió el bug funcional y el riesgo de seguridad al mismo tiempo.",
            hardeningConfigSnippet = """# Consulta parametrizada + escape HTML en backend web
import html

def buscar(conn, q: str):
    q_limpia = q.strip()[:80]
    filas = conn.execute(
        "SELECT id, titulo FROM catalogo WHERE titulo LIKE ?",
        (f"%{q_limpia}%",)
    ).fetchall()
    return html.escape(q_limpia, quote=True), filas""",
            verificationCommand = "curl -i \"http://portal-auditoria.lab/buscar?q=audit'\"",
            verificationExpectedResult = "Debe responder `HTTP/1.1 200 OK` con salida codificada y sin ningún mensaje de error de base de datos."
        ),

        "m10_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En cada respuesta HTTP, el servidor comunica al navegador políticas de protección obligatorias mediante cabeceras dedicadas: `Strict-Transport-Security` (HSTS) impide regresar a HTTP sin cifrar; `Content-Security-Policy` (CSP) restringe desde qué orígenes pueden cargarse scripts y recursos; `X-Frame-Options: DENY` bloquea el incrustado en marcos externos; `X-Content-Type-Options: nosniff` evita la reinterpretación de tipos MIME; y los atributos `HttpOnly`, `Secure` y `SameSite=Strict` en `Set-Cookie` blindan el identificador de sesión frente a lectura desde scripts o envío en peticiones cruzadas.",
            securityRiskOriginParagraph = "Un portal con buena lógica de negocio queda parcialmente desprotegido del lado del cliente si omite las cabeceras de endurecimiento HTTP y los atributos de seguridad en cookies: el navegador carece de instrucciones para bloquear marcos ocultos, exigir HTTPS desde la primera conexión o proteger la sesión contra accesos desde JavaScript.",
            exchangeFlowSteps = listOf(
                "El auditor ejecuta `curl -v http://portal-auditoria.lab/login` para inspeccionar en detalle las cabeceras y cookies emitidas por el servidor.",
                "Antes del hardening, detecta que faltan `HSTS`, `CSP`, `X-Frame-Options`, `X-Content-Type-Options` y que `Set-Cookie` omite `HttpOnly; Secure; SameSite=Strict`.",
                "Activa la configuración endurecida en `portal_headers.conf` (o bloque `add_header` en Nginx) incluyendo todas las cabeceras recomendadas por OWASP.",
                "Vuelve a ejecutar `curl -v` confirmando la presencia completa de las cabeceras defensivas y de los tres atributos en la cookie de sesión."
            ),
            secureIndicator = "Respuesta incluye `HSTS`, `CSP`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff` y `Set-Cookie` con `HttpOnly; Secure; SameSite=Strict`.",
            exposedIndicator = "Cabeceras defensivas ausentes, `Set-Cookie` sin banderas de seguridad y cabecera `Server:` mostrando versión exacta del software.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección detallada de cabeceras y cookies en login",
                    command = "curl -v http://portal-auditoria.lab/login",
                    purpose = "Visualiza la conversación HTTP completa y verifica en bloque cada cabecera de seguridad y atributo de cookie."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría selectiva de cumplimiento de cabeceras OWASP",
                    command = "curl -sI http://portal-auditoria.lab/login | grep -iE 'Set-Cookie|Strict-Transport|Content-Security|X-Frame|X-Content-Type'",
                    purpose = "Filtra únicamente las líneas críticas de endurecimiento HTTP para verificar rápidamente la conformidad tras desplegar cambios."
                )
            ),
            sampleTerminalOutput = """< HTTP/1.1 200 OK
< Set-Cookie: session_id=aud_102; Path=/; HttpOnly; Secure; SameSite=Strict
< Strict-Transport-Security: max-age=31536000; includeSubDomains
< Content-Security-Policy: default-src 'self'; frame-ancestors 'none'
< X-Frame-Options: DENY
< X-Content-Type-Options: nosniff""",
            outputInterpretations = listOf(
                OutputLineInterpretation("HttpOnly; Secure; SameSite=Strict", "Protege la cookie de sesión contra lectura en JavaScript, tránsito sin TLS y envíos cruzados."),
                OutputLineInterpretation("Strict-Transport-Security: max-age=31536000", "Instruye al navegador a conectarse siempre mediante HTTPS cifrado."),
                OutputLineInterpretation("Content-Security-Policy + X-Frame-Options: DENY", "Restringe el origen de scripts permitidos e impide incrustar el portal en iframes externos.")
            ),
            documentedAuditCase = "Auditoría de seguridad periódica en portal financiero de prueba: aunque el acceso utilizaba TLS 1.3, las cabeceras HSTS, CSP y los atributos `HttpOnly`/`SameSite` no estaban configurados en el proxy inverso. Incorporar la plantilla estándar de cabeceras OWASP elevó la calificación de seguridad HTTP de calificación D a A+.",
            hardeningConfigSnippet = """# Plantilla de cabeceras endurecidas (portal_headers.conf / Nginx)
HARDENED_HEADERS=true
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
add_header Content-Security-Policy "default-src 'self'; script-src 'self'; frame-ancestors 'none';" always;
add_header X-Frame-Options "DENY" always;
add_header X-Content-Type-Options "nosniff" always;""",
            verificationCommand = "curl -v http://portal-auditoria.lab/login",
            verificationExpectedResult = "Muestra las 4 cabeceras de seguridad OWASP activas y la cookie `session_id` con `HttpOnly; Secure; SameSite=Strict`."
        )
    )
}
