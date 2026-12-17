package com.example.proyectoappmovil.ui.recuperar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectoappmovil.App
import com.example.proyectoappmovil.data.repository.AuthRepository
import com.example.proyectoappmovil.data.repository.AuthResult
import com.example.proyectoappmovil.data.repository.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecuperarUiState(
    val username: String = "",
    val codigo: String = "",
    val nuevaPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class RecuperarPasswordViewModel(
    private val authRepo: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, error = null, exito = false) }
    }

    fun onCodigoChange(value: String) {
        _uiState.update { it.copy(codigo = value, error = null, exito = false) }
    }

    fun onNuevaPasswordChange(value: String) {
        _uiState.update { it.copy(nuevaPassword = value, error = null, exito = false) }
    }

    fun recuperar(onExito: () -> Unit) {
        val state = _uiState.value
        if (state.username.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu usuario") }
            return
        }
        if (state.codigo.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa el código de recuperación") }
            return
        }
        if (state.nuevaPassword.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa la nueva contraseña") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val result = authRepo.recuperarContrasena(
                state.username.trim(),
                state.codigo.trim(),
                state.nuevaPassword
            )

            when (result) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, exito = true) }
                    onExito()
                }
                is AuthResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = result.reason) }
                }
            }
        }
    }

    companion object {
        fun Factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val app = App.instance
                return RecuperarPasswordViewModel(
                    app.container.authRepository,
                    app.container.sessionManager
                ) as T
            }
        }
    }
}
