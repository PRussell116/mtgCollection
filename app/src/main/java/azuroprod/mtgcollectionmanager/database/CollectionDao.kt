package azuroprod.mtgcollectionmanager.database

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update

@Dao
interface CollectionDao {
    @Query ("SELECT * FROM collection")
    suspend fun getAll(): List<CollectionCard>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CollectionCard)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<CollectionCard>)

    @Delete
    suspend fun deleteCard(card: CollectionCard)

    @Update
    suspend fun updateCard(card: CollectionCard)

    @Query("SELECT SUM(count) from collection")
    suspend fun getNumberOfCards(): Int


    @Query("SELECT SUM(priceWhenAddedUSD * count) from collection")
    suspend fun getTotalCollectionValue(): Double


}