package com.lismoica

import android.app.Application

/** Point d'entrée de l'application : crée le conteneur d'injection manuelle. */
class LisMoiApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
