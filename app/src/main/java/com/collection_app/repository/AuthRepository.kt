package com.collection_app.repository

import android.content.Context
import android.util.Log
import com.collection_app.network.RetrofitClient
import com.collection_app.network.model.LoginRequest
import com.collection_app.network.model.LoginResponse
import com.collection_app.security.SecureStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val context: Context) {

    private val authService    = RetrofitClient.authApiService
    private val secureStorage  = SecureStorageManager(context)

    companion object {
        private const val TAG = "AuthRepository"
    }

    /**
     * Intenta autenticar al usuario contra el backend.
     *
     * Árbol de decisión:
     *   HTTP 200 → guarda userId y role → Result.success(LoginResponse)
     *   HTTP 202 → credenciales inválidas → Result.failure(statusText)
     *   HTTP 4xx/5xx → Result.failure("Error en servidor: <código>")
     *   Exception → Result.failure("Error de conexión: <mensaje>")
     *
     * Nota Opción B: el secret JWT ya vive en SecureStorageManager como fallback.
     * No es necesario guardarlo aquí porque getJwtSecret() lo retorna directamente.
     * Cuando el backend entregue el secret vía endpoint, agregar:
     *   body.jwtSecret?.let { secureStorage.saveJwtSecret(it) }
     *
     * Nota Opción A (futuro): cuando el backend entregue token en el login, agregar:
     *   body.token?.let { secureStorage.saveToken(it) }
     */
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = authService.login(LoginRequest(email, password))

                when {
                    response.isSuccessful && response.code() == 200 -> {
                        val body = response.body()
                        if (body == null) {
                            Log.e(TAG, "HTTP 200 pero body nulo")
                            return@withContext Result.failure(Exception("Respuesta vacía del servidor."))
                        }

                        // Guardar datos de sesión
                        body.id?.let    { secureStorage.saveUserId(it) }
                        body.role?.name?.let { secureStorage.saveUserRole(it) }

                        // Opción A (futuro): descomentar cuando el backend entregue JWT
                        // body.token?.let { secureStorage.saveToken(it) }

                        Log.d(TAG, "Login exitoso — userId: ${body.id}, role: ${body.role?.name}")
                        Result.success(body)
                    }

                    response.code() == 202 -> {
                        val statusText = response.body()?.statusText
                            ?: "Credenciales incorrectas."
                        Log.w(TAG, "Login rechazado (202): $statusText")
                        Result.failure(Exception(statusText))
                    }

                    else -> {
                        Log.e(TAG, "Error del servidor — HTTP ${response.code()}")
                        Result.failure(Exception("Error en el servidor. Código: ${response.code()}"))
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error de conexión en login", e)
                Result.failure(Exception("Error de conexión: verifica tu acceso a internet. (${e.message})"))
            }
        }
    }

    /**
     * Cierra la sesión del usuario: limpia almacenamiento seguro e invalida caché JWT.
     */
    fun logout() {
        secureStorage.clearSession()
        com.collection_app.security.JwtTokenManager.invalidateToken()
        Log.d(TAG, "Sesión cerrada — almacenamiento seguro limpiado.")
    }
}
