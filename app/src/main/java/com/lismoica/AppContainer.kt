package com.lismoica

import android.content.Context
import com.lismoica.data.local.AppDatabase
import com.lismoica.data.remote.SanteCanadaApi
import com.lismoica.data.remote.creerSanteCanadaApi
import com.lismoica.data.repository.LisMoiRepository

/**
 * Conteneur d'injection manuelle de l'application.
 * Crée une seule base locale, un seul client API et un seul Repository partagé.
 */
class AppContainer(contexte: Context) {

    private val contexteApplication = contexte.applicationContext

    private val baseDonnees: AppDatabase by lazy {
        AppDatabase.creer(contexteApplication)
    }

    private val api: SanteCanadaApi by lazy {
        creerSanteCanadaApi()
    }

    val repository: LisMoiRepository by lazy {
        LisMoiRepository(
            api = api,
            produitDao = baseDonnees.produitReferenceDao(),
            categorieDao = baseDonnees.categorieDao(),
            medicamentDao = baseDonnees.medicamentDao(),
            lectureDao = baseDonnees.lectureDao(),
            priseDao = baseDonnees.priseDao(),
        )
    }
}
