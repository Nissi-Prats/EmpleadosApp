package com.example.empleadosapp.data.repository

import com.example.empleadosapp.data.local.dao.EmpleadoDao
import com.example.empleadosapp.data.local.entity.EmpleadoEntity
import com.example.empleadosapp.data.remote.api.EmpleadoApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.example.empleadosapp.data.remote.dto.EmpleadoDto

class EmpleadoRepository @Inject constructor(
    private val api: EmpleadoApi,
    private val dao: EmpleadoDao
) {

    suspend fun getEmpleados(): List<EmpleadoEntity> {

        return withContext(Dispatchers.IO) {

            try {

                val response = api.getEmpleados()

                val empleados = response.map {

                    EmpleadoEntity(
                        id = it.id,
                        nombre = it.nombre,
                        apellido = it.apellido,
                        puesto = it.puesto,
                        salario = it.salario
                    )
                }

                dao.deleteAll()

                dao.insertEmpleados(empleados)

                empleados

            } catch (e: Exception) {

                dao.getEmpleados()
            }
        }
    }

    suspend fun agregarEmpleado(
        empleado: EmpleadoDto
    ) {

        api.agregarEmpleado(empleado)
    }

    suspend fun eliminarEmpleado(
        id: Int
    ) {

        api.eliminarEmpleado(id)

        dao.deleteEmpleado(id)
    }
}