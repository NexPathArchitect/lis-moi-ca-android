package com.lismoica.data.repository

import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.ProduitReference
import com.lismoica.data.remote.IngredientDpd
import com.lismoica.data.remote.ProduitDpd
import com.lismoica.model.TypeNumero

/** Convertit les DTO de l'API Santé Canada en entités Room utilisées par la suite de la démo. */
internal object DpdMapper {

    fun produit(
        dto: ProduitDpd,
        type: TypeNumero,
        dateMaj: Long,
    ): ProduitReference = ProduitReference(
        numero = dto.din,
        type = type,
        nomOfficiel = dto.nomMarque,
        fabricant = dto.fabricant,
        drugCode = dto.drugCode,
        dateMaj = dateMaj,
    )

    fun ingredients(
        dtoList: List<IngredientDpd>,
        produitId: Long,
    ): List<IngredientReference> = dtoList.map { dto ->
        IngredientReference(
            produitId = produitId,
            nom = dto.nom,
            concentrationTexte = dto.concentration,
            concentration = extraireConcentration(dto.concentration),
            unite = dto.unite.trim(),
        )
    }

    private fun extraireConcentration(texte: String): Double? {
        val nombre = Regex("[-+]?\\d+(?:[.,]\\d+)?")
            .find(texte.replace(",", "."))
            ?.value
            ?: return null
        return nombre.toDoubleOrNull()
    }
}
