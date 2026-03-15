package com.infinitesparkbox.sparkcode.editorview.terminal

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.activity.ComponentDialog
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import com.infinitesparkbox.sparkcode.R

class TerminalView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    val lines = mutableListOf<String>()
    var cursorLine = 0
    var cursorOffset = 0

    private val cursorPaint = Paint().apply {
        color = 0xFFFF6347.toInt()
        strokeWidth = 2f
    }

    private val textPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.color_16)
        textSize = 50f
        isAntiAlias = true
    }

    private val dollarPaint = Paint().apply {
        color = 0xFFFFD700.toInt()
        textSize = 50f
        isAntiAlias = true
    }

    private val androidKeyboard = TerminalAndroidKeyboard(context, this)
    var onCMDLineEnter: ((String) -> Unit)? = null

    init {
        isFocusableInTouchMode = true
        requestFocus()
        setWillNotDraw(false)
        setBackgroundColor(ContextCompat.getColor(context, R.color.color_4))

        lines.add("$")
        cursorLine = 0
        cursorOffset = 1
    }

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            openOptionsDialog()
            return true
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            androidKeyboard.showKeyboard()
            return true
        }
    })

    private var scrollOffsetY = 0f
    private var lastTouchY = 0f

    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> lastTouchY = event.y
            MotionEvent.ACTION_MOVE -> {
                val dy = event.y - lastTouchY
                scrollOffsetY -= dy
                val totalHeight = lines.size * textPaint.textSize * 1.5f
                scrollOffsetY = scrollOffsetY.coerceIn(0f, (totalHeight - height).coerceAtLeast(0f))
                lastTouchY = event.y
                invalidate()
            }
        }

        return true
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val lineHeight = textPaint.textSize * 1.5f

        lines.forEachIndexed { i, line ->
            val y = (i + 1) * lineHeight - scrollOffsetY
            if (y < 0f || y > height) return@forEachIndexed

            val isPrompt = line.startsWith("$")
            val startX = 10f
            if (isPrompt) {
                canvas.drawText("$", startX, y, dollarPaint)
                if (line.length > 1) {
                    canvas.drawText(line.substring(1), startX + textPaint.measureText("$"), y, textPaint)
                }
            } else {
                canvas.drawText(line, startX, y, textPaint)
            }
        }

        if (cursorLine in lines.indices) {
            val lineText = lines[cursorLine]
            val safeOffset = if (lineText.startsWith("$")) cursorOffset.coerceIn(1, lineText.length)
            else cursorOffset.coerceIn(0, lineText.length)
            val cursorX = if (lineText.startsWith("$")) {
                10f + textPaint.measureText("$") + textPaint.measureText(lineText.substring(1, safeOffset))
            } else {
                10f + textPaint.measureText(lineText.substring(0, safeOffset))
            }
            val baselineY = (cursorLine + 1) * lineHeight - scrollOffsetY
            canvas.drawLine(
                cursorX,
                baselineY + textPaint.fontMetrics.ascent,
                cursorX,
                baselineY + textPaint.fontMetrics.descent,
                cursorPaint
            )
        }
    }

    override fun onCheckIsTextEditor() = true

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection {
        outAttrs.actionLabel = null
        outAttrs.inputType = EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        outAttrs.imeOptions = EditorInfo.IME_ACTION_NONE
        return TerminalInputConnection(this, true)
    }

    private inner class TerminalInputConnection(targetView: View, fullEditor: Boolean) :
        BaseInputConnection(targetView, fullEditor) {

        override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
            text?.forEach { ch ->
                val line = lines[cursorLine]
                val insertPos = if (line.startsWith("$")) cursorOffset.coerceAtLeast(1) else cursorOffset

                val startX = if (line.startsWith("$")) textPaint.measureText("$") else 0f
                val currentWidth = textPaint.measureText(line.substring(0, insertPos))
                val nextCharWidth = textPaint.measureText(ch.toString())

                if (currentWidth + nextCharWidth + startX >= width - 20f) {
                    val remainder = line.substring(insertPos)
                    lines[cursorLine] = line.substring(0, insertPos) + ch
                    lines.add(cursorLine + 1, remainder)
                    cursorLine += 1
                    cursorOffset = 0
                } else {
                    lines[cursorLine] = line.substring(0, insertPos) + ch + line.substring(insertPos)
                    cursorOffset = insertPos + 1
                }
            }
            invalidate()
            return true
        }

        override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
            val line = lines[cursorLine]
            if (cursorOffset > 0) {
                if (line.startsWith("$") && cursorOffset <= 1) {
                    cursorOffset = 1
                } else {
                    lines[cursorLine] = line.removeRange(cursorOffset - 1, cursorOffset)
                    cursorOffset--
                }
            } else if (cursorLine > 0) {
                val prevLine = lines[cursorLine - 1]
                val currentLine = lines[cursorLine]
                if (!prevLine.startsWith("$")) {
                    lines[cursorLine - 1] = prevLine + currentLine
                    lines.removeAt(cursorLine)
                    cursorLine--
                    cursorOffset = prevLine.length
                }
            }
            invalidate()
            return true
        }

        override fun sendKeyEvent(event: KeyEvent?): Boolean {
            event?.let {
                if (it.action == KeyEvent.ACTION_DOWN) {
                    when (it.keyCode) {
                        KeyEvent.KEYCODE_ENTER -> {
                            val currentLine = lines[cursorLine]
                            onCMDLineEnter?.invoke(currentLine)
                            lines.add(cursorLine + 1, "$")
                            cursorLine += 1
                            cursorOffset = 1
                            invalidate()
                        }
                        KeyEvent.KEYCODE_DEL -> deleteSurroundingText(1, 0)
                    }
                }
            }
            return true
        }
    }

    private fun openOptionsDialog() {
        val dialog = ComponentDialog(context)

        dialog.setContentView(
            ComposeView(context).apply {
                setContent {
                    TerminalOptionsDialog(
                        onDismiss = { dialog.dismiss() },
                        onPrev = {},
                        onNext = {},
                        onClear = {}
                    )
                }
            }
        )

        dialog.show()
    }
}