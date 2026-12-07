package com.lismoica.lecture

import org.junit.Assert.assertEquals
import org.junit.Test

/** Phrases des tests vocaux de faisabilité (21 nov.). */
class PreparerPourVoixTest {

    private fun fr(texte: String) = preparerPourVoix(texte, "fr")
    private fun en(texte: String) = preparerPourVoix(texte, "en")

    @Test
    fun decimaleEtMilligramme() {
        // Test 1 : Apo-Indapamide 1,25 mg (moins de 2 : singulier)
        assertEquals("Apo-Indapamide un virgule vingt-cinq milligramme", fr("Apo-Indapamide 1,25 mg"))
    }

    @Test
    fun marqueEnMajusculesEtUnite() {
        // Test 2 : D-TABS était épelé
        assertEquals("D-tabs dix mille unités", fr("D-TABS 10000 Unité"))
    }

    @Test
    fun milleUnitesInternationales() {
        // Test 3 : « 1 zéro zéro zéro U-I »
        assertEquals("Vitamine D3 mille unités internationales", fr("Vitamine D3 1 000 UI"))
        assertEquals("mille unités internationales", fr("1,000 IU"))
        assertEquals("mille unités internationales", fr("1000 1U"))
    }

    @Test
    fun dinChiffreParChiffre() {
        // Test 4 : « DIN » était lu « daïne » par la voix Samsung → épelé
        assertEquals("D. I. N. zéro, deux, trois, cinq, quatre, neuf, cinq, zéro", fr("DIN 02354950"))
    }

    @Test
    fun posologieEnMajuscules() {
        // Test 5
        assertEquals("un comprimé semaine toujours", fr("1 COMPRIMÉ SEMAINE TOUJOURS"))
    }

    @Test
    fun posologieNormale() {
        // Test 6
        assertEquals("Prendre un comprimé deux fois par jour", fr("Prendre 1 comprimé 2 fois par jour"))
    }

    @Test
    fun dosageSimple() {
        assertEquals("Dexilant trente milligrammes", fr("Dexilant 30 mg"))
        assertEquals("Vitamine D vingt-cinq microgrammes", fr("Vitamine D 25 µg"))
    }

    @Test
    fun anglais() {
        // Test 7 : à lire avec la voix anglaise
        assertEquals("take 1 capsule once daily", en("TAKE 1 CAPSULE ONCE DAILY"))
        assertEquals("Vitamin D3 1000 international units", en("Vitamin D3 1,000 IU"))
        assertEquals("D. I. N. zero, two, three, five, four, nine, five, zero", en("DIN 02354950"))
    }

}