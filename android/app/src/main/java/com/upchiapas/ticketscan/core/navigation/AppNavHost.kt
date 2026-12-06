package com.upchiapas.ticketscan.core.navigation

import android.net.ConnectivityManager

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.upchiapas.ticketscan.core.network.networkConnections
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.presentation.screens.AuthPage
import com.upchiapas.ticketscan.features.auth.presentation.screens.LoginScreen
import com.upchiapas.ticketscan.features.auth.presentation.screens.ProfileScreen
import com.upchiapas.ticketscan.features.auth.presentation.screens.RegisterScreen
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.ticketscan.features.expenses.presentation.screens.RegisterExpenseScreen
import com.upchiapas.ticketscan.features.expenses.presentation.screens.DashboardScreen
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.DashboardViewModel
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.RegisterExpenseViewModel
import java.time.YearMonth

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
                composable("cliente") { entry ->
                    val dashboard: DashboardViewModel = hiltViewModel()
                    val overview by dashboard.state.collectAsStateWithLifecycle()
                    val context = LocalContext.current
                    LaunchedEffect(dashboard, context) {
                        context.getSystemService(ConnectivityManager::class.java)
                            ?.networkConnections()?.collect {
                                if (dashboard.state.value.offline) dashboard.refresh()
                            }
                    }
                    val savedMonth by entry.savedStateHandle
                        .getStateFlow<String?>("savedExpenseMonth", null)
                        .collectAsStateWithLifecycle()
                    LaunchedEffect(savedMonth) {
                        savedMonth?.let {
                            dashboard.showMonth(YearMonth.parse(it))
                            entry.savedStateHandle["savedExpenseMonth"] = null
                        }
                    }
                    DashboardScreen(
                        name = profile.name,
                        state = overview,
                        onMonth = dashboard::showMonth,
                        onRefresh = dashboard::refresh,
                        onRegister = { navController.navigate("gasto") },
                        onAccount = { navController.navigate("cuenta-cliente") },
                    )
                }
                composable("gasto") {
                    val expense: RegisterExpenseViewModel = hiltViewModel()
                    val form by expense.state.collectAsStateWithLifecycle()
                    val back: () -> Unit = { navController.popBackStack() }
                    LaunchedEffect(form.savedMonth) {
                        form.savedMonth?.let { month ->
                            navController.previousBackStackEntry
                                ?.savedStateHandle?.set("savedExpenseMonth", month.toString())
                            back()
                        }
                    }
                    BackHandler(enabled = form.saving) {}
                    RegisterExpenseScreen(form, expense::submit, back)
                }
                composable("cuenta-cliente") { ProfileScreen("Cuenta", profile, state, viewModel::logout) }
                composable("contador") { ProfileScreen("Inicio de Contador", profile, state, viewModel::logout) }
            }
        }
    }
}
