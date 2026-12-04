package com.youabsorb.mobile.assistant

import com.youabsorb.mobile.domain.transcript.TranscriptFetchResult
import com.youabsorb.mobile.domain.transcript.TranscriptParseResult
import com.youabsorb.mobile.domain.transcript.TranscriptProvider
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads captions explicitly imported into local storage by the user. */
class LocalTranscriptProvider(private val store: LocalTranscriptStore) : TranscriptProvider {
    override suspend fun fetch(videoId: String): TranscriptFetchResult = withContext(Dispatchers.IO) {
        val result = try {
            store.load(videoId)
        } catch (_: IOException) {
            return@withContext TranscriptFetchResult.Unavailable("The local caption file could not be read.")
        }
        when (result) {
            is TranscriptParseResult.Success -> TranscriptFetchResult.Available(result.document)
            is TranscriptParseResult.Failure -> TranscriptFetchResult.Unavailable("Cached captions malformed: ${result.error}")
            null -> TranscriptFetchResult.Unavailable("No authorized captions have been imported for this video.")
        }
    }
}
