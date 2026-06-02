package com.example.empleadosapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.empleadosapp.data.local.datastore.TokenManager
import com.example.empleadosapp.data.repository.EmpleadoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: EmpleadoRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess = _loginSuccess.asStateFlow()

    fun login(correo: String, contrasena: String) {
        // Quitamos espacios fantasmas al inicio o final provocados por el teclado predictivo
        val correoLimpio = correo.trim()
        val contrasenaLimpia = contrasena.trim()

        // Cambiamos la validación para usar los textos limpios
        if (correoLimpio.isBlank() || contrasenaLimpia.isBlank()) {
            _error.value = "Por favor ingresa todos los campos"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                //Mandamos a la API los datos perfectamente limpios
                val response = repository.realizarLogin(correoLimpio, contrasenaLimpia)

                // Guardamos token, rol y id usando la nueva función
                tokenManager.saveSession(
                    token = response.token,
                    rol = response.rol,
                    empleadoId = response.empleado_id
                )

                _loginSuccess.value = true
            } catch (e: Exception) {
                _error.value = "Credenciales incorrectas o fallo de conexión"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() { _error.value = null }
}