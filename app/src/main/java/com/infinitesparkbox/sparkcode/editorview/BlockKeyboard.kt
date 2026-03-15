package com.infinitesparkbox.sparkcode.editorview

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View

class BlockKeyboard(context: Context) : View(context) {

    var onKeyPress: ((Char) -> Unit)? = null

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return true
    }
}