package com.upchiapas.ticketscan.features.contact.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.contact.domain.usescases.SendContactMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactUiState(val busy: Boolean = false, val feedback: String? = null)

@HiltViewModel
class ContactViewModel @Inject constructor(private val sendMessage: SendContactMessageUseCase) : ViewModel() {
    private val mutableState = MutableStateFlow(ContactUiState())
    val state = mutableState.asStateFlow()

    fun contact(name: String, email: String, message: String) = perform {
        sendMessage(name, email, message).getOrThrow()
        mutableState.update { it.copy(feedback = "Mensaje enviado.") }
    }

    private fun perform(action: suspend () -> Unit) {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, feedback = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                mutableState.update { it.copy(feedback = error.message ?: "No se pudo completar la operación.") }
            } finally {
                mutableState.update { it.copy(busy = false) }
            }
        }
    }
}
