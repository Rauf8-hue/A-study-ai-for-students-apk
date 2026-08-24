package com.example.di

import android.content.Context
import com.example.ai.AiConfig
import com.example.data.local.LumenDatabase
import com.example.data.local.SecurePreferences
import com.example.data.remote.GeminiClient
import com.example.data.repository.AiRepositoryImpl
import com.example.data.repository.ChatRepositoryImpl
import com.example.data.repository.StudyRepositoryImpl
import com.example.data.repository.VoiceRepositoryImpl
import com.example.domain.repository.AiRepository
import com.example.domain.repository.ChatRepository
import com.example.domain.repository.StudyRepository
import com.example.domain.repository.VoiceRepository
import com.example.ui.sound.LumenSoundSystem

interface AppContainer {
    val securePreferences: SecurePreferences
    val soundSystem: LumenSoundSystem
    val aiRepository: AiRepository
    val chatRepository: ChatRepository
    val studyRepository: StudyRepository
    val voiceRepository: VoiceRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    override val securePreferences: SecurePreferences by lazy {
        SecurePreferences(context).also { prefs ->
            AiConfig.apiKeyProvider = { prefs.getApiKey() }
        }
    }

    override val soundSystem: LumenSoundSystem by lazy {
        LumenSoundSystem(securePreferences)
    }

    private val database: LumenDatabase by lazy {
        LumenDatabase.getDatabase(context)
    }

    override val aiRepository: AiRepository by lazy {
        AiRepositoryImpl(GeminiClient.apiService)
    }

    override val chatRepository: ChatRepository by lazy {
        ChatRepositoryImpl(database.chatDao())
    }

    override val studyRepository: StudyRepository by lazy {
        StudyRepositoryImpl(
            studyNoteDao = database.studyNoteDao(),
            flashcardDao = database.flashcardDao(),
            quizDao = database.quizDao(),
            studyPlanDao = database.studyPlanDao(),
            userProfileDao = database.userProfileDao()
        )
    }

    override val voiceRepository: VoiceRepository by lazy {
        VoiceRepositoryImpl(context)
    }
}
