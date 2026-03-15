package com.infinitesparkbox.sparkcode

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.infinitesparkbox.sparkcode.ui.theme.SparkCodeTheme
import android.util.Log
import androidx.activity.ComponentDialog
import androidx.activity.OnBackPressedCallback
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Properties
import java.net.InetAddress

class CodeEditorActivity : ComponentActivity() {

    var currentDialog: ComponentDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                currentDialog?.let { dialog ->
                    if (dialog.isShowing) {
                        dialog.dismiss()
                        currentDialog = null
                        return
                    }
                }

                val intent = Intent(this@CodeEditorActivity, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
        })

        setContent {
            SparkCodeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showEditDialog by remember { mutableStateOf(false) }

                    CodeEditorScreen().Screen(
                        showEditDialog = showEditDialog,
                        onDismissEditDialog = { showEditDialog = false },
                        onCopy = { Log.d("EDIT_DIALOG", "Copy") },
                        onCut = { Log.d("EDIT_DIALOG", "Cut") },
                        onPaste = { Log.d("EDIT_DIALOG", "Paste") },
                        onSelectAll = { Log.d("EDIT_DIALOG", "Select All") },

                        onDialogCreated = { dialog -> currentDialog = dialog },
                        onRequestEditDialog = { showEditDialog = true }
                    )
                }
            }
        }

        pingWSL()
        connectSSHAndListWSL()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_FULLSCREEN
                    )
        }
    }

    fun pingWSL() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val address = InetAddress.getByName("192.168.1.200")
                val reachable = address.isReachable(2000) // timeout 2s
                Log.d("PING_TEST", "Ping 192.168.1.200 reachable: $reachable")
            } catch (e: Exception) {
                Log.e("PING_TEST", "Error ping: ${e.message}")
            }
        }
    }

    fun connectSSHAndListWSL() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jsch = JSch()
                val session: Session = jsch.getSession("username", "0.0.0.0", 2222)
                session.setPassword("123456")

                val config = Properties()
                config["StrictHostKeyChecking"] = "no"
                session.setConfig(config)

                session.connect(10000)
                Log.d("SSH_TEST", "✅ Connected from smartphone !")

                val channel = session.openChannel("exec") as com.jcraft.jsch.ChannelExec
                channel.setCommand("ls")
                channel.inputStream = null
                val input = channel.inputStream
                channel.connect()

                val reader = input.bufferedReader()
                reader.forEachLine { line ->
                    Log.d("SSH_DIR", line)
                }

                channel.disconnect()
                session.disconnect()
            } catch (e: Exception) {
                Log.e("SSH_TEST", "❌ Error SSH/ls : ${e.message}")
            }
        }
    }

}