package com.collection_app.ui.common

/**
 * Sealed class que modela los posibles estados de la UI.
 * Permite representar de forma type-safe los estados de carga, éxito y error.
 *
 * @param T Tipo de dato que contiene el estado de éxito
 */
sealed class UiState<out T> {

    /** Estado de carga - operación en progreso */
    object Loading : UiState<Nothing>()

    /**
     * Estado de éxito con datos.
     *
     * @param data Datos resultantes de la operación exitosa
     */
    data class Success<T>(val data: T) : UiState<T>()

    /**
     * Estado de error con mensaje descriptivo.
     *
     * @param message Mensaje de error para mostrar al usuario
     */
    data class Error(val message: String) : UiState<Nothing>()
}
