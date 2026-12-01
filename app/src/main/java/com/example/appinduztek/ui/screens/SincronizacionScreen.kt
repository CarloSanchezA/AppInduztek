package com.example.appinduztek.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appinduztek.ui.components.MensajeAnimado
import com.example.appinduztek.viewmodel.SincronizacionViewModel

/**
 * Pantalla de sincronización con el backend Spring Boot.
 * Muestra la URL del servidor, los contadores y el resultado del último intento.
 */
@Composable
fun SincronizacionScreen(
    viewModel: SincronizacionViewModel,
    onVolverClick: () -> Unit = {}
) {
    val estado by viewModel.estado.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Text(
                text = "AppInduztek",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sincronización con el servidor",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Envía los datos del teléfono al backend y descarga los cambios del servidor.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "En un teléfono físico usa la IP de tu PC en la red Wi-Fi " +
                    "(ej. http://192.168.1.10:8080/) o toca \"Detectar servidor\".",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = estado.urlBackend,
                onValueChange = viewModel::onUrlChange,
                label = { Text("URL del backend") },
                supportingText = {
                    Text("Emulador: http://10.0.2.2:8080/ · Teléfono: IP de tu PC")
                },
                singleLine = true,
                enabled = !estado.ocupado,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Atajos para el teléfono físico: primero se comprueba la URL escrita
            // y, si no responde, la app busca sola el backend en la red Wi-Fi.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::probarConexion,
                    enabled = !estado.ocupado,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Probar conexión")
                }

                OutlinedButton(
                    onClick = viewModel::detectarServidor,
                    enabled = !estado.ocupado,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Detectar servidor")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = viewModel::sincronizar,
                enabled = !estado.ocupado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estado.sincronizando) "Sincronizando..." else "Sincronizar ahora")
            }

            if (estado.ocupado) {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                }
            }

            if (estado.subidos > 0 || estado.descargados > 0) {
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Enviados: ${estado.subidos}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Recibidos: ${estado.descargados}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            MensajeAnimado(
                mensaje = estado.mensaje.orEmpty(),
                esExito = !estado.esError
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }
}
