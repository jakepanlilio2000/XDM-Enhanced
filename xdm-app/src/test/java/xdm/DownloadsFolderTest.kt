package xdm

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledOnOs
import org.junit.jupiter.api.io.TempDir
import xdm.app.OS
import xdm.app.utils.DownloadsFolder
import xdm.app.utils.linux.XdgUserDirs
import xdm.app.utils.win.Win32KnownFolders
import java.io.File

class DownloadsFolderTest {

    @Test
    fun windowsUsesRedirectedKnownFolderWhenPresent(@TempDir tempDir: File) {
        val home = File(tempDir, "home").apply { mkdirs() }
        val redirected = File(tempDir, "MovedDownloads").apply { mkdirs() }
        File(home, "Downloads").mkdirs()

        val resolved = DownloadsFolder.resolve(
            os = OS.Windows,
            home = home,
            windowsKnownFolder = { redirected },
        )
        assertEquals(redirected, resolved)
    }

    @Test
    fun windowsFallsBackToHomeDownloadsThenHome(@TempDir tempDir: File) {
        val home = File(tempDir, "home").apply { mkdirs() }
        val homeDownloads = File(home, "Downloads").apply { mkdirs() }

        val withDownloads = DownloadsFolder.resolve(
            os = OS.Windows,
            home = home,
            windowsKnownFolder = { null },
        )
        assertEquals(homeDownloads, withDownloads)

        homeDownloads.delete()
        val missingDownloads = DownloadsFolder.resolve(
            os = OS.Windows,
            home = home,
            windowsKnownFolder = { File(tempDir, "does-not-exist") },
        )
        assertEquals(home, missingDownloads)
    }

    @Test
    fun linuxUsesXdgDownloadDir(@TempDir tempDir: File) {
        val home = File(tempDir, "home").apply { mkdirs() }
        val xdgConfig = File(tempDir, "config").apply { mkdirs() }
        val customDownloads = File(tempDir, "Telechargements").apply { mkdirs() }
        File(xdgConfig, "user-dirs.dirs").writeText(
            """
            # XDG config
            XDG_DOWNLOAD_DIR="${customDownloads.absolutePath}"
            """.trimIndent()
        )

        val resolved = DownloadsFolder.resolve(
            os = OS.Linux,
            home = home,
            env = { key -> if (key == "XDG_CONFIG_HOME") xdgConfig.absolutePath else null },
            exists = { it.isDirectory },
        )
        assertEquals(customDownloads.absolutePath, resolved.absolutePath)
    }

    @Test
    fun xdgParserHandlesHomeExpansionAndEscapes() {
        val home = File("/home/alice")
        val text = """
            XDG_DOWNLOAD_DIR="${'$'}HOME/My \"Downloads\""
            XDG_DESKTOP_DIR="${'$'}HOME"
            XDG_MUSIC_DIR="relative/path"
        """.trimIndent()

        val parsed = XdgUserDirs.parse(text, home)
        assertEquals(File(home, "My \"Downloads\""), parsed["DOWNLOAD"])
        assertEquals(null, parsed["DESKTOP"], "\$HOME itself means disabled")
        assertEquals(null, parsed["MUSIC"], "relative paths are ignored")
    }

    @Test
    fun macUsesHomeDownloadsWhenPresent(@TempDir tempDir: File) {
        val home = File(tempDir, "home").apply { mkdirs() }
        val dl = File(home, "Downloads").apply { mkdirs() }

        val resolved = DownloadsFolder.resolve(os = OS.MacOS, home = home)
        assertEquals(dl, resolved)
    }

    @Test
    @EnabledOnOs(org.junit.jupiter.api.condition.OS.WINDOWS)
    fun win32KnownFoldersReturnsNonNullDirectory() {
        val dir = Win32KnownFolders.downloads()
        assertEquals(true, dir != null && dir.isDirectory, "Expected valid Windows Downloads directory, got $dir")
    }
}
