package com.lismoica.data.repository

import com.lismoica.data.local.IngredientReference
import com.lismoica.data.local.Lecture
import com.lismoica.data.local.Medicament
import com.lismoica.data.local.MedicamentDao
import com.lismoica.data.local.ProduitReference
import com.lismoica.data.local.ProduitReferenceDao
import com.lismoica.data.local.LectureDao
import com.lismoica.data.remote.IngredientDpd
import com.lismoica.data.remote.ProduitDpd
import com.lismoica.data.remote.SanteCanadaApi
import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero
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
    private val medicamentDao: MedicamentDao,
    private val lectureDao: LectureDao,
) {

    suspend fun identifier(
        numero: NumeroTrouve,
        texteLu: String,
    ): ResultatIdentification {
        if (numero.type == TypeNumero.NPN) {
            return ResultatIdentification.ProduitNaturelNonPrisEnCharge
        }

        val produits = try {
            api.chercherParDin(numero.numero)
        } catch (e: Exception) {
            return classifier(e)
        }

        if (produits.isEmpty()) {
            return ResultatIdentification.NumeroInconnu
        }

        val produitDto = produits.first()
        val ingredientsDto = try {
            api.ingredients(produitDto.drugCode)
        } catch (e: Exception) {
            return ResultatIdentification.ErreurReseau(e.message ?: "Erreur lors du chargement des ingrédients")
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
