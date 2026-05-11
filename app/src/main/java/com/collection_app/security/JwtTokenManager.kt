package com.collection_app.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.util.Date

/**
 * Genera tokens JWT válidos para Hasura usando HMAC-SHA256.
 *
 * TODO: VULNERABILIDAD CRÍTICA — Este objeto existe únicamente porque el backend
 *  no entrega JWT firmado en el login (Opción B temporal). Cuando el backend
 *  implemente la entrega del JWT en /api/core-login, eliminar este archivo completo
 *  y migrar a Opción A (HasuraClient usará getToken() de SecureStorageManager).
 *
 * Caché de token: evita regenerar el JWT en cada request si aún es válido
 * (margen de 5 minutos antes de expiración).
 */
object JwtTokenManager {

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var tokenExpiry: Long = 0L

    private const val TOKEN_DURATION_MS = 60 * 60 * 1000L       // 1 hora
    private const val EXPIRY_MARGIN_MS  = 5  * 60 * 1000L       // 5 minutos de margen

    /**
     * Retorna el token cacheado si aún es válido (exp > 5 min).
     * Si expiró o no existe, genera uno nuevo y lo cachea.
     */
    fun getOrGenerateToken(secret: String, userId: String, role: String): String {
        val now = System.currentTimeMillis()
        val cached = cachedToken
        if (cached != null && now < tokenExpiry - EXPIRY_MARGIN_MS) {
            return cached
        }
        return generateHasuraToken(secret, userId, role).also {
            cachedToken  = it
            tokenExpiry  = now + TOKEN_DURATION_MS
        }
    }

    /**
     * Invalida el token cacheado. Llamar en clearSession() / logout.
     */
    fun invalidateToken() {
        cachedToken = null
        tokenExpiry = 0L
    }

    /**
     * Genera un JWT firmado con HMAC-SHA256 con los claims requeridos por Hasura.
     *
     * Claims bajo "https://hasura.io/jwt/claims":
     *   x-hasura-allowed-roles  → lista con el rol del usuario
     *   x-hasura-default-role   → rol activo
     *   x-hasura-user-id        → UUID del usuario retornado por /api/core-login
     *
     * @param secretKey Secret compartido con Hasura (HASURA_GRAPHQL_JWT_SECRET).
     *                  Debe tener al menos 32 bytes para HMAC-SHA256.
     * @param userId    UUID del usuario (campo "id" del response de login).
     * @param role      Rol del usuario (campo "role.name" del response de login).
     */
    fun generateHasuraToken(secretKey: String, userId: String, role: String): String {
        val keyBytes = secretKey.toByteArray(Charsets.UTF_8)
        val hmacKey  = Keys.hmacShaKeyFor(keyBytes)

        val now            = System.currentTimeMillis()
        val expirationTime = now + TOKEN_DURATION_MS

        val hasuraClaims = mapOf(
            "x-hasura-allowed-roles" to listOf(role),
            "x-hasura-default-role"  to role,
            "x-hasura-user-id"       to userId
        )

        return Jwts.builder()
            .claim("https://hasura.io/jwt/claims", hasuraClaims)
            .subject(userId)
            .issuedAt(Date(now))
            .expiration(Date(expirationTime))
            .signWith(hmacKey)
            .compact()
    }
}
