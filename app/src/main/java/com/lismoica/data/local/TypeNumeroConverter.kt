package com.lismoica.data.local

import androidx.room.TypeConverter
import com.lismoica.model.TypeNumero

class TypeNumeroConverter {
    @TypeConverter
    fun fromType(type: TypeNumero): String = type.name

    @TypeConverter
    fun toType(value: String): TypeNumero = TypeNumero.valueOf(value)
}
