# Building XDM Enhanced from Source

Complete instructions for cloning, compiling, and running automated regression tests for **XDM Enhanced** on your local development workstation.

---

## 1. Toolchain Prerequisites

| Component | Minimum Version | Recommended | Verification Command |
|:---|:---|:---|:---|
| **Java Development Kit** | OpenJDK 25 | Liberica JDK `25.0.5.1` (Windows/macOS) / JBR `25.0.5.1` (Linux packaging) | `java -version` |
| **Apache Maven** | 3.9.0 | 3.9.9+ | `mvn -v` |
| **Git** | 2.30 | Latest | `git --version` |

### Maven Toolchain Setup (`~/.m2/toolchains.xml`)

Because `xdm-app` compiles at Java 25 (`java.lang.foreign`), the root `pom.xml` selects JDK 25 via `maven-toolchains-plugin` regardless of which JDK Maven itself runs on. Before building, copy [`packaging/toolchains.sample.xml`](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/packaging/toolchains.sample.xml) to `~/.m2/toolchains.xml` (or merge into your existing file) and set `<jdkHome>` to your installed JDK 25 directory. Without a matching entry, the build stops with `"Cannot find matching toolchain"`.

> `xdm-plugin-api`, `xdm-core`, `xdm-capture`, `xdm-torrent`, and `xdm-manager` target Java 8 bytecode — that is a compiler target, not a second toolchain.

---

## 2. Cloning the Codebase

Clone the canonical repository from GitHub:

```bash
git clone https://github.com/jakepanlilio2000/XDM-Enhanced.git
cd XDM-Enhanced
```

---

## 3. Compiling with Apache Maven

XDM Enhanced is a multi-module Maven project. The root `pom.xml` orchestrates compilation across `xdm-plugin-api`, `xdm-core`, `xdm-capture`, `xdm-torrent`, `xdm-manager`, and `xdm-app`. Tests are skipped by default (`<skipTests>true</skipTests>`), so pass `-DskipTests=false` to execute them.

```bash
# Full clean compilation and automated unit testing
mvn clean package -DskipTests=false

# Accelerated build (skips running automated tests)
mvn clean package -DskipTests
```

### Generated Build Artifacts:
- **Runnable Desktop Fat JAR:** `xdm-app/target/xdm-app.jar` (built by `maven-assembly-plugin` with `jar-with-dependencies`)
- **Standalone Plugin Developer API:** `xdm-plugin-api/target/xdm-plugin-api-1.4.0.jar`

---

## 4. Running the Local Application

Launch the desktop client directly from the compiled fat JAR:

```bash
java -jar xdm-app/target/xdm-app.jar
```

To run with an isolated data directory (config, download state, logs, plugins, skins):
```bash
java -Dxdm.data.dir=./dev-profile -jar xdm-app/target/xdm-app.jar
```

---

## 5. Running Automated Regression Tests

Always pass `-DskipTests=false` because root `pom.xml` defaults `<skipTests>true</skipTests>`:

```bash
# Run full project test suite
mvn test -DskipTests=false

# Test browser integration loopback handshake
mvn test -DskipTests=false -Dtest=BrowserIntegrationHandshakeTest

# Test full-UI declarative skin contract and theme fallback
mvn test -DskipTests=false -Dtest=FullUiSkinContractTest

# Test clipboard privacy filter and HEAD preflight discovery
mvn test -DskipTests=false -Dtest=ClipboardAndPreflightTest

# Test plugin API v2 range matching and task adapter bridge
mvn test -DskipTests=false -Dtest=PluginApiV2AndTaskAdapterTest

# Test yt-dlp download list integration
mvn test -DskipTests=false -Dtest=YtDlpDownloadListIntegrationTest
```

---

## 6. Native Packaging Scripts

Packaging scripts are located in `packaging/`:
- **Windows NSIS Installer (`.exe`) & WiX MSI (`.msi`):** Run `packaging\build-bundle.ps1 -Arch x64 -Type nsis -SkipBuild` (NSIS `3.10+`) or `packaging\build-bundle.ps1 -Arch x64 -Type msi -SkipBuild` (WiX Toolset `7`; supports `arm64`). Pass `-ReuseImage` to reuse an existing app-image when building NSIS after MSI.
- **macOS Disk Image (`.dmg`):** Run `packaging/build-bundle.sh -s --type dmg` (creates an APFS `.dmg` with ad-hoc signing).
- **Linux Packages (`.deb`, `.rpm`, `.pkg.tar.zst`, `.tar.gz`):** Run `packaging/build-linux.sh -s --arch x64` (or `arm64`) using Docker and [NFPM](https://nfpm.goreleaser.com/) `2.49.2` with `packaging/linux/nfpm.yaml`.

---

## 7. Building & Testing the Android App

The Android client lives in `xdm-android/` and builds with Gradle (requires JDK 25 and Android SDK `platforms;android-37.0` + `build-tools;37.0.0`):

```bash
cd xdm-android
./gradlew :adblock:test :app:testDebugUnitTest
./gradlew :app:assembleDebug :app:assembleRelease
```

---

## Related Developer Articles

* [[Architecture Overview|Architecture-Overview]]: Modular layout and internal subsystems.
* [[Plugin SDK Quick Start|Plugin-SDK-Quick-Start]]: Building custom plugins with `xdm-plugin-api`.
* [[Contributing & Security|Contributing-and-Security]]: Guidelines for submitting pull requests.

