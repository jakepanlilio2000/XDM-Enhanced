# Developer Portal & Architecture Overview

Welcome to the **XDM Enhanced** developer documentation. This portal provides architectural blueprints, API specifications, and compilation guides for contributors and third-party extension developers.

---

## 1. Modular Codebase Architecture

The project is structured as a multi-module Maven project adhering to strict architectural boundaries:

```
XDM-Enhanced/
├── xdm-plugin-api/       # Public Java SPI contracts (Zero internal dependencies)
├── xdm-core/             # Segmented transfer engine, socket pooling, hash utilities
├── xdm-capture/          # Media capture parsing, playlist & subtitle detection
├── xdm-torrent/          # BitTorrent engine wrapper (libtorrent4j)
├── xdm-manager/          # Queue scheduler, bandwidth throttle, category rules
├── xdm-app/              # Swing GUI, FlatLaf skin engine, task adapter bridge
├── xdm-android/          # Android Gradle app (:app, :adblock, :adblock-tools) + libtorrent4j
├── browser-extension/    # Companion browser extensions (Chromium MV3 & Firefox MV2)
├── sample-plugins/       # 6 reference plugin projects demonstrating Plugin API v1/v2 SPIs
├── sample-skins/         # 6 reference .xdmskin theme packages (Schema v2 & v3)
└── packaging/            # NSIS installer, WiX MSI, Linux NFPM, AppCDS classlists
```

### Module Responsibilities

| Submodule | Technology | Primary Responsibility |
|:---|:---:|:---|
| **`xdm-plugin-api`** | Java 8+ | Standalone public API published as `xdm-plugin-api.jar`. Declares `XdmPlugin`, `PluginContext`, `EventTopics`, `PluginEventListener`, and extension SPIs. |
| **`xdm-core`** | Kotlin / Java | High-throughput byte streaming, HTTP/HTTPS client with keep-alive pooling, direct block pre-allocation, and SHA-256 verifiers. |
| **`xdm-capture`** | Kotlin | Browser media capture handling, HLS/DASH manifest parsing, and subtitle filtering. |
| **`xdm-torrent`** | Kotlin | Native BitTorrent and magnet engine built on `libtorrent4j` (DHT, PEX, piece recheck, file priority). |
| **`xdm-manager`** | Kotlin | Download queue manager, category classification rules, retry schedulers, and global rate limiters. |
| **`xdm-app`** | Kotlin / Swing | Desktop user interface, FlatLaf theming, `.xdmskin` archive parser, `PluginDownloadBridge` task adapter, and system tray integration. |
| **`xdm-android`** | Android / Gradle (Kotlin) | Native Android 7.0+ app (`io.github.jakepanlilio2000.xdmenhanced`), compiled `:adblock` engine, WebView browser, `libtorrent4j` Android BitTorrent, and SAF storage. |

---

## 2. Core Extension Points

XDM Enhanced provides two distinct extension mechanisms:

<div class="feature-grid">
  <div class="card-box">
    <h3><AppLink href="/developer/plugins">1. Decoupled Java Plugins (SPI v2)</AppLink></h3>
    <p>Add new download protocols, third-party extractor bridges (e.g. yt-dlp), or checksum verifiers. Compiled against <code>xdm-plugin-api.jar</code> without touching application internals.</p>
  </div>

  <div class="card-box">
    <h3><AppLink href="/developer/skins">2. Declarative Skin Packages (.xdmskin)</AppLink></h3>
    <p>Customize the visual presentation of XDM Enhanced. Package custom window wallpapers, FlatLaf palette overrides, custom PNG/WebP category icons, and Schema v3 window/widget styling into portable ZIP archives.</p>
  </div>
</div>

---

## 3. Technology Stack & Toolchains

- **Compiler & Runtime:** Liberica JDK `25.0.5.1` (Windows/macOS) and JetBrains Runtime `25.0.5.1` (Linux packaging); Java 25 target for desktop application, Java 8 target for plugin API.
- **Languages & Core Libraries:** Kotlin `2.5.0`, kotlinx-serialization `1.13.0`, Conscrypt `2.10.0`, JUnit `5.14.5`.
- **Build System:** Apache Maven `3.9.9+` (`mvn clean package`).
- **UI Framework:** Java Swing with FlatLaf `3.8.1` modern styling and SVG rendering (`flatlaf-extras`).
- **BitTorrent Engine:** `libtorrent4j` `2.1.0-39` wrapping Rasterbar `libtorrent` 2.x native binaries.
- **Packaging:** Nullsoft Scriptable Install System (NSIS `3.10+`), WiX Toolset `7`, and NFPM `2.49.2`.

---

## 4. Next Steps & External References

- [Explore the Plugin API v2 Guide](/developer/plugins)
- [Learn the Skin Customization System](/developer/skins)
- [Build XDM Enhanced from Source](/developer/building)
- [Contributing Guidelines & DCO Workflow](/contribute)
- [Authoritative Source Specifications (`docs/`) ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/docs)
- [Reference Plugins in Repository (`sample-plugins/`) ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-plugins)
- [Reference Skins in Repository (`sample-skins/`) ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-skins)
- [Community Wiki Developer Section ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/wiki#developer-platform-documentation)

