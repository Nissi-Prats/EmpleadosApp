package com.example.empleadosapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.empleadosapp.data.local.entity.EmpleadoEntity
import com.example.empleadosapp.data.repository.EmpleadoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class EmpleadoViewModel @Inject constructor(
    private val repository: EmpleadoRepository
) : ViewModel() {

    private val _empleados =
        MutableStateFlow<List<EmpleadoEntity>>(emptyList())

    val empleados: StateFlow<List<EmpleadoEntity>> = _empleados

    init {
        getEmpleados()
    }

     fun getEmpleados() {

        viewModelScope.launch {

            _empleados.value = repository.getEmpleados()
        }
    }

    fun eliminarEmpleado(
        id: Int
    ) {

        viewModelScope.launch {

            repository.eliminarEmpleado(id)

            getEmpleados()
        }
    }
}