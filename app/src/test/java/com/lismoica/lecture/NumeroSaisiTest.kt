package com.lismoica.lecture

import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumeroSaisiTest {

    @Test
    fun dinValide() {
        assertEquals(NumeroTrouve("02354950", TypeNumero.DIN), numeroSaisi("02354950"))
    }

    @Test
    fun npnSiCommencePar8() {
        assertEquals(NumeroTrouve("80016452", TypeNumero.NPN), numeroSaisi("80016452"))
    }

    @Test
    fun espacesEtTiretsIgnores() {
        assertEquals(NumeroTrouve("02354950", TypeNumero.DIN), numeroSaisi("0235 4950"))
        assertEquals(NumeroTrouve("02354950", TypeNumero.DIN), numeroSaisi("0235-4950"))
    }

    @Test
    fun mauvaiseLongueurRefusee() {
        assertNull(numeroSaisi(""))
        assertNull(numeroSaisi("0235495"))
        assertNull(numeroSaisi("023549500"))
    }

    @Test
    fun lettresRefusees() {
        assertNull(numeroSaisi("0235495a"))
    }
}