package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.lismoica.model.TypeNumero

@Dao
interface ProduitReferenceDao {
    @Insert
    suspend fun inserer(produit: ProduitReference): Long

    @Update
    suspend fun mettreAJour(produit: ProduitReference)

    @Query("SELECT * FROM ProduitReference WHERE type = :type AND numero = :numero")
    suspend fun parNumero(type: TypeNumero, numero: String): ProduitReference?

    @Insert
    suspend fun insererIngredients(ingredients: List<IngredientReference>)

    @Query("DELETE FROM IngredientReference WHERE produitId = :produitId")
    suspend fun supprimerIngredients(produitId: Long)

    @Query("SELECT * FROM IngredientReference WHERE produitId = :produitId ORDER BY id")
    suspend fun ingredientsPour(produitId: Long): List<IngredientReference>
}
