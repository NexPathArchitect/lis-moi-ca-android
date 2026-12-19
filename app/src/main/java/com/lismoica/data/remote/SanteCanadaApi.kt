package com.lismoica.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface Retrofit de l'API publique Santé Canada (DPD). Deux appels : le produit par DIN,
 * puis ses ingrédients actifs par code produit.
 */
interface SanteCanadaApi {
    /** Produits correspondant au DIN donné, en français et en JSON. */
    @GET("drug/drugproduct/")
    suspend fun chercherParDin(
        @Query("din") din: String,
        @Query("lang") lang: String = "fr",
        @Query("type") type: String = "json",
    ): List<ProduitDpd>

    /** Ingrédients actifs du produit repéré par [drugCode]. */
    @GET("drug/activeingredient/")
    suspend fun ingredients(
        @Query("id") drugCode: Int,
        @Query("lang") lang: String = "fr",
        @Query("type") type: String = "json",
    ): List<IngredientDpd>
}
