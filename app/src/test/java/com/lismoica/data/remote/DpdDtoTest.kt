package com.lismoica.data.remote

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DpdDtoTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `parse produit with extra unknown fields`() {
        val body = """
            [
                {
                    "drug_code": 123456,
                    "drug_identification_number": "02354950",
                    "brand_name": "Dexilant",
                    "company_name": "Takeda",
                    "number_of_ais": 3
                }
            ]
        """.trimIndent()

        val produits = json.decodeFromString<List<ProduitDpd>>(body)

        assertEquals(1, produits.size)
        val produit = produits.first()
        assertEquals(123456, produit.drugCode)
        assertEquals("02354950", produit.din)
        assertEquals("Dexilant", produit.nomMarque)
        assertEquals("Takeda", produit.fabricant)
    }

    @Test
    fun `parse empty produit list`() {
        val produits = json.decodeFromString<List<ProduitDpd>>("[]")
        assertEquals(emptyList<ProduitDpd>(), produits)
    }

    @Test
    fun `parse ingredient`() {
        val body = """
            [
                {
                    "drug_code": 123456,
                    "ingredient_name": "dexlansoprazole",
                    "strength": "30",
                    "strength_unit": "mg"
                }
            ]
        """.trimIndent()

        val ingredients = json.decodeFromString<List<IngredientDpd>>(body)

        assertEquals(1, ingredients.size)
        val ingredient = ingredients.first()
        assertEquals(123456, ingredient.drugCode)
        assertEquals("dexlansoprazole", ingredient.nom)
        assertEquals("30", ingredient.concentration)
        assertEquals("mg", ingredient.unite)
    }

    @Test
    fun `missing required produit field fails`() {
        val body = """
            [
                {
                    "drug_code": 123456,
                    "brand_name": "Dexilant",
                    "company_name": "Takeda"
                }
            ]
        """.trimIndent()

        assertThrows(SerializationException::class.java) {
            json.decodeFromString<List<ProduitDpd>>(body)
        }
    }
}
