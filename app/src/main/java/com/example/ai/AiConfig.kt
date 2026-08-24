package com.example.ai

import com.example.BuildConfig

object AiConfig {
    /**
     * Current supported Gemini models
     */
    const val MODEL_FLASH = "gemini-3.5-flash"
    const val MODEL_PRO = "gemini-3.1-pro-preview"

    /**
     * Default model for conversation, notes, flashcards, quizzes, study planner
     */
    const val DEFAULT_MODEL = MODEL_FLASH

    /**
     * Model for complex math & homework step-by-step reasoning
     */
    const val REASONING_MODEL = MODEL_PRO

    /**
     * Read API key safely injected by Secrets plugin / BuildConfig
     */
    val apiKey: String
        get() = BuildConfig.GEMINI_API_KEY.trim()

    fun isConfigured(): Boolean {
        return apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY"
    }
}
