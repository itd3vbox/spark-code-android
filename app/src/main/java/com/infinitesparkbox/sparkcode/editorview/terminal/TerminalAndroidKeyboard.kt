package com.infinitesparkbox.sparkcode.editorview.terminal

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager

class TerminalAndroidKeyboard(private val context: Context, private val targetView: View) {

    fun showKeyboard() {
        targetView.requestFocus()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(targetView, InputMethodManager.SHOW_IMPLICIT)
    }

    fun hideKeyboard() {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(targetView.windowToken, 0)
    }
}