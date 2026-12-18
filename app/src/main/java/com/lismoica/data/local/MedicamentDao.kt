package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Accès Room aux [Medicament] sauvegardés.
 */
@Dao
interface MedicamentDao {
    /** Insère un médicament et renvoie son ID généré. */
    @Insert
    suspend fun enregistrer(medicament: Medicament): Long

    /** Médicament dont l'ID est donné, ou `null` s'il n'existe pas. */
    @Query("SELECT * FROM Medicament WHERE id = :id")
    suspend fun parId(id: Long): Medicament?

    /** Médicament actif le plus récent rattaché au produit, ou `null` si aucun médicament actif n'existe. */
    @Query("SELECT * FROM Medicament WHERE produitId = :produitId AND actif = 1 ORDER BY dateAjout DESC LIMIT 1")
    suspend fun parProduitId(produitId: Long): Medicament?

    /** Médicaments actifs ordonnés par date d'ajout décroissante, réémis à chaque changement. */
    @Query("SELECT * FROM Medicament WHERE actif = 1 ORDER BY dateAjout DESC")
    fun medicaments(): Flow<List<Medicament>>
}
