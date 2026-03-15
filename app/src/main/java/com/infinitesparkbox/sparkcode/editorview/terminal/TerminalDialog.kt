package com.infinitesparkbox.sparkcode.editorview.terminal

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R

@Composable
fun TerminalDialog(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomStart
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                color = colorResource(id = R.color.color_4),
                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
                tonalElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(8.dp)) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\uf120",
                            fontFamily = FontAwesome,
                            color = colorResource(id = R.color.color_16),
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Terminal",
                            color = colorResource(id = R.color.color_16),
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f).padding(start = 8.dp)
                        )
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.color_4)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Text(
                                text = "\uf00d",
                                fontFamily = FontAwesome,
                                color = colorResource(id = R.color.color_16),
                                fontSize = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .width(300.dp)
                            .height(300.dp)
                    ) {
                        AndroidView(
                            factory = { context ->
                                TerminalView(context).apply {
                                    onCMDLineEnter = { line ->
                                        Log.d("TerminalDialog", "CMD: $line")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}