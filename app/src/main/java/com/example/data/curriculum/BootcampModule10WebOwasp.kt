package com.example.data.curriculum

import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.LabValidationRule
import com.example.model.LessonPractice
import com.example.model.LessonQuizQuestion
import com.example.model.ModuleCategory
import com.example.model.PracticeTarget
import com.example.model.RealWorldCaseStudy

/**
 * Module 10: 🌐 Auditoría Web y OWASP Lab
 * 4 strictly defensive, practical web auditing lessons against the isolated virtual target
 * http://portal-auditoria.lab, designed for the 4-block didactic UI + 3-step chained console labs
 * + interactive simulated mini-browser.
 */
object BootcampModule10WebOwasp {

    fun getModule(): CourseModule = CourseModule(
        id = "mod10",
        number = 10,
        title = "🌐 Auditoría Web y OWASP Lab",
        subtitle = "Enumeración de rutas, control de acceso (IDOR), consultas seguras y cabeceras HTTP en portal-auditoria.lab",
        category = ModuleCategory.WEB_OWASP_AUDIT,
        lessons = listOf(
            lesson1RouteEnumeration(),
            lesson2BrokenAccessControlIdor(),
            lesson3FormValidationAndSafeQueries(),
            lesson4HttpHeadersAndSecureCookies()
        )
    )

    private fun lesson1RouteEnumeration(): CourseLesson = CourseLesson(
        id = "m10_l1",
        moduleId = "mod10",
        order = 1,
        title = "1. Enumeración de Rutas y Archivos Expuestos",
        durationMinutes = 11,
        analogy = "Dejar carpetas como /.env, /admin o /respaldo accesibles sin candado en un servidor web es como abrir una tienda al público y dejar la puerta del almacén y la caja fuerte abiertas en el pasillo sin letrero.",
        explanation = "En auditoría web defensiva (**OWASP A05: Security Misconfiguration**), uno de los fallos más frecuentes es publicar archivos de configuración (`.env`), respaldos comprimidos (`/respaldo`) o paneles administrativos (`/admin`) dentro de la raíz pública del servidor. Aunque no aparezcan en el menú visible de la página, herramientas estándar como `curl -I` (que lee solo las cabeceras y códigos HTTP) y `gobuster dir` (que consulta un diccionario de rutas comunes de forma autorizada) permiten descubrirlos rápidamente. La remediación consiste en desactivar el listado de directorios, mover los respaldos fuera de la carpeta web y agregar reglas `deny all;` en el servidor (Nginx/Apache) para devolver `403 Forbidden`.",
        diagram = """
        [Auditoría Autorizada] --(curl -I / gobuster dir)--> [http://portal-auditoria.lab]
                                                                    |
                   +------------------------------------------------+-----------------------------------+
                   |                                                |                                   |
                   v                                                v                                   v
            /admin (200 OK)                                 /.env (200 OK - CRÍTICO)          /respaldo (200 OK)
            Panel sin restricción                           Expone DB_PASS y APP_KEY          Copia SQL descargable
                   |                                                |                                   |
                   +---------------------[ Hardening nginx_portal.conf: deny all ]----------------------+
                                                                    v
                                               Todas devuelven 403 Forbidden + sin listado
        """.trimIndent(),
        keyTerms = listOf(
            "Código HTTP 200 vs 403" to "200 OK indica que el recurso es accesible públicamente; 403 Forbidden confirma que el servidor bloqueó el acceso.",
            "Archivo .env" to "Archivo de variables de entorno que guarda llaves secretas y contraseñas de base de datos; jamás debe ser público.",
            "Enumeración de directorios" to "Verificación sistemática de rutas comunes (/admin, /respaldo) para detectar recursos olvidados antes de pasar a producción.",
            "autoindex off" to "Directiva de Nginx que evita que el servidor muestre el listado de archivos de una carpeta al navegador."
        ),
        codeOrCommandExample = """# 1. Comprobar cabeceras HTTP de una ruta sospechosa
curl -I http://portal-auditoria.lab/.env

# 2. Auditar rutas comunes con diccionario local en entorno autorizado
gobuster dir -u http://portal-auditoria.lab -w common.txt

# 3. Regla defensiva en nginx_portal.conf para bloquear archivos ocultos
location ~ /\. { deny all; return 403; }""",
        lineByLineBreakdown = listOf(
            "curl -I" to "Envía una petición HEAD para leer código de estado (200, 403, 404) y cabeceras sin descargar todo el archivo.",
            "gobuster dir" to "Ejecuta búsqueda de directorios y archivos en modo auditoría usando un listado controlado.",
            "-u http://portal-auditoria.lab" to "Indica la URL base del entorno aislado de laboratorio que se está auditando.",
            "-w common.txt" to "Especifica el archivo de diccionario con nombres típicos (/admin, /.env, /respaldo).",
            "deny all; return 403;" to "Instrucción del servidor web que rechaza cualquier acceso externo a archivos sensibles."
        ),
        caseStudy = RealWorldCaseStudy(
            title = "Archivo .env y carpeta /respaldo olvidados tras una migración",
            incidentScenario = "Un equipo publicó un portal corporativo nuevo en Nginx sin bloquear archivos ocultos que comienzan con punto y dejó una carpeta /respaldo con copias de prueba en la raíz pública.",
            impact = "Cualquier auditor o visitante que escribiera /.env en el navegador podía leer las credenciales de conexión y descargar respaldos internos.",
            defenseSteps = listOf(
                "Bloquea archivos ocultos (`location ~ /\\. { deny all; }`) y extensiones de respaldo (`.bak`, `.sql`, `.zip`) en Nginx/Apache.",
                "Desactiva siempre el listado automático de directorios (`autoindex off;` / `Options -Indexes`).",
                "Restringe `/admin` por IP interna o VPN y exige autenticación multifactor (MFA).",
                "Ejecuta `curl -I` y auditorías de rutas en tu entorno de pruebas antes de cada despliegue."
            )
        ),
        practice = LessonPractice(
            label = "Iniciar Misión Web (3 Fases)",
            targetTab = PracticeTarget.TERMINAL,
            payload = "gobuster dir -u http://portal-auditoria.lab -w common.txt",
            objective = "Enumera rutas ocultas en http://portal-auditoria.lab, verifica la exposición de /.env con curl -I y endurece nginx_portal.conf.",
            validationRule = LabValidationRule(
                expectedKeywordsInOutput = listOf("FLAG{m10_l1_routes_hardened}"),
                successMessage = "¡Misión completada! Bloqueaste las rutas expuestas en portal-auditoria.lab."
            )
        ),
        quizzes = listOf(
            LessonQuizQuestion(
                question = "¿Qué información principal nos entrega el comando `curl -I http://portal-auditoria.lab/.env`?",
                options = listOf(
                    "El código de estado HTTP (ej. 200 OK o 403 Forbidden) y las cabeceras de respuesta sin descargar el cuerpo completo",
                    "La contraseña del Wi-Fi del router doméstico",
                    "Una copia de todos los archivos del sistema operativo Linux"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: la opción -I realiza una solicitud HEAD rápida para inspeccionar el estado y las cabeceras HTTP.",
                    "Incorrecto: curl solo se comunica con servidores HTTP/HTTPS indicados en la URL.",
                    "Incorrecto: curl -I únicamente consulta las cabeceras de la ruta solicitada."
                )
            ),
            LessonQuizQuestion(
                question = "Durante una auditoría autorizada en tu portal detectas que `/.env` responde `200 OK`. ¿Cuál es la acción prioritaria?",
                options = listOf(
                    "Bloquear su acceso devolviendo 403 Forbidden, mover el archivo fuera de la raíz pública y rotar las credenciales expuestas",
                    "Cambiarle el color de fondo a la página de inicio",
                    "Renombrar el archivo a `env_backup.txt` dentro de la misma carpeta pública"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: hay que cerrar la exposición en el servidor y asumir que las llaves expuestas deben rotarse.",
                    "Incorrecto: el diseño visual no bloquea peticiones directas a la URL.",
                    "Incorrecto: renombrarlo dentro de la carpeta pública sigue dejándolo expuesto."
                )
            ),
            LessonQuizQuestion(
                question = "¿Qué hace la directiva `autoindex off;` en un servidor Nginx?",
                options = listOf(
                    "Impide que el navegador vea el listado completo de archivos dentro de carpetas como /respaldo",
                    "Apaga el servidor web por completo",
                    "Desactiva el certificado HTTPS del sitio"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: desactivar autoindex evita que los visitantes naveguen directorios sin archivo index.",
                    "Incorrecto: el sitio sigue funcionando normalmente para las rutas válidas.",
                    "Incorrecto: no afecta al cifrado TLS/HTTPS."
                )
            ),
            LessonQuizQuestion(
                question = "¿Por qué ocultar el enlace a `/admin` en el menú HTML NO es suficiente como medida de seguridad?",
                options = listOf(
                    "Porque cualquier persona o escáner puede escribir `/admin` directamente en la barra de URL o probar rutas comunes",
                    "Porque los navegadores ignoran los botones ocultos y los borran",
                    "Porque HTML cifra automáticamente todas las rutas"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: la 'seguridad por oscuridad' no protege una ruta; se requiere autenticación real y reglas de servidor.",
                    "Incorrecto: que no exista un enlace visual no impide acceder directamente a la ruta.",
                    "Incorrecto: HTML es texto plano y no cifra rutas."
                )
            ),
            LessonQuizQuestion(
                question = "Tras endurecer `nginx_portal.conf`, ¿qué código HTTP confirma que `/.env` y `/respaldo` ya están protegidos?",
                options = listOf(
                    "403 Forbidden (o 404 Not Found)",
                    "200 OK",
                    "500 Internal Server Error"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: 403 Forbidden confirma que la regla del servidor rechazó explícitamente la solicitud.",
                    "Incorrecto: 200 OK significa que el archivo sigue siendo accesible.",
                    "Incorrecto: 500 indica un fallo de configuración del servidor, no un bloqueo limpio."
                )
            )
        ),
        mentorPrompt = "Explícame con ejemplos sencillos por qué exponer /.env, /admin o /respaldo es un riesgo OWASP A05 y cómo auditarlo y bloquearlo correctamente en Nginx."
    )

    private fun lesson2BrokenAccessControlIdor(): CourseLesson = CourseLesson(
        id = "m10_l2",
        moduleId = "mod10",
        order = 2,
        title = "2. Control de Acceso Roto (IDOR / Parámetros URL)",
        durationMinutes = 12,
        analogy = "Un fallo IDOR es como un hotel donde tu llave de la habitación 102 abre también la 101 simplemente porque cambiaste el número escrito en la etiqueta del llavero y recepción nunca comprobó tu identidad.",
        explanation = "El **Control de Acceso Roto (OWASP A01: Broken Access Control)** ocupa el puesto #1 en el OWASP Top 10. Su variante más conocida es **IDOR (Insecure Direct Object Reference)**: ocurre cuando una aplicación web usa un identificador visible en la URL (como `/perfil?user_id=102`) y devuelve el registro directamente desde la base de datos sin verificar si el usuario autenticado en la sesión realmente es dueño de ese registro o tiene rol de administrador. Para corregirlo, el servidor debe tomar siempre el `user_id` desde la sesión autenticada en backend (o validar estrictamente `session.user_id == requested_id || session.role == ADMIN`) y responder `403 Forbidden` ante cualquier discrepancia.",
        diagram = """
        [Sesión Actual: Ana (user_id=102, rol=USER)]
                 |
                 +---> GET /perfil?user_id=102  ---> [Servidor] ---> 200 OK (Su propio perfil)
                 |
                 +---> GET /perfil?user_id=101  ---> [Sin validación de dueño] ---> 200 OK (EXPONE OTRO PERFIL - IDOR)
                 |
                 +---> GET /perfil?user_id=101  ---> [Con check owner/rol]    ---> 403 Forbidden (PROTEGIDO)
        """.trimIndent(),
        keyTerms = listOf(
            "OWASP A01 (Broken Access Control)" to "Riesgo #1 en aplicaciones web: falta de verificación de permisos antes de entregar o modificar recursos.",
            "IDOR" to "Referencia Directa Insegura a Objetos: acceder a datos de otro usuario alterando un ID en la URL o formulario.",
            "Validación en Servidor (Backend)" to "Comprobación obligatoria en el servidor que compara la sesión autenticada contra el propietario del recurso.",
            "Principio de Denegación por Defecto" to "Si no se comprueba explícitamente que el usuario tiene permiso, el servidor responde 403 Forbidden."
        ),
        codeOrCommandExample = """# 1. Consultar tu propio perfil autenticado (user_id=102)
curl -i -H "X-Session-User: 102" "http://portal-auditoria.lab/perfil?user_id=102"

# 2. Auditar si el servidor valida propiedad al solicitar user_id=101
curl -i -H "X-Session-User: 102" "http://portal-auditoria.lab/perfil?user_id=101"

# 3. Política defensiva en access_control.conf
ENFORCE_OWNER_CHECK=true""",
        lineByLineBreakdown = listOf(
            "curl -i" to "Muestra tanto las cabeceras HTTP como el cuerpo JSON/HTML que devuelve el portal.",
            "-H \"X-Session-User: 102\"" to "Simula la cabecera/token de la sesión activa perteneciente al usuario 102.",
            "/perfil?user_id=101" to "Parámetro de consulta en la URL usado en la auditoría para comprobar si el servidor valida permisos.",
            "ENFORCE_OWNER_CHECK=true" to "Regla de backend que obliga a comparar la sesión activa contra el propietario del registro."
        ),
        caseStudy = RealWorldCaseStudy(
            title = "Portal de recibos que exponía comprobantes cambiando el número de folio",
            incidentScenario = "Un portal de soporte descargaba recibos en `/recibo?id=4502`. Un auditor interno probó cambiar el parámetro a `id=4501` con su misma sesión iniciada y el sistema devolvió el documento de otro cliente.",
            impact = "Cualquier usuario autenticado podía leer datos personales de otros clientes cambiando un dígito en la barra de direcciones.",
            defenseSteps = listOf(
                "Verifica SIEMPRE en el servidor que `recurso.owner_id == sesion.user_id` antes de devolver datos.",
                "Evita confiar en parámetros `user_id` o `role` enviados por el navegador; léelos desde la sesión firmada en backend.",
                "Usa identificadores no predecibles (UUID v4) como capa adicional junto con el control de autorización.",
                "Registra en los logs de auditoría los intentos `403 Forbidden` para detectar anomalías de acceso."
            )
        ),
        practice = LessonPractice(
            label = "Iniciar Misión IDOR (3 Fases)",
            targetTab = PracticeTarget.TERMINAL,
            payload = "curl -i http://portal-auditoria.lab/perfil?user_id=102",
            objective = "Audita /perfil?user_id=102 vs ?user_id=101 en http://portal-auditoria.lab y activa la validación de propietario en access_control.conf.",
            validationRule = LabValidationRule(
                expectedKeywordsInOutput = listOf("FLAG{m10_l2_idor_access_fixed}"),
                successMessage = "¡Excelente auditoría! Corregiste el control de acceso roto (OWASP A01)."
            )
        ),
        quizzes = listOf(
            LessonQuizQuestion(
                question = "¿Qué caracteriza a una vulnerabilidad IDOR (Control de Acceso Roto)?",
                options = listOf(
                    "Cambiar un identificador en la URL (como user_id=102 a user_id=101) permite ver registros de otra persona porque el servidor no valida permisos",
                    "La página tarda más de 3 segundos en cargar una imagen",
                    "El servidor utiliza un certificado TLS válido"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: el servidor confía en el ID recibido sin comprobar si coincide con la sesión autenticada.",
                    "Incorrecto: la lentitud de carga es un tema de rendimiento, no de autorización.",
                    "Incorrecto: TLS cifra el transporte, pero no sustituye la validación de permisos en backend."
                )
            ),
            LessonQuizQuestion(
                question = "¿Dónde debe validarse si un usuario tiene permiso para ver `/perfil?user_id=101`?",
                options = listOf(
                    "Siempre en el servidor (backend), comparando el propietario del registro contra la sesión autenticada",
                    "Únicamente ocultando el parámetro con JavaScript en el navegador",
                    "En el nombre de la red Wi-Fi"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: el cliente siempre puede ser manipulado; la única frontera confiable es el servidor.",
                    "Incorrecto: cualquier usuario puede editar la URL o usar curl saltándose el código del navegador.",
                    "Incorrecto: la red Wi-Fi no controla permisos de aplicación."
                )
            ),
            LessonQuizQuestion(
                question = "¿Basta con reemplazar `user_id=101` por un UUID largo sin verificar permisos en backend?",
                options = listOf(
                    "No: los UUID dificultan adivinar IDs, pero la verificación de propietario/rol en backend sigue siendo obligatoria",
                    "Sí: si el ID es largo ya nunca hace falta revisar permisos",
                    "Sí: porque los UUID bloquean automáticamente a curl"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: UUID es defensa en profundidad, pero la autorización real debe validarse siempre en servidor.",
                    "Incorrecto: si el UUID se filtra en un log o correo, sin control de acceso cualquiera podría abrirlo.",
                    "Incorrecto: curl puede solicitar cualquier URL que contenga un UUID."
                )
            ),
            LessonQuizQuestion(
                question = "Si el usuario 102 (rol estándar) solicita el registro del usuario 101 en un servidor bien configurado, ¿qué respuesta debe recibir?",
                options = listOf(
                    "403 Forbidden (Acceso denegado) y un registro en el log de auditoría",
                    "200 OK con el correo y dirección del usuario 101",
                    "301 Moved Permanently hacia /admin"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: el servidor rechaza la operación con 403 y documenta el evento en sus registros.",
                    "Incorrecto: devolver 200 OK con datos ajenos confirma el fallo IDOR.",
                    "Incorrecto: redirigir a /admin no protege el recurso."
                )
            ),
            LessonQuizQuestion(
                question = "¿Cuál es el diseño más seguro para el endpoint de perfil propio del usuario?",
                options = listOf(
                    "Usar `/perfil/mi-cuenta` leyendo el ID directamente desde la sesión del servidor en lugar de recibirlo en la URL",
                    "Pedir al usuario que escriba `role=admin` en la URL",
                    "Guardar todas las contraseñas en un parámetro GET"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: derivar el usuario directamente de la sesión firmada elimina el parámetro manipulable.",
                    "Incorrecto: el cliente nunca debe dictar su propio rol.",
                    "Incorrecto: nunca deben viajar credenciales en parámetros GET."
                )
            )
        ),
        mentorPrompt = "Explícame con un ejemplo práctico cómo auditar y corregir un problema IDOR (?user_id=102 vs ?user_id=101) siguiendo OWASP A01."
    )

    private fun lesson3FormValidationAndSafeQueries(): CourseLesson = CourseLesson(
        id = "m10_l3",
        moduleId = "mod10",
        order = 3,
        title = "3. Validación de Formularios y Consultas Seguras (OWASP)",
        durationMinutes = 12,
        analogy = "Concatenar texto del usuario directo en una consulta SQL es como dejar que un cliente escriba instrucciones en la misma hoja donde el cocinero lee las órdenes internas. Una consulta parametrizada pone el pedido del cliente en una casilla sellada aparte.",
        explanation = "En **OWASP A03 (Injection)**, cuando un formulario de búsqueda o login toma lo que escribe el usuario y lo pega directamente dentro de una consulta SQL (`SELECT * FROM articulos WHERE titulo = '\" + q + \"'`) o lo imprime sin escapar en HTML, caracteres especiales como comillas (`'`) o etiquetas (`<script>`) pueden alterar la lógica del servidor o del navegador. La solución defensiva definitiva tiene dos pilares: **validación estricta de entrada** (longitud, formato y lista blanca de caracteres) y **consultas parametrizadas (Prepared Statements)** donde el motor de base de datos trata la entrada estrictamente como dato, nunca como código ejecutable.",
        diagram = """
        [Formulario /buscar?q=...]
               |
               +---> [Código Vulnerable]  "SELECT ... WHERE q='" + entrada + "'"  --> Mezcla datos + SQL (RIESGO)
               |
               +---> [Código Seguro]      cursor.execute("SELECT ... WHERE q = ?", (entrada,))
                                                |
                                                +--> Valida longitud/formato + Escapa salida HTML --> RESPUESTA SEGURA
        """.trimIndent(),
        keyTerms = listOf(
            "OWASP A03 (Injection)" to "Categoría de riesgos donde entradas no validadas se interpretan como comandos SQL o scripts.",
            "Consulta Parametrizada" to "Uso de marcadores (`?` o `:param`) para separar el código SQL de los datos ingresados por el usuario.",
            "Sanitización y Validación" to "Verificar tipo, longitud y caracteres permitidos en el servidor antes de procesar cualquier formulario.",
            "Escape de Salida (Output Encoding)" to "Convertir `<` y `>` en entidades seguras (`&lt;`, `&gt;`) para evitar ejecución de scripts en HTML."
        ),
        codeOrCommandExample = """# 1. Probar la respuesta del buscador del laboratorio ante entrada con comillas
curl -i "http://portal-auditoria.lab/buscar?q=audit'"

# 2. Inspeccionar la consulta vulnerable en db_portal.py
grep -n "SELECT" db_portal.py

# 3. Corregir hacia consulta parametrizada segura con marcador ?
cursor.execute("SELECT id, titulo FROM guias WHERE titulo LIKE ?", (patron,))""",
        lineByLineBreakdown = listOf(
            "curl -i \".../buscar?q=audit'\"" to "Envía un carácter de comilla en el entorno aislado para detectar si el servidor devuelve un error SQL.",
            "grep -n \"SELECT\" db_portal.py" to "Localiza el número de línea exacta donde el código construye la consulta de base de datos.",
            "WHERE titulo LIKE ?" to "Marcador de parámetro seguro: el motor SQL sabe que ese espacio solo acepta texto literal.",
            "(patron,)" to "Tupla de datos enviada por separado para impedir que modifique la estructura de la consulta."
        ),
        caseStudy = RealWorldCaseStudy(
            title = "Buscador interno que devolvía errores de base de datos al escribir un apóstrofe",
            incidentScenario = "Al buscar el apellido `O'Connor` en un formulario de soporte, el servidor mostró un error `SQL syntax error near 'Connor'` porque concatenaba el parámetro directamente en el texto SQL.",
            impact = "Además de fallar con nombres legítimos, la falta de parametrización exponía la base de datos a manipulación de consultas.",
            defenseSteps = listOf(
                "Usa SIEMPRE consultas parametrizadas (Prepared Statements / ORM seguro) en lugar de concatenar cadenas.",
                "Valida tipo, longitud máxima y formato de todos los campos de formulario en el servidor.",
                "Nunca muestres errores internos de SQL ni trazas de código (stack traces) al navegador del usuario.",
                "Aplica escape de salida HTML automático al mostrar texto escrito por usuarios en la página."
            )
        ),
        practice = LessonPractice(
            label = "Iniciar Misión OWASP A03 (3 Fases)",
            targetTab = PracticeTarget.TERMINAL,
            payload = "curl -i http://portal-auditoria.lab/buscar?q=audit'",
            objective = "Diagnostica la falta de validación en /buscar de portal-auditoria.lab, audita db_portal.py y aplica consultas parametrizadas.",
            validationRule = LabValidationRule(
                expectedKeywordsInOutput = listOf("FLAG{m10_l3_queries_parameterized}"),
                successMessage = "¡Misión completada! Remediaste la consulta insegura con Prepared Statements."
            )
        ),
        quizzes = listOf(
            LessonQuizQuestion(
                question = "¿Qué delata frecuentemente que un formulario concatena entradas sin parametrizar durante una auditoría autorizada?",
                options = listOf(
                    "Recibir un error de sintaxis de base de datos (ej. SQL syntax error) o comportamiento anómalo al introducir un apóstrofe o comilla",
                    "Que el formulario muestre un botón azul",
                    "Que la página cargue por HTTPS"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: un error de sintaxis SQL indica que la entrada rompió la cadena de la consulta porque no está parametrizada.",
                    "Incorrecto: los estilos CSS no reflejan cómo se procesa la consulta en backend.",
                    "Incorrecto: HTTPS cifra el transporte, pero no protege contra consultas concatenadas."
                )
            ),
            LessonQuizQuestion(
                question = "¿Por qué las consultas parametrizadas (`WHERE titulo = ?`) previenen la inyección SQL?",
                options = listOf(
                    "Porque envían la estructura SQL y los datos del usuario por canales separados; los datos nunca se ejecutan como comandos",
                    "Porque borran la base de datos cada noche",
                    "Porque impiden usar números en los formularios"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: el motor compila primero la consulta fija y luego inserta el valor únicamente como dato literal.",
                    "Incorrecto: las consultas parametrizadas conservan los datos con total normalidad.",
                    "Incorrecto: aceptan texto, números y caracteres especiales como `O'Connor` de forma segura."
                )
            ),
            LessonQuizQuestion(
                question = "¿Es suficiente validar el formulario solo con atributos HTML (`maxlength`, `pattern`) en el navegador?",
                options = listOf(
                    "No: la validación en navegador mejora la experiencia, pero el servidor siempre debe validar y parametrizar también",
                    "Sí: nadie puede enviar peticiones fuera del navegador",
                    "Sí: HTML impide usar curl"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: herramientas como curl envían datos directo al servidor saltándose las validaciones del navegador.",
                    "Incorrecto: cualquier cliente HTTP puede enviar parámetros directos al servidor.",
                    "Incorrecto: curl interactúa con el servidor independientemente del HTML."
                )
            ),
            LessonQuizQuestion(
                question = "¿Qué buena práctica evita que errores internos de base de datos den pistas a terceros?",
                options = listOf(
                    "Devolver un mensaje genérico al usuario (ej. 400 Bad Request) y guardar el detalle técnico solo en logs internos del servidor",
                    "Imprimir la consulta SQL completa en la pantalla del usuario",
                    "Desactivar los registros del servidor"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: así el equipo técnico tiene trazabilidad en logs sin exponer estructura interna al exterior.",
                    "Incorrecto: mostrar consultas SQL facilita el reconocimiento de tablas y columnas.",
                    "Incorrecto: los logs son esenciales para detectar y diagnosticar incidentes."
                )
            ),
            LessonQuizQuestion(
                question = "Además de parametrizar consultas SQL, ¿qué evita que el texto de una búsqueda ejecute código en el navegador (XSS)?",
                options = listOf(
                    "Escapar caracteres especiales en la salida HTML (`<`, `>`, `\"`, `'`) y configurar Content-Security-Policy",
                    "Usar fuentes más grandes en CSS",
                    "Guardar la búsqueda en un archivo .env"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: el escape de salida convierte etiquetas en texto inofensivo y CSP añade una segunda barrera.",
                    "Incorrecto: el tamaño de fuente no impide la interpretación de etiquetas HTML.",
                    "Incorrecto: los archivos .env son para configuración, no para búsquedas."
                )
            )
        ),
        mentorPrompt = "Explícame de forma muy clara la diferencia entre una consulta SQL concatenada y una consulta parametrizada (Prepared Statement) y cómo validar formularios según OWASP."
    )

    private fun lesson4HttpHeadersAndSecureCookies(): CourseLesson = CourseLesson(
        id = "m10_l4",
        moduleId = "mod10",
        order = 4,
        title = "4. Auditoría de Cabeceras HTTP y Cookies Seguras",
        durationMinutes = 11,
        analogy = "Las cabeceras HTTP de seguridad son como las instrucciones de seguridad en la puerta de un banco: le dicen al navegador 'no permitas que nadie te encuadre en un marco falso', 'usa siempre transporte blindado HTTPS' y 'no dejes que ningún script lea la llave de sesión'.",
        explanation = "Cada vez que un servidor web responde a un navegador, envía primero un bloque de **cabeceras HTTP**. Con `curl -v http://portal-auditoria.lab` podemos inspeccionar en detalle tanto la petición como la respuesta completa. Cuando faltan cabeceras defensivas clave —`Strict-Transport-Security` (HSTS), `Content-Security-Policy` (CSP), `X-Frame-Options: DENY` y `X-Content-Type-Options: nosniff`— o cuando una cookie de sesión (`Set-Cookie`) omite las banderas `HttpOnly`, `Secure` y `SameSite=Strict`, el navegador queda sin defensas modernas contra clickjacking, scripts no autorizados o lectura indebida de cookies. Endurecer estas cabeceras en `portal_headers.conf` eleva de inmediato la postura defensiva de todo el sitio.",
        diagram = """
        [curl -v http://portal-auditoria.lab]
                 |
                 v
        [Respuesta HTTP Endurecida]
          +-> Strict-Transport-Security: max-age=31536000; includeSubDomains  (Fuerza HTTPS)
          +-> Content-Security-Policy: default-src 'self'                     (Bloquea scripts externos)
          +-> X-Frame-Options: DENY                                           (Bloquea clickjacking/iframes)
          +-> X-Content-Type-Options: nosniff                                 (Evita confusión de tipo MIME)
          +-> Set-Cookie: session=...; HttpOnly; Secure; SameSite=Strict      (Protege la sesión)
        """.trimIndent(),
        keyTerms = listOf(
            "curl -v (Verbose)" to "Muestra todo el intercambio HTTP: conexión, cabeceras enviadas (`>`) y cabeceras recibidas (`<`).",
            "Content-Security-Policy (CSP)" to "Lista blanca que indica al navegador de qué orígenes confiables puede cargar scripts, estilos e imágenes.",
            "Strict-Transport-Security (HSTS)" to "Indica al navegador que siempre debe conectarse usando HTTPS cifrado.",
            "X-Frame-Options: DENY" to "Impide que otra página incruste tu sitio dentro de un marco invisible (protección anti-clickjacking).",
            "HttpOnly / Secure / SameSite" to "Tres atributos obligatorios en cookies de sesión para bloquear lectura por JavaScript, envío sin cifrar y peticiones cruzadas."
        ),
        codeOrCommandExample = """# 1. Inspeccionar cabeceras y cookies de respuesta en modo detallado
curl -v http://portal-auditoria.lab/login

# 2. Revisar configuración actual de cabeceras del portal
cat portal_headers.conf

# 3. Cabeceras mínimas recomendadas en Nginx/Apache
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
add_header Content-Security-Policy "default-src 'self'" always;
add_header X-Frame-Options "DENY" always;""",
        lineByLineBreakdown = listOf(
            "curl -v" to "Activa el modo detallado (verbose) para auditar cabeceras HTTP de petición y respuesta completas.",
            "Strict-Transport-Security" to "Obliga al navegador a recordar que el dominio solo debe abrirse por HTTPS.",
            "Content-Security-Policy" to "Restringe la ejecución de scripts y recursos únicamente a orígenes autorizados ('self').",
            "X-Frame-Options: DENY" to "Bloquea que sitios externos incrusten el portal en un <iframe> engañoso.",
            "HttpOnly; Secure; SameSite=Strict" to "Asegura que la cookie de sesión viaje solo por HTTPS y sea inaccesible a JavaScript."
        ),
        caseStudy = RealWorldCaseStudy(
            title = "Panel de inicio de sesión sin X-Frame-Options ni cookie HttpOnly",
            incidentScenario = "Una auditoría con `curl -v` reveló que un portal financiero no enviaba `CSP`, `HSTS` ni `X-Frame-Options`, y entregaba su cookie de sesión sin las banderas `HttpOnly` ni `SameSite`.",
            impact = "El navegador no tenía protección contra incrustación en marcos externos (clickjacking) ni contra acceso de scripts a la cookie de sesión.",
            defenseSteps = listOf(
                "Activa `Strict-Transport-Security`, `Content-Security-Policy`, `X-Frame-Options: DENY` y `X-Content-Type-Options: nosniff`.",
                "Configura todas las cookies de sesión con `HttpOnly; Secure; SameSite=Strict`.",
                "Oculta la versión exacta del servidor (`server_tokens off;`) para evitar divulgación innecesaria en la cabecera `Server`.",
                "Verifica periódicamente el portal con `curl -v` después de cada actualización."
            )
        ),
        practice = LessonPractice(
            label = "Iniciar Misión Cabeceras HTTP (3 Fases)",
            targetTab = PracticeTarget.TERMINAL,
            payload = "curl -v http://portal-auditoria.lab/login",
            objective = "Inspecciona cabeceras y cookies faltantes con curl -v en portal-auditoria.lab y endurece portal_headers.conf.",
            validationRule = LabValidationRule(
                expectedKeywordsInOutput = listOf("FLAG{m10_l4_headers_cookies_hardened}"),
                successMessage = "¡Excelente! Endureciste las cabeceras HTTP y las cookies de sesión."
            )
        ),
        quizzes = listOf(
            LessonQuizQuestion(
                question = "¿Qué ventaja ofrece `curl -v` frente a simplemente abrir una página en el navegador?",
                options = listOf(
                    "Muestra con claridad todas las cabeceras HTTP de solicitud (`>`) y respuesta (`<`), incluidas cookies y cabeceras de seguridad",
                    "Cambia automáticamente la contraseña del servidor",
                    "Compila el código fuente de la aplicación"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: el modo verbose permite auditar en segundos qué cabeceras faltan y qué atributos trae `Set-Cookie`.",
                    "Incorrecto: curl solo realiza peticiones HTTP de inspección.",
                    "Incorrecto: curl no compila código."
                )
            ),
            LessonQuizQuestion(
                question = "¿Qué protege específicamente el atributo `HttpOnly` en una cookie de sesión?",
                options = listOf(
                    "Impide que código JavaScript (`document.cookie`) pueda leer la cookie de sesión en el navegador",
                    "Impide que el sitio use HTTPS",
                    "Borra las imágenes de la página"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: incluso si ocurriera un fallo XSS, JavaScript no puede extraer la cookie marcada como HttpOnly.",
                    "Incorrecto: el nombre 'HttpOnly' significa que solo viaja en cabeceras HTTP y no es visible a JS; siempre debe combinarse con `Secure`.",
                    "Incorrecto: no tiene efecto sobre imágenes."
                )
            ),
            LessonQuizQuestion(
                question = "¿Qué ataque previene principalmente la cabecera `X-Frame-Options: DENY` (o `frame-ancestors 'none'` en CSP)?",
                options = listOf(
                    "Clickjacking (incrustar el portal dentro de un iframe invisible para engañar al usuario al hacer clic)",
                    "Fuerza bruta sobre el puerto SSH 22",
                    "Desconexión del cable Ethernet"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: evita que dominios externos encuadren tus pantallas de login o confirmación.",
                    "Incorrecto: SSH es un protocolo separado de HTTP.",
                    "Incorrecto: es una defensa de navegador, no física."
                )
            ),
            LessonQuizQuestion(
                question = "¿Qué logra la cabecera `Strict-Transport-Security` (HSTS)?",
                options = listOf(
                    "Indica al navegador que se conecte exclusivamente mediante HTTPS cifrado y rechace degradaciones a HTTP",
                    "Bloquea las búsquedas en SQL",
                    "Cambia la dirección IP del servidor cada minuto"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: HSTS protege al usuario contra degradación de protocolo en redes Wi-Fi inseguras.",
                    "Incorrecto: para SQL se usan consultas parametrizadas.",
                    "Incorrecto: HSTS no modifica direcciones IP."
                )
            ),
            LessonQuizQuestion(
                question = "¿Cuál es el conjunto recomendado de atributos para una cookie de sesión moderna?",
                options = listOf(
                    "HttpOnly; Secure; SameSite=Strict (o Lax según el flujo)",
                    "Solo Max-Age=999999 sin banderas",
                    "Public=true; PlainText=yes"
                ),
                correctIndex = 0,
                optionExplanations = listOf(
                    "Correcto: esas tres banderas protegen la cookie frente a lectura por script, transporte sin cifrar y envío cruzado.",
                    "Incorrecto: una cookie eterna sin banderas de seguridad expone la sesión.",
                    "Incorrecto: esos no son atributos de seguridad válidos."
                )
            )
        ),
        mentorPrompt = "Explícame paso a paso cómo leer la salida de curl -v para auditar cabeceras HTTP (CSP, HSTS, X-Frame-Options) y cookies seguras (HttpOnly, Secure, SameSite)."
    )
}
