package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Accès Room aux [Lecture] de l'historique.
 */
@Dao
interface LectureDao {
    /** Ajoute une lecture et renvoie son ID généré. */
    @Insert
    suspend fun ajouter(lecture: Lecture): Long

    /** Historique ordonné par date décroissante, réémis à chaque changement. */
    @Query("SELECT * FROM Lecture ORDER BY date DESC")
    fun lectures(): Flow<List<Lecture>>
}
