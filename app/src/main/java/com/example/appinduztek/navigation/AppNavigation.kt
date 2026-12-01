package com.example.appinduztek.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.appinduztek.ui.theme.ThemeMode
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.appinduztek.data.AppDatabase
import com.example.appinduztek.ui.screens.AdminScreen
import com.example.appinduztek.ui.screens.DetallePruebaScreen
import com.example.appinduztek.ui.screens.HistorialPruebasScreen
import com.example.appinduztek.ui.screens.ListaUsuariosScreen
import com.example.appinduztek.ui.screens.LoginScreen
import com.example.appinduztek.ui.screens.MedicionScreen
import com.example.appinduztek.ui.screens.ProtocolosScreen
import com.example.appinduztek.ui.screens.PruebasScreen
import com.example.appinduztek.ui.screens.RegistroUsuarioScreen
import com.example.appinduztek.ui.screens.SincronizacionScreen
import com.example.appinduztek.ui.screens.TecnicoScreen
import com.example.appinduztek.viewmodel.PruebaViewModel
import com.example.appinduztek.viewmodel.ProtocoloViewModel
import com.example.appinduztek.viewmodel.SincronizacionViewModel
import com.example.appinduztek.viewmodel.UsuarioViewModel
import com.example.appinduztek.viewmodel.AppViewModelFactory

@Composable
fun AppNavigation(
    modoTema: ThemeMode = ThemeMode.SISTEMA,
    onCambiarModoTema: (ThemeMode) -> Unit = {},
    modifier: Modifier = Modifier
) {

    val navController = rememberNavController()

    val context = LocalContext.current
    val database = remember { AppDatabase.obtenerInstancia(context) }
    val factory = remember { AppViewModelFactory(database, context.applicationContext) }

    // ViewModels compartidos, todos conectados a Room
    val usuarioViewModel: UsuarioViewModel = viewModel(factory = factory)
    val pruebaViewModel: PruebaViewModel = viewModel(factory = factory)
    val protocoloViewModel: ProtocoloViewModel = viewModel(factory = factory)
    val sincronizacionViewModel: SincronizacionViewModel = viewModel(factory = factory)

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier,
        // Transiciones animadas entre pantallas (ver NavTransitions.kt)
        enterTransition = entradaAvanzar,
        exitTransition = salidaAvanzar,
        popEnterTransition = entradaVolver,
        popExitTransition = salidaVolver
    ) {

        // 1. Inicio de sesión
        composable("login") {
            LoginScreen(
                usuarioViewModel = usuarioViewModel,
                modoTema = modoTema,
                onCambiarModoTema = onCambiarModoTema,
                onLoginClick = { rol, nombreTecnico ->
                    when {
                        rol.equals("Administrador", ignoreCase = true) -> {
                            navController.navigate("admin") {
                                popUpTo("login") {
                                    inclusive = true
                                }
                            }
                        }

                        rol.equals("Técnico", ignoreCase = true) ||
                                rol.equals("Tecnico", ignoreCase = true) -> {
                            navController.navigate("tecnico/$nombreTecnico") {
                                popUpTo("login") {
                                    inclusive = true
                                }
                            }
                        }
                    }
                }
            )
        }

        // 2. Panel de administración
        composable("admin") {
            AdminScreen(
                modoTema = modoTema,
                onCambiarModoTema = onCambiarModoTema,
                onUsuariosClick = {
                    navController.navigate("usuarios")
                },
                onProtocolosClick = {
                    navController.navigate("protocolos")
                },
                onPruebasClick = {
                    // Formulario vacío para crear una prueba nueva
                    pruebaViewModel.limpiarFormulario()
                    navController.navigate("pruebas")
                },
                onHistorialClick = {
                    navController.navigate("historial")
                },
                onSincronizarClick = {
                    navController.navigate("sincronizacion")
                },
                onCerrarSesionClick = {
                    navController.navigate("login") {
                        popUpTo("admin") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // 3. Lista de usuarios registrados
        composable("usuarios") {
            ListaUsuariosScreen(
                viewModel = usuarioViewModel,
                onVolverClick = {
                    navController.popBackStack()
                },
                onRegistrarClick = {
                    navController.navigate("registrarUsuario")
                }
            )
        }

        // 4. Registrar usuarios
        composable("registrarUsuario") {
            RegistroUsuarioScreen(
                viewModel = usuarioViewModel,
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // 5. Gestión de protocolos
        composable("protocolos") {
            ProtocolosScreen(
                viewModel = protocoloViewModel,
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // 6. Crear y asignar pruebas
        composable("pruebas") {
            PruebasScreen(
                viewModel = pruebaViewModel,
                usuarioViewModel = usuarioViewModel,
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // 7. Historial de pruebas
        composable("historial") {
            HistorialPruebasScreen(
                viewModel = pruebaViewModel,
                onVolverClick = {
                    navController.popBackStack()
                },
                onVerDetalleClick = { idPrueba ->
                    navController.navigate("detalle/$idPrueba")
                }
            )
        }

        // 7b. Sincronización con el backend Spring Boot
        composable("sincronizacion") {
            SincronizacionScreen(
                viewModel = sincronizacionViewModel,
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // 8. Panel del técnico (recibe el nombre o usuario dinámicamente)
        composable(
            route = "tecnico/{nombreTecnico}",
            arguments = listOf(
                navArgument("nombreTecnico") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val nombreTecnico = backStackEntry.arguments
                ?.getString("nombreTecnico") ?: "Técnico"

            TecnicoScreen(
                nombreTecnico = nombreTecnico,
                viewModel = pruebaViewModel,
                modoTema = modoTema,
                onCambiarModoTema = onCambiarModoTema,
                onRealizarMedicionClick = { idPrueba ->
                    navController.navigate("mediciones/$idPrueba")
                },
                onSincronizarClick = {
                    navController.navigate("sincronizacion")
                },
                onCerrarSesionClick = {
                    navController.navigate("login") {
                        popUpTo("tecnico/$nombreTecnico") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // 9. Registrar mediciones
        composable(
            route = "mediciones/{idPrueba}",
            arguments = listOf(
                navArgument("idPrueba") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val idPrueba = backStackEntry.arguments
                ?.getInt("idPrueba") ?: 0

            MedicionScreen(
                idPrueba = idPrueba,
                viewModel = pruebaViewModel,
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // 10. Detalle de una prueba
        composable(
            route = "detalle/{idPrueba}",
            arguments = listOf(
                navArgument("idPrueba") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val idPrueba = backStackEntry.arguments
                ?.getInt("idPrueba") ?: 0

            DetallePruebaScreen(
                idPrueba = idPrueba,
                viewModel = pruebaViewModel,
                onAgregarMedicionClick = {
                    navController.navigate("mediciones/$idPrueba")
                },
                onEditarPruebaClick = {
                    pruebaViewModel.seleccionarPrueba(idPrueba)
                    navController.navigate("pruebas")
                },
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}