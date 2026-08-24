package com.example.domain.models

enum class MessageRole {
    USER,
    LUMEN,
    SYSTEM
}

data class ChatMessage(
    val id: Long = 0,
    val conversationId: Long = 1,
    val role: MessageRole,
    val text: String,
    val imageBase64: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isThinking: Boolean = false,
    val isError: Boolean = false
)

data class Conversation(
    val id: Long = 0,
    val title: String,
    val preview: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class NoteSummary(
    val id: Long = 0,
    val title: String,
    val originalText: String,
    val formattedResult: String,
    val subject: String = "General",
    val createdAt: Long = System.currentTimeMillis()
)

data class FlashcardDeck(
    val id: Long = 0,
    val title: String,
    val subject: String = "General",
    val cardCount: Int = 0,
    val masteredCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class Flashcard(
    val id: Long = 0,
    val deckId: Long,
    val question: String,
    val answer: String,
    val isMastered: Boolean = false
)

data class Quiz(
    val id: Long = 0,
    val topic: String,
    val difficulty: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long = System.currentTimeMillis(),
    val questions: List<QuizQuestion> = emptyList()
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val selectedOption: Int? = null
)

data class StudyPlan(
    val id: Long = 0,
    val title: String,
    val subjects: String,
    val examDate: String,
    val hoursPerDay: Float,
    val planMarkdown: String,
    val createdAt: Long = System.currentTimeMillis(),
    val tasks: List<StudyTask> = emptyList()
)

data class StudyTask(
    val id: Long = 0,
    val planId: Long = 0,
    val title: String,
    val timeSlot: String,
    val isCompleted: Boolean = false
)

data class UserProfile(
    val name: String = "Alex",
    val grade: String = "High School / College",
    val targetExam: String = "Semester Finals",
    val languagePreference: String = "English / Hinglish",
    val streakDays: Int = 3,
    val dailyStudyGoalMinutes: Int = 120,
    val totalQuestionsAsked: Int = 14,
    val totalNotesSummarized: Int = 6,
    val totalQuizzesCompleted: Int = 8,
    val totalCardsMastered: Int = 24
)

enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR
}

sealed interface AiResult<out T> {
    data class Success<out T>(val data: T) : AiResult<T>
    data class Error(val message: String, val throwable: Throwable? = null) : AiResult<Nothing>
    data object Loading : AiResult<Nothing>
}
