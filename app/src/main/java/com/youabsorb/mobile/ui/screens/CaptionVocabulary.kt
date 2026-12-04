package com.youabsorb.mobile.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.youabsorb.mobile.model.CaptionOccurrence
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.ScreenNote
import com.youabsorb.mobile.ui.components.SoftCard
import com.youabsorb.mobile.ui.theme.Brand

internal data class CaptionVocabularySelection(val term: String, val sentence: String)

private val captionWord = Regex("""[\p{L}\p{M}]+(?:['’\p{Pd}][\p{L}\p{M}]+)*""")

@Composable
internal fun CapturedCaptionWords(
    caption: String?,
    onWordSelected: (CaptionVocabularySelection) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text("Player captions", style = MaterialTheme.typography.titleSmall)
        if (caption == null) {
            ScreenNote("Displayed captions unavailable. You can still explore the full transcript below when available.")
        } else {
            Text(buildAnnotatedString {
                var offset = 0
                for (word in captionWord.findAll(caption)) {
                    append(caption.substring(offset, word.range.first))
                    withLink(LinkAnnotation.Clickable(
                        tag = "word-${word.range.first}",
                        styles = TextLinkStyles(style = SpanStyle(color = Brand))
                    ) { onWordSelected(CaptionVocabularySelection(word.value, caption)) }) {
                        append(word.value)
                    }
                    offset = word.range.last + 1
                }
                append(caption.substring(offset))
            }, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun CaptionVocabularyCard(
    vm: YouAbsorbViewModel,
    selection: CaptionVocabularySelection,
    videoId: String,
    onDismiss: () -> Unit
) {
    val known = vm.words.firstOrNull { it.term.equals(selection.term, ignoreCase = true) }
    val occurrence = CaptionOccurrence(videoId, selection.sentence)
    val saved = known?.saved == true && occurrence in known.captionOccurrences
    SoftCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(selection.term, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            PronounceWord(selection.term)
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close word details") }
        }
        Column(Modifier.heightIn(max = 105.dp).verticalScroll(rememberScrollState())) {
            val definition = known?.meaning?.takeIf(String::isNotBlank)
            Text(definition ?: "Definition unavailable", style = MaterialTheme.typography.bodyMedium)
            Text("In this caption", style = MaterialTheme.typography.labelMedium)
            Text(selection.sentence, style = MaterialTheme.typography.bodySmall)
        }
        TextButton(
            enabled = !saved,
            onClick = { vm.saveTranscriptWord(selection.term, selection.sentence, videoId) }
        ) { Text(if (saved) "Saved to Vocabulary" else "Save to Vocabulary") }
    }
}

@Composable
private fun PronounceWord(term: String) {
    val context = LocalContext.current.applicationContext
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ready by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        var active = true
        val speech = TextToSpeech(context) { status ->
            if (active && status == TextToSpeech.SUCCESS) {
                val voice = engine?.voices?.firstOrNull {
                    it.locale.language == "en" && !it.isNetworkConnectionRequired
                }
                ready = voice != null && engine?.setVoice(voice) == TextToSpeech.SUCCESS
            }
        }
        engine = speech
        onDispose {
            active = false
            speech.shutdown()
        }
    }
    TextButton(
        enabled = ready,
        onClick = { engine?.speak(term, TextToSpeech.QUEUE_FLUSH, null, "caption-word") }
    ) { Text(if (ready) "Pronounce" else "Audio unavailable") }
}
