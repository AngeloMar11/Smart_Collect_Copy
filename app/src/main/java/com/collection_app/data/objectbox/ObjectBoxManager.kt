package com.collection_app.data.objectbox

import android.content.Context
import io.objectbox.BoxStore
import com.collection_app.data.model.MyObjectBox

/**
 * Singleton que administra la instancia de BoxStore de ObjectBox.
 * Debe inicializarse una sola vez en la clase Application.
 */
object ObjectBoxManager {

    private lateinit var store: BoxStore

    /**
     * Inicializa el BoxStore con el contexto de la aplicación.
     * Llamar únicamente desde Application.onCreate().
     *
     * @param context Contexto de la aplicación
     */
    fun init(context: Context) {
        store = MyObjectBox.builder()
            .androidContext(context.applicationContext)
            .build()
    }

    /**
     * Obtiene la instancia del BoxStore.
     *
     * @return BoxStore inicializado
     * @throws UninitializedPropertyAccessException si no se ha llamado a init()
     */
    fun getStore(): BoxStore = store
}
