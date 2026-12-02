package azuroprod.mtgcollectionmanager.screens.deckCreation

import azuroprod.mtgcollectionmanager.enums.DeckType
import azuroprod.mtgcollectionmanager.repositories.cardRepository.CardRepository
import azuroprod.mtgcollectionmanager.repositories.deckRepository.DeckRepository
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeckCreationViewModelTest {

    private val cardRepository: CardRepository = mockk(relaxed = true)
    private val deckRepository: DeckRepository = mockk(relaxed = true)
    private lateinit var viewModel: DeckCreationViewModel
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = DeckCreationViewModel(cardRepository, deckRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun createDeck_callsRepositoryInsert() = runTest(testDispatcher) {
        viewModel.createDeck("My Commander Deck", DeckType.Commander, null)
        advanceUntilIdle()

        coVerify {
            deckRepository.insertDeck(match { it.name == "My Commander Deck" && it.type == "Commander" })
        }
    }
}
