package com.example.proyectoappmovil.data.repository

import com.example.proyectoappmovil.data.local.entity.Usuario
import com.example.proyectoappmovil.data.model.EstadoUsuario
import com.example.proyectoappmovil.data.model.PerfilUsuario
import org.mindrot.jbcrypt.BCrypt

sealed interface AuthResult {
    data class Success(val usuario: Usuario) : AuthResult
    data class Failure(val reason: String) : AuthResult
}

class AuthRepository(
    private val usuarioRepository: UsuarioRepository
) {

    suspend fun login(username: String, password: String): AuthResult {
        val usuario = usuarioRepository.obtenerPorUsername(username.trim())
        return if (usuario == null) {
            AuthResult.Failure("Usuario no encontrado")
        } else if (usuario.estadoCuenta != EstadoUsuario.ACTIVO) {
            AuthResult.Failure("Cuenta inactiva")
        } else if (!verifyPassword(password, usuario.passwordHash)) {
            AuthResult.Failure("Contraseña incorrecta")
        } else {
            AuthResult.Success(usuario)
        }
    }

    suspend fun registrar(username: String, nombre: String, password: String): AuthResult {
        val cleanUsername = username.trim()
        if (cleanUsername.isBlank() || nombre.trim().isBlank() || password.isBlank()) {
            return AuthResult.Failure("Todos los campos son obligatorios")
        }
        if (usuarioRepository.obtenerPorUsername(cleanUsername) != null) {
            return AuthResult.Failure("El usuario ya existe")
        }
        val ahora = System.currentTimeMillis()
        val (hash, salt) = hashPassword(password)
        val id = usuarioRepository.insertar(
            Usuario(
                username = cleanUsername,
                nombre = nombre.trim(),
                perfil = PerfilUsuario.EJECUTIVO,
                area = "",
                zona = "",
                estadoCuenta = EstadoUsuario.ACTIVO,
                passwordHash = hash,
                salt = salt,
                fechaCreacion = ahora,
                fechaActualizacion = ahora
            )
        )
        return AuthResult.Success(
            Usuario(
                id = id,
                username = cleanUsername,
                nombre = nombre.trim(),
                perfil = PerfilUsuario.EJECUTIVO,
                area = "",
                zona = "",
                estadoCuenta = EstadoUsuario.ACTIVO,
                passwordHash = hash,
                salt = salt,
                fechaCreacion = ahora,
                fechaActualizacion = ahora
            )
        )
    }

    suspend fun recuperarContrasena(username: String, codigo: String, nuevaPassword: String): AuthResult {
        val usuario = usuarioRepository.obtenerPorUsername(username.trim())
        if (usuario == null) {
            return AuthResult.Failure("Usuario no encontrado")
        }
        if (codigo != CODIGO_RECUPERACION_DEMO) {
            return AuthResult.Failure("Código de recuperación incorrecto")
        }
        if (nuevaPassword.isBlank()) {
            return AuthResult.Failure("La contraseña no puede estar vacía")
        }
        val ahora = System.currentTimeMillis()
        val (hash, salt) = hashPassword(nuevaPassword)
        usuarioRepository.actualizar(
            usuario.copy(
                passwordHash = hash,
                salt = salt,
                fechaActualizacion = ahora
            )
        )
        return AuthResult.Success(usuario)
    }

    suspend fun actualizarPerfil(usuario: Usuario): AuthResult {
        val existente = usuarioRepository.obtenerPorId(usuario.id)
        if (existente == null) {
            return AuthResult.Failure("Usuario no encontrado")
        }
        val ahora = System.currentTimeMillis()
        usuarioRepository.actualizar(
            usuario.copy(fechaActualizacion = ahora)
        )
        return AuthResult.Success(usuario)
    }

    suspend fun cambiarContrasena(id: Long, passwordNueva: String): AuthResult {
        val usuario = usuarioRepository.obtenerPorId(id)
        if (usuario == null) {
            return AuthResult.Failure("Usuario no encontrado")
        }
        if (passwordNueva.isBlank()) {
            return AuthResult.Failure("La contraseña no puede estar vacía")
        }
        val ahora = System.currentTimeMillis()
        val (hash, salt) = hashPassword(passwordNueva)
        usuarioRepository.actualizar(
            usuario.copy(passwordHash = hash, salt = salt, fechaActualizacion = ahora)
        )
        return AuthResult.Success(usuario)
    }

    companion object {
        private const val CODIGO_RECUPERACION_DEMO = "123456"
    }

    private fun hashPassword(password: String): Pair<String, String> {
        val salt = BCrypt.gensalt()
        val hash = BCrypt.hashpw(password, salt)
        return hash to salt
    }

    private fun verifyPassword(password: String, hash: String): Boolean {
        return try {
            BCrypt.checkpw(password, hash)
        } catch (e: Exception) {
            false
        }
    }
}