package com.lismoica.data.local

import com.lismoica.model.TypeNumero
import org.junit.Assert.assertEquals
import org.junit.Test

class TypeNumeroConverterTest {
    private val converter = TypeNumeroConverter()

    @Test
    fun `DIN round trip`() {
        assertEquals("DIN", converter.fromType(TypeNumero.DIN))
        assertEquals(TypeNumero.DIN, converter.toType("DIN"))
    }

    @Test
    fun `NPN round trip`() {
        assertEquals("NPN", converter.fromType(TypeNumero.NPN))
        assertEquals(TypeNumero.NPN, converter.toType("NPN"))
    }
}
