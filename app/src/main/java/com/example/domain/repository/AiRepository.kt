package com.example.domain.repository

import com.example.domain.models.AiResult
import com.example.domain.models.Flashcard
import com.example.domain.models.QuizQuestion

interface AiRepository {
    suspend fun generateChatReply(
        history: List<Pair<String, String>>, // role to message
        userMessage: String,
        imageBase64: String? = null
    ): AiResult<String>

    suspend fun solveHomework(
        problemText: String,
        subject: String = "",
        imageBase64: String? = null
    ): AiResult<String>

    suspend fun summarizeNotes(
        notesText: String,
        detailLevel: String
    ): AiResult<String>

    suspend fun generateFlashcards(
        topicOrContent: String,
        count: Int = 6
    ): AiResult<List<Flashcard>>

    suspend fun generateQuiz(
        topic: String,
        difficulty: String,
        count: Int = 5
    ): AiResult<List<QuizQuestion>>

    suspend fun generateStudyPlan(
        subjects: String,
        examDate: String,
        hoursPerDay: Float,
        difficultTopics: String
    ): AiResult<String>
}
