package com.lismoica.lecture

private val UNITES = listOf(
    "zéro", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf",
    "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize", "dix-sept", "dix-huit", "dix-neuf"
)
private val DIZAINES = listOf(
    "", "", "vingt", "trente", "quarante", "cinquante", "soixante", "soixante", "quatre-vingt", "quatre-vingt"
)

/**
 * Écrit un nombre entier en lettres, en français (0 à 999 999 999).
 * Pour la voix : « 1000 » doit être lu « mille », pas « dix zéro zéro » (test de faisabilité no 3).
 * Au-delà de 999 999 999, renvoie les chiffres tels quels.
 */
fun nombreEnLettres(n: Long): String {
    if (n < 0 || n > 999_999_999) return n.toString()
    if (n == 0L) return "zéro"
    val millions = (n / 1_000_000).toInt()
    val milliers = ((n / 1_000) % 1_000).toInt()
    val reste = (n % 1_000).toInt()

    val parties = mutableListOf<String>()
    if (millions > 0) parties += if (millions == 1) "un million" else "${moinsDeMille(millions)} millions"
    if (milliers > 0) parties += if (milliers == 1) "mille" else "${sansPluriel(moinsDeMille(milliers))} mille"
    if (reste > 0) parties += moinsDeMille(reste)
    return parties.joinToString(" ")
}

private fun moinsDeCent(n: Int): String {
    if (n < 20) return UNITES[n]
    val dizaine = n / 10
    val unite = n % 10
    return when (dizaine) {
        7, 9 -> if (dizaine == 7 && unite == 1) "soixante et onze"
        else "${DIZAINES[dizaine]}-${UNITES[10 + unite]}"
        8 -> if (unite == 0) "quatre-vingts" else "quatre-vingt-${UNITES[unite]}"
        else -> when (unite) {
            0 -> DIZAINES[dizaine]
            1 -> "${DIZAINES[dizaine]} et un"
            else -> "${DIZAINES[dizaine]}-${UNITES[unite]}"
        }
    }
}

private fun moinsDeMille(n: Int): String {
    val centaines = n / 100
    val reste = n % 100
    val cent = when (centaines) {
        0 -> ""
        1 -> "cent"
        else -> if (reste == 0) "${UNITES[centaines]} cents" else "${UNITES[centaines]} cent"
    }
    return when {
        centaines == 0 -> moinsDeCent(reste)
        reste == 0 -> cent
        else -> "$cent ${moinsDeCent(reste)}"
    }
}

// « cents » et « vingts » perdent leur s devant « mille » : deux cent mille, quatre-vingt mille
private fun sansPluriel(texte: String): String =
    if (texte.endsWith("cents") || texte.endsWith("vingts")) texte.dropLast(1) else texte