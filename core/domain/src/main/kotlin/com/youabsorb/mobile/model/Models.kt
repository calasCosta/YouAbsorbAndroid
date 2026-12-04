package com.youabsorb.mobile.model

enum class Destination(val label: String) {
    HOME("Home"), WORDS("Vocabulary"), PRACTICE("Practice"), PROGRESS("Progress"),
    HISTORY("Video history"), ACCOUNT("Settings"), ONBOARDING("Welcome"),
    IMPORTED_TRANSCRIPT("Imported transcript")
}

enum class AssistantTab(val label: String) { CHAT("Chat"), TRANSCRIPT("Transcript"), ANALYSIS("Analysis") }
enum class Mastery(val label: String) { NEW("New"), LEARNING("Learning"), MASTERED("Mastered") }

data class CaptionOccurrence(val videoId: String, val sentence: String)

data class Word(
    val id: Int,
    val term: String,
    val meaning: String,
    val example: String,
    val kind: String,
    val source: String,
    val mastery: Mastery = Mastery.NEW,
    val saved: Boolean = true,
    val notes: String = "",
    val captionOccurrences: Set<CaptionOccurrence> = emptySet()
)

data class Video(
    val id: String,
    val title: String,
    val channel: String,
    val duration: String,
    val words: Int,
    val icon: String
)

data class ChatMessage(val text: String, val mine: Boolean)
