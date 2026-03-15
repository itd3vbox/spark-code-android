package com.infinitesparkbox.sparkcode.editorview.blockcode

import android.util.Log
import android.view.MotionEvent

fun BlockCode.selectionMoveEvent(event: MotionEvent) {
    if (!modeSelection) return

    val lineHeight = getLineHeight()
    val touchY = event.y + scrollYOffset - verticalPaddingPx
    val lineIndex = (touchY / lineHeight).toInt().coerceIn(0, lines.size - 1)
    val lineText = lines.getOrNull(lineIndex) ?: ""
    val touchX = (event.x + scrollXOffset - paddingLeftPx)
        .coerceIn(0f, textPaint.measureText(lineText))
    val charIndex = BlockCodeUtils.getCharIndexAtPosition(lineText, touchX, textPaint)

    when {
        adjustingStart -> {
            val end = selection.endHighlight
            if (end != null && (lineIndex < end.line || (lineIndex == end.line && charIndex <= end.endOffset))) {
                selection.startHighlight = selection.startHighlight?.copy(
                    line = lineIndex,
                    startOffset = charIndex
                )
            }
            Log.d("BlockCodeSelection", "Déplacement START -> line: $lineIndex, char: $charIndex")
        }

        adjustingEnd -> {
            val start = selection.startHighlight
            if (start != null && (lineIndex > start.line || (lineIndex == start.line && charIndex >= start.startOffset))) {
                selection.endHighlight = selection.endHighlight?.copy(
                    line = lineIndex,
                    endOffset = charIndex
                )
            }
            Log.d("BlockCodeSelection", "Déplacement END -> line: $lineIndex, char: $charIndex")
        }

        else -> {
            selection.updateSelection(lineIndex, charIndex)
            Log.d("BlockCodeSelection", "Drag classique -> line: $lineIndex, char: $charIndex")
        }
    }

    invalidate()
}

fun BlockCode.logSelectedText() {
    val start = selection.startHighlight ?: return
    val end = selection.endHighlight ?: return

    val selectedText = buildString {
        for (lineIndex in start.line..end.line) {
            val line = lines.getOrNull(lineIndex) ?: continue
            val lineStart = if (lineIndex == start.line) start.startOffset else 0
            val lineEnd = if (lineIndex == end.line) end.endOffset else line.length
            append(line.substring(lineStart.coerceIn(0, line.length), lineEnd.coerceIn(0, line.length)))
            if (lineIndex != end.line) append("\n")
        }
    }

    android.util.Log.d("BlockCodeSelection", "Selected text: \"$selectedText\"")
}

fun BlockCode.getTouchPercentOnSelection(event: MotionEvent): Float? {
    val start = selection.startHighlight ?: return null
    val end = selection.endHighlight ?: return null

    val lineHeight = getLineHeight()
    val touchY = event.y + scrollYOffset - verticalPaddingPx
    val lineIndex = (touchY / lineHeight).toInt().coerceIn(0, lines.size - 1)

    if (lineIndex !in start.line..end.line) return null

    val lineText = lines.getOrNull(lineIndex) ?: return null

    val touchX = (event.x + scrollXOffset - paddingLeftPx)
        .coerceIn(0f, textPaint.measureText(lineText))

    val startOffsetPx = if (lineIndex == start.line) textPaint.measureText(lineText.substring(0, start.startOffset)) else 0f
    val endOffsetPx = if (lineIndex == end.line) textPaint.measureText(lineText.substring(0, end.endOffset)) else textPaint.measureText(lineText)

    val selectionWidth = endOffsetPx - startOffsetPx
    if (selectionWidth <= 0f) return 0f

    val percentOnSelection = ((touchX - startOffsetPx) / selectionWidth).coerceIn(0f, 1f)
    return percentOnSelection
}