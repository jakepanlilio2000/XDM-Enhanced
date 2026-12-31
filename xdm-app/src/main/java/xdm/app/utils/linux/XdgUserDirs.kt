package xdm.app.utils.linux

import java.io.File

/**
 * Parses XDG user directory definitions (`$XDG_CONFIG_HOME/user-dirs.dirs`, default `~/.config/user-dirs.dirs`).
 */
internal object XdgUserDirs {

    /**
     * Parses `XDG_<KEY>_DIR="..."` entries from [text], returning a map of `<KEY>` (e.g. `DOWNLOAD`)
     * to resolved absolute [File]s. Entries equal to `$HOME` itself mean "disabled" in the XDG spec
     * and are omitted, as are relative paths.
     */
    fun parse(text: String, home: File): Map<String, File> {
        val result = LinkedHashMap<String, File>()
        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            if (!line.startsWith("XDG_") || !line.contains('=')) continue
            val keyPart = line.substringBefore('=')
            if (!keyPart.endsWith("_DIR")) continue
            val key = keyPart.removePrefix("XDG_").removeSuffix("_DIR")
            val rawValue = line.substringAfter('=').trim()
            val value = unquote(rawValue)
            val file = when {
                value == "\$HOME" -> home
                value.startsWith("\$HOME/") -> File(home, value.removePrefix("\$HOME/"))
                value.startsWith("/") || File(value).isAbsolute -> File(value)
                else -> null
            }
            if (file != null && file.path != home.path) {
                result[key] = file
            }
        }
        return result
    }

    /** Returns the configured `XDG_DOWNLOAD_DIR` from `user-dirs.dirs`, or null if unset/unreadable. */
    fun downloads(home: File, env: (String) -> String? = System::getenv): File? {
        val configHome = env("XDG_CONFIG_HOME")
            ?.takeIf { it.startsWith("/") || File(it).isAbsolute }
            ?.let(::File)
            ?: File(home, ".config")
        val file = File(configHome, "user-dirs.dirs")
        val text = runCatching { if (file.isFile) file.readText() else null }.getOrNull() ?: return null
        return parse(text, home)["DOWNLOAD"]
    }

    private fun unquote(raw: String): String {
        if (raw.length < 2 || raw.first() != '"' || raw.last() != '"') return raw
        val inner = raw.substring(1, raw.length - 1)
        val out = StringBuilder(inner.length)
        var i = 0
        while (i < inner.length) {
            val ch = inner[i]
            if (ch == '\\' && i + 1 < inner.length) {
                val next = inner[i + 1]
                if (next == '"' || next == '\\' || next == '$' || next == '`') {
                    out.append(next)
                    i += 2
                    continue
                }
            }
            out.append(ch)
            i++
        }
        return out.toString()
    }
}
