package azuroprod.mtgcollectionmanager.repositories.cardRepository

import android.util.Log
import azuroprod.mtgcollectionmanager.network.Card
import azuroprod.mtgcollectionmanager.network.ScryfallApiService
import azuroprod.mtgcollectionmanager.network.ScryfallSearchResponse

class CardRepositoryImpl(
    val scryfallApi: ScryfallApiService

) : CardRepository {

    override fun getCards(ids: List<Int>) {
        TODO("Not yet implemented")
    }

    override suspend fun searchCards(query: String): ScryfallSearchResponse {
        val res = scryfallApi.search(query)
        Log.d(TAG, "searchCards: $res ")
        return res

    }

    override suspend fun autoComplete(query: String): ScryfallSearchResponse {
        return scryfallApi.autoComplete(query)
    }

    override suspend fun getCardById(id: String): Card{
        Log.d(TAG, "getCardById: $id")
        val card = scryfallApi.getCardById(id)
        return card
    }

    companion object{
        const val TAG = "CardRepositoryImpl"
    }
}