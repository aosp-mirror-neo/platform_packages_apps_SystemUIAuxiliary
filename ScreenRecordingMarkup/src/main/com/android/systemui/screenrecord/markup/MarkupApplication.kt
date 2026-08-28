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

import android.app.Application
import com.android.app.tracing.coroutines.createCoroutineTracingContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

const val TAG = "ScreenRecordingMarkup"

class MarkupApplication : Application() {

    private val coroutineScope =
        CoroutineScope(SupervisorJob() + createCoroutineTracingContext(TAG))
    lateinit var appComponent: MarkupAppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        ToastExceptionHandler.installIfNeeded(this)
        appComponent = DaggerMarkupAppComponent.factory().create(applicationContext)
        coroutineScope.launch {
            appComponent.markupInteractor.activate()
        }
    }
}
