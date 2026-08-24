package com.example.ui.screens.flashcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.models.AiResult
import com.example.domain.models.Flashcard
import com.example.domain.models.FlashcardDeck
import com.example.domain.repository.AiRepository
import com.example.domain.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FlashcardsUiState(
    val decks: List<FlashcardDeck> = emptyList(),
    val isCreatingDeck: Boolean = false,
    val selectedDeck: FlashcardDeck? = null,
    val currentCards: List<Flashcard> = emptyList(),
    val currentCardIndex: Int = 0,
    val isCardFlipped: Boolean = false,
    val isLoadingAi: Boolean = false,
    val errorMessage: String? = null
)

class FlashcardsViewModel(
    private val aiRepository: AiRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    val decks: StateFlow<List<FlashcardDeck>> = studyRepository.getAllDecks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(FlashcardsUiState())
    val uiState: StateFlow<FlashcardsUiState> = _uiState.asStateFlow()

    fun generateDeckWithAi(topic: String, subject: String, count: Int = 6) {
        if (topic.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoadingAi = true,
                errorMessage = null
            )

            when (val result = aiRepository.generateFlashcards(topic, count)) {
                is AiResult.Success -> {
                    val cards = result.data
                    val deckTitle = topic.take(30).trim()
                    val deckId = studyRepository.createDeckWithCards(deckTitle, subject, cards)

                    _uiState.value = _uiState.value.copy(
                        isLoadingAi = false,
                        isCreatingDeck = false
                    )
                }
                is AiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoadingAi = false,
                        errorMessage = result.message
                    )
                }
                AiResult.Loading -> {}
            }
        }
    }

    fun selectDeckForReview(deck: FlashcardDeck) {
        viewModelScope.launch {
            studyRepository.getCardsForDeck(deck.id).collect { cards ->
                _uiState.value = _uiState.value.copy(
                    selectedDeck = deck,
                    currentCards = cards,
                    currentCardIndex = 0,
                    isCardFlipped = false
                )
            }
        }
    }

    fun flipCard() {
        _uiState.value = _uiState.value.copy(
            isCardFlipped = !_uiState.value.isCardFlipped
        )
    }

    fun markCardMastery(isMastered: Boolean) {
        val current = _uiState.value
        val card = current.currentCards.getOrNull(current.currentCardIndex) ?: return

        viewModelScope.launch {
            studyRepository.updateCardMastery(card.copy(isMastered = isMastered))

            // Move to next card
            val nextIndex = current.currentCardIndex + 1
            _uiState.value = current.copy(
                currentCardIndex = nextIndex,
                isCardFlipped = false
            )
        }
    }

    fun deleteDeck(deckId: Long) {
        viewModelScope.launch {
            studyRepository.deleteDeck(deckId)
            if (_uiState.value.selectedDeck?.id == deckId) {
                _uiState.value = _uiState.value.copy(selectedDeck = null, currentCards = emptyList())
            }
        }
    }

    fun exitReview() {
        _uiState.value = _uiState.value.copy(
            selectedDeck = null,
            currentCards = emptyList(),
            currentCardIndex = 0,
            isCardFlipped = false
        )
    }

    companion object {
        fun provideFactory(
            aiRepository: AiRepository,
            studyRepository: StudyRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FlashcardsViewModel(aiRepository, studyRepository) as T
            }
        }
    }
}
