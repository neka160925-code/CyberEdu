package com.example.data.curriculum

import com.example.model.LabPhaseRole
import com.example.model.LabPhaseStep
import com.example.model.PhaseCommandMatcher

/**
 * 3-step chained defensive web auditing labs for Module 10 (🌐 Auditoría Web y OWASP Lab)
 * against the isolated educational target http://portal-auditoria.lab.
 */
object MultiPhaseLabsM10WebOwasp {

    fun getSpecs(): List<MultiPhaseLabSpec> = listOf(
        // =====================================================================
        // CLASE 1: ENUMERACIÓN DE RUTAS Y ARCHIVOS EXPUESTOS
        // =====================================================================
        MultiPhaseLabSpec(
            lessonId = "m10_l1",
            missionSummary = "Enumera directorios ocultos en http://portal-auditoria.lab (/admin, /.env, /respaldo), valida la exposición con curl -I y bloquea las rutas en nginx_portal.conf.",
            completionFlag = "FLAG{m10_l1_routes_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m10_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Enumerar rutas ocultas en portal-auditoria.lab",
                    objective = "Ejecuta una enumeración de directorios autorizada contra http://portal-auditoria.lab usando gobuster con el diccionario common.txt para descubrir rutas expuestas.",
                    hintLevel1 = "Usa gobuster en modo dir apuntando a http://portal-auditoria.lab con el diccionario common.txt.",
                    hintLevel2 = "Estructura sugerida: gobuster dir -u http://portal-auditoria.lab -w common.txt",
                    referenceCommand = "gobuster dir -u http://portal-auditoria.lab -w common.txt",
                    clueRevealed = "Rutas expuestas detectadas con estado 200 OK: /admin, /.env y /respaldo. Ahora verifica las cabeceras de /.env con curl -I.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("gobuster", "dirb"),
                        requiredArgGroups = listOf(
                            setOf("http://portal-auditoria.lab", "portal-auditoria.lab")
                        ),
                        requiredOutputKeywords = listOf("/.env")
                    )
                ),
                LabPhaseStep(
                    id = "m10_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Confirmar exposición de /.env con curl -I",
                    objective = "Inspecciona únicamente las cabeceras HTTP de http://portal-auditoria.lab/.env para confirmar el código 200 OK y el tamaño del archivo de configuración expuesto.",
                    hintLevel1 = "Usa curl con la bandera -I (HEAD) hacia http://portal-auditoria.lab/.env.",
                    hintLevel2 = "Estructura sugerida: curl -I http://portal-auditoria.lab/.env",
                    referenceCommand = "curl -I http://portal-auditoria.lab/.env",
                    clueRevealed = "Confirmado: HTTP/1.1 200 OK sobre /.env (text/plain). Debes endurecer nginx_portal.conf para bloquear archivos ocultos y el listado de directorios.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(
                            setOf("-i", "-I", "--head"),
                            setOf(
                                "http://portal-auditoria.lab/.env",
                                "portal-auditoria.lab/.env",
                                "http://portal-auditoria.lab/admin",
                                "http://portal-auditoria.lab/respaldo"
                            )
                        )
                    )
                ),
                LabPhaseStep(
                    id = "m10_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Bloquear rutas sensibles en nginx_portal.conf",
                    objective = "Aplica la remediación en nginx_portal.conf cambiando autoindex on por autoindex off (con sed) para devolver 403 Forbidden en /.env, /admin y /respaldo.",
                    hintLevel1 = "Usa sed -i sobre nginx_portal.conf para cambiar 'autoindex on' a 'autoindex off' y activar el bloqueo de archivos ocultos.",
                    hintLevel2 = "Estructura sugerida: sed -i 's/autoindex on/autoindex off/' nginx_portal.conf",
                    referenceCommand = "sed -i 's/autoindex on/autoindex off/' nginx_portal.conf",
                    clueRevealed = "Reglas de servidor endurecidas: /.env, /admin y /respaldo ahora responden 403 Forbidden. Pruébalo también en el Navegador Simulado.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sed"),
                        requiredArgGroups = listOf(setOf("nginx_portal.conf")),
                        requiredOutputKeywords = listOf("403")
                    )
                )
            )
        ),

        // =====================================================================
        // CLASE 2: CONTROL DE ACCESO ROTO (IDOR / PARÁMETROS URL)
        // =====================================================================
        MultiPhaseLabSpec(
            lessonId = "m10_l2",
            missionSummary = "Audita el control de acceso en /perfil?user_id=102 vs ?user_id=101 de http://portal-auditoria.lab y activa la verificación obligatoria de propietario/rol.",
            completionFlag = "FLAG{m10_l2_idor_access_fixed}",
            phases = listOf(
                LabPhaseStep(
                    id = "m10_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Consultar el perfil propio autenticado (user_id=102)",
                    objective = "Realiza una solicitud HTTP con curl a http://portal-auditoria.lab/perfil?user_id=102 para observar la respuesta legítima de tu sesión actual.",
                    hintLevel1 = "Usa curl -i sobre http://portal-auditoria.lab/perfil?user_id=102.",
                    hintLevel2 = "Estructura sugerida: curl -i http://portal-auditoria.lab/perfil?user_id=102",
                    referenceCommand = "curl -i http://portal-auditoria.lab/perfil?user_id=102",
                    clueRevealed = "Sesión activa identificada como user_id=102 (Ana Torres, rol=ESTANDAR). Ahora comprueba si el servidor valida permisos al solicitar user_id=101.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(
                            setOf(
                                "http://portal-auditoria.lab/perfil?user_id=102",
                                "portal-auditoria.lab/perfil?user_id=102"
                            )
                        )
                    )
                ),
                LabPhaseStep(
                    id = "m10_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar parámetro URL de otro usuario (user_id=101)",
                    objective = "Prueba el parámetro ?user_id=101 con tu misma sesión en http://portal-auditoria.lab/perfil?user_id=101 para detectar exposición IDOR (OWASP A01).",
                    hintLevel1 = "Consulta http://portal-auditoria.lab/perfil?user_id=101 con curl -i.",
                    hintLevel2 = "Estructura sugerida: curl -i http://portal-auditoria.lab/perfil?user_id=101",
                    referenceCommand = "curl -i http://portal-auditoria.lab/perfil?user_id=101",
                    clueRevealed = "¡Hallazgo OWASP A01 (IDOR)! El servidor devolvió 200 OK con el registro de user_id=101 sin verificar el propietario de la sesión.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(
                            setOf(
                                "http://portal-auditoria.lab/perfil?user_id=101",
                                "portal-auditoria.lab/perfil?user_id=101"
                            )
                        )
                    )
                ),
                LabPhaseStep(
                    id = "m10_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Activar validación de propietario y rol en backend",
                    objective = "Habilita ENFORCE_OWNER_CHECK=true en access_control.conf usando sed para bloquear accesos horizontales (IDOR) con 403 Forbidden.",
                    hintLevel1 = "Edita access_control.conf con sed -i cambiando ENFORCE_OWNER_CHECK=false por ENFORCE_OWNER_CHECK=true.",
                    hintLevel2 = "Estructura sugerida: sed -i 's/ENFORCE_OWNER_CHECK=false/ENFORCE_OWNER_CHECK=true/' access_control.conf",
                    referenceCommand = "sed -i 's/ENFORCE_OWNER_CHECK=false/ENFORCE_OWNER_CHECK=true/' access_control.conf",
                    clueRevealed = "Control de acceso activado: cualquier intento de leer otro user_id ahora responde 403 Forbidden y queda registrado en los logs.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sed"),
                        requiredArgGroups = listOf(setOf("access_control.conf")),
                        requiredOutputKeywords = listOf("ENFORCE_OWNER_CHECK=true")
                    )
                )
            )
        ),

        // =====================================================================
        // CLASE 3: VALIDACIÓN DE FORMULARIOS Y CONSULTAS SEGURAS (OWASP)
        // =====================================================================
        MultiPhaseLabSpec(
            lessonId = "m10_l3",
            missionSummary = "Diagnostica entradas no filtradas en el buscador de http://portal-auditoria.lab/buscar, localiza la consulta concatenada en db_portal.py y aplica consultas parametrizadas.",
            completionFlag = "FLAG{m10_l3_queries_parameterized}",
            phases = listOf(
                LabPhaseStep(
                    id = "m10_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Diagnosticar respuesta del formulario ante comilla simple",
                    objective = "Envía una consulta de prueba con un apóstrofe a http://portal-auditoria.lab/buscar?q=audit' mediante curl para verificar si el servidor valida la entrada.",
                    hintLevel1 = "Usa curl -i contra http://portal-auditoria.lab/buscar?q=audit' (puedes probar también en el Navegador Simulado).",
                    hintLevel2 = "Estructura sugerida: curl -i \"http://portal-auditoria.lab/buscar?q=audit'\"",
                    referenceCommand = "curl -i \"http://portal-auditoria.lab/buscar?q=audit'\"",
                    clueRevealed = "Diagnóstico OWASP A03: el servidor devolvió 500 Internal Server Error con 'SQL syntax error', confirmando concatenación directa en db_portal.py.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(
                            setOf(
                                "http://portal-auditoria.lab/buscar?q=audit'",
                                "portal-auditoria.lab/buscar?q=audit'",
                                "http://portal-auditoria.lab/buscar?q='",
                                "http://portal-auditoria.lab/buscar?q=O'Connor"
                            )
                        )
                    )
                ),
                LabPhaseStep(
                    id = "m10_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Localizar la consulta insegura en db_portal.py",
                    objective = "Inspecciona el archivo backend db_portal.py con grep (o cat) para identificar exactamente dónde se construye la consulta SELECT sin parametrizar.",
                    hintLevel1 = "Usa grep -n SELECT db_portal.py (o cat db_portal.py) para revisar la consulta SQL.",
                    hintLevel2 = "Estructura sugerida: grep -n SELECT db_portal.py",
                    referenceCommand = "grep -n SELECT db_portal.py",
                    clueRevealed = "Línea localizada: `SELECT id, titulo FROM guias WHERE titulo LIKE '%' + q + '%'` con `PARAMETRIZED=false`.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep", "cat"),
                        requiredArgGroups = listOf(setOf("db_portal.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m10_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Aplicar sanitización y consultas parametrizadas",
                    objective = "Endurece db_portal.py con sed cambiando PARAMETRIZED=false por PARAMETRIZED=true para activar Prepared Statements (`WHERE titulo LIKE ?`) y escape HTML.",
                    hintLevel1 = "Usa sed -i sobre db_portal.py para activar PARAMETRIZED=true.",
                    hintLevel2 = "Estructura sugerida: sed -i 's/PARAMETRIZED=false/PARAMETRIZED=true/' db_portal.py",
                    referenceCommand = "sed -i 's/PARAMETRIZED=false/PARAMETRIZED=true/' db_portal.py",
                    clueRevealed = "Consultas parametrizadas y validación de entrada activas: el portal ahora trata comillas y caracteres especiales como texto seguro.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sed"),
                        requiredArgGroups = listOf(setOf("db_portal.py")),
                        requiredOutputKeywords = listOf("PARAMETRIZED=true")
                    )
                )
            )
        ),

        // =====================================================================
        // CLASE 4: AUDITORÍA DE CABECERAS HTTP Y COOKIES SEGURAS
        // =====================================================================
        MultiPhaseLabSpec(
            lessonId = "m10_l4",
            missionSummary = "Audita con curl -v las cabeceras HTTP y cookies de http://portal-auditoria.lab/login, revisa portal_headers.conf y activa HSTS, CSP, X-Frame-Options y cookies seguras.",
            completionFlag = "FLAG{m10_l4_headers_cookies_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m10_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Auditar cabeceras HTTP y Set-Cookie con curl -v",
                    objective = "Ejecuta curl -v sobre http://portal-auditoria.lab/login para examinar las cabeceras de respuesta y detectar la ausencia de HSTS, CSP, X-Frame-Options y banderas de cookie.",
                    hintLevel1 = "Ejecuta curl con modo detallado (-v) apuntando a http://portal-auditoria.lab/login.",
                    hintLevel2 = "Estructura sugerida: curl -v http://portal-auditoria.lab/login",
                    referenceCommand = "curl -v http://portal-auditoria.lab/login",
                    clueRevealed = "Faltan X-Frame-Options, Content-Security-Policy y Strict-Transport-Security; además Set-Cookie carece de HttpOnly, Secure y SameSite.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("curl"),
                        requiredArgGroups = listOf(
                            setOf("-v", "--verbose", "-i", "-I"),
                            setOf(
                                "http://portal-auditoria.lab/login",
                                "portal-auditoria.lab/login",
                                "http://portal-auditoria.lab",
                                "portal-auditoria.lab"
                            )
                        )
                    )
                ),
                LabPhaseStep(
                    id = "m10_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Revisar configuración en portal_headers.conf",
                    objective = "Inspecciona portal_headers.conf con cat (o grep) para ver qué directivas defensivas están deshabilitadas actualmente.",
                    hintLevel1 = "Lee el archivo portal_headers.conf usando cat.",
                    hintLevel2 = "Estructura sugerida: cat portal_headers.conf",
                    referenceCommand = "cat portal_headers.conf",
                    clueRevealed = "Confirmado en portal_headers.conf: HARDENED_HEADERS=false y COOKIE_FLAGS=none.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep"),
                        requiredArgGroups = listOf(setOf("portal_headers.conf"))
                    )
                ),
                LabPhaseStep(
                    id = "m10_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Endurecer cabeceras HTTP y cookies seguras",
                    objective = "Activa HARDENED_HEADERS=true en portal_headers.conf con sed para habilitar HSTS, CSP, X-Frame-Options: DENY y cookies HttpOnly; Secure; SameSite=Strict.",
                    hintLevel1 = "Usa sed -i en portal_headers.conf cambiando HARDENED_HEADERS=false a HARDENED_HEADERS=true.",
                    hintLevel2 = "Estructura sugerida: sed -i 's/HARDENED_HEADERS=false/HARDENED_HEADERS=true/' portal_headers.conf",
                    referenceCommand = "sed -i 's/HARDENED_HEADERS=false/HARDENED_HEADERS=true/' portal_headers.conf",
                    clueRevealed = "Cabeceras HTTP y cookies endurecidas: HSTS, CSP, X-Frame-Options: DENY y Set-Cookie seguras verificadas.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sed"),
                        requiredArgGroups = listOf(setOf("portal_headers.conf")),
                        requiredOutputKeywords = listOf("HARDENED_HEADERS=true")
                    )
                )
            )
        )
    )
}
