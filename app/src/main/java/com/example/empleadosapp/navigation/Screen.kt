package com.example.empleadosapp.navigation

sealed class Screen(val route: String) {
    //PANTALLAS APP
    object Login : Screen("login")
    object Lista : Screen("lista")
    object Agregar : Screen("agregar")

    object Usuarios : Screen("usuarios")
}