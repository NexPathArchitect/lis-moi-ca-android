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

    private fun ingredient(
        nom: String,
        concentration: Double = 30.0,
        unite: String = "mg",
    ) = IngredientReference(
        id = 1,
        produitId = 1,
        nom = nom,
        concentrationTexte = concentration.toString(),
        concentration = concentration,
        unite = unite,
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

    @Test
    fun `unite UI accepte l unite Unite de l API`() {
        val estConcordant = Concordance.estConcordant(
            "D-Tabs 10000 UI",
            produit("D-Tabs"),
            listOf(ingredient("Vitamine D", 10000.0, "Unité")),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `compte de gélules n est pas confondu avec une dose`() {
        val estConcordant = Concordance.estConcordant(
            "Dexilant dexlansoprazole 30 mg 60 gélules",
            produit("Dexilant"),
            listOf(ingredient("Dexlansoprazole")),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `dose du mode d emploi ne rend pas le produit non concordant`() {
        val estConcordant = Concordance.estConcordant(
            "Acétaminophène 500 mg Ne pas dépasser 4000 mg",
            produit("Acétaminophène"),
            listOf(ingredient("Acétaminophène", 500.0, "mg")),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `texte D-Tabs ne correspond pas au produit Dexilant`() {
        val estConcordant = Concordance.estConcordant(
            "D-Tabs 10000 UI",
            produit("Dexilant"),
            listOf(ingredient("Dexlansoprazole", 30.0, "mg")),
        )
        assertFalse(estConcordant)
    }

    @Test
    fun `concentration 60 mg ne concorde pas avec 30 mg`() {
        val estConcordant = Concordance.estConcordant(
            "Dexilant 60 mg",
            produit("Dexilant"),
            listOf(ingredient("Dexlansoprazole")),
        )
        assertFalse(estConcordant)
    }
}
