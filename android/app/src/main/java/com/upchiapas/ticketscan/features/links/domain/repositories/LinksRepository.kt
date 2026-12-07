package com.upchiapas.ticketscan.features.links.domain.repositories

import com.upchiapas.ticketscan.features.links.domain.entities.LinkPerson

interface LinksRepository {
    suspend fun invite(email: String): Result<Unit>
    suspend fun invitations(): Result<List<LinkPerson>>
    suspend fun accountants(): Result<List<LinkPerson>>
    suspend fun clients(): Result<List<LinkPerson>>
    suspend fun respond(id: Int, accepted: Boolean): Result<Unit>
    suspend fun revoke(id: Int): Result<Unit>
}
