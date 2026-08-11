/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.systemui.screenrecord.markup

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import kotlin.time.Duration.Companion.seconds

private val maxWaitForToast = 1.seconds
private const val toastWaitIntervalMs = 100L

/** [Thread.UncaughtExceptionHandler] that shows toast when an error happens to alert the user */
class ToastExceptionHandler
private constructor(
    private val context: Context,
    private val defaultHandler: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        if (isMainThread()) {
            try {
                throwable.showCrashToast()
            } finally {
                defaultHandler?.uncaughtException(thread, throwable)
            }
        } else {
            var isToastShown = false
            Handler.getMain().post {
                throwable.showCrashToast()
                isToastShown = true
            }
            try {
                var currentWaitTimeMs = 0L
                while (!isToastShown && currentWaitTimeMs < maxWaitForToast.inWholeMilliseconds) {
                    Thread.sleep(toastWaitIntervalMs)
                    currentWaitTimeMs += toastWaitIntervalMs
                }
            } catch (_: InterruptedException) {
            } finally {
                defaultHandler?.uncaughtException(thread, throwable)
            }
        }
    }

    private fun Throwable.showCrashToast() {
        Toast.makeText(
            context,
            "Something went wrong in Markup App: $localizedMessage",
            Toast.LENGTH_SHORT,
        )
            .show()
    }

    companion object {
        /** Installs the global exception handler. */
        fun installIfNeeded(context: Context) {
            if (Build.IS_DEBUGGABLE) {
                val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
                Thread.setDefaultUncaughtExceptionHandler(
                    ToastExceptionHandler(context.applicationContext, defaultHandler)
                )
            }
        }
    }
}

private fun isMainThread(): Boolean = Looper.getMainLooper() == Looper.myLooper()