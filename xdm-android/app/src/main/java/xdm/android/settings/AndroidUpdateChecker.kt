// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.settings

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import xdm.android.BottomSheet
import xdm.android.MainActivity
import xdm.android.R
import xdm.android.download.NewDownloadDialog
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * Checks GitHub Releases for newer versions of XDM Enhanced Android APKs.
 */
object AndroidUpdateChecker {
    private const val RELEASES_API = "https://api.github.com/repos/jakepanlilio2000/XDM-Enhanced/releases?per_page=10"

    data class ReleaseInfo(
        val version: String,
        val tagName: String,
        val releaseUrl: String,
        val apkUrl: String?,
        val prerelease: Boolean,
    )

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val json = Json { ignoreUnknownKeys = true }

    /** Parses the latest non-draft release from GitHub's `/releases` JSON array. */
    fun parseLatest(jsonText: String): ReleaseInfo? {
        val arr = json.parseToJsonElement(jsonText).jsonArray
        var best: ReleaseInfo? = null
        for (elem in arr) {
            val obj = elem.jsonObject
            if (obj["draft"]?.jsonPrimitive?.booleanOrNull == true) continue
            val tag = obj["tag_name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (tag.isEmpty()) continue
            val version = tag.removePrefix("v").removePrefix("V")
            val htmlUrl = obj["html_url"]?.jsonPrimitive?.contentOrNull
                ?.takeIf { it.startsWith("https://") }
                ?: "https://github.com/jakepanlilio2000/XDM-Enhanced/releases"
            val pre = obj["prerelease"]?.jsonPrimitive?.booleanOrNull == true
            var apkUrl: String? = null
            val assets = obj["assets"]?.jsonArray
            if (assets != null) {
                for (assetElem in assets) {
                    val asset = assetElem.jsonObject
                    val name = asset["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset["browser_download_url"]?.jsonPrimitive?.contentOrNull
                            ?.takeIf { it.startsWith("https://") }
                        break
                    }
                }
            }
            val candidate = ReleaseInfo(version, tag, htmlUrl, apkUrl, pre)
            // Prefer the newest stable release; fall back to newest pre-release if no stable exists.
            if (!pre) return candidate
            if (best == null) best = candidate
        }
        return best
    }

    /** True when [remote] is strictly newer than [current] using dotted numeric comparison. */
    fun isNewer(remote: String, current: String): Boolean {
        val r = parseParts(remote)
        val c = parseParts(current)
        for (i in 0 until maxOf(r.size, c.size)) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        // Stable beats pre-release of the same core version (e.g. 1.4.0 > 1.4.0-beta.1).
        val rPre = remote.contains('-')
        val cPre = current.contains('-')
        return !rPre && cPre
    }

    private fun parseParts(v: String): List<Int> =
        v.trim().removePrefix("v").removePrefix("V").substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }

    fun check(activity: Activity, currentVersion: String) {
        val main = Handler(Looper.getMainLooper())
        Toast.makeText(activity, R.string.update_checking, Toast.LENGTH_SHORT).show()
        thread(name = "update-check", isDaemon = true) {
            val result = runCatching {
                val req = Request.Builder()
                    .url(RELEASES_API)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "XDM-Enhanced-Android/$currentVersion")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    parseLatest(resp.body.string())
                }
            }
            main.post {
                if (activity.isFinishing || activity.isDestroyed) return@post
                val latest = result.getOrNull()
                if (result.isFailure || latest == null) {
                    Toast.makeText(activity, R.string.update_check_failed, Toast.LENGTH_SHORT).show()
                    return@post
                }
                if (!isNewer(latest.version, currentVersion)) {
                    Toast.makeText(activity, activity.getString(R.string.update_up_to_date, currentVersion), Toast.LENGTH_SHORT).show()
                    return@post
                }
                val openRelease = {
                    if (activity is MainActivity) {
                        activity.openUrl(latest.releaseUrl)
                    } else {
                        runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(latest.releaseUrl))) }
                    }
                }
                val sheet = BottomSheet(activity, activity.getString(R.string.update_available_title))
                    .message(activity.getString(R.string.update_available_body, latest.version, currentVersion))
                if (latest.apkUrl != null) {
                    sheet.neutral(R.string.update_view_release) {
                        openRelease()
                        true
                    }
                    sheet.buttons(R.string.action_download) {
                        NewDownloadDialog.show(activity, url = latest.apkUrl)
                        true
                    }
                } else {
                    sheet.buttons(R.string.update_view_release) {
                        openRelease()
                        true
                    }
                }
                sheet.show()
            }
        }
    }
}
