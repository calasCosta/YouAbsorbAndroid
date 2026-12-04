package com.youabsorb.mobile.domain.video

import org.junit.Assert.*
import org.junit.Test

class VideoRecognitionTest {
    private val id = "dQw4w9WgXcQ"
    @Test fun acceptsKnownYouTubeFormats() {
        listOf(
            "https://www.youtube.com/watch?v=$id&t=10s",
            "https://m.youtube.com/watch?v=$id",
            "https://youtu.be/$id",
            "https://youtube.com/live/$id",
            "https://youtube.com/embed/$id"
        ).forEach { assertEquals(id, YouTubeUrlParser.parse(it)) }
    }
    @Test fun acceptsSharedVideoWithTitleAndTrackingParameters() {
        assertEquals(id, YouTubeUrlParser.parseSharedText("Example video\nhttps://youtu.be/$id?si=example"))
    }

    @Test fun rejectsSharedTextWithNoSingleSupportedVideo() {
        assertNull(YouTubeUrlParser.parseSharedText("https://youtu.be/$id https://youtu.be/abcdefghijk"))
        assertNull(YouTubeUrlParser.parseSharedText("https://youtube.com.example/watch?v=$id"))
        assertNull(YouTubeUrlParser.parseSharedText("https://www.youtube.com/shorts/$id"))
        assertNull(YouTubeUrlParser.parseSharedText("x".repeat(8_193)))
    }

    @Test fun rejectsShortsAndLookalikes() {
        listOf(
            "https://youtube.com/shorts/$id",
            "https://youtube.com.evil.org/watch?v=$id",
            "https://youtu.be/$id/extra",
            "https://youtube.com/watch?v=bad",
            "not-a-url",
            "file:///watch?v=$id"
        ).forEach { assertNull(YouTubeUrlParser.parse(it)) }
    }
    @Test fun failsClosedForUnknownAndNonYouTube() {
        val candidate = listOf(VideoCandidate("https://youtu.be/$id", VideoEvidence.ASSIST_WEB_URI))
        assertEquals(DetectionStatus.NOT_YOUTUBE, VideoRecognizer.recognize("com.example.app", candidate, 1).status)
        assertEquals(DetectionStatus.CONTEXT_RESTRICTED, VideoRecognizer.recognize(null, candidate, 1).status)
        assertEquals(DetectionStatus.VIDEO_UNKNOWN, VideoRecognizer.recognize("com.google.android.youtube", emptyList(), 1).status)
    }
    @Test fun detectsConflictingVideoIdentifiers() {
        val list = listOf(
            VideoCandidate("https://youtu.be/$id", VideoEvidence.ASSIST_WEB_URI),
            VideoCandidate("https://youtube.com/watch?v=abcdefghijk", VideoEvidence.ASSIST_INTENT_URI)
        )
        assertEquals(DetectionStatus.AMBIGUOUS, VideoRecognizer.recognize(VideoRecognizer.YOUTUBE_PACKAGE, list, 1).status)
    }
    @Test fun rejectsRepeatedWatchIdentifiers() {
        assertNull(YouTubeUrlParser.parse("https://youtube.com/watch?v=$id&v=abcdefghijk"))
    }

    @Test fun rejectsWatchLinkWhenOtherExplicitEvidencePointsToShorts() {
        val candidates = listOf(
            VideoCandidate("https://youtu.be/$id", VideoEvidence.ASSIST_WEB_URI),
            VideoCandidate("https://youtube.com/shorts/abcdefghijk", VideoEvidence.ASSIST_INTENT_URI)
        )
        val result = VideoRecognizer.recognize(VideoRecognizer.YOUTUBE_PACKAGE, candidates, 1)
        assertEquals(DetectionStatus.AMBIGUOUS, result.status)
        assertNull(result.videoId)
    }

    @Test fun confirmedIdMustBeDirectlyObserved() {
        val r = VideoRecognizer.recognize(VideoRecognizer.YOUTUBE_PACKAGE,
            listOf(VideoCandidate("https://youtu.be/$id", VideoEvidence.ASSIST_WEB_URI)), 100)
        assertEquals(DetectionStatus.VIDEO_CONFIRMED, r.status)
        assertEquals(id, r.videoId)
    }
    @Test fun contextIsInvalidatedOrExpires() {
        val r = VideoRecognizer.recognize(VideoRecognizer.YOUTUBE_PACKAGE,
            listOf(VideoCandidate("https://youtu.be/$id", VideoEvidence.ASSIST_WEB_URI)), 100)
        val c = ActiveVideoContext(500)
        c.replace(r)
        assertEquals(id, c.current(599)?.videoId)
        assertNull(c.current(601))
        c.invalidate()
        assertNull(c.current(300))
        c.replace(VideoRecognizer.recognize(VideoRecognizer.YOUTUBE_PACKAGE, emptyList(), 200))
        assertNull(c.current(300))
    }
}
