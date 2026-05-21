package com.example.empleadosapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "empleados")
data class EmpleadoEntity(

    @PrimaryKey
    val id: Int,

    val nombre: String,

    val apellido: String,

    val puesto: String,

    val salario: Int
)