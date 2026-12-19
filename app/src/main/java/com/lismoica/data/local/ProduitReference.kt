package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.lismoica.model.TypeNumero

/**
 * Produit de référence reconnu par l'API Santé Canada, mis en cache localement.
 * L'association [type] + [numero] est unique : un même produit n'est inséré qu'une seule fois,
 * puis mis à jour. [numero] conserve le DIN/NPN sous forme de chaîne (zéro initial gardé).
 */
@Entity(
    indices = [Index(value = ["type", "numero"], unique = true)],
)
data class ProduitReference(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val numero: String,
    val type: TypeNumero,
    val nomOfficiel: String,
    val fabricant: String,
    val drugCode: Int?,
    val dateMaj: Long,
)
