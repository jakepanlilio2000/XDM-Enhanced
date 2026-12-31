package xdm.app.ui.components

import com.formdev.flatlaf.FlatClientProperties
import xdm.app.AppContext
import xdm.app.I8N.text
import xdm.app.skins.SkinRegion
import xdm.app.skins.SkinStyleResolver
import xdm.app.ui.screens.AboutDialog
import xdm.app.ui.screens.SettingsWindow
import xdm.app.ui.screens.TorrentUiBridge
import xdm.app.ui.screens.UpdateDialog
import xdm.app.utils.RemixIcon
import xdm.app.update.UpdateChecker
import xdm.app.utils.SingleWindows
import xdm.app.utils.WEBSITE_HELP_URL
import xdm.app.utils.WEBSITE_URL
import xdm.app.utils.createIcon
import xdm.app.utils.openInDefaultBrowser
import xdm.app.utils.px
import xdm.app.utils.scaledSize
import xdm.app.utils.showMenu
import xdm.app.utils.shownWindow
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Insets
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import javax.swing.Box
import javax.swing.ButtonGroup
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JMenuItem
import javax.swing.JPopupMenu
import javax.swing.JRadioButtonMenuItem
import javax.swing.JTextField
import javax.swing.JToolBar
import javax.swing.SwingUtilities
import javax.swing.UIManager
import kotlin.system.exitProcess

class AppToolBar(
    searchCallback: (String) -> Unit,
    buttonCallback: ActionListener,
    private val sortCallback: (SortKey, Boolean) -> Unit,
    /** Invoked after the settings window saves, so the main window can apply settings it reads once. */
    private val settingsSavedCallback: () -> Unit = {}
) {
    private val btnNew: JButton
    private val btnSort: JButton
    private val btnSettings: JButton
    private val btnClear: JButton
    private val btnMenu: JButton
    private val btnDelete: JButton
    private val toolbar = object : JToolBar() {
        override fun paintComponent(g: Graphics) {
            val painted = SkinStyleResolver.paintRegionBackground(g, width, height, SkinRegion.TOOLBAR)
            if (!painted) super.paintComponent(g)
        }
    }
    private val txtSearch: JTextField
    private val newMenu: JPopupMenu
    private val btnNewGap: Component
    private val btnSortGap: Component
    private val btnSettingsGap: Component
    private val btnClearGap: Component
    private val btnDeleteGap: Component
    private val contextMenu: JPopupMenu
    private val sortMenu: JPopupMenu
    private lateinit var mSettings: JMenuItem
    private lateinit var mBatchImport: JMenuItem
    private lateinit var mHelp: JMenuItem
    private lateinit var mUpdate: JMenuItem
    private lateinit var mAbout: JMenuItem
    private lateinit var mExit: JMenuItem
    private lateinit var mSortNameAsc: JMenuItem
    private lateinit var mSortNameDesc: JMenuItem
    private lateinit var mSortSizeAsc: JMenuItem
    private lateinit var mSortSizeDesc: JMenuItem
    private lateinit var mSortDateAsc: JMenuItem
    private lateinit var mSortDateDesc: JMenuItem


    init {
        this.contextMenu = createContextMenu()
        this.sortMenu = createSortMenu()
        this.newMenu = createNewMenu()
        val iconColor = AppTheme.listSelectedButtonColor
        this.btnNew = createToolButton(RemixIcon.ADD_LARGE_FILL, {}, "TOOL_DOWNLOAD", iconColor)
        this.btnNew.addActionListener {
            showMenu(btnNew, newMenu, alignStart = true)
        }
        this.btnNewGap = Box.createRigidArea(scaledSize(5, 0))

        this.btnClear = createToolButton(RemixIcon.DELETE_BIN_LINE, buttonCallback, "TOOL_CLEAR", iconColor)
        this.btnClearGap = Box.createRigidArea(scaledSize(5, 0))

        this.btnDelete = createToolButton(RemixIcon.DELETE_BIN_LINE, buttonCallback, "TOOL_DELETE", iconColor)
        this.btnDeleteGap = Box.createRigidArea(scaledSize(5, 0))

        this.btnSort = createToolButton(RemixIcon.SORT_DESC, buttonCallback, "TOOL_SORT", iconColor)
        this.btnSort.addActionListener {
            showMenu(btnSort, sortMenu)
        }
        this.btnSortGap = Box.createRigidArea(scaledSize(5, 0))

        this.btnSettings = createToolButton(RemixIcon.SETTINGS_4_LINE, buttonCallback, "TOOL_SETTINGS", iconColor)
        this.btnSettingsGap = Box.createRigidArea(scaledSize(5, 0))
        this.btnSettings.addActionListener { showSettings() }

        this.btnMenu = createToolButton(RemixIcon.MENU_LINE, iconColor)
        btnMenu.addActionListener {
            showMenu(btnMenu, contextMenu)
        }

        toolbar.apply {
            isFloatable = false
            border = xdm.app.utils.ScaledEmptyBorder(0, 6, 4, 6)
            add(btnNew)
            add(btnNewGap)
            add(btnClear)
            add(btnClearGap)
            add(btnSort)
            add(btnSortGap)
            add(btnSettings)
            add(btnSettingsGap)
            add(btnDelete)
            add(btnDeleteGap)
            add(Box.createHorizontalGlue())

            background = AppTheme.listBackground
        }

        txtSearch = JTextField(12).apply {
            addActionListener { searchCallback(this.text) }
            document.addDocumentListener(object : javax.swing.event.DocumentListener {
                override fun insertUpdate(e: javax.swing.event.DocumentEvent?) = searchCallback(text)
                override fun removeUpdate(e: javax.swing.event.DocumentEvent?) = searchCallback(text)
                override fun changedUpdate(e: javax.swing.event.DocumentEvent?) = searchCallback(text)
            })
            putClientProperty(FlatClientProperties.STYLE, "arc: 10")
            putClientProperty("JTextField.placeholderText", "Search")
            putClientProperty(
                "JTextField.trailingIcon", createIcon(RemixIcon.SEARCH_LINE, 16, AppTheme.sidebarIcon)
            )
        }
        val d = txtSearch.preferredSize
        val d2 = Dimension(d.width, d.height + 5.px)
        txtSearch.maximumSize = d2
        txtSearch.preferredSize = d2

        toolbar.apply {
            add(txtSearch)
            add(Box.createRigidArea(scaledSize(5, 0)))
            add(btnMenu)
            add(Box.createRigidArea(scaledSize(5, 0)))
        }
    }

    private fun createContextMenu(): JPopupMenu {
        val a = createMenuListener()
        val ctx = JPopupMenu()
        mSettings = addMenuItem("TITLE_SETTINGS", ctx, a)
        addMenuItem("MSG_LANG1", ctx, a)
        mBatchImport = addMenuItem("MENU_BATCH_DOWNLOAD", ctx, a)
        addMenuItem("MENU_STREAM_DOWNLOAD", ctx, a)
        mUpdate = addMenuItem("MENU_UPDATE", ctx, a)
        mHelp = addMenuItem("MENU_HELP_SUP", ctx, a)
        mAbout = addMenuItem("MENU_ABOUT", ctx, a)
        mExit = addMenuItem("MENU_EXIT", ctx, a)
        return ctx
    }

    private fun createNewMenu(): JPopupMenu {
        val ctx = JPopupMenu()
        val window = { SwingUtilities.windowForComponent(toolbar) }
        ctx.add(JMenuItem("New HTTP Download...").apply {
            icon = createIcon(RemixIcon.GLOBAL_LINE, 15, AppTheme.sidebarIcon)
            addActionListener { AppContext.app.addDownload(null) }
        })
        ctx.add(JMenuItem("Add Magnet Link...").apply {
            icon = createIcon(RemixIcon.DOWNLOAD_2_LINE, 15, AppTheme.sidebarIcon)
            addActionListener { TorrentUiBridge.addMagnet(window()) }
        })
        ctx.add(JMenuItem("Open Torrent File...").apply {
            icon = createIcon(RemixIcon.FILE_ZIP_LINE, 15, AppTheme.sidebarIcon)
            addActionListener { TorrentUiBridge.addTorrentFile(window()) }
        })
        ctx.add(JMenuItem(text("MENU_STREAM_DOWNLOAD")).apply {
            addActionListener { AppMenuHandler.showStreamDialog(window()) }
        })
        ctx.add(JMenuItem(text("MENU_BATCH_DOWNLOAD")).apply {
            addActionListener { AppMenuHandler.showBatchDialog(window()) }
        })
        return ctx
    }

    private fun createSortMenu(): JPopupMenu {
        val a = createSortMenuListener()
        val ctx = JPopupMenu()
        val group = ButtonGroup()
        mSortNameAsc = addSortMenuItem("SORT_NAME_ASC", SortKey.NAME, true, ctx, group, a)
        mSortNameDesc = addSortMenuItem("SORT_NAME_DESC", SortKey.NAME, false, ctx, group, a)
        ctx.addSeparator()
        mSortSizeAsc = addSortMenuItem("SORT_SIZE_ASC", SortKey.SIZE, true, ctx, group, a)
        mSortSizeDesc = addSortMenuItem("SORT_SIZE_DESC", SortKey.SIZE, false, ctx, group, a)
        ctx.addSeparator()
        mSortDateAsc = addSortMenuItem("SORT_DATE_ASC", SortKey.DATE, true, ctx, group, a)
        mSortDateDesc = addSortMenuItem("SORT_DATE_DESC", SortKey.DATE, false, ctx, group, a)
        return ctx
    }

    /** A radio item checked when it is the saved sort order; the [group] moves the check on click. */
    private fun addSortMenuItem(
        id: String, key: SortKey, ascending: Boolean, menu: JComponent, group: ButtonGroup, a: ActionListener
    ): JMenuItem {
        val config = AppContext.config
        val mItem = JRadioButtonMenuItem(text(id)).apply {
            name = id
            isSelected = config.sortKey == key && config.sortAscending == ascending
            addActionListener(a)
        }
        group.add(mItem)
        menu.add(mItem)
        return mItem
    }

    private fun createSortMenuListener(): ActionListener {
        return ActionListener { e: ActionEvent ->
            val name = (e.source as? JComponent)?.name
            when (name) {
                "SORT_NAME_ASC" -> sortCallback(SortKey.NAME, true)
                "SORT_NAME_DESC" -> sortCallback(SortKey.NAME, false)
                "SORT_SIZE_ASC" -> sortCallback(SortKey.SIZE, true)
                "SORT_SIZE_DESC" -> sortCallback(SortKey.SIZE, false)
                "SORT_DATE_ASC" -> sortCallback(SortKey.DATE, true)
                "SORT_DATE_DESC" -> sortCallback(SortKey.DATE, false)
            }
        }
    }

    private fun addMenuItem(id: String, menu: JComponent, a: ActionListener): JMenuItem {
        val mItem = JMenuItem(text(id)).apply {
            name = id
            addActionListener(a)
        }
        menu.add(mItem)
        return mItem
    }

    private fun createMenuListener(): ActionListener {
        return ActionListener { e: ActionEvent ->
            val name = (e.source as? JComponent)?.name
            when (name) {
                "TITLE_SETTINGS" -> {
                    showSettings()
                }

                "MENU_BATCH_DOWNLOAD" -> {
                    AppMenuHandler.showBatchDialog(SwingUtilities.windowForComponent(toolbar))
                }

                "MENU_STREAM_DOWNLOAD" -> {
                    AppMenuHandler.showStreamDialog(SwingUtilities.windowForComponent(toolbar))
                }

                "MENU_LANG", "MSG_LANG1" -> {
                    showLanguage()
                }

                "MENU_UPDATE" -> {
                    UpdateDialog.open(SwingUtilities.windowForComponent(toolbar), manualCheck = true)
                }

                "MENU_HELP_SUP" -> {
                    openInDefaultBrowser(WEBSITE_HELP_URL)
                }

                "MENU_ABOUT" -> {
                    AboutDialog.open(SwingUtilities.windowForComponent(toolbar))
                }

                "MENU_EXIT" -> {
                    AppContext.app.gracefulShutdown()
                }
            }
        }
    }

    private fun showSettings() {
        SingleWindows.show(SettingsWindow::class) {
            SettingsWindow().apply {
                onSaved = settingsSavedCallback
                setLocationRelativeTo(shownWindow(toolbar))
                loadConfig()
            }
        }
    }

    private fun showLanguage() {
        val settings = SingleWindows.show(SettingsWindow::class) {
            SettingsWindow().apply {
                onSaved = settingsSavedCallback
                setLocationRelativeTo(shownWindow(toolbar))
                loadConfig()
            }
        }
        settings.selectPage("MSG_LANG1")
        settings.toFront()
        settings.requestFocus()
    }

    val component: Component
        get() = toolbar

    fun updateTheme() {
        val iconColor = AppTheme.listSelectedButtonColor
        toolbar.background = AppTheme.listBackground
        toolbar.isOpaque = !xdm.app.skins.SkinManager.currentSkin.hasWallpaper()
        val fg = AppTheme.listTitle
        btnNew.icon = createIcon(RemixIcon.ADD_LARGE_FILL, 16, iconColor)
        btnClear.icon = createIcon(RemixIcon.DELETE_BIN_LINE, 16, iconColor)
        btnDelete.icon = createIcon(RemixIcon.DELETE_BIN_LINE, 16, iconColor)
        btnSort.icon = createIcon(RemixIcon.SORT_DESC, 16, iconColor)
        btnSettings.icon = createIcon(RemixIcon.SETTINGS_4_LINE, 16, iconColor)
        btnMenu.icon = createIcon(RemixIcon.MENU_LINE, 16, iconColor)
        listOf(btnNew, btnClear, btnDelete, btnSort, btnSettings, btnMenu).forEach {
            it.foreground = fg
        }
        txtSearch.background = AppTheme.sidebarBackground
        txtSearch.foreground = fg
        txtSearch.putClientProperty(
            "JTextField.trailingIcon", createIcon(RemixIcon.SEARCH_LINE, 16, AppTheme.sidebarIcon)
        )
        toolbar.revalidate()
        toolbar.repaint()
    }

    fun setSearchVisible(visible: Boolean) {
        txtSearch.isVisible = visible
    }

    fun setMultiSelectView(isMultiSelect: Boolean) {
        btnSettings.isVisible = !isMultiSelect
        btnSettingsGap.isVisible = !isMultiSelect

        btnClear.isVisible = !isMultiSelect
        btnClearGap.isVisible = !isMultiSelect

        btnDelete.isVisible = isMultiSelect
        btnDeleteGap.isVisible = isMultiSelect
    }

    private fun createToolButton(
        iconName: RemixIcon,
        callback: ActionListener,
        key: String,
        iconColor: Color = Color.gray
    ): JButton {
        return JButton(text(key)).apply {
            name = key
            iconTextGap = 8
            icon = createIcon(iconName, 16, iconColor)
            foreground = AppTheme.listTitle
            putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON)
            isFocusable = false
            margin = Insets(5, 6, 5, 6)
            addActionListener(callback)
        }
    }

    private fun createToolButton(iconName: RemixIcon, iconColor: Color = Color.gray): JButton {
        return JButton().apply {
            icon = createIcon(iconName, 16, iconColor)
            foreground = AppTheme.listTitle
            putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON)
            isFocusable = false
            margin = Insets(5, 6, 5, 6)
        }
    }
}
