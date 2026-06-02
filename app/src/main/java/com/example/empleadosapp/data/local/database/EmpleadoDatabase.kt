package com.example.empleadosapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.empleadosapp.data.local.dao.EmpleadoDao
import com.example.empleadosapp.data.local.entity.EmpleadoEntity

@Database(entities = [EmpleadoEntity::class], version = 1, exportSchema = false)
abstract class EmpleadoDatabase : RoomDatabase() {
    abstract fun empleadoDao(): EmpleadoDao
}