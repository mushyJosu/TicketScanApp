package com.upchiapas.ticketscan.features.team.data

import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.MonthlySummaryDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class ContactDto(val name: String, val email: String, val message: String)
@Serializable data class InviteDto(@SerialName("client_email") val email: String)
@Serializable data class PersonDto(val id: Int, val name: String, val email: String)
@Serializable data class MonthDto(val month: String)

interface TeamApi {
    @POST("contact") suspend fun contact(@Body request: ContactDto)
    @POST("links/invitations") suspend fun invite(@Body request: InviteDto)
    @GET("links/invitations/pending") suspend fun invitations(): List<PersonDto>
    @GET("links/accountants") suspend fun accountants(): List<PersonDto>
    @GET("links/clients") suspend fun clients(): List<PersonDto>
    @POST("links/invitations/{id}/accept") suspend fun accept(@Path("id") id: Int)
    @POST("links/invitations/{id}/reject") suspend fun reject(@Path("id") id: Int)
    @DELETE("links/{id}") suspend fun revoke(@Path("id") id: Int)
    @GET("clients/{id}/summary") suspend fun summary(@Path("id") id: Int, @Query("month") month: String): MonthlySummaryDto
    @POST("clients/{id}/reviews") suspend fun review(@Path("id") id: Int, @Body request: MonthDto)
}
