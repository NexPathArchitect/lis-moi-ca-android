package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicamentDao {
    @Insert
    suspend fun enregistrer(medicament: Medicament): Long

    @Query("SELECT * FROM Medicament WHERE id = :id")
    suspend fun parId(id: Long): Medicament?

    @Query("SELECT * FROM Medicament WHERE produitId = :produitId AND actif = 1 ORDER BY dateAjout DESC LIMIT 1")
    suspend fun parProduitId(produitId: Long): Medicament?

    @Query("SELECT * FROM Medicament WHERE actif = 1 ORDER BY dateAjout DESC")
    fun medicaments(): Flow<List<Medicament>>
}
