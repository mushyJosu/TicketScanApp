package com.upchiapas.ticketscan.features.team.data

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.common.toAppException
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.mapper.toDomain
import com.upchiapas.ticketscan.features.team.domain.LinkPerson
import com.upchiapas.ticketscan.features.team.domain.TeamRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class TeamRepositoryImpl @Inject constructor(private val api: TeamApi) : TeamRepository {
    override suspend fun contact(name: String, email: String, message: String) =
        result { api.contact(ContactDto(name, email, message)) }

    override suspend fun invite(email: String) = result { api.invite(InviteDto(email)) }
    override suspend fun invitations() = result { api.invitations().map(::person) }
    override suspend fun accountants() = result { api.accountants().map(::person) }
    override suspend fun clients() = result { api.clients().map(::person) }
    override suspend fun respond(id: Int, accepted: Boolean) =
        result { if (accepted) api.accept(id) else api.reject(id) }
    override suspend fun revoke(id: Int) = result { api.revoke(id) }
    override suspend fun summary(client: Int, month: YearMonth) = result { api.summary(client, month.toString()).toDomain() }
    override suspend fun review(client: Int, month: YearMonth) = result { api.review(client, MonthDto(month.toString())) }

    private fun person(dto: PersonDto) = LinkPerson(dto.id, dto.name, dto.email)

    private inline fun <T> result(action: () -> T): Result<T> = try {
        Result.success(action())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (http: HttpException) {
        Result.failure(when (http.code()) {
            401 -> AppException.SessionExpired
            403 -> AppException.Forbidden
            404 -> AppException.NotFound
            409 -> AppException.Conflict
            else -> http.toAppException()
        })
    } catch (error: Exception) {
        Result.failure(error.toAppException())
    }
}
