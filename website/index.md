---
layout: home

hero:
  name: "XDM Enhanced"
  text: "High-Speed, Modular Download Acceleration"
  tagline: "An independent open-source download manager for Windows, macOS, Linux, and Android. Dynamic segment acceleration, open-source BitTorrent 2.0, ad-blocking Android browser, FlatLaf custom skins, and decoupled Java plugins."
  image:
    src: /assets/site/branding/xdm-logo.svg
    alt: XDM Enhanced Logo
  actions:
    - theme: brand
      text: Download v1.4.0 (Stable)
      link: /downloads
    - theme: alt
      text: Release Notes
      link: /releases
    - theme: alt
      text: Documentation & Guides
      link: /docs/
    - theme: alt
      text: View Source on GitHub
      link: https://github.com/jakepanlilio2000/XDM-Enhanced

features:
  - icon: ⚡
    title: Dynamic Multi-Segment Engine
    details: Splits HTTP/HTTPS downloads into concurrent streams, pre-allocates file storage, and reassembles chunks without post-download secondary copy overhead.
  - icon: 🧲
    title: Native BitTorrent 2.0 & Magnets
    details: Powered by libtorrent4j with DHT/PEX peer discovery, background magnet metadata resolution, interactive file tree filtering, and piece rechecking.
  - icon: 🎨
    title: Schema v3 Custom Window & Widget Skins
    details: Choose modern FlatLaf, 1:1 Original XDM (subhra74/xdm), or Schema v3 .xdmskin packages with custom titlebars, compact WindowShade collapse, beveled frames, custom progress meters, and wallpapers.
  - icon: 🧩
    title: Modular Plugin SDK v2
    details: Extensible public Java API (API 1.1.0, SDK v2 SPIs) with download engines, proxy profile providers, VPN telemetry listeners, typed event bus, and quarantined safe mode.
  - icon: 🌐
    title: Companion Browser Extensions
    details: Non-intrusive Manifest V3 (Chromium) and V2 (Firefox) extensions with local loopback verification (127.0.0.1:8597) and floating HTML5 media sniffer.
  - icon: 📱
    title: XDM Enhanced for Android
    details: Native Android 7.0+ client with built-in ad-blocking WebView browser, HLS/DASH video capture, open-source libtorrent4j BitTorrent, HTTP auth prompts, SHA-256/MD5 checksum verification, and per-download speed limits.
  - icon: 🛡️
    title: Privacy & Zero Pre-Download Guarantee
    details: Zero telemetry on desktop and Android. User-controlled clipboard monitoring strictly discards non-URLs, passwords, and tokens, and preflight only reads HTTP HEAD.
---

<div class="card-box" style="margin: 2rem 0; border-left: 4px solid var(--vp-c-brand-1);">
  <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 1rem;">
    <div>
      <span class="badge-pill badge-verified">Latest Stable</span>
      <strong style="margin-left: 0.5rem; font-size: 1.05rem;">XDM Enhanced v1.4.0 is Released</strong>
      <p style="margin: 0.25rem 0 0 0; color: var(--vp-c-text-2); font-size: 0.9rem;">
        Introduces XDM Enhanced for Android (with built-in ad-blocking browser and open-source libtorrent4j BitTorrent), desktop HTTP Digest auth, preview while downloading, per-download speed limits, page &lt;track&gt; subtitles, and updated Chromium 3.7.0 / Firefox 1.3.0 extensions.
      </p>
    </div>
    <div style="display: flex; gap: 0.75rem;">
      <AppLink href="/downloads" class="btn-primary" style="font-size: 0.875rem; padding: 0.5rem 1rem;">Get Downloads</AppLink>
      <AppLink href="/releases" class="btn-secondary" style="font-size: 0.875rem; padding: 0.5rem 1rem;">Release Notes</AppLink>
    </div>
  </div>
</div>

## Runtime Application Previews

Every preview below is a **verified runtime capture** from **XDM Enhanced v1.4.0** across both Desktop and Android:

### Desktop Application (Windows, macOS & Linux)

<div style="margin: 1.25rem 0 2rem; border: 1px solid var(--vp-c-divider); border-radius: 12px; overflow: hidden; background: #0f172a; box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);">
  <img 
    src="/assets/site/screenshots/real/main-window-dark.png" 
    alt="XDM Enhanced v1.4.0 Desktop Main Window running in Dark Theme showing categorized transfer list"
    style="width: 100%; height: auto; display: block;"
    loading="lazy"
  />
  <div style="padding: 0.85rem 1.25rem; background: var(--vp-c-bg-soft); display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 0.75rem; font-size: 0.85rem; color: var(--vp-c-text-2);">
    <span><span class="badge-pill badge-verified">Verified Runtime Capture</span> Desktop v1.4.0 in FlatLaf Dark Theme with active HTTP, HLS &amp; BitTorrent transfers</span>
    <AppLink href="/screenshots" style="color: var(--vp-c-brand-1); font-weight: 600;">Browse All 50 Screenshots &rarr;</AppLink>
  </div>
</div>

### Android Application (Android 7.0+)

<div class="xdm-android-strip">
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-downloads-dark.png" alt="XDM Enhanced Android Downloads Queue in Dark Mode" loading="lazy" />
    <span>Segmented Downloads Queue</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-browser-dark.png" alt="XDM Enhanced Android Built-in Ad-Blocking Browser" loading="lazy" />
    <span>Ad-Blocking Browser</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-torrent-dialog.png" alt="XDM Enhanced Android BitTorrent File Selection Dialog" loading="lazy" />
    <span>BitTorrent File Selection</span>
  </div>
  <div class="xdm-android-shot">
    <img src="/assets/site/screenshots/android/android-checksum-sheet.png" alt="XDM Enhanced Android On-Device SHA-256 and MD5 Checksum Verifier" loading="lazy" />
    <span>SHA-256 &amp; MD5 Verifier</span>
  </div>
</div>

<div style="text-align: center; margin: -0.5rem 0 2rem;">
  <AppLink href="/screenshots" class="btn-secondary" style="font-size: 0.9rem; padding: 0.6rem 1.25rem;">
    Open Full Interactive Desktop, Skin &amp; Android Gallery (50 Captures) &rarr;
  </AppLink>
</div>

## Quick Installation & Platform Matrix

XDM Enhanced ships native installers and bundles for Windows, macOS, Linux, and Android, plus a universal Java 25 JAR:

<div class="feature-grid">
  <div class="download-card primary-card">
    <div>
      <span class="badge-pill badge-verified">Official Windows Package</span>
      <h3 style="margin-top: 0.75rem;">Windows Setup (x64)</h3>
      <p>Modern NSIS installer with bundled Liberica JDK 25.0.5.1 runtime, AppCDS startup acceleration, system tray integration, start menu shortcuts, and auto-registration.</p>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Setup-v1.4.0-win-x64.exe" class="btn-primary" style="width: 100%; box-sizing: border-box;">Download Setup .EXE</a>
      <div style="margin-top: 0.5rem; text-align: center; font-size: 0.8rem; color: var(--vp-c-text-3);">
        Supports Windows 10 & 11 (64-bit)
      </div>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-verified">New — Mobile Client</span>
      <h3 style="margin-top: 0.75rem;">Android App (.APK)</h3>
      <p>Universal APK for Android 7.0+ with built-in ad-blocking browser, HLS/DASH video sniffer, open-source <code>libtorrent4j</code> BitTorrent, checksum verifier, and queue controls.</p>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-v1.4.0-android.apk" class="btn-primary" style="width: 100%; box-sizing: border-box;">Download Android .APK</a>
      <div style="margin-top: 0.5rem; text-align: center; font-size: 0.8rem; color: var(--vp-c-text-3);">
        <AppLink href="/docs/android">Android Guide &rarr;</AppLink>
      </div>
    </div>
  </div>

  <div class="download-card">
    <div>
      <span class="badge-pill badge-stable">Universal Binary</span>
      <h3 style="margin-top: 0.75rem;">Universal Application JAR</h3>
      <p>Platform-agnostic executable JAR for Linux, macOS, and BSD systems with an existing 64-bit Java 25 runtime.</p>
    </div>
    <div style="margin-top: 1.25rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/xdm-app-1.4.0.jar" class="btn-secondary" style="width: 100%; box-sizing: border-box;">Download App .JAR</a>
      <div style="margin-top: 0.5rem; text-align: center; font-size: 0.8rem; color: var(--vp-c-text-3);">
        Requires 64-bit Java 25
      </div>
    </div>
  </div>
</div>

<div style="text-align: center; margin: 2rem 0;">
  <AppLink href="/downloads" class="btn-secondary" style="padding: 0.75rem 1.5rem; font-size: 0.95rem; text-align: center;">
    View All Downloads, Extensions & SHA-256 Checksums &rarr;
  </AppLink>
</div>
