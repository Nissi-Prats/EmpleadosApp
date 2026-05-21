package com.example.empleadosapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.empleadosapp.data.remote.dto.EmpleadoDto
import com.example.empleadosapp.data.repository.EmpleadoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmpleadoFormViewModel @Inject constructor(
    private val repository: EmpleadoRepository
) : ViewModel() {

    fun agregarEmpleado(
        nombre: String,
        apellido: String,
        puesto: String,
        salario: Int
    ) {

        viewModelScope.launch {

            val empleado = EmpleadoDto(
                id = 0,
                nombre = nombre,
                apellido = apellido,
                puesto = puesto,
                salario = salario
            )

            repository.agregarEmpleado(empleado)
        }
    }
}