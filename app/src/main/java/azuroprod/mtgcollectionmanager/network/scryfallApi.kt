package azuroprod.mtgcollectionmanager.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

private val retrofit = Retrofit.Builder()
    .baseUrl("https://api.scryfall.com/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

interface ScryfallApiService {
    @GET("cards/search?order=edhrec&")
    suspend fun search(
        @Query("q") query: String
    ): ScryfallSearchResponse

    @GET("cards/autocomplete")
    suspend fun autoComplete(
        @Query("q") query: String
    ): ScryfallSearchResponse

    @GET("cards/{id}")
    suspend fun getCardById(
        @Path("id") id: String
    ): Card
}

object ScryfallApi {
    val retrofitService: ScryfallApiService by lazy {
        retrofit.create(ScryfallApiService::class.java)
    }
}
