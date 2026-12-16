package com.lismoica.ui.lire

import com.lismoica.lecture.preparerPourVoix
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class MessagesPriseTest {

    private val zone = ZoneId.of("America/Toronto")

    private fun millis(heure: Int, minute: Int) =
        LocalDateTime.of(2026, 12, 16, heure, minute).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `alerte affichee avec l heure`() {
        assertEquals(
            "Attention : vous avez déjà pris Dexilant ce matin à 8 h 05.",
            messageDoubleDose("Dexilant", millis(8, 5), zone).affichage,
        )
    }

    @Test
    fun `alerte lue a voix haute sans la lettre h`() {
        val voix = preparerPourVoix(messageDoubleDose("Dexilant", millis(8, 5), zone).voix, "fr")
        assertEquals("Attention : vous avez déjà pris Dexilant ce matin à huit heures cinq.", voix)
    }

    @Test
    fun `alerte du soir`() {
        assertEquals(
            "Attention : vous avez déjà pris D-tabs ce soir à 19 h 30.",
            messageDoubleDose("D-tabs", millis(19, 30), zone).affichage,
        )
    }

    @Test
    fun `prise enregistree`() {
        val message = messagePriseEnregistree(millis(14, 10), zone)
        assertEquals("Prise enregistrée à 14 h 10.", message.affichage)
        assertEquals("Prise enregistrée à quatorze heures dix.", preparerPourVoix(message.voix, "fr"))
    }
}