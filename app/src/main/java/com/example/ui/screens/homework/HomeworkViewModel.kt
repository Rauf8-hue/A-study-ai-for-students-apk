package com.example.ui.screens.homework

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.AiResult
import com.example.domain.models.NoteSummary
import com.example.domain.repository.AiRepository
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

data class HomeworkUiState(
    val subject: String = "Physics",
    val questionText: String = "",
    val imageBase64: String? = null,
    val solutionResult: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSavedToNotes: Boolean = false
)

class HomeworkViewModel(
    private val aiRepository: AiRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeworkUiState())
    val uiState: StateFlow<HomeworkUiState> = _uiState.asStateFlow()

    fun updateSubject(subject: String) {
        _uiState.value = _uiState.value.copy(subject = subject)
    }

    fun updateQuestionText(text: String) {
        _uiState.value = _uiState.value.copy(questionText = text)
    }

    fun setImage(bitmap: Bitmap?) {
        if (bitmap == null) {
            _uiState.value = _uiState.value.copy(imageBase64 = null)
            return
        }
        try {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
            val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            _uiState.value = _uiState.value.copy(imageBase64 = base64)
        } catch (_: Exception) {
            _uiState.value = _uiState.value.copy(imageBase64 = null)
        }
    }

    fun clearImage() {
        _uiState.value = _uiState.value.copy(imageBase64 = null)
    }

    fun solveProblem() {
        val current = _uiState.value
        if (current.questionText.isBlank() && current.imageBase64 == null) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                solutionResult = null,
                isSavedToNotes = false
            )

            val prompt = if (current.questionText.isNotBlank()) {
                current.questionText
            } else {
                "Please solve and explain the problem in this image in detail with step-by-step logic."
            }

            when (val result = aiRepository.solveHomework(prompt, current.subject, current.imageBase64)) {
                is AiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        solutionResult = result.data
                    )
                }
                is AiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                AiResult.Loading -> {}
            }
        }
    }

    fun saveSolutionAsNote() {
        val current = _uiState.value
        val solution = current.solutionResult ?: return

        viewModelScope.launch {
            val title = if (current.questionText.isNotBlank()) {
                current.questionText.take(35) + "..."
            } else {
                "${current.subject} Problem Solution"
            }

            studyRepository.saveNote(
                NoteSummary(
                    title = title,
                    originalText = current.questionText,
                    formattedResult = solution,
                    subject = current.subject
                )
            )
            _uiState.value = _uiState.value.copy(isSavedToNotes = true)
        }
    }

    fun reset() {
        _uiState.value = HomeworkUiState()
    }

    companion object {
        fun provideFactory(
            aiRepository: AiRepository,
            studyRepository: StudyRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeworkViewModel(aiRepository, studyRepository) as T
            }
        }
    }
}
