package xdm.app.ui.components

import xdm.app.AppContext
import xdm.app.I8N.text
import xdm.app.preview.Previews
import xdm.app.ui.screens.PreviewDialog
import xdm.core.downloaders.DownloadType
import xdm.manager.DbRecord
import xdm.manager.RecordStatus
import java.awt.Component
import javax.swing.JMenuItem
import javax.swing.JPopupMenu
import javax.swing.SwingUtilities

/**
 * The download menu shown by a row's ⋯ button and, in the Classic list, by a right click. Built
 * fresh for every show, from the record(s) it acts on.
 *
 * [withPrimaryActions] adds Open, Open folder, Pause/Resume and Delete to the single-row menu.
 * Classic sets it, since a right click is far from the row buttons; Modern keeps its ⋯ menu as is.
 */
class DownloadRowMenu(private val withPrimaryActions: Boolean) {

    /** The menu for one [entry], for its row's ⋯ button; [invoker] is any component of that row. */
    fun forRow(entry: DbRecord, invoker: Component): JPopupMenu = singleMenu(entry, invoker)

    /** The menu for [entries] at ([x], [y]) in [invoker]: the single-row menu for one, the bulk menu for more. */
    fun showAt(entries: List<DbRecord>, invoker: Component, x: Int, y: Int) {
        DownloadContextMenu.showAt(entries, invoker, x, y)
    }

    private fun singleMenu(ent: DbRecord, invoker: Component): JPopupMenu {
        val menu = JPopupMenu()
        val window = { SwingUtilities.getWindowAncestor(invoker) }
        if (withPrimaryActions) {
            menu.item("CTX_OPEN_FILE") { AppMenuHandler.openFile(ent, window()) }
            if (ent.status == RecordStatus.FINISHED) {
                menu.item("CTX_OPEN_FOLDER") { AppMenuHandler.openFolder(ent, window()) }
            }
            if (ent.canPause) menu.item("MENU_PAUSE") { AppMenuHandler.pauseDownload(ent) }
            if (ent.canResume) menu.item("MENU_RESUME") { AppMenuHandler.resumeDownload(ent) }
            menu.addSeparator()
        }
        // A batch has many links and no single one to refresh.
        if (ent.status.isStopped && !AppContext.refreshLinkInProgress.get() && ent.downloadType != DownloadType.Batch) {
            menu.item("MENU_REFRESH_LINK") { AppContext.app.showRefreshWindow(ent.id) }
        }
        if (ent.status.isStopped) {
            menu.item("MENU_SCHEDULE") { AppContext.app.showSchedulerWindow(ent.id) }
        }
        if (ent.status == RecordStatus.DOWNLOADING) {
            menu.item("LBL_SHOW_PROGRESS") { AppContext.app.showProgressWindow(ent.id, ent.fileName) }
        }
        if (Previews.offeredFor(ent)) {
            menu.item("CTX_PREVIEW") { PreviewDialog.show(window(), ent.id, ent.fileName) }
        }
        if (ent.downloadType == DownloadType.Batch && ent.status == RecordStatus.FINISHED && ent.failedFiles > 0) {
            menu.item("CTX_RETRY_FAILED") { AppContext.downloader.retryFailedFiles(ent.id) }
        }
        if (ent.status == RecordStatus.READY && AppContext.hasDownloader && AppContext.downloader.queuePosition(ent.id) != null) {
            menu.addSeparator()
            menu.item("CTX_DOWNLOAD_NEXT") { AppContext.downloader.downloadNext(listOf(ent.id)) }
            menu.item("CTX_MOVE_QUEUE_UP") { AppContext.downloader.moveQueueUp(listOf(ent.id)) }
            menu.item("CTX_MOVE_QUEUE_DOWN") { AppContext.downloader.moveQueueDown(listOf(ent.id)) }
            menu.item("CTX_MOVE_QUEUE_END") { AppContext.downloader.moveQueueToEnd(listOf(ent.id)) }
        }
        // Change folder: stopped single-file downloads only, never while one is being moved.
        if (ent.status.isStopped && ent.downloadType != DownloadType.Batch && !AppContext.downloader.isMoving(ent.id)) {
            menu.item("CTX_CHANGE_FOLDER") { AppMenuHandler.changeFolder(ent, window()) }
        }
        if (ent.canRestart) {
            menu.item("MENU_RESTART") { AppMenuHandler.restartDownload(ent) }
        }
        menu.item("CTX_COPY_URL") { AppMenuHandler.copyUrl(ent) }
        menu.item("MENU_PROPERTIES") { AppContext.app.showPropertiesWindow(ent) }

        // Plugin actions
        val infoList = listOf(xdm.app.plugins.PluginManager.toDownloadInfo(ent))
        val pluginActions = xdm.app.plugins.PluginManager.getContextMenuActions(infoList)
        if (pluginActions.isNotEmpty()) {
            menu.addSeparator()
            for (action in pluginActions) {
                menu.add(JMenuItem(action.label).apply {
                    action.tooltip?.let { toolTipText = it }
                    addActionListener {
                        runCatching { action.handler.accept(infoList) }
                            .onFailure { xdm.core.util.Logger.error("Plugin context menu action '${action.label}' failed", it) }
                    }
                })
            }
        }

        if (withPrimaryActions) {
            menu.addSeparator()
            menu.item("TOOL_DELETE") { AppMenuHandler.deleteDownload(ent, window()) }
        }
        return menu
    }

    /** Only the actions that make sense for many downloads, each shown when it applies to at least one. */
    private fun bulkMenu(entries: List<DbRecord>, invoker: Component): JPopupMenu {
        val menu = JPopupMenu()
        if (entries.any { it.canResume }) {
            menu.item("MENU_RESUME") { entries.filter { it.canResume }.forEach { AppMenuHandler.resumeDownload(it) } }
        }
        if (entries.any { it.canPause }) {
            menu.item("MENU_PAUSE") { entries.filter { it.canPause }.forEach { AppMenuHandler.pauseDownload(it) } }
        }
        if (entries.any { it.canRestart }) {
            menu.item("MENU_RESTART") { entries.filter { it.canRestart }.forEach { AppMenuHandler.restartDownload(it) } }
        }
        val queuedIds = if (AppContext.hasDownloader) {
            entries.filter { it.status == RecordStatus.READY && AppContext.downloader.queuePosition(it.id) != null }.map { it.id }
        } else emptyList()
        if (queuedIds.isNotEmpty()) {
            menu.addSeparator()
            menu.item("CTX_DOWNLOAD_NEXT") { AppContext.downloader.downloadNext(queuedIds) }
            menu.item("CTX_MOVE_QUEUE_UP") { AppContext.downloader.moveQueueUp(queuedIds) }
            menu.item("CTX_MOVE_QUEUE_DOWN") { AppContext.downloader.moveQueueDown(queuedIds) }
            menu.item("CTX_MOVE_QUEUE_END") { AppContext.downloader.moveQueueToEnd(queuedIds) }
        }

        // Plugin actions for bulk selection
        val infoList = entries.map { xdm.app.plugins.PluginManager.toDownloadInfo(it) }
        val pluginActions = xdm.app.plugins.PluginManager.getContextMenuActions(infoList)
        if (pluginActions.isNotEmpty()) {
            menu.addSeparator()
            for (action in pluginActions) {
                menu.add(JMenuItem(action.label).apply {
                    action.tooltip?.let { toolTipText = it }
                    addActionListener {
                        runCatching { action.handler.accept(infoList) }
                            .onFailure { xdm.core.util.Logger.error("Plugin context menu action '${action.label}' failed", it) }
                    }
                })
            }
        }

        if (menu.componentCount > 0) menu.addSeparator()
        menu.item("TOOL_DELETE") {
            AppMenuHandler.deleteSelectedDownloads(entries, SwingUtilities.getWindowAncestor(invoker))
        }
        return menu
    }

    private fun toDownloadInfo(rec: DbRecord): xdm.plugin.api.models.DownloadInfo {
        val taskInfo = runCatching { AppContext.taskInfoDB.getHttpTask(rec.id) }.getOrNull()
        val destPath = if (taskInfo != null) {
            java.io.File(taskInfo.targetFolder, rec.fileName).absolutePath
        } else {
            rec.fileName
        }
        val url = taskInfo?.url ?: ""
        return xdm.plugin.api.models.DownloadInfo(
            rec.id,
            url,
            rec.fileName,
            destPath,
            rec.size,
            rec.downloaded,
            rec.progress,
            rec.speed,
            rec.status.name,
            rec.categoryId ?: "None",
            rec.date
        )
    }

    private val DbRecord.canRestart: Boolean
        get() = (status.isStopped || status == RecordStatus.FINISHED) && downloadType != DownloadType.Batch && !isPageText

    /** A subtitle saved from the text the page held: it was never downloaded, so there is nothing to restart. */
    private val DbRecord.isPageText: Boolean
        get() = downloadType == DownloadType.Http && AppContext.taskInfoDB.getHttpTask(id)?.savedFromText == true

    private fun JPopupMenu.item(id: String, action: () -> Unit) {
        add(JMenuItem(text(id)).apply {
            name = id
            addActionListener { action() }
        })
    }
}
