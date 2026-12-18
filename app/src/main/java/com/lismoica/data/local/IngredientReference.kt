package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Ingrédient actif d'un [ProduitReference], copié de l'API Santé Canada puis mis en cache localement.
 * [concentrationTexte] conserve le texte brut de l'API ; [concentration] est la valeur numérique
 * extraite, `null` si la concentration ne se laisse pas lire.
 */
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
