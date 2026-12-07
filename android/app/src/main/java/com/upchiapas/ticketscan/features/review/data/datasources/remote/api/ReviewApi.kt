package com.upchiapas.ticketscan.features.review.data.datasources.remote.api

import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.MonthlySummaryDto
import com.upchiapas.ticketscan.features.review.data.datasources.remote.models.MonthDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ReviewApi {
    @GET("clients/{id}/summary") suspend fun summary(@Path("id") id: Int, @Query("month") month: String): MonthlySummaryDto
    @POST("clients/{id}/reviews") suspend fun review(@Path("id") id: Int, @Body request: MonthDto)
}
