package com.upchiapas.ticketscan.features.links.data.datasources.remote.api

import com.upchiapas.ticketscan.features.links.data.datasources.remote.models.InviteDto
import com.upchiapas.ticketscan.features.links.data.datasources.remote.models.PersonDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface LinksApi {
    @POST("links/invitations") suspend fun invite(@Body request: InviteDto)
    @GET("links/invitations/pending") suspend fun invitations(): List<PersonDto>
    @GET("links/accountants") suspend fun accountants(): List<PersonDto>
    @GET("links/clients") suspend fun clients(): List<PersonDto>
    @POST("links/invitations/{id}/accept") suspend fun accept(@Path("id") id: Int)
    @POST("links/invitations/{id}/reject") suspend fun reject(@Path("id") id: Int)
    @DELETE("links/{id}") suspend fun revoke(@Path("id") id: Int)
}
