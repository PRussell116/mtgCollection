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
    fun initialState_hasDefaultCardItems() {
        val state = viewModel.uiState.value
        assertEquals(4, state.cardItems.size)
        assertEquals(3, state.selectedCount) // Atraxa (1) + Sol Ring (2)
    }

    @Test
    fun updateQuantity_updatesItemAndSelectedCount() {
        viewModel.updateQuantity("3", 5) // Rhystic Study quantity set to 5
        val state = viewModel.uiState.value
        val item = state.cardItems.find { it.id == "3" }
        assertEquals(5, item?.initialQuantity)
        assertEquals(8, state.selectedCount) // 1 + 2 + 5 = 8
    }

    @Test
    fun clearSelection_resetsAllQuantitiesToZero() {
        viewModel.clearSelection()
        val state = viewModel.uiState.value
        assertEquals(0, state.selectedCount)
        state.cardItems.forEach {
            assertEquals(0, it.initialQuantity)
        }
    }

    @Test
    fun searchQuery_updatesSearchQueryInState() = runTest(testDispatcher) {
        viewModel.onSearchQueryChanged("Atraxa")
        assertEquals("Atraxa", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun searchCards_updatesCardItemsFromRepository() = runTest(testDispatcher) {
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
            objectType = "list",
            totalCards = 1,
            hasMore = false,
            data = mockCards
        )

        viewModel.onSearchQueryChanged("Black Lotus")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Black Lotus", state.cardItems.first().name)
        assertEquals("$5000.00", state.cardItems.first().price)
        assertEquals("https://example.com/lotus.jpg", state.cardItems.first().img)
    }
}
