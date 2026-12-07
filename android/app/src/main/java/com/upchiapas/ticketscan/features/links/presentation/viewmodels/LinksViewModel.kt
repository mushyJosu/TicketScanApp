package com.upchiapas.ticketscan.features.links.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.links.domain.entities.LinkPerson
import com.upchiapas.ticketscan.features.links.domain.usescases.SendInvitationUseCase
import com.upchiapas.ticketscan.features.links.domain.usescases.GetPendingInvitationsUseCase
import com.upchiapas.ticketscan.features.links.domain.usescases.GetLinkedAccountantsUseCase
import com.upchiapas.ticketscan.features.links.domain.usescases.GetLinkedClientsUseCase
import com.upchiapas.ticketscan.features.links.domain.usescases.RespondInvitationUseCase
import com.upchiapas.ticketscan.features.links.domain.usescases.RevokeLinkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LinksUiState(
    val busy: Boolean = false,
    val feedback: String? = null,
    val invitations: List<LinkPerson> = emptyList(),
    val linked: List<LinkPerson> = emptyList(),
)

@HiltViewModel
class LinksViewModel @Inject constructor(
    private val sendInvitation: SendInvitationUseCase,
    private val getInvitations: GetPendingInvitationsUseCase,
    private val getAccountants: GetLinkedAccountantsUseCase,
    private val getClients: GetLinkedClientsUseCase,
    private val respondInvitation: RespondInvitationUseCase,
    private val revokeLink: RevokeLinkUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(LinksUiState())
    val state = mutableState.asStateFlow()

    fun invite(email: String) = perform {
        sendInvitation(email).getOrThrow()
        mutableState.update { it.copy(feedback = "Invitación enviada.") }
    }
    fun refresh(accountant: Boolean) = perform { load(accountant) }
    fun respond(id: Int, accept: Boolean) = perform {
        respondInvitation(id, accept).getOrThrow()
        load(false)
    }
    fun revoke(id: Int) = perform {
        revokeLink(id).getOrThrow()
        load(false)
    }
    private suspend fun load(accountant: Boolean) {
        if (accountant) {
            val clients = getClients().getOrThrow()
            mutableState.update { it.copy(linked = clients) }
        } else {
            val invitations = getInvitations().getOrThrow()
            val accountants = getAccountants().getOrThrow()
            mutableState.update { it.copy(invitations = invitations, linked = accountants) }
        }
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
