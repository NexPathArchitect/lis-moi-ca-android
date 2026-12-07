package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = ProduitReference::class,
            parentColumns = ["id"],
            childColumns = ["produitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["produitId"])],
)
data class IngredientReference(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val produitId: Long,
    val nom: String,
    val concentrationTexte: String,
    val concentration: Double?,
    val unite: String,
)
