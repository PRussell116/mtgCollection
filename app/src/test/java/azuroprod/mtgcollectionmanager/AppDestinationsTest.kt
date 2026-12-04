package azuroprod.mtgcollectionmanager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class AppDestinationsTest {

    @Test
    fun testAppDestinationsCountAndValues() {
        val destinations = AppDestinations.entries
        assertEquals(7, destinations.size)
        assertEquals(AppDestinations.COLLECTION, destinations[0])
        assertEquals(AppDestinations.DECKS, destinations[1])
        assertEquals(AppDestinations.SCAN, destinations[2])
        assertEquals(AppDestinations.WISHLIST, destinations[3])
        assertEquals(AppDestinations.DECKCREATION, destinations[4])
        assertEquals(AppDestinations.ADDCARDS, destinations[5])
        assertEquals(AppDestinations.CARDDETAILS, destinations[6])
    }

    @Test
    fun testAppDestinationLabels() {
        assertEquals(R.string.nav_collection, AppDestinations.COLLECTION.labelRes)
        assertEquals(R.string.nav_decks, AppDestinations.DECKS.labelRes)
        assertEquals(R.string.nav_scan, AppDestinations.SCAN.labelRes)
        assertEquals(R.string.nav_wishlist, AppDestinations.WISHLIST.labelRes)
        assertEquals(R.string.app_name, AppDestinations.DECKCREATION.labelRes)
        assertEquals(R.string.add_cards_title, AppDestinations.ADDCARDS.labelRes)
        assertEquals(R.string.nav_scan, AppDestinations.CARDDETAILS.labelRes)
    }

    @Test
    fun testAppDestinationIcons() {
        assertNotNull(AppDestinations.COLLECTION.icon)
        assertNotNull(AppDestinations.DECKS.icon)
        assertNotNull(AppDestinations.SCAN.icon)
        assertNotNull(AppDestinations.WISHLIST.icon)
        assertNotNull(AppDestinations.DECKCREATION.icon)
        assertNotNull(AppDestinations.ADDCARDS.icon)
        assertNotNull(AppDestinations.CARDDETAILS.icon)
    }

    @Test
    fun testNavigationStateSwitching() {
        var currentDestination: AppDestinations = AppDestinations.COLLECTION
        assertEquals(AppDestinations.COLLECTION, currentDestination)

        currentDestination = AppDestinations.DECKS
        assertEquals(AppDestinations.DECKS, currentDestination)

        currentDestination = AppDestinations.SCAN
        assertEquals(AppDestinations.SCAN, currentDestination)

        currentDestination = AppDestinations.WISHLIST
        assertEquals(AppDestinations.WISHLIST, currentDestination)

        currentDestination = AppDestinations.DECKCREATION
        assertEquals(AppDestinations.DECKCREATION, currentDestination)

        currentDestination = AppDestinations.ADDCARDS
        assertEquals(AppDestinations.ADDCARDS, currentDestination)

        currentDestination = AppDestinations.CARDDETAILS
        assertEquals(AppDestinations.CARDDETAILS, currentDestination)
    }
}
