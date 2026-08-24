package com.example.ai

import com.example.BuildConfig

object AiConfig {
    /**
     * Gemini models
     */
    const val MODEL_FLASH = "gemini-2.5-flash"
    const val MODEL_PRO = "gemini-2.5-pro"

    /**
     * Default model for conversation, notes, flashcards, quizzes, study planner
     */
    const val DEFAULT_MODEL = MODEL_FLASH

    /**
     * Model for complex math & homework step-by-step reasoning
     */
    const val REASONING_MODEL = MODEL_PRO

    /**
     * Dynamic provider for user-entered API key stored securely on device
     */
    var apiKeyProvider: () -> String = {
        try {
            BuildConfig.GEMINI_API_KEY.trim()
        } catch (_: Exception) {
            ""
        }
    }

    val apiKey: String
        get() = apiKeyProvider().trim()

    fun isConfigured(): Boolean {
        val key = apiKey
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY"
    }
}
