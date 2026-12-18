package com.lismoica.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO d'un produit renvoyé par l'API Santé Canada. [din] reste une chaîne pour garder le
 * zéro initial du numéro d'identification.
 */
@Serializable
data class ProduitDpd(
    @SerialName("drug_code") val drugCode: Int,
    @SerialName("drug_identification_number") val din: String,
    @SerialName("brand_name") val nomMarque: String,
    @SerialName("company_name") val fabricant: String,
)
