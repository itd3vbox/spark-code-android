package com.infinitesparkbox.sparkcode.editorview.blockcode

import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import kotlin.math.abs

fun BlockCode.setupBlockCodeEvents() {

    val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            val lineHeight = getLineHeight()
            val touchY = e.y + scrollYOffset - verticalPaddingPx
            val clickedLine = (touchY / lineHeight).toInt().coerceIn(0, lines.size - 1)
            val lineText = lines.getOrNull(clickedLine) ?: ""
            val tapX = e.x + scrollXOffset - paddingLeftPx

            if (BlockCodeUtils.isCaractere(lineText, tapX, textPaint)) {
                updateCursor(e.x, e.y)
            } else {
                modeSelection = false
                selection.clearSelection()
                invalidate()
                onDismissEditDialog?.invoke()
            }

            androidKeyboard.showKeyboard()
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            val lineHeight = getLineHeight()
            val touchY = e.y + scrollYOffset - verticalPaddingPx
            val clickedLine = (touchY / lineHeight).toInt().coerceIn(0, lines.size - 1)
            val lineText = lines.getOrNull(clickedLine) ?: ""
            val tapX = e.x + scrollXOffset - paddingLeftPx

            if (BlockCodeUtils.isCaractere(lineText, tapX, textPaint)) {
                updateCursor(e.x, e.y)
                modeSelection = true
                androidKeyboard.hideKeyboard()


                val offsetChar = cursorOffset.coerceIn(0, lineText.length)
                val (start, end) = BlockCodeUtils.getWordBounds(lineText, offsetChar)
                selection.startSelection(clickedLine, start)
                selection.updateSelection(clickedLine, end)
                invalidate()

                onRequestEditDialog?.invoke()

                return true
            }

            modeSelection = false
            selection.clearSelection()
            onDismissEditDialog?.invoke()
//            context.showBlockCodeOptionsDialog()
            onDoubleTapOptions?.invoke()
            return true
        }

        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
            if (!modeSelection && abs(distanceX) > abs(distanceY)) {
                scrollXOffset = (scrollXOffset + distanceX).coerceIn(0f, maxScrollX)
            } else {
                onVerticalScroll?.invoke(distanceY)
            }
            invalidate()
            return true
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            if (abs(velocityY) > abs(velocityX)) {
                onVerticalFling?.invoke(velocityY)
                return true
            }
            return false
        }
    })

    this.setOnTouchListener { _, event ->
        parent.requestDisallowInterceptTouchEvent(true)
        gestureDetector.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val percent = getTouchPercentOnSelection(event)
                if (percent != null) {
                    when {
                        percent < 0.2f -> {
                            adjustingStart = true
                            adjustingEnd = false
                            Log.d("BlockCodeSelection", "Touch start")
                        }
                        percent > 0.8f -> {
                            adjustingStart = false
                            adjustingEnd = true
                            Log.d("BlockCodeSelection", "Touch end")
                        }
                        else -> {
                            adjustingStart = false
                            adjustingEnd = false
                            Log.d("BlockCodeSelection", "Touch center")
                        }
                    }
                }
            }

            MotionEvent.ACTION_MOVE -> {
                selectionMoveEvent(event)
                autoScrollIfNeeded(event.y)
                autoScrollXIfNeeded(event.x)
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                adjustingStart = false
                adjustingEnd = false
                autoScrollRunning = false
                autoScrollXRunning = false
            }
        }

        true
    }
}