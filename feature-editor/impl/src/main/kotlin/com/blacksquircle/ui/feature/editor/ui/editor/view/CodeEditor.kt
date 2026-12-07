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

package com.blacksquircle.ui.feature.editor.ui.editor.view

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import com.blacksquircle.ui.feature.editor.R
import io.github.rosemoe.sora.event.HandleStateChangeEvent
import io.github.rosemoe.sora.event.SelectionChangeEvent
import io.github.rosemoe.sora.lang.styling.Styles
import io.github.rosemoe.sora.text.Content
import io.github.rosemoe.sora.widget.EditorRenderer
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion
import io.github.rosemoe.sora.widget.component.EditorTextActionWindow
import io.github.rosemoe.sora.widget.getComponent
import io.github.rosemoe.sora.R as SoraR
import io.github.rosemoe.sora.widget.CodeEditor as SoraEditor

/**
 * Changes:
 * - Changed default cursor width
 * - Changed divider and linenumber margins
 * - Changed vertical scroll thumb's drawable
 * - Added support for minimum gutter width
 * - Added scroll X and Y coordinates in [Content]
 * - Added cleaner version of [setNonPrintablePaintingFlags]
 * - Disabled cursor animation
 * - Disabled line number panel
 * - Disabled bold matching delimiters
 * - Disabled round background for text selection
 * - Disabled block lines in word wrap mode
 * - Disabled horizontal scrollbar
 * - Enabled sticky text selection
 * - Custom renderer for the current line highlight
 * - Standard floating text selection toolbar
 * - Selection handle reaches the right edge in word wrap mode
 */
internal class CodeEditor @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = SoraR.attr.codeEditorStyle,
) : SoraEditor(context, attrs, defStyleAttr) {

    override fun initialize(attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) {
        super.initialize(attrs, defStyleAttr, defStyleRes)
        lineNumberMarginLeft = LINE_NUMBER_MARGIN_LEFT * dpUnit
        setDividerMargin(
            DIVIDER_MARGIN_LEFT * dpUnit,
            DIVIDER_MARGIN_RIGHT * dpUnit,
        )
        setCursorWidth(CURSOR_WIDTH * dpUnit)
        isDisplayLnPanel = false
        isCursorAnimationEnabled = false
        isStickyTextSelection = true

        isHorizontalScrollBarEnabled = false
        isVerticalScrollBarEnabled = true
        verticalExtraSpaceFactor = 0.7f

        props.drawSideBlockLine = false
        props.enableRoundTextBackground = false
        props.boldMatchingDelimiters = false

        getComponent<EditorAutoCompletion>().apply {
            setLayout(SquircleCompletion())
            setAdapter(SquircleCompletion.Adapter())
        }
        replaceComponent(EditorTextActionWindow::class.java, FloatingTextActions(this))

        /**
         * Haptics like Android's text fields: one light tick when a dragged handle
         * actually lands on a new position, at most one per touch movement
         */
        subscribeAlways(SelectionChangeEvent::class.java) { event ->
            if (event.cause != SelectionChangeEvent.CAUSE_SELECTION_HANDLE) {
                rememberHapticPosition()
                return@subscribeAlways
            }
            if (cursor.left == hapticLeft && cursor.right == hapticRight) {
                return@subscribeAlways
            }
            rememberHapticPosition()
            if (dispatchingTouch) {
                hapticPending = true
            } else {
                /** Moved by edge auto-scroll, outside of a touch event */
                performHandleHaptic()
            }
        }
    }

    private var hapticLeft = -1
    private var hapticRight = -1
    private var hapticPending = false
    private var dispatchingTouch = false

    private fun rememberHapticPosition() {
        hapticLeft = cursor.left
        hapticRight = cursor.right
    }

    private fun performHandleHaptic() {
        if (!cursorHaptics) {
            return
        }
        val feedback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            HapticFeedbackConstants.TEXT_HANDLE_MOVE
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        performHapticFeedback(feedback)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            hapticPending = false
            rememberHapticPosition()
        }
        val shift = handleEdgeShift(event)
        val dispatched = if (shift != 0f) {
            MotionEvent.obtain(event).apply { offsetLocation(shift, 0f) }
        } else {
            event
        }
        dispatchingTouch = true
        val handled = try {
            super.onTouchEvent(dispatched)
        } finally {
            dispatchingTouch = false
            if (dispatched !== event) {
                dispatched.recycle()
            }
        }
        if (hapticPending) {
            hapticPending = false
            performHandleHaptic()
        }
        return handled
    }

    /** Vibrate as the cursor moves while dragging */
    var cursorHaptics: Boolean = true

    /** Extra dp the dragged handle reaches past the right edge in word wrap mode */
    var handleEdgeReach: Int = 0

    /**
     * The right handle hangs to the right of the selection, so the selection lands
     * a handle's width left of the finger and can't reach the last characters of a
     * row when the finger hits the screen edge. Near the edge, ease that gap away
     * and past it by [handleEdgeReach], so the edge itself reaches the end of the row.
     * Only sideways: the row still follows the finger's height.
     */
    private fun handleEdgeShift(event: MotionEvent): Float {
        if (event.actionMasked != MotionEvent.ACTION_MOVE || !isWordwrap) {
            return 0f
        }
        val handleGap = when (eventHandler.touchedHandleType) {
            HandleStateChangeEvent.HANDLE_TYPE_RIGHT -> {
                val handleWidth = rightHandleDescriptor.position.width()
                if (handleWidth > 0f) handleWidth else HANDLE_WIDTH * dpUnit
            }
            HandleStateChangeEvent.HANDLE_TYPE_INSERT -> 0f
            else -> return 0f
        }
        val total = handleGap + handleEdgeReach * dpUnit
        if (total <= 0f || width <= 0) {
            return 0f
        }
        val zone = total * 2f
        val t = ((event.x - (width - zone)) / zone).coerceIn(0f, 1f)
        return total * t * t
    }

    /** Current line highlight color; 0 means use the theme's color */
    var highlightColor: Int = 0
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private var awaitingStyles = false
    private val revealRunnable = Runnable { reveal() }

    /** Keep the text hidden until syntax colors arrive, so it never shows uncolored */
    fun hideUntilStyled() {
        awaitingStyles = true
        alpha = 0f
        removeCallbacks(revealRunnable)
        postDelayed(revealRunnable, MAX_HIDDEN_MS)
    }

    private fun reveal() {
        removeCallbacks(revealRunnable)
        if (!awaitingStyles) return
        awaitingStyles = false
        alpha = 1f
    }

    override fun setStyles(styles: Styles?) {
        super.setStyles(styles)
        if (styles != null) {
            reveal()
        }
    }

    override fun onCreateRenderer(): EditorRenderer {
        return SquircleRenderer(this)
    }

    override fun applyAttributeSets(attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) {
        super.applyAttributeSets(attrs, defStyleAttr, defStyleRes)
        verticalScrollbarThumbDrawable = context.getDrawable(R.drawable.scroll_thumb)
    }

    override fun measureLineNumber(): Float {
        val minGutterWidth = MIN_GUTTER_WIDTH * dpUnit
        val gutterWidth = super.measureLineNumber()
        return if (gutterWidth < minGutterWidth) {
            minGutterWidth
        } else {
            gutterWidth
        }
    }

    fun setShowInvisibleChars(whether: Boolean) {
        nonPrintablePaintingFlags = if (whether) {
            FLAG_DRAW_WHITESPACE_LEADING or
                FLAG_DRAW_WHITESPACE_INNER or
                FLAG_DRAW_WHITESPACE_IN_SELECTION or
                FLAG_DRAW_WHITESPACE_TRAILING or
                FLAG_DRAW_LINE_SEPARATOR
        } else {
            0
        }
    }

    companion object {
        private const val MIN_GUTTER_WIDTH = 0
        private const val LINE_NUMBER_MARGIN_LEFT = 3
        private const val DIVIDER_MARGIN_LEFT = 2
        private const val DIVIDER_MARGIN_RIGHT = 6
        private const val MAX_HIDDEN_MS = 1000L
        private const val CURSOR_WIDTH = 1.25f
        private const val HANDLE_WIDTH = 22f
    }
}