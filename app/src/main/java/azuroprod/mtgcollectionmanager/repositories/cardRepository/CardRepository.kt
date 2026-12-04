package azuroprod.mtgcollectionmanager.repositories.cardRepository

import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse

interface CardRepository {
    fun getCards(ids: List<Int>)
    suspend fun searchCards(query: String) : ScryfallSearchResponse

    suspend fun autoComplete(query:String) : ScryfallSearchResponse
    suspend fun getCardById(id: String): Card
}