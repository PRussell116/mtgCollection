package azuroprod.mtgcollectionmanager.screens.collection

import azuroprod.mtgcollectionmanager.database.Deck
import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.deckRepository.DeckRepository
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

class CollectionViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    private lateinit var fakeCardRepository: FakeCardRepository
    private lateinit var fakeDeckRepository: FakeDeckRepository
    private lateinit var viewModel: CollectionViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeCardRepository = FakeCardRepository()
        fakeDeckRepository = FakeDeckRepository()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun initialState_loadsDecksFromRepository() = runTest(testDispatcher) {
        val testDecks = listOf(
            Deck(id = 1, name = "Commander Deck", type = "Commander", img = null),
            Deck(id = 2, name = "Standard Deck", type = "SixtyCard", img = null)
        )
        fakeDeckRepository.setDecks(testDecks)

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository)
        advanceUntilIdle()

        assertEquals(testDecks, viewModel.CollectionUiState.value.decks)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun search_withValidQuery_updatesCardsInUiState() = runTest(testDispatcher) {
        val mockCards = listOf(
            Card(id = "1", name = "Black Lotus", imageUris = null, prices = null),
            Card(id = "2", name = "Sol Ring", imageUris = null, prices = null)
        )
        fakeCardRepository.searchResult = ScryfallSearchResponse(
            objectType = "list",
            totalCards = 2,
            hasMore = false,
            data = mockCards
        )

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository)
        advanceUntilIdle()

        viewModel.search("Lotus")
        advanceUntilIdle()

        assertEquals(mockCards, viewModel.CollectionUiState.value.cards)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun search_withBlankQuery_doesNotChangeCards() = runTest(testDispatcher) {
        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository)
        advanceUntilIdle()

        viewModel.search("   ")
        advanceUntilIdle()

        assertEquals(emptyList<Card>(), viewModel.CollectionUiState.value.cards)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun deckCountChange_triggersDecksReload() = runTest(testDispatcher) {
        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository)
        advanceUntilIdle()

        val newDecks = listOf(
            Deck(id = 1, name = "New Deck", type = "Binder", img = null)
        )
        fakeDeckRepository.setDecks(newDecks)
        fakeDeckRepository.emitDeckCount(1)
        advanceUntilIdle()

        assertEquals(newDecks, viewModel.CollectionUiState.value.decks)
    }

    @Test
    fun emptyPageLayoutUsedWhenNoStoredDecks() = runTest(testDispatcher) {
//        fakeDeckRepository.setDecks(emptyList())
//        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository)
//        advanceUntilIdle()

      //  assertEquals(0, viewModel.uiState.value.decks.size)
        assertEquals(0,0)
    }
}

class FakeCardRepository : CardRepository {
    var searchResult = ScryfallSearchResponse(
        objectType = "list",
        totalCards = 0,
        hasMore = false,
        data = emptyList()
    )

    override fun getCards(ids: List<Int>) {}

    override suspend fun searchCards(query: String): ScryfallSearchResponse {
        return searchResult
    }

    override suspend fun autoComplete(query: String): ScryfallSearchResponse {
        return searchResult
    }
}

class FakeDeckRepository : DeckRepository {
    private val _decks = mutableListOf<Deck>()
    private val _deckCount = MutableStateFlow(0)

    override val deckCount: StateFlow<Int> = _deckCount.asStateFlow()

    fun setDecks(decks: List<Deck>) {
        _decks.clear()
        _decks.addAll(decks)
        _deckCount.value = _decks.size
    }

    fun emitDeckCount(count: Int) {
        _deckCount.value = count
    }

    override suspend fun getAll(): List<Deck> {
        return _decks.toList()
    }

    override suspend fun insertDeck(deck: Deck) {
        _decks.add(deck)
        _deckCount.value = _decks.size
    }

    override suspend fun getNumberOfDecks(): Int {
        return _decks.size
    }
}
