package azuroprod.mtgcollectionmanager.repositories.cardRepository

import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ScryfallApiService
import azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardRepositoryImplTest {

    private val apiService: ScryfallApiService = mockk()
    private lateinit var repository: CardRepositoryImpl
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        repository = CardRepositoryImpl(apiService)
    }

    @Test
    fun searchCards_returnsApiResponse() = runTest(testDispatcher) {
        val mockResponse = ScryfallSearchResponse(objectType = "list", totalCards = 1, hasMore = false, data = emptyList())
        coEvery { apiService.search("Lotus") } returns mockResponse

        val result = repository.searchCards("Lotus")
        assertEquals(mockResponse, result)
    }

    @Test
    fun autoComplete_returnsApiResponse() = runTest(testDispatcher) {
        val mockResponse = ScryfallSearchResponse(objectType = "list", totalCards = 1, hasMore = false, data = emptyList())
        coEvery { apiService.autoComplete("Lot") } returns mockResponse

        val result = repository.autoComplete("Lot")
        assertEquals(mockResponse, result)
    }

    @Test
    fun getCardById_returnsCardFromApi() = runTest(testDispatcher) {
        val mockCard = Card(
            id = "card-86c5",
            name = "Niv-Mizzet",
            imageUris = null,
            prices = null,
            setName = "Guilds of Ravnica",
            setUri = "https://example.com/set",
            typeLine = "Legendary Creature — Dragon Wizard"
        )
        coEvery { apiService.getCardById("card-86c5") } returns mockCard

        val result = repository.getCardById("card-86c5")
        assertEquals(mockCard, result)
        assertEquals("Legendary Creature — Dragon Wizard", result.typeLine)
    }
}
