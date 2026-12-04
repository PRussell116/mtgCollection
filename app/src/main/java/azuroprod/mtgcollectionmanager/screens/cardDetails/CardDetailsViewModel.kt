package azuroprod.mtgcollectionmanager.screens.cardDetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    private val cardId: String? = savedStateHandle["cardId"]

    private val _uiState = MutableStateFlow(CardDetailsUiState(
        art = "",
        title = "",
        typeLine = "",
        selectedSet = "",
        setDetails = "",
        sets = emptyList(),
        numberOfCopiesInCollection = 0,
        deckName = "",
        estimatedValueUSD = 0.0,
        isFavorite = false,
    ))
    val uiState: StateFlow<CardDetailsUiState> = _uiState.asStateFlow()

    init {
        if (!cardId.isNullOrEmpty()) {
            loadCardById(cardId)
        }
    }

    private fun loadCardById(id: String) {
        viewModelScope.launch {
            val card = cardRepository.getCardById(id)
            _uiState.update { currentState ->
                currentState.copy(
                    title = card.name,
                    art = card.imageUris?.png ?: card.imageUris?.large ?: "",
                    numberOfCopiesInCollection = 0,
                    estimatedValueUSD = (card.prices?.usdFoil?.toDoubleOrNull()?:card.prices?.usd?.toDoubleOrNull())?:0.0,
                    selectedSet = card.setName ?: "Unknown set",
                    typeLine = card.typeLine?:""
                )
            }
        }
    }

    fun updateQuantity(newQuantity: Int) {
        _uiState.update { it.copy(numberOfCopiesInCollection = newQuantity.coerceAtLeast(0)) }
    }

    fun toggleFavorite() {
        _uiState.update { it.copy(isFavorite = !it.isFavorite) }
    }

    fun selectSet(setName: String) {
        _uiState.update { it.copy(selectedSet = setName) }
    }
}
