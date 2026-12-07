package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategorieDao {
    @Insert
    suspend fun inserer(categorie: Categorie): Long

    @Query("SELECT * FROM Categorie WHERE nom = :nom")
    suspend fun parNom(nom: String): Categorie?

    @Query("SELECT * FROM Categorie ORDER BY nom")
    fun toutes(): Flow<List<Categorie>>
}
