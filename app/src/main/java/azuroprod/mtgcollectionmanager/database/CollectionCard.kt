package azuroprod.mtgcollectionmanager.database

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "collection")
data class CollectionCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "count") val count: Int,
    @ColumnInfo(name = "img") val img: String?,
    @ColumnInfo(name = "priceWhenAddedUSD") val priceWhenAddedUSD: Double

)
