package com.upchiapas.ticketscan.features.links.data.repositories

import com.upchiapas.ticketscan.core.data.networkResult
import com.upchiapas.ticketscan.features.links.data.datasources.remote.api.LinksApi
import com.upchiapas.ticketscan.features.links.data.datasources.remote.models.InviteDto
import com.upchiapas.ticketscan.features.links.data.datasources.remote.mapper.toDomain
import com.upchiapas.ticketscan.features.links.domain.repositories.LinksRepository
import javax.inject.Inject

class LinksRepositoryImpl @Inject constructor(private val api: LinksApi) : LinksRepository {
    override suspend fun invite(email: String) = networkResult { api.invite(InviteDto(email)) }
    override suspend fun invitations() = networkResult { api.invitations().map({ it.toDomain() }) }
    override suspend fun accountants() = networkResult { api.accountants().map({ it.toDomain() }) }
    override suspend fun clients() = networkResult { api.clients().map({ it.toDomain() }) }
    override suspend fun respond(id: Int, accepted: Boolean) =
        networkResult { if (accepted) api.accept(id) else api.reject(id) }
    override suspend fun revoke(id: Int) = networkResult { api.revoke(id) }
}
