package com.youabsorb.mobile

import com.youabsorb.mobile.model.*
import org.junit.Assert.*
import org.junit.Test

class PlayerSafePlacementTest {
    private val screen = PixelRect(0, 0, 1080, 2400)
    private val verified = VerifiedPlayerBounds(PixelRect(0, 96, 1080, 704), "Test fixture")
    @Test fun safeWhenBoundsVerified() {
        val result = PlayerSafePlacement.calculate(screen, verified, SafeInsets(top = 48, bottom = 90), 450, false)
        assertTrue(result is OverlayPlacement.Safe)
        assertFalse((result as OverlayPlacement.Safe).rectangle.intersects(verified.rectangle))
    }
    @Test fun fillsAllSpaceFromPlayerBottomToUsableScreenBottom() {
        val result = PlayerSafePlacement.calculate(
            screen, verified, SafeInsets(top = 48, bottom = 90),
            requiredHeightPx = 450, fullscreen = false, marginPx = 0
        )
        assertEquals(OverlayPlacement.Safe(PixelRect(0, 704, 1080, 2310)), result)
    }

    @Test fun failClosedWhenUnknown() {
        assertTrue(PlayerSafePlacement.calculate(screen, null, SafeInsets(), 300, false) is OverlayPlacement.Hidden)
    }
    @Test fun hideFullscreenAndKeyboardConstrained() {
        assertTrue(PlayerSafePlacement.calculate(screen, verified, SafeInsets(), 300, true) is OverlayPlacement.Hidden)
        assertTrue(PlayerSafePlacement.calculate(screen, verified, SafeInsets(bottom = 1900), 300, false) is OverlayPlacement.Hidden)
    }
    @Test fun boundsCannotBeInventedOrOutsideViewport() {
        val outside = VerifiedPlayerBounds(PixelRect(-30, 0, 1100, 600), "Invalid fixture")
        assertTrue(PlayerSafePlacement.calculate(screen, outside, SafeInsets(), 300, false) is OverlayPlacement.Hidden)
    }
}
