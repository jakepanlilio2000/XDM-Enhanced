# Plugin API v2 Specification

The **XDM Enhanced Plugin Platform (API v2)** enables developers to build third-party download engines, network proxy providers, VPN telemetry listeners, and custom UI views completely decoupled from the desktop application runtime.

---

## 1. Maven Dependency Setup

To create an independent plugin, add `xdm-plugin-api` to your Maven `pom.xml`:

```xml
<dependency>
    <groupId>xdm</groupId>
    <artifactId>xdm-plugin-api</artifactId>
    <version>1.4.0</version>
    <scope>provided</scope>
</dependency>
```

> [!TIP]
> The `xdm-plugin-api-1.4.0.jar` artifact is published in official releases and local repository builds. The host runtime reports `PluginManager.API_VERSION = "1.1.0"`. Always specify `provided` scope because the host application supplies the API runtime at execution.

---

## 2. Plugin Manifest (`plugin.json`)

Every plugin package must include a `plugin.json` in `src/main/resources/`:

```json
{
  "manifestVersion": 2,
  "id": "sample-verifier-plugin",
  "name": "Sample Verifier Plugin",
  "version": "1.0.0",
  "minAppVersion": "1.0.0-beta.4",
  "minApiVersion": "1.1.0",
  "apiCompatibility": ">=1.1.0 <2.0.0",
  "author": "Community Developer",
  "description": "Demonstrates SDK v2 extension points and typed event bus.",
  "license": "GPL-3.0-or-later",
  "entryPoint": "com.example.plugin.SamplePlugin",
  "capabilities": [
    "SETTINGS_PANEL",
    "EVENT_BUS"
  ]
}
```

### Version Compatibility & Semantic Matching
- **`id`:** Must match `^[a-zA-Z0-9_-]{3,64}$` (no dots; hyphenated or underscored IDs only) and must not be a reserved namespace (`core`, `app`, `system`, `xdm`, etc.).
- **`minApiVersion` / `maxApiVersion`:** Declares the minimum/maximum host API version (`PluginManager.API_VERSION` is `"1.1.0"`).
- **`apiCompatibility`:** Supports version range syntax (e.g., `">=1.1.0 <2.0.0"`).
- **Backward Compatibility:** Early plugins implementing `XdmPlugin` continue to load and operate alongside SDK v2 SPIs.

---

## 3. Implementing `XdmPlugin` (SDK v2)

The entry point of your plugin implements `xdm.plugin.api.XdmPlugin`:

```java
package com.example.plugin;

import xdm.plugin.api.*;
import xdm.plugin.api.events.EventSubscription;
import xdm.plugin.api.events.EventTopics;
import java.util.ArrayList;
import java.util.List;

public class SamplePlugin implements XdmPlugin {

    private final List<Registration> registrations = new ArrayList<>();
    private EventSubscription eventSub;
    private PluginContext context;

    @Override
    public String getId() {
        return "sample-verifier-plugin";
    }

    @Override
    public void init(PluginContext context) throws Exception {
        this.context = context;
        context.logInfo("SamplePlugin initialized successfully.");

        // Subscribe to decoupled progress/completion events via typed EventTopics
        eventSub = context.subscribeTopic(EventTopics.DOWNLOAD_COMPLETED, (topic, event) -> {
            context.logInfo("Received completion event on topic: " + topic);
            context.showNotification("Download Finished", "Task completed notification from sample plugin", NotificationLevel.INFO);
        });
    }

    @Override
    public void shutdown() {
        if (eventSub != null) {
            eventSub.close();
        }
        for (Registration reg : registrations) {
            reg.unregister();
        }
        registrations.clear();

        if (context != null) {
            context.logInfo("SamplePlugin shutting down.");
        }
    }
}
```

---

## 4. Custom Download Providers (`DownloadProvider`)

To integrate external download engines (such as `yt-dlp` or specialized protocol extractors) into the main download list:

```java
import xdm.plugin.api.download.DownloadProvider;
import xdm.plugin.api.download.PluginDownloadTask;
import xdm.plugin.api.models.PluginDownloadRequest;

public class MyDownloadProvider implements DownloadProvider {
    @Override
    public String getName() {
        return "Custom Media Downloader";
    }

    @Override
    public boolean canHandle(String url) {
        return url != null && url.contains("myservice.org/media/");
    }

    @Override
    public PluginDownloadTask createDownloadTask(PluginDownloadRequest request) throws Exception {
        return new MyDownloadTask(request);
    }
}
```

Register your provider in `init()` (note: `registerDownloadProvider` returns `void`):
```java
context.registerDownloadProvider(new MyDownloadProvider());
```

---

## 5. Security & Subprocess Execution Guidelines

When invoking external helper binaries (such as `yt-dlp` or `ffmpeg`):

1. **In-Process Boundary:** Java plugins execute within the user's OS desktop account. Newly discovered plugins default to `UNTRUSTED` quarantine until explicitly approved.
2. **Never concatenate shell command strings:**
   ```java
   // UNSAFE — Vulnerable to shell injection:
   Runtime.getRuntime().exec("yt-dlp.exe " + userUrl);
   ```
3. **Always pass arguments via `ProcessBuilder` lists:**
   ```java
   // SAFE — ProcessBuilder with explicit array arguments:
   List<String> cmd = Arrays.asList(
       binaryPath,
       "--newline",
       "--no-colors",
       targetUrl
   );
   ProcessBuilder pb = new ProcessBuilder(cmd);
   ```
4. **Disaster Recovery Safe Mode:** If a plugin causes a crash, launching XDM Enhanced with `--safe-mode` or `--no-plugins` immediately disables third-party plugins.

---

## 6. Packaging & Distribution (`.xdmplugin`)

1. Compile and package your plugin with Maven:
   ```bash
   mvn clean package
   ```
2. Rename the resulting `.jar` archive to `.xdmplugin`:
   ```bash
   mv target/sample-plugin-1.0.0.jar target/sample-plugin.xdmplugin
   ```
3. Users can install your package via **Settings > Plugins > Install from File...** (`Alt+I`).

---

## 7. Authoritative References & Samples

- **Comprehensive Developer Guide:** [`docs/PLUGIN_DEVELOPMENT.md` ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_DEVELOPMENT.md)
- **API Reference Specification:** [`docs/PLUGIN_API_REFERENCE.md` ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_API_REFERENCE.md)
- **V1 to V2 Migration Guide:** [`docs/PLUGIN_V1_TO_V2_MIGRATION_GUIDE.md` ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_V1_TO_V2_MIGRATION_GUIDE.md)
- **User Guide:** [`docs/PLUGIN_MANAGER_USER_GUIDE.md` ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_MANAGER_USER_GUIDE.md)
- **6 Compilable Reference Plugins in Repo:** [`sample-plugins/` ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-plugins)
  - `checksum-verifier-plugin`: Automated SHA-256 verification and context-menu inspection
  - `proxy-provider-sample`: Scoped SOCKS5/HTTP proxy profile management
  - `vpn-status-sample`: Non-privileged VPN client telemetry and status profiles
  - `ui-notification-sample`: Context menus, toolbar buttons, status pills, details tabs, and toast alerts
  - `v2-sample-plugin`: `PostDownloadProcessor`, `Registration` handles, dashboard widgets, and event topics
  - `ytdlp-downloader-plugin`: External media extractor bridge
- **Community Wiki Quick Start:** [Plugin SDK Quick Start ↗](https://github.com/jakepanlilio2000/XDM-Enhanced/wiki/Plugin-SDK-Quick-Start)
