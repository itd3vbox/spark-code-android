package com.infinitesparkbox.sparkcode.editorview.blockcode

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.TypedValue
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.activity.ComponentDialog
import com.infinitesparkbox.sparkcode.R
import com.infinitesparkbox.sparkcode.editorview.AndroidKeyboard
import com.infinitesparkbox.sparkcode.editorview.drawSyntaxLine
import com.infinitesparkbox.sparkcode.editorview.tsRules

class BlockCode(
    context: Context,
    val lines: MutableList<String>,
    verticalPaddingDp: Int = 100,
    var onRequestEditDialog: (() -> Unit)? = null,
    var onDismissEditDialog: (() -> Unit)? = null,
    var onDoubleTapOptions: (() -> Unit)? = null
) : ViewGroup(context) {

    var onDialogCreated: (ComponentDialog) -> Unit = {}

    val textPaint = Paint().apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 50f
        isAntiAlias = true
    }

    private val cursorPaint = Paint().apply {
        color = 0xFFFF6347.toInt()
        strokeWidth = 2f * resources.displayMetrics.density
    }

    private val density = resources.displayMetrics.density
    val paddingLeftPx = 10f * density
    private val paddingRightPx = 10f * density

    var scrollYOffset = 0f
    var scrollXOffset = 0f
    var maxScrollX = 0f

    var cursorLine = 0
    var cursorOffset = 0

    val androidKeyboard = AndroidKeyboard(context, this)


    val verticalPaddingPx = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        verticalPaddingDp.toFloat(),
        resources.displayMetrics
    )

    var onVerticalScroll: ((dy: Float) -> Unit)? = null
    var onVerticalFling: ((velocityY: Float) -> Unit)? = null


    var modeSelection: Boolean = false
    val selection = BlockCodeSelection(textPaint)
    var adjustingStart: Boolean = false
    var adjustingEnd: Boolean = false

    var autoScrollRunning = false
    var autoScrollDirection = 0f
    var autoScrollXRunning = false
    var autoScrollXDirection = 0f

    init {
        setWillNotDraw(false)
        isFocusableInTouchMode = true
        setBackgroundColor(resources.getColor(R.color.color_4))
        setupBlockCodeEvents() // extension fournie
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(w, h)
        computeMaxScroll(w)
    }

    private fun computeMaxScroll(visibleWidth: Int) {
        val maxLineWidth = lines.maxOfOrNull { textPaint.measureText(it) } ?: 0f
        val contentWidth = maxLineWidth + paddingLeftPx + paddingRightPx
        maxScrollX = (contentWidth - visibleWidth).coerceAtLeast(0f)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {}

    fun getLineHeight(): Float = textPaint.textSize * 1.5f

    private fun getTextY(lineIndex: Int): Float {
        val fm = textPaint.fontMetrics
        val lineHeight = getLineHeight()
        val textHeight = fm.descent - fm.ascent
        return verticalPaddingPx + lineIndex * lineHeight + (lineHeight - textHeight) / 2f - fm.ascent
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val lineHeight = getLineHeight()
        canvas.save()
        canvas.translate(-scrollXOffset, -scrollYOffset)

        if (modeSelection) {
            selection.drawHighlights(canvas, lines, ::getTextY, paddingLeftPx, lineHeight)
        }

        val rules = tsRules
        for ((i, line) in lines.withIndex()) {
            val textY = getTextY(i)
            drawSyntaxLine(canvas, line, textY, rules, paddingLeftPx)
        }

        if (cursorLine in lines.indices) {
            val lineText = lines[cursorLine]
            val safeOffset = cursorOffset.coerceIn(0, lineText.length)
            val cursorX = paddingLeftPx + textPaint.measureText(lineText.substring(0, safeOffset))

            val rectTop = verticalPaddingPx + cursorLine * lineHeight
            val rectBottom = rectTop + lineHeight
            canvas.drawLine(cursorX, rectTop, cursorX, rectBottom, cursorPaint)
        }

        canvas.restore()
    }

    fun updateCursor(eventX: Float, eventY: Float) {
        val lineHeight = getLineHeight()
        val touchX = eventX + scrollXOffset - paddingLeftPx
        val touchY = eventY + scrollYOffset - verticalPaddingPx

        val clickedLine = (touchY / lineHeight).toInt().coerceIn(0, lines.size - 1)
        val lineText = lines[clickedLine]

        var cumulativeWidth = 0f
        var clickedOffset = 0
        for ((i, ch) in lineText.withIndex()) {
            val charWidth = textPaint.measureText(ch.toString())
            if (touchX < cumulativeWidth + charWidth / 2) {
                clickedOffset = i
                break
            }
            cumulativeWidth += charWidth
            clickedOffset = i + 1
        }

        cursorLine = clickedLine
        cursorOffset = clickedOffset
        invalidate()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        event?.let { androidKeyboard.handleKeyEvent(it, this) }
        invalidate()
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        event?.let { androidKeyboard.handleKeyEvent(it, this) }
        invalidate()
        return true
    }

    fun getContentHeight(): Float {
        val lineHeight = getLineHeight()
        val totalHeight = lines.size * lineHeight
        val fm = textPaint.fontMetrics
        return totalHeight + fm.descent + verticalPaddingPx * 2
    }


}