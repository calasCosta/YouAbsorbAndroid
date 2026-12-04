package com.youabsorb.mobile.state

import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.youabsorb.mobile.domain.LearningRepository
import com.youabsorb.mobile.domain.transcript.TranscriptDocument
import com.youabsorb.mobile.model.*

/** Module 1 demo presentation state; repository injection keeps Firebase integration isolated. */
class YouAbsorbViewModel(
    private val repository: LearningRepository,
    val words: SnapshotStateList<Word>
) : ViewModel() {
    private val routeStack = mutableStateListOf(Destination.HOME)
    val destination: Destination get() = routeStack.last()
    val canNavigateBack: Boolean get() = routeStack.size > 1

    var importedTranscript by mutableStateOf<TranscriptDocument?>(null)
        private set
    var assistantTab by mutableStateOf(AssistantTab.CHAT)
    var assistantExpanded by mutableStateOf(true)
    var selectedWord by mutableStateOf<Word?>(null)
    var proDialog by mutableStateOf(false)
    var chosenPlan by mutableStateOf("yearly")
    var onboardingStep by mutableIntStateOf(0)
    var filter by mutableStateOf("All")
    var query by mutableStateOf("")
    var transcriptQuery by mutableStateOf("")
    var messageDraft by mutableStateOf("")
    var reviewFlipped by mutableStateOf(false)
    var reviewIndex by mutableIntStateOf(0)
    var reviewSize by mutableIntStateOf(5)
    val reviewFeedback = mutableStateListOf<Boolean>()
    val messages = mutableStateListOf(
        ChatMessage("Hi! I can help you understand this **sample** video. Try asking about ‘break the ice’.", false)
    )
    val videos: List<Video> = repository.loadVideos()
    val activity: List<Int> = repository.loadActivity()
    val savedWords: List<Word> get() = words.filter { it.saved }
    private var sessionWordIds by mutableStateOf(words.filter { it.saved }.take(5).map { it.id })
    val currentReviewWords: List<Word> get() = sessionWordIds.mapNotNull { id -> words.firstOrNull { it.id == id } }

    private val primaryDestinations = setOf(Destination.HOME, Destination.WORDS, Destination.PRACTICE, Destination.PROGRESS)

    fun openImportedTranscript(document: TranscriptDocument) {
        importedTranscript = document
        assistantTab = AssistantTab.TRANSCRIPT
        navigate(Destination.IMPORTED_TRANSCRIPT)
    }

    fun navigate(to: Destination) {
        if (to in primaryDestinations) {
            routeStack.clear()
            routeStack.add(to)
        } else if (destination != to) {
            routeStack.add(to)
        }
        selectedWord = null
    }

    fun navigateBack() {
        if (routeStack.size > 1) routeStack.removeAt(routeStack.lastIndex)
        else navigate(Destination.HOME)
        selectedWord = null
    }

    private fun refreshWords() {
        val current = repository.loadWords()
        words.clear()
        words.addAll(current)
    }
    fun toggleSaved(word: Word) {
        repository.updateSaved(word.id, !word.saved)
        refreshWords()
        selectedWord = null
    }
    fun saveTranscriptWord(selection: String, caption: String, source: String) {
        val term = selection.trim()
        if (term.isBlank() || term.length > 120 || term.none(Char::isLetter)) return
        repository.saveTranscriptWord(term, caption, source)
        refreshWords()
    }

    fun setMastery(word: Word, mastery: Mastery) {
        repository.updateMastery(word.id, mastery)
        refreshWords()
        selectedWord = null
    }
    fun updateNotes(word: Word, notes: String) {
        repository.updateNotes(word.id, notes)
        refreshWords()
    }
    fun sendChat(text: String) {
        if (text.isBlank()) return
        messages.add(ChatMessage(text.trim(), true))
        messages.add(ChatMessage(repository.previewAnswer(text), false))
        messageDraft = ""
    }
    fun startReview(size: Int) {
        require(size > 0) { "Review size must be positive" }
        sessionWordIds = words.filter { it.saved }
            .sortedWith(compareBy<Word> { it.mastery == Mastery.MASTERED }.thenBy { it.mastery == Mastery.LEARNING })
            .take(size).map { it.id }
        reviewSize = size
        reviewIndex = 0
        reviewFlipped = false
        reviewFeedback.clear()
    }
    fun gradeReview(easy: Boolean) {
        if (reviewIndex >= currentReviewWords.size || !reviewFlipped) return
        val word = currentReviewWords[reviewIndex]
        repository.updateMastery(word.id, if (easy) Mastery.MASTERED else Mastery.LEARNING)
        refreshWords()
        reviewFeedback.add(easy)
        reviewFlipped = false
        reviewIndex++
    }
}

class YouAbsorbViewModelFactory(private val createViewModel: () -> YouAbsorbViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(YouAbsorbViewModel::class.java))
        return createViewModel() as T
    }
}
