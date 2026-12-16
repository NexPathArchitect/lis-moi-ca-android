package com.lismoica.data.repository

import com.lismoica.data.local.Categorie
import com.lismoica.data.local.CategorieDao
import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.Lecture
import com.lismoica.data.local.LectureDao
import com.lismoica.data.local.Medicament
import com.lismoica.data.local.MedicamentDao
import com.lismoica.data.local.Prise
import com.lismoica.data.local.PriseDao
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
    fun `hors ligne sans cache quand les ingredients sont introuvables`() = runTest {
        val api = FausseApi(
            produits = listOf(ProduitDpd(123456, "02354950", "Dexilant", "Takeda")),
            ingredientException = UnknownHostException("Pas de réseau"),
        )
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
        val repository = repository(
            api = FausseApi(),
            categorieDao = categorieDao,
            lectureDao = lectureDao,
        )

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
        val repository = repository(
            api = FausseApi(),
            categorieDao = categorieDao,
            lectureDao = lectureDao,
        )

        repository.ajouterLectureMedicament(
            date = 1_700_000_000_000,
            texteLu = "Dexilant",
            texteVoix = "Dexilant 30 mg",
            langue = "fr",
            medicamentId = null,
        )

        assertEquals(categorieId, lectureDao.enregistrees.first().categorieId)
    }

    @Test
    fun `resultat identifie enregistre le medicament et la lecture liee`() = runTest {
        val medicamentDao = FauxMedicamentDao()
        val lectureDao = FauxLectureDao()
        val repository = repository(
            api = FausseApi(),
            medicamentDao = medicamentDao,
            lectureDao = lectureDao,
        )

        val resultat = repository.enregistrerResultatIdentifie(
            identifie = identifieDexilant(),
            texteLu = "Dexilant 30 mg",
            texteVoix = "Dexilant trente milligrammes",
        )

        val medicaments = medicamentDao.enregistres
        assertEquals(1, medicaments.size)
        assertEquals(resultat.medicamentId, medicaments.first().id)
        assertEquals("Dexilant", medicaments.first().nomAffiche)
        assertEquals("", medicaments.first().posologie)
        assertEquals(1, lectureDao.enregistrees.size)
        assertEquals(resultat.medicamentId, lectureDao.enregistrees.first().medicamentId)
        assertEquals("Dexilant 30 mg", lectureDao.enregistrees.first().texteLu)
        assertEquals("Dexilant trente milligrammes", lectureDao.enregistrees.first().texteVoix)
    }

    @Test
    fun `deux lectures du meme produit reutilisent le medicament`() = runTest {
        val medicamentDao = FauxMedicamentDao()
        val lectureDao = FauxLectureDao()
        val repository = repository(
            api = FausseApi(),
            medicamentDao = medicamentDao,
            lectureDao = lectureDao,
        )

        val premier = repository.enregistrerResultatIdentifie(
            identifie = identifieDexilant(),
            texteLu = "Dexilant 30 mg",
            texteVoix = "Dexilant trente milligrammes",
        )
        val deuxieme = repository.enregistrerResultatIdentifie(
            identifie = identifieDexilant(),
            texteLu = "Dexilant 30 mg",
            texteVoix = "Relire Dexilant",
        )

        assertEquals(premier.medicamentId, deuxieme.medicamentId)
        assertEquals(1, medicamentDao.enregistres.size)
        assertEquals(2, lectureDao.enregistrees.size)
        assertTrue(deuxieme.lectureId > premier.lectureId)
    }

    @Test
    fun `enregistrerPrise sauvegarde la prise et reutilise le medicament existant`() = runTest {
        val medicamentDao = FauxMedicamentDao()
        val priseDao = FauxPriseDao()
        val repository = repository(
            api = FausseApi(),
            medicamentDao = medicamentDao,
            priseDao = priseDao,
        )

        val priseId = repository.enregistrerPrise(identifieDexilant(), date = 1_700_000_000_000)

        assertEquals(1, priseDao.enregistrees.size)
        assertEquals(1, medicamentDao.enregistres.size)
        val prise = priseDao.enregistrees.first()
        assertEquals(priseId, prise.id)
        assertEquals(medicamentDao.enregistres.first().id, prise.medicamentId)

        repository.enregistrerPrise(identifieDexilant(), date = 1_700_000_100_000)
        assertEquals(1, medicamentDao.enregistres.size)
        assertEquals(2, priseDao.enregistrees.size)
    }

    @Test
    fun `dernierePrise retrouve la derniere prise dans la periode`() = runTest {
        val medicamentDao = FauxMedicamentDao()
        val priseDao = FauxPriseDao()
        val repository = repository(
            api = FausseApi(),
            medicamentDao = medicamentDao,
            priseDao = priseDao,
        )
        repository.enregistrerPrise(identifieDexilant(), date = 1_700_000_100_000)

        val trouvee = repository.dernierePrise(identifieDexilant(), depuis = 1_700_000_000_000)

        assertNotNull(trouvee)
        assertEquals(1_700_000_100_000, trouvee!!.date)
    }

    @Test
    fun `dernierePrise retourne null quand la prise est avant la periode`() = runTest {
        val medicamentDao = FauxMedicamentDao()
        val priseDao = FauxPriseDao()
        val repository = repository(
            api = FausseApi(),
            medicamentDao = medicamentDao,
            priseDao = priseDao,
        )
        repository.enregistrerPrise(identifieDexilant(), date = 1_700_000_100_000)

        val trouvee = repository.dernierePrise(identifieDexilant(), depuis = 1_700_000_200_000)

        assertEquals(null, trouvee)
    }

    @Test
    fun `dernierePrise ne cree pas de medicament et retourne null si absent`() = runTest {
        val medicamentDao = FauxMedicamentDao()
        val priseDao = FauxPriseDao()
        val repository = repository(
            api = FausseApi(),
            medicamentDao = medicamentDao,
            priseDao = priseDao,
        )

        val trouvee = repository.dernierePrise(identifieDexilant(), depuis = 1_700_000_000_000)

        assertEquals(null, trouvee)
        assertEquals(0, medicamentDao.enregistres.size)
        assertEquals(0, priseDao.enregistrees.size)
    }

    private fun identifieDexilant() = MedicamentIdentifie(
        produit = ProduitReference(
            id = 1,
            numero = "02354950",
            type = TypeNumero.DIN,
            nomOfficiel = "Dexilant",
            fabricant = "Takeda",
            drugCode = 84014,
            dateMaj = 1_700_000_000_000,
        ),
        ingredients = emptyList(),
        depuisCache = false,
    )

    private fun repository(
        api: SanteCanadaApi,
        categorieDao: CategorieDao = FauxCategorieDao(),
        medicamentDao: FauxMedicamentDao = FauxMedicamentDao(),
        lectureDao: FauxLectureDao = FauxLectureDao(),
        priseDao: FauxPriseDao = FauxPriseDao(),
    ) = LisMoiRepository(
        api = api,
        produitDao = FauxProduitDao(),
        categorieDao = categorieDao,
        medicamentDao = medicamentDao,
        lectureDao = lectureDao,
        priseDao = priseDao,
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
        val enregistres = mutableListOf<Medicament>()

        override suspend fun enregistrer(medicament: Medicament): Long {
            val id = (enregistres.maxOfOrNull { it.id } ?: 0) + 1
            enregistres.add(medicament.copy(id = id))
            return id
        }

        override suspend fun parId(id: Long): Medicament? = enregistres.firstOrNull { it.id == id }

        override suspend fun parProduitId(produitId: Long): Medicament? =
            enregistres.firstOrNull { it.produitId == produitId && it.actif }

        override fun medicaments(): Flow<List<Medicament>> = flowOf(enregistres.toList())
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

    private class FauxPriseDao : PriseDao {
        val enregistrees = mutableListOf<Prise>()

        override suspend fun enregistrer(prise: Prise): Long {
            val id = (enregistrees.maxOfOrNull { it.id } ?: 0) + 1
            enregistrees.add(prise.copy(id = id))
            return id
        }

        override suspend fun derniereDepuis(medicamentId: Long, depuis: Long): Prise? =
            enregistrees
                .filter { it.medicamentId == medicamentId && it.date >= depuis }
                .maxByOrNull { it.date }
    }
}
