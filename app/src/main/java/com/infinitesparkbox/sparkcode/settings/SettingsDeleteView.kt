package com.infinitesparkbox.sparkcode.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infinitesparkbox.sparkcode.R

object SettingsDeleteView {

    @Composable
    fun SettingDelete(
        onDeleteConfirm: () -> Unit,
        onCancel: () -> Unit
    ) {
        var showDialog by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.height(40.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8B0000),
                        contentColor = colorResource(id = R.color.color_2)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text(text = "Delete All Data", fontSize = 16.sp)
                }
            }

            if (showDialog) {
                Spacer(modifier = Modifier.height(15.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF8B0000)) // même couleur que le bouton Delete
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Erase all folders and files and keep empty root folder...",
                        fontSize = 14.sp,
                        color = colorResource(id = R.color.color_2),
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                onDeleteConfirm()
                                showDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = colorResource(id = R.color.color_2)
                            )
                        ) {
                            Text("Yes")
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Button(
                            onClick = {
                                onCancel()
                                showDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = colorResource(id = R.color.color_2)
                            )
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }
    }
}