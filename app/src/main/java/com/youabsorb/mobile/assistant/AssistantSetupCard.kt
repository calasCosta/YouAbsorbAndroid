package com.youabsorb.mobile.assistant

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.voice.VoiceInteractionService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.youabsorb.mobile.domain.video.DetectionStatus
import java.text.DateFormat
import java.util.Date

internal fun hasAssistantRole(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= 29) {
        val role = context.getSystemService(RoleManager::class.java)
        if (role?.isRoleAvailable(RoleManager.ROLE_ASSISTANT) == true) {
            return role.isRoleHeld(RoleManager.ROLE_ASSISTANT)
        }
    }
    return VoiceInteractionService.isActiveService(
        context, ComponentName(context, YouAbsorbVoiceInteractionService::class.java)
    )
}

internal fun openAssistantSettings(launch: (Intent) -> Unit) {
    try {
        launch(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
    } catch (_: ActivityNotFoundException) {
        launch(Intent(Settings.ACTION_SETTINGS))
    }
}

@Composable
fun AssistantSetupCard() {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val store = remember(context) { AssistantDiagnosticsStore(context) }
    var held by remember { mutableStateOf(hasAssistantRole(context)) }
    var latest by remember { mutableStateOf(store.latest()) }
    var inspection by remember { mutableStateOf(store.lastInspection()) }
    var overlay by remember { mutableStateOf(store.overlayStatus()) }
    var lastInvocation by remember(store) { mutableLongStateOf(store.lastInvocation()) }
    var practiceBaseline by rememberSaveable { mutableStateOf<Long?>(null) }

    fun refreshDiagnostics() {
        latest = store.latest()
        inspection = store.lastInspection()
        overlay = store.overlayStatus()
        lastInvocation = store.lastInvocation()
    }

    fun refreshSetup() {
        held = hasAssistantRole(context)
        refreshDiagnostics()
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        refreshSetup()
    }
    DisposableEffect(lifecycle, store) {
        val changes = store.observeChanges { refreshDiagnostics() }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshSetup()
        }
        lifecycle.addObserver(observer)
        onDispose {
            changes.close()
            lifecycle.removeObserver(observer)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("Android assistant access", style = MaterialTheme.typography.titleSmall)
        Text(
            if (held) "YouAbsorb is your default assistant on this device."
            else "In Android's Default apps settings, open Digital assistant app and select YouAbsorb.",
            style = MaterialTheme.typography.bodySmall
        )
        Button(onClick = { openAssistantSettings { launcher.launch(it) } }) {
            Text(if (held) "Change default assistant" else "Open default apps settings")
        }
        Text("Assistant gesture", style = MaterialTheme.typography.titleSmall)
        Text(
            "With gesture navigation enabled, swipe diagonally up and inward from either bottom corner.",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            "On Pixel, enable Swipe to invoke assistant under Settings → System → Navigation mode → the gear next to Gesture navigation. On other devices, use the shortcut configured for your digital assistant.",
            style = MaterialTheme.typography.bodySmall
        )
        if (held) {
            OutlinedButton(onClick = { practiceBaseline = store.lastInvocation() }) {
                Text(if (practiceBaseline == null) "Practice gesture" else "Try again")
            }
            practiceBaseline?.let { baseline ->
                val practiceMessage = if (lastInvocation > baseline) {
                    "YouAbsorb received the assistant invocation. You can use the same shortcut while watching YouTube."
                } else {
                    "Try the corner swipe now. This screen will confirm when YouAbsorb receives the invocation."
                }
                Text(
                    practiceMessage,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
        Text("The assistant gesture checks what Android shares. Set YouAbsorb as your default assistant to let the floating button request video context.",
            style = MaterialTheme.typography.bodySmall)
        Text("Last overlay result: ${overlay.first}", style = MaterialTheme.typography.titleSmall)
        Text(overlay.second, style = MaterialTheme.typography.bodySmall)
        HorizontalDivider()
        Text("Most recent diagnostic", style = MaterialTheme.typography.titleSmall)
        Text(latest?.status?.name?.replace('_', ' ') ?: "No assistant invocation recorded yet",
            style = MaterialTheme.typography.bodyMedium)
        latest?.let { result ->
            Text(result.reason, style = MaterialTheme.typography.bodySmall)
            if (result.status == DetectionStatus.VIDEO_CONFIRMED) {
                Text("Detected video ID: ${result.videoId}", style = MaterialTheme.typography.bodySmall)
            }
            Text("Observed: ${DateFormat.getDateTimeInstance().format(Date(result.observedAtMillis))}",
                style = MaterialTheme.typography.labelSmall)
            Text("Source: ${result.evidence?.name ?: "none"}", style = MaterialTheme.typography.labelSmall)
        }
        inspection?.let { detail ->
            Text("Assist evidence (metadata only)", style = MaterialTheme.typography.titleSmall)
            Text("Foreground package known: ${detail.packageKnown}; YouTube: ${detail.packageIsYouTube}",
                style = MaterialTheme.typography.bodySmall)
            Text("AssistStructure: ${detail.assistStructurePresent}; AssistContent: ${detail.assistContentPresent}",
                style = MaterialTheme.typography.bodySmall)
            Text("Web URI present: ${detail.webUriPresent} (app provided: ${detail.appProvidedWebUri}). " +
                "Intent URI present: ${detail.intentUriPresent} (app provided: ${detail.appProvidedIntentUri}).",
                style = MaterialTheme.typography.bodySmall)
            Text("View nodes inspected: ${detail.viewNodesScanned}; URLs in view text (not authoritative): ${detail.videoUrlsSeenInViewText}",
                style = MaterialTheme.typography.bodySmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { refreshSetup() }) {
                Text("Refresh result")
            }
            TextButton(onClick = {
                practiceBaseline = null
                store.clear()
                refreshDiagnostics()
            }) { Text("Clear") }
        }
        Text(
            "To test video recognition, play a video in YouTube, use the assistant gesture, then return here. " +
                "Recognition requires an app-provided URL from the focused YouTube activity.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
