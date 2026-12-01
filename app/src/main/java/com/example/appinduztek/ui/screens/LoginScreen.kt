package com.example.appinduztek.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import com.example.appinduztek.ui.components.AparicionAnimada
import com.example.appinduztek.ui.components.SelectorTema
import com.example.appinduztek.ui.theme.ThemeMode
import com.example.appinduztek.viewmodel.LoginViewModel
import com.example.appinduztek.viewmodel.UsuarioViewModel

@Composable
fun LoginScreen(
    usuarioViewModel: UsuarioViewModel,
    onLoginClick: (String, String) -> Unit, // Recibe (rol, nombreOUsuario)
    modoTema: ThemeMode = ThemeMode.SISTEMA,
    onCambiarModoTema: (ThemeMode) -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    var claveVisible by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            SelectorTema(
                modoActual = modoTema,
                onCambiarModo = onCambiarModoTema,
                modifier = Modifier.align(Alignment.End)
            )

            Spacer(modifier = Modifier.height(8.dp))

            AparicionAnimada(indice = 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "AppInduztek",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Ingeniería SpA",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Gestión de protocolos de pruebas eléctricas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            AparicionAnimada(indice = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Iniciar sesión",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Accede con tu cuenta para registrar pruebas eléctricas.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Campo de usuario
                        OutlinedTextField(
                            value = estado.usuario,
                            onValueChange = viewModel::onUsuarioChange,
                            label = {
                                Text("Usuario")
                            },
                            singleLine = true,
                            isError = estado.errorUsuario != null,
                            supportingText = {
                                estado.errorUsuario?.let {
                                    Text(it)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Campo de contraseña con toggle Ver/Ocultar
                        OutlinedTextField(
                            value = estado.clave,
                            onValueChange = viewModel::onClaveChange,
                            label = {
                                Text("Contraseña")
                            },
                            singleLine = true,
                            visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                TextButton(onClick = { claveVisible = !claveVisible }) {
                                    Text(
                                        text = if (claveVisible) "Ocultar" else "Ver",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            },
                            isError = estado.errorClave != null,
                            supportingText = {
                                estado.errorClave?.let {
                                    Text(it)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Botón de ingreso
                        Button(
                            onClick = {
                                viewModel.autenticar(usuarioViewModel) { usuarioAutenticado ->
                                    if (usuarioAutenticado != null) {
                                        val identificador = if (usuarioAutenticado.nombre.isNotBlank()) {
                                            usuarioAutenticado.nombre
                                        } else {
                                            usuarioAutenticado.usuario
                                        }
                                        onLoginClick(usuarioAutenticado.rol, identificador)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Ingresar",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Error de autenticación (aparece/desaparece animado)
                        AnimatedVisibility(
                            visible = estado.mensajeError != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Text(
                                text = estado.mensajeError.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = {
                                // Funcionalidad pendiente
                            }
                        ) {
                            Text("¿Olvidaste tu contraseña?")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Credenciales de administrador",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Usuario: admin",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Contraseña: Admin1234",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}