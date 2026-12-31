# XDM Enhanced — Custom Skin Development SDK & Specification (Schema Version 3)

Welcome to the **XDM Enhanced Skin Development SDK**. This guide provides complete documentation for modders, UI designers, and theme developers to create, test, package, and distribute custom visual skins for **XDM Enhanced**.

---

## Table of Contents

1. [Overview & Architectural Principles](#1-overview--architectural-principles)
2. [Operating System Boundaries](#2-operating-system-boundaries)
3. [Package Format (`.xdmskin`)](#3-package-format-xdmskin)
4. [Manifest Schema (`skin.json`)](#4-manifest-schema-skinjson)
   - [Schema Versioning & Compatibility](#schema-versioning--compatibility)
   - [Full Example Manifest](#full-example-manifest)
   - [Root Manifest Fields Reference](#root-manifest-fields-reference)
5. [Semantic UI Regions Contract](#5-semantic-ui-regions-contract)
   - [Supported Region Slots](#supported-region-slots)
   - [Region Configuration Properties](#region-configuration-properties)
6. [Style Resolution & Precedence Hierarchy](#6-style-resolution--precedence-hierarchy)
7. [Built-in Skins & Asset Provenance](#7-built-in-skins--asset-provenance)
   - [Original XDM Skin (`classic_xdm`)](#original-xdm-skin-classic_xdm)
   - [XDM Enhanced Skin (`enhanced`)](#xdm-enhanced-skin-enhanced)
8. [Customization Capabilities](#8-customization-capabilities)
   - [Component Arcs & Geometry](#component-arcs--geometry)
   - [Accents & Color Palettes](#accents--color-palettes)
   - [Window Wallpapers & Backgrounds](#window-wallpapers--backgrounds)
   - [Custom Typography & Fonts](#custom-typography--fonts)
   - [Category & Toolbar Icons](#category--toolbar-icons)
   - [FlatLaf UI Defaults](#flatlaf-ui-defaults)
9. [Security, Sandboxing & Validation Rules](#9-security-sandboxing--validation-rules)
10. [Validating Skins with the CLI Tool](#10-validating-skins-with-the-cli-tool)
11. [Installing, Exporting & Managing Skins via UI](#11-installing-exporting--managing-skins-via-ui)
12. [Step-by-Step Tutorial: Creating a Custom Skin](#12-step-by-step-tutorial-creating-a-custom-skin)
13. [Sample Skins Reference Library](#13-sample-skins-reference-library)

---

## 1. Overview & Architectural Principles

XDM Enhanced features a declarative, sandboxed skinning engine inspired by classic extensible desktop applications like Winamp, modernized with Java Swing and FlatLaf.

### Core Principles

- **No Executable Code:** Skins cannot execute Java bytecode, shell scripts, or native libraries. All styling is declared via JSON and standard media assets.
- **Dynamic Hot-Reloading:** Skins switch instantly across all active frames and modals without requiring an application restart and without disrupting active file transfers.
- **Strict Precedence:** The authoritative resolver (`SkinStyleResolver`) guarantees consistent styling while strictly respecting system accessibility requirements (such as high contrast modes).
- **Graceful Failure Recovery:** If a custom skin manifest is invalid, corrupt, or unreadable, the application logs diagnostics and safely falls back to the default `XDM Enhanced` skin.
- **Cross-Platform Consistency:** `.xdmskin` packages work uniformly across Windows, Linux, and macOS.

---

## 2. Operating System Boundaries

The XDM Enhanced skin system controls the **application-rendered client area** across all main frames and modal dialogs. However, certain interface elements are governed directly by the host operating system window manager and cannot be universally styled by application skins:

1. **Window Chrome & Title Bars (Schema v3 Option):**
   - For standard skins (`chromeMode: "enhanced"` or `"upstream"`), the outer window caption, system minimize/maximize/close buttons, and drop shadows are rendered by the host OS window manager (Windows DWM, macOS Cocoa, Linux Wayland/X11).
   - **Schema v3 skins** with `layout.chromeMode: "custom"` and `window.customTitleBar: true` / `window.hideNativeTitleBar: true` can replace the native title bar with an application-rendered title bar, custom control sprites (`mac`, `beveled`, `anime`, `steampunk`, `minimal`, or PNG overrides), compact **WindowShade** collapse, live speed ticker, and beveled outer chassis border.
2. **Native File Choosers (`java.awt.FileDialog`):**
   - Standard operating system open/save file pickers are delegated directly to the OS shell for native desktop integration and file previewing. These dialogs are styled by the host OS, not the XDM skin engine.
3. **OS Security & Elevation Dialogs (UAC / Polkit):**
   - System credential prompts, User Account Control (UAC) dialogs on Windows, and Polkit authentication prompts on Linux are privileged operating system boundaries and cannot be modified or intercepted by application skins.

---

## 3. Package Format (`.xdmskin`)

A custom skin package is a standard ZIP archive using the `.xdmskin` extension.

### Directory Layout

```text
my-skin.xdmskin
├── skin.json                         # Required: Root manifest definition
├── backgrounds/                      # Optional: Wallpaper & background images
│   ├── wallpaper-dark.png
│   ├── wallpaper-light.png
│   └── progress-bg.png
├── icons/                            # Optional: Custom icon replacements
│   ├── categories/
│   │   ├── documents.png
│   │   ├── compressed.png
│   │   ├── music.png
│   │   ├── videos.png
│   │   ├── programs.png
│   │   ├── images.png
│   │   ├── torrents.png
│   │   └── all.png
│   └── toolbar/
│       ├── add.png
│       ├── resume.png
│       ├── pause.png
│       ├── delete.png
│       └── settings.png
├── fonts/                            # Optional: TrueType (.ttf) or OpenType (.otf) fonts
│   └── custom-font.ttf
└── styles/                           # Optional: Documentation, license, or readme
    └── README.md
```

---

## 4. Manifest Schema (`skin.json`)

### Schema Versioning & Compatibility

- **`schemaVersion: 1` (Legacy):** Base skin model supporting global colors, geometry, wallpapers, and icons. Fully backward-compatible.
- **`schemaVersion: 2` (Regional Styling):** Introduces component-level and regional modal styling via the `regions` block, providing granular control over all 13 application UI zones.
- **`schemaVersion: 3` (Custom Window & Widget Chrome):** Adds `layout.chromeMode` (`"enhanced"`, `"upstream"`, `"custom"`), `layout.showMenuBar`, custom window chrome & TitleBar / WindowShade toggle / chassis bezel / control button sprites (`window`), and custom progress-bar / 3D beveled button / scanline widgets (`widgets`). If `schemaVersion` is omitted, the engine defaults to `1`.

### Full Example Manifest

```json
{
  "schemaVersion": 2,
  "id": "cyber-neon",
  "name": "Cyber Neon",
  "version": "1.0.0",
  "author": "XDM Enhanced Team",
  "description": "High-contrast cyberpunk visual theme with glowing neon cyan accents, custom category icons, wallpapers, full-UI modal styling, and dark grid aesthetics.",
  "minAppVersion": "1.0.0-beta.4",
  "license": "GPL-3.0-or-later",
  "homepage": "https://github.com/jakepanlilio2000/XDM-Enhanced",
  "geometry": {
    "componentArc": 12,
    "buttonArc": 10,
    "popupArc": 12,
    "rowHeight": 28,
    "sidebarWidth": 220,
    "toolbarIconSize": 20,
    "categoryIconSize": 18
  },
  "accents": {
    "dark": "#00F0FF",
    "light": "#0284C7",
    "selection": "#00F0FF"
  },
  "colors": {
    "dark": {
      "windowBackground": "#0B0E14",
      "panelBackground": "#0E121A",
      "sidebarBackground": "#07090D",
      "sidebarBorder": "#1E293B",
      "sidebarForeground": "#E0F7FA",
      "sidebarSelectedForeground": "#00F0FF",
      "sidebarSelectionBackground": "#162338",
      "sidebarHoverBackground": "#101826",
      "listBackground": "#0B0E14",
      "listTitleForeground": "#E0F7FA",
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
    "dark": "backgrounds/cyber-dark.png",
    "light": "backgrounds/cyber-light.png",
    "mode": "fill",
    "opacity": 0.15
  },
  "layout": {
    "toolbarPosition": "top",
    "sidebarPosition": "left",
    "showStatusBar": true,
    "showSearchBar": true
  },
  "font": {
    "family": "Inter",
    "path": "fonts/Inter-Regular.ttf",
    "size": 13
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
  },
  "regions": {
    "main_frame": {
      "background": "#0B0E14",
      "cornerArc": 12,
      "buttonArc": 10
    },
    "toolbar": {
      "height": 42,
      "buttonArc": 10,
      "cornerArc": 10
    },
    "sidebar": {
      "width": 220,
      "background": "#07090D",
      "cornerArc": 10
    },
    "download_list": {
      "height": 32,
      "cardArc": 10,
      "background": "#0B0E14"
    },
    "download_modal": {
      "background": "#0E121A",
      "cornerArc": 14,
      "buttonArc": 10
    },
    "video_download_modal": {
      "background": "#0E121A",
      "cornerArc": 14,
      "buttonArc": 10
    },
    "progress_modal": {
      "background": "#0E121A",
      "cornerArc": 14,
      "buttonArc": 10,
      "progressBarArc": 10
    },
    "torrent_modal": {
      "background": "#0E121A",
      "cornerArc": 14,
      "buttonArc": 10
    },
    "settings": {
      "background": "#0B0E14",
      "cornerArc": 14,
      "buttonArc": 10
    },
    "plugin_manager": {
      "cornerArc": 14,
      "buttonArc": 10,
      "cardArc": 10
    },
    "about": {
      "background": "#0B0E14",
      "cornerArc": 16,
      "buttonArc": 10
    },
    "dialogs": {
      "background": "#131720",
      "cornerArc": 12,
      "buttonArc": 10
    },
    "tooltips_popups": {
      "cornerArc": 10,
      "background": "#131720",
      "foreground": "#00F0FF"
    }
  },
  "uiDefaults": {
    "Component.arc": 12,
    "Button.arc": 10,
    "TextComponent.arc": 12,
    "ScrollBar.showButtons": true
  }
}
```

### Root Manifest Fields Reference

| Field | Type | Required | Description |
| :--- | :---: | :---: | :--- |
| `schemaVersion` | Integer | No | Schema revision: `1` (base), `2` (regional UI), or `3` (Winamp window & widget chrome). Defaults to `1`. |
| `id` | String | **Yes** | Unique identifier matching `^[a-zA-Z0-9_-]{3,64}$`. Built-ins (`enhanced`, `classic_xdm`) are reserved. |
| `name` | String | **Yes** | Human-readable theme display name. |
| `version` | String | **Yes** | Semantic version string (e.g., `1.0.0`). |
| `author` | String | **Yes** | Author or creator name (required non-blank by `SkinPackageValidator`). |
| `description` | String | No | Theme summary and aesthetic overview. |
| `minAppVersion` | String | No | Minimum compatible XDM Enhanced version (e.g., `1.0.0-beta.4`). |
| `license` | String | No | SPDX license identifier (e.g., `GPL-3.0-or-later`, `MIT`). |
| `homepage` | String | No | URL to skin documentation or source repository. |
| `attributionNotice` | String | No | Upstream copyright or asset attribution notice. |
| `geometry` | Object | No | Global UI radii and component dimensions. |
| `accents` | Object | No | Primary accent colors in `#RRGGBB` format. |
| `colors` | Object | No | Palette overrides for dark and light modes. |
| `wallpaper` | Object | No | Global background image configuration and scaling mode. |
| `layout` | Object | No | Main frame layout positions (toolbar, sidebar, status bar). |
| `font` | Object | No | Bundled TrueType or OpenType font definition. |
| `icons` | Object | No | Relative paths to category and toolbar icon replacements. |
| `regions` | Object | No | Schema 2 regional overrides for all 13 UI zones. |
| `window` | Object | No | Schema 3 custom titlebar, compact shade toggle, chassis bevel border, LCD stats ticker, and control buttons. |
| `widgets` | Object | No | Schema 3 progress bar styles (`segmented_led`, `brass_gauge`, `striped_candy`, `gradient_glow`), button bevels (`beveled_3d`, `riveted_brass`, `neon_outline`, `pill_glow`), and scanlines. |
| `uiDefaults` | Object | No | Arbitrary FlatLaf UI property overrides. |

---

## 5. Semantic UI Regions Contract

Schema Version 2 provides granular control over individual UI surfaces through semantic region slots.

### Supported Region Slots

| Region Slot ID | Semantic UI Area | Target Window / Component |
| :--- | :--- | :--- |
| `main_frame` | Main Window Interior | Root window panel, frame background, central layout |
| `toolbar` | Action Toolbar | Top or bottom toolbar container and tool buttons |
| `sidebar` | Category Sidebar | Navigation tree/list of download categories |
| `download_list` | Download Table / Cards | Primary download queue table and card view |
| `download_modal` | Standard Download Dialog | New URL download modal dialog |
| `video_download_modal` | Video Download Dialog | Video stream quality and audio selector modal |
| `progress_modal` | Download Progress Window | Active file transfer progress window |
| `torrent_modal` | Torrent / Magnet Dialog | BitTorrent metadata inspector and file selection |
| `settings` | Preferences Modal | Multi-tab application configuration dialog |
| `plugin_manager` | Plugin Manager | Plugin registry, installation and settings dialog |
| `about` | About Dialog | Application credits, license, and system info |
| `dialogs` | General Dialogs | Confirmation, alert, prompt, and error dialogs |
| `tooltips_popups` | Tooltips & Context Menus | Hover tooltips, dropdown menus, and context popups |

### Region Configuration Properties

Each region in `manifest.regions` can override the following properties:

| Property | Type | Range / Format | Description |
| :--- | :---: | :---: | :--- |
| `background` | String | `#RRGGBB` | Region background fill color. |
| `foreground` | String | `#RRGGBB` | Primary text and foreground color. |
| `mutedForeground` | String | `#RRGGBB` | Secondary or muted label color. |
| `border` | String | `#RRGGBB` | Line or border stroke color. |
| `borderWidth` | Integer | `0` to `16` px | Border stroke thickness. |
| `cornerArc` | Integer | `0` to `48` px | Corner radius for the region container. |
| `buttonArc` | Integer | `0` to `48` px | Corner radius for action buttons inside the region. |
| `cardArc` | Integer | `0` to `48` px | Corner radius for cards or nested surfaces. |
| `progressBarArc` | Integer | `0` to `48` px | Corner radius for progress indicators in the region. |
| `padding` | Object | `{top, left, bottom, right}` | Padding insets (each `0` to `64` px). |
| `wallpaper` | Object | `{dark, light, mode, opacity}` | Region-specific background wallpaper configuration object. |
| `customIcon` | String | Relative file path | Region-specific icon asset. |
| `height` | Integer | `20` to `800` px | Preferred or constrained height for the region. |
| `width` | Integer | `20` to `800` px | Preferred or constrained width for the region. |

---

## 6. Style Resolution & Precedence Hierarchy

All component styling is governed by the authoritative `SkinStyleResolver`. When resolving colors, corner radii, or wallpapers for any UI component, the engine strictly evaluates the following deterministic precedence:

```mermaid
flowchart TD
    P1["1. Platform Accessibility Constraints (High Contrast Mode)"] --> P2["2. Component State (Selected, Hovered, Focused, Disabled)"]
    P2 --> P3["3. Active Skin Region Tokens (manifest.regions[region])"]
    P3 --> P4["4. Active Skin Global Tokens (manifest.colors / geometry / wallpaper)"]
    P4 --> P5["5. Active Theme Mode Palette (FlatLaf Dark / Light defaults)"]
    P5 --> P6["6. Hardcoded Safe Platform Fallback Defaults"]
```

1. **Platform Accessibility Constraints:** If the operating system or user activates a High Contrast theme, accessibility tokens take immediate precedence over custom skin colors to ensure WCAG compliance.
2. **Component State:** Dynamic interaction states (hover, selection, pressed, focused, disabled) calculate appropriate contrast adjustments from the base token.
3. **Active Skin Region Tokens:** Region-specific definitions (e.g. `regions.progress_modal.background`) override global skin tokens within that region.
4. **Active Skin Global Tokens:** Global skin definitions (e.g. `colors.dark.windowBackground`, `geometry.buttonArc`) apply across all regions unless specifically overridden.
5. **Active Theme Mode Palette:** Standard FlatLaf Dark or Light palette tokens apply when a skin does not specify a custom color.
6. **Hardcoded Safe Platform Defaults:** Safe fallback constants ensure components remain visible and functional even with minimal or partially defined skins.

---

## 7. Built-in Skins & Asset Provenance

XDM Enhanced includes two production-grade built-in skins with distinct design identities:

### Original XDM Skin (`classic_xdm`)
- **Design Philosophy:** 1:1 faithful visual recreation of upstream [`subhra74/xdm`](https://github.com/subhra74/xdm) (Xtreme Download Manager).
- **Visual Attributes:**
  - Switches main chrome to `chromeMode: "upstream"`: `FilterListPanel` (`LIBRARY` / `FILE TYPES` / `Stay in touch`), `AppToolBar` (`+ New`, `Clear`, `Sort`, `Settings`, `Search`, hamburger menu), upstream compact `DownloadRowPanel` rows (`RowWashPanel` selection card), hidden menu bar and status bar, and window title `"Xtreme Download Manager"`.
  - Upstream FlatMac Dark (`#282828` sidebar / `#1E1E1E` list / `#1E3454` selection / `#6E9BFF` accent) and Light (`#F5F6F8` / `#FFFFFF` / `#D4DFF8` / `#3B6FE0`) palettes with RemixIcon glyphs and `8px` corners.
- **Asset Provenance:**
  - Uses standard RemixIcon vector glyphs and upstream FlatMac palette tokens (GPL-3.0-or-later). Classic XDM bitmap icons remain available cleanly in `ClassicIconLoader` for custom skins.

### XDM Enhanced Skin (`enhanced`)
- **Design Philosophy:** Modern, ergonomic macOS-inspired FlatMac interface.
- **Visual Attributes:**
  - Refined **8px corner radii** across buttons, panels, cards, and progress bars.
  - High-DPI crisp vector icons powered by RemixIcon.
  - Subtle semi-transparent selection surfaces and card borders.
  - Full support for system light/dark mode auto-switching.

---

## 8. Customization Capabilities

### Component Arcs & Geometry
Fine-tune corner rounding:
- `geometry.componentArc`: Global corner radius for panels and cards (`0` to `48` px).
- `geometry.buttonArc`: Global corner radius for buttons (`0` to `48` px).
- `geometry.popupArc`: Corner radius for menus, tooltips, and popups (`0` to `48` px).
- `geometry.rowHeight`: Download table and list row height (`20` to `120` px).
- `geometry.sidebarWidth`: Category navigation sidebar width (`100` to `400` px).

### Accents & Color Palettes
Define distinct color palettes for light and dark modes:
- `accents.dark`: Hex color for active indicators, primary buttons, and progress fills in dark mode.
- `accents.light`: Hex color for light mode.
- `colors.dark.windowBackground`: Window root container background.
- `colors.dark.sidebarBackground`: Navigation sidebar background.
- `colors.dark.panelBackground`: Card and modal background surfaces.
- `colors.dark.listTitleForeground`: Download title text color.
- `colors.dark.listSelectionBackground`: Selected item highlight fill.

### Window Wallpapers & Backgrounds
Skins can paint subtle textures or artwork across the main window or specific modals:
- `mode`:
  - `fill`: Stretches image to cover the container while preserving aspect ratio.
  - `fit`: Scales image to fit completely within container dimensions.
  - `tile`: Seamlessly repeats pattern across horizontal and vertical space.
  - `center`: Centers image at original dimensions without scaling.
- `opacity`: Alpha blending level from `0.0` (transparent) to `1.0` (opaque). Recommended: `0.05` to `0.20` to maintain high text contrast and legibility.

### Custom Typography & Fonts
Bundle TrueType (`.ttf`) or OpenType (`.otf`) fonts in the `fonts/` directory:
```json
"font": {
  "family": "Inter",
  "path": "fonts/Inter-Regular.ttf",
  "size": 13
}
```
Fonts are loaded securely in-memory via `Font.createFont` without requiring host system installation.

### Category & Toolbar Icons
Map category IDs and action keys to custom PNG/JPG/WebP/GIF icons:

#### Category Icon Keys
`documents`, `compressed`, `music`, `videos`, `programs`, `images`, `torrents`, `all`

#### Toolbar Action Keys
`ADD_URL`, `ADD_MAGNET`, `ADD_TORRENT`, `RESUME`, `STOP`, `STOP_ALL`, `DELETE`, `DELETE_COMPLETED`, `SCHEDULER`, `SETTINGS`, `SORT`

### Schema v3 `window` & `widgets` Blocks

When `schemaVersion` is `3` and `layout.chromeMode` is `"custom"`, skins may define `window` and `widgets` (validated by `SkinPackageValidator.kt`):

#### `window` properties (`SkinWindowConfig`)
| Property | Type | Valid Values / Range | Description |
| :--- | :---: | :---: | :--- |
| `customTitleBar` | Boolean | `true` / `false` | Enables custom rendered titlebar (`SkinnedTitleBar`). |
| `hideNativeTitleBar` | Boolean | `true` / `false` | Uses undecorated frame chrome instead of the OS title bar. |
| `titleBarHeight` | Integer | `20` to `72` px | Height of the custom title bar. |
| `titleText` | String | Optional | Custom caption displayed in the title bar. |
| `titleAlignment` | String | `"left"`, `"center"` | Horizontal alignment of the title text. |
| `showAppIcon` | Boolean | `true` / `false` | Shows or hides the app icon in the title bar. |
| `showWindowShadeButton` | Boolean | `true` / `false` | Enables compact WindowShade frame collapse button. |
| `windowShadeHeight` | Integer | `24` to `160` px | Collapsed frame height in WindowShade mode. |
| `showStatsTicker` | Boolean | `true` / `false` | Enables live transfer speed/status ticker. |
| `controlButtonsStyle` | String | `"mac"`, `"beveled"`, `"anime"`, `"steampunk"`, `"minimal"` | Built-in style for minimize/maximize/shade/close buttons. |
| `titleBarTexture` | Object | `SkinWallpaperConfig` | Optional dark/light texture stripe (`mode`, `opacity`). |
| `frameBorderWidth` | Integer | `0` to `12` px | Thickness of outer chassis border (`SkinnedFrameBorder`). |
| `frameCornerArc` | Integer | `0` to `36` px | Outer frame corner radius. |
| `controlIcons` | Object | `{minimize, maximize, restore, shade, close}` | Optional relative asset paths for control button icons. |

Titlebar/frame color keys (`#RRGGBB` or `#AARRGGBB`): `titleBarBackgroundDark`/`Light`, `titleBarGradientStartDark`/`EndDark`, `titleBarGradientStartLight`/`EndLight`, `titleBarForegroundDark`/`Light`, `frameBorderDark`/`Light`, `frameHighlightDark`/`Light`, `frameShadowDark`/`Light`.

#### `widgets` properties (`SkinWidgetsConfig`)
| Property | Type | Valid Values / Range | Description |
| :--- | :---: | :---: | :--- |
| `progressBarStyle` | String | `"flat"`, `"segmented_led"`, `"gradient_glow"`, `"brass_gauge"`, `"striped_candy"` | Progress bar rendering style. |
| `progressSegments` | Integer | `4` to `48` | Segment count for `segmented_led` progress bars. |
| `buttonBevelStyle` | String | `"flat"`, `"beveled_3d"`, `"pill_glow"`, `"riveted_brass"`, `"neon_outline"` | Toolbar/action button bevel style. |
| `showScanlines` | Boolean | `true` / `false` | Enables optional CRT scanline overlay. |
| `scanlineOpacity` | Float | `0.0` to `1.0` | Scanline overlay alpha opacity (default `0.08`). |

Widget color keys (`#RRGGBB` or `#AARRGGBB`): `progressTrackDark`/`Light`, `progressFillStartDark`/`EndDark`, `progressFillStartLight`/`EndLight`, `buttonSurfaceDark`/`Light`, `buttonHighlightDark`/`Light`, `buttonShadowDark`/`Light`.

### FlatLaf UI Defaults
Inject raw FlatLaf styling variables directly into `UIManager`:
```json
"uiDefaults": {
  "Component.arc": 12,
  "Button.arc": 10,
  "TextComponent.arc": 12,
  "ScrollBar.thumbArc": 6
}
```

---

## 9. Security, Sandboxing & Validation Rules

XDM Enhanced enforces strict automated verification when installing or parsing skins:

1. **Zip Slip Prevention:** File paths containing directory traversal (`..`) or absolute path roots (`/`, `C:\`) are strictly rejected.
2. **Decompression Bomb Protection:**
   - Maximum entry count: **500 entries**.
   - Maximum uncompressed total size: **50 MB**.
   - Maximum single entry size: **15 MB**.
3. **Executable Code Prohibition:** Archives containing executable or script extensions are unconditionally rejected:
   - Binaries: `.exe`, `.dll`, `.so`, `.dylib`
   - Bytecode: `.class`, `.jar`, `.dex`
   - Shell scripts: `.bat`, `.cmd`, `.ps1`, `.vbs`, `.sh`, `.bash`, `.zsh`
   - Scripting languages: `.js`, `.py`, `.rb`, `.pl`
4. **Permitted File Formats:**
   - Manifest: `skin.json`
   - Images: `.png`, `.jpg`, `.jpeg`, `.gif`, `.webp`
   - Fonts: `.ttf`, `.otf`
   - Documentation: `.txt`, `.md`
5. **Manifest Constraints:**
   - `id`: Must match `^[a-zA-Z0-9_-]{3,64}$`. Reserved IDs (`enhanced`, `classic_xdm`) cannot be overwritten.
   - `name`, `version`, `author`: All required and non-blank.
   - `schemaVersion`: Must be `1`, `2`, or `3`.
   - Numeric constraints: Arcs clamped between `0` and `48` px; `rowHeight` between `20` and `120` px; `sidebarWidth` between `100` and `400` px; padding between `0` and `64` px; region dimensions between `20` and `800` px; `window.titleBarHeight` between `20` and `72` px; `window.windowShadeHeight` between `24` and `160` px; `window.frameBorderWidth` between `0` and `12` px; `window.frameCornerArc` between `0` and `36` px; `widgets.progressSegments` between `4` and `48`.
   - Hex colors: Must match `#RRGGBB` or `#AARRGGBB` format.

---

## 10. Validating Skins with the CLI Tool

XDM Enhanced provides a standalone command-line validator for development and automated CI pipelines:

### Usage

```bash
java -cp xdm-app/target/xdm-app.jar xdm.app.skins.SkinValidatorCli <path-to-xdmskin-or-folder>
```

### Example Output

```text
==================================================
VALIDATION PASSED: Cyber Neon (cyber-neon)
Schema:      Version 2
Version:     1.0.0
Author:      XDM Enhanced Team
Min App:     1.0.0-beta.4
License:     GPL-3.0-or-later
Regions:     13 declared (main_frame, toolbar, sidebar, download_list, download_modal, video_download_modal, progress_modal, torrent_modal, settings, plugin_manager, about, dialogs, tooltips_popups)
Arcs:        Component=12px, Button=10px
Row Height:  28px
Sidebar W:   220px
Toolbar Pos: top
Sidebar Pos: left
==================================================
```

### Exit Codes
- `0`: Valid package, passed all security and schema checks.
- `1`: Invalid package. Diagnostic errors are written to standard error.

---

## 11. Installing, Exporting & Managing Skins via UI

### To Install a Skin:
1. Open XDM Enhanced.
2. Navigate to **Settings** (`Tools → Settings` or gear icon) and select **Appearance**.
3. In the **Skins & Themes** section, click **Install Skin...**.
4. Select any `.xdmskin` package. The package is validated, installed into the user's `skins/` directory, and immediately added to the skin selector.
5. Click **Apply Skin** to activate it across all open windows.

### To Export a Custom Skin:
1. In **Appearance Settings**, select your custom skin from the dropdown.
2. Click **Export Skin...**.
3. Choose the target destination (`<skin-name>.xdmskin`).

### To Delete a Custom Skin:
1. Select the custom skin from the dropdown.
2. Click **Delete Skin** and confirm. Built-in skins cannot be deleted.

---

## 12. Step-by-Step Tutorial: Creating a Custom Skin

### Step 1: Initialize Skin Directory
```bash
mkdir my-custom-skin
cd my-custom-skin
mkdir backgrounds icons fonts
```

### Step 2: Create `skin.json`
```json
{
  "schemaVersion": 2,
  "id": "my-custom-skin",
  "name": "My Custom Skin",
  "version": "1.0.0",
  "author": "Designer Name",
  "minAppVersion": "1.0.0-beta.4",
  "accents": {
    "dark": "#8B5CF6",
    "light": "#7C3AED"
  },
  "regions": {
    "main_frame": {
      "background": "#0F172A",
      "cornerArc": 12
    },
    "progress_modal": {
      "background": "#1E293B",
      "progressBarArc": 8,
      "buttonArc": 8
    }
  }
}
```

### Step 3: Validate with CLI
```bash
java -cp xdm-app/target/xdm-app.jar xdm.app.skins.SkinValidatorCli ./my-custom-skin
```

### Step 4: Package Archive
```bash
zip -r ../my-custom-skin.xdmskin ./*
```

---

## 13. Sample Skins Reference Library

The repository includes 6 complete, validated sample skins under [`sample-skins/`](../sample-skins/):
- [`retro-hifi`](../sample-skins/retro-hifi.xdmskin) — Retro Hi-Fi audio deck aesthetic with brushed metallic bevel frame, compact shade bar, green phosphor LCD stats ticker, and segmented LED meters (Schema v3).
- [`anime-sakura`](../sample-skins/anime-sakura.xdmskin) — Cherry blossom twilight anime theme with pastel petals, glowing card borders, blossom window buttons, and candy-striped progress (Schema v3).
- [`steampunk-brass`](../sample-skins/steampunk-brass.xdmskin) — Victorian clockwork mahogany & riveted brass bezel with amber pressure-tube progress gauges and gear blueprints (Schema v3).
- [`modern-aurora`](../sample-skins/modern-aurora.xdmskin) — Clean Nordic glass workspace with minimal chrome and aurora ribbons (Schema v3).
- [`synthwave-outrun`](../sample-skins/synthwave-outrun.xdmskin) — 1986 retro ultraviolet horizon laser-grid, CRT scanlines, and neon progress glow (Schema v3).
- [`cyber-neon`](../sample-skins/cyber-neon.xdmskin) — Reference Schema v2 cyberpunk skin covering all 13 UI region slots.
