package azuroprod.mtgcollectionmanager.repositories.collectionRepository

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import azuroprod.mtgcollectionmanager.database.CollectionDao
import azuroprod.mtgcollectionmanager.database.CollectionDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CollectionRepositoryModule {
    @Singleton
    @Provides
    fun provideDB(
        @ApplicationContext context: Context
    ) = Room.databaseBuilder<CollectionDatabase>(
        context = context,
        name = "collection-database"
    )
        .setDriver(AndroidSQLiteDriver())
        .fallbackToDestructiveMigration()
        .build()
    
    @Singleton
    @Provides
    fun provideCollectionDao(collectionDb: CollectionDatabase) = collectionDb.collectionDao()

    @Singleton
    @Provides
    fun provideCollectionRepo(collectionDao: CollectionDao): CollectionRepository =
        CollectionRepositoryImpl(collectionDao)
}

