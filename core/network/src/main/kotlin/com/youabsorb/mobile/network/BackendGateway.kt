package com.youabsorb.mobile.network

/** The foundation build intentionally has no backend URL, credentials, or network permissions. */
sealed interface BackendResult<out T> {
    data class Success<T>(val value: T) : BackendResult<T>
    data class Unavailable(val reason: String) : BackendResult<Nothing>
}

interface BackendGateway {
    suspend fun healthCheck(): BackendResult<Unit>
}

class UnconfiguredBackendGateway : BackendGateway {
    override suspend fun healthCheck(): BackendResult<Unit> =
        BackendResult.Unavailable("No production backend configured in Module 1")
}
