package com.example.empleadosapp.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "auth_preferences")

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val ROL_KEY = stringPreferencesKey("user_rol")
        private val EMPLEADO_ID_KEY = intPreferencesKey("user_empleado_id")
    }

    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }

    // Flujos para leer el Rol y el ID del usuario logueado
    val rol: Flow<String?> = context.dataStore.data.map { it[ROL_KEY] }
    val empleadoId: Flow<Int?> = context.dataStore.data.map { it[EMPLEADO_ID_KEY] }

    // Guardamos toda la sesión junta
    suspend fun saveSession(token: String, rol: String, empleadoId: Int?) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[ROL_KEY] = rol
            if (empleadoId != null) {
                preferences[EMPLEADO_ID_KEY] = empleadoId
            } else {
                preferences.remove(EMPLEADO_ID_KEY)
            }
        }
    }

    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}