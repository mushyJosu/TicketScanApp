package com.upchiapas.ticketscan.features.team.domain

import com.upchiapas.ticketscan.features.expenses.domain.entities.MonthlySummary
import java.time.YearMonth

data class LinkPerson(val id: Int, val name: String, val email: String)

interface TeamRepository {
    suspend fun contact(name: String, email: String, message: String): Result<Unit>
    suspend fun invite(email: String): Result<Unit>
    suspend fun invitations(): Result<List<LinkPerson>>
    suspend fun accountants(): Result<List<LinkPerson>>
    suspend fun clients(): Result<List<LinkPerson>>
    suspend fun respond(id: Int, accepted: Boolean): Result<Unit>
    suspend fun revoke(id: Int): Result<Unit>
    suspend fun summary(client: Int, month: YearMonth): Result<MonthlySummary>
    suspend fun review(client: Int, month: YearMonth): Result<Unit>
}
