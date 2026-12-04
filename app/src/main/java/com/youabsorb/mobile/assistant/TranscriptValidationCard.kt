package com.youabsorb.mobile.assistant

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.youabsorb.mobile.domain.transcript.TranscriptDocument
import com.youabsorb.mobile.domain.transcript.TranscriptFetchResult
import com.youabsorb.mobile.domain.transcript.TranscriptParseResult
import kotlinx.coroutines.launch

/** Developer-only validation workflow. Local VTT/SRT import is NOT automatic YouTube acquisition. */
@Composable
fun TranscriptValidationCard(onOpen: (TranscriptDocument) -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { LocalTranscriptStore(context) }
    val scope = rememberCoroutineScope()
    val provider = remember(store) { LocalTranscriptProvider(store) }
    var opening by remember { mutableStateOf(false) }
    var videoId by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("No transcript imported") }
    var preview by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val raw = context.contentResolver.openInputStream(uri)?.use { LocalTranscriptStore.readBounded(it) }
                ?: throw IllegalArgumentException("Unable to read file")
            when (val outcome = store.save(videoId.trim(), raw)) {
                is TranscriptParseResult.Success -> {
                    message = "Imported ${outcome.document.segments.size} subtitle segments for ${outcome.document.videoId}"
                    preview = outcome.document.segments.take(4).joinToString("\n") { "${it.startMs / 1000}s — ${it.text}" }
                }
                is TranscriptParseResult.Failure -> { message = "Import rejected: ${outcome.error}"; preview = "" }
            }
        } catch (e: Exception) { message = "Unable to import: ${e.message ?: "unknown error"}"; preview = "" }
    }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("Transcript validation (local files)", style = MaterialTheme.typography.titleSmall)
        Text("To test transcript parsing, use a caption file you have permission to access. Use an English caption file and verify that it belongs to the video ID you enter.",
            style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(value = videoId, onValueChange = { videoId = it.take(11) },
            label = { Text("Video ID for test association") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { picker.launch(arrayOf("*/*")) }, enabled = Regex("^[A-Za-z0-9_-]{11}$").matches(videoId.trim())) {
                Text("Import VTT / SRT")
            }
            TextButton(onClick = { store.clear(); message = "Local transcript cache cleared"; preview = "" }) { Text("Clear cache") }
        }
        TextButton(
            enabled = !opening && Regex("^[A-Za-z0-9_-]{11}$").matches(videoId.trim()),
            onClick = {
                val requestedId = videoId.trim()
                opening = true
                scope.launch {
                    try {
                        when (val result = provider.fetch(requestedId)) {
                            is TranscriptFetchResult.Available -> onOpen(result.document)
                            is TranscriptFetchResult.Unavailable -> message = result.reason
                            is TranscriptFetchResult.PermissionRequired -> message = result.reason
                        }
                    } finally {
                        opening = false
                    }
                }
            }
        ) { Text("Open cached transcript") }
        Text(message, style = MaterialTheme.typography.bodySmall)
        if (preview.isNotEmpty()) Text(preview, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()))
    }
}
