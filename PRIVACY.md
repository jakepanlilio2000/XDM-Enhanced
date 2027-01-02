# XDM Enhanced: Privacy Policy

*Last updated: January 2027*

XDM Enhanced is a free, open-source download manager for Windows, macOS, Linux,
and Android (where built from this repository). This policy explains what XDM Enhanced sends over the network, what it keeps on
your device, and what it shares. The desktop app is covered first; the Android app has its own
section, [XDM Enhanced for Android](#xdm-enhanced-for-android). The companion browser extension has its own policy:
[browser-extension/chrome-store/PRIVACY.md](browser-extension/chrome-store/PRIVACY.md).

## Summary

- XDM Enhanced has **no accounts, no analytics, no tracking, no advertising and no crash reporting**.
- XDM Enhanced sends nothing about you or your downloads to the developer or to any third party.
- Everything XDM Enhanced stores stays **on your computer**, in its own data folder (`xdm-enhanced`).
- Network connections are limited to downloads and BitTorrent transfers you initiate, optional update checks against GitHub Releases, and (only if you enable it) local-only clipboard URL detection.

## Network connections

| Connection | When | What is sent |
|---|---|---|
| The servers of the files you download | When you start or resume a download | The request needed to fetch the file: its address, and the headers and cookies the browser used for it (see below) |
| BitTorrent peers, trackers, and DHT/PEX/LSD nodes | When you add or resume a torrent or magnet link | Standard BitTorrent protocol traffic (info-hash, piece requests, peer exchange metadata, and your IP address as required by peer-to-peer transfers). Disable DHT/PEX/LSD in BitTorrent settings if not wanted |
| `api.github.com/repos/jakepanlilio2000/XDM-Enhanced/releases` | At startup (when update checking is enabled) or when manually checking for updates | A plain request for the latest XDM Enhanced release metadata. Nothing about you or your downloads is included; GitHub sees your IP address as with any web request |
| The proxy server you configured (or a user-installed proxy provider plugin) | When you set up a proxy | Download traffic goes through it, and proxy credentials when the proxy asks for them |
| A local server on `127.0.0.1:8597` | While XDM Enhanced runs | Not a connection to the internet: it accepts downloads and detected videos from the XDM Enhanced browser extension on the same computer only |

When the update check finds a newer version, XDM Enhanced shows a notification/banner linking to the
matching release on [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases)
(and project documentation on [jakepanlilio2000.github.io/XDM-Enhanced/](https://jakepanlilio2000.github.io/XDM-Enhanced/)).

## Optional clipboard monitoring

Clipboard monitoring is **disabled by default** (`monitorClipboard = false`). If you explicitly enable it in Settings, XDM Enhanced inspects clipboard text strictly **on your device** to detect supported download URLs and offers to start a transfer. Non-URL text is ignored and clipboard contents are never transmitted to any developer server or logged in full.

## Data from the browser extension

When the extension hands a download to XDM, it passes the file's address, the page it came from,
the request headers (such as `User-Agent` and `Referer`) and the site's cookies for that download.
XDM uses them only to make the same request the browser would, so the server returns the same file.
They are sent only to the server hosting that file.

## What XDM stores on your computer

XDM Enhanced keeps its state in a data folder that only your user account can read:

- Windows: `%LOCALAPPDATA%\xdm-enhanced`
- macOS: `~/Library/Application Support/xdm-enhanced`
- Linux: `$XDG_DATA_HOME/xdm-enhanced` (usually `~/.local/share/xdm-enhanced`)

You can override this location with `-Dxdm.data.dir=<path>`. (Upstream `xdm-app` data is never modified or automatically imported unless explicitly requested with `--import-legacy` / `-Dxdm.import.legacy=true`.)

It contains:

- Your settings.
- The download list: file names, addresses, sizes, save locations and progress.
- Per-download state needed to resume, including the captured headers and cookies, and the partly
  downloaded data.
- Log files, which can include download addresses and errors, for troubleshooting.

Usernames and passwords you type when a server or proxy asks for them are kept in memory only for the
current session; XDM does not write passwords to disk.

Finished files are saved where you choose. Like a web browser, XDM marks them as downloaded from the
internet (the `Zone.Identifier` stream on Windows, the quarantine attribute on macOS, the origin
attributes on Linux), recording the file's address and the page it came from, so your system's
security checks still apply to them.

Deleting a download from the list removes its stored state. Uninstalling XDM and deleting the data
folder above removes everything XDM kept.

## XDM Enhanced for Android

The Android app (`io.github.jakepanlilio2000.xdmenhanced`) follows the same rules: **no accounts, no analytics, no tracking, no advertising and
no crash reporting**, and nothing about you, your browsing or your downloads is sent to the developer
or to any third party. It never runs background telemetry or automatic update checks; checking for a newer APK release against GitHub Releases only happens when you manually tap **Check for updates** in Settings.

### Network connections

| Connection | When | What is sent |
|---|---|---|
| The websites you open in XDM Enhanced's browser | When you browse | What any web browser sends: the page request, and the cookies and data those sites set |
| The servers of the files you download | When you start or resume a download | The request needed to fetch the file: its address, and the headers and cookies the page used for it |
| BitTorrent peers, trackers, and DHT/PEX/LSD nodes (`libtorrent4j`) | When you add or resume a torrent or magnet link | Standard BitTorrent protocol traffic (info-hash, piece requests, peer exchange metadata, and your IP address as required for P2P transfers) |
| Your search engine (Google by default) | When you type a search in the address bar | Your search words, as with any browser |
| Filter-list sites (for example easylist.to, filters.adtidy.org, ublockorigin.github.io, cdn.jsdelivr.net) | About once a day on Wi-Fi, only for ad-blocking lists you added yourself | A plain request for the list. The built-in lists ship inside the app and are not downloaded |
| `api.github.com/repos/jakepanlilio2000/XDM-Enhanced/releases` | Only when you manually tap **Check for updates** in Settings | A plain request for the latest release metadata and APK download link. Nothing about you, your device, or your downloads is sent |

### What the app stores on your device

Everything stays in the app's private storage, which other apps cannot read:

- Your settings, and the per-site browser choices (ad blocking, pop-ups, JavaScript, desktop mode).
- The download list and the state needed to resume HTTP, stream, and BitTorrent transfers, including
  per-download speed limits, queue positions, and the headers and cookies captured for them.
- Browser history and bookmarks, and the cookies and site data the WebView keeps, like any browser.
  You can clear history from the Library screen. Private tabs keep no history, and their cookies and
  site data are deleted when they close.
- Certificate exceptions: sites whose certificate you chose to trust after a warning (the site name, the
  certificate's fingerprint and the date). You can review and remove them in Settings.
- Ad-blocking lists you added.

Usernames and passwords entered in HTTP Basic/Digest/NTLM prompts are kept in memory for the active
transfer session only. SHA-256 and MD5 checksum verification runs entirely locally on your device.

Finished files are saved in the folder you choose (`Download/XDM` by default, or any SAF folder you grant access to). Uninstalling the app
removes everything in its private storage; your downloaded files stay where they were saved.

### Permissions

- **Internet and network state:** to browse and download, and to wait for Wi-Fi when you ask it to.
- **Notifications, foreground service, wake lock:** to show download progress and keep downloads
  running while the app is in the background.
- **Storage (Android 7 to 10 only):** to save files in the `Download` folder.

When you switch to the app, it checks the clipboard for a copied link and offers to download it. The
clipboard is read on your device only and is never sent anywhere.

## Data sharing

XDM does not sell, share or transfer your data to anyone. Logs and settings leave your device only
if you choose to attach them to a bug report yourself.

## Children

XDM collects no personal information from anyone, including children.

## Changes

If this policy changes, the new version will be published in this repository with a new date above.

## Contact

Questions about this policy: open an issue at <https://github.com/jakepanlilio2000/XDM-Enhanced/issues>.
