package com.example.proyectoappmovil.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectoappmovil.App
import com.example.proyectoappmovil.data.local.entity.Usuario
import com.example.proyectoappmovil.data.repository.AuthRepository
import com.example.proyectoappmovil.data.repository.AuthResult
import com.example.proyectoappmovil.data.repository.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val usuario: Usuario? = null,
    val nombreEdit: String = "",
    val passwordNueva: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class PerfilViewModel(
    private val authRepo: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.collect { usuario ->
                _uiState.update {
                    it.copy(
                        usuario = usuario,
                        nombreEdit = usuario?.nombre ?: ""
                    )
                }
            }
        }
    }

    fun onNombreEditChange(value: String) {
        _uiState.update { it.copy(nombreEdit = value, error = null, exito = false) }
    }

    fun onPasswordNuevaChange(value: String) {
        _uiState.update { it.copy(passwordNueva = value, error = null, exito = false) }
    }

    fun guardarPerfil() {
        val state = _uiState.value
        val usuario = state.usuario ?: return
        if (state.nombreEdit.isBlank()) {
            _uiState.update { it.copy(error = "El nombre no puede estar vacío") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val result = authRepo.actualizarPerfil(
                usuario.copy(nombre = state.nombreEdit.trim())
            )

            when (result) {
                is AuthResult.Success -> {
                    sessionManager.saveUser(result.usuario)
                    _uiState.update { it.copy(isLoading = false, exito = true, nombreEdit = result.usuario.nombre) }
                }
                is AuthResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = result.reason) }
                }
            }
        }
    }

    fun cambiarContrasena() {
        val state = _uiState.value
        val usuario = state.usuario ?: return
        if (state.passwordNueva.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa la nueva contraseña") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val result = authRepo.cambiarContrasena(usuario.id, state.passwordNueva)

            when (result) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, exito = true, passwordNueva = "") }
                }
                is AuthResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = result.reason) }
                }
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sessionManager.clearUser()
        }
    }

    val usuarioLogueado: StateFlow<Usuario?> = sessionManager.currentUser

    companion object {
        fun Factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val app = App.instance
                return PerfilViewModel(
                    app.container.authRepository,
                    app.container.sessionManager
                ) as T
            }
        }
    }
}
