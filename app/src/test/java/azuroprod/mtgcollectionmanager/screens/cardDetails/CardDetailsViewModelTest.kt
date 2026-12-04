package azuroprod.mtgcollectionmanager.screens.cardDetails

import androidx.lifecycle.SavedStateHandle
import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ImageUris
import azuroprod.mtgcollectionmanager.network.Prices
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.collectionRepository.CollectionRepository
import io.mockk.coEvery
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardDetailsViewModelTest {

    private val cardRepo: CardRepository = mockk(relaxed = true)
    private val collectionRepo: CollectionRepository = mockk(relaxed = true)
    private lateinit var viewModel: CardDetailsViewModel
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val savedStateHandle = SavedStateHandle(mapOf("cardId" to "card-123"))
        viewModel = CardDetailsViewModel(savedStateHandle, cardRepo, collectionRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_hasCardDetails() {
        val state = viewModel.uiState.value
        assertFalse(state.isFavorite)
    }

    @Test
    fun loadCardById_fetchesCardDetailsFromRepository() = runTest(testDispatcher) {
        val mockCard = Card(
            id = "card-123",
            name = "Niv-Mizzet, Parun",
            imageUris = ImageUris(
                small = null, normal = null, large = "https://example.com/large.jpg", png = null, artCrop = null, borderCrop = null
            ),
            prices = Prices(usd = "2.50", usdFoil = "5.00", eur = null, tix = null),
            setName = "Guilds of Ravnica",
            setUri = "https://example.com/set",
            typeLine = "Legendary Creature — Dragon Wizard"
        )
        coEvery { cardRepo.getCardById("card-123") } returns mockCard

        val savedStateHandle = SavedStateHandle(mapOf("cardId" to "card-123"))
        val vm = CardDetailsViewModel(savedStateHandle, cardRepo, collectionRepo)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Niv-Mizzet, Parun", state.title)
        assertEquals("https://example.com/large.jpg", state.art)
        assertEquals("Guilds of Ravnica", state.selectedSet)
        assertEquals("Legendary Creature — Dragon Wizard", state.typeLine)
        assertEquals(5.00, state.estimatedValueUSD, 0.01)
    }

    @Test
    fun updateQuantity_updatesNumberOfCopiesInState() {
        viewModel.updateQuantity(3)
        assertEquals(3, viewModel.uiState.value.numberOfCopiesInCollection)
    }

    @Test
    fun toggleFavorite_togglesIsFavoriteState() {
        assertFalse(viewModel.uiState.value.isFavorite)
        viewModel.toggleFavorite()
        assertTrue(viewModel.uiState.value.isFavorite)
        viewModel.toggleFavorite()
        assertFalse(viewModel.uiState.value.isFavorite)
    }

    @Test
    fun selectSet_updatesSelectedSetInState() {
        viewModel.selectSet("Double Masters")
        assertEquals("Double Masters", viewModel.uiState.value.selectedSet)
    }
}
