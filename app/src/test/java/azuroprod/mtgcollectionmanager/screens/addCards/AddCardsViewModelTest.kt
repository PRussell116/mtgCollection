package azuroprod.mtgcollectionmanager.screens.addCards

import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ImageUris
import azuroprod.mtgcollectionmanager.network.Prices
import azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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

@OptIn(ExperimentalCoroutinesApi::class)
class AddCardsViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val cardRepo: CardRepository = mockk(relaxed = true)
    private val collectionRepo: CollectionRepository = mockk(relaxed = true)
    private lateinit var viewModel: AddCardsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = AddCardsViewModel(cardRepo, collectionRepo)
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
                setName = "alpha",
                setUri = "1234",
                imageUris = ImageUris(
                    small = null, normal = null, large = null, png = null, artCrop = "https://example.com/lotus.jpg", borderCrop = null
                ),
                prices = Prices(
                    usd = "5000.00", usdFoil = null, eur = null, tix = null
                )
            )
        )
        coEvery { cardRepo.searchCards("Black Lotus") } returns ScryfallSearchResponse(
            objectType = "list", totalCards = 1, hasMore = false, data = mockCards
        )

        runTest(testDispatcher) {
            viewModel.onSearchQueryChanged("Black Lotus")
            advanceUntilIdle()
        }

        viewModel.addOrUpdateCard("Black Lotus", 2)

        val state = viewModel.uiState.value
        assertEquals(1, state.cardItems.size)
        assertEquals("Black Lotus", state.cardItems.first().name)
        assertEquals(2, state.cardItems.first().count)
        assertEquals(2, state.selectedCount)
    }

    @Test
    fun updateQuantity_changesItemCountAndSelectedCount() {
        val mockCards = listOf(
            Card(
                id = "card-123",
                name = "Sol Ring",
                setName = "alpha",
                setUri = "1234",
                imageUris = ImageUris(
                    small = null, normal = null, large = null, png = null, artCrop = "", borderCrop = null
                ),
                prices = Prices(usd = "1.00", usdFoil = null, eur = null, tix = null)
            )
        )
        coEvery { cardRepo.searchCards("Sol Ring") } returns ScryfallSearchResponse(
            objectType = "list", totalCards = 1, hasMore = false, data = mockCards
        )

        runTest(testDispatcher) {
            viewModel.onSearchQueryChanged("Sol Ring")
            advanceUntilIdle()
        }

        viewModel.addOrUpdateCard("Sol Ring", 1)
        assertEquals(1, viewModel.uiState.value.cardItems.first().count)

        viewModel.updateQuantity("Sol Ring", 5)
        assertEquals(5, viewModel.uiState.value.cardItems.first().count)
        assertEquals(5, viewModel.uiState.value.selectedCount)
    }

    @Test
    fun updateQuantity_toZeroRemovesCardFromList() {
        val mockCards = listOf(
            Card(
                id = "card-123",
                name = "Sol Ring",
                setName = "alpha",
                setUri = "1234",
                imageUris = ImageUris(
                    small = null, normal = null, large = null, png = null, artCrop = "", borderCrop = null
                ),
                prices = Prices(usd = "1.00", usdFoil = null, eur = null, tix = null)
            )
        )
        coEvery { cardRepo.searchCards("Sol Ring") } returns ScryfallSearchResponse(
            objectType = "list", totalCards = 1, hasMore = false, data = mockCards
        )

        runTest(testDispatcher) {
            viewModel.onSearchQueryChanged("Sol Ring")
            advanceUntilIdle()
        }

        viewModel.addOrUpdateCard("Sol Ring", 3)
        assertEquals(1, viewModel.uiState.value.cardItems.size)

        viewModel.updateQuantity("Sol Ring", 0)
        assertEquals(0, viewModel.uiState.value.cardItems.size)
        assertEquals(0, viewModel.uiState.value.selectedCount)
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
                setName = "alpha",
                setUri = "1234",
                imageUris = ImageUris(
                    small = null, normal = null, large = null, png = null, artCrop = "https://example.com/lotus.jpg", borderCrop = null
                ),
                prices = Prices(
                    usd = "5000.00", usdFoil = null, eur = null, tix = null
                )
            )
        )
        coEvery { cardRepo.searchCards("Black Lotus") } returns ScryfallSearchResponse(
            objectType = "list", totalCards = 1, hasMore = false, data = mockCards
        )

        viewModel.onSearchQueryChanged("Black Lotus")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Black Lotus", state.searchResults.first().name)
        assertEquals(5000.00, state.searchResults.first().priceWhenAddedUSD, 0.01)
        assertEquals("https://example.com/lotus.jpg", state.searchResults.first().img)
    }

    @Test
    fun addCardsToCollection_callsCollectionRepositoryAddCards() = runTest(testDispatcher) {
        val testCards = listOf(
            CollectionCard(id = 1, scryfallId = "card-123", name = "Black Lotus", count = 2, img = "lotus.jpg", priceWhenAddedUSD = 5000.0)
        )

        viewModel.addCardsToCollection(testCards)
        advanceUntilIdle()

        coVerify { collectionRepo.addCards(testCards) }
    }
}
