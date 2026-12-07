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
            assertEquals(listOf(6, 5, 4, 3, 2, 1), repository.listExpenses(month).getOrThrow().map { it.id })
            assertEquals(6, repository.getExpense(6).getOrThrow().id)

            fixture.offline = true
            assertEquals(AppException.Network, repository.refreshMonthlySummary(month).exceptionOrNull())
            assertEquals(BigDecimal("12.30"), repository.observeMonthlySummary(month).first().getOrThrow()?.total)
            assertNull(repository.observeMonthlySummary(month.minusMonths(1)).first().getOrThrow())
            fixture.offline = false
            assertTrue(repository.refreshMonthlySummary(month.plusMonths(1)).isSuccess)
            val expenseToDelete = repository.getExpense(6).getOrThrow()
            assertTrue(repository.deleteExpense(expenseToDelete).isSuccess)
            assertEquals(listOf(5, 4, 3, 2, 1), repository.listExpenses(month).getOrThrow().map { it.id })
            assertEquals(AppException.NotFound, repository.getExpense(6).exceptionOrNull())
            assertTrue(repository.deleteExpense(expenseToDelete).isSuccess)
            assertNull(repository.observeMonthlySummary(month).first().getOrThrow())
            assertNull(repository.observeMonthlySummary(month.plusMonths(1)).first().getOrThrow())
            assertTrue(repository.refreshMonthlySummary(month).isSuccess)

            storage.save(Session("test-other", 2, "Otra cuenta", "cliente"))
            assertNull(repository.observeMonthlySummary(month).first().getOrThrow())
            cleaner.clear { storage.clear() }
            storage.save(firstUser)
            assertNull(repository.observeMonthlySummary(month).first().getOrThrow())
        } finally {
            database.close()
        }
    }

    private class ExpenseHttpFixture {
        @Volatile var offline = false
        @Volatile var submittedBody = ""
        @Volatile private var expenseSixDeleted = false

        fun respond(chain: okhttp3.Interceptor.Chain): Response {
            if (offline) throw IOException("Sin conexión")
            val request = chain.request()
            check(request.header("Authorization") == "Bearer test-first")
            if (request.url.encodedPath == "/expenses/6") {
                val status = when {
                    expenseSixDeleted -> 404
                    request.method == "DELETE" -> {
                        expenseSixDeleted = true
                        204
                    }
                    else -> 200
                }
                return Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                    .code(status).message("Expense response")
                    .body((if (status == 200) expenseJson(6) else "").toResponseBody("application/json".toMediaType()))
                    .build()
            }
            val body = when {
                request.method == "POST" -> {
                    submittedBody = Buffer().apply { request.body!!.writeTo(this) }.readUtf8()
                    EXPENSE
                }
                request.url.encodedPath == "/expenses" -> {
                    check(request.url.queryParameter("month") == "2026-12")
                    ((if (expenseSixDeleted) 5 else 6) downTo 1).joinToString(prefix = "[", postfix = "]") { expenseJson(it) }
                }
                else -> {
                    check(request.url.encodedPath == "/expenses/summary")
                    val month = request.url.queryParameter("month")
                    check(month == "2026-12" || month == "2027-01")
                    """{"month":"$month","total":"12.30","previous_month_total":"0.00","by_category":[],"latest":[$EXPENSE],"reviewed":false}"""
                }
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
        fun expenseJson(id: Int): String = EXPENSE.replace("\"id\":1", "\"id\":$id")
        const val EXPENSE = """{"id":1,"amount":"12.30","expense_date":"2026-12-05","category":"comida","created_at":"2026-12-05T12:00:00Z","updated_at":"2026-12-05T12:00:00Z"}"""
    }
}
