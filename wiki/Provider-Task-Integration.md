# Provider Task Integration & Subprocess Safety

Learn how to implement custom download providers via the **SDK v2 `DownloadProvider` SPI** and safely bridge external media engines or subprocesses to XDM Enhanced.

---

## 1. The Central Download Provider Architecture

In SDK v2, download providers register via `void PluginContext.registerDownloadProvider(DownloadProvider provider)` and submit active tasks through `long PluginContext.submitPluginTask(PluginDownloadRequest request, PluginDownloadTask task)` (which returns a non-negative task ID, or `-1L` on failure):

```
[ External Engine / yt-dlp Subprocess ]
                   │
                   ▼ (DownloadProgressEvent notifications)
┌──────────────────────────────────────────────────────────┐
│ DownloadProvider & PluginDownloadTask                    │
│   ├── canHandle(String url) -> boolean                   │
│   ├── createDownloadTask(PluginDownloadRequest request)  │
│   └── start(), pause(), resume(), cancel()               │
└──────────────────────────────────────────────────────────┘
                   │
                   ▼ (PluginDownloadBridge)
[ Main Transfer Table / Classic Cards / Tray ]
```

---

## 2. Implementing `DownloadProvider` and `PluginDownloadTask`

### 2.1 Implementing `DownloadProvider`

```java
package com.example.plugin;

import xdm.plugin.api.download.DownloadProvider;
import xdm.plugin.api.download.PluginDownloadTask;
import xdm.plugin.api.models.PluginDownloadRequest;

public class MyDownloadProvider implements DownloadProvider {
    @Override
    public String getName() {
        return "My Custom Media Downloader";
    }

    @Override
    public boolean canHandle(String url) {
        return url != null && (url.contains("example.com/video/") || url.contains("myservice.org/media/"));
    }

    @Override
    public PluginDownloadTask createDownloadTask(PluginDownloadRequest request) throws Exception {
        return new MyDownloadTask(request);
    }
}
```

Registering the provider in `XdmPlugin.init(PluginContext context)`:

```java
// Note: registerDownloadProvider and registerUrlRecognizer both return void.
context.registerDownloadProvider(new MyDownloadProvider());
```

### 2.2 Implementing `PluginDownloadTask`

```java
package com.example.plugin;

import xdm.plugin.api.download.DownloadProgressEvent;
import xdm.plugin.api.download.DownloadProgressListener;
import xdm.plugin.api.download.PluginDownloadTask;
import xdm.plugin.api.models.PluginDownloadRequest;
import java.io.File;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class MyDownloadTask implements PluginDownloadTask {
    private final PluginDownloadRequest request;
    private final List<DownloadProgressListener> listeners = new CopyOnWriteArrayList<>();
    private volatile TaskState state = TaskState.READY;
    private volatile long downloadedBytes = 0L;
    private volatile long totalBytes = -1L;
    private volatile float transferSpeed = 0f;
    private volatile String errorMessage = null;

    public MyDownloadTask(PluginDownloadRequest request) {
        this.request = request;
    }

    @Override public void start() {
        state = TaskState.DOWNLOADING;
        notifyProgress("Starting transfer");
        // Launch asynchronous transfer and emit DownloadProgressEvent updates
    }

    @Override public void pause() { state = TaskState.PAUSED; notifyProgress("Paused"); }
    @Override public void resume() { state = TaskState.DOWNLOADING; notifyProgress("Resumed"); }
    @Override public void cancel() { state = TaskState.CANCELED; notifyProgress("Canceled"); }

    @Override public TaskState getState() { return state; }
    @Override public long getDownloadedBytes() { return downloadedBytes; }
    @Override public long getTotalBytes() { return totalBytes; }
    @Override public float getTransferSpeed() { return transferSpeed; }
    @Override public String getErrorMessage() { return errorMessage; }

    @Override public File getOutputFile() {
        if (request.getDestinationFolder() == null || request.getFileName() == null) return null;
        return new File(request.getDestinationFolder(), request.getFileName());
    }

    @Override public void addProgressListener(DownloadProgressListener listener) {
        if (listener != null) listeners.add(listener);
    }

    @Override public void removeProgressListener(DownloadProgressListener listener) {
        listeners.remove(listener);
    }

    private void notifyProgress(String message) {
        DownloadProgressEvent event = new DownloadProgressEvent(
            downloadedBytes, totalBytes, transferSpeed, -1L, state, message
        );
        for (DownloadProgressListener listener : listeners) {
            listener.onProgress(event);
        }
    }
}
```

### 2.3 Returning Results from Post-Download Processors (`ProcessingResult`)

When implementing a `PostDownloadProcessor`, return a `xdm.plugin.api.processors.ProcessingResult` using one of its factory helpers:
- `ProcessingResult.success()` / `ProcessingResult.success(String message)`
- `ProcessingResult.modified(File newFile, String message)`
- `ProcessingResult.rejected(String reason)`
- `ProcessingResult.skipped(String reason)`

---

## 3. Subprocess Execution Safety Guidelines

When invoking external helper binaries (e.g. `yt-dlp`, `ffmpeg`, `aria2c`):

### 1. Reject Command-Line String Concatenation:
```java
// VULNERABLE TO COMMAND INJECTION — NEVER DO THIS:
Runtime.getRuntime().exec("yt-dlp.exe " + userSuppliedUrl);
```

### 2. Use `ProcessBuilder` with Explicit Argument Arrays:
```java
// SAFE — Arguments passed as discrete array elements:
List<String> command = new ArrayList<>();
command.add(pathToExecutable);
command.add("--newline");
command.add("--no-colors");
command.add("--output");
command.add(destinationPath + "/%(title)s.%(ext)s");
command.add(userSuppliedUrl);

ProcessBuilder pb = new ProcessBuilder(command);
pb.redirectErrorStream(true); // Merge stderr into stdout
Process process = pb.start();
```

### 3. Consume Output Streams Asynchronously:
Never read process output synchronously on the calling thread. Always consume `process.getInputStream()` on a dedicated daemon thread to prevent OS pipe buffer deadlocks:

```java
Thread readerThread = new Thread(() -> {
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
        String line;
        while ((line = reader.readLine()) != null) {
            parseProgressFromOutput(line);
        }
    } catch (IOException e) {
        context.logError("Failed reading process output", e);
    }
});
readerThread.setDaemon(true);
readerThread.start();
```

---

## Related Developer Articles & Official Guides

* Detailed Guide: [`docs/PLUGIN_DEVELOPMENT.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_DEVELOPMENT.md)
* Complete API Reference: [`docs/PLUGIN_API_REFERENCE.md`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/docs/PLUGIN_API_REFERENCE.md)
* [[Plugin SDK Quick Start|Plugin-SDK-Quick-Start]]: Building your plugin.
* [[Plugin API Version Compatibility|Plugin-API-Version-Compatibility]]: Ensuring version range safety.
* Sample implementation: [`sample-plugins/ytdlp-downloader-plugin/`](https://github.com/jakepanlilio2000/XDM-Enhanced/tree/master/sample-plugins/ytdlp-downloader-plugin).
