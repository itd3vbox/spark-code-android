package com.infinitesparkbox.sparkcode.editorview.blockcode

import android.graphics.Paint

object BlockCodeUtils {

    fun getCharIndexAtPosition(lineText: String, touchX: Float, textPaint: Paint): Int {
        var cumulativeWidth = 0f
        var charIndex = 0
        for ((i, ch) in lineText.withIndex()) {
            val charWidth = textPaint.measureText(ch.toString())
            if (touchX < cumulativeWidth + charWidth / 2) {
                charIndex = i
                break
            }
            cumulativeWidth += charWidth
            charIndex = i + 1
        }
        return charIndex
    }

    fun isCaractere(lineText: String, tapX: Float, textPaint: Paint): Boolean {
        if (lineText.isEmpty()) return false

        var cumulativeWidth = 0f
        for ((i, ch) in lineText.withIndex()) {
            val charWidth = textPaint.measureText(ch.toString())
            val charCenter = cumulativeWidth + charWidth / 2
            if (tapX <= charCenter) {
                return !ch.isWhitespace()
            }
            cumulativeWidth += charWidth
        }
        return false
    }

    fun getWordBounds(lineText: String, offset: Int): Pair<Int, Int> {
        if (lineText.isEmpty()) return 0 to 0
        var start = offset.coerceIn(0, lineText.length - 1)
        var end = start

        while (start > 0 && !lineText[start - 1].isWhitespace()) start--

        while (end < lineText.length && !lineText[end].isWhitespace()) end++

        return start to end
    }
}
