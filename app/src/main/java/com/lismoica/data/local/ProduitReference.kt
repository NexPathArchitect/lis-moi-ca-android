package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.lismoica.model.TypeNumero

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
