package com.youabsorb.mobile.assistant

import android.os.Bundle
import android.service.voice.VoiceInteractionService
import android.service.voice.VoiceInteractionSession
import com.youabsorb.mobile.domain.video.VideoRecognitionResult
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID

internal data class ConfirmedCaption(val videoId: String, val text: String)

internal data class FloatingAssistResult(
    val requestId: String,
    val recognition: VideoRecognitionResult,
    val playerGeometry: AssistPlayerGeometry?
)

/** System-managed, deliberately lightweight. No hotword, mic, screenshot or background monitoring. */
class YouAbsorbVoiceInteractionService : VoiceInteractionService() {
    override fun onReady() {
        super.onReady()
        active = this
    }

    override fun onShutdown() {
        if (active === this) active = null
        super.onShutdown()
    }

    companion object {
        internal const val REQUEST_ID = "com.youabsorb.mobile.FLOATING_REQUEST_ID"
        internal val capturedCaption = MutableStateFlow<ConfirmedCaption?>(null)
        internal val floatingResult = MutableStateFlow<FloatingAssistResult?>(null)
        private var active: YouAbsorbVoiceInteractionService? = null

        internal fun requestFloatingContext(): String? {
            val service = active ?: return null
            val requestId = UUID.randomUUID().toString()
            return try {
                service.showSession(Bundle().apply { putString(REQUEST_ID, requestId) },
                    VoiceInteractionSession.SHOW_WITH_ASSIST)
                requestId
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalStateException) {
                null
            }
        }
    }
}
