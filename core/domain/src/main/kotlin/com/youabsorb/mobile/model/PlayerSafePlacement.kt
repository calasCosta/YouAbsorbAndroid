package com.youabsorb.mobile.model

/** An external window can only be shown after bounds come from a separately verified source. */
data class VerifiedPlayerBounds(val rectangle: PixelRect, val evidence: String) {
    init { require(evidence.isNotBlank()) }
}

data class SafeInsets(val left: Int = 0, val top: Int = 0, val right: Int = 0, val bottom: Int = 0)

sealed interface OverlayPlacement {
    data class Safe(val rectangle: PixelRect) : OverlayPlacement
    data class Hidden(val reason: String) : OverlayPlacement
}

object PlayerSafePlacement {
    /** Never derive a player rect from a fixed 16:9 assumption or from screen size alone. */
    fun calculate(
        screen: PixelRect,
        player: VerifiedPlayerBounds?,
        insets: SafeInsets,
        requiredHeightPx: Int,
        fullscreen: Boolean,
        marginPx: Int = 12
    ): OverlayPlacement {
        if (fullscreen) return OverlayPlacement.Hidden("Fullscreen video")
        if (player == null) return OverlayPlacement.Hidden("Player bounds not verified")
        if (listOf(insets.left, insets.right, insets.top, insets.bottom).any { it < 0 })
            return OverlayPlacement.Hidden("Invalid system insets")
        val safeScreen = PixelRect(screen.left + insets.left, screen.top + insets.top,
            screen.right - insets.right, screen.bottom - insets.bottom)
        val safe = SafeAreaPolicy.belowPlayer(safeScreen, player.rectangle, requiredHeightPx, false, marginPx)
        return if (safe != null && !safe.intersects(player.rectangle)) OverlayPlacement.Safe(safe)
        else OverlayPlacement.Hidden("Insufficient verified space")
    }
}
