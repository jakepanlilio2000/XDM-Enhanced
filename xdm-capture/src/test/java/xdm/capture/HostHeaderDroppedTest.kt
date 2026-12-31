package xdm.capture

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

class HostHeaderDroppedTest {
    @Test
    fun toDownloadDropsCallerHostHeader() {
        FakeCaptureHost.install()
        val headers = linkedMapOf(
            "Host" to listOf("origin.cdn.example"),
            "host" to listOf("other.cdn.example"),
            "User-Agent" to listOf("Browser/1.0"),
            "Referer" to listOf("https://site.example/page"),
        )
        val msg = ExtensionMessage(
            url = "https://files.example/archive.zip",
            requestHeaders = headers,
        )

        val task = CaptureHandler.toDownload(msg)

        assertNotNull(task)
        assertFalse(task!!.headers!!.keys.any { it.equals("Host", ignoreCase = true) }, "Host header must be dropped")
        assertEquals(listOf("Browser/1.0"), task.headers!!["User-Agent"])
        assertEquals(listOf("https://site.example/page"), task.headers!!["Referer"])
    }

    @Test
    fun onMediaDropsCallerHostHeader() {
        FakeCaptureHost.install()
        val headers = linkedMapOf(
            "HOST" to listOf("video.cdn.example"),
            "User-Agent" to listOf("Browser/1.0"),
        )
        val msg = ExtensionMessage(
            url = "https://video.example/file.bin",
            requestHeaders = headers,
        )

        CaptureHandler.onMedia(msg)

        assertFalse(msg.requestHeaders!!.keys.any { it.equals("Host", ignoreCase = true) }, "Host header must be dropped")
        assertEquals(listOf("Browser/1.0"), msg.requestHeaders!!["User-Agent"])
    }
}
