package com.lismoica.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO d'un ingrédient actif renvoyé par l'API Santé Canada. Les noms de champ snake_case
 * sont alignés avec `@SerialName` pour la désérialisation kotlinx-serialization.
 */
@Serializable
data class IngredientDpd(
    @SerialName("drug_code") val drugCode: Int,
    @SerialName("ingredient_name") val nom: String,
    @SerialName("strength") val concentration: String,
    @SerialName("strength_unit") val unite: String,
)
