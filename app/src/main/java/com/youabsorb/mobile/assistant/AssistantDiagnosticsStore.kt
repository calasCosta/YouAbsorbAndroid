package com.youabsorb.mobile.assistant

import android.content.Context
import android.content.SharedPreferences
import com.youabsorb.mobile.domain.video.DetectionStatus
import com.youabsorb.mobile.domain.video.VideoRecognitionResult
import com.youabsorb.mobile.domain.video.VideoEvidence

/** Local, metadata-only diagnostic record: no screenshots, captions, or raw view content. */
class AssistantDiagnosticsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("assistant_m2_diagnostics", Context.MODE_PRIVATE)

    fun record(result: VideoRecognitionResult, summary: AssistInspectionSummary? = null) {
        val editor = prefs.edit()
            .putString("status", result.status.name)
            .putString("videoId", result.videoId)
            .putString("source", result.evidence?.name)
            .putString("reason", result.reason)
            .putLong("time", result.observedAtMillis)
        if (summary == null) listOf("packageKnown", "youtube", "structure", "content", "webUri", "intentUri",
            "nodeCount", "viewUrls", "truncated", "appWebUri", "appIntentUri").forEach { editor.remove(it) }
        if (summary != null) editor
            .putBoolean("packageKnown", summary.packageKnown)
            .putBoolean("youtube", summary.packageIsYouTube)
            .putBoolean("structure", summary.assistStructurePresent)
            .putBoolean("content", summary.assistContentPresent)
            .putBoolean("webUri", summary.webUriPresent)
            .putBoolean("intentUri", summary.intentUriPresent)
            .putBoolean("appWebUri", summary.appProvidedWebUri)
            .putBoolean("appIntentUri", summary.appProvidedIntentUri)
            .putInt("nodeCount", summary.viewNodesScanned)
            .putInt("viewUrls", summary.videoUrlsSeenInViewText)
            .putBoolean("truncated", summary.wasTruncated)
        editor.apply()
    }

    fun recordInvocation() {
        prefs.edit().putLong("lastInvocation", System.currentTimeMillis()).apply()
    }

    fun lastInvocation(): Long = prefs.getLong("lastInvocation", 0)

    fun observeChanges(onChange: () -> Unit): AutoCloseable {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> onChange() }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        return AutoCloseable { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    fun recordOverlay(status: String, reason: String) {
        prefs.edit().putString("overlayStatus", status)
            .putString("overlayReason", reason).apply()
    }

    fun overlayStatus(): Pair<String, String> =
        (prefs.getString("overlayStatus", "NOT_TESTED") ?: "NOT_TESTED") to
            (prefs.getString("overlayReason", "Invoke the assistant over YouTube") ?: "")

    fun latest(): VideoRecognitionResult? {
        val status = prefs.getString("status", null)?.let { enumValueOrNull<DetectionStatus>(it) } ?: return null
        val source = prefs.getString("source", null)?.let { enumValueOrNull<VideoEvidence>(it) }
        return VideoRecognitionResult(status, prefs.getString("videoId", null), source,
            prefs.getLong("time", 0), prefs.getString("reason", "Unknown") ?: "Unknown")
    }

    fun lastInspection(): AssistInspectionSummary? {
        if (!prefs.contains("packageKnown")) return null
        return AssistInspectionSummary(prefs.getBoolean("packageKnown", false), prefs.getBoolean("youtube", false),
            prefs.getBoolean("structure", false), prefs.getBoolean("content", false),
            prefs.getBoolean("webUri", false), prefs.getBoolean("intentUri", false),
            prefs.getInt("nodeCount", 0), prefs.getInt("viewUrls", 0), prefs.getBoolean("truncated", false),
            prefs.getBoolean("appWebUri", false), prefs.getBoolean("appIntentUri", false))
    }
    fun clear() { prefs.edit().clear().apply() }
    private inline fun <reified T: Enum<T>> enumValueOrNull(raw: String): T? = enumValues<T>().firstOrNull { it.name == raw }
}
