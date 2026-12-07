package com.lismoica.lecture

import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** D-Tabs avec flash : 00821772 lu une fois 00321772. */
class VoteurNumerosTest {

    private val bon = NumeroTrouve("00821772", TypeNumero.DIN)
    private val faux = NumeroTrouve("00321772", TypeNumero.DIN)

    @Test
    fun pasConfirmeAvantLeSeuil() {
        val voteur = VoteurNumeros()
        voteur.ajouter(listOf(faux))
        voteur.ajouter(listOf(bon))
        voteur.ajouter(listOf(bon, bon)) // compte une seule fois par image
        assertNull(voteur.numeroConfirme())
    }

    @Test
    fun bonNumeroBatLaMauvaiseLecture() {
        val voteur = VoteurNumeros()
        voteur.ajouter(listOf(faux))
        repeat(3) { voteur.ajouter(listOf(bon)) }
        assertEquals(bon, voteur.numeroConfirme())
    }

    @Test
    fun reinitialiserEfface() {
        val voteur = VoteurNumeros()
        repeat(3) { voteur.ajouter(listOf(bon)) }
        voteur.reinitialiser()
        assertNull(voteur.numeroConfirme())
    }
}