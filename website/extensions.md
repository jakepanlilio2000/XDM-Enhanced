# Browser Extensions & Integration

The **XDM Enhanced Companion Extension** enables automatic link capture, video streaming sniffer integration, and one-click batch queuing between your browser and the desktop client.

---

## 1. Supported Browsers

<div class="feature-grid">
  <div class="card-box">
    <h3>Google Chrome & Chromium</h3>
    <p>Supports Google Chrome, Brave, Microsoft Edge, Opera, Vivaldi, and Arc. Implemented using <strong>Manifest V3 (v3.7.0)</strong> with service-worker event routing and page <code>&lt;track&gt;</code> subtitle capture.</p>
    <div style="margin-top: 1rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Extension-Chromium-v1.4.0.zip" class="btn-primary" style="font-size: 0.85rem;">Download Chromium Extension</a>
    </div>
  </div>

  <div class="card-box">
    <h3>Mozilla Firefox</h3>
    <p>Supports Mozilla Firefox (109+), LibreWolf, Floorp, Waterfox, and Firefox ESR. Implemented using <strong>Manifest V2 (v1.3.0)</strong> (release <code>.xpi</code> builds are currently unsigned) for broad media streaming and <code>&lt;track&gt;</code> subtitle compatibility.</p>
    <div style="margin-top: 1rem;">
      <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Extension-Firefox-v1.4.0.xpi" class="btn-primary" style="font-size: 0.85rem;">Download Firefox Add-on (.XPI)</a>
    </div>
  </div>
</div>

---

## 2. Installation Walkthrough

### Chromium Browsers (Chrome, Edge, Brave, etc.)

1. Download [`XDM-Enhanced-Extension-Chromium-v1.4.0.zip`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Extension-Chromium-v1.4.0.zip).
2. Unzip the archive into a permanent folder (e.g., `Documents\XDM-Extension`).
3. Open your browser and navigate to `chrome://extensions` (or `edge://extensions`).
4. Enable **Developer mode** using the toggle in the top-right corner.
5. Click **Load unpacked** and select the unzipped directory.
6. The XDM Enhanced icon will appear in your extensions toolbar. Pin it for quick access.

### Mozilla Firefox

> [!NOTE]
> Release `.xpi` packages are currently **unsigned**. Standard Firefox releases block unsigned add-ons; use **Firefox Developer Edition**, **Nightly**, or **ESR** (with `xpinstall.signatures.required = false`), or load temporarily in any Firefox via `about:debugging#/runtime/this-firefox` → **Load Temporary Add-on…**.

1. Download [`XDM-Enhanced-Extension-Firefox-v1.4.0.xpi`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/XDM-Enhanced-Extension-Firefox-v1.4.0.xpi).
2. In Firefox Developer Edition/Nightly/ESR, navigate to `about:addons`, click the gear icon (⚙️), and choose **Install Add-on From File...** (or load temporarily in `about:debugging`).
3. Select the downloaded `.xpi` file and confirm the permission prompt.

---

## 3. Architecture & Privacy Guarantees

```
[ Web Browser ]
      │
      ├── Browser Extension (Isolated MV3 / MV2 Sandbox)
      │         │
      │         └── Local HTTP Handshake (http://127.0.0.1:8597)
      │                   │
      │                   ├── GET  /sync       (Health check & settings sync)
      │                   ├── POST /download   (Send captured download URL)
      │                   ├── POST /media      (Send streaming video streams)
      │                   └── POST /track      (Send page <track> subtitles)
      ▼
[ Desktop Application ]
```

### Localhost Only Guarantee
- **Zero Cloud Communication:** The extension communicates exclusively with `127.0.0.1:8597` on your local computer. No browsing history, page contents, cookies, or download metadata are ever transmitted to any third-party or remote telemetry server.
- **DNS Rebinding Defense:** The desktop server validates the `Host` and `Origin` headers of all incoming HTTP requests. Any connection attempting DNS rebinding or origin spoofing receives an immediate `403 Forbidden` response.
- **Transient Memory Storage:** Captured media streams and URLs are held in browser extension memory only while the active tab is open.

---

## 4. Permissions Audit

The extensions request only the permissions declared in their `manifest.json` files:

| Permission | Browser | Purpose | Privacy Impact |
|:---|:---:|:---|:---|
| `downloads` | Chromium | Intercepts browser-initiated downloads to hand them off to XDM Enhanced. | Evaluated locally; no external transmission. |
| `tabs` | Firefox | Tracks active tab context for media grouping and per-tab cleanup. | Local tab metadata only. |
| `cookies` | Both | Forwards session cookies for the target download host to the local desktop app so authenticated downloads succeed. | Passed only over `127.0.0.1:8597` to the host app. |
| `webRequest` (`webRequestBlocking` on Firefox) | Both | Detects downloadable responses and adaptive streaming manifests (HLS/DASH). | Evaluated locally; no external transmission. |
| `contextMenus` (`menus` on Firefox) | Both | Adds "Download with XDM Enhanced" entries to right-click menus. | Passive menu trigger. |
| `storage` | Both | Saves user preferences (e.g. excluded hosts, video button settings). | Stored in local browser storage. |
| `alarms` | Chromium | Schedules periodic reconnect/health-check wakeups for the MV3 service worker. | Local timer only. |
| `scripting` | Chromium | Supports bulk link extraction and content-script interaction. | Executed locally on user action. |
| `*://*/*` (host permission) | Both | Enables media detection and floating video button injection on HTTP/HTTPS pages. | Strictly local analysis; only communicates with `127.0.0.1:8597`. |

---

## 5. Troubleshooting Connectivity

If your extension displays a red **"Disconnected"** status:
1. Ensure XDM Enhanced desktop application is running in your taskbar / system tray.
2. Open the extension popup and click **Recheck Connection**.
3. If unresolved, consult the comprehensive [Troubleshooting & Diagnostics Guide](/troubleshooting) for self-repair steps.

