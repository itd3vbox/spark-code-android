package com.infinitesparkbox.sparkcode.settings

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R
import androidx.compose.ui.tooling.preview.Preview
import com.infinitesparkbox.sparkcode.settings.SettingsDeleteView.SettingDelete
import com.infinitesparkbox.sparkcode.settings.SettingsStorageView.StorageBox

@Composable
fun SettingScreen(context: Context) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colorResource(id = R.color.color_4)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorResource(id = R.color.color_4))
                    .border(
                        width = 2.dp,
                        color = colorResource(id = R.color.color_16),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Text(
                        text = "\uf013",
                        fontFamily = FontAwesome,
                        fontSize = 30.sp,
                        color = colorResource(id = R.color.color_16)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Settings",
                        fontSize = 30.sp,
                        color = colorResource(id = R.color.color_16)
                    )
                }
            }

            StorageBox(context = context)

            val sampleFiles = listOf("javascript .js", "kotlin .kt", "python .py")
            SettingsFileConfig.FileConfig(files = sampleFiles)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                SettingDelete(
                    onDeleteConfirm = {

                    },
                    onCancel = {

                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingScreenPreview() {
    SettingScreen(context = LocalContext.current)
}