package com.collection_app.network.model

/**
 * Body del request de login.
 */
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Body del response de login.
 *
 * Todos los campos son opcionales porque:
 *   - HTTP 200 entrega el objeto de usuario completo.
 *   - HTTP 202 entrega solo { statusText: "..." } con el motivo del rechazo.
 *
 * Campos mapeados desde la respuesta real de /api/core-login:
 *   id, email, displayName, identificationNumber, phoneNumber,
 *   photoURL, emailVerified, role, companyId, userCompany,
 *   userDistributionCenter, userDeliveryCenters
 *
 * Nota: el campo "password" (hash bcrypt) que retorna el backend
 * se ignora intencionalmente — no debe almacenarse ni usarse en el cliente.
 */
data class LoginResponse(
    val id: String?                              = null,
    val email: String?                           = null,
    val displayName: String?                     = null,
    val identificationNumber: String?            = null,
    val phoneNumber: String?                     = null,
    val photoURL: String?                        = null,
    val emailVerified: Boolean?                  = null,
    val role: RoleDto?                           = null,
    val companyId: String?                       = null,
    val userCompany: UserCompanyDto?             = null,
    val userDistributionCenter: DistributionCenterDto? = null,

    // Opción A (futuro): JWT firmado entregado por el backend en el login
    val token: String?                           = null,
    val refreshToken: String?                    = null,

    // HTTP 202: motivo del rechazo de credenciales
    val statusText: String?                      = null
)

data class RoleDto(
    val id: String,
    val name: String
)

data class UserCompanyDto(
    val id: String,
    val name: String,
    val enabled: Boolean,
    val primaryColor: String?  = null,
    val bigBrand: String?      = null,
    val smallBrand: String?    = null
)

data class DistributionCenterDto(
    val id: String,
    val name: String
)
