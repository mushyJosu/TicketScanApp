package com.upchiapas.ticketscan

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.upchiapas.ticketscan.ui.theme.TicketTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.ticketscan.core.navigation.AppNavHost
import com.upchiapas.ticketscan.core.notifications.domain.usescases.RegisterDeviceUseCase
import com.upchiapas.ticketscan.core.notifications.domain.model.NotificationRoute
import com.upchiapas.ticketscan.features.auth.presentation.viewmodels.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var registerDevice: RegisterDeviceUseCase
    private val viewModel: LoginViewModel by viewModels()
    private val notification = MutableStateFlow<NotificationRoute?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readNotification(intent)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val route by notification.collectAsStateWithLifecycle()
            val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
            LaunchedEffect(state.profile?.id) {
                if (state.profile != null && registerDevice.configured()) {
                    if (Build.VERSION.SDK_INT >= 33 && !getPreferences(MODE_PRIVATE).getBoolean("push_permission_requested", false)) {
                        getPreferences(MODE_PRIVATE).edit().putBoolean("push_permission_requested", true).apply()
                        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    registerDevice()
                }
            }
            TicketTheme { AppNavHost(state, viewModel, route) { notification.value = null } }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readNotification(intent)
    }

    private fun readNotification(intent: Intent) {
        val type = intent.getStringExtra("ticket_type") ?: return
        notification.value = NotificationRoute(type, intent.getStringExtra("ticket_month"),
            intent.getIntExtra("ticket_recipient", -1))
        intent.removeExtra("ticket_type")
    }
}
