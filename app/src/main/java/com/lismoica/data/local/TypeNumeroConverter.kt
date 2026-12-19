package com.lismoica.data.local

import androidx.room.TypeConverter
import com.lismoica.model.TypeNumero

/**
 * Convertit l'énumération [TypeNumero] en texte SQLite et inversement, pour la persistance Room.
 * La valeur stockée est le nom de l'énuméré (`DIN` ou `NPN`).
 */
class TypeNumeroConverter {
    /** Énuméré converti en son nom de chaîne. */
    @TypeConverter
    fun fromType(type: TypeNumero): String = type.name

    /** Nom de chaîne reconverti en énuméré. */
    @TypeConverter
    fun toType(value: String): TypeNumero = TypeNumero.valueOf(value)
}
