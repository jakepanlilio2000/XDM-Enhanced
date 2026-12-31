# XDM Enhanced v1.3.0

Stable Release of **XDM Enhanced** — delivering comprehensive engine, BitTorrent, desktop UI, skin, plugin, and browser extension bug fixes, performance optimizations, **JDK `25.0.5.1`** and dependency upgrades, refreshed AppCDS archives, and hardened packaging and CI pipelines.

---

## Release Highlights

- **Engine, Streaming & BitTorrent Fixes:**
  - Hardened HTTP redirect/credential stripping, `Host` header handling, byte-range resumption, RFC 5987 filenames, thread-safe HTTP date parsing, and multi-chunk `SpeedLimiter` pacing.
  - Upgraded `libtorrent4j` to `2.1.0-39` with owner-restricted SHA-256-verified native extraction, reliable hybrid/v2 info-hash matching across alerts and handle lookups, deduplicated completion notifications, and fixed proxy/`forceProxy`/anonymous-mode handling.
  - Added queue reordering controls (`Download Next`, move up/down, move to end), persistent schedule defaults, and native cross-platform Downloads folder resolution.
- **Desktop UI, Skins, Plugins & Performance:**
  - Fixed SOCKS proxy config, dynamic custom window chrome recreation, `UIManager` skin leakage, `UIScale` handling, FlatLaf `3.8.1` compatibility, and Linux non-writable root folder fallback.
  - Exported all 12 `xdm.plugin.api.*` packages in `packaging/module/module-info.java` so packaged runtimes load external plugins without `IllegalAccessError`, fixed `aarch64` plugin validation, and bumped `checksum-verifier` and `ytdlp-downloader` sample plugins to `1.1.0`.
  - Offloaded UI snapshots and toolbar/status updates from the Swing EDT (`latestSnapshot()`), optimized `DownloadsDB.computeMetrics()`, and reduced table model allocations.
- **Browser Extensions (Chromium MV3 `3.5.5` & Firefox MV2 `1.1.5`):**
  - Fixed Firefox duplicate globals, Promise-only `browser.*` API usage, relative icon paths, `connector.js` state handling, XSS escaping, popup/error routing, and batched `MutationObserver` updates in `overlay.js`.
  - Removed redundant light-DOM `overlay.css` injection and added `requestFileExts` sync support and subtitle dot normalization.
- **JDK `25.0.5.1`, Dependencies & Packaging:**
  - Upgraded to BellSoft Liberica `25.0.5.1+5-LTS` (with BellSoft-signed PE runtime copy replacement on Windows) and JetBrains Runtime `25.0.5.1+1-b635.117`, refreshed AppCDS class lists, and updated `kotlin 2.5.0`, `kotlinx-serialization 1.13.0`, `junit 5.14.5`, `flatlaf 3.8.1`, `conscrypt 2.10.0`, `libtorrent4j 2.1.0-39`, and `nfpm 2.49.2`.
  - Hardened NSIS/WiX/Linux/macOS packaging scripts, fixed broken GitHub Pages links and sitemap generation, and enabled full Linux Xvfb testing and sample-plugin builds in CI.

---

## Verifying Release Assets

Every release publishes a `SHA256SUMS.txt` file containing cryptographic SHA-256 digests for every attached installer, archive, JAR, extension, plugin, and skin package.

```powershell
# Verify on Windows (PowerShell)
Get-FileHash -Algorithm SHA256 .\XDM-Enhanced-Setup-v1.3.0-win-x64.exe

# Verify on Linux / macOS
sha256sum -c SHA256SUMS.txt
```

---

## Acknowledgments & Attribution

- Original XDM project created by Subhra Das Gupta ([subhra74/xdm](https://github.com/subhra74/xdm)) and contributors. Historical documentation is preserved in [README.UPSTREAM.md](README.UPSTREAM.md).
- `libtorrent4j` wrapper created by Alden Torres and the FrostWire team.
- `libtorrent` (Rasterbar) BitTorrent library developed by Arvid Norberg.
- `FlatLaf` look-and-feel developed by FormDev Software GmbH.
- Nullsoft Scriptable Install System (NSIS) project team.
- BellSoft for the Liberica JDK 25 runtime.

---

## License

XDM Enhanced is free, open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)**.
See [LICENSE](LICENSE) for the full license text.
