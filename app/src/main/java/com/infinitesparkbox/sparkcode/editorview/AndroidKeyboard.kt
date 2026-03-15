package com.infinitesparkbox.sparkcode.editorview

import android.content.Context
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import com.infinitesparkbox.sparkcode.editorview.blockcode.BlockCode

class AndroidKeyboard(private val context: Context, private val targetView: View) {

    init {
        targetView.isFocusableInTouchMode = true
        targetView.requestFocus()
    }

    fun showKeyboard() {
        targetView.requestFocus()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(targetView, InputMethodManager.SHOW_IMPLICIT)
    }

    fun hideKeyboard() {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(targetView.windowToken, 0)
    }

    fun handleKeyEvent(event: KeyEvent, blockCode: BlockCode): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) return false

        val lineIndex = blockCode.cursorLine
        val offset = blockCode.cursorOffset

        if (lineIndex !in blockCode.lines.indices) return false

        val line = blockCode.lines[lineIndex]

        val char = event.unicodeChar.toChar()
        Log.d("AndroidKeyboard", "KEY DOWN keyCode=${event.keyCode}, char='$char'")

        when (event.keyCode) {
            KeyEvent.KEYCODE_DEL -> {
                if (offset > 0) {
                    val newLine = line.removeRange(offset - 1, offset)
                    blockCode.lines[lineIndex] = newLine
                    blockCode.cursorOffset -= 1
                } else if (lineIndex > 0) {
                    val prevLine = blockCode.lines[lineIndex - 1]
                    blockCode.cursorOffset = prevLine.length
                    blockCode.lines[lineIndex - 1] = prevLine + line
                    blockCode.lines.removeAt(lineIndex)
                    blockCode.cursorLine -= 1
                }
            }
            KeyEvent.KEYCODE_ENTER -> {
                val lineIndex = blockCode.cursorLine
                val cursorOffset = blockCode.cursorOffset

                val indent = IndentationManager(tabSize = 4)
                    .getIndentForNextLine(blockCode.lines, lineIndex, cursorOffset, IndentationManager.Language.C)

                val currentLine = blockCode.lines[lineIndex]
                val beforeCursor = currentLine.substring(0, cursorOffset)
                val afterCursor = currentLine.substring(cursorOffset)

                blockCode.lines[lineIndex] = beforeCursor
                blockCode.lines.add(lineIndex + 1, indent + afterCursor)

                blockCode.cursorLine += 1
                blockCode.cursorOffset = indent.length

                blockCode.invalidate()
            }
            else -> {
                if (char != '\u0000') {
                    val newLine = line.substring(0, offset) + char + line.substring(offset)
                    blockCode.lines[lineIndex] = newLine
                    blockCode.cursorOffset += 1
                }
            }
        }

        blockCode.invalidate()
        return true
    }

    fun isKeyboardVisible(): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        return imm.isAcceptingText
    }
}