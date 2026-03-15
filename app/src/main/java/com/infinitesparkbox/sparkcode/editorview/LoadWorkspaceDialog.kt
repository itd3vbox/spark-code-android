package com.infinitesparkbox.sparkcode.editorview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun LoadWorkspaceDialog(
    onDismiss: () -> Unit,
    onLoad: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        val configuration = LocalConfiguration.current
        val screenWidth = configuration.screenWidthDp.dp

        Surface(
            modifier = Modifier
                .width(screenWidth - 20.dp)
                .padding(10.dp),
            color = colorResource(id = R.color.color_4),
            shape = RoundedCornerShape(10.dp),
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(10.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Load Workspace",
                        fontSize = 16.sp,
                        color = colorResource(id = R.color.color_16)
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
                            fontSize = 15.sp,
                            color = colorResource(id = R.color.color_16)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val lineHeight = 20.sp
                val maxHeight = 300.dp

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(maxHeight)
                        .border(
                            width = 1.dp,
                            color = colorResource(id = R.color.color_16),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .background(Color.Transparent)
                        .padding(4.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = TextStyle(
                            color = colorResource(id = R.color.color_16),
                            fontSize = 14.sp,
                            lineHeight = lineHeight
                        ),
                        cursorBrush = SolidColor(colorResource(id = R.color.color_16)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopStart
                            ) {
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = "/project/public/*\n/project/src/*\n/project/README.md",
                                        color = colorResource(id = R.color.color_16).copy(alpha = 0.5f),
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Button(
                        onClick = { onLoad(inputText) },
                        modifier = Modifier
                            .height(40.dp)
                            .padding(end = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.color_4),
                            contentColor = colorResource(id = R.color.color_16)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colorResource(id = R.color.color_16)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "Load",
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}