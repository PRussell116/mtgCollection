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
                            setInfo = "TODO", //TODO set info
                            price = card.prices?.usd?.let { "$$it" } ?: "$0.00",
                            img = card.imageUris?.artCrop?:"",
                            initialQuantity = 0
                        )
                    }
                    if (results.isNotEmpty()) {
                        _uiState.update { it.copy(cardItems = results) }
                    }
                } catch (e: Exception) {
                    // Handle search error if needed
                }
            }
        }
    }

    fun updateQuantity(cardId: String, newQuantity: Int) {
        _uiState.update { state ->
            val updated = state.cardItems.map { item ->
                if (item.id == cardId) item.copy(initialQuantity = newQuantity.coerceAtLeast(0)) else item
            }
            state.copy(cardItems = updated)
        }
    }

    fun clearSelection() {
        _uiState.update { state ->
            val cleared = state.cardItems.map { it.copy(initialQuantity = 0) }
            state.copy(cardItems = cleared)
        }
    }
}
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
    val cardItems: List<AddCardItem> = listOf(
        AddCardItem("1", "Atraxa, Praetors’ Voice", "C16 · #28 · Mythic", "$33.00", "",1,),
        AddCardItem("2", "Sol Ring", "C16 · Uncommon", "$1.42", "",2),
        AddCardItem("3", "Rhystic Study", "PCY · Common", "$38.50", "",0),
        AddCardItem("4", "Arcane Signet", "ELD · Common", "$0.68","", 0)
    )
) {
    val selectedCount: Int
        get() = cardItems.sumOf { it.initialQuantity }
}