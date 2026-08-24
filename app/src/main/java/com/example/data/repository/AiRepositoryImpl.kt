package com.example.data.repository

import com.example.ai.AiConfig
import com.example.ai.LumenPrompts
import com.example.data.remote.ContentDto
import com.example.data.remote.GenerateContentRequest
import com.example.data.remote.GenerationConfigDto
import com.example.data.remote.GeminiApiService
import com.example.data.remote.GeminiClient
import com.example.data.remote.InlineDataDto
import com.example.data.remote.PartDto
import com.example.domain.models.AiResult
import com.example.domain.models.Flashcard
import com.example.domain.models.QuizQuestion
import com.example.domain.repository.AiRepository
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AiRepositoryImpl(
    private val apiService: GeminiApiService = GeminiClient.apiService
) : AiRepository {

    override suspend fun generateChatReply(
        history: List<Pair<String, String>>,
        userMessage: String,
        imageBase64: String?
    ): AiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = AiConfig.apiKey
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResult.Error("Please ensure the Gemini API key is configured.")
        }

        try {
            val contentList = mutableListOf<ContentDto>()

            // Append previous turns (up to last 10 turns to stay responsive)
            val recentHistory = history.takeLast(10)
            for ((role, text) in recentHistory) {
                val mappedRole = if (role.equals("user", ignoreCase = true)) "user" else "model"
                contentList.add(
                    ContentDto(
                        role = mappedRole,
                        parts = listOf(PartDto(text = text))
                    )
                )
            }

            // Current user turn
            val currentParts = mutableListOf<PartDto>()
            currentParts.add(PartDto(text = userMessage))
            if (imageBase64 != null) {
                currentParts.add(
                    PartDto(
                        inlineData = InlineDataDto(
                            mimeType = "image/jpeg",
                            data = imageBase64
                        )
                    )
                )
            }
            contentList.add(ContentDto(role = "user", parts = currentParts))

            val request = GenerateContentRequest(
                contents = contentList,
                systemInstruction = ContentDto(
                    parts = listOf(PartDto(text = LumenPrompts.LUMEN_SYSTEM_PROMPT))
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.7f,
                    topP = 0.95f
                )
            )

            val response = apiService.generateContent(
                model = AiConfig.DEFAULT_MODEL,
                apiKey = apiKey,
                request = request
            )

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Lumen couldn't generate a response. Please try again.")
            }
        } catch (e: Exception) {
            mapErrorToAiResult(e)
        }
    }

    override suspend fun solveHomework(
        problemText: String,
        subject: String,
        imageBase64: String?
    ): AiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = AiConfig.apiKey
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResult.Error("Gemini API key is not configured.")
        }

        try {
            val prompt = LumenPrompts.buildHomeworkPrompt(problemText, subject)
            val parts = mutableListOf<PartDto>()
            parts.add(PartDto(text = prompt))
            if (imageBase64 != null) {
                parts.add(
                    PartDto(
                        inlineData = InlineDataDto(
                            mimeType = "image/jpeg",
                            data = imageBase64
                        )
                    )
                )
            }

            val request = GenerateContentRequest(
                contents = listOf(ContentDto(role = "user", parts = parts)),
                systemInstruction = ContentDto(
                    parts = listOf(PartDto(text = LumenPrompts.LUMEN_SYSTEM_PROMPT))
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.4f // Lower temperature for accurate math/STEM reasoning
                )
            )

            val response = apiService.generateContent(
                model = AiConfig.REASONING_MODEL,
                apiKey = apiKey,
                request = request
            )

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Lumen could not solve this problem. Please check the question and try again.")
            }
        } catch (e: Exception) {
            mapErrorToAiResult(e)
        }
    }

    override suspend fun summarizeNotes(
        notesText: String,
        detailLevel: String
    ): AiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = AiConfig.apiKey
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResult.Error("Gemini API key is not configured.")
        }

        try {
            val prompt = LumenPrompts.buildNotesSummarizerPrompt(notesText, detailLevel)
            val request = GenerateContentRequest(
                contents = listOf(
                    ContentDto(
                        role = "user",
                        parts = listOf(PartDto(text = prompt))
                    )
                ),
                systemInstruction = ContentDto(
                    parts = listOf(PartDto(text = LumenPrompts.LUMEN_SYSTEM_PROMPT))
                ),
                generationConfig = GenerationConfigDto(temperature = 0.5f)
            )

            val response = apiService.generateContent(
                model = AiConfig.DEFAULT_MODEL,
                apiKey = apiKey,
                request = request
            )

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Lumen couldn't summarize the notes. Please try with different text.")
            }
        } catch (e: Exception) {
            mapErrorToAiResult(e)
        }
    }

    override suspend fun generateFlashcards(
        topicOrContent: String,
        count: Int
    ): AiResult<List<Flashcard>> = withContext(Dispatchers.IO) {
        val apiKey = AiConfig.apiKey
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResult.Error("Gemini API key is not configured.")
        }

        try {
            val prompt = LumenPrompts.buildFlashcardsPrompt(topicOrContent, count)
            val request = GenerateContentRequest(
                contents = listOf(
                    ContentDto(
                        role = "user",
                        parts = listOf(PartDto(text = prompt))
                    )
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.6f,
                    responseMimeType = "application/json"
                )
            )

            val response = apiService.generateContent(
                model = AiConfig.DEFAULT_MODEL,
                apiKey = apiKey,
                request = request
            )

            val rawJson = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (rawJson.isNullOrBlank()) {
                return@withContext AiResult.Error("Failed to generate flashcards. Please try again.")
            }

            val cards = parseFlashcardsJson(rawJson)
            if (cards.isNotEmpty()) {
                AiResult.Success(cards)
            } else {
                AiResult.Error("Could not extract flashcards from response.")
            }
        } catch (e: Exception) {
            mapErrorToAiResult(e)
        }
    }

    override suspend fun generateQuiz(
        topic: String,
        difficulty: String,
        count: Int
    ): AiResult<List<QuizQuestion>> = withContext(Dispatchers.IO) {
        val apiKey = AiConfig.apiKey
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResult.Error("Gemini API key is not configured.")
        }

        try {
            val prompt = LumenPrompts.buildQuizPrompt(topic, difficulty, count)
            val request = GenerateContentRequest(
                contents = listOf(
                    ContentDto(
                        role = "user",
                        parts = listOf(PartDto(text = prompt))
                    )
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.7f,
                    responseMimeType = "application/json"
                )
            )

            val response = apiService.generateContent(
                model = AiConfig.DEFAULT_MODEL,
                apiKey = apiKey,
                request = request
            )

            val rawJson = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (rawJson.isNullOrBlank()) {
                return@withContext AiResult.Error("Failed to generate quiz. Please try again.")
            }

            val questions = parseQuizJson(rawJson)
            if (questions.isNotEmpty()) {
                AiResult.Success(questions)
            } else {
                AiResult.Error("Could not extract quiz questions.")
            }
        } catch (e: Exception) {
            mapErrorToAiResult(e)
        }
    }

    override suspend fun generateStudyPlan(
        subjects: String,
        examDate: String,
        hoursPerDay: Float,
        difficultTopics: String
    ): AiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = AiConfig.apiKey
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResult.Error("Gemini API key is not configured.")
        }

        try {
            val prompt = LumenPrompts.buildStudyPlanPrompt(subjects, examDate, hoursPerDay, difficultTopics)
            val request = GenerateContentRequest(
                contents = listOf(
                    ContentDto(
                        role = "user",
                        parts = listOf(PartDto(text = prompt))
                    )
                ),
                systemInstruction = ContentDto(
                    parts = listOf(PartDto(text = LumenPrompts.LUMEN_SYSTEM_PROMPT))
                ),
                generationConfig = GenerationConfigDto(temperature = 0.6f)
            )

            val response = apiService.generateContent(
                model = AiConfig.DEFAULT_MODEL,
                apiKey = apiKey,
                request = request
            )

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Lumen could not generate a study plan. Please try again.")
            }
        } catch (e: Exception) {
            mapErrorToAiResult(e)
        }
    }

    private fun parseFlashcardsJson(jsonString: String): List<Flashcard> {
        val list = mutableListOf<Flashcard>()
        try {
            val cleaned = cleanJsonString(jsonString)
            val jsonArray = JSONArray(cleaned)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val question = obj.optString("question", "Question $i")
                val answer = obj.optString("answer", "Answer $i")
                list.add(Flashcard(deckId = 0, question = question, answer = answer))
            }
        } catch (e: Exception) {
            // Fallback line-by-line parsing if json array was wrapped
            try {
                val cleaned = cleanJsonString(jsonString)
                val obj = JSONObject(cleaned)
                val flashcardsArray = obj.optJSONArray("flashcards") ?: obj.optJSONArray("cards")
                if (flashcardsArray != null) {
                    for (i in 0 until flashcardsArray.length()) {
                        val cardObj = flashcardsArray.getJSONObject(i)
                        list.add(
                            Flashcard(
                                deckId = 0,
                                question = cardObj.optString("question", ""),
                                answer = cardObj.optString("answer", "")
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
        }
        return list
    }

    private fun parseQuizJson(jsonString: String): List<QuizQuestion> {
        val list = mutableListOf<QuizQuestion>()
        try {
            val cleaned = cleanJsonString(jsonString)
            val jsonArray = if (cleaned.trim().startsWith("[")) {
                JSONArray(cleaned)
            } else {
                val rootObj = JSONObject(cleaned)
                rootObj.optJSONArray("questions") ?: rootObj.optJSONArray("quiz") ?: JSONArray()
            }

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.optInt("id", i + 1)
                val question = obj.optString("question", "")
                val optionsArray = obj.optJSONArray("options")
                val optionsList = mutableListOf<String>()
                if (optionsArray != null) {
                    for (j in 0 until optionsArray.length()) {
                        optionsList.add(optionsArray.getString(j))
                    }
                }
                val correctIndex = obj.optInt("correctIndex", 0)
                val explanation = obj.optString("explanation", "Great job!")

                if (question.isNotBlank() && optionsList.isNotEmpty()) {
                    list.add(
                        QuizQuestion(
                            id = id,
                            question = question,
                            options = optionsList,
                            correctIndex = correctIndex,
                            explanation = explanation
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Log or fallback
        }
        return list
    }

    private fun cleanJsonString(raw: String): String {
        var trimmed = raw.trim()
        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.removePrefix("```json")
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.removePrefix("```")
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.removeSuffix("```")
        }
        return trimmed.trim()
    }

    private fun <T> mapErrorToAiResult(e: Exception): AiResult<T> {
        return when (e) {
            is UnknownHostException -> AiResult.Error(
                "Couldn't connect right now. Please check your internet and try again.",
                e
            )
            is SocketTimeoutException -> AiResult.Error(
                "Lumen request timed out. Please try again in a moment.",
                e
            )
            is IOException -> AiResult.Error(
                "Network communication failed. Please check your connection.",
                e
            )
            else -> {
                val msg = e.message ?: ""
                when {
                    msg.contains("429") -> AiResult.Error(
                        "Lumen is experiencing high demand. Please wait a moment and try again.",
                        e
                    )
                    msg.contains("403") || msg.contains("API_KEY_INVALID") -> AiResult.Error(
                        "Lumen service configuration error. Please try again later.",
                        e
                    )
                    else -> AiResult.Error(
                        "Something went wrong while processing that. Please try again.",
                        e
                    )
                }
            }
        }
    }
}
