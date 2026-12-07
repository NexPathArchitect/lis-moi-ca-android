package com.lismoica.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lismoica.model.TypeNumero
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MedicamentDaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = AppDatabase.creerEnMemoire(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun enregistreMedicamentLieAUnProduitReference() = runTest {
        val produitId = db.produitReferenceDao().inserer(
            ProduitReference(
                numero = "02354950",
                type = TypeNumero.DIN,
                nomOfficiel = "Dexilant",
                fabricant = "Takeda",
                drugCode = 123456,
                dateMaj = 1_700_000_000_000,
            ),
        )

        val medicamentId = db.medicamentDao().enregistrer(
            Medicament(
                produitId = produitId,
                nomAffiche = "Dexilant 30 mg",
                posologie = "1 gélule le matin",
                codeBarres = null,
                dateAjout = 1_700_000_000_001,
            ),
        )

        val sauvegarde = db.medicamentDao().parId(medicamentId)
        assertNotNull(sauvegarde)
        assertEquals(produitId, sauvegarde!!.produitId)
        assertEquals("Dexilant 30 mg", sauvegarde.nomAffiche)

        val medicaments = db.medicamentDao().medicaments().first()
        assertEquals(1, medicaments.size)
        assertEquals(medicamentId, medicaments.first().id)
    }

    @Test
    fun retrouveMedicamentActifParProduitId() = runTest {
        val produitId = db.produitReferenceDao().inserer(
            ProduitReference(
                numero = "02354950",
                type = TypeNumero.DIN,
                nomOfficiel = "Dexilant",
                fabricant = "Takeda",
                drugCode = 123456,
                dateMaj = 1_700_000_000_000,
            ),
        )

        val medicamentId = db.medicamentDao().enregistrer(
            Medicament(
                produitId = produitId,
                nomAffiche = "Dexilant",
                posologie = "",
                codeBarres = null,
                dateAjout = 1_700_000_000_001,
            ),
        )

        val sauvegarde = db.medicamentDao().parProduitId(produitId)
        assertNotNull(sauvegarde)
        assertEquals(medicamentId, sauvegarde!!.id)
        assertEquals(null, db.medicamentDao().parProduitId(999_999))
    }
}
