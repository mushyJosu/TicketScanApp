package com.upchiapas.ticketscan.core.navigation

import android.net.ConnectivityManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.upchiapas.ticketscan.core.network.networkConnections
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.presentation.screens.AuthPage
import com.upchiapas.ticketscan.features.auth.presentation.screens.ProfileScreen
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginUiState
import com.upchiapas.ticketscan.features.expenses.domain.entities.Expense
import com.upchiapas.ticketscan.features.expenses.presentation.screens.DashboardScreen
import com.upchiapas.ticketscan.features.expenses.presentation.screens.ExpenseDetails
import com.upchiapas.ticketscan.features.expenses.presentation.screens.ExpenseHistory
import com.upchiapas.ticketscan.features.expenses.presentation.screens.RegisterExpenseScreen
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.DashboardViewModel
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.ExpenseDetailViewModel
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.ExpenseHistoryUiState
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.ExpenseHistoryViewModel
import com.upchiapas.ticketscan.features.expenses.presentation.viewmodels.RegisterExpenseViewModel
import com.upchiapas.ticketscan.features.links.presentation.screens.LinksScreen
import com.upchiapas.ticketscan.features.links.presentation.viewmodels.LinksViewModel
import com.upchiapas.ticketscan.features.scan.domain.entities.ParsedReceipt
import com.upchiapas.ticketscan.features.scan.presentation.screens.TicketScanner
import com.upchiapas.ticketscan.features.scan.presentation.viewmodels.ScanViewModel
import com.upchiapas.ticketscan.ui.theme.TicketNavigation
import com.upchiapas.ticketscan.ui.theme.TicketTab
import java.time.YearMonth

internal fun NavGraphBuilder.clientNavGraph(
    navController: NavHostController,
    profile: UserProfile,
    state: LoginUiState,
    onLogout: () -> Unit,
) {
    val clientTab: (TicketTab) -> Unit = { tab ->
        when (tab) {
            TicketTab.HOME -> navController.popBackStack(Screen.ClientHome.route, inclusive = false)
            TicketTab.SCAN -> navController.navigate(Screen.Scan.route) { launchSingleTop = true }
            TicketTab.HISTORY -> navController.navigate(Screen.History.route) {
                popUpTo(Screen.ClientHome.route)
                launchSingleTop = true
            }
            TicketTab.PROFILE -> navController.navigate(Screen.ClientProfile.route) {
                popUpTo(Screen.ClientHome.route)
                launchSingleTop = true
            }
            else -> Unit
        }
    }
    val openExpense: (Expense) -> Unit = { expense ->
        navController.navigate(Screen.ExpenseDetail.routeFor(expense.id)) { launchSingleTop = true }
    }
    composable(Screen.ClientHome.route) { entry ->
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
            onRegister = { clientTab(TicketTab.SCAN) },
            onHistory = { clientTab(TicketTab.HISTORY) },
            onExpense = openExpense,
            bottomBar = { TicketNavigation(TicketTab.HOME, clientTab) },
        )
    }
    composable(Screen.History.route) { entry ->
        val homeEntry = remember(entry) { navController.getBackStackEntry(Screen.ClientHome.route) }
        val dashboard: DashboardViewModel = hiltViewModel(homeEntry)
        val history: ExpenseHistoryViewModel = hiltViewModel(homeEntry)
        val overview by dashboard.state.collectAsStateWithLifecycle()
        val historyState by history.state.collectAsStateWithLifecycle()
        val month = overview.month
        LaunchedEffect(month) { history.load(month) }
        ExpenseHistory(
            month = month,
            history = historyState.takeIf { it.month == month } ?: ExpenseHistoryUiState(),
            recentCached = overview.summary?.latest.orEmpty(),
            onMonth = dashboard::showMonth,
            onRefresh = { history.load(month) },
            onExpense = openExpense,
        ) {
            TicketNavigation(TicketTab.HISTORY, clientTab)
        }
    }
    composable(Screen.ExpenseDetail.route) { entry ->
        val homeEntry = remember(entry) { navController.getBackStackEntry(Screen.ClientHome.route) }
        val dashboard: DashboardViewModel = hiltViewModel(homeEntry)
        val history: ExpenseHistoryViewModel = hiltViewModel(homeEntry)
        val detail: ExpenseDetailViewModel = hiltViewModel()
        val overview by dashboard.state.collectAsStateWithLifecycle()
        val historyState by history.state.collectAsStateWithLifecycle()
        val detailState by detail.state.collectAsStateWithLifecycle()
        val id = entry.arguments?.getString("id")?.toIntOrNull()
        val cached = historyState.expenses?.find { it.id == id } ?: overview.summary?.latest?.find { it.id == id }

        LaunchedEffect(id) {
            if (id != null && cached == null && detail.state.value.expense == null) detail.load(id)
        }

        val context = LocalContext.current
        LaunchedEffect(detailState.deleted) {
            if (detailState.deleted && id != null) {
                history.removeDeleted(id)
                dashboard.showMonth(dashboard.state.value.month)
                Toast.makeText(context, "Gasto eliminado", Toast.LENGTH_SHORT).show()
                clientTab(TicketTab.HISTORY)
            }
        }
        BackHandler(enabled = detailState.deleting) {}

        val expense = detailState.expense ?: cached
        if (expense != null) {
            ExpenseDetails(
                expense = expense,
                deleting = detailState.deleting || detailState.deleted,
                deleteError = detailState.deleteError,
                onDelete = { detail.delete(expense) },
                onClearDeleteError = detail::clearDeleteError,
                onBack = { clientTab(TicketTab.HISTORY) },
            )
        } else {
            AuthPage {
                Text(when {
                    id == null -> "No se encontró el gasto."
                    detailState.error != null -> detailState.error.orEmpty()
                    else -> "Cargando gasto…"
                })
                if (id != null && detailState.error != null) {
                    androidx.compose.material3.TextButton(onClick = { detail.load(id) }) { Text("Reintentar") }
                }
                androidx.compose.material3.TextButton(onClick = { navController.popBackStack() }) { Text("Volver") }
            }
        }
    }
    composable(Screen.Scan.route) {
        val scanner: ScanViewModel = hiltViewModel()
        val openForm: (ParsedReceipt?) -> Unit = { receipt ->
            navController.popBackStack(Screen.ClientHome.route, inclusive = false)
            navController.currentBackStackEntry?.savedStateHandle?.apply {
                set("receiptAmount", receipt?.amount?.toPlainString())
                set("receiptDate", receipt?.date?.toString())
            }
            navController.navigate(Screen.RegisterExpense.route)
        }
        TicketScanner(
            viewModel = scanner,
            onReceipt = openForm,
            onManualEntry = { openForm(null) },
            onBack = { navController.popBackStack() },
        )
    }
    composable(Screen.RegisterExpense.route) {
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
        RegisterExpenseScreen(form, expense::submit, back, suggestedAmount.orEmpty(), suggestedDate) {
            if (navController.popBackStack(Screen.ClientHome.route, inclusive = false)) navController.navigate(Screen.Scan.route)
        }
    }
    composable(Screen.ClientProfile.route) {
        ProfileScreen("Mi cuenta", profile, state, onLogout,
            onLinks = { navController.navigate(Screen.Links.route) },
            onContact = { navController.navigate(Screen.Contact.route) },
            bottomBar = { TicketNavigation(TicketTab.PROFILE, clientTab) },
        )
    }
    composable(Screen.Links.route) {
        val links: LinksViewModel = hiltViewModel()
        LinksScreen(links) { navController.popBackStack() }
    }
}
