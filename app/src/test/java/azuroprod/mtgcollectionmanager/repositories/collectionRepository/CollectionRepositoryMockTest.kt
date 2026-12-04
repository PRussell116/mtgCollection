package azuroprod.mtgcollectionmanager.repositories.collectionRepository

import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.database.CollectionDao
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionRepositoryMockTest {

    private val dao: CollectionDao = mockk(relaxed = true)
    private lateinit var repository: CollectionRepositoryImpl
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        coEvery { dao.getAll() } returns emptyList()
        coEvery { dao.getNumberOfCards() } returns 0
        coEvery { dao.getTotalCollectionValue() } returns 0.0

        repository = CollectionRepositoryImpl(dao)
    }

    @Test
    fun addCard_callsDaoInsertAndUpdatesFlow() = runTest(testDispatcher) {
        val card = CollectionCard(id = 1, scryfallId = "card-123", name = "Black Lotus", count = 1, img = "lotus.jpg", priceWhenAddedUSD = 5000.0)
        coEvery { dao.getAll() } returns listOf(card)
        coEvery { dao.getNumberOfCards() } returns 1
        coEvery { dao.getTotalCollectionValue() } returns 5000.0

        repository.addCard(card)
        advanceUntilIdle()

        coVerify { dao.insertCard(card) }
        assertEquals(1, repository.cardsInCollection.value.size)
        assertEquals("Black Lotus", repository.cardsInCollection.value.first().name)
        assertEquals(1, repository.getNumberOfCards())
        assertEquals(5000.0, repository.getTotalValueOfCardsUSD(), 0.01)
    }
}
