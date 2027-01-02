// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.torrent

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class TestLibtorrent4jAndFs {
    @Test
    fun parsesV1HexMagnetKeyNormalizedLowercase() {
        val hex = "A1B2C3D4E5F60718293A4B5C6D7E8F9012345678"
        val uri = "magnet:?xt=urn:btih:$hex&dn=Sample+ISO&tr=https%3A%2F%2Ftracker.example.com"
        assertEquals(hex.lowercase(), Libtorrent4jTorrentEngine.parseMagnetKey(uri))
    }

    @Test
    fun parsesV1Base32MagnetKeyTo40HexChars() {
        // 32 Base32 'A' chars = 20 zero bytes = 40 '0' hex chars.
        val uri = "magnet:?xt=urn:btih:AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        assertEquals("0".repeat(40), Libtorrent4jTorrentEngine.parseMagnetKey(uri))
    }

    @Test
    fun parsesV2BtmhMagnetKeyTo40HexPrefix() {
        // 1220 prefix (multihash sha2-256 32 bytes) + 64 hex chars = 68 chars.
        val sha256 = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
        val uri = "magnet:?xt=urn:btmh:1220$sha256&dn=v2only"
        assertEquals(sha256.take(40), Libtorrent4jTorrentEngine.parseMagnetKey(uri))
    }

    @Test
    fun prefersV1KeyForHybridMagnets() {
        val v1 = "deadbeefdeadbeefdeadbeefdeadbeefdeadbeef"
        val v2 = "1220" + "1".repeat(64)
        val uri = "magnet:?xt=urn:btmh:$v2&xt=urn:btih:$v1"
        assertEquals(v1, Libtorrent4jTorrentEngine.parseMagnetKey(uri))
    }

    @Test
    fun rejectsMalformedOrIncompleteMagnets() {
        assertNull(Libtorrent4jTorrentEngine.parseMagnetKey(""))
        assertNull(Libtorrent4jTorrentEngine.parseMagnetKey("https://example.com/file.torrent"))
        assertNull(Libtorrent4jTorrentEngine.parseMagnetKey("magnet:?xt=urn:btih:short"))
        assertNull(Libtorrent4jTorrentEngine.parseMagnetKey("magnet:?dn=NoHash"))
    }

    @Test
    fun normalizesTorrentFsPathsAndCollapsesTraversal() {
        assertEquals("/", TorrentFs.normalize(""))
        assertEquals("/", TorrentFs.normalize("///"))
        assertEquals("/storage/emulated/0/Download", TorrentFs.normalize("/storage//emulated/./0/Download/"))
        assertEquals("/storage/emulated/0/other.bin", TorrentFs.normalize("/storage/emulated/0/XDM/../other.bin"))
        assertEquals("/etc/passwd", TorrentFs.normalize("/storage/emulated/../../../../../../etc/passwd"))
        assertEquals("/bar/baz", TorrentFs.normalize("foo/../bar/./baz/"))
    }
}
