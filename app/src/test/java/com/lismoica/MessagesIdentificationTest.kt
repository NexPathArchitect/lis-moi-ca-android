package com.lismoica.ui.lire

import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.ProduitReference
import com.lismoica.data.repository.MedicamentIdentifie
import com.lismoica.data.repository.ResultatIdentification
import com.lismoica.lecture.preparerPourVoix
import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessagesIdentificationTest {

    private val dexilant = NumeroTrouve("02354950", TypeNumero.DIN)

    private fun produit(nom: String) = ProduitReference(
        id = 1,
        numero = "02354950",
        type = TypeNumero.DIN,
        nomOfficiel = nom,
        fabricant = "TAKEDA CANADA INC",
        drugCode = 123456,
        dateMaj = 0,
    )

    private fun ingredient(nom: String, dose: String, unite: String) = IngredientReference(
        id = 1,
        produitId = 1,
        nom = nom,
        concentrationTexte = dose,
        concentration = dose.toDoubleOrNull(),
        unite = unite,
    )

    private fun identifie(nom: String, vararg ingredients: IngredientReference) =
        ResultatIdentification.Identifie(
            MedicamentIdentifie(produit(nom), ingredients.toList(), depuisCache = false),
        )

    @Test
    fun rechercheEnCours() {
        val message = messageIdentification(dexilant, null)
        assertEquals("Recherche du médicament…", message.titre)
        assertEquals(listOf("DIN 02354950"), message.lignes)
    }

    @Test
    fun dexilantIdentifie() {
        val message = messageIdentification(
            dexilant,
            identifie("DEXILANT", ingredient("DEXLANSOPRAZOLE", "30", "MG")),
        )
        assertEquals("Dexilant", message.titre)
        assertEquals(listOf("Dexlansoprazole 30 mg", "DIN 02354950"), message.lignes)
        assertEquals("Dexilant. Dexlansoprazole 30 mg. Voulez-vous l'enregistrer ?", message.voix)
    }

    @Test
    fun voixDeDexilantPrete() {
        val message = messageIdentification(
            dexilant,
            identifie("DEXILANT", ingredient("DEXLANSOPRAZOLE", "30", "MG")),
        )
        assertEquals(
            "Dexilant. Dexlansoprazole trente milligrammes. Voulez-vous l'enregistrer ?",
            preparerPourVoix(message.voix, "fr"),
        )
    }

    @Test
    fun dTabsUniteDeLApi() {
        val message = messageIdentification(
            NumeroTrouve("00821772", TypeNumero.DIN),
            identifie("D-TABS", ingredient("VITAMINE D3", "10000", "Unité")),
        )
        assertEquals("D-tabs", message.titre)
        assertEquals("Vitamine D3 10000 UI", message.lignes.first())
        assertEquals(
            "D-tabs. Vitamine D3 dix mille unités internationales. Voulez-vous l'enregistrer ?",
            preparerPourVoix(message.voix, "fr"),
        )
    }

    @Test
    fun numeroInconnu() {
        val message = messageIdentification(
            NumeroTrouve("00321772", TypeNumero.DIN),
            ResultatIdentification.NumeroInconnu,
        )
        assertEquals("Numéro inconnu", message.titre)
        assertTrue(message.lignes.first().contains("DIN 00321772"))
    }

    @Test
    fun nonConcordant() {
        val message = messageIdentification(
            dexilant,
            ResultatIdentification.NonConcordant(produit("DEXILANT")),
        )
        assertEquals("À vérifier", message.titre)
        assertTrue(message.voix.startsWith("Attention. Le numéro correspond à Dexilant"))
    }

    @Test
    fun horsLigne() {
        val message = messageIdentification(dexilant, ResultatIdentification.HorsLigneSansCache)
        assertEquals("Pas de connexion", message.titre)
    }

    @Test
    fun nomsLisibles() {
        assertEquals("Dexilant", nomLisible("DEXILANT"))
        assertEquals("Vitamine D3", nomLisible("VITAMINE D3"))
        assertEquals("Comprimés d'acétaminophène extra-puissant", nomLisible("COMPRIMÉS D'ACÉTAMINOPHÈNE EXTRA-PUISSANT"))
    }

    @Test
    fun unitesLisibles() {
        assertEquals("UI", uniteLisible("Unité"))
        assertEquals("UI", uniteLisible("UNIT"))
        assertEquals("mg", uniteLisible("MG"))
        assertEquals("mcg", uniteLisible("µg"))
    }
}
