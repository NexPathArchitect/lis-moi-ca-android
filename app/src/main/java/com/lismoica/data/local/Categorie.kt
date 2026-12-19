package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Catégorie d'une lecture : Médicament, Courrier, Menu ou Autre.
 * Le nom est unique ; les quatre catégories par défaut sont insérées à la création de la base.
 */
@Entity(indices = [Index(value = ["nom"], unique = true)])
data class Categorie(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
)
