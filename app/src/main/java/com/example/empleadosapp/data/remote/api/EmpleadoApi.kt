package com.example.empleadosapp.data.remote.api

import com.example.empleadosapp.data.remote.dto.*
import retrofit2.http.*

interface EmpleadoApi {
    //CRUD EMPLEADOS
    @POST("login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): LoginResponseDto

    @GET("empleados")
    suspend fun getEmpleados(): List<EmpleadoDto>

    @POST("empleados")
    suspend fun agregarEmpleado(
        @Body empleado: EmpleadoDto
    )

    @DELETE("empleados/{id}")
    suspend fun eliminarEmpleado(
        @Path("id") id: Int
    )

    @PUT("empleados/{id}")
    suspend fun actualizarEmpleado(
        @Path("id") id: Int,
        @Body empleado: ActualizarEmpleadoDto
    )

    // CRUD DE USUARIOS

    @GET("usuarios")
    suspend fun getUsuarios(): List<UsuarioDto>

    @POST("register")
    suspend fun registrarUsuario(
        @Body usuario: UsuarioDto
    )

    @PUT("usuarios")
    suspend fun actualizarUsuario(
        @Body usuario: UsuarioDto
    )

    @DELETE("usuarios")
    suspend fun eliminarUsuario(
        @Query("correo") correo: String
    )
}