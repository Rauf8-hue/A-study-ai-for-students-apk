package com.example.ui.screens.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.AiResult
import com.example.domain.models.StudyPlan
import com.example.domain.models.StudyTask
import com.example.domain.repository.AiRepository
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlannerUiState(
    val examTarget: String = "Upcoming Semester Exams",
    val subjects: String = "Physics, Chemistry, Mathematics",
    val hoursPerDay: Int = 4,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null,
    val selectedPlan: StudyPlan? = null
)

class PlannerViewModel(
    private val aiRepository: AiRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    val savedPlans: StateFlow<List<StudyPlan>> = studyRepository.getAllStudyPlans()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    fun updateExamTarget(target: String) {
        _uiState.value = _uiState.value.copy(examTarget = target)
    }

    fun updateSubjects(subjects: String) {
        _uiState.value = _uiState.value.copy(subjects = subjects)
    }

    fun updateHoursPerDay(hours: Int) {
        _uiState.value = _uiState.value.copy(hoursPerDay = hours)
    }

    fun generatePlan() {
        val current = _uiState.value
        if (current.subjects.isBlank()) return

        viewModelScope.launch {
            _uiState.value = current.copy(isGenerating = true, errorMessage = null)

            when (val result = aiRepository.generateStudyPlan(
                subjects = current.subjects,
                examDate = current.examTarget,
                hoursPerDay = current.hoursPerDay.toFloat(),
                difficultTopics = current.subjects
            )) {
                is AiResult.Success -> {
                    val defaultTasks = listOf(
                        StudyTask(id = 1, planId = 0, title = "Deep Concept Sprint: ${current.subjects.split(",").firstOrNull()?.trim() ?: "Core Subject"}", timeSlot = "Morning (9:00 AM - 11:00 AM)"),
                        StudyTask(id = 2, planId = 0, title = "Practice Numericals & Problem Solving", timeSlot = "Afternoon (2:00 PM - 3:30 PM)"),
                        StudyTask(id = 3, planId = 0, title = "Active Recall & Flashcard Revision", timeSlot = "Evening (6:00 PM - 7:00 PM)"),
                        StudyTask(id = 4, planId = 0, title = "Quick Lumen Quiz & Error Log Review", timeSlot = "Night (9:00 PM - 9:30 PM)")
                    )

                    val plan = StudyPlan(
                        title = "${current.examTarget} Plan",
                        subjects = current.subjects,
                        examDate = "Next Month",
                        hoursPerDay = current.hoursPerDay.toFloat(),
                        planMarkdown = result.data,
                        tasks = defaultTasks
                    )

                    val id = studyRepository.saveStudyPlan(plan)
                    _uiState.value = current.copy(
                        isGenerating = false,
                        selectedPlan = plan.copy(id = id)
                    )
                }
                is AiResult.Error -> {
                    _uiState.value = current.copy(
                        isGenerating = false,
                        errorMessage = result.message
                    )
                }
                AiResult.Loading -> {}
            }
        }
    }

    fun selectPlan(plan: StudyPlan) {
        _uiState.value = _uiState.value.copy(selectedPlan = plan)
    }

    fun toggleTask(taskId: Long) {
        val currentPlan = _uiState.value.selectedPlan ?: return
        val updatedTasks = currentPlan.tasks.map {
            if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it
        }
        val updatedPlan = currentPlan.copy(tasks = updatedTasks)
        _uiState.value = _uiState.value.copy(selectedPlan = updatedPlan)

        viewModelScope.launch {
            studyRepository.saveStudyPlan(updatedPlan)
        }
    }

    fun deletePlan(id: Long) {
        viewModelScope.launch {
            studyRepository.deleteStudyPlan(id)
            if (_uiState.value.selectedPlan?.id == id) {
                _uiState.value = _uiState.value.copy(selectedPlan = null)
            }
        }
    }

    fun closePlanDetail() {
        _uiState.value = _uiState.value.copy(selectedPlan = null)
    }

    companion object {
        fun provideFactory(
            aiRepository: AiRepository,
            studyRepository: StudyRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PlannerViewModel(aiRepository, studyRepository) as T
            }
        }
    }
}
