package com.collection_app.ui.mock

import com.collection_app.ui.profile.UserProfile

/**
 * Datos de presentación mock para la pantalla de perfil de usuario.
 * PENDIENTE DE MIGRACIÓN: reemplazar por fuente de datos real
 * (API, SharedPreferences cifrado, o BD local).
 */
object ProfileMockData {
    val profileDemo = UserProfile(
        name = "Angelo Martinez",
        email = "angelo@empresa.com",
        phone = "+52 555 123 4567",
        company = "SmartCollect Inc."
    )
}
