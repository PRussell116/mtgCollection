package azuroprod.mtgcollectionmanager.database

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [CollectionCard::class], version = 3, exportSchema = true)
abstract class CollectionDatabase: RoomDatabase() {
    abstract fun collectionDao(): CollectionDao
}