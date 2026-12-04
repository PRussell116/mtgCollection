package azuroprod.mtgcollectionmanager.screens.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import azuroprod.mtgcollectionmanager.database.CollectionCard
import azuroprod.mtgcollectionmanager.ui.theme.MtgCollectionManagerTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testSearchBarQueryInput() {
        var capturedQuery = ""

        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                SearchBar(
                    query = "",
                    onQueryChange = { capturedQuery = it },
                    results = emptyList(),
                    onCardDetailsClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Search card name…").performTextInput("Atraxa")
        assertEquals("Atraxa", capturedQuery)
    }

    @Test
    fun testSearchBarDisplaysResults() {
        val mockResults = listOf(
            CollectionCard(scryfallId = "card-1", name = "Black Lotus", count = 0, img = "", priceWhenAddedUSD = 5000.0)
        )

        composeTestRule.setContent {
            MtgCollectionManagerTheme(darkTheme = true) {
                SearchBar(
                    query = "Black",
                    onQueryChange = {},
                    results = mockResults,
                    onAddClick = { _, _ -> },
                    onCardDetailsClick = {}
                )
            }
        }

        // Verify result card is displayed
        composeTestRule.onNodeWithText("Black Lotus").assertExists()
        composeTestRule.onNodeWithText("$5000.00").assertExists()
    }
}
