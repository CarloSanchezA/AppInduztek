package com.example.appinduztek.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import com.example.appinduztek.ui.components.AparicionAnimada
import com.example.appinduztek.ui.components.SelectorTema
import com.example.appinduztek.ui.theme.ThemeMode

@Composable
fun AdminScreen(
    onUsuariosClick: () -> Unit,
    onProtocolosClick: () -> Unit,
    onPruebasClick: () -> Unit,
    onHistorialClick: () -> Unit,
    onCerrarSesionClick: () -> Unit,
    onSincronizarClick: () -> Unit = {},
    modoTema: ThemeMode = ThemeMode.SISTEMA,
    onCambiarModoTema: (ThemeMode) -> Unit = {}
) {
    val opciones = listOf(
        "Registrar y gestionar usuarios" to onUsuariosClick,
        "Gestionar protocolos" to onProtocolosClick,
        "Crear y asignar pruebas" to onPruebasClick,
        "Historial de pruebas" to onHistorialClick,
        "Sincronizar con el servidor" to onSincronizarClick
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {

            SelectorTema(
                modoActual = modoTema,
                onCambiarModo = onCambiarModoTema,
                modifier = Modifier.align(Alignment.End)
            )

            Spacer(modifier = Modifier.height(8.dp))

            AparicionAnimada(indice = 0) {
                Column {
                    Text(
                        text = "AppInduztek",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Panel de administración",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Gestiona los usuarios, protocolos y pruebas eléctricas.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Botones del menú con entrada escalonada
            opciones.forEachIndexed { indice, (titulo, accion) ->
                AparicionAnimada(indice = indice + 1) {
                    Button(
                        onClick = accion,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(titulo)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onCerrarSesionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}