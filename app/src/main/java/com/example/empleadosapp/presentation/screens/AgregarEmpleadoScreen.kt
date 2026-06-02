package com.example.empleadosapp.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.empleadosapp.presentation.EmpleadoFormViewModel

@Composable
fun AgregarEmpleadoScreen(
    viewModel: EmpleadoFormViewModel = hiltViewModel(),
    onEmpleadoAgregado: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var puesto by remember { mutableStateOf("") }
    var salario by remember { mutableStateOf("") }

    // Nuevos campos de Usuario
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("empleado") }

    val isSaved by viewModel.isSaved.collectAsState()
    val error by viewModel.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(isSaved) {
        if (isSaved) onEmpleadoAgregado()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Datos del Personal", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = apellido, onValueChange = { apellido = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = puesto, onValueChange = { puesto = it }, label = { Text("Puesto") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = salario, onValueChange = { salario = it }, label = { Text("Salario") }, modifier = Modifier.fillMaxWidth())

            HorizontalDivider()
            Text("Credenciales de Acceso (API)", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo Electrónico") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = contrasena, onValueChange = { contrasena = it }, label = { Text("Contraseña de Acceso") }, modifier = Modifier.fillMaxWidth())

            // Selector de Rol simple de tipo Switch/Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("¿Es Administrador?")
                Switch(
                    checked = rol == "admin",
                    onCheckedChange = { isChecked -> rol = if (isChecked) "admin" else "empleado" }
                )
            }

            Button(
                onClick = {
                    viewModel.agregarEmpleadoYUsuario(
                        nombre, apellido, puesto, salario.toIntOrNull() ?: 0,
                        correo, contrasena, rol = "empleado"

                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar Empleado y Credenciales") }
        }
    }
}