# Code Signing Policy

## Current Status

Release builds published from [`jakepanlilio2000/XDM-Enhanced`](https://github.com/jakepanlilio2000/XDM-Enhanced) are **currently unsigned**.

This repository is an independently maintained fork of Xtreme Download Manager and is **not** covered by upstream SignPath Foundation certificates or any other third-party code signing program at this time.

Because release installers and executables are unsigned:
- **Windows:** Microsoft Defender SmartScreen may display an "Unknown publisher" prompt on first run.
- **macOS:** Gatekeeper may block launching the `.app`/`.dmg` until explicitly allowed via System Settings → Privacy & Security.
- **Firefox:** Released `.xpi` add-on archives are currently unsigned (use Firefox Developer Edition/Nightly/ESR or temporary loading via `about:debugging`).

## Verifying Release Integrity

Every published release on [GitHub Releases](https://github.com/jakepanlilio2000/XDM-Enhanced/releases) includes a `SHA256SUMS.txt` file generated from the release build artifacts. Before installing or running a downloaded file, verify its SHA-256 digest:

```powershell
# Windows (PowerShell)
Get-FileHash -Algorithm SHA256 .\XDM-Enhanced-Setup-v1.2.0-win-x64.exe
```

```bash
# Linux / macOS
sha256sum XDM-Enhanced-Setup-v1.2.0-win-x64.exe
```

Compare the computed hash against the corresponding line in `SHA256SUMS.txt` on the matching GitHub Release page.

## Build Transparency & Future Plans

- Official release artifacts are built from tagged commits in [`jakepanlilio2000/XDM-Enhanced`](https://github.com/jakepanlilio2000/XDM-Enhanced) via GitHub Actions workflows.
- Code signing for Windows installers and macOS notarization may be evaluated in the future once sustainable signing infrastructure is available. This policy will be updated if and when signed builds begin shipping.

## Privacy Policy

See the full [Privacy Policy](PRIVACY.md) for details on network connections, local data storage, and privacy guarantees.

## Reporting a Problem

If you suspect a release artifact has been tampered with, fails checksum verification, or exhibits unexpected behavior, please:
- Open an issue at <https://github.com/jakepanlilio2000/XDM-Enhanced/issues>, or
- For security vulnerabilities, submit a private report via [GitHub Security Advisories](https://github.com/jakepanlilio2000/XDM-Enhanced/security/advisories/new) (see [SECURITY.md](SECURITY.md)).
