package com.upchiapas.ticketscan.core.data

import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.common.toAppException
import kotlinx.coroutines.CancellationException

internal inline fun <T> networkResult(
    authenticated: Boolean = true,
    conflict: AppException = AppException.Conflict,
    action: () -> T,
): Result<T> = try {
    Result.success(action())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: Exception) {
    Result.failure(error.toAppException(authenticated, conflict))
}
