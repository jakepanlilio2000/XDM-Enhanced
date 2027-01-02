package xdm.app.ui.screens

import com.formdev.flatlaf.FlatClientProperties
import xdm.app.AppContext
import xdm.app.I8N.text
import xdm.app.preview.Previews
import xdm.app.skins.SkinRegion
import xdm.app.skins.SkinStyleResolver
import xdm.app.ui.components.AppMenuHandler
import xdm.app.ui.components.CategoryStyle
import xdm.app.ui.components.CircularProgress
import xdm.app.ui.components.MessageBox
import xdm.app.ui.components.SegmentDetailTable
import xdm.app.ui.components.SegmentPanel
import xdm.app.ui.components.SegmentVisualizationBar
import xdm.app.ui.components.SkinBackgroundPanel
import xdm.app.ui.components.ThemeManager
import xdm.app.ui.components.moreButton
import xdm.app.utils.FontIcon
import xdm.app.utils.RemixIcon
import xdm.app.utils.ScaledEmptyBorder
import xdm.app.utils.WEBSITE_URL
import xdm.app.utils.createIcon
import xdm.app.utils.openFileExternal
import xdm.app.utils.openFolderExternal
import xdm.app.utils.openInDefaultBrowser
import xdm.app.utils.px
import xdm.app.utils.scaledInsets
import xdm.app.utils.scaledSize
import xdm.app.utils.windowIconImages
import xdm.core.downloaders.DownloadError
import xdm.core.downloaders.DownloadType
import xdm.core.downloaders.web.SegmentProgress
import xdm.core.util.FormatHelper.formatSize
import xdm.core.util.FormatHelper.toLongEta
import xdm.core.util.Logger
import xdm.core.util.MovePhase
import xdm.manager.BatchFileCounts
import xdm.manager.DbRecord
import xdm.manager.RecordStatus
import xdm.manager.getFileFolder
import xdm.torrent.TorrentProgressSnapshot
import xdm.torrent.TorrentTaskState
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Font
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import java.awt.Taskbar
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.io.File
import javax.swing.*

class ProgressWindow(val id: Long) : JFrame() {

    private companion object {
        val windowProgressTaskbar: Taskbar? by lazy {
            runCatching {
                if (!Taskbar.isTaskbarSupported()) return@runCatching null
                Taskbar.getTaskbar().takeIf { it.isSupported(Taskbar.Feature.PROGRESS_VALUE_WINDOW) }
            }.getOrNull()
        }
    }

    private var isError: Boolean = false
    private val textBuf = StringBuilder(100)
    private var lastProgressTick = System.currentTimeMillis()
    private val stallWatchdog = Timer(200) { checkStall() }

    fun checkStall() {
        if (dialogState == DialogState.DOWNLOADING) {
            val elapsed = System.currentTimeMillis() - lastProgressTick
            if (elapsed >= 500 && lastProgressTick > 0) {
                lblStat3.text = "Transfer rate: ---"
                lblStat4.text = "Time left: ---"
            }
        }
    }
    private val themeListener = ThemeManager.ThemeChangeListener {
        applySkinStyles()
        repaint()
    }

    val lblFileName = JLabel("---").apply {
        font = font.deriveFont(Font.BOLD, 13f.px)
    }

    val lblCategoryIcon = JLabel(CategoryStyle.createCategoryIcon(null, size = 36)).apply {
        border = ScaledEmptyBorder(0, 0, 0, 8)
        verticalAlignment = SwingConstants.TOP
    }

    val lblCategory = JLabel("---").apply {
        font = font.deriveFont(11f.px)
        foreground = Color.GRAY
    }

    val lblUrlOrSource = JLabel("---").apply {
        font = font.deriveFont(11f.px)
        foreground = Color.GRAY
    }

    val lblDestination = JLabel("---").apply {
        font = font.deriveFont(11f.px)
        foreground = Color.GRAY
    }

    val lblStat = JLabel(text("DWN_TITLE")).apply {
        font = font.deriveFont(Font.BOLD, 11f.px)
        foreground = UIManager.getColor("Label.foreground")
    }

    val lblStat1 = JLabel("0%").apply {
        font = font.deriveFont(Font.BOLD, 11f.px)
    }

    val lblStat2 = JLabel("---").apply {
        font = font.deriveFont(11f.px)
    }

    val lblStat3 = JLabel("---").apply {
        font = font.deriveFont(11f.px)
    }

    val lblStat4 = JLabel("---").apply {
        font = font.deriveFont(11f.px)
    }

    val lblResumeCap = JLabel("Yes").apply {
        font = font.deriveFont(11f.px)
    }

    val lblFileSize = JLabel("---").apply {
        font = font.deriveFont(11f.px)
    }

    val lblActiveConnections = JLabel("---").apply {
        font = font.deriveFont(11f.px)
    }

    val lblTorrentSwarm = JLabel("").apply {
        font = font.deriveFont(11f.px)
        foreground = Color(56, 139, 253)
        isVisible = false
    }

    val progressBar = JProgressBar(0, 100).apply {
        isStringPainted = true
        font = font.deriveFont(Font.BOLD, 11f.px)
        putClientProperty(FlatClientProperties.STYLE, "arc: 8")
        preferredSize = Dimension(Short.MAX_VALUE.toInt(), 20.px)
    }

    val segmentVisualizationBar = SegmentVisualizationBar().apply { isVisible = false }
    val segmentDetailTable = SegmentDetailTable().apply { isVisible = false }
    private var lastSegments: Collection<SegmentProgress> = emptyList()

    // Keep segPanel referencing the visualization bar for backward compatibility
    val segPanel: SegmentPanel get() = segmentVisualizationBar

    // Keep CircularProgress instance for backward compatibility
    val prg = CircularProgress().apply {
        value = 0
        preferredSize = scaledSize(80, 80)
        minimumSize = scaledSize(80, 80)
    }

    private var helpUrl: String? = null
    private val lblHelp = JLabel(text("ERR_HELP_LINK")).apply {
        isVisible = false
        font = font.deriveFont(font.size2D - 1f)
        cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        foreground = UIManager.getColor("ProgressBar.foreground")
        addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                helpUrl?.let { openInDefaultBrowser(it) }
            }
        })
    }

    enum class DialogState {
        DOWNLOADING,
        PAUSING,
        PAUSED,
        RESUMING,
        COMPLETED,
        ERROR
    }

    var dialogState: DialogState = DialogState.DOWNLOADING
        private set

    var detailsVisible: Boolean = true
        private set

    val btnDetailsToggle = JButton(text("DWN_HIDE_DETAILS")).apply {
        font = font.deriveFont(11f.px)
        addActionListener { toggleDetails() }
    }

    private lateinit var btnMore: JButton

    val btnOpenFile = JButton(text("CTX_OPEN_FILE"), FontIcon(RemixIcon.FILE_LINE, 16.px)).apply {
        isVisible = false
        addActionListener { openFile() }
    }

    val btnPauseResume = JButton(text("MENU_PAUSE"), FontIcon(RemixIcon.PAUSE_CIRCLE_LINE, 16.px)).apply {
        addActionListener { togglePauseResume() }
    }

    val btnCancel = JButton("Cancel", FontIcon(RemixIcon.CLOSE_CIRCLE_LINE, 16.px)).apply {
        addActionListener { cancelDownload() }
    }

    val btnOpenFolder = JButton("Open Folder", FontIcon(RemixIcon.FOLDER_LINE, 16.px)).apply {
        addActionListener { openFolder() }
    }

    val btnTorrentDetails = JButton("Torrent Options...", FontIcon(RemixIcon.SETTINGS_4_LINE, 16.px)).apply {
        isVisible = false
        addActionListener { showTorrentDetails() }
    }

    val btnHide = JButton(text("DWN_HIDE")).apply {
        addActionListener { hideWindow() }
    }

    // Options on completion checkboxes
    val chkCloseOnFinish = JCheckBox(text("DWN_OPT_CLOSE")).apply {
        font = font.deriveFont(11.5f.px)
        isSelected = false
    }

    val chkShutdownOnFinish = JCheckBox(text("DWN_OPT_SHUTDOWN")).apply {
        font = font.deriveFont(11.5f.px)
        isSelected = false
    }

    val chkPlaySound = JCheckBox(text("DWN_OPT_SOUND")).apply {
        font = font.deriveFont(11.5f.px)
        isSelected = AppContext.config.playSound
        addActionListener {
            AppContext.config.playSound = isSelected
            AppContext.config.save()
        }
    }

    private val collapsibleDetailsPanel = JPanel(BorderLayout(0, 4.px)).apply {
        isOpaque = false
        val headerLbl = JLabel(text("DWN_SEGMENT_TITLE")).apply {
            font = font.deriveFont(Font.BOLD, 11f.px)
            foreground = UIManager.getColor("Label.disabledForeground") ?: Color.GRAY
            border = ScaledEmptyBorder(4, 2, 2, 2)
        }
        add(headerLbl, BorderLayout.NORTH)
        val center = Box.createVerticalBox().apply {
            add(segmentVisualizationBar)
            add(Box.createVerticalStrut(6.px))
            add(segmentDetailTable)
        }
        add(center, BorderLayout.CENTER)
    }

    init {
        title = text("DWN_TITLE")
        iconImages = windowIconImages
        defaultCloseOperation = DO_NOTHING_ON_CLOSE

        initUI()
        loadInitialRecordInfo()
        stallWatchdog.start()

        rootPane.registerKeyboardAction(
            { hideWindow() },
            KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        )

        addWindowListener(object : WindowAdapter() {
            private var focused = false

            override fun windowActivated(e: WindowEvent) {
                if (focused) return
                focused = true
                btnPauseResume.requestFocusInWindow()
            }
            override fun windowClosing(e: WindowEvent) {
                hideWindow()
            }
            override fun windowClosed(e: WindowEvent) {
                System.gc()
            }
        })
    }

    lateinit var tabbedPane: JTabbedPane
        private set

    override fun dispose() {
        stallWatchdog.stop()
        ThemeManager.removeThemeListener(themeListener)
        try {
            ToolTipManager.sharedInstance().unregisterComponent(segmentVisualizationBar)
        } catch (_: Throwable) {}
        super.dispose()
    }

    private fun applySkinStyles() {
        val barArc = SkinStyleResolver.resolveProgressBarArc(SkinRegion.PROGRESS_MODAL)
        val btnArc = SkinStyleResolver.resolveButtonArc(SkinRegion.PROGRESS_MODAL)
        val cornerArc = SkinStyleResolver.resolveCornerArc(SkinRegion.PROGRESS_MODAL)
        progressBar.putClientProperty("ProgressBar.arc", barArc)
        btnPauseResume.putClientProperty("Button.arc", btnArc)
        btnCancel.putClientProperty("Button.arc", btnArc)
        btnOpenFile.putClientProperty("Button.arc", btnArc)
        btnOpenFolder.putClientProperty("Button.arc", btnArc)
        btnHide.putClientProperty("Button.arc", btnArc)
        btnDetailsToggle.putClientProperty("Button.arc", btnArc)
        if (::btnMore.isInitialized) btnMore.putClientProperty("Button.arc", btnArc)
        btnTorrentDetails.putClientProperty("Button.arc", btnArc)
        if (::tabbedPane.isInitialized) {
            tabbedPane.putClientProperty(FlatClientProperties.STYLE, "tabArc: $cornerArc")
        }
    }

    private fun initUI() {
        val root = JPanel(BorderLayout(0, 0)).apply { isOpaque = false }

        tabbedPane = JTabbedPane().apply {
            font = font.deriveFont(11.5f.px)
            isOpaque = false
            putClientProperty(FlatClientProperties.STYLE, "tabArc: ${SkinStyleResolver.resolveCornerArc(SkinRegion.PROGRESS_MODAL)}")
        }

        // Tab 1: Download Status (Reference A)
        val statusTab = buildDownloadStatusTab()
        tabbedPane.addTab(text("TAB_DOWNLOAD_STATUS"), statusTab)

        // Tab 2: Speed Limiter (Reference A)
        val speedLimiterTab = buildSpeedLimiterTab()
        tabbedPane.addTab(text("TAB_SPEED_LIMITER"), speedLimiterTab)

        // Tab 3: Options on Completion (Reference A)
        val optionsTab = buildOptionsTab()
        tabbedPane.addTab(text("TAB_OPTIONS_COMPLETION"), optionsTab)

        root.add(tabbedPane, BorderLayout.CENTER)

        contentPane = SkinBackgroundPanel(BorderLayout(), region = SkinRegion.PROGRESS_MODAL).apply {
            add(root)
        }
        ThemeManager.addThemeListener(themeListener)
        applySkinStyles()
        rootPane.defaultButton = btnPauseResume
        pack()
        size = scaledSize(580, 520)
        setLocationRelativeTo(null)
    }

    private fun buildDownloadStatusTab(): JPanel {
        val panel = JPanel(BorderLayout(0, 8.px)).apply {
            border = ScaledEmptyBorder(10, 14, 10, 14)
            isOpaque = false
        }

        // Top info card
        val topBox = Box.createVerticalBox()

        // File/Source rows
        val urlPanel = JPanel(GridBagLayout()).apply { isOpaque = false }
        val uGbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(2.px, 4.px, 2.px, 4.px)
        }

        uGbc.gridx = 0; uGbc.gridy = 0; uGbc.weightx = 0.0
        urlPanel.add(JLabel("File:").apply { font = font.deriveFont(Font.BOLD, 11f.px) }, uGbc)
        uGbc.gridx = 1; uGbc.gridy = 0; uGbc.weightx = 1.0
        urlPanel.add(lblFileName, uGbc)

        uGbc.gridx = 0; uGbc.gridy = 1; uGbc.weightx = 0.0
        urlPanel.add(JLabel("Category:").apply { font = font.deriveFont(11f.px); foreground = Color.GRAY }, uGbc)
        uGbc.gridx = 1; uGbc.gridy = 1; uGbc.weightx = 1.0
        urlPanel.add(lblCategory, uGbc)

        uGbc.gridx = 0; uGbc.gridy = 2; uGbc.weightx = 0.0
        urlPanel.add(JLabel("Source:").apply { font = font.deriveFont(11f.px); foreground = Color.GRAY }, uGbc)
        uGbc.gridx = 1; uGbc.gridy = 2; uGbc.weightx = 1.0
        urlPanel.add(lblUrlOrSource, uGbc)

        uGbc.gridx = 0; uGbc.gridy = 3; uGbc.weightx = 0.0
        urlPanel.add(JLabel("Save to:").apply { font = font.deriveFont(11f.px); foreground = Color.GRAY }, uGbc)
        uGbc.gridx = 1; uGbc.gridy = 3; uGbc.weightx = 1.0
        urlPanel.add(lblDestination, uGbc)

        val headerCard = JPanel(BorderLayout(8.px, 0)).apply {
            border = ScaledEmptyBorder(2, 2, 2, 2)
            isOpaque = false
            add(lblCategoryIcon, BorderLayout.WEST)
            add(urlPanel, BorderLayout.CENTER)
        }
        topBox.add(headerCard)
        topBox.add(Box.createVerticalStrut(4.px))

        // Transfer statistics grid (Reference A layout)
        val statsGrid = JPanel(GridBagLayout()).apply {
            border = ScaledEmptyBorder(4, 4, 4, 4)
            isOpaque = false
        }
        val sGbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(2.px, 4.px, 2.px, 4.px)
        }

        // Row 0: Status & File size
        sGbc.gridx = 0; sGbc.gridy = 0; sGbc.weightx = 0.5
        statsGrid.add(lblStat, sGbc)
        sGbc.gridx = 1; sGbc.gridy = 0; sGbc.weightx = 0.5
        statsGrid.add(lblFileSize, sGbc)

        // Row 1: Downloaded bytes & Transfer rate
        sGbc.gridx = 0; sGbc.gridy = 1; sGbc.weightx = 0.5
        statsGrid.add(lblStat2, sGbc)
        sGbc.gridx = 1; sGbc.gridy = 1; sGbc.weightx = 0.5
        statsGrid.add(lblStat3, sGbc)

        // Row 2: Time left & Resume capability
        sGbc.gridx = 0; sGbc.gridy = 2; sGbc.weightx = 0.5
        statsGrid.add(lblStat4, sGbc)
        sGbc.gridx = 1; sGbc.gridy = 2; sGbc.weightx = 0.5
        statsGrid.add(lblResumeCap, sGbc)

        // Row 3: Active connections / Torrent swarm
        sGbc.gridx = 0; sGbc.gridy = 3; sGbc.weightx = 1.0; sGbc.gridwidth = 2
        statsGrid.add(lblTorrentSwarm, sGbc)

        sGbc.gridx = 0; sGbc.gridy = 4; sGbc.weightx = 1.0; sGbc.gridwidth = 2
        statsGrid.add(lblHelp, sGbc)

        topBox.add(statsGrid)

        // Progress bar
        val progressBox = Box.createVerticalBox().apply {
            border = ScaledEmptyBorder(4, 4, 4, 4)
            add(progressBar)
        }
        topBox.add(progressBox)

        // Action buttons row (Reference A: More | Hide details | Pause | Cancel)
        btnMore = moreButton(this, id, { detailsVisible }, ::addMenuItems) { show ->
            if (show != detailsVisible) toggleDetails()
        }.apply {
            font = font.deriveFont(11f.px)
        }
        val actionRow = JPanel(BorderLayout()).apply {
            border = ScaledEmptyBorder(4, 4, 4, 4)
            isOpaque = false
            val leftButtons = Box.createHorizontalBox().apply {
                add(btnMore)
                add(Box.createHorizontalStrut(6.px))
                add(btnDetailsToggle)
                add(Box.createHorizontalStrut(6.px))
                add(btnOpenFolder)
                add(Box.createHorizontalStrut(6.px))
                add(btnTorrentDetails)
            }
            add(leftButtons, BorderLayout.WEST)

            val rightButtons = Box.createHorizontalBox().apply {
                add(btnOpenFile)
                add(Box.createHorizontalStrut(6.px))
                add(btnPauseResume)
                add(Box.createHorizontalStrut(6.px))
                add(btnCancel)
                add(Box.createHorizontalStrut(6.px))
                add(btnHide)
            }
            add(rightButtons, BorderLayout.EAST)
        }
        topBox.add(actionRow)

        panel.add(topBox, BorderLayout.NORTH)

        // Collapsible details section (Segment visualization bar & connection detail table)
        panel.add(collapsibleDetailsPanel, BorderLayout.CENTER)

        return panel
    }

    private fun buildSpeedLimiterTab(): JPanel {
        val panel = JPanel(BorderLayout()).apply {
            border = ScaledEmptyBorder(16, 20, 16, 20)
            isOpaque = false
        }
        val box = Box.createVerticalBox()

        val chkSpeedLimiter = JCheckBox(text("DWN_SPEED_LIMITER_ENABLE")).apply {
            font = font.deriveFont(Font.BOLD, 12f.px)
            isSelected = AppContext.config.speedLimiterEnabled
        }

        val spnSpeedLimit = JSpinner(SpinnerNumberModel(AppContext.config.speedLimit.coerceAtLeast(10), 10, 1000000, 50)).apply {
            isEnabled = chkSpeedLimiter.isSelected
            preferredSize = Dimension(120.px, 26.px)
            maximumSize = Dimension(120.px, 26.px)
        }

        chkSpeedLimiter.addActionListener {
            spnSpeedLimit.isEnabled = chkSpeedLimiter.isSelected
            AppContext.config.speedLimiterEnabled = chkSpeedLimiter.isSelected
            AppContext.config.save()
        }

        spnSpeedLimit.addChangeListener {
            AppContext.config.speedLimit = (spnSpeedLimit.value as Number).toInt()
            AppContext.config.save()
        }

        val rateRow = Box.createHorizontalBox().apply {
            alignmentX = Component.LEFT_ALIGNMENT
            add(JLabel(text("DWN_SPEED_LIMITER_RATE") + " "))
            add(spnSpeedLimit)
            add(JLabel(" KB/s"))
            add(Box.createHorizontalGlue())
        }

        val infoLabel = JLabel("<html><body style='width:360px;color:gray;'>" +
                "Limits transfer speed across active connections. Changes take effect dynamically.</body></html>").apply {
            alignmentX = Component.LEFT_ALIGNMENT
            border = ScaledEmptyBorder(8, 0, 0, 0)
        }

        box.add(chkSpeedLimiter)
        box.add(Box.createVerticalStrut(12.px))
        box.add(rateRow)
        box.add(Box.createVerticalStrut(8.px))
        box.add(infoLabel)
        box.add(Box.createVerticalGlue())

        panel.add(box, BorderLayout.NORTH)
        return panel
    }

    private fun buildOptionsTab(): JPanel {
        val panel = JPanel(BorderLayout()).apply {
            border = ScaledEmptyBorder(16, 20, 16, 20)
            isOpaque = false
        }
        val box = Box.createVerticalBox()

        box.add(chkCloseOnFinish)
        box.add(Box.createVerticalStrut(12.px))
        box.add(chkShutdownOnFinish)
        box.add(Box.createVerticalStrut(12.px))
        box.add(chkPlaySound)
        box.add(Box.createVerticalGlue())

        panel.add(box, BorderLayout.NORTH)
        return panel
    }

    fun toggleDetails() {
        detailsVisible = !detailsVisible
        collapsibleDetailsPanel.isVisible = detailsVisible
        btnDetailsToggle.text = if (detailsVisible) text("DWN_HIDE_DETAILS") else text("DWN_SHOW_DETAILS")
        if (detailsVisible) {
            size = Dimension(maxOf(width, 580.px), maxOf(height, 520.px))
        } else {
            size = Dimension(maxOf(width, 540.px), 330.px)
        }
        revalidate()
        repaint()
    }

    private fun loadInitialRecordInfo() {
        val rec = AppContext.db.getById(id) ?: return
        lblFileName.text = rec.fileName
        title = "[ ${rec.progress}% ] ${rec.fileName}"
        lblStat1.text = "${rec.progress}%"
        progressBar.value = rec.progress
        progressBar.string = "${rec.progress}%"
        this.prg.value = rec.progress

        val downloadedStr = if (rec.downloaded > 0) formatSize(rec.downloaded.toDouble()) else "0 B"
        lblStat2.text = if (rec.size > 0) "Downloaded: $downloadedStr (${rec.progress}%)" else "Downloaded: $downloadedStr"

        val defFolder = AppContext.config.defaultDownloadFolder
        val (file, folder) = getFileFolder(rec) ?: (rec.fileName to defFolder)
        lblDestination.text = folder ?: defFolder
        lblDestination.toolTipText = lblDestination.text

        if (rec.downloadType == xdm.core.downloaders.DownloadType.Torrent) {
            btnTorrentDetails.isVisible = true
            lblResumeCap.text = text("DWN_RESUME_CAPABILITY") + ": " + text("DWN_YES")
            val task = AppContext.torrentManager.getTask(id)
            if (task != null) {
                updateTorrentProgress(task.getSnapshot())
            } else {
                val sourceStr = AppContext.taskInfoDB.getTorrentTask(id)?.sourceUri ?: "BitTorrent Transfer"
                lblUrlOrSource.text = sourceStr
                lblUrlOrSource.toolTipText = sourceStr
                if (rec.status == RecordStatus.PAUSED) {
                    showPaused()
                } else if (rec.status == RecordStatus.FINISHED) {
                    showCompleted()
                }
            }
        } else {
            val url = when (rec.downloadType) {
                DownloadType.Plugin -> xdm.app.plugins.PluginDownloadBridge.getTaskUrl(id)
                else -> AppContext.taskInfoDB.getHttpTask(id)?.url
            }
            if (!url.isNullOrBlank()) {
                lblUrlOrSource.text = url
                lblUrlOrSource.toolTipText = url
            } else {
                lblUrlOrSource.text = rec.fileName
                lblUrlOrSource.toolTipText = rec.fileName
            }
            val canResume = if (rec.downloadType == DownloadType.Plugin) {
                xdm.app.plugins.PluginDownloadBridge.getTask(id)?.canResume() ?: true
            } else true
            lblResumeCap.text = text("DWN_RESUME_CAPABILITY") + ": " + (if (canResume) text("DWN_YES") else text("DWN_NO"))
            if (rec.status == RecordStatus.PAUSED) {
                showPaused()
            } else if (rec.status == RecordStatus.FINISHED) {
                showCompleted()
            } else {
                updatePauseResumeButton(rec.status)
            }
        }

        if (rec.size > 0) {
            lblFileSize.text = text("DWN_FILE_SIZE") + ": " + formatSize(rec.size.toDouble())
        }

        updateCategoryDisplay(rec.categoryId, rec.fileName, rec.downloadType)
    }

    fun updateCategoryDisplay(categoryId: String?, fileName: String? = null, downloadType: DownloadType? = null) {
        lblCategoryIcon.icon = CategoryStyle.createCategoryIcon(categoryId, fileName ?: lblFileName.text, downloadType, size = 36)
        lblCategory.text = CategoryStyle.displayNameForCategory(categoryId, downloadType)
    }

    private fun updatePauseResumeButton(status: RecordStatus) {
        if (status.isStopped) {
            btnPauseResume.text = text("MENU_RESUME")
            btnPauseResume.icon = FontIcon(RemixIcon.PLAY_CIRCLE_LINE, 16.px)
        } else {
            btnPauseResume.text = text("MENU_PAUSE")
            btnPauseResume.icon = FontIcon(RemixIcon.PAUSE_CIRCLE_LINE, 16.px)
        }
    }

    fun showPausing() {
        dialogState = DialogState.PAUSING
        lblStat.text = "Status: Pausing..."
        btnPauseResume.text = "Pausing..."
        btnPauseResume.icon = FontIcon(RemixIcon.PAUSE_CIRCLE_LINE, 16.px)
        btnPauseResume.isEnabled = false
        btnCancel.isEnabled = true
        btnHide.isEnabled = true
    }

    fun showPaused() {
        dialogState = DialogState.PAUSED
        lastProgressTick = 0L
        lblStat.text = "Status: " + text("STAT_PAUSED")
        lblStat3.text = "Transfer rate: ---"
        lblStat4.text = "Time left: ---"

        val rec = AppContext.db.getById(id)
        val prgVal = rec?.progress ?: progressBar.value
        lblStat1.text = "$prgVal%"
        progressBar.value = prgVal
        progressBar.string = "$prgVal%"
        prg.value = prgVal

        if (rec != null) {
            val downloadedStr = if (rec.downloaded > 0) formatSize(rec.downloaded.toDouble()) else "0 B"
            lblStat2.text = if (rec.size > 0) "Downloaded: $downloadedStr ($prgVal%)" else "Downloaded: $downloadedStr"
            if (rec.size > 0) {
                lblFileSize.text = "File size: " + formatSize(rec.size.toDouble())
            }
            if (rec.fileName.isNotBlank()) {
                lblFileName.text = rec.fileName
                title = "[ $prgVal% ] ${rec.fileName}"
            }
        }

        if (lastSegments.isNotEmpty()) {
            val pausedSegments = lastSegments.map { seg ->
                if (seg.status.equals("Complete", ignoreCase = true) || seg.status.equals("Completed", ignoreCase = true)) {
                    seg
                } else {
                    seg.copy(status = "Paused")
                }
            }
            segmentVisualizationBar.isVisible = true
            segmentVisualizationBar.setValues(pausedSegments)
            segmentDetailTable.isVisible = true
            segmentDetailTable.updateSegments(pausedSegments, rec?.size ?: 0L)
            lblActiveConnections.text = "Connections: ${pausedSegments.size} (Paused)"
        } else {
            segmentVisualizationBar.isVisible = false
            segmentDetailTable.isVisible = false
            lblActiveConnections.text = ""
        }

        btnOpenFile.isVisible = false
        btnPauseResume.isVisible = true
        btnPauseResume.text = text("MENU_RESUME")
        btnPauseResume.icon = FontIcon(RemixIcon.PLAY_CIRCLE_LINE, 16.px)
        btnPauseResume.isEnabled = true

        btnCancel.isVisible = true
        btnCancel.isEnabled = true
        btnOpenFolder.isVisible = true
        btnHide.text = text("DWN_HIDE")
        btnHide.isVisible = true
        btnHide.isEnabled = true
    }

    fun showResuming() {
        dialogState = DialogState.RESUMING
        lblStat.text = "Status: Resuming..."
        btnPauseResume.text = "Resuming..."
        btnPauseResume.icon = FontIcon(RemixIcon.PLAY_CIRCLE_LINE, 16.px)
        btnPauseResume.isEnabled = false
        lblStat3.text = "Transfer rate: ---"
        lblStat4.text = "Time left: ---"

        if (lastSegments.isNotEmpty()) {
            val resumingSegments = lastSegments.map { seg ->
                if (seg.status.equals("Complete", ignoreCase = true) || seg.status.equals("Completed", ignoreCase = true)) {
                    seg
                } else {
                    seg.copy(status = "Connecting...")
                }
            }
            val rec = AppContext.db.getById(id)
            segmentVisualizationBar.isVisible = true
            segmentVisualizationBar.setValues(resumingSegments)
            segmentDetailTable.isVisible = true
            segmentDetailTable.updateSegments(resumingSegments, rec?.size ?: 0L)
            lblActiveConnections.text = "Connections: ${resumingSegments.size} (Resuming)"
        }

        btnCancel.isEnabled = true
        btnHide.isEnabled = true
    }

    fun showDownloading() {
        dialogState = DialogState.DOWNLOADING
        btnOpenFile.isVisible = false
        btnPauseResume.isVisible = true
        btnPauseResume.text = text("MENU_PAUSE")
        btnPauseResume.icon = FontIcon(RemixIcon.PAUSE_CIRCLE_LINE, 16.px)
        btnPauseResume.isEnabled = true
        btnCancel.isVisible = true
        btnCancel.isEnabled = true
        btnHide.text = text("DWN_HIDE")
        btnHide.isVisible = true
        btnHide.isEnabled = true
    }

    fun showCompleted() {
        val wasCompleted = dialogState == DialogState.COMPLETED
        dialogState = DialogState.COMPLETED
        val rec = AppContext.db.getById(id)
        lblStat.text = "Status: " + text("STAT_FINISHED")
        lblStat1.text = "100%"
        progressBar.value = 100
        progressBar.string = "100%"
        prg.value = 100
        lblStat3.text = ""
        lblStat4.text = ""
        if (lastSegments.isNotEmpty()) {
            val completedSegments = lastSegments.map {
                it.copy(downloaded = if (it.length > 0) it.length else it.downloaded, status = "Complete")
            }
            segmentVisualizationBar.isVisible = true
            segmentVisualizationBar.setValues(completedSegments)
            segmentDetailTable.isVisible = true
            segmentDetailTable.updateSegments(completedSegments, rec?.size ?: 0L)
            lblActiveConnections.text = "Connections: ${completedSegments.size} (Complete)"
        } else {
            segmentVisualizationBar.isVisible = false
            segmentDetailTable.isVisible = false
            lblActiveConnections.text = ""
        }

        if (rec != null) {
            val sizeStr = if (rec.size > 0) formatSize(rec.size.toDouble()) else (if (rec.downloaded > 0) formatSize(rec.downloaded.toDouble()) else "---")
            lblStat2.text = "Downloaded: $sizeStr (100%)"
            if (rec.size > 0) {
                lblFileSize.text = "File size: " + formatSize(rec.size.toDouble())
            }
            if (rec.fileName.isNotBlank()) {
                lblFileName.text = rec.fileName
                title = "[ 100% ] ${rec.fileName}"
            }
        }

        btnOpenFile.isVisible = true
        btnOpenFile.isEnabled = true
        btnPauseResume.isVisible = false
        btnCancel.isVisible = false
        btnOpenFolder.isVisible = true
        btnHide.text = text("LBL_CLOSE")
        btnHide.isVisible = true
        btnHide.isEnabled = true

        if (!wasCompleted) {
            if (chkShutdownOnFinish.isSelected) {
                AppContext.platform.shutdownPC()
            }
            if (chkCloseOnFinish.isSelected) {
                SwingUtilities.invokeLater {
                    if (isDisplayable) hideWindow()
                }
            }
        }
    }

    fun onRecordUpdated(rec: DbRecord) {
        if (rec.id != id) return
        if (isError) return

        if (rec.fileName.isNotBlank() && lblFileName.text != rec.fileName) {
            lblFileName.text = rec.fileName
            title = "[ ${rec.progress}% ] ${rec.fileName}"
        }

        updateCategoryDisplay(rec.categoryId, rec.fileName, rec.downloadType)

        when (rec.status) {
            RecordStatus.PAUSED -> showPaused()
            RecordStatus.DOWNLOADING -> {
                if (dialogState == DialogState.RESUMING || dialogState == DialogState.PAUSED) {
                    showDownloading()
                }
            }
            RecordStatus.READY -> {
                if (dialogState == DialogState.PAUSED) {
                    showResuming()
                }
            }
            RecordStatus.FINISHED -> showCompleted()
            RecordStatus.ERROR -> {
                if (!isError) showPaused()
            }
            else -> {}
        }
    }

    private fun openFile() {
        val rec = AppContext.db.getById(id) ?: return
        val (fileName, folder) = getFileFolder(rec) ?: (rec.fileName to lblDestination.text)
        val targetFolder = folder ?: lblDestination.text
        if (!fileName.isNullOrBlank() && !targetFolder.isNullOrBlank()) {
            try {
                openFileExternal(fileName, targetFolder)
            } catch (e: Throwable) {
                Logger.error("Failed to open file", e)
            }
        }
    }

    private fun togglePauseResume() {
        if (isError) {
            hideWindow()
            return
        }
        val rec = AppContext.db.getById(id) ?: return
        if (rec.status == RecordStatus.FINISHED || dialogState == DialogState.COMPLETED) {
            openFile()
            return
        }

        if (dialogState == DialogState.PAUSING || dialogState == DialogState.RESUMING) {
            return
        }

        if (rec.status == RecordStatus.PAUSED || rec.status == RecordStatus.ERROR || dialogState == DialogState.PAUSED) {
            showResuming()
            AppMenuHandler.resumeDownload(rec)
        } else {
            showPausing()
            AppMenuHandler.pauseDownload(rec)
        }
    }

    private fun cancelDownload() {
        val rec = AppContext.db.getById(id) ?: return
        if (AppMenuHandler.deleteDownloadAndConfirm(rec, this)) {
            hideWindow()
        }
    }

    private fun openFolder() {
        val rec = AppContext.db.getById(id) ?: return
        val (fileName, folder) = getFileFolder(rec) ?: (rec.fileName to lblDestination.text)
        val targetFolder = folder ?: lblDestination.text
        if (targetFolder.isNotBlank()) {
            try {
                val f = File(targetFolder, fileName.orEmpty())
                if (!fileName.isNullOrBlank() && f.exists()) {
                    openFolderExternal(fileName, targetFolder)
                } else if (File(targetFolder).exists()) {
                    openFolderExternal(null, targetFolder)
                }
            } catch (e: Throwable) {
                Logger.error("Failed to open destination folder", e)
            }
        }
    }

    private fun showTorrentDetails() {
        val task = AppContext.torrentManager.getTask(id) ?: return
        TorrentDetailsDialog(this, task).isVisible = true
    }

    private fun hideWindow() {
        AppContext.app.hideProgressWindow(id)
        dispose()
    }

    /**
     * This window's own items of the More menu: "Download in order" for a media file downloaded over HTTP,
     * "Preview" while there is something to preview ([Previews.offeredFor]), and "Hide window", which leaves
     * the download running.
     */
    internal fun addMenuItems(menu: JPopupMenu) {
        val record = AppContext.db.getById(id)
        if (record != null && record.downloadType == DownloadType.Http && Previews.isMedia(record.fileName)) {
            AppContext.taskInfoDB.getHttpTask(id)?.let { task ->
                menu.add(JCheckBoxMenuItem(text("ND_IN_ORDER"), task.downloadInOrder).apply {
                    toolTipText = text("ND_IN_ORDER_TIP")
                    addActionListener { AppContext.downloader.setDownloadInOrder(id, isSelected) }
                })
            }
        }
        if (record != null && Previews.offeredFor(record)) {
            menu.add(JMenuItem(text("CTX_PREVIEW"), createIcon(RemixIcon.EYE_LINE, 16, null)).apply {
                name = "CTX_PREVIEW"
                addActionListener { PreviewDialog.show(this@ProgressWindow, id, record.fileName) }
            })
        }
        menu.addSeparator()
        menu.add(JMenuItem(text("PROGRESS_HIDE_WINDOW")).apply {
            name = "PROGRESS_HIDE_WINDOW"
            addActionListener { hideWindow() }
        })
    }

    fun updateProgress(
        fileName: String?,
        downloaded: Long,
        size: Long,
        speed: Float,
        eta: Long,
        prg: Int,
        segData: Collection<SegmentProgress>,
        files: BatchFileCounts? = null,
    ) {
        if (dialogState == DialogState.PAUSING) {
            val prgVal = prg
            progressBar.value = prgVal
            progressBar.string = "$prgVal%"
            this.prg.value = prgVal
            if (downloaded > 0) {
                lblStat2.text = "Downloaded: " + formatSize(downloaded.toDouble()) + (if (size > 0) " ($prgVal%)" else "")
            }
            return
        }

        if (dialogState == DialogState.PAUSED || dialogState == DialogState.COMPLETED) {
            return
        }

        lastProgressTick = System.currentTimeMillis()

        if (dialogState == DialogState.RESUMING) {
            showDownloading()
        } else if (!btnPauseResume.isEnabled && dialogState != DialogState.PAUSING) {
            btnPauseResume.isEnabled = true
            btnPauseResume.text = text("MENU_PAUSE")
            btnPauseResume.icon = FontIcon(RemixIcon.PAUSE_CIRCLE_LINE, 16.px)
        }

        lblStat.text = files?.let { batchFilesText(it) } ?: "Status: Receiving data..."
        fileName?.let {
            lblFileName.text = it
            title = "[ $prg% ] $it"
        }

        val rec = AppContext.db.getById(id)
        updateCategoryDisplay(rec?.categoryId, fileName ?: lblFileName.text, rec?.downloadType ?: DownloadType.Http)

        lblStat1.text = "$prg%"
        progressBar.value = prg
        progressBar.string = "$prg%"
        this.prg.value = prg

        if (size > 0) {
            lblFileSize.text = "File size: " + formatSize(size.toDouble())
        }

        textBuf.clear()
        textBuf.append("Downloaded: ")
        if (downloaded > 0) {
            textBuf.append(formatSize(downloaded.toDouble()))
        } else {
            textBuf.append("0 B")
        }
        if (files == null || size <= 0 || downloaded <= size) {
            if (size > 0) {
                textBuf.append(" (").append(prg).append("%)")
            }
        }
        lblStat2.text = textBuf.toString()

        val retryAt = rec?.retryAt?.takeIf { it > System.currentTimeMillis() && rec.status == RecordStatus.DOWNLOADING }
        lblStat3.text = when {
            retryAt != null -> retryAtText(retryAt)
            speed > 0 -> "Transfer rate: " + formatSize(speed.toDouble()) + "/sec"
            else -> "Transfer rate: ---"
        }
        lblStat4.text = if (eta > 0) "Time left: " + toLongEta(eta) else "Time left: ---"

        lblTorrentSwarm.isVisible = false
        this.lastSegments = segData
        if (segData.isNotEmpty()) {
            segmentVisualizationBar.isVisible = true
            segmentVisualizationBar.setValues(segData)
            segmentDetailTable.isVisible = true
            segmentDetailTable.updateSegments(segData, size)
            lblActiveConnections.text = "Connections: ${segData.size}"
        } else {
            segmentVisualizationBar.isVisible = false
            segmentDetailTable.isVisible = false
            lblActiveConnections.text = ""
        }

        windowProgressTaskbar?.setWindowProgressValue(this, prg)
    }

    fun updateTorrentProgress(snapshot: TorrentProgressSnapshot) {
        segmentVisualizationBar.isVisible = false
        segmentDetailTable.isVisible = false
        lblFileName.text = snapshot.name
        title = "[ ${snapshot.progressPercent}% ] ${snapshot.name}"

        val rec = AppContext.db.getById(id)
        updateCategoryDisplay(rec?.categoryId, snapshot.name, DownloadType.Torrent)

        btnTorrentDetails.isVisible = true

        val sourceStr = if (snapshot.infoHash.isNotBlank()) "torrent://${snapshot.infoHash}" else "BitTorrent Transfer"
        lblUrlOrSource.text = sourceStr
        lblUrlOrSource.toolTipText = sourceStr

        val destFolder = AppContext.torrentManager.getTask(id)?.saveDir?.absolutePath ?: AppContext.config.defaultDownloadFolder
        lblDestination.text = destFolder
        lblDestination.toolTipText = destFolder

        val isChecking = snapshot.state == TorrentTaskState.CHECKING_FILES
        val isPaused = snapshot.state == TorrentTaskState.PAUSED || snapshot.state == TorrentTaskState.STOPPED
        val isFinished = snapshot.state == TorrentTaskState.FINISHED

        if (isFinished) {
            showCompleted()
            return
        }

        if (isPaused) {
            dialogState = DialogState.PAUSED
            btnOpenFile.isVisible = false
            btnPauseResume.isVisible = true
            btnPauseResume.text = text("MENU_RESUME")
            btnPauseResume.icon = FontIcon(RemixIcon.PLAY_CIRCLE_LINE, 16.px)
            btnPauseResume.isEnabled = true
            btnCancel.isVisible = true
            btnCancel.isEnabled = true
        } else if (dialogState == DialogState.RESUMING) {
            showDownloading()
        } else if (dialogState != DialogState.PAUSING) {
            btnOpenFile.isVisible = false
            btnPauseResume.isVisible = true
            btnPauseResume.text = text("MENU_PAUSE")
            btnPauseResume.icon = FontIcon(RemixIcon.PAUSE_CIRCLE_LINE, 16.px)
            btnPauseResume.isEnabled = true
        }

        val statusStr = when (snapshot.state) {
            TorrentTaskState.DOWNLOADING_METADATA -> "Downloading metadata..."
            TorrentTaskState.CHECKING_FILES -> "Checking existing files (${snapshot.checkingProgressPercent}%)..."
            TorrentTaskState.DOWNLOADING -> "Downloading"
            TorrentTaskState.SEEDING -> "Seeding"
            TorrentTaskState.FINISHED -> "Finished"
            TorrentTaskState.PAUSED -> "Paused"
            TorrentTaskState.ERROR -> "Error"
            else -> snapshot.state.name
        }
        val privateTag = if (snapshot.isPrivate) "[Private] " else ""
        lblStat.text = "Status: $privateTag$statusStr"

        if (snapshot.totalBytes > 0) {
            lblFileSize.text = "File size: " + formatSize(snapshot.totalBytes.toDouble())
        }

        val downloadedStr = if (snapshot.downloadedBytes > 0) formatSize(snapshot.downloadedBytes.toDouble()) else "0 B"

        if (isChecking) {
            lblStat1.text = "${snapshot.checkingProgressPercent}%"
            lblStat2.text = "Verified: $downloadedStr (${snapshot.progressPercent}% recovered)"
            lblStat3.text = "Verifying data integrity against piece hashes..."
            lblStat4.text = "Time left: ---"
            progressBar.value = snapshot.checkingProgressPercent
            progressBar.string = "Checking ${snapshot.checkingProgressPercent}%"
            prg.value = snapshot.checkingProgressPercent
        } else {
            lblStat1.text = "${snapshot.progressPercent}%"
            lblStat2.text = "Downloaded: $downloadedStr (${snapshot.progressPercent}%)"
            if (isPaused) {
                lblStat3.text = "Transfer rate: ---"
                lblStat4.text = "Time left: ---"
            } else {
                val downSpeedStr = if (snapshot.downloadRate > 0) formatSize(snapshot.downloadRate.toDouble()) + "/sec" else "0 B/sec"
                val upSpeedStr = if (snapshot.uploadRate > 0) formatSize(snapshot.uploadRate.toDouble()) + "/sec" else "0 B/sec"
                lblStat3.text = "Transfer rate: ↓ $downSpeedStr | ↑ $upSpeedStr"
                lblStat4.text = if (snapshot.etaSeconds > 0) "Time left: " + toLongEta(snapshot.etaSeconds) else "Time left: ---"
            }
            progressBar.value = snapshot.progressPercent
            progressBar.string = "${snapshot.progressPercent}%"
            prg.value = snapshot.progressPercent
        }

        val uploadedStr = formatSize(snapshot.totalUploadBytes.toDouble())
        val ratioStr = "%.2f".format(snapshot.shareRatio)
        val seedExtra = if (snapshot.state == TorrentTaskState.SEEDING) " | Seeded: ${snapshot.seedingDurationSeconds / 60}m" else ""
        val piecesPart = if (snapshot.totalPieces > 0) " | Pieces: ${snapshot.verifiedPieces} / ${snapshot.totalPieces} verified" else ""
        lblTorrentSwarm.isVisible = true
        lblTorrentSwarm.text = if (isChecking) {
            "Checking: ${snapshot.checkingProgressPercent}%$piecesPart | Verified data: $downloadedStr"
        } else {
            "Peers: ${snapshot.numPeers} | Seeds: ${snapshot.numSeeds}$piecesPart | ↑ $uploadedStr (Ratio: $ratioStr)$seedExtra"
        }

        if (snapshot.state == TorrentTaskState.PAUSED || snapshot.state == TorrentTaskState.STOPPED) {
            btnPauseResume.text = text("MENU_RESUME")
            btnPauseResume.icon = FontIcon(RemixIcon.PLAY_CIRCLE_LINE, 16.px)
            btnPauseResume.isEnabled = true
        } else if (dialogState != DialogState.PAUSING && dialogState != DialogState.RESUMING) {
            btnPauseResume.text = text("MENU_PAUSE")
            btnPauseResume.icon = FontIcon(RemixIcon.PAUSE_CIRCLE_LINE, 16.px)
            btnPauseResume.isEnabled = true
        }

        windowProgressTaskbar?.setWindowProgressValue(this, snapshot.progressPercent)
    }

    fun showMoving(phase: MovePhase, prg: Int) {
        val status = moveText(phase, prg)
        lblStat.text = text("STAT_PUBLISHING")
        title = "[ $prg% ] $status"
        lblStat1.text = status
        lblStat3.text = ""
        lblStat4.text = ""
        btnPauseResume.isEnabled = phase != MovePhase.FINALIZING
        progressBar.value = prg
        progressBar.string = "$prg%"
        this.prg.value = prg
        windowProgressTaskbar?.setWindowProgressValue(this, prg)
    }

    fun showError(error: DownloadError) {
        this.isError = true
        this.dialogState = DialogState.ERROR
        btnOpenFile.isVisible = false
        lblStat4.text = ""
        lblStat.text = text("MSG_FAILED")
        val message = downloadErrorText(error)
        val escaped = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        lblStat3.text = "<html><body style='width:220px'>$escaped</body></html>"
        lblStat4.isVisible = false
        helpUrl = downloadErrorHelpUrl(error)
        lblHelp.isVisible = helpUrl != null
        lblStat3.toolTipText = message
        btnPauseResume.text = text("LBL_CLOSE")
        btnPauseResume.icon = FontIcon(RemixIcon.CLOSE_CIRCLE_LINE, 16.px)
        btnPauseResume.isEnabled = true
        btnHide.isVisible = false
        btnCancel.isVisible = false
        validate()
        val needed = preferredSize.height
        if (needed > height) setSize(width, needed)
    }

    private fun batchFilesText(files: BatchFileCounts): String {
        val counts = text("BATCH_FILES_PROGRESS").format("%,d".format(files.done), "%,d".format(files.total))
        return if (files.failed > 0) "$counts · ${text("BATCH_FILES_FAILED").format("%,d".format(files.failed))}" else counts
    }
}

fun downloadErrorText(error: DownloadError): String {
    return when (error) {
        DownloadError.InvalidResponse -> text("ERR_INVALID_RESP")
        DownloadError.NetworkError -> text("ERR_CONN_FAILED")
        DownloadError.DiskSpaceError -> text("ERR_DISK_FAILED")
        DownloadError.ResumeNotSupported -> text("ERR_NO_RESUME")
        DownloadError.SessionExpired -> text("ERR_SESSION_FAILED")
        DownloadError.LinkExpired -> text("ERR_LINK_EXPIRED")
        DownloadError.TlsError -> text("ERR_TLS")
        DownloadError.DecryptionError -> text("ERR_DECRYPT")
        DownloadError.OutputWriteError -> text("ERR_OUTPUT_WRITE")
        DownloadError.MuxError -> text("ERR_MUX")
        DownloadError.ServerBusy -> text("ERR_SERVER_BUSY")
        else -> text("ERR_INTERNAL")
    }
}

/** "Server busy, retrying at 14:32:05": a download whose every connection waits on a busy server. */
fun retryAtText(at: Long): String =
    String.format(text("STAT_RETRY_AT"), java.text.DateFormat.getTimeInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(at)))

fun downloadErrorHelpUrl(error: DownloadError): String? {
    val slug = when (error) {
        DownloadError.NetworkError -> "network-error"
        DownloadError.InvalidResponse -> "invalid-response"
        DownloadError.SessionExpired -> "session-expired"
        DownloadError.LinkExpired -> "link-expired"
        DownloadError.DiskSpaceError -> "disk-error"
        DownloadError.InternalError -> "internal-error"
        DownloadError.ResumeNotSupported -> "resume-not-supported"
        DownloadError.MuxError -> "video-merge-failed"
        DownloadError.TlsError -> "tls-error"
        DownloadError.DecryptionError -> "decryption-error"
        DownloadError.OutputWriteError -> "cannot-save-file"
        DownloadError.Cancelled -> return null
        DownloadError.ServerBusy -> "server-busy"
    }
    return "$WEBSITE_URL/help/errors/$slug/"
}
