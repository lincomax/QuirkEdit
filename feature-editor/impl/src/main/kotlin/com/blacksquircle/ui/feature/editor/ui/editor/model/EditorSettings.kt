/*
 * Copyright Squircle CE contributors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.blacksquircle.ui.feature.editor.ui.editor.model

import android.graphics.Typeface
import androidx.compose.runtime.Immutable
import com.blacksquircle.ui.core.provider.typeface.TypefaceProvider
import com.blacksquircle.ui.ds.toolbar.MiniToolbarAction
import com.blacksquircle.ui.ds.toolbar.MiniToolbarItems
import com.blacksquircle.ui.feature.shortcuts.api.model.Keybinding

@Immutable
internal data class EditorSettings(
    val fontSize: Float = 16f,
    val fontType: Typeface = TypefaceProvider.DEFAULT,
    val wordWrap: Boolean = true,
    val stickyScroll: Boolean = false,
    val codeCompletion: Boolean = true,
    val pinchZoom: Boolean = false,
    val lineNumbers: Boolean = true,
    val highlightCurrentLine: Boolean = true,
    val highlightMatchingDelimiters: Boolean = true,
    val highlightCodeBlocks: Boolean = true,
    val showInvisibleChars: Boolean = false,
    val readOnly: Boolean = false,
    val extendedKeyboard: Boolean = false,
    val miniToolbar: Boolean = true,
    val shortenPaths: Boolean = false,
    val hiddenPathPrefix: String = "",
    val miniToolbarItems: List<MiniToolbarAction> =
        MiniToolbarItems.DEFAULT.filter { it.enabled }.map { it.action },
    val magnifier: Boolean = true,
    val cursorHaptics: Boolean = true,
    val handleEdgeReach: Int = 0,
    val highlightColor: Int = 0,
    val keyboardPreset: List<Char> = emptyList(),
    val softKeyboard: Boolean = false,
    val autoIndentation: Boolean = true,
    val autoClosePairs: Boolean = true,
    val useSpacesInsteadOfTabs: Boolean = true,
    val tabWidth: Int = 4,
    val keybindings: List<Keybinding> = emptyList(),
)