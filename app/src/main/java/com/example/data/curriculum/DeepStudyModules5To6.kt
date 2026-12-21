package com.example.data.curriculum

import com.example.model.CommandVariantGuide
import com.example.model.LessonDeepStudyContent
import com.example.model.OutputLineInterpretation

/**
 * Contenido técnico profundo para los 4 bloques de estudio de los Módulos 5 y 6
 * (10 lecciones: m5_l1..m5_l5 y m6_l1..m6_l5).
 */
object DeepStudyModules5To6 {

    fun getEntries(): Map<String, LessonDeepStudyContent> = mapOf(
        // =====================================================================
        // MÓDULO 5: INGENIERÍA SOCIAL Y PHISHING
        // =====================================================================
        "m5_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "La ingeniería social explota los atajos cognitivos humanos (urgencia artificial, autoridad percibida, miedo a perder una cuenta o escasez) combinados con cabeceras falsificables en canales digitales. En el protocolo SMTP original (RFC 5321/5322), el nombre visible en la cabecera `From:` (`Soporte Banco <alerta@banco-seguro.xyz>`) y la dirección real de respuesta (`Reply-To:` o `Return-Path:`) son campos independientes que el cliente de correo oculta parcialmente en pantallas móviles.",
            securityRiskOriginParagraph = "Incluso con firewalls, antivirus y cifrado TLS activos, el atacante evita las defensas técnicas si consigue que la propia víctima entregue su contraseña o apruebe una notificación push de MFA. El riesgo se multiplica cuando las organizaciones carecen de un canal secundario de verificación (out-of-band) para solicitudes urgentes de pagos, cambios de credenciales o soporte técnico.",
            exchangeFlowSteps = listOf(
                "El remitente envía un mensaje diseñado con disparadores psicológicos ('Tu cuenta se suspenderá en 15 minutos') y cabecera `Display-Name` suplantada.",
                "El usuario recibe la notificación y, bajo presión temporal, tiende a omitir la verificación del dominio real y de `Return-Path`.",
                "Si el destinatario analiza las cabeceras completas y aplica verificación por canal oficial independiente (app bancaria o teléfono conocido), rompe el engaño.",
                "El mensaje sospechoso se reporta al equipo de seguridad y el dominio fraudulento se bloquea en el filtro DNS/correo."
            ),
            secureIndicator = "Verificación independiente por canal oficial, revisión del dominio raíz real en `From`/`Return-Path` y política de cero códigos OTP compartidos por chat o llamada.",
            exposedIndicator = "Confianza exclusiva en el nombre visible (`Display Name`), respuestas directas a correos urgentes o entrega de códigos de verificación a supuestos agentes de soporte.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de cabeceras de correo sospechoso",
                    command = "grep -iE 'From:|Reply-To:|Return-Path:|Received:' correo_sospechoso.eml",
                    purpose = "Extrae en segundos los campos de origen real y servidores intermedios para detectar discrepancias de identidad."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Validación de registros DNS del dominio remitente",
                    command = "nslookup -type=txt banco-alerta.xyz",
                    purpose = "Consulta si el dominio del supuesto remitente posee registros legítimos de autenticación o fue recién creado para suplantación."
                )
            ),
            sampleTerminalOutput = """From: "Soporte Oficial" <alertas@soporte-verificacion.xyz>
Reply-To: cobros@dominio-externo.ru
Return-Path: <bounce@mailer-no-oficial.net>
[ALERTA] Discrepancia entre marca visible, From y Reply-To""",
            outputInterpretations = listOf(
                OutputLineInterpretation("From: alertas@soporte-verificacion.xyz", "El nombre visible dice 'Soporte Oficial', pero el dominio real `.xyz` no pertenece a la entidad."),
                OutputLineInterpretation("Reply-To: cobros@dominio-externo.ru", "Cualquier respuesta del usuario se desvía hacia un buzón controlado por terceros."),
                OutputLineInterpretation("Return-Path: mailer-no-oficial.net", "Confirma que el servidor de envío real no coincide con la organización suplantada.")
            ),
            documentedAuditCase = "Ataque real de Business Email Compromise (BEC): un atacante registró un dominio casi idéntico al de un proveedor de facturación y envió un correo urgente solicitando cambiar la cuenta bancaria. Una verificación telefónica al número oficial del contrato detuvo una transferencia fraudulenta de cinco cifras.",
            hardeningConfigSnippet = """# Política defensiva anti-ingeniería social (Out-of-Band)
1. Nunca aprobar cambios de cuenta, pagos o códigos OTP por correo/SMS/llamada entrante.
2. Inspeccionar siempre el dominio real en From, Reply-To y enlaces antes de interactuar.
3. Activar advertencia externa "[EXTERNO]" en correos provenientes fuera de la organización.""",
            verificationCommand = "grep -iE 'From:|Reply-To:|Return-Path:' correo_sospechoso.eml",
            verificationExpectedResult = "Permite evidenciar al instante la divergencia entre el nombre mostrado y el dominio remitente real."
        ),

        "m5_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Según la especificación RFC 3986, una URL sigue una jerarquía estricta: `esquema://usuario@subdominio.dominio_registrable.tld:puerto/ruta?consulta#fragmento`. La autoridad real que atiende la conexión siempre se lee de derecha a izquierda inmediatamente antes de la primera barra `/` (el dominio registrable + TLD, por ejemplo `alerta-segura.xyz`), sin importar cuántos subdominios engañosos aparezcan a la izquierda (`mibanco.com.login.alerta-segura.xyz`). Además, el typosquatting y los ataques homógrafos IDN (Punycode `xn--...`) sustituyen caracteres visualmente parecidos (`rn` por `m`, `I` por `l`, o letras cirílicas).",
            securityRiskOriginParagraph = "La mayoría de usuarios lee las URLs de izquierda a derecha y confía automáticamente en el candado HTTPS. Sin embargo, cualquier tercero puede obtener un certificado TLS gratuito válido para un dominio falso como `banco-seguridad-login.xyz`: el candado solo cifra el túnel hacia el sitio falso, no certifica que pertenezca al banco real.",
            exchangeFlowSteps = listOf(
                "El navegador analiza la URL dividiéndola en esquema (`https`), autoridad (`host`), ruta (`/verify`) y parámetros (`?token=...`).",
                "Extrae el dominio registrable exacto a la izquierda de la primera `/` y lo consulta vía DNS para obtener la IP destino.",
                "Si la URL contiene `@` (ej. `https://mibanco.com@sitio-falso.xyz`), el navegador ignora lo anterior al `@` como credencial y conecta a `sitio-falso.xyz`.",
                "El auditor comprueba con `curl -I` (sin seguir redirecciones ciegamente) y `nslookup` a dónde redirige realmente un enlace acortado."
            ),
            secureIndicator = "Dominio registrable coincide exactamente letra por letra con la entidad oficial, sin subdominios extraños, sin `@` ni Punycode inesperado y con HTTPS válido.",
            exposedIndicator = "Dominio real oculto tras múltiples subdominios (`banco.com.cuenta.xyz`), caracteres sustituidos (`paypaI.com`, `g00gle`), acortadores opacos o rutas en HTTP.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección segura de redirecciones sin abrir el navegador",
                    command = "curl -I https://acortador.ejemplo/x9k2",
                    purpose = "Lee la cabecera `Location:` devuelta por un enlace acortado (HTTP 301/302) sin ejecutar JavaScript ni cargar la página destino."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Resolución DNS y auditoría de certificado del dominio destino",
                    command = "nslookup login.banco-alerta.xyz && openssl s_client -connect ejemplo.com:443 -servername ejemplo.com </dev/null 2>/dev/null | openssl x509 -noout -subject -issuer",
                    purpose = "Verifica la IP destino y qué dominio exacto figura en el certificado TLS antes de confiar en un enlace."
                )
            ),
            sampleTerminalOutput = """HTTP/1.1 302 Found
Location: https://mibanco.com.verificacion.alerta-login.xyz/auth
[ANÁLISIS] Dominio registrable real: alerta-login.xyz (NO mibanco.com)
[ANÁLISIS] Subdominio señuelo: mibanco.com.verificacion""",
            outputInterpretations = listOf(
                OutputLineInterpretation("HTTP/1.1 302 Found", "Indica redirección temporal: el enlace visible te enviará a otro servidor distinto."),
                OutputLineInterpretation("Location: https://mibanco.com.verificacion.alerta-login.xyz/auth", "El verdadero propietario del sitio es `alerta-login.xyz`, justo antes de `/auth`."),
                OutputLineInterpretation("https:// presente en dominio falso", "Recuerda que HTTPS cifra el tráfico hacia `alerta-login.xyz`, pero NO valida que sea tu banco.")
            ),
            documentedAuditCase = "Campaña real de phishing con Punycode/IDN: atacantes registraron un dominio usando caracteres cirílicos idénticos a la marca legítima y obtuvieron un certificado TLS válido. Los navegadores modernos mitigan esto mostrando la forma `xn--...` y los gestores de contraseñas se negaron a autocompletar porque el dominio real no coincidía.",
            hardeningConfigSnippet = """# Regla de análisis de URL en 3 pasos antes de hacer clic
1. Localiza la primera barra '/' tras 'https://'.
2. Lee las 2 últimas etiquetas a la izquierda de esa barra (dominio.tld).
3. Ante enlaces acortados, inspecciona la cabecera Location con 'curl -I' sin abrir en navegador.""",
            verificationCommand = "curl -I http://portal-auditoria.lab && nslookup casita.local",
            verificationExpectedResult = "Permite inspeccionar cabeceras `Location:` y resolución DNS de forma segura sin ejecutar código cliente."
        ),

        "m5_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Para remediar la falta de autenticación nativa en SMTP, el correo moderno depende de tres registros DNS complementarios: **SPF** (registro TXT que enumera qué direcciones IP o servidores están autorizados a enviar correo en nombre del dominio), **DKIM** (firma criptográfica RSA/Ed25519 insertada en la cabecera `DKIM-Signature` del correo y verificable con la clave pública publicada en DNS bajo `<selector>._domainkey.dominio`), y **DMARC** (`_dmarc.dominio`, política que exige alineación entre el dominio visible `From:` y SPF/DKIM, indicando qué hacer si fallan: `p=none`, `p=quarantine` o `p=reject`).",
            securityRiskOriginParagraph = "Cuando un dominio carece de DMARC o lo deja permanentemente en `p=none` (solo monitoreo) o con SPF permisivo (`~all` o `+all`), cualquier servidor en Internet puede falsificar exactamente la dirección corporativa (`facturacion@empresa.com`) y entregar correos fraudulentos directamente en la bandeja de entrada de clientes y empleados.",
            exchangeFlowSteps = listOf(
                "El servidor emisor envía el mensaje vía SMTP firmando cabeceras y cuerpo con su clave privada DKIM.",
                "El servidor receptor consulta el registro TXT SPF del dominio remitente para comprobar si la IP emisora está autorizada.",
                "El receptor descarga la clave pública DKIM desde DNS y verifica que el mensaje no fue alterado en tránsito.",
                "Finalmente evalúa la política `_dmarc`: si SPF y DKIM fallan o no alinean con `From:` y la política es `p=reject`, el correo falso es rechazado automáticamente."
            ),
            secureIndicator = "Registro SPF finalizado en `-all`, firma DKIM válida de 2048 bits y política `_dmarc` en `v=DMARC1; p=reject; adkim=s; aspf=s;` con reportes `rua=`.",
            exposedIndicator = "Ausencia de registro `_dmarc`, política estancada en `p=none` o SPF con `?all` / `+all` permitiendo suplantación exacta del dominio.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Auditoría de registros SPF y DMARC de un dominio",
                    command = "nslookup -type=txt _dmarc.ejemplo.com",
                    purpose = "Consulta la política DMARC publicada en DNS para verificar si el dominio rechaza (`p=reject`) o tolera (`p=none`) correos suplantados."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Inspección de resultados Authentication-Results en un correo",
                    command = "grep -iE 'Authentication-Results|spf=|dkim=|dmarc=' correo_muestra.eml",
                    purpose = "Comprueba el veredicto real emitido por el servidor receptor sobre SPF, DKIM y alineación DMARC."
                )
            ),
            sampleTerminalOutput = """Authentication-Results: mx.casalab.local;
    spf=fail (sender IP 203.0.113.77 not authorized) smtp.mailfrom=empresa.com;
    dkim=none;
    dmarc=fail (p=REJECT dis=REJECT) header.from=empresa.com""",
            outputInterpretations = listOf(
                OutputLineInterpretation("spf=fail (sender IP 203.0.113.77 not authorized)", "La IP que envió el correo no figura en el registro TXT SPF del dominio."),
                OutputLineInterpretation("dkim=none", "El mensaje carece de firma criptográfica válida del dominio legítimo."),
                OutputLineInterpretation("dmarc=fail (p=REJECT dis=REJECT)", "La política estricta `p=reject` bloqueó el correo suplantado antes de llegar al buzón.")
            ),
            documentedAuditCase = "Auditoría de correo corporativo en despacho contable: durante meses recibieron quejas de clientes por facturas falsas enviadas desde su propio dominio exacto. Tenían SPF en `~all` y no existía registro `_dmarc`. Al desplegar DKIM + DMARC gradual (`none` -> `quarantine` -> `reject`), la suplantación cayó a cero.",
            hardeningConfigSnippet = """# Registros DNS defensivos recomendados para correo electrónico
@       IN TXT "v=spf1 include:_spf.proveedor-oficial.com -all"
_dmarc  IN TXT "v=DMARC1; p=reject; sp=reject; pct=100; rua=mailto:dmarc@empresa.com"""",
            verificationCommand = "dig +short TXT _dmarc.ejemplo.com && dig +short TXT ejemplo.com",
            verificationExpectedResult = "Devuelve un único registro SPF terminado en `-all` y un registro DMARC con `p=reject` (o `p=quarantine`)."
        ),

        "m5_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "El Smishing (phishing por SMS) y el QRishing (phishing mediante códigos QR) explotan la opacidad de los canales móviles. En redes celulares, el campo alfanumérico del remitente SMS (`Sender ID`) puede falsificarse mediante pasarelas SMS internacionales, agrupando un mensaje fraudulento dentro del mismo hilo visual donde antes llegaron avisos legítimos de tu banco o paquetería. Un código QR simplemente codifica texto plano (habitualmente una URL) en una matriz bidimensional que oculta por completo el dominio destino hasta que la cámara lo decodifica.",
            securityRiskOriginParagraph = "En pantallas pequeñas el navegador oculta gran parte de la URL y el usuario tiende a pulsar más rápido. Si además el enlace intenta descargar un paquete `.apk` fuera de Google Play o pide otorgar el permiso de Accesibilidad / lectura de SMS, una sola pulsación puede derivar en robo de credenciales bancarias y secuestro de códigos OTP.",
            exchangeFlowSteps = listOf(
                "El usuario recibe un SMS urgente de paquetería/banco o escanea un código QR pegado en un lugar público.",
                "El visor de cámara decodifica la cadena QR y muestra una vista previa del dominio antes de abrir el navegador.",
                "Si se visita una página fraudulenta, esta solicita datos de tarjeta o intenta descargar un archivo `.apk` de origen desconocido.",
                "Al verificar la URL previa, rechazar instalaciones `.apk` externas y consultar directamente la app oficial, el vector queda completamente neutralizado."
            ),
            secureIndicator = "Vista previa de URL del QR inspeccionada antes de abrir, 'Instalar apps desconocidas' desactivado en navegador/mensajería y consultas hechas desde la app oficial.",
            exposedIndicator = "Apertura automática de códigos QR sin revisar dominio, descarga de archivos `.apk` desde enlaces SMS o concesión de permisos de SMS/Accesibilidad a apps externas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Verificación de cabeceras y tipo de archivo de un enlace sospechoso",
                    command = "curl -I https://paqueteria-alerta.xyz/rastreo",
                    purpose = "Comprueba sin descargar ni ejecutar si la URL redirige a un formulario falso o sirve un archivo `application/vnd.android.package-archive` (.apk)."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría de configuración de seguridad móvil de fuentes desconocidas",
                    command = "cat permisos_app.xml | grep -iE 'SMS|ACCESSIBILITY|REQUEST_INSTALL'",
                    purpose = "Identifica permisos de alto riesgo habitualmente abusados por malware distribuido vía Smishing."
                )
            ),
            sampleTerminalOutput = """HTTP/1.1 200 OK
Content-Type: application/vnd.android.package-archive
Content-Disposition: attachment; filename="rastreo_paquete.apk"
[ALERTA CRÍTICA] Una empresa de paquetería legítima jamás exige instalar un .apk por SMS""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Content-Type: application/vnd.android.package-archive", "Confirma que el enlace no es una página de rastreo, sino un instalador Android (.apk)."),
                OutputLineInterpretation("filename=\"rastreo_paquete.apk\"", "Señuelo clásico de troyano bancario móvil (tipo FluBot)."),
                OutputLineInterpretation("Permisos RECEIVE_SMS / BIND_ACCESSIBILITY", "Combinación peligrosa que permitiría interceptar códigos bancarios y leer la pantalla.")
            ),
            documentedAuditCase = "Campaña masiva FluBot en Europa y Latinoamérica: miles de usuarios recibieron SMS anunciando un paquete retenido con un enlace que descargaba un `.apk` falso. Quienes tenían desactivada la instalación de orígenes desconocidos y verificaron su número de guía en la web oficial del transportista evitaron la infección.",
            hardeningConfigSnippet = """# Endurecimiento móvil anti-Smishing y anti-QRishing
1. Ajustes Android -> Apps -> Acceso especial -> Instalar apps desconocidas = DESACTIVADO (Navegador, WhatsApp, SMS).
2. Activar Google Play Protect con análisis de amenazas en vivo.
3. Usar escáner QR que muestre la URL completa y jamás abra enlaces automáticamente.""",
            verificationCommand = "grep -iE 'SMS|INSTALL_PACKAGES|ACCESSIBILITY' permisos_app.xml",
            verificationExpectedResult = "Detecta inmediatamente permisos críticos injustificados antes de instalar o auditar una aplicación."
        ),

        "m5_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "La autenticación multifactor (MFA) tradicional por SMS o códigos TOTP de 6 dígitos (RFC 6238) protege eficazmente contra contraseñas robadas, pero sigue siendo vulnerable a proxies inversos de phishing en tiempo real (AiTM) donde la víctima escribe el código en un dominio falso. En contraste, los autenticadores basados en **FIDO2 / WebAuthn (Passkeys y llaves de seguridad)** ejecutan criptografía de clave pública ligada criptográficamente al origen exacto (`Origin` / `rpId`, por ejemplo `https://github.com`): el navegador firma el reto del servidor únicamente si el dominio real coincide, haciendo matemáticamente imposible reenviar la autenticación desde un sitio falso.",
            securityRiskOriginParagraph = "Reutilizar una misma contraseña en múltiples servicios implica que una sola filtración (Credential Stuffing) compromete todas tus cuentas. Y depender únicamente de SMS para 2FA expone al riesgo de duplicación de tarjeta SIM (SIM Swapping) o captura en tiempo real.",
            exchangeFlowSteps = listOf(
                "El servidor envía un desafío criptográfico aleatorio (`challenge`) junto con su identificador de dominio (`rpId`).",
                "El navegador o sistema operativo valida el dominio real de la barra de direcciones y lo pasa al autenticador (Passkey / llave FIDO2).",
                "Si el usuario abrió por error un sitio falso (`github-login.xyz`), el `rpId` no coincide y el autenticador/gestor de contraseñas se niega automáticamente a firmar o autocompletar.",
                "En el sitio legítimo, el usuario desbloquea con biometría local y el dispositivo devuelve la firma digital sin que la clave privada salga jamás del teléfono."
            ),
            secureIndicator = "Passkeys/FIDO2 habilitados en cuentas críticas, gestor de contraseñas con claves únicas de 16+ caracteres por sitio y códigos de respaldo guardados offline.",
            exposedIndicator = "Contraseñas repetidas entre correo, banco y redes sociales, ausencia de MFA o dependencia exclusiva de SMS sin bloqueo de SIM.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Auditoría de política MFA y requisitos de contraseña",
                    command = "cat mfa_policy.conf",
                    purpose = "Verifica qué factores de autenticación son obligatorios y si las contraseñas débiles están bloqueadas."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Evaluación automática de entropía con Python",
                    command = "python3 check_pass.py",
                    purpose = "Mide matemáticamente en bits la fortaleza de contraseñas frente a ataques de diccionario y fuerza bruta."
                )
            ),
            sampleTerminalOutput = """mfa_mode=FIDO2_PASSKEY_PREFERRED
fallback_totp=enabled
sms_otp=deprecated
password_reuse_check=strict
[OK] Autenticación vinculada a dominio (resistente a phishing)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("mfa_mode=FIDO2_PASSKEY_PREFERRED", "Prioriza autenticación criptográfica vinculada al origen real del sitio."),
                OutputLineInterpretation("sms_otp=deprecated", "Reduce la exposición a SIM Swapping e interceptación de mensajes."),
                OutputLineInterpretation("password_reuse_check=strict", "Impide reutilizar claves previamente comprometidas en otras plataformas.")
            ),
            documentedAuditCase = "Caso real en Cloudflare (2022): empleados recibieron una campaña sofisticada de phishing SMS con proxy inverso en tiempo real que capturó contraseñas y códigos TOTP; sin embargo, ningún atacante pudo entrar porque todos los empleados usaban llaves FIDO2 vinculadas criptográficamente al dominio oficial.",
            hardeningConfigSnippet = """# Prioridad de factores de autenticación (de mayor a menor resistencia)
1. Passkeys / Llave física FIDO2-WebAuthn (resistente a phishing)
2. App autenticadora TOTP (Google Authenticator / Aegis / Ente)
3. Gestor de contraseñas cifrado (autocompletado vinculado a dominio real)
4. Evitar SMS OTP siempre que exista alternativa FIDO2 o TOTP""",
            verificationCommand = "cat mfa_policy.conf && python3 check_pass.py",
            verificationExpectedResult = "Confirma política MFA activa con preferencia FIDO2/TOTP y rechazo automático de contraseñas con baja entropía."
        ),

        // =====================================================================
        // MÓDULO 6: SEGURIDAD WEB (SQLi Y XSS)
        // =====================================================================
        "m6_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "HTTP es un protocolo sin estado basado en pares petición-respuesta: cada solicitud incluye método (`GET`, `POST`, `PUT`, `DELETE`, `HEAD`), ruta, versión y cabeceras (`Host`, `Cookie`, `User-Agent`). Para mantener sesiones iniciadas, el servidor entrega una cabecera `Set-Cookie: session_id=...` con atributos de seguridad críticos: `HttpOnly` (impide que JavaScript lea la cookie vía `document.cookie`), `Secure` (solo permite enviarla por túnel HTTPS/TLS) y `SameSite=Strict` o `Lax` (bloquea su envío automático en peticiones cruzadas CSRF).",
            securityRiskOriginParagraph = "Si una cookie de sesión se emite sin `HttpOnly`, cualquier fallo XSS permite robar el token de sesión en una línea de código; si carece de `Secure`, basta una sola petición en HTTP plano para que el token viaje visible en la red; y si le falta `SameSite`, sitios externos pueden forzar acciones autenticadas en nombre del usuario.",
            exchangeFlowSteps = listOf(
                "El navegador envía `POST /login` sobre HTTPS con las credenciales del usuario en el cuerpo cifrado.",
                "El servidor valida el usuario y responde `HTTP/1.1 302 Found` junto con `Set-Cookie: session_id=<token_aleatorio>; HttpOnly; Secure; SameSite=Strict`.",
                "En peticiones siguientes, el navegador adjunta automáticamente `Cookie: session_id=...` solo cuando el protocolo es HTTPS y el origen coincide.",
                "Si el servidor detecta una cookie alterada o expirada, responde `401 Unauthorized` o `403 Forbidden` y exige nueva autenticación."
            ),
            secureIndicator = "Transporte exclusivo HTTPS (TLS 1.3), cookies con `HttpOnly; Secure; SameSite=Strict` y tokens de sesión aleatorios de >=128 bits.",
            exposedIndicator = "Cookies `session_id` sin `HttpOnly` ni `Secure`, identificadores secuenciales predecibles (`session=1001`) o cabeceras exponiendo versiones exactas del servidor.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de cabeceras y cookies de respuesta",
                    command = "curl -I http://portal-auditoria.lab/login",
                    purpose = "Muestra el código HTTP, cabeceras de servidor y atributos de `Set-Cookie` sin renderizar HTML."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Traza detallada de petición y respuesta HTTP",
                    command = "curl -v http://portal-auditoria.lab/login",
                    purpose = "Visualiza tanto las cabeceras enviadas por el cliente (`>`) como todas las cabeceras y banderas de cookie devueltas por el servidor (`<`)."
                )
            ),
            sampleTerminalOutput = """< HTTP/1.1 200 OK
< Set-Cookie: session_id=lab_102; Path=/   [FALTAN HttpOnly, Secure, SameSite]
< Server: nginx/1.18.0 (Ubuntu)            [Expone versión exacta]""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Set-Cookie: session_id=lab_102; Path=/", "Cookie vulnerable: accesible desde JavaScript y transmitida incluso en HTTP plano."),
                OutputLineInterpretation("Server: nginx/1.18.0 (Ubuntu)", "Divulgación de banner que facilita buscar CVEs específicos de esa versión."),
                OutputLineInterpretation("Ausencia de SameSite", "Deja abierta la puerta a ataques Cross-Site Request Forgery (CSRF).")
            ),
            documentedAuditCase = "Auditoría en portal de reservas hoteleras: las cookies de sesión carecían de `Secure` y `HttpOnly`; al cargar una imagen secundaria por HTTP en una red Wi-Fi pública, el navegador envió automáticamente la cookie de sesión en texto plano, permitiendo secuestro de cuenta.",
            hardeningConfigSnippet = """# Configuración segura de cookies y ocultación de versión (Nginx / Backend)
server_tokens off;
Set-Cookie: session_id=<random_256bit>; Path=/; HttpOnly; Secure; SameSite=Strict; Max-Age=3600""",
            verificationCommand = "curl -v http://portal-auditoria.lab/login | grep -iE 'Set-Cookie|Server:'",
            verificationExpectedResult = "La línea `Set-Cookie` incluye explícitamente `HttpOnly`, `Secure` y `SameSite=Strict`."
        ),

        "m6_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Cuando una aplicación construye una consulta SQL concatenando texto del usuario directamente dentro de la cadena (`\"SELECT * FROM users WHERE user = '\" + input + \"'\"`), el motor de base de datos recibe una única cadena plana sin saber qué parte escribió el programador y qué parte vino del formulario. Al construir el Árbol de Sintaxis Abstracta (AST), comillas simples (`'`) o operadores lógicos introducidos en la entrada alteran la estructura gramatical de la consulta original, cambiando el significado de la cláusula `WHERE`.",
            securityRiskOriginParagraph = "La Inyección SQL (OWASP A03: Injection) figura entre los fallos más graves de la web porque otorga acceso directo a la capa de datos: puede eludir controles de autenticación, exfiltrar tablas completas con datos personales o alterar registros financieros. Además, mostrar mensajes crudos de error del motor (`SQLite/MySQL syntax error near ...`) confirma al auditor que la entrada no está aislada.",
            exchangeFlowSteps = listOf(
                "El usuario introduce una cadena con carácter delimitador (ej. `audit'`) en un campo de búsqueda o acceso.",
                "Un backend vulnerable concatena el texto dentro del comando SQL y lo envía al motor de base de datos para su compilación.",
                "El motor detecta una comilla sin cerrar o una nueva condición lógica y devuelve un error de sintaxis SQL (`500` con traza) o registros no previstos.",
                "En un backend seguro, la consulta se precompila con marcadores `?` antes de recibir el dato, tratando cualquier comilla como texto literal inofensivo."
            ),
            secureIndicator = "El motor recibe la estructura SQL separada de los parámetros (`WHERE nombre = ?`), sin errores SQL en pantalla y devolviendo únicamente coincidencias literales.",
            exposedIndicator = "Errores visibles como `SyntaxError: unrecognized token` o `You have an error in your SQL syntax`, o devolución de registros de todos los usuarios al ingresar comillas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Prueba diagnóstica de entrada no filtrada en entorno autorizado",
                    command = "curl -i \"http://portal-auditoria.lab/buscar?q=audit'\"",
                    purpose = "Comprueba si un carácter de comilla simple provoca un error de sintaxis SQL expuesto en el buscador del laboratorio."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Inspección estática de código backend para localizar concatenaciones",
                    command = "grep -rnE \"SELECT .*\\+|f\\\"SELECT|\\.format\\(\" app_portal.py",
                    purpose = "Detecta directamente en el código fuente las consultas SQL construidas inseguramente por concatenación o f-strings."
                )
            ),
            sampleTerminalOutput = """HTTP/1.1 500 Internal Server Error
[DB ERROR] sqlite3.OperationalError: unrecognized token: "'audit''"
Query ejecutada: SELECT id, titulo FROM articulos WHERE titulo LIKE '%audit'%'""",
            outputInterpretations = listOf(
                OutputLineInterpretation("HTTP/1.1 500 Internal Server Error", "El carácter `'` rompió la sintaxis de la consulta SQL en el servidor."),
                OutputLineInterpretation("sqlite3.OperationalError: unrecognized token", "Confirma concatenación directa y divulgación de información interna del motor de BD."),
                OutputLineInterpretation("WHERE titulo LIKE '%audit'%'", "Evidencia exacta de que el dato del usuario alteró la estructura del comando SQL.")
            ),
            documentedAuditCase = "Brecha documentada en portales de comercio electrónico (OWASP Top 10 A03): un único parámetro de búsqueda sin parametrizar permitió enumerar la estructura completa de tablas de clientes. Al reemplazar todas las consultas por Prepared Statements y desactivar trazas de error en producción, la vulnerabilidad se eliminó de raíz.",
            hardeningConfigSnippet = """# INCORRECTO (vulnerable a SQLi):
# cursor.execute(f"SELECT * FROM articulos WHERE titulo LIKE '%{q}%'")

# CORRECTO (Consulta Parametrizada / Prepared Statement):
cursor.execute("SELECT id, titulo FROM articulos WHERE titulo LIKE ?", (f"%{q}%",))""",
            verificationCommand = "curl -i \"http://portal-auditoria.lab/buscar?q=audit'\"",
            verificationExpectedResult = "Debe responder `HTTP/1.1 200 OK` con 0 resultados (tratando `audit'` como texto literal) y cero trazas de error SQL."
        ),

        "m6_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Las Consultas Parametrizadas (Prepared Statements) y los ORMs modernos resuelven la Inyección SQL a nivel de protocolo del motor de base de datos en dos fases separadas: primero el servidor envía únicamente la plantilla SQL con marcadores (`?` o `:param`) para que el motor compile y fije el Árbol de Sintaxis Abstracta (AST) definitivo; segundo, envía los valores del usuario en un canal de parámetros tipados. Dado que el AST ya está compilado, el motor jamás interpreta los datos como instrucciones SQL, aunque contengan comillas, `OR`, `UNION` o comentarios `--`.",
            securityRiskOriginParagraph = "Intentar defenderse de SQLi usando listas negras manuales (`replace(\"SELECT\", \"\")` o quitar espacios) siempre falla ante variaciones de mayúsculas, codificaciones o comentarios SQL. Adicionalmente, conectar la aplicación web con la cuenta superadministradora de la base de datos (`root`/`sa`) convierte cualquier fallo residual en compromiso total del servidor de datos.",
            exchangeFlowSteps = listOf(
                "La aplicación envía al motor SQL la plantilla fija `SELECT id, rol FROM usuarios WHERE email = ?` sin ningún dato del usuario.",
                "El motor compila el plan de ejecución y bloquea la estructura del AST.",
                "La aplicación envía el valor introducido por el usuario como parámetro aislado `(email_usuario,)`.",
                "El motor busca textualmente ese valor sin ejecutar ninguna sintaxis SQL contenida en él y devuelve el resultado seguro."
            ),
            secureIndicator = "100% de consultas parametrizadas (`?` / `$1` / ORM seguro), validación de tipos de entrada por lista blanca y cuenta de BD con principio de mínimo privilegio.",
            exposedIndicator = "Filtros artesanales con `.replace()` sobre cadenas concatenadas, `raw()` sin parámetros en ORM o usuario de base de datos con privilegios `DROP/SUPER`.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Auditoría de consultas seguras en el código fuente",
                    command = "cat portal_queries.py",
                    purpose = "Inspecciona si las funciones de consulta emplean marcadores parametrizados `?` o concatenación peligrosa."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Comprobación automatizada de uso seguro de parámetros",
                    command = "grep -n 'execute(' portal_queries.py",
                    purpose = "Lista cada invocación al motor SQL para verificar que el segundo argumento sea siempre una tupla de parámetros."
                )
            ),
            sampleTerminalOutput = """14: cursor.execute("SELECT id, nombre FROM usuarios WHERE id = ?", (user_id,))
22: cursor.execute("SELECT id, titulo FROM docs WHERE titulo LIKE ?", (f"%{termino}%",))
[OK] 2/2 consultas utilizan Prepared Statements con tupla de parámetros""",
            outputInterpretations = listOf(
                OutputLineInterpretation("WHERE id = ?, (user_id,)", "El marcador `?` y la tupla separada garantizan compilación segura del AST."),
                OutputLineInterpretation("WHERE titulo LIKE ?, (f\"%{termino}%\",)", "Incluso con comodines `LIKE`, los `%` se concatenan en el parámetro, nunca en la plantilla SQL."),
                OutputLineInterpretation("2/2 consultas parametrizadas", "Cobertura total sin puntos ciegos por concatenación.")
            ),
            documentedAuditCase = "Evaluación de código en fintech: un WAF filtraba palabras como `UNION SELECT`, pero una nueva ruta de reportes usaba `.format()` en SQL y pudo evadir el filtro. Migrar la capa de acceso a consultas parametrizadas estrictas eliminó por completo la dependencia de listas negras frágiles.",
            hardeningConfigSnippet = """# Capa segura de datos en Python (SQLite / PostgreSQL) + mínimo privilegio
def buscar_articulos(conn, termino: str):
    termino_limpio = termino.strip()[:60]
    sql = "SELECT id, titulo FROM articulos WHERE titulo LIKE ?"
    return conn.execute(sql, (f"%{termino_limpio}%",)).fetchall()""",
            verificationCommand = "grep -n 'execute(' portal_queries.py && curl -i \"http://portal-auditoria.lab/buscar?q=test'\"",
            verificationExpectedResult = "Todas las llamadas `execute` usan parámetros separados y las comillas devuelven `200 OK` limpio."
        ),

        "m6_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Cross-Site Scripting (XSS) ocurre cuando datos no confiables ingresan en el DOM HTML del navegador sin codificación contextual adecuada, haciendo que el motor del navegador los interprete como etiquetas ejecutables (`<script>`, `<img onerror=...>`, `javascript:`) en lugar de texto plano. Existen tres variantes principales: **Reflejado** (el texto viene en un parámetro URL y se imprime de inmediato), **Almacenado** (se guarda en base de datos, como un comentario, y afecta a todos los lectores) y **Basado en DOM** (ocurre en JavaScript del cliente al usar `innerHTML` en vez de `textContent`).",
            securityRiskOriginParagraph = "Un script inyectado vía XSS se ejecuta con el mismo origen (`Same-Origin Policy`) y privilegios que la sesión legítima de la víctima: puede leer tokens almacenados en `localStorage` o cookies sin `HttpOnly`, modificar formularios en pantalla o realizar peticiones autenticadas silenciosas en nombre del usuario.",
            exchangeFlowSteps = listOf(
                "El cliente envía texto con caracteres HTML especiales (`<`, `>`, `\"`, `'`) a través de un buscador o formulario de comentarios.",
                "Un servidor vulnerable inserta ese texto sin escapar directamente dentro de la plantilla HTML devuelta al navegador.",
                "Un servidor seguro transforma `<` en `&lt;`, `>` en `&gt;`, `&` en `&amp;` y `\"` en `&quot;` (HTML Output Encoding) y envía cabecera `Content-Security-Policy`.",
                "El navegador renderiza los caracteres literalmente como texto visible sin ejecutar ningún script."
            ),
            secureIndicator = "Escape contextual automático en plantillas, uso de `textContent` (nunca `innerHTML` con datos de usuario), `CSP` restrictiva y cookies `HttpOnly`.",
            exposedIndicator = "El navegador refleja literalmente etiquetas `<script>` o atributos `onerror=` sin codificar en `&lt;...&gt;` y no existe cabecera `Content-Security-Policy`.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Comprobación de escape HTML en respuesta HTTP",
                    command = "curl -s \"http://portal-auditoria.lab/buscar?q=<b>prueba</b>\" | grep -i prueba",
                    purpose = "Verifica si el servidor devolvió `&lt;b&gt;prueba&lt;/b&gt;` (escapado seguro) o `<b>prueba</b>` (sin escapar)."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría de políticas CSP y sumideros DOM peligrosos",
                    command = "curl -I http://portal-auditoria.lab | grep -i 'Content-Security-Policy'",
                    purpose = "Confirma si el servidor envía una política CSP que bloquee scripts en línea no autorizados como segunda línea de defensa."
                )
            ),
            sampleTerminalOutput = """# Respuesta segura tras escape HTML:
<p>Resultados para: &lt;b&gt;prueba&lt;/b&gt;</p>
Content-Security-Policy: default-src 'self'; script-src 'self'; object-src 'none'""",
            outputInterpretations = listOf(
                OutputLineInterpretation("&lt;b&gt;prueba&lt;/b&gt;", "Los delimitadores `<` y `>` fueron codificados a entidades HTML: el navegador solo dibuja texto."),
                OutputLineInterpretation("script-src 'self'", "La cabecera CSP prohíbe ejecutar JavaScript en línea o cargado desde dominios externos."),
                OutputLineInterpretation("object-src 'none'", "Desactiva complementos heredados que históricamente facilitaban evasiones XSS.")
            ),
            documentedAuditCase = "Incidente en foro comunitario (XSS Almacenado): un campo de biografía permitía guardar HTML sin sanitizar; cada administrador que abría ese perfil ejecutaba código no deseado en su navegador. Activar auto-escape en el motor de plantillas + CSP `script-src 'self'` + cookies `HttpOnly` cerró completamente el vector.",
            hardeningConfigSnippet = """# Escape HTML seguro en Python + Política CSP en servidor web
import html
texto_seguro = html.escape(entrada_usuario, quote=True)

# Cabecera HTTP recomendada:
Content-Security-Policy: default-src 'self'; script-src 'self'; base-uri 'self'; frame-ancestors 'none'""",
            verificationCommand = "curl -s \"http://portal-auditoria.lab/buscar?q=<b>test</b>\" | grep '&lt;b&gt;'",
            verificationExpectedResult = "La salida muestra `&lt;b&gt;test&lt;/b&gt;` escapado y `curl -I` confirma la presencia de `Content-Security-Policy`."
        ),

        "m6_l5" to LessonDeepStudyContent(
            technicalMechanismParagraph = "La defensa en profundidad web se construye mediante cabeceras HTTP de seguridad que instruyen directamente al navegador cómo proteger la sesión del usuario: **Strict-Transport-Security (HSTS)** obliga al navegador a usar únicamente HTTPS evitando ataques SSL Strip; **Content-Security-Policy (CSP)** define la lista blanca de orígenes autorizados para scripts, estilos e imágenes; **X-Frame-Options: DENY** (y `frame-ancestors 'none'`) impide incrustar el sitio en `<iframe>` ocultos (Clickjacking); **X-Content-Type-Options: nosniff** bloquea la reinterpretación MIME; y los tokens **CSRF + SameSite** validan que las acciones de escritura provengan realmente de tu interfaz.",
            securityRiskOriginParagraph = "Un sitio web puede tener un código backend limpio y aun así sufrir secuestro de clics (Clickjacking), degradación de HTTPS a HTTP en Wi-Fi públicos o carga de scripts comprometidos de terceros si omite estas cabeceras defensivas en Nginx, Apache o el balanceador.",
            exchangeFlowSteps = listOf(
                "El navegador solicita `GET /login` al servidor web.",
                "El servidor responde incluyendo el bloque endurecido de cabeceras (`HSTS`, `CSP`, `X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy`).",
                "El navegador memoriza HSTS durante `max-age` segundos y activa el sandbox de CSP antes de ejecutar cualquier recurso de la página.",
                "Si un sitio externo intenta incrustar el panel en un `<iframe>` transparente o forzar un envío sin token CSRF, el navegador y el servidor lo bloquean."
            ),
            secureIndicator = "Presencia simultánea de `Strict-Transport-Security`, `Content-Security-Policy`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff` y `Referrer-Policy: no-referrer`.",
            exposedIndicator = "Ausencia de HSTS, CSP y X-Frame-Options en la respuesta de `curl -I`, permitiendo incrustación en iframes y conexiones degradadas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Auditoría rápida de cabeceras de seguridad HTTP",
                    command = "curl -I http://portal-auditoria.lab/login",
                    purpose = "Inspecciona en una sola vista qué cabeceras defensivas están presentes y cuáles faltan en la respuesta."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Filtrado directo de las 5 cabeceras críticas de endurecimiento",
                    command = "curl -sI http://portal-auditoria.lab/login | grep -iE 'Strict-Transport|Content-Security|X-Frame|X-Content-Type|Referrer-Policy'",
                    purpose = "Genera un checklist limpio de cumplimiento de cabeceras OWASP listo para adjuntar en un reporte técnico."
                )
            ),
            sampleTerminalOutput = """Strict-Transport-Security: max-age=31536000; includeSubDomains
Content-Security-Policy: default-src 'self'; frame-ancestors 'none'
X-Frame-Options: DENY
X-Content-Type-Options: nosniff
Referrer-Policy: strict-origin-when-cross-origin""",
            outputInterpretations = listOf(
                OutputLineInterpretation("Strict-Transport-Security: max-age=31536000", "Bloquea conexiones HTTP inseguras durante 1 año completo en el navegador."),
                OutputLineInterpretation("X-Frame-Options: DENY + frame-ancestors 'none'", "Doble protección contra Clickjacking en navegadores modernos y legados."),
                OutputLineInterpretation("X-Content-Type-Options: nosniff", "Impide que un archivo subido como texto o imagen sea ejecutado como script.")
            ),
            documentedAuditCase = "Prueba de seguridad en panel administrativo SaaS: aunque el login era seguro, faltaba `X-Frame-Options` y `frame-ancestors`. El equipo auditor demostró que un iframe transparente superpuesto podía inducir a un administrador autenticado a pulsar 'Aprobar usuario' sin verlo. Añadir el bloque estándar de 5 cabeceras en Nginx corrigió el problema en 5 minutos.",
            hardeningConfigSnippet = """# Bloque estándar de cabeceras seguras en Nginx
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
add_header Content-Security-Policy "default-src 'self'; script-src 'self'; frame-ancestors 'none';" always;
add_header X-Frame-Options "DENY" always;
add_header X-Content-Type-Options "nosniff" always;
add_header Referrer-Policy "strict-origin-when-cross-origin" always;""",
            verificationCommand = "curl -v http://portal-auditoria.lab/login",
            verificationExpectedResult = "Las cabeceras `HSTS`, `CSP`, `X-Frame-Options`, `X-Content-Type-Options` y `Set-Cookie` endurecida figuran en la respuesta."
        )
    )
}
