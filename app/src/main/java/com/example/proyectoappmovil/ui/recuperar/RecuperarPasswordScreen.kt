package com.example.proyectoappmovil.ui.recuperar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.proyectoappmovil.ui.theme.AppButton
import com.example.proyectoappmovil.ui.theme.AppCard
import com.example.proyectoappmovil.ui.theme.AppTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarPasswordScreen(
    navController: NavController,
    vm: RecuperarPasswordViewModel = viewModel(factory = RecuperarPasswordViewModel.Factory())
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showPass by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Recuperar contraseña",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            Text(
                text = "Código de demostración: 123456",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AppTextField(
                        value = state.username,
                        onValueChange = vm::onUsernameChange,
                        label = "Usuario",
                        modifier = Modifier.fillMaxWidth(),
                        isError = state.error != null,
                        errorText = state.error
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AppTextField(
                        value = state.codigo,
                        onValueChange = vm::onCodigoChange,
                        label = "Código de recuperación",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AppTextField(
                        value = state.nuevaPassword,
                        onValueChange = vm::onNuevaPasswordChange,
                        label = "Nueva contraseña",
                        isError = state.error != null,
                        errorText = state.error,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(onClick = { showPass = !showPass }) {
                                Text(
                                    text = if (showPass) "Ocultar" else "Ver",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
                        visualTransformation = if (showPass) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        AppButton(
                            onClick = {
                                vm.recuperar {
                                    navController.navigate("login") {
                                        popUpTo("login") { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            text = "Restablecer",
                            loading = state.isLoading,
                            enabled = !state.isLoading
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.exito) {
                        Text(
                            text = "Contraseña actualizada correctamente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    TextButton(
                        onClick = { navController.navigate("login") { popUpTo("login") { inclusive = true } } }
                    ) {
                        Text("Volver al inicio de sesión")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecuperarPasswordScreenPreview() {
    RecuperarPasswordScreen(navController = rememberNavController())
}
