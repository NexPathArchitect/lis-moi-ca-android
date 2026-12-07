package com.lismoica.lecture

import org.junit.Assert.assertEquals
import org.junit.Test

class NombreEnLettresTest {

    @Test
    fun petitsNombres() {
        assertEquals("zéro", nombreEnLettres(0))
        assertEquals("un", nombreEnLettres(1))
        assertEquals("seize", nombreEnLettres(16))
        assertEquals("trente", nombreEnLettres(30))
    }

    @Test
    fun etUn() {
        assertEquals("vingt et un", nombreEnLettres(21))
        assertEquals("soixante et onze", nombreEnLettres(71))
        assertEquals("quatre-vingt-un", nombreEnLettres(81))
    }

    @Test
    fun soixanteDixEtQuatreVingtDix() {
        assertEquals("soixante-quinze", nombreEnLettres(75))
        assertEquals("quatre-vingts", nombreEnLettres(80))
        assertEquals("quatre-vingt-onze", nombreEnLettres(91))
    }

    @Test
    fun centaines() {
        assertEquals("cent", nombreEnLettres(100))
        assertEquals("deux cents", nombreEnLettres(200))
        assertEquals("deux cent un", nombreEnLettres(201))
        assertEquals("cinq cents", nombreEnLettres(500))
    }

    @Test
    fun milliers() {
        assertEquals("mille", nombreEnLettres(1000))
        assertEquals("dix mille", nombreEnLettres(10000))
        assertEquals("mille deux cent cinquante", nombreEnLettres(1250))
        assertEquals("quatre-vingt mille", nombreEnLettres(80000))
        assertEquals("deux cent mille", nombreEnLettres(200000))
    }

    @Test
    fun millions() {
        assertEquals("un million", nombreEnLettres(1_000_000))
        assertEquals("deux millions trois cent mille", nombreEnLettres(2_300_000))
    }
}