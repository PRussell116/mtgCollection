package azuroprod.mtgcollectionmanager.screens.collection

import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.database.Deck
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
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
    private lateinit var fakeCollectionRepository: FakeCollectionRepository
    private lateinit var viewModel: CollectionViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeCardRepository = FakeCardRepository()
        fakeDeckRepository = FakeDeckRepository()
        fakeCollectionRepository = FakeCollectionRepository()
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

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        assertEquals(testDecks, viewModel.collectionUiState.value.decks)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun collectionData_loadsCardCountAndTotalValueFromRepository() = runTest(testDispatcher) {
        val testCards = listOf(
            CollectionCard(id = 1, name = "Atraxa", count = 2, img = null, priceWhenAddedUSD = 30.0),
            CollectionCard(id = 2, name = "Sol Ring", count = 4, img = null, priceWhenAddedUSD = 1.5)
        )
        fakeCollectionRepository.setCards(testCards)

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        assertEquals(6, viewModel.collectionUiState.value.cardCount) // 2 + 4 = 6
        assertEquals(66.0, viewModel.collectionUiState.value.totalCardsValue, 0.01) // (30*2) + (1.5*4) = 66
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun addingCardToRepository_updatesCollectionUiStateDynamically() = runTest(testDispatcher) {
        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        // Initially 0
        assertEquals(0, viewModel.collectionUiState.value.cardCount)
        assertEquals(0.0, viewModel.collectionUiState.value.totalCardsValue, 0.01)

        // Add a card dynamically
        fakeCollectionRepository.addCard(
            CollectionCard(id = 1, name = "Black Lotus", count = 1, img = null, priceWhenAddedUSD = 5000.0)
        )
        advanceUntilIdle()

        assertEquals(1, viewModel.collectionUiState.value.cardCount)
        assertEquals(5000.0, viewModel.collectionUiState.value.totalCardsValue, 0.01)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun deckCountChange_triggersDecksReload() = runTest(testDispatcher) {
        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        val newDecks = listOf(
            Deck(id = 1, name = "New Deck", type = "Binder", img = null)
        )
        fakeDeckRepository.setDecks(newDecks)
        fakeDeckRepository.emitDeckCount(1)
        advanceUntilIdle()

        assertEquals(newDecks, viewModel.collectionUiState.value.decks)
    }
}

class FakeCardRepository : CardRepository {
    override fun getCards(ids: List<Int>) {}
    override suspend fun searchCards(query: String) = azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse("list", 0, false, emptyList())
    override suspend fun autoComplete(query: String) = azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse("list", 0, false, emptyList())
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

class FakeCollectionRepository : CollectionRepository {
    private val cards = mutableListOf<CollectionCard>()
    private val _cardsInCollection = MutableStateFlow<List<CollectionCard>>(emptyList())
    override val cardsInCollection: StateFlow<List<CollectionCard>> = _cardsInCollection.asStateFlow()

    fun setCards(newCards: List<CollectionCard>) {
        cards.clear()
        cards.addAll(newCards)
        _cardsInCollection.value = cards.toList()
    }

    override suspend fun getAllCards(): List<CollectionCard> = cards.toList()

    override suspend fun addCard(card: CollectionCard) {
        cards.add(card)
        _cardsInCollection.value = cards.toList()
    }

    override suspend fun addCards(cards: List<CollectionCard>) {
        this.cards.addAll(cards)
        _cardsInCollection.value = this.cards.toList()
    }

    override suspend fun getNumberOfCards(): Int = cards.sumOf { it.count }

    override suspend fun getTotalValueOfCardsUSD(): Double = cards.sumOf { it.priceWhenAddedUSD * it.count }
}
