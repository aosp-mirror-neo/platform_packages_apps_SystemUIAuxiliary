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
package com.android.systemui.screenrecord.markup.ui

import android.app.Dialog
import android.content.Context
import android.view.Window
import android.view.WindowManager
import androidx.activity.ComponentDialog
import androidx.compose.ui.platform.ComposeView
import androidx.ink.authoring.compose.InProgressStrokes
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import com.android.systemui.lifecycle.rememberViewModel
import com.android.systemui.screenrecord.markup.ui.viewmodel.MarkupViewModel
import javax.inject.Inject

class MarkupDialogFactory
@Inject
constructor(private val viewModelFactory: MarkupViewModel.Factory) {

    fun createFullscreenDialog(
        windowType: Int,
        context: Context,
        lifecycleOwner: LifecycleOwner
    ): Dialog = ComponentDialog(context, android.R.style.Theme_Translucent_NoTitleBar).apply {
        window?.setup(windowType)
        setContentView(ComposeView(context).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setContent {
                val viewModel =
                    rememberViewModel("ScreenCaptureMarkupOverlayViewModel") {
                        viewModelFactory.create()
                    }
                InProgressStrokes(
                    defaultBrush = null,
                    nextBrush = { viewModel.brush },
                    onStrokesFinished = { /* do nothing */ },
                )
            }
        })
    }

    private fun Window.setup(windowType: Int) {
        setType(windowType)
        setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
        )
    }
}
