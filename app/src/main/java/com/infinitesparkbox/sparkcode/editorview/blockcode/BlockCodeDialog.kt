package com.infinitesparkbox.sparkcode.editorview.blockcode

import android.content.Context
import androidx.activity.ComponentDialog
import androidx.compose.ui.platform.ComposeView
import com.infinitesparkbox.sparkcode.editorview.LoadWorkspaceDialog
import com.infinitesparkbox.sparkcode.editorview.OptionsDialog
import com.infinitesparkbox.sparkcode.editorview.ai.AIDialog
import com.infinitesparkbox.sparkcode.editorview.doc.DocDialog
import com.infinitesparkbox.sparkcode.editorview.fileexplorer.FileExplorerDialog
import com.infinitesparkbox.sparkcode.editorview.terminal.TerminalDialog

fun Context.showBlockCodeOptionsDialog(
    onFileExplorerClick: (() -> Unit)? = null,
    onDocClick: (() -> Unit)? = null,
    onTerminalClick: (() -> Unit)? = null,
    onAIClick: (() -> Unit)? = null,
    onLoadWorkspaceClick: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
): ComponentDialog {
    val dialog = ComponentDialog(this)
    dialog.setCancelable(true)
    dialog.setContentView(
        ComposeView(this).apply {
            setContent {
                OptionsDialog(
                    onDismiss = { dialog.dismiss(); onDismiss?.invoke() },
                    onFileExplorerClick = { onFileExplorerClick?.invoke() },
                    onDocClick = { onDocClick?.invoke() },
                    onTerminalClick = { onTerminalClick?.invoke() },
                    onAIClick = { onAIClick?.invoke() },
                    onCleanClick = {},
                    onSaveClick = {},
                    onPushClick = {},
                    onLoadWorkspaceClick = { onLoadWorkspaceClick?.invoke() }
                )
            }
        }
    )
    dialog.show()
    return dialog
}

fun Context.showDocDialog(onDismiss: (() -> Unit)? = null): ComponentDialog {
    val dialog = ComponentDialog(this)
    dialog.setContentView(
        ComposeView(this).apply {
            setContent {
                DocDialog(onDismiss = { dialog.dismiss(); onDismiss?.invoke() })
            }
        }
    )
    dialog.show()
    return dialog
}

fun Context.showTerminalDialog(onDismiss: (() -> Unit)? = null): ComponentDialog {
    val dialog = ComponentDialog(this)
    dialog.setContentView(
        ComposeView(this).apply {
            setContent {
                TerminalDialog(onDismiss = { dialog.dismiss(); onDismiss?.invoke() })
            }
        }
    )
    dialog.show()
    return dialog
}

fun Context.showAIDialog(onDismiss: (() -> Unit)? = null): ComponentDialog {
    val dialog = ComponentDialog(this)
    dialog.setContentView(
        ComposeView(this).apply {
            setContent {
                AIDialog(onDismiss = { dialog.dismiss(); onDismiss?.invoke() })
            }
        }
    )
    dialog.show()
    return dialog
}

fun Context.showFileExplorerDialog(onDismiss: (() -> Unit)? = null): ComponentDialog {
    val dialog = ComponentDialog(this)
    dialog.setContentView(
        ComposeView(this).apply {
            setContent {
                FileExplorerDialog(onDismiss = { dialog.dismiss(); onDismiss?.invoke() })
            }
        }
    )
    dialog.show()
    return dialog
}

fun Context.showLoadWorkspaceDialog(onDismiss: (() -> Unit)? = null): ComponentDialog {
    val dialog = ComponentDialog(this)
    dialog.setContentView(
        ComposeView(this).apply {
            setContent {
                LoadWorkspaceDialog(onDismiss = { dialog.dismiss(); onDismiss?.invoke() }, onLoad = {})
            }
        }
    )
    dialog.show()
    return dialog
}