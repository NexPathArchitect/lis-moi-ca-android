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
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["produitId"])],
)
data class Medicament(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val produitId: Long,
    val nomAffiche: String,
    val posologie: String,
    val codeBarres: String?,
    val dateAjout: Long,
    val actif: Boolean = true,
)
