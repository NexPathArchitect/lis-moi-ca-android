package com.lismoica.ui.lire

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class PeriodePriseTest {

    private val zone = ZoneId.of("America/Toronto")

    private fun millis(jour: Int, heure: Int, minute: Int = 0) =
        LocalDateTime.of(2026, 12, jour, heure, minute).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `le matin la periode commence a minuit`() {
        assertEquals(millis(16, 0), debutPeriode(millis(16, 8, 5), zone))
    }

    @Test
    fun `apres midi la periode commence a midi`() {
        assertEquals(millis(16, 12), debutPeriode(millis(16, 19, 30), zone))
    }

    @Test
    fun `midi pile appartient au soir`() {
        assertEquals(millis(16, 12), debutPeriode(millis(16, 12), zone))
    }

    @Test
    fun `cas limite une prise a 23 h n est pas dans le matin suivant`() {
        val priseDeLaVeille = millis(15, 23)
        val scanA1h = millis(16, 1)
        // La prise de 23 h est avant le début de la période : pas d'alerte
        assertEquals(true, priseDeLaVeille < debutPeriode(scanA1h, zone))
    }

    @Test
    fun `moment de la journee`() {
        assertEquals("ce matin", momentDeLaJournee(millis(16, 8, 5), zone))
        assertEquals("cet après-midi", momentDeLaJournee(millis(16, 14, 10), zone))
        assertEquals("ce soir", momentDeLaJournee(millis(16, 19, 30), zone))
    }
}