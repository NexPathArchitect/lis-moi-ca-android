package com.lismoica.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProduitDpd(
    @SerialName("drug_code") val drugCode: Int,
    @SerialName("drug_identification_number") val din: String,
    @SerialName("brand_name") val nomMarque: String,
    @SerialName("company_name") val fabricant: String,
)
