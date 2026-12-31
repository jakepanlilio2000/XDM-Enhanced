# Translating XDM Enhanced

Thank you for helping translate **XDM Enhanced**! Contributions are accepted directly through GitHub pull requests to [`jakepanlilio2000/XDM-Enhanced`](https://github.com/jakepanlilio2000/XDM-Enhanced).

> **Note:** Upstream XDM uses Weblate (`subhra74/xdm`), which does **not** submit pull requests to this fork. To contribute translations to XDM Enhanced, edit the language file directly and open a pull request here.

## How to contribute a translation

1. Fork and clone [`jakepanlilio2000/XDM-Enhanced`](https://github.com/jakepanlilio2000/XDM-Enhanced).
2. Copy `xdm-app/src/main/resources/lang/en.txt` to `xdm-app/src/main/resources/lang/<code>.txt` (for a new language) or open the existing `<code>.txt` file to update it (for example `de.txt`, `fr.txt`, `zh-cn.txt`, `pt-br.txt`).
3. Translate the values (right side of `=`) while keeping the keys and placeholders intact.
4. Test your translation locally using the override folder (see below) and/or run:
   ```bash
   mvn -pl xdm-app test -DskipTests=false -Dtest=LanguageFilesTest
   ```
5. Open a pull request against `jakepanlilio2000/XDM-Enhanced` with DCO sign-off (`git commit -s`). See [CONTRIBUTING.md](CONTRIBUTING.md).

## Rules for a good translation

- **Keep the placeholders exactly.** Placeholders are filled in by XDM Enhanced when the text is shown:
  - `%s`, `%d` and `%1$s`: you may move them inside the sentence, but every one must stay.
    `%2$s ... %1$s` lets you swap their order.
  - `%free%`, `%needed%`, `%folder%`, `%total%`: these are names, so don't translate them.
  - `%%` is a literal percent sign.

  If a placeholder is missing or changed, the automated test (`LanguageFilesTest`) fails, and XDM Enhanced falls back to English for that text.
- **`LANGUAGE_NAME`** is the name of your language as it appears in XDM Enhanced's language list, for example `Deutsch (German)`.
- **Keep it short where English is short.** Menu items, buttons and column headers have limited room.
- An untranslated text shows in English. It is fine to translate a language incrementally.

## Preview your translation in XDM Enhanced

You can load your work into your installed copy of XDM Enhanced and see how it looks before opening a pull request:

1. Open **Settings → Language** (also accessible from **Settings → General → Language**) and click **Open folder** next to translation files. The override folder is:
   - Windows: `%LOCALAPPDATA%\xdm-enhanced\lang\`
   - macOS: `~/Library/Application Support/xdm-enhanced/lang/`
   - Linux: `$XDG_DATA_HOME/xdm-enhanced/lang/` (usually `~/.local/share/xdm-enhanced/lang/`)
2. Place your file in that folder, named strictly with its language code (for example `de.txt` or `pt-br.txt`).
3. Select the language in **Settings → General → Language** (or **Settings → Language**). XDM Enhanced applies language changes **live** without requiring a restart.

A file in `xdm-enhanced/lang/` takes priority over the bundled translation. Any key it omits still falls back to the bundled translation or English.

To revert to the bundled translation, delete your override file from `xdm-enhanced/lang/` and reselect the language (or restart XDM Enhanced).

## File format and checks

- `xdm-app/src/main/resources/lang/en.txt` is the English source file containing every key.
- `xdm-app/src/main/resources/lang/<code>.txt` holds one file per language in `java.util.Properties` format, encoded as UTF-8.
- Currently bundled: 32 language files in `xdm-app/src/main/resources/lang/`.

`LanguageFilesTest` verifies that every language file:

- is valid UTF-8;
- uses only keys that exist in `en.txt`;
- has no duplicate keys;
- preserves the same placeholders as English;
- defines `LANGUAGE_NAME`.
