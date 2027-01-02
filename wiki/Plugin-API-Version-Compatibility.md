# Plugin API Version Compatibility Guide

Learn how **XDM Enhanced** ensures long-term plugin stability and prevents host updates from breaking third-party extensions through semantic version range matching and legacy bridging.

---

## 1. The Public SPI Contract vs Application Internals

To ensure that plugin code remains completely decoupled from desktop application refactoring:

```
[ Your Third-Party Plugin (.xdmplugin) ]
               │
               ▼ (Compiles against xdm:xdm-plugin-api:1.4.0, scope: provided)
┌──────────────────────────────────────────────────────────┐
│ xdm-plugin-api-1.4.0.jar (Host API_VERSION = "1.1.0")    │
│   ├── XdmPlugin / PluginContext / Registration           │
│   ├── DownloadProvider / PluginDownloadTask              │
│   ├── UrlRecognizer / FormatDetector / MediaProvider     │
│   ├── PostDownloadProcessor / ProcessingResult           │
│   ├── ProxyProvider / VpnStatusProvider                  │
│   ├── PluginTheme & UI Contributors                      │
│   └── EventTopics / EventSubscription                    │
└──────────────────────────────────────────────────────────┘
               ▲
               │ (Implements & enforces via PluginFilteringClassLoader)
[ XDM Enhanced Host Application (xdm-app) ]
```

### Strict Architectural Boundaries:
- **Permitted Imports:** Only packages beginning with `xdm.plugin.api.*` and standard JDK classes.
- **Prohibited Imports:** Plugins must **never** import `xdm.app.*`, `xdm.core.*`, `xdm.manager.*`, `xdm.capture.*`, or `xdm.torrent.*`. `PluginFilteringClassLoader` isolates third-party plugins from internal host classes.

### Registration Return Types (`PluginContext`)
- **`void` methods:** `registerDownloadProvider(DownloadProvider)`, `registerMediaProvider(MediaProvider)`, `registerUrlRecognizer(UrlRecognizer)`, `registerFormatDetector(FormatDetector)`, `registerPostDownloadHook(PostDownloadHook)`, `registerContextMenuContributor(...)`, `registerToolbarContributor(...)`, `registerSettingsPanel(...)`, `registerCommand(...)`.
- **`Registration`-returning methods:** `registerContextMenu(...)`, `registerToolbar(...)`, `registerSettings(...)`, `registerDetailsSection(...)`, `registerStatusIndicator(...)`, `registerProxyProvider(...)`, `registerVpnStatusProvider(...)`, `registerPostDownloadProcessor(...)`, `registerDashboardWidget(...)`, `registerMetadataEnricher(...)`.

---

## 2. API Versioning & Semantic Ranges (`minApiVersion` / `maxApiVersion` / `apiCompatibility`)

In your plugin's `plugin.json` manifest (`PluginManifest.kt`), declare API version requirements:

```json
"minApiVersion": "1.1.0",
"maxApiVersion": "2.0.0",
"apiCompatibility": ">=1.1.0 <2.0.0"
```

### Supported `apiCompatibility` Range Syntax (`PluginManifestValidator.evaluateVersionRange`):

| Manifest Syntax | Range Meaning | Compatible with Host `1.1.0`? |
|:---|:---|:---:|
| `>=1.0.0 <2.0.0` | `>= 1.0.0` and `< 2.0.0` | Yes |
| `[1.0.0, 2.0.0)` | Interval notation (`>= 1.0.0` and `< 2.0.0`) | Yes |
| `^1.0.0` | Caret range (`>= 1.0.0` and `< 2.0.0`) | Yes |
| `~1.1.0` | Tilde range (`>= 1.1.0` and `< 1.2.0`) | Yes |
| `"minApiVersion": "1.1.0"` | Requires host `API_VERSION >= 1.1.0` | Yes |
| `[2.0.0, 3.0.0)` | Requires API v2.x host | No (`INCOMPATIBLE`) |

### Backward Compatibility:
- Plugins compiled against `xdm-plugin-api` `1.0.0` implementing `xdm.plugin.api.XdmPlugin` continue to load on the `1.1.0` host API.
- `PluginCapability.parse(...)` normalizes legacy capability aliases (`URL_RECOGNIZER`, `TOOLBAR_ACTION`, `COMMAND`, `POST_DOWNLOAD`, `METADATA_ENRICHMENT`, `ENRICHER`, `AUTOMATION`).

---

## 3. Host Verification & Error Reporting

During desktop startup or manual installation (`PluginManifestValidator.validateManifest`):
1. The host parses `plugin.json` and validates `minApiVersion`, `maxApiVersion`, `apiCompatibility`, `minAppVersion`, and `targetPlatforms`.
2. It compares those constraints against `PluginManager.API_VERSION` (currently `"1.1.0"`).
3. If the host version falls outside the declared range:
   - The plugin is marked **`INCOMPATIBLE`**.
   - A diagnostic error is displayed in **Settings > Plugins**, for example:
     `"API version '1.1.0' is below required range '[2.0.0, 3.0.0)'."`
     or
     `"Plugin requires API version '>=2.0.0', but host API version is '1.1.0'."`
   - The host application continues running normally without crashing or corrupting task states.

---

## Related Developer Articles & Official Guides

* Detailed Guide: [`docs/PLUGIN_DEVELOPMENT.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_DEVELOPMENT.md)
* Complete API Reference: [`docs/PLUGIN_API_REFERENCE.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_API_REFERENCE.md)
* Migration Guide: [`docs/PLUGIN_V1_TO_V2_MIGRATION_GUIDE.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_V1_TO_V2_MIGRATION_GUIDE.md)
* [[Plugin SDK Quick Start|Plugin-SDK-Quick-Start]]: Writing your first plugin.
* [[Provider Task Integration|Provider-Task-Integration]]: Submitting tasks to the central scheduler.
* [[Architecture Overview|Architecture-Overview]]: Subsystem boundaries.
