# Appearance & Skin Customization Guide

XDM Enhanced features an extensible skinning engine with full support for modern FlatLaf themes, custom background wallpapers, color accent swatches, and portable `.xdmskin` packages.

---

## 1. Built-in Skin Presets

XDM Enhanced includes two permanent built-in theme presets:

1. **XDM Enhanced (Default):**
   - Modern, high-DPI desktop interface powered by FlatLaf.
   - Dynamic **Light**, **Dark**, or **Follow System** theme switching.
   - Six vibrant accent presets: **Blue** (`#3B82F6`), **Cyan** (`#06B6D4`), **Green** (`#10B981`), **Amber** (`#F59E0B`), **Purple** (`#8B5CF6`), and **Rose** (`#F43F5E`).
2. **Original XDM (`classic_xdm`):**
   - Authentic 1:1 recreation of the upstream [`subhra74/xdm`](https://github.com/subhra74/xdm) interface (`AppToolBar`, `FilterListPanel`, classic transfer list, FlatMac Dark/Light palettes).

---

## 2. Customizing Theme & Background Wallpapers

You can set custom wallpaper artwork behind the main window and transfer lists:

1. Open XDM Enhanced &rarr; **Settings** (⚙️) &rarr; **Appearance**.
2. Under **Theme**, choose between **Light**, **Dark**, or **System** (and choose built-in **XDM Enhanced**, **Original XDM**, or any installed custom skin).
3. Under **Background Wallpaper**:
   - Click **Browse** and select any PNG, JPG, or WebP image.
   - **Display Mode:**
     - `fill`: Scales image proportionally to fill the full window.
     - `fit`: Scales image proportionally to fit without cropping.
     - `tile`: Repeats the image as a pattern across the canvas.
     - `center`: Centers the image at original scale.
   - **Opacity Slider:** Adjust background transparency (recommended: 15% to 30% for optimal text legibility).
4. Click **Apply**. The new visual theme applies immediately via live hot-reloading.

---

## 3. Installing Custom Skin Packages (`.xdmskin`)

Community designers can package full themes (Schema v1–v3) into `.xdmskin` archives containing custom window chrome, WindowShade collapse, custom progress meters, beveled buttons, scanlines, icons, fonts, and wallpapers:

1. Download a sample `.xdmskin` package from the [`v1.4.0` release](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/tag/v1.4.0) or [`sample-skins/`](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-skins):
   - [`retro-hifi.xdmskin`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/retro-hifi.xdmskin) (Retro Hi-Fi Console)
   - [`anime-sakura.xdmskin`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/anime-sakura.xdmskin) (Anime Sakura Studio)
   - [`steampunk-brass.xdmskin`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/steampunk-brass.xdmskin) (Steampunk Brass Works)
   - [`modern-aurora.xdmskin`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/modern-aurora.xdmskin) (Modern Aurora Frost)
   - [`synthwave-outrun.xdmskin`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/synthwave-outrun.xdmskin) (Synthwave Outrun 1986)
   - [`cyber-neon.xdmskin`](https://github.com/jakepanlilio2000/XDM-Enhanced/releases/download/v1.4.0/cyber-neon.xdmskin) (Cyber Neon)
2. In XDM Enhanced &rarr; **Settings > Appearance** &rarr; click **Install Skin**.
3. Select the `.xdmskin` file.
4. The skin is validated and installed into your profile's `skins/` directory, then applied instantly:
   - **Windows:** `%LOCALAPPDATA%\xdm-enhanced\skins\`
   - **macOS:** `~/Library/Application Support/xdm-enhanced/skins/`
   - **Linux:** `~/.local/share/xdm-enhanced/skins/` (or `$XDG_DATA_HOME/xdm-enhanced/skins/`)
   - *(If launched with `-Dxdm.data.dir=<path>`, skins are stored under `<path>/skins/`.)*

---

## 4. Modal Dialog Legibility Preservation

To guarantee dialog readability regardless of your chosen wallpaper:
- The `SkinStyleResolver` continuously calculates background luminance.
- If a chosen background has insufficient contrast against default text colors, an automatic contrast scrim is blended beneath text labels.
- Modal dialogs apply an opacity cap (maximum 30%) on background artwork.

---

## 5. Security & Safe Fallback

To protect users against corrupt archives:
- **Zip Slip Defense:** Archives containing malicious path traversals (`../`) are rejected immediately.
- **Executable Blocking:** Packages containing `.exe`, `.dll`, `.class`, or shell scripts are rejected.
- **Safe Fallback:** If a skin file is corrupted or missing required assets, XDM Enhanced automatically falls back to default FlatLaf to ensure the application remains fully operable.

---

## Related Articles

* [[Skin Developer Quick Start|Skin-Developer-Quick-Start]]: Authoring your own `.xdmskin` packages.
* [[Skin Schema & UI Slots|Skin-Schema-and-UI-Slots]]: Complete technical reference for `skin.json`.
* [[Troubleshooting by Symptom|Troubleshooting-by-Symptom]]: Diagnosing missing wallpaper or visual glitches.

