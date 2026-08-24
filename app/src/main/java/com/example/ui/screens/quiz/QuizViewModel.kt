package com.example.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.AiResult
import com.example.domain.models.Quiz
import com.example.domain.models.QuizQuestion
import com.example.domain.repository.AiRepository
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QuizUiState(
    val topic: String = "",
    val difficulty: String = "Medium",
    val questionCount: Int = 5,
    val isGenerating: Boolean = false,
    val activeQuestions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOptions: Map<Int, Int> = emptyMap(), // questionIndex -> optionIndex
    val isQuizFinished: Boolean = false,
    val finalScore: Int = 0,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

class QuizViewModel(
    private val aiRepository: AiRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun updateTopic(topic: String) {
        _uiState.value = _uiState.value.copy(topic = topic)
    }

    fun updateDifficulty(difficulty: String) {
        _uiState.value = _uiState.value.copy(difficulty = difficulty)
    }

    fun updateQuestionCount(count: Int) {
        _uiState.value = _uiState.value.copy(questionCount = count)
    }

    fun generateQuiz() {
        val current = _uiState.value
        if (current.topic.isBlank()) return

        viewModelScope.launch {
            _uiState.value = current.copy(
                isGenerating = true,
                errorMessage = null,
                activeQuestions = emptyList(),
                isQuizFinished = false,
                selectedOptions = emptyMap(),
                isSaved = false
            )

            when (val result = aiRepository.generateQuiz(current.topic, current.difficulty, current.questionCount)) {
                is AiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        activeQuestions = result.data,
                        currentQuestionIndex = 0,
                        isQuizFinished = false
                    )
                }
                is AiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        errorMessage = result.message
                    )
                }
                AiResult.Loading -> {}
            }
        }
    }

    fun selectOption(questionIndex: Int, optionIndex: Int) {
        val current = _uiState.value
        val updatedMap = current.selectedOptions.toMutableMap()
        updatedMap[questionIndex] = optionIndex
        _uiState.value = current.copy(selectedOptions = updatedMap)
    }

    fun nextQuestion() {
        val current = _uiState.value
        if (current.currentQuestionIndex + 1 < current.activeQuestions.size) {
            _uiState.value = current.copy(currentQuestionIndex = current.currentQuestionIndex + 1)
        } else {
            finishQuiz()
        }
    }

    fun prevQuestion() {
        val current = _uiState.value
        if (current.currentQuestionIndex > 0) {
            _uiState.value = current.copy(currentQuestionIndex = current.currentQuestionIndex - 1)
        }
    }

    fun finishQuiz() {
        val current = _uiState.value
        var score = 0
        current.activeQuestions.forEachIndexed { index, question ->
            val selected = current.selectedOptions[index]
            if (selected == question.correctIndex) {
                score++
            }
        }

        _uiState.value = current.copy(
            isQuizFinished = true,
            finalScore = score
        )

        // Automatically save result to repository
        viewModelScope.launch {
            val answeredQuestions = current.activeQuestions.mapIndexed { index, q ->
                q.copy(selectedOption = current.selectedOptions[index])
            }
            val quiz = Quiz(
                topic = current.topic,
                difficulty = current.difficulty,
                score = score,
                totalQuestions = current.activeQuestions.size,
                questions = answeredQuestions
            )
            studyRepository.saveQuizResult(quiz)
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }

    fun resetQuiz() {
        _uiState.value = QuizUiState()
    }

    companion object {
        fun provideFactory(
            aiRepository: AiRepository,
            studyRepository: StudyRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return QuizViewModel(aiRepository, studyRepository) as T
            }
        }
    }
}
