package com.upchiapas.ticketscan.features.team.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import com.upchiapas.ticketscan.features.team.domain.LinkPerson
import com.upchiapas.ticketscan.features.team.domain.TeamUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeamUiState(
    val busy: Boolean = false,
    val feedback: String? = null,
    val invitations: List<LinkPerson> = emptyList(),
    val linked: List<LinkPerson> = emptyList(),
    val selected: LinkPerson? = null,
    val month: YearMonth = YearMonth.now(),
    val summary: MonthlySummary? = null,
)

@HiltViewModel
class TeamViewModel @Inject constructor(private val team: TeamUseCases) : ViewModel() {
    private val mutableState = MutableStateFlow(TeamUiState())
    val state = mutableState.asStateFlow()

    fun contact(name: String, email: String, message: String) = perform {
        team.contact(name, email, message).getOrThrow()
        mutableState.update { it.copy(feedback = "Mensaje enviado.") }
    }
    fun invite(email: String) = perform {
        team.invite(email).getOrThrow()
        mutableState.update { it.copy(feedback = "Invitación enviada.") }
    }
    fun refresh(accountant: Boolean) = perform { load(accountant) }
    fun respond(id: Int, accept: Boolean) = perform {
        team.respond(id, accept).getOrThrow()
        load(false)
    }
    fun revoke(id: Int) = perform {
        team.revoke(id).getOrThrow()
        load(false)
    }
    fun select(client: LinkPerson) = perform {
        mutableState.update { it.copy(selected = client, summary = null) }
        loadSummary(client, state.value.month)
    }

    fun changeMonth(month: YearMonth) = perform {
        mutableState.update { it.copy(month = month, summary = null) }
        state.value.selected?.let { loadSummary(it, month) }
    }

    fun review() = perform {
        val current = state.value
        val client = current.selected ?: return@perform
        team.review(client.id, current.month).getOrThrow()
        loadSummary(client, current.month)
        mutableState.update { it.copy(feedback = "Mes marcado como revisado.") }
    }

    private suspend fun loadSummary(client: LinkPerson, month: YearMonth) {
        val summary = team.summary(client.id, month).getOrThrow()
        mutableState.update { it.copy(summary = summary) }
    }

    private suspend fun load(accountant: Boolean) {
        if (accountant) {
            val clients = team.clients().getOrThrow()
            mutableState.update { current ->
                if (clients.any { it.id == current.selected?.id }) current.copy(linked = clients)
                else current.copy(linked = clients, selected = null, summary = null)
            }
        } else {
            val invitations = team.invitations().getOrThrow()
            val links = team.accountants().getOrThrow()
            mutableState.update { it.copy(invitations = invitations, linked = links) }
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
