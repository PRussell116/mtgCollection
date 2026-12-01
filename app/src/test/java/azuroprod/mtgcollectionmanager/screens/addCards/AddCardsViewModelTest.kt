package azuroprod.mtgcollectionmanager.screens.addCards

import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ImageUris
import azuroprod.mtgcollectionmanager.network.Prices
import azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeCardRepo : CardRepository {
    var searchResponse = ScryfallSearchResponse(objectType = "list", totalCards = 0, hasMore = false, data = emptyList())
    override fun getCards(ids: List<Int>) {}
    override suspend fun searchCards(query: String): ScryfallSearchResponse = searchResponse
    override suspend fun autoComplete(query: String): ScryfallSearchResponse = searchResponse
}

@OptIn(ExperimentalCoroutinesApi::class)
class AddCardsViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeCardRepo
    private lateinit var viewModel: AddCardsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeCardRepo()
        viewModel = AddCardsViewModel(fakeRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_hasEmptyCardItems() {
        val state = viewModel.uiState.value
        assertEquals(0, state.cardItems.size)
        assertEquals(0, state.selectedCount)
    }

    @Test
    fun addOrUpdateCard_addsCardAndUpdatesSelectedCount() {
        val mockCards = listOf(
            Card(
                id = "card-123",
                name = "Black Lotus",
                imageUris = ImageUris(
                    small = null, normal = null, large = null, png = null, artCrop = "https://example.com/lotus.jpg", borderCrop = null
                ),
                prices = Prices(
                    usd = "5000.00", usdFoil = null, eur = null, tix = null
                )
            )
        )
        fakeRepo.searchResponse = ScryfallSearchResponse(
            objectType = "list", totalCards = 1, hasMore = false, data = mockCards
        )

        runTest(testDispatcher) {
            viewModel.onSearchQueryChanged("Black Lotus")
            advanceUntilIdle()
        }

        viewModel.addOrUpdateCard("card-123", 2)

        val state = viewModel.uiState.value
        assertEquals(1, state.cardItems.size)
        assertEquals("Black Lotus", state.cardItems.first().name)
        assertEquals(2, state.cardItems.first().initialQuantity)
        assertEquals(2, state.selectedCount)
    }

    @Test
    fun clearSelection_resetsAllQuantitiesToZero() {
        viewModel.clearSelection()
        val state = viewModel.uiState.value
        assertEquals(0, state.selectedCount)
        assertEquals(0, state.cardItems.size)
    }

    @Test
    fun searchQuery_updatesSearchQueryInState() = runTest(testDispatcher) {
        viewModel.onSearchQueryChanged("Atraxa")
        assertEquals("Atraxa", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun searchCards_updatesSearchResultsFromRepository() = runTest(testDispatcher) {
        val mockCards = listOf(
            Card(
                id = "card-123",
                name = "Black Lotus",
                imageUris = ImageUris(
                    small = null, normal = null, large = null, png = null, artCrop = "https://example.com/lotus.jpg", borderCrop = null
                ),
                prices = Prices(
                    usd = "5000.00", usdFoil = null, eur = null, tix = null
                )
            )
        )
        fakeRepo.searchResponse = ScryfallSearchResponse(
            objectType = "list", totalCards = 1, hasMore = false, data = mockCards
        )

        viewModel.onSearchQueryChanged("Black Lotus")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Black Lotus", state.searchResults.first().name)
        assertEquals("$5000.00", state.searchResults.first().price)
        assertEquals("https://example.com/lotus.jpg", state.searchResults.first().img)
    }
}
