package com.example.empleadosapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.*
import com.example.empleadosapp.navigation.Screen
import com.example.empleadosapp.presentation.AgregarEmpleadoScreen
import com.example.empleadosapp.presentation.EmpleadoViewModel
import com.example.empleadosapp.ui.theme.EmpleadosAppTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.IconButton

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            EmpleadosAppTheme {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Screen.Lista.route
                ) {

                    composable(Screen.Lista.route) {

                        EmpleadoScreen(
                            onAgregarClick = {
                                navController.navigate(Screen.Agregar.route)
                            }
                        )
                    }

                    composable(Screen.Agregar.route) {

                        AgregarEmpleadoScreen {

                            navController.popBackStack()

                            navController.navigate(Screen.Lista.route) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmpleadoScreen(
    onAgregarClick: () -> Unit,
    viewModel: EmpleadoViewModel = hiltViewModel()
) {

    val empleados by viewModel.empleados.collectAsState()

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(
                onClick = onAgregarClick
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar"
                )
            }
        }

    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            items(empleados) { empleado ->

                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxSize()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "${empleado.nombre} ${empleado.apellido}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(text = empleado.puesto)

                        Text(text = "$${empleado.salario}")

                        IconButton(
                            onClick = {

                                viewModel.eliminarEmpleado(
                                    empleado.id
                                )
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar"
                            )
                        }
                    }
                }
            }
        }
    }
}