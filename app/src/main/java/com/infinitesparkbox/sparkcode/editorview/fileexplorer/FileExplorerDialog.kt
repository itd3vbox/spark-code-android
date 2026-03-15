package com.infinitesparkbox.sparkcode.editorview.fileexplorer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.infinitesparkbox.sparkcode.FontAwesome
import com.infinitesparkbox.sparkcode.R
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.infinitesparkbox.sparkcode.editorview.FileEditDialog
import com.infinitesparkbox.sparkcode.editorview.doc.MinimalTextField

sealed class FileNode {
    data class File(val name: String) : FileNode()
    data class Folder(
        val name: String,
        val children: List<FileNode>,
        val isBase: Boolean = false
    ) : FileNode()
}

@Composable
fun DoubleTapItem(
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures(
                onTap = { onClick() },
                onDoubleTap = { onDoubleClick() }
            )
        }
    ) {
        content()
    }
}
@Composable
fun FileGroup(
    node: FileNode,
    level: Int = 0,
    selectedNode: FileNode?,
    onNodeSelected: (FileNode) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    val isSelected = node == selectedNode
    val textColor = if (isSelected) Color(0xFFFFD700) else colorResource(R.color.color_16) // gold si sélection

    when (node) {
        is FileNode.File -> {
            DoubleTapItem(
                onClick = { onNodeSelected(node) },
                onDoubleClick = { showEditDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp * (level + 1), top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\uf15b", fontFamily = FontAwesome, fontSize = 16.sp, color = textColor)
                    Spacer(Modifier.width(8.dp))
                    Text(node.name, fontSize = 14.sp, color = textColor)
                }
            }

            if (showEditDialog) {
                FileEditDialog(
                    onDismiss = { showEditDialog = false },
                    onDelete = { println("Deleted file: ${node.name}") }
                )
            }
        }

        is FileNode.Folder -> {
            DoubleTapItem(
                onClick = {
                    expanded = !expanded
                    onNodeSelected(node)
                },
                onDoubleClick = { showEditDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp * level, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (node.isBase) {
                        Text("-", fontSize = 14.sp, color = textColor)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text("\uf07b", fontFamily = FontAwesome, fontSize = 16.sp, color = textColor)
                    Spacer(Modifier.width(8.dp))
                    Text(node.name, fontSize = 14.sp, color = textColor)
                }
            }

            if (expanded) {
                Column {
                    node.children.forEach { child ->
                        FileGroup(
                            node = child,
                            level = level + 1,
                            selectedNode = selectedNode,
                            onNodeSelected = onNodeSelected
                        )
                    }
                }
            }

            if (showEditDialog) {
                FileEditDialog(
                    onDismiss = { showEditDialog = false },
                    onDelete = { println("Deleted folder: ${node.name}") }
                )
            }
        }
    }
}

enum class AddOption {
    CREATE_FILE,
    CREATE_FOLDER,
    ADD_TO_WORKSPACE
}

@Composable
fun FileExplorerDialog(onDismiss: () -> Unit) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    var showAddBlock by remember { mutableStateOf(false) }
    var activeAddOption by remember { mutableStateOf<AddOption?>(null) }
    var inputText by remember { mutableStateOf("") }

    var createFileName by remember { mutableStateOf("") }
    var createFolderName by remember { mutableStateOf("") }

    var selectedNode by remember { mutableStateOf<FileNode?>(null) }

    val files = listOf(
        FileNode.Folder(
            name = "src",
            isBase = true,
            children = listOf(
                FileNode.File("MainActivity.kt"),
                FileNode.File("Utils.kt"),
                FileNode.Folder(
                    name = "components",
                    children = listOf(
                        FileNode.File("Button.kt"),
                        FileNode.Folder(
                            name = "nested",
                            children = listOf(
                                FileNode.File("NestedFile.kt"),
                                FileNode.Folder(
                                    name = "deep",
                                    children = listOf(
                                        FileNode.File("DeepFile.kt")
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        FileNode.Folder(
            name = "res",
            isBase = true,
            children = listOf(
                FileNode.File("layout.xml"),
                FileNode.File("strings.xml")
            )
        ),
        FileNode.File("README.md")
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
            modifier = Modifier.fillMaxSize(),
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
                        Text(
                            text = "File Explorer",
                            color = colorResource(id = R.color.color_16),
                            fontSize = 16.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Button(
                                onClick = { showAddBlock = true },
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.color_4)),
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
                                onClick = { onDismiss() },
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.color_4)),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text(
                                    text = "\u0058",
                                    fontFamily = FontAwesome,
                                    color = colorResource(id = R.color.color_16),
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (showAddBlock) {

                        when (activeAddOption) {

                            null -> {
                                AddOptions(
                                    onCreateFile = { activeAddOption = AddOption.CREATE_FILE },
                                    onCreateFolder = { activeAddOption = AddOption.CREATE_FOLDER },
                                    onAddToWorkspace = { activeAddOption = AddOption.ADD_TO_WORKSPACE },
                                    onClose = { showAddBlock = false }
                                )
                            }

                            AddOption.CREATE_FILE -> {
                                CreateFile(
                                    fileName = createFileName,
                                    onValueChange = { createFileName = it },
                                    onCreate = {
                                        println("Created file: $createFileName")
                                        createFileName = ""
                                        activeAddOption = null
                                    },
                                    onClose = { activeAddOption = null }
                                )
                            }

                            AddOption.CREATE_FOLDER -> {
                                CreateFolder(
                                    folderName = createFolderName,
                                    onValueChange = { createFolderName = it },
                                    onCreate = {
                                        println("Created folder: $createFolderName")
                                        createFolderName = ""
                                        activeAddOption = null
                                    },
                                    onClose = { activeAddOption = null }
                                )
                            }

                            AddOption.ADD_TO_WORKSPACE -> {
                                AddToWorkspace(
                                    inputText = inputText,
                                    onValueChange = { inputText = it },
                                    onClose = { activeAddOption = null }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(files) { node ->
                            FileGroup(
                                node = node,
                                selectedNode = selectedNode,
                                onNodeSelected = { selectedNode = it }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CreateFile(
    fileName: String,
    onValueChange: (String) -> Unit,
    onCreate: () -> Unit,
    onClose: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.color_4))
            .padding(10.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onClose,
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

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Create File",
            fontSize = 14.sp,
            color = colorResource(R.color.color_16)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            MinimalTextField(
                value = fileName,
                onValueChange = onValueChange,
                placeholder = "file name...",
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = onCreate,
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.color_4)),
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
        }
    }
}

@Composable
fun CreateFolder(
    folderName: String,
    onValueChange: (String) -> Unit,
    onCreate: () -> Unit,
    onClose: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.color_4))
            .padding(10.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onClose,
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

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Create Folder",
            fontSize = 14.sp,
            color = colorResource(R.color.color_16)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            MinimalTextField(
                value = folderName,
                onValueChange = onValueChange,
                placeholder = "folder name...",
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = onCreate,
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.color_4)),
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
        }
    }
}

@Composable
fun AddToWorkspace(
    inputText: String,
    onValueChange: (String) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.color_4))
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "\uf002",
                fontFamily = FontAwesome,
                fontSize = 16.sp,
                color = colorResource(R.color.color_16)
            )

            Spacer(modifier = Modifier.width(8.dp))

            MinimalTextField(
                value = inputText,
                onValueChange = onValueChange,
                placeholder = "Search file...",
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(5.dp))

            Button(
                onClick = onClose,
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
                .fillMaxWidth()
                .height(200.dp)
                .verticalScroll(rememberScrollState())
        ) {
            val files = List(10) { index -> "File_$index.kt" }

            files.forEach { file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { println("Clicked $file") }
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = file,
                        fontSize = 14.sp,
                        color = colorResource(R.color.color_16)
                    )
                }
                Divider(color = colorResource(R.color.color_16), thickness = 1.dp)
            }
        }
    }
}

@Composable
fun AddOptions(
    onCreateFile: () -> Unit,
    onCreateFolder: () -> Unit,
    onAddToWorkspace: () -> Unit,
    onClose: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.color_4))
            .padding(10.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {

            Button(
                onClick = onClose,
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

        Text(
            text = "Create file",
            fontSize = 14.sp,
            color = colorResource(R.color.color_16),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCreateFile() }
                .padding(vertical = 6.dp)
        )

        Divider(color = colorResource(R.color.color_16), thickness = 1.dp)

        Text(
            text = "Create folder",
            fontSize = 14.sp,
            color = colorResource(R.color.color_16),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCreateFolder() }
                .padding(vertical = 6.dp)
        )

        Divider(color = colorResource(R.color.color_16), thickness = 1.dp)

        Text(
            text = "Add to workspace",
            fontSize = 14.sp,
            color = colorResource(R.color.color_16),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAddToWorkspace() }
                .padding(vertical = 6.dp)
        )
    }
}
