package com.example.empleadosapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.empleadosapp.navigation.Screen
import com.example.empleadosapp.presentation.MainViewModel
import com.example.empleadosapp.presentation.EmpleadoViewModel // Importamos el ViewModel de la Lista
import com.example.empleadosapp.presentation.screens.AgregarEmpleadoScreen
import com.example.empleadosapp.presentation.screens.EmpleadoScreen
import com.example.empleadosapp.presentation.screens.LoginScreen
import com.example.empleadosapp.presentation.screens.UsuarioScreen // Importamos la nueva pantalla
import com.example.empleadosapp.ui.theme.EmpleadosAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EmpleadosAppTheme {
                val navController = rememberNavController()
                // Inyectamos el nuevo ViewModel de arranque
                val mainViewModel: MainViewModel = hiltViewModel()
                val startDestination by mainViewModel.startDestination.collectAsState()

                //INYECTAMOS AQUÍ EL VIEWMODEL DE LA LISTA CENTRALIZADO
                val empleadoViewModel: EmpleadoViewModel = hiltViewModel()
                // Esperamos a que DataStore nos diga a dónde ir para no mostrar parpadeos
                if (startDestination != null) {
                    NavHost(
                        navController = navController,
                        startDestination = startDestination!! // Ahora es dinámico gracias a DataStore
                    ) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(Screen.Lista.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Screen.Lista.route) {
                            EmpleadoScreen(
                                onAgregarClick = { navController.navigate(Screen.Agregar.route) },
                                onLogoutNavigation = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Lista.route) { inclusive = true }
                                    }
                                },
                                // Conectamos el callback para abrir la gestión de usuarios de la API
                                onGestionarUsuariosClick = { navController.navigate(Screen.Usuarios.route) },
                                viewModel = empleadoViewModel //Le pasamos la misma instancia compartida
                            )
                        }
                        // CRUD DE USUARIOS
                        composable(Screen.Agregar.route) {
                            AgregarEmpleadoScreen {
                                // Antes de volver, forzamos el refresco con aviso de éxito
                                empleadoViewModel.sincronizar(mostrarAviso = true)
                                navController.popBackStack()
                            }
                        }

                        composable(Screen.Usuarios.route) {
                            UsuarioScreen(
                                onVolver = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                } else {
                    // Pantalla de carga limpia mientras lee el DataStore al abrir la app
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}