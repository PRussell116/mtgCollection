package azuroprod.mtgcollectionmanager.repositories.collectionRepository

import azuroprod.mtgcollectionmanager.database.CollectionCard
import kotlinx.coroutines.flow.StateFlow

interface CollectionRepository {
    suspend fun getAllCards(): List<CollectionCard>
    suspend fun addCard(card: CollectionCard)

    suspend fun addCards(cards: List<CollectionCard>)
    suspend fun getNumberOfCards(): Int
    suspend fun getTotalValueOfCardsUSD(): Double
    val cardsInCollection: StateFlow<List<CollectionCard>>
}