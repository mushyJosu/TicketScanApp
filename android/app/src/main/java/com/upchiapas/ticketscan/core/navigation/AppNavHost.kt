package com.upchiapas.ticketscan.core.navigation


import androidx.activity.compose.BackHandler
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.presentation.screens.AuthPage
import com.upchiapas.ticketscan.features.auth.presentation.screens.LoginScreen
import com.upchiapas.ticketscan.features.auth.presentation.screens.ProfileScreen
import com.upchiapas.ticketscan.features.auth.presentation.screens.RegisterScreen
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.ticketscan.features.expenses.presentation.screens.RegisterExpenseScreen
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.RegisterExpenseViewModel

@Composable
fun AppNavHost(state: LoginUiState, viewModel: LoginViewModel) {
    if (state.restoring) {
        AuthPage { Text("Restaurando sesión…") }
        return
    }

    val profile = state.profile
    if (profile == null) {
        val navController = rememberNavController()
        LaunchedEffect(state.registered) {
            if (state.registered) {
                navController.popBackStack("login", inclusive = false)
                viewModel.consumeRegistration()
            }
        }
        NavHost(navController, startDestination = "login") {
            composable("login") {
                LoginScreen(state, viewModel::login) {
                    viewModel.clearFeedback()
                    navController.navigate("registro")
                }
            }
            composable("registro") {
                val back: () -> Unit = {
                    viewModel.clearFeedback()
                    navController.popBackStack()
                }
                BackHandler { if (!state.loading) back() }
                RegisterScreen(state, viewModel::register, back)
            }
        }
    } else {
        key(profile.id, profile.role) {
            val navController = rememberNavController()
            val home = when (profile.role) {
                UserRole.CLIENTE -> "cliente"
                UserRole.CONTADOR -> "contador"
            }
            NavHost(navController, startDestination = home) {
                composable("cliente") {
                    AuthPage {
                        Text(profile.name)
                        Button(onClick = { navController.navigate("gasto") }) { Text("Registrar gasto") }
                        Button(onClick = viewModel::logout, enabled = !state.loading) { Text("Cerrar sesión") }
                    }
                }
                composable("gasto") {
                    val expense: RegisterExpenseViewModel = hiltViewModel()
                    val form by expense.state.collectAsStateWithLifecycle()
                    val back: () -> Unit = { navController.popBackStack() }
                    LaunchedEffect(form.savedMonth) {
                        if (form.savedMonth != null) back()
                    }
                    BackHandler(enabled = form.saving) {}
                    RegisterExpenseScreen(form, expense::submit, back)
                }
                composable("contador") { ProfileScreen("Inicio de Contador", profile, state, viewModel::logout) }
            }
        }
    }
}
