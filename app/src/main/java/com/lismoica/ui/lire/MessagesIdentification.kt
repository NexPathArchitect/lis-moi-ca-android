package com.lismoica.ui.lire

import com.lismoica.data.local.IngredientReference
import com.lismoica.data.repository.ResultatIdentification
import com.lismoica.model.NumeroTrouve
import com.lismoica.model.normaliser

/**
 * Ce que l'écran Confirmation affiche et dit pour un résultat d'identification.
 * [voix] est le texte brut : il passe ensuite dans preparerPourVoix().
 */
data class MessageIdentification(
    val titre: String,
    val lignes: List<String>,
    val voix: String,
)

/** [resultat] null : l'identification est en cours. */
fun messageIdentification(
    numero: NumeroTrouve,
    resultat: ResultatIdentification?,
): MessageIdentification {
    val numeroAffiche = "${numero.type} ${numero.numero}"
    return when (resultat) {
        null -> MessageIdentification(
            titre = "Recherche du médicament…",
            lignes = listOf(numeroAffiche),
            voix = "Numéro trouvé. Je cherche le médicament auprès de Santé Canada.",
        )

        is ResultatIdentification.Identifie -> {
            val nom = nomLisible(resultat.medicament.produit.nomOfficiel)
            val ingredients = resultat.medicament.ingredients.map { ingredientLisible(it) }
            MessageIdentification(
                titre = nom,
                lignes = ingredients + numeroAffiche,
                voix = (listOf(nom) + ingredients).joinToString(". ") + ". Voulez-vous l'enregistrer ?",
            )
        }

        ResultatIdentification.NumeroInconnu -> MessageIdentification(
            titre = "Numéro inconnu",
            lignes = listOf(
                "Le $numeroAffiche n'existe pas dans la base de Santé Canada.",
                "Relisez l'étiquette ou tapez le numéro.",
            ),
            voix = "Ce numéro n'existe pas dans la base de Santé Canada. " +
                "Relisez l'étiquette, ou tapez le numéro.",
        )

        is ResultatIdentification.NonConcordant -> {
            val nom = nomLisible(resultat.produit.nomOfficiel)
            MessageIdentification(
                titre = "À vérifier",
                lignes = listOf(
                    "Le numéro correspond à $nom.",
                    "Mais l'étiquette lue ne semble pas correspondre à ce produit.",
                    "Relisez l'étiquette pour être sûr.",
                ),
                voix = "Attention. Le numéro correspond à $nom, mais l'étiquette ne semble pas " +
                    "correspondre. Relisez l'étiquette.",
            )
        }

        ResultatIdentification.HorsLigneSansCache -> MessageIdentification(
            titre = "Pas de connexion",
            lignes = listOf(
                "Lis-moi ça a besoin d'Internet pour reconnaître un nouveau médicament.",
                "Vérifiez le Wi-Fi, puis réessayez.",
            ),
            voix = "Pas de connexion Internet. Vérifiez le Wi-Fi, puis réessayez.",
        )

        is ResultatIdentification.ErreurReseau -> MessageIdentification(
            titre = "Santé Canada ne répond pas",
            lignes = listOf("Réessayez dans un moment."),
            voix = "Santé Canada ne répond pas. Réessayez dans un moment.",
        )

        ResultatIdentification.ProduitNaturelNonPrisEnCharge -> MessageIdentification(
            titre = "Produit de santé naturel",
            lignes = listOf("Les produits naturels (numéro NPN) ne sont pas encore pris en charge."),
            voix = "C'est un produit de santé naturel. Lis-moi ça ne les reconnaît pas encore.",
        )
    }
}

/**
 * « DEXILANT » → « Dexilant », « VITAMINE D3 » → « Vitamine D3 », « D-TABS » → « D-tabs ».
 * Les noms de l'API sont en majuscules ; les mots avec un chiffre restent tels quels.
 */
fun nomLisible(texte: String): String =
    texte.trim()
        .split(" ")
        .joinToString(" ") { mot -> if (mot.any { it.isDigit() }) mot else mot.lowercase() }
        .replaceFirstChar { it.titlecase() }

/** « Unité », « UNIT », « IU » → « UI » ; « MG » → « mg » ; « MCG », « µg » → « mcg ». */
fun uniteLisible(unite: String): String =
    when (normaliser("1 $unite").substringAfter(" ")) {
        "UI" -> "UI"
        "MG" -> "mg"
        "MCG" -> "mcg"
        else -> unite.trim().lowercase()
    }

/** « DEXLANSOPRAZOLE », « 30 », « MG » → « Dexlansoprazole 30 mg ». */
fun ingredientLisible(ingredient: IngredientReference): String {
    val nom = nomLisible(ingredient.nom)
    val dose = ingredient.concentrationTexte.trim()
    return if (dose.isEmpty()) nom else "$nom $dose ${uniteLisible(ingredient.unite)}"
}
