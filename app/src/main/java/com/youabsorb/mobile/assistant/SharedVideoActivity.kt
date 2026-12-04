package com.youabsorb.mobile.assistant

import android.content.Intent
import android.os.BadParcelableException
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youabsorb.mobile.YouAbsorbApplication
import com.youabsorb.mobile.domain.transcript.TranscriptCoordinator
import com.youabsorb.mobile.domain.video.YouTubeUrlParser
import com.youabsorb.mobile.model.AssistantTab
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.state.YouAbsorbViewModelFactory
import com.youabsorb.mobile.ui.screens.AssistantPanel
import com.youabsorb.mobile.ui.theme.YouAbsorbTheme

/** Android Sharesheet target. The shared payload is treated only as text. */
class SharedVideoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val videoId = sharedVideoId(intent)
        val transcripts = TranscriptCoordinator(LocalTranscriptProvider(LocalTranscriptStore(this)))
        val container = (application as YouAbsorbApplication).container
        setContent {
            YouAbsorbTheme {
                val modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
                if (videoId == null) {
                    Column(
                        modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Share one supported YouTube video link to open YouAbsorb.")
                        Button(onClick = ::finish) { Text("Close") }
                    }
                } else {
                    val vm: YouAbsorbViewModel = viewModel(
                        factory = YouAbsorbViewModelFactory(container::createViewModel)
                    )
                    LaunchedEffect(vm) { vm.assistantTab = AssistantTab.TRANSCRIPT }
                    AssistantPanel(
                        vm = vm,
                        modifier = modifier,
                        subtitle = "Shared video · $videoId",
                        onClose = ::finish,
                        transcript = rememberVideoTranscript(videoId, transcripts),
                        canCollapse = false
                    )
                }
            }
        }
    }

    private fun sharedVideoId(intent: Intent): String? {
        if (intent.action != Intent.ACTION_SEND || intent.type != "text/plain") return null
        val text = try {
            intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
        } catch (_: BadParcelableException) {
            return null
        } ?: return null
        return YouTubeUrlParser.parseSharedText(text)
    }
}
