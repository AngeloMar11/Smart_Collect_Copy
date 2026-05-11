package com.collection_app.network

import com.collection_app.network.model.LoginRequest
import com.collection_app.network.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    /**
     * Endpoint de autenticación compartido con delivered_app.
     *
     * HTTP 200 → login exitoso, body contiene el objeto de usuario.
     * HTTP 202 → credenciales inválidas, body contiene { statusText: "..." }.
     * HTTP 4xx/5xx → error del servidor.
     */
    @POST("/api/core-login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}
