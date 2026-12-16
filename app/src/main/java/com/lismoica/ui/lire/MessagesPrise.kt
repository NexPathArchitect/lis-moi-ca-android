package com.lismoica.ui.lire

import java.time.Instant
import java.time.ZoneId

/**
 * Textes du bouton « Pris » et de l'alerte de double dose.
 * [affichage] va à l'écran (« 8 h 05 ») ; [voix] passe ensuite dans preparerPourVoix()
 * (« 8 heures 05 » → « huit heures cinq » : la voix lisait le « h » comme une lettre).
 * L'app informe seulement : aucun conseil médical.
 */
data class MessagePrise(
    val affichage: String,
    val voix: String,
)

/** 8 h 05 → affichage « 8 h 05 », voix « 8 heures 05 ». */
private fun heure(date: Long, zone: ZoneId, separateur: String): String {
    val moment = Instant.ofEpochMilli(date).atZone(zone)
    return "${moment.hour}$separateur${"%02d".format(moment.minute)}"
}

fun heureAffichee(date: Long, zone: ZoneId = ZoneId.systemDefault()): String = heure(date, zone, " h ")

/** « Attention : vous avez déjà pris Dexilant ce matin à 8 h 05. » */
fun messageDoubleDose(nom: String, datePrise: Long, zone: ZoneId = ZoneId.systemDefault()): MessagePrise {
    val debut = "Attention : vous avez déjà pris $nom ${momentDeLaJournee(datePrise, zone)} à "
    return MessagePrise(
        affichage = debut + heure(datePrise, zone, " h ") + ".",
        voix = debut + heure(datePrise, zone, " heures ") + ".",
    )
}

/** « Prise enregistrée à 8 h 05. » */
fun messagePriseEnregistree(datePrise: Long, zone: ZoneId = ZoneId.systemDefault()): MessagePrise =
    MessagePrise(
        affichage = "Prise enregistrée à ${heure(datePrise, zone, " h ")}.",
        voix = "Prise enregistrée à ${heure(datePrise, zone, " heures ")}.",
    )