package com.example.proyectoappmovil.ui.oportunidades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectoappmovil.App
import com.example.proyectoappmovil.data.local.entity.Oportunidad
import com.example.proyectoappmovil.data.local.entity.Usuario
import com.example.proyectoappmovil.data.model.EstadoOportunidad
import com.example.proyectoappmovil.data.model.Permission
import com.example.proyectoappmovil.data.model.Prioridad
import com.example.proyectoappmovil.data.model.RolePermissions
import com.example.proyectoappmovil.data.model.TipoEvento
import com.example.proyectoappmovil.data.repository.OportunidadRepository
import com.example.proyectoappmovil.data.repository.PermissionManager
import com.example.proyectoappmovil.data.repository.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OportunidadesViewModel(
    private val repositorio: OportunidadRepository,
    private val sessionManager: SessionManager = SessionManager(),
    private val permissionManager: PermissionManager = PermissionManager(sessionManager)
) : ViewModel() {

    val oportunidades: StateFlow<List<Oportunidad>> = repositorio.observarTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val usuarioActual: StateFlow<Usuario?> = sessionManager.currentUser

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun puedeEliminar(oportunidad: Oportunidad, usuario: Usuario? = sessionManager.currentUser.value): Boolean {
        val actual = usuario ?: sessionManager.currentUser.value ?: return false
        if (RolePermissions.hasPermission(actual.perfil, Permission.EDITAR_OPORTUNIDAD_AJENA)) return true
        return oportunidad.responsableId == actual.id || oportunidad.creadoPor == actual.username
    }

    fun puedeCrear(usuario: Usuario? = sessionManager.currentUser.value): Boolean {
        val actual = usuario ?: sessionManager.currentUser.value ?: return false
        return RolePermissions.hasPermission(actual.perfil, Permission.CREAR_OPORTUNIDAD)
    }

    fun puedeVerTodas(): Boolean = permissionManager.hasPermission(Permission.VER_TODAS_OPORTUNIDADES)

    fun puedeGestionarUsuarios(): Boolean = permissionManager.hasPermission(Permission.GESTIONAR_USUARIOS)

    fun refrescar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                repositorio.refrescar()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al sincronizar oportunidades"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun eliminarOportunidad(oportunidad: Oportunidad, onExito: () -> Unit = {}) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                repositorio.eliminar(oportunidad)
                onExito()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al eliminar oportunidad"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun reintentar() {
        refrescar()
    }

    fun limpiarError() {
        _error.value = null
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sessionManager.clearUser()
        }
    }

    fun observarFiltradas(
        estado: EstadoOportunidad?,
        prioridad: Prioridad?,
        tipo: TipoEvento?,
        texto: String
    ): Flow<List<Oportunidad>> {
        val base = repositorio.observarFiltradas(estado, prioridad, tipo, texto)
        return combine(base, sessionManager.currentUser) { lista, usuario ->
            if (usuario == null) return@combine lista
            if (RolePermissions.hasPermission(usuario.perfil, Permission.VER_TODAS_OPORTUNIDADES)) {
                lista
            } else {
                lista.filter { it.responsableId == usuario.id || it.creadoPor == usuario.username }
            }
        }
    }

    suspend fun guardar(oportunidad: Oportunidad): Long = repositorio.insertar(oportunidad)

    suspend fun actualizar(oportunidad: Oportunidad) = repositorio.actualizar(oportunidad)

    suspend fun eliminar(oportunidad: Oportunidad) = repositorio.eliminar(oportunidad)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as App
                OportunidadesViewModel(
                    repositorio = app.container.oportunidadRepository,
                    sessionManager = app.container.sessionManager,
                    permissionManager = app.container.permissionManager
                )
            }
        }
    }
}