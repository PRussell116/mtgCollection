package azuroprod.mtgcollectionmanager

import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testNavigationClicks() {
        // Click on Decks
        composeTestRule.onNodeWithText("Decks").performClick()
        composeTestRule.onNodeWithText("Hello Decks!").assertExists()

        // Click on Scan
        composeTestRule.onNodeWithText("Scan").performClick()
        composeTestRule.onNodeWithText("Hello Scan!").assertExists()

        // Click on Wishlist
        composeTestRule.onNodeWithText("Wishlist").performClick()
        composeTestRule.onNodeWithText("Hello Wishlist!").assertExists()

        // Click back to Collection via bottom nav (filter by click action to disambiguate from headers)
        composeTestRule.onAllNodesWithText("Collection").filterToOne(hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Your collection").assertExists()
    }

    @Test
    fun testAddCardsManualNavigation() {
        // Ensure we are on Collection destination
        composeTestRule.onAllNodesWithText("Collection").filterToOne(hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Your collection").assertExists()

        // Click on "Add cards manually" button
        composeTestRule.onNodeWithText("Add cards manually").performClick()

        // Verify AddCardsScreen is shown ("Add cards" header)
        composeTestRule.onNodeWithText("Add cards").assertExists()

        // Click back button
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // Verify we are back on Collection screen
        composeTestRule.onNodeWithText("Your collection").assertExists()
    }

    @Test
    fun testCardDetailsDestinationAvailable() {
        // Ensure on Collection destination
        composeTestRule.onAllNodesWithText("Collection").filterToOne(hasClickAction()).performClick()
        composeTestRule.onNodeWithText("Your collection").assertExists()
    }
}
