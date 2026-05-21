package com.example.empleadosapp.di

import android.content.Context
import androidx.room.Room
import com.example.empleadosapp.data.local.dao.EmpleadoDao
import com.example.empleadosapp.data.local.database.EmpleadoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): EmpleadoDatabase {

        return Room.databaseBuilder(
            context,
            EmpleadoDatabase::class.java,
            "empleados_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideEmpleadoDao(
        database: EmpleadoDatabase
    ): EmpleadoDao {

        return database.empleadoDao()
    }
}