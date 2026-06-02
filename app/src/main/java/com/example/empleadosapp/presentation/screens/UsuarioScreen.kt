package com.example.empleadosapp.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.empleadosapp.presentation.UsuarioViewModel
import androidx.compose.material3.FabPosition

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuarioScreen(
    viewModel: UsuarioViewModel = hiltViewModel(),
    onVolver: () -> Unit
) {
    val usuarios by viewModel.usuarios.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var esEdicion by remember { mutableStateOf(false) }

    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("empleado") }
    var empleadoId by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    //ELIMINAR
    var showDeleteDialog by remember { mutableStateOf(false) }
    var correoAEliminar by remember { mutableStateOf("") }

    LaunchedEffect(error, successMessage) {
        error?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
        successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Usuarios (API)") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        floatingActionButtonPosition = FabPosition.Center, //posicion del +
        floatingActionButton = {
            FloatingActionButton(onClick = {
                correo = ""
                contrasena = ""
                rol = "empleado"
                empleadoId = ""
                esEdicion = false
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Usuario")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading && usuarios.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),//poner espacio extra
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(usuarios) { usuario ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    // Muestra el ID propio de la credencial en la Base de Datos

                                    Text(usuario.correo, style = MaterialTheme.typography.titleMedium)
                                    Text("Rol: ${usuario.rol.uppercase()}", style = MaterialTheme.typography.bodyMedium)

                                    // Quitamos el "!= 0" para que si está vinculado con 0, o cualquier número, se visualice siempre.
                                    if (usuario.empleadoId != null) {
                                        Text("ID Empleado Vinculado: ${usuario.empleadoId}", style = MaterialTheme.typography.bodySmall)
                                    } else {
                                        Text("ID Empleado Vinculado: Sin Asignar (NULL)", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Row {
                                    IconButton(onClick = {
                                        correo = usuario.correo
                                        contrasena = usuario.contrasena
                                        rol = usuario.rol
                                        empleadoId = usuario.empleadoId?.toString() ?: ""
                                        esEdicion = true
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        //  Guardamos el correo y abrimos la confirmación
                                        correoAEliminar = usuario.correo
                                        showDeleteDialog = true
                                        //viewModel.eliminarUsuario(usuario.correo)

                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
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
                title = { Text(if (esEdicion) "Modificar Usuario" else "Registrar Nuevo Usuario") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = correo,
                            onValueChange = { correo = it },
                            label = { Text("Correo Electrónico") },
                            enabled = !esEdicion,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = contrasena,
                            onValueChange = { contrasena = it },
                            label = { Text("Contraseña") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = empleadoId,
                            onValueChange = { empleadoId = it },
                            label = { Text("ID Empleado (Opcional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            Text("¿Es Administrador?")
                            Switch(
                                checked = rol == "admin",
                                onCheckedChange = { isChecked -> rol = if (isChecked) "admin" else "empleado" }
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.guardarOEditarUsuario(
                            correo, contrasena, rol,
                            empleadoId.toIntOrNull(), esEdicion
                        )
                        showDialog = false
                    }) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
                }
            )
        }

        //  Diálogo de confirmación para eliminar usuario
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("¿Eliminar credenciales?") },
                text = { Text("Se eliminará el acceso de la cuenta '$correoAEliminar'. ¿Estás seguro de continuar?") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.eliminarUsuario(correoAEliminar)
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
}