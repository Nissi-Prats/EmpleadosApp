package com.example.empleadosapp.data.remote.api

import com.example.empleadosapp.data.remote.dto.EmpleadoDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface EmpleadoApi {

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
}