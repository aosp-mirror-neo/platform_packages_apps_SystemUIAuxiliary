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

import android.app.Dialog
import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.IBinder
import android.util.Slog
import androidx.compose.runtime.snapshotFlow
import com.android.systemui.screencapture.record.markup.IMarkupService
import com.android.systemui.screencapture.record.markup.IMarkupServiceCallback
import com.android.systemui.screenrecord.markup.domain.interactor.MarkupInteractor
import com.android.systemui.screenrecord.markup.shared.model.MarkupVisibility
import com.android.systemui.screenrecord.markup.ui.MarkupDialogFactory
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.suspendCancellableCoroutine

class MarkupService : ComponentService() {

    @Inject lateinit var markupInteractor: MarkupInteractor
    @Inject lateinit var dialogFactory: MarkupDialogFactory

    private val binder =
        object : IMarkupService.Stub() {
            override fun show(displayId: Int, windowType: Int) {
                markupInteractor.show(displayId, windowType)
            }

            override fun hide() {
                markupInteractor.hide()
            }

            override fun isVisible(): Boolean =
                markupInteractor.isVisible is MarkupVisibility.Visible

            override fun setColor(color: Int) {
                markupInteractor.setColor(color)
            }

            override fun setCallback(callback: IMarkupServiceCallback) {
                this@MarkupService.callback = callback
            }
        }

    private var callback: IMarkupServiceCallback? = null

    override fun onCreate() {
        super.onCreate()
        (application as MarkupApplication).appComponent.inject(this)
        DismissExceptionHandler.install(this)

        snapshotFlow { markupInteractor.isVisible }
            .mapLatest { visibility ->
                when (visibility) {
                    is MarkupVisibility.Visible -> {
                        Slog.d(TAG, "markup overlay shown")
                        callback?.onVisibilityChanged(true)
                        dialogFactory
                            .createFullscreenDialog(
                                windowType = visibility.windowType,
                                context = createDisplayContext(visibility.display),
                                lifecycleOwner = this@MarkupService,
                            )
                            .suspendShow()
                    }
                    is MarkupVisibility.Invisible -> {
                        Slog.d(TAG, "markup overlay hidden")
                        callback?.onVisibilityChanged(false)
                    }
                }
            }
            .launchIn(coroutineScope)
    }

    fun onProcessAboutToCrash() {
        // Notify the callback synchronously, so the call is process before the process actually crashes
        callback?.onVisibilityChanged(false)
    }

    private suspend fun Dialog.suspendShow(): Nothing =
        suspendCancellableCoroutine { continuation ->
            show()
            continuation.invokeOnCancellation { dismiss() }
        }

    override fun onBind(intent: Intent?): IBinder = binder
}
