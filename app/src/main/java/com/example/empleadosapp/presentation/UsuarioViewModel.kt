package com.example.empleadosapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.empleadosapp.data.remote.dto.UsuarioDto
import com.example.empleadosapp.data.repository.EmpleadoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val repository: EmpleadoRepository
) : ViewModel() {

    private val _usuarios = MutableStateFlow<List<UsuarioDto>>(emptyList())
    val usuarios = _usuarios.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage = _successMessage.asStateFlow()

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _usuarios.value = repository.obtenerUsuariosRemotos()
            } catch (e: Exception) {
                _error.value = "Error al cargar la lista de usuarios"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun guardarOEditarUsuario(correo: String, contrasena: String, rol: String, empId: Int?, esEdicion: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val usuario = UsuarioDto(correo, contrasena, rol, if (empId == 0) null else empId)
                if (esEdicion) {
                    repository.modificarUsuario(usuario)
                    _successMessage.value = "Usuario actualizado correctamente"
                } else {
                    repository.crearUsuario(usuario)
                    _successMessage.value = "Usuario creado correctamente"
                }
                cargarUsuarios()
            } catch (e: Exception) {
                _error.value = "Error al procesar la solicitud en el servidor"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun eliminarUsuario(correo: String) {
        viewModelScope.launch {
            try {
                repository.borrarUsuario(correo)
                _successMessage.value = "Usuario eliminado con éxito"
                cargarUsuarios()
            } catch (e: Exception) {
                _error.value = "No puedes eliminar tu propia cuenta o hubo un error de red"
            }
        }
    }

    fun clearMessages() {
        _error.value = null
        _successMessage.value = null
    }
}