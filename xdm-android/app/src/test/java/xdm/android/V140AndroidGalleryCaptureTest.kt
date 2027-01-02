package xdm.android

import android.app.Activity
import android.app.Dialog
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowLooper
import xdm.android.adblock.FilterListsScreen
import xdm.android.download.AndroidCredentialPrompt
import xdm.android.download.AndroidSettings
import xdm.android.download.ChecksumSheet
import xdm.android.download.DestinationRows
import xdm.android.download.Downloads
import xdm.android.download.ProgressSheet
import xdm.android.download.TorrentDownloadDialog
import xdm.android.settings.SettingsScreen
import xdm.android.settings.StartupChecks
import xdm.core.downloaders.DownloadType
import xdm.core.downloaders.HttpDownloadTaskInfo
import xdm.core.downloaders.web.SegmentProgress
import xdm.core.network.http.AuthScope
import xdm.core.network.http.HeaderMap
import xdm.manager.DbRecord
import xdm.manager.RecordStatus
import xdm.manager.torrent.FilePriority
import xdm.manager.torrent.TorrentFile
import xdm.manager.torrent.TorrentInfo
import xdm.manager.torrent.TorrentSelection
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

/**
 * Renders actual Android UI screenshots via Robolectric Native Graphics (Android Skia + FreeType + HarfBuzz).
 * Opt-in via `-Dxdm.capture.android.gallery=true` so standard CI unit test runs remain fast.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = XdmApplication::class)
class V140AndroidGalleryCaptureTest {

    companion object {
        // 390 x 844 dp at xxhdpi (3x) -> 1170 x 2532 px (modern flagship Android aspect ratio)
        private const val WIDTH_PX = 1170
        private const val HEIGHT_PX = 2532

        private fun outputDirs(): List<File> {
            val cwd = File(".").canonicalFile
            val repoRoot = when {
                cwd.name == "app" && cwd.parentFile?.name == "xdm-android" -> cwd.parentFile?.parentFile ?: cwd
                cwd.name == "xdm-android" -> cwd.parentFile ?: cwd
                else -> cwd
            }
            return listOf(
                File(repoRoot, "screenshots/android").apply { mkdirs() },
                File(repoRoot, "website/public/assets/site/screenshots/android").apply { mkdirs() },
            )
        }

        private fun saveBitmap(bmp: Bitmap, name: String) {
            for (dir in outputDirs()) {
                val out = File(dir, name)
                FileOutputStream(out).use { fos ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
                assertTrue("Screenshot written: ${out.absolutePath}", out.exists() && out.length() > 2000)
            }
        }

        private fun renderFullScreen(view: View): Bitmap {
            val wSpec = View.MeasureSpec.makeMeasureSpec(WIDTH_PX, View.MeasureSpec.EXACTLY)
            val hSpec = View.MeasureSpec.makeMeasureSpec(HEIGHT_PX, View.MeasureSpec.EXACTLY)
            view.measure(wSpec, hSpec)
            view.layout(0, 0, WIDTH_PX, HEIGHT_PX)
            val bmp = Bitmap.createBitmap(WIDTH_PX, HEIGHT_PX, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            view.draw(canvas)
            return bmp
        }

        private fun renderBottomSheetOver(backdrop: View, dialog: Dialog): Bitmap {
            val base = renderFullScreen(backdrop)
            val canvas = Canvas(base)
            // Standard Android dialog dim scrim
            canvas.drawColor(Color.argb(148, 0, 0, 0))

            val content = dialog.window?.decorView?.findViewById<View>(android.R.id.content)
                ?: dialog.window?.decorView
                ?: return base
            val sheetView = if (content is ViewGroup && content.childCount > 0) content.getChildAt(0) else content
            val wSpec = View.MeasureSpec.makeMeasureSpec(WIDTH_PX, View.MeasureSpec.EXACTLY)
            val hSpec = View.MeasureSpec.makeMeasureSpec((HEIGHT_PX * 0.85f).toInt(), View.MeasureSpec.AT_MOST)
            sheetView.measure(wSpec, hSpec)
            val sh = sheetView.measuredHeight.coerceAtMost(HEIGHT_PX)
            sheetView.layout(0, 0, WIDTH_PX, sh)
            canvas.save()
            canvas.translate(0f, (HEIGHT_PX - sh).toFloat())
            sheetView.draw(canvas)
            canvas.restore()
            return base
        }

        private fun idle() {
            ShadowLooper.idleMainLooper()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }

        private fun findFirstEditText(root: View): EditText? {
            if (root is EditText) return root
            if (root is ViewGroup) {
                for (i in 0 until root.childCount) {
                    findFirstEditText(root.getChildAt(i))?.let { return it }
                }
            }
            return null
        }

        private fun findAllEditTexts(root: View, out: MutableList<EditText> = mutableListOf()): List<EditText> {
            if (root is EditText) out.add(root)
            if (root is ViewGroup) {
                for (i in 0 until root.childCount) findAllEditTexts(root.getChildAt(i), out)
            }
            return out
        }

        private fun findScrollView(root: View): ScrollView? {
            if (root is ScrollView) return root
            if (root is ViewGroup) {
                for (i in 0 until root.childCount) {
                    findScrollView(root.getChildAt(i))?.let { return it }
                }
            }
            return null
        }

        /** Minimal valid bencoded multi-file .torrent so TorrentDownloadDialog parses real files natively. */
        private fun buildSampleTorrentBytes(): ByteArray {
            val out = ByteArrayOutputStream()
            fun str(s: String) {
                val b = s.toByteArray(Charsets.UTF_8)
                out.write("${b.size}:".toByteArray(Charsets.US_ASCII))
                out.write(b)
            }
            fun num(n: Long) = out.write("i${n}e".toByteArray(Charsets.US_ASCII))
            fun fileEntry(len: Long, vararg parts: String) {
                out.write('d'.code)
                str("length"); num(len)
                str("path"); out.write('l'.code)
                parts.forEach { str(it) }
                out.write('e'.code)
                out.write('e'.code)
            }

            out.write('d'.code)
            str("announce"); str("https://torrent.ubuntu.com/announce")
            str("info"); out.write('d'.code)
            str("files"); out.write('l'.code)
            fileEntry(5_153_960_755L, "ubuntu-24.04.2-desktop-amd64.iso")
            fileEntry(1_024L, "SHA256SUMS")
            fileEntry(833L, "SHA256SUMS.gpg")
            fileEntry(2_357_193L, "README-release-notes.txt")
            out.write('e'.code)
            str("name"); str("ubuntu-24.04.2-desktop-amd64")
            str("piece length"); num(262_144L)
            str("pieces")
            val dummyPieces = ByteArray(20) { (it + 1).toByte() }
            out.write("${dummyPieces.size}:".toByteArray(Charsets.US_ASCII))
            out.write(dummyPieces)
            out.write('e'.code)
            out.write('e'.code)
            return out.toByteArray()
        }
    }

    private fun seedAppData(activity: MainActivity): File {
        val downloads = Downloads.instance
        downloads.settings.newTabPage = AndroidSettings.NEW_TAB_START
        // Use Android SAF external-storage URI so LocationLabels formats cleanly as "Download/XDM" on host JVM
        downloads.settings.setBaseFolder("content://com.android.externalstorage.documents/tree/primary%3ADownload%2FXDM#")
        val now = System.currentTimeMillis()
        val filesFolder = File(activity.filesDir, "demo_downloads").apply { mkdirs() }
        val demoApk = File(filesFolder, "XDM-Enhanced-v1.4.0-android.apk").apply {
            writeBytes("XDM Enhanced v1.4.0 Android Release Binary Payload".toByteArray(Charsets.UTF_8))
        }

        // Seed realistic active, queued, paused, and completed records
        val records = listOf(
            DbRecord(
                id = 2001L,
                size = 71_303_168L,
                downloaded = 51_338_280L,
                progress = 72,
                date = now - 120_000,
                fileName = "XDM-Enhanced-Setup-v1.4.0-win-x64.exe",
                eta = 4L,
                speed = 5_242_880f,
                selected = false,
                status = RecordStatus.DOWNLOADING,
                downloadType = DownloadType.Http,
                categoryId = "CAT_PROGRAMS",
                speedLimit = 8192,
            ),
            DbRecord(
                id = 2002L,
                size = 4_294_967_296L,
                downloaded = 1_889_785_610L,
                progress = 44,
                date = now - 480_000,
                fileName = "ubuntu-24.04.2-desktop-amd64.iso",
                eta = 215L,
                speed = 11_200_000f,
                selected = false,
                status = RecordStatus.DOWNLOADING,
                downloadType = DownloadType.Torrent,
                categoryId = "CAT_COMPRESSED",
            ),
            DbRecord(
                id = 2003L,
                size = 1_887_436_800L,
                downloaded = 0L,
                progress = 0,
                date = now - 300_000,
                fileName = "Alpine_Documentary_4K_HDR.mp4",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.READY,
                downloadType = DownloadType.Hls,
                categoryId = "CAT_VIDEOS",
            ),
            DbRecord(
                id = 2004L,
                size = 314_572_800L,
                downloaded = 110_100_480L,
                progress = 35,
                date = now - 1_800_000,
                fileName = "OpenSource_Soundtrack_FLAC.zip",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.PAUSED,
                downloadType = DownloadType.Http,
                categoryId = "CAT_MUSIC",
            ),
            DbRecord(
                id = 2005L,
                size = 78_014_464L,
                downloaded = 78_014_464L,
                progress = 100,
                date = now - 3_600_000,
                fileName = "XDM-Enhanced-v1.4.0-android.apk",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Http,
                categoryId = "CAT_PROGRAMS",
            ),
            DbRecord(
                id = 2006L,
                size = 38_797_312L,
                downloaded = 38_797_312L,
                progress = 100,
                date = now - 7_200_000,
                fileName = "XDM_Enhanced_Plugin_SDK_v2_Guide.pdf",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Http,
                categoryId = "CAT_DOCUMENTS",
            ),
            DbRecord(
                id = 2007L,
                size = 184_549_376L,
                downloaded = 184_549_376L,
                progress = 100,
                date = now - 14_400_000,
                fileName = "Alpine_Trailer_1080p.mp4",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Hls,
                categoryId = "CAT_VIDEOS",
            ),
            DbRecord(
                id = 2008L,
                size = 42_991_616L,
                downloaded = 42_991_616L,
                progress = 100,
                date = now - 28_800_000,
                fileName = "Ubuntu_Release_Archive.zip",
                eta = 0L,
                speed = 0f,
                selected = false,
                status = RecordStatus.FINISHED,
                downloadType = DownloadType.Http,
                categoryId = "CAT_COMPRESSED",
            ),
        )
        records.forEach { downloads.store.add(it) }

        // Task metadata for active download + finished checksum target
        downloads.taskInfoDB.saveHttpTask(
            HttpDownloadTaskInfo(
                id = 2001L,
                url = "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Setup-v1.4.0-win-x64.exe",
                fileName = "XDM-Enhanced-Setup-v1.4.0-win-x64.exe",
                respectFileName = true,
                cookie = null,
                headers = null,
                origin = null,
                categoryId = "CAT_PROGRAMS",
                targetFolder = filesFolder.absolutePath,
                maxPiece = 8,
                authInfo = null,
                knownFileSize = 71_303_168L,
            ),
        )
        downloads.taskInfoDB.saveHttpTask(
            HttpDownloadTaskInfo(
                id = 2005L,
                url = "https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-v1.4.0-android.apk",
                fileName = demoApk.name,
                respectFileName = true,
                cookie = null,
                headers = null,
                origin = null,
                categoryId = "CAT_PROGRAMS",
                targetFolder = filesFolder.absolutePath,
                maxPiece = 8,
                authInfo = null,
                knownFileSize = demoApk.length(),
            ),
        )

        // Feed live multi-segment progress to AndroidUiSink so SegmentBar renders individual connections
        val partLen = 71_303_168L / 8
        val segs = listOf(
            SegmentProgress(0L, partLen, partLen, 1L, "Done"),
            SegmentProgress(partLen, partLen, partLen, 2L, "Done"),
            SegmentProgress(partLen * 2, partLen, partLen, 3L, "Done"),
            SegmentProgress(partLen * 3, partLen, (partLen * 0.88).toLong(), 4L, "Receiving"),
            SegmentProgress(partLen * 4, partLen, (partLen * 0.72).toLong(), 5L, "Receiving"),
            SegmentProgress(partLen * 5, partLen, (partLen * 0.56).toLong(), 6L, "Receiving"),
            SegmentProgress(partLen * 6, partLen, (partLen * 0.34).toLong(), 7L, "Receiving"),
            SegmentProgress(partLen * 7, partLen, (partLen * 0.12).toLong(), 8L, "Receiving"),
        )
        downloads.host.ui.progress(2001L, "XDM-Enhanced-Setup-v1.4.0-win-x64.exe", 51_338_280L, 71_303_168L, 5_242_880f, 4L, 72, segs, emptyList(), null)

        // Seed browser bookmarks so Browser start page renders crisp shortcut tiles
        val lib = AppServices.library
        val shortcuts = listOf(
            "https://github.com/jakepanlilio2000/XDM-Enhanced" to "XDM Enhanced",
            "https://jakepanlilio2000.github.io/XDM-Enhanced/" to "Documentation",
            "https://releases.ubuntu.com/" to "Ubuntu",
            "https://archive.org/" to "Archive.org",
            "https://f-droid.org/" to "F-Droid",
            "https://developer.mozilla.org/" to "MDN Docs",
            "https://www.wikipedia.org/" to "Wikipedia",
            "https://www.kernel.org/" to "Kernel.org",
        )
        shortcuts.forEach { (url, title) -> lib.addBookmark(url, title) }
        Thread.sleep(200)
        // Open a fresh Start Page tab so the native Browser home screen displays all seeded shortcut tiles
        AppServices.tabs.newTab(null, incognito = false)
        downloads.host.ui.downloadAdded(2001L)
        idle()

        return demoApk
    }

    private fun buildSampleTorrentInfo(): TorrentInfo = TorrentInfo(
        v1 = "3b245504d5f72b17a0073587514027610c596b40",
        v2 = "",
        name = "ubuntu-24.04.2-desktop-amd64",
        totalSize = 4_297_326_592L,
        pieceLength = 262_144,
        numPieces = 16_393,
        flags = 0,
        comment = "Ubuntu Desktop 24.04.2 LTS Official Release",
        creator = "mktorrent 1.1",
        creationDate = 1_767_225_600L,
        files = listOf(
            TorrentFile(4_294_967_296L, 0L, FilePriority.NORMAL, 0, "ubuntu-24.04.2-desktop-amd64/ubuntu-24.04.2-desktop-amd64.iso"),
            TorrentFile(1_024L, 0L, FilePriority.NORMAL, 0, "ubuntu-24.04.2-desktop-amd64/SHA256SUMS"),
            TorrentFile(833L, 0L, FilePriority.NORMAL, 0, "ubuntu-24.04.2-desktop-amd64/SHA256SUMS.gpg"),
            TorrentFile(2_357_439L, 0L, FilePriority.NORMAL, 0, "ubuntu-24.04.2-desktop-amd64/README-release-notes.txt"),
        ),
    )

    private fun captureTorrentDialog(activity: MainActivity, root: View) {
        val sheetCls = Class.forName("xdm.android.download.TorrentDownloadDialog\$Sheet")
        val ctor = sheetCls.getDeclaredConstructor(
            Activity::class.java,
            String::class.java,
            ByteArray::class.java,
            String::class.java,
            HeaderMap::class.java,
            String::class.java,
            Function0::class.java,
        ).apply { isAccessible = true }
        val sheetObj = ctor.newInstance(
            activity,
            null,
            buildSampleTorrentBytes(),
            "ubuntu-24.04.2-desktop-amd64.torrent",
            null,
            null,
            null,
        )
        sheetCls.getDeclaredMethod("open").apply { isAccessible = true }.invoke(sheetObj)

        val info = buildSampleTorrentInfo()
        sheetCls.getDeclaredField("key").apply { isAccessible = true }.set(sheetObj, info.key)
        val nameView = sheetCls.getDeclaredField("nameValue").apply { isAccessible = true }.get(sheetObj) as TextView
        nameView.text = info.name
        val rows = sheetCls.getDeclaredField("rows").apply { isAccessible = true }.get(sheetObj) as DestinationRows
        rows.fileNameChanged(info.name)
        sheetCls.getDeclaredMethod("showSelection", TorrentSelection::class.java).apply { isAccessible = true }
            .invoke(sheetObj, TorrentSelection(info))
        sheetCls.getDeclaredMethod("showState", String::class.java).apply { isAccessible = true }.invoke(sheetObj, "")
        sheetCls.getDeclaredMethod("updateButtons").apply { isAccessible = true }.invoke(sheetObj)

        ShadowDialog.getLatestDialog()?.let { dlg ->
            saveBitmap(renderBottomSheetOver(root, dlg), "android-torrent-dialog.png")
            dlg.dismiss()
        }
        Thread.sleep(100)
        idle()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-night-xxhdpi")
    fun captureDarkAndroidGallery() {
        assumeTrue("true" == System.getProperty("xdm.capture.android.gallery"))

        val controller = Robolectric.buildActivity(MainActivity::class.java).create().start().resume().visible()
        val activity = controller.get()
        StartupChecks.dismiss()
        idle()

        val demoApk = seedAppData(activity)
        // Refresh Browser home shortcuts by toggling away and back
        val root = activity.findViewById<View>(R.id.root)
        activity.findViewById<View>(R.id.tab_downloads).performClick()
        idle()
        // Hide folder warning banner for clean showcase shot
        activity.findViewById<View>(R.id.tab_downloads_content).findViewById<View>(R.id.list_folder_banner).visibility = View.GONE
        idle()

        // 1. Android Downloads Tab (Dark)
        saveBitmap(renderFullScreen(root), "android-downloads-dark.png")

        // 2. Android Progress Sheet with Per-Download Speed Limit (Dark)
        ProgressSheet.show(activity, 2001L)
        idle()
        ShadowDialog.getLatestDialog()?.let { dlg ->
            saveBitmap(renderBottomSheetOver(root, dlg), "android-progress-sheet.png")
            dlg.dismiss()
        }
        idle()

        // 3. Android BitTorrent Add Dialog with multi-file tree (Dark)
        captureTorrentDialog(activity, root)

        // 4. Android HTTP Basic/Digest/NTLM Credential Prompt (Dark)
        val authThread = Thread {
            AndroidCredentialPrompt.ask(AuthScope(proxy = false, host = "files.example.org", port = 443, realm = "Protected Archive"), false)
        }.apply { isDaemon = true; start() }
        Thread.sleep(150)
        idle()
        ShadowDialog.getLatestDialog()?.let { dlg ->
            val fields = findAllEditTexts(dlg.window!!.decorView)
            if (fields.size >= 2) {
                fields[0].setText("developer")
                fields[1].setText("xdm-secret-pass")
            }
            idle()
            saveBitmap(renderBottomSheetOver(root, dlg), "android-auth-prompt.png")
            dlg.dismiss()
        }
        authThread.join(1000)
        idle()

        // 5. Android Files Tab (Dark)
        activity.findViewById<View>(R.id.tab_files).performClick()
        idle()
        saveBitmap(renderFullScreen(root), "android-files-dark.png")

        // 6. Android Checksum Verification Sheet with live SHA-256 Match (Dark)
        val finishedRec = Downloads.instance.store.getById(2005L)!!
        val expectedSha = demoApk.inputStream().use { ChecksumSheet.compute(it)!!.sha256 }
        ChecksumSheet.show(activity, finishedRec)
        Thread.sleep(250)
        idle()
        ShadowDialog.getLatestDialog()?.let { dlg ->
            findFirstEditText(dlg.window!!.decorView)?.setText(expectedSha)
            idle()
            saveBitmap(renderBottomSheetOver(root, dlg), "android-checksum-sheet.png")
            dlg.dismiss()
        }
        idle()

        // 7. Android Built-in Ad-Blocking Browser Start Page (Dark)
        activity.findViewById<View>(R.id.tab_browser).performClick()
        Thread.sleep(150)
        idle()
        saveBitmap(renderFullScreen(root), "android-browser-dark.png")

        // 8. Android Ad Blocker Filter Lists Screen (Dark)
        FilterListsScreen(activity, AppServices.adBlocker).show()
        Thread.sleep(150)
        idle()
        ShadowDialog.getLatestDialog()?.let { dlg ->
            val content = dlg.window!!.decorView.findViewById<View>(android.R.id.content)
            saveBitmap(renderFullScreen(content), "android-adblock-lists.png")
            dlg.dismiss()
        }
        idle()

        // 9. Android Settings Screen — Top (Downloads & Browser), Bottom (Appearance & About v1.4.0), and BitTorrent
        val settingsScreen = SettingsScreen(activity)
        settingsScreen.show()
        idle()
        ShadowDialog.getLatestDialog()?.let { dlg ->
            val content = dlg.window!!.decorView.findViewById<View>(android.R.id.content)
            saveBitmap(renderFullScreen(content), "android-settings-dark.png")

            findScrollView(content)?.let { sv ->
                val child = sv.getChildAt(0)
                if (child != null) {
                    val maxScroll = (child.measuredHeight - sv.measuredHeight).coerceAtLeast(0)
                    sv.scrollTo(0, maxScroll)
                    saveBitmap(renderFullScreen(content), "android-settings-about.png")
                }
            }

            // Append BitTorrent settings section (hidden only on host JVM where Android JNI .so isn't loaded)
            runCatching {
                val btMethod = SettingsScreen::class.java.getDeclaredMethod("bitTorrent")
                btMethod.isAccessible = true
                btMethod.invoke(settingsScreen)
            }
            idle()
            // Re-measure after appending BitTorrent rows, then scroll to show BitTorrent settings
            renderFullScreen(content)
            findScrollView(content)?.let { sv ->
                val child = sv.getChildAt(0)
                if (child != null) {
                    val maxScroll = (child.measuredHeight - sv.measuredHeight).coerceAtLeast(0)
                    sv.scrollTo(0, maxScroll)
                    saveBitmap(renderFullScreen(content), "android-settings-bittorrent.png")
                }
            }
            dlg.dismiss()
        }
        idle()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-notnight-xxhdpi")
    fun captureLightAndroidGallery() {
        assumeTrue("true" == System.getProperty("xdm.capture.android.gallery"))

        val controller = Robolectric.buildActivity(MainActivity::class.java).create().start().resume().visible()
        val activity = controller.get()
        StartupChecks.dismiss()
        idle()

        seedAppData(activity)
        val root = activity.findViewById<View>(R.id.root)

        // 10. Android Downloads Tab (Light)
        activity.findViewById<View>(R.id.tab_downloads).performClick()
        idle()
        activity.findViewById<View>(R.id.tab_downloads_content).findViewById<View>(R.id.list_folder_banner).visibility = View.GONE
        idle()
        saveBitmap(renderFullScreen(root), "android-downloads-light.png")

        // 11. Android Built-in Ad-Blocking Browser Start Page (Light)
        activity.findViewById<View>(R.id.tab_browser).performClick()
        Thread.sleep(150)
        idle()
        saveBitmap(renderFullScreen(root), "android-browser-light.png")
    }
}
