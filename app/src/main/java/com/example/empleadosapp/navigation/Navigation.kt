package com.example.empleadosapp.navigation

sealed class Screen(val route: String) {

    object Lista : Screen("lista")

    object Agregar : Screen("agregar")
}