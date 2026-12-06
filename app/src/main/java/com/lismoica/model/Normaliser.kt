package com.lismoica.model

import java.text.Normalizer

/**
 * Normalise un texte avant une comparaison (OCR, concordance avec l'API) :
 * - majuscules, sans accents, espaces simplifiées ;
 * - « 10 000 » → « 10000 », « 1,000 » → « 1000 », « 1,25 » → « 1.25 » ;
 * - unités uniformisées : UI (UI, IU, 1U, UNIT, UNITÉ), MCG (mcg, µg), MG.
 */
fun normaliser(texte: String): String {
    var t = texte
        .replace("µ", "MC")                                  // µg → MCg (avant les majuscules)
    t = Normalizer.normalize(t, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")                      // enlève les accents
        .uppercase()
        .replace(Regex("[\\s\\u00A0\\u202F]+"), " ")         // espaces, y compris insécables

    // Séparateurs de milliers : « 10 000 » et « 1,000 » → « 10000 », « 1000 »
    var avant: String
    do {
        avant = t
        t = t.replace(Regex("(\\d)[ ,](\\d{3})(?!\\d)"), "$1$2")
    } while (t != avant)
    // Virgule décimale : « 1,25 » → « 1.25 »
    t = t.replace(Regex("(\\d),(\\d)"), "$1.$2")

    // Unités, seulement après un nombre
    t = t.replace(Regex("(\\d) ?(UNITES|UNITE|UNITS|UNIT|IU|UI|1U)\\b"), "$1 UI")
    t = t.replace(Regex("(\\d) ?(MCG|UG)\\b"), "$1 MCG")
    t = t.replace(Regex("(\\d) ?MG\\b"), "$1 MG")
    return t.trim()
}