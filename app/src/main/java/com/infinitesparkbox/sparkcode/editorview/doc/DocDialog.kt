package com.infinitesparkbox.sparkcode.editorview.doc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
fun DocDialog(
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    var inputText by remember { mutableStateOf("") }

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

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        MinimalTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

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

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        val count = 10
                        repeat(count) { index ->
                            FunctionBlock(
                                signature = "public function store${index}(Request \$request): JsonResponse",
                                description = "A function to add item in database and get JSON response",
                                isLast = index == count - 1,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MinimalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Search...",
    modifier: Modifier = Modifier,
    textColor: Color = colorResource(id = R.color.color_16),
    backgroundColor: Color = colorResource(id = R.color.color_4),
    cursorColor: Color = colorResource(id = R.color.color_16),
    singleLine: Boolean = true
) {

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        textStyle = TextStyle(
            color = textColor,
            fontSize = 16.sp
        ),
        cursorBrush = SolidColor(cursorColor),
        modifier = modifier
            .height(40.dp)
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) { innerTextField ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = textColor.copy(alpha = 0.5f),
                    fontSize = 16.sp
                )
            }
            innerTextField()
        }
    }
}

@Composable
fun FunctionBlock(
    signature: String,
    description: String,
    isLast: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = colorResource(id = R.color.color_4),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
            .clickable { /* optional click */ }
    ) {

        Text(
            text = signature,
            color = colorResource(id = R.color.color_16),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = colorResource(id = R.color.color_1),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                )
                .padding(10.dp)
        ) {
            Text(
                text = description,
                color = colorResource(id = R.color.color_16),
                fontSize = 12.sp
            )
        }

        if (!isLast) {
            Spacer(modifier = Modifier.height(8.dp))
            Divider(
                color = colorResource(id = R.color.color_16),
                thickness = 1.dp
            )
        }
    }
}