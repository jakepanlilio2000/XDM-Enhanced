package xdm.app.update

import xdm.app.OS
import xdm.app.utils.detectOS

/**
 * Resolves platform-specific installation assets and checksum files from GitHub release assets.
 */
object UpdateAssetResolver {

    /**
     * Finds the most appropriate installation asset for the given or detected [targetOs] and [arch].
     */
    fun resolveInstallerAsset(
        assets: List<GithubAsset>,
        targetOs: OS = detectOS(),
        arch: String = System.getProperty("os.arch")?.lowercase() ?: "x64"
    ): GithubAsset? {
        if (assets.isEmpty()) return null

        val isArm = arch.contains("arm") || arch.contains("aarch64")

        return when (targetOs) {
            OS.Windows -> resolveWindowsAsset(assets, isArm)
            OS.Linux -> resolveLinuxAsset(assets, isArm)
            OS.MacOS -> resolveMacAsset(assets, isArm)
        }
    }

    /**
     * Finds the SHA-256 sums file among the release assets.
     */
    fun resolveChecksumAsset(assets: List<GithubAsset>): GithubAsset? {
        return assets.firstOrNull { asset ->
            val name = asset.name.lowercase().trim()
            name == "sha256sums.txt" ||
                    name == "sha256sums" ||
                    name.endsWith(".sha256") ||
                    name.endsWith("sha256sums.txt")
        }
    }

    private fun matchesArch(name: String, isArm: Boolean): Boolean {
        val lower = name.lowercase()
        val hasArm = lower.contains("arm64") || lower.contains("aarch64") || lower.contains("armhf")
        val hasX64 = lower.contains("x64") || lower.contains("x86_64") || lower.contains("amd64") || lower.contains("win64")
        return when {
            isArm -> hasArm || !hasX64
            else -> hasX64 || !hasArm
        }
    }

    private fun isExtensionArchive(name: String): Boolean =
        name.contains("extension-", ignoreCase = true)

    private fun resolveWindowsAsset(assets: List<GithubAsset>, isArm: Boolean): GithubAsset? {
        val nonChecksum = assets.filterNot { isChecksumFile(it.name) || isExtensionArchive(it.name) }
        val archMatched = nonChecksum.filter { matchesArch(it.name, isArm) }

        fun pick(list: List<GithubAsset>): GithubAsset? {
            // 1. Setup executable (e.g. XDM-Enhanced-Setup-v1.0.0-beta.3-win-x64.exe)
            list.firstOrNull {
                it.name.contains("setup", ignoreCase = true) && it.name.endsWith(".exe", ignoreCase = true)
            }?.let { return it }

            // 2. Any executable (.exe)
            list.firstOrNull { it.name.endsWith(".exe", ignoreCase = true) }?.let { return it }

            // 3. MSI installer (.msi)
            list.firstOrNull { it.name.endsWith(".msi", ignoreCase = true) }?.let { return it }

            // 4. Windows zip archive (must match OS token)
            list.firstOrNull {
                it.name.contains("win", ignoreCase = true) && it.name.endsWith(".zip", ignoreCase = true)
            }?.let { return it }

            return null
        }

        // Prefer exact arch token first, then arch-neutral/compatible, then no cross-arch fallback
        val exactArch = archMatched.filter {
            val lower = it.name.lowercase()
            if (isArm) lower.contains("arm64") || lower.contains("aarch64")
            else lower.contains("x64") || lower.contains("x86_64") || lower.contains("amd64") || lower.contains("win64")
        }
        return pick(exactArch) ?: pick(archMatched)
    }

    private fun resolveLinuxAsset(assets: List<GithubAsset>, isArm: Boolean): GithubAsset? {
        val nonChecksum = assets.filterNot { isChecksumFile(it.name) || isExtensionArchive(it.name) }
        val archMatched = nonChecksum.filter { matchesArch(it.name, isArm) }

        fun pick(list: List<GithubAsset>): GithubAsset? {
            // 1. AppImage
            list.firstOrNull { it.name.endsWith(".AppImage", ignoreCase = true) }?.let { return it }

            // 2. Deb package
            list.firstOrNull { it.name.endsWith(".deb", ignoreCase = true) }?.let { return it }

            // 3. RPM package
            list.firstOrNull { it.name.endsWith(".rpm", ignoreCase = true) }?.let { return it }

            // 4. Tar.xz / Tar.gz
            list.firstOrNull {
                it.name.endsWith(".tar.xz", ignoreCase = true) || it.name.endsWith(".tar.gz", ignoreCase = true)
            }?.let { return it }

            // 5. Linux zip archive (must match OS token)
            list.firstOrNull {
                it.name.contains("linux", ignoreCase = true) && it.name.endsWith(".zip", ignoreCase = true)
            }?.let { return it }

            return null
        }

        val exactArch = archMatched.filter {
            val lower = it.name.lowercase()
            if (isArm) lower.contains("arm64") || lower.contains("aarch64") || lower.contains("armhf")
            else lower.contains("x64") || lower.contains("x86_64") || lower.contains("amd64")
        }
        return pick(exactArch) ?: pick(archMatched)
    }

    private fun resolveMacAsset(assets: List<GithubAsset>, isArm: Boolean): GithubAsset? {
        val nonChecksum = assets.filterNot { isChecksumFile(it.name) || isExtensionArchive(it.name) }
        val archMatched = nonChecksum.filter { matchesArch(it.name, isArm) }

        fun pick(list: List<GithubAsset>): GithubAsset? {
            // 1. DMG
            list.firstOrNull { it.name.endsWith(".dmg", ignoreCase = true) }?.let { return it }

            // 2. PKG
            list.firstOrNull { it.name.endsWith(".pkg", ignoreCase = true) }?.let { return it }

            // 3. macOS zip archive (must match OS token)
            list.firstOrNull {
                val lower = it.name.lowercase()
                (lower.contains("mac") || lower.contains("darwin") || lower.contains("osx")) && lower.endsWith(".zip")
            }?.let { return it }

            return null
        }

        val exactArch = archMatched.filter {
            val lower = it.name.lowercase()
            if (isArm) lower.contains("arm64") || lower.contains("aarch64")
            else lower.contains("x64") || lower.contains("x86_64") || lower.contains("amd64")
        }
        return pick(exactArch) ?: pick(archMatched)
    }

    private fun isChecksumFile(name: String): Boolean {
        val lower = name.lowercase().trim()
        return lower == "sha256sums.txt" ||
                lower == "sha256sums" ||
                lower.endsWith(".sha256") ||
                lower.endsWith(".sha256sum")
    }
}

