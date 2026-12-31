package xdm.app.ui.components

import com.formdev.flatlaf.FlatClientProperties
import xdm.app.AppContext
import xdm.app.utils.FontIcon
import xdm.app.utils.RemixIcon
import xdm.app.utils.ScaledEmptyBorder
import xdm.app.utils.px
import xdm.core.downloaders.DownloadType
import xdm.core.util.FormatHelper
import xdm.manager.RecordStatus
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.io.File
import javax.swing.*

class DownloadStatusBar : JPanel(BorderLayout()) {

    private val lblSpeed = JLabel().apply {
        font = font.deriveFont(11f.px)
        border = ScaledEmptyBorder(2, 10, 2, 10)
    }
    private val lblTasks = JLabel().apply {
        font = font.deriveFont(11f.px)
        border = ScaledEmptyBorder(2, 10, 2, 10)
    }
    private val lblQueue = JLabel().apply {
        font = font.deriveFont(11f.px)
        border = ScaledEmptyBorder(2, 10, 2, 10)
    }
    private val lblDisk = JLabel().apply {
        font = font.deriveFont(11f.px)
        border = ScaledEmptyBorder(2, 10, 2, 10)
    }

    val speedText: String get() = lblSpeed.text
    val tasksText: String get() = lblTasks.text
    val queueText: String get() = lblQueue.text
    val diskText: String get() = lblDisk.text

    private val separators = mutableListOf<JSeparator>()
    private val pluginSeparators = mutableListOf<JSeparator>()
    private val pluginIndicatorsBox = Box.createHorizontalBox()
    private val timer = Timer(250) { updateMetrics() }
    @Volatile
    private var cachedDiskText = "Disk Free: --"
    @Volatile
    private var lastDiskCheckMs = 0L
    private val diskCheckInFlight = java.util.concurrent.atomic.AtomicBoolean(false)

    init {
        preferredSize = Dimension(Short.MAX_VALUE.toInt(), 26.px)
        background = AppTheme.sidebarBackground
        border = BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.sidebarBorder)

        lblSpeed.foreground = UIManager.getColor("Label.foreground")
        lblTasks.foreground = UIManager.getColor("Label.foreground")
        lblQueue.foreground = UIManager.getColor("Label.foreground")
        lblDisk.foreground = UIManager.getColor("Label.disabledForeground")

        val leftBox = Box.createHorizontalBox().apply {
            add(lblSpeed)
            add(createSeparator())
            add(lblTasks)
            add(createSeparator())
            add(lblQueue)
        }

        val rightBox = Box.createHorizontalBox().apply {
            add(pluginIndicatorsBox)
            add(lblDisk)
        }

        add(leftBox, BorderLayout.WEST)
        add(rightBox, BorderLayout.EAST)

        refreshPluginIndicators()
        xdm.app.plugins.PluginManager.addStateListener {
            SwingUtilities.invokeLater { refreshPluginIndicators() }
        }

        updateMetrics()
        timer.start()
    }

    fun refreshPluginIndicators() {
        separators.removeAll(pluginSeparators.toSet())
        pluginSeparators.clear()
        pluginIndicatorsBox.removeAll()
        val indicators = xdm.app.plugins.PluginManager.getStatusIndicators()
        for ((plugin, contributor) in indicators) {
            try {
                val comp = contributor.createIndicator(plugin.context)
                if (comp != null) {
                    if (contributor.tooltip.isNotBlank()) {
                        (comp as? JComponent)?.toolTipText = contributor.tooltip
                    }
                    pluginIndicatorsBox.add(comp)
                    pluginIndicatorsBox.add(createPluginSeparator())
                }
            } catch (t: Throwable) {
                xdm.core.util.Logger.error("Failed to render status indicator for plugin ${plugin.manifest.id}", t)
                val fallback = JLabel("!").apply {
                    foreground = java.awt.Color.ORANGE
                    toolTipText = "Indicator error (${plugin.manifest.name})"
                }
                pluginIndicatorsBox.add(fallback)
                pluginIndicatorsBox.add(createPluginSeparator())
            }
        }
        pluginIndicatorsBox.revalidate()
        pluginIndicatorsBox.repaint()
    }

    private fun createSeparator(): JComponent {
        val sep = JSeparator(SwingConstants.VERTICAL).apply {
            maximumSize = Dimension(1.px, 16.px)
            foreground = AppTheme.sidebarBorder
        }
        separators.add(sep)
        return sep
    }

    private fun createPluginSeparator(): JComponent {
        val sep = JSeparator(SwingConstants.VERTICAL).apply {
            maximumSize = Dimension(1.px, 16.px)
            foreground = AppTheme.sidebarBorder
        }
        separators.add(sep)
        pluginSeparators.add(sep)
        return sep
    }

    fun updateTheme() {
        val skin = xdm.app.skins.SkinManager.currentSkin
        val hasWp = skin.hasWallpaper() || skin.hasRegionWallpaper(xdm.app.skins.SkinRegion.TOOLBAR)
        isOpaque = !hasWp
        background = AppTheme.sidebarBackground
        border = BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.sidebarBorder)
        separators.forEach { it.foreground = AppTheme.sidebarBorder }
        lblSpeed.foreground = UIManager.getColor("Label.foreground")
        lblTasks.foreground = UIManager.getColor("Label.foreground")
        lblQueue.foreground = UIManager.getColor("Label.foreground")
        lblDisk.foreground = UIManager.getColor("Label.disabledForeground")
        updateMetrics()
        repaint()
    }

    override fun paintComponent(g: java.awt.Graphics) {
        val painted = xdm.app.skins.SkinStyleResolver.paintRegionBackground(
            g, width, height, xdm.app.skins.SkinRegion.MAIN_FRAME
        )
        if (!painted) super.paintComponent(g)
    }

    fun updateMetrics() {
        val metrics = AppContext.db.computeMetrics()

        // Upload speed from torrents (non-blocking cached snapshot, no JNI on EDT)
        var upSpeed = 0
        try {
            val tasks = AppContext.torrentManager.getAllTasks()
            for (t in tasks) {
                upSpeed += t.latestSnapshot().uploadRate
            }
        } catch (_: Throwable) {}

        val downStr = if (metrics.totalSpeed > 0f) FormatHelper.formatSize(metrics.totalSpeed.toDouble()) + "/s" else "0 B/s"
        val upStr = if (upSpeed > 0) FormatHelper.formatSize(upSpeed.toDouble()) + "/s" else "0 B/s"
        val speedText = "Speed: $downStr ↓ | $upStr ↑"
        if (lblSpeed.text != speedText) lblSpeed.text = speedText

        // Tasks
        val tasksText = "Transfers: ${metrics.activeCount} active | ${metrics.pausedCount} paused | ${metrics.finishedCount} done | ${metrics.totalCount} total"
        if (lblTasks.text != tasksText) lblTasks.text = tasksText

        // Queue
        val queueStatus = if (AppContext.hasScheduler && AppContext.scheduler.isRunning) "Running" else "Idle"
        val queueText = "Queue: $queueStatus"
        if (lblQueue.text != queueText) lblQueue.text = queueText

        // Disk space (offloaded off EDT with 5s cache)
        val diskText = cachedDiskText
        if (lblDisk.text != diskText) lblDisk.text = diskText
        val now = System.currentTimeMillis()
        if (now - lastDiskCheckMs >= 5000L && diskCheckInFlight.compareAndSet(false, true)) {
            val downloadFolder = runCatching { AppContext.config.defaultDownloadFolder }.getOrNull()
            if (downloadFolder.isNullOrBlank()) {
                diskCheckInFlight.set(false)
            } else {
                Thread {
                    try {
                        val free = File(downloadFolder).freeSpace
                        val freeStr = if (free > 0) FormatHelper.formatSize(free.toDouble()) else "--"
                        val text = "Disk Free: $freeStr"
                        cachedDiskText = text
                        lastDiskCheckMs = System.currentTimeMillis()
                        SwingUtilities.invokeLater { if (lblDisk.text != text) lblDisk.text = text }
                    } catch (_: Throwable) {
                        cachedDiskText = "Disk Free: --"
                        lastDiskCheckMs = System.currentTimeMillis()
                        SwingUtilities.invokeLater { if (lblDisk.text != cachedDiskText) lblDisk.text = cachedDiskText }
                    } finally {
                        diskCheckInFlight.set(false)
                    }
                }.apply {
                    isDaemon = true
                    name = "xdm-disk-space-check"
                }.start()
            }
        }

        // Plugin indicators update
        val indicators = xdm.app.plugins.PluginManager.getStatusIndicators()
        for ((_, contributor) in indicators) {
            runCatching { contributor.updateIndicator() }
        }
    }

    fun pause() {
        timer.stop()
    }

    fun resume() {
        if (!timer.isRunning) {
            updateMetrics()
            timer.start()
        }
    }

    fun dispose() {
        timer.stop()
    }
}

