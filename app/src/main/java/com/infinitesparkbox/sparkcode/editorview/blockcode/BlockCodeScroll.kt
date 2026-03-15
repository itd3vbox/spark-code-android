package com.infinitesparkbox.sparkcode.editorview.blockcode

import android.util.Log
import android.widget.OverScroller
import com.infinitesparkbox.sparkcode.editorview.EditorView
import com.infinitesparkbox.sparkcode.editorview.blocklinenumbers.BlockLineNumbers


fun BlockCode.defaultVerticalScroll(
    blockNumbers: BlockLineNumbers,
    dy: Float,
    scrollYOffsetProvider: () -> Float,
    scrollYOffsetSetter: (Float) -> Unit,
    maxScrollY: () -> Float
) {
    if (!modeSelection) {
        val newYOffset = (scrollYOffsetProvider() + dy).coerceIn(0f, maxScrollY())
        scrollYOffsetSetter(newYOffset)
        blockNumbers.scrollYOffset = newYOffset
        this.scrollYOffset = newYOffset
        blockNumbers.invalidate()
        this.invalidate()
    }
}

fun BlockCode.defaultVerticalFling(
    scrollerVertical: OverScroller,
    velocityY: Float,
    scrollYOffsetProvider: () -> Float,
    maxScrollY: () -> Float,
    invalidateParent: () -> Unit
) {
    if (!modeSelection) {
        scrollerVertical.fling(
            0,
            scrollYOffsetProvider().toInt(),
            0,
            (-velocityY).toInt(),
            0,
            0,
            0,
            maxScrollY().toInt()
        )
        invalidateParent()
    }
}
fun BlockCode.autoScrollIfNeeded(touchY: Float) {

    val parentEditor = parent as? EditorView ?: return
    val margin = 120f
    val visibleHeight = height.toFloat()

    autoScrollDirection = when {
        touchY > visibleHeight - margin -> 20f
        touchY < margin -> -20f
        else -> 0f
    }

    if (autoScrollDirection != 0f && !autoScrollRunning) {
        autoScrollRunning = true
        startAutoScroll()
    }

    if (autoScrollDirection == 0f) {
        autoScrollRunning = false
    }
}

fun BlockCode.startAutoScroll() {

    val parentEditor = parent as? EditorView ?: return

    postOnAnimation {

        if (!autoScrollRunning) return@postOnAnimation

        val newScroll = (parentEditor.scrollYOffset + autoScrollDirection)
            .coerceIn(0f, parentEditor.maxScrollY())

        parentEditor.scrollYOffset = newScroll

        parentEditor.blockNumbers.scrollYOffset = newScroll
        scrollYOffset = newScroll

        parentEditor.blockNumbers.invalidate()
        invalidate()

        startAutoScroll()
    }
}

fun BlockCode.autoScrollXIfNeeded(touchX: Float) {

    val margin = 120f
    val visibleWidth = width.toFloat()

    autoScrollXDirection = when {
        touchX > visibleWidth - margin -> 20f
        touchX < margin -> -20f
        else -> 0f
    }

    if (autoScrollXDirection != 0f && !autoScrollXRunning) {
        autoScrollXRunning = true
        startAutoScrollX()
    }

    if (autoScrollXDirection == 0f) {
        autoScrollXRunning = false
    }
}

private fun BlockCode.startAutoScrollX() {

    postOnAnimation {

        if (!autoScrollXRunning) return@postOnAnimation

        scrollXOffset = (scrollXOffset + autoScrollXDirection)
            .coerceIn(0f, maxScrollX)

        invalidate()

        startAutoScrollX()
    }
}