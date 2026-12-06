package com.upchiapas.ticketscan.core.common

import java.io.IOException
import retrofit2.HttpException

sealed class AppException(message: String) : Exception(message) {
    data object Unauthorized : AppException("El correo o la contraseña son incorrectos.")
    data object Network : AppException("No se pudo conectar con la API.")
    data object InvalidInput : AppException("Revisa los datos de inicio de sesión.")
    data object Unknown : AppException("No se pudo iniciar sesión.")
}

fun Exception.toAppException(): AppException = when (this) {
    is HttpException -> when (code()) {
        401 -> AppException.Unauthorized
        422 -> AppException.InvalidInput
        else -> AppException.Unknown
    }
    is IOException -> AppException.Network
    else -> AppException.Unknown
}
