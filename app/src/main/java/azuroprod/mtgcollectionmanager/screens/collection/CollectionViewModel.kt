package azuroprod.mtgcollectionmanager.screens.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import azuroprod.mtgcollectionmanager.database.Deck
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
import azuroprod.mtgcollectionmanager.repositories.deckRepository.DeckRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val cardRepository: CardRepository,
    private val deckRepository: DeckRepository,
    private val collectionRepository: CollectionRepository
) : ViewModel() {
    private val _collectionUiState = MutableStateFlow(
        CollectionUiState(
            decks = emptyList(),
            cardCount = 0,
            totalCardsValue = 0.0
        )
    )
    val collectionUiState: StateFlow<CollectionUiState> = _collectionUiState.asStateFlow()


    init {
        viewModelScope.launch {
            _collectionUiState.update { currentState ->
                currentState.copy(
                    decks = deckRepository.getAll()
                )
            }
        }

        viewModelScope.launch {
            deckRepository.deckCount.collectLatest {
                _collectionUiState.update { currentState ->
                    currentState.copy(
                        decks = deckRepository.getAll()
                    )
                }
            }
        }

        viewModelScope.launch {
            collectionRepository.cardsInCollection.collectLatest {
                val totalVal = collectionRepository.getTotalValueOfCardsUSD()
                val cardCount = collectionRepository.getNumberOfCards()
                _collectionUiState.update { currentState ->
                    currentState.copy(
                        cardCount = cardCount,
                        totalCardsValue = totalVal
                    )
                }
            }
        }

    }
    companion object {
        private const val TAG = "CollectionViewModel"
    }
}

data class CollectionUiState(
    val decks: List<Deck>,
    val cardCount: Int,
    val totalCardsValue: Double
)
