package com.infinitesparkbox.sparkcode.editorview.blocklinenumbers

import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View

fun BlockLineNumbers.setupLineNumberEvents() {

    val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            val line = getLineAtY(e.y)
            toggleLine(line, isDoubleTap = false)
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            val line = getLineAtY(e.y)
            toggleLine(line, isDoubleTap = true)
            return true
        }
    })

    this.setOnTouchListener { _: View, event: MotionEvent ->
        val handled = gestureDetector.onTouchEvent(event)
        if (event.action == MotionEvent.ACTION_UP && !handled) {
            performClick()
        }
        true
    }
}