# Contributing to XDM Enhanced

Thank you for your interest in contributing to **XDM Enhanced**! As an open-source, community-driven project, we welcome code contributions, bug reports, documentation enhancements, and new translations.

---

## 1. Reporting Issues & Filing Bugs

Before opening a new issue on GitHub:
1. Search the [GitHub Issue Tracker](https://github.com/jakepanlilio2000/XDM-Enhanced/issues) to see if the issue has already been reported.
2. Check the [Troubleshooting & Diagnostics Guide](/troubleshooting) to see if self-repair resolves the problem.

### Bug Report Checklist
When filing a bug, please include:
- **Application Version:** (e.g., `v1.4.0`)
- **Operating System:** (e.g., Windows 11 x64, Ubuntu 24.04, macOS 15, Android 15)
- **Browser & Extension Version:** (e.g., Google Chrome 130, Chromium MV3 v3.7.0 / v1.4.0)
- **Steps to Reproduce:** Exact URLs or actions that trigger the failure.
- **Log Output:** Relevant error logs from the `xdm-enhanced` profile folder (`%LOCALAPPDATA%\xdm-enhanced\logs\` on Windows, `~/Library/Application Support/xdm-enhanced/logs/` on macOS, `~/.local/share/xdm-enhanced/logs/` on Linux) or extension console.

---

## 2. Development & Pull Request Workflow

1. **Fork the Repository:** Create your own fork on GitHub.
2. **Branch from `master`:**
   ```bash
   git checkout -b feature/my-enhancement master
   ```
3. **Write Clean, Tested Code:**
   - Adhere to existing Kotlin and Java code formatting conventions.
   - Preserve existing code comments and docstrings.
   - Add unit tests for any new features or bug fixes under `xdm-app/src/test/java/xdm/`.
4. **Run Regression Tests:**
   Ensure JDK 25 is configured in `~/.m2/toolchains.xml` (see `packaging/toolchains.sample.xml`), then run the test suite (note that `skipTests` defaults to `true` in `pom.xml`):
   ```bash
   mvn test -DskipTests=false
   ```
5. **Submit a Pull Request:**
   - Provide a clear, concise description of what the PR accomplishes and reference any related issue numbers (`Fixes #123`).

---

## 3. Contributing Translations

XDM Enhanced supports 32 bundled language interfaces. Translations are stored as UTF-8 `java.util.Properties` files in:
```
xdm-app/src/main/resources/lang/
├── en.txt        # English (Base template)
├── de.txt        # German
├── es.txt        # Spanish
├── fr.txt        # French
├── zh-cn.txt     # Chinese (Simplified)
└── ...
```

To add or update a language:
1. Copy `en.txt` to `<code>.txt` (e.g., `de.txt` or `zh-cn.txt`).
2. Translate the values on the right side of the `=` delimiter while keeping placeholders intact and setting `LANGUAGE_NAME`.
3. Preview live by dropping the file into `xdm-enhanced/lang/` (via **Settings → Language → Open folder** or **Settings → General → Language**) and selecting it — XDM Enhanced switches languages live without restarting.
4. Submit your translation file in `xdm-app/src/main/resources/lang/<code>.txt` via a pull request (checked by `LanguageFilesTest`). See [TRANSLATING.md](https://github.com/jakepanlilio2000/XDM-Enhanced/blob/master/TRANSLATING.md).

