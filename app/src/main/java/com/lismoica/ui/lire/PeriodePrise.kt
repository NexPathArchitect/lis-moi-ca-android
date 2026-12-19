package com.lismoica.ui.lire

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * Période utilisée pour l'alerte de double dose (contrat v1.6) :
 * matin = de minuit à midi, soir = de midi à minuit.
 * Cas limite voulu : une prise à 23 h puis un scan à 1 h, c'est un nouveau matin, donc pas d'alerte.
 */
private val MIDI: LocalTime = LocalTime.NOON

/** Début de la période en cours : minuit avant midi, midi après. C'est le « depuis » passé au Repository. */
fun debutPeriode(maintenant: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
    val moment = Instant.ofEpochMilli(maintenant).atZone(zone)
    val debut = if (moment.toLocalTime().isBefore(MIDI)) {
        moment.toLocalDate().atStartOfDay(zone)
    } else {
        moment.toLocalDate().atTime(MIDI).atZone(zone)
    }
    return debut.toInstant().toEpochMilli()
}

/** « ce matin » avant midi, « cet après-midi » avant 18 h, « ce soir » ensuite. */
fun momentDeLaJournee(date: Long, zone: ZoneId = ZoneId.systemDefault()): String {
    val heure = Instant.ofEpochMilli(date).atZone(zone).hour
    return when {
        heure < 12 -> "ce matin"
        heure < 18 -> "cet après-midi"
        else -> "ce soir"
    }
}