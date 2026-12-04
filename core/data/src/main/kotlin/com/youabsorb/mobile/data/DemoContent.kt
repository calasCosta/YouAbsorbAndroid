package com.youabsorb.mobile.data

import com.youabsorb.mobile.model.*

object DemoContent {
    val videos = listOf(
        Video("demo-small-talk", "The art of small talk", "Everyday English Lab", "12:45", 8, "🎙"),
        Video("demo-conversations", "5 ways to sound more natural", "English in Context", "18:32", 6, "✦"),
        Video("demo-memory", "Learn English without memorizing", "Everyday English Lab", "09:17", 12, "🧠"),
        Video("demo-expressions", "Everyday expressions native speakers use", "English Together", "15:08", 5, "💬")
    )
    val words = listOf(
        Word(1, "break the ice", "To make people feel more relaxed at the start of a conversation.", "A friendly question can break the ice.", "Idiom", videos[0].title, Mastery.NEW),
        Word(2, "pick up on", "To notice or understand something subtle.", "She quickly picked up on his nervousness.", "Phrasal verb", videos[0].title, Mastery.LEARNING),
        Word(3, "genuine", "Real, honest, or sincere rather than artificial.", "Ask a genuine question about their day.", "Adjective", videos[0].title, Mastery.MASTERED),
        Word(4, "go a long way", "To have a strong positive effect or be very helpful.", "A little curiosity can go a long way.", "Expression", videos[0].title, Mastery.NEW),
        Word(5, "strike up", "To begin something, especially a conversation.", "She struck up a conversation on the train.", "Phrasal verb", videos[1].title, Mastery.LEARNING),
        Word(6, "get the hang of", "To learn how to do something through practice.", "You'll get the hang of natural small talk.", "Idiom", videos[2].title, Mastery.NEW),
        Word(7, "thoughtful", "Showing care and consideration for others.", "That was a thoughtful response.", "Adjective", videos[3].title, Mastery.MASTERED),
        Word(8, "come across", "To give a particular impression to others.", "He comes across as friendly and calm.", "Phrasal verb", videos[1].title, Mastery.LEARNING)
    )
    val activity = listOf(0,1,2,0,3,4,1,0,2,1,4,3,2,0,1,2,4,2,0,3,4,2,1,2,4,3,2,4)

    fun answer(question: String): String {
        val q = question.lowercase()
        return when {
            "ice" in q -> "‘Break the ice’ means to help people feel relaxed at the beginning of a conversation. In this sample lesson, it describes a friendly conversation starter."
            "summar" in q -> "This sample video focuses on relaxed small talk: be curious, pay attention to others, and use simple questions rather than trying to sound perfect."
            "example" in q -> "For example: ‘I asked about her weekend to break the ice.’ It is a natural way to describe starting a friendly conversation."
            "pick up" in q -> "‘Pick up on’ means to notice something that may not be obvious. Example: ‘She picked up on his hesitation.’"
            else -> "The example transcript encourages genuine curiosity and natural conversation. This answer is a local demonstration, not an AI response from YouTube."
        }
    }
}
