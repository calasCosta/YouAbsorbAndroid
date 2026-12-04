package com.youabsorb.mobile.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.youabsorb.mobile.domain.transcript.TranscriptCoordinator
import com.youabsorb.mobile.domain.transcript.TranscriptFetchResult
import com.youabsorb.mobile.domain.video.DetectionStatus
import com.youabsorb.mobile.domain.video.VideoRecognitionResult
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.BrandLogo
import com.youabsorb.mobile.ui.components.PrimaryButton
import com.youabsorb.mobile.ui.screens.AssistantPanel

@Composable
internal fun AssistantSessionPanel(
    vm: YouAbsorbViewModel,
    recognition: VideoRecognitionResult?,
    transcripts: TranscriptCoordinator,
    onClose: () -> Unit,
    onOpenApp: () -> Unit
) {
    val videoId = recognition?.takeIf { it.confirmed }?.videoId
    val transcript = if (videoId == null) {
        val message = when (recognition?.status) {
            null, DetectionStatus.AWAITING_CONTEXT -> "Checking which video is open…"
            DetectionStatus.AMBIGUOUS -> "YouTube supplied conflicting video details."
            DetectionStatus.NOT_YOUTUBE -> "Open a video in YouTube and invoke the assistant again."
            DetectionStatus.UNSUPPORTED_PAGE -> "Open a supported YouTube watch screen and invoke the assistant again."
            else -> "YouTube did not supply a confirmed video ID for this invocation."
        }
        TranscriptFetchResult.Unavailable(message)
    } else {
        rememberVideoTranscript(videoId, transcripts)
    }
    val height = (LocalConfiguration.current.screenHeightDp * 0.62f).dp.coerceAtMost(560.dp)
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(Color.White)
            .navigationBarsPadding()
            .imePadding()
    ) {
        if (vm.assistantExpanded) {
            AssistantPanel(
                vm,
                Modifier.fillMaxWidth().height(height),
                subtitle = videoId?.let { "Video ID: $it" } ?: "Video ID unavailable",
                transcript = transcript,
                onClose = onClose,
                onOpenApp = onOpenApp
            )
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OpenYouAbsorbAppButton(onOpenApp)
                PrimaryButton("Expand assistant", { vm.assistantExpanded = true }, Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, "Close assistant")
                }
            }
        }
    }
}

@Composable
internal fun OpenYouAbsorbAppButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = "Open YouAbsorb app" }
    ) {
        BrandLogo(34.dp)
    }
}

@Composable
internal fun rememberVideoTranscript(videoId: String, transcripts: TranscriptCoordinator): TranscriptFetchResult {
    return key(videoId) {
        produceState<TranscriptFetchResult>(
            TranscriptFetchResult.Unavailable("Checking for imported captions…"),
            transcripts
        ) {
            value = transcripts.loadForVerifiedVideo(videoId)
        }.value
    }
}
