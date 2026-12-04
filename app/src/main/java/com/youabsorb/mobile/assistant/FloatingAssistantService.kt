package com.youabsorb.mobile.assistant

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Point
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.youabsorb.mobile.MainActivity
import com.youabsorb.mobile.R
import com.youabsorb.mobile.YouAbsorbApplication
import com.youabsorb.mobile.domain.transcript.TranscriptCoordinator
import com.youabsorb.mobile.domain.transcript.TranscriptFetchResult
import com.youabsorb.mobile.domain.video.DetectionStatus
import com.youabsorb.mobile.domain.video.VideoRecognizer
import com.youabsorb.mobile.model.AssistantTab
import com.youabsorb.mobile.model.OverlayPlacement
import com.youabsorb.mobile.model.PixelRect
import com.youabsorb.mobile.model.PlayerSafePlacement
import com.youabsorb.mobile.model.SafeInsets
import com.youabsorb.mobile.model.VerifiedPlayerBounds
import com.youabsorb.mobile.ui.components.BrandLogo
import com.youabsorb.mobile.ui.screens.AssistantPanel
import com.youabsorb.mobile.ui.theme.YouAbsorbTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class FloatingAssistantService : Service(), SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val savedState = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry get() = savedState.savedStateRegistry
    private val windows by lazy { getSystemService(WindowManager::class.java) }
    private var overlay: ComposeView? = null
    private val placement by lazy { getSharedPreferences(PREFERENCES, MODE_PRIVATE) }
    private var position: Offset? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var monitor: Job? = null
    private val usage by lazy { getSystemService(UsageStatsManager::class.java) }
    private val power by lazy { getSystemService(PowerManager::class.java) }
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private val transcripts by lazy { TranscriptCoordinator(LocalTranscriptProvider(LocalTranscriptStore(this))) }

    override fun onCreate() {
        super.onCreate()
        savedState.performAttach()
        savedState.performRestore(null)
        if (placement.contains("x") && placement.contains("y")) {
            position = Offset(placement.getFloat("x", 1f), placement.getFloat("y", 1f))
        }
        registry.currentState = Lifecycle.State.CREATED
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            placement.edit().putBoolean(ENABLED, false).apply()
            stopSelf()
            return START_NOT_STICKY
        }
        if (!placement.getBoolean(ENABLED, false) || !Settings.canDrawOverlays(this) || !hasUsageAccess(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        if (monitor == null) monitor = scope.launch { monitorYouTube() }
        return START_STICKY
    }

    @Suppress("DEPRECATION") // The activity event names were renamed in API 29.
    private suspend fun monitorYouTube() {
        var youtubeForeground = false
        // Seed from recent activity when Android recreates the service over an already-open app.
        var queriedUntil = System.currentTimeMillis() - 15 * 60_000
        while (scope.isActive) {
            if (!Settings.canDrawOverlays(this) || !hasUsageAccess(this)) {
                hideOverlay()
                stopSelf()
                return
            }
            val now = System.currentTimeMillis()
            val from = if (now < queriedUntil) now - 2_000 else queriedUntil - 2_000
            if (now < queriedUntil) youtubeForeground = false
            queriedUntil = now
            youtubeForeground = try {
                withContext(Dispatchers.IO) {
                    val events = usage.queryEvents(from, now)
                    var foreground = youtubeForeground && events != null
                    val event = UsageEvents.Event()
                    while (events?.hasNextEvent() == true && events.getNextEvent(event)) {
                        when (event.eventType) {
                            UsageEvents.Event.MOVE_TO_FOREGROUND ->
                                foreground = event.packageName == VideoRecognizer.YOUTUBE_PACKAGE
                            UsageEvents.Event.MOVE_TO_BACKGROUND ->
                                if (event.packageName == VideoRecognizer.YOUTUBE_PACKAGE) foreground = false
                        }
                    }
                    foreground
                }
            } catch (_: SecurityException) {
                false
            }
            if (youtubeForeground && power.isInteractive && !keyguard.isKeyguardLocked) {
                if (overlay == null) showOverlay()
            } else {
                hideOverlay()
            }
            delay(if (power.isInteractive) 750 else 2_000)
        }
    }

    private data class PanelFrame(val rectangle: PixelRect, val topInsetOrigin: Int)

    @Suppress("DEPRECATION")
    private fun panelFrame(geometry: AssistPlayerGeometry?): PanelFrame {
        val bounds: PixelRect
        val insets: SafeInsets
        if (Build.VERSION.SDK_INT >= 30) {
            val metrics = windows.currentWindowMetrics
            val rect = metrics.bounds
            val systemInsets = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            bounds = PixelRect(rect.left, rect.top, rect.right, rect.bottom)
            insets = SafeInsets(
                systemInsets.left, systemInsets.top, systemInsets.right, systemInsets.bottom
            )
        } else {
            val size = Point().also { windows.defaultDisplay.getSize(it) }
            bounds = PixelRect(0, 0, size.x, size.y)
            insets = SafeInsets()
        }

        val usableLeft = bounds.left + insets.left
        val usableTop = bounds.top + insets.top
        val usableRight = bounds.right - insets.right
        val usableBottom = bounds.bottom - insets.bottom
        val screen = PixelRect(usableLeft, usableTop, usableRight, usableBottom)
        val preferred = geometry?.takeIf {
            // Assist bounds must cover the usable display, so truncated/multi-window
            // geometry cannot accidentally place the panel against the wrong edge.
            it.window.left <= usableLeft && it.window.right >= usableRight &&
                it.window.top <= it.player.top && it.window.bottom >= usableBottom &&
                it.player.bottom in (usableTop + 1) until usableBottom
        }?.let { measured ->
            val playerBottom = measured.player.top + measured.player.height
            val availableHeight = usableBottom - playerBottom
            if (availableHeight <= 0) {
                null
            } else {
                val placement = PlayerSafePlacement.calculate(
                    screen = bounds,
                    player = VerifiedPlayerBounds(
                        measured.player,
                        "YouTube player_view in Android assist snapshot"
                    ),
                    insets = insets,
                    requiredHeightPx = 1,
                    fullscreen = false,
                    marginPx = 0
                ) as? OverlayPlacement.Safe

                // Height is exactly screen bottom minus measured player bottom. Even a
                // short remaining area stays anchored here instead of moving over video.
                placement?.rectangle?.takeIf {
                    it.left == usableLeft &&
                        it.top == playerBottom &&
                        it.right == usableRight &&
                        it.bottom == usableBottom &&
                        it.height == availableHeight
                }
            }
        }

        // If the OS/YouTube version withholds usable player bounds, or the measured player
        // reaches the screen bottom (no remaining area), retain an adaptive bottom panel.
        // This fallback may cover video because exact below-player placement is impossible.
        val fallbackFraction = if (screen.width >= screen.height) 0.78f else 0.56f
        val fallbackHeight = (screen.height * fallbackFraction).roundToInt()
            .coerceIn(1, screen.height.coerceAtLeast(1))
        val rectangle = preferred ?: PixelRect(
            usableLeft,
            usableBottom - fallbackHeight,
            usableRight,
            usableBottom
        )
        return PanelFrame(rectangle, usableTop)
    }

    private fun showOverlay() {
        val vm = (application as YouAbsorbApplication).container.createViewModel()
        vm.assistantExpanded = false
        registry.currentState = Lifecycle.State.RESUMED
        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FloatingAssistantService)
            setViewTreeSavedStateRegistryOwner(this@FloatingAssistantService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                val expanded = vm.assistantExpanded
                var requestId by remember { mutableStateOf<String?>(null) }
                var timedOut by remember(requestId) { mutableStateOf(false) }
                val response by YouAbsorbVoiceInteractionService.floatingResult.collectAsState()
                val observation = response?.takeIf { it.requestId == requestId }
                val recognition = observation?.recognition
                val configuration = LocalConfiguration.current
                val display = Triple(configuration.screenWidthDp, configuration.screenHeightDp, configuration.densityDpi)
                val panel = remember(expanded, observation?.playerGeometry, display) {
                    if (expanded) panelFrame(observation?.playerGeometry) else null
                }
                LaunchedEffect(expanded, requestId) {
                    if (expanded && requestId != null) {
                        delay(4_000)
                        timedOut = true
                    }
                }
                LaunchedEffect(panel, display) {
                    if (this@apply.isAttachedToWindow) {
                        windows.updateViewLayout(this@apply, windowParams(panel))
                    }
                }
                YouAbsorbTheme {
                    if (panel != null) {
                        val videoId = recognition?.takeIf { it.confirmed }?.videoId
                        val message = when {
                            requestId == null -> "Tap-to-detect requires YouAbsorb as Android’s default digital assistant."
                            recognition?.status == DetectionStatus.AMBIGUOUS -> "YouTube supplied conflicting video URLs."
                            recognition != null && recognition.status != DetectionStatus.AWAITING_CONTEXT ->
                                "YouTube did not supply a confirmed video ID for this tap."
                            timedOut -> "Android did not return video context in time."
                            else -> "Checking the active YouTube video…"
                        }
                        val transcript = if (videoId != null) {
                            rememberVideoTranscript(videoId, transcripts)
                        } else {
                            TranscriptFetchResult.Unavailable(message)
                        }
                        AssistantPanel(
                            vm = vm,
                            modifier = Modifier.fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .imePadding(),
                            subtitle = when {
                                videoId != null -> "Video ID: $videoId"
                                requestId != null && !timedOut &&
                                    (recognition == null || recognition.status == DetectionStatus.AWAITING_CONTEXT) ->
                                    "Checking video ID…"
                                else -> "Video ID unavailable"
                            },
                            onOpenApp = {
                                vm.assistantExpanded = false
                                startActivity(Intent(this@FloatingAssistantService, MainActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                            },
                            transcript = transcript,
                            videoId = videoId,
                            capturedCaption = YouAbsorbVoiceInteractionService.capturedCaption.collectAsState().value
                                ?.takeIf { it.videoId == videoId }?.text,
                            allowTimestampSync = true
                        )
                    } else {
                        FloatingActionButton(
                            onClick = {
                                vm.assistantTab = AssistantTab.TRANSCRIPT
                                requestId = YouAbsorbVoiceInteractionService.requestFloatingContext()
                                vm.assistantExpanded = true
                            },
                            modifier = Modifier
                                .size(BUTTON_SIZE_DP.dp)
                                .semantics { contentDescription = "Expand YouAbsorb assistant" }
                                .pointerInput(Unit) {
                                    val savePosition = {
                                        position?.let {
                                            placement.edit().putFloat("x", it.x).putFloat("y", it.y).apply()
                                        }
                                        Unit
                                    }
                                    detectDragGestures(
                                        onDragEnd = savePosition,
                                        onDragCancel = savePosition
                                    ) { change, dragAmount ->
                                        change.consume()
                                        moveButton(dragAmount)
                                    }
                                }
                        ) { BrandLogo(36.dp) }
                    }
                }
            }
        }
        try {
            windows.addView(view, windowParams(panel = null))
            overlay = view
        } catch (_: WindowManager.BadTokenException) {
            // The display can be changing. Try again on the next foreground check.
        } catch (_: SecurityException) {
            // The next foreground check handles revoked overlay access.
        }
    }

    private fun windowParams(panel: PanelFrame?) = WindowManager.LayoutParams(
        if (panel != null) WindowManager.LayoutParams.MATCH_PARENT else WindowManager.LayoutParams.WRAP_CONTENT,
        panel?.rectangle?.height ?: WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        if (panel != null) WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.LEFT
        if (Build.VERSION.SDK_INT >= 30) {
            setFitInsetsTypes(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            setFitInsetsIgnoringVisibility(true)
        }
        if (panel != null) {
            y = panel.rectangle.top - panel.topInsetOrigin
            // Keep the top edge anchored when the keyboard opens.
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
        } else {
            val travel = buttonTravel()
            val anchor = position ?: defaultPosition(travel)
            x = (anchor.x * travel.x).roundToInt()
            y = (anchor.y * travel.y).roundToInt()
        }
    }

    private fun moveButton(delta: Offset) {
        val view = overlay?.takeIf { it.isAttachedToWindow } ?: return
        val travel = buttonTravel()
        val anchor = position ?: defaultPosition(travel)
        val moved = Offset(
            (anchor.x + delta.x / travel.x.coerceAtLeast(1)).coerceIn(0f, 1f),
            (anchor.y + delta.y / travel.y.coerceAtLeast(1)).coerceIn(0f, 1f)
        )
        position = moved
        val params = view.layoutParams as WindowManager.LayoutParams
        params.x = (moved.x * travel.x).roundToInt()
        params.y = (moved.y * travel.y).roundToInt()
        windows.updateViewLayout(view, params)
    }

    private fun defaultPosition(travel: Point): Offset {
        val margin = (12 * resources.displayMetrics.density).roundToInt()
        return Offset(
            (travel.x - margin).coerceAtLeast(0).toFloat() / travel.x.coerceAtLeast(1),
            (travel.y - margin).coerceAtLeast(0).toFloat() / travel.y.coerceAtLeast(1)
        )
    }

    @Suppress("DEPRECATION")
    private fun buttonTravel(): Point {
        val size = if (Build.VERSION.SDK_INT >= 30) {
            val metrics = windows.currentWindowMetrics
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            Point(
                metrics.bounds.width() - insets.left - insets.right,
                metrics.bounds.height() - insets.top - insets.bottom
            )
        } else {
            Point().also { windows.defaultDisplay.getSize(it) }
        }
        val buttonSize = (BUTTON_SIZE_DP * resources.displayMetrics.density).roundToInt()
        return Point((size.x - buttonSize).coerceAtLeast(0), (size.y - buttonSize).coerceAtLeast(0))
    }

    private fun buildNotification(): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, "Floating assistant", NotificationManager.IMPORTANCE_LOW)
        )
        val stop = PendingIntent.getService(
            this, 0, Intent(this, FloatingAssistantService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_youabsorb)
            .setContentTitle("YouAbsorb floating assistant")
            .setContentText("The button appears while YouTube is open.")
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .build()
    }

    private fun hideOverlay() {
        overlay?.takeIf { it.isAttachedToWindow }?.let(windows::removeViewImmediate)
        overlay = null
    }

    override fun onDestroy() {
        scope.cancel()
        hideOverlay()
        registry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    companion object {
        private const val ACTION_STOP = "com.youabsorb.mobile.STOP_FLOATING_ASSISTANT"
        private const val CHANNEL = "floating_assistant"
        private const val NOTIFICATION_ID = 2401
        private const val BUTTON_SIZE_DP = 56
        private const val PREFERENCES = "floating_button"
        private const val ENABLED = "enabled"

        internal fun setEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .edit().putBoolean(ENABLED, enabled).apply()
        }

        internal fun restoreIfEnabled(context: Context) {
            val enabled = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .getBoolean(ENABLED, false)
            if (!enabled || !Settings.canDrawOverlays(context) || !hasUsageAccess(context)) return
            try {
                context.startForegroundService(Intent(context, FloatingAssistantService::class.java))
            } catch (_: IllegalStateException) {
                // The app can move to the background before the start reaches Android.
            } catch (_: SecurityException) {
                // Access may have changed since it was checked.
            }
        }
    }
}
