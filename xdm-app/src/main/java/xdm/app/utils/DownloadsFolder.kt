package xdm.app.utils

import xdm.app.OS
import xdm.app.utils.linux.XdgUserDirs
import xdm.app.utils.win.Win32KnownFolders
import java.io.File

/**
 * Resolves the user's native Downloads folder, honoring redirected OS locations:
 * - Windows: `SHGetKnownFolderPath(FOLDERID_Downloads)`
 * - Linux: `XDG_DOWNLOAD_DIR` from `$XDG_CONFIG_HOME/user-dirs.dirs`
 * - macOS / fallback: `~/Downloads` if present, otherwise `~`
 */
internal object DownloadsFolder {

    fun resolve(
        os: OS = detectOS(),
        home: File = File(System.getProperty("user.home")),
        env: (String) -> String? = System::getenv,
        windowsKnownFolder: () -> File? = { Win32KnownFolders.downloads() },
        linuxXdgDownloads: (File, (String) -> String?) -> File? = XdgUserDirs::downloads,
        exists: (File) -> Boolean = File::isDirectory,
    ): File {
        val native = runCatching {
            when (os) {
                OS.Windows -> windowsKnownFolder()
                OS.Linux -> linuxXdgDownloads(home, env)
                OS.MacOS -> null
            }
        }.getOrNull()

        if (native != null && native.path.isNotBlank() && exists(native)) {
            return native
        }
        val fallback = File(home, "Downloads")
        return if (exists(fallback)) fallback else home
    }
}
