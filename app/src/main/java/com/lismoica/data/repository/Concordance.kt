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

    private val SEPARATEURS = Regex("[\\s\\-/,.:;()]+")

    // Sels et formes chimiques souvent absents des étiquettes de pharmacie
    private val SELS = setOf(
        "CHLORHYDRATE", "HYDROCHLORIDE", "SODIQUE", "SODIUM", "POTASSIQUE", "POTASSIUM",
        "CALCIQUE", "MAGNESIEN", "MALEATE", "SUCCINATE", "TARTRATE", "CITRATE", "SULFATE",
        "BESYLATE", "MESYLATE", "FUMARATE", "HYDRATE", "MONOHYDRATE", "DIHYDRATE", "TRIHYDRATE",
    )

    /** Mots de 5 lettres ou plus, sans les sels ; s'il n'en reste aucun, on garde tous les mots longs. */
    private fun motsImportants(nom: String): List<String> {
        val mots = normaliser(nom).split(SEPARATEURS).filter { it.length >= 5 }
        return mots.filter { it !in SELS }.ifEmpty { mots }
    }

    private val REGEX_DOSE = Regex("(\\d+(?:\\.\\d+)?)\\s*(UI|MCG|MG|G|ML)?\\b")

    fun estConcordant(
        texteLu: String,
        produit: ProduitReference,
        ingredients: List<IngredientReference>,
    ): Boolean {
        // Saisie manuelle : aucun texte OCR n'est disponible, on ne bloque pas la concordance.
        if (texteLu.isBlank()) return true

        val texteNormalise = normaliser(texteLu)
        // Mots lus aussi découpés aux traits d'union : « AURO-METFORMIN » → AURO, METFORMIN
        val motsLus = texteNormalise.split(SEPARATEURS).filter { it.isNotBlank() }

        // Ingrédient : un mot important du nom suffit. L'étiquette de pharmacie omet souvent
        // le sel (« METFORMINE 500 MG » pour « CHLORHYDRATE DE METFORMINE »).
        val ingredientTrouve = ingredients.any { ing ->
            motsImportants(ing.nom).any { mot -> motsLus.any { motLu -> proche(mot, motLu) } }
        }

        val motsMarque = normaliser(produit.nomOfficiel)
            .split(SEPARATEURS)
            .filter { it.length >= 4 }

        val marqueTrouvee = motsMarque.any { motMarque ->
            motsLus.any { motLu -> proche(motMarque, motLu) }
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

    /**
     * Deux mots sont proches si l'OCR a fait peu d'erreurs, selon la longueur du mot attendu :
     * 4 lettres ou moins → exact (« TABS » ne doit pas accepter « TAS » ou « TOUR ») ;
     * 5 à 7 lettres → 1 erreur ; 8 lettres ou plus → 1 erreur par 4 lettres
     * (« INUAPAMIUE » lu pour « INDAPAMIDE » : 2 erreurs sur 10 lettres).
     * La mémoire garde des centaines de lignes bruitées : une tolérance trop large trouverait
     * toujours un mot « proche » par hasard.
     */
    internal fun proche(attendu: String, lu: String): Boolean {
        val tolerance = when {
            attendu.length <= 4 -> 0
            attendu.length <= 7 -> 1
            else -> attendu.length / 4
        }
        return abs(attendu.length - lu.length) <= tolerance && distance(attendu, lu) <= tolerance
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
