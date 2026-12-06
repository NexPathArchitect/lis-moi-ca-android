package com.lismoica.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Cas tirés des tests de faisabilité (étiquettes et réponses de l'API DPD). */
class NormaliserTest {

    @Test
    fun separateurDeMilliersAvecEspace() {
        assertEquals("VITAMINE D3 10000 UI", normaliser("Vitamine D3 10 000 UI"))
    }

    @Test
    fun separateurDeMilliersAvecVirguleEtIU() {
        assertEquals("1000 UI", normaliser("1,000 IU"))
    }

    @Test
    fun uniteMalLue1U() {
        assertEquals("1000 UI", normaliser("1,000 1U"))
    }

    @Test
    fun virguleDecimale() {
        assertEquals("APO-INDAPAMIDE 1.25 MG", normaliser("Apo-Indapamide 1,25 mg"))
    }

    @Test
    fun uniteDeLApi() {
        assertEquals("10000 UI", normaliser("10000 Unité"))
    }

    @Test
    fun microgrammes() {
        assertEquals("25 MCG", normaliser("25 µg"))
    }

    @Test
    fun accentsEnleves() {
        assertEquals("ACETAMINOPHENE 500 MG", normaliser("Acétaminophène 500 mg"))
    }
}