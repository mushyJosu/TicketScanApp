package com.upchiapas.ticketscan.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.auth.domain.entities.UserProfile
import com.upchiapas.ticketscan.features.auth.domain.usescases.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val loading: Boolean = false,
    val profile: UserProfile? = null,
    val error: String? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(private val loginUseCase: LoginUseCase) : ViewModel() {
    private val mutableState = MutableStateFlow(LoginUiState())
    val state = mutableState.asStateFlow()

    fun login(email: String, password: String) {
        if (mutableState.value.loading) return
        if (email.isBlank() || password.isBlank()) {
            mutableState.value = LoginUiState(error = "Ingresa tu correo y contraseña.")
            return
        }
        mutableState.value = LoginUiState(loading = true)
        viewModelScope.launch {
            val result = loginUseCase(email.trim(), password)
            mutableState.value = result.fold(
                onSuccess = { LoginUiState(profile = it) },
                onFailure = { LoginUiState(error = it.message) },
            )
        }
    }

    fun logout() {
        mutableState.value = LoginUiState()
    }
}
