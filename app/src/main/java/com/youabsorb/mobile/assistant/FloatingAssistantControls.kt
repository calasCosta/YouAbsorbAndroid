package com.youabsorb.mobile.assistant

import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.os.Process
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.youabsorb.mobile.R

@Suppress("DEPRECATION")
internal fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(AppOpsManager::class.java)
    return appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName) ==
        AppOpsManager.MODE_ALLOWED
}

@Composable
internal fun FloatingAssistantControls() {
    val context = LocalContext.current
    val appLabel = context.getString(R.string.youabsorb_app_label)
    var assistantReady by remember { mutableStateOf(hasAssistantRole(context)) }
    var message by remember { mutableStateOf<String?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        assistantReady = hasAssistantRole(context)
    }
    val assistantSettings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        assistantReady = hasAssistantRole(context)
    }
    fun startFloatingLogo() {
        if (!Settings.canDrawOverlays(context)) {
            message = "Allow YouAbsorb to display over other apps to start the floating logo."
            return
        }
        if (!hasUsageAccess(context)) {
            message = "Allow usage access so YouAbsorb can tell when YouTube opens."
            return
        }
        message = try {
            FloatingAssistantService.setEnabled(context, true)
            context.startForegroundService(Intent(context, FloatingAssistantService::class.java))
            "Floating button enabled."
        } catch (_: IllegalStateException) {
            "Could not start the floating assistant. Try again from this screen."
        } catch (_: SecurityException) {
            "Android blocked the floating assistant. Check YouAbsorb’s overlay permission."
        }
    }
    val overlaySettings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        startFloatingLogo()
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Floating assistant", style = MaterialTheme.typography.titleSmall)
        Text(
            "Show the button over YouTube. Usage access checks which app is open. App-switch history is kept on your device by Android and is not saved by YouAbsorb.",
            style = MaterialTheme.typography.bodySmall
        )
        if (!assistantReady) {
            Text(
                "Selecting $appLabel as the default assistant can provide extra context to the panel. The floating button itself opens without this role.",
                style = MaterialTheme.typography.bodySmall
            )
            TextButton(onClick = {
                try {
                    openAssistantSettings { assistantSettings.launch(it) }
                } catch (_: ActivityNotFoundException) {
                    message = "Open Android Settings and search for Digital assistant app."
                }
            }) { Text("Open default apps") }
        } else {
            Text(
                "Open YouTube, including fullscreen playback, then tap the floating button. The panel may cover the video.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                message = null
                try {
                    when {
                        !Settings.canDrawOverlays(context) -> overlaySettings.launch(Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.fromParts("package", context.packageName, null)
                        ))
                        !hasUsageAccess(context) -> overlaySettings.launch(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        else -> startFloatingLogo()
                    }
                } catch (_: ActivityNotFoundException) {
                    message = "Open Android Settings and grant overlay and usage access to YouAbsorb."
                }
            }) { Text("Enable floating button") }
            TextButton(onClick = {
                FloatingAssistantService.setEnabled(context, false)
                context.stopService(Intent(context, FloatingAssistantService::class.java))
                message = null
            }) { Text("Stop") }
        }
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
