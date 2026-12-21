package com.example.data.curriculum

import com.example.model.CommandVariantGuide
import com.example.model.LessonDeepStudyContent
import com.example.model.OutputLineInterpretation

/**
 * Contenido técnico profundo para los 4 bloques de estudio del Módulo 9
 * (Seguridad Móvil y Auditoría Android - 4 lecciones: m9_l1..m9_l4).
 */
object DeepStudyModule9 {

    fun getEntries(): Map<String, LessonDeepStudyContent> = mapOf(
        "m9_l1" to LessonDeepStudyContent(
            technicalMechanismParagraph = "En Android cada aplicación se ejecuta dentro de un sandbox aislado basado en un identificador de usuario Linux único (UID) y reglas SELinux. Para salir de ese aislamiento y acceder a recursos del teléfono (cámara, ubicación, contactos, SMS o superposición en pantalla), la app debe declarar permisos `<uses-permission>` en `AndroidManifest.xml`. Los permisos normales se otorgan al instalar, los permisos en tiempo de ejecución requieren consentimiento explícito del usuario, y los permisos especiales como `BIND_ACCESSIBILITY_SERVICE`, `SYSTEM_ALERT_WINDOW` o `REQUEST_INSTALL_PACKAGES` exigen habilitación manual en Ajustes porque otorgan visibilidad amplia sobre la interfaz.",
            securityRiskOriginParagraph = "El riesgo surge cuando una aplicación solicita permisos desproporcionados para su función real (por ejemplo, una calculadora o linterna solicitando lectura de SMS y servicio de Accesibilidad). Otorgar Accesibilidad o instalación de paquetes a una app no verificada rompe la separación visual entre aplicaciones, permitiendo leer contenido en pantalla o realizar pulsaciones sin supervisión del dueño.",
            exchangeFlowSteps = listOf(
                "Al instalar un paquete `.apk`, el gestor de paquetes de Android (`PackageManager`) lee el archivo `AndroidManifest.xml` y registra los permisos declarados.",
                "Antes de ejecutar una acción protegida, el sistema verifica si el UID de la aplicación posee la concesión activa.",
                "El auditor revisa `permisos_app.xml` (o el Panel de Privacidad de Android) aplicando el principio de mínimo privilegio para contrastar cada permiso contra la función declarada.",
                "Cualquier permiso innecesario (SMS, Accesibilidad, Ubicación en segundo plano) se revoca de inmediato y las apps no confiables se desinstalan."
            ),
            secureIndicator = "La aplicación solicita únicamente los permisos mínimos coherentes con su propósito, utiliza selectores del sistema sin permiso global (Photo Picker) y mantiene `Accesibilidad` y `Orígenes desconocidos` apagados.",
            exposedIndicator = "Una utilidad básica declara permisos críticos (`BIND_ACCESSIBILITY_SERVICE`, `READ_SMS`, `REQUEST_INSTALL_PACKAGES`) o proviene de un enlace externo fuera de tiendas verificadas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección del manifiesto de permisos de la app",
                    command = "cat permisos_app.xml",
                    purpose = "Lista todos los permisos declarados en el manifiesto XML del laboratorio para evaluar si son proporcionales a la app."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Filtrado automático de permisos críticos y especiales",
                    command = "grep -iE 'ACCESSIBILITY|SMS|INSTALL_PACKAGES|SYSTEM_ALERT' permisos_app.xml",
                    purpose = "Resalta en una sola línea los permisos de alto impacto que requieren revisión inmediata en auditoría OWASP MASVS."
                )
            ),
            sampleTerminalOutput = """<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_SMS" />               <!-- [ALTO RIESGO] -->
<uses-permission android:name="android.permission.BIND_ACCESSIBILITY_SERVICE" /> <!-- [CRÍTICO] -->""",
            outputInterpretations = listOf(
                OutputLineInterpretation("android.permission.INTERNET", "Permiso normal habitual; aceptable si la app requiere conectividad legítima."),
                OutputLineInterpretation("android.permission.READ_SMS", "Permiso sensible; injustificado en apps que no sean de mensajería predeterminada."),
                OutputLineInterpretation("BIND_ACCESSIBILITY_SERVICE", "Permiso especial de máximo impacto: solo debe activarse para herramientas reales de accesibilidad.")
            ),
            documentedAuditCase = "Auditoría OWASP Mobile en aplicaciones de utilidades descargadas fuera de tiendas oficiales: se detectaron aplicaciones de lector PDF que solicitaban servicio de Accesibilidad y lectura de notificaciones. Restringir instalaciones externas y auditar permisos especiales en Ajustes cerró por completo el riesgo.",
            hardeningConfigSnippet = """# Checklist de mínimo privilegio en Android (OWASP MASVS-PLATFORM)
1. Revisar Ajustes -> Privacidad -> Gestor de permisos (Ubicación, Cámara, Micrófono, SMS).
2. Ajustes -> Accesibilidad -> Verificar que ninguna app no reconocida esté activa.
3. Mantener Google Play Protect activo y desactivar 'Instalar apps desconocidas'.""",
            verificationCommand = "grep -iE 'ACCESSIBILITY|SMS|INSTALL_PACKAGES' permisos_app.xml",
            verificationExpectedResult = "Permite identificar y documentar en segundos cada permiso sobredimensionado para solicitar su eliminación o revocación."
        ),

        "m9_l2" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Android provee almacenamiento privado por aplicación bajo `/data/data/<paquete>/` (`SharedPreferences`, bases SQLite y archivos internos) y almacenamiento compartido externo. Aunque el directorio privado está protegido por el sandbox Linux frente a otras apps en dispositivos sin privilegios elevados, almacenar tokens de sesión, contraseñas o claves API en texto plano dentro de `SharedPreferences`, registros `Logcat` o copias de respaldo (`android:allowBackup=\"true\"`) expone esos datos ante respaldos sin cifrar o acceso físico. La arquitectura segura utiliza **Android Keystore** respaldado por hardware (TEE/StrongBox) junto con cifrado autenticado AES-256-GCM (DataStore cifrado / EncryptedSharedPreferences).",
            securityRiskOriginParagraph = "Dejar tokens JWT, claves privadas o datos personales sin cifrar en archivos XML locales, caché HTTP o logs de depuración viola OWASP Mobile M9 (Almacenamiento Inseguro de Datos). Si el dispositivo se pierde, se realiza un respaldo no cifrado o se depura la app en un entorno compartido, los secretos quedan inmediatamente legibles.",
            exchangeFlowSteps = listOf(
                "La aplicación recibe un token de sesión del servidor tras la autenticación del usuario.",
                "En un diseño inseguro, escribe el token directamente en `prefs.xml` en texto plano y deja `android:allowBackup=\"true\"` y `android:debuggable=\"true\"`.",
                "En un diseño endurecido, solicita al **Android Keystore** una llave maestra no exportable almacenada en hardware seguro y cifra el token con AES-256-GCM antes de persistirlo.",
                "Al cerrar sesión o caducar el token, la aplicación limpia los datos en memoria y elimina la entrada local."
            ),
            secureIndicator = "Credenciales y tokens cifrados mediante Android Keystore (AES-GCM), `android:allowBackup=\"false\"`, `android:debuggable=\"false\"` en producción y cero secretos impresos en Logcat.",
            exposedIndicator = "Tokens `Bearer`, contraseñas o claves API visibles en texto claro en archivos XML/JSON locales, copias de respaldo sin cifrar o volcados de log.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Auditoría de secretos en archivos de configuración local",
                    command = "grep -iE 'token|password|api_key|secret|allowBackup' app_storage.xml",
                    purpose = "Localiza rápidamente credenciales en texto claro o banderas de respaldo inseguro en archivos de almacenamiento de la app."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Verificación de permisos de archivo y cifrado en disco",
                    command = "ls -la app_storage.xml && chmod 600 app_storage.xml",
                    purpose = "Comprueba que los archivos locales sensibles solo sean legibles por el propietario (`-rw-------`)."
                )
            ),
            sampleTerminalOutput = """<string name="auth_token">eyJhbGciOiJIUzI1NiJ9.lab_plano</string>  <!-- [RIESGO M9] -->
<application android:allowBackup="true" android:debuggable="true" />  <!-- [RIESGO] -->
-rw------- 1 estudiante estudiante 418 app_storage.xml""",
            outputInterpretations = listOf(
                OutputLineInterpretation("auth_token en texto claro en XML", "Hallazgo OWASP M9: cualquier acceso al respaldo o directorio expone la sesión."),
                OutputLineInterpretation("android:allowBackup=\"true\"", "Permite extraer datos privados en copias de seguridad si no se definen reglas estrictas."),
                OutputLineInterpretation("android:debuggable=\"true\"", "Nunca debe estar activo en compilaciones de producción; facilita inspección en vivo.")
            ),
            documentedAuditCase = "Auditoría OWASP MASVS a app de fidelización minorista: el análisis estático reveló que el token de acceso permanente y el correo del cliente se guardaban en `SharedPreferences` en texto claro con `allowBackup=\"true\"`. Migrar a Android Keystore + `allowBackup=\"false\"` y eliminar trazas de Logcat cerró el hallazgo.",
            hardeningConfigSnippet = """<!-- AndroidManifest.xml endurecido para producción -->
<application
    android:allowBackup="false"
    android:debuggable="false"
    android:usesCleartextTraffic="false" />
<!-- Persistir tokens únicamente cifrados con Android Keystore (AES-256-GCM) -->""",
            verificationCommand = "grep -iE 'allowBackup|debuggable|usesCleartextTraffic' app_storage.xml",
            verificationExpectedResult = "Confirma `allowBackup=\"false\"`, `debuggable=\"false\"` y ausencia total de tokens en texto claro."
        ),

        "m9_l3" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Cuando un teléfono Android se conecta a una red Wi-Fi pública (aeropuerto, hotel, cafetería), el tráfico atraviesa un punto de acceso controlado por terceros donde pueden existir interceptores locales (MITM) o portales cautivos manipulados. Android protege la capa de transporte mediante **Network Security Configuration** (`network_security_config.xml`), que permite prohibir globalmente tráfico HTTP sin cifrar (`cleartextTrafficPermitted=\"false\"`), exigir TLS 1.2/1.3 y opcionalmente configurar **Certificate Pinning** (fijar el hash SHA-256 de la clave pública del servidor esperado para rechazar certificados emitidos por autoridades no previstas).",
            securityRiskOriginParagraph = "Si una app permite `usesCleartextTraffic=\"true\"`, desactiva la validación del `TrustManager` (aceptando cualquier certificado autofirmado) o confía en certificados de usuario sin control, cualquier observador en un Wi-Fi abierto puede interceptar peticiones, leer cookies o modificar respuestas API en tránsito.",
            exchangeFlowSteps = listOf(
                "La aplicación móvil abre una conexión HTTPS (TCP/443) hacia la API del servidor sobre una red Wi-Fi pública.",
                "El servidor presenta su cadena de certificados X.509; Android verifica firma CA, fecha de vigencia y coincidencia del nombre de dominio (HostnameVerifier).",
                "Si la app implementa `pin-set` (Certificate Pinning), compara el hash SHA-256 de la clave pública recibida contra los pines configurados (incluyendo siempre un pin de respaldo).",
                "Ante cualquier discrepancia o intento de conexión HTTP plano, la app aborta la conexión antes de transmitir credenciales."
            ),
            secureIndicator = "`cleartextTrafficPermitted=\"false\"`, TLS 1.3 obligatorio, validación estricta de certificados del sistema, DNS Privado (DoT) y VPN confiable en redes abiertas.",
            exposedIndicator = "Peticiones en `http://`, `TrustManager` personalizado que acepta todos los certificados, o aceptación silenciosa de errores SSL.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Inspección de tráfico de red para detectar conexiones sin cifrar",
                    command = "tcpdump -i wlan0",
                    purpose = "Observa en el laboratorio si la comunicación de una app viaja cifrada (TLSv1.3 en 443) o expuesta en HTTP plano (80)."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Extracción del pin SHA-256 del certificado para Network Security Config",
                    command = "openssl x509 -in cert_portal.pem -pubkey -noout | openssl pkey -pubin -outform der | openssl dgst -sha256 -binary | base64",
                    purpose = "Calcula la huella exacta de la clave pública SPKI utilizada para configurar Certificate Pinning seguro en Android."
                )
            ),
            sampleTerminalOutput = """14:20:05 IP 192.168.1.15.49210 > 192.168.1.254.443: TLSv1.3 Application Data [SEGURO]
network_security_config.xml -> cleartextTrafficPermitted="false"
Pin SPKI SHA-256 verificado correctamente (con pin de respaldo configurado)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("TLSv1.3 Application Data", "Confirma cifrado moderno extremo a extremo entre la app y el servidor."),
                OutputLineInterpretation("cleartextTrafficPermitted=\"false\"", "Impide a nivel de sistema operativo que la app envíe accidentalmente tráfico por HTTP."),
                OutputLineInterpretation("Pin de respaldo configurado", "Buena práctica indispensable para poder rotar certificados sin bloquear a los usuarios.")
            ),
            documentedAuditCase = "Auditoría móvil de app de salud: aunque el inicio de sesión usaba HTTPS, el módulo de descarga de resultados seguía apuntando a una URL `http://` heredada porque `cleartextTrafficPermitted` estaba en `true`. Bloquear tráfico en claro en `network_security_config.xml` detectó y eliminó de inmediato el enlace inseguro.",
            hardeningConfigSnippet = """<!-- res/xml/network_security_config.xml -->
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>""",
            verificationCommand = "openssl x509 -in cert_portal.pem -noout -dates -subject && tcpdump -i wlan0",
            verificationExpectedResult = "Certificado vigente, dominio coincidente y 100% de tráfico saliente sobre TLS sin datos legibles en texto plano."
        ),

        "m9_l4" to LessonDeepStudyContent(
            technicalMechanismParagraph = "Android Debug Bridge (ADB) es una interfaz cliente-servidor destinada a desarrolladores que permite depurar aplicaciones, instalar paquetes y leer registros del sistema a través de USB o red (`ADB over Wi-Fi`, puerto TCP 5555). Desde Android 4.2.2, ADB exige autorización explícita mediante clave pública RSA (diálogo con huella digital del equipo anfitrión), y los puertos USB modernos negocian simultáneamente líneas de energía (`VBUS/GND`) y líneas de datos (`D+/D-` o líneas SuperSpeed en USB-C).",
            securityRiskOriginParagraph = "Dejar activada permanentemente la **Depuración USB**, la **Depuración inalámbrica** o el modo de transferencia de archivos por defecto expone el teléfono si se conecta a un puerto USB público manipulado (riesgo conocido como *Juice Jacking*) o a una computadora compartida donde previamente se marcó 'Permitir siempre desde este equipo'.",
            exchangeFlowSteps = listOf(
                "Al conectar el cable USB a un puerto externo, el controlador USB del teléfono solicita modo de conexión (solo carga frente a transferencia de datos/ADB).",
                "Si la Depuración USB está apagada y el teléfono está bloqueado en modo 'Solo carga', las líneas de datos quedan deshabilitadas lógicamente.",
                "Si un desarrollador usó ADB temporalmente en su propio equipo, debe revocar autorizaciones antiguas y apagar Opciones de Desarrollador al finalizar.",
                "Al viajar o usar estaciones públicas, conectar el cargador propio a la toma eléctrica de pared o usar un bloqueador físico de datos USB elimina cualquier comunicación de datos."
            ),
            secureIndicator = "Depuración USB y Depuración inalámbrica desactivadas, modo USB por defecto en 'Sin transferencia de datos (Solo carga)' y autorizaciones ADB antiguas revocadas.",
            exposedIndicator = "Depuración USB activa todo el tiempo, puerto ADB sobre red (`5555/tcp`) abierto en Wi-Fi compartido o aceptación automática en computadoras ajenas.",
            commandVariants = listOf(
                CommandVariantGuide(
                    levelLabel = "Uso Básico",
                    title = "Comprobación de estado de depuración y dispositivos ADB",
                    command = "adb devices",
                    purpose = "Verifica en un entorno de desarrollo propio qué equipos tienen sesiones ADB autorizadas o pendientes."
                ),
                CommandVariantGuide(
                    levelLabel = "Uso Avanzado",
                    title = "Auditoría de exposición de puerto ADB inalámbrico en la red local",
                    command = "nmap -p 5555 192.168.1.15",
                    purpose = "Comprueba que el teléfono (`192.168.1.15`) NO tenga abierto el puerto TCP 5555 de depuración ADB por red."
                )
            ),
            sampleTerminalOutput = """PORT     STATE  SERVICE
5555/tcp closed freeciv (adb-wireless)
[OK] Depuración inalámbrica ADB desactivada en 192.168.1.15
[OK] Modo USB predeterminado: Solo carga (Sin transferencia de datos)""",
            outputInterpretations = listOf(
                OutputLineInterpretation("5555/tcp closed", "Confirma que ningún tercero en la red Wi-Fi puede intentar conectarse por ADB inalámbrico."),
                OutputLineInterpretation("Modo USB: Solo carga", "Previene intercambio involuntario de archivos o comandos al cargar el teléfono."),
                OutputLineInterpretation("Revocar autorizaciones de depuración USB", "Invalida cualquier clave RSA aprobada anteriormente en computadoras que ya no usas.")
            ),
            documentedAuditCase = "Evaluación de seguridad física en aeropuerto y oficinas abiertas: equipos de prueba corporativos olvidados con Depuración USB y ADB Wi-Fi activos fueron detectados en la misma red inalámbrica en el puerto 5555. Desactivar Depuración USB fuera de horario de desarrollo y distribuir bloqueadores de datos USB eliminó completamente el riesgo.",
            hardeningConfigSnippet = """# Endurecimiento físico y USB en Android
1. Ajustes -> Sistema -> Opciones de desarrollador -> Depuración por USB = DESACTIVADO.
2. Pulsar "Revocar autorizaciones de depuración por USB".
3. Ajustes -> Configuración USB predeterminada = "Sin transferencia de datos".
4. En espacios públicos: usar cargador propio en enchufe AC o bloqueador de datos USB.""",
            verificationCommand = "nmap -p 5555 192.168.1.15",
            verificationExpectedResult = "El puerto `5555/tcp` debe reportar `closed` o `filtered` confirmando que ADB por red está apagado."
        )
    )
}
