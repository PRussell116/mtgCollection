package azuroprod.mtgcollectionmanager.screens.addCards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddCardsUiState(
    val searchQuery: String = "",
    val searchResults: List<CollectionCard> = emptyList(),
    val cardItems: List<CollectionCard> = emptyList()
) {
    val selectedCount: Int
        get() = cardItems.sumOf { it.count }
}

@HiltViewModel
class AddCardsViewModel @Inject constructor(
    private val cardRepository: CardRepository,
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddCardsUiState())
    val uiState: StateFlow<AddCardsUiState> = _uiState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            if (query.isNotBlank()) {
                try {
                    val response = cardRepository.searchCards(query)
                    val results = response.data.map { card ->
                        val priceVal = card.prices?.usd?.toDoubleOrNull() ?: 0.0
                        CollectionCard(
                            name = card.name,
                            scryfallId = card.id,
                            count = 0,
                            img = card.imageUris?.artCrop ?: "",
                            priceWhenAddedUSD = priceVal,
                            setName = card.setName,
                            setUri = card.setUri
                        )
                    }
                    _uiState.update { it.copy(searchResults = results) }
                } catch (e: Exception) {
                    // Handle search error if needed
                }
            } else {
                _uiState.update { it.copy(searchResults = emptyList()) }
            }
        }
    }

    fun addOrUpdateCard(cardName: String, quantity: Int) {
        _uiState.update { state ->
            val cardToAdd = state.searchResults.find { it.name == cardName }
                ?: state.cardItems.find { it.name == cardName }
                ?: return@update state

            val newQty = quantity.coerceAtLeast(1)
            val existingIndex = state.cardItems.indexOfFirst { it.name == cardName }

            val updatedList = if (existingIndex >= 0) {
                state.cardItems.mapIndexed { index, item ->
                    if (index == existingIndex) item.copy(count = newQty) else item
                }
            } else {
                listOf(cardToAdd.copy(count = newQty)) + state.cardItems
            }
            state.copy(cardItems = updatedList)
        }
    }

    fun updateQuantity(cardName: String, newQuantity: Int) {
        _uiState.update { state ->
            val qty = newQuantity.coerceAtLeast(0)
            if (qty == 0) {
                val filtered = state.cardItems.filter { it.name != cardName }
                return@update state.copy(cardItems = filtered)
            }

            val existingItem = state.cardItems.find { it.name == cardName } ?: return@update state
            val updatedItem = existingItem.copy(count = qty)

            val filteredList = state.cardItems.filter { it.name != cardName }
            val newList = listOf(updatedItem) + filteredList

            state.copy(cardItems = newList)
        }
    }

    fun clearSelection() {
        _uiState.update { state ->
            state.copy(cardItems = emptyList())
        }
    }

    fun addCardsToCollection(cards: List<CollectionCard>) {
        viewModelScope.launch {
            collectionRepository.addCards(cards)
        }
    }
}
