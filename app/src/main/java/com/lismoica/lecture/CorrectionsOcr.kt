package com.lismoica.lecture

/**
 * Corrige les confusions lettre/chiffre fréquentes de l'OCR dans un numéro.
 * Observées pendant les tests : « 800T6452 » (T au lieu de 1), « OO605778 » (O au lieu de 0).
 */
object CorrectionsOcr {
    private val table = mapOf(
        'O' to '0', 'o' to '0', 'Q' to '0',
        'I' to '1', 'l' to '1', 'i' to '1', '|' to '1', 'T' to '1',
        'S' to '5', 's' to '5',
        'B' to '8',
        'Z' to '2', 'z' to '2'
    )

    /** Caractères qu'on accepte dans un numéro avant correction. */
    val caracteresAcceptes: Set<Char> = table.keys + ('0'..'9')

    fun corriger(candidat: String): String =
        candidat.map { table[it] ?: it }.joinToString("")
}