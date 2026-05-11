package com.collection_app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.collection_app.data.objectbox.ObjectBoxManager
import com.collection_app.network.HasuraClient

/**
 * Clase Application personalizada.
 * Inicializa ObjectBox al arrancar la aplicación.
 * El tema (claro/oscuro) se lee desde ThemePreferenceManager; por defecto es claro.
 * Registrada en AndroidManifest.xml con android:name=".App"
 */
class App : Application() {

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(
            com.collection_app.utils.ThemePreferenceManager.getNightMode(this)
        )
        try {
            ObjectBoxManager.init(this)
        } catch (e: Exception) {
            android.util.Log.e("App", "Error crítico al inicializar ObjectBox", e)
        }
        try {
            HasuraClient.init(this)
        } catch (e: Exception) {
            android.util.Log.e("App", "Error crítico al inicializar HasuraClient", e)
        }
    }
}
