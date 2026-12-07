package com.lismoica.lecture

/**
 * Prépare un texte pour la synthèse vocale (TextToSpeech).
 * Le texte lu ne va jamais directement à la voix (tests de faisabilité du 21 nov.) :
 * - « 1 000 UI » était lu « 1 zéro zéro zéro U-I » → « mille unités internationales » ;
 * - « D-TABS » était épelé → les mots en majuscules passent en minuscules ;
 * - le DIN est lu chiffre par chiffre, par sécurité.
 * [langue] : "fr" ou "en". En anglais, les nombres restent en chiffres (bien lus par la voix anglaise).
 */
fun preparerPourVoix(texte: String, langue: String): String {
    val francais = langue != "en"
    var t = texte

    // 1. Séparateurs de milliers : « 10 000 » et « 1,000 » → « 10000 », « 1000 »
    var avant: String
    do {
        avant = t
        t = t.replace(Regex("(\\d)[ \\u00A0\\u202F,](\\d{3})(?!\\d)"), "$1$2")
    } while (t != avant)

    // 2. Numéro de 8 chiffres (DIN, NPN) : chiffre par chiffre
    t = t.replace(Regex("(?<![\\p{L}\\d])\\d{8}(?![\\p{L}\\d])")) { resultat ->
        resultat.value.map { chiffre(it, francais) }.joinToString(", ")
    }

    // 3. Nombre suivi d'une unité : « 30 mg » → « trente milligrammes »
    t = t.replace(UNITE_APRES_NOMBRE) { resultat ->
        val nombre = resultat.groupValues[1]
        val unite = resultat.groupValues[2]
        val pluriel = nombre.replace(',', '.').toDouble() >= 2
        "${nombreAPrononcer(nombre, francais)} ${uniteEnMots(unite, pluriel, francais)}"
    }

    // 4. Autres nombres
    t = t.replace(Regex("(?<![\\p{L}\\d.,])\\d+(?:[.,]\\d+)?(?![\\p{L}\\d])")) { resultat ->
        nombreAPrononcer(resultat.value, francais)
    }

    // 5. Sigles épelés (« DIN » était lu « daïne ») ; autres mots en majuscules en minuscules,
    //    pour ne pas les épeler : « D-TABS » → « D-tabs »
    t = t.replace(Regex("(?<!\\p{L})\\p{Lu}{2,}(?!\\p{L})")) { resultat ->
        SIGLES[resultat.value] ?: resultat.value.lowercase()
    }
    return t
}

private val SIGLES = mapOf("DIN" to "D. I. N.", "NPN" to "N. P. N.")
private val UNITE_APRES_NOMBRE = Regex(
    "(?<![\\p{L}\\d.,])(\\d+(?:[.,]\\d+)?) ?(UNITÉS|UNITES|UNITÉ|UNITE|UNITS|UNIT|MCG|µG|UG|MG|ML|UI|IU|1U)(?!\\p{L})",
    RegexOption.IGNORE_CASE
)

private val CHIFFRES_EN = listOf("zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine")

private fun chiffre(c: Char, francais: Boolean): String =
    if (francais) nombreEnLettres((c - '0').toLong()) else CHIFFRES_EN[c - '0']

/** « 1,25 » → « un virgule vingt-cinq » en français ; « 1.25 » en anglais. */
private fun nombreAPrononcer(nombre: String, francais: Boolean): String {
    if (!francais) return nombre.replace(',', '.')
    val morceaux = nombre.split(',', '.')
    val entier = morceaux[0].toLongOrNull() ?: return nombre
    if (morceaux.size == 1) return nombreEnLettres(entier)
    val decimales = morceaux[1]
    val apresVirgule =
        if (decimales.startsWith("0")) decimales.map { chiffre(it, true) }.joinToString(" ")
        else nombreEnLettres(decimales.toLong())
    return "${nombreEnLettres(entier)} virgule $apresVirgule"
}

private fun uniteEnMots(unite: String, pluriel: Boolean, francais: Boolean): String {
    // « µ ».uppercase() donne la lettre grecque « Μ » : on remplace µ par u avant
    val (singulier, plurielMot) = when (unite.replace("µ", "u").uppercase()) {
        "UI", "IU", "1U" ->
            if (francais) "unité internationale" to "unités internationales"
            else "international unit" to "international units"
        "MG" -> if (francais) "milligramme" to "milligrammes" else "milligram" to "milligrams"
        "MCG", "UG" -> if (francais) "microgramme" to "microgrammes" else "microgram" to "micrograms"
        "ML" -> if (francais) "millilitre" to "millilitres" else "millilitre" to "millilitres"
        else -> if (francais) "unité" to "unités" else "unit" to "units"
    }
    return if (pluriel) plurielMot else singulier
}