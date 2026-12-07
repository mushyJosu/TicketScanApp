package com.upchiapas.ticketscan.features.expenses

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.database.AppDatabase
import com.upchiapas.ticketscan.core.database.CacheCleaner
import com.upchiapas.ticketscan.core.session.domain.Session
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import com.upchiapas.ticketscan.features.expenses.data.datasources.remote.api.ExpenseApi
import com.upchiapas.ticketscan.features.expenses.data.repositories.ExpenseRepositoryImpl
import com.upchiapas.ticketscan.features.expenses.domain.entities.ExpenseCategory
import com.upchiapas.ticketscan.features.expenses.domain.usescases.CreateExpenseUseCase
import java.io.IOException
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class ExpensesIntegrationTest {
    @Test
    fun registraConDosDecimalesYConservaElResumenSinConexion() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = database.monthlySummaryDao()
            val cleaner = CacheCleaner(dao)
            val firstUser = Session("test-first", 1, "Cliente", "cliente")
            val storage = TestSessionStorage(firstUser)
            val fixture = ExpenseHttpFixture()
            val json = Json { ignoreUnknownKeys = true }
            val api = Retrofit.Builder()
                .baseUrl("https://example.test/")
                .client(OkHttpClient.Builder().addInterceptor(fixture::respond).build())
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(ExpenseApi::class.java)
            val repository = ExpenseRepositoryImpl(api, dao, cleaner, storage, json)
            val createExpense = CreateExpenseUseCase(repository)
            val month = YearMonth.of(2026, 12)

            assertEquals(
                AppException.InvalidInput,
                createExpense("12.301", LocalDate.of(2026, 12, 5), ExpenseCategory.COMIDA, "")
                    .exceptionOrNull(),
            )
            val created = createExpense("12,3", LocalDate.of(2026, 12, 5), ExpenseCategory.COMIDA, "").getOrThrow()
            assertEquals(BigDecimal("12.30"), created.amount)
            assertTrue(fixture.submittedBody.contains("\"amount\":\"12.30\""))
            assertTrue(repository.refreshMonthlySummary(month).isSuccess)

            fixture.offline = true
            assertEquals(AppException.Network, repository.refreshMonthlySummary(month).exceptionOrNull())
            assertEquals(BigDecimal("12.30"), repository.observeMonthlySummary(month).first()?.total)
            assertNull(repository.observeMonthlySummary(month.minusMonths(1)).first())
            storage.save(Session("test-other", 2, "Otra cuenta", "cliente"))
            assertNull(repository.observeMonthlySummary(month).first())
            cleaner.clear { storage.clear() }
            storage.save(firstUser)
            assertNull(repository.observeMonthlySummary(month).first())
        } finally {
            database.close()
        }
    }

    private class ExpenseHttpFixture {
        @Volatile var offline = false
        @Volatile var submittedBody = ""

        fun respond(chain: okhttp3.Interceptor.Chain): Response {
            if (offline) throw IOException("Sin conexión")
            val request = chain.request()
            check(request.header("Authorization") == "Bearer test-first")
            val body = if (request.method == "POST") {
                submittedBody = Buffer().apply { request.body!!.writeTo(this) }.readUtf8()
                EXPENSE
            } else {
                check(request.url.queryParameter("month") == "2026-12")
                """{"month":"2026-12","total":"12.30","previous_month_total":"0.00","by_category":[],"latest":[$EXPENSE],"reviewed":false}"""
            }
            return Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(body.toResponseBody("application/json".toMediaType())).build()
        }
    }

    private class TestSessionStorage(private var session: Session?) : SessionStorage {
        override fun current() = session
        override suspend fun restore() = session
        override suspend fun save(session: Session) { this.session = session }
        override suspend fun clear(expectedToken: String?): Boolean {
            session = null
            return true
        }
    }

    private companion object {
        const val EXPENSE = """{"id":1,"amount":"12.30","expense_date":"2026-12-05","category":"comida","created_at":"2026-12-05T12:00:00Z","updated_at":"2026-12-05T12:00:00Z"}"""
    }
}
