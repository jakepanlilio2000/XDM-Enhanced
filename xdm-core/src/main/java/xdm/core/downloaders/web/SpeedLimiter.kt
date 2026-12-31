// Copyright 2026 Subhra Das Gupta
// SPDX-License-Identifier: GPL-3.0-or-later WITH AdditionRef-XDM-Android-Official-Store-Builds
// Additional terms and the exception: xdm-android/NOTICE

package xdm.core.downloaders.web

import xdm.core.CoreConfig
import xdm.core.downloaders.DownloadHost
import xdm.core.util.Logger
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

import kotlin.math.ceil

class SpeedLimiter(val config: CoreConfig) {
    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
    private val lock: CountDownLatch = CountDownLatch(1)
    private var lastTick: Long = 0
    private var lastBytes: Long = 0
    private val disabled = AtomicBoolean(false)

    fun throttleIfNeeded(downloaded: Long) {
        val sleepMs = synchronized(this) {
            val speedLimit = getSpeedLimit()
            if (speedLimit < 1) {
                // Forget the baseline while off: turned back on, the limit measures from then, not from when it
                // was last on, which would mean sleeping for everything downloaded in between.
                lastBytes = 0
                lastTick = 0
                return
            }
            val now = System.currentTimeMillis()
            if (lastBytes == 0L || lastTick == 0L) {
                lastBytes = downloaded
                lastTick = now
                return
            }
            val diff = downloaded - lastBytes
            if (diff <= 0L) return
            val maxBytesPerMS = speedLimit.toDouble() * 1024 / 1000
            val expectedTimeSpent = ceil(diff / maxBytesPerMS).toLong()
            // Reserve this batch's time slot under the lock so concurrent threads sleeping outside
            // the lock pace against the shared budget instead of bursting past the limit.
            val targetTick = lastTick + expectedTimeSpent
            val clampedTarget = if (targetTick < now) now else minOf(targetTick, now + MAX_BACKLOG_MS)
            lastBytes = downloaded
            lastTick = clampedTarget
            clampedTarget - now
        }
        if (sleepMs > 0L) {
            sleep(sleepMs)
        }
    }

    private companion object {
        const val MAX_BACKLOG_MS = 30_000L
    }

    fun disable() {
        disabled.set(true)
        try {
            lock.countDown()
        } catch (e: Exception) {
            Logger.error(e)
        }
    }

    private fun sleep(interval: Long) {
        var remaining = interval
        while (remaining > 0L && !disabled.get() && getSpeedLimit() > 0) {
            val slice = minOf(remaining, 100L)
            try {
                if (lock.await(slice, TimeUnit.MILLISECONDS)) {
                    Logger.info("Speed limiter wait cancelled!")
                    return
                }
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                return
            } catch (e: Exception) {
                Logger.error(e)
                return
            }
            remaining -= slice
        }
    }

    private fun getSpeedLimit(): Int {
        if (config.speedLimiterEnabled && config.speedLimit > 0) {
            return config.speedLimit
        }
        return 0
    }
}