# Features & Architecture Breakdown

XDM Enhanced is engineered from the ground up for maximum download throughput, deep desktop customization, and decoupled extensibility. Every feature documented below has been verified against runtime source and automated regression suites.

---

## 1. High-Speed Segmented Download Engine

```
[ Remote Web Server ]
         │
         ├── Connection 1 ──► [ Segment 01 ] ──┐
         ├── Connection 2 ──► [ Segment 02 ] ──┼──► [ Target File on Disk ]
         ├── Connection 3 ──► [ Segment 03 ] ──┤    (Direct Block Assembly)
         └── Connection 4 ──► [ Segment 04 ] ──┘
```

- **Dynamic Connection Splitting:** Dynamically splits incoming HTTP, HTTPS, and FTP streams into up to 32 parallel connections per download, saturating available bandwidth without saturating thread pools.
- **Direct Block Assembly:** Allocates target file segments directly on storage without a secondary post-download copy pass, eliminating double-disk write latency.
- **Resilient Resume Capability:** Automatically recovers interrupted transfers caused by broken sockets, router resets, or system restarts.
- **Link Preflight & Refresh:** Discovers file attributes (size, mime type, server resume support) via non-intrusive `HEAD` / `Range: bytes=0-0` probes before initiating large transfers. If a download URL expires, the Link Refresh feature re-authenticates without restarting from scratch.
- **HTTP Authentication & Preview While Downloading:** Full HTTP Basic and Digest (RFC 7616 SHA-256 / SHA-512-256 / MD5) authentication, plus sequential download mode (`downloadInOrder`) and a local loopback `PreviewServer` so videos and audio can be previewed while still downloading.
- **Bandwidth Speed Throttling:** Global and per-download transfer rate limits persisted across restarts for HTTP, streaming, and BitTorrent transfers.
- **Queue Reordering & Persistent Schedules:** Reorder queued items (`Download Next`, move up/down, move to end) with persistent schedule defaults and weekly recurring re-download (`downloadAgain`).

---

## 2. BitTorrent 2.0 & Magnet Link Engine

- **High-Performance Backend:** Powered by `libtorrent4j` `2.1.0-39` wrapping native `libtorrent` (Rasterbar), supporting BitTorrent v1/v2 hybrid info-hash matching and SHA-256-verified native extraction.
- **Background Magnet Resolution:** Instantly resolves `magnet:?` metadata in the background, populating the torrent file manifest before downloading begins.
- **Hierarchical File Selection:** Interactive file selector tree allowing individual files to be excluded or assigned download priorities (*Do Not Download*, *Normal*, *High*, *Maximum*).
- **Decentralized Discovery:** Built-in Distributed Hash Table (DHT), Peer Exchange (PEX), and Local Service Discovery (LSD), with strict adherence to BEP 27 private tracker privacy flags.
- **Piece Map & Diagnostics:** Live visual inspection of peer IPs, encryption status, connected seeds, and piece hash rechecking.

---

## 3. Companion Browser Integration & Media Sniffer

- **Dual Extension Support:**
  - **Chromium-based browsers** (Chrome, Edge, Brave, Opera, Vivaldi): Modern Manifest V3 extension (`v3.7.0`).
  - **Mozilla Firefox:** Native Manifest V2 extension (`v1.3.0`; release `.xpi` builds are currently unsigned).
- **Page `<track>` Subtitle Capture (`track-watcher.js`):** Captures subtitle track labels, languages, and player-loaded/blob text directly from HTML5 media elements without failing on protected CDNs.
- **Local-Only Loopback Bridge:** Secure HTTP communication on `http://127.0.0.1:8597` with strict origin checking, localhost binding, and DNS rebinding defense (HTTP 403 Forbidden on unrecognized hosts).
- **Floating Video Sniffer:** Non-intrusive floating grab button injected into HTML5 video players using Shadow DOM style isolation to prevent webpage CSS interference.
- **Quality & Format Inspector:** Detects video streams (MP4, WebM, HLS/DASH) across resolutions from 4K down to 480p, indicating muxed audio tracks and estimated file sizes.
- **Self-Diagnostics & Desktop Repair:** Browser popup includes a live connectivity health checker and links to the desktop self-repair utility (`xdm-app://`).

---

## 4. Full-App Custom Skin Engine (Schema v3)

- **Dual Built-in Presets:**
  - **XDM Enhanced:** Modern FlatLaf theme with responsive light/dark palettes, rounded buttons, and 6 accent presets (**Blue**, **Cyan**, **Green**, **Amber**, **Purple**, **Rose**).
  - **Original XDM (`classic_xdm`):** 1:1 visual and layout parity with [`subhra74/xdm`](https://github.com/subhra74/xdm) (`AppToolBar`, `FilterListPanel`, upstream classic row layout, FlatMac Dark/Light palettes).
- **Schema v3 Custom Window Chrome & Widgets (`.xdmskin`):**
  - Custom titlebars with gradient fills, header textures, alignment options, live speed/transfer ticker (`LcdStatsTicker`), and toggleable compact **WindowShade** collapse.
  - Custom outer frame borders (`SkinnedFrameBorder`), custom control sprites (`mac`, `beveled`, `anime`, `steampunk`, `minimal`, plus PNG overrides), custom progress meters (`segmented_led`, `brass_gauge`, `striped_candy`, `gradient_glow`), custom button bevels (`beveled_3d`, `riveted_brass`, `neon_outline`, `pill_glow`), and optional CRT scanline overlays.
  - 6 validated sample packages shipped in `sample-skins/`: `retro-hifi`, `anime-sakura`, `steampunk-brass`, `modern-aurora`, `synthwave-outrun`, and `cyber-neon`.
- **Background Wallpaper & Modal Legibility Preservation:**
  - Custom background images and colors for main windows, sidebars, transfer tables, and dialogs with luminance contrast protection.
- **Live Hot-Reloading:** Switch skins on the fly without restarting the application.

---

## 5. Modular Java Plugin Platform (SDK v2)

- **Independent SPI Compilation:** Plugins compile exclusively against `xdm-plugin-api.jar` (Maven artifact `1.4.0`; host `PluginManager.API_VERSION = "1.1.0"`) with zero access to internal desktop classes (`xdm.app.*`, `xdm.core.*`, `xdm.manager.*`).
- **Expanded Service Provider Interfaces (`xdm.plugin.api.*`):**
  - `DownloadProvider` & `PluginDownloadTask`: Register external or custom download engines (such as `yt-dlp`) with progress listeners and pause/resume/cancel lifecycle.
  - `ProxyProvider` & `ProxyResolution`: Supply scoped per-URI SOCKS5/HTTP/HTTPS proxy resolution.
  - `VpnStatusProvider` & `VpnStatus`: Provide non-privileged status and telemetry monitoring for external VPN clients.
  - `PostDownloadProcessor` & `ProcessingResult`: Chain sequential post-download verification, inspection, or transformation steps.
  - UI Contributors (`ContextMenuContributor`, `ToolbarContributor`, `SettingsPanelContributor`, `DashboardWidgetContributor`, `DownloadDetailsSectionContributor`, `StatusIndicatorContributor`) & `PluginTheme`: Contribute Swing components adapted to active FlatLaf skins.
  - `PluginConfig`, `EventTopics`, `PluginEventListener`, & `Registration`: Persistent configuration, typed event bus pub/sub, and disposable registration handles.
- **Honest Security & Quarantine Posture:** In-process plugins run with user account privileges. Newly discovered plugins default to `UNTRUSTED` quarantine until explicitly approved. Extractors defend against Zip Slip traversal and disallowed executable extensions (25 MB single entry / 50 MB total archive limits).
- **Plugin Manager UX:** Clear status states (`DISCOVERED`, `UNTRUSTED`, `ACTIVE`, `DISABLED`, `FAULTED`, `INCOMPATIBLE`, `NEEDS_RESTART`), enable/disable toggles, and diagnostic export with credential scrubbing.
- **Fault-Tolerant Watchdogs & Safe Mode:** 5-second init watchdog timers (`INIT_TIMEOUT_MS = 5000L`) and automatic quarantine after 3 consecutive failures isolate startup crashes. Starting with `--safe-mode` or `--no-plugins` disables all third-party plugins for disaster recovery.
- **Backward Compatibility:** Early v1 plugins implementing `XdmPlugin` continue to load and coexist alongside v2 SPI consumers.

---

## 6. Privacy & Non-Intrusive Link Preflight

- **User-Controlled Clipboard Filter:** Only parses single HTTP/HTTPS URLs under 2,048 characters. Passwords, auth tokens, multi-line blocks, and unrelated clipboard text are immediately discarded without logging.
- **Zero Pre-Download Payload Guarantee:** Preflight requests solely retrieve HTTP headers; absolutely no file data is downloaded before explicit user confirmation.
- **Instant Cancellation:** Dismissing the New Download dialog cleanly aborts in-flight network probes.

---

## 7. XDM Enhanced for Android (`xdm-android/`)

- **Shared Kotlin Core:** Built on the same `xdm-core`, `xdm-capture`, and `xdm-manager` modules as desktop XDM Enhanced, packaged under `io.github.jakepanlilio2000.xdmenhanced` for Android 7.0+ (API 24–36).
- **Built-in Ad-Blocking Browser:** Compiled `:adblock` filter engine (EasyList, EasyPrivacy, uBlock filters, custom filter lists, private tabs) with automatic video, HLS/DASH, and subtitle detection.
- **Open-Source Mobile BitTorrent:** Bundled `libtorrent4j 2.1.0-39` native libraries across `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`.
- **Mobile Power Features:** Interactive HTTP Basic/Digest/NTLM login sheet, background SHA-256/MD5 checksum verification, per-download speed limits (SQLite v4), queue reordering with `Waiting (#N)` badges, SAF folder support, and manual GitHub Releases update checker. See the [Android App Guide](/docs/android).

---

## Current Operating Parameters & Boundaries

In **XDM Enhanced v1.4.0**, users should take note of the following operating parameters:

1. **yt-dlp Binary Path:** The `ytdlp-downloader.xdmplugin` requires a pre-installed `yt-dlp` executable on the host system. The executable path must be configured in Settings > Plugins.
2. **Relocated Executable Repair:** If you move the portable XDM folder to a new directory or drive letter, run **Settings > Browser > Repair Integration** to update the Windows `xdm-app://` protocol handler registration.
3. **Firewall Rule on Port 8597:** The browser extension communicates strictly over local loopback (`127.0.0.1:8597`). Overly aggressive third-party firewalls blocking localhost loopback traffic may trigger a false "Disconnected" badge.

