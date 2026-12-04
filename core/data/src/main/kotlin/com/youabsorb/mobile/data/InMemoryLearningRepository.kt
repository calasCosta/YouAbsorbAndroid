package com.youabsorb.mobile.data

import com.youabsorb.mobile.domain.LearningRepository
import com.youabsorb.mobile.model.*

/** Mutable sample-data adapter. Nothing is persisted or sent to a remote service. */
class InMemoryLearningRepository : LearningRepository {
    private val words = DemoContent.words.toMutableList()
    override fun loadWords(): List<Word> = words.toList()
    override fun loadVideos(): List<Video> = DemoContent.videos
    override fun loadActivity(): List<Int> = DemoContent.activity
    override fun previewAnswer(question: String): String = DemoContent.answer(question)

    private fun mutate(id: Int, transform: (Word) -> Word): Boolean {
        val i = words.indexOfFirst { it.id == id }
        if (i < 0) return false
        words[i] = transform(words[i])
        return true
    }
    override fun saveTranscriptWord(term: String, example: String, source: String) {
        val occurrence = CaptionOccurrence(source, example)
        val existing = words.indexOfFirst { it.term.equals(term, ignoreCase = true) }
        if (existing >= 0) {
            val word = words[existing]
            words[existing] = word.copy(saved = true, captionOccurrences = word.captionOccurrences + occurrence)
            return
        }
        val id = (words.maxOfOrNull { it.id } ?: 0) + 1
        words.add(Word(id, term, "", example, "Transcript", source, captionOccurrences = setOf(occurrence)))
    }

    override fun updateSaved(id: Int, saved: Boolean): Boolean = mutate(id) { it.copy(saved = saved) }
    override fun updateMastery(id: Int, mastery: Mastery): Boolean = mutate(id) { it.copy(mastery = mastery) }
    override fun updateNotes(id: Int, notes: String): Boolean = mutate(id) { it.copy(notes = notes) }
}
