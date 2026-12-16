package com.lismoica.data.repository

import com.lismoica.data.local.Categorie
import com.lismoica.data.local.CategorieDao
import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.Lecture
import com.lismoica.data.local.Medicament
import com.lismoica.data.local.MedicamentDao
import com.lismoica.data.local.ProduitReference
import com.lismoica.data.local.ProduitReferenceDao
import com.lismoica.data.local.LectureDao
import com.lismoica.data.local.Prise
import com.lismoica.data.local.PriseDao
import com.lismoica.data.remote.IngredientDpd
import com.lismoica.data.remote.ProduitDpd
import com.lismoica.data.remote.SanteCanadaApi
import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import java.net.SocketTimeoutException

/**
 * Point d'entrée unique de l'UI pour les données.
 * Le Repository traduit les erreurs réseau et Room en résultats exploitables par l'écran ;
 * il ne jette pas d'exception directe à l'UI.
 */
class LisMoiRepository(
    private val api: SanteCanadaApi,
    private val produitDao: ProduitReferenceDao,
    private val categorieDao: CategorieDao,
    private val medicamentDao: MedicamentDao,
    private val lectureDao: LectureDao,
    private val priseDao: PriseDao,
) {

    private companion object {
        const val NOM_CATEGORIE_MEDICAMENT = "Médicament"
    }

    suspend fun identifier(
        numero: NumeroTrouve,
        texteLu: String,
    ): ResultatIdentification {
        if (numero.type == TypeNumero.NPN) {
            return ResultatIdentification.ProduitNaturelNonPrisEnCharge
        }

        val produits = try {
            api.chercherParDin(numero.numero)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return classifier(e)
        }

        if (produits.isEmpty()) {
            return ResultatIdentification.NumeroInconnu
        }

        val produitDto = produits.first()
        val ingredientsDto = try {
            api.ingredients(produitDto.drugCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return classifier(e)
        }

        val produit = sauvegarderProduit(produitDto, numero.type)
        val ingredients = sauvegarderIngredients(produit.id, ingredientsDto)

        if (!Concordance.estConcordant(texteLu, produit, ingredients)) {
            return ResultatIdentification.NonConcordant(produit)
        }

        return ResultatIdentification.Identifie(
            MedicamentIdentifie(
                produit = produit,
                ingredients = ingredients,
                depuisCache = false,
            ),
        )
    }

    fun medicaments(): Flow<List<Medicament>> = medicamentDao.medicaments()

    suspend fun enregistrerMedicament(medicament: Medicament): Long =
        medicamentDao.enregistrer(medicament)

    fun lectures(): Flow<List<Lecture>> = lectureDao.lectures()

    suspend fun ajouterLecture(lecture: Lecture): Long =
        lectureDao.ajouter(lecture)

    /**
     * Enregistre une lecture liée à un médicament.
     * La catégorie par défaut est résolue par nom dans Room ; l'UI ne reçoit pas d'ID de catégorie.
     */
    suspend fun ajouterLectureMedicament(
        date: Long,
        texteLu: String,
        texteVoix: String,
        langue: String,
        medicamentId: Long?,
        favori: Boolean = false,
    ): Long {
        val lecture = Lecture(
            date = date,
            texteLu = texteLu,
            texteVoix = texteVoix,
            langue = langue,
            categorieId = categorieMedicamentId(),
            medicamentId = medicamentId,
            favori = favori,
        )
        return lectureDao.ajouter(lecture)
    }

    /**
     * Enregistre le médicament reconnu puis la lecture associée.
     * Un produit déjà sauvegardé réutilise son [Medicament] ; la catégorie reste résolue par le Repository.
     */
    suspend fun enregistrerResultatIdentifie(
        identifie: MedicamentIdentifie,
        texteLu: String,
        texteVoix: String,
        langue: String = "fr",
        favori: Boolean = false,
    ): EnregistrementResultat {
        val medicamentId = idMedicamentOuCreer(identifie)

        val lectureId = ajouterLectureMedicament(
            date = System.currentTimeMillis(),
            texteLu = texteLu,
            texteVoix = texteVoix,
            langue = langue,
            medicamentId = medicamentId,
            favori = favori,
        )

        return EnregistrementResultat(medicamentId = medicamentId, lectureId = lectureId)
    }

    /**
     * Enregistre une prise pour le médicament identifié. Réutilise le médicament
     * déjà sauvegardé ou en crée un nouveau, puis insère la [Prise].
     */
    suspend fun enregistrerPrise(identifie: MedicamentIdentifie, date: Long): Long {
        val medicamentId = idMedicamentOuCreer(identifie)
        return priseDao.enregistrer(Prise(medicamentId = medicamentId, date = date))
    }

    /**
     * Dernière prise du médicament dans la période commençant à [depuis], ou `null`
     * si le médicament n'est pas encore sauvegardé ou si aucune prise n'existe.
     * Requête seule : ne crée pas de médicament. La période matin/soir reste du ressort de l'UI.
     */
    suspend fun dernierePrise(identifie: MedicamentIdentifie, depuis: Long): Prise? {
        val medicamentId = medicamentDao.parProduitId(identifie.produit.id)?.id ?: return null
        return priseDao.derniereDepuis(medicamentId, depuis)
    }

    suspend fun categorieMedicament(): Categorie? =
        categorieDao.parNom(NOM_CATEGORIE_MEDICAMENT)

    /**
     * Retrouve l'ID du médicament sauvegardé pour le produit, ou en crée un nouveau.
     * Partagé par l'enregistrement d'un résultat identifié et par l'enregistrement d'une prise.
     */
    private suspend fun idMedicamentOuCreer(identifie: MedicamentIdentifie): Long {
        val produit = identifie.produit
        medicamentDao.parProduitId(produit.id)?.let { return it.id }
        val nouveauMedicament = Medicament(
            produitId = produit.id,
            nomAffiche = produit.nomOfficiel,
            posologie = "",
            codeBarres = null,
            dateAjout = System.currentTimeMillis(),
            actif = true,
        )
        return medicamentDao.enregistrer(nouveauMedicament)
    }

    private suspend fun categorieMedicamentId(): Long {
        categorieDao.parNom(NOM_CATEGORIE_MEDICAMENT)?.let { return it.id }
        return categorieDao.inserer(Categorie(nom = NOM_CATEGORIE_MEDICAMENT))
    }

    private suspend fun sauvegarderProduit(
        dto: ProduitDpd,
        type: TypeNumero,
    ): ProduitReference {
        val existant = produitDao.parNumero(type, dto.din)
        val reference = DpdMapper.produit(dto, type, System.currentTimeMillis())

        return if (existant == null) {
            val id = produitDao.inserer(reference)
            reference.copy(id = id)
        } else {
            val maj = existant.copy(
                nomOfficiel = reference.nomOfficiel,
                fabricant = reference.fabricant,
                drugCode = reference.drugCode,
                dateMaj = reference.dateMaj,
            )
            produitDao.mettreAJour(maj)
            maj
        }
    }

    private suspend fun sauvegarderIngredients(
        produitId: Long,
        dtoList: List<IngredientDpd>,
    ): List<IngredientReference> {
        produitDao.supprimerIngredients(produitId)
        val ingredients = DpdMapper.ingredients(dtoList, produitId)
        produitDao.insererIngredients(ingredients)
        return ingredients
    }

    private fun classifier(e: Throwable): ResultatIdentification = when (e) {
        is UnknownHostException,
        is ConnectException,
            -> ResultatIdentification.HorsLigneSansCache

        is SocketTimeoutException,
        is IOException,
        is HttpException,
            -> ResultatIdentification.ErreurReseau(e.message ?: "Erreur réseau")

        else -> ResultatIdentification.ErreurReseau(e.message ?: "Erreur inattendue")
    }
}
