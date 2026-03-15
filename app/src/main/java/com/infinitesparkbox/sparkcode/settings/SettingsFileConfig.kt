package com.infinitesparkbox.sparkcode.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R

object SettingsFileConfig {

    @Composable
    fun FileConfig(
        files: List<String>
    ) {
        var showList by remember { mutableStateOf(false) }
        var showAddForm by remember { mutableStateOf(false) }
        var fileList by remember { mutableStateOf(files) }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .padding(10.dp)
                    .fillMaxWidth()
                    .wrapContentHeight(), // hauteur juste nécessaire
                color = colorResource(id = R.color.color_4),
                shape = RoundedCornerShape(10.dp),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "File Config",
                            color = colorResource(id = R.color.color_16),
                            fontSize = 16.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showAddForm = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorResource(id = R.color.color_4)
                                ),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text(
                                    text = "\u002B",
                                    fontFamily = FontAwesome,
                                    color = colorResource(id = R.color.color_16),
                                    fontSize = 15.sp
                                )
                            }

                            Button(
                                onClick = { showList = !showList },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorResource(id = R.color.color_4)
                                ),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text(
                                    text = "\uf0d7",
                                    fontFamily = FontAwesome,
                                    color = colorResource(id = R.color.color_16),
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (showList) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            fileList.forEach { file ->
                                Text(
                                    text = file,
                                    color = colorResource(id = R.color.color_16),
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }

                    if (showAddForm) {
                        FileConfigAddFormView(
                            onDismiss = { showAddForm = false },
                            onAdd = { language, config ->
                                fileList = fileList + "$language $config"
                                showAddForm = false
                            }
                        )
                    }
                }
            }
        }
    }
}