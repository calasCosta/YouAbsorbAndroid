package com.youabsorb.mobile.model

/** A conservative rectangle rule for an eventual external overlay integration.
 * This is not connected to YouTube or WindowManager in the design build.
 */
data class PixelRect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    fun intersects(other: PixelRect): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top
}

object SafeAreaPolicy {
    /** Returns null (HIDE assistant) if actual player bounds are unverified, too large or unsafe. */
    fun belowPlayer(
        viewport: PixelRect,
        verifiedPlayer: PixelRect?,
        requiredHeightPx: Int,
        fullscreen: Boolean,
        marginPx: Int = 8
    ): PixelRect? {
        if (fullscreen || verifiedPlayer == null || requiredHeightPx <= 0 || marginPx < 0) return null
        if (viewport.width <= 0 || viewport.height <= 0 || verifiedPlayer.width <= 0 || verifiedPlayer.height <= 0) return null
        if (verifiedPlayer.left < viewport.left || verifiedPlayer.top < viewport.top ||
            verifiedPlayer.right > viewport.right || verifiedPlayer.bottom > viewport.bottom) return null
        val result = PixelRect(
            viewport.left + marginPx,
            verifiedPlayer.bottom + marginPx,
            viewport.right - marginPx,
            viewport.bottom - marginPx
        )
        return result.takeIf { it.width > 0 && it.height >= requiredHeightPx && !it.intersects(verifiedPlayer) }
    }
}
