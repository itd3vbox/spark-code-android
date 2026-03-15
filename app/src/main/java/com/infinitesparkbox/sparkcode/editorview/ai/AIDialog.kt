package com.infinitesparkbox.sparkcode.editorview.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

@Composable
fun AIDialog(
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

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
                .fillMaxSize(),
                //.clickable { onDismiss() },
            contentAlignment = Alignment.TopEnd
        ) {
            Surface(
                modifier = Modifier
                    .padding(10.dp)
                    .width(screenWidth - 20.dp)
                    .height(screenHeight - 20.dp),
                color = colorResource(id = R.color.color_4),
                shape = RoundedCornerShape(10.dp),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .border(
                                    width = 1.dp,
                                    color = colorResource(id = R.color.color_16),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "\uf544",
                                fontFamily = FontAwesome,
                                color = colorResource(id = R.color.color_16),
                                fontSize = 12.sp
                            )
                        }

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

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "\uf544",
                                fontFamily = FontAwesome,
                                color = colorResource(id = R.color.color_16),
                                fontSize = 50.sp
                            )

                            Spacer(modifier = Modifier.height(25.dp))

                            Text(
                                text = "AI will be available soon...",
                                color = colorResource(id = R.color.color_16),
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    var thirdRowText by remember { mutableStateOf("") }
                    val lineHeight = 20.dp
                    val maxHeight = screenHeight * 0.3f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = colorResource(id = R.color.color_16),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                            )
                            .background(Color.Transparent)
                            .padding(4.dp)
                    ) {
                        BasicTextField(
                            value = thirdRowText,
                            onValueChange = { thirdRowText = it },
                            textStyle = TextStyle(
                                color = colorResource(id = R.color.color_16),
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                                .heightIn(
                                    min = lineHeight,
                                    max = maxHeight
                                ),
                            cursorBrush = SolidColor(colorResource(id = R.color.color_16)),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.TopStart
                                ) {
                                    if (thirdRowText.isEmpty()) {
                                        Text(
                                            text = "...",
                                            color = colorResource(id = R.color.color_16).copy(alpha = 0.5f),
                                            fontSize = 14.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}