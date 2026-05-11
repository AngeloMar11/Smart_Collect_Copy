package com.collection_app.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Gestiona el almacenamiento seguro de credenciales usando EncryptedSharedPreferences
 * respaldado por Android Keystore (AES256_GCM).
 *
 * Nombre de prefs: "secure_cobros_prefs" — distinto a delivered_app ("secure_delivery_prefs")
 * para evitar colisiones si ambas apps corren en el mismo dispositivo.
 */
class SecureStorageManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_cobros_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    // ─── Token de sesión (Opción A: cuando el backend entregue JWT firmado) ───────

    fun saveToken(token: String) {
        sharedPreferences.edit().putString("AUTH_TOKEN", token).apply()
    }

    fun getToken(): String? = sharedPreferences.getString("AUTH_TOKEN", null)

    // ─── Datos de usuario ─────────────────────────────────────────────────────────

    fun saveUserId(userId: String) {
        sharedPreferences.edit().putString("USER_ID", userId).apply()
    }

    fun getUserId(): String? = sharedPreferences.getString("USER_ID", null)

    fun saveUserRole(role: String) {
        sharedPreferences.edit().putString("USER_ROLE", role).apply()
    }

    fun getUserRole(): String? = sharedPreferences.getString("USER_ROLE", null)

    // ─── JWT Secret para Hasura (Opción B temporal) ───────────────────────────────

    fun saveJwtSecret(secret: String) {
        sharedPreferences.edit().putString("JWT_SECRET_KEY", secret).apply()
    }

    // TODO: VULNERABILIDAD CRÍTICA — el fallback hardcodeado es temporal (Opción B).
    //  Migrar a Opción A cuando el backend entregue el JWT firmado directamente en
    //  el response del login (/api/core-login). En ese caso:
    //    1. Eliminar el fallback de esta función.
    //    2. Eliminar saveJwtSecret(), getJwtSecret() y JWT_SECRET_KEY.
    //    3. Eliminar JwtTokenManager.kt completo.
    //    4. Eliminar dependencias JJWT de build.gradle.kts.
    //    5. Actualizar HasuraInterceptor en HasuraClient para usar getToken() directamente.
    fun getJwtSecret(): String? = sharedPreferences.getString(
        "JWT_SECRET_KEY",
        "Alast12cc8234x_xdkjddd==50081234gX" // ← TEMPORAL: mismo secret que delivered_app
    )

    // ─── Cierre de sesión ─────────────────────────────────────────────────────────

    /**
     * Elimina todos los datos de sesión del almacenamiento seguro.
     * Llamar en logout o cuando el token expire.
     */
    fun clearSession() {
        sharedPreferences.edit()
            .remove("AUTH_TOKEN")
            .remove("USER_ID")
            .remove("USER_ROLE")
            .remove("JWT_SECRET_KEY")
            .apply()
    }
}
