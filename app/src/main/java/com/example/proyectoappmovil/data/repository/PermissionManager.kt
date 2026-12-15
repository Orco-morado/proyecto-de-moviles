package com.example.proyectoappmovil.data.repository

import com.example.proyectoappmovil.data.local.entity.Usuario
import com.example.proyectoappmovil.data.model.Permission
import com.example.proyectoappmovil.data.model.RolePermissions
import com.example.proyectoappmovil.data.model.PerfilUsuario
import kotlinx.coroutines.flow.StateFlow

class PermissionManager(
    private val sessionManager: SessionManager
) {

    val currentUser: StateFlow<Usuario?> = sessionManager.currentUser

    fun hasPermission(permission: Permission): Boolean {
        val user = sessionManager.currentUser.value
        return user?.let { RolePermissions.hasPermission(it.perfil, permission) } ?: false
    }

    fun hasAnyPermission(permissions: Set<Permission>): Boolean {
        return permissions.any { hasPermission(it) }
    }

    fun getCurrentUser(): Usuario? = sessionManager.currentUser.value

    fun isLoggedIn(): Boolean = sessionManager.currentUser.value != null

    fun getUserPerfil(): PerfilUsuario? = sessionManager.currentUser.value?.perfil
}