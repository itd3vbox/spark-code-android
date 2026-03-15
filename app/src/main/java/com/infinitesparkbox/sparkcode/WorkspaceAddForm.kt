package com.infinitesparkbox.sparkcode

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WorkspaceAddForm(
    onAdd: (ssh: String, password: String) -> Unit,
    onCancel: () -> Unit
) {
    var ssh by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column {
        OutlinedTextField(
            value = ssh,
            onValueChange = { ssh = it },
            label = { Text("SSH") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                color = Color(0xFFFFD700), // Gold
                fontSize = 16.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                color = Color(0xFFFFD700),
                fontSize = 16.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onAdd(ssh, password) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(1.dp, colorResource(id = R.color.color_16))
            ) {
                Text(
                    text="Add",
                    color = colorResource(id = R.color.color_16)
                )
            }

            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(1.dp, colorResource(id = R.color.color_16))
            ) {
                Text(
                    text="Cancel",
                    color = colorResource(id = R.color.color_16),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WorkspaceAddFormPreview() {
    WorkspaceAddForm(
        onAdd = { ssh: String, password: String ->  },
        onCancel = {}
    )
}