package azuroprod.mtgcollectionmanager.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class CollectionDaoTest {

    private lateinit var database: CollectionDatabase
    private lateinit var dao: CollectionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder<CollectionDatabase>(
            context,
            CollectionDatabase::class.java
        )
            .setDriver(AndroidSQLiteDriver())
            .allowMainThreadQueries()
            .build()
        dao = database.collectionDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndGetCards() = runTest {
        val card = CollectionCard(scryfallId = "card-1", name = "Black Lotus", count = 2, img = "lotus.jpg", priceWhenAddedUSD = 5000.0)
        dao.insertCard(card)

        val cards = dao.getAll()
        assertEquals(1, cards.size)
        assertEquals("Black Lotus", cards[0].name)
        assertEquals(2, cards[0].count)
    }

    @Test
    fun getNumberOfCardsAndTotalValue() = runTest {
        val card1 = CollectionCard(scryfallId = "card-2", name = "Sol Ring", count = 3, img = "sol.jpg", priceWhenAddedUSD = 2.0)
        val card2 = CollectionCard(scryfallId = "card-3", name = "Atraxa", count = 1, img = "atraxa.jpg", priceWhenAddedUSD = 30.0)
        dao.insertCards(listOf(card1, card2))

        val count = dao.getNumberOfCards()
        assertEquals(4, count) // 3 + 1 = 4

        val totalValue = dao.getTotalCollectionValue()
        assertEquals(36.0, totalValue, 0.01) // (2*3) + (30*1) = 6 + 30 = 36
    }
}
