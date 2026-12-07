package com.lismoica.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(indices = [Index(value = ["nom"], unique = true)])
data class Categorie(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
)
