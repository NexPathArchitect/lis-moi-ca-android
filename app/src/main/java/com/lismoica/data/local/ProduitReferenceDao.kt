package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.lismoica.model.TypeNumero

/**
 * Accès Room aux [ProduitReference] et à leurs [IngredientReference].
 */
@Dao
interface ProduitReferenceDao {
    /** Insère un produit de référence et renvoie son ID généré. */
    @Insert
    suspend fun inserer(produit: ProduitReference): Long

    /** Met à jour un produit existant (nom, fabricant, code, date de mise à jour). */
    @Update
    suspend fun mettreAJour(produit: ProduitReference)

    /** Produit correspondant au type et au numéro, ou `null` si aucun produit n'est en cache. */
    @Query("SELECT * FROM ProduitReference WHERE type = :type AND numero = :numero")
    suspend fun parNumero(type: TypeNumero, numero: String): ProduitReference?

    /** Insère la liste des ingrédients d'un produit. */
    @Insert
    suspend fun insererIngredients(ingredients: List<IngredientReference>)

    /** Retire tous les ingrédients du produit avant la réinsertion (mise à jour par remplacement). */
    @Query("DELETE FROM IngredientReference WHERE produitId = :produitId")
    suspend fun supprimerIngredients(produitId: Long)

    /** Ingrédients du produit ordonnés par ID. */
    @Query("SELECT * FROM IngredientReference WHERE produitId = :produitId ORDER BY id")
    suspend fun ingredientsPour(produitId: Long): List<IngredientReference>
}
