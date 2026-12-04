package com.youabsorb.mobile.data

import com.youabsorb.mobile.model.Mastery
import org.junit.Assert.*
import org.junit.Test

class InMemoryLearningRepositoryTest {
    @Test fun `sample edits do not mutate fixture data`() {
        val repository = InMemoryLearningRepository()
        val original = DemoContent.words.first()
        assertTrue(repository.updateNotes(original.id, "Remember this"))
        assertEquals("Remember this", repository.loadWords().first().notes)
        assertEquals(original.notes, DemoContent.words.first().notes)
    }

    @Test fun `unknown IDs are rejected without mutation`() {
        val repository = InMemoryLearningRepository()
        val before = repository.loadWords()
        assertFalse(repository.updateMastery(-999, Mastery.MASTERED))
        assertEquals(before, repository.loadWords())
    }

    @Test fun `save and mastery round trip`() {
        val repository = InMemoryLearningRepository()
        val id = repository.loadWords().first().id
        assertTrue(repository.updateSaved(id, false))
        assertFalse(repository.loadWords().first().saved)
        assertTrue(repository.updateMastery(id, Mastery.MASTERED))
        assertEquals(Mastery.MASTERED, repository.loadWords().first().mastery)
    }

    @Test fun savesCaptionOccurrencesWithoutDuplicatingWords() {
        val repository = InMemoryLearningRepository()
        repository.saveTranscriptWord("Eclipse", "An eclipse changes the light.", "firstVideo1")
        repository.saveTranscriptWord("eclipse", "An eclipse changes the light.", "firstVideo1")
        repository.saveTranscriptWord("ECLIPSE", "We study the eclipse.", "secondVideo")
        val word = repository.loadWords().single { it.term.equals("eclipse", ignoreCase = true) }
        assertTrue(word.saved)
        assertEquals(2, word.captionOccurrences.size)
        assertTrue(word.captionOccurrences.any {
            it.videoId == "secondVideo" && it.sentence == "We study the eclipse."
        })
    }
}
