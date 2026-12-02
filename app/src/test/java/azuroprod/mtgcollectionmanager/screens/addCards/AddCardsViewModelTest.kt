package azuroprod.mtgcollectionmanager.screens.addCards

import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ImageUris
import azuroprod.mtgcollectionmanager.network.Prices
import azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

class FakeCollectionRepo : CollectionRepository {
    val addedCards = mutableListOf<CollectionCard>()
    private val _cardsInCollection = MutableStateFlow<List<CollectionCard>>(emptyList())
    override val cardsInCollection: StateFlow<List<CollectionCard>> = _cardsInCollection.asStateFlow()

    override suspend fun getAllCards(): List<CollectionCard> = addedCards
    override suspend fun addCard(card: CollectionCard) { addedCards.add(card); _cardsInCollection.value = addedCards.toList() }
    override suspend fun addCards(cards: List<CollectionCard>) { addedCards.addAll(cards); _cardsInCollection.value = addedCards.toList() }
    override suspend fun getNumberOfCards(): Int = addedCards.sumOf { it.count }
    override suspend fun getTotalValueOfCardsUSD(): Double = addedCards.sumOf { it.priceWhenAddedUSD * it.count }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AddCardsViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private lateinit var fakeCardRepo: FakeCardRepo
    private lateinit var fakeCollectionRepo: FakeCollectionRepo
    private lateinit var viewModel: AddCardsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeCardRepo = FakeCardRepo()
        fakeCollectionRepo = FakeCollectionRepo()
        viewModel = AddCardsViewModel(fakeCardRepo, fakeCollectionRepo)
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
        fakeCardRepo.searchResponse = ScryfallSearchResponse(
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
        fakeCardRepo.searchResponse = ScryfallSearchResponse(
            objectType = "list", totalCards = 1, hasMore = false, data = mockCards
        )

        viewModel.onSearchQueryChanged("Black Lotus")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Black Lotus", state.searchResults.first().name)
        assertEquals(5000.00, state.searchResults.first().priceWhenAddedUSD, 0.01)
        assertEquals("https://example.com/lotus.jpg", state.searchResults.first().img)
    }
}
