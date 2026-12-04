package com.youabsorb.mobile.assistant

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

/** One-time, explicit consent-first assistant-role setup; never silently changes defaults. */
@Composable
fun AssistantOnboardingPrompt() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("assistant_setup_intro", Context.MODE_PRIVATE) }
    var showIntro by remember { mutableStateOf(!prefs.getBoolean("seen_052", false) && !hasAssistantRole(context)) }
    var roleIsHeld by remember { mutableStateOf(hasAssistantRole(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        roleIsHeld = hasAssistantRole(context)
        if (roleIsHeld) {
            prefs.edit().putBoolean("seen_052", true).apply()
            showIntro = false
        }
    }

    if (!showIntro || roleIsHeld) return

    AlertDialog(
        onDismissRequest = {
            prefs.edit().putBoolean("seen_052", true).apply()
            showIntro = false
        },
        title = { Text("Try Android assistant diagnostics") },
        text = { Text(
            "Set YouAbsorb as your default assistant to check what Android shares when you invoke the assistant gesture in YouTube."
        ) },
        confirmButton = {
            TextButton(onClick = {
                openAssistantSettings { launcher.launch(it) }
            }) { Text("Open default apps") }
        },
        dismissButton = {
            TextButton(onClick = {
                prefs.edit().putBoolean("seen_052", true).apply()
                showIntro = false
            }) { Text("Got it") }
        }
    )
}
