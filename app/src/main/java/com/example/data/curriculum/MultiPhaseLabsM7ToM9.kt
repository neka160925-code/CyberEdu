package com.example.data.curriculum

import com.example.model.LabPhaseRole
import com.example.model.LabPhaseStep
import com.example.model.PhaseCommandMatcher

/**
 * 3-step chained defensive labs for Modules 7, 8, and 9 (14 lessons).
 * Strictly focused on privacy auditing, forensic integrity, defensive Blue Team
 * automation, and Android mobile security configuration auditing.
 */
object MultiPhaseLabsM7ToM9 {

    fun getSpecs(): List<MultiPhaseLabSpec> = module7Specs() + module8Specs() + module9Specs()

    // =========================================================================
    // MÓDULO 7: PRIVACIDAD, METADATOS, INTEGRIDAD DE ARCHIVOS Y CADENA FORENSE
    // =========================================================================
    private fun module7Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m7_l1",
            missionSummary = "Audita metadatos EXIF/GPS en foto_casa.jpg, verifica la integridad del archivo y elimina metadatos sensibles.",
            completionFlag = "FLAG{m7_l1_exif_gps_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m7_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar metadatos EXIF de foto_casa.jpg",
                    objective = "Analiza foto_casa.jpg con exiftool para comprobar si expone modelo de cámara y coordenadas GPS.",
                    hintLevel1 = "Usa la herramienta de inspección de metadatos sobre foto_casa.jpg.",
                    hintLevel2 = "Estructura sugerida: exiftool foto_casa.jpg",
                    referenceCommand = "exiftool foto_casa.jpg",
                    clueRevealed = "Detectadas coordenadas GPS exactas (19°25'N, 99°7'W) y modelo de cámara en foto_casa.jpg.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("exiftool"),
                        requiredArgGroups = listOf(setOf("foto_casa.jpg")),
                        requiredOutputKeywords = listOf("GPS")
                    )
                ),
                LabPhaseStep(
                    id = "m7_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Registrar hash SHA-256 original antes de sanitizar",
                    objective = "Calcula el hash SHA-256 de foto_casa.jpg para conservar trazabilidad previa a la limpieza.",
                    hintLevel1 = "Usa sha256sum sobre foto_casa.jpg.",
                    hintLevel2 = "Estructura sugerida: sha256sum foto_casa.jpg",
                    referenceCommand = "sha256sum foto_casa.jpg",
                    clueRevealed = "Huella original documentada para control de cambios y trazabilidad.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("foto_casa.jpg"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Limpiar metadatos sensibles de la imagen",
                    objective = "Elimina los metadatos EXIF y GPS de foto_casa.jpg usando exiftool -all= foto_casa.jpg.",
                    hintLevel1 = "Aplica la bandera de borrado total de metadatos de exiftool sobre foto_casa.jpg.",
                    hintLevel2 = "Estructura sugerida: exiftool -all= foto_casa.jpg",
                    referenceCommand = "exiftool -all= foto_casa.jpg",
                    clueRevealed = "Metadatos EXIF/GPS eliminados; imagen lista para compartirse sin exponer ubicación.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("exiftool"),
                        requiredArgGroups = listOf(setOf("-all=", "-gps:all="), setOf("foto_casa.jpg"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m7_l2",
            missionSummary = "Inspecciona metadatos de documentos públicos, elimina rastros de rutas internas y valida la limpieza.",
            completionFlag = "FLAG{m7_l2_document_sanitized}",
            phases = listOf(
                LabPhaseStep(
                    id = "m7_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Auditar metadatos de documento_publico.pdf",
                    objective = "Revisa qué información de autor, software o rutas locales contiene documento_publico.pdf.",
                    hintLevel1 = "Inspecciona documento_publico.pdf con exiftool.",
                    hintLevel2 = "Estructura sugerida: exiftool documento_publico.pdf",
                    referenceCommand = "exiftool documento_publico.pdf",
                    clueRevealed = "El PDF expone usuario interno y ruta de servidor local en sus metadatos.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("exiftool"),
                        requiredArgGroups = listOf(setOf("documento_publico.pdf"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Sanitizar metadatos del documento",
                    objective = "Limpia todos los metadatos embebidos de documento_publico.pdf con exiftool -all=.",
                    hintLevel1 = "Ejecuta exiftool con la bandera -all= sobre documento_publico.pdf.",
                    hintLevel2 = "Estructura sugerida: exiftool -all= documento_publico.pdf",
                    referenceCommand = "exiftool -all= documento_publico.pdf",
                    clueRevealed = "Metadatos de autor y rutas internas removidos del documento.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("exiftool"),
                        requiredArgGroups = listOf(setOf("-all="), setOf("documento_publico.pdf"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Generar huella SHA-256 de la versión sanitizada",
                    objective = "Calcula el hash SHA-256 de documento_publico.pdf para certificar la versión limpia antes de publicarla.",
                    hintLevel1 = "Usa sha256sum sobre documento_publico.pdf.",
                    hintLevel2 = "Estructura sugerida: sha256sum documento_publico.pdf",
                    referenceCommand = "sha256sum documento_publico.pdf",
                    clueRevealed = "Documento limpio verificado y sellado con SHA-256 para distribución segura.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("documento_publico.pdf"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m7_l3",
            missionSummary = "Inspecciona estructura y cadenas legibles de una imagen sospechosa de contener datos ocultos y verifica su integridad.",
            completionFlag = "FLAG{m7_l3_stego_anomaly_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m7_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Verificar tipo real y formato de foto_casa.jpg",
                    objective = "Comprueba la estructura y formato real de foto_casa.jpg con la utilidad file.",
                    hintLevel1 = "Usa el comando file para inspeccionar el encabezado de foto_casa.jpg.",
                    hintLevel2 = "Estructura sugerida: file foto_casa.jpg",
                    referenceCommand = "file foto_casa.jpg",
                    clueRevealed = "Encabezado JPEG estándar identificado (FF D8 FF); continúa revisando datos anexados.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("file", "exiftool"),
                        requiredArgGroups = listOf(setOf("foto_casa.jpg"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Inspeccionar cadenas de texto embebidas",
                    objective = "Extrae cadenas legibles de foto_casa.jpg con strings para detectar comentarios o marcas anómalas.",
                    hintLevel1 = "Usa la utilidad strings apuntando a foto_casa.jpg.",
                    hintLevel2 = "Estructura sugerida: strings foto_casa.jpg",
                    referenceCommand = "strings foto_casa.jpg",
                    clueRevealed = "Se detectó un comentario adjunto al final del archivo fuera de la estructura estándar.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("strings", "xxd", "hexdump"),
                        requiredArgGroups = listOf(setOf("foto_casa.jpg"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Registrar huella SHA-256 de la muestra analizada",
                    objective = "Calcula el hash SHA-256 de foto_casa.jpg para comparar contra la línea base íntegra.",
                    hintLevel1 = "Usa sha256sum sobre foto_casa.jpg.",
                    hintLevel2 = "Estructura sugerida: sha256sum foto_casa.jpg",
                    referenceCommand = "sha256sum foto_casa.jpg",
                    clueRevealed = "Diferencia de integridad documentada para análisis defensivo DLP.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("foto_casa.jpg"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m7_l4",
            missionSummary = "Valida firmas mágicas (Magic Bytes) de muestra_cv.pdf para detectar extensiones engañosas y bloquear su ejecución.",
            completionFlag = "FLAG{m7_l4_magic_bytes_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m7_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Verificar tipo real con file",
                    objective = "Inspecciona muestra_cv.pdf usando file para comprobar si su encabezado coincide realmente con un PDF.",
                    hintLevel1 = "Ejecuta el comando file sobre muestra_cv.pdf.",
                    hintLevel2 = "Estructura sugerida: file muestra_cv.pdf",
                    referenceCommand = "file muestra_cv.pdf",
                    clueRevealed = "¡Alerta! muestra_cv.pdf no comienza con %PDF (25 50 44 46), sino con un script ejecutable.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("file"),
                        requiredArgGroups = listOf(setOf("muestra_cv.pdf"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Inspeccionar los bytes hexadecimales iniciales",
                    objective = "Muestra el volcado hexadecimal de muestra_cv.pdf con xxd (o hexdump) para confirmar los magic bytes.",
                    hintLevel1 = "Utiliza xxd o hexdump sobre muestra_cv.pdf.",
                    hintLevel2 = "Estructura sugerida: xxd muestra_cv.pdf",
                    referenceCommand = "xxd muestra_cv.pdf",
                    clueRevealed = "Bytes iniciales confirmados: discrepancia entre extensión .pdf y firma real del archivo.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("xxd", "hexdump"),
                        requiredArgGroups = listOf(setOf("muestra_cv.pdf"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Retirar permisos de ejecución y aislar muestra",
                    objective = "Aplica chmod 400 a muestra_cv.pdf para impedir cualquier ejecución accidental mientras permanece en cuarentena.",
                    hintLevel1 = "Restringe permisos con chmod 400 sobre muestra_cv.pdf.",
                    hintLevel2 = "Estructura sugerida: chmod 400 muestra_cv.pdf",
                    referenceCommand = "chmod 400 muestra_cv.pdf",
                    clueRevealed = "Archivo aislado sin permisos de ejecución y listo para reporte forense.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("400", "600", "-x"), setOf("muestra_cv.pdf"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m7_l5",
            missionSummary = "Aplica la cadena de custodia forense: calcula el hash SHA-256 de auth.log, protege en solo lectura y verifica su integridad.",
            completionFlag = "FLAG{m7_l5_chain_of_custody_intact}",
            phases = listOf(
                LabPhaseStep(
                    id = "m7_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Listar archivos de evidencia en el directorio",
                    objective = "Lista los archivos disponibles en el directorio de trabajo para localizar auth.log y reporte_auditoria.txt.",
                    hintLevel1 = "Usa ls para verificar los archivos de evidencia actuales.",
                    hintLevel2 = "Estructura sugerida: ls -la",
                    referenceCommand = "ls -la",
                    clueRevealed = "Evidencias localizadas: auth.log, router_config.cfg y notas_auditoria.txt.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ls", "dir")
                    )
                ),
                LabPhaseStep(
                    id = "m7_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Generar huella criptográfica de custodia",
                    objective = "Calcula el hash SHA-256 de auth.log para sellar su estado exacto al iniciar la custodia.",
                    hintLevel1 = "Ejecuta sha256sum apuntando a auth.log.",
                    hintLevel2 = "Estructura sugerida: sha256sum auth.log",
                    referenceCommand = "sha256sum auth.log",
                    clueRevealed = "Huella SHA-256 de auth.log registrada para la cadena de custodia.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("auth.log", "reporte_auditoria.txt"))
                    )
                ),
                LabPhaseStep(
                    id = "m7_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Proteger evidencia contra escritura accidental",
                    objective = "Cambia los permisos de auth.log a solo lectura del propietario (chmod 400) para preservar la evidencia intacta.",
                    hintLevel1 = "Usa chmod 400 sobre auth.log.",
                    hintLevel2 = "Estructura sugerida: chmod 400 auth.log",
                    referenceCommand = "chmod 400 auth.log",
                    clueRevealed = "Cadena de custodia preservada: evidencia en modo solo lectura con huella verificable.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("400", "444"), setOf("auth.log", "reporte_auditoria.txt"))
                    )
                )
            )
        )
    )

    // =========================================================================
    // MÓDULO 8: AUTOMATIZACIÓN BLUE TEAM Y MONITOREO DEFENSIVO CON PYTHON
    // =========================================================================
    private fun module8Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m8_l1",
            missionSummary = "Inspecciona auth.log, revisa el script log_parser.py y ejecútalo para extraer campos estructurados de seguridad.",
            completionFlag = "FLAG{m8_l1_structured_log_parser}",
            phases = listOf(
                LabPhaseStep(
                    id = "m8_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar formato de registros en auth.log",
                    objective = "Visualiza las líneas de auth.log para conocer la estructura de fechas, usuarios e IPs.",
                    hintLevel1 = "Muestra el contenido de auth.log con cat.",
                    hintLevel2 = "Estructura sugerida: cat auth.log",
                    referenceCommand = "cat auth.log",
                    clueRevealed = "Formato identificado: fecha, servicio, resultado (Accepted/FAIL) e IP origen.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "tail", "less"),
                        requiredArgGroups = listOf(setOf("auth.log"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Revisar el código del parser defensivo",
                    objective = "Lee log_parser.py para entender cómo separa campos e identifica eventos relevantes.",
                    hintLevel1 = "Usa cat para leer log_parser.py.",
                    hintLevel2 = "Estructura sugerida: cat log_parser.py",
                    referenceCommand = "cat log_parser.py",
                    clueRevealed = "Script log_parser.py revisado: extrae timestamp, servicio, estado e IP de forma limpia.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("log_parser.py", "parse_ips.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Ejecutar log_parser.py para generar el resumen",
                    objective = "Corre log_parser.py con python3 para normalizar los eventos de autenticación.",
                    hintLevel1 = "Ejecuta el script con python3.",
                    hintLevel2 = "Estructura sugerida: python3 log_parser.py",
                    referenceCommand = "python3 log_parser.py",
                    clueRevealed = "Logs normalizados con éxito: eventos clasificados por IP y estado.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("log_parser.py", "parse_ips.py"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m8_l2",
            missionSummary = "Detecta intentos repetidos de autenticación con grep y bruteforce_detector.py, y aplica bloqueo preventivo.",
            completionFlag = "FLAG{m8_l2_bruteforce_threshold_blocked}",
            phases = listOf(
                LabPhaseStep(
                    id = "m8_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Filtrar eventos fallidos en auth.log",
                    objective = "Aísla todos los intentos con estado FAIL en auth.log para detectar ráfagas repetitivas.",
                    hintLevel1 = "Usa grep filtrando la palabra FAIL en auth.log.",
                    hintLevel2 = "Estructura sugerida: grep FAIL auth.log",
                    referenceCommand = "grep FAIL auth.log",
                    clueRevealed = "Se observan 3 intentos fallidos consecutivos desde 192.168.1.88.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("fail"), setOf("auth.log")),
                        requiredOutputKeywords = listOf("192.168.1.88")
                    )
                ),
                LabPhaseStep(
                    id = "m8_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar detector automático de umbral",
                    objective = "Corre bruteforce_detector.py con python3 para evaluar automáticamente qué IPs superan el umbral permitido.",
                    hintLevel1 = "Ejecuta bruteforce_detector.py mediante python3.",
                    hintLevel2 = "Estructura sugerida: python3 bruteforce_detector.py",
                    referenceCommand = "python3 bruteforce_detector.py",
                    clueRevealed = "Alerta Blue Team: 192.168.1.88 superó el umbral (>= 3 fallos).",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("bruteforce_detector.py", "filter_iocs.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Bloquear la IP que superó el umbral",
                    objective = "Aplica bloqueo perimetral sobre 192.168.1.88 usando ufw (o fail2ban-client).",
                    hintLevel1 = "Usa ufw deny from <ip> o fail2ban-client para contener la IP.",
                    hintLevel2 = "Estructura sugerida: ufw deny from 192.168.1.88",
                    referenceCommand = "ufw deny from 192.168.1.88",
                    clueRevealed = "Origen 192.168.1.88 contenido automáticamente tras superar el umbral defensivo.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("deny"), setOf("192.168.1.88")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("fail2ban-client"),
                                requiredArgGroups = listOf(setOf("banip"), setOf("192.168.1.88"))
                            ),
                            PhaseCommandMatcher(
                                acceptedTools = setOf("iptables"),
                                requiredArgGroups = listOf(setOf("192.168.1.88"), setOf("drop"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m8_l3",
            missionSummary = "Crea la línea base SHA-256 de router_config.cfg, ejecuta el monitor de integridad FIM y protege la configuración.",
            completionFlag = "FLAG{m8_l3_fim_integrity_active}",
            phases = listOf(
                LabPhaseStep(
                    id = "m8_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Calcular huella base SHA-256 de router_config.cfg",
                    objective = "Obtén el resumen SHA-256 actual de router_config.cfg como referencia de integridad.",
                    hintLevel1 = "Usa sha256sum sobre router_config.cfg.",
                    hintLevel2 = "Estructura sugerida: sha256sum router_config.cfg",
                    referenceCommand = "sha256sum router_config.cfg",
                    clueRevealed = "Huella base registrada para el Monitor de Integridad de Archivos (FIM).",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("router_config.cfg"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar verificación FIM en Python",
                    objective = "Ejecuta fim_baseline.py con python3 para validar los archivos críticos contra sus hashes esperados.",
                    hintLevel1 = "Corre el script fim_baseline.py usando python3.",
                    hintLevel2 = "Estructura sugerida: python3 fim_baseline.py",
                    referenceCommand = "python3 fim_baseline.py",
                    clueRevealed = "FIM completado: router_config.cfg y sshd_config verificados frente a cambios no autorizados.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("fim_baseline.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Restringir escritura sobre el archivo crítico",
                    objective = "Establece permisos 600 en router_config.cfg para evitar modificaciones por otros usuarios locales.",
                    hintLevel1 = "Aplica chmod 600 sobre router_config.cfg.",
                    hintLevel2 = "Estructura sugerida: chmod 600 router_config.cfg",
                    referenceCommand = "chmod 600 router_config.cfg",
                    clueRevealed = "Integridad protegida tanto por monitoreo FIM como por permisos restrictivos.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("600", "400"), setOf("router_config.cfg"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m8_l4",
            missionSummary = "Revisa la lista de indicadores de compromiso (IOCs), correla los eventos de red con Python y bloquea la IP coincidente.",
            completionFlag = "FLAG{m8_l4_ioc_correlation_complete}",
            phases = listOf(
                LabPhaseStep(
                    id = "m8_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar el feed de indicadores ioc_feed.txt",
                    objective = "Lee el contenido de ioc_feed.txt para conocer las direcciones e indicadores bajo vigilancia.",
                    hintLevel1 = "Muestra ioc_feed.txt usando cat.",
                    hintLevel2 = "Estructura sugerida: cat ioc_feed.txt",
                    referenceCommand = "cat ioc_feed.txt",
                    clueRevealed = "Indicadores cargados: incluye la IP sospechosa 192.168.1.88 y el puerto inusual 4444.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("ioc_feed.txt"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Correlacionar IOCs con los logs usando Python",
                    objective = "Ejecuta ioc_correlator.py con python3 para cruzar ioc_feed.txt contra auth.log.",
                    hintLevel1 = "Corre ioc_correlator.py con python3.",
                    hintLevel2 = "Estructura sugerida: python3 ioc_correlator.py",
                    referenceCommand = "python3 ioc_correlator.py",
                    clueRevealed = "Coincidencia exacta detectada: 192.168.1.88 figura en ioc_feed.txt y en auth.log.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("ioc_correlator.py", "filter_iocs.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Contener el indicador correlacionado en el firewall",
                    objective = "Bloquea el tráfico proveniente de 192.168.1.88 mediante ufw deny from 192.168.1.88.",
                    hintLevel1 = "Usa ufw o iptables para denegar el origen 192.168.1.88.",
                    hintLevel2 = "Estructura sugerida: ufw deny from 192.168.1.88",
                    referenceCommand = "ufw deny from 192.168.1.88",
                    clueRevealed = "IOC contenido de inmediato tras la correlación automatizada.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ufw"),
                        requiredArgGroups = listOf(setOf("deny"), setOf("192.168.1.88")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("iptables"),
                                requiredArgGroups = listOf(setOf("192.168.1.88"), setOf("drop"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m8_l5",
            missionSummary = "Audita el playbook automatizado de respuesta, ejecútalo para emitir el reporte ejecutivo y sella su hash SHA-256.",
            completionFlag = "FLAG{m8_l5_soc_playbook_delivered}",
            phases = listOf(
                LabPhaseStep(
                    id = "m8_l5_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Revisar las etapas del playbook_soc.py",
                    objective = "Inspecciona playbook_soc.py para verificar las acciones de triage, contención y reporte.",
                    hintLevel1 = "Usa cat para revisar playbook_soc.py.",
                    hintLevel2 = "Estructura sugerida: cat playbook_soc.py",
                    referenceCommand = "cat playbook_soc.py",
                    clueRevealed = "Playbook verificado: consolida hallazgos, sugiere contención y exporta reporte_auditoria.txt.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("playbook_soc.py", "gen_report.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l5_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Ejecutar el playbook de respuesta y reporte",
                    objective = "Corre playbook_soc.py con python3 para producir el reporte ejecutivo de auditoría.",
                    hintLevel1 = "Ejecuta playbook_soc.py usando python3.",
                    hintLevel2 = "Estructura sugerida: python3 playbook_soc.py",
                    referenceCommand = "python3 playbook_soc.py",
                    clueRevealed = "Reporte ejecutivo generado con prioridades defensivas en reporte_auditoria.txt.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("python3", "python"),
                        requiredArgGroups = listOf(setOf("playbook_soc.py", "gen_report.py"))
                    )
                ),
                LabPhaseStep(
                    id = "m8_l5_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Firmar integridad del reporte ejecutivo",
                    objective = "Calcula la huella SHA-256 de reporte_auditoria.txt para garantizar su integridad al entregarlo.",
                    hintLevel1 = "Usa sha256sum apuntando a reporte_auditoria.txt.",
                    hintLevel2 = "Estructura sugerida: sha256sum reporte_auditoria.txt",
                    referenceCommand = "sha256sum reporte_auditoria.txt",
                    clueRevealed = "Reporte ejecutivo sellado con SHA-256 y ciclo Blue Team completado.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("reporte_auditoria.txt"))
                    )
                )
            )
        )
    )

    // =========================================================================
    // MÓDULO 9: SEGURIDAD MÓVIL Y AUDITORÍA DE CONFIGURACIÓN ANDROID (OWASP)
    // =========================================================================
    private fun module9Specs(): List<MultiPhaseLabSpec> = listOf(
        MultiPhaseLabSpec(
            lessonId = "m9_l1",
            missionSummary = "Audita los permisos declarados en app_manifest.xml, identifica permisos sensibles innecesarios y restringe el archivo.",
            completionFlag = "FLAG{m9_l1_android_manifest_audited}",
            phases = listOf(
                LabPhaseStep(
                    id = "m9_l1_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Inspeccionar el manifiesto Android de muestra",
                    objective = "Lee app_manifest.xml para revisar qué permisos solicita la aplicación de ejemplo.",
                    hintLevel1 = "Usa cat para examinar app_manifest.xml.",
                    hintLevel2 = "Estructura sugerida: cat app_manifest.xml",
                    referenceCommand = "cat app_manifest.xml",
                    clueRevealed = "app_manifest.xml declara permisos de alto impacto (Accesibilidad y lectura SMS) innecesarios para una app utilitaria.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("app_manifest.xml"))
                    )
                ),
                LabPhaseStep(
                    id = "m9_l1_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Filtrar declaraciones uses-permission",
                    objective = "Filtra todas las líneas con permission dentro de app_manifest.xml para aplicar el principio de mínimo privilegio.",
                    hintLevel1 = "Usa grep para aislar las líneas con permission en app_manifest.xml.",
                    hintLevel2 = "Estructura sugerida: grep permission app_manifest.xml",
                    referenceCommand = "grep permission app_manifest.xml",
                    clueRevealed = "Permisos excesivos listados claramente para solicitar su revocación.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("permission", "uses-permission", "accessibility"), setOf("app_manifest.xml"))
                    )
                ),
                LabPhaseStep(
                    id = "m9_l1_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Registrar integridad del reporte de auditoría móvil",
                    objective = "Calcula el hash SHA-256 de app_manifest.xml (o protege el archivo con chmod 600) para archivar la auditoría.",
                    hintLevel1 = "Usa sha256sum o chmod 600 sobre app_manifest.xml.",
                    hintLevel2 = "Estructura sugerida: sha256sum app_manifest.xml",
                    referenceCommand = "sha256sum app_manifest.xml",
                    clueRevealed = "Auditoría de permisos Android completada bajo el principio de mínimo privilegio.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("sha256sum"),
                        requiredArgGroups = listOf(setOf("app_manifest.xml")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("chmod"),
                                requiredArgGroups = listOf(setOf("600", "400"), setOf("app_manifest.xml"))
                            )
                        )
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m9_l2",
            missionSummary = "Audita el almacenamiento local de preferencias y respaldos (OWASP M9) y endurece los permisos de archivo.",
            completionFlag = "FLAG{m9_l2_secure_storage_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m9_l2_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Revisar archivo de preferencias shared_prefs_audit.xml",
                    objective = "Inspecciona shared_prefs_audit.xml para verificar si existen tokens almacenados sin cifrar.",
                    hintLevel1 = "Usa cat para revisar shared_prefs_audit.xml.",
                    hintLevel2 = "Estructura sugerida: cat shared_prefs_audit.xml",
                    referenceCommand = "cat shared_prefs_audit.xml",
                    clueRevealed = "Hallazgo OWASP M9: allowBackup=true y token de sesión guardado en texto plano.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "head", "less"),
                        requiredArgGroups = listOf(setOf("shared_prefs_audit.xml"))
                    )
                ),
                LabPhaseStep(
                    id = "m9_l2_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Localizar claves sensibles en configuración local",
                    objective = "Busca la palabra token o backup dentro de shared_prefs_audit.xml para documentar los campos a migrar a Android Keystore.",
                    hintLevel1 = "Usa grep para buscar token o backup en shared_prefs_audit.xml.",
                    hintLevel2 = "Estructura sugerida: grep token shared_prefs_audit.xml",
                    referenceCommand = "grep token shared_prefs_audit.xml",
                    clueRevealed = "Campos sensibles localizados para cifrado con EncryptedSharedPreferences / Keystore.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("grep"),
                        requiredArgGroups = listOf(setOf("token", "backup", "secret"), setOf("shared_prefs_audit.xml"))
                    )
                ),
                LabPhaseStep(
                    id = "m9_l2_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Aplicar permisos estrictos al almacenamiento local",
                    objective = "Restringe los permisos de shared_prefs_audit.xml a solo propietario usando chmod 600.",
                    hintLevel1 = "Usa chmod 600 sobre shared_prefs_audit.xml.",
                    hintLevel2 = "Estructura sugerida: chmod 600 shared_prefs_audit.xml",
                    referenceCommand = "chmod 600 shared_prefs_audit.xml",
                    clueRevealed = "Permisos de archivo endurecidos (0600) y mitigación OWASP M9 documentada.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("chmod"),
                        requiredArgGroups = listOf(setOf("600", "400"), setOf("shared_prefs_audit.xml"))
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m9_l3",
            missionSummary = "Audita la configuración de seguridad de red Android (cleartext y Certificate Pinning), verifica TLS y protege el tráfico Wi-Fi.",
            completionFlag = "FLAG{m9_l3_cert_pinning_verified}",
            phases = listOf(
                LabPhaseStep(
                    id = "m9_l3_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Revisar network_security_config.xml",
                    objective = "Inspecciona network_security_config.xml para comprobar si cleartextTrafficPermitted está deshabilitado y si hay pin-set.",
                    hintLevel1 = "Usa cat para inspeccionar network_security_config.xml.",
                    hintLevel2 = "Estructura sugerida: cat network_security_config.xml",
                    referenceCommand = "cat network_security_config.xml",
                    clueRevealed = "Configuración muestra cleartextTrafficPermitted='false' y configuración de Certificate Pinning.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("cat", "grep", "head", "less"),
                        requiredArgGroups = listOf(setOf("network_security_config.xml"))
                    )
                ),
                LabPhaseStep(
                    id = "m9_l3_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Inspeccionar certificado TLS del servidor objetivo",
                    objective = "Usa openssl x509 sobre cert_portal.pem para verificar el emisor y el pin público del servidor.",
                    hintLevel1 = "Inspecciona cert_portal.pem con openssl x509.",
                    hintLevel2 = "Estructura sugerida: openssl x509 -in cert_portal.pem -text -noout",
                    referenceCommand = "openssl x509 -in cert_portal.pem -text -noout",
                    clueRevealed = "Huella pública y vigencia del certificado TLS verificadas para Certificate Pinning.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("openssl"),
                        requiredArgGroups = listOf(setOf("x509", "s_client"), setOf("cert_portal.pem", "portal.local:443"))
                    )
                ),
                LabPhaseStep(
                    id = "m9_l3_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Verificar ausencia de tráfico en claro en wlan0",
                    objective = "Inspecciona la captura simulada con tcpdump para confirmar la diferencia entre tráfico sin cifrar y TLSv1.3.",
                    hintLevel1 = "Usa tcpdump sobre wlan0 para auditar el cifrado en tránsito.",
                    hintLevel2 = "Estructura sugerida: tcpdump -i wlan0",
                    referenceCommand = "tcpdump -i wlan0",
                    clueRevealed = "Auditoría de transporte móvil completada: bloqueo de texto plano y TLSv1.3 verificados.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("tcpdump"),
                        requiredOutputKeywords = listOf("TLSv1.3")
                    )
                )
            )
        ),
        MultiPhaseLabSpec(
            lessonId = "m9_l4",
            missionSummary = "Audita el estado del servicio ADB, comprueba puertos locales abiertos y cierra el demonio de depuración USB.",
            completionFlag = "FLAG{m9_l4_adb_usb_hardened}",
            phases = listOf(
                LabPhaseStep(
                    id = "m9_l4_p1",
                    phaseNumber = 1,
                    role = LabPhaseRole.RECON,
                    title = "Comprobar dispositivos autorizados en ADB",
                    objective = "Consulta si el servidor de depuración ADB tiene sesiones o dispositivos conectados.",
                    hintLevel1 = "Usa el comando adb para listar los dispositivos en depuración.",
                    hintLevel2 = "Estructura sugerida: adb devices",
                    referenceCommand = "adb devices",
                    clueRevealed = "El demonio ADB local está activo en puerto 5037; mantenerlo encendido en puertos públicos implica riesgo.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("adb"),
                        requiredArgGroups = listOf(setOf("devices"))
                    )
                ),
                LabPhaseStep(
                    id = "m9_l4_p2",
                    phaseNumber = 2,
                    role = LabPhaseRole.AUDIT,
                    title = "Auditar sockets locales en escucha",
                    objective = "Verifica los puertos abiertos en la máquina local con ss -tulnp para confirmar qué servicios escuchan.",
                    hintLevel1 = "Usa ss (o netstat) para inspeccionar sockets en escucha.",
                    hintLevel2 = "Estructura sugerida: ss -tulnp",
                    referenceCommand = "ss -tulnp",
                    clueRevealed = "Sockets revisados; procede a detener el servidor ADB cuando no esté en uso.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("ss", "netstat"),
                        requiredArgGroups = listOf(setOf("-t", "-l", "-u", "-n")),
                        requiredOutputKeywords = listOf("LISTEN")
                    )
                ),
                LabPhaseStep(
                    id = "m9_l4_p3",
                    phaseNumber = 3,
                    role = LabPhaseRole.MITIGATION,
                    title = "Detener el servidor ADB y reducir superficie USB",
                    objective = "Detén el demonio de depuración con adb kill-server (o bloquea el puerto 5555/tcp con ufw).",
                    hintLevel1 = "Usa adb kill-server para cerrar el demonio ADB (o ufw deny 5555/tcp).",
                    hintLevel2 = "Estructura sugerida: adb kill-server",
                    referenceCommand = "adb kill-server",
                    clueRevealed = "Servidor ADB detenido y configuración defensiva contra exposición USB verificada.",
                    matcher = PhaseCommandMatcher(
                        acceptedTools = setOf("adb"),
                        requiredArgGroups = listOf(setOf("kill-server")),
                        alternativeMatchers = listOf(
                            PhaseCommandMatcher(
                                acceptedTools = setOf("ufw"),
                                requiredArgGroups = listOf(setOf("deny"), setOf("5555", "5555/tcp"))
                            )
                        )
                    )
                )
            )
        )
    )
}
