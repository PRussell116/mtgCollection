package azuroprod.mtgcollectionmanager.repositories.collectionRepository

import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.database.CollectionDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.round

class CollectionRepositoryImpl(
    private val collectionDao: CollectionDao
): CollectionRepository {

    private val _cardsInCollection: MutableStateFlow<List<CollectionCard>> = MutableStateFlow(emptyList())

    override val cardsInCollection = _cardsInCollection.asStateFlow()
    override suspend fun getAllCards(): List<CollectionCard> {
        val allCards = collectionDao.getAll()
        _cardsInCollection.update { allCards }
        return allCards
    }

    override suspend fun addCard(card: CollectionCard) {
        collectionDao.insertCard(card)
        getAllCards()
    }

    override suspend fun addCards(cards: List<CollectionCard>) {
        collectionDao.insertCards(cards)
        getAllCards()

    }


    override suspend fun getNumberOfCards(): Int {
        return collectionDao.getNumberOfCards()
    }

    override suspend fun getTotalValueOfCardsUSD(): Double {
        val total = collectionDao.getTotalCollectionValue()
        return round(total * 100.0) / 100.0
    }

    init {
        CoroutineScope(Dispatchers.IO).launch {
            _cardsInCollection.update {
                getAllCards()
            }
        }
    }
}
