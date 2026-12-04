package com.youabsorb.mobile.domain.transcript

/** Replaceable authorized source contract. It does NOT imply automatic public YouTube caption access. */
interface TranscriptProvider {
    /** Only use for videos the provider is authorized to supply. */
    suspend fun fetch(videoId: String): TranscriptFetchResult
}

sealed interface TranscriptFetchResult {
    data class Available(val document: TranscriptDocument) : TranscriptFetchResult
    data class Unavailable(val reason: String) : TranscriptFetchResult
    data class PermissionRequired(val reason: String) : TranscriptFetchResult
}

/** Rejects a provider response associated with a different video. */
class TranscriptCoordinator(private val provider: TranscriptProvider) {
    suspend fun loadForVerifiedVideo(videoId: String): TranscriptFetchResult {
        if (!Regex("^[A-Za-z0-9_-]{11}$").matches(videoId))
            return TranscriptFetchResult.Unavailable("Invalid video ID")
        val result = provider.fetch(videoId)
        return if (result is TranscriptFetchResult.Available && result.document.videoId != videoId)
            TranscriptFetchResult.Unavailable("Provider returned a transcript for another video")
        else result
    }
}
