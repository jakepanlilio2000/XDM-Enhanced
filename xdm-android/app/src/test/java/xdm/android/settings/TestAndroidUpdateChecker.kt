// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.settings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TestAndroidUpdateChecker {
    @Test
    fun comparesSemanticVersionsAccurately() {
        assertTrue(AndroidUpdateChecker.isNewer("1.4.1", "1.4.0"))
        assertTrue(AndroidUpdateChecker.isNewer("v2.0.0", "1.9.9"))
        assertTrue(AndroidUpdateChecker.isNewer("1.4.0", "1.4.0-beta.1"), "stable beats prerelease")
        assertFalse(AndroidUpdateChecker.isNewer("1.4.0", "1.4.0"))
        assertFalse(AndroidUpdateChecker.isNewer("1.4.0-beta.2", "1.4.0"), "prerelease does not beat stable")
        assertFalse(AndroidUpdateChecker.isNewer("1.3.0", "1.4.0"))
    }

    @Test
    fun parsesLatestStableSkippingDraftsAndInsecureUrls() {
        val json = """
            [
              {
                "tag_name": "v1.5.0-draft",
                "draft": true,
                "prerelease": false,
                "html_url": "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.5.0-draft",
                "assets": []
              },
              {
                "tag_name": "v1.5.0-beta.1",
                "draft": false,
                "prerelease": true,
                "html_url": "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.5.0-beta.1",
                "assets": [
                  {"name": "XDM-Enhanced-v1.5.0-beta.1-android.apk", "browser_download_url": "https://github.com/example/beta.apk"}
                ]
              },
              {
                "tag_name": "v1.4.0",
                "draft": false,
                "prerelease": false,
                "html_url": "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.4.0",
                "assets": [
                  {"name": "SHA256SUMS.txt", "browser_download_url": "https://github.com/example/SHA256SUMS.txt"},
                  {"name": "XDM-Enhanced-v1.4.0-android.apk", "browser_download_url": "https://github.com/example/XDM-Enhanced-v1.4.0-android.apk"}
                ]
              }
            ]
        """.trimIndent()

        val info = AndroidUpdateChecker.parseLatest(json)
        assertNotNull(info)
        assertEquals("1.4.0", info!!.version)
        assertEquals("v1.4.0", info.tagName)
        assertFalse(info.prerelease)
        assertEquals("https://github.com/example/XDM-Enhanced-v1.4.0-android.apk", info.apkUrl)
    }

    @Test
    fun rejectsNonHttpsApkDownloadUrl() {
        val json = """
            [
              {
                "tag_name": "v1.4.1",
                "draft": false,
                "prerelease": false,
                "html_url": "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.4.1",
                "assets": [
                  {"name": "app.apk", "browser_download_url": "http://insecure.example.com/app.apk"}
                ]
              }
            ]
        """.trimIndent()
        val info = AndroidUpdateChecker.parseLatest(json)
        assertNotNull(info)
        assertNull(info!!.apkUrl)
    }
}
