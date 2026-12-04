package com.youabsorb.mobile

import com.youabsorb.mobile.model.PixelRect
import com.youabsorb.mobile.model.SafeAreaPolicy
import org.junit.Assert.*
import org.junit.Test

class SafeAreaPolicyCheck {
    private val viewport = PixelRect(0, 0, 1080, 1920)
    private val player = PixelRect(0, 80, 1080, 688)

    @Test fun `below player is safe when geometry is verified`() {
        val panel = SafeAreaPolicy.belowPlayer(viewport, player, 400, fullscreen = false)
        assertNotNull(panel)
        assertFalse(panel!!.intersects(player))
        assertTrue(panel.top >= player.bottom)
    }

    @Test fun `unknown player bounds hides assistant`() {
        assertNull(SafeAreaPolicy.belowPlayer(viewport, null, 400, fullscreen = false))
    }

    @Test fun `fullscreen hides assistant`() {
        assertNull(SafeAreaPolicy.belowPlayer(viewport, player, 400, fullscreen = true))
    }

    @Test fun `insufficient space hides assistant`() {
        assertNull(SafeAreaPolicy.belowPlayer(viewport, player, 1300, fullscreen = false))
    }

    @Test fun `invalid player bounds hide assistant`() {
        assertNull(SafeAreaPolicy.belowPlayer(viewport, PixelRect(-1, 10, 1080, 600), 100, false))
    }
}
