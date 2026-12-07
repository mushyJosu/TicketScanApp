package com.upchiapas.ticketscan.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.upchiapas.ticketscan.core.notifications.domain.model.NotificationRoute
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.presentation.screens.AuthPage
import com.upchiapas.ticketscan.features.auth.presentation.screens.LoginScreen
import com.upchiapas.ticketscan.features.auth.presentation.screens.RegisterScreen
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.ticketscan.features.contact.presentation.screens.ContactScreen
import com.upchiapas.ticketscan.features.contact.presentation.viewmodels.ContactViewModel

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
                navController.popBackStack(Screen.Login.route, inclusive = false)
                viewModel.consumeRegistration()
            }
        }
        NavHost(navController, startDestination = Screen.Login.route) {
            composable(Screen.Login.route) {
                LoginScreen(state, viewModel::login, onRegister = {
                    viewModel.clearFeedback()
                    navController.navigate(Screen.Register.route)
                }, clearFeedback = viewModel::clearFeedback)
            }
            composable(Screen.Register.route) {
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
                UserRole.CLIENTE -> Screen.ClientHome.route
                UserRole.CONTADOR -> Screen.AccountantHome.route
            }
            OpenNotification(navController, profile, notification, consumeNotification)
            NavHost(navController, startDestination = home) {
                when (profile.role) {
                    UserRole.CLIENTE -> clientNavGraph(navController, profile, state, viewModel::logout)
                    UserRole.CONTADOR -> accountantNavGraph(navController, profile, state, viewModel::logout)
                }
                composable(Screen.Contact.route) {
                    val contact: ContactViewModel = hiltViewModel()
                    ContactScreen(contact) { navController.popBackStack() }
                }
            }
        }
    }
}
