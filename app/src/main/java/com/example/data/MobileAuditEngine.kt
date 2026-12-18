package com.example.data

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.view.accessibility.AccessibilityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class PrivacyExposureLevel(val label: String) {
    LOW("Bajo"),
    MODERATE("Moderado"),
    HIGH("Alto"),
    CRITICAL("Crítico")
}

data class CriticalPermissionHit(
    val permissionName: String,
    val shortLabel: String,
    val weight: Int,
    val riskReason: String,
    val revokeAdvice: String
)

data class InstalledAppAuditItem(
    val appName: String,
    val packageName: String,
    val isSystemApp: Boolean,
    val isAccessibilityActive: Boolean,
    val grantedCriticalPermissions: List<CriticalPermissionHit>,
    val riskScore: Int,
    val riskLevel: PrivacyExposureLevel
)

data class InstalledAppsAuditReport(
    val totalScannedApps: Int,
    val userAppsCount: Int,
    val flaggedAppsCount: Int,
    val overallExposureScore: Int,
    val overallExposureLevel: PrivacyExposureLevel,
    val summaryAdvice: List<String>,
    val apps: List<InstalledAppAuditItem>
)

// --- Simulated APK Analysis Lab (OWASP Mobile) ---

data class ApkAuditFindingQuestion(
    val id: String,
    val stepTitle: String,
    val owaspTag: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val remediationCode: String
)

data class SimulatedApkCase(
    val appName: String,
    val packageName: String,
    val originNote: String,
    val manifestXml: String,
    val sourceCodeSnippet: String,
    val questions: List<ApkAuditFindingQuestion>
)

object MobileAuditEngine {

    private data class PermissionRule(
        val permission: String,
        val shortLabel: String,
        val weight: Int,
        val riskReason: String,
        val revokeAdvice: String
    )

    private val criticalRules: List<PermissionRule> = listOf(
        PermissionRule(
            permission = "android.permission.BIND_ACCESSIBILITY_SERVICE",
            shortLabel = "Accesibilidad",
            weight = 35,
            riskReason = "Puede leer lo que aparece en pantalla y simular toques sobre otras apps.",
            revokeAdvice = "Ve a Ajustes > Accesibilidad y desactiva esta app si no es indispensable."
        ),
        PermissionRule(
            permission = "android.permission.READ_SMS",
            shortLabel = "Leer SMS",
            weight = 30,
            riskReason = "Permite leer mensajes SMS incluyendo códigos de verificación bancaria (OTP).",
            revokeAdvice = "Revoca el permiso de SMS en Ajustes de la app salvo que sea tu app de mensajería."
        ),
        PermissionRule(
            permission = "android.permission.RECEIVE_SMS",
            shortLabel = "Recibir SMS",
            weight = 25,
            riskReason = "Intercepta mensajes de texto entrantes en tiempo real.",
            revokeAdvice = "Revoca el permiso de SMS si la app no gestiona mensajes de texto."
        ),
        PermissionRule(
            permission = "android.permission.ACCESS_BACKGROUND_LOCATION",
            shortLabel = "Ubicación 24/7",
            weight = 25,
            riskReason = "Rastrea tu ubicación GPS incluso cuando la aplicación está cerrada.",
            revokeAdvice = "Cambia Ubicación a 'Solo mientras se usa la app' o 'No permitir'."
        ),
        PermissionRule(
            permission = "android.permission.REQUEST_INSTALL_PACKAGES",
            shortLabel = "Instalar APKs",
            weight = 22,
            riskReason = "Permite lanzar la instalación de paquetes APK externos fuera de la tienda.",
            revokeAdvice = "Desactiva 'Instalar apps desconocidas' para esta app si no la usas para actualizar software confiable."
        ),
        PermissionRule(
            permission = "android.permission.RECORD_AUDIO",
            shortLabel = "Micrófono",
            weight = 16,
            riskReason = "Puede grabar audio ambiental mediante el micrófono del dispositivo.",
            revokeAdvice = "Configura Micrófono en 'Solo mientras se usa la app' o revócalo si no grabas voz."
        ),
        PermissionRule(
            permission = "android.permission.CAMERA",
            shortLabel = "Cámara",
            weight = 14,
            riskReason = "Permite capturar fotos o video con la cámara frontal y trasera.",
            revokeAdvice = "Deja el acceso en 'Preguntar siempre' o 'Solo en uso'."
        ),
        PermissionRule(
            permission = "android.permission.ACCESS_FINE_LOCATION",
            shortLabel = "GPS Preciso",
            weight = 12,
            riskReason = "Conoce tu ubicación exacta por satélite y redes Wi-Fi cercanas.",
            revokeAdvice = "Usa ubicación aproximada si la app no requiere navegación paso a paso."
        ),
        PermissionRule(
            permission = "android.permission.READ_CONTACTS",
            shortLabel = "Contactos",
            weight = 12,
            riskReason = "Accede a tu agenda completa de teléfonos y correos personales.",
            revokeAdvice = "Revoca Contactos en apps que no sean de comunicación."
        )
    )

    private val ruleByPermission = criticalRules.associateBy { it.permission }

    fun evaluateAppRisk(
        appName: String,
        packageName: String,
        isSystemApp: Boolean,
        grantedPermissions: Set<String>,
        isAccessibilityActive: Boolean
    ): InstalledAppAuditItem {
        val hits = mutableListOf<CriticalPermissionHit>()

        if (isAccessibilityActive) {
            val accRule = ruleByPermission.getValue("android.permission.BIND_ACCESSIBILITY_SERVICE")
            hits += CriticalPermissionHit(
                permissionName = accRule.permission,
                shortLabel = "Accesibilidad ACTIVA",
                weight = accRule.weight,
                riskReason = accRule.riskReason,
                revokeAdvice = accRule.revokeAdvice
            )
        }

        grantedPermissions.forEach { perm ->
            val rule = ruleByPermission[perm] ?: return@forEach
            if (perm == "android.permission.BIND_ACCESSIBILITY_SERVICE" && isAccessibilityActive) {
                return@forEach
            }
            hits += CriticalPermissionHit(
                permissionName = rule.permission,
                shortLabel = rule.shortLabel,
                weight = rule.weight,
                riskReason = rule.riskReason,
                revokeAdvice = rule.revokeAdvice
            )
        }

        val sortedHits = hits.sortedByDescending { it.weight }
        val rawScore = sortedHits.sumOf { it.weight }.coerceIn(0, 100)
        val level = scoreToLevel(rawScore)

        return InstalledAppAuditItem(
            appName = appName,
            packageName = packageName,
            isSystemApp = isSystemApp,
            isAccessibilityActive = isAccessibilityActive,
            grantedCriticalPermissions = sortedHits,
            riskScore = rawScore,
            riskLevel = level
        )
    }

    fun summarizeAuditReport(items: List<InstalledAppAuditItem>): InstalledAppsAuditReport {
        val userApps = items.filter { !it.isSystemApp }
        val flaggedUserApps = userApps.filter { it.grantedCriticalPermissions.isNotEmpty() }
        val highOrCriticalUser = userApps.count {
            it.riskLevel == PrivacyExposureLevel.HIGH || it.riskLevel == PrivacyExposureLevel.CRITICAL
        }
        val activeAccessibilityUser = userApps.count { it.isAccessibilityActive }
        val smsUser = userApps.count { app ->
            app.grantedCriticalPermissions.any { it.permissionName.contains("SMS") }
        }
        val bgLocationUser = userApps.count { app ->
            app.grantedCriticalPermissions.any { it.permissionName == "android.permission.ACCESS_BACKGROUND_LOCATION" }
        }

        val exposureScore = (
            (flaggedUserApps.size * 5) +
                (highOrCriticalUser * 15) +
                (activeAccessibilityUser * 25) +
                (smsUser * 12) +
                (bgLocationUser * 10)
            ).coerceIn(0, 100)

        val advice = mutableListOf<String>()
        if (activeAccessibilityUser > 0) {
            advice += "Tienes $activeAccessibilityUser app(s) de usuario con Servicio de Accesibilidad activo: verifica que sean 100% confiables."
        }
        if (smsUser > 0) {
            advice += "Se detectaron $smsUser app(s) con acceso a SMS: revoca este permiso en apps que no sean de mensajería para proteger códigos 2FA."
        }
        if (bgLocationUser > 0) {
            advice += "$bgLocationUser app(s) pueden leer tu ubicación 24/7: cámbialas a 'Solo mientras se usa la app'."
        }
        if (advice.isEmpty()) {
            advice += "Buen trabajo: no se detectaron combinaciones críticas en apps de usuario. Revisa periódicamente cámara y micrófono."
        }

        val sortedApps = items.sortedWith(
            compareByDescending<InstalledAppAuditItem> { !it.isSystemApp }
                .thenByDescending { it.riskScore }
                .thenBy { it.appName.lowercase() }
        )

        return InstalledAppsAuditReport(
            totalScannedApps = items.size,
            userAppsCount = userApps.size,
            flaggedAppsCount = flaggedUserApps.size,
            overallExposureScore = exposureScore,
            overallExposureLevel = scoreToLevel(exposureScore),
            summaryAdvice = advice,
            apps = sortedApps
        )
    }

    suspend fun scanInstalledApps(context: Context): InstalledAppsAuditReport = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val activeAccessibilityPackages = detectEnabledAccessibilityPackages(context)

        val packages: List<PackageInfo> = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }
        }.getOrDefault(emptyList())

        val auditedItems = packages.mapNotNull { pkgInfo ->
            val appInfo = pkgInfo.applicationInfo ?: return@mapNotNull null
            val packageName = pkgInfo.packageName ?: return@mapNotNull null
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val label = runCatching { pm.getApplicationLabel(appInfo).toString() }
                .getOrDefault(packageName)

            val granted = mutableSetOf<String>()
            val reqPerms = pkgInfo.requestedPermissions
            val reqFlags = pkgInfo.requestedPermissionsFlags
            if (reqPerms != null && reqFlags != null) {
                val count = minOf(reqPerms.size, reqFlags.size)
                for (i in 0 until count) {
                    val isGranted = (reqFlags[i] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                    if (isGranted) {
                        granted += reqPerms[i]
                    }
                }
            }

            // Special check for REQUEST_INSTALL_PACKAGES on own package or declared
            if (reqPerms != null && "android.permission.REQUEST_INSTALL_PACKAGES" in reqPerms) {
                val isSelfAllowed = packageName == context.packageName &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    runCatching { pm.canRequestPackageInstalls() }.getOrDefault(false)
                if (isSelfAllowed) {
                    granted += "android.permission.REQUEST_INSTALL_PACKAGES"
                }
            }

            evaluateAppRisk(
                appName = label,
                packageName = packageName,
                isSystemApp = isSystem,
                grantedPermissions = granted,
                isAccessibilityActive = packageName in activeAccessibilityPackages
            )
        }

        summarizeAuditReport(auditedItems)
    }

    private fun detectEnabledAccessibilityPackages(context: Context): Set<String> {
        return runCatching {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
                ?: return emptySet()
            val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            enabledServices.mapNotNull { it.resolveInfo?.serviceInfo?.packageName }.toSet()
        }.getOrDefault(emptySet())
    }

    fun scoreToLevel(score: Int): PrivacyExposureLevel = when {
        score >= 60 -> PrivacyExposureLevel.CRITICAL
        score >= 35 -> PrivacyExposureLevel.HIGH
        score >= 15 -> PrivacyExposureLevel.MODERATE
        else -> PrivacyExposureLevel.LOW
    }

    fun getSimulatedApkCase(): SimulatedApkCase = SimulatedApkCase(
        appName = "UltraCleaner Pro (APK Ficticio)",
        packageName = "com.fastclean.booster.free",
        originNote = "Muestra educativa 100% simulada enviada por un enlace sospechoso fuera de tienda oficial.",
        manifestXml = """
<?xml version="1.0" encoding="utf-8"?>
<manifest package="com.fastclean.booster.free">
    <!-- Permisos solicitados por un supuesto limpiador de caché -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.READ_SMS" />
    <uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />
    <uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />

    <application
        android:allowBackup="true"
        android:debuggable="true"
        android:usesCleartextTraffic="true">

        <service
            android:name=".HelperAccessibilityService"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"
            android:exported="true" />
    </application>
</manifest>
        """.trimIndent(),
        sourceCodeSnippet = """
// AuthStorage.kt (Código vulnerable simulado)
class AuthStorage(private val context: Context) {
    fun saveUserCredentials(email: String, password: String, jwt: String) {
        val prefs = context.getSharedPreferences("user_vault", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("email", email)
            .putString("raw_password", password)   // <-- ¡HALLAZGO 1!
            .putString("session_jwt", jwt)
            .apply()
        Log.d("UltraCleaner", "Login OK: " + email + " / " + password)
    }
}

// NetworkClient.kt (Tráfico sin cifrado)
val loginUrl = "http://api.fastclean-demo.local/v1/sync"  // <-- ¡HALLAZGO 2!
        """.trimIndent(),
        questions = listOf(
            ApkAuditFindingQuestion(
                id = "apk_q1_manifest",
                stepTitle = "Reto 1 · Auditoría de AndroidManifest.xml",
                owaspTag = "OWASP M1 / M6 · Permisos Abusivos",
                question = "Esta app dice ser solo un 'limpiador de caché'. ¿Qué combinación del AndroidManifest.xml representa el mayor riesgo de robo bancario y control del teléfono?",
                options = listOf(
                    "Solicitar READ_SMS + BIND_ACCESSIBILITY_SERVICE + REQUEST_INSTALL_PACKAGES sin ninguna justificación",
                    "Declarar la versión de XML utf-8 en la primera línea",
                    "Tener el nombre de paquete com.fastclean.booster.free"
                ),
                correctIndex = 0,
                explanation = "¡Exacto! Un limpiador jamás necesita leer tus SMS (códigos 2FA), activar Accesibilidad (leer contraseñas en pantalla) ni instalar otros APKs.",
                remediationCode = """<!-- AndroidManifest.xml Endurecido -->
<application
    android:allowBackup="false"
    android:debuggable="false"
    android:usesCleartextTraffic="false">
    <!-- Eliminar READ_SMS, ACCESS_BACKGROUND_LOCATION y AccessibilityService innecesarios -->
</application>"""
            ),
            ApkAuditFindingQuestion(
                id = "apk_q2_storage",
                stepTitle = "Reto 2 · Almacenamiento Inseguro en AuthStorage.kt",
                owaspTag = "OWASP M9 · Insecure Data Storage",
                question = "¿Dónde y cómo está exponiendo las contraseñas el código de AuthStorage.kt?",
                options = listOf(
                    "Guarda 'raw_password' en texto plano en SharedPreferences sin cifrar y además la imprime en Log.d()",
                    "Usa un nombre de clase llamado AuthStorage",
                    "Recibe un parámetro Context en el constructor"
                ),
                correctIndex = 0,
                explanation = "¡Correcto! Jamás se debe guardar una contraseña en texto plano en SharedPreferences ni escribirla en Logcat (accesible vía ADB).",
                remediationCode = """// AuthStorage.kt Seguro (Android Keystore + sin guardar contraseña)
fun saveSessionTokenSafely(encryptedToken: ByteArray, iv: ByteArray) {
    // 1. Nunca guardar la contraseña en texto plano ni imprimir secretos en Log.d()
    // 2. Cifrar el token con clave AES-256-GCM generada en AndroidKeyStore
    secureDataStore.saveCiphertext(encryptedToken, iv)
}"""
            ),
            ApkAuditFindingQuestion(
                id = "apk_q3_network",
                stepTitle = "Reto 3 · Tráfico Inseguro y MitM en NetworkClient.kt",
                owaspTag = "OWASP M5 · Insecure Communication",
                question = "¿Qué vulnerabilidad crítica combinan `usesCleartextTraffic=\"true\"` y `http://api.fastclean-demo.local/v1/sync`?",
                options = listOf(
                    "Permite tráfico HTTP en texto plano vulnerable a intercepción Man-in-the-Middle en Wi-Fi público",
                    "Hace que la pantalla se vea más oscura",
                    "Bloquea la carga de batería por cable USB"
                ),
                correctIndex = 0,
                explanation = "¡Perfecto! Usar HTTP sin cifrar permite que cualquiera en un Wi-Fi público lea los datos. Debe forzarse HTTPS (TLS 1.3), desactivar cleartext y aplicar Certificate Pinning.",
                remediationCode = """<!-- res/xml/network_security_config.xml -->
<network-security-config>
    <base-config cleartextTrafficPermitted="false" />
    <domain-config>
        <domain includeSubdomains="true">api.ejemplo-seguro.com</domain>
        <pin-set expiration="2027-12-31">
            <pin digest="SHA-256">Base64PinDelCertificadoOficial=</pin>
        </pin-set>
    </domain-config>
</network-security-config>"""
            )
        )
    )
}
