package com.upchiapas.ticketscan.features.team.domain

import java.time.YearMonth
import javax.inject.Inject

class TeamUseCases @Inject constructor(private val repository: TeamRepository) {
    suspend fun contact(name: String, email: String, message: String) =
        repository.contact(name.trim(), email.trim(), message.trim())

    suspend fun invite(email: String) = repository.invite(email.trim())
    suspend fun invitations() = repository.invitations()
    suspend fun accountants() = repository.accountants()
    suspend fun clients() = repository.clients()
    suspend fun respond(id: Int, accepted: Boolean) = repository.respond(id, accepted)
    suspend fun revoke(id: Int) = repository.revoke(id)
    suspend fun summary(client: Int, month: YearMonth) = repository.summary(client, month)
    suspend fun review(client: Int, month: YearMonth) = repository.review(client, month)
}
