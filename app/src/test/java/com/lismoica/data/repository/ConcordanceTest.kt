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

    @Test
    fun `etiquette de pharmacie sans le sel de l ingredient`() {
        // Auro-Metformin : l'étiquette dit « METFORMINE 500MG », l'API « CHLORHYDRATE DE METFORMINE »
        val estConcordant = Concordance.estConcordant(
            "METFORMINE 500MG PRENDRE 1 COMPRIMÉ 2 FOIS PAR JOUR",
            produit("AURO-METFORMIN"),
            listOf(ingredient("CHLORHYDRATE DE METFORMINE", 500.0, "MG")),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `marque avec trait d union lue sans trait d union`() {
        val estConcordant = Concordance.estConcordant(
            "AURO METFORMIN 500MG",
            produit("AURO-METFORMIN"),
            listOf(ingredient("METFORMIN HYDROCHLORIDE", 500.0, "MG")),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `metformine 850 mg ne concorde pas avec 500 mg`() {
        val estConcordant = Concordance.estConcordant(
            "METFORMINE 850 MG",
            produit("AURO-METFORMIN"),
            listOf(ingredient("CHLORHYDRATE DE METFORMINE", 500.0, "MG")),
        )
        assertFalse(estConcordant)
    }

    @Test
    fun `nom long lu avec des erreurs de l OCR`() {
        // Vrai pot Apo-Indapamide : la police de l'étiquette fait lire les D comme des U
        val estConcordant = Concordance.estConcordant(
            "INUAPAMIUE 1.25 MG. CO\nPRENDRE 1 COMPRIME 1 FOIS PAR JOUR",
            produit("APO-INDAPAMIDE"),
            listOf(ingredient("INDAPAMIDE", 1.25, "MG")),
        )
        assertTrue(estConcordant)
    }

    @Test
    fun `tolerance selon la longueur du mot`() {
        assertTrue(Concordance.proche("INDAPAMIDE", "INUAPAMIUE")) // 2 erreurs sur 10 lettres
        assertTrue(Concordance.proche("DEXILANT", "DEXILANI")) // 1 erreur sur 8 lettres
        assertFalse(Concordance.proche("TABS", "TAS")) // mot court : exact seulement
        assertFalse(Concordance.proche("INDAPAMIDE", "PHARMACIE"))
    }

    @Test
    fun `texte bruite d Apo-Indapamide ne concorde pas avec D-Tabs`() {
        // Vrai journal : sans tolérance sur les mots courts, « TABS » trouvait « TAS », « TORS »…
        val estConcordant = Concordance.estConcordant(
            "90 APO INDAPAMIUE\n7400 TASCHEREAU\nTAS TORS HAS\nPRENDRE 1 COMPRIME",
            produit("D-TABS"),
            listOf(ingredient("VITAMINE D3", 10000.0, "Unité")),
        )
        assertFalse(estConcordant)
    }
}
