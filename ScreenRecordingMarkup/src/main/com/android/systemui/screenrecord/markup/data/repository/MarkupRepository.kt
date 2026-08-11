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
package com.android.systemui.screenrecord.markup.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.ink.brush.BrushFamily
import com.android.systemui.screenrecord.markup.shared.model.MarkupVisibility
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarkupRepository @Inject constructor() {

    var isVisible: MarkupVisibility by mutableStateOf(MarkupVisibility.Invisible)
    var color: Int? by mutableStateOf(null)
    var brushFamily: BrushFamily? by mutableStateOf(null)
}
