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
package com.android.systemui.screenrecord.markup.domain.interactor

import android.content.Context
import android.hardware.display.DisplayManager
import android.util.Slog
import androidx.ink.brush.BrushFamily
import androidx.ink.storage.decode
import com.android.systemui.lifecycle.ExclusiveActivatable
import com.android.systemui.screenrecord.markup.R
import com.android.systemui.screenrecord.markup.TAG
import com.android.systemui.screenrecord.markup.data.repository.MarkupRepository
import com.android.systemui.screenrecord.markup.shared.model.MarkupVisibility
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Singleton
class MarkupInteractor @Inject constructor(
    private val context: Context,
    private val displayManager: DisplayManager,
    private val repository: MarkupRepository
) : ExclusiveActivatable() {

    val color: Int? by repository::color
    val brushFamily: BrushFamily? by repository::brushFamily

    private val showRequests = Channel<ShowRequest?>(onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val isVisible: MarkupVisibility by repository::isVisible

    override suspend fun onActivated() {
        coroutineScope {
            launch {
                repository.brushFamily = withContext(Dispatchers.Default) {
                    BrushFamily.decode(context.resources.openRawResource(R.raw.screenrecording_markup))
                }
            }
            showRequests.receiveAsFlow().onEach { request ->
                if (request == null) {
                    repository.isVisible = MarkupVisibility.Invisible
                    return@onEach
                }

                val display = withContext(Dispatchers.Default) {
                    displayManager.getDisplay(request.displayId)
                        ?: displayManager.displays.firstOrNull()
                }
                repository.isVisible = if (display == null) {
                        Slog.d(TAG, "No display to show markup onto")
                    MarkupVisibility.Invisible
                } else {
                    MarkupVisibility.Visible(
                        display = display,
                        windowType = request.windowType
                    )
                }
            }
                .launchIn(this)
        }
    }

    fun setColor(color: Int) {
        repository.color = color
    }

    fun show(displayId: Int, windowType: Int) {
        showRequests.trySend(ShowRequest(displayId = displayId, windowType = windowType))
    }

    fun hide() {
        showRequests.trySend(null)
    }
}

private data class ShowRequest(val displayId: Int, val windowType: Int)