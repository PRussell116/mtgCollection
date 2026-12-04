package azuroprod.mtgcollectionmanager.screens.cardDetails

data class CardDetailsUiState(
    val art: String,
    val title: String,
    val typeLine: String,
    val selectedSet: String,
    val setDetails: String,
    val sets: List<String>,
    val numberOfCopiesInCollection: Int,
    val deckName: String?,
    val estimatedValueUSD: Double,
    val isFavorite: Boolean
)
