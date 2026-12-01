package com.example.appinduztek.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appinduztek.data.UsuarioEntity
import com.example.appinduztek.ui.components.DialogoConfirmacion
import com.example.appinduztek.ui.components.EstadoChip
import com.example.appinduztek.ui.components.MensajeAnimado
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.appinduztek.ui.components.TonoEstado
import com.example.appinduztek.viewmodel.UsuarioViewModel
import java.text.Normalizer

private fun String.sinAcentos(): String {
    val normalizado = Normalizer.normalize(this, Normalizer.Form.NFD)
    return normalizado.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase()
}

@Composable
fun ListaUsuariosScreen(
    viewModel: UsuarioViewModel,
    onVolverClick: () -> Unit,
    onRegistrarClick: () -> Unit
) {
    val usuarios by viewModel.usuarios.collectAsState()
    var busqueda by remember { mutableStateOf("") }
    var usuarioEnEdicion by remember { mutableStateOf<UsuarioEntity?>(null) }
    var usuarioAEliminar by remember { mutableStateOf<UsuarioEntity?>(null) }
    var mensaje by remember { mutableStateOf("") }
    var operacionCorrecta by remember { mutableStateOf(false) }

    val busquedaLimpia = busqueda.sinAcentos()

    val usuariosFiltrados = usuarios.filter { usuario ->
        usuario.nombre.sinAcentos().contains(busquedaLimpia) ||
                usuario.usuario.sinAcentos().contains(busquedaLimpia) ||
                usuario.rol.sinAcentos().contains(busquedaLimpia)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Usuarios registrados",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por nombre, usuario o rol") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onRegistrarClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar usuario")
            }

            MensajeAnimado(
                mensaje = mensaje,
                esExito = operacionCorrecta
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (usuariosFiltrados.isEmpty()) {
                Text(
                    text = if (busqueda.isBlank()) {
                        "No hay usuarios registrados."
                    } else {
                        "No se encontraron usuarios."
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = usuariosFiltrados,
                        key = { usuario -> usuario.id }
                    ) { usuario ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Nombre: ${usuario.nombre}")
                                Text("Usuario: ${usuario.usuario}")
                                Text("Rol: ${usuario.rol}")

                                val estaActivo = usuario.activo == true

                                Spacer(modifier = Modifier.height(6.dp))

                                // El chip anima color y texto al activar/desactivar
                                EstadoChip(
                                    texto = if (estaActivo) "Activo" else "Inactivo",
                                    tono = if (estaActivo) TonoEstado.EXITO else TonoEstado.NEUTRO
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.cambiarEstadoUsuario(usuario.id)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (estaActivo) {
                                                "Desactivar"
                                            } else {
                                                "Activar"
                                            }
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { usuarioEnEdicion = usuario },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Editar")
                                    }

                                    OutlinedButton(
                                        onClick = { usuarioAEliminar = usuario },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Eliminar")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al panel")
            }
        }
    }

    usuarioEnEdicion?.let { usuario ->
        DialogoEditarUsuario(
            usuario = usuario,
            onGuardar = { nombre, rol, clave, onError ->
                viewModel.actualizarUsuario(usuario.id, nombre, rol, clave) { ok, texto ->
                    if (ok) {
                        usuarioEnEdicion = null
                        mensaje = texto
                        operacionCorrecta = true
                    } else {
                        onError(texto)
                    }
                }
            },
            onCancelar = { usuarioEnEdicion = null }
        )
    }

    usuarioAEliminar?.let { usuario ->
        DialogoConfirmacion(
            titulo = "Eliminar usuario",
            mensaje = "¿Eliminar a ${usuario.nombre} (${usuario.usuario})?",
            onConfirmar = {
                usuarioAEliminar = null
                viewModel.eliminarUsuario(usuario.id) { ok, texto ->
                    mensaje = texto
                    operacionCorrecta = ok
                }
            },
            onCancelar = { usuarioAEliminar = null }
        )
    }
}

/**
 * Diálogo para editar nombre, rol y contraseña (UPDATE del CRUD de usuarios).
 * El nombre de usuario (login) no se cambia.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoEditarUsuario(
    usuario: UsuarioEntity,
    onGuardar: (nombre: String, rol: String, clave: String, onError: (String) -> Unit) -> Unit,
    onCancelar: () -> Unit
) {
    val roles = listOf("Administrador", "Técnico", "Supervisor")

    var nombre by remember(usuario.id) { mutableStateOf(usuario.nombre) }
    var rol by remember(usuario.id) { mutableStateOf(usuario.rol) }
    var nuevaClave by remember(usuario.id) { mutableStateOf("") }
    var menuRolAbierto by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Editar usuario: ${usuario.usuario}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; error = "" },
                    label = { Text("Nombre") },
                    singleLine = true
                )

                ExposedDropdownMenuBox(
                    expanded = menuRolAbierto,
                    onExpandedChange = { menuRolAbierto = it }
                ) {
                    OutlinedTextField(
                        value = rol,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rol") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuRolAbierto)
                        },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = menuRolAbierto,
                        onDismissRequest = { menuRolAbierto = false }
                    ) {
                        roles.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    rol = opcion
                                    menuRolAbierto = false
                                    error = ""
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nuevaClave,
                    onValueChange = { nuevaClave = it; error = "" },
                    label = { Text("Nueva contraseña (opcional)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )

                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onGuardar(nombre, rol, nuevaClave) { error = it }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
