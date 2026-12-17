package com.example.proyectoappmovil.ui.usuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectoappmovil.App
import com.example.proyectoappmovil.data.local.entity.Usuario
import com.example.proyectoappmovil.data.model.EstadoUsuario
import com.example.proyectoappmovil.data.model.Permission
import com.example.proyectoappmovil.data.model.PerfilUsuario
import com.example.proyectoappmovil.data.repository.PermissionManager
import com.example.proyectoappmovil.data.repository.SessionManager
import com.example.proyectoappmovil.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class UsuariosViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val sessionManager: SessionManager,
    private val permissionManager: PermissionManager
) : ViewModel() {

    val puedeGestionarUsuarios: Boolean = permissionManager.hasPermission(Permission.GESTIONAR_USUARIOS)

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    init {
        viewModelScope.launch {
            usuarioRepository.observarTodos().collect { _usuarios.value = it }
        }
    }

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cambiarRol(usuario: Usuario, nuevoPerfil: PerfilUsuario) {
        if (!puedeGestionarUsuarios) {
            _error.value = "No tienes permiso para gestionar usuarios"
            return
        }
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                usuarioRepository.actualizar(usuario.copy(perfil = nuevoPerfil))
                _mensaje.value = "Rol actualizado a ${nuevoPerfil.etiqueta}"
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al actualizar rol"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cambiarEstado(usuario: Usuario, nuevoEstado: EstadoUsuario) {
        if (!puedeGestionarUsuarios) {
            _error.value = "No tienes permiso para gestionar usuarios"
            return
        }
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                usuarioRepository.actualizar(usuario.copy(estadoCuenta = nuevoEstado))
                _mensaje.value = "Estado actualizado a ${nuevoEstado.etiqueta}"
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al actualizar estado"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun limpiarError() {
        _error.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as App
                UsuariosViewModel(
                    usuarioRepository = app.container.usuarioRepository,
                    sessionManager = app.container.sessionManager,
                    permissionManager = app.container.permissionManager
                )
            }
        }
    }
}
