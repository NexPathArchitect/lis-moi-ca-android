package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Prise de médicament enregistrée par l'utilisateur après la lecture de l'étiquette.
 * Contrairement à [Lecture], qui garde l'historique vocal de lecture, [Prise]
 * enregistre qu'un médicament a été pris à une date et heure données.
 */
@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Medicament::class,
            parentColumns = ["id"],
            childColumns = ["medicamentId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["medicamentId"])],
)
data class Prise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicamentId: Long,
    val date: Long,
)
