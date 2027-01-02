# XDM Enhanced for Android

**XDM Enhanced for Android** (`io.github.jakepanlilio2000.xdmenhanced`) brings XDM Enhanced's multi-connection download acceleration, adaptive video stream capture, privacy-first ad-blocking browser, and open-source **BitTorrent** engine (`libtorrent4j`) to Android phones and tablets.

---

## 1. Key Capabilities

- **Multi-Connection Segmented HTTP/HTTPS Engine:** Shares the `xdm-core`, `xdm-capture`, and `xdm-manager` Kotlin engine with desktop XDM Enhanced for fast segmented downloads, reliable resume, and link refresh.
- **Built-in Ad-Blocking Browser:** Privacy-focused WebView browser powered by the compiled `:adblock` filter engine (EasyList, EasyPrivacy, uBlock filters, custom filter lists, per-site toggles, private/incognito tabs, bookmarks, and history) with automatic video, HLS/DASH stream, and subtitle detection.
- **Open-Source BitTorrent & Magnet Support:** Powered by **`libtorrent4j 2.1.0-39`** (GPL-3.0) bundled for all four Android ABIs (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) — add `.torrent` files or `magnet:?` links, pick individual files, monitor peers/trackers, and seed or pause in the background.
- **HTTP Authentication Prompt (`AndroidCredentialPrompt`):** Interactive Material BottomSheet prompt for HTTP **Basic**, **Digest (RFC 7616)**, and **NTLM** protected servers and proxies. Credentials remain in memory for the active transfer session only.
- **On-Device Checksum Verification (`ChecksumSheet`):** Compute and compare **SHA-256** and **MD5** digests for any completed download directly from the download actions menu with live **Match / Mismatch** feedback.
- **Per-Download Speed Limits & Queue Reordering:** Cap bandwidth per transfer (persisted in SQLite schema v4), reorder queued downloads (`Download next`, `Move up`, `Move down`, `Move to end`), and monitor live `Waiting (#N)` queue badges.
- **Storage Access Framework (SAF) Support:** Saves to `Download/XDM` by default or any folder you grant via Android's Storage Access Framework, with full Android 7.0 through Android 16 compatibility.
- **Manual In-App Release Checker:** Check GitHub Releases (`jakepanlilio2000/XDM-Enhanced`) on demand from **Settings → About → Check for updates** — zero background telemetry or automatic phone-home checks.

---

## 2. Interface Gallery

Actual runtime captures of **XDM Enhanced for Android v1.4.0** across Dark and Light themes, sheets, BitTorrent, and ad-blocking controls:

<div class="xdm-android-strip">
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-downloads-dark.png" alt="Android Downloads Queue Dark Theme" loading="lazy" />
    <span>Downloads Queue (Dark)</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-downloads-light.png" alt="Android Downloads Queue Light Theme" loading="lazy" />
    <span>Downloads Queue (Light)</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-browser-dark.png" alt="Android Built-in Ad-Blocking Browser" loading="lazy" />
    <span>Built-in Browser</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-progress-sheet.png" alt="Android Progress Sheet and Live Speed Limit" loading="lazy" />
    <span>Progress &amp; Speed Limit</span>
  </div>
</div>

<div class="xdm-android-strip">
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-torrent-dialog.png" alt="Android BitTorrent Add and File Tree" loading="lazy" />
    <span>BitTorrent File Tree</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-auth-prompt.png" alt="Android HTTP Basic Digest NTLM Login Prompt" loading="lazy" />
    <span>HTTP Auth Prompt</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-checksum-sheet.png" alt="Android SHA-256 and MD5 Checksum Verification" loading="lazy" />
    <span>SHA-256 / MD5 Verifier</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-adblock-lists.png" alt="Android Compiled Ad-Blocker Filter Lists" loading="lazy" />
    <span>Ad-Blocker Filter Lists</span>
  </div>
</div>

> Explore all 13 Android captures (including Finished Files, BitTorrent settings, and About v1.4.0) in full zoomable resolution on the <AppLink href="/screenshots">Screenshot Gallery</AppLink>.

---

## 3. Requirements & Installation

| Requirement | Specification |
|:---|:---|
| **Android Version** | Android 7.0 Nougat (`API 24`) or higher (`targetSdk 36` / Android 16) |
| **Supported ABIs** | Universal APK: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| **Application ID** | `io.github.jakepanlilio2000.xdmenhanced` (installs side-by-side with upstream XDM without conflict) |
| **Permissions** | Internet, Network State, Notifications (Android 13+), Foreground Service (`dataSync`), Wake Lock, and Legacy Storage on Android 7–10 only |

### Installing the APK

1. Download [`XDM-Enhanced-v1.4.0-android.apk`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-v1.4.0-android.apk) from the [Downloads Page](/downloads) or [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases).
2. *(Recommended)* Verify its SHA-256 hash against `SHA256SUMS.txt`.
3. Open the downloaded `.apk` on your Android device. If prompted by Android, enable **Install unknown apps** for your browser or file manager.
4. Launch **XDM Enhanced** and grant notification permission (Android 13+) so download progress notifications remain visible while transfers run in the background.

---

## 4. Using the Built-in Browser & Ad Blocker

1. Open the **Browser** tab to navigate websites directly inside XDM Enhanced.
2. When a webpage plays an HTML5 video or HLS/DASH stream, the media capture badge lights up — tap it to pick quality, audio tracks, or subtitles and send the stream straight to the download queue.
3. Tap the shield icon in the address bar to toggle ad blocking, pop-up blocking, JavaScript, or Desktop Mode per site.
4. Manage built-in and custom filter lists in **Settings → Ad blocker** (custom list downloads are capped at 16 MB and 32 `!#include` directives for memory safety).
5. Use **Private tabs** for browsing sessions that leave no history and wipe cookies/site data when closed.

---

## 5. Managing Downloads, Torrents & Checksums

- **Adding Downloads:** Tap **+** to enter an HTTP/HTTPS URL or `magnet:?` URI, share a link from another Android app via the system Share sheet, or tap the clipboard offer banner when returning to the app with a copied link.
- **Per-Download Speed Limit:** Tap any active download to open the progress sheet and tap the **Speed limit** row, or open the item's action menu (`⋮`) → **Speed limit**.
- **Queue Controls:** Open a queued download's action menu (`⋮`) to choose **Download next**, **Move up**, **Move down**, or **Move to end**.
- **Verify Checksum:** On any finished download, open the action menu (`⋮`) → **Verify checksum** to compute SHA-256 and MD5 hashes in the background and paste an expected hash to verify integrity.
- **BitTorrent:** Open any `.torrent` file or `magnet:?` link to preview torrent metadata, select/deselect files, and manage transfer priority.

---

## 6. Building XDM Enhanced for Android from Source

The Android Gradle project lives in [`xdm-android/`](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/xdm-android) and reuses `xdm-core`, `xdm-capture`, and `xdm-manager` directly via Gradle project includes.

### Prerequisites
- **JDK 25** (configured via `JAVA_HOME`)
- **Android SDK** with `platforms;android-37.0` (`compileSdk 37`) and `build-tools;37.0.0`

### Build & Test Commands

```bash
cd xdm-android

# Run all 60 Android + Adblock JUnit 5 unit tests
./gradlew :adblock:test :app:testDebugUnitTest

# Assemble debug APK
./gradlew :app:assembleDebug

# Assemble release APK (R8 minified; uses release keystore if ANDROID_KEYSTORE_FILE is set, otherwise debug-signed)
./gradlew :app:assembleRelease
```

APK outputs:
- Debug: `xdm-android/app/build/outputs/apk/debug/app-debug.apk`
- Release: `xdm-android/app/build/outputs/apk/release/app-release.apk`

---

## 7. Privacy & Attribution

- XDM Enhanced for Android contains **no accounts, no analytics, no tracking, no ads, and no crash reporting**. See [PRIVACY.md](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/PRIVACY.md#xdm-enhanced-for-android) for complete network and storage disclosures.
- Built upon the open-source Android foundation of [Xtreme Download Manager (subhra74/xdm)](https://github.com/subhra74/xdm) under **GPL-3.0**, with independent XDM Enhanced branding and open-source `libtorrent4j` BitTorrent integration.
