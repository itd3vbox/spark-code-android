package com.infinitesparkbox.sparkcode.editorview.terminal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R

@Composable
fun TerminalOptionsDialog(
    onDismiss: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClear: () -> Unit
) {
    val buttonSize = 40.dp

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, end = 10.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Surface(
                modifier = Modifier
                    .wrapContentWidth()
                    .wrapContentHeight()
                    .defaultMinSize(minWidth = 120.dp),
                color = colorResource(id = R.color.color_4),
                shape = RoundedCornerShape(10.dp),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val unicodeIcons = listOf("\uf0d8", "\uf0d7") // prev, next
                    val actions = listOf(onPrev, onNext)

                    actions.forEachIndexed { i, action ->
                        Button(
                            onClick = { action() },
                            modifier = Modifier.size(buttonSize),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(id = R.color.color_4)
                            ),
                            border = BorderStroke(1.dp, colorResource(id = R.color.color_16)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unicodeIcons[i],
                                    fontFamily = FontAwesome,
                                    fontSize = 20.sp,
                                    color = colorResource(id = R.color.color_16)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Button(
                        onClick = { onClear() },
                        modifier = Modifier.height(buttonSize),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.color_4)
                        ),
                        border = BorderStroke(1.dp, colorResource(id = R.color.color_16)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Clear",
                            color = colorResource(id = R.color.color_16),
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.color_4)),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(buttonSize)
                    ) {
                        Text(
                            text = "\uf00d",
                            fontFamily = FontAwesome,
                            color = colorResource(id = R.color.color_16),
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}