package com.lismoica.lecture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoireTexteTest {

    @Test
    fun garderLeNomLuAvantLeDin() {
        // Pot de pharmacie : le nom est sur la face avant, le DIN sur le côté
        val memoire = MemoireTexte()
        memoire.ajouter("4 D-TABS 10 000 UI, CO\nPRENDRE 1 COMPRIME")
        repeat(20) { memoire.ajouter("27 Juin 2026\n00821772") }
        assertTrue(memoire.texte().contains("D-TABS 10 000 UI"))
        assertTrue(memoire.texte().contains("00821772"))
    }

    @Test
    fun lignesEnDoubleGardeesUneFois() {
        val memoire = MemoireTexte()
        memoire.ajouter("AURO METFORMIN 500 MG")
        memoire.ajouter("AURO METFORMIN 500 MG")
        assertEquals("AURO METFORMIN 500 MG", memoire.texte())
    }

    @Test
    fun lesPlusAnciennesSontOubliees() {
        val memoire = MemoireTexte(maxLignes = 2)
        memoire.ajouter("A\nB\nC")
        assertEquals("B\nC", memoire.texte())
    }

    @Test
    fun ligneReluRedevientRecente() {
        val memoire = MemoireTexte(maxLignes = 2)
        memoire.ajouter("A\nB")
        memoire.ajouter("A")
        memoire.ajouter("C")
        assertEquals("A\nC", memoire.texte())
    }

    @Test
    fun vider() {
        val memoire = MemoireTexte()
        memoire.ajouter("DEXILANT 30 mg")
        memoire.vider()
        assertEquals("", memoire.texte())
    }
}
