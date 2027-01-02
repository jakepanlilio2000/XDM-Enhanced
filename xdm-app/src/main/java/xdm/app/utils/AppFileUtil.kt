package xdm.app.utils

import xdm.app.AppConfig
import xdm.app.AppContext.config
import xdm.app.AppContext.taskInfoDB
import xdm.app.IAppConfig
import xdm.app.resolvedNoneFolder
import xdm.core.downloaders.DownloadType
import xdm.manager.CategoryRules
import xdm.manager.DownloadCategory
import java.io.File

/** The category with [id], or null for None (including an id whose category was deleted). */
fun categoryById(id: String?): DownloadCategory? =
    id?.let { wanted -> config.categories.firstOrNull { it.id == wanted } }

/** The folder a download in [category] is saved to: the category's folder, or the None folder. */
fun folderFor(category: DownloadCategory?): String =
    category?.folder?.takeIf { it.isNotBlank() } ?: config.resolvedNoneFolder

/**
 * Returns [preferred] if its filesystem root or an existing ancestor exists.
 * If the path's drive or root is unavailable (e.g. an unmounted drive or invalid path),
 * falls back to the accessible user Downloads or home folder for this download without mutating config.
 */
fun resolveAccessibleFolder(preferred: String): String {
    if (preferred.isBlank()) return fallbackDownloadFolder()
    val f = File(preferred)
    val ancestor = VolumeHints.existingAncestor(f.absolutePath)
    if (f.exists() || (ancestor != null && ancestor.canWrite())) {
        return f.absolutePath
    }
    return fallbackDownloadFolder()
}

/** Safe accessible fallback directory when a configured drive is disconnected. */
fun fallbackDownloadFolder(): String {
    val userDownloads = File(System.getProperty("user.home"), "Downloads")
    return if (userDownloads.exists() || userDownloads.mkdirs()) userDownloads.absolutePath else System.getProperty("user.home")
}

/**
 * The category a browser capture starts in: the rule match, unless the user's last hand-pick was None
 * ([IAppConfig.rememberNone]), in which case rules preselect nothing.
 */
fun captureCategory(
    fileName: String?,
    url: String?,
    pageUrl: String?,
    contentType: String? = null,
    contentDisposition: String? = null,
): DownloadCategory? =
    if (config.rememberNone) null else {
        val matched = CategoryRules.match(
            fileName, url, pageUrl,
            contentType = contentType,
            contentDisposition = contentDisposition
        )
        if (matched != null) {
            matched
        } else if (url != null) {
            val pluginCat = runCatching {
                val raw = xdm.app.plugins.PluginManager.findUrlRecognizer(url)?.second?.analyze(url)?.suggestedCategory
                if (raw == "CAT_VIDEO") "CAT_VIDEOS" else raw
            }.getOrNull()
            if (pluginCat != null) {
                config.categories.firstOrNull { it.id == pluginCat }
            } else null
        } else null
    }

/**
 * Where a browser capture goes when it starts without a dialog: the category the rules pick (none if
 * None is remembered) and that category's folder, or the None folder. Returns `categoryId to targetFolder`.
 */
fun captureDestination(
    fileName: String?,
    url: String?,
    pageUrl: String?,
    contentType: String? = null,
    contentDisposition: String? = null,
): Pair<String?, String> {
    val category = captureCategory(fileName, url, pageUrl, contentType, contentDisposition)
    return category?.id to folderFor(category)
}

/** Records a hand-picked category (null = None): only None is remembered, and a category clears it. */
fun rememberCategoryPick(category: DownloadCategory?) {
    val none = category == null
    if (config.rememberNone == none) return
    config.rememberNone = none
    config.save()
}

/**
 * Records a hand-chosen folder: it moves to the top of the folder history, and when chosen under None it
 * also becomes the None folder. A folder chosen under a category is a one-off for that download.
 */
fun rememberHandPickedFolder(folder: String, underNone: Boolean) {
    val path = File(folder).absolutePath
    config.folderHistory = (listOf(path) + config.folderHistory.filter { File(it).absolutePath != path })
        .take(AppConfig.MAX_FOLDER_HISTORY)
    if (underNone) config.noneFolder = path
    config.save()
}

/**
 * Drops the remembered hand-picked folders from the Save to dropdown. Leaves the None folder and
 * the category folders alone: those are destinations, not history.
 */
fun clearFolderHistory() {
    if (config.folderHistory.isEmpty()) return
    config.folderHistory = emptyList()
    config.save()
}
