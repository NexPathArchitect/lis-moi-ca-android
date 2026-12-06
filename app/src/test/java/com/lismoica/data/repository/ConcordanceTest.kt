package com.lismoica.data.repository

import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.ProduitReference
import com.lismoica.model.TypeNumero
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConcordanceTest {

    private fun produit(nom: String) = ProduitReference(
        id = 1,
        numero = "02354950",
        type = TypeNumero.DIN,
        nomOfficiel = nom,
        fabricant = "Takeda",
        drugCode = 123456,
        dateMaj = 1_700_000_000_000,
    )

    private fun ingredient(nom: String) = IngredientReference(
        id = 1,
        produitId = 1,
        nom = nom,
        concentrationTexte = "30",
        concentration = 30.0,
        unite = "mg",
    )

    @Test
    fun `texte vide est concordant pour la saisie manuelle`() {
        assertTrue(Concordance.estConcordant("", produit("Dexilant"), emptyList()))
    }

    @Test
    fun `nom d'ingredient correspond dans le texte lu`() {
        val estConcordant = Concordance.estConcordant(
            "Dexilant dexlansoprazole 30 mg",
            produit("Dexilant"),
            listOf(ingredient("Dexlansoprazole")),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `marque correspond quand un mot de quatre lettres ou plus est proche`() {
        val estConcordant = Concordance.estConcordant(
            "Dexilant",
            produit("Dexilant"),
            emptyList(),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `concentration differente ne concorde pas`() {
        val estConcordant = Concordance.estConcordant(
            "Dexilant 50 mg",
            produit("Dexilant"),
            listOf(ingredient("Dexlansoprazole")),
        )
        assertFalse(estConcordant)
    }

    @Test
    fun `marque et ingredient ne correspondent pas`() {
        val estConcordant = Concordance.estConcordant(
            "Autre médicament",
            produit("Tylenol"),
            listOf(ingredient("Acétaminophène")),
        )
        assertFalse(estConcordant)
    }
}
