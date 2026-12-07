package com.lismoica.lecture

import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cas tirés des vraies lectures ML Kit des tests de faisabilité. */
class ExtraireNumerosTest {

    private fun din(numero: String) = NumeroTrouve(numero, TypeNumero.DIN)
    private fun npn(numero: String) = NumeroTrouve(numero, TypeNumero.NPN)

    @Test
    fun dinAvecEtiquette() {
        assertEquals(listOf(din("02354950")), extraireNumeros("DIN 02354950 90 Capsules"))
    }

    @Test
    fun etiquetteDinMalLue() {
        // Dexilant : « DIN » lu « bIN »
        assertEquals(listOf(din("02354950")), extraireNumeros("bIN 02354950"))
    }

    @Test
    fun lettresOAuLieuDeZeros() {
        // Acétaminophène Kirkland
        assertEquals(listOf(din("00605778")), extraireNumeros("DIN OO605778"))
    }

    @Test
    fun npnAvecTAuLieuDe1() {
        // Vitamine D3 Jamieson
        assertEquals(listOf(npn("80016452")), extraireNumeros("NPN 800T6452"))
    }

    @Test
    fun etiquetteColleeAuNumero() {
        assertEquals(listOf(din("02245246")), extraireNumeros("DIN02245246"))
    }

    @Test
    fun sansEtiquetteDinParDefaut() {
        assertEquals(listOf(din("02245246")), extraireNumeros("Apo 02245246 x"))
    }

    @Test
    fun sansEtiquetteNpnSiCommencePar8() {
        assertEquals(listOf(npn("80016452")), extraireNumeros("80016452"))
    }

    @Test
    fun autresNombresIgnores() {
        // no d'ordonnance, lot, UPC, date, téléphones
        val texte = "Rx 307198 (L) 0000021629 627617905902 2025-11-08 450 907 7555 1-877-637-7567"
        assertTrue(extraireNumeros(texte).isEmpty())
    }

    @Test
    fun motsDeHuitLettresIgnores() {
        assertTrue(extraireNumeros("CAPSULES MORNING Comprimé").isEmpty())
    }


    @Test
    fun dateSansTiretsIgnoree() {
        // Familiprix : date d'expiration 2027-03-10 lue « 20270310 »
        assertTrue(extraireNumeros("Exp 20270310").isEmpty())
    }
}