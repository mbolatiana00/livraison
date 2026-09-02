package com.example.livraisonia

import android.app.Application
import com.example.livraisonia.di.AppContainer

/**
 * Point d'entrée de l'application.
 * Initialise le conteneur de dépendances au démarrage.
 */
class SakafoLivreurApp : Application() {

    // Instance du conteneur de dépendances accessible globalement
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}