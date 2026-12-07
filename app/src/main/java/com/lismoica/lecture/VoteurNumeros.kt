package com.lismoica.lecture

import com.lismoica.model.NumeroTrouve

/**
 * Vote sur plusieurs images : un numéro n'est confirmé que s'il est lu
 * identique sur au moins [seuil] images. Un 8 lu comme un 3 sur une seule image
 * est ainsi battu par les lectures correctes.
 */
class VoteurNumeros(private val seuil: Int = 3) {
    private val compteurs = mutableMapOf<NumeroTrouve, Int>()

    /** Ajoute les numéros trouvés sur UNE image (chaque numéro compte une fois par image). */
    fun ajouter(numeros: List<NumeroTrouve>) {
        for (numero in numeros.distinct()) {
            compteurs[numero] = (compteurs[numero] ?: 0) + 1
        }
    }

    /** Le numéro lu le plus souvent, s'il atteint le seuil ; sinon null. */
    fun numeroConfirme(): NumeroTrouve? =
        compteurs.entries
            .filter { it.value >= seuil }
            .maxByOrNull { it.value }
            ?.key

    fun reinitialiser() {
        compteurs.clear()
    }
}