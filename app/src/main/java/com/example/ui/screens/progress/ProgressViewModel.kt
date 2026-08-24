package com.example.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.Quiz
import com.example.domain.models.UserProfile
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProgressUiState(
    val profile: UserProfile = UserProfile(),
    val quizzes: List<Quiz> = emptyList(),
    val averageQuizScorePercent: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val weeklyGoalProgress: Float = 0.75f
)

class ProgressViewModel(
    private val studyRepository: StudyRepository
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = combine(
        studyRepository.getUserProfile(),
        studyRepository.getAllQuizzes()
    ) { profile, quizzes ->
        val totalQ = quizzes.sumOf { it.totalQuestions }
        val correctQ = quizzes.sumOf { it.score }
        val avgScore = if (totalQ > 0) ((correctQ.toFloat() / totalQ) * 100).toInt() else 85

        ProgressUiState(
            profile = profile,
            quizzes = quizzes,
            averageQuizScorePercent = avgScore,
            totalQuestionsAnswered = totalQ,
            weeklyGoalProgress = (profile.streakDays.toFloat() / 7f).coerceIn(0.1f, 1f)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProgressUiState()
    )

    companion object {
        fun provideFactory(studyRepository: StudyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProgressViewModel(studyRepository) as T
                }
            }
    }
}
