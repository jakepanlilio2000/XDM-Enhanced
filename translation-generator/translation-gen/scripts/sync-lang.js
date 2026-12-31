// Copies xdm-app's language files (lang/en.txt and the existing translations) into public/lang, so the
// generator always works against the strings the app actually ships, and lists them with their
// LANGUAGE_NAME in public/lang/languages.json. Runs before start/build/test.
const fs = require('fs');
const path = require('path');

const src = path.resolve(__dirname, '../../../xdm-app/src/main/resources/lang');
const dest = path.resolve(__dirname, '../public/lang');

if (!fs.existsSync(path.join(src, 'en.txt'))) {
  console.error(`sync-lang: ${src}/en.txt not found`);
  process.exit(1);
}
fs.rmSync(dest, { recursive: true, force: true });
fs.mkdirSync(dest, { recursive: true });
const files = fs.readdirSync(src).filter(f => f.endsWith('.txt'));
for (const f of files) {
  fs.copyFileSync(path.join(src, f), path.join(dest, f));
}
// Mirrors src/properties.js (CommonJS copy because CRA forbids importing outside src/).
function logicalLines(text) {
  const lines = text.split(/\r\n|\r|\n/);
  const result = [];
  let current = null;
  for (const raw of lines) {
    let line = raw.replace(/^[ \t\f]+/, '');
    if (current === null && (line === '' || line[0] === '#' || line[0] === '!')) {
      continue;
    }
    const trailing = line.match(/\\*$/)[0].length;
    const continues = trailing % 2 === 1;
    if (continues) {
      line = line.slice(0, -1);
    }
    current = (current ?? '') + line;
    if (!continues) {
      result.push(current);
      current = null;
    }
  }
  if (current !== null) {
    result.push(current);
  }
  return result;
}

function unescape(s) {
  let out = '';
  for (let i = 0; i < s.length; i++) {
    const c = s[i];
    if (c !== '\\') {
      out += c;
      continue;
    }
    const n = s[++i];
    if (n === undefined) break;
    if (n === 'u') {
      const hex = s.slice(i + 1, i + 5);
      if (/^[0-9a-fA-F]{4}$/.test(hex)) {
        out += String.fromCharCode(parseInt(hex, 16));
        i += 4;
      } else {
        out += '\\u';
      }
    } else {
      out += { n: '\n', t: '\t', r: '\r', f: '\f' }[n] ?? n;
    }
  }
  return out;
}

function parseProperties(text) {
  const map = new Map();
  for (const line of logicalLines(text)) {
    let i = 0;
    let key = '';
    while (i < line.length) {
      const c = line[i];
      if (c === '\\') {
        key += c + (line[i + 1] ?? '');
        i += 2;
        continue;
      }
      if (c === '=' || c === ':' || c === ' ' || c === '\t' || c === '\f') break;
      key += c;
      i++;
    }
    while (i < line.length && /[ \t\f]/.test(line[i])) i++;
    if (line[i] === '=' || line[i] === ':') i++;
    while (i < line.length && /[ \t\f]/.test(line[i])) i++;
    map.set(unescape(key), unescape(line.slice(i)));
  }
  return map;
}

// [[code, name], ...] for the "Start from" list; I8N.languages() does the same in the app.
const languages = files.map(f => {
  const code = f.slice(0, -'.txt'.length);
  const parsed = parseProperties(fs.readFileSync(path.join(src, f), 'utf8'));
  const langName = (parsed.get('LANGUAGE_NAME') || '').trim();
  return [code, langName || code];
}).sort((a, b) => a[1].localeCompare(b[1]));
fs.writeFileSync(path.join(dest, 'languages.json'), JSON.stringify(languages, null, 1));
console.log(`sync-lang: copied ${files.length} files from ${path.relative(process.cwd(), src)}`);
