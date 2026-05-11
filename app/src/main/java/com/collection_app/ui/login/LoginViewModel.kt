package com.collection_app.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.collection_app.repository.AuthRepository
import com.collection_app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(application.applicationContext)

    private val _loginState = MutableStateFlow<UiState<Boolean>?>(null)
    val loginState: StateFlow<UiState<Boolean>?> = _loginState.asStateFlow()

    fun iniciarSesion(usuario: String, password: String) {
        if (usuario.isBlank()) {
            _loginState.value = UiState.Error("Ingresa tu usuario")
            return
        }
        if (password.isBlank()) {
            _loginState.value = UiState.Error("Ingresa tu contraseña")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading

            val result = authRepository.login(usuario, password)

            _loginState.value = if (result.isSuccess) {
                UiState.Success(true)
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
            }
        }
    }

    fun limpiarEstado() {
        _loginState.value = null
    }
}
