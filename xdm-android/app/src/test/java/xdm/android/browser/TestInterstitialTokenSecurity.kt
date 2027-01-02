// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.browser

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import xdm.android.adblock.AdBlocker

class TestInterstitialTokenSecurity {
    @Test
    fun certProceedTokensAreOneTimeAndRejectForgeryOrNonWebSchemes() {
        val store = CertErrors.ProceedTokens(maxEntries = 4)
        val t1 = store.issue("example.com|aa:bb", "https://example.com/login")
        val t2 = store.issue("example.com|aa:bb", "https://example.com/login")
        assertNotEquals(t1, t2, "each interstitial gets a fresh random nonce")

        assertNull(store.consume(""), "empty token rejected")
        assertNull(store.consume("forged-attacker-token"), "forged token rejected")

        val consumed = store.consume(t1)
        assertNotNull(consumed)
        assertEquals("example.com|aa:bb", consumed!!.first)
        assertEquals("https://example.com/login", consumed.second)
        assertNull(store.consume(t1), "replayed token rejected")

        val jsToken = store.issue("evil.com|00", "javascript:alert(1)")
        assertNull(store.consume(jsToken), "javascript scheme rejected")

        val fileToken = store.issue("evil.com|00", "file:///data/data/secret")
        assertNull(store.consume(fileToken), "file scheme rejected")
    }

    @Test
    fun certProceedTokensEvictOldestWhenBounded() {
        val store = CertErrors.ProceedTokens(maxEntries = 2)
        val first = store.issue("a.com|1", "https://a.com/")
        val second = store.issue("b.com|2", "https://b.com/")
        val third = store.issue("c.com|3", "https://c.com/")
        assertNull(store.consume(first), "oldest token evicted once cap exceeded")
        assertEquals("https://b.com/", store.consume(second)?.second)
        assertEquals("https://c.com/", store.consume(third)?.second)
    }

    @Test
    fun adblockContinueTokensAreOneTimeAndRejectNonWebSchemes() {
        val store = AdBlocker.ContinueTokens(maxEntries = 4)
        val token = store.issue("https://blocked.example.com/page")
        assertNull(store.consume("forged"))
        assertEquals("https://blocked.example.com/page", store.consume(token))
        assertNull(store.consume(token), "replayed adblock continue token rejected")

        val jsToken = store.issue("javascript:alert(1)")
        assertNull(store.consume(jsToken), "javascript scheme rejected")

        val fileToken = store.issue("file:///etc/hosts")
        assertNull(store.consume(fileToken), "file scheme rejected")
    }
}
