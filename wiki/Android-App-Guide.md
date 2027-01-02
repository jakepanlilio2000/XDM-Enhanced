# Android App Guide

**XDM Enhanced for Android** (`io.github.jakepanlilio2000.xdmenhanced`) brings high-speed multi-connection downloads, adaptive media capture, an integrated ad-blocking browser, and open-source **BitTorrent (`libtorrent4j`)** to Android 7.0+ phones and tablets.

---

## 1. Key Features

- **Multi-Connection Segmented Engine:** Reuses the shared `xdm-core`, `xdm-capture`, and `xdm-manager` modules for concurrent segmented HTTP/HTTPS downloads, reliable pause/resume, and link refresh.
- **Built-in Ad-Blocking Browser:** Privacy-first WebView browser with the compiled `:adblock` filter engine (EasyList, EasyPrivacy, uBlock filters, custom filter lists, per-site overrides, private tabs, bookmarks/history) and automatic video, HLS/DASH, and subtitle detection.
- **Open-Source BitTorrent & Magnets (`libtorrent4j 2.1.0-39`):** Pure GPL-3.0 BitTorrent support bundled for all 4 Android ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) with magnet resolution, selective file downloads, peer/tracker status, and background service management.
- **HTTP Basic/Digest/NTLM Prompt:** Interactive Material BottomSheet (`AndroidCredentialPrompt`) for authenticated servers and proxies; credentials stay in memory for the current session only.
- **On-Device Checksum Verifier:** Background SHA-256 and MD5 hashing (`ChecksumSheet`) for completed downloads with instant paste-and-compare **Match / Mismatch** verification.
- **Per-Download Speed Limits & Queue Controls:** Persist per-transfer bandwidth limits in SQLite (schema v4), adjust limits live from the progress sheet, and reorder queued items (`Download next`, `Move up`, `Move down`, `Move to end`) with `Waiting (#N)` badges.
- **Manual GitHub Update Checker:** Check for newer Android APK releases on demand from **Settings → About → Check for updates** (never runs automatic background telemetry).

---

## 2. Screenshots

| Downloads Queue (Dark) | Downloads Queue (Light) | Built-in Browser | Progress & Speed Limit |
| :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-downloads-dark.png" width="200" alt="Android Downloads Dark"/> | <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-downloads-light.png" width="200" alt="Android Downloads Light"/> | <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-browser-dark.png" width="200" alt="Android Built-in Browser"/> | <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-progress-sheet.png" width="200" alt="Android Progress & Speed Limit"/> |

| BitTorrent File Tree | HTTP Auth Prompt | SHA-256 / MD5 Verifier | Ad-Blocker Filter Lists |
| :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-torrent-dialog.png" width="200" alt="Android BitTorrent File Tree"/> | <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-auth-prompt.png" width="200" alt="Android HTTP Auth Prompt"/> | <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-checksum-sheet.png" width="200" alt="Android Checksum Verifier"/> | <img src="https://raw.githubusercontent.com/jakepanlilio2000/XDM-Enhanced/master/screenshots/android/android-adblock-lists.png" width="200" alt="Android Ad-Blocker Lists"/> |

---

## 3. Requirements & Installation

| Requirement | Details |
|:---|:---|
| **Minimum OS** | Android 7.0 Nougat (`API 24`) — targets Android 16 (`API 36`) |
| **Architectures** | Universal APK (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) |
| **Package ID** | `io.github.jakepanlilio2000.xdmenhanced` (coexists safely alongside upstream XDM) |

### Install Steps

1. Download [`XDM-Enhanced-v1.4.0-android.apk`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-v1.4.0-android.apk) from [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.4.0).
2. *(Optional but recommended)* Verify the APK SHA-256 digest against `SHA256SUMS.txt` ([[Release Channels & Checksums|Release-Channels-and-Updates]]).
3. Tap the APK on your device and allow **Install unknown apps** for your browser or file manager if prompted.
4. Open **XDM Enhanced** and grant notification permission on Android 13+ so active download notifications stay visible in the background.

---

## 4. Security & Privacy Highlights

- **Zero Telemetry:** No accounts, analytics, ads, or crash reporting. See [`PRIVACY.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/PRIVACY.md#xdm-enhanced-for-android).
- **Hardened Browser Interstitials:** SSL certificate override and ad-block strict-blocking interstitials use bounded, single-use `SecureRandom` nonce tokens (`ProceedTokens`, `ContinueTokens`), preventing malicious webpages from forging bypass links.
- **External Intent & Path Hardening:** Blocks dangerous `file://`, `content://`, and `javascript:` external intent launches, strips URI permission grant flags, normalizes torrent paths against `..` traversal, and caps custom filter list downloads (`16 MB` / `32` includes).
- **Storage Access Framework (SAF):** Saves completed transfers into `Download/XDM` by default or any SAF directory you authorize.

---

## 5. Building Android from Source

```bash
cd xdm-android

# Requires JDK 25 and Android SDK with platforms;android-37.0 & build-tools;37.0.0
./gradlew :adblock:test :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

---

## Related Articles

* [[Installation Guide|Installation-Guide]]: Desktop and Android installation overview.
* [[Release Channels & Checksums|Release-Channels-and-Updates]]: SHA-256 digests for desktop and Android packages.
* [[Building from Source|Building-from-Source]]: Compiling desktop and Android modules locally.
* [[Architecture Overview|Architecture-Overview]]: Shared modules across desktop and Android.
