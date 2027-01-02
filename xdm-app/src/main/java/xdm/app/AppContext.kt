package xdm.app

import xdm.app.preview.Previews
import xdm.app.recording.RecordingSession
import xdm.app.ui.components.ThemeManager
import xdm.app.utils.AppLauncher
import xdm.app.utils.AutoStart
import xdm.app.utils.DownloadsFolder
import xdm.app.utils.WaylandToolkit
import xdm.app.utils.linux.X11UiScale
import xdm.capture.CaptureContext
import xdm.capture.ICapturedVideoTracker
import xdm.core.downloaders.TaskInfoDB
import xdm.core.network.http.HttpAuth
import xdm.core.util.Logger
import xdm.integration.BrowserIntegration
import xdm.manager.DownloadManager
import xdm.manager.EngineContext
import xdm.torrent.TorrentDownloadManager
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.system.exitProcess

object AppContext {
    init {
        // Media detection and the download lifecycle reach the app through these hosts; installed as
        // soon as anything uses AppContext.
        CaptureContext.host = DesktopCaptureHost
        EngineContext.host = DesktopEngineHost
    }

    lateinit var db: AppDB
    lateinit var app: IAppInstance
    lateinit var downloader: DownloadManager
    lateinit var config: IAppConfig
    lateinit var platform: IPlatformInvoke
    lateinit var queue: IQueueManager

    /** Lives in [CaptureContext], shared with the capture module; set at startup like the rest. */
    var videoTracker: ICapturedVideoTracker
        get() = CaptureContext.tracker
        set(value) {
            CaptureContext.tracker = value
        }
    lateinit var defaultDownloadFolder: String

    /** The startup temp directory; [IAppConfig.tempFolder] defaults to it and may override it. */
    lateinit var tempDir: String
    lateinit var taskInfoDB: TaskInfoDB
    lateinit var configDir: String
    lateinit var scheduler: DownloadScheduler

    val hasScheduler: Boolean
        get() = ::scheduler.isInitialized

    val hasDownloader: Boolean
        get() = ::downloader.isInitialized

    val hasConfig: Boolean
        get() = ::config.isInitialized

    val hasDb: Boolean
        get() = ::db.isInitialized

    /** True when this launch found no saved config, i.e. XDM is running for the first time. */
    var firstRun = false
        private set

    /** Answers 401 / 407 for every download client; asks the user through a Swing dialog. */
    val httpAuth: HttpAuth by lazy { HttpAuth(SwingCredentialPrompt) }

    @Volatile
    private var customTorrentManager: TorrentDownloadManager? = null
    private var torrentShutdownHook: Thread? = null

    var torrentManager: TorrentDownloadManager
        get() {
            customTorrentManager?.let { return it }
            return synchronized(this) {
                customTorrentManager?.let { return it }
                val cDir = if (::configDir.isInitialized) File(configDir) else null
                val db = if (::taskInfoDB.isInitialized) taskInfoDB else cDir?.let { TaskInfoDB(it.absolutePath) }
                val tm = TorrentDownloadManager(configDir = cDir, taskInfoDB = db)
                val hook = Thread({
                    runCatching { tm.shutdown(saveResumeData = true, timeoutMs = 2000) }
                }, "XDM-Torrent-ShutdownHook")
                runCatching { Runtime.getRuntime().addShutdownHook(hook) }
                torrentShutdownHook = hook
                customTorrentManager = tm
                tm
            }
        }
        set(value) {
            synchronized(this) {
                customTorrentManager = value
            }
        }

    fun resetTorrentManagerForTest() {
        synchronized(this) {
            torrentShutdownHook?.let {
                runCatching { Runtime.getRuntime().removeShutdownHook(it) }
                torrentShutdownHook = null
            }
            customTorrentManager = null
        }
    }

    var refreshLinkInProgress = AtomicBoolean(false)
    var refreshLinkId = AtomicLong(-1)

    fun init(args: Array<String>, configDir: String, tempDir: String) {
        this.configDir = configDir
        this.tempDir = tempDir
        defaultDownloadFolder = DownloadsFolder.resolve().absolutePath

        if (::db.isInitialized
            && ::app.isInitialized
            && ::downloader.isInitialized
            && ::config.isInitialized
            && ::platform.isInitialized
            && ::queue.isInitialized
            && CaptureContext.isReady
            && ::scheduler.isInitialized
        ) {
            firstRun = !File(configDir, AppConfig.CONFIG_FILE).exists()
            config.load()

            // Before anything touches AWT: the toolkit is fixed once it loads.
            WaylandToolkit.apply(config.nativeWayland)
            if (!WaylandToolkit.isActive) X11UiScale.apply()

            // Every download now writes here before being published, so it is the one folder that
            // has to exist before anything starts. Creating it also removes the old failure where
            // an HTTP download died on its first chunk because the download folder was missing.
            if (!File(config.tempFolder).mkdirs() && !File(config.tempFolder).isDirectory) {
                Logger.error("Unable to create temp folder ${config.tempFolder}")
            }

            if (firstRun) {
                // Follow the OS's light/dark mode, read at every startup (AppMain.setupTheme).
                config.theme = "system"
                config.themeMigrated = true

                // Only a packaged build registers itself. Under `java -jar` or an IDE the entry
                // would point at a JVM and a build-output jar, and outlive the checkout.
                if (AutoStart.isInstallerOwned) {
                    // The MSI created it (or, for another user of a per-machine install, did not);
                    // either way the app writes nothing until the user asks.
                    config.runOnStartup = AutoStart.isEnabled()
                } else if (AppLauncher.isPackaged) {
                    Logger.info("First run: enabling start-on-login")
                    config.runOnStartup = AutoStart.setEnabled(true)
                } else {
                    Logger.info("First run outside a packaged build: not enabling start-on-login")
                }
                config.save()
            } else {
                // Entries written by older versions start XDM without --minimized. No-op on Windows.
                AutoStart.sync()
                if (config.adoptSystemTheme()) {
                    Logger.info("Theme setting migrated to ${config.theme}")
                    config.save()
                }
            }

            // xdm-app:// is registered by the installers (MSI, Linux packages' .desktop file, macOS
            // Info.plist), never by the app (PACKAGING.md §5.4).

            Logger.info("Setting up look-and-feel theme: ${config.theme}, accent: ${config.accentColor}")
            ThemeManager.init(config)

            Logger.info("Setting up global authenticator...")
            config.applyAuthConfig()

            Logger.info("Loading translations...")
            I8N.loadTexts(config.lang)

            val safeMode = args.contains("--safe-mode") || args.contains("--no-plugins") || config.safeMode

            // Taking the integration port is also how XDM decides it is the only instance, so this
            // happens before the UI exists - but after the theme and translations, so both paths
            // out of here can talk to the user. The accept loop starts only once the services and
            // the window are up; connections that arrive meanwhile wait in the listen backlog.
            when (BrowserIntegration.acquire(args)) {
                BrowserIntegration.Acquired.Primary -> {
                    if (args.any { it.equals("--shutdown", ignoreCase = true) || it.equals("--exit", ignoreCase = true) || it.equals("--quit", ignoreCase = true) }) {
                        Logger.info("XDM", "--shutdown called but no primary instance was running.")
                        exitProcess(0)
                    }
                    Previews.cleanUp()
                    xdm.app.plugins.PluginManager.init(safeMode = safeMode)
                    runCatching {
                        Runtime.getRuntime().addShutdownHook(Thread({
                            runCatching { xdm.app.plugins.PluginManager.shutdown() }
                        }, "XDM-Plugin-ShutdownHook"))
                    }
                    db.loadRecords()
                    app.run(args)
                    // Mark startup healthy shortly after the UI and services finish coming up,
                    // rather than only during clean shutdown (which a hard kill never hits).
                    Thread {
                        runCatching {
                            Thread.sleep(5_000L)
                            xdm.app.plugins.PluginManager.markStartupSuccessful()
                        }
                    }.apply {
                        isDaemon = true
                        name = "XDM-Plugin-StartupHealthy"
                    }.start()
                    // Class-list recording only (packaging/recording); the class isn't touched otherwise.
                    System.getProperty(RecordingSession.PROPERTY)?.let { RecordingSession.start(it) }
                    BrowserIntegration.serve()
                }

                BrowserIntegration.Acquired.AnotherInstance -> {
                    Logger.info("XDM is already running; asked it to show its window")
                    exitProcess(0)
                }

                BrowserIntegration.Acquired.PortTaken -> {
                    Logger.error("Port ${BrowserIntegration.PORT} is in use by another program")
                    val raw = I8N.text("ERR_PORT_IN_USE")
                    app.showFatalError(
                        if (!raw.isNullOrBlank()) String.format(raw, BrowserIntegration.PORT.toString())
                        else "Another program is using port ${BrowserIntegration.PORT}, which XDM needs." +
                            " Please close that program and start XDM again."
                    )
                    exitProcess(1)
                }
            }
            return
        }
        throw IllegalStateException("All services are not initialized properly")
    }
}
