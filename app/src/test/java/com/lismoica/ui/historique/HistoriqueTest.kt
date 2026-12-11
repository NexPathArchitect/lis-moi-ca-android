package com.lismoica.ui.historique

import com.lismoica.data.local.Lecture
import com.lismoica.data.local.Medicament
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class HistoriqueTest {

    private val montreal = ZoneId.of("America/Toronto")

    private fun millis(annee: Int, mois: Int, jour: Int, heure: Int, minute: Int) =
        LocalDateTime.of(annee, mois, jour, heure, minute).atZone(montreal).toInstant().toEpochMilli()

    private fun lecture(id: Long, date: Long, texteVoix: String, medicamentId: Long?) = Lecture(
        id = id, date = date, texteLu = "", texteVoix = texteVoix,
        langue = "fr", categorieId = 1, medicamentId = medicamentId,
    )

    private fun medicament(id: Long, nom: String) = Medicament(
        id = id, produitId = id, nomAffiche = nom, posologie = "", codeBarres = null, dateAjout = 0,
    )

    @Test
    fun `date en toutes lettres`() {
        assertEquals("11 décembre 2026, 12 h 24", dateLisible(millis(2026, 12, 11, 12, 24), montreal))
    }

    @Test
    fun `minutes sur deux chiffres`() {
        assertEquals("2 décembre 2026, 9 h 05", dateLisible(millis(2026, 12, 2, 9, 5), montreal))
    }

    @Test
    fun `titre du medicament lisible`() {
        val l = lecture(1, 0, "Dexilant. Dexlansoprazole trente milligrammes.", 7)
        assertEquals("Dexilant", titreLecture(l, medicament(7, "DEXILANT")))
    }

    @Test
    fun `sans medicament on prend la premiere phrase de la voix`() {
        val l = lecture(1, 0, "Numéro inconnu. Vérifiez le numéro.", null)
        assertEquals("Numéro inconnu", titreLecture(l, null))
    }

    @Test
    fun `texte vide donne Lecture`() {
        assertEquals("Lecture", titreLecture(lecture(1, 0, "", null), null))
    }

    @Test
    fun `chaque lecture retrouve son medicament et garde son ordre`() {
        val lectures = listOf(
            lecture(2, millis(2026, 12, 11, 12, 24), "D-tabs.", 9),
            lecture(1, millis(2026, 12, 7, 20, 1), "Dexilant.", 7),
        )
        val medicaments = listOf(medicament(7, "DEXILANT"), medicament(9, "D-TABS"))
        val elements = elementsHistorique(lectures, medicaments, montreal)
        assertEquals(listOf("D-tabs", "Dexilant"), elements.map { it.titre })
        assertEquals(listOf(2L, 1L), elements.map { it.id })
        assertEquals("7 décembre 2026, 20 h 01", elements[1].date)
    }
}