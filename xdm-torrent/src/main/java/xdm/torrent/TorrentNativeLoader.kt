package xdm.torrent

import org.libtorrent4j.swig.libtorrent
import xdm.core.util.FileUtils
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class TorrentNativeLoadException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

object TorrentNativeLoader {
    const val LIBTORRENT4J_VERSION = "2.1.0-39"

    private val loaded = AtomicBoolean(false)
    @Volatile
    private var loadedVersion: String? = null

    val isLoaded: Boolean
        get() = loaded.get()

    val version: String
        get() = loadedVersion ?: throw TorrentNativeLoadException("Torrent native library has not been loaded yet.")

    @Synchronized
    fun load(customDirectory: File? = null) {
        if (loaded.get()) return

        val existingPath = System.getProperty("libtorrent4j.jni.path")?.trim()
        if (!existingPath.isNullOrBlank()) {
            val file = File(existingPath).absoluteFile
            if (!file.exists() || !file.isFile) {
                throw TorrentNativeLoadException("Configured libtorrent4j.jni.path does not exist or is not a file: $existingPath")
            }
            try {
                try {
                    System.load(file.absolutePath)
                } catch (_: Throwable) {
                    // Ignore if already loaded into JVM by libtorrent4j internal loader
                }
                val ver = libtorrent.version()
                loadedVersion = ver
                loaded.set(true)
                return
            } catch (t: Throwable) {
                throw TorrentNativeLoadException("Failed to initialize libtorrent4j with existing path: $existingPath", t)
            }
        }

        val osName = System.getProperty("os.name", "").lowercase(Locale.US)
        val osArch = System.getProperty("os.arch", "").lowercase(Locale.US)

        val (resourcePath, fileName) = resolveNativeResource(osName, osArch)
            ?: throw TorrentNativeLoadException(
                "Unsupported operating system or architecture for libtorrent4j: os.name='$osName', os.arch='$osArch'"
            )

        val targetDir = customDirectory ?: defaultUserNativeDir(osName)
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            if (!targetDir.isDirectory) {
                throw TorrentNativeLoadException("Failed to create native library extraction directory: ${targetDir.absolutePath}")
            }
        }
        if (customDirectory == null) {
            FileUtils.restrictToOwner(targetDir)
        }

        val targetFile = File(targetDir, fileName)

        try {
            extractAndVerifyResource(resourcePath, targetFile, restrictOwner = customDirectory == null)
            System.setProperty("libtorrent4j.jni.path", targetFile.absolutePath)

            val ver = libtorrent.version()
            loadedVersion = ver
            loaded.set(true)
        } catch (e: TorrentNativeLoadException) {
            throw e
        } catch (t: Throwable) {
            throw TorrentNativeLoadException(
                "Failed to load libtorrent4j native library from '${targetFile.absolutePath}': ${t.message}",
                t
            )
        }
    }

    private fun defaultUserNativeDir(osName: String): File {
        val subPath = "xdm-enhanced/native/libtorrent4j-$LIBTORRENT4J_VERSION"
        return when {
            osName.contains("windows") -> {
                val localAppData = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }
                if (localAppData != null) File(localAppData, subPath)
                else File(System.getProperty("user.home"), ".xdm-enhanced/native/libtorrent4j-$LIBTORRENT4J_VERSION")
            }
            osName.contains("mac") || osName.contains("darwin") -> {
                File(System.getProperty("user.home"), "Library/Caches/$subPath")
            }
            else -> {
                val xdgCache = System.getenv("XDG_CACHE_HOME")?.takeIf { it.isNotBlank() }
                if (xdgCache != null) File(xdgCache, subPath)
                else File(System.getProperty("user.home"), ".cache/$subPath")
            }
        }
    }

    internal fun resolveNativeResource(osName: String, osArch: String): Pair<String, String>? {
        val isWindows = osName.contains("windows")
        val isMac = osName.contains("mac") || osName.contains("darwin")
        val isLinux = osName.contains("linux") || osName.contains("unix")

        val isX64 = osArch == "x86_64" || osArch == "amd64" || osArch == "x64"
        val isArm64 = osArch == "aarch64" || osArch == "arm64"
        val isArm32 = (osArch.startsWith("arm") || osArch == "armv7l" || osArch == "armv8l") && !isArm64

        return when {
            isWindows && isX64 -> Pair("/lib/x86_64/libtorrent4j.dll", "libtorrent4j.dll")
            isMac && isArm64 -> Pair("/lib/arm64/libtorrent4j.dylib", "libtorrent4j.dylib")
            isLinux && isX64 -> Pair("/lib/x86_64/libtorrent4j.so", "libtorrent4j.so")
            isLinux && isArm32 -> Pair("/lib/arm/libtorrent4j.so", "libtorrent4j.so")
            else -> null
        }
    }

    private fun extractAndVerifyResource(resourcePath: String, targetFile: File, restrictOwner: Boolean) {
        val osName = System.getProperty("os.name", "").lowercase(Locale.US)
        val osArch = System.getProperty("os.arch", "").lowercase(Locale.US)
        val expectedSha256 = openResource(resourcePath, osName, osArch).use { sha256Of(it) }

        val targetPath = targetFile.toPath()
        if (targetFile.exists() && !Files.isSymbolicLink(targetPath) && targetFile.isFile && targetFile.length() > 0) {
            val actualSha256 = runCatching { targetFile.inputStream().use { sha256Of(it) } }.getOrNull()
            if (actualSha256 != null && actualSha256.contentEquals(expectedSha256)) {
                if (restrictOwner) FileUtils.restrictToOwner(targetFile)
                return
            }
        }

        val tempFile = Files.createTempFile(targetFile.parentFile.toPath(), "${targetFile.name}.", ".tmp").toFile()
        try {
            if (restrictOwner) FileUtils.restrictToOwner(tempFile)
            val digest = MessageDigest.getInstance("SHA-256")
            openResource(resourcePath, osName, osArch).use { src ->
                FileOutputStream(tempFile).use { dst ->
                    val buffer = ByteArray(32768)
                    var bytesRead: Int
                    while (src.read(buffer).also { bytesRead = it } != -1) {
                        digest.update(buffer, 0, bytesRead)
                        dst.write(buffer, 0, bytesRead)
                    }
                    dst.flush()
                    dst.fd.sync()
                }
            }
            if (!digest.digest().contentEquals(expectedSha256)) {
                throw TorrentNativeLoadException("SHA-256 mismatch after extracting native library '$resourcePath'")
            }
            try {
                Files.move(tempFile.toPath(), targetPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(tempFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING)
            }
            if (restrictOwner) FileUtils.restrictToOwner(targetFile)
        } catch (e: TorrentNativeLoadException) {
            throw e
        } catch (e: Exception) {
            throw TorrentNativeLoadException(
                "Failed to extract native library to ${targetFile.absolutePath}: ${e.message}",
                e
            )
        } finally {
            if (tempFile.exists()) {
                tempFile.delete()
            }
        }
    }

    private fun openResource(resourcePath: String, osName: String, osArch: String): InputStream =
        TorrentNativeLoader::class.java.getResourceAsStream(resourcePath)
            ?: throw TorrentNativeLoadException(
                "Embedded native library resource not found on classpath: '$resourcePath' (os.name='$osName', os.arch='$osArch')"
            )

    private fun sha256Of(input: InputStream): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        DigestInputStream(input, digest).use { dis ->
            val buf = ByteArray(32768)
            while (dis.read(buf) != -1) {
                // drain stream through digest
            }
        }
        return digest.digest()
    }
}


