package azuroprod.mtgcollectionmanager.screens.cardDetails

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import azuroprod.mtgcollectionmanager.ui.theme.MtgCollectionManagerTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CardDetailsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testCardDetailsDisplaysUiStateContent() {
        val testState = CardDetailsUiState(
            art = "",
            title = "Atraxa, Praetors’ Voice",
            typeLine = "Legendary Creature — Phyrexian Angel Horror",
            selectedSet = "Commander 2016",
            setDetails = "C16 · #28 · Foil",
            sets = emptyList(),
            numberOfCopiesInCollection = 1,
            deckName = "Counters & company",
            estimatedValueUSD = 33.00,
            isFavorite = false
        )

        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                CardDetailsContent(
                    uiState = testState
                )
            }
        }

        // Verify title & type line
        composeTestRule.onNodeWithText("Atraxa, Praetors’ Voice").assertExists()
        composeTestRule.onNodeWithText("Legendary Creature — Phyrexian Angel Horror").assertExists()

        // Verify set info
        composeTestRule.onNodeWithText("Commander 2016").assertExists()
        composeTestRule.onNodeWithText("C16 · #28 · Foil").assertExists()

        // Verify collection count & deck info
        composeTestRule.onNodeWithText("IN YOUR COLLECTION").assertExists()
        composeTestRule.onNodeWithText("1 copy").assertExists()
        composeTestRule.onNodeWithText("In Counters & company").assertExists()

        // Verify valuation
        composeTestRule.onNodeWithText("ESTIMATED FOIL VALUE").assertExists()
        composeTestRule.onNodeWithText("$33.00").assertExists()

        // Verify bottom action button
        composeTestRule.onNodeWithText("Add to deck").assertExists()
    }

    @Test
    fun testCardDetailsActionCallbacks() {
        var backClicked = false
        var favoriteClicked = false
        var addToDeckClicked = false

        val defaultState = CardDetailsUiState(
            art = "",
            title = "Atraxa, Praetors’ Voice",
            typeLine = "Legendary Creature",
            selectedSet = "Commander 2016",
            setDetails = "C16",
            sets = emptyList(),
            numberOfCopiesInCollection = 1,
            deckName = null,
            estimatedValueUSD = 33.00,
            isFavorite = false
        )

        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                CardDetailsContent(
                    uiState = defaultState,
                    onBackClick = { backClicked = true },
                    onFavoriteClick = { favoriteClicked = true },
                    onAddToDeckClick = { addToDeckClicked = true }
                )
            }
        }

        // Click Back button
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assertTrue(backClicked)

        // Click Add to deck button
        composeTestRule.onNodeWithText("Add to deck").performClick()
        assertTrue(addToDeckClicked)

        // Click Favorite button
        composeTestRule.onNodeWithContentDescription("Favorite").performClick()
        assertTrue(favoriteClicked)
    }
}
