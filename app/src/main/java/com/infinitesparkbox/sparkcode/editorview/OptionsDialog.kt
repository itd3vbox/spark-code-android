package com.infinitesparkbox.sparkcode.editorview

import androidx.compose.foundation.BorderStroke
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
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import android.content.Intent
import androidx.compose.ui.platform.LocalContext

@Composable
fun OptionsDialog(
    onDismiss: () -> Unit,
    onFileExplorerClick: () -> Unit,
    onCleanClick: () -> Unit,
    onSaveClick: () -> Unit,
    onPushClick: () -> Unit,
    onLoadWorkspaceClick: () -> Unit,
    onDocClick: () -> Unit,
    onTerminalClick: () -> Unit,
    onAIClick: () -> Unit,
) {

    val context = LocalContext.current

    val buttonSize = 40.dp
    val buttonSpacing = 10.dp
    val unicodeIcons = listOf(
        "\uf15b", // btnFileExplorer
        "\uf850", // btnClean
        "\uf0c7", // btnSave
        "\uf0ee", // btnPush
        "\uf0ed", // btnLoadWorkspace
        "\uf02d", // btnDoc
        "\uf120", // btnTerminal
        "\uf544"  // btnAI
    )

    val actions = listOf(
        onFileExplorerClick,
        onCleanClick,
        onSaveClick,
        onPushClick,
        onLoadWorkspaceClick,
        onDocClick,
        onTerminalClick,
        onAIClick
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
                modifier = Modifier.padding(top = 10.dp, end = 10.dp),
                shape = RoundedCornerShape(10.dp),
                color = colorResource(id = R.color.color_4),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(buttonSpacing)
                ) {


                    Row(horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {


                        Button(
                            onClick = {

                                val intent = Intent(
                                    context,
                                    com.infinitesparkbox.sparkcode.MainActivity::class.java
                                )

                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                                context.startActivity(intent)

                                onDismiss()
                            },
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
                                Image(
                                    painter = painterResource(id = R.drawable.logo),
                                    contentDescription = "Home",
                                    modifier = Modifier.size(22.dp * 1.5f)
                                )
                            }
                        }


                        for (i in 0..1) {
                            Button(
                                onClick = {
                                    actions[i].invoke()
                                    onDismiss()
                                },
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
                        }
                    }

                    val remainingIcons = unicodeIcons.drop(2)
                    val remainingActions = actions.drop(2)
                    val rows = remainingIcons.chunked(3)

                    for ((rowIndex, row) in rows.withIndex()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
                            for ((colIndex, icon) in row.withIndex()) {

                                val actionIndex = rowIndex * 3 + colIndex

                                Button(
                                    onClick = {
                                        remainingActions.getOrNull(actionIndex)?.invoke()
                                        onDismiss()
                                    },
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
                                            text = icon,
                                            fontFamily = FontAwesome,
                                            fontSize = 20.sp,
                                            color = colorResource(id = R.color.color_16)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}