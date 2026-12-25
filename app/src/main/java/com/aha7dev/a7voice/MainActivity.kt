package com.aha7dev.a7voice

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.aha7dev.a7voice.overlay.FloatingOverlayService
import com.aha7dev.a7voice.root.RootChecker
import com.aha7dev.a7voice.state.VoiceLabState
import com.aha7dev.a7voice.ui.screens.MainAppScaffold
import com.aha7dev.a7voice.ui.theme.VoiceLabTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VoiceLabTheme {
                var checking by remember { mutableStateOf(true) }
                var rootOk by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val granted = withContext(Dispatchers.IO) { RootChecker.hasRootAccess() }
                    rootOk = granted
                    VoiceLabState.rootGranted = granted
                    checking = false
                }

                if (!checking && !rootOk) {
                    AlertDialog(
                        onDismissRequest = { finishAffinity() },
                        title = { Text("Root Permission Required") },
                        text = { Text("Voice Lab requires Superuser (su) root access to open.") },
                        confirmButton = {
                            TextButton(onClick = {
                                finishAffinity()
                                Process.killProcess(Process.myPid())
                            }) { Text("Exit") }
                        }
                    )
                } else if (rootOk) {
                    MainAppScaffold(
                        onLaunchOverlay = {
                            if (!Settings.canDrawOverlays(this)) {
                                startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:$packageName")
                                    )
                                )
                            } else {
                                startService(Intent(this, FloatingOverlayService::class.java))
                            }
                        },
                        onStopAndKill = {
                            stopService(Intent(this, FloatingOverlayService::class.java))
                            finishAffinity()
                            Process.killProcess(Process.myPid())
                        }
                    )
                }
            }
        }
    }
}
