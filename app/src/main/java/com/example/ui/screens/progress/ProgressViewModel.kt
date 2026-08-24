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

enum class StudentMasteryLevel(val title: String, val badge: String, val minAccuracy: Int) {
    BEGINNER("Beginner Scholar", "🌱", 0),
    IMPROVING("Active Learner", "📈", 35),
    GOOD("Proficient Student", "⭐", 55),
    ADVANCED("Advanced Scholar", "🚀", 70),
    EXCELLENT("Honor Roll", "🏆", 85),
    MASTER("Academic Master", "👑", 95)
}

data class ProgressUiState(
    val profile: UserProfile = UserProfile(),
    val quizzes: List<Quiz> = emptyList(),
    val averageQuizScorePercent: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val totalQuizzesCompleted: Int = 0,
    val masteryLevel: StudentMasteryLevel = StudentMasteryLevel.GOOD,
    val motivationalFeedback: String = "Keep up your daily revision to unlock the next scholar tier!",
    val weeklyGoalProgress: Float = 0.75f,
    val strongTopics: List<String> = emptyList(),
    val weakTopics: List<String> = emptyList()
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
        val avgScore = if (totalQ > 0) ((correctQ.toFloat() / totalQ) * 100).toInt() else 80

        val level = when {
            avgScore >= 95 -> StudentMasteryLevel.MASTER
            avgScore >= 85 -> StudentMasteryLevel.EXCELLENT
            avgScore >= 70 -> StudentMasteryLevel.ADVANCED
            avgScore >= 55 -> StudentMasteryLevel.GOOD
            avgScore >= 35 -> StudentMasteryLevel.IMPROVING
            else -> StudentMasteryLevel.BEGINNER
        }

        val feedback = when (level) {
            StudentMasteryLevel.MASTER -> "Outstanding performance! You are demonstrating master-level grasp across all subjects."
            StudentMasteryLevel.EXCELLENT -> "Excellent exam accuracy! Focus on speed and tough numericals for a 100% score."
            StudentMasteryLevel.ADVANCED -> "Great consistency! Your foundation is strong—keep tackling advanced mock questions."
            StudentMasteryLevel.GOOD -> "Good momentum! Spend extra time reviewing formulas and key definitions."
            StudentMasteryLevel.IMPROVING -> "You're making steady gains! Regular 15-minute daily flashcard drills will boost retention."
            StudentMasteryLevel.BEGINNER -> "Welcome to your study journey! Complete daily quizzes to build your streak and mastery."
        }

        val strong = if (quizzes.isNotEmpty()) {
            quizzes.filter { (it.score.toFloat() / it.totalQuestions.coerceAtLeast(1)) >= 0.75f }
                .map { it.topic }
                .distinct()
                .take(4)
        } else {
            listOf("Physics: Laws of Motion", "Chemistry: Chemical Bonding")
        }

        val weak = if (quizzes.isNotEmpty()) {
            quizzes.filter { (it.score.toFloat() / it.totalQuestions.coerceAtLeast(1)) < 0.6f }
                .map { it.topic }
                .distinct()
                .take(3)
        } else {
            listOf("Calculus Integrals", "Organic Reactions")
        }

        ProgressUiState(
            profile = profile,
            quizzes = quizzes,
            averageQuizScorePercent = avgScore,
            totalQuestionsAnswered = totalQ,
            totalQuizzesCompleted = quizzes.size,
            masteryLevel = level,
            motivationalFeedback = feedback,
            weeklyGoalProgress = (profile.streakDays.toFloat() / 7f).coerceIn(0.15f, 1f),
            strongTopics = strong,
            weakTopics = weak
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
