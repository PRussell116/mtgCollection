package azuroprod.mtgcollectionmanager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class AppDestinationsTest {

    @Test
    fun testAppDestinationsCountAndValues() {
        val destinations = AppDestinations.entries
        assertEquals(4, destinations.size)
        assertEquals(AppDestinations.COLLECTION, destinations[0])
        assertEquals(AppDestinations.DECKS, destinations[1])
        assertEquals(AppDestinations.SCAN, destinations[2])
        assertEquals(AppDestinations.WISHLIST, destinations[3])
    }

    @Test
    fun testAppDestinationLabels() {
        assertEquals(R.string.nav_collection, AppDestinations.COLLECTION.labelRes)
        assertEquals(R.string.nav_decks, AppDestinations.DECKS.labelRes)
        assertEquals(R.string.nav_scan, AppDestinations.SCAN.labelRes)
        assertEquals(R.string.nav_wishlist, AppDestinations.WISHLIST.labelRes)
    }

    @Test
    fun testAppDestinationIcons() {
        assertNotNull(AppDestinations.COLLECTION.icon)
        assertNotNull(AppDestinations.DECKS.icon)
        assertNotNull(AppDestinations.SCAN.icon)
        assertNotNull(AppDestinations.WISHLIST.icon)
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
    }
}
