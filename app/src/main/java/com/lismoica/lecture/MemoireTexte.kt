package com.lismoica.lecture

/**
 * Garde les lignes de texte distinctes lues pendant une lecture, en tournant le pot.
 * Sur une étiquette de pharmacie, le nom et le DIN sont souvent sur des faces différentes :
 * il faut garder tout ce qui a été lu, pas seulement les dernières images.
 * Une ligne relue est remise à la fin (la plus récente) ; au-delà de [maxLignes],
 * les plus anciennes sont oubliées.
 */
class MemoireTexte(private val maxLignes: Int = 2000) {

    private val lignes = LinkedHashSet<String>()

    fun ajouter(texte: String) {
        for (ligne in texte.lines()) {
            val propre = ligne.trim()
            if (propre.isEmpty()) continue
            lignes.remove(propre)
            lignes.add(propre)
            if (lignes.size > maxLignes) lignes.remove(lignes.first())
        }
    }

    fun texte(): String = lignes.joinToString("\n")

    fun vider() {
        lignes.clear()
    }
}
