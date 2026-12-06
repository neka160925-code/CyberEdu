package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CyberToolsEngine
import org.junit.Assert.assertEquals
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
}
