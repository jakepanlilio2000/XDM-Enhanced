package xdm.app.ui.screens.settings

import xdm.app.AppConfig
import xdm.app.AppContext
import xdm.app.I8N
import xdm.app.ui.components.MessageBox
import xdm.app.utils.RemixIcon
import xdm.app.utils.px
import xdm.app.utils.scaledInsets
import xdm.app.utils.scaledSize
import xdm.core.CoreConfig
import java.awt.Dimension
import java.awt.Font
import java.awt.Insets
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.JPasswordField
import javax.swing.JSpinner
import javax.swing.JTextField
import javax.swing.SpinnerNumberModel

/** How XDM reaches the network: proxy, timeouts and certificate handling. */
class NetworkConfigPanel : SettingsPanel() {
    private enum class ProxyMode { NONE, HTTP, SOCKS }

    private val optProxy = SettingsOptionGroup(
        listOf(
            SettingsOption(ProxyMode.NONE, I8N.text("MSG_NO_PROXY"), RemixIcon.CLOSE_CIRCLE_LINE),
            SettingsOption(ProxyMode.HTTP, I8N.text("MSG_HTTP_PROXY"), RemixIcon.GLOBAL_LINE),
            SettingsOption(ProxyMode.SOCKS, I8N.text("MSG_SOCKS_PROXY"), RemixIcon.SERVER_LINE),
        )
    )
    private val txtProxyHost = rounded(JTextField()).apply { columns = 10 }
    private val spProxyPort = rounded(JSpinner(SpinnerNumberModel(8080, 1, 65535, 1))).apply {
        preferredSize = Dimension(110.px, preferredSize.height)
        maximumSize = preferredSize
    }
    private val txtProxyUser = rounded(JTextField()).apply { columns = 10 }
    private val txtProxyPass = rounded(JPasswordField()).apply { columns = 10 }
    private val proxyFields: JComponent

    private val spReadTimeout = rounded(
        JSpinner(
            SpinnerNumberModel(
                CoreConfig.DEFAULT_READ_TIMEOUT_SECONDS,
                AppConfig.MIN_READ_TIMEOUT_SECONDS,
                AppConfig.MAX_READ_TIMEOUT_SECONDS,
                5
            )
        )
    ).apply {
        preferredSize = Dimension(110.px, preferredSize.height)
        maximumSize = preferredSize
    }
    private val tglIgnoreCertErrors = SettingsToggle()
    private val pluginProfilesBox = Box.createVerticalBox().apply {
        alignmentX = LEFT_ALIGNMENT
    }
    private val tglVpnPrerequisite = SettingsToggle()
    private val tglVpnAutoResume = SettingsToggle()
    private val vpnStatusBox = Box.createVerticalBox().apply {
        alignmentX = LEFT_ALIGNMENT
    }

    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)

        add(settingsTitle(I8N.text("SETTINGS_NETWORK")))

        proxyFields = Box.createVerticalBox().apply {
            alignmentX = LEFT_ALIGNMENT
            // The gap lives inside the collapsible box so hiding it leaves no dead space.
            add(Box.createRigidArea(scaledSize(0, 16)))
            add(labelledField(I8N.text("MSG_PROXY_HOST"), txtProxyHost))
            add(Box.createRigidArea(scaledSize(0, 12)))
            add(settingsLeftAligned(fieldWithCaption(I8N.text("MSG_PROXY_PORT"), spProxyPort)))
            add(Box.createRigidArea(scaledSize(0, 12)))
            add(labelledField(I8N.text("MSG_PROXY_USER"), txtProxyUser))
            add(Box.createRigidArea(scaledSize(0, 12)))
            add(labelledField(I8N.text("MSG_PROXY_PASS"), txtProxyPass))
        }

        add(
            settingsSection(
                I8N.text("SETTINGS_SEC_PROXY"),
                // Tiles and fields share one row: when the fields are hidden the row shrinks,
                // rather than leaving a hairline and an empty band behind.
                settingsFullRow(
                    null, I8N.text("SETTINGS_SEC_PROXY_SUB"),
                    Box.createVerticalBox().apply {
                        alignmentX = LEFT_ALIGNMENT
                        add(optProxy)
                        add(proxyFields)
                    }
                ),
            )
        )
        add(settingsGap())

        add(
            settingsSection(
                I8N.text("SETTINGS_SEC_ADV_NETWORK"),
                settingsRow(
                    I8N.text("MSG_READ_TIMEOUT"),
                    I8N.text("MSG_READ_TIMEOUT_HINT"),
                    Box.createHorizontalBox().apply {
                        add(spReadTimeout)
                        add(Box.createRigidArea(scaledSize(8, 0)))
                        add(JLabel(I8N.text("MSG_SECONDS")).apply { foreground = settingsMutedColor() })
                    }
                ),
            )
        )
        add(settingsGap())

        add(
            settingsSection(
                I8N.text("SETTINGS_SEC_SECURITY"),
                settingsRow(
                    I8N.text("MSG_IGNORE_CERT_ERRORS"),
                    I8N.text("MSG_IGNORE_CERT_ERRORS_HINT"),
                    tglIgnoreCertErrors
                ),
            )
        )
        add(settingsGap())

        add(
            settingsSection(
                "Plugin Proxy Profiles & Routing",
                settingsFullRow(
                    "Dynamic Proxy Routing",
                    "Plugin network routing is strictly scoped to supported application downloads (HTTP, Media, BitTorrent, Plugin tasks). XDM does not alter OS-wide network or proxy settings.",
                    pluginProfilesBox
                )
            )
        )
        add(settingsGap())

        add(
            settingsSection(
                "VPN Client Status & Download Policy",
                settingsRow(
                    "Require VPN for Downloads",
                    "Automatically pause downloads if the external VPN client disconnects.",
                    tglVpnPrerequisite
                ),
                settingsRow(
                    "Auto-Resume on Reconnect",
                    "Resume paused downloads when the VPN reconnects. When disabled, downloads require manual resumption.",
                    tglVpnAutoResume
                ),
                settingsFullRow(
                    "External VPN Status & Profiles",
                    "VPN prerequisite monitoring pauses downloads when external VPN connectivity is lost. XDM monitors status reported by external clients and does not route traffic or manage OS network interfaces.",
                    vpnStatusBox
                )
            )
        )

        add(Box.createVerticalGlue())

        optProxy.onChange = { updateProxySettings() }
        tglIgnoreCertErrors.addActionListener { confirmIgnoreCertErrors() }
    }

    /** A caption above a full-width field. */
    private fun labelledField(caption: String, field: JComponent): JComponent =
        Box.createVerticalBox().apply {
            alignmentX = LEFT_ALIGNMENT
            add(settingsLeftAligned(settingsHint(caption)))
            add(Box.createRigidArea(scaledSize(0, 5)))
            field.maximumSize = Dimension(Int.MAX_VALUE, field.preferredSize.height)
            field.alignmentX = LEFT_ALIGNMENT
            add(field)
        }

    /** A caption above a fixed-width field, so a port box does not stretch across the card. */
    private fun fieldWithCaption(caption: String, field: JComponent): JComponent =
        Box.createVerticalBox().apply {
            alignmentX = LEFT_ALIGNMENT
            add(settingsLeftAligned(settingsHint(caption)))
            add(Box.createRigidArea(scaledSize(0, 5)))
            field.alignmentX = LEFT_ALIGNMENT
            add(field)
        }

    private fun updateProxySettings() {
        proxyFields.isVisible = optProxy.selected != ProxyMode.NONE
        revalidate()
        repaint()
    }

    /** Turning certificate checks off is risky, so ask before switching it on. */
    private fun confirmIgnoreCertErrors() {
        if (!tglIgnoreCertErrors.isSelected) return
        val choice = MessageBox.confirm(
            this,
            I8N.text("MSG_IGNORE_CERT_ERRORS"),
            I8N.text("MSG_IGNORE_CERT_ERRORS_CONFIRM")
        )
        if (!choice) {
            tglIgnoreCertErrors.isSelected = false
        }
    }

    fun load() {
        val config = AppContext.config
        optProxy.selected = when {
            config.useProxy && config.socksProxy -> ProxyMode.SOCKS
            config.useProxy -> ProxyMode.HTTP
            else -> ProxyMode.NONE
        }
        updateProxySettings()
        txtProxyHost.text = config.proxyHost
        spProxyPort.value = config.proxyPort
        txtProxyUser.text = config.proxyUser
        txtProxyPass.text = config.proxyPass
        spReadTimeout.value = config.readTimeoutSeconds
        tglIgnoreCertErrors.isSelected = config.ignoreCertErrors
        refreshPluginProfiles()
        tglVpnPrerequisite.isSelected = config.vpnPrerequisiteEnabled
        tglVpnAutoResume.isSelected = config.vpnAutoResumeOnReconnect
        refreshVpnStatus()
    }

    private fun refreshPluginProfiles() {
        pluginProfilesBox.removeAll()
        val providers = xdm.app.plugins.PluginManager.getActiveProxyProviders()
        if (providers.isEmpty()) {
            val emptyLabel = JLabel("No plugin proxy profiles are currently active.").apply {
                foreground = settingsMutedColor()
                alignmentX = LEFT_ALIGNMENT
            }
            pluginProfilesBox.add(emptyLabel)
        } else {
            for ((plugin, provider) in providers) {
                val rowBox = Box.createHorizontalBox().apply {
                    alignmentX = LEFT_ALIGNMENT
                    maximumSize = Dimension(Int.MAX_VALUE, 40.px)
                }
                val infoBox = Box.createVerticalBox().apply {
                    alignmentX = LEFT_ALIGNMENT
                }
                val title = JLabel("${provider.displayName} [${plugin.manifest.name}]").apply {
                    font = font.deriveFont(Font.BOLD)
                }
                val enginesStr = provider.applicableEngines.joinToString(", ") { it.displayName }
                val desc = JLabel("Engines: $enginesStr | Priority: ${provider.priority}").apply {
                    foreground = settingsMutedColor()
                }
                infoBox.add(title)
                infoBox.add(desc)

                val toggle = SettingsToggle().apply {
                    isSelected = xdm.app.plugins.PluginManager.isProxyProviderApproved(plugin.manifest.id, provider.providerId)
                    addActionListener {
                        xdm.app.plugins.PluginManager.setProxyProviderApproved(plugin.manifest.id, provider.providerId, isSelected)
                    }
                }

                rowBox.add(infoBox)
                rowBox.add(Box.createHorizontalGlue())
                rowBox.add(toggle)

                pluginProfilesBox.add(rowBox)
                pluginProfilesBox.add(Box.createRigidArea(scaledSize(0, 8)))
            }
        }
        pluginProfilesBox.revalidate()
        pluginProfilesBox.repaint()
    }

    private fun refreshVpnStatus() {
        vpnStatusBox.removeAll()
        val providerPair = xdm.app.plugins.VpnPolicyManager.getActiveProvider()
        if (providerPair == null) {
            vpnStatusBox.add(JLabel("No external VPN status provider is currently active.").apply {
                foreground = settingsMutedColor()
                alignmentX = LEFT_ALIGNMENT
            })
        } else {
            val (plugin, provider) = providerPair
            val status = provider.currentStatus
            val title = JLabel("${provider.displayName} [${plugin.manifest.name}]").apply {
                font = font.deriveFont(Font.BOLD)
                alignmentX = LEFT_ALIGNMENT
            }
            val stateText = "Status: ${status.state} | Interface: ${status.interfaceName ?: "none"} | Location: ${status.serverLocation ?: "unknown"}"
            val subtitle = JLabel(stateText).apply {
                foreground = settingsMutedColor()
                alignmentX = LEFT_ALIGNMENT
            }
            vpnStatusBox.add(title)
            vpnStatusBox.add(Box.createRigidArea(scaledSize(0, 4)))
            vpnStatusBox.add(subtitle)

            val profiles = provider.availableProfiles
            if (profiles.isNotEmpty()) {
                vpnStatusBox.add(Box.createRigidArea(scaledSize(0, 6)))
                val profilesLabel = JLabel("Profiles: " + profiles.joinToString(", ") { it.displayName }).apply {
                    foreground = settingsMutedColor()
                    alignmentX = LEFT_ALIGNMENT
                }
                vpnStatusBox.add(profilesLabel)
            }
        }
        vpnStatusBox.revalidate()
        vpnStatusBox.repaint()
    }

    fun save() {
        val config = AppContext.config
        val hasHost = txtProxyHost.text.isNotBlank()
        config.useProxy = optProxy.selected != ProxyMode.NONE && hasHost
        config.socksProxy = optProxy.selected == ProxyMode.SOCKS && hasHost
        config.proxyHost = txtProxyHost.text
        config.proxyPort = spProxyPort.value as Int
        config.proxyUser = txtProxyUser.text
        config.proxyPass = String(txtProxyPass.password)
        config.readTimeoutSeconds = spReadTimeout.value as Int
        config.ignoreCertErrors = tglIgnoreCertErrors.isSelected
        config.vpnPrerequisiteEnabled = tglVpnPrerequisite.isSelected
        config.vpnAutoResumeOnReconnect = tglVpnAutoResume.isSelected
        xdm.app.plugins.VpnPolicyManager.onVpnStateChanged(xdm.app.plugins.VpnPolicyManager.getCurrentStatus())
    }

    override fun getInsets(): Insets = scaledInsets(18, 24, 24, 24)
}
