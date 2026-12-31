package xdm.core

import okhttp3.Request
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import xdm.core.network.http.impl.describeSentRequest

class TestSentRequestLog {
    @Test
    fun logsMethodRangeUserAgentAndSortedHeaderNamesWithoutSensitiveValues() {
        val request = Request.Builder()
            .url("https://cdn.example/video.m4s")
            .get()
            .addHeader("Referer", "https://private.example/watch?token=topsecret")
            .addHeader("Cookie", "sid=supersecretcookie")
            .addHeader("Authorization", "Bearer supersecrettoken")
            .addHeader("User-Agent", "XDM-Test/1.0")
            .addHeader("Range", "bytes=0-1023")
            .addHeader("Accept-Language", "en-US")
            .build()

        val described = describeSentRequest(request)

        assertTrue(described.startsWith("Sent GET "), "must include method: $described")
        assertTrue(described.contains("Range: bytes=0-1023"), "must include Range value: $described")
        assertTrue(described.contains("User-Agent: XDM-Test/1.0"), "must include User-Agent value: $described")
        assertTrue(
            described.contains("[Accept-Language, Authorization, Cookie, Referer]"),
            "must list sorted names of other headers: $described"
        )
        assertFalse(described.contains("supersecretcookie"), "must never log Cookie value")
        assertFalse(described.contains("supersecrettoken"), "must never log Authorization value")
        assertFalse(described.contains("topsecret"), "must never log Referer value")
    }

    @Test
    fun omitsRangeAndUserAgentWhenAbsent() {
        val request = Request.Builder()
            .url("https://cdn.example/file.bin")
            .get()
            .addHeader("X-Z", "1")
            .addHeader("X-A", "2")
            .build()

        assertEquals("Sent GET [X-A, X-Z]", describeSentRequest(request))
    }
}
