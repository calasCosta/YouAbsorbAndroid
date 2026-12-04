package com.youabsorb.mobile.assistant

import android.app.assist.AssistContent
import android.app.assist.AssistStructure
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSession.AssistState
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.youabsorb.mobile.MainActivity
import com.youabsorb.mobile.YouAbsorbApplication
import com.youabsorb.mobile.ui.theme.YouAbsorbTheme
import com.youabsorb.mobile.domain.transcript.TranscriptCoordinator
import com.youabsorb.mobile.domain.video.DetectionStatus
import com.youabsorb.mobile.domain.video.VideoRecognitionResult
import com.youabsorb.mobile.domain.video.VideoRecognizer

/** Displays the experimental assistant panel and collects invocation-time diagnostics. */
class YouAbsorbVoiceSession(context: Context) : VoiceInteractionSession(context), SavedStateRegistryOwner {
    private val playerGeometryContext = context.applicationContext
    private val registry = LifecycleRegistry(this)
    private val savedState = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry get() = savedState.savedStateRegistry

    private val vm by lazy {
        (context.applicationContext as YouAbsorbApplication).container.createViewModel()
    }
    private val transcripts by lazy { TranscriptCoordinator(LocalTranscriptProvider(LocalTranscriptStore(context))) }
    private var recognition by mutableStateOf<VideoRecognitionResult?>(null)
    private val diagnostics = AssistantDiagnosticsStore(context)
    private val handler = Handler(Looper.getMainLooper())
    private var awaitingContext = false
    private var floatingRequestId: String? = null
    private val noContextTimeout = Runnable {
        if (awaitingContext) {
            stopWaiting()
            publishResult(VideoRecognitionResult(
                DetectionStatus.CONTEXT_RESTRICTED,
                observedAtMillis = System.currentTimeMillis(),
                reason = "No focused assist callback received within 3 seconds"
            ))
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedState.performAttach()
        savedState.performRestore(null)
        registry.currentState = Lifecycle.State.CREATED
    }

    override fun onPrepareShow(args: Bundle?, showFlags: Int) {
        super.onPrepareShow(args, showFlags)
        // Assist data is a snapshot and cannot verify that any region stays clear of the player.
        setUiEnabled(false)
        floatingRequestId = args?.getString(YouAbsorbVoiceInteractionService.REQUEST_ID)
        stopWaiting()
        recognition = null
    }

    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        YouAbsorbVoiceInteractionService.capturedCaption.value = null
        registry.currentState = Lifecycle.State.RESUMED
        diagnostics.recordInvocation()
        diagnostics.recordOverlay("HIDDEN", "The Android gesture session uses no window of its own.")
        val assistRequested = showFlags and SHOW_WITH_ASSIST != 0
        awaitingContext = assistRequested
        publishResult(VideoRecognitionResult(
            if (assistRequested) DetectionStatus.AWAITING_CONTEXT else DetectionStatus.CONTEXT_RESTRICTED,
            observedAtMillis = System.currentTimeMillis(),
            reason = if (assistRequested) "Assistant invoked; waiting for focused assist context"
                else "Assistant invoked without an Android assist-data request"
        ))
        if (assistRequested) {
            handler.postDelayed(noContextTimeout, 3_000)
        }
    }

    override fun onCreateContentView(): View {
        window?.window?.apply {
            setGravity(Gravity.BOTTOM)
            setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawableResource(android.R.color.transparent)
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND or WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM)
            @Suppress("DEPRECATION")
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL)
        }
        return ComposeView(context).apply {
            setViewTreeLifecycleOwner(this@YouAbsorbVoiceSession)
            setViewTreeSavedStateRegistryOwner(this@YouAbsorbVoiceSession)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                YouAbsorbTheme {
                    AssistantSessionPanel(vm, recognition, transcripts, ::hide, ::openYouAbsorbApp)
                }
            }
        }
    }

    private fun openYouAbsorbApp() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            setClass(context, MainActivity::class.java)
            addCategory(Intent.CATEGORY_LAUNCHER)
            // Bring MainActivity forward even if system settings was opened from the app.
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        context.startActivity(intent)
        hide()
    }

    override fun onComputeInsets(outInsets: Insets) {
        super.onComputeInsets(outInsets)
        outInsets.touchableInsets = Insets.TOUCHABLE_INSETS_FRAME
    }

    override fun onHandleAssist(state: AssistState) {
        if (Build.VERSION.SDK_INT >= 29 && awaitingContext && state.isFocused) {
            inspect(state.assistStructure, state.assistContent)
        }
    }

    @Suppress("DEPRECATION")
    override fun onHandleAssist(data: Bundle?, structure: AssistStructure?, content: AssistContent?) {
        inspect(structure, content)
    }

    private fun inspect(structure: AssistStructure?, content: AssistContent?) {
        if (!awaitingContext) return
        stopWaiting()
        val scan = AssistEvidenceScanner.inspect(structure, content)
        val recognition = VideoRecognizer.recognize(scan.foregroundPackage, scan.candidates, System.currentTimeMillis())
        val videoId = recognition.videoId?.takeIf { recognition.confirmed }
        val captionText = scan.captionText
        if (videoId != null && captionText != null) {
            YouAbsorbVoiceInteractionService.capturedCaption.value = ConfirmedCaption(videoId, captionText)
        }
        // Prefer YouTube's explicit player_view bounds. Some YouTube/device combinations
        // omit that resource node but expose the rendered video surface in AssistStructure.
        // In that case use a conservative surface rectangle with a controls buffer.
        val playerGeometry = scan.playerGeometry ?: PlayerGeometryScanner
            .inspect(playerGeometryContext, structure)
            .let { report ->
                report.player?.let { AssistPlayerGeometry(report.screen, it.rectangle) }
            }
        publishResult(recognition, scan.summary, playerGeometry)
    }

    private fun publishResult(
        result: VideoRecognitionResult,
        summary: AssistInspectionSummary? = null,
        playerGeometry: AssistPlayerGeometry? = null
    ) {
        recognition = result
        diagnostics.record(result, summary)
        floatingRequestId?.let {
            YouAbsorbVoiceInteractionService.floatingResult.value = FloatingAssistResult(it, result, playerGeometry)
        }
    }

    private fun stopWaiting() {
        awaitingContext = false
        handler.removeCallbacks(noContextTimeout)
    }

    override fun onHide() {
        floatingRequestId = null
        stopWaiting()
        recognition = null
        registry.currentState = Lifecycle.State.CREATED
        super.onHide()
    }

    override fun onDestroy() {
        stopWaiting()
        registry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }
}
