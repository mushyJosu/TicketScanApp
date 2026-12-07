package com.upchiapas.ticketscan.core.navigation

internal sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("registro")
    data object ClientHome : Screen("cliente")
    data object AccountantHome : Screen("contador")
    data object History : Screen("historial")
    data object Scan : Screen("escaneo")
    data object RegisterExpense : Screen("gasto")
    data object ClientProfile : Screen("cuenta-cliente")
    data object AccountantProfile : Screen("cuenta-contador")
    data object Reviews : Screen("revisiones")
    data object Links : Screen("vinculos")
    data object Contact : Screen("contacto")
    data object ExpenseDetail : Screen("detalle/{id}") {
        fun routeFor(id: Int): String = route.replace("{id}", id.toString())
    }
}
