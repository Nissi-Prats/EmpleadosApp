package com.example.empleadosapp.data.repository

import com.example.empleadosapp.data.local.dao.EmpleadoDao
import com.example.empleadosapp.data.local.entity.EmpleadoEntity
import com.example.empleadosapp.data.remote.api.EmpleadoApi
import com.example.empleadosapp.data.remote.dto.EmpleadoDto
import com.example.empleadosapp.data.remote.dto.LoginRequestDto
import com.example.empleadosapp.data.remote.dto.LoginResponseDto
import com.example.empleadosapp.data.remote.dto.ActualizarEmpleadoDto
import com.example.empleadosapp.data.remote.dto.UsuarioDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class EmpleadoRepository @Inject constructor(
    private val api: EmpleadoApi,
    private val dao: EmpleadoDao
) {

    // Fuente reactiva

    //OPERCACIONES EMPLEADOS
    fun getEmpleadosLocal(): Flow<List<EmpleadoEntity>> = dao.getEmpleados()

    suspend fun realizarLogin(correo: String, contrasena: String): LoginResponseDto {
        return api.login(LoginRequestDto(correo, contrasena))
    }

    suspend fun sincronizarEmpleadosRemotos() {
        val response = api.getEmpleados()
        val entidades = response.map {
            EmpleadoEntity(
                id = it.id,
                nombre = it.nombre,
                apellido = it.apellido,
                puesto = it.puesto,
                salario = it.salario
            )
        }
        dao.deleteAll()
        dao.insertEmpleados(entidades)
    }

    suspend fun agregarEmpleado(empleado: EmpleadoDto) {
        api.agregarEmpleado(empleado)
    }

    suspend fun eliminarEmpleado(id: Int) {
        api.eliminarEmpleado(id)
        dao.deleteEmpleado(id)
    }

    suspend fun actualizarEmpleado(id: Int, puesto: String, salario: Int) {
        val dto = ActualizarEmpleadoDto(puesto, salario)
        api.actualizarEmpleado(id, dto)
    }

    // OPERACIONES DE USUARIOS

    suspend fun obtenerUsuariosRemotos(): List<UsuarioDto> {
        return api.getUsuarios()
    }

    suspend fun crearUsuario(usuario: UsuarioDto) {
        api.registrarUsuario(usuario)
    }

    suspend fun modificarUsuario(usuario: UsuarioDto) {
        api.actualizarUsuario(usuario)
    }

    suspend fun borrarUsuario(correo: String) {
        api.eliminarUsuario(correo)
    }
}