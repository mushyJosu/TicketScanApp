package com.upchiapas.ticketscan.features.expenses.data.datasources.remote.api

import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.ExpenseRequestDto
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.ExpenseResponseDto
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.models.MonthlySummaryDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ExpenseApi {
    @POST("expenses")
    suspend fun createExpense(
        @Header("Authorization") authorization: String,
        @Body body: ExpenseRequestDto,
    ): ExpenseResponseDto

    @GET("expenses/summary")
    suspend fun getMonthlySummary(
        @Header("Authorization") authorization: String,
        @Query("month") month: String,
    ): MonthlySummaryDto
}
