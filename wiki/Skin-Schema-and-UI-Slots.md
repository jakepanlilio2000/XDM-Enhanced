# Skin Schema & UI Slots Reference

Comprehensive technical reference for the `skin.json` declarative manifest (**Schema Versions 1, 2, and 3**) implemented by `SkinManifest.kt` and validated by `SkinPackageValidator.kt` in **XDM Enhanced**.

---

## 1. Top-Level Manifest Attributes

| Property | Type | Required | Default | Description |
|:---|:---:|:---:|:---:|:---|
| `schemaVersion` | Integer | Recommended | `1` | Schema version: `1` (basic), `2` (regional slots), or `3` (custom window chrome & widgets). |
| `id` | String | **Yes** | — | Unique identifier matching `^[a-zA-Z0-9_-]{3,64}$` (hyphenated/underscored — **no dots**). Cannot collide with reserved IDs `enhanced` or `classic_xdm`. |
| `name` | String | **Yes** | — | Human-readable display name shown in **Settings > Appearance**. |
| `version` | String | **Yes** | — | Semantic version string (e.g. `1.2.0`). |
| `author` | String | **Yes** | `""` | Author or organization name (must be non-blank). |
| `description` | String | No | `""` | Short summary of the visual theme. |
| `minAppVersion` | String | No | `"1.0.0-beta.1"` | Minimum compatible XDM Enhanced version (e.g. `"1.2.0"` for Schema v3). |
| `license` | String | No | `"MIT"` | SPDX license identifier (e.g. `"GPL-3.0-or-later"`, `"MIT"`). |
| `homepage` | String | No | `null` | Optional homepage or repository URL. |
| `attributionNotice` | String | No | `null` | Optional attribution text for artwork or fonts. |
| `geometry` | Object | No | defaults | Global corner radii, row height, and sidebar width (`SkinGeometry`). |
| `accents` | Object | No | defaults | Dark and light default accent hex colors (`SkinAccents`). |
| `colors` | Object | No | defaults | Per-mode color palettes under `colors.dark` and `colors.light` (`SkinColorsConfig`). |
| `wallpaper` | Object | No | `null` | Global window wallpaper (`SkinWallpaperConfig`). |
| `font` | Object | No | `null` | Optional custom TTF/OTF font (`SkinFontConfig`). |
| `layout` | Object | No | defaults | Toolbar/sidebar placement, bar visibility, and `chromeMode` (`SkinLayoutConfig`). |
| `icons` | Object | No | `{}` | Custom `toolbar` and `categories` icon path maps (`SkinIconsConfig`). |
| `regions` | Object | No | `{}` | Schema v2+ per-region overrides keyed by slot ID (`Map<String, SkinRegionConfig>`). |
| `window` | Object | No | `null` | Schema v3 custom titlebar, WindowShade, frame bevel, and control icons (`SkinWindowConfig`). |
| `widgets` | Object | No | `null` | Schema v3 progress bar, button bevel, and scanline settings (`SkinWidgetsConfig`). |
| `uiDefaults` | Object | No | `{}` | Map of Swing/FlatLaf `UIManager` key-value string overrides (e.g. `"Component.arc": "12"`). |

---

## 2. Geometry, Accents & Color Tokens

### `geometry` (`SkinGeometry`)

| Property | Type | Default | Valid Range |
|:---|:---:|:---:|:---:|
| `componentArc` | Integer | `8` | `0..48` |
| `buttonArc` | Integer | `8` | `0..48` |
| `rowHeight` | Integer | `54` | `20..120` |
| `sidebarWidth` | Integer | `210` | `100..400` |

### `accents` (`SkinAccents`)

| Property | Type | Default | Format |
|:---|:---:|:---:|:---:|
| `dark` | String | `"#3B82F6"` | `#RRGGBB` or `#AARRGGBB` |
| `light` | String | `"#2563EB"` | `#RRGGBB` or `#AARRGGBB` |

### `colors.dark` & `colors.light` (`SkinThemeColors`)

All color values accept `#RRGGBB` or `#AARRGGBB` hex strings and are optional:

- `windowBackground`, `panelBackground`
- `sidebarBackground`, `sidebarBorder`, `sidebarForeground`, `sidebarSelectedForeground`, `sidebarSelectionBackground`, `sidebarHoverBackground`
- `listBackground`, `listTitleForeground`, `listSelectionBackground`, `listHoverBackground`
- `categories`: `Map<String, String>` mapping category keys to hex colors.

---

## 3. Wallpapers, Fonts, Icons & Layout

### `wallpaper` (`SkinWallpaperConfig`)

```json
"wallpaper": {
  "dark": "backgrounds/retro-hifi-dark.png",
  "light": "backgrounds/retro-hifi-light.png",
  "mode": "fill",
  "opacity": 0.22
}
```

- **`dark` / `light`:** Relative path to an image inside the `.xdmskin` archive.
- **`mode`:** `"fill"` (default), `"fit"`, `"tile"`, or `"center"`.
- **`opacity`:** Float between `0.0` and `1.0` (default `0.2`).

### `font` (`SkinFontConfig`)

- `file` (or alias `path`): Relative path to a `.ttf` or `.otf` font inside the package.
- `name` (or alias `family`): Optional font family name.
- `size`: Optional integer font size.

### `layout` (`SkinLayoutConfig`)

| Property | Allowed Values | Default |
|:---|:---|:---:|
| `toolbarPosition` | `"top"`, `"bottom"`, `"hidden"` | `"top"` |
| `sidebarPosition` | `"left"`, `"right"`, `"hidden"` | `"left"` |
| `showStatusBar` | `true` / `false` | `true` |
| `showSearchBar` | `true` / `false` | `true` |
| `showMenuBar` | `true` / `false` | `true` |
| `chromeMode` | `"enhanced"`, `"upstream"`, `"custom"` | `"enhanced"` |

### `icons` (`SkinIconsConfig`)

- **`toolbar`:** Map of action keys (e.g. `ADD_URL`, `RESUME`, `STOP`, `DELETE`, `SETTINGS`) to relative image paths.
- **`categories`:** Map of category keys (`documents`, `compressed`, `music`, `video`/`videos`, `programs`, `images`, `torrents`, `all`) to relative image paths.

### Archive Security & Allowed File Extensions

`SkinPackageValidator` enforces:
- **Allowed extensions:** `json`, `png`, `jpg`, `jpeg`, `gif`, `webp`, `ttf`, `otf`, `txt`, `md` (no `.svg` and no executable/script extensions such as `.exe`, `.dll`, `.jar`, `.class`, `.js`, `.sh`, `.ps1`).
- **Limits:** Up to **500** entries (`MAX_ENTRIES`), **15 MB** max decompressed per entry (`MAX_ENTRY_BYTES`), and **50 MB** max total uncompressed (`MAX_UNCOMPRESSED_BYTES`).
- **Path safety:** Rejects `..`, leading `/` or `\`, and `:` to prevent Zip Slip attacks.

---

## 4. Schema v2 Region Slots (`regions`)

All 13 standard `SkinRegion` slot IDs recognized by `SkinStyleResolver`:

| Slot ID | Description |
|:---|:---|
| `main_frame` | Main Window Interior |
| `toolbar` | Toolbar & Actions |
| `sidebar` | Category Sidebar |
| `download_list` | Download List & Cards |
| `download_modal` | Standard Download Dialog |
| `video_download_modal` | Streaming Video Download Dialog |
| `progress_modal` | Download Progress & Completion Window |
| `torrent_modal` | BitTorrent Task & Metadata Dialog |
| `settings` | Settings & Preferences Window |
| `plugin_manager` | Plugin Management & Settings View |
| `about` | About & Diagnostics Dialog |
| `dialogs` | Confirmation & Notification Dialogs |
| `tooltips_popups` | Tooltips & Context Menus |

### `SkinRegionConfig` Properties

Each entry under `regions.<slotId>` accepts:
- Colors (`#RRGGBB` / `#AARRGGBB`): `background`, `backgroundLight`, `foreground`, `foregroundLight`, `mutedForeground`, `border`, `borderColorLight`, `selectionBackground`, `selectionForeground`, `hoverBackground`
- Dimensions & radii: `borderWidth` (`0..16`), `cornerArc` (`0..48`), `buttonArc` (`0..48`), `cardArc` (`0..48`), `progressBarArc` (`0..48`), `height` (`20..800`), `width` (`20..800`), `padding` (`top`, `left`, `bottom`, `right`, each `0..64`)
- Media & layout: `wallpaper` (`SkinWallpaperConfig`), `customIcon`, `layoutPosition`, `extraProperties` (`Map<String, String>`)

### Style Precedence (`SkinStyleResolver`)

1. Platform Accessibility Constraints (High Contrast overrides)
2. Component State (Selected, Hovered, Focused, Disabled)
3. Active Skin Region Tokens (`regions.<slotId>`)
4. Active Skin Global Tokens (`colors`, `geometry`, `wallpaper`)
5. Active Theme Mode Palette (FlatLaf Dark / Light & accent color)
6. Hardcoded Safe Platform Defaults

---

## 5. Schema v3 Window Chrome (`window`) & Widgets (`widgets`)

Set `"schemaVersion": 3` and `"layout": { "chromeMode": "custom" }` to enable full custom window chrome and widget styling (see `sample-skins/retro-hifi/skin.json`, `anime-sakura`, `steampunk-brass`, `modern-aurora`, and `synthwave-outrun`):

### `window` (`SkinWindowConfig`)

- **Titlebar & shade:** `customTitleBar`, `hideNativeTitleBar`, `titleBarHeight` (`20..72`), `titleText`, `titleAlignment` (`"left"` or `"center"`), `showAppIcon`, `showWindowShadeButton`, `windowShadeHeight` (`24..160`), `showStatsTicker`
- **Titlebar appearance:** `titleBarBackgroundDark`/`Light`, `titleBarGradientStartDark`/`EndDark`, `titleBarGradientStartLight`/`EndLight`, `titleBarForegroundDark`/`Light`, `titleBarTexture` (`SkinWallpaperConfig`)
- **Frame & bevel:** `frameBorderWidth` (`0..12`), `frameCornerArc` (`0..36`), `frameBorderDark`/`Light`, `frameHighlightDark`/`Light`, `frameShadowDark`/`Light`
- **Controls:** `controlButtonsStyle` (`"mac"`, `"beveled"`, `"anime"`, `"steampunk"`, `"minimal"`), `controlIcons` (`minimize`, `maximize`, `restore`, `shade`, `close`)

### `widgets` (`SkinWidgetsConfig`)

- **Progress bar:** `progressBarStyle` (`"flat"`, `"segmented_led"`, `"gradient_glow"`, `"brass_gauge"`, `"striped_candy"`), `progressSegments` (`4..48`), `progressTrackDark`/`Light`, `progressFillStartDark`/`EndDark`, `progressFillStartLight`/`EndLight`
- **Buttons:** `buttonBevelStyle` (`"flat"`, `"beveled_3d"`, `"pill_glow"`, `"riveted_brass"`, `"neon_outline"`), `buttonSurfaceDark`/`Light`, `buttonHighlightDark`/`Light`, `buttonShadowDark`/`Light`
- **Overlays:** `showScanlines` (boolean), `scanlineOpacity` (float, default `0.08`)

---

## Related Developer Articles

* [[Skin Developer Quick Start|Skin-Developer-Quick-Start]]: Packaging tutorial and complete Schema v3 example.
* Authoritative specification: [`docs/SKIN_DEVELOPMENT.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/SKIN_DEVELOPMENT.md).
* [[Architecture Overview|Architecture-Overview]]: Internal UI subsystem structure.

