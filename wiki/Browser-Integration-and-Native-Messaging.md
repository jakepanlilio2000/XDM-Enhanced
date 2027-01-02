# Browser Integration & Loopback Protocol Technical Overview

Technical architecture and protocol specifications for the local HTTP loopback server (`127.0.0.1:8597`) and `xdm-app://` URL protocol handler connecting companion browser extensions with the **XDM Enhanced** desktop application.

> **Note:** XDM Enhanced does **not** use binary `stdio` native messaging hosts (`NativeMessagingHosts`). All browser-to-desktop communication uses loopback HTTP and OS-level `xdm-app://` protocol registration.

---

## 1. Communication Architecture

```
[ Browser Extension (Chromium MV3 / Firefox MV2) ]
          │
          ├── Loopback HTTP Bridge (http://127.0.0.1:8597)
          │     ├── GET  /sync       (Health check, ConfigDto snapshot, version check)
          │     ├── POST /poll       (Long-poll event channel for live updates)
          │     ├── POST /download   (Send captured URL, cookies, and headers)
          │     ├── POST /batch      (Send bulk links up to 5,000 items / 64 MB body)
          │     ├── POST /media      (Send detected HLS/DASH/video stream metadata)
          │     ├── POST /track      (Send page <track> subtitle labels and text)
          │     ├── POST /vid        (Pick a captured video item to download)
          │     └── POST /preview    (Fetch MP4 keyframes for popup WebCodecs preview)
          │
          └── Application Launch Protocol (xdm-app://)
                └── Launches or activates the desktop app when not running
```

Port `8597` also serves as XDM Enhanced's process-wide single-instance lock (`BrowserIntegration.acquire`): a second launch probes `GET /sync` and sends `POST /show` with its launch arguments instead of fighting for the port.

---

## 2. Local Loopback HTTP Specification (`BrowserIntegration.kt`)

- **Bind Address:** `http://127.0.0.1:8597` (`Proxy.NO_PROXY` for inter-process handoff).
- **DNS Rebinding & Origin Security (`RequestFilter`):**
  - `Host` must be `127.0.0.1:8597` or `localhost:8597`; any other host receives `403 Forbidden`.
  - If an `Origin` header is present, it must begin with `chrome-extension://`, `moz-extension://`, `extension://`, or `safari-web-extension://`; web-page origins receive `403 Forbidden`. Requests without `Origin` (e.g. `GET /sync` from local diagnostic tools) are allowed.
  - State-changing paths (`/download`, `/media`, `/vid`, `/batch`, `/clear`, `/clear-tab`, `/tab-update`, `/show`, `/poll`, `/preview`, `/shutdown`) require `POST`; other HTTP methods receive `405 Method Not Allowed`.
  - Body limit is `64 MB` on `/batch` (`MAX_BATCH_BODY_BYTES`) and `HttpParser.DEFAULT_MAX_BODY_BYTES` on all other routes.

### Key Endpoints

#### `GET /sync`
Returns the current `ConfigDto` snapshot with `Cache-Control: max-age=0, no-cache, must-revalidate`:

```json
{
  "enabled": true,
  "fileExts": ["ZIP", "RAR", "EXE", "ISO", "MP4", "MKV"],
  "blockedHosts": ["*.example.invalid"],
  "requestFileExts": ["MP4", "MKV", ".SRT"],
  "mediaTypes": ["video/", "audio/"],
  "matchingHosts": [],
  "videoList": [
    {
      "id": "123456789",
      "text": "sample.mp4",
      "info": "MP4 1080p",
      "tabId": "1",
      "previewable": true,
      "subtitle": false,
      "badge": null,
      "resolution": "1080p",
      "format": "MP4",
      "streamType": "HLS",
      "estimatedSize": "45 MB",
      "hasAudio": true,
      "frameRate": "30",
      "playlistCaptured": true,
      "playlistHint": "Playlist captured"
    }
  ],
  "version": 12,
  "instanceId": "8f1c...",
  "appVersion": "1.4.0"
}
```

#### `POST /poll`
Accepts `{ "clientId": "...", "version": 12 }`. Blocks until configuration or video list state changes (returns `200 OK` with `ConfigDto`), XDM exits (returns `200 OK` with `{"bye":true}`), or the wait times out (`204 No Content`).

#### `POST /download`, `POST /media`, `POST /vid`, `POST /batch`
- `/download` forwards an `ExtensionMessage` (single URL, headers/cookies, or `magnet:` URI) to the New Download flow.
- `/media` records detected media items and optional `manifestBody` text (up to `1,048,576` characters).
- `/vid` triggers download of a tracked video item by ID.
- `/batch` accepts a `BatchMessage` (`tabUrl`, `tabTitle`, `userAgent`, `referer`, `groups[]`) up to `5,000` unique HTTP(S) links.

#### Utility & Lifecycle Endpoints
- `POST /clear`, `POST /clear-tab`, `POST /tab-update`: Manage captured media tracker entries per tab.
- `POST /preview`: Returns WebCodecs-ready MP4 keyframe preview data (`PreviewDto`) for a captured video ID.
- `POST /show`: Accepts `{"args": [...]}` from a second XDM launch and raises the running window (or handles `--shutdown`/`--exit`/`--quit`).
- `POST /shutdown`: Responds `{"status":"shutting_down"}` and triggers graceful shutdown.

---

## 3. Application Launch Protocol (`xdm-app://`) & Extension IDs

### Per-User Protocol Handler Registration

| Operating System | Registration Mechanism |
|:---|:---|
| **Windows** | `HKCU\Software\Classes\xdm-app\shell\open\command` (no admin elevation required) |
| **Linux** | `~/.local/share/applications/xdm-app.desktop` with `MimeType=x-scheme-handler/xdm-app` |
| **macOS** | App bundle URL scheme (`CFBundleURLTypes`) in `/Applications/XDM Enhanced.app` |

### Companion Extension Metadata

| Browser Family | Manifest Version | Extension Identifier / Min Version |
|:---|:---:|:---|
| **Chromium** (Chrome, Edge, Brave, Opera, Vivaldi, Arc) | MV3 | `minimum_chrome_version: "103"`, `version: "3.7.0"`, `version_name: "1.4.0"` |
| **Firefox** (Firefox, Floorp, Zen, LibreWolf, Waterfox) | MV2 | Gecko ID: `xdm-enhanced-browser-monitor@jakepanlilio2000.github.io`, `strict_min_version: "109.0"`, `version: "1.3.0"` |

---

## 4. Desktop Self-Repair Implementation (`BrowserIntegrationRepair.kt`)

Invoked via **Settings > Browser > Repair Integration**, the repair utility performs safe per-user checks without modifying browser policies or installing unsigned extensions:
1. Probes TCP connectivity on `127.0.0.1:8597` and sends `GET /sync` to confirm an XDM Enhanced response (`instanceId` / `enabled`).
2. Checks `xdm-app://` protocol registration (`HKCU\Software\Classes\xdm-app` on Windows, `xdm-app.desktop` on Linux, app bundle registration on macOS).
3. Reports browsers that checked in within the last 60 seconds (`BrowserIntegration.isConnected`).
4. On Windows, re-registers `HKCU\Software\Classes\xdm-app` via `WindowsAssociations.registerProtocol()` with zero admin elevation.

---

## Related Developer Articles

* Authoritative troubleshooting guide: [`docs/BROWSER_CONNECTION_TROUBLESHOOTING.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/BROWSER_CONNECTION_TROUBLESHOOTING.md).
* [[Architecture Overview|Architecture-Overview]]: Subsystem boundaries.
* [[Browser Extension Setup|Browser-Extension-Setup]]: User installation walkthrough.
* [[Browser Extension Disconnected|Browser-Extension-Disconnected]]: End-user troubleshooting steps.

