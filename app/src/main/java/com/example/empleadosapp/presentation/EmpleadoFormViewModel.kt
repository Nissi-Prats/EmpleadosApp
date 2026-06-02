
    package com.example.empleadosapp.presentation

    import androidx.lifecycle.ViewModel
    import androidx.lifecycle.viewModelScope
    import com.example.empleadosapp.data.remote.dto.EmpleadoDto
    import com.example.empleadosapp.data.remote.dto.UsuarioDto
    import com.example.empleadosapp.data.repository.EmpleadoRepository
    import dagger.hilt.android.lifecycle.HiltViewModel
    import kotlinx.coroutines.flow.MutableStateFlow
    import kotlinx.coroutines.flow.asStateFlow
    import kotlinx.coroutines.launch
    import javax.inject.Inject

    @HiltViewModel
    class EmpleadoFormViewModel @Inject constructor(
        private val repository: EmpleadoRepository
    ) : ViewModel() {

        private val _isSaved = MutableStateFlow(false)
        val isSaved = _isSaved.asStateFlow()

        private val _error = MutableStateFlow<String?>(null)
        val error = _error.asStateFlow()

        fun agregarEmpleadoYUsuario(//para agregar empleados
            nombre: String, apellido: String, puesto: String, salario: Int,
            correo: String, contrasena: String, rol: String
        ) {
            if (nombre.isBlank() || apellido.isBlank() || puesto.isBlank() || salario <= 0 || correo.isBlank() || contrasena.isBlank()) {
                _error.value = "Por favor, completa todos los campos"
                return
            }

            viewModelScope.launch {
                try {
                    // Mandamos los datos a la tabla de empleados en Go (ID se genera automáticamente en el Servidor)
                    val empleado = EmpleadoDto(id = 0, nombre = nombre, apellido = apellido, puesto = puesto, salario = salario)
                    repository.agregarEmpleado(empleado)

                    // Creamos el objeto UsuarioDto con el rol estricto de "empleado".
                    // Pasamos null en empleadoId temporalmente para saltarnos el conflicto de asincronía.
                    val nuevoUsuario = UsuarioDto(
                        correo = correo,
                        contrasena = contrasena,
                        rol = "empleado", // Mantiene el rol restrictivo para que no sea Administrador
                        empleadoId = null  // Se deja listo para asignarse numéricamente en la gestión de usuarios
                    )

                    // Guardamos las credenciales en la tabla de usuarios de Go
                    repository.crearUsuario(nuevoUsuario)

                    // Sincronizamos la base de datos para actualizar la pantalla principal
                    repository.sincronizarEmpleadosRemotos()
                    _isSaved.value = true
                } catch (e: Exception) {
                    _error.value = "Error al procesar el registro en el servidor"
                }
            }
        }

        fun clearError() { _error.value = null }
    }

