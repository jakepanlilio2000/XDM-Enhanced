# Plugin Installation & Management Guide

XDM Enhanced features an extensible Java Plugin Platform (SPI v2) that allows developers and users to add third-party download extractors, checksum tools, and custom protocol handlers.

---

## 1. Official Sample Plugins

The following six sample plugins are provided in the source repository ([`sample-plugins/`](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-plugins)) and release assets:

| Plugin Name | Package Filename | Manifest ID | Capabilities | Description |
|:---|:---|:---|:---|:---|
| **yt-dlp Downloader** | `ytdlp-downloader.xdmplugin` | `ytdlp-downloader` | `DOWNLOAD_PROVIDER`, `URL_RECOGNIZER`, `SETTINGS_PANEL`, `TOOLBAR_ACTION`, `COMMAND`, `TASK_ADAPTER` | Integrates authorized `yt-dlp` media extraction with visible progress and pause/resume. |
| **Checksum Verifier** | `checksum-verifier.xdmplugin` | `checksum-verifier` | `POST_DOWNLOAD_HOOK`, `CONTEXT_MENU`, `SETTINGS_PANEL` | Calculates cryptographic SHA-256 hashes for completed downloads with right-click inspection. |
| **Proxy Profile Provider** | `proxy-provider.xdmplugin` | `sample-proxy-provider` | `NETWORK_PROXY`, `SETTINGS_PANEL` | Demonstrates scoped SOCKS5/HTTP proxy routing with credential redaction and fail-closed policies. |
| **VPN Telemetry Client** | `vpn-status.xdmplugin` | `sample-vpn-status` | `VPN_STATUS`, `SETTINGS_PANEL` | Demonstrates non-privileged VPN status discovery, profiles, and download pause policies. |
| **UI & Alerts Enhancement** | `ui-notification.xdmplugin` | `sample-ui-notification` | `CONTEXT_MENU`, `TOOLBAR`, `STATUS_INDICATOR`, `DETAILS_SECTION`, `SETTINGS_PANEL`, `EVENT_BUS` | Modular UI actions, status pills, details tabs, theme observation, and desktop alerts. |
| **Sample v2 Processor & Widget** | `v2-sample-plugin.xdmplugin` | `v2-sample-processor` | `POST_DOWNLOAD_PROCESSOR`, `DASHBOARD_WIDGET`, `CONTEXT_MENU`, `SETTINGS_PANEL`, `TOOLBAR`, `DETAILS_SECTION`, `STATUS_INDICATOR`, `NETWORK_PROXY`, `VPN_STATUS` | Full reference sample demonstrating `PostDownloadProcessor`, `Registration` handles, and dashboard widgets. |

---

## 2. Installing a Plugin (`.xdmplugin`)

1. Open XDM Enhanced &rarr; **Settings** (⚙️) &rarr; select **Plugins**.
2. Click **Install from File...** (`Alt+I`) &rarr; select your downloaded `.xdmplugin` or `.jar` archive.
3. Review the **Security & Trust Disclosure** dialog:
   - Name, version, author, declared license, source path, and calculated SHA-256 hash.
   - Declared capabilities and external tool touchpoints.
   - In-process execution privilege notice.
4. Click **Trust & Enable** to activate the plugin.

---

## 3. Configuring and Managing Plugins

- **Configure:** Click **Configure** on any active plugin card to modify its settings.
- **View Logs:** Click **View Logs** to inspect registered extension points, classloader status, and sanitized diagnostic records.
- **Export Diagnostics:** Click **Export Diagnostics...** (`Alt+E`) in the header to preview and save a secret-free troubleshooting report.
- **Capabilities Guide:** Click **Capabilities Guide** (`Alt+H`) in the header to view tool, OS, consent, and restart requirements.
- **Enable / Disable / Retry:** Toggle plugin states asynchronously without freezing the user interface.
- **Remove:** Uninstalls third-party plugins with optional data preservation.

---

## 4. Security & Troubleshooting Protections

- **In-Process Boundary:** Manifest permissions alone do not provide JVM sandboxing. Plugins execute with user account privileges.
- **Archive Hardening:** Defends against Zip Slip traversal, symbolic links, native binaries, and zip bombs.
- **Safe Mode Recovery:** Launch `xdm-app --safe-mode` or `xdm-app --no-plugins` (or `java -jar xdm-app-1.3.0.jar --safe-mode`) to quarantine all plugins if a rogue add-on prevents startup.

---

## Related Articles

* User Guide: [`docs/PLUGIN_MANAGER_USER_GUIDE.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_MANAGER_USER_GUIDE.md)
* Security & Trust Model: [`docs/PLUGIN_SECURITY_AND_TRUST_MODEL.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_SECURITY_AND_TRUST_MODEL.md)
* [[Plugin SDK Quick Start|Plugin-SDK-Quick-Start]]: Develop your own plugins using `xdm-plugin-api`.
* [[Provider Task Integration|Provider-Task-Integration]]: Submitting tasks to the central scheduler.
* [[Troubleshooting by Symptom|Troubleshooting-by-Symptom]]: Diagnosing plugin load failures.

