package com.youabsorb.mobile.domain.transcript

/** Captions may only be supplied by an authorized provider or explicitly imported by the user. */
enum class TranscriptOrigin { USER_IMPORTED, AUTHORIZED_PROVIDER }

data class TranscriptSegment(val startMs: Long, val endMs: Long, val text: String) {
    init { require(startMs >= 0 && endMs > startMs && text.isNotBlank()) }
}

data class TranscriptDocument(
    val videoId: String,
    val language: String,
    val origin: TranscriptOrigin,
    val segments: List<TranscriptSegment>
) {
    init { require(Regex("^[A-Za-z0-9_-]{11}$").matches(videoId)); require(segments.isNotEmpty()) }
}

/** A reliable playback observation must identify the same video as the transcript. */
data class TranscriptPlayback(val videoId: String, val positionMs: Long) {
    init { require(positionMs >= 0) }
}

fun currentCaptionIndex(videoId: String?, segments: List<TranscriptSegment>, playback: TranscriptPlayback?): Int? {
    if (playback == null || playback.videoId != videoId) return null
    return segments.indexOfLast { playback.positionMs >= it.startMs && playback.positionMs < it.endMs }
        .takeIf { it >= 0 }
}

private val playbackTimestamp = Regex("""(?:(\d{1,4}):)?(\d{1,4}):([0-5]\d)""")

fun parsePlaybackTimestamp(input: String): Long? {
    val match = playbackTimestamp.matchEntire(input.trim()) ?: return null
    val (hours, minutes, seconds) = match.destructured
    val minuteCount = minutes.toLong()
    if (hours.isNotEmpty() && minuteCount >= 60) return null
    return ((hours.toLongOrNull() ?: 0L) * 3_600 + minuteCount * 60 + seconds.toLong()) * 1_000
}

sealed interface TranscriptParseResult {
    data class Success(val document: TranscriptDocument) : TranscriptParseResult
    data class Failure(val error: TranscriptError) : TranscriptParseResult
}

enum class TranscriptError { INVALID_VIDEO_ID, UNSUPPORTED_FORMAT, EMPTY, TOO_LARGE, MALFORMED, UNSUPPORTED_LANGUAGE }

/** Pure Kotlin WebVTT/SRT parsing, no YouTube scraping, network, or dependency on Android. */
object TranscriptParser {
    const val MAX_CHARACTERS = 2_000_000
    private val idPattern = Regex("^[A-Za-z0-9_-]{11}$")
    private val timeRow = Regex("^\\s*(\\d{1,2}:)?\\d{2}:\\d{2}[.,]\\d{3}\\s*-->\\s*(\\d{1,2}:)?\\d{2}:\\d{2}[.,]\\d{3}.*$")
    private val markup = Regex("<[^>]*>")
    private val whitespace = Regex("\\s+")

    fun parse(videoId: String, input: String, language: String = "en", origin: TranscriptOrigin = TranscriptOrigin.USER_IMPORTED): TranscriptParseResult {
        if (!idPattern.matches(videoId)) return TranscriptParseResult.Failure(TranscriptError.INVALID_VIDEO_ID)
        if (!language.lowercase().startsWith("en")) return TranscriptParseResult.Failure(TranscriptError.UNSUPPORTED_LANGUAGE)
        if (input.length > MAX_CHARACTERS) return TranscriptParseResult.Failure(TranscriptError.TOO_LARGE)
        val normalized = input.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n')
        if (normalized.isBlank()) return TranscriptParseResult.Failure(TranscriptError.EMPTY)
        val lines = normalized.lines()
        val isVtt = lines.firstOrNull()?.startsWith("WEBVTT") == true
        val isSrt = lines.firstOrNull()?.trim()?.matches(Regex("\\d+")) == true || lines.any { it.contains(" --> ") && it.contains(',') }
        if (!isVtt && !isSrt) return TranscriptParseResult.Failure(TranscriptError.UNSUPPORTED_FORMAT)
        val segments = mutableListOf<TranscriptSegment>()
        var i = if (isVtt) 1 else 0
        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.startsWith("NOTE") || line == "STYLE" || line == "REGION") {
                while (i < lines.size && lines[i].isNotBlank()) i++
                continue
            }
            if (!timeRow.matches(line)) { i++; continue }
            val times = line.split("-->", limit = 2)
            val start = readTimestamp(times[0].trim())
            val end = readTimestamp(times[1].trim().substringBefore(' '))
            i++
            val textLines = mutableListOf<String>()
            while (i < lines.size && lines[i].isNotBlank()) { textLines += lines[i].trim(); i++ }
            val text = clean(textLines.joinToString(" "))
            if (start != null && end != null && end > start && text.isNotEmpty()) {
                segments += TranscriptSegment(start, end, text)
            }
        }
        if (segments.isEmpty()) return TranscriptParseResult.Failure(TranscriptError.MALFORMED)
        val ordered = segments.sortedWith(compareBy<TranscriptSegment> { it.startMs }.thenBy { it.endMs })
            .distinctBy { Triple(it.startMs, it.endMs, it.text) }
        return TranscriptParseResult.Success(TranscriptDocument(videoId, language.lowercase(), origin, ordered))
    }

    private fun readTimestamp(value: String): Long? {
        val parts = value.replace(',', '.').split(':')
        if (parts.size !in 2..3) return null
        val secPart = parts.last().split('.')
        if (secPart.size != 2 || secPart[1].length != 3) return null
        val sec = secPart[0].toLongOrNull() ?: return null
        val ms = secPart[1].toLongOrNull() ?: return null
        val min = parts[parts.size - 2].toLongOrNull() ?: return null
        val hours = if (parts.size == 3) parts[0].toLongOrNull() ?: return null else 0L
        if (sec > 59 || min > 59 || hours > 1000) return null
        return ((hours * 60 + min) * 60 + sec) * 1000 + ms
    }

    private fun clean(input: String): String = input.replace(markup, "")
        .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&#39;", "'").replace("&nbsp;", " ")
        .replace(whitespace, " ").trim()
}
