package com.example.ui.screens.notes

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

data class NotesUiState(
    val title: String = "",
    val subject: String = "Biology",
    val notesContent: String = "",
    val detailLevel: String = "Quick Summary",
    val summarizedResult: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

class NotesViewModel(
    private val aiRepository: AiRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateSubject(subject: String) {
        _uiState.value = _uiState.value.copy(subject = subject)
    }

    fun updateNotesContent(text: String) {
        _uiState.value = _uiState.value.copy(notesContent = text)
    }

    fun updateDetailLevel(level: String) {
        _uiState.value = _uiState.value.copy(detailLevel = level)
    }

    fun summarizeNotes() {
        val current = _uiState.value
        if (current.notesContent.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                summarizedResult = null,
                isSaved = false
            )

            when (val result = aiRepository.summarizeNotes(current.notesContent, current.detailLevel)) {
                is AiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        summarizedResult = result.data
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

    fun saveToLibrary() {
        val current = _uiState.value
        val result = current.summarizedResult ?: return

        viewModelScope.launch {
            val titleToSave = current.title.ifBlank {
                current.notesContent.lines().firstOrNull { it.isNotBlank() }?.take(30)
                    ?: "${current.subject} Summary"
            }

            studyRepository.saveNote(
                NoteSummary(
                    title = titleToSave,
                    originalText = current.notesContent,
                    formattedResult = result,
                    subject = current.subject
                )
            )
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }

    companion object {
        fun provideFactory(
            aiRepository: AiRepository,
            studyRepository: StudyRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotesViewModel(aiRepository, studyRepository) as T
            }
        }
    }
}
