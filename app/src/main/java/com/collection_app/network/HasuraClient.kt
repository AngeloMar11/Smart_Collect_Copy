package com.collection_app.network

import android.content.Context
import android.util.Log
import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.network.okHttpClient
import com.collection_app.security.JwtTokenManager
import com.collection_app.security.SecureStorageManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

/**
 * Cliente GraphQL singleton para Hasura.
 *
 * Inicializar una sola vez en Application.onCreate() con HasuraClient.init(this).
 * Luego usar HasuraClient.instance desde repositorios.
 *
 * El interceptor inyecta el Authorization Bearer en cada request usando JwtTokenManager
 * (Opción B temporal). Cuando el backend entregue JWT firmado en el login (Opción A),
 * reemplazar el bloque del interceptor para leer secureStorage.getToken() directamente.
 */
object HasuraClient {

    // ← ÚNICO punto a modificar al migrar a la instancia Hasura propia de cobros_app.
    private const val HASURA_BASE_URL = "https://hasura-uat.lmtnavitrans.com.co/v1/graphql"

    private const val TAG = "HasuraClient"

    @Volatile
    private var apolloClient: ApolloClient? = null

    /**
     * Inicializa el cliente Apollo. Llamar en Application.onCreate().
     * Idempotente: si ya fue inicializado, no hace nada.
     */
    fun init(context: Context) {
        if (apolloClient != null) return
        synchronized(this) {
            if (apolloClient != null) return
            apolloClient = buildApolloClient(context.applicationContext)
        }
    }

    /**
     * Retorna la instancia de ApolloClient.
     * @throws IllegalStateException si init() no fue llamado antes.
     */
    val instance: ApolloClient
        get() = apolloClient
            ?: throw IllegalStateException("HasuraClient no inicializado. Llama HasuraClient.init(context) en Application.onCreate().")

    private fun buildApolloClient(context: Context): ApolloClient {
        val secureStorage = SecureStorageManager(context)

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            // TODO: cambiar a Level.NONE antes de publicar en producción
            level = HttpLoggingInterceptor.Level.BODY
        }

        // ─── Interceptor de autenticación ──────────────────────────────────────────
        // Opción B (temporal): genera JWT local con JwtTokenManager.
        //
        // Para migrar a Opción A cuando el backend entregue JWT:
        //   1. Reemplazar el bloque completo por:
        //        val token = secureStorage.getToken()
        //        if (token != null) requestBuilder.addHeader("Authorization", "Bearer $token")
        //   2. Eliminar el import de JwtTokenManager.
        val hasuraInterceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()

            val secret = secureStorage.getJwtSecret()
            val userId = secureStorage.getUserId()
            val role   = secureStorage.getUserRole() ?: "driver" //Aca ira el ROL de MI app 

            if (secret != null && userId != null) {
                try {
                    val token = JwtTokenManager.getOrGenerateToken(secret, userId, role)
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                } catch (e: Exception) {
                    Log.e(TAG, "Error al generar JWT para Hasura", e)
                }
            } else {
                Log.w(TAG, "Sin userId o secret — request enviado sin Authorization header. Hasura retornará 401.")
            }

            chain.proceed(requestBuilder.build())
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(hasuraInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return ApolloClient.Builder()
            .serverUrl(HASURA_BASE_URL)
            .okHttpClient(okHttpClient)
            .build()
    }
}
