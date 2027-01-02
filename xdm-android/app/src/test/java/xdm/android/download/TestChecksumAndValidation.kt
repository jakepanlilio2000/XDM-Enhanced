// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.download

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream

class TestChecksumAndValidation {
    @Test
    fun computesKnownSha256AndMd5Vectors() {
        val digests = ChecksumSheet.compute(ByteArrayInputStream("abc".toByteArray(Charsets.UTF_8)))
        assertNotNull(digests)
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", digests!!.sha256)
        assertEquals("900150983cd24fb0d6963f7d28e17f72", digests.md5)
    }

    @Test
    fun cancellationStopsChecksumComputation() {
        val data = ByteArray(128 * 1024) { 0x42 }
        var checks = 0
        val digests = ChecksumSheet.compute(ByteArrayInputStream(data)) { ++checks >= 2 }
        assertNull(digests)
    }

    @Test
    fun comparesExpectedDigestsCaseInsensitivelyWithWhitespace() {
        val digests = ChecksumSheet.Digests(
            sha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            md5 = "900150983cd24fb0d6963f7d28e17f72",
        )
        assertEquals(ChecksumSheet.MatchState.EMPTY, ChecksumSheet.compare("   ", digests))
        assertEquals(
            ChecksumSheet.MatchState.MATCH_SHA256,
            ChecksumSheet.compare("  BA7816BF 8F01CFEA 414140DE 5DAE2223 B00361A3 96177A9C B410FF61 F20015AD  ", digests),
        )
        assertEquals(
            ChecksumSheet.MatchState.MATCH_MD5,
            ChecksumSheet.compare("900150983CD24FB0D6963F7D28E17F72", digests),
        )
        assertEquals(
            ChecksumSheet.MatchState.MISMATCH,
            ChecksumSheet.compare("00000000000000000000000000000000", digests),
        )
    }

    @Test
    fun validatesDownloadFileNamesAgainstPathAndControlInjection() {
        assertTrue(DownloadActions.isValidFileName("ubuntu-24.04.iso"))
        assertTrue(DownloadActions.isValidFileName("movie (1080p) [subs].mkv"))
        assertFalse(DownloadActions.isValidFileName(""))
        assertFalse(DownloadActions.isValidFileName("."))
        assertFalse(DownloadActions.isValidFileName(".."))
        assertFalse(DownloadActions.isValidFileName("sub/file.zip"))
        assertFalse(DownloadActions.isValidFileName("sub\\file.zip"))
        assertFalse(DownloadActions.isValidFileName("bad\u0000name.bin"))
        assertFalse(DownloadActions.isValidFileName("line\nbreak.txt"))
        assertFalse(DownloadActions.isValidFileName("tab\tchar.txt"))
    }
}
