<p align="center">
  <img src="packaging/icons/xdm-logo.svg" width="128" height="128" alt="XDM Enhanced Logo"/>
</p>

# XDM Enhanced

**An independent, open-source download manager focused on speed, reliability, and modular extensibility.**

<p align="center">
  <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases"><img src="https://img.shields.io/github/v/release/jakepanlilio2000/XDM-Enhanced?style=flat-square&color=blue&label=release" alt="Latest Release"/></a>
  <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases"><img src="https://img.shields.io/github/downloads/jakepanlilio2000/XDM-Enhanced/total?style=flat-square&color=blue&label=downloads" alt="GitHub Release Downloads"/></a>
  <img src="https://img.shields.io/badge/platform-Windows%20%7C%20Linux%20%7C%20macOS%20%7C%20Android-blue?style=flat-square" alt="Supported Platforms"/>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/jakepanlilio2000/XDM-Enhanced?style=flat-square&color=blue" alt="License"/></a>
  <img src="https://img.shields.io/badge/status-active%20stable-brightgreen?style=flat-square" alt="Development Status"/>
</p>

> **Quick Links:**  
> [🌐 Official Website](https://jakepanlilio2000.github.io/XDM-Enhanced/) • 
> [📖 Documentation & Guides](https://jakepanlilio2000.github.io/XDM-Enhanced/docs/) • 
> [📚 Community Wiki](https://github.com/jakepanlilio2000/XDM-Enhanced/wiki) • 
> [📦 Latest Stable (v1.4.0)](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.4.0) • 
> [💬 Issue Tracker](https://github.com/jakepanlilio2000/XDM-Enhanced/issues)

---

**XDM Enhanced** is an independently maintained, open-source download manager for **Windows, macOS, Linux, and Android** forked from [Xtreme Download Manager (XDM)](https://github.com/subhra74/xdm). It pairs high-speed multi-connection segmented HTTP/HTTPS downloading (with HTTP Digest auth and live preview while downloading) and streaming media capture with native open-source BitTorrent and magnet support (`libtorrent4j`), an Android app with a built-in ad-blocking browser, modern FlatLaf dynamic theming, custom skin packages, a decoupled Java plugin framework, automated post-download rules, power management, and companion browser extensions.

The original upstream documentation is preserved in [README.UPSTREAM.md](README.UPSTREAM.md).

---

## Features

### 1. Download Management
- **Multi-Connection Dynamic Segmentation:** Splits transfers into concurrent byte streams that assemble directly on disk without secondary copy overhead.
- **Resumable Transfers:** Automatically resumes interrupted downloads caused by network timeouts, connection drops, or computer restarts.
- **Pre-Flight Link Refresh:** Refreshes expired temporary URLs and re-authenticates without losing previously downloaded segments.
- **Bandwidth Control:** Configurable global and per-download transfer rate limits persisted across restarts for HTTP, streaming, and BitTorrent transfers.
- **HTTP Authentication & Preview While Downloading:** Full HTTP Basic and Digest (RFC 7616 SHA-256 / SHA-512-256 / MD5) authentication, plus sequential download mode (`downloadInOrder`) and local loopback media preview while transfers are still in progress.
- **Task Scheduling & Queues:** Sequential and parallel queue management with start and stop timers, weekly recurring re-download (`downloadAgain`), queue reordering controls (`Download Next`, move up/down, move to end), and persistent schedule defaults.

### 2. BitTorrent and Magnet Support
- **Native BitTorrent Engine:** Powered by `libtorrent4j` `2.1.0-39` wrapping native `libtorrent` (Rasterbar) for high-performance BitTorrent 1.2 and 2.0 transfers, including BitTorrent v1/v2 hybrid info-hash support and SHA-256-verified native library extraction.
- **Magnet URI Resolution:** Background metadata retrieval for `magnet:?` links before downloading commences.
- **Hierarchical File Selection:** Interactive pre-download file tree with individual file toggles and priority controls (*Do Not Download*, *Normal*, *High*, *Maximum*).
- **Decentralized Peer Discovery:** Distributed Hash Table (DHT), Peer Exchange (PEX), and Local Service Discovery (LSD), adhering to BEP 27 for private torrents.
- **Peer & Tracker Diagnostics:** Live tracking of connected peers, IP addresses, client software, encryption status, and transfer rates.
- **Seeding Rules & Verification:** Ratio-based seeding thresholds, elapsed time limits, and automated piece rechecking for existing file data.

### 3. Browser Integration & Media Grabbing
- **Companion Browser Extensions:** Modern extensions for Chromium-based browsers (Manifest V3, `3.7.0`) and Mozilla Firefox (Manifest V2, `1.3.0`), including page `<track>` subtitle label and text capture.
- **Floating Video Downloader:** Lightweight, non-intrusive floating button anchored directly to detected HTML5 `<video>` players with Shadow DOM style isolation.
- **Format & Quality Selection:** Inspects detected container formats (MP4, WebM) and resolutions (from 4K down to 480p), with audio track badges (Muxed vs. Video Only) and estimated size notation.
- **Adaptive Stream Grabber:** Intercepts HLS (`.m3u8`) and MPEG-DASH (`.mpd`) streams, assembling fragmented media segments directly into standard containers without external dependencies.
- **DRM Advisory Detection:** Early Encrypted Media Extensions (EME) detection that informs users when a stream is protected by DRM, avoiding invalid capture attempts.
- **Bulk Link Grabber:** Filter and extract page links by category, file extension, or tokenized keyword queries with regex support.
- **Per-Site Exclusions:** One-click domain blocking to pause download interception on sensitive websites.

### 4. Appearance and Customization
- **Built-in & Custom Skins:** Seamlessly switch between the modern **XDM Enhanced** theme, an authentic **1:1 Original XDM** (`subhra74/xdm`) classic preset, or install community-created `.xdmskin` packages (including 6 sample skins under `sample-skins/`).
- **Declarative Skin Architecture (Schema v3):** Customize window titlebars, compact WindowShade collapse, beveled/riveted outer frames, control icons, progress meters, wallpapers, toolbar/category icons, fonts, border radii, and accent colors.
- **Dual Presentation Modes:** Toggle between a high-density **Table View** with sortable columns (Name, Size, Status, Progress, Speed, ETA) and an informational **Classic Cards** view.
- **Segment Progress Visualization:** Multi-segment colored visualization bar depicting downloaded, active, and pending chunks alongside a collapsible connection table.
- **Dynamic Theming (FlatLaf):** Instant switching between Light, Dark, and System modes with customizable accent color palettes.
- **Localization:** 32 complete language translations with live UI switching without restarting.

### 5. Plugin Architecture & Developer SDK
- **Decoupled Plugin SPI:** Extensible Java architecture (`xdm-plugin-api`) enabling third-party developers to extend XDM without modifying core source code.
- **Supported Plugin Categories:** Download Providers (custom protocols/engines), Post-Download File Processors (chained verification/transcoding), Network Proxy Providers (scoped SOCKS/HTTP resolution), VPN Telemetry (client status & pause policy), UI Contributors (context menus, toolbar buttons, settings panels, dashboard widgets, status bar indicators), and Event Bus Automation.
- **Security Notice & Quarantine:** In-process JVM plugins execute with OS user account privileges. All newly discovered plugins default to `UNTRUSTED` quarantine until explicitly reviewed and approved by the user.
- **Easy Installation:** Install extension packages (`.xdmplugin` or `.jar`) via **Settings > Plugins > Install from File...** (`Alt+I`) or drop unpacked plugins into the `plugins/` directory.
- **Documentation & Developer Guides:**
  - [Plugin Manager User Guide](docs/PLUGIN_MANAGER_USER_GUIDE.md) — How to install, configure, troubleshoot, and export secret-free diagnostics.
  - [Plugin Developer Guide (SDK v2)](docs/PLUGIN_DEVELOPMENT.md) — Quick start, manifest schema, SPI implementations, and packaging.
  - [Plugin API Reference Specification](docs/PLUGIN_API_REFERENCE.md) — Verified signatures, models, and interfaces for API v2.
  - [Plugin v1 to v2 Migration Guide](docs/PLUGIN_V1_TO_V2_MIGRATION_GUIDE.md) — Roadmap and instructions for updating legacy v1 plugins.
  - [Plugin Security & Trust Model](docs/PLUGIN_SECURITY_AND_TRUST_MODEL.md) — Honest privilege boundaries and archive hardening defenses.
- **Compilable Sample Projects:** Standalone samples built outside the main application module in [`sample-plugins/`](sample-plugins/):
  - [`sample-plugins/checksum-verifier-plugin`](sample-plugins/checksum-verifier-plugin/): Automated cryptographic SHA-256 post-download verification and context-menu inspection.
  - [`sample-plugins/ytdlp-downloader-plugin`](sample-plugins/ytdlp-downloader-plugin/): Download provider with visible tasks and CLI integration.
  - [`sample-plugins/proxy-provider-sample`](sample-plugins/proxy-provider-sample/): Scoped SOCKS5/HTTP proxy profile resolution.
  - [`sample-plugins/vpn-status-sample`](sample-plugins/vpn-status-sample/): Non-privileged VPN client status and profile discovery.
  - [`sample-plugins/ui-notification-sample`](sample-plugins/ui-notification-sample/): Context menus, toolbar buttons, status pills, details tabs, and notifications.
  - [`sample-plugins/v2-sample-plugin`](sample-plugins/v2-sample-plugin/): Complete SDK v2 sample demonstrating `PostDownloadProcessor`, `Registration` handles, dashboard widgets, and event topics.

### 6. Utilities and Automation
- **Post-Download Action Rules:** Automated execution of user-defined commands upon transfer completion based on file extension matching, supporting secure variable substitution (`%file%`, `%file_directory%`, etc.).
- **Completion Power Actions:** Automatic system sleep, shutdown, or hibernation when all downloads finish, protected by an abortable 30-second countdown timer.
- **In-App GitHub Updater:** Automated release checks against the GitHub repository with release notes preview, asset resolution, and SHA-256 package checksum verification.
- **Drag-and-Drop Export:** Drag completed transfers directly from the application window into file explorers or external applications.
- **Network Optimizer:** Quick connection presets automatically tuning socket buffers, connection limits, and timeout parameters.

### 7. Android App (`xdm-android/`)
- **Full Mobile Client (`io.github.jakepanlilio2000.xdmenhanced`):** Native Android app (`Android 7.0+` / API 24–36) sharing the `xdm-core`, `xdm-capture`, and `xdm-manager` Kotlin engine with desktop XDM Enhanced.
- **Built-in Ad-Blocking Browser:** Privacy-focused WebView browser powered by the compiled `:adblock` filter engine (EasyList, EasyPrivacy, uBlock filters, custom filter lists, private tabs, per-site toggles) with automatic video, HLS/DASH, and subtitle detection.
- **Open-Source Android BitTorrent (`libtorrent4j 2.1.0-39`):** Pure GPL-3.0 BitTorrent & magnet support bundled across all four Android ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).
- **Fork Enhancements:** Interactive HTTP Basic/Digest/NTLM login sheet, on-device SHA-256/MD5 checksum verification, per-download speed limits (SQLite v4), queue reordering with `Waiting (#N)` badges, SAF folder storage, and manual GitHub Releases update checker.

---

## Screenshots

All screenshots below are **actual runtime captures** from **XDM Enhanced v1.4.0** on Desktop and Android.

### Desktop Application (Windows, macOS & Linux)

| Main Window — Dark Theme (Table View) | Main Window — Light Theme (Table View) |
| :---: | :---: |
| ![Main Window Dark](screenshots/main-window-dark.png) | ![Main Window Light](screenshots/main-window-light.png) |

| Classic Cards View (Dark Theme) | Segmented Download Progress (8 Connections) |
| :---: | :---: |
| ![Classic Cards](screenshots/classic-cards.png) | ![Download Progress](screenshots/download-progress-dark.png) |

| BitTorrent & Magnet File Selection (`libtorrent4j`) | Modular Plugin Platform Manager (SDK v2) |
| :---: | :---: |
| ![Add Torrent Dialog](screenshots/add-torrent-dialog.png) | ![Plugin Manager](screenshots/plugin-manager.png) |

| Appearance & Custom Skin Manager | Custom Skin Showcase (Cyber Neon) |
| :---: | :---: |
| ![Skin Manager](screenshots/skin-manager.png) | ![Custom Skin](screenshots/custom-skin-preview.png) |

| Post-Download Automation Rule Editor | Browser Integration & Diagnostics |
| :---: | :---: |
| ![Post-Download Rule Dialog](screenshots/post-download-rule-dialog.png) | ![Browser Integration Settings](screenshots/browser-integration-settings.png) |

### Android Application (Android 7.0+)

| Downloads Queue (Dark) | Downloads Queue (Light) | Built-in Browser (Dark) | Finished Files |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/android/android-downloads-dark.png" width="210" alt="Android Downloads Dark"/> | <img src="screenshots/android/android-downloads-light.png" width="210" alt="Android Downloads Light"/> | <img src="screenshots/android/android-browser-dark.png" width="210" alt="Android Built-in Browser"/> | <img src="screenshots/android/android-files-dark.png" width="210" alt="Android Finished Files"/> |

| Progress & Per-Item Speed Limit | BitTorrent File Tree (`libtorrent4j`) | On-Device SHA-256 / MD5 Verifier | Ad-Blocker Filter Lists |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/android/android-progress-sheet.png" width="210" alt="Android Progress & Speed Limit"/> | <img src="screenshots/android/android-torrent-dialog.png" width="210" alt="Android BitTorrent File Tree"/> | <img src="screenshots/android/android-checksum-sheet.png" width="210" alt="Android Checksum Verifier"/> | <img src="screenshots/android/android-adblock-lists.png" width="210" alt="Android Ad-Blocker Filter Lists"/> |

> 🖼️ **Want to see every view, dialog, Schema v3 skin, extension popup, and Android screen?** Explore all **50 zoomable runtime captures** in the interactive [Official Screenshot Gallery](https://jakepanlilio2000.github.io/XDM-Enhanced/screenshots).

---

## Installation

Pre-compiled packages and release assets are available on the [GitHub Releases page](https://github.com/jakepanlilio2000/XDM-Enhanced/releases).

### Available Packages

| Package | Target Platform | Description |
| :--- | :---: | :--- |
| **Windows Installer** (`.exe`) | Windows x64 | Full NSIS installer with bundled Liberica JDK `25.0.5.1`, AppCDS startup acceleration, Start Menu shortcuts, and uninstaller. |
| **Windows MSI Installer** (`.msi`) | Windows x64 & ARM64 | WiX 7 MSI installer with bundled Liberica JDK `25.0.5.1` for enterprise and ARM64 deployments. |
| **Windows Portable** (`.zip`) | Windows x64 | Standalone application folder with self-contained trimmed runtime; requires no installation. |
| **macOS Disk Image** (`.dmg`) | macOS Apple Silicon (`arm64`) & Intel (`x64`) | Native `.dmg` app bundle with bundled Liberica JDK `25.0.5.1`. |
| **Linux Native Packages** (`.deb`, `.rpm`, `.pkg.tar.zst`, `.tar.gz`) | Linux x64 & ARM64 | Native installers and portable tarball with bundled JetBrains Runtime `25.0.5.1` and Wayland toolkit support. |
| **Android APK** (`.apk`) | Android 7.0+ (`arm64`, `armv7`, `x86`, `x86_64`) | Universal Android client (`io.github.jakepanlilio2000.xdmenhanced`) with built-in ad-blocking browser, HLS/DASH capture, and open-source `libtorrent4j` BitTorrent. |
| **Universal Java JAR** (`.jar`) | Any 64-bit OS | Platform-independent fat JAR requiring a local 64-bit Java Runtime Environment 25+. |
| **Chromium Extension** (`.zip`) | Chromium (MV3 `3.7.0`) | Companion extension for Google Chrome, Microsoft Edge, Brave, Opera, and Vivaldi. |
| **Firefox Extension** (`.xpi` / `.zip`) | Firefox (MV2 `1.3.0`, unsigned) | Companion extension for Mozilla Firefox, Floorp, and LibreWolf. |

### Windows Installation
1. Download `XDM-Enhanced-Setup-v<version>-win-x64.exe` (or `xdm-<version>-x64.msi` / `xdm-<version>-arm64.msi`) from [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases).
2. Run the installer and choose your preferred installation scope (per-user or machine-wide).
3. Select optional desktop shortcuts and file associations (`.torrent`, `magnet:`).
4. Launch **XDM Enhanced** from the Start Menu or desktop shortcut.

### macOS Installation
1. Download `xdm-app-<version>-arm64.dmg` (Apple Silicon) or `xdm-app-<version>-x64.dmg` (Intel) from [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases).
2. Open the `.dmg` disk image and drag **XDM Enhanced** into your **Applications** folder.
3. Launch **XDM Enhanced** from Spotlight or Launchpad.

### Linux Installation
1. Download the package for your distribution and architecture from [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases):
   - Debian / Ubuntu: `sudo dpkg -i xdm-app_<version>_amd64.deb` (or `arm64.deb`)
   - Fedora / RHEL: `sudo rpm -i xdm-app-<version>-1.x86_64.rpm` (or `aarch64.rpm`)
   - Arch / Manjaro: `sudo pacman -U xdm-app-<version>-1-x86_64.pkg.tar.zst` (or `aarch64.pkg.tar.zst`)
   - Portable tarball: `tar -xzf xdm-app-<version>-linux-x64.tar.gz && ./xdm-app/xdm-app`

### Android Installation
1. Download `XDM-Enhanced-v<version>-android.apk` from [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases).
2. Open the `.apk` on your Android 7.0+ device and allow **Install unknown apps** if prompted.
3. Launch **XDM Enhanced** and grant notification permissions (Android 13+) for background download progress.

### Browser Extension Setup
- **Chromium Browsers:** Extract `XDM-Enhanced-Extension-Chromium-v<version>.zip`, navigate to `chrome://extensions`, enable **Developer mode**, and select **Load unpacked**.
- **Firefox Browsers:** Navigate to `about:debugging#/runtime/this-firefox`, click **Load Temporary Add-on…**, and select the downloaded archive. For persistent installation, use Firefox Developer Edition with `xpinstall.signatures.required = false`.
- **Troubleshooting & Connection Self-Diagnostics:** If the extension indicates disconnected or cannot reach the desktop application, refer to the [Browser Connection Troubleshooting & Self-Diagnostics Guide](docs/BROWSER_CONNECTION_TROUBLESHOOTING.md).

### System Requirements
- **Operating System:** Windows 10 (Build 17134+) or Windows 11 (64-bit); Linux x64 with GLIBC 2.27+; macOS 11+.
- **Processor:** 64-bit dual-core CPU or faster.
- **Memory:** 512 MB available RAM (1 GB recommended for large concurrent downloads).
- **Disk Space:** 150 MB free disk space for application and bundled runtime.

---

## Building from Source

### Prerequisites
- **Java Development Kit:** 64-bit [JDK 25](https://bell-sw.com/pages/downloads/#jdk-25) — BellSoft Liberica JDK `25.0.5.1` (Windows/macOS) or JetBrains Runtime `25.0.5.1` (Linux packaging), pinned in [`packaging/jdk.properties`](packaging/jdk.properties) and configured in `~/.m2/toolchains.xml` (copy from [`packaging/toolchains.sample.xml`](packaging/toolchains.sample.xml) and adjust `<jdkHome>`).
- **Build Tool:** [Apache Maven 3.9.9+](https://maven.apache.org/).
- **Git:** Git 2.30 or higher.
- **Native Packaging (Optional):** [NSIS 3.10+](https://nsis.sourceforge.io/) (Windows `.exe`), WiX Toolset `7` (Windows `.msi`), and Docker + NFPM `2.49.2` (Linux `.deb`/`.rpm`/`.pkg.tar.zst`/`.tar.gz`).

### Build Commands

1. **Clone the repository:**
   ```bash
   git clone https://github.com/jakepanlilio2000/XDM-Enhanced.git
   cd XDM-Enhanced
   ```

2. **Compile all modules and package the universal JAR:**
   ```bash
   mvn clean package -DskipTests
   ```
   The compiled universal fat JAR is output to: `xdm-app/target/xdm-app.jar`.

3. **Run the full automated test suite:**
   ```bash
   mvn test -DskipTests=false
   ```

4. **Package the Windows Standalone Bundle & NSIS Installer:**
   ```powershell
   powershell -ExecutionPolicy Bypass -File packaging\build-bundle.ps1 -Type nsis -Arch x64 -SkipBuild
   ```

5. **Package Browser Extensions:**
   ```powershell
   powershell -ExecutionPolicy Bypass -File browser-extension\package-extensions.ps1
   ```

6. **Build & Test Android App (requires JDK 25 and Android SDK `platforms;android-37.0` / `build-tools;37.0.0`):**
   ```bash
   cd xdm-android
   ./gradlew :adblock:test :app:testDebugUnitTest :app:assembleRelease
   ```

---

## Customization and Development

XDM Enhanced provides public extension points allowing developers to build custom visual skins and functional plugins without modifying core application sources.

### Custom Skins (`.xdmskin`)
Skins are packaged as standard ZIP archives containing a declarative `skin.json` manifest and localized graphic assets. Supported customizations include custom titlebars and window chrome, compact WindowShade mode, beveled frames, custom progress meters, wallpapers, toolbar/category icons, fonts, and geometry.
- Complete documentation: [Skin Development Guide](docs/SKIN_DEVELOPMENT.md)
- Showcase sample packages: [`sample-skins/`](sample-skins/) (`anime-sakura`, `modern-aurora`, `steampunk-brass`, `retro-hifi`, `synthwave-outrun`, `cyber-neon`)

### Plugin Developer SDK (`xdm-plugin-api`)
The public plugin API allows developers to build composable extensions across download protocols, file processors, network proxies, VPN telemetry, and UI actions.
- Complete documentation: [Plugin Development Guide](docs/PLUGIN_DEVELOPMENT.md)
- Architecture specification: [Plugin SDK v2 Technical Design](docs/PLUGIN_SDK_V2_DESIGN.md)
- Reference implementations:
  - Checksum Verifier Plugin: [`sample-plugins/checksum-verifier.xdmplugin`](sample-plugins/checksum-verifier.xdmplugin)
  - Optional yt-dlp Integration: [`sample-plugins/ytdlp-downloader.xdmplugin`](sample-plugins/ytdlp-downloader.xdmplugin)
  - Proxy Profile Provider: [`sample-plugins/proxy-provider.xdmplugin`](sample-plugins/proxy-provider.xdmplugin)
  - VPN Status & Telemetry: [`sample-plugins/vpn-status.xdmplugin`](sample-plugins/vpn-status.xdmplugin)
  - UI & Notifications Sample: [`sample-plugins/ui-notification.xdmplugin`](sample-plugins/ui-notification.xdmplugin)
  - Sample SDK v2 Processor & Widget: [`sample-plugins/v2-sample-plugin.xdmplugin`](sample-plugins/v2-sample-plugin.xdmplugin)

---

## Potential Future Improvements

The following items represent ideas under consideration for future exploration:

1. **Expanded Plugin Extension Points:** Additional hooks for network interceptors, custom protocol handlers, and diagnostic loggers.
2. **Community Repository Discovery:** Optional in-app browsing and installation of verified community skins and plugins.
3. **Advanced Queue Profiles:** Configurable multi-queue scheduling profiles with distinct bandwidth and time rules.
4. **Enhanced Stream Diagnostics:** Additional stream codec inspections, audio stream format selectors, and download speed analytics.
5. **Accessibility Enhancements:** Improved high-contrast palette configurations and keyboard navigation workflows.
6. **Cross-Platform Packaging:** Expanded desktop integration packages for modern Linux desktop environments and macOS.

> *Note: These are ideas under consideration, not committed features or guaranteed future releases. Priorities may change based on development time, feasibility, and community feedback.*

---

## Contributing

Contributions are welcome! Whether filing bug reports, suggesting features, writing code, or expanding translations:
- Review [CONTRIBUTING.md](CONTRIBUTING.md) for branch strategy, coding guidelines, automated test execution, and DCO sign-off requirements.
- Submit bug reports and feature requests on the [GitHub Issue Tracker](https://github.com/jakepanlilio2000/XDM-Enhanced/issues).
- Check the [Developer Platform](https://jakepanlilio2000.github.io/XDM-Enhanced/developer/) or source specifications in [`docs/`](docs/README.md) to explore the Plugin SPI and Skin architecture.

---

## Acknowledgments

XDM Enhanced is built upon the foundation of the original **Xtreme Download Manager (XDM)** project. We gratefully acknowledge:

- **Subhra Das Gupta ([subhra74](https://github.com/subhra74))** — Creator of the original Xtreme Download Manager, multi-connection segmented download engine, and media interception architecture. Original repository: [https://github.com/subhra74/xdm](https://github.com/subhra74/xdm).
- **Alden Torres & the FrostWire Team** — Authors and maintainers of `libtorrent4j`.
- **Arvid Norberg** — Author and maintainer of native `libtorrent` (Rasterbar).
- **FormDev Software GmbH** — Creators of the `FlatLaf` Swing look-and-feel library.
- **The Open-Source Community** — Contributors, translators, and upstream users whose feedback and testing continue to guide ongoing improvements.

XDM Enhanced is an independently maintained open-source fork and is not officially affiliated with or endorsed by the original upstream project maintainers. Upstream documentation is preserved in [README.UPSTREAM.md](README.UPSTREAM.md).

---

## License

XDM Enhanced is free, open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)**.

```
Copyright (C) 2013-2026 Subhra Das Gupta and upstream contributors
Copyright (C) 2026 XDM Enhanced Contributors

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program. If not, see <https://www.gnu.org/licenses/>.
```

### Third-Party Software Notices
- **libtorrent4j:** MIT License (Copyright © Alden Torres)
- **libtorrent (Rasterbar):** BSD 3-Clause License (Copyright © Arvid Norberg)
- **FlatLaf:** Apache License 2.0 (Copyright © FormDev Software GmbH)
- **Conscrypt:** Apache License 2.0 (Copyright © The Android Open Source Project)
- **KotlinX Serialization:** Apache License 2.0 (Copyright © JetBrains s.r.o.)
