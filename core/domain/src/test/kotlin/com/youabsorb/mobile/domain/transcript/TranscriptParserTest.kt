package com.youabsorb.mobile.domain.transcript

import org.junit.Assert.*
import org.junit.Test

class TranscriptParserTest {
    private val id = "abcdefghijk"
    @Test fun parsesWebVttWithTimestampsAndMarkup() {
        val text = """WEBVTT

00:00:01.000 --> 00:00:02.500
<v Anna>Break the ice &amp; smile</v>

00:03.000 --> 00:05.000 align:start
This is <b>natural</b> English.
"""
        val result = TranscriptParser.parse(id, text) as TranscriptParseResult.Success
        assertEquals(2, result.document.segments.size)
        assertEquals(1000L, result.document.segments.first().startMs)
        assertEquals("Break the ice & smile", result.document.segments.first().text)
        assertEquals(3000L, result.document.segments.last().startMs)
    }
    @Test fun parsesSrtAndSortsCues() {
        val input = """2
00:00:03,000 --> 00:00:04,000
Second.

1
00:00:01,000 --> 00:00:02,000
First.
"""
        val result = TranscriptParser.parse(id, input) as TranscriptParseResult.Success
        assertEquals(listOf("First.", "Second."), result.document.segments.map { it.text })
    }
    @Test fun onlyMatchingPlaybackSelectsTheCurrentCue() {
        val captions = listOf(
            TranscriptSegment(1_000, 2_000, "First"),
            TranscriptSegment(2_000, 3_000, "Second"),
            TranscriptSegment(4_000, 5_000, "Third")
        )
        assertEquals(0, currentCaptionIndex(id, captions, TranscriptPlayback(id, 1_000)))
        assertEquals(1, currentCaptionIndex(id, captions, TranscriptPlayback(id, 2_000)))
        assertNull(currentCaptionIndex(id, captions, TranscriptPlayback(id, 3_000)))
        assertEquals(2, currentCaptionIndex(id, captions, TranscriptPlayback(id, 4_999)))
        assertNull(currentCaptionIndex(id, captions, TranscriptPlayback(id, 5_000)))
        assertNull(currentCaptionIndex(id, captions, TranscriptPlayback("differentId", 1_500)))
        assertNull(currentCaptionIndex(id, captions, null))
    }

    @Test fun parsesManualPlaybackTimesWithoutTreatingInvalidTimesAsZero() {
        assertEquals(0L, parsePlaybackTimestamp("0:00"))
        assertEquals(65_000L, parsePlaybackTimestamp(" 01:05 "))
        assertEquals(3_723_000L, parsePlaybackTimestamp("1:02:03"))
        assertEquals(4_200_000L, parsePlaybackTimestamp("70:00"))
        assertNull(parsePlaybackTimestamp("1:60:00"))
        assertNull(parsePlaybackTimestamp("1:60"))
        assertNull(parsePlaybackTimestamp("-1:05"))
        assertNull(parsePlaybackTimestamp("1:5"))
        assertNull(parsePlaybackTimestamp(""))
    }

    @Test fun rejectsMalformedOrWrongLanguage() {
        assertEquals(TranscriptError.UNSUPPORTED_FORMAT, (TranscriptParser.parse(id, "hello") as TranscriptParseResult.Failure).error)
        assertEquals(TranscriptError.UNSUPPORTED_LANGUAGE, (TranscriptParser.parse(id, "WEBVTT", "fr") as TranscriptParseResult.Failure).error)
        assertEquals(TranscriptError.INVALID_VIDEO_ID, (TranscriptParser.parse("?", "WEBVTT") as TranscriptParseResult.Failure).error)
    }
}
