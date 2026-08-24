package com.example.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.FlashcardDeck
import com.example.domain.models.NoteSummary
import com.example.domain.models.Quiz
import com.example.domain.models.StudyPlan
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val notes: List<NoteSummary> = emptyList(),
    val decks: List<FlashcardDeck> = emptyList(),
    val quizzes: List<Quiz> = emptyList(),
    val plans: List<StudyPlan> = emptyList(),
    val selectedTab: Int = 0, // 0: Notes, 1: Flashcards, 2: Quizzes, 3: Plans
    val searchQuery: String = "",
    val activeNoteDetail: NoteSummary? = null
)

private data class RepoData(
    val notes: List<NoteSummary>,
    val decks: List<FlashcardDeck>,
    val quizzes: List<Quiz>,
    val plans: List<StudyPlan>
)

class LibraryViewModel(
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0)
    private val _searchQuery = MutableStateFlow("")
    private val _activeNoteDetail = MutableStateFlow<NoteSummary?>(null)

    private val repositoryData = combine(
        studyRepository.getAllNotes(),
        studyRepository.getAllDecks(),
        studyRepository.getAllQuizzes(),
        studyRepository.getAllStudyPlans()
    ) { notes, decks, quizzes, plans ->
        RepoData(notes, decks, quizzes, plans)
    }

    private val localFilters = combine(
        _selectedTab,
        _searchQuery,
        _activeNoteDetail
    ) { tab, query, activeNote ->
        Triple(tab, query, activeNote)
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        repositoryData,
        localFilters
    ) { (notes, decks, quizzes, plans), (tab, query, activeNote) ->
        val filteredNotes = if (query.isBlank()) notes else notes.filter {
            it.title.contains(query, ignoreCase = true) || it.formattedResult.contains(query, ignoreCase = true)
        }
        val filteredDecks = if (query.isBlank()) decks else decks.filter {
            it.title.contains(query, ignoreCase = true) || it.subject.contains(query, ignoreCase = true)
        }
        val filteredQuizzes = if (query.isBlank()) quizzes else quizzes.filter {
            it.topic.contains(query, ignoreCase = true)
        }
        val filteredPlans = if (query.isBlank()) plans else plans.filter {
            it.title.contains(query, ignoreCase = true) || it.subjects.contains(query, ignoreCase = true)
        }

        LibraryUiState(
            notes = filteredNotes,
            decks = filteredDecks,
            quizzes = filteredQuizzes,
            plans = filteredPlans,
            selectedTab = tab,
            searchQuery = query,
            activeNoteDetail = activeNote
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState()
    )

    fun setTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun viewNote(note: NoteSummary) {
        _activeNoteDetail.value = note
    }

    fun closeNoteDetail() {
        _activeNoteDetail.value = null
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            studyRepository.deleteNote(id)
            if (_activeNoteDetail.value?.id == id) {
                _activeNoteDetail.value = null
            }
        }
    }

    fun deleteDeck(id: Long) {
        viewModelScope.launch {
            studyRepository.deleteDeck(id)
        }
    }

    fun deleteQuiz(id: Long) {
        viewModelScope.launch {
            studyRepository.deleteQuizResult(id)
        }
    }

    companion object {
        fun provideFactory(studyRepository: StudyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LibraryViewModel(studyRepository) as T
                }
            }
    }
}
