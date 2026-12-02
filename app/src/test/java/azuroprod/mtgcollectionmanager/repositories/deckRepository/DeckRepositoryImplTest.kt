package azuroprod.mtgcollectionmanager.repositories.deckRepository

import azuroprod.mtgcollectionmanager.database.Deck
import azuroprod.mtgcollectionmanager.database.DeckDao
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeckRepositoryImplTest {

    private val deckDao: DeckDao = mockk(relaxed = true)
    private lateinit var repository: DeckRepositoryImpl
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        repository = DeckRepositoryImpl(deckDao)
    }

    @Test
    fun getAll_returnsDecksFromDao() = runTest(testDispatcher) {
        val testDecks = listOf(Deck(id = 1, name = "Test Deck", type = "Commander", img = null))
        coEvery { deckDao.getAll() } returns testDecks

        val result = repository.getAll()
        assertEquals(testDecks, result)
    }

    @Test
    fun insertDeck_callsDaoInsert() = runTest(testDispatcher) {
        val deck = Deck(id = 1, name = "New Deck", type = "Standard", img = null)
        repository.insertDeck(deck)

        coVerify { deckDao.insertDeck(deck) }
    }

    @Test
    fun getNumberOfDecks_returnsDaoCount() = runTest(testDispatcher) {
        coEvery { deckDao.getNumberOfDecks() } returns 5

        val count = repository.getNumberOfDecks()
        assertEquals(5, count)
    }
}
