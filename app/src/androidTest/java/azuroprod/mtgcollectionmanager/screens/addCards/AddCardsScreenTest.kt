package azuroprod.mtgcollectionmanager.screens.addCards

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.ui.theme.MtgCollectionManagerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddCardsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testAddCardsScreenDisplaysContent() {
        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                AddCardsScreen(
                    uiState = AddCardsUiState(),
                    onBackClick = {},
                    onScanClick = {},
                    onAddCollectionClick = {},
                    onSearchQueryChange = {},
                    onQuantityChanged = { _, _ -> },
                    onAddCardFromSearch = { _, _ -> },
                    onClearSelection = {},
                    onCardDetailsClick = {}
                )
            }
        }

        // Verify headers are displayed
        composeTestRule.onNodeWithText("Add cards").assertExists()
        composeTestRule.onNodeWithText("Find cards to grow your collection.").assertExists()
        composeTestRule.onNodeWithText("Recently viewed").assertExists()
    }

    @Test
    fun testQuantityIncrementAndClear() {
        var cleared = false
        var currentState by mutableStateOf(AddCardsUiState(cardItems = listOf(CollectionCard(scryfallId = "card-1", name = "Sol Ring", count = 2, img = "", priceWhenAddedUSD = 1.42))))

        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                AddCardsScreen(
                    uiState = currentState,
                    onBackClick = {},
                    onScanClick = {},
                    onAddCollectionClick = {},
                    onSearchQueryChange = {},
                    onQuantityChanged = { name, qty ->
                        currentState = currentState.copy(
                            cardItems = currentState.cardItems.map { if (it.name == name) it.copy(count = qty) else it }
                        )
                    },
                    onAddCardFromSearch = { _, _ -> },
                    onClearSelection = {
                        cleared = true
                        currentState = AddCardsUiState(
                            cardItems = currentState.cardItems.map { it.copy(count = 0) }
                        )
                    },
                    onCardDetailsClick = {}
                )
            }
        }

        // Initially 2 cards selected
        composeTestRule.onNodeWithText("2 cards selected").assertExists()

        // Click "Clear"
        composeTestRule.onNodeWithText("Clear").performClick()

        // Verify selected count is 0
        composeTestRule.onNodeWithText("0 cards selected").assertExists()
        assertTrue(cleared)
    }

    @Test
    fun testAddCardsScreenPreview() {
        var backClicked = false
        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                AddCardsScreen(
                    uiState = AddCardsUiState(),
                    onBackClick = { backClicked = true },
                    onScanClick = {},
                    onAddCollectionClick = {},
                    onSearchQueryChange = {},
                    onQuantityChanged = { _, _ -> },
                    onAddCardFromSearch = { _, _ -> },
                    onClearSelection = {},
                    onCardDetailsClick = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assertTrue(backClicked)
    }

    @Test
    fun testSearchQueryCallback() {
        var capturedQuery = ""
        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                AddCardsScreen(
                    uiState = AddCardsUiState(),
                    onBackClick = {},
                    onScanClick = {},
                    onAddCollectionClick = {},
                    onSearchQueryChange = { capturedQuery = it },
                    onQuantityChanged = { _, _ -> },
                    onAddCardFromSearch = { _, _ -> },
                    onClearSelection = {},
                    onCardDetailsClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Search card name…").performTextInput("Lightning Bolt")
        assertEquals("Lightning Bolt", capturedQuery)
    }

    @Test
    fun testAddCollectionButtonClick() {
        var addedList: List<CollectionCard>? = null
        val customState = AddCardsUiState(
            cardItems = listOf(
                CollectionCard(scryfallId = "card-1", name = "Atraxa, Praetors’ Voice", count = 2, img = "", priceWhenAddedUSD = 33.00)
            )
        )
        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                AddCardsScreen(
                    uiState = customState,
                    onBackClick = {},
                    onScanClick = {},
                    onAddCollectionClick = { addedList = it },
                    onSearchQueryChange = {},
                    onQuantityChanged = { _, _ -> },
                    onAddCardFromSearch = { _, _ -> },
                    onClearSelection = {},
                    onCardDetailsClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Add 2 cards to collection").performClick()
        assertTrue(addedList != null)
        assertEquals(1, addedList?.size)
        assertEquals("Atraxa, Praetors’ Voice", addedList?.first()?.name)
    }

    @Test
    fun testCardItemQuantityButtons() {
        var updatedName = ""
        var updatedQty = -1
        val customState = AddCardsUiState(
            cardItems = listOf(
                CollectionCard(scryfallId = "card-1", name = "Sol Ring", count = 1, img = "", priceWhenAddedUSD = 1.50)
            )
        )
        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                AddCardsScreen(
                    uiState = customState,
                    onBackClick = {},
                    onScanClick = {},
                    onAddCollectionClick = {},
                    onSearchQueryChange = {},
                    onQuantityChanged = { name, qty ->
                        updatedName = name
                        updatedQty = qty
                    },
                    onAddCardFromSearch = { _, _ -> },
                    onClearSelection = {},
                    onCardDetailsClick = {}
                )
            }
        }

        // Click increase button
        composeTestRule.onNodeWithContentDescription("Increase").performClick()
        assertEquals("Sol Ring", updatedName)
        assertEquals(2, updatedQty)
    }

    @Test
    fun testCardItemClickTriggersCardDetails() {
        var clickedCardName = ""
        val customState = AddCardsUiState(
            cardItems = listOf(
                CollectionCard(scryfallId = "card-123", name = "Sol Ring", count = 1, img = "", priceWhenAddedUSD = 1.50)
            )
        )
        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                AddCardsScreen(
                    uiState = customState,
                    onBackClick = {},
                    onScanClick = {},
                    onAddCollectionClick = {},
                    onSearchQueryChange = {},
                    onQuantityChanged = { _, _ -> },
                    onAddCardFromSearch = { _, _ -> },
                    onClearSelection = {},
                    onCardDetailsClick = { card -> clickedCardName = card.name }
                )
            }
        }

        // Click on the card item row
        composeTestRule.onNodeWithText("Sol Ring").performClick()
        assertEquals("Sol Ring", clickedCardName)
    }
}
