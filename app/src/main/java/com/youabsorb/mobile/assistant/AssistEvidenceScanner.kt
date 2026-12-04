package com.youabsorb.mobile.assistant

import android.app.assist.AssistContent
import android.app.assist.AssistStructure
import android.view.View
import com.youabsorb.mobile.domain.video.VideoCandidate
import com.youabsorb.mobile.domain.video.VideoEvidence
import com.youabsorb.mobile.domain.video.VideoRecognizer
import com.youabsorb.mobile.model.PixelRect

/** Summary-only diagnostics. Never stores text, screenshots, view hierarchy or raw URLs. */
data class AssistInspectionSummary(
    val packageKnown: Boolean,
    val packageIsYouTube: Boolean,
    val assistStructurePresent: Boolean,
    val assistContentPresent: Boolean,
    val webUriPresent: Boolean,
    val intentUriPresent: Boolean,
    val viewNodesScanned: Int,
    val videoUrlsSeenInViewText: Int,
    val wasTruncated: Boolean,
    val appProvidedWebUri: Boolean = false,
    val appProvidedIntentUri: Boolean = false
)

data class AssistPlayerGeometry(val window: PixelRect, val player: PixelRect)

data class AssistInspection(
    val foregroundPackage: String?,
    val candidates: List<VideoCandidate>,
    val summary: AssistInspectionSummary,
    val captionText: String? = null,
    val playerGeometry: AssistPlayerGeometry? = null
)

/** Inspect only explicit system-provided assist context on a user-invoked assistant session. */
object AssistEvidenceScanner {
    private data class ScanNode(
        val view: AssistStructure.ViewNode,
        val insidePlayer: Boolean,
        val window: PixelRect,
        val parentLeft: Int,
        val parentTop: Int,
        val untransformed: Boolean = true
    )

    private const val MAX_NODES = 300
    private const val MAX_TEXT_CHARS = 1024
    private val youtubeUrl = Regex("https?://(?:www\\.|m\\.)?(?:youtube\\.com|youtu\\.be)/[^\\s<>\\\"']+", RegexOption.IGNORE_CASE)

    fun inspect(structure: AssistStructure?, content: AssistContent?): AssistInspection {
        val pkg = structure?.activityComponent?.packageName
        val youtube = pkg == VideoRecognizer.YOUTUBE_PACKAGE
        val webUri = content?.webUri
        val intentUri = content?.intent?.dataString
        val explicitWebUri = webUri != null && content?.isAppProvidedWebUri() == true
        val explicitIntentUri = intentUri != null && content?.isAppProvidedIntent() == true
        val explicitCandidates = mutableListOf<VideoCandidate>()
        if (youtube) {
            if (explicitWebUri && webUri != null) {
                explicitCandidates += VideoCandidate(webUri.toString(), VideoEvidence.ASSIST_WEB_URI)
            }
            if (explicitIntentUri && intentUri != null) {
                explicitCandidates += VideoCandidate(intentUri, VideoEvidence.ASSIST_INTENT_URI)
            }
        }
        var seenNodes = 0
        var urlsInViews = 0
        var players = 0
        var scanComplete = false
        var skippedChildren = false
        var playerGeometry: AssistPlayerGeometry? = null
        val captionLines = mutableListOf<String>()
        if (youtube && structure != null) {
            try {
                val queue = ArrayDeque<ScanNode>()
                for (w in 0 until structure.windowNodeCount) {
                    val window = structure.getWindowNodeAt(w)
                    val bounds = PixelRect(window.left, window.top, window.left + window.width, window.top + window.height)
                    queue.addLast(ScanNode(window.rootViewNode, false, bounds, bounds.left, bounds.top))
                }
                while (queue.isNotEmpty() && seenNodes < MAX_NODES) {
                    val entry = queue.removeFirst()
                    val node = entry.view
                    val insidePlayer = entry.insidePlayer
                    val left = entry.parentLeft + node.left
                    val top = entry.parentTop + node.top
                    val untransformed = entry.untransformed && (node.transformation?.isIdentity != false)
                    seenNodes++
                    if (node.visibility != View.VISIBLE) continue
                    val youtubeResource = node.idPackage == VideoRecognizer.YOUTUBE_PACKAGE && node.idType == "id"
                    val player = youtubeResource && node.idEntry == "player_view"
                    if (player) {
                        players++
                        if (untransformed && node.width > 0 && node.height > 0) {
                            playerGeometry = AssistPlayerGeometry(
                                entry.window, PixelRect(left, top, left + node.width, top + node.height)
                            )
                        }
                    }
                    if (insidePlayer && youtubeResource && node.idEntry == "subtitle_window_identifier") {
                        val text = (node.text ?: node.contentDescription)?.toString()?.trim()
                        if (!text.isNullOrBlank() && text.length <= MAX_TEXT_CHARS) captionLines += text
                    }
                    // URLs found in arbitrary view text are diagnostic only: comments and
                    // recommendations can contain links to other videos.
                    for (part in listOfNotNull(node.text?.toString(), node.contentDescription?.toString())) {
                        if (part.length <= MAX_TEXT_CHARS) {
                            urlsInViews += youtubeUrl.findAll(part).take(4).count()
                        }
                    }
                    if (node.childCount > 100) skippedChildren = true
                    for (c in 0 until node.childCount.coerceAtMost(100)) {
                        queue.addLast(ScanNode(
                            node.getChildAt(c), insidePlayer || player, entry.window,
                            left - node.scrollX, top - node.scrollY, untransformed
                        ))
                    }
                }
                scanComplete = queue.isEmpty() && !skippedChildren
            } catch (_: RuntimeException) {
                // A source app can restrict structure delivery; no data is fabricated.
            }
        }
        return AssistInspection(pkg, explicitCandidates, AssistInspectionSummary(
            packageKnown = pkg != null,
            packageIsYouTube = youtube,
            assistStructurePresent = structure != null,
            assistContentPresent = content != null,
            webUriPresent = webUri != null,
            intentUriPresent = intentUri != null,
            viewNodesScanned = seenNodes,
            videoUrlsSeenInViewText = urlsInViews,
            wasTruncated = seenNodes >= MAX_NODES || skippedChildren,
            appProvidedWebUri = explicitWebUri,
            appProvidedIntentUri = explicitIntentUri
        ), captionText = if (scanComplete && players == 1 && captionLines.size in 1..4) {
            captionLines.joinToString(" ")
        } else null,
            // Player bounds are usable once the explicit YouTube player_view node itself
            // was read. Requiring the entire recommendations hierarchy to finish scanning
            // can discard exact bounds merely because unrelated nodes exceeded MAX_NODES.
            playerGeometry = playerGeometry.takeIf { players == 1 })
    }
}
