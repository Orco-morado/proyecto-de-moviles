package com.example.proyectoappmovil.data.repository

import com.example.proyectoappmovil.data.local.entity.Usuario
import com.example.proyectoappmovil.data.model.EstadoUsuario
import com.example.proyectoappmovil.data.model.PerfilUsuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mindrot.jbcrypt.BCrypt

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryCoberturaTest {

    private val usuarioRepository = mockk<UsuarioRepository>(relaxed = true)
    private val repositorio = AuthRepository(usuarioRepository)
    private val clavePrueba = "clave-prueba"

    private fun crearUsuario(
        estado: EstadoUsuario = EstadoUsuario.ACTIVO,
        passwordHash: String = BCrypt.hashpw(clavePrueba, BCrypt.gensalt())
    ) = Usuario(
        id = 1L,
        username = "usuario",
        nombre = "Usuario",
        perfil = PerfilUsuario.EJECUTIVO,
        area = "Comercial",
        zona = "Metropolitana",
        estadoCuenta = estado,
        passwordHash = passwordHash,
        salt = "salt",
        fechaCreacion = 1000L,
        fechaActualizacion = 2000L
    )

    @Test
    fun login_usuarioInexistente_devuelveFailure() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns null

        val resultado = repositorio.login("  usuario  ", clavePrueba)

        assertEquals("Usuario no encontrado", (resultado as AuthResult.Failure).reason)
        coVerify(exactly = 1) { usuarioRepository.obtenerPorUsername("usuario") }
    }

    @Test
    fun login_cuentaInactiva_devuelveFailure() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns crearUsuario(EstadoUsuario.INACTIVO)

        val resultado = repositorio.login("usuario", clavePrueba)

        assertEquals("Cuenta inactiva", (resultado as AuthResult.Failure).reason)
    }

    @Test
    fun login_claveIncorrecta_devuelveFailure() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns crearUsuario()

        val resultado = repositorio.login("usuario", "clave-erronea")

        assertEquals("Contraseña incorrecta", (resultado as AuthResult.Failure).reason)
    }

    @Test
    fun login_hashInvalido_devuelveFailure() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns crearUsuario(passwordHash = "hash-invalido")

        val resultado = repositorio.login("usuario", clavePrueba)

        assertEquals("Contraseña incorrecta", (resultado as AuthResult.Failure).reason)
    }

    @Test
    fun login_credencialesValidas_devuelveSuccess() = runTest {
        val usuario = crearUsuario()
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns usuario

        val resultado = repositorio.login(" usuario ", clavePrueba)

        assertTrue(resultado is AuthResult.Success)
        assertEquals(usuario, (resultado as AuthResult.Success).usuario)
    }

    @Test
    fun registrar_exito_insertaUsuario() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns null
        coEvery { usuarioRepository.insertar(any()) } returns 10L

        val resultado = repositorio.registrar("nuevo", "Nuevo Usuario", "clave123")

        assertTrue(resultado is AuthResult.Success)
        val u = (resultado as AuthResult.Success).usuario
        assertEquals("nuevo", u.username)
        assertEquals("Nuevo Usuario", u.nombre)
        assertEquals(PerfilUsuario.EJECUTIVO, u.perfil)
        assertEquals(EstadoUsuario.ACTIVO, u.estadoCuenta)
        coVerify(exactly = 1) { usuarioRepository.insertar(any()) }
    }

    @Test
    fun registrar_usuarioDuplicado_devuelveFailure() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns crearUsuario()

        val resultado = repositorio.registrar("usuario", "Otro", "clave123")

        assertEquals("El usuario ya existe", (resultado as AuthResult.Failure).reason)
        coVerify(exactly = 0) { usuarioRepository.insertar(any()) }
    }

    @Test
    fun recuperar_conCodigoDemo_actualizaContrasena() = runTest {
        val usuario = crearUsuario()
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns usuario
        coEvery { usuarioRepository.actualizar(any()) } returns Unit

        val resultado = repositorio.recuperarContrasena("usuario", "123456", "nuevaClave")

        assertTrue(resultado is AuthResult.Success)
        coVerify(exactly = 1) { usuarioRepository.actualizar(any()) }
    }

    @Test
    fun recuperar_codigoIncorrecto_devuelveFailure() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns crearUsuario()

        val resultado = repositorio.recuperarContrasena("usuario", "codigo-mal", "nuevaClave")

        assertEquals("Código de recuperación incorrecto", (resultado as AuthResult.Failure).reason)
        coVerify(exactly = 0) { usuarioRepository.actualizar(any()) }
    }

    @Test
    fun recuperar_usuarioInexistente_devuelveFailure() = runTest {
        coEvery { usuarioRepository.obtenerPorUsername(any()) } returns null

        val resultado = repositorio.recuperarContrasena("noexiste", "123456", "nuevaClave")

        assertEquals("Usuario no encontrado", (resultado as AuthResult.Failure).reason)
    }

    @Test
    fun actualizarPerfil_exito_guardaCambios() = runTest {
        val usuario = crearUsuario()
        coEvery { usuarioRepository.obtenerPorId(1L) } returns usuario
        coEvery { usuarioRepository.actualizar(any()) } returns Unit

        val resultado = repositorio.actualizarPerfil(usuario.copy(nombre = "Nombre Editado"))

        assertTrue(resultado is AuthResult.Success)
        assertEquals("Nombre Editado", (resultado as AuthResult.Success).usuario.nombre)
        coVerify(exactly = 1) { usuarioRepository.actualizar(any()) }
    }

    @Test
    fun cambiarContrasena_exito_actualizaHash() = runTest {
        val usuario = crearUsuario()
        coEvery { usuarioRepository.obtenerPorId(1L) } returns usuario
        coEvery { usuarioRepository.actualizar(any()) } returns Unit

        val resultado = repositorio.cambiarContrasena(1L, "claveNueva123")

        assertTrue(resultado is AuthResult.Success)
        coVerify(exactly = 1) { usuarioRepository.actualizar(any()) }
    }
}
