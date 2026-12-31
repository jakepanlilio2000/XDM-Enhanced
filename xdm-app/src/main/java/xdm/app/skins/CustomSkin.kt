package xdm.app.skins

import com.formdev.flatlaf.FlatLaf
import kotlinx.serialization.json.Json
import xdm.app.ui.components.ThemeManager
import xdm.core.util.Logger
import java.awt.*
import java.awt.image.BufferedImage
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.imageio.ImageIO
import javax.swing.Icon
import javax.swing.ImageIcon
import javax.swing.UIManager
import javax.swing.plaf.FontUIResource

/**
 * Runtime skin implementation backed by a user-installed .xdmskin package.
 * Supports Schema Version 1 (legacy single-view) and Version 2 (full-UI regional contract).
 */
class CustomSkin(
    override val skinDir: File,
    val manifest: SkinManifest
) : Skin {

    override val id: String = manifest.id
    override val name: String = manifest.name
    override val description: String = manifest.description
    override val author: String = manifest.author
    override val version: String = manifest.version
    override val isBuiltIn: Boolean = false
    override val attributionNotice: String? = manifest.attributionNotice

    override val componentArc: Int = manifest.geometry.componentArc
    override val buttonArc: Int = manifest.geometry.buttonArc
    override val rowHeight: Int = manifest.geometry.rowHeight
    override val sidebarWidth: Int = manifest.geometry.sidebarWidth
    override val useClassicIcons: Boolean = manifest.icons.toolbar.isNotEmpty()

    override val layoutConfig: SkinLayoutConfig = manifest.layout
    override val windowConfig: SkinWindowConfig? = manifest.window
    override val widgetsConfig: SkinWidgetsConfig? = manifest.widgets

    override fun getWindowControlIcon(actionKey: String, size: Int): Icon? {
        val icons = manifest.window?.controlIcons ?: return null
        val relPath = when (actionKey.lowercase()) {
            "minimize", "min" -> icons.minimize
            "maximize", "max" -> icons.maximize
            "restore" -> icons.restore
            "shade", "windowshade" -> icons.shade
            "close" -> icons.close
            else -> null
        } ?: return null
        return loadCachedIcon(relPath, size)
    }

    override fun paintWallpaperConfigSurface(
        g: Graphics,
        width: Int,
        height: Int,
        config: SkinWallpaperConfig,
        isDark: Boolean,
        scope: String
    ): Boolean = paintWallpaperConfig(g, width, height, config, isDark, scope)

    override val defaultDarkAccent: Color =
        ThemeManager.parseHexColor(manifest.accents.dark) ?: Color(0x3B, 0x82, 0xF6)
    override val defaultLightAccent: Color =
        ThemeManager.parseHexColor(manifest.accents.light) ?: Color(0x25, 0x63, 0xEB)

    private val iconCache = ConcurrentHashMap<String, Icon>()
    private val rawWallpaperCache = ConcurrentHashMap<String, BufferedImage>()
    private var cachedCustomFont: Font? = null

    // Bounded scaled wallpaper cache keyed by (scope, relPath, width, height)
    private val scaledWallpaperCache = object : LinkedHashMap<String, BufferedImage>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, BufferedImage>?): Boolean =
            size > 12
    }

    init {
        loadCustomFont()
    }

    private fun loadCustomFont() {
        val fontPath = manifest.font?.resolvedFile ?: return
        val fontFile = resolveAssetFile(fontPath) ?: return
        if (fontFile.exists() && fontFile.isFile) {
            runCatching {
                val f = Font.createFont(Font.TRUETYPE_FONT, fontFile)
                cachedCustomFont = f
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f)
                Logger.info("Loaded custom skin font: '${f.name}' from $fontPath")
            }.onFailure {
                Logger.error("Failed to load custom skin font: ${it.message}", it)
            }
        }
    }

    override fun categoryColor(categoryId: String, isDark: Boolean): Color? {
        val colors = if (isDark) manifest.colors.dark.categories else manifest.colors.light.categories
        val hex = colors[categoryId] ?: return null
        return ThemeManager.parseHexColor(hex)
    }

    override fun getCategoryIcon(categoryId: String?, size: Int): Icon? {
        if (categoryId.isNullOrBlank()) return null
        val categories = manifest.icons.categories
        fun findIgnoreCase(key: String): String? =
            categories[key] ?: categories.entries.firstOrNull { it.key.equals(key, ignoreCase = true) }?.value

        val relPath = findIgnoreCase(categoryId)
            ?: CATEGORY_ICON_ALIASES[categoryId.uppercase()]?.firstNotNullOfOrNull { findIgnoreCase(it) }
            ?: return null
        return loadCachedIcon(relPath, size)
    }

    override fun getToolbarIcon(actionKey: String, size: Int): Icon? {
        val relPath = manifest.icons.toolbar[actionKey] ?: return null
        return loadCachedIcon(relPath, size)
    }

    override fun getRegionConfig(region: SkinRegion): SkinRegionConfig? {
        return manifest.regions[region.slotId]
            ?: manifest.regions[region.name.lowercase()]
    }

    private fun resolveAssetFile(relPath: String): File? {
        val normalized = relPath.trim().trimStart('/', '\\').replace('\\', '/')
        if (normalized.contains("..") || normalized.contains(":")) return null
        val file = File(skinDir, normalized)
        return runCatching {
            val canonical = file.canonicalFile
            val rootPath = skinDir.canonicalFile.toPath()
            if (canonical.toPath().startsWith(rootPath)) canonical else null
        }.getOrNull()
    }

    private fun loadCachedIcon(relPath: String, targetSize: Int): Icon? {
        val key = "$relPath@$targetSize"
        val cached = iconCache[key]
        if (cached != null) return cached

        val file = resolveAssetFile(relPath)
        val normalized = relPath.trim().trimStart('/', '\\').replace('\\', '/')
        val img = if (file != null && file.exists() && file.isFile) {
            runCatching { ImageIO.read(file) }.getOrNull()
        } else {
            val res = javaClass.classLoader.getResourceAsStream(normalized)
                ?: javaClass.classLoader.getResourceAsStream("skins/$normalized")
            res?.use { runCatching { ImageIO.read(it) }.getOrNull() }
        } ?: return null

        val icon = ScaledImageIcon(img, targetSize, targetSize)
        iconCache[key] = icon
        return icon
    }

    private fun loadWallpaperImage(relPath: String): BufferedImage? {
        val cached = rawWallpaperCache[relPath]
        if (cached != null) return cached

        val file = resolveAssetFile(relPath)
        val img = if (file != null && file.exists() && file.isFile) {
            runCatching { ImageIO.read(file) }.getOrNull()
        } else {
            val normalized = relPath.trim().trimStart('/', '\\').replace('\\', '/')
            val res = javaClass.classLoader.getResourceAsStream(normalized)
                ?: javaClass.classLoader.getResourceAsStream("skins/$normalized")
            res?.use { runCatching { ImageIO.read(it) }.getOrNull() }
        }

        if (img != null) {
            rawWallpaperCache[relPath] = img
        }
        return img
    }

    override fun hasWallpaper(isDark: Boolean): Boolean {
        val wp = manifest.wallpaper ?: return false
        val relPath = if (isDark) wp.dark else wp.light
        if (relPath.isNullOrBlank()) return false
        val file = resolveAssetFile(relPath)
        if (file != null && file.exists() && file.isFile) return true
        val normalized = relPath.trim().trimStart('/', '\\').replace('\\', '/')
        return javaClass.classLoader.getResource(normalized) != null ||
                javaClass.classLoader.getResource("skins/$normalized") != null
    }

    override fun hasRegionWallpaper(region: SkinRegion, isDark: Boolean): Boolean {
        val regionCfg = getRegionConfig(region) ?: return false
        val wp = regionCfg.wallpaper ?: return false
        val relPath = if (isDark) wp.dark else wp.light
        if (relPath.isNullOrBlank()) return false
        val file = resolveAssetFile(relPath)
        if (file != null && file.exists() && file.isFile) return true
        val normalized = relPath.trim().trimStart('/', '\\').replace('\\', '/')
        return javaClass.classLoader.getResource(normalized) != null ||
                javaClass.classLoader.getResource("skins/$normalized") != null
    }

    override fun paintWallpaper(g: Graphics, width: Int, height: Int, isDark: Boolean): Boolean {
        val wpConfig = manifest.wallpaper ?: return false
        return paintWallpaperConfig(g, width, height, wpConfig, isDark, "global")
    }

    override fun paintRegionWallpaper(g: Graphics, width: Int, height: Int, region: SkinRegion, isDark: Boolean): Boolean {
        val regionCfg = getRegionConfig(region)
        val wpConfig = regionCfg?.wallpaper ?: manifest.wallpaper ?: return false
        return paintWallpaperConfig(g, width, height, wpConfig, isDark, region.slotId)
    }

    private fun paintWallpaperConfig(
        g: Graphics,
        width: Int,
        height: Int,
        wpConfig: SkinWallpaperConfig,
        isDark: Boolean,
        cacheScope: String
    ): Boolean {
        if (width <= 0 || height <= 0) return false
        val relPath = if (isDark) wpConfig.dark else wpConfig.light
        if (relPath.isNullOrBlank()) return false

        val rawImage = loadWallpaperImage(relPath) ?: return false
        if (rawImage.width <= 0 || rawImage.height <= 0) return false

        val g2 = g.create() as Graphics2D
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)

            val opacity = wpConfig.opacity.coerceIn(0.01f, 1.0f)
            g2.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity)

            when (wpConfig.mode.lowercase()) {
                "fit" -> {
                    val scale = minOf(width.toFloat() / rawImage.width, height.toFloat() / rawImage.height)
                    val sw = (rawImage.width * scale).toInt()
                    val sh = (rawImage.height * scale).toInt()
                    val x = (width - sw) / 2
                    val y = (height - sh) / 2
                    g2.drawImage(rawImage, x, y, sw, sh, null)
                }
                "center" -> {
                    val x = (width - rawImage.width) / 2
                    val y = (height - rawImage.height) / 2
                    g2.drawImage(rawImage, x, y, null)
                }
                "tile" -> {
                    val iw = rawImage.width
                    val ih = rawImage.height
                    var y = 0
                    while (y < height) {
                        var x = 0
                        while (x < width) {
                            g2.drawImage(rawImage, x, y, null)
                            x += iw
                        }
                        y += ih
                    }
                }
                else -> { // "fill"
                    val key = "$cacheScope@$relPath@${width}x${height}"
                    val scaled = synchronized(scaledWallpaperCache) {
                        scaledWallpaperCache[key] ?: run {
                            val img = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
                            val sg = img.createGraphics()
                            sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
                            sg.drawImage(rawImage, 0, 0, width, height, null)
                            sg.dispose()
                            scaledWallpaperCache[key] = img
                            img
                        }
                    }
                    g2.drawImage(scaled, 0, 0, null)
                }
            }
            return true
        } finally {
            g2.dispose()
        }
    }

    override fun applyCustomDefaults(isDark: Boolean) {
        fun put(key: String, value: Any?) = ThemeManager.putSkinDefault(key, value)
        put("Component.arc", componentArc)
        put("Button.arc", buttonArc)
        put("TextComponent.arc", componentArc)
        put("ProgressBar.arc", componentArc)
        put("CheckBox.arc", componentArc)
        put("TabbedPane.tabArc", componentArc)
        put("ScrollBar.thumbArc", componentArc)

        put("XDM.skin.id", id)
        put("XDM.skin.rowHeight", rowHeight)
        put("XDM.skin.sidebarWidth", sidebarWidth)
        put("XDM.skin.useClassicIcons", useClassicIcons)

        val colors = if (isDark) manifest.colors.dark else manifest.colors.light

        colors.windowBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.window.background", it)
        }
        colors.panelBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("Panel.background", it)
        }
        colors.sidebarBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.sidebar.background", it)
            put("Tree.background", it)
        }
        colors.sidebarBorder?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.sidebar.borderColor", it)
        }
        colors.sidebarForeground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.sidebar.foreground", it)
            put("Tree.foreground", it)
        }
        colors.sidebarSelectedForeground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.sidebar.selectedForeground", it)
            put("Tree.selectionForeground", it)
            put("Tree.selectionInactiveForeground", it)
        }
        colors.sidebarSelectionBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.sidebar.selectionBackground", it)
            put("Tree.selectionBackground", it)
            put("Tree.selectionInactiveBackground", it)
        }
        colors.sidebarHoverBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.sidebar.hoverBackground", it)
        }
        colors.listBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.list.background", it)
            put("Table.background", it)
        }
        colors.listTitleForeground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.list.titleForeground", it)
        }
        colors.listSelectionBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.list.selectionBackground", it)
        }
        colors.listHoverBackground?.let { ThemeManager.parseHexColor(it) }?.let {
            put("XDM.list.hoverBackground", it)
        }

        colors.categories.forEach { (cat, hex) ->
            ThemeManager.parseHexColor(hex)?.let { put("XDM.category.$cat", it) }
        }

        // Apply region overrides to UIManager tokens
        manifest.regions.forEach { (regionKey, regCfg) ->
            val bgHex = if (!isDark) regCfg.backgroundLight ?: regCfg.background else regCfg.background
            val fgHex = if (!isDark) regCfg.foregroundLight ?: regCfg.foreground else regCfg.foreground
            val borderHex = if (!isDark) regCfg.borderColorLight ?: regCfg.border else regCfg.border
            bgHex?.let { ThemeManager.parseHexColor(it) }?.let {
                put("XDM.region.$regionKey.background", it)
            }
            fgHex?.let { ThemeManager.parseHexColor(it) }?.let {
                put("XDM.region.$regionKey.foreground", it)
            }
            borderHex?.let { ThemeManager.parseHexColor(it) }?.let {
                put("XDM.region.$regionKey.border", it)
            }
            regCfg.cornerArc?.let {
                put("XDM.region.$regionKey.cornerArc", it)
            }
            regCfg.buttonArc?.let {
                put("XDM.region.$regionKey.buttonArc", it)
            }
            regCfg.cardArc?.let {
                put("XDM.region.$regionKey.cardArc", it)
            }
            regCfg.progressBarArc?.let {
                put("XDM.region.$regionKey.progressBarArc", it)
            }

            // Region-specific UIManager standard keys
            if (regionKey.equals("dialogs", ignoreCase = true)) {
                bgHex?.let { ThemeManager.parseHexColor(it) }?.let {
                    put("OptionPane.background", it)
                }
                regCfg.cornerArc?.let {
                    put("PopupMenu.arc", it)
                }
            } else if (regionKey.equals("tooltips_popups", ignoreCase = true)) {
                bgHex?.let { ThemeManager.parseHexColor(it) }?.let {
                    put("ToolTip.background", it)
                }
                fgHex?.let { ThemeManager.parseHexColor(it) }?.let {
                    put("ToolTip.foreground", it)
                }
                regCfg.cornerArc?.let {
                    put("ToolTip.arc", it)
                    put("PopupMenu.arc", it)
                }
            }
        }

        // Apply raw uiDefaults from manifest
        manifest.uiDefaults.forEach { (k, v) ->
            when (v.lowercase()) {
                "true" -> put(k, true)
                "false" -> put(k, false)
                else -> {
                    val intVal = v.toIntOrNull()
                    if (intVal != null) {
                        put(k, intVal)
                    } else {
                        val col = ThemeManager.parseHexColor(v)
                        put(k, col ?: v)
                    }
                }
            }
        }

        // Custom font override
        cachedCustomFont?.let { font ->
            put("defaultFont", FontUIResource(font.deriveFont(12f)))
        }
    }

    override fun dispose() {
        iconCache.clear()
        rawWallpaperCache.clear()
        synchronized(scaledWallpaperCache) {
            scaledWallpaperCache.clear()
        }
        cachedCustomFont = null
    }

    private class ScaledImageIcon(
        private val image: Image,
        private val width: Int,
        private val height: Int
    ) : Icon {
        override fun getIconWidth(): Int = width
        override fun getIconHeight(): Int = height

        override fun paintIcon(c: Component?, g: Graphics, x: Int, y: Int) {
            val g2 = g.create() as Graphics2D
            try {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
                g2.drawImage(image, x, y, width, height, null)
            } finally {
                g2.dispose()
            }
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true; isLenient = true }
        private val CATEGORY_ICON_ALIASES = mapOf(
            "ALL" to listOf("all"),
            "CAT_DOCUMENTS" to listOf("documents"),
            "CAT_COMPRESSED" to listOf("compressed"),
            "CAT_MUSIC" to listOf("music"),
            "CAT_VIDEOS" to listOf("videos", "video"),
            "CAT_PROGRAMS" to listOf("programs"),
            "CAT_IMAGES" to listOf("images"),
            "CAT_TORRENTS" to listOf("torrents")
        )

        fun loadFromDir(skinDir: File): CustomSkin? {
            val manifestFile = File(skinDir, "skin.json")
            if (!manifestFile.exists()) return null
            return try {
                val manifest = json.decodeFromString<SkinManifest>(manifestFile.readText())
                val validation = SkinPackageValidator.validateManifest(manifest, skinRoot = skinDir)
                if (!validation.isValid) {
                    Logger.error("Skin manifest in ${skinDir.name} failed validation: ${validation.errors.joinToString("; ")}")
                    return null
                }
                CustomSkin(skinDir, manifest)
            } catch (e: Throwable) {
                Logger.error("Failed to load skin from ${skinDir.absolutePath}: ${e.message}", e)
                null
            }
        }
    }
}
