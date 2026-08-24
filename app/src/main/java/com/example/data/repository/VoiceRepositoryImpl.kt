package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.domain.models.VoiceState
import com.example.domain.repository.VoiceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class VoiceRepositoryImpl(
    private val context: Context
) : VoiceRepository, TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(Dispatchers.Main)

    private val _voiceState = MutableStateFlow(VoiceState.IDLE)
    override val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    private val _recognizedText = MutableStateFlow("")
    override val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isTtsSpeaking = MutableStateFlow(false)
    override val isTtsSpeaking: StateFlow<Boolean> = _isTtsSpeaking.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsInitialized = false

    private var currentOnResult: ((String) -> Unit)? = null
    private var currentOnError: ((String) -> Unit)? = null
    private var onSpeechCompleteCallback: (() -> Unit)? = null

    init {
        try {
            textToSpeech = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            // Safe fallback if TTS service not available
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsInitialized = true
            textToSpeech?.language = Locale.getDefault()
            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    scope.launch {
                        _isTtsSpeaking.value = true
                        _voiceState.value = VoiceState.SPEAKING
                    }
                }

                override fun onDone(utteranceId: String?) {
                    scope.launch {
                        _isTtsSpeaking.value = false
                        _voiceState.value = VoiceState.IDLE
                        onSpeechCompleteCallback?.invoke()
                    }
                }

                override fun onError(utteranceId: String?) {
                    scope.launch {
                        _isTtsSpeaking.value = false
                        _voiceState.value = VoiceState.IDLE
                    }
                }
            })
        }
    }

    override fun startListening(onResult: (String) -> Unit, onError: (String) -> Unit) {
        currentOnResult = onResult
        currentOnError = onError

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _voiceState.value = VoiceState.ERROR
            onError("Speech recognition is not available on this device.")
            return
        }

        try {
            stopSpeaking()
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _voiceState.value = VoiceState.LISTENING
                    }

                    override fun onBeginningOfSpeech() {
                        _voiceState.value = VoiceState.LISTENING
                    }

                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _voiceState.value = VoiceState.PROCESSING
                    }

                    override fun onError(error: Int) {
                        _voiceState.value = VoiceState.ERROR
                        currentOnError?.invoke("Could not capture voice. Try speaking again.")
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull() ?: ""
                        _recognizedText.value = spoken
                        _voiceState.value = VoiceState.PROCESSING
                        if (spoken.isNotBlank()) {
                            currentOnResult?.invoke(spoken)
                        } else {
                            currentOnError?.invoke("Didn't catch that. Please try again.")
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val partial = matches?.firstOrNull() ?: ""
                        if (partial.isNotBlank()) {
                            _recognizedText.value = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _voiceState.value = VoiceState.ERROR
            onError("Microphone error: ${e.message}")
        }
    }

    override fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            _voiceState.value = VoiceState.IDLE
        } catch (_: Exception) {}
    }

    override fun speak(text: String, onComplete: (() -> Unit)?) {
        if (!isTtsInitialized || textToSpeech == null) {
            onComplete?.invoke()
            return
        }

        stopSpeaking()
        onSpeechCompleteCallback = onComplete

        // Strip markdown asterisks and headers for clean speech output
        val cleanText = text
            .replace("#", "")
            .replace("*", "")
            .replace("`", "")
            .trim()

        val params = Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "lumen_speech_${System.currentTimeMillis()}")
        textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, "lumen_speech")
    }

    override fun stopSpeaking() {
        if (isTtsInitialized && textToSpeech != null) {
            textToSpeech?.stop()
            _isTtsSpeaking.value = false
            if (_voiceState.value == VoiceState.SPEAKING) {
                _voiceState.value = VoiceState.IDLE
            }
        }
    }

    override fun shutdown() {
        try {
            speechRecognizer?.destroy()
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (_: Exception) {}
    }
}
