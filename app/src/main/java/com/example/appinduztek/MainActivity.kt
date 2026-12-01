package com.example.appinduztek

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appinduztek.data.remote.ConfiguracionServidor
import com.example.appinduztek.data.remote.RetrofitClient
import com.example.appinduztek.navigation.AppNavigation
import com.example.appinduztek.ui.theme.AppInduztekTheme
import com.example.appinduztek.ui.theme.esOscuro
import com.example.appinduztek.viewmodel.ThemeViewModel

class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Recuerda la URL del backend entre sesiones (necesario en teléfono físico,
        // donde la IP de la PC cambia según la red Wi-Fi).
        ConfiguracionServidor.inicializar(this)
        RetrofitClient.cambiarUrl(ConfiguracionServidor.urlGuardada())

        setContent {
            val modoTema by themeViewModel.modoTema.collectAsStateWithLifecycle()
            val temaOscuro = modoTema.esOscuro()

            // Ajusta los íconos de la barra de estado/navegación al tema elegido
            // en la app (no solo al del sistema).
            DisposableEffect(temaOscuro) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    ) { temaOscuro },
                    navigationBarStyle = SystemBarStyle.auto(
                        LIGHT_SCRIM,
                        DARK_SCRIM
                    ) { temaOscuro }
                )
                onDispose { }
            }

            AppInduztekTheme(darkTheme = temaOscuro) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // safeDrawingPadding evita que el contenido quede bajo la
                    // barra de estado, la de navegación o el teclado.
                    AppNavigation(
                        modoTema = modoTema,
                        onCambiarModoTema = themeViewModel::cambiarModo,
                        modifier = Modifier.safeDrawingPadding()
                    )
                }
            }
        }
    }

    private companion object {
        // Mismos scrims que usa androidx.activity por defecto.
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
