package com.youabsorb.mobile.network

import org.junit.Assert.assertTrue
import org.junit.Test

class BackendGatewayTest {
    @Test fun `backend is intentionally not configured`() {
        assertTrue(UnconfiguredBackendGateway() is BackendGateway)
    }
}
