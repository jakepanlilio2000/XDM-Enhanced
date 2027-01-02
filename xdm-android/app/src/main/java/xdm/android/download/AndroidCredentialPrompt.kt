// Copyright 2026 XDM Enhanced Contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package xdm.android.download

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.widget.LinearLayout
import xdm.android.BottomSheet
import xdm.android.R
import xdm.core.network.http.AuthScope
import xdm.core.network.http.BasicCredentials
import xdm.core.network.http.CredentialPrompt
import java.lang.ref.WeakReference
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Interactive HTTP Basic / Digest / NTLM credential prompt for Android downloads.
 * Tracks the active foreground Activity weakly so background download threads can ask for credentials
 * safely without leaking any Activity reference.
 */
object AndroidCredentialPrompt : CredentialPrompt {
    private val main = Handler(Looper.getMainLooper())
    @Volatile
    private var currentActivity: WeakReference<Activity>? = null

    fun register(app: Application) {
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                currentActivity = WeakReference(activity)
            }

            override fun onActivityPaused(activity: Activity) {
                if (currentActivity?.get() === activity) currentActivity = null
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {
                if (currentActivity?.get() === activity) currentActivity = null
            }
        })
    }

    override fun ask(scope: AuthScope, rejected: Boolean): BasicCredentials? {
        val activity = currentActivity?.get()?.takeIf { !it.isFinishing && !it.isDestroyed } ?: return null
        if (Looper.myLooper() == Looper.getMainLooper()) return null

        val result = AtomicReference<BasicCredentials?>(null)
        val latch = CountDownLatch(1)

        main.post {
            if (activity.isFinishing || activity.isDestroyed) {
                latch.countDown()
                return@post
            }
            val density = activity.resources.displayMetrics.density
            val dp = { v: Int -> (v * density).toInt() }

            val userField = BottomSheet.textField(activity).apply {
                hint = activity.getString(R.string.auth_username)
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
                isSingleLine = true
            }
            val passField = BottomSheet.textField(activity).apply {
                hint = activity.getString(R.string.auth_password)
                isSingleLine = true
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                transformationMethod = PasswordTransformationMethod.getInstance()
            }
            val fields = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                addView(userField)
                addView(passField, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = dp(8)
                })
            }

            val realm = scope.realm.orEmpty()
            val target = if (realm.isNotBlank()) "${scope.host} ($realm)" else scope.host
            val msgRes = if (scope.proxy) R.string.auth_proxy_message else R.string.auth_server_message
            val baseMsg = activity.getString(msgRes, target)
            val fullMsg = if (rejected) "$baseMsg\n${activity.getString(R.string.auth_rejected)}" else baseMsg
            val sheet = BottomSheet(activity, activity.getString(R.string.auth_title))
                .message(fullMsg)
                .add(fields)
                .buttons(R.string.auth_sign_in) {
                    val user = userField.text.toString()
                    val pass = passField.text.toString()
                    if (user.isEmpty()) {
                        userField.error = activity.getString(R.string.auth_username_required)
                        return@buttons false
                    }
                    result.set(BasicCredentials(user, pass))
                    true
                }
            sheet.setOnDismissListener { latch.countDown() }
            sheet.show()
            userField.requestFocus()
        }

        runCatching { latch.await(5, TimeUnit.MINUTES) }
        return result.get()
    }
}
