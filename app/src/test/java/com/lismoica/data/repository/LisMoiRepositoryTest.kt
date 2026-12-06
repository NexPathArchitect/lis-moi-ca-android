package com.lismoica.data.repository

import com.lismoica.data.local.Categorie
import com.lismoica.data.local.CategorieDao
import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.Lecture
import com.lismoica.data.local.LectureDao
import com.lismoica.data.local.Medicament
import com.lismoica.data.local.MedicamentDao
import com.lismoica.data.local.ProduitReference
import com.lismoica.data.local.ProduitReferenceDao
import com.lismoica.data.remote.IngredientDpd
import com.lismoica.data.remote.ProduitDpd
import com.lismoica.data.remote.SanteCanadaApi
import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class LisMoiRepositoryTest {

    @Test
    fun `identifie un produit concordant et enregistre la référence`() = runTest {
        val api = FausseApi(
            produits = listOf(ProduitDpd(123456, "02354950", "Dexilant", "Takeda")),
            ingredients = listOf(IngredientDpd(123456, "dexlansoprazole", "30", "mg")),
        )
        val repository = repository(api)

        val resultat = repository.identifier(
            NumeroTrouve("02354950", TypeNumero.DIN),
            "Dexilant 30 mg",
        )

        assertTrue(resultat is ResultatIdentification.Identifie)
        val identifie = resultat as ResultatIdentification.Identifie
        assertFalse(identifie.medicament.depuisCache)
        assertEquals("Dexilant", identifie.medicament.produit.nomOfficiel)
        assertEquals(1, identifie.medicament.ingredients.size)
    }

    @Test
    fun `numéro inconnu quand l'API renvoie une liste vide`() = runTest {
        val api = FausseApi(produits = emptyList())
        val repository = repository(api)

        val resultat = repository.identifier(
            NumeroTrouve("00321772", TypeNumero.DIN),
            "Produit inconnu",
        )

        assertEquals(ResultatIdentification.NumeroInconnu, resultat)
    }

    @Test
    fun `produit non concordant quand la marque ne correspond pas au texte lu`() = runTest {
        val api = FausseApi(
            produits = listOf(ProduitDpd(654321, "01234567", "Tylenol", "McNeil")),
            ingredients = emptyList(),
        )
        val repository = repository(api)

        val resultat = repository.identifier(
            NumeroTrouve("01234567", TypeNumero.DIN),
            "Dexilant 30 mg",
        )

        assertTrue(resultat is ResultatIdentification.NonConcordant)
    }

    @Test
    fun `hors ligne sans cache quand l'hôte est introuvable`() = runTest {
        val api = FausseApi(produitException = UnknownHostException("Pas de réseau"))
        val repository = repository(api)

        val resultat = repository.identifier(
            NumeroTrouve("02354950", TypeNumero.DIN),
            "Dexilant",
        )

        assertEquals(ResultatIdentification.HorsLigneSansCache, resultat)
    }

    @Test
    fun `erreur réseau en cas de dépassement du délai`() = runTest {
        val api = FausseApi(produitException = SocketTimeoutException("Délai dépassé"))
        val repository = repository(api)

        val resultat = repository.identifier(
            NumeroTrouve("02354950", TypeNumero.DIN),
            "Dexilant",
        )

        assertTrue(resultat is ResultatIdentification.ErreurReseau)
    }

    @Test
    fun `NPN est signalé comme produit naturel non pris en charge`() = runTest {
        val api = FausseApi()
        val repository = repository(api)

        val resultat = repository.identifier(
            NumeroTrouve("80123456", TypeNumero.NPN),
            "Produit naturel",
        )

        assertEquals(ResultatIdentification.ProduitNaturelNonPrisEnCharge, resultat)
    }

    @Test
    fun `texte lu vide ne bloque pas l'identification en saisie manuelle`() = runTest {
        val api = FausseApi(
            produits = listOf(ProduitDpd(123456, "02354950", "Dexilant", "Takeda")),
            ingredients = emptyList(),
        )
        val repository = repository(api)

        val resultat = repository.identifier(
            NumeroTrouve("02354950", TypeNumero.DIN),
            "",
        )

        assertTrue(resultat is ResultatIdentification.Identifie)
    }

    @Test
    fun `lecture medicament utilise la categorie par defaut inseree si absente`() = runTest {
        val categorieDao = FauxCategorieDao()
        val lectureDao = FauxLectureDao()
        val repository = repository(FausseApi(), categorieDao, lectureDao)

        val lectureId = repository.ajouterLectureMedicament(
            date = 1_700_000_000_000,
            texteLu = "Dexilant",
            texteVoix = "Dexilant 30 mg",
            langue = "fr",
            medicamentId = null,
        )

        assertEquals(1, lectureId)
        val categorie = categorieDao.parNom("Médicament")
        assertNotNull(categorie)
        assertEquals(categorie!!.id, lectureDao.enregistrees.first().categorieId)
    }

    @Test
    fun `lecture medicament reutilise l'id de la categorie existante`() = runTest {
        val categorieDao = FauxCategorieDao()
        val categorieId = categorieDao.inserer(Categorie(id = 7, nom = "Médicament"))
        val lectureDao = FauxLectureDao()
        val repository = repository(FausseApi(), categorieDao, lectureDao)

        repository.ajouterLectureMedicament(
            date = 1_700_000_000_000,
            texteLu = "Dexilant",
            texteVoix = "Dexilant 30 mg",
            langue = "fr",
            medicamentId = null,
        )

        assertEquals(categorieId, lectureDao.enregistrees.first().categorieId)
    }

    private fun repository(
        api: SanteCanadaApi,
        categorieDao: CategorieDao = FauxCategorieDao(),
        lectureDao: FauxLectureDao = FauxLectureDao(),
    ) = LisMoiRepository(
        api = api,
        produitDao = FauxProduitDao(),
        categorieDao = categorieDao,
        medicamentDao = FauxMedicamentDao(),
        lectureDao = lectureDao,
    )

    private class FausseApi(
        private var produits: List<ProduitDpd> = emptyList(),
        private var ingredients: List<IngredientDpd> = emptyList(),
        private var produitException: Throwable? = null,
        private var ingredientException: Throwable? = null,
    ) : SanteCanadaApi {
        override suspend fun chercherParDin(
            din: String,
            lang: String,
            type: String,
        ): List<ProduitDpd> {
            produitException?.let { throw it }
            return produits
        }

        override suspend fun ingredients(
            drugCode: Int,
            lang: String,
            type: String,
        ): List<IngredientDpd> {
            ingredientException?.let { throw it }
            return ingredients
        }
    }

    private class FauxProduitDao : ProduitReferenceDao {
        private val produits = mutableListOf<ProduitReference>()
        private val ingredients = mutableListOf<IngredientReference>()

        override suspend fun inserer(produit: ProduitReference): Long {
            val id = (produits.maxOfOrNull { it.id } ?: 0) + 1
            produits.add(produit.copy(id = id))
            return id
        }

        override suspend fun mettreAJour(produit: ProduitReference) {
            val index = produits.indexOfFirst { it.id == produit.id }
            if (index >= 0) produits[index] = produit
        }

        override suspend fun parNumero(type: TypeNumero, numero: String): ProduitReference? =
            produits.firstOrNull { it.type == type && it.numero == numero }

        override suspend fun insererIngredients(ingredients: List<IngredientReference>) {
            this.ingredients.addAll(ingredients)
        }

        override suspend fun supprimerIngredients(produitId: Long) {
            ingredients.removeAll { it.produitId == produitId }
        }

        override suspend fun ingredientsPour(produitId: Long): List<IngredientReference> =
            ingredients.filter { it.produitId == produitId }
    }

    private class FauxMedicamentDao : MedicamentDao {
        private val medicaments = mutableListOf<Medicament>()

        override suspend fun enregistrer(medicament: Medicament): Long {
            val id = (medicaments.maxOfOrNull { it.id } ?: 0) + 1
            medicaments.add(medicament.copy(id = id))
            return id
        }

        override suspend fun parId(id: Long): Medicament? = medicaments.firstOrNull { it.id == id }

        override fun medicaments(): Flow<List<Medicament>> = flowOf(medicaments.toList())
    }

    private class FauxCategorieDao : CategorieDao {
        private val categories = mutableListOf<Categorie>()

        override suspend fun inserer(categorie: Categorie): Long {
            val id = if (categorie.id > 0) categorie.id else (categories.maxOfOrNull { it.id } ?: 0) + 1
            categories.add(categorie.copy(id = id))
            return id
        }

        override suspend fun parNom(nom: String): Categorie? =
            categories.firstOrNull { it.nom == nom }

        override fun toutes(): Flow<List<Categorie>> = flowOf(categories.toList())
    }

    private class FauxLectureDao : LectureDao {
        val enregistrees = mutableListOf<Lecture>()

        override suspend fun ajouter(lecture: Lecture): Long {
            val id = (enregistrees.maxOfOrNull { it.id } ?: 0) + 1
            enregistrees.add(lecture.copy(id = id))
            return id
        }

        override fun lectures(): Flow<List<Lecture>> = flowOf(enregistrees.toList())
    }
}
