package com.example.empleadosapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.empleadosapp.data.local.datastore.TokenManager
import com.example.empleadosapp.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            // Leemos el primer valor que tenga el DataStore
            val token = tokenManager.token.first()
            if (!token.isNullOrEmpty()) {
                _startDestination.value = Screen.Lista.route // Ya está logueado -> Va a la lista
            } else {
                _startDestination.value = Screen.Login.route // No hay sesión -> Login
            }
        }
    }
}