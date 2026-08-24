package com.example.domain.repository

import com.example.domain.models.Flashcard
import com.example.domain.models.FlashcardDeck
import com.example.domain.models.NoteSummary
import com.example.domain.models.Quiz
import com.example.domain.models.StudyPlan
import com.example.domain.models.UserProfile
import kotlinx.coroutines.flow.Flow

interface StudyRepository {
    // Notes
    fun getAllNotes(): Flow<List<NoteSummary>>
    suspend fun getNoteById(id: Long): NoteSummary?
    suspend fun saveNote(note: NoteSummary): Long
    suspend fun deleteNote(id: Long)

    // Flashcards
    fun getAllDecks(): Flow<List<FlashcardDeck>>
    suspend fun createDeckWithCards(title: String, subject: String, cards: List<Flashcard>): Long
    fun getCardsForDeck(deckId: Long): Flow<List<Flashcard>>
    suspend fun updateCardMastery(card: Flashcard)
    suspend fun deleteDeck(deckId: Long)
    fun getMasteredCardsCount(): Flow<Int>

    // Quizzes
    fun getAllQuizzes(): Flow<List<Quiz>>
    suspend fun saveQuizResult(quiz: Quiz): Long
    suspend fun deleteQuizResult(id: Long)

    // Study Plans
    fun getAllStudyPlans(): Flow<List<StudyPlan>>
    suspend fun saveStudyPlan(plan: StudyPlan): Long
    suspend fun deleteStudyPlan(id: Long)

    // Profile & Stats
    fun getUserProfile(): Flow<UserProfile>
    suspend fun updateUserProfile(profile: UserProfile)
    suspend fun recordStudySession(minutes: Int)
}
