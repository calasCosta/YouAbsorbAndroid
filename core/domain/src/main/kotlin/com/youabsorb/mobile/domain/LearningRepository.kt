package com.youabsorb.mobile.domain

import com.youabsorb.mobile.model.*

/** Presentation and business logic depend on this contract, not on Firebase or demo content. */
interface LearningRepository {
    fun loadWords(): List<Word>
    fun loadVideos(): List<Video>
    fun loadActivity(): List<Int>
    fun saveTranscriptWord(term: String, example: String, source: String)
    fun updateSaved(id: Int, saved: Boolean): Boolean
    fun updateMastery(id: Int, mastery: Mastery): Boolean
    fun updateNotes(id: Int, notes: String): Boolean
    fun previewAnswer(question: String): String
}
