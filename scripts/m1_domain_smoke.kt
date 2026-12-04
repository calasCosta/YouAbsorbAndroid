package com.youabsorb.mobile

import com.youabsorb.mobile.domain.video.*
import com.youabsorb.mobile.domain.transcript.*
import com.youabsorb.mobile.model.*

fun main() {
    val id = "abcdefghijk"
    val known = VideoRecognizer.recognize(VideoRecognizer.YOUTUBE_PACKAGE,
        listOf(VideoCandidate("https://www.youtube.com/watch?v=$id", VideoEvidence.ASSIST_WEB_URI)), 1000)
    check(known.videoId == id && known.confirmed)
    val onlyView = VideoRecognizer.recognize(VideoRecognizer.YOUTUBE_PACKAGE,
        listOf(VideoCandidate("https://youtu.be/$id", VideoEvidence.ASSIST_NODE_URI)), 1000)
    check(!onlyView.confirmed) { "Arbitrary visible links cannot identify the current player" }
    check(VideoRecognizer.recognize(null, emptyList(), 10).status == DetectionStatus.CONTEXT_RESTRICTED)
    check(VideoRecognizer.recognize("com.other.app", emptyList(), 10).status == DetectionStatus.NOT_YOUTUBE)
    val context = ActiveVideoContext(500)
    context.replace(known)
    check(context.current(1500)?.videoId == id)
    check(context.current(1501) == null)
    val vtt = """WEBVTT

00:01.000 --> 00:02.500
<v Narrator>Break the ice &amp; smile</v>

00:03.000 --> 00:05.000
Natural English
"""
    val parsed = TranscriptParser.parse(id, vtt)
    check(parsed is TranscriptParseResult.Success)
    check(parsed.document.segments.size == 2)
    check(parsed.document.segments[0].text == "Break the ice & smile")
    check(parsed.document.segments[1].startMs == 3000L)
    val srt = """1
00:00:00,000 --> 00:00:02,000
Hello
"""
    check(TranscriptParser.parse(id, srt) is TranscriptParseResult.Success)
    check(TranscriptParser.parse(id, "garbage") is TranscriptParseResult.Failure)
    val viewport = PixelRect(0, 0, 1080, 2400)
    val player = VerifiedPlayerBounds(PixelRect(0, 88, 1080, 720), "Test fixture")
    val safe = PlayerSafePlacement.calculate(viewport, player, SafeInsets(top=40, bottom=80), 500, false)
    check(safe is OverlayPlacement.Safe)
    check(!safe.rectangle.intersects(player.rectangle))
    check(PlayerSafePlacement.calculate(viewport, null, SafeInsets(), 500, false) is OverlayPlacement.Hidden)
    check(PlayerSafePlacement.calculate(viewport, player, SafeInsets(), 500, true) is OverlayPlacement.Hidden)
    println("PASS: recognition fail-closed, transcript parsing, and player-safe geometry")
}
