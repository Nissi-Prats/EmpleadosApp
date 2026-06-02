
package com.example.empleadosapp.data.remote.dto

data class LoginRequestDto(
    val correo: String,
    val contrasena: String
)

data class LoginResponseDto(
    val mensaje: String,
    val token: String,
    val rol: String,
    val empleado_id: Int?
)

data class EmpleadoDto(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val puesto: String,
    val salario: Int
)

data class ActualizarEmpleadoDto(
    val puesto: String,
    val salario: Int
)

