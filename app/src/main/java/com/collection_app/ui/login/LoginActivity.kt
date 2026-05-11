package com.collection_app.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.collection_app.databinding.ActivityLoginBinding
import com.collection_app.ui.common.UiState
import com.collection_app.ui.main.MainActivity
import com.collection_app.utils.showToast
import kotlinx.coroutines.launch

/**
 * Activity de inicio de sesión.
 * Pantalla principal de la app que muestra el formulario de login
 * de Grupo Cóndor — Portal Corporativo.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeState()
    }

    /**
     * Configura los listeners de los componentes interactivos.
     */
    private fun setupListeners() {
        // Botón Iniciar Sesión
        binding.btnLogin.setOnClickListener {
            val usuario = binding.etUser.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            viewModel.iniciarSesion(usuario, password)
        }

        // Link ¿Olvidaste tu contraseña?
        binding.tvForgotPassword.setOnClickListener {
            showToast("Funcionalidad próximamente disponible")
        }
    }

    /**
     * Observa los cambios de estado del ViewModel y actualiza la UI.
     */
    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginState.collect { state ->
                    when (state) {
                        is UiState.Loading -> mostrarLoading(true)
                        is UiState.Success -> manejarLoginExitoso()
                        is UiState.Error -> manejarError(state.message)
                        null -> mostrarLoading(false)
                    }
                }
            }
        }
    }

    /**
     * Muestra u oculta el estado de carga.
     * Deshabilita el botón y campos durante la carga.
     */
    private fun mostrarLoading(loading: Boolean) {
        binding.apply {
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            btnLogin.isEnabled = !loading
            btnLogin.text = if (loading) "" else getString(com.collection_app.R.string.login_button)
            etUser.isEnabled = !loading
            etPassword.isEnabled = !loading
            if (loading) tvErrorMessage.visibility = View.GONE
        }
    }

    /**
     * Maneja el login exitoso navegando a MainActivity (dashboard).
     */
    private fun manejarLoginExitoso() {
        mostrarLoading(false)
        showToast(getString(com.collection_app.R.string.login_success))

        // Navegar al dashboard principal
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    /**
     * Maneja un error de login.
     * - Sin conexión → AlertDialog bloqueante con botón Reintentar.
     * - Credenciales inválidas u otro error → mensaje inline en pantalla.
     */
    private fun manejarError(message: String) {
        mostrarLoading(false)
        viewModel.limpiarEstado()

        binding.tvErrorMessage.text = message
        binding.tvErrorMessage.visibility = View.VISIBLE
    }
}
