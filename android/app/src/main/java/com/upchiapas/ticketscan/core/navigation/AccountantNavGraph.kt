package com.upchiapas.ticketscan.core.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.presentation.screens.ProfileScreen
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState
import com.upchiapas.ticketscan.features.links.presentation.screens.AccountantScreens
import com.upchiapas.ticketscan.features.links.presentation.viewmodels.LinksViewModel
import com.upchiapas.ticketscan.features.review.presentation.viewmodels.ReviewViewModel
import com.upchiapas.ticketscan.ui.theme.TicketNavigation
import com.upchiapas.ticketscan.ui.theme.TicketTab

internal fun NavGraphBuilder.accountantNavGraph(
    navController: NavHostController,
    profile: UserProfile,
    state: LoginUiState,
    onLogout: () -> Unit,
) {
    composable(Screen.AccountantHome.route) {
        val links: LinksViewModel = hiltViewModel()
        val review: ReviewViewModel = hiltViewModel()
        AccountantScreens(links, review) { navController.navigate(Screen.AccountantProfile.route) }
    }
    composable(Screen.Reviews.route) {
        val links: LinksViewModel = hiltViewModel()
        val review: ReviewViewModel = hiltViewModel()
        AccountantScreens(links, review, startInReviews = true) { navController.navigate(Screen.AccountantProfile.route) }
    }
    composable(Screen.AccountantProfile.route) {
        ProfileScreen("Mi cuenta", profile, state, onLogout,
            onContact = { navController.navigate(Screen.Contact.route) },
            bottomBar = {
                TicketNavigation(TicketTab.ACCOUNTANT_PROFILE) { tab ->
                    when (tab) {
                        TicketTab.CLIENTS -> navController.popBackStack(Screen.AccountantHome.route, inclusive = false)
                        TicketTab.REVIEWS -> navController.navigate(Screen.Reviews.route) {
                            popUpTo(Screen.AccountantHome.route)
                            launchSingleTop = true
                        }
                        else -> Unit
                    }
                }
            },
        )
    }
}
