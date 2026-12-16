package com.lismoica.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lismoica.model.TypeNumero
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PriseDaoTest {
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

    private suspend fun creerMedicament(): Long {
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
        return db.medicamentDao().enregistrer(
            Medicament(
                produitId = produitId,
                nomAffiche = "Dexilant",
                posologie = "",
                codeBarres = null,
                dateAjout = 1_700_000_000_000,
            ),
        )
    }

    @Test
    fun `retrouve la derniere prise dans la periode`() = runTest {
        val medicamentId = creerMedicament()
        db.priseDao().enregistrer(Prise(medicamentId = medicamentId, date = 1_700_000_100_000))
        val priseRecente = db.priseDao().enregistrer(Prise(medicamentId = medicamentId, date = 1_700_000_200_000))

        val trouvee = db.priseDao().derniereDepuis(medicamentId, depuis = 1_700_000_000_000)

        assertEquals(priseRecente, trouvee!!.id)
        assertEquals(1_700_000_200_000, trouvee.date)
    }

    @Test
    fun `retourne null hors de la periode`() = runTest {
        val medicamentId = creerMedicament()
        db.priseDao().enregistrer(Prise(medicamentId = medicamentId, date = 1_700_000_100_000))

        val trouvee = db.priseDao().derniereDepuis(medicamentId, depuis = 1_700_000_300_000)

        assertNull(trouvee)
    }

    @Test
    fun `retourne null quand aucune prise n'existe`() = runTest {
        val medicamentId = creerMedicament()

        val trouvee = db.priseDao().derniereDepuis(medicamentId, depuis = 1_700_000_000_000)

        assertNull(trouvee)
    }
}
