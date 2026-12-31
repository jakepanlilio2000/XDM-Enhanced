# Skin Customization System & Specification

The **XDM Enhanced Skin Engine** provides declarative, full-application theming using **Schema v3** (while preserving backwards compatibility with Schema v1 and v2). Developers and designers can package complete visual themes into portable `.xdmskin` ZIP archives.

---

## 1. Built-in Skin Presets

XDM Enhanced ships with two permanent built-in skins:

1. **XDM Enhanced (`enhanced`, default):** Modern FlatLaf theme supporting dynamic Light, Dark, and System mode switching, adjustable geometry, and 6 accent presets (**Blue**, **Cyan**, **Green**, **Amber**, **Purple**, **Rose**).
2. **Original XDM (`classic_xdm`):** 1:1 visual and layout recreation of upstream [`subhra74/xdm`](https://github.com/subhra74/xdm) (`chromeMode: "upstream"`, `AppToolBar`, `FilterListPanel`, classic rows, FlatMac Dark/Light palettes).

---

## 2. Structure of an `.xdmskin` Package

A `.xdmskin` file is a standard ZIP archive containing a root `skin.json` manifest and supported graphic/font assets (`.json`, `.png`, `.jpg`, `.jpeg`, `.gif`, `.webp`, `.ttf`, `.otf`, `.txt`, `.md`). Note that **`.svg` files are not supported** in skin asset validation.

```text
my-custom-theme.xdmskin/
├── skin.json                     # Required root manifest (Schema v1, v2, or v3)
├── backgrounds/
│   ├── theme-dark.png            # Dark mode window wallpaper
│   ├── theme-light.png           # Light mode window wallpaper
│   ├── titlebar-dark.png         # Optional Schema v3 titlebar texture
│   └── titlebar-light.png
├── fonts/
│   └── custom-font.ttf           # Optional custom UI font (.ttf / .otf)
└── icons/
    ├── toolbar/                  # Toolbar PNG/WebP icons (ADD_URL, RESUME, STOP, DELETE, SETTINGS)
    └── categories/               # Category PNG/WebP icons (documents, compressed, music, videos, programs, images, torrents, all)
```

---

## 3. The `skin.json` Schema (v3)

Below is a real Schema v3 example matching `SkinManifest.kt` and `sample-skins/retro-hifi/skin.json`:

```json
{
  "schemaVersion": 3,
  "id": "retro-hifi",
  "name": "Retro Hi-Fi Console",
  "version": "1.2.0",
  "author": "XDM Enhanced Team",
  "description": "Classic brushed dark-slate hardware deck featuring 3D metallic bevel frame, green phosphor LCD stats ticker, compact shade toggle, segmented LED meters, and scanlines.",
  "minAppVersion": "1.2.0",
  "license": "GPL-3.0-or-later",
  "homepage": "https://github.com/jakepanlilio2000/XDM-Enhanced",
  "geometry": {
    "componentArc": 2,
    "buttonArc": 2,
    "rowHeight": 50,
    "sidebarWidth": 196
  },
  "accents": {
    "dark": "#00FF66",
    "light": "#059669"
  },
  "colors": {
    "dark": {
      "windowBackground": "#1D202B",
      "panelBackground": "#232634",
      "sidebarBackground": "#191C26",
      "sidebarBorder": "#3E4458",
      "sidebarForeground": "#D7DCE8",
      "sidebarSelectedForeground": "#00FF66",
      "sidebarSelectionBackground": "#1B2E24",
      "sidebarHoverBackground": "#262B3A",
      "listBackground": "#12141B",
      "listTitleForeground": "#E8FFEC",
      "listSelectionBackground": "#1B2E24",
      "listHoverBackground": "#1D2230"
    },
    "light": {
      "windowBackground": "#E2E5EE",
      "panelBackground": "#F1F3F8",
      "sidebarBackground": "#D4D9E6",
      "sidebarBorder": "#8C94A8",
      "sidebarForeground": "#1F2430",
      "sidebarSelectedForeground": "#047857",
      "sidebarSelectionBackground": "#CBE8DA",
      "sidebarHoverBackground": "#DFE3EE",
      "listBackground": "#F8FAFC",
      "listTitleForeground": "#141821",
      "listSelectionBackground": "#D1FAE5",
      "listHoverBackground": "#EDF2F7"
    }
  },
  "wallpaper": {
    "dark": "backgrounds/retro-hifi-dark.png",
    "light": "backgrounds/retro-hifi-light.png",
    "mode": "fill",
    "opacity": 0.22
  },
  "layout": {
    "toolbarPosition": "top",
    "sidebarPosition": "left",
    "showStatusBar": true,
    "showSearchBar": true,
    "showMenuBar": false,
    "chromeMode": "custom"
  },
  "window": {
    "customTitleBar": true,
    "hideNativeTitleBar": true,
    "titleBarHeight": 32,
    "titleText": "XDM ENHANCED // HI-FI CONSOLE",
    "titleAlignment": "left",
    "showAppIcon": true,
    "showWindowShadeButton": true,
    "windowShadeHeight": 34,
    "showStatsTicker": true,
    "controlButtonsStyle": "beveled",
    "titleBarGradientStartDark": "#2F3446",
    "titleBarGradientEndDark": "#1A1D28",
    "titleBarGradientStartLight": "#C5CADB",
    "titleBarGradientEndLight": "#9EA5BC",
    "titleBarForegroundDark": "#E6FFEB",
    "titleBarForegroundLight": "#111827",
    "titleBarTexture": {
      "dark": "backgrounds/titlebar-dark.png",
      "light": "backgrounds/titlebar-light.png",
      "mode": "tile",
      "opacity": 0.45
    },
    "frameBorderWidth": 5,
    "frameCornerArc": 2,
    "frameBorderDark": "#393F52",
    "frameBorderLight": "#9CA3B8",
    "frameHighlightDark": "#858DA6",
    "frameHighlightLight": "#ECEFF7",
    "frameShadowDark": "#0F1118",
    "frameShadowLight": "#555C70"
  },
  "widgets": {
    "progressBarStyle": "segmented_led",
    "progressTrackDark": "#0B110B",
    "progressTrackLight": "#1E293B",
    "progressFillStartDark": "#00FF55",
    "progressFillEndDark": "#FF3B30",
    "progressFillStartLight": "#10B981",
    "progressFillEndLight": "#EF4444",
    "progressSegments": 22,
    "buttonBevelStyle": "beveled_3d",
    "buttonSurfaceDark": "#3A3F52",
    "buttonSurfaceLight": "#D6DBE8",
    "buttonHighlightDark": "#8C95AE",
    "buttonShadowDark": "#161822",
    "buttonHighlightLight": "#FFFFFF",
    "buttonShadowLight": "#646B80",
    "showScanlines": true,
    "scanlineOpacity": 0.08
  },
  "icons": {
    "categories": {
      "documents": "icons/categories/documents.png",
      "compressed": "icons/categories/compressed.png",
      "music": "icons/categories/music.png",
      "videos": "icons/categories/videos.png",
      "programs": "icons/categories/programs.png",
      "images": "icons/categories/images.png",
      "torrents": "icons/categories/torrents.png",
      "all": "icons/categories/all.png"
    },
    "toolbar": {
      "ADD_URL": "icons/toolbar/add.png",
      "RESUME": "icons/toolbar/resume.png",
      "STOP": "icons/toolbar/pause.png",
      "DELETE": "icons/toolbar/delete.png",
      "SETTINGS": "icons/toolbar/settings.png"
    }
  }
}
```

### Key Field Rules (`SkinPackageValidator.kt`)
- **Required fields:** `id`, `name`, `version`, and `author` (must all be non-blank).
- **`id` format:** `^[a-zA-Z0-9_-]{3,64}$` — hyphenated/underscored IDs only (no dots; cannot conflict with built-in IDs `enhanced` or `classic_xdm`).
- **`schemaVersion`:** `1`, `2`, or `3`.
- **Hex colors:** `#RRGGBB` or `#AARRGGBB`.
- **Wallpaper `mode`:** `"fill"`, `"fit"`, `"tile"`, or `"center"`.
- **Layout values:** `toolbarPosition` (`"top"`, `"bottom"`, `"hidden"`), `sidebarPosition` (`"left"`, `"right"`, `"hidden"`), `chromeMode` (`"enhanced"`, `"upstream"`, `"custom"`).
- **Geometry bounds:** `componentArc` `0..48`, `buttonArc` `0..48`, `rowHeight` `20..120`, `sidebarWidth` `100..400`.
- **Schema v3 `window`:** `titleBarHeight` `20..72`, `windowShadeHeight` `24..160`, `frameBorderWidth` `0..12`, `frameCornerArc` `0..36`, `titleAlignment` (`"left"`, `"center"`), `controlButtonsStyle` (`"mac"`, `"beveled"`, `"anime"`, `"steampunk"`, `"minimal"`).
- **Schema v3 `widgets`:** `progressBarStyle` (`"flat"`, `"segmented_led"`, `"gradient_glow"`, `"brass_gauge"`, `"striped_candy"`), `progressSegments` `4..48`, `buttonBevelStyle` (`"flat"`, `"beveled_3d"`, `"pill_glow"`, `"riveted_brass"`, `"neon_outline"`).
- **Optional `regions` (Schema v2+):** Supports the 13 UI region slots (`main_frame`, `toolbar`, `sidebar`, `download_list`, `download_modal`, `video_download_modal`, `progress_modal`, `torrent_modal`, `settings`, `plugin_manager`, `about`, `dialogs`, `tooltips_popups`).

---

## 4. Modal Legibility Preservation

To keep dialog text legible across custom colors and wallpapers:
- `SkinStyleResolver` checks platform high-contrast accessibility mode first and follows a deterministic precedence hierarchy from accessibility → component state → region tokens → global skin tokens → FlatLaf palette → safe defaults.
- Wallpapers support per-theme `opacity` settings so text stays readable over background artwork.

---

## 5. Security & Archive Hardening

`SkinPackageValidator` enforces strict limits before extraction:
1. **Zip Slip Defense:** Rejects entries containing `..`, leading `/` or `\`, or `:`.
2. **Prohibited Executable Payloads:** Rejects archives containing executable or script extensions (`.exe`, `.dll`, `.so`, `.dylib`, `.class`, `.jar`, `.bat`, `.cmd`, `.sh`, `.ps1`, `.vbs`, `.js`, `.py`, `.bin`, `.com`, `.scr`, `.msi`, `.appimage`, `.c`, `.cpp`, `.h`).
3. **Archive Size & Entry Limits:** Maximum **500 entries**, **15 MB** per single uncompressed entry, and **50 MB** total uncompressed size.

---

## 6. Live Hot-Reloading & Testing

To test your custom skin without restarting XDM Enhanced:
1. Open XDM Enhanced &rarr; **Settings** &rarr; **Appearance**.
2. Click **Install Skin** and select your `.xdmskin` archive.
3. The new skin applies immediately across open windows, toolbars, and dialogs.

---

## 7. Authoritative References & Samples

- **Authoritative Specification (Schema v3):** [`docs/SKIN_DEVELOPMENT.md` ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/SKIN_DEVELOPMENT.md)
- **Sample Skin Packages in Repo (`sample-skins/`):** [`retro-hifi.xdmskin`](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-skins), `anime-sakura.xdmskin`, `steampunk-brass.xdmskin`, `modern-aurora.xdmskin`, `synthwave-outrun.xdmskin`, and `cyber-neon.xdmskin`
- **Community Wiki Guide:** [Skin Developer Quick Start ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/wiki/Skin-Developer-Quick-Start)
- **Skin Schema & UI Slots:** [Wiki Schema Reference ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/wiki/Skin-Schema-and-UI-Slots)
