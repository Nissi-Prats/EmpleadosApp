package com.example.empleadosapp.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AgregarEmpleadoScreen(
    viewModel: EmpleadoFormViewModel = hiltViewModel(),
    onEmpleadoAgregado: () -> Unit
) {

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var puesto by remember { mutableStateOf("") }
    var salario by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = apellido,
            onValueChange = { apellido = it },
            label = { Text("Apellido") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = puesto,
            onValueChange = { puesto = it },
            label = { Text("Puesto") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = salario,
            onValueChange = { salario = it },
            label = { Text("Salario") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                viewModel.agregarEmpleado(
                    nombre,
                    apellido,
                    puesto,
                    salario.toIntOrNull() ?: 0
                )

                onEmpleadoAgregado()
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Guardar empleado")
        }
    }
}