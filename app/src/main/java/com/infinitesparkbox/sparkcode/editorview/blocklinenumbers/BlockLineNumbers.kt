package com.infinitesparkbox.sparkcode.editorview.blocklinenumbers

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.TypedValue
import android.view.View
import com.infinitesparkbox.sparkcode.R

class BlockLineNumbers(
    context: Context,
    val lines: List<String>,
    verticalPaddingDp: Int = 100
) : View(context) {

    private val verticalPaddingPx = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        verticalPaddingDp.toFloat(),
        context.resources.displayMetrics
    )

    val textPaint = Paint().apply {
        color = Color.parseColor("#C0C0C0")
        textSize = 50f
        isAntiAlias = true
        textAlign = Paint.Align.RIGHT
    }

    private val borderPaint = Paint().apply {
        color = Color.parseColor("#C0C0C0")
        strokeWidth = context.resources.displayMetrics.density
    }

    private val highlightPaint = Paint().apply { color = Color.BLUE }
    private val highlightDoublePaint = Paint().apply { color = Color.parseColor("#FFD700") }

    var scrollYOffset = 0f

    private val highlightedLines = mutableSetOf<Int>()
    private val doubleHighlightedLines = mutableSetOf<Int>()

    init {
        setBackgroundColor(resources.getColor(R.color.color_4))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val lineHeight = textPaint.textSize * 1.5f
        val textX = width - 20f

        canvas.save()
        canvas.translate(0f, -scrollYOffset)

        for ((i, _) in lines.withIndex()) {
            val rectTop = verticalPaddingPx + i * lineHeight
            val rectBottom = rectTop + lineHeight

            when {
                highlightedLines.contains(i) -> canvas.drawRect(0f, rectTop, width.toFloat(), rectBottom, highlightPaint)
                doubleHighlightedLines.contains(i) -> canvas.drawRect(0f, rectTop, width.toFloat(), rectBottom, highlightDoublePaint)
            }

            val fm = textPaint.fontMetrics
            val textHeight = fm.descent - fm.ascent
            val textY = rectTop + (lineHeight - textHeight) / 2f - fm.ascent

            canvas.drawText("${i + 1}", textX, textY, textPaint)
        }

        canvas.restore()
        canvas.drawLine(width.toFloat(), 0f, width.toFloat(), height.toFloat(), borderPaint)
    }

    fun getLineAtY(y: Float): Int {
        val lineHeight = textPaint.textSize * 1.5f
        return ((y + scrollYOffset - verticalPaddingPx) / lineHeight)
            .toInt()
            .coerceIn(0, lines.size - 1)
    }

    fun toggleLine(line: Int, isDoubleTap: Boolean) {
        if (isDoubleTap) {
            if (doubleHighlightedLines.contains(line)) doubleHighlightedLines.remove(line)
            else {
                doubleHighlightedLines.add(line)
                highlightedLines.remove(line)
            }
        } else {
            if (highlightedLines.contains(line)) highlightedLines.remove(line)
            else {
                highlightedLines.add(line)
                doubleHighlightedLines.remove(line)
            }
        }
        invalidate()
    }

    fun highlightLines(linesToHighlight: List<Int>, doubleTap: Boolean = false) {
        if (doubleTap) {
            doubleHighlightedLines.addAll(linesToHighlight)
            highlightedLines.removeAll(linesToHighlight)
        } else {
            highlightedLines.addAll(linesToHighlight)
            doubleHighlightedLines.removeAll(linesToHighlight)
        }
        invalidate()
    }

    fun getContentHeight(): Float {
        val lineHeight = textPaint.textSize * 1.5f
        val totalHeight = lines.size * lineHeight
        val fm = textPaint.fontMetrics
        return totalHeight + fm.descent + verticalPaddingPx * 2
    }
}