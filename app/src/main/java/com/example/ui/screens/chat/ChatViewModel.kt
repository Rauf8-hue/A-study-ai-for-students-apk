package com.example.ui.screens.chat

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.AiResult
import com.example.domain.models.ChatMessage
import com.example.domain.models.MessageRole
import com.example.domain.repository.AiRepository
import com.example.domain.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val selectedImageBase64: String? = null,
    val errorMessage: String? = null
)

class ChatViewModel(
    private val aiRepository: AiRepository,
    private val chatRepository: ChatRepository,
    private val conversationId: Long = 1L
) : ViewModel() {

    private val _isGenerating = MutableStateFlow(false)
    private val _selectedImageBase64 = MutableStateFlow<String?>(null)
    val selectedImageBase64: StateFlow<String?> = _selectedImageBase64.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val uiState: StateFlow<ChatUiState> = combine(
        chatRepository.getMessages(conversationId),
        _isGenerating,
        _selectedImageBase64,
        _errorMessage
    ) { messages, isGenerating, selectedImage, error ->
        ChatUiState(
            messages = if (messages.isEmpty() && !isGenerating) {
                listOf(
                    ChatMessage(
                        id = -1,
                        conversationId = conversationId,
                        role = MessageRole.LUMEN,
                        text = "Hey there! I'm Lumen, your AI study buddy. Got a tough physics doubt, an essay outline to refine, or need a complex theorem explained simply? Let's tackle it!"
                    )
                )
            } else {
                messages
            },
            isGenerating = isGenerating,
            selectedImageBase64 = selectedImage,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChatUiState()
    )

    fun setImage(bitmap: Bitmap?) {
        if (bitmap == null) {
            _selectedImageBase64.value = null
            return
        }
        try {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
            val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            _selectedImageBase64.value = base64
        } catch (_: Exception) {
            _selectedImageBase64.value = null
        }
    }

    fun clearImage() {
        _selectedImageBase64.value = null
    }

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        val image = _selectedImageBase64.value
        if (trimmed.isEmpty() && image == null) return

        viewModelScope.launch {
            _errorMessage.value = null
            _isGenerating.value = true
            _selectedImageBase64.value = null

            // Save user message
            val userMsg = ChatMessage(
                conversationId = conversationId,
                role = MessageRole.USER,
                text = trimmed.ifEmpty { "Explain this image" },
                imageBase64 = image,
                timestamp = System.currentTimeMillis()
            )
            chatRepository.saveMessage(userMsg)

            // Gather history
            val currentList = uiState.value.messages.filter { it.id > 0 }
            val history = currentList.map {
                val roleStr = if (it.role == MessageRole.USER) "user" else "model"
                roleStr to it.text
            }

            // Call Gemini
            when (val result = aiRepository.generateChatReply(history, userMsg.text, image)) {
                is AiResult.Success -> {
                    val aiMsg = ChatMessage(
                        conversationId = conversationId,
                        role = MessageRole.LUMEN,
                        text = result.data,
                        timestamp = System.currentTimeMillis()
                    )
                    chatRepository.saveMessage(aiMsg)
                }
                is AiResult.Error -> {
                    _errorMessage.value = result.message
                    val errorMsg = ChatMessage(
                        conversationId = conversationId,
                        role = MessageRole.LUMEN,
                        text = result.message,
                        isError = true,
                        timestamp = System.currentTimeMillis()
                    )
                    chatRepository.saveMessage(errorMsg)
                }
                AiResult.Loading -> {}
            }
            _isGenerating.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            chatRepository.clearMessages(conversationId)
        }
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    companion object {
        fun provideFactory(
            aiRepository: AiRepository,
            chatRepository: ChatRepository,
            conversationId: Long = 1L
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChatViewModel(aiRepository, chatRepository, conversationId) as T
            }
        }
    }
}
