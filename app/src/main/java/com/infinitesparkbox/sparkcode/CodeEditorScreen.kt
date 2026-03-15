package com.infinitesparkbox.sparkcode

import androidx.activity.ComponentDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.infinitesparkbox.sparkcode.editorview.EditDialog
import com.infinitesparkbox.sparkcode.editorview.EditorView

class CodeEditorScreen {

    @Composable
    fun Screen(
        showEditDialog: Boolean,
        onCopy: () -> Unit,
        onCut: () -> Unit,
        onPaste: () -> Unit,
        onSelectAll: () -> Unit,
        onDialogCreated: ((ComponentDialog) -> Unit)? = null,
        onRequestEditDialog: () -> Unit,
        onDismissEditDialog: () -> Unit
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            AndroidView(
                factory = { context ->
                    val editor = EditorView(context).apply {
                        this.onDialogCreated = onDialogCreated
                        this.onRequestEditDialog = onRequestEditDialog
                        this.onDismissEditDialog = onDismissEditDialog
                    }
                    editor
                },
                modifier = Modifier.fillMaxSize()
            )

            EditDialog(
                visible = showEditDialog,
                onDismiss = onDismissEditDialog,
                onCopy = onCopy,
                onCut = onCut,
                onPaste = onPaste,
                onSelectAll = onSelectAll,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .zIndex(10f)
            )
        }
    }
}