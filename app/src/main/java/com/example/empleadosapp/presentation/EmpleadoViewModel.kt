package com.example.empleadosapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.empleadosapp.data.local.datastore.TokenManager
import com.example.empleadosapp.data.local.entity.EmpleadoEntity
import com.example.empleadosapp.data.repository.EmpleadoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmpleadoViewModel @Inject constructor(
    private val repository: EmpleadoRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    // Expone de forma reactiva el rol del usuario conectado para la interfaz
    val userRol: StateFlow<String> = tokenManager.rol
        .map { it ?: "empleado" }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "empleado"
        )

    // Combina la DB local con la sesión actual para filtrar dinámicamente los datos en tiempo real
    val empleados: StateFlow<List<EmpleadoEntity>> = combine(
        repository.getEmpleadosLocal(),
        tokenManager.rol,
        tokenManager.empleadoId
    ) { lista, rol, id ->
        if (rol == "admin") {
            lista // El administrador tiene acceso a toda la nómina
        } else {
            lista.filter { it.id == id }// El empleado común solo puede visualizar su propio perfil
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    // Maneja los avisos de éxito en la app
    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage = _successMessage.asStateFlow()

    init {
        sincronizar()
    }

    /*fun sincronizar() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.sincronizarEmpleadosRemotos()
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Sin conexión a internet. Mostrando cache offline."
            } finally {
                _isLoading.value = false
            }
        }
    }*/

    fun sincronizar(mostrarAviso: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.sincronizarEmpleadosRemotos()
                _error.value = null

                // SI VIENE DE GUARDAR UN EMPLEADO, DISPARAMOS EL MENSAJE AQUÍ:
                if (mostrarAviso) {
                    _successMessage.value = "Empleado registrado correctamente"
                }
            } catch (e: Exception) {
                _error.value = "Sin conexión a internet. Mostrando cache offline."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun eliminarEmpleado(id: Int) {
        viewModelScope.launch {
            try {
                repository.eliminarEmpleado(id)
                //MENSAJE DE ÉXITO:
                _successMessage.value = "Empleado eliminado correctamente"
            } catch (e: Exception) {
                _error.value = "Error al intentar eliminar en el servidor"
            }
        }
    }

    fun actualizarEmpleado(id: Int, puesto: String, salario: Int) {
        viewModelScope.launch {
            try {
                repository.actualizarEmpleado(id, puesto, salario)
                repository.sincronizarEmpleadosRemotos()
                // MENSAJE DE ÉXITO:
                _successMessage.value = "Cambios guardados correctamente"
            } catch (e: Exception) {
                _error.value = "Error al actualizar en el servidor"
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            tokenManager.clearToken()
            onLoggedOut()
        }
    }

    fun clearError() { _error.value = null }

    // Limpia el mensaje una vez mostrado
    fun clearSuccessMessage() { _successMessage.value = null }
}