package com.example.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.NoteSummary
import com.example.domain.models.Quiz
import com.example.domain.models.UserProfile
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val profile: UserProfile = UserProfile(),
    val recentNotes: List<NoteSummary> = emptyList(),
    val recentQuizzes: List<Quiz> = emptyList(),
    val dailyTip: String = "Break large math theorems into bite-sized analogies. Lumen's here to help!"
)

class HomeViewModel(
    private val studyRepository: StudyRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        studyRepository.getUserProfile(),
        studyRepository.getAllNotes(),
        studyRepository.getAllQuizzes()
    ) { profile, notes, quizzes ->
        val tips = listOf(
            "Active recall beats re-reading notes 10 to 1. Try a flashcard session today!",
            "Study in 25-minute sprints with 5-minute pauses to keep focus razor sharp.",
            "Ask Lumen about any tricky equation — we'll break it down step-by-step.",
            "Physics and Math are mostly patterns. Once you spot the rhythm, it clicks.",
            "Revision within 24 hours locks in 80% more concepts permanently."
        )
        HomeUiState(
            profile = profile,
            recentNotes = notes.take(3),
            recentQuizzes = quizzes.take(3),
            dailyTip = tips.random()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    companion object {
        fun provideFactory(studyRepository: StudyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(studyRepository) as T
                }
            }
    }
}
