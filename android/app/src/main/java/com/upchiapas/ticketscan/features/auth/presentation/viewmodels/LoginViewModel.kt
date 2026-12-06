package com.upchiapas.ticketscan.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.core.session.domain.SessionEvents
import com.upchiapas.ticketscan.features.auth.domain.PasswordValidation
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.entities.UserRole
import com.upchiapas.ticketscan.features.auth.domain.usescases.LoginUseCase
import com.upchiapas.ticketscan.features.auth.domain.usescases.LogoutUseCase
import com.upchiapas.ticketscan.features.auth.domain.usescases.RegisterUseCase
import com.upchiapas.ticketscan.features.auth.domain.usescases.RestoreSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val restoring: Boolean = false,
    val loading: Boolean = false,
    val profile: UserProfile? = null,
    val error: String? = null,
    val registered: Boolean = false,
    val notice: String? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val restoreSessionUseCase: RestoreSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
    sessionEvents: SessionEvents,
) : ViewModel() {
    private val mutableState = MutableStateFlow(LoginUiState(restoring = true))
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            mutableState.value = restoreSessionUseCase().fold(
                onSuccess = { LoginUiState(profile = it) },
                onFailure = { LoginUiState(error = it.message) },
            )
            sessionEvents.expired.collect { token ->
                logoutUseCase(token).onSuccess { cleared ->
                    if (cleared) mutableState.value = LoginUiState(error = "Tu sesión expiró. Vuelve a iniciar sesión.")
                }.onFailure { error ->
                    mutableState.value = mutableState.value.copy(loading = false, error = error.message)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (mutableState.value.loading) return
        if (email.isBlank() || !PasswordValidation.canLogin(password)) {
            mutableState.value = LoginUiState(error = "Ingresa tu correo y una contraseña válida.")
            return
        }
        mutableState.value = LoginUiState(loading = true)
        viewModelScope.launch {
            mutableState.value = loginUseCase(email.trim(), password).fold(
                onSuccess = { LoginUiState(profile = it) },
                onFailure = { LoginUiState(error = it.message) },
            )
        }
    }

    fun register(name: String, email: String, password: String, role: UserRole?) {
        if (mutableState.value.loading) return
        if (name.trim().length < 2 || email.isBlank() || !PasswordValidation.canRegister(password) || role == null) {
            mutableState.value = LoginUiState(error = "Revisa el nombre, correo, rol y la contraseña. Usa entre 8 y 128 caracteres, con al menos uno distinto de un espacio.")
            return
        }
        mutableState.value = LoginUiState(loading = true)
        viewModelScope.launch {
            mutableState.value = registerUseCase(name.trim(), email.trim(), password, role).fold(
                onSuccess = { LoginUiState(registered = true, notice = "Cuenta creada. Ya puedes iniciar sesión.") },
                onFailure = { LoginUiState(error = it.message) },
            )
        }
    }

    fun clearFeedback() {
        mutableState.value = mutableState.value.copy(error = null, notice = null)
    }

    fun consumeRegistration() {
        mutableState.value = mutableState.value.copy(registered = false)
    }

    fun logout() {
        val current = mutableState.value
        if (current.loading) return
        mutableState.value = current.copy(loading = true, error = null)
        viewModelScope.launch {
            logoutUseCase().fold(
                onSuccess = { mutableState.value = LoginUiState() },
                onFailure = { mutableState.value = current.copy(error = it.message) },
            )
        }
    }
}
