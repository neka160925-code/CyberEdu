package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CyberToolsEngine
import com.example.data.DnsRecordType
import com.example.data.GitHubUpdateChecker
import com.example.data.RealNetworkAuditEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CyberLab AI", appName)
  }

  @Test
  fun `cyberTools computes standard sha256 base64 and hex`() {
    val res = CyberToolsEngine.computeHashesAndEncodings("abc")
    assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", res.sha256)
    assertEquals("YWJj", res.base64Encoded)
    assertEquals("616263", res.hexEncoded)
    assertEquals("abc", CyberToolsEngine.decodeBase64(res.base64Encoded).getOrThrow())
    assertEquals("abc", CyberToolsEngine.decodeHex(res.hexEncoded).getOrThrow())
  }

  @Test
  fun `github release and doh json parsing succeed`() {
    val releaseJson = """
      {
        "tag_name": "v1.2.0",
        "name": "CyberLab AI v1.2.0",
        "body": "Nuevo Laboratorio Real",
        "html_url": "https://github.com/neka160925-code/CyberEdu/releases/tag/v1.2.0",
        "published_at": "2026-12-16T10:00:00Z",
        "assets": [
          {
            "name": "app-debug.apk",
            "browser_download_url": "https://github.com/neka160925-code/CyberEdu/releases/download/v1.2.0/app-debug.apk"
          }
        ]
      }
    """.trimIndent()
    val parsed = GitHubUpdateChecker.parseReleaseJson(releaseJson)
    assertNotNull(parsed)
    assertEquals("v1.2.0", parsed?.tagName)
    assertTrue(parsed?.apkDownloadUrl?.endsWith(".apk") == true)

    val dohJson = """{"Answer":[{"name":"cloudflare.com.","type":1,"TTL":300,"data":"104.16.132.229"}]}"""
    val dnsItems = RealNetworkAuditEngine.parseDohResponse(DnsRecordType.A, dohJson)
    assertEquals(1, dnsItems.size)
    assertEquals("104.16.132.229", dnsItems.first().data)
  }

  @Test
  fun `datastore update lock prevents duplicate triggers for same tag`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.CyberPreferencesRepository(context)
    repo.clearUpdateLock()

    val firstAcquired = repo.tryLockUpdateForTag("v1.0.29", trackingId = 101L, nowMs = 10_000L)
    val duplicateBlocked = repo.tryLockUpdateForTag("v1.0.29", trackingId = 102L, nowMs = 12_000L)
    val newerTagAllowed = repo.tryLockUpdateForTag("v1.0.30", trackingId = 103L, nowMs = 13_000L)

    assertTrue(firstAcquired)
    org.junit.Assert.assertFalse(duplicateBlocked)
    assertTrue(newerTagAllowed)
    repo.clearUpdateLock()

    assertTrue(repo.beginApkDownloadLock("v1.0.31", downloadId = 555L, nowMs = 20_000L))
    org.junit.Assert.assertFalse(repo.beginApkDownloadLock("v1.0.31", downloadId = 556L, nowMs = 21_000L))
    repo.finishApkDownloadLock()
    assertTrue(repo.beginApkDownloadLock("v1.0.31", downloadId = 557L, nowMs = 22_000L))
    repo.clearUpdateLock()

    val settingsIntent = com.example.data.ApkInstallerHelper.createUnknownAppSourcesIntent(context)
    assertEquals(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, settingsIntent.action)
    assertTrue(settingsIntent.dataString?.contains(context.packageName) == true)
  }
}
