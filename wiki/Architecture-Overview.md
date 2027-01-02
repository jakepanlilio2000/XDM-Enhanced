# Architecture Overview

This document describes the high-level architecture, module boundaries, and concurrency model of **XDM Enhanced**.

---

## 1. Modular Subsystem Layout

The codebase is organized into six Maven submodules declared in the root `pom.xml`:

```
[ xdm-plugin-api ]  ◄── (Public Java 8 SPI v2, no internal deps)
        ▲
        │ Implements & enforces via PluginFilteringClassLoader
[ xdm-app ] ────────► [ xdm-manager ] ────────► [ xdm-core ]
  (Java 25 / Swing,     (Records, queues,         (Java 8 bytecode,
   FlatLaf, Skins,       categories,               HTTP/HTTPS engine,
   PluginManager,        LinkRefresher)            muxers, atomic I/O)
   Loopback 8597)           │                         ▲
        │                   │                         │
        ├───────────────────┴──► [ xdm-capture ] ─────┤
        │                         (Media filter,      │
        │                          playlists, batch)  │
        └──────────────────────► [ xdm-torrent ] ─────┘
                                  (libtorrent4j +
                                   native bindings)
```

### Module Responsibilities

| Submodule | Target Runtime | Core Responsibilities |
|:---|:---:|:---|
| **`xdm-plugin-api`** | Java 8 | Public Service Provider Interface (SPI) with zero internal application dependencies. Declares `XdmPlugin`, `PluginContext`, `Registration`, `DownloadProvider`, `PluginDownloadTask`, `UrlRecognizer`, `FormatDetector`, `MediaProvider`, `PostDownloadProcessor`, `PostDownloadHook`, `ProxyProvider`, `VpnStatusProvider`, `MetadataEnricher`, `PluginTheme`, `EventTopics`, `EventSubscription`, `PluginCapability`, and UI contributors. Published as `xdm-plugin-api-1.4.0.jar` (host `PluginManager.API_VERSION = "1.1.0"`). |
| **`xdm-core`** | Java 8 bytecode (Kotlin) | HTTP/HTTPS segmented streaming engine, Conscrypt TLS, retry policies, media muxers, filename/header sanitization, atomic I/O, and logging with credential scrubbing. |
| **`xdm-capture`** | Java 8 bytecode (Kotlin) | Browser capture message parsing (`ExtensionMessage`), `MediaFilter`, `CapturedVideoTracker`, `PlaylistTextCache`, `SplitTrackDetector`, `SubtitleDetector`, and `BatchVideoGrouper`. |
| **`xdm-torrent`** | Java 8 bytecode (Kotlin) | BitTorrent v1/v2 session lifecycle, metadata parsing/sanitization, existing-data detection, and `org.libtorrent4j` bindings (`libtorrent4j-windows`, `libtorrent4j-linux`, `libtorrent4j-macos`). |
| **`xdm-manager`** | Java 8 bytecode (Kotlin) | Download records and persistence (`Records`, `RecordFiles`, `DuplicateIndex`), category rules (`CategoryRules`), `DownloadManager`, `EngineContext`, and `LinkRefresher`. |
| **`xdm-app`** | Java 25 (Kotlin / Swing) | FlatLaf desktop UI, `.xdmskin` Schema v1–v3 engine (`SkinManager`, `SkinPackageValidator`, `SkinStyleResolver`), `PluginManager`, `PluginEventBus`, `PluginDownloadBridge`, `PluginFilteringClassLoader`, local loopback HTTP server (`127.0.0.1:8597`), `xdm-app://` protocol launch handling, and system tray integration (`java.lang.foreign` requires JDK 25). |
| **`xdm-android`** | Android / Gradle (Kotlin) | Native Android 7.0+ client (`io.github.jakepanlilio2000.xdmenhanced`) sharing `xdm-core`, `xdm-capture`, and `xdm-manager`, plus `:adblock` filter engine, ad-blocking WebView browser, `libtorrent4j` Android BitTorrent, HTTP auth prompt, SHA-256/MD5 verifier, and SAF storage. |

---

## 2. Concurrency & Threading Model

To ensure a smooth, lag-free user experience, XDM Enhanced enforces strict separation between UI rendering and network I/O:

```
[ Swing Event Dispatch Thread (EDT) ]
      │ (Triggers UI updates, repaints, modal rendering)
      ▼
[ Background Worker Threads & Engine Sessions ]
      ├── Preflight / Probe Workers  (Lightweight HTTP HEAD / 1-byte Range metadata probes)
      ├── Segment Download Workers   (Multi-socket HTTP/HTTPS chunk workers)
      ├── BitTorrent Session Loop    (libtorrent4j native peer networking in xdm-torrent)
      └── Plugin Async Pool          (PluginContext.executeAsync & subprocess stream readers)
```

- **EDT Protection:** No network operations, disk I/O, or external process execution is ever permitted on the Swing Event Dispatch Thread.
- **Direct Block Assembly:** Each chunk worker writes directly to calculated byte offsets in pre-allocated disk storage, eliminating secondary copy passes.

---

## 3. Local Loopback Communication Architecture

The browser extension communicates directly with the desktop client over a local HTTP server (`BrowserIntegration.kt`) paired with the `xdm-app://` launch protocol:

- **Host & Port:** `http://127.0.0.1:8597` (also serves as the process-wide single-instance lock via `BrowserIntegration.acquire`).
- **DNS Rebinding & CSRF Defense:** `BrowserIntegration.RequestFilter` validates `Host` (`127.0.0.1:8597` or `localhost:8597` only) and `Origin` (only `chrome-extension://`, `moz-extension://`, `extension://`, or `safari-web-extension://` when present) — rejecting anything else with `403 Forbidden`. State-changing routes accept `POST` only (`405 Method Not Allowed` for other methods).
- **Endpoints:**
  - `GET /sync`: Returns `ConfigDto` (`enabled`, `fileExts`, `blockedHosts`, `requestFileExts`, `mediaTypes`, `matchingHosts`, `videoList`, `version`, `instanceId`, `appVersion`).
  - `POST /poll`: Long-poll event channel returning updated `ConfigDto`, `ByeDto` (`{"bye":true}`) on shutdown, or `204 No Content`.
  - `POST /download`, `POST /batch`, `POST /media`, `POST /vid`, `POST /track`: Dispatches intercepted downloads, bulk link batches, media manifests, captured video selections, and page `<track>` subtitle labels/text.
  - `POST /preview`, `GET /play/`, `POST /clear`, `POST /clear-tab`, `POST /tab-update`, `POST /show`, `POST /shutdown`: Popup MP4 keyframe previews, live preview while downloading, tab state tracking, single-instance window activation, and graceful shutdown.

---

## Related Developer Articles

* [[Building from Source|Building-from-Source]]: Compiling all submodules locally.
* [[Plugin SDK Quick Start|Plugin-SDK-Quick-Start]]: Building decoupled extensions.
* [[Skin Developer Quick Start|Skin-Developer-Quick-Start]]: Customizing application theming.

