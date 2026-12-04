package com.youabsorb.mobile.domain.video

import java.net.URI
import java.net.URLDecoder

/** M1 Module 2: no network lookups, OCR, accessibility access or guessed IDs. */
enum class DetectionStatus {
    AWAITING_CONTEXT, NOT_YOUTUBE, VIDEO_CONFIRMED, VIDEO_UNKNOWN,
    AMBIGUOUS, UNSUPPORTED_PAGE, CONTEXT_RESTRICTED
}

enum class VideoEvidence { ASSIST_WEB_URI, ASSIST_INTENT_URI, ASSIST_VISIBLE_URI, ASSIST_NODE_URI }

data class VideoCandidate(val uri: String, val source: VideoEvidence)

data class VideoRecognitionResult(
    val status: DetectionStatus,
    val videoId: String? = null,
    val evidence: VideoEvidence? = null,
    val observedAtMillis: Long,
    val reason: String
) {
    val confirmed: Boolean get() = status == DetectionStatus.VIDEO_CONFIRMED && videoId != null
}

/**
 * Returns an ID only for a directly evidenced YouTube watch URL.
 * Deliberately rejects Shorts and unsupported page types. Title inference is NOT implemented.
 */
object YouTubeUrlParser {
    private val videoId = Regex("^[A-Za-z0-9_-]{11}$")
    private val sharedUrl = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)

    fun parseSharedText(text: CharSequence): String? {
        if (text.length > 8_192) return null
        return sharedUrl.findAll(text)
            .mapNotNull { parse(it.value.trimEnd('.', ',', '!', ')', ']', '}')) }
            .distinct()
            .take(2)
            .toList()
            .singleOrNull()
    }

    fun parse(url: String): String? {
        val uri = try { URI(url.trim()) } catch (_: Exception) { return null }
        if (!uri.scheme.equals("https", true) && !uri.scheme.equals("http", true)) return null
        val host = uri.host?.lowercase() ?: return null
        val parts = (uri.path ?: "").split('/').filter { it.isNotEmpty() }
        val candidate = when {
            host == "youtu.be" -> if (parts.size == 1) parts[0] else null
            host == "youtube.com" || host == "www.youtube.com" || host == "m.youtube.com" -> when {
                parts.size == 1 && parts[0] == "watch" -> queryParam(uri.rawQuery, "v")
                parts.size == 2 && (parts[0] == "live" || parts[0] == "embed") -> parts[1]
                else -> null
            }
            else -> null
        }
        return candidate?.takeIf { videoId.matches(it) }
    }

    private fun queryParam(query: String?, key: String): String? {
        if (query == null) return null
        val values = query.split('&').filter { it.substringBefore('=') == key }
        val value = values.singleOrNull()?.substringAfter('=', missingDelimiterValue = "") ?: return null
        return try { URLDecoder.decode(value, "UTF-8") } catch (_: IllegalArgumentException) { null }
    }

    fun isUnsupportedPage(url: String): Boolean {
        val uri = try { URI(url.trim()) } catch (_: Exception) { return false }
        val host = uri.host?.lowercase() ?: return false
        if (host !in setOf("youtube.com", "www.youtube.com", "m.youtube.com", "youtu.be")) return false
        val path = uri.path.orEmpty().ifEmpty { "/" }
        return path.startsWith("/shorts/") || path.startsWith("/results") ||
            path.startsWith("/channel/") || path.startsWith("/@") || path == "/"
    }
}

object VideoRecognizer {
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"

    fun recognize(
        foregroundPackage: String?,
        candidates: List<VideoCandidate>,
        observedAtMillis: Long
    ): VideoRecognitionResult {
        if (foregroundPackage == null) return VideoRecognitionResult(
            DetectionStatus.CONTEXT_RESTRICTED, observedAtMillis = observedAtMillis,
            reason = "Foreground app identity unavailable; fail closed"
        )
        if (foregroundPackage != YOUTUBE_PACKAGE) return VideoRecognitionResult(
            DetectionStatus.NOT_YOUTUBE, observedAtMillis = observedAtMillis,
            reason = "Foreground application is not YouTube"
        )
        // A URL appearing in arbitrary view text could be a comment or recommendation,
        // not the active video. Only app-supplied AssistContent links are authoritative.
        val eligible = candidates.filter { it.source == VideoEvidence.ASSIST_WEB_URI || it.source == VideoEvidence.ASSIST_INTENT_URI }
        val matches = eligible.mapNotNull { c ->
            YouTubeUrlParser.parse(c.uri)?.let { id -> id to c.source }
        }
        val ids = matches.map { it.first }.distinct()
        val unsupported = eligible.any { YouTubeUrlParser.isUnsupportedPage(it.uri) }
        if (ids.size > 1 || (ids.isNotEmpty() && unsupported)) return VideoRecognitionResult(
            DetectionStatus.AMBIGUOUS, observedAtMillis = observedAtMillis,
            reason = "Assist content contains conflicting YouTube destinations"
        )
        if (ids.size == 1) return VideoRecognitionResult(
            DetectionStatus.VIDEO_CONFIRMED, videoId = ids.single(),
            evidence = matches.first().second, observedAtMillis = observedAtMillis,
            reason = "Exact video ID provided by Android assist context"
        )
        if (unsupported) return VideoRecognitionResult(
            DetectionStatus.UNSUPPORTED_PAGE, observedAtMillis = observedAtMillis,
            reason = "Assist context refers to an unsupported YouTube page"
        )
        return VideoRecognitionResult(
            DetectionStatus.VIDEO_UNKNOWN, observedAtMillis = observedAtMillis,
            reason = if (candidates.any { it.source == VideoEvidence.ASSIST_NODE_URI }) "URLs in view text cannot prove which video is active" else "No authoritative active-video ID supplied by YouTube"
        )
    }
}

/** Short-lived, in-memory context. Never supplies stale identities to future AI features. */
class ActiveVideoContext(private val maxAgeMillis: Long = 60_000) {
    private var active: VideoRecognitionResult? = null
    fun replace(result: VideoRecognitionResult) { active = result.takeIf { it.confirmed } }
    fun current(nowMillis: Long): VideoRecognitionResult? = active?.takeIf {
        nowMillis >= it.observedAtMillis && nowMillis - it.observedAtMillis <= maxAgeMillis
    }?.also { /* no refresh without new context */ }
    fun invalidate() { active = null }
}
