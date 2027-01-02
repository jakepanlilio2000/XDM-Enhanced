# XDM Enhanced v1.4.0

Major Cross-Platform Release of **XDM Enhanced** — introducing the new **XDM Enhanced for Android** app (with built-in ad-blocking browser, HLS/DASH video capture, open-source `libtorrent4j` BitTorrent, checksum verifier, per-download speed limits, and queue controls), integrating upstream desktop features (HTTP Digest auth, live media preview while downloading, per-download speed caps, page `<track>` subtitle capture, weekly schedule re-download, macOS Dock progress, file drag-and-drop, and Linux symbolic tray icon), and updating the companion Chromium (`3.7.0`) and Firefox (`1.3.0`) extensions.

---

## Release Highlights

- **New — XDM Enhanced for Android (`XDM-Enhanced-v1.4.0-android.apk`):**
  - Full-featured Android download manager (`Android 7.0+` / API 24–36, universal APK for `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`).
  - **Built-in Ad-Blocking Browser:** Privacy-focused WebView browser powered by the compiled `:adblock` filter engine (EasyList, EasyPrivacy, uBlock filters, custom lists, per-site toggles, private tabs, bookmarks/history) with automatic video, HLS/DASH stream, and subtitle detection.
  - **Open-Source BitTorrent on Android:** Integrated `libtorrent4j 2.1.0-39` directly in Android for magnet links, `.torrent` files, selective file picking, DHT/PEX/LSD, and background seeding/downloading under GPL-3.0.
  - **Fork-Exclusive Android Enhancements:** Interactive HTTP Basic/Digest/NTLM login sheet, background SHA-256 & MD5 checksum verification sheet, per-download speed limits (persisted in SQLite v4), queue reordering (`Download next`, `Move up/down`, `Move to end`, `Waiting (#N)` badges), and manual GitHub Releases update checker.
  - **Security & Reliability Audit:** Hardened SSL/adblock interstitials with single-use `SecureRandom` nonce tokens, locked down external `intent://` URI handling, fixed `TorrentFs` path normalization, added Android 13/14+ notification and foreground-service lifecycle guards, and verified with 60 unit tests.
- **Desktop Engine & UI Enhancements (`xdm-core`, `xdm-capture`, `xdm-manager`, `xdm-app`):**
  - **HTTP Digest Authentication (RFC 7616 / RFC 2617):** Full SHA-256, SHA-512-256, MD5, and `qop=auth` support for authenticated servers and proxies.
  - **Preview While Downloading:** Sequential download mode (`downloadInOrder`) and local loopback `PreviewServer` (`/play/`) let you preview videos and audio before transfers finish.
  - **Per-Download Speed Limits:** Set individual bandwidth limits on HTTP, streaming, and BitTorrent transfers directly from the progress window or toolbar, persisted across restarts.
  - **Page `<track>` Subtitles:** Captures subtitle labels, languages, and player-loaded/blob text directly from pages without failing on protected CDNs, and displays subtitle names on detected streams.
  - **Weekly Schedule Re-download & Desktop Polish:** Recurring weekly schedules can re-download completed entries (`downloadAgain`); added drag-and-drop for finished files, macOS Dock progress/badge updates, toolbar overflow menu, Linux symbolic tray icon (`xdm-enhanced-tray-symbolic`), and updated EN/JA/KO translations.
- **Companion Browser Extensions (Chromium MV3 `3.7.0` & Firefox MV2 `1.3.0`):**
  - Added `track-watcher.js` and `/track` IPC forwarding for page `<track>` subtitle labels and text, respecting both YouTube restrictions and user-configured Website Exclusions.
- **CI & Packaging:**
  - Fixed macOS ARM64 builds (`macos-15` runner) and added automated Android unit testing and universal release APK assembly to GitHub Actions.

---

## Verifying Release Assets

Every release publishes a `SHA256SUMS.txt` file containing cryptographic SHA-256 digests for every attached desktop installer, Android APK, archive, JAR, browser extension, plugin, and skin package.

```powershell
# Verify on Windows (PowerShell)
Get-FileHash -Algorithm SHA256 .\XDM-Enhanced-Setup-v1.4.0-win-x64.exe
Get-FileHash -Algorithm SHA256 .\XDM-Enhanced-v1.4.0-android.apk

# Verify on Linux / macOS
sha256sum -c SHA256SUMS.txt
```

---

## Acknowledgments & Attribution

- Original XDM project and Android foundation created by Subhra Das Gupta ([subhra74/xdm](https://github.com/subhra74/xdm)) and contributors. Historical documentation is preserved in [README.UPSTREAM.md](README.UPSTREAM.md).
- `libtorrent4j` wrapper created by Alden Torres and the FrostWire team.
- `libtorrent` (Rasterbar) BitTorrent library developed by Arvid Norberg.
- `FlatLaf` look-and-feel developed by FormDev Software GmbH.
- Nullsoft Scriptable Install System (NSIS) project team.
- BellSoft for the Liberica JDK 25 runtime.

---

## License

XDM Enhanced is free, open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)**.
See [LICENSE](LICENSE) for the full license text.
