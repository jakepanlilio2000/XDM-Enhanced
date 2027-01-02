package xdm.app.ui.screens.settings

import xdm.app.AppConfig
import xdm.app.AppContext
import xdm.app.I8N
import xdm.app.ListSelectionMode
import xdm.app.OS
import xdm.app.ui.components.MessageBox
import xdm.app.ui.components.ThemeManager
import xdm.app.ui.screens.UpdateDialog
import xdm.app.update.UpdateChannel
import xdm.app.utils.RemixIcon
import xdm.app.utils.SoundPlayer
import xdm.app.utils.chooseFile
import xdm.app.utils.detectOS
import xdm.app.utils.mac.MacNotifications
import xdm.app.utils.offerMacNotificationSettings
import xdm.app.utils.openFolderExternal
import xdm.core.util.Logger
import xdm.app.utils.px
import xdm.app.utils.scaledInsets
import xdm.app.utils.scaledSize
import xdm.manager.DownloadCompleteNotification
import java.awt.Dimension
import java.awt.Insets
import java.io.File
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.DefaultComboBoxModel
import javax.swing.JComboBox
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JTextField
import javax.swing.SwingUtilities

/** Behaviour and appearance: what XDM does when a download starts and finishes, and how it looks. */
class GeneralPanel : SettingsPanel() {
    private val tglShowDwnPrg = SettingsToggle()
    private val tglStartAutoDwn = SettingsToggle()
    private val tglOverwrite = SettingsToggle()
    private val isMac = detectOS() == OS.MacOS
    private val tglHideDock = SettingsToggle()

    private val optOnComplete = SettingsOptionGroup(
        listOf(
            SettingsOption(DownloadCompleteNotification.DIALOG, I8N.text("ON_COMPLETE_DIALOG_SHORT"), RemixIcon.WINDOW_2_LINE),
            SettingsOption(
                DownloadCompleteNotification.NOTIFICATION,
                I8N.text("ON_COMPLETE_NOTIFICATION_SHORT"),
                RemixIcon.NOTIFICATION_3_LINE
            ),
            SettingsOption(DownloadCompleteNotification.NONE, I8N.text("ON_COMPLETE_NOTHING_SHORT"), RemixIcon.CLOSE_CIRCLE_LINE),
        )
    )

    private val tglPlaySound = SettingsToggle()
    private val completeSound = SoundFileRow(SoundPlayer.Sound.COMPLETE)
    private val failedSound = SoundFileRow(SoundPlayer.Sound.FAILED)

    private val themeCodes = listOf("system", "dark", "light")
    private val optTheme = SettingsOptionGroup(
        listOf(
            SettingsOption("system", I8N.text("THEME_SYSTEM"), RemixIcon.COMPUTER_FILL),
            SettingsOption("dark", I8N.text("THEME_DARK"), RemixIcon.MOON_FILL),
            SettingsOption("light", I8N.text("THEME_LIGHT"), RemixIcon.SUN_FILL),
        )
    )
    private val accentChooser = AccentChooserPanel()

    private val optListMode = SettingsOptionGroup(
        listOf(
            SettingsOption(ListSelectionMode.TABLE, I8N.text("LIST_MODE_TABLE"), RemixIcon.FILE_LIST_2_LINE),
            SettingsOption(ListSelectionMode.CLASSIC, I8N.text("LIST_MODE_CLASSIC"), RemixIcon.FILE_TEXT_LINE),
            SettingsOption(ListSelectionMode.MODERN, I8N.text("LIST_MODE_MODERN"), RemixIcon.CHECKBOX_LINE),
        )
    )

    private val themeListener = ThemeManager.ThemeChangeListener {
        val curTheme = ThemeManager.currentTheme
        if (themeCodes.contains(curTheme) && optTheme.selected != curTheme) {
            optTheme.selected = curTheme
        }
        optTheme.updateTheme()
        optListMode.updateTheme()
        accentChooser.updateSelection(ThemeManager.currentAccent)
    }

    private val langModel = DefaultComboBoxModel<String>()
    internal val cmbLang = rounded(JComboBox(langModel)).apply {
        preferredSize = Dimension(190.px, preferredSize.height)
        maximumSize = preferredSize
    }
    private val languages = I8N.languages()

    var onLangChanged: ((Int) -> Unit)? = null
    var onUiScaleChanged: ((Int) -> Unit)? = null
    var onListModeChanged: ((ListSelectionMode) -> Unit)? = null

    fun getLangSelectedIndex(): Int = cmbLang.selectedIndex

    fun setLangSelectedIndex(index: Int) {
        if (index in 0 until langModel.size && cmbLang.selectedIndex != index) {
            cmbLang.selectedIndex = index
        }
    }

    fun setUiScaleSelectedIndex(index: Int) {
        if (index in 0 until cmbUiScale.itemCount && cmbUiScale.selectedIndex != index) {
            cmbUiScale.selectedIndex = index
        }
    }

    fun setListModeSelected(mode: ListSelectionMode) {
        if (optListMode.selected != mode) {
            optListMode.selected = mode
        }
    }

    private val cmbUiScale = rounded(JComboBox(AppConfig.UI_SCALES.map { "$it%" }.toTypedArray())).apply {
        preferredSize = Dimension(190.px, preferredSize.height)
        maximumSize = preferredSize
    }

    private val tglAutoUpdate = SettingsToggle()
    private val channelModel = DefaultComboBoxModel<String>(arrayOf("Beta / Pre-release", "Stable"))
    private val cmbUpdateChannel = rounded(JComboBox(channelModel)).apply {
        preferredSize = Dimension(190.px, preferredSize.height)
        maximumSize = preferredSize
    }
    private val tglUpdateNotifications = SettingsToggle()

    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)

        // Ask while the user is choosing: the macOS prompt appears now rather than at the first
        // finished download, and if notifications were turned off earlier, say so.
        optOnComplete.onChange = {
            // No notification means no sound either; picking another mode leaves it off to turn on.
            if (optOnComplete.selected == DownloadCompleteNotification.NONE) tglPlaySound.isSelected = false
            updateSoundEnabledState()
            if (optOnComplete.selected == DownloadCompleteNotification.NOTIFICATION) {
                MacNotifications.requestPermission {
                    SwingUtilities.invokeLater { if (isShowing) offerMacNotificationSettings(this) }
                }
            }
        }

        add(settingsTitle(I8N.text("SETTINGS_GENERAL")))

        add(
            settingsSection(
                I8N.text("SETTINGS_SEC_BEHAVIOR"),
                *listOfNotNull(
                    settingsRow(I8N.text("SHOW_DWN_PRG"), I8N.text("SHOW_DWN_PRG_SUB"), tglShowDwnPrg),
                    settingsRow(I8N.text("LBL_START_AUTO"), I8N.text("LBL_START_AUTO_SUB"), tglStartAutoDwn),
                    settingsRow(I8N.text("LBL_OVERWRITE_EXISTING"), I8N.text("LBL_OVERWRITE_EXISTING_SUB"), tglOverwrite),
                    if (isMac) settingsRow(I8N.text("MAC_HIDE_DOCK"), I8N.text("MAC_HIDE_DOCK_SUB"), tglHideDock) else null,
                ).toTypedArray()
            )
        )
        add(settingsGap())

        add(
            settingsSection(
                I8N.text("SETTINGS_SEC_ON_COMPLETE"),
                settingsFullRow(I8N.text("LBL_ON_COMPLETE"), I8N.text("LBL_ON_COMPLETE_SUB"), optOnComplete),
                settingsRow(I8N.text("SOUND_PLAY"), I8N.text("SOUND_PLAY_SUB"), tglPlaySound),
                settingsFullRow(I8N.text("SOUND_COMPLETE"), null, completeSound),
                settingsFullRow(I8N.text("SOUND_FAILED"), null, failedSound),
            )
        )
        tglPlaySound.addActionListener { updateSoundEnabledState() }
        optTheme.onChange = {
            ThemeManager.setTheme(optTheme.selected)
            optTheme.updateTheme()
            optListMode.updateTheme()
            accentChooser.updateSelection(ThemeManager.currentAccent)
        }
        add(settingsGap())

        langModel.addAll(languages.map { it.name })
        cmbLang.addActionListener { onLangChanged?.invoke(cmbLang.selectedIndex) }
        cmbUiScale.addActionListener { onUiScaleChanged?.invoke(cmbUiScale.selectedIndex) }
        optListMode.onChange = { onListModeChanged?.invoke(optListMode.selected) }

        add(
            settingsSection(
                I8N.text("SETTINGS_SEC_APPEARANCE"),
                settingsFullRow(I8N.text("MSG_THEME"), I8N.text("MSG_THEME_SUB"), optTheme),
                settingsFullRow(I8N.text("MSG_ACCENT"), I8N.text("MSG_ACCENT_SUB"), accentChooser),
                settingsRow(I8N.text("UI_SIZE"), I8N.text("UI_SIZE_SUB") + "\n" + I8N.text("MSG_RESTART_NEEDED"), cmbUiScale),
                settingsFullRow(I8N.text("LIST_MODE"), I8N.text("LIST_MODE_SUB"), optListMode),
                settingsRow(I8N.text("MSG_LANG1"), I8N.text("MSG_LANG_SUB") + "\n" + I8N.text("MSG_RESTART_NEEDED"), cmbLang),
                settingsRow(
                    I8N.text("LANG_FOLDER"), I8N.text("LANG_FOLDER_SUB"),
                    settingsButton(I8N.text("LANG_FOLDER_OPEN"), ::openTranslationFolder)
                ),
            )
        )
        add(settingsGap())

        add(
            settingsSection(
                I8N.text("SETTINGS_SEC_UPDATES"),
                settingsRow(I8N.text("AUTO_UPDATE_CHECK"), I8N.text("AUTO_UPDATE_CHECK_SUB"), tglAutoUpdate),
                settingsRow(I8N.text("UPDATE_CHANNEL"), I8N.text("UPDATE_CHANNEL_SUB"), cmbUpdateChannel),
                settingsRow(I8N.text("UPDATE_NOTIFICATIONS"), I8N.text("UPDATE_NOTIFICATIONS_SUB"), tglUpdateNotifications),
                settingsRow(
                    I8N.text("CHECK_FOR_UPDATES_NOW"), I8N.text("CHECK_FOR_UPDATES_NOW_SUB"),
                    settingsButton(I8N.text("BTN_CHECK_UPDATES_NOW")) {
                        UpdateDialog.open(this, manualCheck = true)
                    }
                ),
            )
        )

        add(Box.createVerticalGlue())

        ThemeManager.addThemeListener(themeListener)
    }

    fun dispose() {
        ThemeManager.removeThemeListener(themeListener)
    }

    fun load() {
        val config = AppContext.config
        tglShowDwnPrg.isSelected = config.showDownloadProgressWindow
        tglStartAutoDwn.isSelected = config.startDownloadAutomatically
        tglOverwrite.isSelected = config.overwriteExistingFiles
        tglHideDock.isSelected = config.macHideDockWhenNoWindow
        optOnComplete.selected = config.downloadCompleteNotification
        tglPlaySound.isSelected = config.playSound
        completeSound.path = config.completeSoundFile
        failedSound.path = config.failedSoundFile
        updateSoundEnabledState()
        optTheme.selected = config.theme.lowercase().takeIf { themeCodes.contains(it) } ?: "dark"
        accentChooser.updateSelection(ThemeManager.parseHexColor(config.accentColor))
        cmbUiScale.selectedIndex = AppConfig.UI_SCALES.indexOf(config.uiScale).takeIf { it >= 0 } ?: AppConfig.UI_SCALES.indexOf(100)
        optListMode.selected = config.listSelectionMode
        languages.indexOfFirst { it.code == config.lang }.takeIf { it >= 0 }?.let { cmbLang.selectedIndex = it }
        tglAutoUpdate.isSelected = config.autoUpdateCheck
        cmbUpdateChannel.selectedIndex = if (config.updateChannel.equals("stable", ignoreCase = true)) 1 else 0
        tglUpdateNotifications.isSelected = config.updateNotificationsEnabled
    }

    fun save() {
        val config = AppContext.config
        config.showDownloadProgressWindow = tglShowDwnPrg.isSelected
        config.startDownloadAutomatically = tglStartAutoDwn.isSelected
        config.overwriteExistingFiles = tglOverwrite.isSelected
        if (isMac) config.macHideDockWhenNoWindow = tglHideDock.isSelected
        config.downloadCompleteNotification = optOnComplete.selected
        config.playSound = tglPlaySound.isSelected && optOnComplete.selected != DownloadCompleteNotification.NONE
        config.completeSoundFile = completeSound.path
        config.failedSoundFile = failedSound.path
        config.theme = optTheme.selected
        config.accentColor = accentChooser.selectedColor?.let { ThemeManager.colorToHex(it) }
        AppConfig.UI_SCALES.getOrNull(cmbUiScale.selectedIndex)?.let { config.uiScale = it }
        config.listSelectionMode = optListMode.selected
        languages.getOrNull(cmbLang.selectedIndex)?.let { config.lang = it.code }
        config.autoUpdateCheck = tglAutoUpdate.isSelected
        config.updateChannel = if (cmbUpdateChannel.selectedIndex == 1) "stable" else "beta"
        config.updateNotificationsEnabled = tglUpdateNotifications.isSelected
    }

    private fun updateSoundEnabledState() {
        val notifying = optOnComplete.selected != DownloadCompleteNotification.NONE
        tglPlaySound.isEnabled = notifying
        completeSound.setControlsEnabled(notifying && tglPlaySound.isSelected)
        failedSound.setControlsEnabled(notifying && tglPlaySound.isSelected)
    }

    /**
     * The chosen WAV for one [sound]: a read-only path field ("Default sound" when blank), a preview
     * button, Change to pick a `.wav`, and Default to go back to the bundled sound.
     */
    private inner class SoundFileRow(private val sound: SoundPlayer.Sound) : JPanel() {
        private val txtPath = rounded(JTextField()).apply {
            putClientProperty("JTextField.placeholderText", I8N.text("SOUND_DEFAULT"))
            isEditable = false
            columns = 10
        }
        private val btnPreview = settingsIconButton(RemixIcon.PLAY_CIRCLE_LINE, I8N.text("SOUND_PREVIEW")) {
            SoundPlayer.play(sound, path)
        }
        private val btnChange = settingsButton(I8N.text("SETTINGS_FOLDER_CHANGE")) { choose() }
        private val btnReset = settingsButton(I8N.text("SOUND_RESET")) { path = "" }

        var path: String
            get() = txtPath.text
            set(value) {
                txtPath.text = value
                txtPath.toolTipText = value.ifBlank { null }
                btnReset.isEnabled = txtPath.isEnabled && value.isNotBlank()
            }

        init {
            isOpaque = false
            layout = BoxLayout(this, BoxLayout.X_AXIS)
            alignmentX = LEFT_ALIGNMENT
            txtPath.maximumSize = Dimension(Int.MAX_VALUE, txtPath.preferredSize.height)
            add(txtPath)
            add(Box.createRigidArea(scaledSize(6, 0)))
            add(btnPreview)
            add(Box.createRigidArea(scaledSize(6, 0)))
            add(btnChange)
            add(Box.createRigidArea(scaledSize(6, 0)))
            add(btnReset)
        }

        fun setControlsEnabled(enabled: Boolean) {
            listOf(txtPath, btnPreview, btnChange).forEach { it.isEnabled = enabled }
            btnReset.isEnabled = enabled && path.isNotBlank()
        }

        private fun choose() {
            val current = path.takeIf { it.isNotBlank() }?.let { File(it).parentFile }
            val file = chooseFile(this, directoriesOnly = false, current, I8N.text("SOUND_WAV_FILES") to listOf("wav"))
                ?: return
            if (SoundPlayer.isPlayableWav(file)) {
                path = file.absolutePath
            } else {
                MessageBox.show(this, null, String.format(I8N.text("SOUND_NOT_WAV"), file.name), JOptionPane.ERROR_MESSAGE)
            }
        }

        override fun getMaximumSize(): Dimension = Dimension(Int.MAX_VALUE, preferredSize.height)
    }

    /** Translators drop their `<code>.txt` here to preview it (docs/i18n.md); created on first use. */
    private fun openTranslationFolder() {
        val dir = I8N.overrideDir
        dir.mkdirs()
        runCatching { openFolderExternal(null, dir.path) }.onFailure { Logger.error(it) }
    }

    override fun getInsets(): Insets = scaledInsets(18, 24, 24, 24)
}
