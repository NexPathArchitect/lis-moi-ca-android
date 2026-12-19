package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Accès Room aux [Categorie].
 */
@Dao
interface CategorieDao {
    /** Insère une catégorie et renvoie son ID généré. */
    @Insert
    suspend fun inserer(categorie: Categorie): Long

    /** Catégorie portant ce nom, ou `null` si aucune catégorie ne correspond. */
    @Query("SELECT * FROM Categorie WHERE nom = :nom")
    suspend fun parNom(nom: String): Categorie?

    /** Liste des catégories ordonnée par nom, réémise à chaque changement. */
    @Query("SELECT * FROM Categorie ORDER BY nom")
    fun toutes(): Flow<List<Categorie>>
}
