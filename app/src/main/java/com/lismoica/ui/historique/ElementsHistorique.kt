package com.lismoica.ui.historique

import com.lismoica.data.local.Lecture
import com.lismoica.data.local.Medicament
import com.lismoica.ui.lire.nomLisible
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Une ligne de l'historique, prête à afficher et à lire à voix haute. */
data class ElementHistorique(
    val id: Long,
    val titre: String,
    val date: String,
    val texteVoix: String,
)

private val FORMAT_DATE: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMMM yyyy, H 'h' mm", Locale.CANADA_FRENCH)

/** Ex. : « 11 décembre 2026, 12 h 24 ». Le mois est en toutes lettres pour que TalkBack le lise bien. */
fun dateLisible(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    FORMAT_DATE.format(Instant.ofEpochMilli(millis).atZone(zone))

/**
 * Titre d'une lecture : le nom du médicament lié (« Dexilant »),
 * sinon la première phrase de ce que la voix a dit, sinon « Lecture ».
 */
fun titreLecture(lecture: Lecture, medicament: Medicament?): String {
    if (medicament != null && medicament.nomAffiche.isNotBlank()) {
        return nomLisible(medicament.nomAffiche)
    }
    val premierePhrase = lecture.texteVoix.substringBefore(".").trim()
    return premierePhrase.ifBlank { "Lecture" }
}

/** Associe chaque lecture à son médicament ; l'ordre des lectures est gardé (la plus récente en premier). */
fun elementsHistorique(
    lectures: List<Lecture>,
    medicaments: List<Medicament>,
    zone: ZoneId = ZoneId.systemDefault(),
): List<ElementHistorique> {
    val parId = medicaments.associateBy { it.id }
    return lectures.map { lecture ->
        ElementHistorique(
            id = lecture.id,
            titre = titreLecture(lecture, lecture.medicamentId?.let { parId[it] }),
            date = dateLisible(lecture.date, zone),
            texteVoix = lecture.texteVoix,
        )
    }
}