// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.download

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import xdm.android.BottomSheet
import xdm.android.R
import xdm.manager.DbRecord
import xdm.manager.finishedFile
import java.io.InputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * Cryptographic SHA-256 & MD5 checksum verification sheet for completed downloads.
 * Streams through [xdm.core.storage.StorageFile.openRead] so both local paths and SAF grants work.
 */
object ChecksumSheet {
    data class Digests(val sha256: String, val md5: String)

    enum class MatchState { EMPTY, MATCH_SHA256, MATCH_MD5, MISMATCH }

    fun compute(input: InputStream, cancelled: () -> Boolean = { false }): Digests? {
        val sha256 = MessageDigest.getInstance("SHA-256")
        val md5 = MessageDigest.getInstance("MD5")
        val buf = ByteArray(64 * 1024)
        while (true) {
            if (cancelled()) return null
            val n = input.read(buf)
            if (n < 0) break
            if (n > 0) {
                sha256.update(buf, 0, n)
                md5.update(buf, 0, n)
            }
        }
        return Digests(
            sha256 = sha256.digest().toHex(),
            md5 = md5.digest().toHex(),
        )
    }

    fun compare(expectedRaw: String, digests: Digests): MatchState {
        val clean = expectedRaw.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), "")
        if (clean.isEmpty()) return MatchState.EMPTY
        return when (clean) {
            digests.sha256 -> MatchState.MATCH_SHA256
            digests.md5 -> MatchState.MATCH_MD5
            else -> MatchState.MISMATCH
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    fun show(activity: Activity, rec: DbRecord) {
        val main = Handler(Looper.getMainLooper())
        val cancelled = AtomicBoolean(false)
        val density = activity.resources.displayMetrics.density
        val dp = { v: Int -> (v * density).toInt() }

        val statusView = TextView(activity).apply {
            setText(R.string.checksum_computing)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(activity.getColor(R.color.text_secondary))
        }
        val shaLabel = label(activity, "SHA-256", dp(12)).apply { visibility = View.GONE }
        val shaValue = hashView(activity).apply { visibility = View.GONE }
        val md5Label = label(activity, "MD5", dp(10)).apply { visibility = View.GONE }
        val md5Value = hashView(activity).apply { visibility = View.GONE }
        val expectedField = BottomSheet.textField(activity).apply {
            hint = activity.getString(R.string.checksum_expected_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            isSingleLine = true
            visibility = View.GONE
        }
        val matchView = TextView(activity).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(8), 0, 0)
            visibility = View.GONE
        }

        val content = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            addView(statusView)
            addView(shaLabel)
            addView(shaValue)
            addView(md5Label)
            addView(md5Value)
            addView(expectedField, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(12)
            })
            addView(matchView)
        }

        val sheet = BottomSheet(activity, activity.getString(R.string.checksum_title))
            .message(rec.fileName)
            .add(content)
            .button(R.string.action_close) { true }
        sheet.setOnDismissListener { cancelled.set(true) }
        sheet.show()

        thread(name = "checksum-${rec.id}", isDaemon = true) {
            val result = runCatching {
                val file = finishedFile(rec)?.takeIf { it.exists } ?: return@runCatching null
                file.folder.openRead(file.name).use { compute(it) { cancelled.get() } }
            }
            main.post {
                if (cancelled.get() || activity.isFinishing || activity.isDestroyed) return@post
                val digests = result.getOrNull()
                if (digests == null) {
                    statusView.setText(if (result.isFailure) R.string.checksum_failed else R.string.file_missing)
                    statusView.setTextColor(activity.getColor(R.color.danger))
                    return@post
                }
                statusView.setText(R.string.checksum_tap_copy)
                shaLabel.visibility = View.VISIBLE
                shaValue.visibility = View.VISIBLE
                shaValue.text = digests.sha256
                shaValue.setOnClickListener { copyHash(activity, "SHA-256", digests.sha256) }

                md5Label.visibility = View.VISIBLE
                md5Value.visibility = View.VISIBLE
                md5Value.text = digests.md5
                md5Value.setOnClickListener { copyHash(activity, "MD5", digests.md5) }

                expectedField.visibility = View.VISIBLE
                expectedField.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                    override fun afterTextChanged(s: Editable?) {
                        when (compare(s?.toString().orEmpty(), digests)) {
                            MatchState.EMPTY -> matchView.visibility = View.GONE
                            MatchState.MATCH_SHA256 -> {
                                matchView.visibility = View.VISIBLE
                                matchView.setText(R.string.checksum_match_sha256)
                                matchView.setTextColor(activity.getColor(R.color.badge_shield_text))
                            }
                            MatchState.MATCH_MD5 -> {
                                matchView.visibility = View.VISIBLE
                                matchView.setText(R.string.checksum_match_md5)
                                matchView.setTextColor(activity.getColor(R.color.badge_shield_text))
                            }
                            MatchState.MISMATCH -> {
                                matchView.visibility = View.VISIBLE
                                matchView.setText(R.string.checksum_mismatch)
                                matchView.setTextColor(activity.getColor(R.color.danger))
                            }
                        }
                    }
                })
            }
        }
    }

    private fun label(activity: Activity, text: String, topPad: Int) = TextView(activity).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        setTextColor(activity.getColor(R.color.text_secondary))
        setPadding(0, topPad, 0, 0)
    }

    private fun hashView(activity: Activity) = TextView(activity).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        setTextColor(activity.getColor(R.color.text_primary))
        typeface = android.graphics.Typeface.MONOSPACE
    }

    private fun copyHash(activity: Activity, label: String, value: String) {
        val cm = activity.getSystemService(ClipboardManager::class.java) ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(activity, activity.getString(R.string.checksum_copied, label), Toast.LENGTH_SHORT).show()
    }
}
