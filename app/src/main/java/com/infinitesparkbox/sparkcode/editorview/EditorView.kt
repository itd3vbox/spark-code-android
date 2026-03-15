package com.infinitesparkbox.sparkcode.editorview

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.util.Log
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.OverScroller
import androidx.activity.ComponentDialog
import com.infinitesparkbox.sparkcode.R.color
import com.infinitesparkbox.sparkcode.editorview.blockcode.BlockCode
import com.infinitesparkbox.sparkcode.editorview.blockcode.defaultVerticalFling
import com.infinitesparkbox.sparkcode.editorview.blockcode.defaultVerticalScroll
import com.infinitesparkbox.sparkcode.editorview.blockcode.showAIDialog
import com.infinitesparkbox.sparkcode.editorview.blockcode.showBlockCodeOptionsDialog
import com.infinitesparkbox.sparkcode.editorview.blockcode.showDocDialog
import com.infinitesparkbox.sparkcode.editorview.blockcode.showFileExplorerDialog
import com.infinitesparkbox.sparkcode.editorview.blockcode.showLoadWorkspaceDialog
import com.infinitesparkbox.sparkcode.editorview.blockcode.showTerminalDialog
import com.infinitesparkbox.sparkcode.editorview.blocklinenumbers.BlockLineNumbers
import com.infinitesparkbox.sparkcode.editorview.blocklinenumbers.setupLineNumberEvents

class EditorView(context: Context, attrs: AttributeSet? = null) : ViewGroup(context, attrs) {

    private val baseLines = mutableListOf(
        "// Types", "type ID = string | number;", "// Interface",
        "interface User { id: ID; name: string; isAdmin: boolean; }",
        "// Classe", "class Person implements User { constructor(public id: ID) {} }"
    )
    private val lines: MutableList<String> = (baseLines + List(200 - baseLines.size) { "" }).toMutableList()

    var onDialogCreated: ((ComponentDialog) -> Unit)? = null
    var onRequestEditDialog: (() -> Unit)? = null
    var onDismissEditDialog: (() -> Unit)? = null

    val openOptionsDialog = {
        context.showBlockCodeOptionsDialog(
            onFileExplorerClick = { context.showFileExplorerDialog() },
            onDocClick = { context.showDocDialog() },
            onTerminalClick = { context.showTerminalDialog() },
            onAIClick = { context.showAIDialog() }
        )
    }


    val blockNumbers = BlockLineNumbers(context, lines)
    val blockCode = BlockCode(context, lines)

    private val scrollerVertical = OverScroller(context)
    var scrollYOffset = 0f

    private var keyboardHeight = 0

    init {
        setBackgroundColor(resources.getColor(color.color_4))
        addView(blockNumbers)
        addView(blockCode)

        blockNumbers.setupLineNumberEvents()

        blockCode.onVerticalScroll = { dy ->
            blockCode.defaultVerticalScroll(
                blockNumbers = blockNumbers,
                dy = dy,
                scrollYOffsetProvider = { scrollYOffset },
                scrollYOffsetSetter = { scrollYOffset = it },
                maxScrollY = { maxScrollY() }
            )
        }

        blockCode.onVerticalFling = { velocityY ->
            blockCode.defaultVerticalFling(
                scrollerVertical = scrollerVertical,
                velocityY = velocityY,
                scrollYOffsetProvider = { scrollYOffset },
                maxScrollY = { maxScrollY() },
                invalidateParent = { invalidate() }
            )
        }

        blockCode.onDoubleTapOptions = {
            context.showBlockCodeOptionsDialog(
                onFileExplorerClick = { context.showFileExplorerDialog() },
                onDocClick = { context.showDocDialog() },
                onTerminalClick = { context.showTerminalDialog() },
                onAIClick = { context.showAIDialog() },
                onLoadWorkspaceClick = { context.showLoadWorkspaceDialog() }
            )
        }

        blockCode.onDialogCreated = { dialog ->
            this@EditorView.onDialogCreated?.invoke(dialog)
        }

        blockCode.onRequestEditDialog = {
            onRequestEditDialog?.invoke()
        }

        blockCode.onDismissEditDialog = {
            onDismissEditDialog?.invoke()
        }

        viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            private val rect = Rect()
            override fun onGlobalLayout() {
                getWindowVisibleDisplayFrame(rect)
                val visibleHeight = rect.height()
                val totalHeight = height
                val newKeyboardHeight = totalHeight - visibleHeight

                if (newKeyboardHeight != keyboardHeight) {
                    keyboardHeight = newKeyboardHeight
                    adjustBlockHeightsForKeyboard(keyboardHeight)
                }
            }
        })
    }

    private fun adjustBlockHeightsForKeyboard(extraHeight: Int) {
        val newHeight = (height - extraHeight).coerceAtLeast(0)
        blockNumbers.layout(0, 0, blockNumbers.measuredWidth, newHeight)
        blockCode.layout(blockNumbers.measuredWidth, 0, measuredWidth, newHeight)

        scrollYOffset = scrollYOffset.coerceAtMost(maxScrollY())
        blockNumbers.scrollYOffset = scrollYOffset
        blockCode.scrollYOffset = scrollYOffset

        blockNumbers.invalidate()
        blockCode.invalidate()
    }

    override fun computeScroll() {
        if (scrollerVertical.computeScrollOffset()) {
            scrollYOffset = scrollerVertical.currY.toFloat()
            blockNumbers.scrollYOffset = scrollYOffset
            blockCode.scrollYOffset = scrollYOffset
            blockNumbers.invalidate()
            blockCode.invalidate()
            postInvalidateOnAnimation()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(width, height)

        blockNumbers.measure(
            MeasureSpec.makeMeasureSpec(150, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
        )
        val codeWidth = measuredWidth - blockNumbers.measuredWidth
        blockCode.measure(
            MeasureSpec.makeMeasureSpec(codeWidth, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(measuredHeight, MeasureSpec.EXACTLY)
        )

        Log.d("EditorViewSizes", "Screen width=$width, height=$height")
        Log.d("EditorViewSizes", "BlockNumbers width=${blockNumbers.measuredWidth}, height=${blockNumbers.measuredHeight}")
        Log.d("EditorViewSizes", "BlockCode width=${blockCode.measuredWidth}, height=${blockCode.measuredHeight}")
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        blockNumbers.layout(0, 0, 150, height)
        blockCode.layout(blockNumbers.measuredWidth, 0, measuredWidth, measuredHeight)
    }

    fun maxScrollY(): Float {
        return (blockCode.getContentHeight() - blockCode.height).coerceAtLeast(0f)
    }
}