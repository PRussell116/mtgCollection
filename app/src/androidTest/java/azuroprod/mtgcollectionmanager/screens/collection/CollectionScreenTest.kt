package azuroprod.mtgcollectionmanager.screens.collection

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import azuroprod.mtgcollectionmanager.ui.theme.MtgCollectionManagerTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CollectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testCollectionWithNoDecksDisplaysStatsAndActions() {
        var addCardsClicked = false

        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                CollectionWithNoDecks(
                    onCreateClick = {},
                    onScanClick = {},
                    onImportCSVClick = {},
                    onAddCardsClick = { addCardsClicked = true },
                    totalCardCount = 12,
                    totalCollectionValue = 145.5
                )
            }
        }

        // Verify statistics are displayed
        composeTestRule.onNodeWithText("12").assertExists()

        // Verify action buttons exist and respond to clicks
        composeTestRule.onNodeWithText("Add cards manually").performClick()
        assertTrue(addCardsClicked)
    }

    @Test
    fun testCollectionScreenUpdatesWhenCardCountAndValueChange() {
        var cardCount by mutableStateOf(0)
        var totalValue by mutableStateOf(0.0)

        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                CollectionWithNoDecks(
                    onCreateClick = {},
                    onScanClick = {},
                    onImportCSVClick = {},
                    onAddCardsClick = {},
                    totalCardCount = cardCount,
                    totalCollectionValue = totalValue
                )
            }
        }

        // Initially 0 cards and $0.00
        composeTestRule.onNodeWithText("0").assertExists()
        composeTestRule.onNodeWithText("0.0").assertExists()

        // Simulate adding cards dynamically
        cardCount = 5
        totalValue = 125.75

        // Verify UI updates with new stats
        composeTestRule.onNodeWithText("5").assertExists()
        composeTestRule.onNodeWithText("125.75").assertExists()
    }
}
