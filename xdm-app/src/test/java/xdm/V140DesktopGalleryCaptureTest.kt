package xdm

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledIfSystemProperty
import xdm.app.AppContext
import xdm.app.I8N
import xdm.app.ListSelectionMode
import xdm.app.plugins.PluginManager
import xdm.app.rules.PostDownloadRule
import xdm.app.skins.SkinManager
import xdm.app.ui.components.ClassicListView
import xdm.app.ui.components.DownloadTableView
import xdm.app.ui.components.ThemeManager
import xdm.app.ui.screens.AboutDialog
import xdm.app.ui.screens.AppWindow
import xdm.app.ui.screens.BrowserSetupDialog
import xdm.app.ui.screens.NetworkOptimizerDialog
import xdm.app.ui.screens.NewDownloadWindow
import xdm.app.ui.screens.NewTorrentDownloadWindow
import xdm.app.ui.screens.ProgressWindow
import xdm.app.ui.screens.ScheduleWindow
import xdm.app.ui.screens.SettingsWindow
import xdm.app.ui.screens.settings.PostDownloadRuleDialog
import xdm.app.utils.logoImage
import xdm.core.downloaders.DownloadType
import xdm.core.downloaders.HttpDownloadTaskInfo
import xdm.core.downloaders.web.SegmentProgress
import xdm.manager.DbRecord
import xdm.manager.RecordStatus
import xdm.torrent.TorrentFileEntry
import xdm.torrent.TorrentMetadata
import xdm.torrent.TorrentSource
import java.awt.Color
import java.awt.Component
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import javax.swing.JFrame
import javax.swing.SwingUtilities

/**
 * Generates fresh, verified v1.4.0 runtime desktop screenshots for README.md and the VitePress
 * showcase gallery. Opt-in via `-Dxdm.capture.gallery=true` so normal CI test runs stay fast.
 */
@EnabledIfSystemProperty(named = "xdm.capture.gallery", matches = "true")
class V140DesktopGalleryCaptureTest : DownloadManagerTestBase() {

    private fun <T> runOnEdt(action: () -> T): T {
        var result: T? = null
        var err: Throwable? = null
        if (SwingUtilities.isEventDispatchThread()) return action()
        SwingUtilities.invokeAndWait {
            try {
                result = action()
            } catch (t: Throwable) {
                err = t
            }
        }
        err?.let { throw it }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    private fun capture(comp: Component, width: Int, height: Int, targets: List<File>) {
        comp.setSize(width, height)
        comp.addNotify()
        comp.validate()
        val target = (comp as? java.awt.Window)?.let { (it as? javax.swing.RootPaneContainer)?.contentPane } ?: comp
        target.setSize(width, height)
        target.doLayout()
        target.validate()
        // Second layout pass ensures scroll panes, tables, and custom chrome settle completely.
        target.doLayout()
        target.validate()

        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        target.paint(g)
        g.dispose()

        for (file in targets) {
            file.parentFile?.mkdirs()
            ImageIO.write(img, "png", file)
            assertTrue(file.exists() && file.length() > 2000, "Screenshot created: ${file.absolutePath}")
        }
    }

    @Test
    fun captureAllV140DesktopScreenshots() {
        I8N.loadTexts("en")
        AppContext.scheduler = xdm.app.DownloadScheduler(appDB, dir.absolutePath)
        val repoRoot = File(".").canonicalFile.let { if (it.name == "xdm-app") it.parentFile else it }
        val rootDir = File(repoRoot, "screenshots").apply { mkdirs() }
        val siteDir = File(repoRoot, "website/public/assets/site/screenshots/real").apply { mkdirs() }
        fun out(name: String, alsoRoot: Boolean = true): List<File> =
            if (alsoRoot) listOf(File(rootDir, name), File(siteDir, name)) else listOf(File(siteDir, name))

        val now = System.currentTimeMillis()
        val records = listOf(
            DbRecord(
                id = 1401L,
                size = 78_014_464L,
                downloaded = 56_170_414L,
                progress = 72,
                date = now - 600_000,
                fileName = "XDM-Enhanced-v1.4.0-android.apk",
                eta = 4L,
                speed = 6_400_000f,
                selected = false,
                status = RecordStatus.DOWNLOADING,
                downloadType = DownloadType.Http,
                categoryId = "CAT_PROGRAMS",
                speedLimit = 8192
            ),
            DbRecord(
                id = 1402L,
                size = 4_294_967_296L,
                downloaded = 1_889_785_610L,
                progress = 44,
                date = now - 1_800_000,
                fileName = "ubuntu-24.04.2-desktop-amd64.iso",
                eta = 215L,
                speed = 11_200_000f,
                selected = true,
                status = RecordStatus.DOWNLOADING,
                downloadType = DownloadType.Torrent,
                categoryId = "CAT_COMPRESSED"
            ),
            DbRecord(
                id = 1403L,
                size = 1_887_436_800L,
                downloaded = 1_094_713_344L,
                progress = 58,
                date = now - 3_600_000,
                fileName = "Alpine_Documentary_4K_HDR.mp4",
                eta = 165L,
                speed = 4_800_000f,
                selected = false,
                status = RecordStatus.DOWNLOADING,
                downloadType = DownloadType.Hls,
                categoryId = "CAT_VIDEOS"
            ),
            DbRecord(
                id = 1404L,
                size = 71_303_168L,
                downloaded = 71_303_168L,
                progress = 100,
                date = now - 7_200_000,
                fileName = "XDM-Enhanced-Setup-v1.4.0-win-x64.exe",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Http,
                categoryId = "CAT_PROGRAMS"
            ),
            DbRecord(
                id = 1405L,
                size = 38_797_312L,
                downloaded = 38_797_312L,
                progress = 100,
                date = now - 14_400_000,
                fileName = "XDM_Enhanced_Plugin_SDK_v2_Guide.pdf",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Http,
                categoryId = "CAT_DOCUMENTS"
            ),
            DbRecord(
                id = 1406L,
                size = 314_572_800L,
                downloaded = 110_100_480L,
                progress = 35,
                date = now - 21_600_000,
                fileName = "OpenSource_Soundtrack_FLAC.zip",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.PAUSED,
                downloadType = DownloadType.Http,
                categoryId = "CAT_MUSIC"
            )
        )
        records.forEach { AppContext.db.add(it) }

        val progressSize = 524_288_000L
        val progressDone = 356_515_840L
        AppContext.taskInfoDB.saveHttpTask(
            HttpDownloadTaskInfo(
                id = 1401L,
                url = "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-v1.4.0-android.apk",
                fileName = "XDM-Enhanced-v1.4.0-android.apk",
                respectFileName = true,
                cookie = null,
                headers = null,
                origin = null,
                categoryId = "CAT_PROGRAMS",
                targetFolder = dir.absolutePath,
                maxPiece = 8,
                authInfo = null,
                knownFileSize = progressSize,
                downloadInOrder = true
            )
        )

        val segs = listOf(
            SegmentProgress(0L, 65_536_000L, 65_536_000L, 1L, "Complete"),
            SegmentProgress(65_536_000L, 65_536_000L, 65_536_000L, 2L, "Complete"),
            SegmentProgress(131_072_000L, 65_536_000L, 65_536_000L, 3L, "Complete"),
            SegmentProgress(196_608_000L, 65_536_000L, 58_000_000L, 4L, "Receiving data..."),
            SegmentProgress(262_144_000L, 65_536_000L, 46_000_000L, 5L, "Receiving data..."),
            SegmentProgress(327_680_000L, 65_536_000L, 36_000_000L, 6L, "Receiving data..."),
            SegmentProgress(393_216_000L, 65_536_000L, 19_907_840L, 7L, "Receiving data..."),
            SegmentProgress(458_752_000L, 65_536_000L, 0L, 8L, "Connecting...")
        )

        // Load sample post-download rules for settings screenshots
        val sampleRules = listOf(
            PostDownloadRule(
                name = "Remux MKV/WebM Videos to MP4",
                extensions = listOf("mkv", "avi", "mov", "webm"),
                command = """ffmpeg -i "%file%" -c copy "%file_directory%\%file_name%.mp4"""",
                enabled = true
            ),
            PostDownloadRule(
                name = "Extract Downloaded Archives",
                extensions = listOf("zip", "7z", "tar.gz", "rar"),
                command = """7z x "%file%" -o"%file_directory%"""",
                enabled = true
            ),
            PostDownloadRule(
                name = "Verify SHA-256 Digest on Installers",
                extensions = listOf("exe", "msi", "apk", "dmg", "deb"),
                command = """sha256sum "%file%" >> "%file_directory%\verified.sha256"""",
                enabled = true
            )
        )
        AppContext.config.runCommand = true
        AppContext.config.postDownloadRules = sampleRules

        // Install real sample plugins from repo into isolated temp plugins dir so Plugin Manager displays live cards
        val testPluginsDir = File(dir, "gallery-plugins").apply { mkdirs() }
        val samplePluginsSrc = File(repoRoot, "sample-plugins")
        PluginManager.pluginsDir = testPluginsDir
        PluginManager.init(safeMode = false)
        samplePluginsSrc.listFiles { f -> f.isFile && f.name.endsWith(".xdmplugin") }
            ?.sortedBy { it.name }
            ?.forEach { src -> runCatching { PluginManager.installPlugin(src) } }
        PluginManager.discoverPlugins()
        PluginManager.installedPlugins.forEachIndexed { idx, p ->
            if (idx < 4) runCatching { PluginManager.activatePlugin(p) }
        }

        try {
            // 1. Main Window — Dark Theme (Table View)
            runOnEdt {
                SkinManager.applySkin(SkinManager.SKIN_ENHANCED, saveConfig = false)
                ThemeManager.applyTheme("dark", null, 100, saveConfig = false)
                AppContext.config.listSelectionMode = ListSelectionMode.TABLE
                val win = AppWindow(logoImage(256), startHidden = true)
                win.applyListSelectionMode()
                (win.listView as? DownloadTableView)?.selectById(1402L)
                capture(win, 1280, 740, out("main-window-dark.png") + out("table-view.png"))
                win.dispose()
            }

            // 2. Main Window — Light Theme (Table View)
            runOnEdt {
                SkinManager.applySkin(SkinManager.SKIN_ENHANCED, saveConfig = false)
                ThemeManager.applyTheme("light", null, 100, saveConfig = false)
                AppContext.config.listSelectionMode = ListSelectionMode.TABLE
                val win = AppWindow(logoImage(256), startHidden = true)
                win.applyListSelectionMode()
                (win.listView as? DownloadTableView)?.selectById(1402L)
                capture(win, 1280, 740, out("main-window-light.png"))
                win.dispose()
            }

            // 3. Classic Cards View — Dark Theme
            runOnEdt {
                SkinManager.applySkin(SkinManager.SKIN_ENHANCED, saveConfig = false)
                ThemeManager.applyTheme("dark", null, 100, saveConfig = false)
                AppContext.config.listSelectionMode = ListSelectionMode.CLASSIC
                val win = AppWindow(logoImage(256), startHidden = true)
                win.applyListSelectionMode()
                (win.listView as? ClassicListView)?.selectByIds(setOf(1402L))
                capture(win, 1280, 740, out("classic-cards.png"))
                win.dispose()
            }

            // 4. Download Progress Window — Dark & Light (with segments & per-download speed limit)
            runOnEdt {
                SkinManager.applySkin(SkinManager.SKIN_ENHANCED, saveConfig = false)
                ThemeManager.applyTheme("dark", null, 100, saveConfig = false)
                val wnd = ProgressWindow(1401L)
                wnd.updateProgress("XDM-Enhanced-v1.4.0-android.apk", progressDone, progressSize, 6_400_000f, 26L, 68, segs)
                capture(wnd, 680, 560, out("download-progress-dark.png"))
                // Switch to the per-download Speed Limiter tab (v1.4.0)
                fun findTabs(c: java.awt.Container): javax.swing.JTabbedPane? {
                    for (ch in c.components) {
                        if (ch is javax.swing.JTabbedPane) return ch
                        if (ch is java.awt.Container) findTabs(ch)?.let { return it }
                    }
                    return null
                }
                findTabs(wnd.contentPane)?.let { tp ->
                    if (tp.tabCount > 1) {
                        tp.selectedIndex = 1
                        capture(wnd, 680, 380, out("download-speed-limiter.png", alsoRoot = false))
                    }
                }
                wnd.dispose()

                ThemeManager.applyTheme("light", null, 100, saveConfig = false)
                val wndLight = ProgressWindow(1401L)
                wndLight.updateProgress("XDM-Enhanced-v1.4.0-android.apk", progressDone, progressSize, 6_400_000f, 26L, 68, segs)
                capture(wndLight, 680, 560, out("download-progress-light.png", alsoRoot = false))
                wndLight.dispose()
            }

            // 5. New Download Dialog, Add Torrent Dialog, Network Optimizer, Scheduler, Browser Setup, About Dialog
            runOnEdt {
                SkinManager.applySkin(SkinManager.SKIN_ENHANCED, saveConfig = false)
                ThemeManager.applyTheme("dark", null, 100, saveConfig = false)

                val ndw = NewDownloadWindow()
                ndw.txtUrl.text = "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Setup-v1.4.0-win-x64.exe"
                ndw.txtFileName.text = "XDM-Enhanced-Setup-v1.4.0-win-x64.exe"
                ndw.lblFileInfo.text = "71.3 MB • Resumable (HTTP/2)"
                capture(ndw, 640, 340, out("new-download-dialog.png", alsoRoot = false))
                ndw.dispose()

                val torrentMeta = TorrentMetadata(
                    name = "ubuntu-24.04.2-desktop-amd64",
                    infoHash = "3b245504d5f72b17a0073587514027610c596b40",
                    totalSize = 6_184_752_906L,
                    pieceLength = 262_144,
                    numPieces = 23_593,
                    files = listOf(
                        TorrentFileEntry(0, "ubuntu-24.04.2-desktop-amd64.iso", 6_182_393_856L, true),
                        TorrentFileEntry(1, "SHA256SUMS", 1_024L, true),
                        TorrentFileEntry(2, "SHA256SUMS.gpg", 833L, true),
                        TorrentFileEntry(3, "README-release-notes.txt", 2_357_193L, true)
                    )
                )
                val magnet = "magnet:?xt=urn:btih:3b245504d5f72b17a0073587514027610c596b40&dn=ubuntu-24.04.2-desktop-amd64"
                val torrentDlg = NewTorrentDownloadWindow(TorrentSource.MagnetUri(magnet), initialMetadata = torrentMeta)
                capture(torrentDlg, 760, 560, out("add-torrent-dialog.png"))
                torrentDlg.dispose()

                val netOpt = NetworkOptimizerDialog(null)
                capture(netOpt, 560, 440, out("network-optimizer-dialog.png", alsoRoot = false))
                netOpt.dispose()

                val owner = JFrame()
                val sched = ScheduleWindow(owner, 1401L, modal = false)
                capture(sched, 540, 430, out("schedule-dialog.png", alsoRoot = false))
                sched.dispose()

                val ruleDlg = PostDownloadRuleDialog(owner, sampleRules[0], false)
                capture(ruleDlg, 580, 440, out("post-download-rule-dialog.png", alsoRoot = false))
                ruleDlg.dispose()
                owner.dispose()

                val browserSetup = BrowserSetupDialog(null)
                capture(browserSetup, 620, 450, out("browser-setup-dialog.png", alsoRoot = false))
                browserSetup.dispose()

                val about = AboutDialog(null)
                capture(about, 560, 500, out("about-dialog.png"))
                about.dispose()

                // Live Preview While Downloading dialog (v1.4.0)
                runCatching {
                    val ctor = xdm.app.ui.screens.PreviewDialog::class.java.getDeclaredConstructor(
                        java.awt.Window::class.java, String::class.java, String::class.java, File::class.java, Boolean::class.javaPrimitiveType
                    )
                    ctor.isAccessible = true
                    val playlist = File(dir, "Alpine_Documentary_4K_HDR.mp4.m3u8").apply { writeText("#EXTM3U\nhttp://127.0.0.1:8597/play/1403/stream.mp4\n") }
                    val prev = ctor.newInstance(null, "Alpine_Documentary_4K_HDR.mp4", "http://127.0.0.1:8597/play/1403/Alpine_Documentary_4K_HDR.mp4", playlist, true)
                    val sz = prev.preferredSize
                    capture(prev, maxOf(540, sz.width + 24), maxOf(250, sz.height + 24), out("preview-dialog.png", alsoRoot = false))
                    prev.dispose()
                }
            }

            // 6. Install all 6 sample skins so Appearance & Skin Manager lists every skin
            val sampleSkins = listOf(
                Triple("retro-hifi", "dark", "skin-retro-hifi-dark.png"),
                Triple("anime-sakura", "dark", "skin-anime-sakura-dark.png"),
                Triple("anime-sakura", "light", "skin-anime-sakura-light.png"),
                Triple("steampunk-brass", "dark", "skin-steampunk-brass-dark.png"),
                Triple("modern-aurora", "dark", "skin-modern-aurora-dark.png"),
                Triple("synthwave-outrun", "dark", "skin-synthwave-outrun-dark.png"),
                Triple("cyber-neon", "dark", "skin-cyber-neon-dark.png")
            )
            runOnEdt {
                for ((skinId, _, _) in sampleSkins) {
                    val archive = File(repoRoot, "sample-skins/$skinId.xdmskin")
                    if (archive.exists()) SkinManager.installSkin(archive)
                }
            }

            // 7. Settings Pages (Dark Theme, spacious 960x660)
            runOnEdt {
                SkinManager.applySkin(SkinManager.SKIN_ENHANCED, saveConfig = false)
                ThemeManager.applyTheme("dark", null, 100, saveConfig = false)
                val settings = SettingsWindow()
                settings.loadConfig()

                settings.selectPage("SETTINGS_SEC_APPEARANCE")
                capture(settings, 960, 660, out("settings-appearance.png") + out("skin-manager.png"))

                settings.selectPage("SETTINGS_SEC_PLUGINS")
                capture(settings, 960, 660, out("plugin-manager.png"))

                settings.selectPage("SETTINGS_MONITORING")
                capture(settings, 960, 660, out("browser-integration-settings.png"))

                settings.selectPage("SETTINGS_BITTORRENT")
                capture(settings, 960, 660, out("settings-bittorrent.png", alsoRoot = false))

                settings.selectPage("SETTINGS_NETWORK")
                capture(settings, 960, 660, out("settings-network.png", alsoRoot = false))

                settings.selectPage("MSG_ADV_TITLE")
                capture(settings, 960, 660, out("post-download-rules.png"))

                settings.dispose()
            }

            // 8. 1:1 Original XDM Preset (Dark & Light)
            runOnEdt {
                SkinManager.applySkin(SkinManager.SKIN_ORIGINAL_XDM, saveConfig = false)
                ThemeManager.applyTheme("dark", null, 100, saveConfig = false)
                val winDark = AppWindow(logoImage(256), startHidden = true)
                winDark.updateDownloadInView(0)
                capture(winDark, 1140, 680, out("skin-classic-xdm-dark.png", alsoRoot = false))
                winDark.dispose()

                ThemeManager.applyTheme("light", null, 100, saveConfig = false)
                val winLight = AppWindow(logoImage(256), startHidden = true)
                winLight.updateDownloadInView(0)
                capture(winLight, 1140, 680, out("skin-classic-xdm-light.png", alsoRoot = false))
                winLight.dispose()
            }

            // 9. All 6 Custom Schema v3 / v2 Skin Showcases (+ WindowShade & custom-skin-preview)
            for ((skinId, mode, outName) in sampleSkins) {
                runOnEdt {
                    SkinManager.applySkin(skinId, saveConfig = false)
                    val accent = if (skinId == "cyber-neon") Color(0x00, 0xF0, 0xFF) else null
                    ThemeManager.applyTheme(mode, accent, 100, saveConfig = false)
                    AppContext.config.listSelectionMode = ListSelectionMode.CLASSIC
                    val win = AppWindow(logoImage(256), startHidden = true)
                    win.applyListSelectionMode()
                    win.updateDownloadInView(0)
                    val targets = if (skinId == "cyber-neon") {
                        out(outName, alsoRoot = false) + out("custom-skin-preview.png")
                    } else {
                        out(outName, alsoRoot = false)
                    }
                    capture(win, 1180, 700, targets)
                    if (skinId == "retro-hifi") {
                        win.applyWindowShade(true)
                        capture(win, 1180, 44, out("skin-retro-hifi-shaded.png", alsoRoot = false))
                        win.applyWindowShade(false)
                    }
                    win.dispose()
                }
            }
        } finally {
            runOnEdt { SkinManager.restoreDefaults() }
            runCatching { AppContext.scheduler.stop() }
            PluginManager.shutdown()
            testPluginsDir.deleteRecursively()
        }
    }
}
