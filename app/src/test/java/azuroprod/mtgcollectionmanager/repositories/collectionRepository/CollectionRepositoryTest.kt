package azuroprod.mtgcollectionmanager.repositories.collectionRepository

import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.database.CollectionDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeCollectionDao : CollectionDao {
    private val cards = mutableListOf<CollectionCard>()

    override suspend fun getAll(): List<CollectionCard> = cards.toList()

    override suspend fun insertCard(card: CollectionCard) {
        cards.removeIf { it.id == card.id }
        cards.add(card)
    }

    override suspend fun insertCards(cards: List<CollectionCard>) {
        for (card in cards) {
            this.cards.removeIf { it.id == card.id }
            this.cards.add(card)
        }
    }

    override suspend fun deleteCard(card: CollectionCard) {
        cards.remove(card)
    }

    override suspend fun updateCard(card: CollectionCard) {
        val index = cards.indexOfFirst { it.id == card.id }
        if (index >= 0) cards[index] = card
    }

    override suspend fun getNumberOfCards(): Int = cards.sumOf { it.count }

    override suspend fun getTotalCollectionValue(): Double = cards.sumOf { it.priceWhenAddedUSD * it.count }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionRepositoryTest {

    private lateinit var fakeDao: FakeCollectionDao
    private lateinit var repository: CollectionRepositoryImpl
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        fakeDao = FakeCollectionDao()
        repository = CollectionRepositoryImpl(fakeDao)
    }

    @Test
    fun addCard_updatesRepositoryAndFlow() = runTest(testDispatcher) {
        val card = CollectionCard(id = 1, scryfallId = "card-1", name = "Black Lotus", count = 1, img = "lotus.jpg", priceWhenAddedUSD = 5000.0)
        repository.addCard(card)
        advanceUntilIdle()

        val allCards = repository.getAllCards()
        assertEquals(1, allCards.size)
        assertEquals("Black Lotus", allCards.first().name)
        assertEquals(1, repository.getNumberOfCards())
        assertEquals(5000.0, repository.getTotalValueOfCardsUSD(), 0.01)
        assertEquals(1, repository.cardsInCollection.value.size)
    }

    @Test
    fun addCards_insertsMultipleCards() = runTest(testDispatcher) {
        val cardList = listOf(
            CollectionCard(id = 1, scryfallId = "card-1", name = "Sol Ring", count = 2, img = "sol.jpg", priceWhenAddedUSD = 1.5),
            CollectionCard(id = 2, scryfallId = "card-2", name = "Atraxa", count = 1, img = "atraxa.jpg", priceWhenAddedUSD = 30.0)
        )
        repository.addCards(cardList)
        advanceUntilIdle()

        assertEquals(3, repository.getNumberOfCards()) // 2 + 1 = 3
        assertEquals(33.0, repository.getTotalValueOfCardsUSD(), 0.01) // (1.5*2) + (30*1) = 3 + 30 = 33
        assertEquals(2, repository.cardsInCollection.value.size)
    }

    @Test
    fun addCard_whenCardAlreadyExists_replacesOrUpdatesCard() = runTest(testDispatcher) {
        val cardInitial = CollectionCard(id = 1, scryfallId = "card-1", name = "Lightning Bolt", count = 2, img = "bolt.jpg", priceWhenAddedUSD = 1.0)
        repository.addCard(cardInitial)
        advanceUntilIdle()

        val cardUpdated = CollectionCard(id = 1, scryfallId = "card-1", name = "Lightning Bolt", count = 4, img = "bolt.jpg", priceWhenAddedUSD = 1.25)
        repository.addCard(cardUpdated)
        advanceUntilIdle()

        val allCards = repository.getAllCards()
        assertEquals(1, allCards.size)
        assertEquals(4, repository.getNumberOfCards())
        assertEquals(5.0, repository.getTotalValueOfCardsUSD(), 0.01) // 4 * 1.25 = 5.0
    }
}
