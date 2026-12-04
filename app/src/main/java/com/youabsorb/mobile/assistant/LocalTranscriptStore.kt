package com.youabsorb.mobile.assistant

import android.content.Context
import com.youabsorb.mobile.domain.transcript.*
import java.io.File
import java.io.InputStream

/** Internal storage only. No background extraction or cloud upload. */
class LocalTranscriptStore(context: Context) {
    private val directory = File(context.applicationContext.filesDir, "m1_authorized_transcript_cache")
    private val idPattern = Regex("^[A-Za-z0-9_-]{11}$")
    private val maxAgeMs = 7L * 24 * 60 * 60 * 1000

    fun save(videoId: String, content: String): TranscriptParseResult {
        val result = TranscriptParser.parse(videoId, content)
        if (result is TranscriptParseResult.Success) {
            directory.mkdirs()
            File(directory, "$videoId.vtt").writeText(content, Charsets.UTF_8)
            evictExpired()
        }
        return result
    }

    fun load(videoId: String): TranscriptParseResult? {
        if (!idPattern.matches(videoId)) return null
        val file = File(directory, "$videoId.vtt")
        if (!file.isFile) return null
        if (System.currentTimeMillis() - file.lastModified() > maxAgeMs) { file.delete(); return null }
        if (file.length() > 3_000_000) { file.delete(); return null }
        return TranscriptParser.parse(videoId, file.readText(Charsets.UTF_8))
    }

    fun clear() { directory.listFiles()?.forEach { it.delete() } }

    private fun evictExpired() {
        val now = System.currentTimeMillis()
        directory.listFiles()?.forEach { file ->
            if (now - file.lastModified() > maxAgeMs) file.delete()
        }
    }

    companion object {
        /** Reject files larger than 3MB before putting them into memory. */
        fun readBounded(stream: InputStream): String {
            val maxBytes = 3_000_000
            val bytes = java.io.ByteArrayOutputStream()
            val chunk = ByteArray(8192)
            while (true) {
                val read = stream.read(chunk)
                if (read == -1) break
                if (bytes.size() + read > maxBytes) throw IllegalArgumentException("File too large (maximum 3 MB)")
                bytes.write(chunk, 0, read)
            }
            return bytes.toString(Charsets.UTF_8.name())
        }
    }
}
