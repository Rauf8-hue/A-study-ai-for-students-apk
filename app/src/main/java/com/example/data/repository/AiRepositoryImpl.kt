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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AiRepositoryImpl(
    private val apiService: GeminiApiService = GeminiClient.apiService
) : AiRepository {

    private suspend fun <T> executeWithRetry(
        times: Int = 2,
        initialDelayMs: Long = 600,
        block: suspend () -> T
    ): T {
        var currentDelay = initialDelayMs
        repeat(times - 1) {
            try {
                return block()
            } catch (e: Exception) {
                if (e is UnknownHostException || e.message?.contains("400") == true || e.message?.contains("403") == true) {
                    throw e
                }
                delay(currentDelay)
                currentDelay *= 2
            }
        }
        return block()
    }

    override suspend fun generateChatReply(
        history: List<Pair<String, String>>,
        userMessage: String,
        imageBase64: String?
    ): AiResult<String> = withContext(Dispatchers.IO) {
        val apiKey = AiConfig.apiKey
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiResult.Error("Please set your Gemini API key in Settings.")
        }

        try {
            val contentList = mutableListOf<ContentDto>()

            // Append recent history turns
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

            // Current turn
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
                    temperature = 0.5f,
                    topP = 0.95f
                )
            )

            val response = executeWithRetry {
                apiService.generateContent(
                    model = AiConfig.DEFAULT_MODEL,
                    apiKey = apiKey,
                    request = request
                )
            }

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Something went wrong. Please wait a moment.")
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
            return@withContext AiResult.Error("Please set your Gemini API key in Settings.")
        }

        try {
            val parts = mutableListOf<PartDto>()
            val prompt = LumenPrompts.buildHomeworkPrompt(problemText, subject)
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
                    temperature = 0.3f,
                    topP = 0.9f
                )
            )

            val response = executeWithRetry {
                apiService.generateContent(
                    model = AiConfig.REASONING_MODEL,
                    apiKey = apiKey,
                    request = request
                )
            }

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Something went wrong. Please wait a moment.")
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
            return@withContext AiResult.Error("Please set your Gemini API key in Settings.")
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
                generationConfig = GenerationConfigDto(
                    temperature = 0.4f,
                    topP = 0.9f
                )
            )

            val response = executeWithRetry {
                apiService.generateContent(
                    model = AiConfig.DEFAULT_MODEL,
                    apiKey = apiKey,
                    request = request
                )
            }

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Something went wrong. Please wait a moment.")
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
            return@withContext AiResult.Error("Please set your Gemini API key in Settings.")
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
                systemInstruction = ContentDto(
                    parts = listOf(PartDto(text = "You are a flashcard generator. Respond ONLY with valid JSON array."))
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.4f,
                    topP = 0.9f
                )
            )

            val response = executeWithRetry {
                apiService.generateContent(
                    model = AiConfig.DEFAULT_MODEL,
                    apiKey = apiKey,
                    request = request
                )
            }

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                val cleanedJson = cleanJsonString(reply)
                val flashcards = parseFlashcardsJson(cleanedJson)
                if (flashcards.isNotEmpty()) {
                    AiResult.Success(flashcards)
                } else {
                    AiResult.Error("Something went wrong. Please wait a moment.")
                }
            } else {
                AiResult.Error("Something went wrong. Please wait a moment.")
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
            return@withContext AiResult.Error("Please set your Gemini API key in Settings.")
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
                systemInstruction = ContentDto(
                    parts = listOf(PartDto(text = "You are an educational quiz generator. Output ONLY a valid JSON array of questions."))
                ),
                generationConfig = GenerationConfigDto(
                    temperature = 0.4f,
                    topP = 0.9f
                )
            )

            val response = executeWithRetry {
                apiService.generateContent(
                    model = AiConfig.DEFAULT_MODEL,
                    apiKey = apiKey,
                    request = request
                )
            }

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                val cleanedJson = cleanJsonString(reply)
                val questions = parseQuizJson(cleanedJson)
                if (questions.isNotEmpty()) {
                    AiResult.Success(questions)
                } else {
                    AiResult.Error("Something went wrong. Please wait a moment.")
                }
            } else {
                AiResult.Error("Something went wrong. Please wait a moment.")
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
            return@withContext AiResult.Error("Please set your Gemini API key in Settings.")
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
                generationConfig = GenerationConfigDto(
                    temperature = 0.4f,
                    topP = 0.9f
                )
            )

            val response = executeWithRetry {
                apiService.generateContent(
                    model = AiConfig.DEFAULT_MODEL,
                    apiKey = apiKey,
                    request = request
                )
            }

            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrBlank()) {
                AiResult.Success(reply.trim())
            } else {
                AiResult.Error("Something went wrong. Please wait a moment.")
            }
        } catch (e: Exception) {
            mapErrorToAiResult(e)
        }
    }

    private fun parseFlashcardsJson(jsonString: String): List<Flashcard> {
        val list = mutableListOf<Flashcard>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val q = obj.optString("question", "")
                val a = obj.optString("answer", "")
                if (q.isNotBlank() && a.isNotBlank()) {
                    list.add(Flashcard(question = q, answer = a))
                }
            }
        } catch (e: Exception) {
            // Fallback parsing if needed
        }
        return list
    }

    private fun parseQuizJson(jsonString: String): List<QuizQuestion> {
        val list = mutableListOf<QuizQuestion>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.optInt("id", i + 1)
                val question = obj.optString("question", "")
                val optionsArray = obj.optJSONArray("options")
                val optionsList = mutableListOf<String>()
                if (optionsArray != null) {
                    for (j in 0 until optionsArray.length()) {
                        optionsList.add(optionsArray.optString(j, ""))
                    }
                }
                val correctIndex = obj.optInt("correctIndex", 0)
                val explanation = obj.optString("explanation", "")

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
            // Fallback parsing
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
                "Please check your internet connection.",
                e
            )
            is SocketTimeoutException -> AiResult.Error(
                "Connection issue. Trying again...",
                e
            )
            is IOException -> AiResult.Error(
                "Connection issue. Please try again later.",
                e
            )
            else -> {
                AiResult.Error(
                    "Something went wrong. Please wait a moment.",
                    e
                )
            }
        }
    }
}
