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
package com.android.systemui.screenrecord.markup.ui.viewmodel

import android.util.Slog
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.ink.brush.Brush
import androidx.ink.brush.BrushFamily
import com.android.systemui.lifecycle.HydratedActivatable
import com.android.systemui.screenrecord.markup.TAG
import com.android.systemui.screenrecord.markup.domain.interactor.MarkupInteractor
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

class MarkupViewModel @AssistedInject constructor(interactor: MarkupInteractor) :
    HydratedActivatable() {

    val brush: Brush? by derivedStateOf {
        val brushFamily = interactor.brushFamily ?: return@derivedStateOf null
        val color = interactor.color ?: return@derivedStateOf null
        Slog.d(TAG, "Brush ready: color=${color.toHexString()}")
        createBrush(brushFamily, color)
    }

    private fun createBrush(brushFamily: BrushFamily, color: Int): Brush {
        return Brush.builder()
            .setFamily(brushFamily)
            .setColorIntArgb(color)
            .setSize(15f)
            .setEpsilon(0.1f)
            .build()
    }

    @AssistedFactory
    interface Factory {
        fun create(): MarkupViewModel
    }
}
