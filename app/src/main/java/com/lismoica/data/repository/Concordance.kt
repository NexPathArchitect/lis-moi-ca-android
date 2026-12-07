package com.lismoica.data.repository

import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.ProduitReference
import com.lismoica.model.normaliser
import kotlin.math.abs

/**
 * Compare le texte lu par l'OCR avec le produit et les ingrédients renvoyés par l'API.
 * La comparaison utilise d'abord [normaliser] pour ignorer accents, casse et espaces.
 */
internal object Concordance {

    private val REGEX_DOSE = Regex("(\\d+(?:\\.\\d+)?)\\s*(UI|MCG|MG|G|ML)?\\b")

    fun estConcordant(
        texteLu: String,
        produit: ProduitReference,
        ingredients: List<IngredientReference>,
    ): Boolean {
        // Saisie manuelle : aucun texte OCR n'est disponible, on ne bloque pas la concordance.
        if (texteLu.isBlank()) return true

        val texteNormalise = normaliser(texteLu)
        val motsLus = texteNormalise.split(Regex("\\s+")).filter { it.isNotBlank() }

        val ingredientTrouve = ingredients.any { ing ->
            val nomNormalise = normaliser(ing.nom)
            nomNormalise.isNotBlank() && nomNormalise in texteNormalise
        }

        val motsMarque = produit.nomOfficiel
            .split(Regex("\\s+"))
            .map { normaliser(it) }
            .filter { it.length >= 4 }

        val marqueTrouvee = motsMarque.any { motMarque ->
            motsLus.any { motLu -> distance(motMarque, motLu) <= 2 }
        }

        if (!ingredientTrouve && !marqueTrouvee) return false

        return concentrationConcordante(texteNormalise, ingredients)
    }

    private fun concentrationConcordante(
        texteNormalise: String,
        ingredients: List<IngredientReference>,
    ): Boolean {
        val dosesLues = REGEX_DOSE.findAll(texteNormalise).mapNotNull { match ->
            val nombre = match.groupValues[1].toDoubleOrNull() ?: return@mapNotNull null
            val unite = match.groupValues[2].ifBlank { null } ?: return@mapNotNull null
            DoseLu(nombre, unite)
        }.toList()

        if (dosesLues.isEmpty()) return true

        val ingredientsDosage = ingredients.filter {
            it.concentration != null && it.unite.isNotBlank()
        }
        if (ingredientsDosage.isEmpty()) return true

        return dosesLues.any { dose ->
            ingredientsDosage.any { ing ->
                val memeUnite = dose.unite == normaliser("1 ${ing.unite}").substringAfter(" ")
                memeUnite && abs(dose.nombre - ing.concentration!!) <= 0.01
            }
        }
    }

    internal fun distance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var precedent = IntArray(b.length + 1) { it }
        var courant = IntArray(b.length + 1)

        for (i in 1..a.length) {
            courant[0] = i
            for (j in 1..b.length) {
                val coutSuppression = precedent[j] + 1
                val coutInsertion = courant[j - 1] + 1
                val coutSubstitution = precedent[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                courant[j] = minOf(coutSuppression, coutInsertion, coutSubstitution)
            }
            precedent = courant
            courant = IntArray(b.length + 1)
        }

        return precedent[b.length]
    }

    private data class DoseLu(
        val nombre: Double,
        val unite: String,
    )
}
