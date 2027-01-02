# XDM Enhanced - Browser Integration: privacy policy

*Last updated: 2 January 2027*

XDM Enhanced - Browser Integration ("the extension") connects your browser to XDM Enhanced
("XDM"), a desktop download manager that runs on the same computer. This policy explains what the
extension reads, where that data goes, and what it keeps.

## Summary

- The extension sends data to **one place only: the XDM Enhanced application on your own computer**,
  at `http://127.0.0.1:8597`. That address never leaves your machine.
- The extension has **no server**. It sends nothing to the developer or to any third party, and
  includes no analytics, tracking, advertising or crash reporting. The only external request is an
  optional user-initiated update check against the GitHub Releases API for
  `jakepanlilio2000/XDM-Enhanced`.
- Nothing is sold, shared or used for any purpose other than downloading the files you choose.
- On first install only, the extension opens the project repository page at
  <https://github.com/jakepanlilio2000/XDM-Enhanced>. It sends no data to that page; GitHub's own
  privacy policy applies there.

## What the extension reads, and why

| Data | When | Why |
|---|---|---|
| Web addresses (URLs) of downloads and media files, and of the tab they came from | While browser monitoring is on | To hand the download or video to XDM Enhanced and name it after the page |
| Request and response headers of those requests (e.g. `Content-Type`, `Content-Length`, `Referer`, `User-Agent`) | Same | XDM Enhanced repeats the exact request the browser made, so the server returns the same file |
| The text of HLS video playlists (`.m3u8` files) a page's video player loads, up to 256 KB each | While browser monitoring is on | Some video sites let a playlist link be used only once, so XDM Enhanced cannot fetch it again; with the text the player received, XDM Enhanced can still list the video's qualities. Nothing else in the page's network traffic is read |
| Subtitle tracks of a page's video player (`<track>` elements): their label, language and address, and the subtitle text the player has loaded, up to 4 MB each | While browser monitoring is on | So XDM Enhanced can list a video's subtitles under their own names and save subtitles the player built itself, which have no address XDM Enhanced could download from. The extension makes no network request for them |
| Cookies for the site of a download | Same, or when you choose "Download with XDM Enhanced" or the bulk picker | Many sites only serve a file to a signed-in visitor; XDM Enhanced needs the same cookies to fetch it |
| Links, images and media addresses on a page, and the page title | Only when you open the bulk picker ("Download all with XDM Enhanced…") on that page | To list them so you can choose which ones to download |

The extension does not read form contents, passwords, keystrokes, or the text of the pages you visit.
On YouTube (youtube.com, youtu.be and related domains) the extension captures nothing and sends
nothing to XDM Enhanced.

## Where the data goes

All of the data above is sent only to the XDM Enhanced application running on your computer, through
the local address `127.0.0.1`. XDM Enhanced uses it to download the files you asked for, and stores
those downloads and their details on your computer. XDM Enhanced itself does not send this data
anywhere else.

## What the extension stores

- In local extension storage: your extension preferences (bulk picker filters, keyword filters,
  theme, preview toggle, badge counter toggle, floating overlay toggle), user-configured site
  exclusion rules, overlay-excluded hosts, a random local `xdmClientId` for long polling, and cached
  update-check metadata.
- In session storage (cleared when the browser closes, or in-memory fallback on older Firefox):
  whether you turned browser monitoring off and temporary video keyframe previews.

Uninstalling the extension removes all stored data.

## Your choices

- Turn **Browser monitoring** off in the extension's popup to stop it taking downloads and detecting
  videos. Downloads then stay with the browser.
- Limit the extension's **Site access** on `chrome://extensions` (or Add-on permissions in Firefox),
  or add domains under **Website Exclusions** in Settings.
- Quit XDM Enhanced: when it is not running, the extension does nothing except periodically check
  whether XDM Enhanced has started.

## Changes

If this policy changes, the new version will be published at this address with a new date above.

## Contact

Questions about this policy: open an issue at
<https://github.com/jakepanlilio2000/XDM-Enhanced/issues>.
