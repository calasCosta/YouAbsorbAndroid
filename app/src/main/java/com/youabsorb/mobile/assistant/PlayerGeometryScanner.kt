package com.youabsorb.mobile.assistant

import android.app.assist.AssistStructure
import android.content.Context
import android.os.Build
import android.view.WindowManager
import com.youabsorb.mobile.model.PixelRect
import com.youabsorb.mobile.model.VerifiedPlayerBounds

/**
 * Opt-in, invocation-time screen geometry inspection. It does not record the hierarchy.
 * IMPORTANT: a SurfaceView/TextureView is only *evidence* of a video surface, not a
 * guarantee that YouTube's whole player frame has been exposed. We deliberately
 * overestimate the protected region and fail closed when evidence is inconclusive.
 */
internal object PlayerGeometryScanner {
    data class Report(
        val player: VerifiedPlayerBounds?,
        val screen: PixelRect,
        val inspectedNodes: Int,
        val reason: String
    )

    private data class VideoSurface(val rect: PixelRect, val type: String)
    private data class Work(val node: AssistStructure.ViewNode, val parentX: Int, val parentY: Int)

    fun inspect(context: Context, structure: AssistStructure?): Report {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        val width = if (Build.VERSION.SDK_INT >= 30) wm.currentWindowMetrics.bounds.width()
            else context.resources.displayMetrics.widthPixels
        @Suppress("DEPRECATION")
        val height = if (Build.VERSION.SDK_INT >= 30) wm.currentWindowMetrics.bounds.height()
            else context.resources.displayMetrics.heightPixels
        val screen = PixelRect(0, 0, width, height)
        if (structure == null || width <= 0 || height <= 0) return Report(null, screen, 0, "No assist hierarchy")
        if (structure.activityComponent?.packageName != "com.google.android.youtube")
            return Report(null, screen, 0, "Not the official YouTube app")
        val candidates = mutableListOf<VideoSurface>()
        val queue = ArrayDeque<Work>()
        var count = 0
        return try {
            for (w in 0 until structure.windowNodeCount) {
                val window = structure.getWindowNodeAt(w)
                queue.addLast(Work(window.rootViewNode, window.left, window.top))
            }
            while (queue.isNotEmpty() && count < 1500) {
                val (node, px, py) = queue.removeFirst()
                count++
                val x = px + node.left
                val y = py + node.top
                val className = node.className.orEmpty()
                val isVideoSurface = className == "android.view.SurfaceView" ||
                    className == "android.view.TextureView" ||
                    className.endsWith(".SurfaceView") || className.endsWith(".TextureView")
                if (isVideoSurface && node.width > 0 && node.height > 0) {
                    val bounds = PixelRect(x, y, x + node.width, y + node.height)
                    // The main YouTube player is wide and in the upper screen area.
                    // Reject mini-players, vertical Shorts and uncertain view geometry.
                    val aspect = bounds.width.toFloat() / bounds.height
                    if (bounds.width >= width * .75f && bounds.top >= 0 &&
                        bounds.top <= height * .25f && aspect in 1.3f..2.5f &&
                        bounds.right <= width && bounds.bottom <= height * .76f) {
                        candidates += VideoSurface(bounds, className)
                    }
                }
                for (index in 0 until node.childCount.coerceAtMost(150)) {
                    queue.addLast(Work(node.getChildAt(index), x - node.scrollX, y - node.scrollY))
                }
            }
            if (queue.isNotEmpty()) return Report(null, screen, count, "Assist hierarchy exceeded scan limit")
            if (candidates.size != 1) return Report(null, screen, count,
                "Expected one upper-screen video surface; found ${candidates.size}")
            val surface = candidates.single()
            // Protect the entire horizontal extent of the YouTube player *plus* a
            // conservative vertical buffer for chrome/controls around the video surface.
            // We never use this for pixel-perfect claims outside the supported layout.
            val guardPx = (96f * context.resources.displayMetrics.density).toInt()
            val bottom = (surface.rect.bottom + guardPx).coerceAtMost(height)
            Report(VerifiedPlayerBounds(PixelRect(0, 0, width, bottom),
                "AssistStructure:${surface.type}:conservative-guard"), screen, count,
                "Candidate video surface found; conservative player region reserved")
        } catch (_: Exception) {
            Report(null, screen, count, "Hierarchy inaccessible or malformed")
        }
    }
}
