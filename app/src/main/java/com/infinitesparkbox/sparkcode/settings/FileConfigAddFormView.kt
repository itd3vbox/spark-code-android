package com.infinitesparkbox.sparkcode.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R

@Composable
fun FileConfigAddFormView(
    onDismiss: () -> Unit,
    onAdd: (language: String, config: String) -> Unit
) {
    var language by remember { mutableStateOf("") }
    var configText by remember { mutableStateOf("") }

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
                        text = "File Config Add",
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

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Language / Extension",
                        fontSize = 14.sp,
                        color = colorResource(id = R.color.color_16)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    BasicTextField(
                        value = language,
                        onValueChange = { language = it },
                        textStyle = TextStyle(
                            color = colorResource(id = R.color.color_16),
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(colorResource(id = R.color.color_16)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(Color.Transparent, RoundedCornerShape(6.dp))
                            .border(
                                width = 1.dp,
                                color = colorResource(id = R.color.color_16),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Configuration JSON",
                        fontSize = 14.sp,
                        color = colorResource(id = R.color.color_16)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val scrollState = rememberScrollState()

                    BasicTextField(
                        value = configText,
                        onValueChange = { configText = it },
                        textStyle = TextStyle(
                            color = colorResource(id = R.color.color_16),
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(colorResource(id = R.color.color_16)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .border(1.dp, colorResource(id = R.color.color_16), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                            .verticalScroll(scrollState),
                        maxLines = Int.MAX_VALUE,
                        decorationBox = { innerTextField ->
                            if (configText.isEmpty()) {
                                Text(
                                    text = "{\n  \"key\": \"value\"\n}",
                                    color = colorResource(id = R.color.color_16).copy(alpha = 0.4f),
                                    fontSize = 14.sp
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { onAdd(language, configText) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.color_4),
                            contentColor = colorResource(id = R.color.color_16)
                        ),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, colorResource(id = R.color.color_16))
                    ) {
                        Text(text = "ADD", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}