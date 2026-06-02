package com.example.empleadosapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.empleadosapp.data.local.entity.EmpleadoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmpleadoDao {//emplados

    @Query("SELECT * FROM empleados ORDER BY id DESC")
    fun getEmpleados(): Flow<List<EmpleadoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmpleados(empleados: List<EmpleadoEntity>)

    @Query("DELETE FROM empleados")
    suspend fun deleteAll()

    @Query("DELETE FROM empleados WHERE id = :id")
    suspend fun deleteEmpleado(id: Int)
}