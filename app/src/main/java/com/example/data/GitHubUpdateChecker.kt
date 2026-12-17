package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

data class GitHubReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?,
    val publishedAt: String
)

sealed interface AppUpdateCheckState {
    data object Idle : AppUpdateCheckState
    data object Checking : AppUpdateCheckState
    data class UpToDate(val currentVersion: String, val latestTag: String) : AppUpdateCheckState
    data class UpdateAvailable(val currentVersion: String, val release: GitHubReleaseInfo) : AppUpdateCheckState
    data class Error(val message: String) : AppUpdateCheckState
}

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(
        val tagName: String,
        val downloadId: Long,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : ApkDownloadState
    data class ReadyToInstall(
        val tagName: String,
        val apkFilePath: String,
        val totalBytes: Long,
        val reusedCachedApk: Boolean = false
    ) : ApkDownloadState
    data class Error(val message: String) : ApkDownloadState
}

object GitHubUpdateChecker {

    const val REPO_SLUG = "neka160925-code/CyberEdu"
    const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_SLUG/releases/latest"
    const val RELEASES_WEB_URL = "https://github.com/$REPO_SLUG/releases/latest"

    private val checkMutex = Mutex()
    private val lastDownloadTriggerMs = AtomicLong(0L)
    private const val DOWNLOAD_LOCK_WINDOW_MS = 4_000L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    fun compareVersions(remoteTag: String, currentVersion: String): Int {
        val remoteParts = parseVersionParts(remoteTag)
        val currentParts = parseVersionParts(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return 0

        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return 1
            if (r < c) return -1
        }
        return 0
    }

    /**
     * Strict semantic version comparator: returns true ONLY when remoteTag > currentVersion.
     * Examples:
     *   isRemoteVersionNewer("v1.0.28", "1.0.28") -> false
     *   isRemoteVersionNewer("v1.0.29", "1.0.28") -> true
     *   isRemoteVersionNewer("v1.0.27", "1.0.28") -> false
     */
    fun isRemoteVersionNewer(remoteTag: String, currentVersion: String): Boolean =
        compareVersions(remoteTag, currentVersion) > 0

    fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        if (cleaned.isBlank()) return emptyList()
        return cleaned.split(".")
            .mapNotNull { part ->
                val numericPrefix = part.trim().takeWhile { it.isDigit() }
                numericPrefix.toIntOrNull()
            }
    }

    /**
     * Anti-duplicate lock preventing rapid double-taps from launching multiple update actions.
     */
    fun tryAcquireDownloadLock(nowMs: Long = System.currentTimeMillis()): Boolean {
        val prev = lastDownloadTriggerMs.get()
        if (nowMs - prev < DOWNLOAD_LOCK_WINDOW_MS) return false
        return lastDownloadTriggerMs.compareAndSet(prev, nowMs)
    }

    fun resetDownloadLockForTest() {
        lastDownloadTriggerMs.set(0L)
    }

    fun parseReleaseJson(jsonText: String): GitHubReleaseInfo? {
        return try {
            val root = JSONObject(jsonText)
            val tag = root.optString("tag_name").trim()
            if (tag.isEmpty()) return null

            val name = root.optString("name").trim().ifEmpty { tag }
            val body = root.optString("body").trim()
                .ifEmpty { "Mejoras de estabilidad y nuevos módulos en CyberLab AI." }
            val htmlUrl = root.optString("html_url").trim().ifEmpty { RELEASES_WEB_URL }
            val publishedAt = root.optString("published_at").take(10)

            var apkUrl: String? = null
            val assets = root.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name", "")
                    val dlUrl = asset.optString("browser_download_url", "")
                    if (assetName.endsWith(".apk", ignoreCase = true) && dlUrl.startsWith("https://")) {
                        apkUrl = dlUrl
                        break
                    }
                }
            }

            GitHubReleaseInfo(
                tagName = tag,
                releaseName = name,
                releaseNotes = body,
                releasePageUrl = htmlUrl,
                apkDownloadUrl = apkUrl,
                publishedAt = publishedAt
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun checkLatestRelease(currentVersion: String): AppUpdateCheckState = withContext(Dispatchers.IO) {
        if (!checkMutex.tryLock()) {
            return@withContext AppUpdateCheckState.Checking
        }
        try {
            val request = Request.Builder()
                .url(LATEST_RELEASE_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "CyberLabAI-Android/$currentVersion")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext AppUpdateCheckState.Error(
                        "No se pudo consultar GitHub Releases (HTTP ${response.code})."
                    )
                }
                val body = response.body?.string().orEmpty()
                val release = parseReleaseJson(body)
                    ?: return@withContext AppUpdateCheckState.Error("No se encontró un tag de versión válido en GitHub Releases.")

                if (isRemoteVersionNewer(release.tagName, currentVersion)) {
                    AppUpdateCheckState.UpdateAvailable(currentVersion = currentVersion, release = release)
                } else {
                    AppUpdateCheckState.UpToDate(currentVersion = currentVersion, latestTag = release.tagName)
                }
            }
        } catch (e: Exception) {
            AppUpdateCheckState.Error(
                "Sin conexión o error consultando GitHub: ${e.localizedMessage ?: "Verifica tu acceso a Internet."}"
            )
        } finally {
            checkMutex.unlock()
        }
    }

    private val downloadClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun getApkTargetFile(cacheDir: File, tagName: String): File {
        val updatesDir = File(cacheDir, "updates").apply { if (!exists()) mkdirs() }
        val safeTag = tagName.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(updatesDir, "cyberlab-$safeTag.apk")
    }

    fun findExistingDownloadedApk(cacheDir: File, tagName: String): File? {
        val file = getApkTargetFile(cacheDir, tagName)
        if (!file.exists() || file.length() < 50_000L) return null
        return runCatching {
            file.inputStream().use { input ->
                val b0 = input.read()
                val b1 = input.read()
                if (b0 == 0x50 && b1 == 0x4B) file else null
            }
        }.getOrNull()
    }

    suspend fun downloadApkWithProgress(
        apkUrl: String,
        tagName: String,
        cacheDir: File,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(apkUrl.startsWith("https://")) { "Solo se permiten descargas HTTPS seguras desde GitHub." }

            val targetFile = getApkTargetFile(cacheDir, tagName)
            val updatesDir = targetFile.parentFile
            // Clean up stale APK versions or leftover .part files before downloading
            updatesDir?.listFiles()?.forEach { existing ->
                if (existing.name != targetFile.name) {
                    existing.delete()
                }
            }

            val partFile = File(updatesDir, "${targetFile.name}.part")
            if (partFile.exists()) partFile.delete()

            val request = Request.Builder()
                .url(apkUrl)
                .header("Accept", "application/vnd.android.package-archive, application/octet-stream")
                .header("User-Agent", "CyberLabAI-Android-Updater")
                .build()

            downloadClient.newCall(request).execute().use { response ->
                check(response.isSuccessful) {
                    "Error al descargar el APK (HTTP ${response.code})."
                }
                val body = checkNotNull(response.body) { "La respuesta del servidor no contiene datos del APK." }
                val totalBytes = body.contentLength()
                var downloadedBytes = 0L
                var lastReportedPercent = -1
                var lastEmitMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read

                            val percent = if (totalBytes > 0L) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                            } else {
                                -1
                            }
                            val now = System.currentTimeMillis()
                            if (percent != lastReportedPercent || now - lastEmitMs >= 150L) {
                                lastReportedPercent = percent
                                lastEmitMs = now
                                onProgress(percent, downloadedBytes, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                // Verify APK magic header ("PK") before committing
                val isValidZip = partFile.inputStream().use { input ->
                    input.read() == 0x50 && input.read() == 0x4B
                }
                if (!isValidZip || partFile.length() < 50_000L) {
                    partFile.delete()
                    error("El archivo descargado no es un paquete APK válido.")
                }

                if (targetFile.exists()) targetFile.delete()
                check(partFile.renameTo(targetFile)) {
                    "No se pudo guardar el APK descargado en caché."
                }
                onProgress(100, targetFile.length(), targetFile.length())
                targetFile
            }
        }
    }
}
