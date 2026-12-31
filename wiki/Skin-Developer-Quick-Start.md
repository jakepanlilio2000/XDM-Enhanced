# Skin Developer Quick Start

Learn how to create, package, and test your own custom theme package (`.xdmskin`) for **XDM Enhanced**.

---

## 1. Prerequisites

- XDM Enhanced desktop client installed ([[Installation Guide|Installation-Guide]]).
- Any standard ZIP compression tool or terminal (`zip`).
- A text editor (e.g. VS Code, Notepad) and image editing software.

---

## 2. Directory Layout of an `.xdmskin` Package

Create a local project folder named `my-custom-skin/` with the following structure:

```
my-custom-skin/
├── skin.json                   # Theme metadata & color tokens (Required)
├── backgrounds/                # Wallpaper images
│   ├── main-window.png         # Main window background
│   └── modal-backdrop.png      # Modal dialog backdrop
└── icons/                      # Custom iconography (Optional)
    ├── toolbar/
    │   ├── add.png
    │   └── settings.png
    └── categories/
        ├── videos.png
        └── compressed.png
```

---

## 3. Creating the `skin.json` Descriptor

Create `skin.json` at the root of your folder using **Schema Version 3** (see `sample-skins/retro-hifi/skin.json` and `sample-skins/cyber-neon/skin.json` for full examples). Note that `id` must match `^[a-zA-Z0-9_-]{3,64}$` (hyphenated or underscored — no dots), and allowed asset extensions are `.png`, `.jpg`, `.jpeg`, `.gif`, `.webp`, `.ttf`, `.otf`, `.json`, `.txt`, and `.md` (`.svg` is not supported in `.xdmskin` archives):

```json
{
  "schemaVersion": 3,
  "id": "neon-cyan-sample",
  "name": "Neon Cyan Theme",
  "version": "1.0.0",
  "author": "Community Designer",
  "description": "High-contrast dark and light theme with cyan accent swatches and custom chrome.",
  "minAppVersion": "1.2.0",
  "license": "MIT",
  "homepage": "https://github.com/jakepanlilio2000/XDM-Enhanced",
  "geometry": {
    "componentArc": 10,
    "buttonArc": 8,
    "rowHeight": 50,
    "sidebarWidth": 210
  },
  "accents": {
    "dark": "#06B6D4",
    "light": "#0284C7"
  },
  "colors": {
    "dark": {
      "windowBackground": "#0B1120",
      "panelBackground": "#0F172A",
      "sidebarBackground": "#070B14",
      "sidebarBorder": "#1E293B",
      "sidebarForeground": "#E2E8F0",
      "sidebarSelectedForeground": "#06B6D4",
      "sidebarSelectionBackground": "#162338",
      "sidebarHoverBackground": "#101826",
      "listBackground": "#0B1120",
      "listTitleForeground": "#F8FAFC",
      "listSelectionBackground": "#162338",
      "listHoverBackground": "#101826"
    },
    "light": {
      "windowBackground": "#F0F4F8",
      "panelBackground": "#FFFFFF",
      "sidebarBackground": "#E2E8F0",
      "sidebarBorder": "#CBD5E1",
      "sidebarForeground": "#0F172A",
      "sidebarSelectedForeground": "#0284C7",
      "sidebarSelectionBackground": "#BAE6FD",
      "sidebarHoverBackground": "#E0F2FE",
      "listBackground": "#FFFFFF",
      "listTitleForeground": "#0F172A",
      "listSelectionBackground": "#E0F2FE",
      "listHoverBackground": "#F0F9FF"
    }
  },
  "wallpaper": {
    "dark": "backgrounds/main-window.png",
    "light": "backgrounds/modal-backdrop.png",
    "mode": "fill",
    "opacity": 0.18
  },
  "layout": {
    "toolbarPosition": "top",
    "sidebarPosition": "left",
    "showStatusBar": true,
    "showSearchBar": true,
    "showMenuBar": true,
    "chromeMode": "custom"
  },
  "window": {
    "customTitleBar": true,
    "hideNativeTitleBar": true,
    "titleBarHeight": 34,
    "titleText": "XDM Enhanced",
    "titleAlignment": "left",
    "showAppIcon": true,
    "showWindowShadeButton": true,
    "windowShadeHeight": 42,
    "showStatsTicker": false,
    "controlButtonsStyle": "minimal",
    "titleBarGradientStartDark": "#111827",
    "titleBarGradientEndDark": "#0B1120",
    "titleBarGradientStartLight": "#E2E8F0",
    "titleBarGradientEndLight": "#CBD5E1",
    "titleBarForegroundDark": "#F8FAFC",
    "titleBarForegroundLight": "#0F172A",
    "frameBorderWidth": 2,
    "frameCornerArc": 8,
    "frameBorderDark": "#1E293B",
    "frameBorderLight": "#CBD5E1"
  },
  "widgets": {
    "progressBarStyle": "gradient_glow",
    "progressTrackDark": "#1E293B",
    "progressTrackLight": "#E2E8F0",
    "progressFillStartDark": "#06B6D4",
    "progressFillEndDark": "#3B82F6",
    "progressFillStartLight": "#0284C7",
    "progressFillEndLight": "#2563EB",
    "buttonBevelStyle": "neon_outline",
    "showScanlines": false
  },
  "icons": {
    "toolbar": {
      "ADD_URL": "icons/toolbar/add.png",
      "SETTINGS": "icons/toolbar/settings.png"
    },
    "categories": {
      "videos": "icons/categories/videos.png",
      "compressed": "icons/categories/compressed.png"
    }
  },
  "regions": {
    "download_modal": {
      "background": "#0F172A",
      "backgroundLight": "#FFFFFF",
      "cornerArc": 12,
      "buttonArc": 8
    },
    "settings": {
      "background": "#0B1120",
      "backgroundLight": "#F0F4F8",
      "cornerArc": 12,
      "buttonArc": 8
    }
  },
  "uiDefaults": {
    "Component.arc": "10",
    "Button.arc": "8"
  }
}
```

> **Tip:** `schemaVersion: 2` omits `window` and `widgets` while still supporting `regions` (see `sample-skins/cyber-neon/skin.json`). Use `schemaVersion: 1` for minimal color, geometry, wallpaper, and icon themes.

---

## 4. Packaging the Skin Archive

1. Select the contents of your `my-custom-skin/` directory (make sure `skin.json` is at the root of the archive, not nested inside an extra parent folder).
2. Compress into a standard `.zip` file.
3. Rename the file extension from `.zip` to `.xdmskin`:
   ```bash
   # Linux / macOS terminal:
   zip -r ../my-custom-skin.xdmskin .
   
   # Windows PowerShell:
   Compress-Archive -Path * -DestinationPath ..\my-custom-skin.zip
   Rename-Item ..\my-custom-skin.zip my-custom-skin.xdmskin
   ```

---

## 5. Testing with Live Hot-Reload

1. Open XDM Enhanced &rarr; **Settings** &rarr; **Appearance**.
2. Click **Install Skin** &rarr; select `my-custom-skin.xdmskin`.
3. The skin applies immediately without restarting the application!
4. Inspect contrast and text legibility across the main window and modal dialogs.

---

## Related Developer Articles

* [[Skin Schema & UI Slots|Skin-Schema-and-UI-Slots]]: Complete Schema v3 and display mode reference.
* [[Appearance & Skins Guide|Appearance-and-Skins-Guide]]: User guide for skin management.
* Authoritative specification: [`docs/SKIN_DEVELOPMENT.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/SKIN_DEVELOPMENT.md).
* Sample packages (`sample-skins/`): [`sample-skins/`](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-skins) (`retro-hifi`, `anime-sakura`, `steampunk-brass`, `modern-aurora`, `synthwave-outrun`, `cyber-neon`).

