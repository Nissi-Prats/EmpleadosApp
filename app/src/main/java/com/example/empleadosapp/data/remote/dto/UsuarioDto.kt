package com.example.empleadosapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UsuarioDto(
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("empleado_id") val empleadoId: Int? = null
)