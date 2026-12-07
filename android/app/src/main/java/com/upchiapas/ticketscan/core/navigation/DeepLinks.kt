package com.upchiapas.ticketscan.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import com.upchiapas.ticketscan.core.notifications.domain.model.NotificationRoute
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import java.time.YearMonth

@Composable
internal fun OpenNotification(
    navController: NavHostController,
    profile: UserProfile,
    notification: NotificationRoute?,
    consumeNotification: () -> Unit,
) {
    LaunchedEffect(notification, profile.id) {
        if (notification?.recipient == profile.id && profile.role == UserRole.CLIENTE) {
            when (notification.type) {
                "invitation_received" -> navController.navigate(Screen.Links.route) { launchSingleTop = true }
                "month_reviewed" -> {
                    navController.popBackStack(Screen.ClientHome.route, inclusive = false)
                    notification.month?.let { month ->
                        if (runCatching { YearMonth.parse(month) }.isSuccess) {
                            navController.getBackStackEntry(Screen.ClientHome.route).savedStateHandle["savedExpenseMonth"] = month
                        }
                    }
                }
            }
        }
        if (notification != null) consumeNotification()
    }
}
