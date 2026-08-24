package com.example.domain.repository

import com.example.domain.models.VoiceState
import kotlinx.coroutines.flow.StateFlow

interface VoiceRepository {
    val voiceState: StateFlow<VoiceState>
    val recognizedText: StateFlow<String>
    val isTtsSpeaking: StateFlow<Boolean>

    fun startListening(onResult: (String) -> Unit, onError: (String) -> Unit)
    fun stopListening()
    fun speak(text: String, onComplete: (() -> Unit)? = null)
    fun stopSpeaking()
    fun shutdown()
}
