# Downloads & Release Packages

Download verified releases, native installers, standalone archives, browser companion extensions, and developer packages for **XDM Enhanced**.

<div class="tip custom-block" style="margin-top: 1.5rem; margin-bottom: 2rem;">
  <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 1rem;">
    <div>
      <span class="badge-pill badge-verified">Active Release: Stable</span>
      <h3 style="margin: 0.25rem 0;">Version: v1.4.0 (Android App, Open-Source Mobile BitTorrent, Digest Auth, Live Preview &amp; Subtitles)</h3>
      <p style="margin: 0; color: var(--vp-c-text-2); font-size: 0.9rem;">
        Published on <strong>January 2, 2027</strong>. Introduces <strong>XDM Enhanced for Android</strong> (ad-blocking browser + <code>libtorrent4j</code> BitTorrent), desktop HTTP Digest auth, preview while downloading, per-download speed limits, page <code>&lt;track&gt;</code> subtitles, and Chromium <code>3.7.0</code> / Firefox <code>1.3.0</code> extensions.
      </p>
    </div>
    <div style="display: flex; gap: 0.5rem; align-items: center;">
      <AppLink href="/releases" class="btn-secondary" style="font-size: 0.85rem;">View Release Notes</AppLink>
    </div>
  </div>
</div>

> [!NOTE]
> **Release Channels:**
> - **Stable Channel (`v1.4.0`):** Recommended for all desktop and Android users. Adds the universal Android APK (`io.github.jakepanlilio2000.xdmenhanced`) alongside desktop Digest auth, live media preview while downloading, per-download speed limits, page `<track>` subtitle capture, and updated browser extensions (`3.7.0` / `1.3.0`).
> - **Previous Stable (`v1.3.0` / `v1.2.0` / `v1.1.0` / `v1.0.2`):** Remain available on [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases).

---

## 1. Desktop &amp; Android Application Packages (`v1.4.0`)

<div class="feature-grid">
  <div class="download-card primary-card">
    <div>
      <span class="badge-pill badge-verified">Recommended for Windows</span>
      <h3 style="margin-top: 0.75rem;">Windows Setup (x64)</h3>
      <p>Modern NSIS installer with bundled Liberica JDK 25 runtime, desktop shortcut, system tray autostart, and native browser protocol registration.</p>
      <ul style="font-size: 0.85rem; color: var(--vp-c-text-2); padding-left: 1.25rem; margin-top: 0.5rem;">
        <li>Format: Modern NSIS <code>.exe</code></li>
        <li>System: Windows 10 &amp; 11 (64-bit)</li>
      </ul>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Setup-v1.4.0-win-x64.exe" class="btn-primary" style="width: 100%; box-sizing: border-box;">Download Setup .EXE</a>
    </div>
  </div>

  <div class="download-card primary-card">
    <div>
      <span class="badge-pill badge-verified">New — Android 7.0+</span>
      <h3 style="margin-top: 0.75rem;">XDM Enhanced for Android (.APK)</h3>
      <p>Universal APK with built-in ad-blocking browser, HLS/DASH capture, open-source <code>libtorrent4j</code> BitTorrent, HTTP auth prompts, checksum verifier, and queue controls.</p>
      <ul style="font-size: 0.85rem; color: var(--vp-c-text-2); padding-left: 1.25rem; margin-top: 0.5rem;">
        <li>ABIs: <code>arm64-v8a</code>, <code>armeabi-v7a</code>, <code>x86</code>, <code>x86_64</code></li>
        <li>System: Android 7.0–16 (API 24–36)</li>
      </ul>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-v1.4.0-android.apk" class="btn-primary" style="width: 100%; box-sizing: border-box;">Download Android .APK</a>
      <div style="margin-top: 0.5rem; text-align: center;">
        <AppLink href="/docs/android" style="font-size: 0.85rem; color: var(--vp-c-brand-1);">Android Setup Guide &rarr;</AppLink>
      </div>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-stable">Zero Installation</span>
      <h3 style="margin-top: 0.75rem;">Windows Portable Bundle</h3>
      <p>Standalone zip archive containing the application and native runtime. Ideal for non-admin environments. Shares the per-user <code>xdm-enhanced</code> profile unless launched with <code>-Dxdm.data.dir=&lt;path&gt;</code>.</p>
      <ul style="font-size: 0.85rem; color: var(--vp-c-text-2); padding-left: 1.25rem; margin-top: 0.5rem;">
        <li>Format: Compressed <code>.zip</code></li>
        <li>System: Windows 10 &amp; 11 (64-bit)</li>
      </ul>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-v1.4.0-windows-x64.zip" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download Portable .ZIP</a>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-stable">Windows MSI &amp; ARM64</span>
      <h3 style="margin-top: 0.75rem;">Windows MSI Installers</h3>
      <p>Standard Windows Installer packages for managed IT enterprise deployments, Copilot+ ARM64 PCs, and silent distribution.</p>
      <ul style="font-size: 0.85rem; color: var(--vp-c-text-2); padding-left: 1.25rem; margin-top: 0.5rem;">
        <li><a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-1.4.0-x64.msi">Download x64 MSI</a></li>
        <li><a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-1.4.0-arm64.msi">Download ARM64 MSI</a></li>
      </ul>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-1.4.0-x64.msi" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download x64 MSI</a>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-verified">Apple macOS</span>
      <h3 style="margin-top: 0.75rem;">macOS Disk Image (DMG)</h3>
      <p>Native macOS application bundle with embedded runtime and system integration for Apple Silicon (M-series) and Intel Macs.</p>
      <ul style="font-size: 0.85rem; color: var(--vp-c-text-2); padding-left: 1.25rem; margin-top: 0.5rem;">
        <li><a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-arm64.dmg">Apple Silicon DMG (M1-M4)</a></li>
        <li><a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-x64.dmg">Intel x64 DMG</a></li>
      </ul>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-arm64.dmg" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download Apple Silicon DMG</a>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-verified">Linux Distributions</span>
      <h3 style="margin-top: 0.75rem;">Linux Native Packages</h3>
      <p>Tailored packages with desktop integration, symbolic tray icons, and bundled JRE for all major Linux distributions.</p>
      <ul style="font-size: 0.85rem; color: var(--vp-c-text-2); padding-left: 1.25rem; margin-top: 0.5rem;">
        <li>Debian / Ubuntu: <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app_1.4.0_amd64.deb">amd64</a> | <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app_1.4.0_arm64.deb">arm64</a></li>
        <li>Fedora / RHEL: <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-1.x86_64.rpm">x86_64</a> | <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-1.aarch64.rpm">aarch64</a></li>
        <li>Arch / Manjaro: <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-1-x86_64.pkg.tar.zst">x86_64</a> | <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-1-aarch64.pkg.tar.zst">aarch64</a></li>
        <li>Portable Tarball: <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-linux-x64.tar.gz">x64</a> | <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0-linux-arm64.tar.gz">arm64</a></li>
      </ul>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app_1.4.0_amd64.deb" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download Debian/Ubuntu .DEB</a>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-stable">Cross-Platform</span>
      <h3 style="margin-top: 0.75rem;">Universal Executable JAR</h3>
      <p>Standard runnable fat JAR suitable for any desktop system with an existing 64-bit Java 25 runtime environment.</p>
      <ul style="font-size: 0.85rem; color: var(--vp-c-text-2); padding-left: 1.25rem; margin-top: 0.5rem;">
        <li>Format: Java Executable <code>.jar</code></li>
        <li>Requires: 64-bit JRE / JDK 25+</li>
      </ul>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0.jar" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download Standalone .JAR</a>
    </div>
  </div>
</div>

---

## 2. Browser Companion Extensions

Install the companion browser extension to enable automatic link capturing, page `<track>` subtitle capture, and the floating HTML5 media sniffer.

<div class="feature-grid">
  <div class="download-card">
    <div>
      <span class="badge-pill badge-verified">Chromium Browsers</span>
      <h3 style="margin-top: 0.75rem;">Chromium MV3 Extension</h3>
      <p>Extension <code>v3.7.0</code> — compatible with Google Chrome, Microsoft Edge, Brave, Opera, Vivaldi, and other Chromium-based browsers.</p>
    </div>
    <div style="margin-top: 1rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Extension-Chromium-v1.4.0.zip" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download Extension (.ZIP)</a>
      <div style="margin-top: 0.5rem; text-align: center;">
        <AppLink href="/extensions" style="font-size: 0.85rem; color: var(--vp-c-brand-1);">Installation Guide &rarr;</AppLink>
      </div>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-verified">Mozilla Firefox</span>
      <h3 style="margin-top: 0.75rem;">Firefox Add-on (Unsigned)</h3>
      <p>Firefox add-on <code>v1.3.0</code> (Manifest V2, currently unsigned) supporting Firefox 109+ (Developer Edition/Nightly/ESR or temporary load via <code>about:debugging</code>), LibreWolf, Floorp, and Waterfox.</p>
    </div>
    <div style="margin-top: 1rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Extension-Firefox-v1.4.0.xpi" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download Add-on (.XPI)</a>
      <div style="margin-top: 0.5rem; text-align: center;">
        <AppLink href="/extensions" style="font-size: 0.85rem; color: var(--vp-c-brand-1);">Installation Guide &rarr;</AppLink>
      </div>
    </div>
  </div>
</div>

---

## 3. Modular Plugin SDK v2 Packages &amp; Skins

| Package Name | File Type | Description | Download |
|:---|:---:|:---|:---:|
| **Plugin API v2 (`xdm-plugin-api`)** | `.jar` | Public Java SPI jar (`1.4.0` Maven artifact; host API version `1.1.0`) for building decoupled plugins. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-plugin-api-1.4.0.jar) |
| **yt-dlp Downloader Plugin** | `.xdmplugin` | Official download provider integrating authorized yt-dlp media extraction. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/ytdlp-downloader.xdmplugin) |
| **Proxy Profile Provider** | `.xdmplugin` | Network provider demonstrating scoped SOCKS5/HTTP proxy profile management. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/proxy-provider.xdmplugin) |
| **VPN Telemetry Client** | `.xdmplugin` | Non-privileged VPN client status monitoring and pause policy integration. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/vpn-status.xdmplugin) |
| **UI &amp; Alerts Notification Plugin** | `.xdmplugin` | Demonstrates UI tabs, toast notifications, status pills, and theme observation. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/ui-notification.xdmplugin) |
| **Reference SDK v2 Plugin** | `.xdmplugin` | Complete sample plugin demonstrating typed EventTopics and lifecycle methods. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/v2-sample-plugin.xdmplugin) |
| **Checksum Verifier Plugin** | `.xdmplugin` | Automated cryptographic post-download verification (MD5, SHA-1, SHA-256). | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/checksum-verifier.xdmplugin) |
| **Retro Hi-Fi Console Skin** | `.xdmskin` | Schema v3 deck chrome with LCD ticker, WindowShade toggle, LED bars, and scanlines. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/retro-hifi.xdmskin) |
| **Anime Sakura Studio Skin** | `.xdmskin` | Schema v3 cherry-blossom anime theme in dark &amp; light palettes with candy meters. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/anime-sakura.xdmskin) |
| **Steampunk Brass Works Skin** | `.xdmskin` | Schema v3 mahogany &amp; riveted brass bezel theme with pressure-gauge progress bars. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/steampunk-brass.xdmskin) |
| **Modern Aurora Frost Skin** | `.xdmskin` | Schema v3 centered frameless workspace with minimal controls and aurora glow bars. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/modern-aurora.xdmskin) |
| **Synthwave Outrun 1986 Skin** | `.xdmskin` | Schema v3 ultraviolet sunset laser grid with neon button outlines and scanlines. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/synthwave-outrun.xdmskin) |
| **Cyber Neon Skin** | `.xdmskin` | Verified Schema v2 custom skin package styling all 13 UI region slots. | [Download](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/cyber-neon.xdmskin) |

---

## 4. SHA-256 Checksums (`v1.4.0`, `v1.3.0`, `v1.2.0` &amp; `v1.1.0`)

Verify `v1.4.0` release assets against [`SHA256SUMS.txt`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/SHA256SUMS.txt) on the [`v1.4.0` GitHub Release](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.4.0):

<table class="checksum-table">
  <thead>
    <tr>
      <th style="width: 45%;">File Name (v1.4.0)</th>
      <th>SHA-256 Checksum</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>XDM-Enhanced-Setup-v1.4.0-win-x64.exe</strong></td>
      <td><code>da597b04f08a0d972e0bf5e4ff671bda99ef22144f1852bc286784b2014049a9</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-v1.4.0-android.apk</strong></td>
      <td><code>2320be06ac716bcdd5645fab72015402a70a62dae438b48406dd195e862f275b</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-v1.4.0-windows-x64.zip</strong></td>
      <td><code>c52c650b620dfa957b0486f02b5fbb513152d66bc9b387d21851dba003557cda</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.4.0-x64.msi</strong></td>
      <td><code>b8950c1fa4b9497ec9db050d7bb8cf4205237a20d6153343a23ce84c70230f1d</code></td>
    </tr>
    <tr>
      <td><strong>xdmsetup-1.4.0.msi</strong></td>
      <td><code>b8950c1fa4b9497ec9db050d7bb8cf4205237a20d6153343a23ce84c70230f1d</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.4.0-arm64.msi</strong></td>
      <td><code>641e158b12a4bda08f501a79ab6fd83e25efcd26896335f6e48713c3190ea8da</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-arm64.dmg</strong></td>
      <td><code>3f0bddd94febeb2eae0286715d9d29b6d3d14a8fafec4a38d944a70e62b5d1a8</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-x64.dmg</strong></td>
      <td><code>04faad215be71748340ed56417f5233feeef9c148f188583e594fc03fa521619</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.4.0_amd64.deb</strong></td>
      <td><code>d695c63833058f2bb59dcf12df19ea475d8034e113ca7f6e655f920e05951cc9</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.4.0_arm64.deb</strong></td>
      <td><code>450c5690f4e127e15cbbeb1f9954669fdf97818134ebcb444b0291cac44686c5</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-1.x86_64.rpm</strong></td>
      <td><code>04c446bd6411a9a9c09322d91c0230b6afe6d45c6477f11e5ee0122d19314415</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-1.aarch64.rpm</strong></td>
      <td><code>ce85868c4397cfbae0ae74d88aa9704eeab57a295d18240255c46dcd724fba9b</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-1-x86_64.pkg.tar.zst</strong></td>
      <td><code>2ab6584f29466cd3b917ef7653dbe76d61d041faced5bc49e5ead9f32646e2aa</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-1-aarch64.pkg.tar.zst</strong></td>
      <td><code>ab5f21cb12ec3d70a1d5279e96a716ebc1990022276b2d0cc115bf86cc51acb8</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-linux-x64.tar.gz</strong></td>
      <td><code>25a8c8efe5fbfc6b5a0d1d16d01edd73246fd51bba8b161335ada03b9b8a02de</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0-linux-arm64.tar.gz</strong></td>
      <td><code>88daa066c20aca4e9ede332fb29ed6d5a286693cb0a3b03403741f1bddcad3bb</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.4.0.jar</strong></td>
      <td><code>c9d95a896db7b9180899640985804d7069ad40632246895f662dab25405f9932</code></td>
    </tr>
    <tr>
      <td><strong>xdm-plugin-api-1.4.0.jar</strong></td>
      <td><code>2e9d6e53fd9960648f4aeddf71d5e8d541fe14f99f7ddd1900a0fb080661c87c</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Chromium-v1.4.0.zip</strong></td>
      <td><code>ea6fe918afb2c4bc821ce4bf2bb555048604bada609726aadc4995feb45b6f19</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Firefox-v1.4.0.xpi</strong></td>
      <td><code>be2b47c3ee469646950310c24db8782f07de337912e6132b904e6e14b6d0ce14</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Firefox-v1.4.0.zip</strong></td>
      <td><code>be2b47c3ee469646950310c24db8782f07de337912e6132b904e6e14b6d0ce14</code></td>
    </tr>
    <tr>
      <td><strong>retro-hifi.xdmskin</strong></td>
      <td><code>8db5f5a4c4968abd2d8bc021d93b6665f8408e11d8e6097ee60de74f80092a33</code></td>
    </tr>
    <tr>
      <td><strong>anime-sakura.xdmskin</strong></td>
      <td><code>262b909a917c624d6a66b97e4e37e8f7bc4e7ff5eafb9421ac309b0621f4a8df</code></td>
    </tr>
    <tr>
      <td><strong>steampunk-brass.xdmskin</strong></td>
      <td><code>807a3d116f8880faae8fc025097ae7f6ae1153975460e8ecdbca9d30a85b87c7</code></td>
    </tr>
    <tr>
      <td><strong>modern-aurora.xdmskin</strong></td>
      <td><code>ed41d8a69f247ce6c801185254091becc0b385de40ddd9849025e893bbac3155</code></td>
    </tr>
    <tr>
      <td><strong>synthwave-outrun.xdmskin</strong></td>
      <td><code>d0cf3e53e2b9adc7bc4b112a53013e499200185799fdbd3047a6d8f13532eeac</code></td>
    </tr>
    <tr>
      <td><strong>cyber-neon.xdmskin</strong></td>
      <td><code>ebbbea188f217c1a916ac5a1998c6817404e3485a801f57f159e90bf962382b5</code></td>
    </tr>
    <tr>
      <td><strong>ytdlp-downloader.xdmplugin</strong></td>
      <td><code>feaafa5d8e8ad2551ddf629ca7880ef06c282f992ead0f93e796f142150d6619</code></td>
    </tr>
    <tr>
      <td><strong>proxy-provider.xdmplugin</strong></td>
      <td><code>603b0188f2dadf8a41cab2f5e5ab3251ab97688059ec4bee83688a7adc89d5c2</code></td>
    </tr>
    <tr>
      <td><strong>vpn-status.xdmplugin</strong></td>
      <td><code>e4490047d8b240beeb3267f3c03abe91ca46ef1a9ee5161996d3c4fe6765ba16</code></td>
    </tr>
    <tr>
      <td><strong>ui-notification.xdmplugin</strong></td>
      <td><code>97194e499c8e6ed35f2ea4eded0f543aee6015854d0b8be2995d6200462df76f</code></td>
    </tr>
    <tr>
      <td><strong>v2-sample-plugin.xdmplugin</strong></td>
      <td><code>8172b4f22c046890a67014b6b9efdf38e18c3b8d179a07039bf2fc76ef7f37ef</code></td>
    </tr>
    <tr>
      <td><strong>checksum-verifier.xdmplugin</strong></td>
      <td><code>8e13741bb0598b3d89a8457355ea64f5991016950b351ae9e3aaa4af58a45318</code></td>
    </tr>
  </tbody>
</table>

### Previous Stable (`v1.3.0`)

Verify `v1.3.0` release assets against [`SHA256SUMS.txt`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.3.0/SHA256SUMS.txt) on the `v1.3.0` GitHub Release:

<table class="checksum-table">
  <thead>
    <tr>
      <th style="width: 45%;">File Name (v1.3.0)</th>
      <th>SHA-256 Checksum</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>XDM-Enhanced-Setup-v1.3.0-win-x64.exe</strong></td>
      <td><code>1380cb1dfc3f80e32a3cb49350b5590ab2736147d02336a2663561300f526e75</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-v1.3.0-windows-x64.zip</strong></td>
      <td><code>6222a9e1e64979796c3d38ca92d794d6f60ec480f94bc4bc6a1b45d6b789a996</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.3.0-x64.msi</strong></td>
      <td><code>250f680de66d4d1747f4e37770a66d1bc9d0bbe5719c61fb525d55ea8523cd28</code></td>
    </tr>
    <tr>
      <td><strong>xdmsetup-1.3.0.msi</strong></td>
      <td><code>250f680de66d4d1747f4e37770a66d1bc9d0bbe5719c61fb525d55ea8523cd28</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.3.0-arm64.msi</strong></td>
      <td><code>cea30e24454eb2838765322442c638d34f1d5ab595980b3af54aa142dff2e6f2</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-arm64.dmg</strong></td>
      <td><code>edaa20b02777c2baf058cf3e85e5489d0749b22101655d93762881775f31e88c</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-x64.dmg</strong></td>
      <td><code>32fbc182e3d876bfb4b84d2b5e1269e343deaf565d7565dcd9f2590cc0cd5477</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.3.0_amd64.deb</strong></td>
      <td><code>05badf90e6a62a2892ffe0eb713dbf8cf6ca5ac67e7b80be35d8957d3e78add1</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.3.0_arm64.deb</strong></td>
      <td><code>e85a5cb491ba1a273adf628fd3e825dd610f60cec322125f6e2cf5f41437e589</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-1.x86_64.rpm</strong></td>
      <td><code>d607a6e83f1b631885b8e51c1a85dc6d36524e5e9c46c4877669a84303b69ea4</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-1.aarch64.rpm</strong></td>
      <td><code>6c28f6485aa3ef9d89de1d39d0f0c56fb1b9d90dac257b3d49d9e6cf4c1243af</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-1-x86_64.pkg.tar.zst</strong></td>
      <td><code>c1f6a97dbb013a20eb237232656769f1c161b480cf389453c03c07f7172ee09d</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-1-aarch64.pkg.tar.zst</strong></td>
      <td><code>4266cda13f9c8ce508d47097a686ce06ad15a106d0c17f907e5f3b98aa528bc8</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-linux-x64.tar.gz</strong></td>
      <td><code>0ddd864278cd4b1bf13da73d746ff211ebee42f66b82867a4f371c02a3e37401</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0-linux-arm64.tar.gz</strong></td>
      <td><code>69b3a9f91bb45e14310939e1c13406bde9e4a333c3c35c152f799153c6d456fb</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.3.0.jar</strong></td>
      <td><code>399332988050e5fdb1871fa71c762dcf9a7296e6297664b7298b7e5b32c15d43</code></td>
    </tr>
    <tr>
      <td><strong>xdm-plugin-api-1.3.0.jar</strong></td>
      <td><code>5bdfb117ae7c233de7aec11df400e0bca4349ca8b91f113c3709472bfce6826a</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Chromium-v1.3.0.zip</strong></td>
      <td><code>6e31dbc427eb89afaa29b8a2083b3293ccae96d274e30afcc9e1d405072b4960</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Firefox-v1.3.0.xpi</strong></td>
      <td><code>67a089b34cec57d27724b37aa0ee3b5ca4f849c61cb6607383e1bee5859e228e</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Firefox-v1.3.0.zip</strong></td>
      <td><code>67a089b34cec57d27724b37aa0ee3b5ca4f849c61cb6607383e1bee5859e228e</code></td>
    </tr>
    <tr>
      <td><strong>retro-hifi.xdmskin</strong></td>
      <td><code>8db5f5a4c4968abd2d8bc021d93b6665f8408e11d8e6097ee60de74f80092a33</code></td>
    </tr>
    <tr>
      <td><strong>anime-sakura.xdmskin</strong></td>
      <td><code>262b909a917c624d6a66b97e4e37e8f7bc4e7ff5eafb9421ac309b0621f4a8df</code></td>
    </tr>
    <tr>
      <td><strong>steampunk-brass.xdmskin</strong></td>
      <td><code>807a3d116f8880faae8fc025097ae7f6ae1153975460e8ecdbca9d30a85b87c7</code></td>
    </tr>
    <tr>
      <td><strong>modern-aurora.xdmskin</strong></td>
      <td><code>ed41d8a69f247ce6c801185254091becc0b385de40ddd9849025e893bbac3155</code></td>
    </tr>
    <tr>
      <td><strong>synthwave-outrun.xdmskin</strong></td>
      <td><code>d0cf3e53e2b9adc7bc4b112a53013e499200185799fdbd3047a6d8f13532eeac</code></td>
    </tr>
    <tr>
      <td><strong>cyber-neon.xdmskin</strong></td>
      <td><code>ebbbea188f217c1a916ac5a1998c6817404e3485a801f57f159e90bf962382b5</code></td>
    </tr>
    <tr>
      <td><strong>ytdlp-downloader.xdmplugin</strong></td>
      <td><code>feaafa5d8e8ad2551ddf629ca7880ef06c282f992ead0f93e796f142150d6619</code></td>
    </tr>
    <tr>
      <td><strong>proxy-provider.xdmplugin</strong></td>
      <td><code>603b0188f2dadf8a41cab2f5e5ab3251ab97688059ec4bee83688a7adc89d5c2</code></td>
    </tr>
    <tr>
      <td><strong>vpn-status.xdmplugin</strong></td>
      <td><code>e4490047d8b240beeb3267f3c03abe91ca46ef1a9ee5161996d3c4fe6765ba16</code></td>
    </tr>
    <tr>
      <td><strong>ui-notification.xdmplugin</strong></td>
      <td><code>97194e499c8e6ed35f2ea4eded0f543aee6015854d0b8be2995d6200462df76f</code></td>
    </tr>
    <tr>
      <td><strong>v2-sample-plugin.xdmplugin</strong></td>
      <td><code>8172b4f22c046890a67014b6b9efdf38e18c3b8d179a07039bf2fc76ef7f37ef</code></td>
    </tr>
    <tr>
      <td><strong>checksum-verifier.xdmplugin</strong></td>
      <td><code>8e13741bb0598b3d89a8457355ea64f5991016950b351ae9e3aaa4af58a45318</code></td>
    </tr>
  </tbody>
</table>

### Previous Stable (`v1.2.0`)

Verify `v1.2.0` release assets against [`SHA256SUMS.txt`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.2.0/SHA256SUMS.txt) on the `v1.2.0` GitHub Release:

<table class="checksum-table">
  <thead>
    <tr>
      <th style="width: 45%;">File Name (v1.2.0)</th>
      <th>SHA-256 Checksum</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>XDM-Enhanced-Setup-v1.2.0-win-x64.exe</strong></td>
      <td><code>66085730c6974d8b9fe446e765cf2bb4cadb084141016c32b02a7f33697a782c</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-v1.2.0-windows-x64.zip</strong></td>
      <td><code>f13bbba5c3c7aba67ab6ea42d901745b9a1afb215ea89fcf6d56dc4b0a7392fd</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.2.0-x64.msi</strong></td>
      <td><code>b7aa6922f5739b6d91864f24b349cf1ea922ea903c0d88cdb92f9c7e938e8d98</code></td>
    </tr>
    <tr>
      <td><strong>xdmsetup-1.2.0.msi</strong></td>
      <td><code>b7aa6922f5739b6d91864f24b349cf1ea922ea903c0d88cdb92f9c7e938e8d98</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.2.0-arm64.msi</strong></td>
      <td><code>af74795226fa79988d12994872eb1b4dec6b3a23ced5b55c01fdb6e6663dda87</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-arm64.dmg</strong></td>
      <td><code>5491c6f498653186320194d798be2289de56b455e664876c20dabf5d5c8d5910</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-x64.dmg</strong></td>
      <td><code>1c6457974ed90c314bce97c6ba9802ef18f7ffa7d28a6cc60e9f6a5663349cdc</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.2.0_amd64.deb</strong></td>
      <td><code>9e74190b1c7e8ed1c889d49897d08d9b518d4a28ee449e92f01b19d184917080</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.2.0_arm64.deb</strong></td>
      <td><code>64d95fdc316b79c7b4c45aa037c23c166d306289c150de4392ec4d9cfb7229e2</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-1.x86_64.rpm</strong></td>
      <td><code>672de2a3c63a5b29788c2aa01aaffc0ca556d83afb5d0ef3d8a4326fc3c1f760</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-1.aarch64.rpm</strong></td>
      <td><code>0a8e8bd1fda77674b02927eb6b82809c2356887f0a4023e0da555287dc541d39</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-1-x86_64.pkg.tar.zst</strong></td>
      <td><code>0141892bc9ef7a3af1eb95548c8bb06c868050eebc02a638dec9a7ee01c72c2f</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-1-aarch64.pkg.tar.zst</strong></td>
      <td><code>30fd4faccd5683239d5a697c54e173a7528870f27b961544802c8ccb5c5da246</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-linux-x64.tar.gz</strong></td>
      <td><code>349416b0eefa72a54f52e0a047a235116683e52f2ad483590cbd50344cc63f0a</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0-linux-arm64.tar.gz</strong></td>
      <td><code>b257770603a1833daf7a77ebdeffe9f0d7276e785f14771c877255368322e900</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.2.0.jar</strong></td>
      <td><code>8b64d7c62d61a97e210700f71ecd759a7549e41273b18ed13d1d1d6c2d22f25b</code></td>
    </tr>
    <tr>
      <td><strong>xdm-plugin-api-1.2.0.jar</strong></td>
      <td><code>9627829ea3f499f4d7d125e61111535ce8ec1347ff0e8d3ca3a6546adac92400</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Chromium-v1.2.0.zip</strong></td>
      <td><code>b384768b277f28d5c1727ae5303466ac5a59e7ef63e25eccddc81c07a25fbc7e</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Firefox-v1.2.0.xpi</strong></td>
      <td><code>e0b56e616a53ee008292040a98b65edaeef1e65e271198119ecbef05d4512e6d</code></td>
    </tr>
    <tr>
      <td><strong>retro-hifi.xdmskin</strong></td>
      <td><code>5e833a5e2fa403f0d602946442c64218f0e18f23ac995a178ded74f21c1b59f0</code></td>
    </tr>
    <tr>
      <td><strong>anime-sakura.xdmskin</strong></td>
      <td><code>43c3332d72db84025b5271682da4d628b88f992c040942b511dc7e9a831999bd</code></td>
    </tr>
    <tr>
      <td><strong>steampunk-brass.xdmskin</strong></td>
      <td><code>5c59e99971066a25e7998fd3923be8c99f9f5f78b8e9640004f2eb002d0d8cf1</code></td>
    </tr>
    <tr>
      <td><strong>modern-aurora.xdmskin</strong></td>
      <td><code>cdc94af5313fc58331343879540a3e641018541c91f21318b6bd8abfbcc0bbdf</code></td>
    </tr>
    <tr>
      <td><strong>synthwave-outrun.xdmskin</strong></td>
      <td><code>88e38ffab4a392faa3f28925b6c5b1b456444e321922713aacf223d534278bca</code></td>
    </tr>
    <tr>
      <td><strong>cyber-neon.xdmskin</strong></td>
      <td><code>684d2ff6bb77c337ab93b34347100e40a4b8c6b3800fb29c8bc16d47e0bb1e23</code></td>
    </tr>
    <tr>
      <td><strong>checksum-verifier.xdmplugin</strong></td>
      <td><code>e5abfa34e8b18f3bff45f835edbecfc838e4089050df729b81a54a6933f672ee</code></td>
    </tr>
    <tr>
      <td><strong>proxy-provider.xdmplugin</strong></td>
      <td><code>dd83ff8bc27adc4615ac928ba7ef4eeb8080c6a3996c8ab43281c6ec1a29ea22</code></td>
    </tr>
    <tr>
      <td><strong>ui-notification.xdmplugin</strong></td>
      <td><code>5d252e11b9a56de2830913d5e4320ef8437e63ffd607a5d6b67202c24926bcc6</code></td>
    </tr>
    <tr>
      <td><strong>v2-sample-plugin.xdmplugin</strong></td>
      <td><code>a8190202d94c06c1fc5119102278bd1e097e12ef281170515980d1765c7c1195</code></td>
    </tr>
    <tr>
      <td><strong>vpn-status.xdmplugin</strong></td>
      <td><code>62406b0fa6b30ec08b941ac1223149d083013e98e1cc869f5cd0aabff7dbfec4</code></td>
    </tr>
    <tr>
      <td><strong>ytdlp-downloader.xdmplugin</strong></td>
      <td><code>bde0b6288b4b695779605ecd8f44c32f96080d9363c4c9c1b31cdca94bd70dd8</code></td>
    </tr>
  </tbody>
</table>

### Historical Verified Checksums (`v1.1.0`)

[`SHA256SUMS.txt`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.1.0/SHA256SUMS.txt) on the `v1.1.0` GitHub Release:

<table class="checksum-table">
  <thead>
    <tr>
      <th style="width: 45%;">File Name</th>
      <th>SHA-256 Checksum</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>XDM-Enhanced-Setup-v1.1.0-win-x64.exe</strong></td>
      <td><code>32a07432de279420934fad99c324ce65e23d402c33a2ef1e958364373373c4fa</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-v1.1.0-windows-x64.zip</strong></td>
      <td><code>24caf7a59901e9c46747d6ff6dd83de4216b8016f5c0fc12ea8ddbbd13831418</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.1.0-x64.msi</strong></td>
      <td><code>07e8c18dc0c7b13f241b5a45d5141b0b75a15789dcf5f04a1032f9c408cff88c</code></td>
    </tr>
    <tr>
      <td><strong>xdm-1.1.0-arm64.msi</strong></td>
      <td><code>c465e72b833bb3f5b0f940c9d1eef740d964502f0c745dd7de6a5c6a31f02a22</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-arm64.dmg</strong></td>
      <td><code>4897a8a4b6800bcbb8f45443cf5346ff203d3a9f20c89cf6b6fe8735478d0252</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-x64.dmg</strong></td>
      <td><code>75ef36ad1a9837811cd23e740411b78e91da7dd26e0b1a64765101c1fbb76646</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.1.0_amd64.deb</strong></td>
      <td><code>e6f6af843acc3f3d67e639d7b64e9967ddecfce6e5ef5599f159b89acbf5bb16</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app_1.1.0_arm64.deb</strong></td>
      <td><code>f44d84357ed7c62e6b2b808e5bc90c474f741d3ed1c52bf0b026223024a81f0a</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-1.x86_64.rpm</strong></td>
      <td><code>e660e4368da461b0013d8b03a24c5cde603a7e6f4a9c423534e8cc6f4ebc5df1</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-1.aarch64.rpm</strong></td>
      <td><code>018d85134edd64b00641cec17d85e8daa948e74dac7c1eb9e9b5d7aed8e8f693</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-1-x86_64.pkg.tar.zst</strong></td>
      <td><code>06ddb88e6859361bc7aca6fe7148d1029120e563a22068809ed10091cc79c025</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-1-aarch64.pkg.tar.zst</strong></td>
      <td><code>5f448dd18c2f795cce362e8c3f4b2cd9b4b58ac981fbbd9c4aa8ca20c692d566</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-linux-x64.tar.gz</strong></td>
      <td><code>1e99116c3e5d22d0500dcb26b980039c0538b267d527d68ea98badaff7ed0794</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0-linux-arm64.tar.gz</strong></td>
      <td><code>4fa802b7b790d86c605e62058c21597580d5baa3c4b1f5eef46c4fb33ac63c5b</code></td>
    </tr>
    <tr>
      <td><strong>xdm-app-1.1.0.jar</strong></td>
      <td><code>6e0a23347d95187dee7f7f0883d1c55f3c778d7ba7e16b12125015474e5e19ff</code></td>
    </tr>
    <tr>
      <td><strong>xdm-plugin-api-1.1.0.jar</strong></td>
      <td><code>42edba3f3895853bca0e2450aa2355d2646f6e7f8de2debd1f7690b4830e58ea</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Chromium-v1.1.0.zip</strong></td>
      <td><code>884993cd0acd8b95543532b695dc3a9191294e20d594cbbad3dfcef5de166f0e</code></td>
    </tr>
    <tr>
      <td><strong>XDM-Enhanced-Extension-Firefox-v1.1.0.xpi</strong></td>
      <td><code>b178768eca3835a483ccdddd5d3a2610827124cb78b24eefdaaac685a99a7814</code></td>
    </tr>
  </tbody>
</table>

### Verifying Checksums Locally

```powershell
# On Windows (PowerShell)
Get-FileHash -Algorithm SHA256 .\XDM-Enhanced-Setup-v1.4.0-win-x64.exe
Get-FileHash -Algorithm SHA256 .\XDM-Enhanced-v1.4.0-android.apk

# On Linux / macOS (Terminal)
sha256sum XDM-Enhanced-Setup-v1.4.0-win-x64.exe
```

---

## 5. Previous Stable Channel (`v1.0.2`)

For users referencing the prior `v1.0.2` baseline:

| Package | Format | File Size | Download Link |
|:---|:---:|:---:|:---:|
| **Windows Setup** | `.exe` | 64.0 MB | [Download Setup .EXE](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.0.2/XDM-Enhanced-Setup-v1.0.2-win-x64.exe) |
| **Windows Portable** | `.zip` | 74.8 MB | [Download Portable .ZIP](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.0.2/XDM-Enhanced-v1.0.2-windows-x64.zip) |
| **Universal Fat JAR** | `.jar` | 95.1 MB | [Download App .JAR](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.0.2/xdm-app-1.0.2.jar) |
| **Chromium Extension** | `.zip` | 104 KB | [Download Extension](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.0.2/XDM-Enhanced-Extension-Chromium-v1.0.2.zip) |
| **Firefox Add-on** | `.xpi` | 101 KB | [Download Add-on](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.0.2/XDM-Enhanced-Extension-Firefox-v1.0.2.xpi) |

---

## 6. Previous Releases &amp; Source Archives

All historical builds from `v1.0.0-beta.1` through `v1.1.0-beta.1` are maintained on the [GitHub Releases Repository](https://github.com/jakepanlilio2000/XDM-Enhanced/releases).
