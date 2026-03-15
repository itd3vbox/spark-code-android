package com.infinitesparkbox.sparkcode.editorview.blockcode

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

class BlockCodeSelection(
    private val textPaint: Paint,
    private val highlightColor: Int = 0xFF16C0FF.toInt(),
    private val textColor: Int = 0xFF000000.toInt()
) {

    data class Highlight(
        val line: Int,
        val startOffset: Int,
        val endOffset: Int
    )

    private val highlightPaint = Paint().apply {
        color = highlightColor
        style = Paint.Style.FILL
    }

    var startHighlight: Highlight? = null
    var endHighlight: Highlight? = null

    var xDrag: Float = 0f
    var yDrag: Float = 0f

    fun startSelection(line: Int, offset: Int) {
        startHighlight = Highlight(line, offset, offset)
        endHighlight = startHighlight
    }

    fun updateSelection(line: Int, offset: Int) {
        startHighlight?.let { start ->
            if (line < start.line || (line == start.line && offset < start.startOffset)) {
                endHighlight = Highlight(start.line, start.startOffset, start.startOffset)
                startHighlight = Highlight(line, offset, offset)
            } else {
                endHighlight = Highlight(line, offset, offset)
            }
        }
    }

    fun clearSelection() {
        startHighlight = null
        endHighlight = null
    }

    fun drawHighlights(
        canvas: Canvas,
        lines: List<String>,
        getTextY: (Int) -> Float,
        paddingLeftPx: Float,
        lineHeight: Float
    ) {
        val start = startHighlight ?: return
        val end = endHighlight ?: return

        for (lineIndex in start.line..end.line) {
            if (lineIndex !in lines.indices) continue
            val lineText = lines[lineIndex]

            val startX = if (lineIndex == start.line)
                paddingLeftPx + textPaint.measureText(lineText.substring(0, start.startOffset.coerceIn(0, lineText.length)))
            else
                paddingLeftPx

            val endX = if (lineIndex == end.line)
                paddingLeftPx + textPaint.measureText(lineText.substring(0, end.endOffset.coerceIn(0, lineText.length)))
            else
                paddingLeftPx + textPaint.measureText(lineText)

            val top = getTextY(lineIndex) - textPaint.textSize
            val bottom = top + lineHeight

            canvas.drawRect(RectF(startX, top, endX, bottom), highlightPaint)
        }
    }

    fun drag(dx: Float, dy: Float, lines: List<String>) {
        startHighlight?.let { start ->
            endHighlight?.let { end ->
                val lineDelta = (dy / textPaint.textSize).toInt()
                val startLine = (start.line + lineDelta).coerceIn(0, lines.size - 1)
                val endLine = (end.line + lineDelta).coerceIn(0, lines.size - 1)

                val charDelta = dx / textPaint.measureText(" ") // approx, 1 espace = 1 char
                val startOffset = (start.startOffset + charDelta).toInt().coerceIn(0, lines[startLine].length)
                val endOffset = (end.endOffset + charDelta).toInt().coerceIn(0, lines[endLine].length)

                startHighlight = Highlight(startLine, startOffset, startOffset)
                endHighlight = Highlight(endLine, endOffset, endOffset)
            }
        }
        xDrag += dx
        yDrag += dy
    }
}