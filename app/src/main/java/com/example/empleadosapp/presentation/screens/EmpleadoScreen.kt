package com.example.empleadosapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings// Importamos el icono de engranaje
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.empleadosapp.presentation.EmpleadoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmpleadoScreen(
    onAgregarClick: () -> Unit,
    onLogoutNavigation: () -> Unit,
    onGestionarUsuariosClick: () -> Unit,// Nuevo parámetro para disparar la navegación
    viewModel: EmpleadoViewModel = hiltViewModel()
) {
    val empleados by viewModel.empleados.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // RECOLECTAMOS EL NUEVO ESTADO DE ÉXITO
    val successMessage by viewModel.successMessage.collectAsState()
    // RECOLECTAMOS EL ROL DEL USUARIO ACTUAL
    val userRol by viewModel.userRol.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDialog by remember { mutableStateOf(false) }
    var empleadoSeleccionadoId by remember { mutableStateOf(0) }
    var puestoEditado by remember { mutableStateOf("") }
    var salarioEditado by remember { mutableStateOf("") }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var idEmpleadoAEliminar by remember { mutableStateOf(0) }

    // Escucha de Errores
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    // Escucha y muestra avisos de éxito mediante el Snackbar
    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSuccessMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Empleados Coffeet") },
                actions = {
                    if (userRol == "admin") {
                        IconButton(onClick = onGestionarUsuariosClick) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Gestionar Usuarios",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    TextButton(onClick = { viewModel.logout(onLogoutNavigation) }) {
                        Text("Salir", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButtonPosition = FabPosition.Center, //centrar el (+)
        floatingActionButton = {
            // El botón de agregar (+) solo aparece si eres admin
            if (userRol == "admin") {
                FloatingActionButton(onClick = onAgregarClick) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar")
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading && empleados.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)//agregando espacio al +
                ) {
                    items(empleados, key = { it.id }) { empleado ->
                        Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    // Aquí pintamos el ID del Empleado arriba del nombre
                                    Text(
                                        text = "ID: ${empleado.id}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                    Text("${empleado.nombre} ${empleado.apellido}", style = MaterialTheme.typography.titleMedium)
                                    Text("Puesto: ${empleado.puesto}")
                                    Text("Salario: \$${empleado.salario}")
                                }
                                // Los botones de acción solo se muestran si eres admin
                                if (userRol == "admin") {
                                    Row {
                                        IconButton(onClick = {
                                            empleadoSeleccionadoId = empleado.id
                                            puestoEditado = empleado.puesto
                                            salarioEditado = empleado.salario.toString()
                                            showDialog = true
                                        }) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar")
                                        }
                                        IconButton(onClick = {
                                            // En lugar de borrar directo, guardamos el ID y abrimos la confirmación
                                            idEmpleadoAEliminar = empleado.id
                                            showDeleteDialog = true
                                        }) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Editar empleado") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = puestoEditado, onValueChange = { puestoEditado = it }, label = { Text("Puesto") })
                    OutlinedTextField(value = salarioEditado, onValueChange = { salarioEditado = it }, label = { Text("Salario") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.actualizarEmpleado(empleadoSeleccionadoId, puestoEditado, salarioEditado.toIntOrNull() ?: 0)
                    showDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
            }
        )
    }
    //Diálogo de confirmación para eliminar empleado
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("¿Eliminar empleado?") },
            text = { Text("Esta acción es permanente y no se puede deshacer. ¿Seguro que deseas eliminar a este empleado?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarEmpleado(idEmpleadoAEliminar)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Eliminar", color = MaterialTheme.colorScheme.onError) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }
}