package com.upchiapas.ticketscan.core.navigation

import android.net.ConnectivityManager

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import com.upchiapas.ticketscan.core.notifications.NotificationRoute
import com.upchiapas.ticketscan.features.scan.presentation.TicketScanner
import com.upchiapas.ticketscan.features.scan.presentation.ScanViewModel
import com.upchiapas.ticketscan.features.team.presentation.TeamViewModel
import com.upchiapas.ticketscan.features.team.presentation.ContactScreen
import com.upchiapas.ticketscan.features.team.presentation.LinksScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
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
fun AppNavHost(
    state: LoginUiState,
    viewModel: LoginViewModel,
    notification: NotificationRoute?,
    consumeNotification: () -> Unit,
) {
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
            LaunchedEffect(notification, profile.id) {
                if (notification?.recipient == profile.id && profile.role == UserRole.CLIENTE) {
                    when (notification.type) {
                        "invitation_received" -> navController.navigate("vinculos") { launchSingleTop = true }
                        "month_reviewed" -> {
                            navController.popBackStack("cliente", inclusive = false)
                            notification.month?.let { month ->
                                if (runCatching { YearMonth.parse(month) }.isSuccess) {
                                    navController.getBackStackEntry("cliente").savedStateHandle["savedExpenseMonth"] = month
                                }
                            }
                        }
                    }
                }
                if (notification != null) consumeNotification()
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
                        onScan = { navController.navigate("escaneo") },
                        onLinks = { navController.navigate("vinculos") },
                        onContact = { navController.navigate("contacto") },
                    )
                }
                composable("escaneo") {
                    val scanner: ScanViewModel = hiltViewModel()
                    BackHandler(enabled = scanner.busy) {}
                    TicketScanner(scanner, { receipt ->
                        navController.popBackStack("cliente", inclusive = false)
                        navController.currentBackStackEntry?.savedStateHandle?.apply {
                            set("receiptAmount", receipt.amount.toPlainString())
                            set("receiptDate", receipt.date?.toString())
                        }
                        navController.navigate("gasto")
                    }, { navController.popBackStack() })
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
                    val source = navController.previousBackStackEntry?.savedStateHandle
                    val suggestedAmount = source?.get<String>("receiptAmount")
                    val suggestedDate = source?.get<String>("receiptDate")
                    DisposableEffect(source) {
                        onDispose {
                            source?.remove<String>("receiptAmount")
                            source?.remove<String>("receiptDate")
                        }
                    }
                    RegisterExpenseScreen(form, expense::submit, back, suggestedAmount.orEmpty(), suggestedDate)
                }
                composable("cuenta-cliente") { ProfileScreen("Cuenta", profile, state, viewModel::logout) }
                composable("contador") {
                    AuthPage {
                        Text("Inicio de Contador")
                        Text(profile.name)
                        Button(onClick = { navController.navigate("vinculos") }) { Text("Clientes vinculados") }
                        TextButton(onClick = { navController.navigate("contacto") }) { Text("Contáctame") }
                        Button(onClick = viewModel::logout, enabled = !state.loading) { Text("Cerrar sesión") }
                        state.error?.let { Text(it) }
                    }
                }
                composable("vinculos") {
                    val team: TeamViewModel = hiltViewModel()
                    LinksScreen(team, profile.role == UserRole.CONTADOR) { navController.popBackStack() }
                }
                composable("contacto") {
                    val team: TeamViewModel = hiltViewModel()
                    ContactScreen(team) { navController.popBackStack() }
                }
            }
        }
    }
}
