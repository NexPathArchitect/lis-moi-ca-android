package com.lismoica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LectureDao {
    @Insert
    suspend fun ajouter(lecture: Lecture): Long

    @Query("SELECT * FROM Lecture ORDER BY date DESC")
    fun lectures(): Flow<List<Lecture>>
}
