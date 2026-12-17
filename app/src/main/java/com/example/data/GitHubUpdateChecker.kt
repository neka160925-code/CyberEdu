package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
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
}
