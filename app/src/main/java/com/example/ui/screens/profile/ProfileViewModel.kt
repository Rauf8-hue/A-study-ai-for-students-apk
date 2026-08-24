package com.example.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.UserProfile
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val studyRepository: StudyRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = studyRepository.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    fun updateProfile(
        name: String,
        grade: String,
        targetExam: String,
        language: String,
        dailyGoalMinutes: Int
    ) {
        viewModelScope.launch {
            val current = userProfile.value
            studyRepository.updateUserProfile(
                current.copy(
                    name = name,
                    grade = grade,
                    targetExam = targetExam,
                    languagePreference = language,
                    dailyStudyGoalMinutes = dailyGoalMinutes
                )
            )
        }
    }

    companion object {
        fun provideFactory(studyRepository: StudyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProfileViewModel(studyRepository) as T
                }
            }
    }
}
