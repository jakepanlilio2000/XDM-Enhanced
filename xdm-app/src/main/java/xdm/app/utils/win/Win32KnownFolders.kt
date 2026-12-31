package xdm.app.utils.win

import xdm.core.util.Logger
import java.io.File
import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_BYTE
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_SHORT
import java.nio.charset.StandardCharsets

/**
 * Reads Windows Known Folders via `SHGetKnownFolderPath` using Java FFM.
 *
 * Windows only — callers must check the OS first.
 */
internal object Win32KnownFolders {

    private const val MAX_PATH_BYTES = 32768L * 2L

    // FOLDERID_Downloads = {374DE290-123F-4565-9164-39C4925E467B}
    private const val DOWNLOADS_DATA1 = 0x374DE290
    private const val DOWNLOADS_DATA2: Short = 0x123F
    private const val DOWNLOADS_DATA3: Short = 0x4565
    private val DOWNLOADS_DATA4 = byteArrayOf(
        0x91.toByte(), 0x64.toByte(), 0x39.toByte(), 0xC4.toByte(),
        0x92.toByte(), 0x5E.toByte(), 0x46.toByte(), 0x7B.toByte(),
    )

    // HRESULT SHGetKnownFolderPath(REFKNOWNFOLDERID rfid, DWORD dwFlags, HANDLE hToken, PWSTR *ppszPath)
    private val shGetKnownFolderPath by lazy {
        Win32.shell(
            "SHGetKnownFolderPath",
            FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, ADDRESS)
        )
    }

    // void CoTaskMemFree(LPVOID pv)
    private val coTaskMemFree by lazy {
        Win32.ole("CoTaskMemFree", FunctionDescriptor.ofVoid(ADDRESS))
    }

    /** Returns the user's Windows Downloads folder (including redirected paths), or null on failure. */
    fun downloads(): File? = runCatching {
        Arena.ofConfined().use { arena ->
            val guid = arena.allocate(16L, 4L)
            guid.set(JAVA_INT, 0L, DOWNLOADS_DATA1)
            guid.set(JAVA_SHORT, 4L, DOWNLOADS_DATA2)
            guid.set(JAVA_SHORT, 6L, DOWNLOADS_DATA3)
            for (i in DOWNLOADS_DATA4.indices) {
                guid.set(JAVA_BYTE, 8L + i, DOWNLOADS_DATA4[i])
            }

            val outPtr = arena.allocate(ADDRESS)
            val hr = shGetKnownFolderPath.invoke(guid, 0, MemorySegment.NULL, outPtr) as Int
            val pathPtr = outPtr.get(ADDRESS, 0L)
            if (pathPtr == MemorySegment.NULL) return@runCatching null
            try {
                if (hr < 0) return@runCatching null
                val path = readWideString(pathPtr.reinterpret(MAX_PATH_BYTES))
                if (path.isBlank()) null else File(path)
            } finally {
                coTaskMemFree.invoke(pathPtr)
            }
        }
    }.getOrElse {
        Logger.info("Win32KnownFolders", "SHGetKnownFolderPath(Downloads) failed: $it")
        null
    }

    private fun readWideString(segment: MemorySegment): String {
        var byteLen = 0L
        while (byteLen + 1L < segment.byteSize()) {
            val ch = segment.get(JAVA_SHORT, byteLen)
            if (ch.toInt() == 0) break
            byteLen += 2L
        }
        val bytes = ByteArray(byteLen.toInt())
        MemorySegment.copy(segment, JAVA_BYTE, 0L, bytes, 0, bytes.size)
        return String(bytes, StandardCharsets.UTF_16LE)
    }
}
