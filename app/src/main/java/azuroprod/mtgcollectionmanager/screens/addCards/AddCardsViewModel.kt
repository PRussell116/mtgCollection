package azuroprod.mtgcollectionmanager.screens.addCards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddCardItem(
    val id: String,
    val name: String,
    val setInfo: String,
    val price: String,
    val img: String,
    val initialQuantity: Int = 0,
)

data class AddCardsUiState(
    val searchQuery: String = "",
    val searchResults: List<AddCardItem> = emptyList(),
    val cardItems: List<AddCardItem> = emptyList()
) {
    val selectedCount: Int
        get() = cardItems.sumOf { it.initialQuantity }
}

@HiltViewModel
class AddCardsViewModel @Inject constructor(
    private val cardRepository: CardRepository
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
                        AddCardItem(
                            id = card.id,
                            name = card.name,
                            setInfo = "Scryfall",
                            price = card.prices?.usd?.let { "$$it" } ?: "$0.00",
                            img = card.imageUris?.artCrop ?: "",
                            initialQuantity = 0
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

    fun addOrUpdateCard(cardId: String, quantity: Int) {
        _uiState.update { state ->
            val cardToAdd = state.searchResults.find { it.id == cardId }
                ?: state.cardItems.find { it.id == cardId }
                ?: return@update state

            val newQty = quantity.coerceAtLeast(1)
            val existingIndex = state.cardItems.indexOfFirst { it.id == cardId }

            val updatedList = if (existingIndex >= 0) {
                // Already in list: update quantity in-place (do NOT change position)
                state.cardItems.mapIndexed { index, item ->
                    if (index == existingIndex) item.copy(initialQuantity = newQty) else item
                }
            } else {
                // Newly added from search results: prepend to top (most recently added first)
                listOf(cardToAdd.copy(initialQuantity = newQty)) + state.cardItems
            }
            state.copy(cardItems = updatedList)
        }
    }

    fun updateQuantity(cardId: String, newQuantity: Int) {
        _uiState.update { state ->
            val qty = newQuantity.coerceAtLeast(0)
            if (qty == 0) {
                val filtered = state.cardItems.filter { it.id != cardId }
                return@update state.copy(cardItems = filtered)
            }

            // Update in-place (do NOT change position)
            val updated = state.cardItems.map { item ->
                if (item.id == cardId) item.copy(initialQuantity = qty) else item
            }
            state.copy(cardItems = updated)
        }
    }

    fun clearSelection() {
        _uiState.update { state ->
            state.copy(cardItems = emptyList())
        }
    }
}
