package com.example.proyectoappmovil.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectoappmovil.ui.alertas.AlertasScreen
import com.example.proyectoappmovil.ui.contactos.ContactoFormScreen
import com.example.proyectoappmovil.ui.contactos.ContactosScreen
import com.example.proyectoappmovil.ui.eventos.EventosScreen
import com.example.proyectoappmovil.ui.feriados.FeriadosScreen
import com.example.proyectoappmovil.ui.login.LoginScreen
import com.example.proyectoappmovil.ui.oportunidades.OportunidadesScreen
import com.example.proyectoappmovil.ui.oportunidades.OportunidadFormScreen
import com.example.proyectoappmovil.ui.organizaciones.OrganizacionFormScreen
import com.example.proyectoappmovil.ui.organizaciones.OrganizacionesScreen
import com.example.proyectoappmovil.ui.perfil.PerfilScreen
import com.example.proyectoappmovil.ui.recuperar.RecuperarPasswordScreen
import com.example.proyectoappmovil.ui.registro.RegistroScreen
import com.example.proyectoappmovil.ui.seguimiento.SeguimientoScreen
import com.example.proyectoappmovil.ui.usuarios.UsuariosScreen

@Composable
fun AppNav() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(navController = navController)
        }

        composable("registro") {
            RegistroScreen(navController = navController)
        }

        composable("recuperar") {
            RecuperarPasswordScreen(navController = navController)
        }

        composable("perfil") {
            PerfilScreen(navController = navController)
        }

        composable("usuarios") {
            UsuariosScreen(navController = navController)
        }

        composable(
            route = "oportunidades/{username}",
            arguments = listOf(
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            OportunidadesScreen(username = username, navController = navController)
        }

        composable("oportunidad/form") {
            OportunidadFormScreen(navController = navController)
        }

        composable(
            route = "oportunidad/form/{id}",
            arguments = listOf(
                navArgument("id") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            OportunidadFormScreen(navController = navController, id = id)
        }

        composable("eventos") {
            EventosScreen(navController = navController)
        }

        composable("feriados") {
            FeriadosScreen(navController = navController)
        }

        composable(
            route = "alertas/{username}",
            arguments = listOf(
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            AlertasScreen(username = username, navController = navController)
        }

        composable(
            route = "seguimientos/{oportunidadId}/{username}",
            arguments = listOf(
                navArgument("oportunidadId") { type = NavType.LongType },
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val oportunidadId = backStackEntry.arguments?.getLong("oportunidadId") ?: 0L
            SeguimientoScreen(oportunidadId = oportunidadId, navController = navController)
        }

        composable("organizaciones") {
            OrganizacionesScreen(navController = navController)
        }

        composable("organizacion/form") {
            OrganizacionFormScreen(navController = navController)
        }

        composable(
            route = "organizacion/form/{id}",
            arguments = listOf(
                navArgument("id") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            OrganizacionFormScreen(id = id, navController = navController)
        }

        composable(
            route = "contactos/{organizacionId}",
            arguments = listOf(
                navArgument("organizacionId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val organizacionId = backStackEntry.arguments?.getLong("organizacionId") ?: 0L
            ContactosScreen(organizacionId = organizacionId, navController = navController)
        }

        composable(
            route = "contacto/form/{organizacionId}",
            arguments = listOf(
                navArgument("organizacionId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val organizacionId = backStackEntry.arguments?.getLong("organizacionId") ?: 0L
            ContactoFormScreen(organizacionId = organizacionId, navController = navController)
        }

        composable(
            route = "contacto/form/{organizacionId}/{contactoId}",
            arguments = listOf(
                navArgument("organizacionId") { type = NavType.LongType },
                navArgument("contactoId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val organizacionId = backStackEntry.arguments?.getLong("organizacionId") ?: 0L
            val contactoId = backStackEntry.arguments?.getLong("contactoId") ?: 0L
            ContactoFormScreen(
                organizacionId = organizacionId,
                contactoId = contactoId,
                navController = navController
            )
        }
    }
}
