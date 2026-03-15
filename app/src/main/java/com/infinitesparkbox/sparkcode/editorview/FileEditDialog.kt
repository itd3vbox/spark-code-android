package com.infinitesparkbox.sparkcode.editorview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.infinitesparkbox.sparkcode.R


@Composable
fun FileEditDialog(
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val actions = listOf(
        "Delete" to onDelete
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onDismiss() },
            contentAlignment = Alignment.TopEnd
        ) {
            Surface(
                modifier = Modifier
                    .padding(top = 10.dp, end = 10.dp)
                    .width(120.dp),
                shape = RoundedCornerShape(10.dp),
                color = colorResource(id = R.color.color_4),
                tonalElevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    actions.forEachIndexed { index, pair ->
                        val (text, action) = pair
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clickable {
                                    action()
                                    onDismiss()
                                },
                            color = colorResource(id = R.color.color_4),
                            tonalElevation = 0.dp
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = text,
                                    fontSize = 16.sp,
                                    color = colorResource(id = R.color.color_16)
                                )
                            }
                        }

                        if (index != actions.lastIndex) {
                            Divider(
                                color = colorResource(id = R.color.color_16),
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }
        }
    }
}