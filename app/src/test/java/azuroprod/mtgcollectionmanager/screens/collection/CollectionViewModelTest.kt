package azuroprod.mtgcollectionmanager.screens.collection

import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.database.Deck
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
import azuroprod.mtgcollectionmanager.repositories.deckRepository.DeckRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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

    private val fakeCardRepository: CardRepository = mockk(relaxed = true)
    private val fakeDeckRepository: DeckRepository = mockk(relaxed = true)
    private val fakeCollectionRepository: CollectionRepository = mockk(relaxed = true)

    private val cardsFlow = MutableStateFlow<List<CollectionCard>>(emptyList())
    private val deckCountFlow = MutableStateFlow(0)

    private lateinit var viewModel: CollectionViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { fakeCollectionRepository.cardsInCollection } returns cardsFlow
        every { fakeDeckRepository.deckCount } returns deckCountFlow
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
        coEvery { fakeDeckRepository.getAll() } returns testDecks

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        assertEquals(testDecks, viewModel.collectionUiState.value.decks)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun collectionData_loadsCardCountAndTotalValueFromRepository() = runTest(testDispatcher) {
        val testCards = listOf(
            CollectionCard(id = 1, scryfallId = "card-1", name = "Atraxa", count = 2, img = null, priceWhenAddedUSD = 30.0),
            CollectionCard(id = 2, scryfallId = "card-2", name = "Sol Ring", count = 4, img = null, priceWhenAddedUSD = 1.5)
        )
        cardsFlow.value = testCards
        coEvery { fakeCollectionRepository.getNumberOfCards() } returns 6
        coEvery { fakeCollectionRepository.getTotalValueOfCardsUSD() } returns 66.0

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        assertEquals(6, viewModel.collectionUiState.value.cardCount)
        assertEquals(66.0, viewModel.collectionUiState.value.totalCardsValue, 0.01)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun addingCardToRepository_updatesCollectionUiStateDynamically() = runTest(testDispatcher) {
        coEvery { fakeCollectionRepository.getNumberOfCards() } answers { cardsFlow.value.sumOf { it.count } }
        coEvery { fakeCollectionRepository.getTotalValueOfCardsUSD() } answers { cardsFlow.value.sumOf { it.priceWhenAddedUSD * it.count } }

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        assertEquals(0, viewModel.collectionUiState.value.cardCount)
        assertEquals(0.0, viewModel.collectionUiState.value.totalCardsValue, 0.01)

        cardsFlow.value = listOf(
            CollectionCard(id = 1, scryfallId = "card-1", name = "Black Lotus", count = 1, img = null, priceWhenAddedUSD = 5000.0)
        )
        advanceUntilIdle()

        assertEquals(1, viewModel.collectionUiState.value.cardCount)
        assertEquals(5000.0, viewModel.collectionUiState.value.totalCardsValue, 0.01)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun multipleCardUpdates_correctlyRecalculatesTotals() = runTest(testDispatcher) {
        coEvery { fakeCollectionRepository.getNumberOfCards() } answers { cardsFlow.value.sumOf { it.count } }
        coEvery { fakeCollectionRepository.getTotalValueOfCardsUSD() } answers { cardsFlow.value.sumOf { it.priceWhenAddedUSD * it.count } }

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        // First emission
        cardsFlow.value = listOf(
            CollectionCard(id = 1, scryfallId = "card-1", name = "Sol Ring", count = 2, img = null, priceWhenAddedUSD = 1.50)
        )
        advanceUntilIdle()
        assertEquals(2, viewModel.collectionUiState.value.cardCount)
        assertEquals(3.00, viewModel.collectionUiState.value.totalCardsValue, 0.01)

        // Second emission with additional card
        cardsFlow.value = listOf(
            CollectionCard(id = 1, scryfallId = "card-1", name = "Sol Ring", count = 2, img = null, priceWhenAddedUSD = 1.50),
            CollectionCard(id = 2, scryfallId = "card-2", name = "Mana Crypt", count = 1, img = null, priceWhenAddedUSD = 180.00)
        )
        advanceUntilIdle()
        assertEquals(3, viewModel.collectionUiState.value.cardCount)
        assertEquals(183.00, viewModel.collectionUiState.value.totalCardsValue, 0.01)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun deckCountChange_triggersDecksReload() = runTest(testDispatcher) {
        val initialDecks = emptyList<Deck>()
        val newDecks = listOf(
            Deck(id = 1, name = "New Deck", type = "Binder", img = null)
        )
        coEvery { fakeDeckRepository.getAll() } returnsMany listOf(initialDecks, newDecks)

        viewModel = CollectionViewModel(fakeCardRepository, fakeDeckRepository, fakeCollectionRepository)
        advanceUntilIdle()

        deckCountFlow.value = 1
        advanceUntilIdle()

        assertEquals(newDecks, viewModel.collectionUiState.value.decks)
    }
}
