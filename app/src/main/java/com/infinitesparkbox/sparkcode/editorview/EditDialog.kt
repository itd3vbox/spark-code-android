package com.infinitesparkbox.sparkcode.editorview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R

@Composable
fun EditDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onSelectAll: () -> Unit,
    modifier: Modifier = Modifier
) {

    if (!visible) return

    val icons = listOf(
        "\uf0c5",
        "\uf0c4",
        "\uf0ea",
        "\uf039"
    )

    val actions = listOf(
        onCopy,
        onCut,
        onPaste,
        onSelectAll
    )

    Box(
        modifier = modifier
            .clickable { onDismiss() },
        contentAlignment = Alignment.TopEnd
    ) {

        Surface(
            modifier = Modifier.shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(10.dp)
            ),
            shape = RoundedCornerShape(10.dp),
            color = colorResource(id = R.color.color_4)
        ) {

            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                icons.forEachIndexed { index, icon ->

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                actions[index].invoke()
                                onDismiss()
                            },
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