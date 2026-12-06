package com.lismoica.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IngredientDpd(
    @SerialName("drug_code") val drugCode: Int,
    @SerialName("ingredient_name") val nom: String,
    @SerialName("strength") val concentration: String,
    @SerialName("strength_unit") val unite: String,
)
