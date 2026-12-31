#!/usr/bin/env bash
# Builds the Firefox extension package: browser-extension/build/xdm-firefox-<version>.zip
#
# Runs Mozilla's own linter (web-ext lint) and fails on errors, then zips firefox-extension/
# with manifest.json at the root, minus dotfiles such as .DS_Store.
# The sources are plain, unminified JS, so AMO needs no separate source-code upload.
#
# Usage: browser-extension/package-firefox.sh [--amo-listed]
#   Default: self-hosted build (--self-hosted=true, keeps gecko.update_url).
#   --amo-listed: stages a copy without gecko.update_url and lints with --self-hosted=false.
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
SRC="$HERE/firefox-extension"
OUT_DIR="$HERE/build"
AMO_LISTED=false

for arg in "$@"; do
  case "$arg" in
    --amo-listed) AMO_LISTED=true ;;
    *) echo "error: unknown argument: $arg" >&2; exit 1 ;;
  esac
done

fail() { echo "error: $*" >&2; exit 1; }

command -v node >/dev/null || fail "node is needed to read manifest.json"
command -v npx >/dev/null || fail "npx is needed to run web-ext"

VERSION="$(node -e '
const m = JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"));
const g = (m.browser_specific_settings || {}).gecko || {};
if (!g.id) { console.error("browser_specific_settings.gecko.id is missing"); process.exit(1); }
if (!g.data_collection_permissions) { console.error("gecko.data_collection_permissions is missing (AMO requires it)"); process.exit(1); }
if ((m.name || "").length > 50) { console.error("name is over 50 characters"); process.exit(1); }
console.log(m.version);
' "$SRC/manifest.json")" || fail "manifest.json check failed"

STAGE="$SRC"
SELF_HOSTED="true"
TEMP_STAGE=""
if [ "$AMO_LISTED" = "true" ]; then
  SELF_HOSTED="false"
  TEMP_STAGE="$(mktemp -d)"
  trap 'rm -rf "$TEMP_STAGE"' EXIT
  cp -R "$SRC/." "$TEMP_STAGE/"
  node -e '
const fs = require("fs");
const p = process.argv[1];
const m = JSON.parse(fs.readFileSync(p, "utf8"));
if (m.browser_specific_settings && m.browser_specific_settings.gecko) {
  delete m.browser_specific_settings.gecko.update_url;
}
fs.writeFileSync(p, JSON.stringify(m, null, 4) + "\n");
' "$TEMP_STAGE/manifest.json"
  STAGE="$TEMP_STAGE"
fi

npx -y web-ext@latest lint --source-dir "$STAGE" --self-hosted="$SELF_HOSTED" --output text || fail "web-ext lint reported errors"

mkdir -p "$OUT_DIR"
ZIP="$OUT_DIR/xdm-firefox-$VERSION.zip"
rm -f "$ZIP"
(cd "$STAGE" && zip -q -r -X "$ZIP" . -x '.*' -x '*/.*')

echo "Built $ZIP ($(du -h "$ZIP" | cut -f1 | tr -d ' '), version $VERSION, self-hosted=$SELF_HOSTED)"
unzip -Z1 "$ZIP" | sort | sed 's/^/  /'
