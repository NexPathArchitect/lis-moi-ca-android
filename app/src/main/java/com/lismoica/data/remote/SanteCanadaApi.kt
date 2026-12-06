package com.lismoica.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface SanteCanadaApi {
    @GET("drug/drugproduct/")
    suspend fun chercherParDin(
        @Query("din") din: String,
        @Query("lang") lang: String = "fr",
        @Query("type") type: String = "json",
    ): List<ProduitDpd>

    @GET("drug/activeingredient/")
    suspend fun ingredients(
        @Query("id") drugCode: Int,
        @Query("lang") lang: String = "fr",
        @Query("type") type: String = "json",
    ): List<IngredientDpd>
}
