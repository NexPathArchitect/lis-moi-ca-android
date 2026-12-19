package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Lecture gardée dans l'historique : texte lu sur l'étiquette et texte préparé pour la voix.
 * La catégorie est référencée par [categorieId] ; le médicament lié est [medicamentId],
 * qui devient `null` si ce médicament est supprimé (SET_NULL).
 */
@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Categorie::class,
            parentColumns = ["id"],
            childColumns = ["categorieId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = Medicament::class,
            parentColumns = ["id"],
            childColumns = ["medicamentId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["categorieId"]),
        Index(value = ["medicamentId"]),
    ],
)
data class Lecture(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val texteLu: String,
    val texteVoix: String,
    val langue: String,
    val categorieId: Long,
    val medicamentId: Long?,
    val favori: Boolean = false,
)
