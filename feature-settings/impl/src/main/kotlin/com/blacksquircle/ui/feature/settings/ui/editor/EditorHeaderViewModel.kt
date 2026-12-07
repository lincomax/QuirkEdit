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

package com.blacksquircle.ui.feature.settings.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.blacksquircle.ui.core.mvi.ViewEvent
import com.blacksquircle.ui.core.settings.SettingsManager
import com.blacksquircle.ui.ds.toolbar.MiniToolbarItem
import com.blacksquircle.ui.ds.toolbar.MiniToolbarItems
import com.blacksquircle.ui.feature.fonts.api.navigation.FontsRoute
import com.blacksquircle.ui.navigation.api.Navigator
import javax.inject.Inject
import javax.inject.Provider
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

internal class EditorHeaderViewModel @Inject constructor(
    private val settingsManager: SettingsManager,
    private val navigator: Navigator,
) : ViewModel() {

    private val _viewState = MutableStateFlow(updateViewState())
    val viewState: StateFlow<EditorHeaderViewState> = _viewState.asStateFlow()

    private val _viewEvent = Channel<ViewEvent>(Channel.BUFFERED)
    val viewEvent: Flow<ViewEvent> = _viewEvent.receiveAsFlow()

    fun onBackClicked() {
        navigator.goBack()
    }

    fun onFontSizeChanged(fontSize: Int) {
        viewModelScope.launch {
            settingsManager.fontSize = fontSize
            _viewState.value = updateViewState()
        }
    }

    fun onFontTypeClicked() {
        navigator.navigate(FontsRoute)
    }

    fun onWordWrapChanged(wordWrap: Boolean) {
        viewModelScope.launch {
            settingsManager.wordWrap = wordWrap
            _viewState.value = updateViewState()
        }
    }

    fun onStickyScrollChanged(stickyScroll: Boolean) {
        viewModelScope.launch {
            settingsManager.stickyScroll = stickyScroll
            _viewState.value = updateViewState()
        }
    }

    fun onCodeCompletionChanged(codeCompletion: Boolean) {
        viewModelScope.launch {
            settingsManager.codeCompletion = codeCompletion
            _viewState.value = updateViewState()
        }
    }

    fun onPinchZoomChanged(pinchZoom: Boolean) {
        viewModelScope.launch {
            settingsManager.pinchZoom = pinchZoom
            _viewState.value = updateViewState()
        }
    }

    fun onLineNumbersChanged(lineNumbers: Boolean) {
        viewModelScope.launch {
            settingsManager.lineNumbers = lineNumbers
            _viewState.value = updateViewState()
        }
    }

    fun onHighlightCurrentLineChanged(highlightCurrentLine: Boolean) {
        viewModelScope.launch {
            settingsManager.highlightCurrentLine = highlightCurrentLine
            _viewState.value = updateViewState()
        }
    }

    fun onHighlightMatchingDelimitersChanged(highlightMatchingDelimiters: Boolean) {
        viewModelScope.launch {
            settingsManager.highlightMatchingDelimiters = highlightMatchingDelimiters
            _viewState.value = updateViewState()
        }
    }

    fun onHighlightCodeBlocksChanged(highlightCodeBlocks: Boolean) {
        viewModelScope.launch {
            settingsManager.highlightCodeBlocks = highlightCodeBlocks
            _viewState.value = updateViewState()
        }
    }

    fun onShowInvisibleCharsChanged(showInvisibleChars: Boolean) {
        viewModelScope.launch {
            settingsManager.showInvisibleChars = showInvisibleChars
            _viewState.value = updateViewState()
        }
    }

    fun onReadOnlyChanged(readOnly: Boolean) {
        viewModelScope.launch {
            settingsManager.readOnly = readOnly
            _viewState.value = updateViewState()
        }
    }

    fun onAutoSaveFilesChanged(autoSaveFiles: Boolean) {
        viewModelScope.launch {
            settingsManager.autoSaveFiles = autoSaveFiles
            _viewState.value = updateViewState()
        }
    }

    fun onExtendedKeyboardChanged(extendedKeyboard: Boolean) {
        viewModelScope.launch {
            settingsManager.extendedKeyboard = extendedKeyboard
            _viewState.value = updateViewState()
        }
    }

    fun onKeyboardPresetChanged(keyboardPreset: String) {
        viewModelScope.launch {
            settingsManager.keyboardPreset = keyboardPreset
            _viewState.value = updateViewState()
        }
    }

    fun onResetKeyboardClicked() {
        viewModelScope.launch {
            settingsManager.remove(SettingsManager.KEY_KEYBOARD_PRESET)
            _viewState.value = updateViewState()
        }
    }

    fun onCursorHapticsChanged(cursorHaptics: Boolean) {
        viewModelScope.launch {
            settingsManager.cursorHaptics = cursorHaptics
            _viewState.value = updateViewState()
        }
    }

    fun onHandleEdgeReachChanged(handleEdgeReach: Int) {
        settingsManager.handleEdgeReach = handleEdgeReach
        _viewState.value = updateViewState()
    }

    fun onShortenPathsChanged(shortenPaths: Boolean) {
        settingsManager.shortenPaths = shortenPaths
        _viewState.value = updateViewState()
    }

    /** Empty resets to this phone's internal storage path */
    fun onHiddenPathPrefixChanged(prefix: String) {
        settingsManager.hiddenPathPrefix = prefix.trim().trimEnd('/')
        _viewState.value = updateViewState()
    }

    fun onMiniToolbarItemsChanged(items: List<MiniToolbarItem>) {
        viewModelScope.launch {
            settingsManager.miniToolbarItems = MiniToolbarItems.serialize(items)
            _viewState.value = updateViewState()
        }
    }

    fun onMagnifierChanged(magnifier: Boolean) {
        viewModelScope.launch {
            settingsManager.magnifier = magnifier
            _viewState.value = updateViewState()
        }
    }

    fun onHighlightColorChanged(color: Int) {
        viewModelScope.launch {
            settingsManager.highlightColor = color
            _viewState.value = updateViewState()
        }
    }

    fun onSoftKeyboardChanged(softKeyboard: Boolean) {
        viewModelScope.launch {
            settingsManager.softKeyboard = softKeyboard
            _viewState.value = updateViewState()
        }
    }

    private fun updateViewState(): EditorHeaderViewState {
        return EditorHeaderViewState(
            fontSize = settingsManager.fontSize,
            wordWrap = settingsManager.wordWrap,
            stickyScroll = settingsManager.stickyScroll,
            codeCompletion = settingsManager.codeCompletion,
            pinchZoom = settingsManager.pinchZoom,
            lineNumbers = settingsManager.lineNumbers,
            highlightCurrentLine = settingsManager.highlightCurrentLine,
            highlightMatchingDelimiters = settingsManager.highlightMatchingDelimiters,
            highlightCodeBlocks = settingsManager.highlightCodeBlocks,
            showInvisibleChars = settingsManager.showInvisibleChars,
            readOnly = settingsManager.readOnly,
            autoSaveFiles = settingsManager.autoSaveFiles,
            extendedKeyboard = settingsManager.extendedKeyboard,
            keyboardPreset = settingsManager.keyboardPreset,
            softKeyboard = settingsManager.softKeyboard,
            magnifier = settingsManager.magnifier,
            miniToolbarItems = MiniToolbarItems.parse(settingsManager.miniToolbarItems),
            shortenPaths = settingsManager.shortenPaths,
            hiddenPathPrefix = settingsManager.effectiveHiddenPathPrefix,
            cursorHaptics = settingsManager.cursorHaptics,
            handleEdgeReach = settingsManager.handleEdgeReach,
            highlightColor = settingsManager.highlightColor,
        )
    }

    class Factory : ViewModelProvider.Factory {

        @Inject
        lateinit var viewModelProvider: Provider<EditorHeaderViewModel>

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return viewModelProvider.get() as T
        }
    }
}