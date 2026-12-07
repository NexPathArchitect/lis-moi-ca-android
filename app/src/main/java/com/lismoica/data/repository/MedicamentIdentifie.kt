package com.lismoica.data.repository

import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.ProduitReference

/**
 * Produit reconnu par l'API Santé Canada, avec ses ingrédients référencés localement.
 * [depuisCache] est toujours `false` dans la démo : la lecture du cache 30 jours sera faite plus tard.
 */
data class MedicamentIdentifie(
    val produit: ProduitReference,
    val ingredients: List<IngredientReference>,
    val depuisCache: Boolean,
)
