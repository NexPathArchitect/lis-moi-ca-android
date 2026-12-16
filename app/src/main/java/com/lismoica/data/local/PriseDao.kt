package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PriseDao {
    @Insert
    suspend fun enregistrer(prise: Prise): Long

    /**
     * Dernière prise du médicament dans l'intervalle `date >= depuis`, ou `null`
     * si aucune prise n'existe dans la période. Le Repository ne traduit pas la
     * période matin/soir : c'est l'UI qui calcule `depuis`.
     */
    @Query(
        "SELECT * FROM Prise " +
            "WHERE medicamentId = :medicamentId AND date >= :depuis " +
            "ORDER BY date DESC LIMIT 1",
    )
    suspend fun derniereDepuis(medicamentId: Long, depuis: Long): Prise?
}
