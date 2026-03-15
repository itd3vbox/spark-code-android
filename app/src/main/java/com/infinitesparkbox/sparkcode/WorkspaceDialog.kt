package com.infinitesparkbox.sparkcode

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun WorkspaceDialog(
    workspaceItems: List<String> = listOf("Workspace1", "Workspace2", "Workspace3"),
    onDismiss: () -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }
    var currentItems by remember { mutableStateOf(workspaceItems) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colorResource(id = R.color.color_4),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Workspaces",
                        color = colorResource(id = R.color.color_16),
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(30.dp)
                            .align(Alignment.CenterVertically)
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

                if (showAddForm) {
                    WorkspaceAddForm(
                        onAdd = { ssh, password ->
                            currentItems = currentItems + ssh
                            showAddForm = false
                        },
                        onCancel = { showAddForm = false }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        currentItems.forEachIndexed { index, item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { Log.d("WorkspaceDialog", "Clicked item: $item") }
                            ) {
                                Text(
                                    text = item,
                                    color = colorResource(id = R.color.color_16),
                                    fontSize = 15.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                )

                                if (index != currentItems.lastIndex) {
                                    Divider(
                                        color = colorResource(id = R.color.color_16),
                                        thickness = 1.dp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Button(
                                onClick = { showAddForm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text(
                                    text = "\u002b",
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
    }
}


@Preview(showBackground = true)
@Composable
fun WorkspaceDialogPreview() {
    WorkspaceDialog(
        workspaceItems = listOf("Workspace1", "Workspace2", "Workspace3", "Workspace4"),
        onDismiss = {}
    )
}