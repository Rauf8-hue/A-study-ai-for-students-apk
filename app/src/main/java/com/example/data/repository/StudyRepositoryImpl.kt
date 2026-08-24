package com.example.data.repository

import com.example.data.local.dao.FlashcardDao
import com.example.data.local.dao.QuizDao
import com.example.data.local.dao.StudyNoteDao
import com.example.data.local.dao.StudyPlanDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.entities.FlashcardDeckEntity
import com.example.data.local.entities.FlashcardEntity
import com.example.data.local.entities.QuizResultEntity
import com.example.data.local.entities.StudyNoteEntity
import com.example.data.local.entities.StudyPlanEntity
import com.example.data.local.entities.UserProfileEntity
import com.example.domain.models.Flashcard
import com.example.domain.models.FlashcardDeck
import com.example.domain.models.NoteSummary
import com.example.domain.models.Quiz
import com.example.domain.models.QuizQuestion
import com.example.domain.models.StudyPlan
import com.example.domain.models.StudyTask
import com.example.domain.models.UserProfile
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class StudyRepositoryImpl(
    private val studyNoteDao: StudyNoteDao,
    private val flashcardDao: FlashcardDao,
    private val quizDao: QuizDao,
    private val studyPlanDao: StudyPlanDao,
    private val userProfileDao: UserProfileDao
) : StudyRepository {

    override fun getAllNotes(): Flow<List<NoteSummary>> {
        return studyNoteDao.getAllNotes().map { list ->
            list.map { entity ->
                NoteSummary(
                    id = entity.id,
                    title = entity.title,
                    originalText = entity.originalText,
                    formattedResult = entity.formattedResult,
                    subject = entity.subject,
                    createdAt = entity.createdAt
                )
            }
        }
    }

    override suspend fun getNoteById(id: Long): NoteSummary? {
        val entity = studyNoteDao.getNoteById(id) ?: return null
        return NoteSummary(
            id = entity.id,
            title = entity.title,
            originalText = entity.originalText,
            formattedResult = entity.formattedResult,
            subject = entity.subject,
            createdAt = entity.createdAt
        )
    }

    override suspend fun saveNote(note: NoteSummary): Long {
        return studyNoteDao.insertNote(
            StudyNoteEntity(
                id = note.id,
                title = note.title,
                originalText = note.originalText,
                formattedResult = note.formattedResult,
                subject = note.subject,
                createdAt = note.createdAt
            )
        )
    }

    override suspend fun deleteNote(id: Long) {
        studyNoteDao.deleteNoteById(id)
    }

    override fun getAllDecks(): Flow<List<FlashcardDeck>> {
        return flashcardDao.getAllDecks().map { decks ->
            decks.map { deck ->
                FlashcardDeck(
                    id = deck.id,
                    title = deck.title,
                    subject = deck.subject,
                    createdAt = deck.createdAt
                )
            }
        }
    }

    override suspend fun createDeckWithCards(
        title: String,
        subject: String,
        cards: List<Flashcard>
    ): Long {
        val deckId = flashcardDao.insertDeck(
            FlashcardDeckEntity(
                title = title,
                subject = subject,
                createdAt = System.currentTimeMillis()
            )
        )
        val entities = cards.map { card ->
            FlashcardEntity(
                deckId = deckId,
                question = card.question,
                answer = card.answer,
                isMastered = card.isMastered
            )
        }
        flashcardDao.insertCards(entities)
        return deckId
    }

    override fun getCardsForDeck(deckId: Long): Flow<List<Flashcard>> {
        return flashcardDao.getCardsForDeck(deckId).map { list ->
            list.map { entity ->
                Flashcard(
                    id = entity.id,
                    deckId = entity.deckId,
                    question = entity.question,
                    answer = entity.answer,
                    isMastered = entity.isMastered
                )
            }
        }
    }

    override suspend fun updateCardMastery(card: Flashcard) {
        flashcardDao.updateCard(
            FlashcardEntity(
                id = card.id,
                deckId = card.deckId,
                question = card.question,
                answer = card.answer,
                isMastered = card.isMastered
            )
        )
    }

    override suspend fun deleteDeck(deckId: Long) {
        flashcardDao.deleteCardsForDeck(deckId)
        flashcardDao.deleteDeckById(deckId)
    }

    override fun getMasteredCardsCount(): Flow<Int> {
        return flashcardDao.getMasteredCardCount()
    }

    override fun getAllQuizzes(): Flow<List<Quiz>> {
        return quizDao.getAllQuizResults().map { list ->
            list.map { entity ->
                val questions = parseQuestionsJson(entity.rawQuestionsJson)
                Quiz(
                    id = entity.id,
                    topic = entity.topic,
                    difficulty = entity.difficulty,
                    score = entity.score,
                    totalQuestions = entity.totalQuestions,
                    completedAt = entity.completedAt,
                    questions = questions
                )
            }
        }
    }

    override suspend fun saveQuizResult(quiz: Quiz): Long {
        val rawJson = serializeQuestionsJson(quiz.questions)
        return quizDao.insertQuizResult(
            QuizResultEntity(
                id = quiz.id,
                topic = quiz.topic,
                difficulty = quiz.difficulty,
                score = quiz.score,
                totalQuestions = quiz.totalQuestions,
                completedAt = quiz.completedAt,
                rawQuestionsJson = rawJson
            )
        )
    }

    override suspend fun deleteQuizResult(id: Long) {
        quizDao.deleteQuizResultById(id)
    }

    override fun getAllStudyPlans(): Flow<List<StudyPlan>> {
        return studyPlanDao.getAllPlans().map { list ->
            list.map { entity ->
                val tasks = parseTasksJson(entity.tasksJson, entity.id)
                StudyPlan(
                    id = entity.id,
                    title = entity.title,
                    subjects = entity.subjects,
                    examDate = entity.examDate,
                    hoursPerDay = entity.hoursPerDay,
                    planMarkdown = entity.planMarkdown,
                    createdAt = entity.createdAt,
                    tasks = tasks
                )
            }
        }
    }

    override suspend fun saveStudyPlan(plan: StudyPlan): Long {
        val rawTasks = serializeTasksJson(plan.tasks)
        return studyPlanDao.insertPlan(
            StudyPlanEntity(
                id = plan.id,
                title = plan.title,
                subjects = plan.subjects,
                examDate = plan.examDate,
                hoursPerDay = plan.hoursPerDay,
                planMarkdown = plan.planMarkdown,
                tasksJson = rawTasks,
                createdAt = plan.createdAt
            )
        )
    }

    override suspend fun deleteStudyPlan(id: Long) {
        studyPlanDao.deletePlanById(id)
    }

    override fun getUserProfile(): Flow<UserProfile> {
        return combine(
            userProfileDao.getProfile(),
            studyNoteDao.getAllNotes(),
            quizDao.getAllQuizResults(),
            flashcardDao.getMasteredCardCount()
        ) { entity, notes, quizzes, masteredCards ->
            val p = entity ?: UserProfileEntity()
            UserProfile(
                name = p.name,
                grade = p.grade,
                targetExam = p.targetExam,
                languagePreference = p.languagePreference,
                streakDays = p.streakDays,
                dailyStudyGoalMinutes = p.dailyStudyGoalMinutes,
                totalQuestionsAsked = (quizzes.size * 5) + 12,
                totalNotesSummarized = notes.size,
                totalQuizzesCompleted = quizzes.size,
                totalCardsMastered = masteredCards
            )
        }
    }

    override suspend fun updateUserProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdateProfile(
            UserProfileEntity(
                id = 1,
                name = profile.name,
                grade = profile.grade,
                targetExam = profile.targetExam,
                languagePreference = profile.languagePreference,
                streakDays = profile.streakDays,
                dailyStudyGoalMinutes = profile.dailyStudyGoalMinutes,
                lastActiveDate = System.currentTimeMillis()
            )
        )
    }

    override suspend fun recordStudySession(minutes: Int) {
        val current = userProfileDao.getProfile().firstOrNull() ?: UserProfileEntity()
        userProfileDao.insertOrUpdateProfile(
            current.copy(
                streakDays = (current.streakDays + 1).coerceAtLeast(1),
                lastActiveDate = System.currentTimeMillis()
            )
        )
    }

    private fun parseQuestionsJson(json: String): List<QuizQuestion> {
        if (json.isBlank()) return emptyList()
        val list = mutableListOf<QuizQuestion>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val optionsArray = obj.optJSONArray("options")
                val opts = mutableListOf<String>()
                if (optionsArray != null) {
                    for (j in 0 until optionsArray.length()) opts.add(optionsArray.getString(j))
                }
                list.add(
                    QuizQuestion(
                        id = obj.optInt("id", i + 1),
                        question = obj.optString("question", ""),
                        options = opts,
                        correctIndex = obj.optInt("correctIndex", 0),
                        explanation = obj.optString("explanation", ""),
                        selectedOption = if (obj.has("selectedOption")) obj.getInt("selectedOption") else null
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    private fun serializeQuestionsJson(questions: List<QuizQuestion>): String {
        val array = JSONArray()
        for (q in questions) {
            val obj = JSONObject()
            obj.put("id", q.id)
            obj.put("question", q.question)
            val optArray = JSONArray()
            q.options.forEach { optArray.put(it) }
            obj.put("options", optArray)
            obj.put("correctIndex", q.correctIndex)
            obj.put("explanation", q.explanation)
            if (q.selectedOption != null) obj.put("selectedOption", q.selectedOption)
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseTasksJson(json: String, planId: Long): List<StudyTask> {
        if (json.isBlank()) return emptyList()
        val list = mutableListOf<StudyTask>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    StudyTask(
                        id = obj.optLong("id", (i + 1).toLong()),
                        planId = planId,
                        title = obj.optString("title", ""),
                        timeSlot = obj.optString("timeSlot", "Morning"),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    private fun serializeTasksJson(tasks: List<StudyTask>): String {
        val array = JSONArray()
        for (t in tasks) {
            val obj = JSONObject()
            obj.put("id", t.id)
            obj.put("title", t.title)
            obj.put("timeSlot", t.timeSlot)
            obj.put("isCompleted", t.isCompleted)
            array.put(obj)
        }
        return array.toString()
    }
}
