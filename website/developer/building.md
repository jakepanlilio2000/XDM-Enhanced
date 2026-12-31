# Building XDM Enhanced from Source

Follow this guide to set up your local development environment, compile the modular codebase, and run the automated regression test suite.

---

## 1. Prerequisites

Before building, verify the following tools are installed on your workstation:

| Tool | Version Requirement | Verification Command |
|:---|:---|:---|
| **Java Development Kit** | Liberica JDK 25 (or OpenJDK 25) | `java -version` |
| **Apache Maven** | 3.9.0 or higher | `mvn -v` |
| **Git** | 2.30 or higher | `git --version` |

---

## 2. Cloning the Repository

Clone the master branch from GitHub:

```bash
git clone https://github.com/jakepanlilio2000/XDM-Enhanced.git
cd XDM-Enhanced
```

---

## 3. Compiling with Maven

Ensure JDK 25 is registered in `~/.m2/toolchains.xml` (copy from `packaging/toolchains.sample.xml` and update `<jdkHome>`). Then build all submodules (`xdm-plugin-api`, `xdm-core`, `xdm-capture`, `xdm-torrent`, `xdm-manager`, and `xdm-app`):

```bash
# Fast build (pom.xml sets skipTests=true by default)
mvn clean package -DskipTests

# Build and run the full automated test suite
mvn clean package -DskipTests=false
```

### Build Artifact Locations
- **Universal Executable Fat JAR:** `xdm-app/target/xdm-app.jar`
- **Plugin API JAR:** `xdm-plugin-api/target/xdm-plugin-api-1.3.0.jar`

---

## 4. Running the Application Locally

Launch the compiled desktop application directly from the fat JAR output:

```bash
java -jar xdm-app/target/xdm-app.jar
```

To isolate profile state in a temporary directory during testing:
```bash
java -Dxdm.data.dir=/tmp/xdm-test-profile -jar xdm-app/target/xdm-app.jar
```

---

## 5. Running the Test Suite

Because `skipTests` defaults to `true` in `pom.xml`, always pass `-DskipTests=false` when running Maven tests:

```bash
# Run all tests across all modules
mvn test -DskipTests=false

# Run browser integration handshake test
mvn test -DskipTests=false -Dtest=BrowserIntegrationHandshakeTest

# Run full UI skin contract test
mvn test -DskipTests=false -Dtest=FullUiSkinContractTest

# Run clipboard & preflight privacy tests
mvn test -DskipTests=false -Dtest=ClipboardAndPreflightTest

# Run plugin API v2 & task adapter tests
mvn test -DskipTests=false -Dtest=PluginApiV2AndTaskAdapterTest
```

---

## 6. Packaging Native Installers

Native packaging scripts are located in the `packaging/` directory:

- **Windows NSIS Installer (`.exe`):** Requires NSIS 3.x installed. Run `makensis packaging/windows/xdm-installer.nsi`.
- **Windows MSI (`.msi`):** Built using WiX Toolset via `packaging/windows/xdm.wxs`.
- **Linux Packages (`.deb`, `.rpm`, `.pkg.tar.zst`):** Packaged using [NFPM](https://nfpm.goreleaser.com/) via `packaging/linux/nfpm.yaml`.

